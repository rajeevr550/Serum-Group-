package com.example.model

import java.util.Locale

enum class ReportStatus(
    val code: String,
    val label: String,
    val shortLabel: String
) {
    PENDING("PENDING", "Pending", "Pending"),
    READY("READY", "Ready", "Ready"),
    DELIVERED("DELIVERED", "Delivered", "Delivered");

    fun next(): ReportStatus = when (this) {
        PENDING -> READY
        READY -> DELIVERED
        DELIVERED -> PENDING
    }

    companion object {
        fun fromCode(raw: String?): ReportStatus {
            val clean = raw?.trim()?.uppercase(Locale.ROOT).orEmpty()
            return entries.firstOrNull { it.code == clean } ?: READY
        }
    }
}

data class ReportBillingInfo(
    val totalAmount: Int = 0,
    val discount: Int = 0,
    val paidAmount: Int = 0,
    val paymentMode: String = "Cash"
) {
    val cleanTotal: Int get() = totalAmount.coerceAtLeast(0)
    val cleanDiscount: Int get() = discount.coerceIn(0, cleanTotal)
    val netAmount: Int get() = (cleanTotal - cleanDiscount).coerceAtLeast(0)
    val cleanPaid: Int get() = paidAmount.coerceAtLeast(0)
    val dueAmount: Int get() = (netAmount - cleanPaid).coerceAtLeast(0)
    val isConfigured: Boolean get() = cleanTotal > 0 || cleanPaid > 0 || cleanDiscount > 0
    val isFullyPaid: Boolean get() = netAmount > 0 && dueAmount == 0

    fun encode(): String {
        if (!isConfigured) return ""
        val mode = paymentMode.replace("|", "/").trim().ifEmpty { "Cash" }.take(16)
        return "$cleanTotal|$cleanDiscount|$cleanPaid|$mode".take(60)
    }

    companion object {
        val PAYMENT_MODES = listOf("Cash", "UPI", "Card", "Online")

        fun decode(raw: String?): ReportBillingInfo {
            if (raw.isNullOrBlank()) return ReportBillingInfo()
            val parts = raw.split("|")
            val total = parts.getOrNull(0)?.trim()?.toIntOrNull()?.coerceAtLeast(0) ?: 0
            val discount = parts.getOrNull(1)?.trim()?.toIntOrNull()?.coerceAtLeast(0) ?: 0
            val paid = parts.getOrNull(2)?.trim()?.toIntOrNull()?.coerceAtLeast(0) ?: 0
            val mode = parts.getOrNull(3)?.trim()?.ifEmpty { "Cash" } ?: "Cash"
            return ReportBillingInfo(
                totalAmount = total,
                discount = discount,
                paidAmount = paid,
                paymentMode = mode
            )
        }
    }
}

data class LabPackagePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val panels: List<TestPanelId>,
    val packageRate: Int
)

object LabPackagesCatalog {
    val presets: List<LabPackagePreset> = listOf(
        LabPackagePreset(
            id = "FEVER_PROFILE",
            title = "Fever Profile",
            subtitle = "CBC • Widal • Malaria/Dengue",
            panels = listOf(TestPanelId.CBC, TestPanelId.WIDAL, TestPanelId.FEVER_SEROLOGY),
            packageRate = 650
        ),
        LabPackagePreset(
            id = "ANC_PREGNANCY",
            title = "ANC / Pregnancy",
            subtitle = "CBC • Blood Grp • Viral • Sugar • Urine • UPT",
            panels = listOf(
                TestPanelId.CBC,
                TestPanelId.HAEM_COAG,
                TestPanelId.VIRAL_SEROLOGY,
                TestPanelId.SUGAR,
                TestPanelId.URINE,
                TestPanelId.PREGNANCY
            ),
            packageRate = 1100
        ),
        LabPackagePreset(
            id = "LIVER_KIDNEY",
            title = "Liver & Kidney",
            subtitle = "LFT • KFT • Electrolytes",
            panels = listOf(TestPanelId.LFT, TestPanelId.KFT, TestPanelId.ELECTROLYTES),
            packageRate = 950
        ),
        LabPackagePreset(
            id = "DIABETES_PROFILE",
            title = "Diabetes Care",
            subtitle = "Blood Sugar • Lipid • KFT",
            panels = listOf(TestPanelId.SUGAR, TestPanelId.LIPID, TestPanelId.KFT),
            packageRate = 850
        ),
        LabPackagePreset(
            id = "HEART_LIPID",
            title = "Heart & Lipid",
            subtitle = "Lipid • Cardiac • Sugar",
            panels = listOf(TestPanelId.LIPID, TestPanelId.CARDIAC, TestPanelId.SUGAR),
            packageRate = 1200
        ),
        LabPackagePreset(
            id = "FULL_BODY",
            title = "Full Body Checkup",
            subtitle = "CBC • LFT • KFT • Sugar • Lipid • Thyroid • Urine",
            panels = listOf(
                TestPanelId.CBC,
                TestPanelId.LFT,
                TestPanelId.KFT,
                TestPanelId.SUGAR,
                TestPanelId.LIPID,
                TestPanelId.THYROID,
                TestPanelId.URINE
            ),
            packageRate = 1650
        )
    )

    fun findById(id: String?): LabPackagePreset? {
        if (id.isNullOrBlank()) return null
        return presets.firstOrNull { it.id == id }
    }
}

data class BillLineItem(
    val title: String,
    val amount: Int
)

data class BillMetaInfo(
    val receiptNo: String = "",
    val billDate: String = "",
    val note: String = ""
)

object LabRateListDefaults {
    const val DEFAULT_CUSTOM_TEST_RATE = 150

    val defaultRates: Map<TestPanelId, Int> = linkedMapOf(
        TestPanelId.CBC to 250,
        TestPanelId.LFT to 400,
        TestPanelId.SGPT_SGOT to 200,
        TestPanelId.KFT to 400,
        TestPanelId.SUGAR to 100,
        TestPanelId.LIPID to 450,
        TestPanelId.THYROID to 450,
        TestPanelId.WIDAL to 150,
        TestPanelId.FEVER_SEROLOGY to 350,
        TestPanelId.VIRAL_SEROLOGY to 450,
        TestPanelId.ELECTROLYTES to 350,
        TestPanelId.VIT_CARDIAC to 800,
        TestPanelId.CARDIAC to 650,
        TestPanelId.HORMONES to 750,
        TestPanelId.ARTHRITIS to 450,
        TestPanelId.URINE to 100,
        TestPanelId.PREGNANCY to 150,
        TestPanelId.STOOL_SEMEN to 120,
        TestPanelId.SEMEN to 300,
        TestPanelId.HAEM_COAG to 150,
        TestPanelId.ESR to 100,
        TestPanelId.COAGULATION to 350,
        TestPanelId.SPUTUM_CULTURE to 450,
        TestPanelId.CULTURE_SENSITIVITY to 600,
        TestPanelId.HISTOPATHOLOGY to 850,
        TestPanelId.TUMOR_MARKERS to 900
    )

    fun resolveRates(encoded: String): Map<TestPanelId, Int> {
        val resolved = LinkedHashMap<TestPanelId, Int>(defaultRates)
        if (encoded.isBlank()) return resolved
        encoded.split(",").forEach { entry ->
            val parts = entry.split("=")
            if (parts.size == 2) {
                val panel = TestPanelId.entries.firstOrNull { it.name == parts[0].trim() }
                val price = parts[1].trim().toIntOrNull()
                if (panel != null && price != null && price in 0..99999) {
                    resolved[panel] = price
                }
            }
        }
        return resolved
    }

    fun encodeRates(rates: Map<TestPanelId, Int>): String {
        return TestPanelId.entries.joinToString(",") { panel ->
            val price = (rates[panel] ?: defaultRates[panel] ?: 200).coerceIn(0, 99999)
            "${panel.name}=$price"
        }
    }

    fun buildAutoBillLineItems(
        input: CbcReportInput,
        rates: Map<TestPanelId, Int>,
        packageId: String? = input.selectedPackageId
    ): List<BillLineItem> {
        val activePanels = CbcCalculator.activePanels(input)
        val pkg = LabPackagesCatalog.findById(packageId)
        val items = mutableListOf<BillLineItem>()

        if (pkg != null && (activePanels.isEmpty() || pkg.panels.any { it in activePanels })) {
            items += BillLineItem("${pkg.title} Package (${pkg.subtitle})", pkg.packageRate)
            val extraPanels = activePanels.filterNot { it in pkg.panels }
            extraPanels.forEach { panel ->
                items += BillLineItem(panel.shortTitle, rates[panel] ?: defaultRates[panel] ?: 200)
            }
        } else if (activePanels.isNotEmpty()) {
            activePanels.forEach { panel ->
                items += BillLineItem(panel.shortTitle, rates[panel] ?: defaultRates[panel] ?: 200)
            }
        }

        input.customTests.forEach { custom ->
            items += BillLineItem(custom.name, DEFAULT_CUSTOM_TEST_RATE)
        }

        if (items.isEmpty()) {
            val fallbackRate = input.billingInfo.cleanTotal.takeIf { it > 0 }
                ?: (rates[TestPanelId.CBC] ?: defaultRates[TestPanelId.CBC] ?: 250)
            items += BillLineItem("Pathology Investigation Charges", fallbackRate)
        }
        return items
    }

    fun buildBillLineItems(
        input: CbcReportInput,
        rates: Map<TestPanelId, Int>,
        packageId: String? = input.selectedPackageId
    ): List<BillLineItem> {
        val edited = ReportExtrasCodec.getBillItems(input.values)
        if (!edited.isNullOrEmpty()) return edited
        return buildAutoBillLineItems(input, rates, packageId)
    }

    fun calculateSuggestedTotal(
        input: CbcReportInput,
        rates: Map<TestPanelId, Int>,
        packageId: String? = input.selectedPackageId
    ): Int {
        val edited = ReportExtrasCodec.getBillItems(input.values)
        if (!edited.isNullOrEmpty()) return edited.sumOf { it.amount }
        val activePanels = CbcCalculator.activePanels(input)
        val pkg = LabPackagesCatalog.findById(packageId)
        if (activePanels.isEmpty() && input.customTests.isEmpty() && pkg == null) return 0
        return buildAutoBillLineItems(input, rates, packageId).sumOf { it.amount }
    }
}

data class TestComparisonDelta(
    val testId: String,
    val label: String,
    val unit: String,
    val previousValue: String,
    val currentValue: String,
    val deltaText: String?,
    val previousDate: String
)

object PatientHistoryMatcher {

    fun normalizePhoneDigits(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length > 10) digits.takeLast(10) else digits
    }

    fun findMatchingReports(
        allReports: List<SyncedLabReport>,
        patientName: String,
        patientPhone: String,
        excludeReportId: String? = null
    ): List<SyncedLabReport> {
        val cleanPhone = normalizePhoneDigits(patientPhone)
        val cleanName = patientName.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
        if (cleanPhone.length < 7 && cleanName.length < 3) return emptyList()

        return allReports
            .filter { report ->
                if (excludeReportId != null && report.id == excludeReportId) return@filter false
                val reportPhone = normalizePhoneDigits(ReportExtrasCodec.getPatientPhone(report.values))
                val reportName = report.patientName.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")

                val phoneMatch = cleanPhone.length >= 7 && reportPhone.length >= 7 && reportPhone == cleanPhone
                val nameMatch = cleanName.length >= 3 && reportName.isNotEmpty() &&
                    (reportName == cleanName || reportName.contains(cleanName) || cleanName.contains(reportName))
                phoneMatch || nameMatch
            }
            .sortedWith(
                compareByDescending<SyncedLabReport> { it.reportDateIso }
                    .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
            .take(5)
    }

    fun compareWithPrevious(
        currentInput: CbcReportInput,
        previousReport: SyncedLabReport
    ): List<TestComparisonDelta> {
        val prevDate = previousReport.reportedOn.ifBlank {
            ReportQueryHelper.formatIsoToDisplay(previousReport.reportDateIso)
        }
        val rows = mutableListOf<TestComparisonDelta>()
        LabTestCatalog.allTests.forEach { def ->
            val prevVal = previousReport.values[def.id]?.trim().orEmpty()
            val curVal = currentInput.values[def.id]?.trim().orEmpty()
            if (prevVal.isNotEmpty() && curVal.isNotEmpty()) {
                val prevNum = prevVal.toDoubleOrNull()
                val curNum = curVal.toDoubleOrNull()
                val deltaText = if (prevNum != null && curNum != null) {
                    val diff = curNum - prevNum
                    when {
                        kotlin.math.abs(diff) < 0.005 -> "Same"
                        diff > 0 -> "+${formatDelta(diff)}"
                        else -> formatDelta(diff)
                    }
                } else if (prevVal.equals(curVal, ignoreCase = true)) {
                    "Same"
                } else {
                    "Changed"
                }
                rows += TestComparisonDelta(
                    testId = def.id,
                    label = def.label,
                    unit = def.unit,
                    previousValue = prevVal,
                    currentValue = curVal,
                    deltaText = deltaText,
                    previousDate = prevDate
                )
            }
        }
        return rows
    }

    private fun formatDelta(diff: Double): String {
        return if (kotlin.math.abs(diff) >= 100) {
            String.format(Locale.US, "%.0f", diff)
        } else if (kotlin.math.abs(diff) == kotlin.math.floor(kotlin.math.abs(diff))) {
            String.format(Locale.US, "%.0f", diff)
        } else {
            String.format(Locale.US, "%.2f", diff).trimEnd('0').trimEnd('.')
        }
    }
}
