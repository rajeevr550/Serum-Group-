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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.ReceiptLong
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CbcCalculator
import com.example.model.CbcReportInput
import com.example.model.LabPackagePreset
import com.example.model.LabPackagesCatalog
import com.example.model.LabRateListDefaults
import com.example.model.PatientHistoryMatcher
import com.example.model.ReportBillingInfo
import com.example.model.ReportExtrasCodec
import com.example.model.ReportQueryHelper
import com.example.model.ReportStatus
import com.example.model.SyncedLabReport
import com.example.model.TestPanelId
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabPackagesStrip(
    input: CbcReportInput,
    selectedPanel: TestPanelId,
    onApplyPackage: (LabPackagePreset) -> Unit,
    onClearPackage: () -> Unit,
    onSelectPanel: (TestPanelId) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePkg = remember(input.selectedPackageId) {
        LabPackagesCatalog.findById(input.selectedPackageId)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MedicalServices,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "1-Tap Lab Packages",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (activePkg != null) {
                    TextButton(
                        onClick = onClearPackage,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear package",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Clear", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(LabPackagesCatalog.presets, key = { it.id }) { pkg ->
                    val isSelected = activePkg?.id == pkg.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { onApplyPackage(pkg) },
                        label = {
                            Text(
                                text = "${pkg.title} • ₹${pkg.packageRate}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("pkg_chip_${pkg.id.lowercase()}")
                    )
                }
            }

            AnimatedVisibility(visible = activePkg != null) {
                if (activePkg != null) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "Package Tests (tap panel to enter values):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activePkg.panels.forEach { panel ->
                                val filled = CbcCalculator.countFilledInPanel(input, panel)
                                val isCurrent = selectedPanel == panel
                                Surface(
                                    onClick = { onSelectPanel(panel) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isCurrent -> MaterialTheme.colorScheme.primary
                                        filled > 0 -> NormalTealContainer
                                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    border = BorderStroke(
                                        0.7.dp,
                                        if (filled > 0 && !isCurrent) NormalTeal.copy(alpha = 0.5f)
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (filled > 0) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = if (isCurrent) Color.White else NormalTeal,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Text(
                                            text = if (filled > 0) "${panel.shortTitle} ($filled)" else panel.shortTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = when {
                                                isCurrent -> Color.White
                                                filled > 0 -> NormalTeal
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReturningPatientHistoryCard(
    currentInput: CbcReportInput,
    matchingHistory: List<SyncedLabReport>,
    onApplyPreviousDetails: (SyncedLabReport) -> Unit,
    modifier: Modifier = Modifier
) {
    if (matchingHistory.isEmpty()) return
    val latestPrev = matchingHistory.first()
    val comparisons = remember(currentInput.values, latestPrev.id) {
        PatientHistoryMatcher.compareWithPrevious(currentInput, latestPrev)
    }
    var showComparison by rememberSaveable { mutableStateOf(false) }
    val prevDate = latestPrev.reportedOn.ifBlank {
        ReportQueryHelper.formatIsoToDisplay(latestPrev.reportDateIso)
    }
    val prevPhone = ReportExtrasCodec.getPatientPhone(latestPrev.values)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NormalTealContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, NormalTeal.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("returning_patient_history_card")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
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
                            .background(NormalTeal.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = NormalTeal,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Returning Patient (${matchingHistory.size} previous ${if (matchingHistory.size == 1) "visit" else "visits"})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NormalTeal
                        )
                        Text(
                            text = "${latestPrev.patientName} • ${latestPrev.age}Y/${latestPrev.sex} • Last: $prevDate" +
                                if (prevPhone.isNotBlank()) " • $prevPhone" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onApplyPreviousDetails(latestPrev) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("autofill_previous_patient_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Auto-Fill Details", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { showComparison = !showComparison },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("toggle_compare_history_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CompareArrows,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (comparisons.isNotEmpty()) "Compare (${comparisons.size})" else "Last Report",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            AnimatedVisibility(visible = showComparison) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = NormalTeal.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(6.dp))
                    if (comparisons.isEmpty()) {
                        Text(
                            text = "Previous visit ($prevDate): ${latestPrev.panelShortTitles().joinToString(", ")}. Enter matching test values above to compare side-by-side.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Previous ($prevDate) vs Current",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NormalTeal
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        comparisons.take(10).forEach { delta ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = delta.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1.2f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${delta.previousValue} → ${delta.currentValue}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (delta.deltaText != null) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Text(
                                            text = delta.deltaText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NormalTeal,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BillingAndStatusCard(
    input: CbcReportInput,
    panelRates: Map<TestPanelId, Int>,
    onUpdateStatus: (ReportStatus) -> Unit,
    onUpdateBilling: (ReportBillingInfo) -> Unit,
    onAutoCalculateBill: () -> Unit,
    onGenerateBillPdf: () -> Unit,
    onOpenBillEditor: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val billing = input.billingInfo
    val status = input.reportStatus
    val suggestedTotal = remember(input, panelRates) {
        LabRateListDefaults.calculateSuggestedTotal(input, panelRates, input.selectedPackageId)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expanded = !expanded }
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
                            imageVector = Icons.Rounded.CurrencyRupee,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Bill Receipt (₹) & Report Status",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val summaryLine = buildString {
                            append("Status: ${status.label}")
                            if (billing.isConfigured) {
                                append("  •  Net ₹${billing.netAmount}  •  Paid ₹${billing.cleanPaid}")
                                if (billing.dueAmount > 0) append("  •  Due ₹${billing.dueAmount}")
                            } else if (suggestedTotal > 0) {
                                append("  •  Est. ₹$suggestedTotal")
                            }
                        }
                        Text(
                            text = summaryLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (billing.dueAmount > 0) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (billing.dueAmount > 0) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse billing" else "Expand billing",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Always-accessible 1-Tap Report Status Selector
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ReportStatus.entries.forEachIndexed { idx, item ->
                    SegmentedButton(
                        selected = status == item,
                        onClick = { onUpdateStatus(item) },
                        shape = SegmentedButtonDefaults.itemShape(idx, ReportStatus.entries.size),
                        label = {
                            Text(
                                text = item.label,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier.testTag("status_btn_${item.code.lowercase()}")
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (suggestedTotal > 0) "Rate-List Estimate: ₹$suggestedTotal" else "Patient Billing (₹)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = onAutoCalculateBill,
                            modifier = Modifier.testTag("auto_calc_bill_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Auto-Fill Rate")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = if (billing.cleanTotal == 0) "" else billing.cleanTotal.toString(),
                            onValueChange = { raw ->
                                val num = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
                                onUpdateBilling(billing.copy(totalAmount = num))
                            },
                            label = { Text("Total ₹") },
                            placeholder = { Text(if (suggestedTotal > 0) "$suggestedTotal" else "0") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bill_total_input")
                        )
                        OutlinedTextField(
                            value = if (billing.cleanDiscount == 0) "" else billing.cleanDiscount.toString(),
                            onValueChange = { raw ->
                                val num = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
                                onUpdateBilling(billing.copy(discount = num))
                            },
                            label = { Text("Disc ₹") },
                            placeholder = { Text("0") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bill_discount_input")
                        )
                        OutlinedTextField(
                            value = if (billing.cleanPaid == 0) "" else billing.cleanPaid.toString(),
                            onValueChange = { raw ->
                                val num = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
                                onUpdateBilling(billing.copy(paidAmount = num))
                            },
                            label = { Text("Paid ₹") },
                            placeholder = { Text("${billing.netAmount}") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bill_paid_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ReportBillingInfo.PAYMENT_MODES.forEach { mode ->
                            FilterChip(
                                selected = billing.paymentMode.equals(mode, ignoreCase = true),
                                onClick = { onUpdateBilling(billing.copy(paymentMode = mode)) },
                                label = { Text(mode, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        if (billing.netAmount > 0 && billing.dueAmount > 0) {
                            FilterChip(
                                selected = false,
                                onClick = { onUpdateBilling(billing.copy(paidAmount = billing.netAmount)) },
                                label = {
                                    Text(
                                        "Mark Full Paid (₹${billing.netAmount})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NormalTeal,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Net / Paid / Due Summary Strip + Print Receipt Button
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (billing.dueAmount > 0) AlertCrimsonContainer.copy(alpha = 0.5f) else NormalTealContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Net Payable: ₹${billing.netAmount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (billing.dueAmount > 0) {
                                        "Balance Due: ₹${billing.dueAmount}"
                                    } else {
                                        "Paid in Full (${billing.paymentMode})"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (billing.dueAmount > 0) AlertCrimson else NormalTeal
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onOpenBillEditor,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("open_bill_editor_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit Bill", style = MaterialTheme.typography.labelMedium)
                                }
                                Button(
                                    onClick = onGenerateBillPdf,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("generate_bill_receipt_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Bill PDF", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
