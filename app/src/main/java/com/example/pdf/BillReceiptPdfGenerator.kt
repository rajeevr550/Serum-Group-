package com.example.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.LabImageStorage
import com.example.model.CbcReportInput
import com.example.model.LabProfile
import com.example.model.LabRateListDefaults
import com.example.model.ReportExtrasCodec
import java.io.File
import java.io.FileOutputStream

object BillReceiptPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_LEFT = 36f
    private const val MARGIN_RIGHT = 559f
    private const val CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT

    private val COLOR_BURGUNDY = Color.rgb(123, 36, 59)
    private val COLOR_HEADER_BG = Color.rgb(245, 242, 241)
    private val COLOR_INK = Color.rgb(28, 27, 28)
    private val COLOR_MUTED = Color.rgb(92, 86, 88)
    private val COLOR_BLUE_TEXT = Color.rgb(24, 58, 110)
    private val COLOR_BOX_BG = Color.rgb(244, 247, 252)
    private val COLOR_BORDER = Color.rgb(156, 174, 204)
    private val COLOR_RULE = Color.rgb(218, 214, 212)
    private val COLOR_TEAL = Color.rgb(15, 118, 110)
    private val COLOR_TEAL_BG = Color.rgb(230, 247, 245)
    private val COLOR_RED = Color.rgb(198, 40, 40)
    private val COLOR_RED_BG = Color.rgb(253, 236, 236)

    fun generateBillReceiptPdf(
        context: Context,
        input: CbcReportInput,
        profile: LabProfile
    ): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = input.patientName.trim()
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "Patient" }
        val outFile = File(dir, "Bill_Receipt_${safeName}.pdf")

        val rates = profile.resolvedPanelRates()
        val lineItems = LabRateListDefaults.buildBillLineItems(input, rates, input.selectedPackageId)
        val rawBilling = input.billingInfo
        val billMeta = ReportExtrasCodec.getBillMeta(input.values)
        val computedTotal = lineItems.sumOf { it.amount }
        val total = if (rawBilling.cleanTotal > 0) rawBilling.cleanTotal else computedTotal
        val discount = rawBilling.cleanDiscount.coerceAtMost(total)
        val netPayable = (total - discount).coerceAtLeast(0)
        val paid = if (rawBilling.isConfigured) rawBilling.cleanPaid else netPayable
        val due = (netPayable - paid).coerceAtLeast(0)
        val hindi = profile.reportInHindi
        val currency = if (hindi) "₹" else "Rs. "
        val paymentMode = rawBilling.paymentMode.ifBlank { "Cash" }
        val displayPaymentMode = LabReportHindiTranslator.paymentMode(paymentMode, hindi)

        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
        val canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        // Outer receipt frame (clean half-to-full A4 invoice look)
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_RULE
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(RectF(24f, 22f, PAGE_WIDTH - 24f, 640f), 8f, 8f, framePaint)

        // Header Band
        val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_HEADER_BG
            style = Paint.Style.FILL
        }
        canvas.drawRect(25f, 23f, PAGE_WIDTH - 25f, 102f, headerBg)

        val logo = LabImageStorage.loadBitmap(profile.logoImagePath)
        val titleStartX = if (logo != null) {
            drawBitmapFitInside(canvas, logo, RectF(38f, 34f, 92f, 88f))
            logo.recycle()
            104f
        } else {
            MARGIN_LEFT
        }

        val labTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            textSize = 18.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(profile.labName, titleStartX, 54f, labTitlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(profile.centreSubtitle, titleStartX, 68f, subPaint)

        val addrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8.4f
        }
        canvas.drawText("${profile.address}  •  ${profile.mobile}", titleStartX, 82f, addrPaint)

        // Receipt Pill on Right
        val badgeRect = RectF(424f, 36f, MARGIN_RIGHT, 62f)
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(badgeRect, 5f, 5f, badgeBg)
        val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            if (hindi) "नकद रसीद / बिल" else "CASH RECEIPT / BILL",
            (badgeRect.left + badgeRect.right) / 2f,
            52.5f,
            badgeText
        )

        val receiptNoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8.3f
            textAlign = Paint.Align.RIGHT
        }
        val receiptNoLabel = if (hindi) "रसीद नं:" else "Receipt No:"
        val dateLabel = if (hindi) "दिनांक:" else "Date:"
        val displayReceiptNo = billMeta.receiptNo.ifBlank { input.patientCode.ifBlank { "LAB-01" } }
        val displayBillDate = billMeta.billDate.ifBlank { input.reportedOn.ifBlank { input.receivedOn } }
        canvas.drawText("$receiptNoLabel $displayReceiptNo", MARGIN_RIGHT, 78f, receiptNoPaint)
        canvas.drawText("$dateLabel $displayBillDate", MARGIN_RIGHT, 91f, receiptNoPaint)

        // Patient Summary Box
        val boxRect = RectF(MARGIN_LEFT, 116f, MARGIN_RIGHT, 174f)
        val boxBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BOX_BG
            style = Paint.Style.FILL
        }
        val boxBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }
        canvas.drawRoundRect(boxRect, 5f, 5f, boxBg)
        canvas.drawRoundRect(boxRect, 5f, 5f, boxBorder)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8.6f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val ageSex = LabReportHindiTranslator.ageSexFormatted(input.age, input.sex.ifBlank { "Male" }, hindi)
        val defaultPatient = if (hindi) "मरीज" else "WALK-IN PATIENT"
        val defaultRef = if (hindi) "स्वयं" else "Self / Walk-in"
        val refText = input.referredBy.trim().let {
            if (it.isEmpty()) defaultRef
            else if (hindi && it.equals("Self", ignoreCase = true)) "स्वयं"
            else it
        }

        canvas.drawText(if (hindi) "मरीज का नाम:" else "Patient Name:", MARGIN_LEFT + 10f, 134f, labelPaint)
        canvas.drawText(input.patientName.trim().uppercase().ifEmpty { defaultPatient }, MARGIN_LEFT + 82f, 134f, valuePaint)
        canvas.drawText(if (hindi) "उम्र / लिंग:" else "Age / Sex:", MARGIN_LEFT + 10f, 150f, labelPaint)
        canvas.drawText(ageSex, MARGIN_LEFT + 82f, 150f, valuePaint)
        canvas.drawText(if (hindi) "रेफर डॉक्टर:" else "Referred By:", MARGIN_LEFT + 10f, 166f, labelPaint)
        canvas.drawText(refText, MARGIN_LEFT + 82f, 166f, valuePaint)

        canvas.drawText(if (hindi) "मोबाइल:" else "Mobile:", 368f, 134f, labelPaint)
        canvas.drawText(input.patientPhone.ifBlank { "—" }, 436f, 134f, valuePaint)
        canvas.drawText(if (hindi) "भुगतान माध्यम:" else "Payment Mode:", 368f, 150f, labelPaint)
        canvas.drawText(displayPaymentMode, 436f, 150f, valuePaint)
        canvas.drawText(if (hindi) "रिपोर्ट स्थिति:" else "Report Status:", 368f, 166f, labelPaint)
        canvas.drawText(
            LabReportHindiTranslator.reportStatusLabel(input.reportStatus.name, input.reportStatus.label, hindi),
            436f,
            166f,
            valuePaint
        )

        // Itemized Table Header
        var y = 192f
        val tblHeaderBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(234, 229, 228)
            style = Paint.Style.FILL
        }
        canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + 20f, tblHeaderBg)

        val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(if (hindi) "क्र." else "#", MARGIN_LEFT + 8f, y + 13.5f, thPaint)
        canvas.drawText(if (hindi) "जांच / टेस्ट पैनल" else "INVESTIGATION / TEST PANEL", MARGIN_LEFT + 34f, y + 13.5f, thPaint)
        thPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(if (hindi) "राशि (₹)" else "AMOUNT (Rs.)", MARGIN_RIGHT - 10f, y + 13.5f, thPaint)
        thPaint.textAlign = Paint.Align.LEFT

        y += 22f
        val rowText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.2f
        }
        val rowAmt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.3f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_RULE
            strokeWidth = 0.6f
        }

        val maxItems = 12
        lineItems.take(maxItems).forEachIndexed { idx, item ->
            y += 18f
            canvas.drawText("${idx + 1}.", MARGIN_LEFT + 8f, y, rowText)
            val safeTitle = if (item.title.length > 58) item.title.take(55) + "..." else item.title
            canvas.drawText(safeTitle, MARGIN_LEFT + 34f, y, rowText)
            canvas.drawText("$currency${item.amount}", MARGIN_RIGHT - 10f, y, rowAmt)
            canvas.drawLine(MARGIN_LEFT, y + 5f, MARGIN_RIGHT, y + 5f, dividerPaint)
        }

        // Totals Box (Bottom Right) + Payment Status Stamp (Bottom Left)
        val totalsTop = (y + 20f).coerceAtLeast(380f).coerceAtMost(470f)
        val stampRect = RectF(MARGIN_LEFT, totalsTop + 10f, MARGIN_LEFT + 170f, totalsTop + 66f)
        val isPaid = due == 0
        val stampBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPaid) COLOR_TEAL_BG else COLOR_RED_BG
            style = Paint.Style.FILL
        }
        val stampBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPaid) COLOR_TEAL else COLOR_RED
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        canvas.drawRoundRect(stampRect, 6f, 6f, stampBg)
        canvas.drawRoundRect(stampRect, 6f, 6f, stampBorder)

        val stampTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPaid) COLOR_TEAL else COLOR_RED
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val stampSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPaid) COLOR_TEAL else COLOR_RED
            textSize = 8.4f
            textAlign = Paint.Align.CENTER
        }
        val stampCx = (stampRect.left + stampRect.right) / 2f
        val paidStampText = if (hindi) {
            if (isPaid) "पूर्ण भुगतान प्राप्त" else "बकाया: ₹$due"
        } else {
            if (isPaid) "PAID IN FULL" else "BALANCE DUE: Rs. $due"
        }
        canvas.drawText(paidStampText, stampCx, totalsTop + 34f, stampTitle)
        canvas.drawText(
            if (hindi) "माध्यम: $displayPaymentMode" else "Mode: $paymentMode",
            stampCx,
            totalsTop + 52f,
            stampSub
        )

        // Totals Summary Table on Right
        val sumLeft = 338f
        val sumRect = RectF(sumLeft, totalsTop, MARGIN_RIGHT, totalsTop + 98f)
        canvas.drawRoundRect(sumRect, 6f, 6f, boxBg)
        canvas.drawRoundRect(sumRect, 6f, 6f, boxBorder)

        fun drawSummaryRow(rowY: Float, label: String, value: String, bold: Boolean = false, color: Int = COLOR_INK) {
            val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = if (bold) color else COLOR_MUTED
                textSize = if (bold) 9.8f else 9f
                typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
            }
            val vp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                textSize = if (bold) 10.2f else 9.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(label, sumLeft + 12f, rowY, lp)
            canvas.drawText(value, MARGIN_RIGHT - 12f, rowY, vp)
        }

        drawSummaryRow(totalsTop + 18f, if (hindi) "कुल राशि" else "Gross Total", "$currency$total")
        drawSummaryRow(totalsTop + 35f, if (hindi) "छूट" else "Discount", "- $currency$discount")
        canvas.drawLine(sumLeft + 10f, totalsTop + 42f, MARGIN_RIGHT - 10f, totalsTop + 42f, dividerPaint)
        drawSummaryRow(totalsTop + 58f, if (hindi) "देय राशि" else "Net Payable", "$currency$netPayable", bold = true, color = COLOR_BLUE_TEXT)
        drawSummaryRow(
            totalsTop + 74f,
            if (hindi) "भुगतान ($displayPaymentMode)" else "Paid ($paymentMode)",
            "$currency$paid",
            bold = false,
            color = COLOR_TEAL
        )
        drawSummaryRow(
            totalsTop + 90f,
            if (hindi) "बकाया राशि" else "Balance Due",
            "$currency$due",
            bold = true,
            color = if (due > 0) COLOR_RED else COLOR_TEAL
        )

        // Footer Signature & Note
        val sigLineY = 602f
        canvas.drawLine(MARGIN_LEFT, 566f, MARGIN_RIGHT, 566f, dividerPaint)
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }
        val customNote = billMeta.note.ifBlank {
            if (hindi) "कृपया प्रिंटेड रिपोर्ट लेते समय यह रसीद साथ लाएं।" else "Please bring this receipt when collecting your printed report."
        }
        canvas.drawText(
            customNote,
            MARGIN_LEFT,
            586f,
            notePaint
        )
        canvas.drawText(
            LabReportHindiTranslator.footerTagline(profile.footerTagline, hindi),
            MARGIN_LEFT,
            600f,
            notePaint
        )

        val authSignPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(if (hindi) "अधिकृत हस्ताक्षर" else "Authorized Signatory", MARGIN_RIGHT, sigLineY, authSignPaint)
        val labSignSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(profile.labName, MARGIN_RIGHT, sigLineY + 13f, labSignSub)

        document.finishPage(page)
        FileOutputStream(outFile).use { fos -> document.writeTo(fos) }
        document.close()
        return outFile
    }

    private fun drawBitmapFitInside(canvas: Canvas, bitmap: Bitmap, bounds: RectF) {
        if (bitmap.width <= 0 || bitmap.height <= 0) return
        val scale = minOf(bounds.width() / bitmap.width.toFloat(), bounds.height() / bitmap.height.toFloat())
        val drawW = bitmap.width * scale
        val drawH = bitmap.height * scale
        val left = bounds.left + (bounds.width() - drawW) / 2f
        val top = bounds.top + (bounds.height() - drawH) / 2f
        val dst = RectF(left, top, left + drawW, top + drawH)
        val src = Rect(0, 0, bitmap.width, bitmap.height)
        canvas.drawBitmap(bitmap, src, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }
}
