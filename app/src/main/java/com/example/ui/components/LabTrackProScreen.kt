package com.example.ui.components

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sync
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.LABTRACK_ALLOWED_HOST
import com.example.model.LABTRACK_BRIDGE_INJECT_JS
import com.example.model.LABTRACK_PRO_HOME_URL
import com.example.model.LabTrackPatientEntry
import com.example.model.LabTrackPatientParser
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer

@Stable
class LabTrackWebState {
    var webView: WebView? = null
    var isLoading by mutableStateOf(true)
    var loadProgress by mutableIntStateOf(0)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var pageTitle by mutableStateOf("LabTrack Pro")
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
            wv.loadUrl(LABTRACK_PRO_HOME_URL)
        } else {
            wv.reload()
        }
    }

    fun goHome() {
        errorMessage = null
        webView?.loadUrl(LABTRACK_PRO_HOME_URL)
    }

    fun triggerPatientScan() {
        val wv = webView ?: return
        if (!isTrustedLabTrackUrl(wv.url)) return
        wv.evaluateJavascript(
            "if (typeof window.__cbcLabTrackScanAll === 'function') { window.__cbcLabTrackScanAll(); }",
            null
        )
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
fun rememberLabTrackWebState(): LabTrackWebState {
    val state = remember { LabTrackWebState() }
    DisposableEffect(Unit) {
        onDispose {
            state.destroy()
        }
    }
    return state
}

private fun isTrustedLabTrackUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
    return uri.scheme.equals("https", ignoreCase = true) &&
        uri.host.equals(LABTRACK_ALLOWED_HOST, ignoreCase = true)
}

private class LabTrackJsBridge(
    private val mainHandler: Handler,
    private val getCurrentUrl: () -> String?,
    private val onPrintRequest: () -> Unit,
    private val onPatientsCaptured: (List<LabTrackPatientEntry>, Boolean, Boolean) -> Unit
) {
    @JavascriptInterface
    fun printPage() {
        mainHandler.post {
            if (isTrustedLabTrackUrl(getCurrentUrl())) {
                onPrintRequest()
            }
        }
    }

    @JavascriptInterface
    fun onPatientCaptured(rawJson: String?) {
        val parsed = LabTrackPatientParser.parsePayload(rawJson)
        if (parsed.isEmpty()) return
        mainHandler.post {
            if (isTrustedLabTrackUrl(getCurrentUrl())) {
                onPatientsCaptured(parsed, true, false)
            }
        }
    }

    @JavascriptInterface
    fun onPatientsScanned(rawJson: String?) {
        val parsed = LabTrackPatientParser.parsePayload(rawJson)
        mainHandler.post {
            if (isTrustedLabTrackUrl(getCurrentUrl())) {
                onPatientsCaptured(parsed, false, true)
            }
        }
    }

    @JavascriptInterface
    fun onPatientsSeeded(rawJson: String?) {
        val parsed = LabTrackPatientParser.parsePayload(rawJson)
        if (parsed.isEmpty()) return
        mainHandler.post {
            if (isTrustedLabTrackUrl(getCurrentUrl())) {
                onPatientsCaptured(parsed, false, false)
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LabTrackProScreen(
    webState: LabTrackWebState,
    syncedPatients: List<LabTrackPatientEntry>,
    onPatientsReceived: (entries: List<LabTrackPatientEntry>, isLiveCapture: Boolean, isManualScan: Boolean) -> Unit,
    onOpenPatientInLab: (LabTrackPatientEntry) -> Unit,
    onBackToLab: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val latestOnPatientsReceived by rememberUpdatedState(onPatientsReceived)
    val latestOnShowMessage by rememberUpdatedState(onShowMessage)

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
                            val jobName = "${webState.pageTitle.ifBlank { "LabTrackPro" }}_${System.currentTimeMillis()}"
                            val adapter = wv.createPrintDocumentAdapter(jobName)
                            val attrs = PrintAttributes.Builder()
                                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                                .build()
                            printManager.print(jobName, adapter, attrs)
                        } else {
                            latestOnShowMessage("Print service is not available on this device")
                        }
                    }.onFailure {
                        latestOnShowMessage("Could not open print dialog: ${it.localizedMessage ?: "Unknown error"}")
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

    val pendingPatients = remember(syncedPatients) {
        syncedPatients.filter { !it.completedInLab }
    }
    val latestPending = pendingPatients.firstOrNull()

    Column(modifier = Modifier.fillMaxSize()) {
        // Slim Utility Toolbar with 1-Tap Sync to CBC Lab PDF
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
                        modifier = Modifier.testTag("labtrack_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.labtrack_back)
                        )
                    }
                    IconButton(
                        onClick = { webState.goForward() },
                        enabled = webState.canGoForward,
                        modifier = Modifier.testTag("labtrack_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.labtrack_forward)
                        )
                    }
                    IconButton(
                        onClick = { webState.goHome() },
                        modifier = Modifier.testTag("labtrack_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = stringResource(R.string.labtrack_home)
                        )
                    }
                    IconButton(
                        onClick = { webState.reload() },
                        modifier = Modifier.testTag("labtrack_reload_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.labtrack_reload)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilledTonalButton(
                        onClick = { webState.triggerPatientScan() },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("labtrack_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (pendingPatients.isNotEmpty()) {
                                "${stringResource(R.string.labtrack_sync_to_cbc)} (${pendingPatients.size})"
                            } else {
                                stringResource(R.string.labtrack_sync_to_cbc)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = {
                            openLabTrackExternalUrl(
                                context,
                                webState.webView?.url ?: LABTRACK_PRO_HOME_URL,
                                latestOnShowMessage
                            )
                        },
                        modifier = Modifier.testTag("labtrack_open_browser_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.labtrack_open_browser)
                        )
                    }
                }
            }
        }

        // Live Captured Patient Quick-Open Banner
        AnimatedVisibility(visible = latestPending != null) {
            if (latestPending != null) {
                Surface(
                    color = NormalTealContainer.copy(alpha = 0.85f),
                    border = BorderStroke(0.6.dp, NormalTeal.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAddAlt1,
                                contentDescription = null,
                                tint = NormalTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Synced: ${latestPending.patientName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NormalTeal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val detailParts = buildList {
                                    if (latestPending.age.isNotBlank()) add("${latestPending.age}Y/${latestPending.sex}")
                                    if (latestPending.referredBy.isNotBlank()) add(latestPending.referredBy)
                                    if (latestPending.testNames.isNotEmpty()) add(latestPending.testNames.take(3).joinToString(", "))
                                }.joinToString(" • ")
                                if (detailParts.isNotBlank()) {
                                    Text(
                                        text = detailParts,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onOpenPatientInLab(latestPending) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("labtrack_open_in_cbc_button")
                        ) {
                            Text(
                                text = "Open in CBC",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
                    .testTag("labtrack_webview"),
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
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

                            addJavascriptInterface(
                                LabTrackJsBridge(
                                    mainHandler = mainHandler,
                                    getCurrentUrl = { webState.webView?.url },
                                    onPrintRequest = triggerPrint,
                                    onPatientsCaptured = { entries, isLive, isManual ->
                                        latestOnPatientsReceived(entries, isLive, isManual)
                                    }
                                ),
                                "AndroidLabTrackBridge"
                            )

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val url = request?.url?.toString().orEmpty()
                                    if (url.isBlank()) return false
                                    val lower = url.lowercase()
                                    if (lower.startsWith("javascript:") || lower.startsWith("file:")) {
                                        return true
                                    }
                                    val isExternalIntent = lower.startsWith("tel:") ||
                                        lower.startsWith("mailto:") ||
                                        lower.startsWith("whatsapp:") ||
                                        lower.startsWith("https://wa.me/") ||
                                        lower.startsWith("https://api.whatsapp.com/")
                                    if (isExternalIntent) {
                                        openLabTrackExternalUrl(ctx, url, latestOnShowMessage)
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
                                    // Inject patient sync bridge strictly on trusted LabTrack Pro host
                                    if (isTrustedLabTrackUrl(url)) {
                                        view?.evaluateJavascript(LABTRACK_BRIDGE_INJECT_JS, null)
                                    }
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        webState.isLoading = false
                                        webState.errorMessage = error?.description?.toString()
                                            ?.ifBlank { "Unable to reach LabTrack Pro" }
                                            ?: "Unable to reach LabTrack Pro"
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
                                    openLabTrackExternalUrl(ctx, url, latestOnShowMessage)
                                } else {
                                    triggerPrint()
                                }
                            }

                            webState.webView = this
                            if (!webState.initialized) {
                                webState.initialized = true
                                loadUrl(LABTRACK_PRO_HOME_URL)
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
                            text = "LabTrack Pro Load Nahi Ho Paya",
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
                                modifier = Modifier.testTag("labtrack_retry_button")
                            ) {
                                Text("Retry")
                            }
                            OutlinedButton(
                                onClick = {
                                    openLabTrackExternalUrl(context, LABTRACK_PRO_HOME_URL, latestOnShowMessage)
                                }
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

private fun openLabTrackExternalUrl(context: Context, url: String, onError: (String) -> Unit) {
    val parsed = runCatching { Uri.parse(url) }.getOrNull()
    val scheme = parsed?.scheme?.lowercase().orEmpty()
    if (scheme !in setOf("https", "http", "tel", "mailto", "whatsapp")) {
        onError("Blocked unsupported link")
        return
    }
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, parsed).apply {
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
