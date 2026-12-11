package com.example

import com.example.model.CbcReportInput
import com.example.model.LabProfile
import com.example.model.ReportBillingInfo
import com.example.model.ReportExtrasCodec
import com.example.model.ReportStatus
import com.example.model.WhatsAppSummaryBuilder
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsAppSummaryBuilderTest {

    private val profile = LabProfile(
        labName = "SERUM GROUP",
        mobile = "Mob.- 6201551500"
    )

    @Test
    fun `english summary highlights flagged abnormal tests and balance due`() {
        var values = mapOf(
            "hb" to "9.4",
            "wbc" to "14200",
            "plt" to "2.1"
        )
        values = ReportExtrasCodec.withStatus(values, ReportStatus.READY)
        values = ReportExtrasCodec.withRemarks(values, "Correlate clinically.")
        values = ReportExtrasCodec.withBilling(
            values,
            ReportBillingInfo(totalAmount = 600, discount = 0, paidAmount = 350, paymentMode = "Cash")
        )

        val input = CbcReportInput(
            patientName = "Ramesh Kumar",
            age = "34",
            sex = "Male",
            patientCode = "140/11/MU04",
            reportedOn = "11/12/2026",
            values = values
        )

        val summary = WhatsAppSummaryBuilder.buildSummary(input, profile, hindi = false)
        assertTrue(summary.contains("SERUM GROUP"))
        assertTrue(summary.contains("RAMESH KUMAR"))
        assertTrue(summary.contains("Flagged / Attention Values (2)"))
        assertTrue(summary.contains("Hemoglobin*: 9.4 g/dl (↓ Low)"))
        assertTrue(summary.contains("Leucocytes(WBC)*: 14200 /cumm (↑ High)"))
        assertTrue(summary.contains("Balance Due: ₹250"))
        assertTrue(summary.contains("Correlate clinically."))
    }

    @Test
    fun `hindi summary translates headings tests status and due amount`() {
        var values = mapOf(
            "hb" to "9.4",
            "widal_o" to "1:320",
            "widal_result" to "POSITIVE"
        )
        values = ReportExtrasCodec.withStatus(values, ReportStatus.READY)
        values = ReportExtrasCodec.withBilling(
            values,
            ReportBillingInfo(totalAmount = 500, discount = 0, paidAmount = 250, paymentMode = "UPI")
        )

        val input = CbcReportInput(
            patientName = "Sita Devi",
            age = "28",
            sex = "Female",
            patientCode = "140/11/MU05",
            reportedOn = "11/12/2026",
            values = values
        )

        val summary = WhatsAppSummaryBuilder.buildSummary(input, profile, hindi = true)
        assertTrue(summary.contains("लैब रिपोर्ट सारांश"))
        assertTrue(summary.contains("तैयार (Ready)"))
        assertTrue(summary.contains("महिला"))
        assertTrue(summary.contains("हीमोग्लोबिन (Hemoglobin)*: 9.4 g/dl (↓ कम)"))
        assertTrue(summary.contains("विडाल जांच (WIDAL TEST)*: पॉजिटिव (+) — S. Typhi O 1:320"))
        assertTrue(summary.contains("बकाया: ₹250"))
    }

    @Test
    fun `normal report shows green reassuring line and key values`() {
        val input = CbcReportInput(
            patientName = "Anil Verma",
            age = "30",
            sex = "Male",
            patientCode = "140/11/MU06",
            reportedOn = "11/12/2026",
            values = mapOf("hb" to "14.0", "plt" to "2.5", "fbs" to "92")
        )

        val enSummary = WhatsAppSummaryBuilder.buildSummary(input, profile, hindi = false)
        assertTrue(enSummary.contains("All tested parameters are within normal range."))
        assertTrue(enSummary.contains("Hemoglobin: *14.0* g/dl"))

        val hiSummary = WhatsAppSummaryBuilder.buildSummary(input, profile, hindi = true)
        assertTrue(hiSummary.contains("सभी जांचे सामान्य सीमा में हैं।"))
        assertTrue(hiSummary.contains("हीमोग्लोबिन (Hemoglobin): *14.0* g/dl"))
    }
}
