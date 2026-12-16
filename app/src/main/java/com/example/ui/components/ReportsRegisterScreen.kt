package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DateFilterPreset
import com.example.model.DoctorReportSummary
import com.example.model.LabWorkspaceDoc
import com.example.model.ReportExtrasCodec
import com.example.model.ReportQueryHelper
import com.example.model.ReportStatus
import com.example.model.ReportsViewMode
import com.example.model.SyncedLabReport
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.ClinicalSlateBlue
import com.example.ui.theme.ClinicalSlateContainer
import com.example.ui.theme.LabBurgundy
import com.example.ui.theme.LabBurgundyContainer
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsRegisterScreen(
    activeLab: LabWorkspaceDoc?,
    allReportsCount: Int,
    todayReportsCount: Int = 0,
    todayCashCollection: Int = 0,
    todayDueAmount: Int = 0,
    isSyncingReport: Boolean = false,
    filteredReports: List<SyncedLabReport>,
    doctorSummaries: List<DoctorReportSummary>,
    isLoading: Boolean,
    errorMessage: String?,
    searchQuery: String,
    statusFilter: ReportStatus? = null,
    viewMode: ReportsViewMode,
    datePreset: DateFilterPreset,
    periodLabel: String,
    selectedDoctorKey: String?,
    selectedDoctorDisplayName: String?,
    isGeneratingPdf: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectStatusFilter: (ReportStatus?) -> Unit = {},
    onViewModeChange: (ReportsViewMode) -> Unit,
    onSelectDatePreset: (DateFilterPreset) -> Unit,
    onSelectSingleDateIso: (String) -> Unit,
    onSelectDateRangeIso: (String, String) -> Unit,
    onSelectDoctorFilter: (String?, String?) -> Unit,
    onOpenReportPdf: (SyncedLabReport) -> Unit,
    onOpenReportBillPdf: (SyncedLabReport) -> Unit = {},
    onEditReportBill: (SyncedLabReport) -> Unit = {},
    onShareReportSummary: (SyncedLabReport) -> Unit = {},
    onCycleReportStatus: (SyncedLabReport) -> Unit = {},
    onEditReport: (SyncedLabReport) -> Unit,
    onDeleteReport: (SyncedLabReport) -> Unit,
    onExportDateWisePdf: () -> Unit,
    onExportDoctorWisePdf: (String, List<SyncedLabReport>) -> Unit,
    onExportAllDoctorsPdf: () -> Unit,
    onExportMonthlyReferralPdf: () -> Unit = {},
    onCopiedLabCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var showSingleDatePicker by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    var reportPendingDelete by remember { mutableStateOf<SyncedLabReport?>(null) }

    val groupedByDate = remember(filteredReports) {
        ReportQueryHelper.groupByDate(filteredReports)
    }

    if (showSingleDatePicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showSingleDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = state.selectedDateMillis
                        if (millis != null) {
                            val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
                            onSelectSingleDateIso(iso)
                        }
                        showSingleDatePicker = false
                    }
                ) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showSingleDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showDateRangePicker) {
        val rangeState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = rangeState.selectedStartDateMillis
                        val end = rangeState.selectedEndDateMillis ?: start
                        if (start != null && end != null) {
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                            onSelectDateRangeIso(fmt.format(Date(start)), fmt.format(Date(end)))
                        }
                        showDateRangePicker = false
                    }
                ) { Text("Apply Range") }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) { Text("Cancel") }
            }
        ) {
            DateRangePicker(
                state = rangeState,
                modifier = Modifier.height(420.dp)
            )
        }
    }

    if (reportPendingDelete != null) {
        val target = reportPendingDelete!!
        AlertDialog(
            onDismissRequest = { reportPendingDelete = null },
            title = { Text("Delete Report?") },
            text = {
                Text("Delete ${target.patientName}'s report (${target.reportedOn}) from all synced devices?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteReport(target)
                        reportPendingDelete = null
                    }
                ) {
                    Text("Delete", color = AlertCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { reportPendingDelete = null }) { Text("Cancel") }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
        ) {
            // Top Live Sync Strip + Lab Sync Code
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isSyncingReport) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = NormalTeal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isSyncingReport) "Syncing new report..." else "3-Device Live Cloud Register",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (activeLab != null) {
                                Text(
                                    text = "${activeLab.memberUids.size} connected account${if (activeLab.memberUids.size == 1) "" else "s"} • Real-time sync",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (activeLab != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    clipboard.setText(AnnotatedString(activeLab.id))
                                    onCopiedLabCode(activeLab.id)
                                }
                                .testTag("copy_lab_code_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy Lab Sync Code",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = activeLab.id,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 2x2 KPI Bento Header (Today, Today Cash ₹, All Synced, Doctors)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RegisterKpiTile(
                                label = "Today Reports",
                                value = todayReportsCount.toString(),
                                icon = Icons.Rounded.Today,
                                accentColor = LabBurgundy,
                                containerColor = LabBurgundyContainer.copy(alpha = 0.55f),
                                onClick = { onSelectDatePreset(DateFilterPreset.TODAY) },
                                modifier = Modifier.weight(1f)
                            )
                            RegisterKpiTile(
                                label = if (todayDueAmount > 0) "Today Cash (Due ₹$todayDueAmount)" else "Today Cash",
                                value = "₹$todayCashCollection",
                                icon = Icons.Rounded.CurrencyRupee,
                                accentColor = NormalTeal,
                                containerColor = NormalTealContainer.copy(alpha = 0.7f),
                                onClick = { onSelectDatePreset(DateFilterPreset.TODAY) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RegisterKpiTile(
                                label = "All Synced",
                                value = allReportsCount.toString(),
                                icon = Icons.Rounded.CloudDone,
                                accentColor = ClinicalSlateBlue,
                                containerColor = ClinicalSlateContainer.copy(alpha = 0.72f),
                                onClick = { onSelectDatePreset(DateFilterPreset.ALL) },
                                modifier = Modifier.weight(1f)
                            )
                            RegisterKpiTile(
                                label = "Doctors",
                                value = doctorSummaries.size.toString(),
                                icon = Icons.Rounded.LocalHospital,
                                accentColor = LabBurgundy,
                                containerColor = LabBurgundyContainer.copy(alpha = 0.45f),
                                onClick = { onViewModeChange(ReportsViewMode.DOCTOR_WISE) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Sleek Pill Patient / Doctor Search Field
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search patient name, code, or doctor...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search")
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_reports_input")
                    )
                }

                // View Mode Switcher: Date-Wise vs Doctor-Wise
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = viewMode == ReportsViewMode.DATE_WISE,
                            onClick = { onViewModeChange(ReportsViewMode.DATE_WISE) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            label = {
                                Text(
                                    text = "Date-Wise (${filteredReports.size})",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            modifier = Modifier.testTag("mode_date_wise")
                        )
                        SegmentedButton(
                            selected = viewMode == ReportsViewMode.DOCTOR_WISE,
                            onClick = { onViewModeChange(ReportsViewMode.DOCTOR_WISE) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            label = {
                                Text(
                                    text = "Doctor-Wise (${doctorSummaries.size})",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            modifier = Modifier.testTag("mode_doctor_wise")
                        )
                    }
                }

                // Date Filter Chips Strip
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(DateFilterPreset.entries) { preset ->
                            val selected = datePreset == preset
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    when (preset) {
                                        DateFilterPreset.SINGLE_DATE -> showSingleDatePicker = true
                                        DateFilterPreset.CUSTOM_RANGE -> showDateRangePicker = true
                                        else -> onSelectDatePreset(preset)
                                    }
                                },
                                leadingIcon = if (preset == DateFilterPreset.SINGLE_DATE || preset == DateFilterPreset.CUSTOM_RANGE) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                label = {
                                    val text = if (selected && (preset == DateFilterPreset.SINGLE_DATE || preset == DateFilterPreset.CUSTOM_RANGE)) {
                                        periodLabel
                                    } else preset.label
                                    Text(text)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                ),
                                modifier = Modifier.testTag("date_filter_${preset.name.lowercase()}")
                            )
                        }
                    }
                }

                // Report Status Filter Chips (All / Pending / Ready / Delivered)
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = statusFilter == null,
                                onClick = { onSelectStatusFilter(null) },
                                label = { Text("All Status") },
                                modifier = Modifier.testTag("status_filter_all")
                            )
                        }
                        items(ReportStatus.entries) { st ->
                            FilterChip(
                                selected = statusFilter == st,
                                onClick = { onSelectStatusFilter(if (statusFilter == st) null else st) },
                                label = { Text(st.label) },
                                modifier = Modifier.testTag("status_filter_${st.code.lowercase()}")
                            )
                        }
                    }
                }

                // Active Doctor Filter Banner (when viewing a specific doctor's reports)
                if (selectedDoctorKey != null && selectedDoctorDisplayName != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalHospital,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Doctor Filter: $selectedDoctorDisplayName",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${filteredReports.size} report${if (filteredReports.size == 1) "" else "s"} • $periodLabel",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    FilledTonalButton(
                                        onClick = {
                                            onExportDoctorWisePdf(selectedDoctorDisplayName, filteredReports)
                                        },
                                        enabled = filteredReports.isNotEmpty() && !isGeneratingPdf,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("export_selected_doctor_pdf_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PictureAsPdf,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Doctor PDF")
                                    }
                                    IconButton(
                                        onClick = { onSelectDoctorFilter(null, null) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear doctor filter"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Export Action Bar
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (viewMode == ReportsViewMode.DATE_WISE) {
                                        "Date-Wise Register ($periodLabel)"
                                    } else {
                                        "Doctor-Wise Summary ($periodLabel)"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${filteredReports.size} patient${if (filteredReports.size == 1) "" else "s"} across ${doctorSummaries.size} doctor${if (doctorSummaries.size == 1) "" else "s"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (viewMode == ReportsViewMode.DATE_WISE) {
                                            if (selectedDoctorKey != null && selectedDoctorDisplayName != null) {
                                                onExportDoctorWisePdf(selectedDoctorDisplayName, filteredReports)
                                            } else {
                                                onExportDateWisePdf()
                                            }
                                        } else {
                                            onExportAllDoctorsPdf()
                                        }
                                    },
                                    enabled = filteredReports.isNotEmpty() && !isGeneratingPdf,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("export_register_pdf_button")
                                ) {
                                    if (isGeneratingPdf) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.PictureAsPdf,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (viewMode == ReportsViewMode.DATE_WISE) "Register PDF" else "All Doctors PDF",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                if (viewMode == ReportsViewMode.DOCTOR_WISE) {
                                    FilledTonalButton(
                                        onClick = onExportMonthlyReferralPdf,
                                        enabled = doctorSummaries.isNotEmpty() && !isGeneratingPdf,
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("export_monthly_referral_pdf_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Summarize,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Referral ₹ PDF",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Error Banner if Firestore listener encountered an issue
                if (errorMessage != null) {
                    item {
                        Surface(
                            color = AlertCrimsonContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = AlertCrimson
                                )
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AlertCrimson
                                )
                            }
                        }
                    }
                }

                if (isLoading && filteredReports.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = "Syncing lab reports...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (filteredReports.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = if (allReportsCount == 0) {
                                        "No saved reports yet"
                                    } else {
                                        "No reports match this filter"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (allReportsCount == 0) {
                                        "Generate any patient PDF on the first tab and it will sync instantly across all 3 devices."
                                    } else {
                                        "Try clearing search text or switching date filter to All Dates."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (viewMode == ReportsViewMode.DOCTOR_WISE) {
                    items(doctorSummaries, key = { "doc_${it.normalizedKey}" }) { summary ->
                        DoctorSummaryCard(
                            summary = summary,
                            isGeneratingPdf = isGeneratingPdf,
                            onViewDoctorReports = {
                                onSelectDoctorFilter(summary.normalizedKey, summary.doctorDisplayName)
                                onViewModeChange(ReportsViewMode.DATE_WISE)
                            },
                            onExportDoctorPdf = {
                                onExportDoctorWisePdf(summary.doctorDisplayName, summary.reports)
                            }
                        )
                    }
                } else {
                    groupedByDate.forEach { (dateDisplay, dateReports) ->
                        item(key = "header_$dateDisplay") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = dateDisplay,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${dateReports.size} Report${if (dateReports.size == 1) "" else "s"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        items(dateReports, key = { it.id }) { report ->
                            SavedReportCard(
                                report = report,
                                onOpenPdf = { onOpenReportPdf(report) },
                                onOpenBillPdf = { onOpenReportBillPdf(report) },
                                onEditBill = { onEditReportBill(report) },
                                onShareWhatsAppSummary = { onShareReportSummary(report) },
                                onCycleStatus = { onCycleReportStatus(report) },
                                onEdit = { onEditReport(report) },
                                onDelete = { reportPendingDelete = report },
                                onTapDoctor = {
                                    val key = report.referredByNormalized.ifBlank {
                                        ReportQueryHelper.normalizeDoctorName(report.referredBy)
                                    }
                                    onSelectDoctorFilter(
                                        key,
                                        ReportQueryHelper.displayDoctorName(report.referredBy)
                                    )
                                }
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun DoctorSummaryCard(
    summary: DoctorReportSummary,
    isGeneratingPdf: Boolean,
    onViewDoctorReports: () -> Unit,
    onExportDoctorPdf: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("doctor_card_${summary.normalizedKey.ifEmpty { "self" }}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalHospital,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.doctorDisplayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Latest: ${summary.latestDateDisplay}" +
                                if (summary.totalBilled > 0) {
                                    " • Billed ₹${summary.totalBilled} • Paid ₹${summary.totalCollected}"
                                } else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = NormalTealContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${summary.reportCount} Patient${if (summary.reportCount == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = NormalTeal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDoctorReports,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("View Reports")
                }
                Button(
                    onClick = onExportDoctorPdf,
                    enabled = !isGeneratingPdf,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Doctor PDF")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedReportCard(
    report: SyncedLabReport,
    onOpenPdf: () -> Unit,
    onOpenBillPdf: () -> Unit,
    onEditBill: () -> Unit,
    onShareWhatsAppSummary: () -> Unit,
    onCycleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTapDoctor: () -> Unit
) {
    val doctorLabel = ReportQueryHelper.displayDoctorName(report.referredBy)
    val panelTitles = remember(report.panels) { report.panelShortTitles() }
    val status = remember(report.values) { ReportExtrasCodec.getStatus(report.values) }
    val billing = remember(report.values) { ReportExtrasCodec.getBilling(report.values) }

    val (statusBg, statusFg) = when (status) {
        ReportStatus.PENDING -> Color(0xFFFFF3E0) to Color(0xFFB45309)
        ReportStatus.READY -> NormalTealContainer to NormalTeal
        ReportStatus.DELIVERED -> ClinicalSlateContainer to ClinicalSlateBlue
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_report_card_${report.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(if (report.abnormalCount > 0L) AlertCrimson else NormalTeal)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = report.patientName.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val meta = buildString {
                                if (report.patientCode.isNotBlank()) {
                                    append(report.patientCode)
                                    append(" • ")
                                }
                                append(report.age.ifBlank { "--" })
                                append("Y/")
                                append(report.sex)
                            }
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = statusBg,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onCycleStatus)
                                .testTag("cycle_status_${report.id}")
                        ) {
                            Text(
                                text = "${status.label} ↻",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (report.abnormalCount > 0L) {
                            Surface(
                                color = AlertCrimsonContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${report.abnormalCount} Flagged",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AlertCrimson,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Tappable Doctor chip + Billing pill + Test Panels
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onTapDoctor)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalHospital,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = doctorLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    if (billing.isConfigured) {
                        Surface(
                            color = if (billing.dueAmount > 0) AlertCrimsonContainer else NormalTealContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onEditBill)
                                .testTag("edit_bill_chip_${report.id}")
                        ) {
                            Text(
                                text = if (billing.dueAmount > 0) {
                                    "₹${billing.netAmount} • Due ₹${billing.dueAmount} ✎"
                                } else {
                                    "Paid ₹${billing.cleanPaid} (${billing.paymentMode}) ✎"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (billing.dueAmount > 0) AlertCrimson else NormalTeal,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onEditBill)
                                .testTag("add_bill_chip_${report.id}")
                        ) {
                            Text(
                                text = "+ Edit Bill",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    panelTitles.forEach { panel ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = panel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(
                    thickness = 0.6.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpenPdf,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.0f)
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = onOpenBillPdf,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bill", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = onShareWhatsAppSummary,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = NormalTealContainer,
                            contentColor = NormalTeal
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(44.dp)
                            .testTag("whatsapp_summary_${report.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Summarize,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WA", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    FilledTonalIconButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(10.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit report",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete report",
                            tint = AlertCrimson
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RegisterKpiTile(
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
