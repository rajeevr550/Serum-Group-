package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.LabImageStorage
import com.example.model.CbcCalculator
import com.example.model.CbcReportInput
import com.example.model.CustomTestItem
import com.example.model.EvaluatedTestRow
import com.example.model.LabProfile
import com.example.model.LabTestCatalog
import com.example.model.TestPanelId
import java.io.File
import java.io.FileOutputStream

object CbcPdfGenerator {

    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    private const val MARGIN_LEFT = 36f
    private const val MARGIN_RIGHT = 559f
    private const val CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT
    private const val CONTENT_START_Y = 176f
    private const val FIXED_BODY_LIMIT_Y = 645f

    private val COLOR_BURGUNDY = Color.rgb(123, 36, 59)
    private val COLOR_INK = Color.rgb(28, 27, 28)
    private val COLOR_INK_MUTED = Color.rgb(78, 72, 74)
    private val COLOR_BLUE_TEXT = Color.rgb(24, 58, 110)
    private val COLOR_BLUE_BOX_BG = Color.rgb(241, 245, 252)
    private val COLOR_BLUE_BOX_BORDER = Color.rgb(156, 174, 204)
    private val COLOR_HEADER_BG = Color.rgb(245, 242, 241)
    private val COLOR_TITLE_BAR_BG = Color.rgb(233, 229, 227)
    private val COLOR_BORDER = Color.rgb(100, 94, 96)
    private val COLOR_ROW_DIVIDER = Color.rgb(230, 226, 225)
    private val COLOR_ALERT_RED = Color.rgb(198, 40, 40)

    private sealed interface ReportLineItem {
        data class PanelBanner(val title: String) : ReportLineItem
        data class TableColumnsHeader(val showUnitsAndRange: Boolean) : ReportLineItem
        data class GroupHeading(val title: String) : ReportLineItem
        data class TestRow(
            val evaluated: EvaluatedTestRow,
            val showUnitsAndRange: Boolean
        ) : ReportLineItem
        data class WidalMatrixBlock(
            val overallResult: String,
            val rows: List<Pair<String, List<Boolean>>>
        ) : ReportLineItem
        data class CultureReportBlock(
            val testLabel: String,
            val commentLines: List<String>,
            val remarks: List<String>
        ) : ReportLineItem
        data class CustomRow(val item: CustomTestItem) : ReportLineItem
        data class RemarksBlock(val text: String) : ReportLineItem
        data class PanelSpacer(val height: Float) : ReportLineItem
    }

    fun generatePdfFile(
        context: Context,
        input: CbcReportInput,
        profile: LabProfile
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = input.patientName.trim()
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "Patient" }
        val fileName = "Lab_Report_${safeName}.pdf"
        val outFile = File(reportsDir, fileName)

        val hindi = profile.reportInHindi
        val lineItems = buildLineItems(input, hindi)
        // Keep page breaks and vertical rhythm strictly fixed for pre-printed letterhead alignment
        val maxBodyHeight = FIXED_BODY_LIMIT_Y - CONTENT_START_Y
        val pages = paginateLineItems(
            lineItems = lineItems,
            maxBodyHeight = maxBodyHeight,
            endMarkerReserve = 44f,
            hindi = hindi
        )
        val document = PdfDocument()

        pages.forEachIndexed { pageIndex, pageItems ->
            val pageNumber = pageIndex + 1
            val isFinalPage = pageIndex == pages.lastIndex
            val page = document.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            )
            val canvas = page.canvas
            drawPageChrome(canvas, input, profile)
            var y = CONTENT_START_Y

            for (item in pageItems) {
                when (item) {
                    is ReportLineItem.PanelBanner -> {
                        drawPanelTitleBar(canvas, item.title, y)
                        y += 22f
                    }
                    is ReportLineItem.TableColumnsHeader -> {
                        drawTableColumnHeaders(canvas, y, item.showUnitsAndRange, hindi)
                        y += 18f
                    }
                    is ReportLineItem.GroupHeading -> {
                        y += 16.0f
                        drawGroupHeading(canvas, item.title, y)
                    }
                    is ReportLineItem.TestRow -> {
                        y += 16.4f
                        drawEvaluatedRow(canvas, item.evaluated, y, item.showUnitsAndRange, hindi)
                    }
                    is ReportLineItem.WidalMatrixBlock -> {
                        drawWidalMatrix(canvas, item, y, hindi)
                        y += 126f
                    }
                    is ReportLineItem.CultureReportBlock -> {
                        drawCultureReportBlock(canvas, item, y, hindi)
                        y += 110f
                    }
                    is ReportLineItem.CustomRow -> {
                        y += 16.4f
                        drawCustomTestRow(canvas, item.item, y, hindi)
                    }
                    is ReportLineItem.RemarksBlock -> {
                        y += drawRemarksBlock(canvas, item.text, y, hindi)
                    }
                    is ReportLineItem.PanelSpacer -> {
                        y += item.height
                    }
                }
            }

            val wishY = if (isFinalPage) {
                y += 22f
                val endPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_INK
                    textSize = 10.4f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                    textAlign = Paint.Align.CENTER
                }
                val endLabel = if (hindi) "****  रिपोर्ट समाप्त  ****" else "****  END OF REPORT  ****"
                canvas.drawText(endLabel, PAGE_WIDTH / 2f, y, endPaint)

                drawVerificationQr(canvas, input, profile)
                (y + 18f).coerceAtMost(656f)
            } else {
                null
            }

            if (profile.showSignature) {
                drawSignatureBand(canvas, profile)
            }
            drawPageFooter(
                canvas = canvas,
                profile = profile,
                isFinalPage = isFinalPage,
                pageNumber = pageNumber,
                wishY = wishY
            )
            document.finishPage(page)
        }

        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()
        return outFile
    }

    private fun continuationBannerTitle(baseTitle: String, hindi: Boolean): String {
        val suffix = if (hindi) " (क्रमशः)" else " (Contd.)"
        return if (baseTitle.endsWith(suffix)) baseTitle else "$baseTitle$suffix"
    }

    private fun paginateLineItems(
        lineItems: List<ReportLineItem>,
        maxBodyHeight: Float,
        endMarkerReserve: Float,
        hindi: Boolean
    ): List<List<ReportLineItem>> {
        if (lineItems.isEmpty()) return listOf(emptyList())

        val pages = mutableListOf<MutableList<ReportLineItem>>()
        var currentPage = mutableListOf<ReportLineItem>()
        var usedHeight = 0f
        pages += currentPage

        var activeBannerTitle: String? = null
        var activeColumnsHeader: ReportLineItem.TableColumnsHeader? = null

        fun startFreshPage(repeatActivePanelHeader: Boolean) {
            currentPage = mutableListOf()
            usedHeight = 0f
            pages += currentPage
            if (repeatActivePanelHeader && activeBannerTitle != null) {
                val contBanner = ReportLineItem.PanelBanner(
                    continuationBannerTitle(activeBannerTitle!!, hindi)
                )
                currentPage += contBanner
                usedHeight += itemHeight(contBanner)
                activeColumnsHeader?.let { colHdr ->
                    currentPage += colHdr
                    usedHeight += itemHeight(colHdr)
                }
            }
        }

        for (index in lineItems.indices) {
            val item = lineItems[index]
            if (item is ReportLineItem.PanelSpacer && currentPage.isEmpty()) {
                continue
            }

            val reqHeight = itemHeight(item)
            val isRowLike = item is ReportLineItem.TestRow ||
                item is ReportLineItem.CustomRow ||
                item is ReportLineItem.GroupHeading

            val lookahead = when (item) {
                is ReportLineItem.PanelBanner -> {
                    // Measure this panel's total height so compact panels (e.g. LFT/KFT) stay intact on next page
                    var panelTotal = reqHeight
                    var j = index + 1
                    while (j < lineItems.size &&
                        lineItems[j] !is ReportLineItem.PanelBanner &&
                        lineItems[j] !is ReportLineItem.RemarksBlock
                    ) {
                        if (lineItems[j] is ReportLineItem.PanelSpacer &&
                            j + 1 < lineItems.size &&
                            lineItems[j + 1] is ReportLineItem.PanelBanner
                        ) {
                            break
                        }
                        panelTotal += itemHeight(lineItems[j])
                        j++
                    }
                    if (panelTotal <= maxBodyHeight * 0.48f) {
                        panelTotal - reqHeight
                    } else {
                        // Keep banner + column header + at least 2 rows together
                        56f
                    }
                }
                is ReportLineItem.GroupHeading -> {
                    if (index + 1 < lineItems.size) itemHeight(lineItems[index + 1]) else 0f
                }
                else -> 0f
            }

            if (currentPage.isNotEmpty() && usedHeight + reqHeight + lookahead > maxBodyHeight) {
                // Trim trailing spacer before breaking page
                while (currentPage.isNotEmpty() && currentPage.last() is ReportLineItem.PanelSpacer) {
                    usedHeight -= itemHeight(currentPage.removeAt(currentPage.lastIndex))
                }
                if (item is ReportLineItem.PanelSpacer) {
                    continue
                }
                startFreshPage(repeatActivePanelHeader = isRowLike)
            }

            when (item) {
                is ReportLineItem.PanelBanner -> {
                    activeBannerTitle = item.title
                    activeColumnsHeader = null
                }
                is ReportLineItem.TableColumnsHeader -> {
                    activeColumnsHeader = item
                }
                is ReportLineItem.RemarksBlock -> {
                    activeBannerTitle = null
                    activeColumnsHeader = null
                }
                else -> Unit
            }

            currentPage += item
            usedHeight += reqHeight
        }

        // Anti-orphan tail check: never push END OF REPORT onto a blank page with zero test results
        val lastPage = pages.last()
        val lastUsed = lastPage.sumOf { itemHeight(it).toDouble() }.toFloat()
        if (lastUsed + endMarkerReserve > maxBodyHeight) {
            val bannerIndices = lastPage.indices.filter { lastPage[it] is ReportLineItem.PanelBanner }
            val newLastPage = mutableListOf<ReportLineItem>()

            if (bannerIndices.size >= 2) {
                val moveFrom = bannerIndices.last()
                val moved = lastPage.subList(moveFrom, lastPage.size).toList()
                lastPage.subList(moveFrom, lastPage.size).clear()
                while (lastPage.isNotEmpty() && lastPage.last() is ReportLineItem.PanelSpacer) {
                    lastPage.removeAt(lastPage.lastIndex)
                }
                newLastPage += moved
            } else {
                val rowIndices = lastPage.indices.filter {
                    lastPage[it] is ReportLineItem.TestRow || lastPage[it] is ReportLineItem.CustomRow
                }
                if (rowIndices.size >= 4) {
                    var splitIdx = rowIndices[rowIndices.size - 2]
                    if (splitIdx > 0 && lastPage[splitIdx - 1] is ReportLineItem.GroupHeading) {
                        splitIdx -= 1
                    }
                    val panelBanner = lastPage.firstOrNull { it is ReportLineItem.PanelBanner } as? ReportLineItem.PanelBanner
                    val colHeader = lastPage.firstOrNull { it is ReportLineItem.TableColumnsHeader } as? ReportLineItem.TableColumnsHeader
                    if (panelBanner != null) {
                        newLastPage += ReportLineItem.PanelBanner(continuationBannerTitle(panelBanner.title, hindi))
                    }
                    if (colHeader != null) {
                        newLastPage += colHeader
                    }
                    val moved = lastPage.subList(splitIdx, lastPage.size).toList()
                    lastPage.subList(splitIdx, lastPage.size).clear()
                    newLastPage += moved
                }
            }

            pages += newLastPage
        }

        return pages
    }

    private fun buildLineItems(input: CbcReportInput, hindi: Boolean): List<ReportLineItem> {
        val customTests = input.customTests
        val activePanels = CbcCalculator.activePanels(input).ifEmpty {
            if (customTests.isNotEmpty()) emptyList() else listOf(TestPanelId.CBC)
        }
        val items = mutableListOf<ReportLineItem>()

        activePanels.forEachIndexed { panelIndex, panelId ->
            if (panelIndex > 0) {
                items += ReportLineItem.PanelSpacer(14f)
            }
            items += ReportLineItem.PanelBanner(LabReportHindiTranslator.panelHeading(panelId, hindi))
            val showUnitsAndRange = panelId != TestPanelId.FEVER_SEROLOGY &&
                panelId != TestPanelId.VIRAL_SEROLOGY &&
                panelId != TestPanelId.SPUTUM_CULTURE &&
                panelId != TestPanelId.WIDAL
            items += ReportLineItem.TableColumnsHeader(showUnitsAndRange = showUnitsAndRange)

            if (panelId == TestPanelId.WIDAL) {
                val overall = input.valueOf("widal_result").ifBlank {
                    com.example.model.WidalMatrixHelper.autoOverallResult(input.values)
                }
                val matrixRows = com.example.model.WidalMatrixHelper.ANTIGEN_LABELS.map { (id, label) ->
                    LabReportHindiTranslator.widalAntigenLabel(label, hindi) to
                        com.example.model.WidalMatrixHelper.cellsFor(input.valueOf(id))
                }
                items += ReportLineItem.WidalMatrixBlock(overallResult = overall, rows = matrixRows)
            } else {
                val cultureTestId = listOf("urine_culture", "pus_culture", "blood_culture", "throat_swab").find { input.valueOf(it).isNotBlank() }
                if (cultureTestId != null && (panelId == TestPanelId.SPUTUM_CULTURE || panelId == TestPanelId.URINE)) {
                    if (items.isNotEmpty() && items.last() is ReportLineItem.TableColumnsHeader) {
                        items.removeAt(items.lastIndex)
                    }
                    val valResult = input.valueOf(cultureTestId).trim()
                    val isNoGrowth = valResult.contains("no growth", true) || valResult.contains("negative", true)
                    val commentLines = if (isNoGrowth) {
                        listOf(
                            "SPECIMEN          : Urine (Mid-Stream)",
                            "CULTURE RESULT    : No Growth",
                            "INCUBATION        : 48 hours at 37°C (Aerobic)",
                            "INTERPRETATION    : No significant bacterial growth isolated in the given specimen."
                        )
                    } else {
                        listOf(
                            "SPECIMEN          : Urine (Mid-Stream)",
                            "CULTURE RESULT    : Growth of $valResult",
                            "INCUBATION        : 48 hours at 37°C (Aerobic)",
                            "INTERPRETATION    : Significant bacterial growth isolated."
                        )
                    }
                    items += ReportLineItem.CultureReportBlock(
                        testLabel = if (cultureTestId == "urine_culture") "URINE" else "SPECIMEN",
                        commentLines = commentLines,
                        remarks = listOf(
                            "There may be an alteration in the growth characteristic of an organism if the Patient is under a treatment with any antibiotic and if not withdrawn atleast 48 hours prior to this specimen. Hence the interpretation may be done accordingly.",
                            "Sample containing over 10 colonies of organism/ml, only reported as significant growth."
                        )
                    )
                } else {
                    val panelTests = LabTestCatalog.testsForPanel(panelId)
                    val testsToDraw = if (panelId == TestPanelId.CBC) {
                        // Preserve full 19-row standard CBC sheet; include extended CBC indices only when filled
                        panelTests.filter { def ->
                            def.groupHeading != "EXTENDED CBC INDICES" || input.valueOf(def.id).isNotBlank()
                        }
                    } else {
                        // Other panels print every test where a value was entered
                        panelTests.filter { input.valueOf(it.id).isNotBlank() }
                    }

                    var lastGroup: String? = null
                    testsToDraw.forEach { def ->
                        if (def.groupHeading != null && def.groupHeading != lastGroup) {
                            items += ReportLineItem.GroupHeading(
                                LabReportHindiTranslator.groupHeading(def.groupHeading, hindi)
                            )
                            lastGroup = def.groupHeading
                        }
                        val evaluated = CbcCalculator.evaluateRow(def, input.valueOf(def.id), input.sex, input.age)
                        items += ReportLineItem.TestRow(evaluated, showUnitsAndRange = showUnitsAndRange)
                    }
                }
            }
        }

        if (customTests.isNotEmpty()) {
            if (items.isNotEmpty()) items += ReportLineItem.PanelSpacer(14f)
            items += ReportLineItem.PanelBanner(LabReportHindiTranslator.customPanelHeading(hindi))
            items += ReportLineItem.TableColumnsHeader(showUnitsAndRange = true)
            customTests.forEach { custom ->
                items += ReportLineItem.CustomRow(custom)
            }
        }

        val remarks = input.remarks
        if (remarks.isNotBlank()) {
            items += ReportLineItem.PanelSpacer(10f)
            items += ReportLineItem.RemarksBlock(remarks)
        }
        return items
    }

    private fun itemHeight(item: ReportLineItem): Float = when (item) {
        is ReportLineItem.PanelBanner -> 22f
        is ReportLineItem.TableColumnsHeader -> 18f
        is ReportLineItem.GroupHeading -> 16.0f
        is ReportLineItem.TestRow -> 16.4f
        is ReportLineItem.CustomRow -> 16.4f
        is ReportLineItem.WidalMatrixBlock -> 126f
        is ReportLineItem.CultureReportBlock -> 130f
        is ReportLineItem.RemarksBlock -> 34f
        is ReportLineItem.PanelSpacer -> item.height
    }

    private fun drawPageChrome(canvas: Canvas, input: CbcReportInput, profile: LabProfile) {
        canvas.drawColor(Color.WHITE)
        if (profile.showHeader) {
            drawHeader(canvas, profile)
        }
        drawPatientBox(canvas, input, profile.reportInHindi)
        drawMicroscopeWatermark(canvas, PAGE_WIDTH / 2f, 430f, 84f)
    }

    private fun drawPanelTitleBar(canvas: Canvas, title: String, topY: Float) {
        val bottomY = topY + 18f
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TITLE_BAR_BG
            style = Paint.Style.FILL
        }
        canvas.drawRect(MARGIN_LEFT, topY, MARGIN_RIGHT, bottomY, barPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.9f
        }
        canvas.drawLine(MARGIN_LEFT, topY, MARGIN_RIGHT, topY, linePaint)
        canvas.drawLine(MARGIN_LEFT, bottomY, MARGIN_RIGHT, bottomY, linePaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 11.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, MARGIN_LEFT + CONTENT_WIDTH / 2f, topY + 13.0f, titlePaint)
    }

    private fun drawTableColumnHeaders(
        canvas: Canvas,
        topY: Float,
        showUnitsAndRange: Boolean,
        hindi: Boolean
    ) {
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val textY = topY + 11.5f
        canvas.drawText(if (hindi) "जांच का नाम" else "INVESTIGATION", MARGIN_LEFT + 4f, textY, headerPaint)
        headerPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(if (hindi) "परिणाम" else "RESULT", 296f, textY, headerPaint)
        headerPaint.textAlign = Paint.Align.LEFT
        if (showUnitsAndRange) {
            canvas.drawText(if (hindi) "इकाई" else "UNITS", 342f, textY, headerPaint)
            canvas.drawText(if (hindi) "सामान्य सीमा" else "NORMAL RANGE", 434f, textY, headerPaint)
        }

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.7f
        }
        canvas.drawLine(MARGIN_LEFT, topY + 16f, MARGIN_RIGHT, topY + 16f, dividerPaint)
    }

    private fun drawGroupHeading(canvas: Canvas, heading: String, baselineY: Float) {
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(heading, MARGIN_LEFT + 4f, baselineY, sectionPaint)
    }

    private fun drawEvaluatedRow(
        canvas: Canvas,
        evaluated: EvaluatedTestRow,
        baselineY: Float,
        showUnitsAndRange: Boolean,
        hindi: Boolean
    ) {
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 10.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val unitRangePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val normalValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 10.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val alertValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ALERT_RED
            textSize = 10.4f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtleLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ROW_DIVIDER
            strokeWidth = 0.4f
        }

        val label = LabReportHindiTranslator.testLabel(
            evaluated.definition.id,
            evaluated.definition.label,
            hindi
        )
        canvas.drawText(label, MARGIN_LEFT + 4f, baselineY, labelPaint)

        val valueText = LabReportHindiTranslator.resultText(evaluated.formattedResult, hindi)
        if (valueText.isNotEmpty()) {
            val paintToUse = if (evaluated.highlightRed) alertValuePaint else normalValuePaint
            canvas.drawText(valueText, 296f, baselineY, paintToUse)
        }

        if (showUnitsAndRange) {
            if (evaluated.definition.unit.isNotEmpty()) {
                canvas.drawText(evaluated.definition.unit, 342f, baselineY, unitRangePaint)
            }
            if (evaluated.definition.normalRangeText.isNotEmpty()) {
                val rangeText = LabReportHindiTranslator.normalRangeText(
                    evaluated.definition.normalRangeText,
                    hindi
                )
                canvas.drawText(rangeText, 434f, baselineY, unitRangePaint)
            }
        }
        canvas.drawLine(MARGIN_LEFT, baselineY + 4.5f, MARGIN_RIGHT, baselineY + 4.5f, subtleLinePaint)
    }

    private fun drawCustomTestRow(
        canvas: Canvas,
        item: CustomTestItem,
        baselineY: Float,
        hindi: Boolean
    ) {
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 10.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val unitRangePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (item.highlightRed) COLOR_ALERT_RED else COLOR_INK
            textSize = if (item.highlightRed) 10.4f else 10.2f
            typeface = Typeface.create(
                Typeface.SANS_SERIF,
                if (item.highlightRed) Typeface.BOLD else Typeface.NORMAL
            )
            textAlign = Paint.Align.CENTER
        }
        val subtleLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ROW_DIVIDER
            strokeWidth = 0.4f
        }
        canvas.drawText(item.name, MARGIN_LEFT + 4f, baselineY, labelPaint)
        val formattedVal = LabReportHindiTranslator.resultText(item.formattedResult, hindi)
        if (formattedVal.isNotEmpty()) {
            canvas.drawText(formattedVal, 296f, baselineY, valuePaint)
        }
        if (item.unit.isNotEmpty()) {
            canvas.drawText(item.unit, 342f, baselineY, unitRangePaint)
        }
        if (item.normalRange.isNotEmpty()) {
            canvas.drawText(
                LabReportHindiTranslator.normalRangeText(item.normalRange, hindi),
                434f,
                baselineY,
                unitRangePaint
            )
        }
        canvas.drawLine(MARGIN_LEFT, baselineY + 4.5f, MARGIN_RIGHT, baselineY + 4.5f, subtleLinePaint)
    }

    private fun drawRemarksBlock(
        canvas: Canvas,
        remarks: String,
        topY: Float,
        hindi: Boolean
    ): Float {
        val translatedRemarks = LabReportHindiTranslator.remarksText(remarks, hindi)
        val text = if (hindi) "टिप्पणी / सलाह: $translatedRemarks" else "Note / Remarks: $remarks"
        val remarkPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }
        // Leave right-side clearance so remarks never overlap verification QR code
        val boxWidth = (CONTENT_WIDTH - 68f).toInt().coerceAtLeast(240)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, remarkPaint, boxWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(1.5f, 1.0f)
            .build()
        val boxHeight = layout.height + 10f
        val rect = RectF(MARGIN_LEFT, topY, MARGIN_LEFT + boxWidth + 12f, topY + boxHeight)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_BOX_BG
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_BOX_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.65f
        }
        canvas.drawRoundRect(rect, 3f, 3f, bgPaint)
        canvas.drawRoundRect(rect, 3f, 3f, borderPaint)
        canvas.save()
        canvas.translate(MARGIN_LEFT + 6f, topY + 5f)
        layout.draw(canvas)
        canvas.restore()
        return boxHeight + 6f
    }

    private fun drawVerificationQr(canvas: Canvas, input: CbcReportInput, profile: LabProfile) {
        val panels = CbcCalculator.activePanels(input).take(4).joinToString(",") { it.shortTitle }
        val payload = buildString {
            append(profile.labName.trim().take(20))
            append("|")
            append(input.patientCode.trim().take(20))
            append("|")
            append(input.patientName.trim().uppercase().take(26))
            append("|")
            append(input.reportedOn.trim().take(12))
            if (panels.isNotEmpty()) {
                append("|")
                append(panels.take(22))
            }
        }
        val matrix = runCatching { QrCodeMatrix.encode(payload) }.getOrNull() ?: return
        val n = matrix.size
        val qrSize = 44f
        val left = MARGIN_RIGHT - qrSize - 2f
        val top = 609f
        val cell = qrSize / n.toFloat()

        val bgPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ROW_DIVIDER
            style = Paint.Style.STROKE
            strokeWidth = 0.5f
        }
        canvas.drawRect(left - 2f, top - 2f, left + qrSize + 2f, top + qrSize + 2f, bgPaint)
        canvas.drawRect(left - 2f, top - 2f, left + qrSize + 2f, top + qrSize + 2f, borderPaint)

        val darkPaint = Paint().apply {
            color = COLOR_INK
            style = Paint.Style.FILL
        }
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (matrix[r][c]) {
                    val x = left + c * cell
                    val y = top + r * cell
                    canvas.drawRect(x, y, x + cell + 0.15f, y + cell + 0.15f, darkPaint)
                }
            }
        }

        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 6.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val qrCaption = if (profile.reportInHindi) "सत्यापन स्कैन" else "Scan to Verify"
        canvas.drawText(qrCaption, left + qrSize / 2f, top + qrSize + 8.5f, capPaint)
    }

    private fun drawWidalMatrix(
        canvas: Canvas,
        block: ReportLineItem.WidalMatrixBlock,
        startY: Float,
        hindi: Boolean
    ) {
        val boldLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val headerDilutionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val positivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ALERT_RED
            textSize = 9.4f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val negativePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.65f
        }
        val subtleLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ROW_DIVIDER
            strokeWidth = 0.45f
        }

        // Summary Row: WIDAL TEST | POSITIVE/NEGATIVE
        var y = startY + 14f
        canvas.drawText(if (hindi) "विडाल जांच (WIDAL)" else "WIDAL  TEST", MARGIN_LEFT + 4f, y, boldLabelPaint)
        val isPositive = block.overallResult.contains("POSITIVE", ignoreCase = true)
        val overallDisplay = if (hindi) {
            LabReportHindiTranslator.resultText(block.overallResult, true)
        } else {
            block.overallResult.uppercase()
        }
        canvas.drawText(
            overallDisplay,
            296f,
            y,
            if (isPositive) positivePaint else boldLabelPaint.apply { textAlign = Paint.Align.CENTER }
        )
        boldLabelPaint.textAlign = Paint.Align.LEFT

        y += 6f
        canvas.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, rulePaint)

        // Dilution Column Headers: 1:20 | 1:40 | 1:80 | 1:160 | 1:320 | 1:640
        val colXs = listOf(262f, 314f, 366f, 418f, 470f, 522f)
        y += 14f
        com.example.model.WidalMatrixHelper.DILUTIONS.forEachIndexed { idx, titre ->
            canvas.drawText(titre, colXs[idx], y, headerDilutionPaint)
        }

        y += 6f
        canvas.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, rulePaint)

        // 4 Antigen Rows with (+) in red and (-) in ink
        block.rows.forEach { (antigenLabel, cells) ->
            y += 17.5f
            canvas.drawText(antigenLabel, MARGIN_LEFT + 4f, y, labelPaint)
            cells.forEachIndexed { idx, isPos ->
                val text = if (isPos) "(+)" else "(-)"
                val paint = if (isPos) positivePaint else negativePaint
                canvas.drawText(text, colXs[idx], y, paint)
            }
            canvas.drawLine(MARGIN_LEFT, y + 4.5f, MARGIN_RIGHT, y + 4.5f, subtleLinePaint)
        }
    }

    private fun drawHeader(canvas: Canvas, profile: LabProfile) {
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_HEADER_BG
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 96f, headerBgPaint)

        val bottomRulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.8f
        }
        canvas.drawLine(MARGIN_LEFT, 96f, MARGIN_RIGHT, 96f, bottomRulePaint)

        val customLogo = LabImageStorage.loadBitmap(profile.logoImagePath)
        if (customLogo != null) {
            drawBitmapFitInside(canvas, customLogo, RectF(40f, 20f, 94f, 74f))
            customLogo.recycle()
        } else {
            drawHeaderEmblem(canvas, cx = 66f, cy = 48f, radius = 25f)
        }

        val labTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            textSize = 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.03f
        }
        canvas.drawText(profile.labName, 108f, 40f, labTitlePaint)

        val authPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(profile.authLine, 145f, 52f, authPaint)

        val bannerPath = Path().apply {
            moveTo(116f, 57f)
            lineTo(318f, 57f)
            lineTo(308f, 77f)
            lineTo(106f, 77f)
            close()
        }
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            style = Paint.Style.FILL
        }
        canvas.drawPath(bannerPath, bannerPaint)

        val bannerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.centreSubtitle, 212f, 70.5f, bannerTextPaint)

        drawLocationPin(canvas, cx = 358f, cy = 40f, size = 13f)

        val contactPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val addressParts = profile.address.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (addressParts.size >= 2) {
            canvas.drawText("${addressParts[0]},", 370f, 39f, contactPaint)
            canvas.drawText(addressParts.drop(1).joinToString(", "), 370f, 50.5f, contactPaint)
        } else {
            canvas.drawText(profile.address, 370f, 44f, contactPaint)
        }

        val mobilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(profile.mobile, 456f, 39f, mobilePaint)
    }

    private fun drawHeaderEmblem(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val outerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(112, 102, 108)
            style = Paint.Style.STROKE
            strokeWidth = 2.6f
        }
        val innerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(112, 102, 108)
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        canvas.drawCircle(cx, cy, radius, outerRing)
        canvas.drawCircle(cx, cy, radius - 4f, innerRing)

        val scopePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(98, 90, 95)
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(cx - 11f, cy + 11f, cx + 11f, cy + 14.5f), 2f, 2f, scopePaint)
        val armPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(98, 90, 95)
            style = Paint.Style.STROKE
            strokeWidth = 3.2f
            strokeCap = Paint.Cap.ROUND
        }
        val armPath = Path().apply {
            moveTo(cx - 2f, cy + 11f)
            quadTo(cx - 11f, cy + 2f, cx - 2f, cy - 6f)
        }
        canvas.drawPath(armPath, armPaint)
        canvas.drawRect(RectF(cx - 2f, cy + 3f, cx + 10f, cy + 5.5f), scopePaint)
        canvas.save()
        canvas.rotate(-28f, cx + 2f, cy - 5f)
        canvas.drawRoundRect(RectF(cx - 1f, cy - 14f, cx + 5f, cy + 1f), 1.5f, 1.5f, scopePaint)
        canvas.restore()
    }

    private fun drawLocationPin(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(88, 82, 85)
            style = Paint.Style.FILL
        }
        val r = size * 0.42f
        canvas.drawCircle(cx, cy - r * 0.35f, r, pinPaint)
        val tipPath = Path().apply {
            moveTo(cx - r * 0.85f, cy - r * 0.1f)
            lineTo(cx, cy + size * 0.52f)
            lineTo(cx + r * 0.85f, cy - r * 0.1f)
            close()
        }
        canvas.drawPath(tipPath, pinPaint)
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_HEADER_BG
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy - r * 0.35f, r * 0.42f, holePaint)
    }

    private fun drawPatientBox(canvas: Canvas, input: CbcReportInput, hindi: Boolean) {
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 10.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 10.4f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val boxBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_BOX_BG
            style = Paint.Style.FILL
        }
        val boxBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_BOX_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }

        val leftLabelX = MARGIN_LEFT + 4f
        val leftColonX = MARGIN_LEFT + 70f
        val leftBoxX = MARGIN_LEFT + 82f
        val leftBoxRight = 344f

        val rightLabelX = 368f
        val rightColonX = 434f
        val rightBoxX = 444f
        val rightBoxRight = MARGIN_RIGHT

        val ageSexText = LabReportHindiTranslator.ageSexFormatted(input.age, input.sex, hindi)
        val rawRef = input.referredBy.trim()
        val refDisplay = if (hindi && rawRef.equals("Self", ignoreCase = true)) "स्वयं" else rawRef

        val rows = listOf(
            Triple(if (hindi) "मरीज का नाम" else "Patient Name", ":-", input.patientName.trim().uppercase()) to
                Triple(if (hindi) "मरीज कोड" else "Patient Code", ":-", input.patientCode.trim()),
            Triple(if (hindi) "उम्र / लिंग" else "Age / Sex", ":-", ageSexText) to
                Triple(if (hindi) "नमूना प्राप्ति" else "Received On", ":-", input.receivedOn.trim()),
            Triple(if (hindi) "रेफर डॉक्टर" else "Referred by", ":-", refDisplay) to
                Triple(if (hindi) "रिपोर्ट तिथि" else "Reported On", ":-", input.reportedOn.trim())
        )

        var y = 112f
        rows.forEach { (left, right) ->
            canvas.drawText(left.first, leftLabelX, y + 11f, labelPaint)
            canvas.drawText(left.second, leftColonX, y + 11f, labelPaint)
            val leftRect = RectF(leftBoxX, y, leftBoxRight, y + 15.5f)
            canvas.drawRect(leftRect, boxBgPaint)
            canvas.drawRect(leftRect, boxBorderPaint)
            canvas.drawText(left.third, leftBoxX + 5f, y + 11f, valuePaint)

            canvas.drawText(right.first, rightLabelX, y + 11f, labelPaint)
            canvas.drawText(right.second, rightColonX, y + 11f, labelPaint)
            val rightRect = RectF(rightBoxX, y, rightBoxRight, y + 15.5f)
            canvas.drawRect(rightRect, boxBgPaint)
            canvas.drawRect(rightRect, boxBorderPaint)
            canvas.drawText(right.third, rightBoxX + 6f, y + 11f, valuePaint)

            y += 19.5f
        }
    }

    private fun drawMicroscopeWatermark(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(20, 123, 36, 59)
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        val innerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(16, 123, 36, 59)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawCircle(cx, cy, radius, ringPaint)
        canvas.drawCircle(cx, cy, radius - 10f, innerRingPaint)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(18, 90, 75, 80)
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(18, 90, 75, 80)
            style = Paint.Style.STROKE
            strokeWidth = 9f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawRoundRect(
            RectF(cx - 32f, cy + 40f, cx + 34f, cy + 52f),
            4f,
            4f,
            fillPaint
        )
        val arm = Path().apply {
            moveTo(cx - 6f, cy + 40f)
            quadTo(cx - 34f, cy + 10f, cx - 8f, cy - 22f)
        }
        canvas.drawPath(arm, strokePaint)
        canvas.drawRect(RectF(cx - 4f, cy + 12f, cx + 34f, cy + 20f), fillPaint)
        canvas.save()
        canvas.rotate(-28f, cx + 4f, cy - 18f)
        canvas.drawRoundRect(
            RectF(cx - 6f, cy - 52f, cx + 14f, cy + 4f),
            4f,
            4f,
            fillPaint
        )
        canvas.restore()
    }

    private fun drawSignatureBand(canvas: Canvas, profile: LabProfile) {
        val hindi = profile.reportInHindi
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(195, 190, 192)
            strokeWidth = 0.7f
        }
        canvas.drawLine(MARGIN_LEFT, 668f, MARGIN_RIGHT, 668f, rulePaint)

        // Left: Sample Collected
        val leftSigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val collectionNoteText = LabReportHindiTranslator.collectionNote(profile.collectionNote, hindi)
        val words = collectionNoteText.trim().split(" ")
        if (words.size > 2) {
            val mid = words.size / 2
            canvas.drawText(words.take(mid).joinToString(" "), 98f, 704f, leftSigPaint)
            canvas.drawText(words.drop(mid).joinToString(" "), 98f, 716f, leftSigPaint)
        } else {
            canvas.drawText(collectionNoteText, 98f, 710f, leftSigPaint)
        }

        // Center: Signature stroke + Lab Technician
        val sigStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val sigPath = Path().apply {
            moveTo(272f, 702f)
            lineTo(295f, 700f)
            lineTo(296f, 676f)
            lineTo(299f, 702f)
            quadTo(306f, 694f, 314f, 700f)
            lineTo(342f, 700f)
        }
        canvas.drawPath(sigPath, sigStrokePaint)

        val techPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            LabReportHindiTranslator.technicianLabel(profile.technicianLabel, hindi),
            304f,
            710f,
            techPaint
        )

        // Right: Optional uploaded Doctor Signature image + Doctor block + Technician
        val doctorSigBitmap = LabImageStorage.loadBitmap(profile.signatureImagePath)
        if (doctorSigBitmap != null) {
            drawBitmapFitInside(canvas, doctorSigBitmap, RectF(446f, 669f, 546f, 687f))
            doctorSigBitmap.recycle()
        }
        val rightDocPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.rightDoctorName, 496f, 696f, rightDocPaint)
        canvas.drawText(profile.rightDoctorQualification, 496f, 708f, rightDocPaint)
        canvas.drawText(profile.rightDoctorReg, 496f, 720f, rightDocPaint)

        val rightTechPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8.8f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            LabReportHindiTranslator.rightRoleLabel(profile.rightRoleLabel, hindi),
            496f,
            738f,
            rightTechPaint
        )
    }

    private fun drawBitmapFitInside(canvas: Canvas, bitmap: android.graphics.Bitmap, bounds: RectF) {
        if (bitmap.width <= 0 || bitmap.height <= 0) return
        val scale = minOf(bounds.width() / bitmap.width.toFloat(), bounds.height() / bitmap.height.toFloat())
        val drawW = bitmap.width * scale
        val drawH = bitmap.height * scale
        val left = bounds.left + (bounds.width() - drawW) / 2f
        val top = bounds.top + (bounds.height() - drawH) / 2f
        val dst = RectF(left, top, left + drawW, top + drawH)
        val src = Rect(0, 0, bitmap.width, bitmap.height)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bitmap, src, dst, paint)
    }

    private fun drawPageFooter(
        canvas: Canvas,
        profile: LabProfile,
        isFinalPage: Boolean,
        pageNumber: Int,
        wishY: Float?
    ) {
        val hindi = profile.reportInHindi
        val pageLabel = if (hindi) {
            if (isFinalPage) "पृष्ठ $pageNumber" else "अगले पृष्ठ पर जारी  •  पृष्ठ $pageNumber"
        } else {
            if (isFinalPage) "Page $pageNumber" else "Continued on next page  •  Page $pageNumber"
        }

        if (!profile.showFooter) {
            if (!isFinalPage || pageNumber > 1) {
                val pagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_INK_MUTED
                    textSize = 8.4f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.RIGHT
                }
                canvas.drawText(pageLabel, MARGIN_RIGHT - 2f, 763f, pagePaint)
            }
            return
        }

        if (isFinalPage && wishY != null && profile.wishLine.isNotBlank()) {
            val wishPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BLUE_TEXT
                textSize = 8.6f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
            }
            canvas.drawText(profile.wishLine, MARGIN_LEFT + 6f, wishY, wishPaint)
        }

        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(195, 190, 192)
            strokeWidth = 0.7f
        }
        canvas.drawLine(MARGIN_LEFT, 750f, MARGIN_RIGHT, 750f, rulePaint)

        if (!profile.showSignature) {
            val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK_MUTED
                textSize = 8.4f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            canvas.drawText(
                LabReportHindiTranslator.collectionNote(profile.collectionNote, hindi),
                MARGIN_LEFT + 2f,
                763f,
                notePaint
            )
        }

        if (!isFinalPage || pageNumber > 1) {
            val pagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK_MUTED
                textSize = 8.4f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(pageLabel, MARGIN_RIGHT - 2f, 763f, pagePaint)
        }

        // Bottom strip: SERUM badge + Home Collection pill
        val badgeRect = RectF(MARGIN_LEFT, 773f, MARGIN_LEFT + 68f, 795f)
        val badgeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        canvas.drawRoundRect(badgeRect, 3f, 3f, badgeBorder)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.footerBadge, MARGIN_LEFT + 34f, 787f, badgePaint)

        val homePill = RectF(364f, 773f, MARGIN_RIGHT, 795f)
        canvas.drawRoundRect(homePill, 5f, 5f, badgeBorder)
        val homeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 7.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            LabReportHindiTranslator.footerTagline(profile.footerTagline, hindi),
            (364f + MARGIN_RIGHT) / 2f,
            787f,
            homeTextPaint
        )

        // Bottom Disclaimer
        val disclaimerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 6.9f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }
        val disclaimerText = LabReportHindiTranslator.disclaimer(profile.disclaimer, hindi)
        val staticLayout = StaticLayout.Builder.obtain(
            disclaimerText,
            0,
            disclaimerText.length,
            disclaimerPaint,
            CONTENT_WIDTH.toInt()
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(1.1f, 1.0f)
            .build()

        canvas.save()
        canvas.translate(MARGIN_LEFT, 803f)
        staticLayout.draw(canvas)
        canvas.restore()
    }

    private fun drawCultureReportBlock(canvas: Canvas, block: ReportLineItem.CultureReportBlock, topY: Float, hindi: Boolean) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        
        paint.textSize = 11.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.color = COLOR_INK
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(if (hindi) "पेशाब कल्चर एवं सेंसिटिविटी जांच रिपोर्ट" else "REPORT ON CULTURE AND SENSITIVITY TEST OF ${block.testLabel}", PAGE_WIDTH / 2f, topY + 14f, paint)

        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val commRect = RectF(MARGIN_LEFT, topY + 22f, MARGIN_RIGHT, topY + 82f)
        canvas.drawRoundRect(commRect, 6f, 6f, boxPaint)
        canvas.drawRoundRect(commRect, 6f, 6f, borderPaint)

        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 10.0f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.color = COLOR_BLUE_TEXT
        canvas.drawText("COMMENTS :-", commRect.left + 10f, commRect.top + 16f, paint)

        paint.textSize = 10.0f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.color = COLOR_INK
        var commY = commRect.top + 30f
        block.commentLines.forEach { line ->
            canvas.drawText(line, commRect.left + 10f, commY, paint)
            commY += 12f
        }

        val remRect = RectF(MARGIN_LEFT, topY + 88f, MARGIN_RIGHT, topY + 136f)
        val remBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(250, 250, 250)
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(remRect, 6f, 6f, remBg)
        canvas.drawRoundRect(remRect, 6f, 6f, borderPaint)

        paint.textSize = 10.0f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.color = COLOR_BLUE_TEXT
        canvas.drawText("REMARKS :-", remRect.left + 10f, remRect.top + 14f, paint)

        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textSize = 9.0f
        paint.color = COLOR_INK
        var remY = remRect.top + 26f
        block.remarks.forEach { r ->
            canvas.drawText("* $r", remRect.left + 10f, remY, paint)
            remY += 12f
        }
    }
}
