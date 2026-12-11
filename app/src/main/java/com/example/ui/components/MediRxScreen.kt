package com.example.ui.components

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.JavascriptInterface
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R

const val MEDIRX_HOME_URL = "https://rajeevr550.github.io/MediRx-/"

@Stable
class MediRxWebState {
    var webView: WebView? = null
    var isLoading by mutableStateOf(true)
    var loadProgress by mutableIntStateOf(0)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var pageTitle by mutableStateOf("MediRx")
    var errorMessage by mutableStateOf<String?>(null)
    var initialized by mutableStateOf(false)
    var pendingFileCallback: ValueCallback<Array<Uri>>? = null

    fun goBack(): Boolean {
        val wv = webView ?: return false
        return if (wv.canGoBack()) {
            wv.goBack()
            true
        } else {
            false
        }
    }

    fun goForward() {
        webView?.takeIf { it.canGoForward() }?.goForward()
    }

    fun reload() {
        errorMessage = null
        val wv = webView ?: return
        if (wv.url.isNullOrBlank() || wv.url == "about:blank") {
            wv.loadUrl(MEDIRX_HOME_URL)
        } else {
            wv.reload()
        }
    }

    fun goHome() {
        errorMessage = null
        webView?.loadUrl(MEDIRX_HOME_URL)
    }

    fun destroy() {
        pendingFileCallback?.onReceiveValue(null)
        pendingFileCallback = null
        webView?.let { wv ->
            (wv.parent as? android.view.ViewGroup)?.removeView(wv)
            wv.stopLoading()
            wv.destroy()
        }
        webView = null
        initialized = false
    }
}

@Composable
fun rememberMediRxWebState(): MediRxWebState {
    val state = remember { MediRxWebState() }
    DisposableEffect(Unit) {
        onDispose {
            state.destroy()
        }
    }
    return state
}

private class MediRxPrintBridge(
    private val onPrintRequest: () -> Unit
) {
    @JavascriptInterface
    fun printPage() {
        onPrintRequest()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MediRxScreen(
    webState: MediRxWebState,
    onBackToLab: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val callback = webState.pendingFileCallback
        webState.pendingFileCallback = null
        if (uri != null) {
            callback?.onReceiveValue(arrayOf(uri))
        } else {
            callback?.onReceiveValue(null)
        }
    }

    val triggerPrint: () -> Unit = remember(context, webState) {
        {
            val wv = webState.webView
            if (wv != null) {
                wv.post {
                    runCatching {
                        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                        if (printManager != null) {
                            val jobName = "${webState.pageTitle.ifBlank { "MediRx" }}_${System.currentTimeMillis()}"
                            val adapter = wv.createPrintDocumentAdapter(jobName)
                            val attrs = PrintAttributes.Builder()
                                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                                .build()
                            printManager.print(jobName, adapter, attrs)
                        } else {
                            onShowMessage("Print service is not available on this device")
                        }
                    }.onFailure {
                        onShowMessage("Could not open print dialog: ${it.localizedMessage ?: "Unknown error"}")
                    }
                }
            }
        }
    }

    BackHandler(enabled = true) {
        if (!webState.goBack()) {
            onBackToLab()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Slim Utility Toolbar for MediRx WebView
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { webState.goBack() },
                        enabled = webState.canGoBack,
                        modifier = Modifier.testTag("medirx_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.medirx_back)
                        )
                    }
                    IconButton(
                        onClick = { webState.goForward() },
                        enabled = webState.canGoForward,
                        modifier = Modifier.testTag("medirx_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.medirx_forward)
                        )
                    }
                    IconButton(
                        onClick = { webState.goHome() },
                        modifier = Modifier.testTag("medirx_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = stringResource(R.string.medirx_home)
                        )
                    }
                    IconButton(
                        onClick = { webState.reload() },
                        modifier = Modifier.testTag("medirx_reload_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.medirx_reload)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilledTonalButton(
                        onClick = triggerPrint,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("medirx_print_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.medirx_print_pdf),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = { openExternalUrl(context, webState.webView?.url ?: MEDIRX_HOME_URL, onShowMessage) },
                        modifier = Modifier.testTag("medirx_open_browser_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.medirx_open_browser)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = webState.isLoading && webState.loadProgress in 1..99) {
            LinearProgressIndicator(
                progress = { webState.loadProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("medirx_webview"),
                factory = { ctx ->
                    val existing = webState.webView
                    if (existing != null) {
                        (existing.parent as? android.view.ViewGroup)?.removeView(existing)
                        existing
                    } else {
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.databaseEnabled = true
                            settings.allowFileAccess = false
                            settings.allowContentAccess = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                            addJavascriptInterface(
                                MediRxPrintBridge(onPrintRequest = triggerPrint),
                                "AndroidMediRxBridge"
                            )

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val url = request?.url?.toString().orEmpty()
                                    if (url.isBlank()) return false
                                    val lower = url.lowercase()
                                    val isExternalIntent = lower.startsWith("tel:") ||
                                        lower.startsWith("mailto:") ||
                                        lower.startsWith("whatsapp:") ||
                                        lower.startsWith("intent:") ||
                                        lower.startsWith("https://wa.me/") ||
                                        lower.startsWith("https://api.whatsapp.com/")
                                    if (isExternalIntent) {
                                        openExternalUrl(ctx, url, onShowMessage)
                                        return true
                                    }
                                    return false
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    webState.isLoading = true
                                    webState.errorMessage = null
                                    webState.canGoBack = view?.canGoBack() == true
                                    webState.canGoForward = view?.canGoForward() == true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    webState.isLoading = false
                                    webState.loadProgress = 100
                                    webState.canGoBack = view?.canGoBack() == true
                                    webState.canGoForward = view?.canGoForward() == true
                                    val title = view?.title?.trim().orEmpty()
                                    if (title.isNotEmpty() && !title.startsWith("http")) {
                                        webState.pageTitle = title
                                    }
                                    // Bridge window.print() inside MediRx directly to Android PrintManager
                                    view?.evaluateJavascript(
                                        """
                                        (function(){
                                          if (window.AndroidMediRxBridge && !window.__mediRxPrintPatched) {
                                            window.__mediRxPrintPatched = true;
                                            window.print = function() { window.AndroidMediRxBridge.printPage(); };
                                          }
                                        })();
                                        """.trimIndent(),
                                        null
                                    )
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        webState.isLoading = false
                                        webState.errorMessage = error?.description?.toString()
                                            ?.ifBlank { "Unable to reach MediRx" }
                                            ?: "Unable to reach MediRx"
                                    }
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    webState.loadProgress = newProgress
                                    webState.isLoading = newProgress < 100
                                }

                                override fun onShowFileChooser(
                                    webView: WebView?,
                                    filePathCallback: ValueCallback<Array<Uri>>?,
                                    fileChooserParams: FileChooserParams?
                                ): Boolean {
                                    webState.pendingFileCallback?.onReceiveValue(null)
                                    webState.pendingFileCallback = filePathCallback
                                    val accept = fileChooserParams?.acceptTypes
                                        ?.filter { it.isNotBlank() }
                                        ?.toTypedArray()
                                        ?.takeIf { it.isNotEmpty() }
                                        ?: arrayOf("*/*")
                                    return runCatching {
                                        filePickerLauncher.launch(accept)
                                        true
                                    }.getOrElse {
                                        webState.pendingFileCallback = null
                                        false
                                    }
                                }
                            }

                            setDownloadListener { url, _, _, _, _ ->
                                if (URLUtil.isNetworkUrl(url)) {
                                    openExternalUrl(ctx, url, onShowMessage)
                                } else {
                                    triggerPrint()
                                }
                            }

                            webState.webView = this
                            if (!webState.initialized) {
                                webState.initialized = true
                                loadUrl(MEDIRX_HOME_URL)
                            }
                        }
                    }
                },
                update = { wv ->
                    webState.canGoBack = wv.canGoBack()
                    webState.canGoForward = wv.canGoForward()
                }
            )

            // Offline / Load Error Overlay
            val err = webState.errorMessage
            if (err != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "MediRx Load Nahi Ho Paya",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Internet connection check karein aur dobara try karein.\n($err)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { webState.reload() },
                                modifier = Modifier.testTag("medirx_retry_button")
                            ) {
                                Text("Retry")
                            }
                            OutlinedButton(
                                onClick = { openExternalUrl(context, MEDIRX_HOME_URL, onShowMessage) }
                            ) {
                                Text("Open in Browser")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun openExternalUrl(context: Context, url: String, onError: (String) -> Unit) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure { err ->
        if (err is ActivityNotFoundException) {
            onError("No app found to open this link")
        } else {
            onError("Could not open link")
        }
    }
}
