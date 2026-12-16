package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CbcCalculator
import com.example.model.CbcReportInput
import com.example.model.ClinicalTemplatesCatalog
import com.example.model.LabProfile
import com.example.model.LabTestCatalog
import com.example.model.ReportExtrasCodec
import com.example.model.RowEditOverride
import com.example.model.TestPanelId
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer
import kotlin.math.roundToInt

private data class EditableReportRow(
    val id: String,
    val panelTitle: String,
    val defaultLabel: String,
    val defaultUnit: String,
    val defaultNormal: String,
    val isCustom: Boolean,
    var label: String,
    var value: String,
    var unit: String,
    var normalRange: String,
    var flag: String, // "", "H", "L", "A", "N"
    var hidden: Boolean
)

private fun nextCycleFlag(current: String): String = when (current.uppercase()) {
    "" -> "H"
    "H" -> "L"
    "L" -> "A"
    "A" -> "N"
    else -> ""
}

private fun flagChipLabel(flag: String): String = when (flag.uppercase()) {
    "H" -> "↑ High"
    "L" -> "↓ Low"
    "A" -> "Red Flag"
    "N" -> "Normal"
    else -> "Auto"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FullReportEditorDialog(
    input: CbcReportInput,
    profile: LabProfile,
    onDismiss: () -> Unit,
    onApplyEdits: (
        updatedInput: CbcReportInput,
        headerOffsetMm: Int,
        doctorName: String,
        doctorQual: String,
        doctorReg: String,
        technicianLabel: String
    ) -> Unit
) {
    val existingEdits = remember(input) { ReportExtrasCodec.getRowEdits(input.values) }

    var headerOffsetMm by remember(profile.headerOffsetMm) {
        mutableIntStateOf(profile.headerOffsetMm.coerceIn(-12, 45))
    }

    var patientName by remember(input) { mutableStateOf(input.patientName) }
    var age by remember(input) { mutableStateOf(input.age) }
    var sex by remember(input) { mutableStateOf(input.sex.ifBlank { "Male" }) }
    var patientCode by remember(input) { mutableStateOf(input.patientCode) }
    var phone by remember(input) { mutableStateOf(input.patientPhone) }
    var referredBy by remember(input) { mutableStateOf(input.referredBy) }
    var receivedOn by remember(input) { mutableStateOf(input.receivedOn) }
    var reportedOn by remember(input) { mutableStateOf(input.reportedOn) }
    var remarks by remember(input) { mutableStateOf(input.remarks) }

    var doctorName by remember(profile) { mutableStateOf(profile.rightDoctorName) }
    var doctorQual by remember(profile) { mutableStateOf(profile.rightDoctorQualification) }
    var doctorReg by remember(profile) { mutableStateOf(profile.rightDoctorReg) }
    var technicianLabel by remember(profile) { mutableStateOf(profile.technicianLabel) }

    val initialRows = remember(input) {
        val list = mutableListOf<EditableReportRow>()
        val panels = CbcCalculator.activePanels(input).ifEmpty {
            if (input.customTests.isNotEmpty()) emptyList() else listOf(TestPanelId.CBC)
        }
        panels.forEach { panelId ->
            if (panelId == TestPanelId.CULTURE_SENSITIVITY || panelId == TestPanelId.HISTOPATHOLOGY || panelId == TestPanelId.WIDAL) {
                return@forEach
            }
            val panelTests = LabTestCatalog.testsForPanel(panelId)
            val candidateTests = if (panelId == TestPanelId.CBC) {
                panelTests.filter { def ->
                    val ov = existingEdits[def.id]
                    val rawVal = ov?.value ?: input.valueOf(def.id)
                    def.groupHeading != "EXTENDED CBC INDICES" || rawVal.isNotBlank() || ov != null
                }
            } else {
                panelTests.filter { def ->
                    val ov = existingEdits[def.id]
                    val rawVal = ov?.value ?: input.valueOf(def.id)
                    !(panelId == TestPanelId.SEMEN && def.id == ClinicalTemplatesCatalog.SEMEN_IMPRESSION) &&
                        (rawVal.isNotBlank() || ov != null)
                }
            }
            candidateTests.forEach { def ->
                val ov = existingEdits[def.id]
                list += EditableReportRow(
                    id = def.id,
                    panelTitle = panelId.shortTitle,
                    defaultLabel = def.label,
                    defaultUnit = def.unit,
                    defaultNormal = def.normalRangeText,
                    isCustom = false,
                    label = ov?.label ?: def.label,
                    value = ov?.value ?: input.valueOf(def.id),
                    unit = ov?.unit ?: def.unit,
                    normalRange = ov?.normal ?: def.normalRangeText,
                    flag = ov?.flag.orEmpty(),
                    hidden = ov?.hidden == true
                )
            }
        }
        input.customTests.forEach { custom ->
            val ov = existingEdits[custom.key]
            list += EditableReportRow(
                id = custom.key,
                panelTitle = "Custom",
                defaultLabel = custom.name,
                defaultUnit = custom.unit,
                defaultNormal = custom.normalRange,
                isCustom = true,
                label = ov?.label ?: custom.name,
                value = ov?.value ?: custom.result,
                unit = ov?.unit ?: custom.unit,
                normalRange = ov?.normal ?: custom.normalRange,
                flag = if (ov?.flag?.isNotEmpty() == true) ov.flag else custom.manualFlag,
                hidden = ov?.hidden == true
            )
        }
        list
    }

    val rows = remember(input) {
        mutableStateListOf<EditableReportRow>().apply { addAll(initialRows) }
    }

    // Inline add custom row fields
    var newRowName by remember { mutableStateOf("") }
    var newRowValue by remember { mutableStateOf("") }
    var newRowUnit by remember { mutableStateOf("") }
    var newRowNormal by remember { mutableStateOf("") }
    var pendingCustomCounter by remember { mutableIntStateOf(1) }

    fun applyAllEdits() {
        var nextValues = input.values.toMutableMap()
        val overrides = LinkedHashMap<String, RowEditOverride>()

        rows.forEach { row ->
            if (row.id.startsWith("__new_custom_")) {
                if (!row.hidden && row.label.trim().isNotEmpty() && row.value.trim().isNotEmpty()) {
                    nextValues = ReportExtrasCodec.addCustomTest(
                        values = nextValues,
                        name = row.label,
                        result = row.value,
                        unit = row.unit,
                        normalRange = row.normalRange,
                        manualFlag = row.flag
                    ).toMutableMap()
                }
                return@forEach
            }
            if (!row.isCustom) {
                val trimmedVal = row.value.trim()
                if (trimmedVal.isEmpty()) {
                    nextValues.remove(row.id)
                } else {
                    nextValues[row.id] = trimmedVal
                }
            }
            val labelOverride = row.label.trim().takeIf { it != row.defaultLabel }
            val unitOverride = row.unit.trim().takeIf { it != row.defaultUnit }
            val normalOverride = row.normalRange.trim().takeIf { it != row.defaultNormal }
            val valOverride = if (row.isCustom) row.value.trim() else null
            val flagOverride = row.flag.trim().uppercase()
            val ov = RowEditOverride(
                label = labelOverride,
                value = valOverride,
                unit = unitOverride,
                normal = normalOverride,
                flag = flagOverride,
                hidden = row.hidden
            )
            if (ov.isMeaningful()) {
                overrides[row.id] = ov
            }
        }

        var mapAfterMeta = ReportExtrasCodec.withRowEdits(nextValues, overrides)
        if (newRowName.trim().isNotEmpty() && newRowValue.trim().isNotEmpty()) {
            mapAfterMeta = ReportExtrasCodec.addCustomTest(
                values = mapAfterMeta,
                name = newRowName,
                result = newRowValue,
                unit = newRowUnit,
                normalRange = newRowNormal
            )
        }
        mapAfterMeta = ReportExtrasCodec.withPatientPhone(mapAfterMeta, phone)
        mapAfterMeta = ReportExtrasCodec.withRemarks(mapAfterMeta, remarks)

        val updatedInput = input.copy(
            patientName = patientName.trim(),
            age = age.trim(),
            sex = sex.ifBlank { "Male" },
            patientCode = patientCode.trim(),
            referredBy = referredBy.trim(),
            receivedOn = receivedOn.trim(),
            reportedOn = reportedOn.trim(),
            values = mapAfterMeta
        )

        onApplyEdits(
            updatedInput,
            headerOffsetMm.coerceIn(-12, 45),
            doctorName.trim(),
            doctorQual.trim(),
            doctorReg.trim(),
            technicianLabel.trim()
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 780.dp)
                .testTag("full_report_editor_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "Full Report Editor (Pre-Print)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Edit header space, patient, tests, flags, remarks & doctor before PDF",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close report editor"
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Header Height / Top Print Space Adjuster
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Print Header Height / Top Space",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = NormalTealContainer
                                ) {
                                    Text(
                                        text = if (headerOffsetMm > 0) "+${headerOffsetMm} mm" else "${headerOffsetMm} mm",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = NormalTeal,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Slider(
                                value = headerOffsetMm.toFloat(),
                                onValueChange = { headerOffsetMm = it.roundToInt().coerceIn(-12, 45) },
                                valueRange = -12f..45f,
                                modifier = Modifier.testTag("report_editor_header_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { headerOffsetMm = (headerOffsetMm - 2).coerceIn(-12, 45) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("report_editor_header_minus")
                                ) {
                                    Text("-2 mm")
                                }
                                OutlinedButton(
                                    onClick = { headerOffsetMm = 0 },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text("Default 0")
                                }
                                OutlinedButton(
                                    onClick = { headerOffsetMm = (headerOffsetMm + 2).coerceIn(-12, 45) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("report_editor_header_plus")
                                ) {
                                    Text("+2 mm")
                                }
                            }
                        }
                    }

                    // 2. Patient Header Box Fields
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Patient Header Details",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = patientName,
                                onValueChange = { patientName = it },
                                label = { Text("Patient Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = age,
                                    onValueChange = { age = it },
                                    label = { Text("Age") },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.75f)
                                )
                                OutlinedTextField(
                                    value = patientCode,
                                    onValueChange = { patientCode = it },
                                    label = { Text("Patient Code") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.25f)
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Male", "Female", "Other").forEach { option ->
                                    FilterChip(
                                        selected = sex.equals(option, ignoreCase = true),
                                        onClick = { sex = option },
                                        label = { Text(option) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = referredBy,
                                    onValueChange = { referredBy = it },
                                    label = { Text("Referred By") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Phone") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = receivedOn,
                                    onValueChange = { receivedOn = it },
                                    label = { Text("Received On") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = reportedOn,
                                    onValueChange = { reportedOn = it },
                                    label = { Text("Reported On") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 3. Editable Report Rows
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Editable Test Rows (${rows.count { !it.hidden }}/${rows.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(
                                    onClick = {
                                        for (i in rows.indices) {
                                            val r = rows[i]
                                            rows[i] = r.copy(
                                                label = r.defaultLabel,
                                                unit = r.defaultUnit,
                                                normalRange = r.defaultNormal,
                                                flag = "",
                                                hidden = false
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reset Rows")
                                }
                            }

                            rows.forEachIndexed { idx, row ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (row.hidden) {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${row.panelTitle}${if (row.hidden) " (Hidden)" else ""}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (row.hidden) AlertCrimson else MaterialTheme.colorScheme.primary
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                val isRed = row.flag in listOf("H", "L", "A")
                                                FilterChip(
                                                    selected = row.flag.isNotEmpty(),
                                                    onClick = {
                                                        rows[idx] = row.copy(flag = nextCycleFlag(row.flag))
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = if (isRed) AlertCrimsonContainer else NormalTealContainer,
                                                        selectedLabelColor = if (isRed) AlertCrimson else NormalTeal
                                                    ),
                                                    label = {
                                                        Text(
                                                            text = flagChipLabel(row.flag),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                )
                                                IconButton(
                                                    onClick = {
                                                        rows[idx] = row.copy(hidden = !row.hidden)
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (row.hidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                        contentDescription = if (row.hidden) "Restore row" else "Hide row",
                                                        tint = if (row.hidden) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        if (!row.hidden) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = row.label,
                                                    onValueChange = { rows[idx] = row.copy(label = it) },
                                                    label = { Text("Parameter") },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1.35f)
                                                )
                                                OutlinedTextField(
                                                    value = row.value,
                                                    onValueChange = { rows[idx] = row.copy(value = it) },
                                                    label = { Text("Result") },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(0.95f)
                                                )
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = row.unit,
                                                    onValueChange = { rows[idx] = row.copy(unit = it) },
                                                    label = { Text("Unit") },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(0.8f)
                                                )
                                                OutlinedTextField(
                                                    value = row.normalRange,
                                                    onValueChange = { rows[idx] = row.copy(normalRange = it) },
                                                    label = { Text("Normal Range") },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1.2f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Add custom test row directly before print
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "+ Add Extra Report Row",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = newRowName,
                                    onValueChange = { newRowName = it },
                                    label = { Text("Test Name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.3f)
                                )
                                OutlinedTextField(
                                    value = newRowValue,
                                    onValueChange = { newRowValue = it },
                                    label = { Text("Result") },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newRowUnit,
                                    onValueChange = { newRowUnit = it },
                                    label = { Text("Unit") },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.75f)
                                )
                                OutlinedTextField(
                                    value = newRowNormal,
                                    onValueChange = { newRowNormal = it },
                                    label = { Text("Normal Range") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.05f)
                                )
                                Button(
                                    onClick = {
                                        val cleanN = newRowName.trim()
                                        val cleanV = newRowValue.trim()
                                        if (cleanN.isNotEmpty() && cleanV.isNotEmpty()) {
                                            rows.add(
                                                EditableReportRow(
                                                    id = "__new_custom_${pendingCustomCounter++}",
                                                    panelTitle = "New Custom",
                                                    defaultLabel = cleanN,
                                                    defaultUnit = newRowUnit.trim(),
                                                    defaultNormal = newRowNormal.trim(),
                                                    isCustom = true,
                                                    label = cleanN,
                                                    value = cleanV,
                                                    unit = newRowUnit.trim(),
                                                    normalRange = newRowNormal.trim(),
                                                    flag = "",
                                                    hidden = false
                                                )
                                            )
                                            newRowName = ""
                                            newRowValue = ""
                                            newRowUnit = ""
                                            newRowNormal = ""
                                        }
                                    },
                                    enabled = newRowName.trim().isNotEmpty() && newRowValue.trim().isNotEmpty(),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("full_report_add_row_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add Row",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Add")
                                }
                            }
                        }
                    }

                    // 4. Remarks & Doctor Signature Footer
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Clinical Remarks & Signatory Footer",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = remarks,
                                onValueChange = { remarks = it.take(240) },
                                label = { Text("Report Note / Remarks") },
                                minLines = 2,
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = doctorName,
                                    onValueChange = { doctorName = it },
                                    label = { Text("Doctor Name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = doctorQual,
                                    onValueChange = { doctorQual = it },
                                    label = { Text("Qualification") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = doctorReg,
                                    onValueChange = { doctorReg = it },
                                    label = { Text("Reg. No.") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = technicianLabel,
                                    onValueChange = { technicianLabel = it },
                                    label = { Text("Technician Label") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Footer Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = { applyAllEdits() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1.35f)
                            .height(48.dp)
                            .testTag("full_report_editor_apply")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Apply & Refresh PDF", color = Color.White, maxLines = 1)
                    }
                }
            }
        }
    }
}
