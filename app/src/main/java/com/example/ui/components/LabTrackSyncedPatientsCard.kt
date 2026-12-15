package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CbcCalculator
import com.example.model.CbcReportInput
import com.example.model.LabTrackPatientEntry
import com.example.model.TestPanelId
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabTrackSyncedPatientsCard(
    patients: List<LabTrackPatientEntry>,
    activePatientId: String?,
    activePanels: List<TestPanelId>,
    activeTestNames: List<String>,
    selectedPanel: TestPanelId,
    input: CbcReportInput,
    onApplyPatient: (LabTrackPatientEntry) -> Unit,
    onDismissPatient: (String) -> Unit,
    onSelectPanel: (TestPanelId) -> Unit,
    onOpenLabTrackTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pendingCount = patients.count { !it.completedInLab }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("labtrack_synced_patients_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = NormalTealContainer.copy(alpha = 0.42f)
        ),
        border = BorderStroke(1.dp, NormalTeal.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Biotech,
                        contentDescription = null,
                        tint = NormalTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "LabTrack Pro Entries",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NormalTeal
                        )
                        Text(
                            text = if (pendingCount > 0) {
                                "$pendingCount pending (${patients.size} total in LabTrack) • Tap to fill"
                            } else {
                                "${patients.size} synced (all done) • Tap patient to reload"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TextButton(
                    onClick = onOpenLabTrackTab,
                    modifier = Modifier.testTag("labtrack_open_tab_btn")
                ) {
                    Text(
                        text = "LabTrack",
                        fontWeight = FontWeight.Bold,
                        color = NormalTeal
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "Open LabTrack Pro",
                        tint = NormalTeal,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(patients, key = { it.id }) { entry ->
                    val isActive = entry.id == activePatientId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                            entry.completedInLab -> MaterialTheme.colorScheme.surfaceContainerLow
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = when {
                                isActive -> MaterialTheme.colorScheme.primary
                                entry.completedInLab -> NormalTeal.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .width(214.dp)
                            .clickable { onApplyPatient(entry) }
                            .testTag("labtrack_patient_card_${entry.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = entry.patientName.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onDismissPatient(entry.id) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("labtrack_dismiss_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss synced patient",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            val metaParts = buildList {
                                if (entry.age.isNotBlank()) add("${entry.age}Y")
                                if (entry.sex.isNotBlank()) add(entry.sex.take(1))
                                if (entry.referredBy.isNotBlank()) add(entry.referredBy)
                                else if (entry.patientCode.isNotBlank()) add(entry.patientCode)
                            }
                            if (metaParts.isNotEmpty()) {
                                Text(
                                    text = metaParts.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                val badgeText = when {
                                    isActive -> "Loaded"
                                    entry.completedInLab -> "Done"
                                    else -> "Fill"
                                }
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = when {
                                        isActive -> MaterialTheme.colorScheme.primary
                                        entry.completedInLab -> NormalTealContainer
                                        else -> MaterialTheme.colorScheme.secondaryContainer
                                    }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        if (entry.completedInLab && !isActive) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = NormalTeal,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                        }
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isActive -> Color.White
                                                entry.completedInLab -> NormalTeal
                                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                                            }
                                        )
                                    }
                                }

                                val summaryInfo = buildList {
                                    if (entry.matchedPanels.isNotEmpty()) {
                                        add(entry.matchedPanels.take(2).joinToString("+") { it.shortTitle })
                                    } else if (entry.testNames.isNotEmpty()) {
                                        add(entry.testNames.take(2).joinToString(", "))
                                    }
                                    if (entry.totalAmount > 0) add("₹${entry.totalAmount}")
                                }.joinToString(" • ")

                                if (summaryInfo.isNotBlank()) {
                                    Text(
                                        text = summaryInfo,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NormalTeal,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (activePatientId != null && (activePanels.isNotEmpty() || activeTestNames.isNotEmpty())) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = NormalTeal.copy(alpha = 0.22f)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = "Ordered Tests from LabTrack Pro",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = NormalTeal
                    )
                    if (activePanels.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            activePanels.forEach { panel ->
                                val filled = CbcCalculator.countFilledInPanel(input, panel)
                                val isSel = selectedPanel == panel
                                FilterChip(
                                    selected = isSel,
                                    onClick = { onSelectPanel(panel) },
                                    label = {
                                        Text(
                                            text = if (filled > 0) "✓ ${panel.shortTitle} ($filled)" else panel.shortTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White,
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    modifier = Modifier.testTag("labtrack_panel_jump_${panel.name.lowercase()}")
                                )
                            }
                        }
                    }
                    if (activeTestNames.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Tests: ${activeTestNames.joinToString(", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
