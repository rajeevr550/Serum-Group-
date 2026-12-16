package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.LabPreferencesRepository
import com.example.data.LabReportsRepository
import com.example.ui.AppTab
import com.example.ui.CbcViewModel
import com.example.ui.components.AuthScreen
import com.example.ui.components.BillEditorDialog
import com.example.ui.components.FullReportEditorDialog
import com.example.ui.components.LabEntryScreen
import com.example.ui.components.LabSettingsScreen
import com.example.ui.components.LabTrackProScreen
import com.example.ui.components.MediRxScreen
import com.example.ui.components.PdfPreviewScreen
import com.example.ui.components.ReportsRegisterScreen
import com.example.ui.components.rememberLabTrackWebState
import com.example.ui.components.rememberMediRxWebState
import com.example.ui.theme.CbcReportTheme
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CbcReportTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot(authOverride: FirebaseAuth? = null) {
    val context = LocalContext.current
    val auth: FirebaseAuth? = remember(authOverride, context) {
        authOverride ?: runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                Firebase.auth
            } else {
                null
            }
        }.getOrNull()
    }

    if (auth == null) {
        // Safe fallback when APK was built without google-services.json: opens immediately in Local PDF Mode
        AuthenticatedLabApp(user = null)
        return
    }

    val authFlow = remember(auth) { auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener drives transition automatically */ })
    } else {
        key(user.uid) {
            AuthenticatedLabApp(user = user)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthenticatedLabApp(user: FirebaseUser?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CbcViewModel = viewModel(
        key = user?.uid ?: "local_offline_lab",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val reportsRepo = if (user != null) {
                    runCatching {
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        LabReportsRepository(db)
                    }.getOrNull()
                } else {
                    null
                }
                CbcViewModel(
                    appContext = app.applicationContext,
                    preferencesRepository = LabPreferencesRepository(app.applicationContext),
                    reportsRepository = reportsRepo,
                    currentUserId = user?.uid.orEmpty(),
                    currentUserName = user?.displayName.orEmpty(),
                    currentUserEmail = user?.email.orEmpty()
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val mediRxWebState = rememberMediRxWebState()
    val labTrackWebState = rememberLabTrackWebState()

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    BackHandler(
        enabled = uiState.selectedTab != AppTab.ENTRY &&
            uiState.selectedTab != AppTab.MEDIRX &&
            uiState.selectedTab != AppTab.LABTRACK
    ) {
        viewModel.selectTab(AppTab.ENTRY)
    }

    val navItems = listOf(
        Triple(
            AppTab.ENTRY,
            stringResource(R.string.tab_entry_short),
            Icons.Filled.EditNote to Icons.Outlined.EditNote
        ),
        Triple(
            AppTab.REPORTS,
            stringResource(R.string.tab_reports),
            Icons.AutoMirrored.Filled.Assignment to Icons.AutoMirrored.Outlined.Assignment
        ),
        Triple(
            AppTab.PREVIEW,
            stringResource(R.string.tab_preview_short),
            Icons.Filled.PictureAsPdf to Icons.Outlined.PictureAsPdf
        ),
        Triple(
            AppTab.LABTRACK,
            stringResource(R.string.tab_labtrack),
            Icons.Filled.Biotech to Icons.Outlined.Biotech
        ),
        Triple(
            AppTab.MEDIRX,
            stringResource(R.string.tab_medirx),
            Icons.Filled.Medication to Icons.Outlined.Medication
        ),
        Triple(
            AppTab.LAB_SETTINGS,
            stringResource(R.string.tab_lab_setup_short),
            Icons.Filled.Badge to Icons.Outlined.Badge
        )
    )

    val reportsBadgeCount = uiState.allLabReports.size
    val labTrackPendingCount = uiState.labTrackPatients.count { !it.completedInLab }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = when (uiState.selectedTab) {
                                    AppTab.ENTRY -> uiState.labProfile.labName
                                    AppTab.REPORTS -> stringResource(R.string.tab_reports)
                                    AppTab.PREVIEW -> stringResource(R.string.tab_preview)
                                    AppTab.LABTRACK -> stringResource(R.string.tab_labtrack_full)
                                    AppTab.MEDIRX -> stringResource(R.string.tab_medirx)
                                    AppTab.LAB_SETTINGS -> stringResource(R.string.tab_lab_setup)
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = when (uiState.selectedTab) {
                                AppTab.ENTRY -> uiState.labProfile.centreSubtitle.ifBlank { "Pathology Report Entry" }
                                AppTab.REPORTS -> "${uiState.todayReportsCount} Today • ${uiState.allLabReports.size} Total"
                                AppTab.PREVIEW -> "Instant A4 Vector PDF"
                                AppTab.LABTRACK -> labTrackWebState.pageTitle.ifBlank { "LabTrack Pro • Auto-Sync to CBC Lab" }
                                AppTab.MEDIRX -> mediRxWebState.pageTitle.ifBlank { "MediRx Prescription & Pharmacy" }
                                AppTab.LAB_SETTINGS -> uiState.activeLab?.id?.let { "Lab Code: $it" } ?: "Lab & Sync Settings"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        // Compact Live Sync Status Pill
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (uiState.isSyncingReport) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                NormalTealContainer
                            },
                            border = BorderStroke(
                                0.6.dp,
                                if (uiState.isSyncingReport) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                } else {
                                    NormalTeal.copy(alpha = 0.25f)
                                }
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                if (uiState.isSyncingReport) {
                                    CircularProgressIndicator(
                                        strokeWidth = 1.6.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Syncing",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(NormalTeal)
                                    )
                                    Text(
                                        text = if (user != null) "Live" else "Local",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NormalTeal
                                    )
                                }
                            }
                        }

                        if (uiState.selectedTab == AppTab.REPORTS || uiState.selectedTab == AppTab.PREVIEW) {
                            Spacer(modifier = Modifier.width(6.dp))
                            FilledTonalIconButton(
                                onClick = {
                                    viewModel.clearValues()
                                    viewModel.selectTab(AppTab.ENTRY)
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("quick_new_report_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "New Report"
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 2.dp
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = uiState.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    NavTabIcon(
                                        tab = tab,
                                        selected = selected,
                                        icons = icons,
                                        label = label,
                                        reportsCount = reportsBadgeCount,
                                        labTrackPendingCount = labTrackPendingCount
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = uiState.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    NavTabIcon(
                                        tab = tab,
                                        selected = selected,
                                        icons = icons,
                                        label = label,
                                        reportsCount = reportsBadgeCount,
                                        labTrackPendingCount = labTrackPendingCount
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = uiState.selectedTab,
                        transitionSpec = {
                            (fadeIn(tween(150)) + slideInVertically(tween(150)) { it / 45 })
                                .togetherWith(fadeOut(tween(110)))
                        },
                        label = "tab_content"
                    ) { targetTab ->
                        when (targetTab) {
                            AppTab.ENTRY -> LabEntryScreen(
                                input = uiState.reportInput,
                                selectedPanel = uiState.selectedPanel,
                                autoCalcEnabled = uiState.autoCalcEnabled,
                                reportInHindi = uiState.labProfile.reportInHindi,
                                isGeneratingPdf = uiState.isGeneratingPdf,
                                editingReportId = uiState.editingReportId,
                                doctorSuggestions = uiState.doctorSuggestions,
                                matchingPatientHistory = uiState.matchingPatientHistory,
                                labTrackPatients = uiState.labTrackPatients,
                                activeLabTrackPatientId = uiState.activeLabTrackPatientId,
                                activeLabTrackPanels = uiState.activeLabTrackPanels,
                                activeLabTrackTestNames = uiState.activeLabTrackTestNames,
                                panelRates = uiState.labProfile.resolvedPanelRates(),
                                onSelectPanel = viewModel::selectPanel,
                                onUpdatePatientInfo = viewModel::updatePatientInfo,
                                onUpdateTestValue = viewModel::updateTestValue,
                                onApplyTemplatePreset = viewModel::applyTemplatePreset,
                                onUpdatePatientPhone = viewModel::updatePatientPhone,
                                onUpdateRemarks = viewModel::updateRemarks,
                                onAddCustomTest = viewModel::addCustomTest,
                                onRemoveCustomTest = viewModel::removeCustomTest,
                                onApplyPackage = viewModel::applyLabPackage,
                                onClearPackage = viewModel::clearLabPackage,
                                onApplyPreviousPatientDetails = viewModel::applyPreviousPatientDetails,
                                onApplyLabTrackPatient = { entry -> viewModel.applyLabTrackPatient(entry, switchToEntry = false) },
                                onDismissLabTrackPatient = viewModel::dismissLabTrackPatient,
                                onOpenLabTrackTab = { viewModel.selectTab(AppTab.LABTRACK) },
                                onUpdateReportStatus = viewModel::updateReportStatus,
                                onUpdateBillingInfo = viewModel::updateBillingInfo,
                                onAutoCalculateBill = viewModel::applyAutoRateTotal,
                                onGenerateBillPdf = { viewModel.generateBillReceiptPdf() },
                                onOpenBillEditor = { viewModel.openBillEditor() },
                                onToggleAutoCalc = viewModel::toggleAutoCalculate,
                                onToggleReportInHindi = viewModel::toggleReportInHindi,
                                onAutoCalcIndices = viewModel::autoCalculateIndices,
                                onAutoPatientCode = viewModel::generateNextPatientCode,
                                onLoadSample = viewModel::loadSampleForCurrentPanel,
                                onClear = viewModel::clearValues,
                                onGeneratePdf = { viewModel.generatePdf(switchToPreview = true, saveToCloud = true) }
                            )

                            AppTab.REPORTS -> ReportsRegisterScreen(
                                activeLab = uiState.activeLab,
                                allReportsCount = uiState.allLabReports.size,
                                todayReportsCount = uiState.todayReportsCount,
                                todayCashCollection = uiState.todayCashCollection,
                                todayDueAmount = uiState.todayDueAmount,
                                isSyncingReport = uiState.isSyncingReport,
                                filteredReports = uiState.filteredReports,
                                doctorSummaries = uiState.doctorSummaries,
                                isLoading = uiState.isLoadingReports,
                                errorMessage = uiState.reportsError,
                                searchQuery = uiState.searchQuery,
                                statusFilter = uiState.statusFilter,
                                viewMode = uiState.reportsViewMode,
                                datePreset = uiState.dateFilterPreset,
                                periodLabel = uiState.periodLabel,
                                selectedDoctorKey = uiState.selectedDoctorKey,
                                selectedDoctorDisplayName = uiState.selectedDoctorDisplayName,
                                isGeneratingPdf = uiState.isGeneratingPdf,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectStatusFilter = viewModel::selectStatusFilter,
                                onViewModeChange = viewModel::selectReportsViewMode,
                                onSelectDatePreset = viewModel::selectDateFilterPreset,
                                onSelectSingleDateIso = viewModel::selectSingleDateIso,
                                onSelectDateRangeIso = viewModel::selectDateRangeIso,
                                onSelectDoctorFilter = viewModel::selectDoctorFilter,
                                onOpenReportPdf = viewModel::openSavedReportPdf,
                                onOpenReportBillPdf = { report ->
                                    viewModel.generateBillReceiptPdf(report.toCbcReportInput(), report.id)
                                },
                                onEditReportBill = { report ->
                                    viewModel.openBillEditor(
                                        inputOverride = report.toCbcReportInput(),
                                        savedReportId = report.id,
                                        reopenBillPdfOnSave = false
                                    )
                                },
                                onShareReportSummary = { report ->
                                    viewModel.shareReportSummaryOnWhatsApp(report)
                                },
                                onCycleReportStatus = viewModel::quickCycleSavedReportStatus,
                                onEditReport = viewModel::editSavedReport,
                                onDeleteReport = viewModel::deleteSavedReport,
                                onExportDateWisePdf = viewModel::exportDateWiseRegisterPdf,
                                onExportDoctorWisePdf = viewModel::exportDoctorWiseRegisterPdf,
                                onExportAllDoctorsPdf = viewModel::exportAllDoctorsSummaryPdf,
                                onExportMonthlyReferralPdf = viewModel::exportMonthlyDoctorReferralPdf,
                                onCopiedLabCode = viewModel::notifyCopiedLabCode
                            )

                            AppTab.PREVIEW -> PdfPreviewScreen(
                                pdfFile = uiState.generatedPdfFile,
                                previewPages = uiState.previewPages,
                                showHeader = uiState.labProfile.showHeader,
                                showFooter = uiState.labProfile.showFooter,
                                showSignature = uiState.labProfile.showSignature,
                                reportInHindi = uiState.labProfile.reportInHindi,
                                headerOffsetMm = uiState.labProfile.headerOffsetMm,
                                isGeneratingPdf = uiState.isGeneratingPdf,
                                isSyncingReport = uiState.isSyncingReport,
                                onToggleShowHeader = viewModel::toggleShowHeader,
                                onToggleShowFooter = viewModel::toggleShowFooter,
                                onToggleShowSignature = viewModel::toggleShowSignature,
                                onToggleReportInHindi = viewModel::toggleReportInHindi,
                                onAdjustHeaderOffset = viewModel::adjustHeaderOffset,
                                onOpenFullReportEditor = when (uiState.previewTarget) {
                                    is com.example.ui.PreviewTarget.CurrentPatientForm,
                                    is com.example.ui.PreviewTarget.SavedPatient -> ({ viewModel.openFullReportEditor() })
                                    else -> null
                                },
                                onEditBill = when (uiState.previewTarget) {
                                    is com.example.ui.PreviewTarget.CurrentPatientForm,
                                    is com.example.ui.PreviewTarget.SavedPatient,
                                    is com.example.ui.PreviewTarget.PatientBillReceipt -> ({ viewModel.openCurrentPreviewBillEditor() })
                                    else -> null
                                },
                                onBackToEntry = { viewModel.selectTab(AppTab.ENTRY) },
                                onGenerateSampleAndPreview = {
                                    viewModel.loadSampleForCurrentPanel()
                                    viewModel.generatePdf(switchToPreview = true, saveToCloud = true)
                                },
                                onSaveToUri = viewModel::savePdfToUri,
                                onSharePdf = viewModel::shareCurrentPdf,
                                onShareWhatsApp = viewModel::shareCurrentPdfOnWhatsApp,
                                onShareWhatsAppSummary = { viewModel.shareCurrentSummaryOnWhatsApp() },
                                onOpenBillReceipt = when (val target = uiState.previewTarget) {
                                    is com.example.ui.PreviewTarget.CurrentPatientForm -> ({ viewModel.generateBillReceiptPdf() })
                                    is com.example.ui.PreviewTarget.SavedPatient -> ({ viewModel.generateBillReceiptPdf(target.report.toCbcReportInput(), target.report.id) })
                                    else -> null
                                }
                            )

                            AppTab.LABTRACK -> LabTrackProScreen(
                                webState = labTrackWebState,
                                syncedPatients = uiState.labTrackPatients,
                                onPatientsReceived = viewModel::onLabTrackPatientsReceived,
                                onOpenPatientInLab = { entry -> viewModel.applyLabTrackPatient(entry, switchToEntry = true) },
                                onBackToLab = { viewModel.selectTab(AppTab.ENTRY) },
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )

                            AppTab.MEDIRX -> MediRxScreen(
                                webState = mediRxWebState,
                                onBackToLab = { viewModel.selectTab(AppTab.ENTRY) },
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )

                            AppTab.LAB_SETTINGS -> LabSettingsScreen(
                                labProfile = uiState.labProfile,
                                userDisplayName = uiState.userDisplayName,
                                userEmail = uiState.userEmail,
                                activeLab = uiState.activeLab,
                                userLabs = uiState.userLabs,
                                isJoiningLab = uiState.isJoiningLab,
                                onJoinLabCode = viewModel::joinLabByCode,
                                onSwitchLab = viewModel::switchActiveLab,
                                onCopiedLabCode = viewModel::notifyCopiedLabCode,
                                onSignOut = {
                                    if (user != null) {
                                        signOutUser(credentialManager, scope)
                                    }
                                },
                                onSaveProfile = viewModel::saveLabProfile,
                                onResetProfile = viewModel::resetLabProfile,
                                onPickLogo = viewModel::saveLogoImage,
                                onClearLogo = viewModel::clearLogoImage,
                                onPickSignature = viewModel::saveSignatureImage,
                                onClearSignature = viewModel::clearSignatureImage,
                                onSavePanelRates = viewModel::savePanelRates,
                                onResetPanelRates = viewModel::resetPanelRates
                            )
                        }
                    }
                }
            }
        }
    }

    val billTarget = uiState.billEditorTarget
    if (billTarget != null) {
        BillEditorDialog(
            input = billTarget.input,
            panelRates = uiState.labProfile.resolvedPanelRates(),
            onDismiss = viewModel::closeBillEditor,
            onSaveBill = viewModel::saveEditedBill
        )
    }

    val reportTarget = uiState.reportEditorTarget
    if (reportTarget != null) {
        FullReportEditorDialog(
            input = reportTarget.input,
            profile = uiState.labProfile,
            onDismiss = viewModel::closeFullReportEditor,
            onApplyEdits = viewModel::saveFullReportEdits
        )
    }
}

@Composable
private fun NavTabIcon(
    tab: AppTab,
    selected: Boolean,
    icons: Pair<androidx.compose.ui.graphics.vector.ImageVector, androidx.compose.ui.graphics.vector.ImageVector>,
    label: String,
    reportsCount: Int,
    labTrackPendingCount: Int = 0
) {
    val badgeCount = when (tab) {
        AppTab.REPORTS -> reportsCount
        AppTab.LABTRACK -> labTrackPendingCount
        else -> 0
    }
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = if (tab == AppTab.LABTRACK) NormalTeal else MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(if (badgeCount > 99) "99+" else badgeCount.toString())
                }
            }
        ) {
            Icon(
                imageVector = if (selected) icons.first else icons.second,
                contentDescription = label
            )
        }
    } else {
        Icon(
            imageVector = if (selected) icons.first else icons.second,
            contentDescription = label
        )
    }
}
