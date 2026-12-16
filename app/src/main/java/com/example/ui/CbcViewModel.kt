package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LabImageStorage
import com.example.data.LabPreferencesRepository
import com.example.data.LabReportsRepository
import com.example.model.BillLineItem
import com.example.model.BillMetaInfo
import com.example.model.CbcCalculator
import com.example.model.CbcReportInput
import com.example.model.DateFilterPreset
import com.example.model.DoctorReportSummary
import com.example.model.LabPackagePreset
import com.example.model.LabProfile
import com.example.model.LabRateListDefaults
import com.example.model.LabTrackPatientEntry
import com.example.model.LabWorkspaceDoc
import com.example.model.PatientHistoryMatcher
import com.example.model.ReportBillingInfo
import com.example.model.ReportExtrasCodec
import com.example.model.ReportQueryHelper
import com.example.model.ReportStatus
import com.example.model.ReportsViewMode
import com.example.model.SyncedLabReport
import com.example.model.TestPanelId
import com.example.model.defaultMuPatientCode
import com.example.model.todayDateString
import com.example.pdf.BillReceiptPdfGenerator
import com.example.pdf.CbcPdfGenerator
import com.example.pdf.PdfActionsHelper
import com.example.pdf.RegisterPdfGenerator
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppTab {
    ENTRY,
    REPORTS,
    PREVIEW,
    LABTRACK,
    MEDIRX,
    LAB_SETTINGS
}

sealed interface PreviewTarget {
    data object CurrentPatientForm : PreviewTarget
    data class SavedPatient(val report: SyncedLabReport) : PreviewTarget
    data class PatientBillReceipt(
        val input: CbcReportInput,
        val savedReportId: String? = null
    ) : PreviewTarget
    data class DateWiseRegister(val periodLabel: String, val reports: List<SyncedLabReport>) : PreviewTarget
    data class DoctorWiseRegister(
        val doctorName: String,
        val periodLabel: String,
        val reports: List<SyncedLabReport>
    ) : PreviewTarget
    data class AllDoctorsRegister(
        val periodLabel: String,
        val summaries: List<DoctorReportSummary>
    ) : PreviewTarget
    data class MonthlyDoctorReferral(
        val periodLabel: String,
        val summaries: List<DoctorReportSummary>
    ) : PreviewTarget
}

data class BillEditorTarget(
    val input: CbcReportInput,
    val savedReportId: String? = null,
    val reopenBillPdfOnSave: Boolean = false
)

data class ReportEditorTarget(
    val input: CbcReportInput,
    val savedReportId: String? = null
)

data class CbcUiState(
    val selectedTab: AppTab = AppTab.ENTRY,
    val selectedPanel: TestPanelId = TestPanelId.CBC,
    val reportInput: CbcReportInput = CbcReportInput(),
    val editingReportId: String? = null,
    val labProfile: LabProfile = LabProfile(),
    val autoCalcEnabled: Boolean = true,
    val generatedPdfFile: File? = null,
    val previewPages: List<Bitmap> = emptyList(),
    val previewTarget: PreviewTarget = PreviewTarget.CurrentPatientForm,
    val isGeneratingPdf: Boolean = false,
    val isSyncingReport: Boolean = false,
    val snackbarMessage: String? = null,
    // Cloud Sync & Register State (precomputed derived lists for 60fps UI)
    val userDisplayName: String = "",
    val userEmail: String = "",
    val activeLab: LabWorkspaceDoc? = null,
    val userLabs: List<LabWorkspaceDoc> = emptyList(),
    val allLabReports: List<SyncedLabReport> = emptyList(),
    val todayReportsCount: Int = 0,
    val todayCashCollection: Int = 0,
    val todayDueAmount: Int = 0,
    val filteredReports: List<SyncedLabReport> = emptyList(),
    val doctorSummaries: List<DoctorReportSummary> = emptyList(),
    val doctorSuggestions: List<String> = emptyList(),
    val matchingPatientHistory: List<SyncedLabReport> = emptyList(),
    val periodLabel: String = "All Dates",
    val isLoadingReports: Boolean = true,
    val isJoiningLab: Boolean = false,
    val reportsError: String? = null,
    val searchQuery: String = "",
    val statusFilter: ReportStatus? = null,
    val reportsViewMode: ReportsViewMode = ReportsViewMode.DATE_WISE,
    val dateFilterPreset: DateFilterPreset = DateFilterPreset.ALL,
    val singleDateIso: String = ReportQueryHelper.todayIsoDate(),
    val rangeStartIso: String = ReportQueryHelper.todayIsoDate(),
    val rangeEndIso: String = ReportQueryHelper.todayIsoDate(),
    val selectedDoctorKey: String? = null,
    val selectedDoctorDisplayName: String? = null,
    // LabTrack Pro live synced patient entries
    val labTrackPatients: List<LabTrackPatientEntry> = emptyList(),
    val activeLabTrackPatientId: String? = null,
    val activeLabTrackPanels: List<TestPanelId> = emptyList(),
    val activeLabTrackTestNames: List<String> = emptyList(),
    // Modal Editors
    val billEditorTarget: BillEditorTarget? = null,
    val reportEditorTarget: ReportEditorTarget? = null
)

class CbcViewModel(
    private val appContext: Context,
    private val preferencesRepository: LabPreferencesRepository,
    private val reportsRepository: LabReportsRepository?,
    private val currentUserId: String,
    currentUserName: String,
    currentUserEmail: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CbcUiState(
            userDisplayName = currentUserName,
            userEmail = currentUserEmail
        )
    )
    val uiState: StateFlow<CbcUiState> = _uiState.asStateFlow()

    private var activeLabIdFromUserDoc: String? = null
    private var latestRawReports: List<SyncedLabReport> = emptyList()
    private var latestLabs: List<LabWorkspaceDoc> = emptyList()
    private var previewRenderJob: Job? = null
    private var lastAutoGeneratedCode: String = defaultMuPatientCode()
    private val localMuHighWaterByIso: MutableMap<String, Int> = mutableMapOf()

    private fun activeDateDisplay(input: CbcReportInput): String {
        return input.receivedOn.ifBlank { input.reportedOn.ifBlank { todayDateString() } }
    }

    private fun computeNextMuCode(
        reports: List<SyncedLabReport>,
        targetDateDisplay: String = todayDateString()
    ): String {
        val targetIso = ReportQueryHelper.parseDisplayDateToIso(targetDateDisplay)
        val localHigh = localMuHighWaterByIso[targetIso] ?: 0
        return ReportQueryHelper.nextMuPatientCode(
            existingReports = reports,
            targetDateDisplay = targetDateDisplay,
            localHighWater = localHigh
        )
    }

    init {
        viewModelScope.launch {
            preferencesRepository.labProfileFlow.collect { profile ->
                _uiState.update { it.copy(labProfile = profile) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.autoCalcEnabledFlow.collect { enabled ->
                _uiState.update { it.copy(autoCalcEnabled = enabled) }
            }
        }

        if (currentUserId.isNotBlank() && reportsRepository != null) {
            initializeWorkspaceAndSync(currentUserName, reportsRepository)
        } else {
            _uiState.update {
                it.copy(
                    isLoadingReports = false,
                    reportsError = if (reportsRepository == null) {
                        "Local PDF Mode: 3-device cloud sync ke liye GitHub Secrets mein GOOGLE_SERVICES_JSON add karke APK rebuild karein."
                    } else null
                )
            }
        }
    }

    private fun initializeWorkspaceAndSync(displayName: String, repo: LabReportsRepository) {
        viewModelScope.launch {
            val ready = repo.ensureWorkspaceReady(
                displayName = displayName,
                defaultLabName = _uiState.value.labProfile.labName
            )
            ready.onSuccess { lab ->
                activeLabIdFromUserDoc = lab.id
                _uiState.update { it.copy(activeLab = lab, reportsError = null) }
                recomputeScopedReports()
            }.onFailure { err ->
                Log.w(TAG, "Workspace setup failed", err)
                _uiState.update {
                    it.copy(
                        isLoadingReports = false,
                        reportsError = err.localizedMessage ?: "Failed to connect to cloud sync"
                    )
                }
            }
        }

        viewModelScope.launch {
            repo.observeUserWorkspace(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing user workspace", firestoreError ?: error)
                }
                .collect { userDoc ->
                    if (userDoc != null && userDoc.activeLabId.isNotBlank()) {
                        activeLabIdFromUserDoc = userDoc.activeLabId
                        recomputeScopedReports()
                    }
                }
        }

        viewModelScope.launch {
            repo.observeUserLabs(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Error observing labs", root)
                    _uiState.update {
                        it.copy(reportsError = root.localizedMessage ?: "Failed to sync lab workspace")
                    }
                }
                .collect { labs ->
                    latestLabs = labs
                    recomputeScopedReports()
                    maybeBackfillMembers()
                }
        }

        viewModelScope.launch {
            repo.observeReports(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Error observing lab reports", root)
                    _uiState.update {
                        it.copy(
                            isLoadingReports = false,
                            reportsError = root.localizedMessage ?: "Failed to sync reports"
                        )
                    }
                }
                .collect { reports ->
                    latestRawReports = reports
                    _uiState.update { it.copy(isLoadingReports = false, reportsError = null) }
                    recomputeScopedReports()
                    maybeBackfillMembers()
                }
        }
    }

    private fun recomputeScopedReports() {
        val state = _uiState.value
        val currentActiveId = activeLabIdFromUserDoc ?: state.activeLab?.id
        val resolvedLab = latestLabs.firstOrNull { it.id == currentActiveId }
            ?: latestLabs.firstOrNull()
            ?: state.activeLab
        val targetLabId = resolvedLab?.id
        val scopedReports = if (targetLabId != null) {
            latestRawReports.filter { it.labId == targetLabId }
        } else {
            latestRawReports
        }
        val todayIso = ReportQueryHelper.todayIsoDate()
        val todayReports = scopedReports.filter { it.reportDateIso == todayIso }
        val todayCount = todayReports.size
        val todayCash = todayReports.sumOf { ReportExtrasCodec.getBilling(it.values).cleanPaid }
        val todayDue = todayReports.sumOf { ReportExtrasCodec.getBilling(it.values).dueAmount }
        val suggestions = ReportQueryHelper.distinctDoctorSuggestions(scopedReports)

        _uiState.update { s ->
            val nextAutoCode = computeNextMuCode(scopedReports, activeDateDisplay(s.reportInput))
            val shouldRefreshAutoCode = s.editingReportId == null && (
                s.reportInput.patientCode.isBlank() ||
                    s.reportInput.patientCode == lastAutoGeneratedCode
                )
            val updatedInput = if (shouldRefreshAutoCode) {
                lastAutoGeneratedCode = nextAutoCode
                s.reportInput.copy(patientCode = nextAutoCode)
            } else {
                s.reportInput
            }
            val historyMatches = PatientHistoryMatcher.findMatchingReports(
                allReports = scopedReports,
                patientName = updatedInput.patientName,
                patientPhone = updatedInput.patientPhone,
                excludeReportId = s.editingReportId
            )
            applyDerivedFilters(
                s.copy(
                    reportInput = updatedInput,
                    activeLab = resolvedLab,
                    userLabs = latestLabs,
                    allLabReports = scopedReports,
                    todayReportsCount = todayCount,
                    todayCashCollection = todayCash,
                    todayDueAmount = todayDue,
                    doctorSuggestions = suggestions,
                    matchingPatientHistory = historyMatches
                )
            )
        }
    }

    private fun applyDerivedFilters(state: CbcUiState): CbcUiState {
        val (start, end) = ReportQueryHelper.resolveDateRange(
            preset = state.dateFilterPreset,
            singleDateIso = state.singleDateIso,
            rangeStartIso = state.rangeStartIso,
            rangeEndIso = state.rangeEndIso
        )
        val period = ReportQueryHelper.describePeriod(state.dateFilterPreset, start, end)
        val filtered = ReportQueryHelper.filterReports(
            reports = state.allLabReports,
            searchQuery = state.searchQuery,
            selectedDoctorKey = state.selectedDoctorKey,
            startDateIso = start,
            endDateIso = end,
            statusFilter = state.statusFilter
        )
        val doctorSource = ReportQueryHelper.filterReports(
            reports = state.allLabReports,
            searchQuery = state.searchQuery,
            selectedDoctorKey = null,
            startDateIso = start,
            endDateIso = end,
            statusFilter = state.statusFilter
        )
        val doctors = ReportQueryHelper.groupByDoctor(doctorSource)
        return state.copy(
            periodLabel = period,
            filteredReports = filtered,
            doctorSummaries = doctors
        )
    }

    private fun recomputeHistory(state: CbcUiState): CbcUiState {
        val matches = PatientHistoryMatcher.findMatchingReports(
            allReports = state.allLabReports,
            patientName = state.reportInput.patientName,
            patientPhone = state.reportInput.patientPhone,
            excludeReportId = state.editingReportId
        )
        return state.copy(matchingPatientHistory = matches)
    }

    private fun maybeBackfillMembers() {
        val repo = reportsRepository ?: return
        val lab = _uiState.value.activeLab ?: return
        if (lab.memberUids.size <= 1) return
        val needsSync = latestRawReports.any { r ->
            r.labId == lab.id && !r.memberUids.containsAll(lab.memberUids)
        }
        if (needsSync) {
            viewModelScope.launch {
                repo.syncMembersToExistingReports(lab, latestRawReports)
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectPanel(panelId: TestPanelId) {
        _uiState.update { it.copy(selectedPanel = panelId) }
    }

    fun updatePatientInfo(transform: (CbcReportInput) -> CbcReportInput) {
        _uiState.update { state ->
            val oldInput = state.reportInput
            val nextInput = transform(oldInput)
            val dateChanged = nextInput.receivedOn != oldInput.receivedOn
            val userEditedCode = nextInput.patientCode != oldInput.patientCode
            val resolvedInput = if (
                dateChanged &&
                !userEditedCode &&
                state.editingReportId == null &&
                (oldInput.patientCode.isBlank() || oldInput.patientCode == lastAutoGeneratedCode) &&
                ReportQueryHelper.parseDisplayDateToIso(nextInput.receivedOn, fallbackIso = "").isNotEmpty()
            ) {
                val updatedAuto = computeNextMuCode(state.allLabReports, nextInput.receivedOn)
                lastAutoGeneratedCode = updatedAuto
                nextInput.copy(patientCode = updatedAuto)
            } else {
                nextInput
            }
            recomputeHistory(state.copy(reportInput = resolvedInput))
        }
    }

    fun generateNextPatientCode() {
        val state = _uiState.value
        val code = computeNextMuCode(state.allLabReports, activeDateDisplay(state.reportInput))
        lastAutoGeneratedCode = code
        _uiState.update {
            it.copy(reportInput = it.reportInput.copy(patientCode = code))
        }
    }

    fun updateTestValue(testId: String, newValue: String) {
        _uiState.update { state ->
            val nextMap = state.reportInput.values.toMutableMap()
            if (newValue.isEmpty()) {
                nextMap.remove(testId)
            } else {
                nextMap[testId] = newValue
            }
            val finalMap = if (state.autoCalcEnabled) {
                CbcCalculator.applyAutoCalculations(nextMap, changedId = testId)
            } else {
                nextMap
            }
            state.copy(reportInput = state.reportInput.copy(values = finalMap))
        }
    }

    fun applyTemplatePreset(
        clearKeys: List<String>,
        presetValues: Map<String, String>,
        toastMessage: String
    ) {
        _uiState.update { state ->
            val nextMap = state.reportInput.values.toMutableMap()
            clearKeys.forEach { nextMap.remove(it) }
            presetValues.forEach { (k, v) ->
                if (v.isBlank()) nextMap.remove(k) else nextMap[k] = v
            }
            val finalMap = if (state.autoCalcEnabled) {
                CbcCalculator.applyAutoCalculations(nextMap, changedId = null)
            } else {
                nextMap
            }
            state.copy(
                reportInput = state.reportInput.copy(values = finalMap),
                snackbarMessage = toastMessage
            )
        }
    }

    fun updatePatientPhone(phone: String) {
        _uiState.update { state ->
            val updated = ReportExtrasCodec.withPatientPhone(state.reportInput.values, phone)
            recomputeHistory(state.copy(reportInput = state.reportInput.copy(values = updated)))
        }
    }

    fun updateRemarks(remarks: String) {
        _uiState.update { state ->
            val updated = ReportExtrasCodec.withRemarks(state.reportInput.values, remarks)
            state.copy(reportInput = state.reportInput.copy(values = updated))
        }
    }

    fun applyLabPackage(pkg: LabPackagePreset) {
        _uiState.update { state ->
            var updatedValues = ReportExtrasCodec.withPackageId(state.reportInput.values, pkg.id)
            val currentBill = ReportExtrasCodec.getBilling(updatedValues)
            val nextBill = currentBill.copy(
                totalAmount = pkg.packageRate,
                paidAmount = if (currentBill.paidAmount == 0) pkg.packageRate else currentBill.paidAmount
            )
            updatedValues = ReportExtrasCodec.withBilling(updatedValues, nextBill)
            state.copy(
                selectedPanel = pkg.panels.first(),
                reportInput = state.reportInput.copy(values = updatedValues),
                snackbarMessage = "${pkg.title} selected (Rs. ${pkg.packageRate})"
            )
        }
    }

    fun clearLabPackage() {
        _uiState.update { state ->
            val updated = ReportExtrasCodec.withPackageId(state.reportInput.values, null)
            state.copy(reportInput = state.reportInput.copy(values = updated))
        }
    }

    fun updateReportStatus(status: ReportStatus) {
        _uiState.update { state ->
            val updated = ReportExtrasCodec.withStatus(state.reportInput.values, status)
            state.copy(reportInput = state.reportInput.copy(values = updated))
        }
    }

    fun updateBillingInfo(billing: ReportBillingInfo) {
        _uiState.update { state ->
            val updated = ReportExtrasCodec.withBilling(state.reportInput.values, billing)
            state.copy(reportInput = state.reportInput.copy(values = updated))
        }
    }

    fun applyAutoRateTotal() {
        _uiState.update { state ->
            val rates = state.labProfile.resolvedPanelRates()
            val suggested = LabRateListDefaults.calculateSuggestedTotal(
                input = state.reportInput,
                rates = rates,
                packageId = state.reportInput.selectedPackageId
            )
            val currentBill = state.reportInput.billingInfo
            val nextBill = currentBill.copy(
                totalAmount = suggested,
                paidAmount = if (!currentBill.isConfigured) suggested else currentBill.paidAmount
            )
            val updated = ReportExtrasCodec.withBilling(state.reportInput.values, nextBill)
            state.copy(
                reportInput = state.reportInput.copy(values = updated),
                snackbarMessage = if (suggested > 0) "Auto-calculated bill: Rs. $suggested" else "Enter test values or pick a package first"
            )
        }
    }

    fun applyPreviousPatientDetails(report: SyncedLabReport) {
        _uiState.update { state ->
            val phone = ReportExtrasCodec.getPatientPhone(report.values)
            val nextValues = if (phone.isNotBlank()) {
                ReportExtrasCodec.withPatientPhone(state.reportInput.values, phone)
            } else {
                state.reportInput.values
            }
            val updated = state.reportInput.copy(
                patientName = report.patientName.ifBlank { state.reportInput.patientName },
                age = report.age.ifBlank { state.reportInput.age },
                sex = report.sex.ifBlank { state.reportInput.sex },
                referredBy = report.referredBy.ifBlank { state.reportInput.referredBy },
                values = nextValues
            )
            recomputeHistory(
                state.copy(
                    reportInput = updated,
                    snackbarMessage = "Filled details from ${report.patientName}'s previous visit"
                )
            )
        }
    }

    fun onLabTrackPatientsReceived(
        entries: List<LabTrackPatientEntry>,
        isLiveCapture: Boolean,
        isManualScan: Boolean
    ) {
        val isFullScan = !isLiveCapture
        if (entries.isEmpty()) {
            _uiState.update { state ->
                val pruned = if (isFullScan) emptyList() else state.labTrackPatients
                val msg = if (isManualScan) {
                    "LabTrack Pro mein koi patient entry nahi mili — pehle patient save karein"
                } else {
                    state.snackbarMessage
                }
                state.copy(labTrackPatients = pruned, snackbarMessage = msg)
            }
            return
        }

        _uiState.update { state ->
            val existingById = state.labTrackPatients.associateBy { it.id }
            val newlyArrived = mutableListOf<LabTrackPatientEntry>()
            val mergedMap = LinkedHashMap<String, LabTrackPatientEntry>()

            entries.forEach { incoming ->
                val prev = existingById[incoming.id]
                val merged = if (prev != null) {
                    incoming.copy(completedInLab = prev.completedInLab || incoming.deliveredInLabTrack)
                } else {
                    newlyArrived.add(incoming)
                    incoming.copy(completedInLab = incoming.deliveredInLabTrack)
                }
                mergedMap[merged.id] = merged
            }
            if (!isFullScan) {
                state.labTrackPatients.forEach { old ->
                    if (!mergedMap.containsKey(old.id)) {
                        mergedMap[old.id] = old
                    }
                }
            }
            val mergedList = mergedMap.values.take(50)
            val pendingCount = mergedList.count { !it.completedInLab }

            val newest = newlyArrived.firstOrNull() ?: entries.first()
            val newestDelivered = mergedList.firstOrNull { it.deliveredInLabTrack && !it.completedInLab } ?: newlyArrived.firstOrNull { it.deliveredInLabTrack }
            val formIsBlank = state.reportInput.patientName.isBlank() &&
                state.reportInput.countEnteredTests() == 0 &&
                state.editingReportId == null

            if ((isLiveCapture || newestDelivered != null) && newlyArrived.isNotEmpty() && formIsBlank) {
                val targetEntry = newestDelivered ?: newest
                val prefilled = buildInputFromLabTrack(state, targetEntry)
                val nextPanel = targetEntry.matchedPanels.firstOrNull() ?: state.selectedPanel
                recomputeHistory(
                    state.copy(
                        labTrackPatients = mergedList,
                        reportInput = prefilled,
                        selectedPanel = nextPanel,
                        activeLabTrackPatientId = targetEntry.id,
                        activeLabTrackPanels = targetEntry.matchedPanels,
                        activeLabTrackTestNames = targetEntry.testNames,
                        snackbarMessage = "LabTrack Pro delivered: ${targetEntry.patientName} entry & tests loaded!"
                    )
                )
            } else {
                val msg = when {
                    isLiveCapture && newlyArrived.isNotEmpty() ->
                        "LabTrack Pro: ${newest.patientName} sync ho gaya — Entry tab mein load karein"
                    isManualScan ->
                        "LabTrack Pro sync: $pendingCount pending (total ${mergedList.size})"
                    else -> state.snackbarMessage
                }
                state.copy(
                    labTrackPatients = mergedList,
                    snackbarMessage = msg
                )
            }
        }
    }

    fun applyLabTrackPatient(entry: LabTrackPatientEntry, switchToEntry: Boolean = true) {
        _uiState.update { state ->
            val prefilled = buildInputFromLabTrack(state, entry)
            val targetPanel = entry.matchedPanels.firstOrNull() ?: TestPanelId.CBC
            recomputeHistory(
                state.copy(
                    reportInput = prefilled,
                    editingReportId = null,
                    selectedPanel = targetPanel,
                    selectedTab = if (switchToEntry) AppTab.ENTRY else state.selectedTab,
                    activeLabTrackPatientId = entry.id,
                    activeLabTrackPanels = entry.matchedPanels,
                    activeLabTrackTestNames = entry.testNames,
                    snackbarMessage = "Loaded ${entry.patientName} from LabTrack Pro"
                )
            )
        }
    }

    fun dismissLabTrackPatient(entryId: String) {
        _uiState.update { state ->
            state.copy(
                labTrackPatients = state.labTrackPatients.filterNot { it.id == entryId },
                activeLabTrackPatientId = if (state.activeLabTrackPatientId == entryId) null else state.activeLabTrackPatientId,
                activeLabTrackPanels = if (state.activeLabTrackPatientId == entryId) emptyList() else state.activeLabTrackPanels,
                activeLabTrackTestNames = if (state.activeLabTrackPatientId == entryId) emptyList() else state.activeLabTrackTestNames
            )
        }
    }

    private fun buildInputFromLabTrack(state: CbcUiState, entry: LabTrackPatientEntry): CbcReportInput {
        val today = todayDateString()
        val received = entry.receivedOn.ifBlank { today }
        val reported = entry.reportedOn.ifBlank { received }
        val code = entry.patientCode.ifBlank {
            computeNextMuCode(state.allLabReports, received).also { lastAutoGeneratedCode = it }
        }
        var vals: Map<String, String> = emptyMap()
        if (entry.phone.isNotBlank()) {
            vals = ReportExtrasCodec.withPatientPhone(vals, entry.phone)
        }
        if (entry.remarks.isNotBlank()) {
            vals = ReportExtrasCodec.withRemarks(vals, entry.remarks)
        }
        if (entry.totalAmount > 0 || entry.paidAmount > 0 || entry.discount > 0) {
            vals = ReportExtrasCodec.withBilling(
                vals,
                ReportBillingInfo(
                    totalAmount = entry.totalAmount,
                    discount = entry.discount,
                    paidAmount = entry.paidAmount,
                    paymentMode = entry.paymentMode.ifBlank { "Cash" }
                )
            )
        }
        return CbcReportInput(
            patientName = entry.patientName,
            age = entry.age,
            sex = entry.sex.ifBlank { "Male" },
            referredBy = entry.referredBy,
            patientCode = code,
            receivedOn = received,
            reportedOn = reported,
            values = vals
        )
    }

    fun quickCycleSavedReportStatus(report: SyncedLabReport) {
        val repo = reportsRepository ?: return
        val lab = _uiState.value.activeLab ?: return
        val currentStatus = ReportExtrasCodec.getStatus(report.values)
        val nextStatus = currentStatus.next()
        val updatedValues = ReportExtrasCodec.withStatus(report.values, nextStatus)
        val updatedInput = report.toCbcReportInput().copy(values = updatedValues)
        viewModelScope.launch {
            val res = repo.saveReport(
                lab = lab,
                input = updatedInput,
                existingReportId = report.id
            )
            _uiState.update { state ->
                state.copy(
                    snackbarMessage = if (res.isSuccess) {
                        "${report.patientName}: Status -> ${nextStatus.label}"
                    } else {
                        res.exceptionOrNull()?.localizedMessage ?: "Could not update status"
                    }
                )
            }
        }
    }

    fun addCustomTest(
        name: String,
        result: String,
        unit: String,
        normalRange: String,
        manualFlag: String
    ) {
        _uiState.update { state ->
            val updated = ReportExtrasCodec.addCustomTest(
                values = state.reportInput.values,
                name = name,
                result = result,
                unit = unit,
                normalRange = normalRange,
                manualFlag = manualFlag
            )
            state.copy(
                reportInput = state.reportInput.copy(values = updated),
                snackbarMessage = "Added custom test: ${name.trim()}"
            )
        }
    }

    fun removeCustomTest(key: String) {
        _uiState.update { state ->
            val updated = ReportExtrasCodec.removeCustomTest(state.reportInput.values, key)
            state.copy(reportInput = state.reportInput.copy(values = updated))
        }
    }

    fun toggleAutoCalculate(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoCalculate(enabled)
        }
        if (enabled) {
            _uiState.update { state ->
                val synced = CbcCalculator.applyAutoCalculations(state.reportInput.values, changedId = null)
                state.copy(reportInput = state.reportInput.copy(values = synced))
            }
        }
    }

    fun autoCalculateIndices() {
        _uiState.update { state ->
            val vals = state.reportInput.values.toMutableMap()
            val hb = vals["hb"].orEmpty()
            val rbc = vals["rbc"].orEmpty()
            val hct = vals["hct"].orEmpty()
            val mcv = CbcCalculator.calculateMcv(hct, rbc)
            val mch = CbcCalculator.calculateMch(hb, rbc)
            val mchc = CbcCalculator.calculateMchc(hb, hct)
            if (mcv.isNotEmpty()) vals["mcv"] = mcv
            if (mch.isNotEmpty()) vals["mch"] = mch
            if (mchc.isNotEmpty()) vals["mchc"] = mchc
            state.copy(
                reportInput = state.reportInput.copy(values = vals),
                snackbarMessage = "Updated MCV, MCH, MCHC from Hb, RBC & HCT"
            )
        }
    }

    fun loadSampleForCurrentPanel() {
        _uiState.update { state ->
            val current = state.reportInput
            val samplePatient = CbcCalculator.sampleReport()
            val panelSample = CbcCalculator.sampleForPanel(state.selectedPanel)
            val mergedValues = current.values.toMutableMap().apply { putAll(panelSample) }
            val updatedInput = current.copy(
                patientName = current.patientName.ifBlank { samplePatient.patientName },
                age = current.age.ifBlank { samplePatient.age },
                sex = current.sex.ifBlank { samplePatient.sex },
                referredBy = current.referredBy.ifBlank { samplePatient.referredBy },
                patientCode = current.patientCode.ifBlank { samplePatient.patientCode },
                values = mergedValues
            )
            state.copy(
                reportInput = updatedInput,
                snackbarMessage = "${state.selectedPanel.shortTitle} sample loaded"
            )
        }
    }

    fun clearValues() {
        _uiState.update {
            val today = todayDateString()
            val nextCode = computeNextMuCode(it.allLabReports, today)
            lastAutoGeneratedCode = nextCode
            it.copy(
                reportInput = CbcReportInput(
                    patientCode = nextCode,
                    receivedOn = today,
                    reportedOn = today
                ),
                editingReportId = null,
                activeLabTrackPatientId = null,
                activeLabTrackPanels = emptyList(),
                activeLabTrackTestNames = emptyList(),
                generatedPdfFile = null,
                previewPages = emptyList(),
                previewTarget = PreviewTarget.CurrentPatientForm,
                selectedTab = AppTab.ENTRY,
                snackbarMessage = "Ready for new patient ($nextCode)"
            )
        }
    }

    /**
     * Generates the A4 PDF immediately (non-blocking) and syncs to Firestore in parallel
     * so preview opens in ~100ms even on slow mobile networks.
     */
    fun generatePdf(switchToPreview: Boolean = true, saveToCloud: Boolean = true) {
        val currentState = _uiState.value
        if (currentState.isGeneratingPdf) return
        val activeDate = activeDateDisplay(currentState.reportInput)
        val resolvedCode = currentState.reportInput.patientCode.ifBlank {
            computeNextMuCode(currentState.allLabReports, activeDate).also { lastAutoGeneratedCode = it }
        }
        val inputSnapshot = currentState.reportInput.copy(patientCode = resolvedCode)
        if (resolvedCode != currentState.reportInput.patientCode) {
            _uiState.update { it.copy(reportInput = inputSnapshot) }
        }
        val targetIso = ReportQueryHelper.parseDisplayDateToIso(activeDate)
        val usedMuNum = ReportQueryHelper.extractMuNumber(resolvedCode)
        val prevHigh = localMuHighWaterByIso[targetIso] ?: 0
        if (usedMuNum > prevHigh) {
            localMuHighWaterByIso[targetIso] = usedMuNum
        }
        val profileSnapshot = currentState.labProfile
        val existingIdSnapshot = currentState.editingReportId

        // Launch non-blocking cloud sync in parallel when cloud repo is available
        val repo = reportsRepository
        if (saveToCloud && repo != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isSyncingReport = true) }
                val lab = _uiState.value.activeLab ?: repo.ensureWorkspaceReady(
                    displayName = _uiState.value.userDisplayName,
                    defaultLabName = profileSnapshot.labName
                ).getOrNull()

                if (lab != null) {
                    val saveResult = repo.saveReport(
                        lab = lab,
                        input = inputSnapshot,
                        existingReportId = existingIdSnapshot
                    )
                    saveResult.onSuccess { docId ->
                        _uiState.update {
                            val activeLtId = it.activeLabTrackPatientId
                            val updatedQueue = if (activeLtId != null) {
                                it.labTrackPatients.map { p ->
                                    if (p.id == activeLtId) p.copy(completedInLab = true) else p
                                }
                            } else {
                                it.labTrackPatients
                            }
                            it.copy(
                                isSyncingReport = false,
                                editingReportId = docId,
                                labTrackPatients = updatedQueue,
                                snackbarMessage = "Saved & synced across all devices"
                            )
                        }
                    }.onFailure { err ->
                        _uiState.update {
                            it.copy(
                                isSyncingReport = false,
                                snackbarMessage = "PDF ready (sync pending: ${err.localizedMessage ?: "offline"})"
                            )
                        }
                    }
                } else {
                    _uiState.update { it.copy(isSyncingReport = false) }
                }
            }
        }

        // Render PDF immediately without waiting for network
        renderPreviewTarget(PreviewTarget.CurrentPatientForm, switchToPreview = switchToPreview)
    }

    fun openSavedReportPdf(report: SyncedLabReport) {
        renderPreviewTarget(PreviewTarget.SavedPatient(report), switchToPreview = true)
    }

    fun editSavedReport(report: SyncedLabReport) {
        val firstPanel = report.panels.firstOrNull()?.let { raw ->
            TestPanelId.entries.firstOrNull { it.name == raw }
        } ?: TestPanelId.CBC
        _uiState.update {
            recomputeHistory(
                it.copy(
                    reportInput = report.toCbcReportInput(),
                    editingReportId = report.id,
                    selectedPanel = firstPanel,
                    selectedTab = AppTab.ENTRY,
                    snackbarMessage = "Editing ${report.patientName}"
                )
            )
        }
    }

    fun deleteSavedReport(report: SyncedLabReport) {
        val repo = reportsRepository ?: return
        viewModelScope.launch {
            val res = repo.deleteReport(report.id)
            _uiState.update { state ->
                val clearEdit = state.editingReportId == report.id
                state.copy(
                    editingReportId = if (clearEdit) null else state.editingReportId,
                    snackbarMessage = if (res.isSuccess) {
                        "Deleted ${report.patientName}'s report"
                    } else {
                        res.exceptionOrNull()?.localizedMessage ?: "Could not delete report"
                    }
                )
            }
        }
    }

    fun generateBillReceiptPdf(inputOverride: CbcReportInput? = null, savedReportId: String? = null) {
        val state = _uiState.value
        val targetInput = inputOverride ?: state.reportInput
        val resolvedId = savedReportId ?: if (inputOverride == null) state.editingReportId else null
        renderPreviewTarget(
            PreviewTarget.PatientBillReceipt(targetInput, resolvedId),
            switchToPreview = true
        )
    }

    fun openBillEditor(
        inputOverride: CbcReportInput? = null,
        savedReportId: String? = null,
        reopenBillPdfOnSave: Boolean = false
    ) {
        val state = _uiState.value
        val targetInput = inputOverride ?: state.reportInput
        val resolvedId = savedReportId ?: if (inputOverride == null) state.editingReportId else null
        _uiState.update {
            it.copy(
                billEditorTarget = BillEditorTarget(
                    input = targetInput,
                    savedReportId = resolvedId,
                    reopenBillPdfOnSave = reopenBillPdfOnSave
                )
            )
        }
    }

    fun openCurrentPreviewBillEditor() {
        val state = _uiState.value
        when (val target = state.previewTarget) {
            is PreviewTarget.SavedPatient -> openBillEditor(
                inputOverride = target.report.toCbcReportInput(),
                savedReportId = target.report.id,
                reopenBillPdfOnSave = false
            )
            is PreviewTarget.PatientBillReceipt -> openBillEditor(
                inputOverride = target.input,
                savedReportId = target.savedReportId,
                reopenBillPdfOnSave = true
            )
            is PreviewTarget.CurrentPatientForm -> openBillEditor(
                inputOverride = state.reportInput,
                savedReportId = state.editingReportId,
                reopenBillPdfOnSave = false
            )
            else -> Unit
        }
    }

    fun closeBillEditor() {
        _uiState.update { it.copy(billEditorTarget = null) }
    }

    fun saveEditedBill(
        items: List<BillLineItem>,
        billing: ReportBillingInfo,
        meta: BillMetaInfo,
        openBillPdf: Boolean
    ) {
        val state = _uiState.value
        val editorTarget = state.billEditorTarget ?: return
        var nextValues = ReportExtrasCodec.withBillItems(editorTarget.input.values, items)
        nextValues = ReportExtrasCodec.withBilling(nextValues, billing)
        nextValues = ReportExtrasCodec.withBillMeta(nextValues, meta)
        val updatedInput = editorTarget.input.copy(values = nextValues)
        val savedId = editorTarget.savedReportId

        _uiState.update { s ->
            val shouldUpdateForm = savedId == null || savedId == s.editingReportId
            val nextPreviewTarget = when (val pt = s.previewTarget) {
                is PreviewTarget.PatientBillReceipt -> PreviewTarget.PatientBillReceipt(updatedInput, savedId)
                is PreviewTarget.SavedPatient -> if (pt.report.id == savedId) {
                    PreviewTarget.SavedPatient(pt.report.copy(values = nextValues))
                } else pt
                else -> pt
            }
            s.copy(
                reportInput = if (shouldUpdateForm) updatedInput else s.reportInput,
                previewTarget = nextPreviewTarget,
                billEditorTarget = null,
                snackbarMessage = "Bill updated (Net ₹${billing.netAmount} • Due ₹${billing.dueAmount})"
            )
        }

        val repo = reportsRepository
        val lab = state.activeLab
        if (savedId != null && repo != null && lab != null) {
            viewModelScope.launch {
                repo.saveReport(
                    lab = lab,
                    input = updatedInput,
                    existingReportId = savedId
                )
            }
        }

        if (openBillPdf || editorTarget.reopenBillPdfOnSave || state.previewTarget is PreviewTarget.PatientBillReceipt) {
            renderPreviewTarget(
                PreviewTarget.PatientBillReceipt(updatedInput, savedId),
                switchToPreview = openBillPdf || editorTarget.reopenBillPdfOnSave
            )
        }
    }

    fun openFullReportEditor() {
        val state = _uiState.value
        val target = when (val pt = state.previewTarget) {
            is PreviewTarget.SavedPatient -> ReportEditorTarget(
                input = pt.report.toCbcReportInput(),
                savedReportId = pt.report.id
            )
            is PreviewTarget.PatientBillReceipt -> ReportEditorTarget(
                input = pt.input,
                savedReportId = pt.savedReportId
            )
            else -> ReportEditorTarget(
                input = state.reportInput,
                savedReportId = state.editingReportId
            )
        }
        _uiState.update { it.copy(reportEditorTarget = target) }
    }

    fun closeFullReportEditor() {
        _uiState.update { it.copy(reportEditorTarget = null) }
    }

    fun saveFullReportEdits(
        updatedInput: CbcReportInput,
        headerOffsetMm: Int,
        doctorName: String,
        doctorQual: String,
        doctorReg: String,
        technicianLabel: String
    ) {
        val state = _uiState.value
        val editorTarget = state.reportEditorTarget ?: return
        val savedId = editorTarget.savedReportId
        val nextProfile = state.labProfile.copy(
            headerOffsetMm = headerOffsetMm.coerceIn(-12, 45),
            rightDoctorName = doctorName.ifBlank { state.labProfile.rightDoctorName },
            rightDoctorQualification = doctorQual,
            rightDoctorReg = doctorReg,
            technicianLabel = technicianLabel
        )
        viewModelScope.launch {
            preferencesRepository.saveLabProfile(nextProfile)
        }

        val shouldUpdateForm = savedId == null || savedId == state.editingReportId
        val nextPreviewTarget: PreviewTarget = if (savedId != null && state.previewTarget is PreviewTarget.SavedPatient) {
            val baseReport = state.previewTarget.report
            val updatedPanels = CbcCalculator.activePanels(updatedInput).map { it.name }
                .ifEmpty { baseReport.panels }
            val updatedSynced = baseReport.copy(
                patientName = updatedInput.patientName,
                patientNameLower = updatedInput.patientName.trim().lowercase(Locale.ROOT),
                age = updatedInput.age,
                sex = updatedInput.sex,
                referredBy = updatedInput.referredBy,
                referredByNormalized = ReportQueryHelper.normalizeDoctorName(updatedInput.referredBy),
                patientCode = updatedInput.patientCode,
                receivedOn = updatedInput.receivedOn,
                reportedOn = updatedInput.reportedOn,
                reportDateIso = ReportQueryHelper.parseDisplayDateToIso(updatedInput.reportedOn),
                panels = updatedPanels,
                values = updatedInput.values,
                abnormalCount = CbcCalculator.countAbnormalFlags(updatedInput).toLong()
            )
            PreviewTarget.SavedPatient(updatedSynced)
        } else {
            PreviewTarget.CurrentPatientForm
        }

        _uiState.update { s ->
            recomputeHistory(
                s.copy(
                    labProfile = nextProfile,
                    reportInput = if (shouldUpdateForm) updatedInput else s.reportInput,
                    previewTarget = nextPreviewTarget,
                    reportEditorTarget = null,
                    snackbarMessage = "Updated report & refreshed PDF"
                )
            )
        }

        val repo = reportsRepository
        val lab = state.activeLab
        if (savedId != null && repo != null && lab != null) {
            viewModelScope.launch {
                repo.saveReport(
                    lab = lab,
                    input = updatedInput,
                    existingReportId = savedId
                )
            }
        }

        renderPreviewTarget(nextPreviewTarget, switchToPreview = false)
    }

    fun exportDateWiseRegisterPdf() {
        val state = _uiState.value
        val target = PreviewTarget.DateWiseRegister(
            periodLabel = state.periodLabel,
            reports = state.filteredReports
        )
        renderPreviewTarget(target, switchToPreview = true)
    }

    fun exportDoctorWiseRegisterPdf(doctorName: String, reports: List<SyncedLabReport>) {
        val state = _uiState.value
        val target = PreviewTarget.DoctorWiseRegister(
            doctorName = doctorName,
            periodLabel = state.periodLabel,
            reports = reports
        )
        renderPreviewTarget(target, switchToPreview = true)
    }

    fun exportAllDoctorsSummaryPdf() {
        val state = _uiState.value
        val target = PreviewTarget.AllDoctorsRegister(
            periodLabel = state.periodLabel,
            summaries = state.doctorSummaries
        )
        renderPreviewTarget(target, switchToPreview = true)
    }

    fun exportMonthlyDoctorReferralPdf() {
        val state = _uiState.value
        val target = PreviewTarget.MonthlyDoctorReferral(
            periodLabel = state.periodLabel,
            summaries = state.doctorSummaries
        )
        renderPreviewTarget(target, switchToPreview = true)
    }

    private fun renderPreviewTarget(target: PreviewTarget, switchToPreview: Boolean) {
        previewRenderJob?.cancel()
        val currentState = _uiState.value

        previewRenderJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingPdf = true,
                    selectedTab = if (switchToPreview) AppTab.PREVIEW else it.selectedTab
                )
            }
            val result = runCatching {
                val pdfFile = withContext(Dispatchers.IO) {
                    when (target) {
                        is PreviewTarget.CurrentPatientForm -> CbcPdfGenerator.generatePdfFile(
                            context = appContext,
                            input = currentState.reportInput,
                            profile = currentState.labProfile
                        )
                        is PreviewTarget.SavedPatient -> CbcPdfGenerator.generatePdfFile(
                            context = appContext,
                            input = target.report.toCbcReportInput(),
                            profile = currentState.labProfile
                        )
                        is PreviewTarget.PatientBillReceipt -> BillReceiptPdfGenerator.generateBillReceiptPdf(
                            context = appContext,
                            input = target.input,
                            profile = currentState.labProfile
                        )
                        is PreviewTarget.DateWiseRegister -> RegisterPdfGenerator.generateDateWisePdf(
                            context = appContext,
                            reports = target.reports,
                            periodLabel = target.periodLabel,
                            profile = currentState.labProfile
                        )
                        is PreviewTarget.DoctorWiseRegister -> RegisterPdfGenerator.generateDoctorWisePdf(
                            context = appContext,
                            doctorName = target.doctorName,
                            reports = target.reports,
                            periodLabel = target.periodLabel,
                            profile = currentState.labProfile
                        )
                        is PreviewTarget.AllDoctorsRegister -> RegisterPdfGenerator.generateAllDoctorsSummaryPdf(
                            context = appContext,
                            doctorSummaries = target.summaries,
                            periodLabel = target.periodLabel,
                            profile = currentState.labProfile
                        )
                        is PreviewTarget.MonthlyDoctorReferral -> RegisterPdfGenerator.generateMonthlyDoctorReferralPdf(
                            context = appContext,
                            doctorSummaries = target.summaries,
                            periodLabel = target.periodLabel,
                            profile = currentState.labProfile
                        )
                    }
                }
                val pages = PdfActionsHelper.renderPdfPreviewPages(pdfFile)
                pdfFile to pages
            }

            result.fold(
                onSuccess = { (file, pages) ->
                    _uiState.update {
                        it.copy(
                            isGeneratingPdf = false,
                            generatedPdfFile = file,
                            previewPages = pages,
                            previewTarget = target,
                            selectedTab = if (switchToPreview) AppTab.PREVIEW else it.selectedTab
                        )
                    }
                },
                onFailure = { err ->
                    if (err is CancellationException) throw err
                    _uiState.update {
                        it.copy(
                            isGeneratingPdf = false,
                            snackbarMessage = err.localizedMessage ?: "Failed to generate PDF"
                        )
                    }
                }
            )
        }
    }

    // --- Reports Register Filter Actions (instant memoized state update) ---
    fun updateSearchQuery(query: String) {
        _uiState.update { applyDerivedFilters(it.copy(searchQuery = query)) }
    }

    fun selectReportsViewMode(mode: ReportsViewMode) {
        _uiState.update { it.copy(reportsViewMode = mode) }
    }

    fun selectDateFilterPreset(preset: DateFilterPreset) {
        _uiState.update { applyDerivedFilters(it.copy(dateFilterPreset = preset)) }
    }

    fun selectSingleDateIso(isoDate: String) {
        _uiState.update {
            applyDerivedFilters(
                it.copy(
                    dateFilterPreset = DateFilterPreset.SINGLE_DATE,
                    singleDateIso = isoDate
                )
            )
        }
    }

    fun selectDateRangeIso(startIso: String, endIso: String) {
        _uiState.update {
            applyDerivedFilters(
                it.copy(
                    dateFilterPreset = DateFilterPreset.CUSTOM_RANGE,
                    rangeStartIso = startIso,
                    rangeEndIso = endIso
                )
            )
        }
    }

    fun selectDoctorFilter(normalizedKey: String?, displayName: String?) {
        _uiState.update {
            applyDerivedFilters(
                it.copy(
                    selectedDoctorKey = normalizedKey,
                    selectedDoctorDisplayName = displayName
                )
            )
        }
    }

    fun selectStatusFilter(status: ReportStatus?) {
        _uiState.update { applyDerivedFilters(it.copy(statusFilter = status)) }
    }

    // --- Multi-Device Shared Lab Sync Actions ---
    fun joinLabByCode(rawCode: String) {
        val repo = reportsRepository ?: run {
            _uiState.update {
                it.copy(snackbarMessage = "Cloud sync not configured in this APK build.")
            }
            return
        }
        if (_uiState.value.isJoiningLab) return
        viewModelScope.launch {
            _uiState.update { it.copy(isJoiningLab = true) }
            val result = repo.joinLabByCode(rawCode)
            result.fold(
                onSuccess = { joinedLab ->
                    activeLabIdFromUserDoc = joinedLab.id
                    _uiState.update {
                        it.copy(
                            isJoiningLab = false,
                            activeLab = joinedLab,
                            snackbarMessage = "Connected to Lab ${joinedLab.id}!"
                        )
                    }
                    recomputeScopedReports()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isJoiningLab = false,
                            snackbarMessage = err.localizedMessage ?: "Could not join lab"
                        )
                    }
                }
            )
        }
    }

    fun switchActiveLab(labId: String) {
        val repo = reportsRepository ?: return
        viewModelScope.launch {
            val res = repo.switchActiveLab(labId)
            res.onSuccess {
                activeLabIdFromUserDoc = labId
                recomputeScopedReports()
                _uiState.update { it.copy(snackbarMessage = "Switched to lab $labId") }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = err.localizedMessage ?: "Could not switch lab")
                }
            }
        }
    }

    fun notifyCopiedLabCode(code: String) {
        _uiState.update { it.copy(snackbarMessage = "Copied Lab Code: $code") }
    }

    fun savePdfToUri(targetUri: Uri) {
        val file = _uiState.value.generatedPdfFile ?: return
        viewModelScope.launch {
            val ok = PdfActionsHelper.copyPdfToUri(
                context = appContext,
                sourceFile = file,
                targetUri = targetUri
            )
            _uiState.update {
                it.copy(
                    snackbarMessage = if (ok) "PDF saved successfully" else "Could not save PDF"
                )
            }
        }
    }

    fun shareCurrentPdf() {
        val file = _uiState.value.generatedPdfFile ?: return
        PdfActionsHelper.sharePdf(appContext, file)
    }

    fun shareCurrentPdfOnWhatsApp() {
        val state = _uiState.value
        val file = state.generatedPdfFile ?: return
        val activeInput = when (val target = state.previewTarget) {
            is PreviewTarget.SavedPatient -> target.report.toCbcReportInput()
            is PreviewTarget.PatientBillReceipt -> target.input
            else -> state.reportInput
        }
        PdfActionsHelper.sharePdfOnWhatsApp(
            context = appContext,
            file = file,
            patientPhone = activeInput.patientPhone,
            patientName = activeInput.patientName,
            patientCode = activeInput.patientCode,
            labName = state.labProfile.labName
        )
    }

    fun shareCurrentSummaryOnWhatsApp(hindiOverride: Boolean? = null) {
        val state = _uiState.value
        val activeInput = when (val target = state.previewTarget) {
            is PreviewTarget.SavedPatient -> target.report.toCbcReportInput()
            is PreviewTarget.PatientBillReceipt -> target.input
            else -> state.reportInput
        }
        val hindi = hindiOverride ?: state.labProfile.reportInHindi
        val summary = com.example.model.WhatsAppSummaryBuilder.buildSummary(
            input = activeInput,
            profile = state.labProfile,
            hindi = hindi
        )
        PdfActionsHelper.shareWhatsAppSummaryText(
            context = appContext,
            patientPhone = activeInput.patientPhone,
            summaryText = summary
        )
    }

    fun shareReportSummaryOnWhatsApp(report: SyncedLabReport, hindiOverride: Boolean? = null) {
        val state = _uiState.value
        val input = report.toCbcReportInput()
        val hindi = hindiOverride ?: state.labProfile.reportInHindi
        val summary = com.example.model.WhatsAppSummaryBuilder.buildSummary(
            input = input,
            profile = state.labProfile,
            hindi = hindi
        )
        PdfActionsHelper.shareWhatsAppSummaryText(
            context = appContext,
            patientPhone = input.patientPhone,
            summaryText = summary
        )
    }

    fun saveLogoImage(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                LabImageStorage.savePickedImage(appContext, uri, LabImageStorage.FILE_LAB_LOGO, maxDimensionPx = 360)
            }
            if (savedPath != null) {
                preferencesRepository.setLogoImagePath(savedPath)
                _uiState.update {
                    it.copy(
                        labProfile = it.labProfile.copy(logoImagePath = savedPath),
                        snackbarMessage = "Lab logo saved for PDF header"
                    )
                }
                if (_uiState.value.generatedPdfFile != null) {
                    renderPreviewTarget(_uiState.value.previewTarget, switchToPreview = false)
                }
            } else {
                _uiState.update { it.copy(snackbarMessage = "Could not load selected logo image") }
            }
        }
    }

    fun clearLogoImage() {
        val oldPath = _uiState.value.labProfile.logoImagePath
        viewModelScope.launch {
            withContext(Dispatchers.IO) { LabImageStorage.deleteImage(oldPath) }
            preferencesRepository.setLogoImagePath("")
            _uiState.update {
                it.copy(
                    labProfile = it.labProfile.copy(logoImagePath = ""),
                    snackbarMessage = "Lab logo removed"
                )
            }
            if (_uiState.value.generatedPdfFile != null) {
                renderPreviewTarget(_uiState.value.previewTarget, switchToPreview = false)
            }
        }
    }

    fun saveSignatureImage(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                LabImageStorage.savePickedImage(appContext, uri, LabImageStorage.FILE_DOCTOR_SIGNATURE, maxDimensionPx = 420)
            }
            if (savedPath != null) {
                preferencesRepository.setSignatureImagePath(savedPath)
                _uiState.update {
                    it.copy(
                        labProfile = it.labProfile.copy(signatureImagePath = savedPath),
                        snackbarMessage = "Doctor signature saved for PDF"
                    )
                }
                if (_uiState.value.generatedPdfFile != null) {
                    renderPreviewTarget(_uiState.value.previewTarget, switchToPreview = false)
                }
            } else {
                _uiState.update { it.copy(snackbarMessage = "Could not load selected signature image") }
            }
        }
    }

    fun clearSignatureImage() {
        val oldPath = _uiState.value.labProfile.signatureImagePath
        viewModelScope.launch {
            withContext(Dispatchers.IO) { LabImageStorage.deleteImage(oldPath) }
            preferencesRepository.setSignatureImagePath("")
            _uiState.update {
                it.copy(
                    labProfile = it.labProfile.copy(signatureImagePath = ""),
                    snackbarMessage = "Doctor signature removed"
                )
            }
            if (_uiState.value.generatedPdfFile != null) {
                renderPreviewTarget(_uiState.value.previewTarget, switchToPreview = false)
            }
        }
    }

    fun savePanelRates(rates: Map<TestPanelId, Int>) {
        val encoded = LabRateListDefaults.encodeRates(rates)
        viewModelScope.launch {
            preferencesRepository.setCustomRatesEncoded(encoded)
            _uiState.update {
                it.copy(
                    labProfile = it.labProfile.copy(customRatesEncoded = encoded),
                    snackbarMessage = "Test rate list saved"
                )
            }
        }
    }

    fun resetPanelRates() {
        viewModelScope.launch {
            preferencesRepository.setCustomRatesEncoded("")
            _uiState.update {
                it.copy(
                    labProfile = it.labProfile.copy(customRatesEncoded = ""),
                    snackbarMessage = "Reset test rates to default"
                )
            }
        }
    }

    fun toggleShowHeader(show: Boolean) {
        val updatedProfile = _uiState.value.labProfile.copy(showHeader = show)
        _uiState.update { it.copy(labProfile = updatedProfile) }
        viewModelScope.launch { preferencesRepository.setShowHeader(show) }
        if (_uiState.value.generatedPdfFile != null) {
            renderPreviewTarget(_uiState.value.previewTarget, switchToPreview = false)
        }
    }

    fun toggleShowFooter(show: Boolean) {
        val updatedProfile = _uiState.value.labProfile.copy(showFooter = show)
        _uiState.update { it.copy(labProfile = updatedProfile) }
        viewModelScope.launch { preferencesRepository.setShowFooter(show) }
        if (_uiState.value.generatedPdfFile != null) {
            renderPreviewTarget(_uiState.value.previewTarget, switchToPreview = false)
        }
    }

    fun toggleShowSignature(show: Boolean) {
        val updatedProfile = _uiState.value.labProfile.copy(showSignature = show)
        _uiState.update { it.copy(labProfile = updatedProfile) }
        viewModelScope.launch { preferencesRepository.setShowSignature(show) }
        if (_uiState.value.generatedPdfFile != null) {
            renderPreviewTarget(_uiState.value.previewTarget, switchToPreview = false)
        }
    }

    fun toggleReportInHindi(hindi: Boolean) {
        val updatedProfile = _uiState.value.labProfile.copy(reportInHindi = hindi)
        _uiState.update {
            it.copy(
                labProfile = updatedProfile,
                snackbarMessage = if (hindi) "रिपोर्ट हिंदी में बदल गई (Hindi Mode)" else "Report switched to English"
            )
        }
        viewModelScope.launch { preferencesRepository.setReportInHindi(hindi) }
        if (_uiState.value.generatedPdfFile != null) {
            renderPreviewTarget(_uiState.value.previewTarget, switchToPreview = false)
        }
    }

    fun adjustHeaderOffset(deltaMm: Int) {
        val next = (_uiState.value.labProfile.headerOffsetMm + deltaMm).coerceIn(-12, 45)
        setHeaderOffsetMm(next)
    }

    fun setHeaderOffsetMm(offsetMm: Int) {
        val clamped = offsetMm.coerceIn(-12, 45)
        val updatedProfile = _uiState.value.labProfile.copy(headerOffsetMm = clamped)
        _uiState.update {
            it.copy(
                labProfile = updatedProfile,
                snackbarMessage = "Print header space: ${if (clamped > 0) "+$clamped" else "$clamped"} mm"
            )
        }
        viewModelScope.launch { preferencesRepository.setHeaderOffsetMm(clamped) }
        if (_uiState.value.generatedPdfFile != null) {
            renderPreviewTarget(_uiState.value.previewTarget, switchToPreview = false)
        }
    }

    fun saveLabProfile(profile: LabProfile) {
        viewModelScope.launch {
            preferencesRepository.saveLabProfile(profile)
            _uiState.update {
                it.copy(
                    labProfile = profile,
                    snackbarMessage = "Lab header profile saved"
                )
            }
        }
    }

    fun resetLabProfile() {
        viewModelScope.launch {
            preferencesRepository.resetLabProfile()
            _uiState.update {
                it.copy(
                    labProfile = LabProfile(),
                    snackbarMessage = "Reset to Serum Group default header"
                )
            }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private companion object {
        const val TAG = "CbcViewModel"
    }
}
