package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CbcReportInput
import com.example.model.ClinicalTemplatePreset
import com.example.model.ClinicalTemplatesCatalog
import com.example.model.LabTestCatalog
import com.example.model.TestPanelId
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberContainer
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CultureSensitivityEditorCard(
    input: CbcReportInput,
    onUpdateTestValue: (String, String) -> Unit,
    onApplyPreset: (clearKeys: List<String>, presetValues: Map<String, String>, toastMessage: String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val specimen = input.valueOf(ClinicalTemplatesCatalog.CS_SPECIMEN)
    val result = input.valueOf(ClinicalTemplatesCatalog.CS_RESULT)
    val organism = input.valueOf(ClinicalTemplatesCatalog.CS_ORGANISM)
    val colony = input.valueOf(ClinicalTemplatesCatalog.CS_COLONY)
    val incubation = input.valueOf(ClinicalTemplatesCatalog.CS_INCUBATION)
    val method = input.valueOf(ClinicalTemplatesCatalog.CS_METHOD)
    val interpretation = input.valueOf(ClinicalTemplatesCatalog.CS_INTERPRETATION)

    val selectedAb = remember(input.values) { ClinicalTemplatesCatalog.selectedAntibiotics(input.values) }
    val sensitiveCount = remember(selectedAb) { selectedAb.count { it.second == "S" } }
    val intermediateCount = remember(selectedAb) { selectedAb.count { it.second == "I" } }
    val resistantCount = remember(selectedAb) { selectedAb.count { it.second == "R" } }
    val isGrowth = remember(input.values) { ClinicalTemplatesCatalog.isCultureGrowth(input.values) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1-Tap Bacteriology Preset Strip
        TemplatePresetStripCard(
            title = "CULTURE & SENSITIVITY TEMPLATES",
            subtitle = "1-tap Urine, Blood, or Pus C/S presets (No Growth or Growth + S/I/R)",
            icon = Icons.Rounded.Biotech,
            presets = ClinicalTemplatesCatalog.CULTURE_PRESETS,
            onSelectPreset = { preset ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onApplyPreset(
                    ClinicalTemplatesCatalog.CULTURE_ALL_KEYS,
                    preset.values,
                    "Loaded ${preset.title}"
                )
            }
        )

        // Culture Details Card
        TemplateCard(
            title = "BACTERIOLOGY CULTURE DETAILS",
            icon = Icons.Rounded.Science,
            trailingBadge = {
                val badgeBg = if (isGrowth) AlertCrimsonContainer else NormalTealContainer
                val badgeFg = if (isGrowth) AlertCrimson else NormalTeal
                val badgeText = when {
                    result.isBlank() && selectedAb.isEmpty() -> "Ready"
                    isGrowth -> "Growth Isolated"
                    else -> "No Growth"
                }
                Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = badgeText,
                        color = badgeFg,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        ) {
            // Specimen
            TemplateFieldWithChips(
                label = "Specimen",
                placeholder = "e.g. Urine (Mid-Stream)",
                value = specimen,
                options = ClinicalTemplatesCatalog.CULTURE_SPECIMENS,
                testTag = "input_cs_specimen",
                onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.CS_SPECIMEN, it) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Culture Result
            TemplateFieldWithChips(
                label = "Culture Result",
                placeholder = "e.g. No Growth / Significant Growth",
                value = result,
                options = ClinicalTemplatesCatalog.CULTURE_RESULTS,
                testTag = "input_cs_result",
                onValueChange = { newVal ->
                    onUpdateTestValue(ClinicalTemplatesCatalog.CS_RESULT, newVal)
                    if (newVal.equals("No Growth", ignoreCase = true) && interpretation.isBlank()) {
                        onUpdateTestValue(
                            ClinicalTemplatesCatalog.CS_INTERPRETATION,
                            "No significant bacterial growth isolated in the given specimen."
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Incubation
            TemplateFieldWithChips(
                label = "Incubation",
                placeholder = "e.g. 48 hours at 37°C (Aerobic)",
                value = incubation,
                options = ClinicalTemplatesCatalog.CULTURE_INCUBATIONS,
                testTag = "input_cs_incubation",
                onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.CS_INCUBATION, it) }
            )

            AnimatedVisibility(visible = isGrowth || organism.isNotBlank() || colony.isNotBlank()) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    TemplateFieldWithChips(
                        label = "Organism Isolated",
                        placeholder = "e.g. Escherichia coli",
                        value = organism,
                        options = ClinicalTemplatesCatalog.CULTURE_ORGANISMS,
                        testTag = "input_cs_organism",
                        onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.CS_ORGANISM, it) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    TemplateFieldWithChips(
                        label = "Colony Count / Direct Smear",
                        placeholder = "e.g. > 10^5 CFU/ml",
                        value = colony,
                        options = ClinicalTemplatesCatalog.CULTURE_COLONIES,
                        testTag = "input_cs_colony",
                        onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.CS_COLONY, it) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    TemplateFieldWithChips(
                        label = "Sensitivity Method",
                        placeholder = "Kirby-Bauer Disc Diffusion",
                        value = method,
                        options = listOf("Kirby-Bauer Disc Diffusion", "Automated MIC (VITEK)"),
                        testTag = "input_cs_method",
                        onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.CS_METHOD, it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = interpretation,
                onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.CS_INTERPRETATION, it) },
                label = { Text("Interpretation / Clinical Comment") },
                placeholder = { Text("No significant bacterial growth isolated in the given specimen.") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_cs_interpretation")
            )
        }

        // Interactive Antibiotic Sensitivity (S / I / R) Table Card
        TemplateCard(
            title = "ANTIBIOTIC SENSITIVITY (S / I / R)",
            icon = Icons.Rounded.Medication,
            trailingBadge = {
                if (selectedAb.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SirCountBadge("S:$sensitiveCount", NormalTealContainer, NormalTeal)
                        SirCountBadge("I:$intermediateCount", CautionAmberContainer, CautionAmber)
                        SirCountBadge("R:$resistantCount", AlertCrimsonContainer, AlertCrimson)
                    }
                }
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tap S (Sensitive), I (Intermediate), or R (Resistant). Leave '—' to omit from PDF.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (selectedAb.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            ClinicalTemplatesCatalog.ANTIBIOTICS.forEach { ab ->
                                if (input.valueOf(ab.id).isNotBlank()) {
                                    onUpdateTestValue(ab.id, "")
                                }
                            }
                        },
                        modifier = Modifier.testTag("clear_sir_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ClearAll,
                            contentDescription = "Clear all antibiotic selections",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            ClinicalTemplatesCatalog.ANTIBIOTICS.forEachIndexed { idx, ab ->
                val grade = input.valueOf(ab.id).trim().uppercase()
                AntibioticSirRow(
                    antibioticId = ab.id,
                    antibioticName = ab.name,
                    selectedGrade = grade,
                    onSelectGrade = { next ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateTestValue(ab.id, next)
                    }
                )
                if (idx < ClinicalTemplatesCatalog.ANTIBIOTICS.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AntibioticSirRow(
    antibioticId: String,
    antibioticName: String,
    selectedGrade: String,
    onSelectGrade: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = antibioticName,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selectedGrade.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selectedGrade.isNotBlank()) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(
                "" to "—",
                "S" to "S",
                "I" to "I",
                "R" to "R"
            ).forEach { (code, label) ->
                val active = selectedGrade == code
                val bgColor = when {
                    active && code == "S" -> NormalTeal
                    active && code == "I" -> CautionAmber
                    active && code == "R" -> AlertCrimson
                    active && code == "" -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.surfaceContainerLowest
                }
                val fgColor = when {
                    active && code.isNotEmpty() -> Color.White
                    !active && code == "S" -> NormalTeal
                    !active && code == "I" -> CautionAmber
                    !active && code == "R" -> AlertCrimson
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val borderColor = when {
                    code == "S" -> NormalTeal.copy(alpha = if (active) 1f else 0.4f)
                    code == "I" -> CautionAmber.copy(alpha = if (active) 1f else 0.4f)
                    code == "R" -> AlertCrimson.copy(alpha = if (active) 1f else 0.4f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .size(width = 36.dp, height = 38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectGrade(code) }
                        .testTag("sir_${antibioticId}_${code.ifEmpty { "none" }}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = fgColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SirCountBadge(text: String, container: Color, content: Color) {
    Surface(color = container, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = text,
            color = content,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun HistopathologyEditorCard(
    input: CbcReportInput,
    onUpdateTestValue: (String, String) -> Unit,
    onApplyPreset: (clearKeys: List<String>, presetValues: Map<String, String>, toastMessage: String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val studyType = input.valueOf(ClinicalTemplatesCatalog.HISTO_TYPE)
    val specimen = input.valueOf(ClinicalTemplatesCatalog.HISTO_SPECIMEN)
    val clinical = input.valueOf(ClinicalTemplatesCatalog.HISTO_CLINICAL)
    val gross = input.valueOf(ClinicalTemplatesCatalog.HISTO_GROSS)
    val microscopy = input.valueOf(ClinicalTemplatesCatalog.HISTO_MICROSCOPY)
    val impression = input.valueOf(ClinicalTemplatesCatalog.HISTO_IMPRESSION)
    val advice = input.valueOf(ClinicalTemplatesCatalog.HISTO_ADVICE)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TemplatePresetStripCard(
            title = "HISTOPATHOLOGY / CYTOLOGY TEMPLATES",
            subtitle = "1-tap Biopsy, FNAC, Pap Smear & Fluid Cytology descriptive formats",
            icon = Icons.Rounded.Description,
            presets = ClinicalTemplatesCatalog.HISTO_PRESETS,
            onSelectPreset = { preset ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onApplyPreset(
                    ClinicalTemplatesCatalog.HISTO_ALL_KEYS,
                    preset.values,
                    "Loaded ${preset.title}"
                )
            }
        )

        TemplateCard(
            title = "DESCRIPTIVE PATHOLOGY REPORT",
            icon = Icons.Rounded.Description
        ) {
            TemplateFieldWithChips(
                label = "Study / Report Type",
                placeholder = "e.g. CYTOLOGY (FNAC)",
                value = studyType,
                options = ClinicalTemplatesCatalog.HISTO_STUDY_TYPES,
                testTag = "input_histo_type",
                onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.HISTO_TYPE, it) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = specimen,
                onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.HISTO_SPECIMEN, it) },
                label = { Text("Specimen / Biopsy Site") },
                placeholder = { Text("e.g. Right cervical lymph node — FNAC smears") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_histo_specimen")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = clinical,
                onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.HISTO_CLINICAL, it) },
                label = { Text("Clinical History / Notes") },
                placeholder = { Text("Brief clinical presentation & indication") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_histo_clinical")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = gross,
                onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.HISTO_GROSS, it) },
                label = { Text("Gross / Macroscopic Examination") },
                placeholder = { Text("Size, colour, consistency, smears prepared...") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_histo_gross")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = microscopy,
                onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.HISTO_MICROSCOPY, it) },
                label = { Text("Microscopic Examination") },
                placeholder = { Text("Detailed cellular & architectural histomorphology...") },
                minLines = 3,
                maxLines = 7,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_histo_microscopy")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "FINAL IMPRESSION / DIAGNOSIS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = impression,
                        onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.HISTO_IMPRESSION, it) },
                        placeholder = { Text("e.g. REACTIVE LYMPHOID HYPERPLASIA — NEGATIVE FOR MALIGNANCY") },
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_histo_impression")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = advice,
                onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.HISTO_ADVICE, it) },
                label = { Text("Advice / Clinical Correlation") },
                placeholder = { Text("e.g. Correlate clinically and radiologically.") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_histo_advice")
            )
        }
    }
}

@Composable
fun SemenClinicalTemplateHeader(
    onApplyPreset: (clearKeys: List<String>, presetValues: Map<String, String>, toastMessage: String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val semenKeys = remember {
        LabTestCatalog.testsForPanel(TestPanelId.SEMEN).map { it.id }
    }
    TemplatePresetStripCard(
        title = "SEMEN ANALYSIS WHO TEMPLATES",
        subtitle = "1-tap Normozoospermia, Oligozoospermia, Asthenozoospermia, or Azoospermia",
        icon = Icons.Rounded.Science,
        presets = ClinicalTemplatesCatalog.SEMEN_PRESETS,
        onSelectPreset = { preset ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onApplyPreset(semenKeys, preset.values, "Loaded ${preset.title}")
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SemenImpressionCard(
    input: CbcReportInput,
    onUpdateTestValue: (String, String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val impression = input.valueOf(ClinicalTemplatesCatalog.SEMEN_IMPRESSION)
    TemplateCard(
        title = "SEMEN CLINICAL IMPRESSION",
        icon = Icons.Rounded.FactCheck
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ClinicalTemplatesCatalog.SEMEN_IMPRESSION_OPTIONS.forEach { option ->
                val shortLabel = option.substringBefore("(").substringBefore("—").trim()
                val active = impression.startsWith(shortLabel, ignoreCase = true)
                SuggestionChip(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateTestValue(ClinicalTemplatesCatalog.SEMEN_IMPRESSION, option)
                    },
                    label = {
                        Text(
                            text = shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = if (active) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = impression,
            onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.SEMEN_IMPRESSION, it) },
            label = { Text("Clinical Impression (prints in highlighted PDF box)") },
            placeholder = { Text("Normozoospermia (Normal Semen Parameters as per WHO Criteria)") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_semen_impression")
        )
    }
}

@Composable
fun WidalClinicalNotesCard(
    input: CbcReportInput,
    onUpdateTestValue: (String, String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val method = input.valueOf(ClinicalTemplatesCatalog.WIDAL_METHOD)
    val impression = input.valueOf(ClinicalTemplatesCatalog.WIDAL_IMPRESSION)

    TemplateCard(
        title = "WIDAL METHOD & INTERPRETATION",
        icon = Icons.Rounded.FactCheck,
        trailingBadge = {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val autoNote = ClinicalTemplatesCatalog.suggestedWidalImpression(input.values)
                        if (method.isBlank()) {
                            onUpdateTestValue(ClinicalTemplatesCatalog.WIDAL_METHOD, "Slide Agglutination Method")
                        }
                        onUpdateTestValue(ClinicalTemplatesCatalog.WIDAL_IMPRESSION, autoNote)
                    }
                    .testTag("widal_auto_interpret_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Auto generate Widal interpretation",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Auto Interpret",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    ) {
        TemplateFieldWithChips(
            label = "Test Method",
            placeholder = "Slide Agglutination Method",
            value = method,
            options = listOf("Slide Agglutination Method", "Tube Agglutination Method"),
            testTag = "input_widal_method",
            onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.WIDAL_METHOD, it) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = impression,
            onValueChange = { onUpdateTestValue(ClinicalTemplatesCatalog.WIDAL_IMPRESSION, it) },
            label = { Text("Clinical Interpretation / Comment") },
            placeholder = { Text("Tap 'Auto Interpret' or type custom clinical comment...") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_widal_impression")
        )
    }
}

@Composable
private fun TemplatePresetStripCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    presets: List<ClinicalTemplatePreset>,
    onSelectPreset: (ClinicalTemplatePreset) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 14.dp)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(presets, key = { it.id }) { preset ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectPreset(preset) }
                            .testTag("preset_${preset.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TemplateFieldWithChips(
    label: String,
    placeholder: String,
    value: String,
    options: List<String>,
    testTag: String,
    onValueChange: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
        if (options.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                options.forEach { opt ->
                    val selected = value.equals(opt, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onValueChange(if (selected) "" else opt)
                        },
                        label = {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(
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
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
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
