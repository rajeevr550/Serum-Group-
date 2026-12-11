package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.model.DoctorReportSummary
import com.example.model.LabProfile
import com.example.model.ReportQueryHelper
import com.example.model.SyncedLabReport
import java.io.File
import java.io.FileOutputStream

object RegisterPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_LEFT = 32f
    private const val MARGIN_RIGHT = 563f
    private const val CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT
    private const val MAX_BODY_Y = 760f

    private val COLOR_BURGUNDY = Color.rgb(123, 36, 59)
    private val COLOR_INK = Color.rgb(28, 27, 28)
    private val COLOR_INK_MUTED = Color.rgb(88, 82, 85)
    private val COLOR_BLUE_TEXT = Color.rgb(24, 58, 110)
    private val COLOR_HEADER_BG = Color.rgb(245, 242, 241)
    private val COLOR_TITLE_BAR_BG = Color.rgb(233, 229, 227)
    private val COLOR_ALT_ROW = Color.rgb(249, 247, 246)
    private val COLOR_DOCTOR_BAND = Color.rgb(241, 245, 252)
    private val COLOR_BORDER = Color.rgb(120, 114, 116)
    private val COLOR_ROW_DIVIDER = Color.rgb(224, 220, 219)
    private val COLOR_ALERT_RED = Color.rgb(198, 40, 40)

    fun generateDateWisePdf(
        context: Context,
        reports: List<SyncedLabReport>,
        periodLabel: String,
        profile: LabProfile
    ): File {
        val safePeriod = periodLabel.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifEmpty { "All" }
        return buildRegisterDocument(
            context = context,
            fileName = "DateWise_Register_${safePeriod}.pdf",
            bannerTitle = "**  DATE-WISE  LAB  REPORT  REGISTER  **",
            subtitleLeft = "Period: $periodLabel",
            subtitleRight = "Total Reports: ${reports.size}",
            profile = profile,
            includeDoctorColumn = true,
            groupedByDoctor = null,
            flatReports = reports
        )
    }

    fun generateDoctorWisePdf(
        context: Context,
        doctorName: String,
        reports: List<SyncedLabReport>,
        periodLabel: String,
        profile: LabProfile
    ): File {
        val safeDoc = doctorName.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifEmpty { "Doctor" }
        return buildRegisterDocument(
            context = context,
            fileName = "Doctor_Report_${safeDoc}.pdf",
            bannerTitle = "**  DOCTOR-WISE  REFERRAL  REPORT  **",
            subtitleLeft = "Referred By: $doctorName  •  Period: $periodLabel",
            subtitleRight = "Total Patients: ${reports.size}",
            profile = profile,
            includeDoctorColumn = false,
            groupedByDoctor = null,
            flatReports = reports
        )
    }

    fun generateAllDoctorsSummaryPdf(
        context: Context,
        doctorSummaries: List<DoctorReportSummary>,
        periodLabel: String,
        profile: LabProfile
    ): File {
        val totalPatients = doctorSummaries.sumOf { it.reportCount }
        return buildRegisterDocument(
            context = context,
            fileName = "All_Doctors_Referral_Summary.pdf",
            bannerTitle = "**  ALL  DOCTORS  WISE  REFERRAL  REGISTER  **",
            subtitleLeft = "Period: $periodLabel  •  Doctors: ${doctorSummaries.size}",
            subtitleRight = "Total Patients: $totalPatients",
            profile = profile,
            includeDoctorColumn = false,
            groupedByDoctor = doctorSummaries,
            flatReports = emptyList()
        )
    }

    fun generateMonthlyDoctorReferralPdf(
        context: Context,
        doctorSummaries: List<DoctorReportSummary>,
        periodLabel: String,
        profile: LabProfile
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safePeriod = periodLabel.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifEmpty { "Monthly" }
        val outFile = File(reportsDir, "Monthly_Doctor_Referral_${safePeriod}.pdf")
        val document = PdfDocument()

        val totalPatients = doctorSummaries.sumOf { it.reportCount }
        val totalBilled = doctorSummaries.sumOf { it.totalBilled }
        val totalCollected = doctorSummaries.sumOf { it.totalCollected }
        val totalDue = doctorSummaries.sumOf { it.totalDue }

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas

        fun drawReferralHeader(c: Canvas): Float {
            c.drawColor(Color.WHITE)
            if (profile.showHeader) {
                drawCompactLabHeader(c, profile)
            }
            var y = 94f
            val barBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TITLE_BAR_BG }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BORDER
                strokeWidth = 0.8f
            }
            c.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + 20f, barBg)
            c.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, borderPaint)
            c.drawLine(MARGIN_LEFT, y + 20f, MARGIN_RIGHT, y + 20f, borderPaint)
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK
                textSize = 10.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            c.drawText("**  MONTHLY  DOCTOR  REFERRAL  &  BILLING  SUMMARY  **", PAGE_WIDTH / 2f, y + 13.5f, titlePaint)
            y += 26f

            val subLeftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BLUE_TEXT
                textSize = 9.0f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BURGUNDY
                textSize = 9.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            c.drawText(trimToWidth("Period: $periodLabel  •  Doctors: ${doctorSummaries.size}", subLeftPaint, 380f), MARGIN_LEFT + 2f, y + 9f, subLeftPaint)
            c.drawText("Patients: $totalPatients", MARGIN_RIGHT - 2f, y + 9f, subRightPaint)
            y += 16f

            val headBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BURGUNDY }
            c.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + 19f, headBg)
            val colPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val rightColPaint = Paint(colPaint).apply { textAlign = Paint.Align.RIGHT }
            val textY = y + 12.5f
            c.drawText("S.No", MARGIN_LEFT + 6f, textY, colPaint)
            c.drawText("Referring Doctor", MARGIN_LEFT + 38f, textY, colPaint)
            c.drawText("Patients", MARGIN_LEFT + 292f, textY, rightColPaint)
            c.drawText("Billed (Rs.)", MARGIN_LEFT + 374f, textY, rightColPaint)
            c.drawText("Collected (Rs.)", MARGIN_LEFT + 458f, textY, rightColPaint)
            c.drawText("Due (Rs.)", MARGIN_RIGHT - 6f, textY, rightColPaint)
            return y + 21f
        }

        var y = drawReferralHeader(canvas)

        if (doctorSummaries.isEmpty()) {
            y = drawEmptyNotice(canvas, y)
        } else {
            val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_INK; textSize = 8.8f }
            val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK
                textSize = 8.9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val rightNumPaint = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }
            val tealRightPaint = Paint(rightNumPaint).apply { color = Color.rgb(15, 118, 110) }
            val redRightPaint = Paint(rightNumPaint).apply { color = COLOR_ALERT_RED }
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ROW_DIVIDER; strokeWidth = 0.55f }

            doctorSummaries.forEachIndexed { idx, summary ->
                if (y + 22f > MAX_BODY_Y) {
                    drawRegisterFooter(canvas, profile, pageNumber, isFinalPage = false)
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                    canvas = page.canvas
                    y = drawReferralHeader(canvas)
                }
                if (idx % 2 == 1) {
                    val rowBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ALT_ROW }
                    canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + 20f, rowBg)
                }
                val baseY = y + 13.5f
                canvas.drawText("${idx + 1}.", MARGIN_LEFT + 6f, baseY, rowPaint)
                canvas.drawText(trimToWidth(summary.doctorDisplayName, boldPaint, 210f), MARGIN_LEFT + 38f, baseY, boldPaint)
                canvas.drawText("${summary.reportCount}", MARGIN_LEFT + 292f, baseY, rightNumPaint)
                canvas.drawText("Rs. ${summary.totalBilled}", MARGIN_LEFT + 374f, baseY, rightNumPaint)
                canvas.drawText("Rs. ${summary.totalCollected}", MARGIN_LEFT + 458f, baseY, tealRightPaint)
                canvas.drawText(
                    "Rs. ${summary.totalDue}",
                    MARGIN_RIGHT - 6f,
                    baseY,
                    if (summary.totalDue > 0) redRightPaint else rightNumPaint
                )
                canvas.drawLine(MARGIN_LEFT, y + 20f, MARGIN_RIGHT, y + 20f, dividerPaint)
                y += 20.5f
            }
        }

        // Grand Total Summary Box
        if (y + 42f > MAX_BODY_Y) {
            drawRegisterFooter(canvas, profile, pageNumber, isFinalPage = false)
            document.finishPage(page)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = page.canvas
            y = drawReferralHeader(canvas)
        }
        y += 10f
        val totRect = RectF(MARGIN_LEFT, y, MARGIN_RIGHT, y + 32f)
        canvas.drawRoundRect(totRect, 4f, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_HEADER_BG })
        canvas.drawRoundRect(
            totRect,
            4f,
            4f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BURGUNDY
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
        )
        val totLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            textSize = 9.4f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val totRight = Paint(totLabel).apply { textAlign = Paint.Align.RIGHT }
        val totBase = y + 20f
        canvas.drawText("GRAND TOTAL (${doctorSummaries.size} Doctors)", MARGIN_LEFT + 10f, totBase, totLabel)
        canvas.drawText("$totalPatients", MARGIN_LEFT + 292f, totBase, totRight)
        canvas.drawText("Rs. $totalBilled", MARGIN_LEFT + 374f, totBase, totRight)
        canvas.drawText("Rs. $totalCollected", MARGIN_LEFT + 458f, totBase, Paint(totRight).apply { color = Color.rgb(15, 118, 110) })
        canvas.drawText("Rs. $totalDue", MARGIN_RIGHT - 6f, totBase, Paint(totRight).apply { color = if (totalDue > 0) COLOR_ALERT_RED else COLOR_INK })

        drawRegisterFooter(canvas, profile, pageNumber, isFinalPage = true)
        document.finishPage(page)
        FileOutputStream(outFile).use { fos -> document.writeTo(fos) }
        document.close()
        return outFile
    }

    private fun buildRegisterDocument(
        context: Context,
        fileName: String,
        bannerTitle: String,
        subtitleLeft: String,
        subtitleRight: String,
        profile: LabProfile,
        includeDoctorColumn: Boolean,
        groupedByDoctor: List<DoctorReportSummary>?,
        flatReports: List<SyncedLabReport>
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val outFile = File(reportsDir, fileName)
        val document = PdfDocument()

        var pageNumber = 1
        var page = document.startPage(
            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        )
        var canvas = page.canvas
        var y = startPageLayout(canvas, profile, bannerTitle, subtitleLeft, subtitleRight, includeDoctorColumn)

        fun nextPage() {
            drawRegisterFooter(canvas, profile, pageNumber, isFinalPage = false)
            document.finishPage(page)
            pageNumber++
            page = document.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            )
            canvas = page.canvas
            y = startPageLayout(canvas, profile, bannerTitle, subtitleLeft, subtitleRight, includeDoctorColumn)
        }

        if (groupedByDoctor != null) {
            if (groupedByDoctor.isEmpty()) {
                y = drawEmptyNotice(canvas, y)
            } else {
                groupedByDoctor.forEach { summary ->
                    if (y + 44f > MAX_BODY_Y) nextPage()
                    drawDoctorSectionBand(canvas, summary.doctorDisplayName, summary.reportCount, y)
                    y += 22f
                    summary.reports.forEachIndexed { idx, report ->
                        if (y + 19f > MAX_BODY_Y) {
                            nextPage()
                            drawDoctorSectionBand(canvas, "${summary.doctorDisplayName} (cont.)", summary.reportCount, y)
                            y += 22f
                        }
                        drawReportTableRow(
                            canvas = canvas,
                            serialNo = idx + 1,
                            report = report,
                            yTop = y,
                            shaded = idx % 2 == 1,
                            includeDoctorColumn = false
                        )
                        y += 18.5f
                    }
                    y += 6f
                }
            }
        } else {
            if (flatReports.isEmpty()) {
                y = drawEmptyNotice(canvas, y)
            } else {
                flatReports.forEachIndexed { idx, report ->
                    if (y + 19f > MAX_BODY_Y) nextPage()
                    drawReportTableRow(
                        canvas = canvas,
                        serialNo = idx + 1,
                        report = report,
                        yTop = y,
                        shaded = idx % 2 == 1,
                        includeDoctorColumn = includeDoctorColumn
                    )
                    y += 18.5f
                }
            }
        }

        val totalCount = groupedByDoctor?.sumOf { it.reportCount } ?: flatReports.size
        if (y + 34f > MAX_BODY_Y) nextPage()
        y += 10f
        drawSummaryBox(canvas, totalCount, groupedByDoctor?.size, periodLabel = subtitleLeft, yTop = y)
        drawRegisterFooter(canvas, profile, pageNumber, isFinalPage = true)
        document.finishPage(page)

        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()
        return outFile
    }

    private fun startPageLayout(
        canvas: Canvas,
        profile: LabProfile,
        bannerTitle: String,
        subtitleLeft: String,
        subtitleRight: String,
        includeDoctorColumn: Boolean
    ): Float {
        canvas.drawColor(Color.WHITE)
        if (profile.showHeader) {
            drawCompactLabHeader(canvas, profile)
        }
        // Keep fixed Y start so pre-printed letterhead header space is always preserved
        var y = 94f

        // Title bar
        val barBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TITLE_BAR_BG }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.8f
        }
        canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + 20f, barBg)
        canvas.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, borderPaint)
        canvas.drawLine(MARGIN_LEFT, y + 20f, MARGIN_RIGHT, y + 20f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 10.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(bannerTitle, PAGE_WIDTH / 2f, y + 13.5f, titlePaint)
        y += 26f

        // Metadata / period row
        val subLeftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 9.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(trimToWidth(subtitleLeft, subLeftPaint, 390f), MARGIN_LEFT + 2f, y + 9f, subLeftPaint)
        canvas.drawText(subtitleRight, MARGIN_RIGHT - 2f, y + 9f, subRightPaint)
        y += 16f

        // Table Header Bar
        val headBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BURGUNDY }
        canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + 18f, headBg)
        val colPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8.4f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val textY = y + 12f
        if (includeDoctorColumn) {
            canvas.drawText("S.No", MARGIN_LEFT + 4f, textY, colPaint)
            canvas.drawText("Date", MARGIN_LEFT + 32f, textY, colPaint)
            canvas.drawText("Code", MARGIN_LEFT + 88f, textY, colPaint)
            canvas.drawText("Patient Name", MARGIN_LEFT + 150f, textY, colPaint)
            canvas.drawText("Age/Sex", MARGIN_LEFT + 276f, textY, colPaint)
            canvas.drawText("Referred By", MARGIN_LEFT + 332f, textY, colPaint)
            canvas.drawText("Tests", MARGIN_LEFT + 440f, textY, colPaint)
        } else {
            canvas.drawText("S.No", MARGIN_LEFT + 4f, textY, colPaint)
            canvas.drawText("Date", MARGIN_LEFT + 36f, textY, colPaint)
            canvas.drawText("Patient Code", MARGIN_LEFT + 98f, textY, colPaint)
            canvas.drawText("Patient Name", MARGIN_LEFT + 178f, textY, colPaint)
            canvas.drawText("Age / Sex", MARGIN_LEFT + 334f, textY, colPaint)
            canvas.drawText("Tests Done", MARGIN_LEFT + 408f, textY, colPaint)
        }
        return y + 20f
    }

    private fun drawDoctorSectionBand(
        canvas: Canvas,
        doctorName: String,
        patientCount: Int,
        yTop: Float
    ) {
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_DOCTOR_BAND }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(166, 184, 212)
            strokeWidth = 0.7f
        }
        canvas.drawRect(MARGIN_LEFT, yTop, MARGIN_RIGHT, yTop + 19f, bg)
        canvas.drawLine(MARGIN_LEFT, yTop, MARGIN_RIGHT, yTop, border)
        canvas.drawLine(MARGIN_LEFT, yTop + 19f, MARGIN_RIGHT, yTop + 19f, border)

        val docPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 9.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val countPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            textSize = 8.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("Referred By: $doctorName", MARGIN_LEFT + 6f, yTop + 13f, docPaint)
        canvas.drawText(
            "$patientCount Patient${if (patientCount == 1) "" else "s"}",
            MARGIN_RIGHT - 6f,
            yTop + 13f,
            countPaint
        )
    }

    private fun drawReportTableRow(
        canvas: Canvas,
        serialNo: Int,
        report: SyncedLabReport,
        yTop: Float,
        shaded: Boolean,
        includeDoctorColumn: Boolean
    ) {
        if (shaded) {
            val rowBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ALT_ROW }
            canvas.drawRect(MARGIN_LEFT, yTop, MARGIN_RIGHT, yTop + 18f, rowBg)
        }
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 8.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ROW_DIVIDER
            strokeWidth = 0.5f
        }

        val dateText = report.reportedOn.ifBlank {
            ReportQueryHelper.formatIsoToDisplay(report.reportDateIso)
        }
        val ageSex = buildString {
            append(report.age.trim().ifEmpty { "--" })
            append("/")
            append(report.sex.trim().take(1).uppercase())
        }
        val testsLabel = report.panelShortTitles().joinToString(", ")
        val baseline = yTop + 12.2f

        if (includeDoctorColumn) {
            canvas.drawText("$serialNo.", MARGIN_LEFT + 4f, baseline, mutedPaint)
            canvas.drawText(trimToWidth(dateText, rowPaint, 52f), MARGIN_LEFT + 32f, baseline, rowPaint)
            canvas.drawText(trimToWidth(report.patientCode.ifBlank { "-" }, mutedPaint, 58f), MARGIN_LEFT + 88f, baseline, mutedPaint)
            canvas.drawText(trimToWidth(report.patientName.uppercase(), boldPaint, 122f), MARGIN_LEFT + 150f, baseline, boldPaint)
            canvas.drawText(trimToWidth(ageSex, rowPaint, 52f), MARGIN_LEFT + 276f, baseline, rowPaint)
            val docDisplay = ReportQueryHelper.displayDoctorName(report.referredBy)
            canvas.drawText(trimToWidth(docDisplay, rowPaint, 104f), MARGIN_LEFT + 332f, baseline, rowPaint)
            canvas.drawText(trimToWidth(testsLabel, mutedPaint, 88f), MARGIN_LEFT + 440f, baseline, mutedPaint)
        } else {
            canvas.drawText("$serialNo.", MARGIN_LEFT + 4f, baseline, mutedPaint)
            canvas.drawText(trimToWidth(dateText, rowPaint, 58f), MARGIN_LEFT + 36f, baseline, rowPaint)
            canvas.drawText(trimToWidth(report.patientCode.ifBlank { "-" }, mutedPaint, 76f), MARGIN_LEFT + 98f, baseline, mutedPaint)
            canvas.drawText(trimToWidth(report.patientName.uppercase(), boldPaint, 150f), MARGIN_LEFT + 178f, baseline, boldPaint)
            canvas.drawText(trimToWidth(ageSex, rowPaint, 68f), MARGIN_LEFT + 334f, baseline, rowPaint)
            canvas.drawText(trimToWidth(testsLabel, mutedPaint, 118f), MARGIN_LEFT + 408f, baseline, mutedPaint)
        }

        canvas.drawLine(MARGIN_LEFT, yTop + 18f, MARGIN_RIGHT, yTop + 18f, dividerPaint)
    }

    private fun drawEmptyNotice(canvas: Canvas, yTop: Float): Float {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("No reports match the selected filter.", PAGE_WIDTH / 2f, yTop + 26f, paint)
        return yTop + 42f
    }

    private fun drawSummaryBox(
        canvas: Canvas,
        totalReports: Int,
        totalDoctors: Int?,
        periodLabel: String,
        yTop: Float
    ) {
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_HEADER_BG }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            style = Paint.Style.STROKE
            strokeWidth = 0.9f
        }
        val rect = RectF(MARGIN_LEFT, yTop, MARGIN_RIGHT, yTop + 26f)
        canvas.drawRoundRect(rect, 4f, 4f, bg)
        canvas.drawRoundRect(rect, 4f, 4f, border)

        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val summaryText = if (totalDoctors != null) {
            "Summary  •  $totalDoctors Referring Doctor${if (totalDoctors == 1) "" else "s"}"
        } else {
            trimToWidth(periodLabel, leftPaint, 360f)
        }
        canvas.drawText(summaryText, MARGIN_LEFT + 10f, yTop + 16.5f, leftPaint)
        canvas.drawText("GRAND TOTAL: $totalReports", MARGIN_RIGHT - 10f, yTop + 16.5f, rightPaint)
    }

    private fun drawCompactLabHeader(canvas: Canvas, profile: LabProfile) {
        val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_HEADER_BG }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 84f, headerBg)

        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.8f
        }
        canvas.drawLine(MARGIN_LEFT, 84f, MARGIN_RIGHT, 84f, rulePaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            textSize = 19f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(profile.labName, MARGIN_LEFT + 4f, 34f, titlePaint)

        val authPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(profile.authLine, MARGIN_LEFT + 4f, 47f, authPaint)

        val bannerPath = Path().apply {
            moveTo(MARGIN_LEFT + 4f, 54f)
            lineTo(MARGIN_LEFT + 196f, 54f)
            lineTo(MARGIN_LEFT + 188f, 71f)
            lineTo(MARGIN_LEFT, 71f)
            close()
        }
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BURGUNDY }
        canvas.drawPath(bannerPath, bannerPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.centreSubtitle, MARGIN_LEFT + 96f, 65.5f, subPaint)

        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(profile.mobile, MARGIN_RIGHT - 2f, 34f, rightPaint)
        canvas.drawText(profile.address, MARGIN_RIGHT - 2f, 48f, rightPaint)
    }

    private fun drawRegisterFooter(
        canvas: Canvas,
        profile: LabProfile,
        pageNumber: Int,
        isFinalPage: Boolean
    ) {
        if (profile.showFooter) {
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(195, 190, 192)
                strokeWidth = 0.7f
            }
            canvas.drawLine(MARGIN_LEFT, 786f, MARGIN_RIGHT, 786f, rulePaint)

            if (profile.wishLine.isNotBlank()) {
                val wishPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_BLUE_TEXT
                    textSize = 8.2f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                }
                canvas.drawText(trimToWidth(profile.wishLine, wishPaint, 380f), MARGIN_LEFT + 2f, 802f, wishPaint)
            }
        }

        val pagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 8.3f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val label = if (isFinalPage) "Page $pageNumber" else "Continued on next page  •  Page $pageNumber"
        canvas.drawText(label, MARGIN_RIGHT - 2f, 802f, pagePaint)
    }

    private fun trimToWidth(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }
}
