package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CbcCalculator
import com.example.model.CbcReportInput
import com.example.model.LabInputKind
import com.example.model.LabPackagePreset
import com.example.model.LabRateListDefaults
import com.example.model.LabReferenceRanges
import com.example.model.LabTestCatalog
import com.example.model.LabTrackPatientEntry
import com.example.model.LabTestDefinition
import com.example.model.ReportBillingInfo
import com.example.model.ReportStatus
import com.example.model.SyncedLabReport
import com.example.model.TestPanelId
import com.example.model.ValueFlag
import com.example.model.WidalMatrixHelper
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LabBurgundy
import com.example.ui.theme.LabBurgundyBright
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LabEntryScreen(
    input: CbcReportInput,
    selectedPanel: TestPanelId,
    autoCalcEnabled: Boolean,
    reportInHindi: Boolean = false,
    isGeneratingPdf: Boolean,
    editingReportId: String? = null,
    doctorSuggestions: List<String> = emptyList(),
    matchingPatientHistory: List<SyncedLabReport> = emptyList(),
    labTrackPatients: List<LabTrackPatientEntry> = emptyList(),
    activeLabTrackPatientId: String? = null,
    activeLabTrackPanels: List<TestPanelId> = emptyList(),
    activeLabTrackTestNames: List<String> = emptyList(),
    panelRates: Map<TestPanelId, Int> = LabRateListDefaults.defaultRates,
    onSelectPanel: (TestPanelId) -> Unit,
    onUpdatePatientInfo: ((CbcReportInput) -> CbcReportInput) -> Unit,
    onUpdateTestValue: (String, String) -> Unit,
    onApplyTemplatePreset: (clearKeys: List<String>, presetValues: Map<String, String>, toastMessage: String) -> Unit = { _, _, _ -> },
    onUpdatePatientPhone: (String) -> Unit = {},
    onUpdateRemarks: (String) -> Unit = {},
    onAddCustomTest: (name: String, result: String, unit: String, normalRange: String, flag: String) -> Unit = { _, _, _, _, _ -> },
    onRemoveCustomTest: (String) -> Unit = {},
    onApplyPackage: (LabPackagePreset) -> Unit = {},
    onClearPackage: () -> Unit = {},
    onApplyPreviousPatientDetails: (SyncedLabReport) -> Unit = {},
    onApplyLabTrackPatient: (LabTrackPatientEntry) -> Unit = {},
    onDismissLabTrackPatient: (String) -> Unit = {},
    onOpenLabTrackTab: () -> Unit = {},
    onUpdateReportStatus: (ReportStatus) -> Unit = {},
    onUpdateBillingInfo: (ReportBillingInfo) -> Unit = {},
    onAutoCalculateBill: () -> Unit = {},
    onGenerateBillPdf: () -> Unit = {},
    onOpenBillEditor: () -> Unit = {},
    onToggleAutoCalc: (Boolean) -> Unit,
    onToggleReportInHindi: (Boolean) -> Unit = {},
    onAutoCalcIndices: () -> Unit,
    onAutoPatientCode: () -> Unit = {},
    onLoadSample: () -> Unit,
    onClear: () -> Unit,
    onGeneratePdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    var datePickerTarget by remember { mutableStateOf<String?>(null) }
    var patientExpanded by rememberSaveable { mutableStateOf(true) }
    var testSearchQuery by rememberSaveable { mutableStateOf("") }

    val activePanels = remember(input) { CbcCalculator.activePanels(input) }
    val flaggedCount = remember(input) { CbcCalculator.countAbnormalFlags(input) }
    val totalEntered = remember(input) { input.countEnteredTests() }
    val rangeCategory = remember(input.sex, input.age) {
        LabReferenceRanges.patientCategoryLabel(input.sex, input.age)
    }

    val panelTests = remember(selectedPanel) {
        LabTestCatalog.testsForPanel(selectedPanel)
    }

    val searchGroupedSections = remember(testSearchQuery) {
        val q = testSearchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) {
            emptyList()
        } else {
            LabTestCatalog.allTests
                .filter { def ->
                    def.label.lowercase(Locale.ROOT).contains(q) ||
                        def.id.lowercase(Locale.ROOT).contains(q) ||
                        def.panelId.shortTitle.lowercase(Locale.ROOT).contains(q) ||
                        (def.groupHeading?.lowercase(Locale.ROOT)?.contains(q) == true)
                }
                .groupBy { it.panelId }
                .entries
                .map { (panel, list) -> "${panel.shortTitle.uppercase()} (${list.size})" to list }
        }
    }

    // Group panel tests by groupHeading while preserving order
    val groupedSections = remember(panelTests, selectedPanel) {
        val groups = mutableListOf<Pair<String, List<LabTestDefinition>>>()
        var currentHeader: String? = null
        var currentList = mutableListOf<LabTestDefinition>()

        panelTests.forEach { def ->
            if (selectedPanel == TestPanelId.SEMEN && def.id == com.example.model.ClinicalTemplatesCatalog.SEMEN_IMPRESSION) {
                return@forEach
            }
            val heading = def.groupHeading ?: selectedPanel.shortTitle.uppercase()
            if (currentHeader == null) {
                currentHeader = heading
            }
            if (heading != currentHeader) {
                groups.add(currentHeader!! to currentList)
                currentHeader = heading
                currentList = mutableListOf()
            }
            currentList.add(def)
        }
        if (currentHeader != null && currentList.isNotEmpty()) {
            groups.add(currentHeader!! to currentList)
        }
        groups.toList()
    }

    if (datePickerTarget != null) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { datePickerTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val formatted = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                .format(Date(millis))
                            if (datePickerTarget == "received") {
                                onUpdatePatientInfo { it.copy(receivedOn = formatted) }
                            } else {
                                onUpdatePatientInfo { it.copy(reportedOn = formatted) }
                            }
                        }
                        datePickerTarget = null
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { datePickerTarget = null }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Sticky Test Panel Selector Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(TestPanelId.entries) { panel ->
                        val count = CbcCalculator.countFilledInPanel(input, panel)
                        val isSelected = selectedPanel == panel
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPanel(panel)
                            },
                            shape = RoundedCornerShape(20.dp),
                            label = {
                                Text(
                                    text = if (count > 0) "${panel.shortTitle} ($count)" else panel.shortTitle,
                                    fontWeight = if (isSelected || count > 0) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = if (count > 0) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                }
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (count > 0) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier.testTag("panel_chip_${panel.name.lowercase()}")
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick Actions Strip
                item {
                    QuickActionsStrip(
                        autoCalcEnabled = autoCalcEnabled,
                        reportInHindi = reportInHindi,
                        selectedPanelTitle = selectedPanel.shortTitle,
                        onLoadSample = onLoadSample,
                        onClear = onClear,
                        onToggleAutoCalc = onToggleAutoCalc,
                        onToggleReportInHindi = onToggleReportInHindi
                    )
                }

                // 1-Tap Lab Packages Strip
                item(key = "lab_packages_strip") {
                    LabPackagesStrip(
                        input = input,
                        selectedPanel = selectedPanel,
                        onApplyPackage = onApplyPackage,
                        onClearPackage = onClearPackage,
                        onSelectPanel = onSelectPanel
                    )
                }

                // LabTrack Pro Synced Patients Strip
                if (labTrackPatients.isNotEmpty()) {
                    item(key = "labtrack_synced_patients") {
                        LabTrackSyncedPatientsCard(
                            patients = labTrackPatients,
                            activePatientId = activeLabTrackPatientId,
                            activePanels = activeLabTrackPanels,
                            activeTestNames = activeLabTrackTestNames,
                            selectedPanel = selectedPanel,
                            input = input,
                            onApplyPatient = onApplyLabTrackPatient,
                            onDismissPatient = onDismissLabTrackPatient,
                            onSelectPanel = onSelectPanel,
                            onOpenLabTrackTab = onOpenLabTrackTab
                        )
                    }
                }

                if (editingReportId != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Editing saved report (Save & PDF updates all devices)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onClear) {
                                    Text("New Report")
                                }
                            }
                        }
                    }
                }

                // Collapsible Patient Details Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { patientExpanded = !patientExpanded }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = stringResource(R.string.section_patient_info),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (!patientExpanded && input.patientName.isNotBlank()) {
                                            Text(
                                                text = "${input.patientName} • ${input.age}Y/${input.sex}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Icon(
                                    imageVector = if (patientExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (patientExpanded) "Collapse patient details" else "Expand patient details",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            AnimatedVisibility(visible = patientExpanded) {
                                Column {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = input.patientName,
                                        onValueChange = { v -> onUpdatePatientInfo { it.copy(patientName = v) } },
                                        label = { Text(stringResource(R.string.label_patient_name)) },
                                        placeholder = { Text("e.g. BISHEMBER KUMAR") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            imeAction = ImeAction.Next
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("patient_name_input")
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = input.age,
                                            onValueChange = { v -> onUpdatePatientInfo { it.copy(age = v) } },
                                            label = { Text(stringResource(R.string.label_age)) },
                                            placeholder = { Text("32") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Number,
                                                imeAction = ImeAction.Next
                                            ),
                                            keyboardActions = KeyboardActions(
                                                onNext = { focusManager.moveFocus(FocusDirection.Next) }
                                            ),
                                            modifier = Modifier
                                                .weight(0.42f)
                                                .testTag("patient_age_input")
                                        )

                                        val sexOptions = listOf("Male", "Female", "Other")
                                        SingleChoiceSegmentedButtonRow(
                                            modifier = Modifier.weight(0.58f)
                                        ) {
                                            sexOptions.forEachIndexed { index, option ->
                                                SegmentedButton(
                                                    selected = input.sex == option,
                                                    onClick = { onUpdatePatientInfo { it.copy(sex = option) } },
                                                    shape = SegmentedButtonDefaults.itemShape(
                                                        index = index,
                                                        count = sexOptions.size
                                                    ),
                                                    label = {
                                                        Text(
                                                            text = option,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            style = MaterialTheme.typography.labelLarge
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        color = NormalTealContainer.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Auto Normal Range: $rangeCategory",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NormalTeal,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    OutlinedTextField(
                                        value = input.patientPhone,
                                        onValueChange = onUpdatePatientPhone,
                                        label = { Text("Patient Mobile (WhatsApp)") },
                                        placeholder = { Text("e.g. 9876543210") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Phone,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Phone,
                                            imeAction = ImeAction.Next
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("patient_phone_input")
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = input.patientCode,
                                            onValueChange = { v -> onUpdatePatientInfo { it.copy(patientCode = v) } },
                                            label = { Text(stringResource(R.string.label_patient_code)) },
                                            placeholder = { Text("140/30/MU01") },
                                            singleLine = true,
                                            trailingIcon = {
                                                IconButton(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onAutoPatientCode()
                                                    },
                                                    modifier = Modifier.testTag("auto_patient_code_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Bolt,
                                                        contentDescription = "Auto-generate Patient Code",
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            },
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                            keyboardActions = KeyboardActions(
                                                onNext = { focusManager.moveFocus(FocusDirection.Next) }
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("patient_code_input")
                                        )

                                        OutlinedTextField(
                                            value = input.referredBy,
                                            onValueChange = { v -> onUpdatePatientInfo { it.copy(referredBy = v) } },
                                            label = { Text(stringResource(R.string.label_referred_by)) },
                                            placeholder = { Text("Dr. MANISH KUMAR") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                capitalization = KeyboardCapitalization.Words,
                                                imeAction = ImeAction.Next
                                            ),
                                            keyboardActions = KeyboardActions(
                                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("referred_by_input")
                                        )
                                    }

                                    if (doctorSuggestions.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            items(doctorSuggestions) { docName ->
                                                val isPicked = input.referredBy.trim().equals(docName, ignoreCase = true)
                                                SuggestionChip(
                                                    onClick = {
                                                        onUpdatePatientInfo { it.copy(referredBy = docName) }
                                                    },
                                                    label = {
                                                        Text(
                                                            text = docName,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    },
                                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                                        containerColor = if (isPicked) {
                                                            MaterialTheme.colorScheme.primaryContainer
                                                        } else {
                                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                                        }
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = input.receivedOn,
                                            onValueChange = { v -> onUpdatePatientInfo { it.copy(receivedOn = v) } },
                                            label = { Text(stringResource(R.string.label_received_on)) },
                                            singleLine = true,
                                            trailingIcon = {
                                                IconButton(onClick = { datePickerTarget = "received" }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CalendarMonth,
                                                        contentDescription = "Pick Received Date"
                                                    )
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )

                                        OutlinedTextField(
                                            value = input.reportedOn,
                                            onValueChange = { v -> onUpdatePatientInfo { it.copy(reportedOn = v) } },
                                            label = { Text(stringResource(R.string.label_reported_on)) },
                                            singleLine = true,
                                            trailingIcon = {
                                                IconButton(onClick = { datePickerTarget = "reported" }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CalendarMonth,
                                                        contentDescription = "Pick Reported Date"
                                                    )
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Returning Patient Previous History & Value Comparison
                if (matchingPatientHistory.isNotEmpty()) {
                    item(key = "returning_patient_history") {
                        ReturningPatientHistoryCard(
                            currentInput = input,
                            matchingHistory = matchingPatientHistory,
                            onApplyPreviousDetails = onApplyPreviousPatientDetails
                        )
                    }
                }

                // Fast Global Test Search Bar (search SGPT, SGOT, Vitamin D, Iron, etc. across all panels)
                item(key = "global_test_search") {
                    OutlinedTextField(
                        value = testSearchQuery,
                        onValueChange = { testSearchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search 165+ tests (SGPT, SGOT, Dengue, HIV, Vitamin D, PT/INR...)",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search lab tests",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (testSearchQuery.isNotBlank()) {
                                IconButton(onClick = { testSearchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_search_input")
                    )
                }

                // Active Test Panel Sections or Live Global Search Results
                if (testSearchQuery.isNotBlank()) {
                    if (searchGroupedSections.isEmpty()) {
                        item(key = "no_test_search_match") {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No tests found for \"$testSearchQuery\". Try SGPT, SGOT, CBC, TSH, Vitamin D, Urine, or Stool.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(searchGroupedSections, key = { "search_${it.first}" }) { (sectionTitle, tests) ->
                            SectionCard(
                                title = sectionTitle,
                                icon = Icons.Rounded.Science
                            ) {
                                tests.forEachIndexed { idx, def ->
                                    val rawValue = input.valueOf(def.id)
                                    TestParameterRow(
                                        definition = def,
                                        value = rawValue,
                                        patientSex = input.sex,
                                        patientAge = input.age,
                                        autoCalcEnabled = autoCalcEnabled,
                                        isLast = idx == tests.lastIndex,
                                        onValueChange = { onUpdateTestValue(def.id, it) }
                                    )
                                    if (idx < tests.lastIndex) {
                                        RowDivider()
                                    }
                                }
                            }
                        }
                    }
                } else if (selectedPanel == TestPanelId.CULTURE_SENSITIVITY) {
                    item(key = "culture_sensitivity_editor") {
                        CultureSensitivityEditorCard(
                            input = input,
                            onUpdateTestValue = onUpdateTestValue,
                            onApplyPreset = onApplyTemplatePreset
                        )
                    }
                } else if (selectedPanel == TestPanelId.HISTOPATHOLOGY) {
                    item(key = "histopathology_editor") {
                        HistopathologyEditorCard(
                            input = input,
                            onUpdateTestValue = onUpdateTestValue,
                            onApplyPreset = onApplyTemplatePreset
                        )
                    }
                } else if (selectedPanel == TestPanelId.WIDAL) {
                    item(key = "widal_matrix_card") {
                        WidalMatrixCard(
                            input = input,
                            onUpdateTestValue = onUpdateTestValue
                        )
                    }
                    item(key = "widal_clinical_notes_card") {
                        WidalClinicalNotesCard(
                            input = input,
                            onUpdateTestValue = onUpdateTestValue
                        )
                    }
                } else {
                    if (selectedPanel == TestPanelId.SEMEN) {
                        item(key = "semen_presets_header") {
                            SemenClinicalTemplateHeader(
                                onApplyPreset = onApplyTemplatePreset
                            )
                        }
                    }
                    items(groupedSections, key = { "${selectedPanel.name}_${it.first}" }) { (sectionTitle, tests) ->
                        val diffSum = if (selectedPanel == TestPanelId.CBC && sectionTitle.contains("DIFFERENTIAL")) {
                            CbcCalculator.differentialSum(input)
                        } else null

                        val showCalcIndices = selectedPanel == TestPanelId.CBC && sectionTitle.contains("OTHER")

                        SectionCard(
                            title = sectionTitle,
                            icon = Icons.Rounded.Science,
                            trailingBadge = {
                                when {
                                    diffSum != null && diffSum > 0.0 -> {
                                        val isSum100 = abs(diffSum - 100.0) < 0.05
                                        Surface(
                                            color = if (isSum100) NormalTealContainer else AlertCrimsonContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (isSum100) "Sum 100% ✓" else "Sum ${diffSum.toInt()}%",
                                                color = if (isSum100) NormalTeal else AlertCrimson,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    showCalcIndices -> {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(onClick = onAutoCalcIndices)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Calculate,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Calc Indices",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        ) {
                            tests.forEachIndexed { idx, def ->
                                val rawValue = input.valueOf(def.id)
                                TestParameterRow(
                                    definition = def,
                                    value = rawValue,
                                    patientSex = input.sex,
                                    patientAge = input.age,
                                    autoCalcEnabled = autoCalcEnabled,
                                    isLast = idx == tests.lastIndex,
                                    onValueChange = { onUpdateTestValue(def.id, it) }
                                )
                                if (idx < tests.lastIndex) {
                                    RowDivider()
                                }
                            }
                        }
                    }
                    if (selectedPanel == TestPanelId.SEMEN) {
                        item(key = "semen_impression_card") {
                            SemenImpressionCard(
                                input = input,
                                onUpdateTestValue = onUpdateTestValue
                            )
                        }
                    }
                }

                // Custom / Unlisted Lab Tests
                item(key = "custom_tests_card") {
                    CustomTestsCard(
                        customTests = input.customTests,
                        onAddCustomTest = onAddCustomTest,
                        onRemoveCustomTest = onRemoveCustomTest
                    )
                }

                // Report Note / Remarks
                item(key = "report_remarks_card") {
                    ReportRemarksCard(
                        remarks = input.remarks,
                        onRemarksChange = onUpdateRemarks
                    )
                }

                // Patient Bill Receipt (₹) & Report Status Tracking
                item(key = "billing_status_card") {
                    BillingAndStatusCard(
                        input = input,
                        panelRates = panelRates,
                        onUpdateStatus = onUpdateReportStatus,
                        onUpdateBilling = onUpdateBillingInfo,
                        onAutoCalculateBill = onAutoCalculateBill,
                        onGenerateBillPdf = onGenerateBillPdf,
                        onOpenBillEditor = onOpenBillEditor
                    )
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            // Sticky Bottom Generate PDF Bar
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 10.dp,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = input.patientName.ifBlank { "New Lab Report" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (flaggedCount > 0) {
                                    Icons.Rounded.WarningAmber
                                } else {
                                    Icons.Rounded.CheckCircle
                                },
                                contentDescription = null,
                                tint = if (flaggedCount > 0) AlertCrimson else NormalTeal,
                                modifier = Modifier.size(14.dp)
                            )
                            val panelSummary = when {
                                totalEntered == 0 -> "Enter values to build PDF"
                                activePanels.isEmpty() ->
                                    "$totalEntered custom test${if (totalEntered == 1) "" else "s"}" +
                                        if (flaggedCount > 0) " • $flaggedCount flagged" else ""
                                else ->
                                    "$totalEntered test${if (totalEntered == 1) "" else "s"} (${activePanels.size} panel${if (activePanels.size == 1) "" else "s"})" +
                                        if (flaggedCount > 0) " • $flaggedCount flagged" else ""
                            }
                            Text(
                                text = panelSummary,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = if (flaggedCount > 0) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onGeneratePdf()
                        },
                        enabled = !isGeneratingPdf,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .background(
                                brush = Brush.horizontalGradient(listOf(LabBurgundy, LabBurgundyBright)),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("generate_pdf_button")
                    ) {
                        if (isGeneratingPdf) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_generate_pdf),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionsStrip(
    autoCalcEnabled: Boolean,
    reportInHindi: Boolean,
    selectedPanelTitle: String,
    onLoadSample: () -> Unit,
    onClear: () -> Unit,
    onToggleAutoCalc: (Boolean) -> Unit,
    onToggleReportInHindi: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = reportInHindi,
            onClick = { onToggleReportInHindi(!reportInHindi) },
            label = {
                Text(
                    text = if (reportInHindi) "हिंदी ✓" else "हिंदी",
                    fontWeight = FontWeight.Bold
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = "Toggle Hindi Report",
                    modifier = Modifier.size(16.dp)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = LabBurgundy,
                selectedLabelColor = Color.White,
                selectedLeadingIconColor = Color.White,
                containerColor = NormalTealContainer,
                labelColor = NormalTeal,
                iconColor = NormalTeal
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = reportInHindi,
                borderColor = NormalTeal.copy(alpha = 0.45f)
            ),
            modifier = Modifier.testTag("entry_toggle_hindi")
        )

        FilterChip(
            selected = false,
            onClick = onLoadSample,
            label = { Text("Sample ($selectedPanelTitle)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            },
            modifier = Modifier.testTag("load_sample_chip")
        )

        FilterChip(
            selected = false,
            onClick = onClear,
            label = { Text(stringResource(R.string.action_clear_form)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Backspace,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            },
            modifier = Modifier.testTag("clear_form_chip")
        )

        FilterChip(
            selected = autoCalcEnabled,
            onClick = { onToggleAutoCalc(!autoCalcEnabled) },
            label = { Text("Auto") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier.testTag("auto_calc_chip")
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    trailingBadge: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                trailingBadge?.invoke()
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 8.dp),
        thickness = 0.6.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TestParameterRow(
    definition: LabTestDefinition,
    value: String,
    patientSex: String,
    patientAge: String,
    autoCalcEnabled: Boolean,
    isLast: Boolean,
    onValueChange: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val evaluated = remember(definition, value, patientSex, patientAge) {
        CbcCalculator.evaluateRow(definition, value, patientSex, patientAge)
    }
    val resolvedDef = evaluated.definition
    val isFlagged = value.isNotBlank() && evaluated.highlightRed
    val rowTint = when {
        isFlagged -> AlertCrimsonContainer.copy(alpha = 0.32f)
        value.isNotBlank() -> NormalTealContainer.copy(alpha = 0.22f)
        else -> Color.Transparent
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowTint)
            .padding(horizontal = if (value.isNotBlank()) 8.dp else 0.dp, vertical = if (value.isNotBlank()) 4.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = resolvedDef.label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    AnimatedVisibility(visible = isFlagged) {
                        Surface(
                            color = AlertCrimsonContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            val badgeText = when (evaluated.flag) {
                                ValueFlag.HIGH -> "↑ HIGH"
                                ValueFlag.LOW -> "↓ LOW"
                                ValueFlag.NORMAL -> "ABNORMAL"
                            }
                            Text(
                                text = badgeText,
                                color = AlertCrimson,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                val subText = buildString {
                    if (resolvedDef.normalRangeText.isNotEmpty()) {
                        append("Normal: ${resolvedDef.normalRangeText}")
                    }
                    if (autoCalcEnabled && resolvedDef.autoHint != null) {
                        if (isNotEmpty()) append(" • ")
                        append(resolvedDef.autoHint)
                    }
                }
                if (subText.isNotEmpty()) {
                    Text(
                        text = subText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = value,
                onValueChange = { raw ->
                    if (definition.inputKind == LabInputKind.NUMERIC) {
                        val filtered = raw.filter { it.isDigit() || it == '.' }
                        if (filtered.count { it == '.' } <= 1) {
                            onValueChange(filtered)
                        }
                    } else {
                        onValueChange(raw)
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = if (definition.inputKind == LabInputKind.NUMERIC) {
                        JetBrainsMonoFamily
                    } else {
                        MaterialTheme.typography.bodyLarge.fontFamily
                    },
                    fontWeight = FontWeight.Bold,
                    textAlign = if (definition.inputKind == LabInputKind.NUMERIC) TextAlign.End else TextAlign.Start,
                    color = if (isFlagged) AlertCrimson else MaterialTheme.colorScheme.onSurface
                ),
                suffix = {
                    if (definition.unit.isNotEmpty()) {
                        Text(
                            text = definition.unit,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isFlagged) AlertCrimson else MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = if (isFlagged) AlertCrimson else MaterialTheme.colorScheme.outline
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (definition.inputKind == LabInputKind.NUMERIC) {
                        KeyboardType.Decimal
                    } else {
                        KeyboardType.Text
                    },
                    imeAction = if (isLast) ImeAction.Done else ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    onDone = { focusManager.clearFocus() }
                ),
                modifier = Modifier
                    .width(if (definition.inputKind == LabInputKind.NUMERIC) 150.dp else 160.dp)
                    .testTag("input_${definition.id}")
            )
        }

        if (definition.quickOptions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                definition.quickOptions.forEach { option ->
                    val selected = value.equals(option, ignoreCase = true)
                    SuggestionChip(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onValueChange(if (selected) "" else option)
                        },
                        label = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            },
                            labelColor = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WidalMatrixCard(
    input: CbcReportInput,
    onUpdateTestValue: (String, String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val overallResult = input.valueOf("widal_result").ifBlank {
        WidalMatrixHelper.autoOverallResult(input.values)
    }

    SectionCard(
        title = "WIDAL TEST (6-DILUTION MATRIX)",
        icon = Icons.Rounded.Science,
        trailingBadge = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("POSITIVE", "NEGATIVE").forEach { option ->
                    val selected = overallResult.equals(option, ignoreCase = true)
                    val isPos = option == "POSITIVE"
                    Surface(
                        color = when {
                            selected && isPos -> AlertCrimsonContainer
                            selected && !isPos -> NormalTealContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            when {
                                selected && isPos -> AlertCrimson
                                selected && !isPos -> NormalTeal
                                else -> MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateTestValue("widal_result", option)
                            }
                    ) {
                        Text(
                            text = option,
                            color = when {
                                selected && isPos -> AlertCrimson
                                selected && !isPos -> NormalTeal
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    ) {
        Text(
            text = "Tap a dilution titre (e.g. 1:320) to mark (+), or tap any (+) / (-) cell directly.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Dilution header strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidalMatrixHelper.DILUTIONS.forEach { titre ->
                Text(
                    text = titre,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        WidalMatrixHelper.ANTIGEN_LABELS.forEachIndexed { rowIdx, (id, label) ->
            val rawValue = input.valueOf(id)
            val cells = WidalMatrixHelper.cellsFor(rawValue)

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = rawValue.ifBlank { "Not set" },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (cells.any { it }) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 6 interactive (+)/(-) cells matching the exact PDF matrix
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    cells.forEachIndexed { colIdx, isPos ->
                        Surface(
                            color = if (isPos) AlertCrimsonContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isPos) AlertCrimson else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateTestValue(id, WidalMatrixHelper.toggleCell(rawValue, colIdx))
                                }
                                .testTag("widal_cell_${id}_${colIdx}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isPos) "(+)" else "(-)",
                                    color = if (isPos) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (isPos) FontWeight.Bold else FontWeight.Medium,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Quick 1-tap titre chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("NEGATIVE", "1:40", "1:80", "1:160", "1:320", "1:640").forEach { titre ->
                        val active = rawValue.equals(titre, ignoreCase = true)
                        SuggestionChip(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateTestValue(id, titre)
                            },
                            label = {
                                Text(
                                    text = if (titre == "NEGATIVE") "Neg" else titre,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (active) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                            )
                        )
                    }
                }
            }

            if (rowIdx < WidalMatrixHelper.ANTIGEN_LABELS.lastIndex) {
                RowDivider()
            }
        }
    }
}

