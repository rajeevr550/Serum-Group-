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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BillLineItem
import com.example.model.BillMetaInfo
import com.example.model.CbcReportInput
import com.example.model.LabRateListDefaults
import com.example.model.ReportBillingInfo
import com.example.model.ReportExtrasCodec
import com.example.model.TestPanelId
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer

private data class EditableBillRow(
    val id: Int,
    var title: String,
    var amountText: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BillEditorDialog(
    input: CbcReportInput,
    panelRates: Map<TestPanelId, Int>,
    onDismiss: () -> Unit,
    onSaveBill: (
        items: List<BillLineItem>,
        billing: ReportBillingInfo,
        meta: BillMetaInfo,
        openBillPdf: Boolean
    ) -> Unit
) {
    val initialMeta = remember(input) { ReportExtrasCodec.getBillMeta(input.values) }
    val initialBill = remember(input) { input.billingInfo }
    val initialItems = remember(input, panelRates) {
        LabRateListDefaults.buildBillLineItems(input, panelRates, input.selectedPackageId)
    }

    var nextRowId by remember { mutableStateOf(initialItems.size + 1) }
    val rows = remember(input) {
        mutableStateListOf<EditableBillRow>().apply {
            initialItems.forEachIndexed { idx, item ->
                add(EditableBillRow(idx + 1, item.title, item.amount.toString()))
            }
        }
    }

    var receiptNo by remember(input) { mutableStateOf(initialMeta.receiptNo) }
    var billDate by remember(input) { mutableStateOf(initialMeta.billDate) }
    var footerNote by remember(input) { mutableStateOf(initialMeta.note) }
    var discountText by remember(input) {
        mutableStateOf(if (initialBill.cleanDiscount > 0) initialBill.cleanDiscount.toString() else "")
    }
    var paymentMode by remember(input) {
        mutableStateOf(initialBill.paymentMode.ifBlank { "Cash" })
    }

    val grossTotal = rows.sumOf { it.amountText.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 0 }
    val cleanDiscount = (discountText.filter { it.isDigit() }.toIntOrNull() ?: 0).coerceIn(0, grossTotal)
    val netPayable = (grossTotal - cleanDiscount).coerceAtLeast(0)

    var paidText by remember(input) {
        mutableStateOf(
            when {
                initialBill.isConfigured -> initialBill.cleanPaid.toString()
                netPayable > 0 -> netPayable.toString()
                else -> ""
            }
        )
    }
    val cleanPaid = (paidText.filter { it.isDigit() }.toIntOrNull() ?: 0).coerceAtLeast(0)
    val balanceDue = (netPayable - cleanPaid).coerceAtLeast(0)

    fun buildPayload(): Triple<List<BillLineItem>, ReportBillingInfo, BillMetaInfo> {
        val cleanedItems = rows.mapNotNull { row ->
            val t = row.title.trim()
            val amt = row.amountText.filter { it.isDigit() }.toIntOrNull() ?: 0
            if (t.isEmpty()) null else BillLineItem(t, amt.coerceIn(0, 99999))
        }
        val finalTotal = cleanedItems.sumOf { it.amount }
        val finalDisc = (discountText.filter { it.isDigit() }.toIntOrNull() ?: 0).coerceIn(0, finalTotal)
        val finalNet = (finalTotal - finalDisc).coerceAtLeast(0)
        val finalPaid = (paidText.filter { it.isDigit() }.toIntOrNull() ?: finalNet).coerceAtLeast(0)
        val billing = ReportBillingInfo(
            totalAmount = finalTotal,
            discount = finalDisc,
            paidAmount = finalPaid,
            paymentMode = paymentMode.ifBlank { "Cash" }
        )
        val meta = BillMetaInfo(
            receiptNo = receiptNo.trim(),
            billDate = billDate.trim(),
            note = footerNote.trim()
        )
        return Triple(cleanedItems, billing, meta)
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
                .fillMaxWidth(0.95f)
                .heightIn(max = 760.dp)
                .testTag("bill_editor_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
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
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "Edit Patient Bill / Receipt",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${input.patientName.ifBlank { "Patient" }} • ${input.patientCode}",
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
                            contentDescription = "Close bill editor"
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = receiptNo,
                            onValueChange = { receiptNo = it },
                            label = { Text("Receipt No") },
                            placeholder = { Text(input.patientCode.ifBlank { "LAB-01" }) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bill_editor_receipt_no")
                        )
                        OutlinedTextField(
                            value = billDate,
                            onValueChange = { billDate = it },
                            label = { Text("Bill Date") },
                            placeholder = { Text(input.reportedOn.ifBlank { input.receivedOn }) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bill_editor_date")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Itemized Charges (${rows.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = {
                                val auto = LabRateListDefaults.buildAutoBillLineItems(
                                    input = input,
                                    rates = panelRates,
                                    packageId = input.selectedPackageId
                                )
                                rows.clear()
                                auto.forEach { item ->
                                    rows.add(EditableBillRow(nextRowId++, item.title, item.amount.toString()))
                                }
                                val autoSum = auto.sumOf { it.amount }
                                val netAfterDisc = (autoSum - cleanDiscount).coerceAtLeast(0)
                                paidText = netAfterDisc.toString()
                            },
                            modifier = Modifier.testTag("bill_editor_reset_rates")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset from Tests")
                        }
                    }

                    // Quick add charge chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val quickCharges = listOf(
                            "Home Visit Charge" to 50,
                            "Sample Collection" to 30,
                            "Urgent Reporting" to 100
                        )
                        quickCharges.forEach { (label, fee) ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    rows.add(EditableBillRow(nextRowId++, label, fee.toString()))
                                },
                                label = { Text("+ $label ₹$fee", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    // Line Items
                    rows.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = row.title,
                                onValueChange = { updated ->
                                    rows[idx] = row.copy(title = updated)
                                },
                                label = { Text("Item ${idx + 1}") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.7f)
                                    .testTag("bill_item_title_$idx")
                            )
                            OutlinedTextField(
                                value = row.amountText,
                                onValueChange = { updated ->
                                    rows[idx] = row.copy(amountText = updated.filter { it.isDigit() }.take(5))
                                },
                                label = { Text("₹") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(0.8f)
                                    .testTag("bill_item_amt_$idx")
                            )
                            IconButton(
                                onClick = {
                                    if (rows.size > 1) {
                                        rows.removeAt(idx)
                                    } else {
                                        rows[idx] = row.copy(title = "", amountText = "0")
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove bill item",
                                    tint = AlertCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            rows.add(EditableBillRow(nextRowId++, "Additional Charge", "0"))
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bill_editor_add_item")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Bill Item")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = discountText,
                            onValueChange = { discountText = it.filter { ch -> ch.isDigit() }.take(5) },
                            label = { Text("Discount ₹") },
                            placeholder = { Text("0") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bill_editor_discount")
                        )
                        OutlinedTextField(
                            value = paidText,
                            onValueChange = { paidText = it.filter { ch -> ch.isDigit() }.take(5) },
                            label = { Text("Paid ₹") },
                            placeholder = { Text(netPayable.toString()) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bill_editor_paid")
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ReportBillingInfo.PAYMENT_MODES.forEach { mode ->
                            FilterChip(
                                selected = paymentMode.equals(mode, ignoreCase = true),
                                onClick = { paymentMode = mode },
                                label = { Text(mode, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        FilterChip(
                            selected = false,
                            onClick = { paidText = netPayable.toString() },
                            label = {
                                Text(
                                    text = "Mark Full Paid (₹$netPayable)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NormalTeal
                                )
                            }
                        )
                    }

                    OutlinedTextField(
                        value = footerNote,
                        onValueChange = { footerNote = it.take(160) },
                        label = { Text("Receipt Footer Note") },
                        placeholder = { Text("e.g. Collect report after 6 PM") },
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bill_editor_note")
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (balanceDue > 0) AlertCrimsonContainer.copy(alpha = 0.5f) else NormalTealContainer.copy(alpha = 0.6f),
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
                                    text = "Gross ₹$grossTotal • Disc ₹$cleanDiscount • Net ₹$netPayable",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (balanceDue > 0) {
                                        "Paid ₹$cleanPaid ($paymentMode) • Due ₹$balanceDue"
                                    } else {
                                        "Paid in Full ₹$cleanPaid ($paymentMode)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (balanceDue > 0) AlertCrimson else NormalTeal
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Footer buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val (items, billing, meta) = buildPayload()
                            onSaveBill(items, billing, meta, false)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("bill_editor_save")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Bill", maxLines = 1)
                    }

                    Button(
                        onClick = {
                            val (items, billing, meta) = buildPayload()
                            onSaveBill(items, billing, meta, true)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("bill_editor_save_pdf")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save & Bill PDF", maxLines = 1)
                    }
                }
            }
        }
    }
}
