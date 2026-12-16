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
import com.example.model.ClinicalTemplatesCatalog
import com.example.model.CustomTestItem
import com.example.model.EvaluatedTestRow
import com.example.model.LabProfile
import com.example.model.LabTestCatalog
import com.example.model.ReportExtrasCodec
import com.example.model.RowEditOverride
import com.example.model.TestPanelId
import com.example.model.ValueFlag
import java.io.File
import java.io.FileOutputStream

object CbcPdfGenerator {

    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    private const val MARGIN_LEFT = 36f
    private const val MARGIN_RIGHT = 559f
    private const val CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT
    private const val CONTENT_START_Y = 176f
    private const val FIXED_BODY_LIMIT_Y = 672f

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
    private val COLOR_ALERT_BG = Color.rgb(255, 232, 234)
    private val COLOR_TEAL = Color.rgb(10, 117, 105)
    private val COLOR_TEAL_BG = Color.rgb(218, 245, 240)
    private val COLOR_AMBER = Color.rgb(180, 83, 9)
    private val COLOR_AMBER_BG = Color.rgb(254, 243, 199)

    private sealed interface ReportLineItem {
        data class PanelBanner(val title: String) : ReportLineItem
        data class TableColumnsHeader(val showUnitsAndRange: Boolean) : ReportLineItem
        data class GroupHeading(val title: String) : ReportLineItem
        data class TestRow(
            val evaluated: EvaluatedTestRow,
            val showUnitsAndRange: Boolean,
            val customLabel: Boolean = false,
            val customNormal: Boolean = false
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
        data class CultureSensitivityBlock(
            val specimen: String,
            val result: String,
            val organism: String,
            val colony: String,
            val incubation: String,
            val method: String,
            val interpretation: String,
            val isGrowth: Boolean,
            val antibiotics: List<Pair<String, String>>,
            val remarks: List<String>
        ) : ReportLineItem
        data class HistopathologyBlock(
            val studyType: String,
            val specimen: String,
            val clinicalHistory: String,
            val gross: String,
            val microscopy: String,
            val impression: String,
            val advice: String
        ) : ReportLineItem
        data class ClinicalImpressionBox(
            val title: String,
            val body: String,
            val methodLine: String? = null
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
        val offsetMm = profile.headerOffsetMm.coerceIn(-12, 45)
        val deltaPt = offsetMm * 2.83465f
        val contentStartY = (CONTENT_START_Y + deltaPt).coerceAtLeast(142f)
        val maxBodyHeight = (FIXED_BODY_LIMIT_Y - contentStartY).coerceAtLeast(240f)
        val pages = paginateLineItems(
            lineItems = lineItems,
            maxBodyHeight = maxBodyHeight,
            endMarkerReserve = 36f,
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
            drawPageChrome(canvas, input, profile, deltaPt)
            var y = contentStartY

            for (item in pageItems) {
                when (item) {
                    is ReportLineItem.PanelBanner -> {
                        drawPanelTitleBar(canvas, item.title, y)
                        y += 20f
                    }
                    is ReportLineItem.TableColumnsHeader -> {
                        drawTableColumnHeaders(canvas, y, item.showUnitsAndRange, hindi)
                        y += 16.5f
                    }
                    is ReportLineItem.GroupHeading -> {
                        y += 14.8f
                        drawGroupHeading(canvas, item.title, y)
                    }
                    is ReportLineItem.TestRow -> {
                        y += 15.2f
                        drawEvaluatedRow(
                            canvas = canvas,
                            evaluated = item.evaluated,
                            baselineY = y,
                            showUnitsAndRange = item.showUnitsAndRange,
                            hindi = hindi,
                            customLabel = item.customLabel,
                            customNormal = item.customNormal
                        )
                    }
                    is ReportLineItem.WidalMatrixBlock -> {
                        drawWidalMatrix(canvas, item, y, hindi)
                        y += 118f
                    }
                    is ReportLineItem.CultureReportBlock -> {
                        drawCultureReportBlock(canvas, item, y, hindi)
                        y += 144f
                    }
                    is ReportLineItem.CultureSensitivityBlock -> {
                        y += drawCultureSensitivityBlock(canvas, item, y, hindi)
                    }
                    is ReportLineItem.HistopathologyBlock -> {
                        y += drawHistopathologyBlock(canvas, item, y)
                    }
                    is ReportLineItem.ClinicalImpressionBox -> {
                        y += drawClinicalImpressionBox(canvas, item, y)
                    }
                    is ReportLineItem.CustomRow -> {
                        y += 15.2f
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
                y += 20f
                val endPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_INK
                    textSize = 10.4f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                    textAlign = Paint.Align.CENTER
                }
                val endLabel = if (hindi) "****  रिपोर्ट समाप्त  ****" else "****  END OF REPORT  ****"
                canvas.drawText(endLabel, PAGE_WIDTH / 2f, y, endPaint)

                drawVerificationQr(canvas, input, profile)
                (y + 16f).coerceAtMost(672f)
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
                    if (panelTotal <= 78f) {
                        panelTotal - reqHeight
                    } else {
                        // Keep banner + column header + at least 2 rows together so medium/large panels start right away
                        50f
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
        val rowEdits = ReportExtrasCodec.getRowEdits(input.values)
        val customTests = input.customTests.filterNot { rowEdits[it.key]?.hidden == true }
        val activePanels = CbcCalculator.activePanels(input).ifEmpty {
            if (customTests.isNotEmpty()) emptyList() else listOf(TestPanelId.CBC)
        }
        val items = mutableListOf<ReportLineItem>()

        activePanels.forEachIndexed { panelIndex, panelId ->
            if (panelIndex > 0) {
                items += ReportLineItem.PanelSpacer(10f)
            }
            items += ReportLineItem.PanelBanner(LabReportHindiTranslator.panelHeading(panelId, hindi))

            if (panelId == TestPanelId.CULTURE_SENSITIVITY) {
                val specimen = input.valueOf(ClinicalTemplatesCatalog.CS_SPECIMEN).trim()
                    .ifBlank { "Urine (Mid-Stream)" }
                val antibiotics = ClinicalTemplatesCatalog.selectedAntibiotics(input.values)
                val isGrowth = ClinicalTemplatesCatalog.isCultureGrowth(input.values)
                val result = input.valueOf(ClinicalTemplatesCatalog.CS_RESULT).trim().ifBlank {
                    if (isGrowth) "Significant Growth" else "No Growth"
                }
                val organism = input.valueOf(ClinicalTemplatesCatalog.CS_ORGANISM).trim()
                val colony = input.valueOf(ClinicalTemplatesCatalog.CS_COLONY).trim()
                val incubation = input.valueOf(ClinicalTemplatesCatalog.CS_INCUBATION).trim()
                    .ifBlank { "48 hours at 37°C (Aerobic)" }
                val method = input.valueOf(ClinicalTemplatesCatalog.CS_METHOD).trim()
                val interpretation = input.valueOf(ClinicalTemplatesCatalog.CS_INTERPRETATION).trim().ifBlank {
                    if (isGrowth) {
                        if (organism.isNotBlank()) {
                            "Significant growth of $organism isolated. Antibiotic sensitivity pattern tabulated below."
                        } else {
                            "Significant bacterial growth isolated. Correlate clinically."
                        }
                    } else {
                        "No significant bacterial growth isolated in the given specimen."
                    }
                }
                items += ReportLineItem.CultureSensitivityBlock(
                    specimen = specimen,
                    result = result,
                    organism = organism,
                    colony = colony,
                    incubation = incubation,
                    method = method,
                    interpretation = interpretation,
                    isGrowth = isGrowth,
                    antibiotics = antibiotics,
                    remarks = ClinicalTemplatesCatalog.defaultCultureRemarks(specimen)
                )
            } else if (panelId == TestPanelId.HISTOPATHOLOGY) {
                items += ReportLineItem.HistopathologyBlock(
                    studyType = input.valueOf(ClinicalTemplatesCatalog.HISTO_TYPE).trim()
                        .ifBlank { "HISTOPATHOLOGY / CYTOLOGY REPORT" },
                    specimen = input.valueOf(ClinicalTemplatesCatalog.HISTO_SPECIMEN).trim(),
                    clinicalHistory = input.valueOf(ClinicalTemplatesCatalog.HISTO_CLINICAL).trim(),
                    gross = input.valueOf(ClinicalTemplatesCatalog.HISTO_GROSS).trim(),
                    microscopy = input.valueOf(ClinicalTemplatesCatalog.HISTO_MICROSCOPY).trim(),
                    impression = input.valueOf(ClinicalTemplatesCatalog.HISTO_IMPRESSION).trim(),
                    advice = input.valueOf(ClinicalTemplatesCatalog.HISTO_ADVICE).trim()
                )
            } else {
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

                    val widalMethod = input.valueOf(ClinicalTemplatesCatalog.WIDAL_METHOD).trim()
                    val widalImp = input.valueOf(ClinicalTemplatesCatalog.WIDAL_IMPRESSION).trim()
                    if (widalMethod.isNotBlank() || widalImp.isNotBlank()) {
                        items += ReportLineItem.ClinicalImpressionBox(
                            title = if (hindi) "क्लिनिकल व्याख्या (INTERPRETATION)" else "CLINICAL INTERPRETATION",
                            body = widalImp,
                            methodLine = widalMethod.ifBlank { null }
                        )
                    }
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
                            // Preserve full 19-row standard CBC sheet; include extended CBC indices only when filled; honor hidden overrides
                            panelTests.filter { def ->
                                val ov = rowEdits[def.id]
                                val rawVal = ov?.value ?: input.valueOf(def.id)
                                ov?.hidden != true && (def.groupHeading != "EXTENDED CBC INDICES" || rawVal.isNotBlank())
                            }
                        } else {
                            // Other panels print every test where a value was entered (or overridden), honoring hidden overrides
                            panelTests.filter { def ->
                                val ov = rowEdits[def.id]
                                val rawVal = ov?.value ?: input.valueOf(def.id)
                                ov?.hidden != true &&
                                    !(panelId == TestPanelId.SEMEN && def.id == ClinicalTemplatesCatalog.SEMEN_IMPRESSION) &&
                                    rawVal.isNotBlank()
                            }
                        }

                        var lastGroup: String? = null
                        testsToDraw.forEach { def ->
                            if (def.groupHeading != null && def.groupHeading != lastGroup) {
                                items += ReportLineItem.GroupHeading(
                                    LabReportHindiTranslator.groupHeading(def.groupHeading, hindi)
                                )
                                lastGroup = def.groupHeading
                            }
                            val ov = rowEdits[def.id]
                            val effectiveDef = if (ov != null) {
                                def.copy(
                                    label = ov.label ?: def.label,
                                    unit = ov.unit ?: def.unit,
                                    normalRangeText = ov.normal ?: def.normalRangeText
                                )
                            } else {
                                def
                            }
                            val rawVal = ov?.value ?: input.valueOf(def.id)
                            val baseEvaluated = CbcCalculator.evaluateRow(effectiveDef, rawVal, input.sex, input.age)
                            val evaluated = when (ov?.flag) {
                                "H" -> baseEvaluated.copy(flag = ValueFlag.HIGH, isQualitativeAbnormal = false)
                                "L" -> baseEvaluated.copy(flag = ValueFlag.LOW, isQualitativeAbnormal = false)
                                "A" -> baseEvaluated.copy(flag = ValueFlag.NORMAL, isQualitativeAbnormal = true)
                                "N" -> baseEvaluated.copy(flag = ValueFlag.NORMAL, isQualitativeAbnormal = false)
                                else -> baseEvaluated
                            }
                            items += ReportLineItem.TestRow(
                                evaluated = evaluated,
                                showUnitsAndRange = showUnitsAndRange,
                                customLabel = ov?.label != null,
                                customNormal = ov?.normal != null
                            )
                        }

                        if (panelId == TestPanelId.SEMEN) {
                            val semenImp = input.valueOf(ClinicalTemplatesCatalog.SEMEN_IMPRESSION).trim()
                            if (semenImp.isNotBlank()) {
                                items += ReportLineItem.ClinicalImpressionBox(
                                    title = if (hindi) "क्लिनिकल निष्कर्ष (IMPRESSION)" else "CLINICAL IMPRESSION",
                                    body = semenImp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (customTests.isNotEmpty()) {
            if (items.isNotEmpty()) items += ReportLineItem.PanelSpacer(10f)
            items += ReportLineItem.PanelBanner(LabReportHindiTranslator.customPanelHeading(hindi))
            items += ReportLineItem.TableColumnsHeader(showUnitsAndRange = true)
            customTests.forEach { custom ->
                val ov = rowEdits[custom.key]
                val effectiveCustom = if (ov != null) {
                    custom.copy(
                        name = ov.label ?: custom.name,
                        result = ov.value ?: custom.result,
                        unit = ov.unit ?: custom.unit,
                        normalRange = ov.normal ?: custom.normalRange,
                        manualFlag = if (ov.flag.isNotEmpty()) ov.flag else custom.manualFlag
                    )
                } else {
                    custom
                }
                items += ReportLineItem.CustomRow(effectiveCustom)
            }
        }

        val remarks = input.remarks
        if (remarks.isNotBlank()) {
            items += ReportLineItem.PanelSpacer(8f)
            items += ReportLineItem.RemarksBlock(remarks)
        }
        return items
    }

    private fun itemHeight(item: ReportLineItem): Float = when (item) {
        is ReportLineItem.PanelBanner -> 20f
        is ReportLineItem.TableColumnsHeader -> 16.5f
        is ReportLineItem.GroupHeading -> 14.8f
        is ReportLineItem.TestRow -> 15.2f
        is ReportLineItem.CustomRow -> 15.2f
        is ReportLineItem.WidalMatrixBlock -> 118f
        is ReportLineItem.CultureReportBlock -> 144f
        is ReportLineItem.CultureSensitivityBlock -> measureCultureSensitivityHeight(item)
        is ReportLineItem.HistopathologyBlock -> measureHistopathologyHeight(item)
        is ReportLineItem.ClinicalImpressionBox -> measureClinicalImpressionHeight(item)
        is ReportLineItem.RemarksBlock -> 34f
        is ReportLineItem.PanelSpacer -> item.height
    }

    private fun drawPageChrome(
        canvas: Canvas,
        input: CbcReportInput,
        profile: LabProfile,
        deltaPt: Float
    ) {
        canvas.drawColor(Color.WHITE)
        if (profile.showHeader) {
            drawHeader(canvas, profile, deltaPt)
        }
        val patientStartY = (112f + deltaPt).coerceAtLeast(78f)
        drawPatientBox(canvas, input, profile.reportInHindi, patientStartY)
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
        val textY = topY + 11f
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
        canvas.drawLine(MARGIN_LEFT, topY + 15f, MARGIN_RIGHT, topY + 15f, dividerPaint)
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
        hindi: Boolean,
        customLabel: Boolean = false,
        customNormal: Boolean = false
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

        val label = if (customLabel) {
            evaluated.definition.label
        } else {
            LabReportHindiTranslator.testLabel(
                evaluated.definition.id,
                evaluated.definition.label,
                hindi
            )
        }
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
                val rangeText = if (customNormal) {
                    evaluated.definition.normalRangeText
                } else {
                    LabReportHindiTranslator.normalRangeText(
                        evaluated.definition.normalRangeText,
                        hindi
                    )
                }
                canvas.drawText(rangeText, 434f, baselineY, unitRangePaint)
            }
        }
        canvas.drawLine(MARGIN_LEFT, baselineY + 4.0f, MARGIN_RIGHT, baselineY + 4.0f, subtleLinePaint)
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
        canvas.drawLine(MARGIN_LEFT, baselineY + 4.0f, MARGIN_RIGHT, baselineY + 4.0f, subtleLinePaint)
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

    private fun drawHeader(canvas: Canvas, profile: LabProfile, deltaPt: Float = 0f) {
        val headerBottomY = (96f + deltaPt).coerceAtLeast(62f)
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_HEADER_BG
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), headerBottomY, headerBgPaint)

        val bottomRulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.8f
        }
        canvas.drawLine(MARGIN_LEFT, headerBottomY, MARGIN_RIGHT, headerBottomY, bottomRulePaint)

        canvas.save()
        if (deltaPt < 0f) {
            val scale = (headerBottomY / 96f).coerceIn(0.64f, 1f)
            canvas.scale(scale, scale, PAGE_WIDTH / 2f, 0f)
        } else if (deltaPt > 0f) {
            canvas.translate(0f, (deltaPt * 0.35f).coerceAtMost(24f))
        }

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
        canvas.restore()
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

    private fun drawPatientBox(
        canvas: Canvas,
        input: CbcReportInput,
        hindi: Boolean,
        startY: Float = 112f
    ) {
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

        var y = startY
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
        canvas.drawLine(MARGIN_LEFT, 682f, MARGIN_RIGHT, 682f, rulePaint)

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
            canvas.drawText(words.take(mid).joinToString(" "), 98f, 718f, leftSigPaint)
            canvas.drawText(words.drop(mid).joinToString(" "), 98f, 730f, leftSigPaint)
        } else {
            canvas.drawText(collectionNoteText, 98f, 724f, leftSigPaint)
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
            moveTo(272f, 716f)
            lineTo(295f, 714f)
            lineTo(296f, 690f)
            lineTo(299f, 716f)
            quadTo(306f, 708f, 314f, 714f)
            lineTo(342f, 714f)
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
            724f,
            techPaint
        )

        // Right: Optional uploaded Doctor Signature image + Doctor block
        val doctorSigBitmap = LabImageStorage.loadBitmap(profile.signatureImagePath)
        if (doctorSigBitmap != null) {
            drawBitmapFitInside(canvas, doctorSigBitmap, RectF(446f, 683f, 546f, 701f))
            doctorSigBitmap.recycle()
        }
        val rightDocPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.rightDoctorName, 496f, 710f, rightDocPaint)
        canvas.drawText(profile.rightDoctorQualification, 496f, 722f, rightDocPaint)
        canvas.drawText(profile.rightDoctorReg, 496f, 734f, rightDocPaint)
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
                canvas.drawText(pageLabel, MARGIN_RIGHT - 2f, 834f, pagePaint)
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
            canvas.drawText(pageLabel, MARGIN_RIGHT - 2f, 834f, pagePaint)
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

    private fun buildTextLayout(
        text: String,
        textSize: Float,
        typeface: Typeface,
        color: Int,
        widthPx: Int,
        lineSpacingAdd: Float = 1.6f
    ): StaticLayout {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = textSize
            this.typeface = typeface
        }
        return StaticLayout.Builder.obtain(text, 0, text.length, tp, widthPx.coerceAtLeast(80))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(lineSpacingAdd, 1.0f)
            .build()
    }

    private fun measureCultureSensitivityHeight(block: ReportLineItem.CultureSensitivityBlock): Float {
        var h = 18f // centered report subtitle
        val labelRows = mutableListOf(
            "SPECIMEN" to block.specimen,
            "CULTURE RESULT" to block.result
        )
        if (block.organism.isNotBlank()) labelRows += "ORGANISM ISOLATED" to block.organism
        if (block.colony.isNotBlank()) labelRows += "COLONY COUNT" to block.colony
        labelRows += "INCUBATION" to block.incubation
        if (block.method.isNotBlank() && block.antibiotics.isNotEmpty()) {
            labelRows += "METHOD" to block.method
        }
        val interpLayout = buildTextLayout(
            text = block.interpretation,
            textSize = 9.3f,
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL),
            color = COLOR_INK,
            widthPx = (CONTENT_WIDTH - 134f).toInt()
        )
        val summaryBoxH = 14f + labelRows.size * 14.5f + interpLayout.height + 10f
        h += summaryBoxH + 8f

        if (block.antibiotics.isNotEmpty()) {
            val rowPairs = (block.antibiotics.size + 1) / 2
            h += 17f + 15f + (rowPairs * 15.5f) + 16f + 8f
        }

        if (block.remarks.isNotEmpty()) {
            var remH = 16f
            block.remarks.forEach { r ->
                val rl = buildTextLayout(
                    text = "• $r",
                    textSize = 8.1f,
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL),
                    color = COLOR_INK_MUTED,
                    widthPx = (CONTENT_WIDTH - 20f).toInt(),
                    lineSpacingAdd = 1.2f
                )
                remH += rl.height + 3f
            }
            h += remH + 10f
        }
        return h + 4f
    }

    private fun drawCultureSensitivityBlock(
        canvas: Canvas,
        block: ReportLineItem.CultureSensitivityBlock,
        startY: Float,
        hindi: Boolean
    ): Float {
        var y = startY

        val specShort = block.specimen.substringBefore("(").trim().uppercase().ifBlank { "SPECIMEN" }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 10.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subText = if (hindi) {
            "कल्चर एवं एंटीबायोटिक सेंसिटिविटी रिपोर्ट ($specShort)"
        } else {
            "REPORT ON CULTURE AND SENSITIVITY TEST OF $specShort"
        }
        canvas.drawText(subText, PAGE_WIDTH / 2f, y + 12.5f, subtitlePaint)
        y += 18f

        val kvRows = mutableListOf<Triple<String, String, Boolean>>(
            Triple("SPECIMEN", block.specimen, false),
            Triple("CULTURE RESULT", block.result, true)
        )
        if (block.organism.isNotBlank()) kvRows += Triple("ORGANISM ISOLATED", block.organism, true)
        if (block.colony.isNotBlank()) kvRows += Triple("COLONY COUNT", block.colony, false)
        kvRows += Triple("INCUBATION", block.incubation, false)
        if (block.method.isNotBlank() && block.antibiotics.isNotEmpty()) {
            kvRows += Triple("METHOD", block.method, false)
        }

        val interpLayout = buildTextLayout(
            text = block.interpretation,
            textSize = 9.3f,
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL),
            color = COLOR_INK,
            widthPx = (CONTENT_WIDTH - 134f).toInt()
        )
        val summaryH = 14f + kvRows.size * 14.5f + interpLayout.height + 10f
        val summaryRect = RectF(MARGIN_LEFT, y, MARGIN_RIGHT, y + summaryH)
        val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.75f
        }
        canvas.drawRoundRect(summaryRect, 4f, 4f, cardBg)
        canvas.drawRoundRect(summaryRect, 4f, 4f, borderPaint)

        val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.4f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val boldValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (block.isGrowth) COLOR_ALERT_RED else COLOR_TEAL
            textSize = 9.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        var rowY = y + 15f
        val colonX = MARGIN_LEFT + 114f
        val valX = MARGIN_LEFT + 124f
        kvRows.forEach { (k, v, emphasize) ->
            canvas.drawText(k, MARGIN_LEFT + 10f, rowY, keyPaint)
            canvas.drawText(":", colonX, rowY, keyPaint)
            canvas.drawText(v, valX, rowY, if (emphasize) boldValPaint else valPaint)
            rowY += 14.5f
        }

        // Interpretation row (wrapped via StaticLayout)
        canvas.drawText("INTERPRETATION", MARGIN_LEFT + 10f, rowY, keyPaint)
        canvas.drawText(":", colonX, rowY, keyPaint)
        canvas.save()
        canvas.translate(valX, rowY - 9.5f)
        interpLayout.draw(canvas)
        canvas.restore()

        y += summaryH + 8f

        // 2-Column Compact Antibiotic Sensitivity (S / I / R) Table
        if (block.antibiotics.isNotEmpty()) {
            val secBar = RectF(MARGIN_LEFT, y, MARGIN_RIGHT, y + 16f)
            val secBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_TITLE_BAR_BG
                style = Paint.Style.FILL
            }
            canvas.drawRect(secBar, secBg)
            canvas.drawRect(secBar, borderPaint)

            val secTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK
                textSize = 9.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                if (hindi) "एंटीबायोटिक सेंसिटिविटी पैटर्न (S / I / R)" else "ANTIBIOTIC SENSITIVITY PATTERN (ANTIBIOGRAM)",
                MARGIN_LEFT + CONTENT_WIDTH / 2f,
                y + 11.5f,
                secTitlePaint
            )
            y += 17f

            val halfW = CONTENT_WIDTH / 2f
            val midX = MARGIN_LEFT + halfW
            val colHeaderH = 15f
            val hdrBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BLUE_BOX_BG
                style = Paint.Style.FILL
            }
            canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + colHeaderH, hdrBg)
            canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + colHeaderH, borderPaint)
            canvas.drawLine(midX, y, midX, y + colHeaderH, borderPaint)

            val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BLUE_TEXT
                textSize = 8.4f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("ANTIBIOTIC", MARGIN_LEFT + 6f, y + 10.5f, thPaint)
            canvas.drawText("SENSITIVITY", midX - 66f, y + 10.5f, thPaint)
            canvas.drawText("ANTIBIOTIC", midX + 6f, y + 10.5f, thPaint)
            canvas.drawText("SENSITIVITY", MARGIN_RIGHT - 66f, y + 10.5f, thPaint)
            y += colHeaderH

            val rowH = 15.5f
            val numRows = (block.antibiotics.size + 1) / 2
            val leftItems = block.antibiotics.take(numRows)
            val rightItems = block.antibiotics.drop(numRows)

            val abNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK
                textSize = 8.6f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_ROW_DIVIDER
                strokeWidth = 0.5f
            }
            val altBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(250, 249, 248)
                style = Paint.Style.FILL
            }

            for (r in 0 until numRows) {
                val rTop = y + r * rowH
                if (r % 2 == 1) {
                    canvas.drawRect(MARGIN_LEFT, rTop, MARGIN_RIGHT, rTop + rowH, altBg)
                }
                leftItems.getOrNull(r)?.let { (name, grade) ->
                    canvas.drawText(name.take(28), MARGIN_LEFT + 6f, rTop + 10.8f, abNamePaint)
                    drawSirBadge(canvas, grade, midX - 68f, rTop + 2f, midX - 5f, rTop + rowH - 2f)
                }
                rightItems.getOrNull(r)?.let { (name, grade) ->
                    canvas.drawText(name.take(28), midX + 6f, rTop + 10.8f, abNamePaint)
                    drawSirBadge(canvas, grade, MARGIN_RIGHT - 68f, rTop + 2f, MARGIN_RIGHT - 5f, rTop + rowH - 2f)
                }
                canvas.drawLine(MARGIN_LEFT, rTop + rowH, MARGIN_RIGHT, rTop + rowH, dividerPaint)
            }
            val tableBottom = y + numRows * rowH
            canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, tableBottom, borderPaint)
            canvas.drawLine(midX, y, midX, tableBottom, borderPaint)
            y = tableBottom

            // Legend row
            val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK_MUTED
                textSize = 7.9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText(
                "Legend:   S = Sensitive (Drug of Choice)    •    I = Intermediate    •    R = Resistant",
                MARGIN_LEFT + 6f,
                y + 11.5f,
                legendPaint
            )
            y += 24f
        }

        // Remarks Box
        if (block.remarks.isNotEmpty()) {
            val layouts = block.remarks.map { r ->
                buildTextLayout(
                    text = "• $r",
                    textSize = 8.1f,
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL),
                    color = COLOR_INK_MUTED,
                    widthPx = (CONTENT_WIDTH - 20f).toInt(),
                    lineSpacingAdd = 1.2f
                )
            }
            val remBoxH = 16f + layouts.sumOf { it.height + 3 } + 6f
            val remRect = RectF(MARGIN_LEFT, y, MARGIN_RIGHT, y + remBoxH)
            val remBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(250, 249, 248)
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(remRect, 4f, 4f, remBg)
            canvas.drawRoundRect(remRect, 4f, 4f, borderPaint)

            val remTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BLUE_TEXT
                textSize = 8.6f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("REMARKS :-", MARGIN_LEFT + 9f, y + 12f, remTitle)
            var ry = y + 16f
            layouts.forEach { layout ->
                canvas.save()
                canvas.translate(MARGIN_LEFT + 10f, ry)
                layout.draw(canvas)
                canvas.restore()
                ry += layout.height + 3f
            }
            y += remBoxH + 4f
        }

        return (y - startY) + 4f
    }

    private fun drawSirBadge(canvas: Canvas, grade: String, left: Float, top: Float, right: Float, bottom: Float) {
        val (bg, fg, label) = when (grade.uppercase()) {
            "S" -> Triple(COLOR_TEAL_BG, COLOR_TEAL, "SENSITIVE (S)")
            "I" -> Triple(COLOR_AMBER_BG, COLOR_AMBER, "INTERMED. (I)")
            else -> Triple(COLOR_ALERT_BG, COLOR_ALERT_RED, "RESISTANT (R)")
        }
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bg
            style = Paint.Style.FILL
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fg
            textSize = 7.4f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawRoundRect(RectF(left, top, right, bottom), 3f, 3f, pillPaint)
        canvas.drawText(label, (left + right) / 2f, bottom - 3.2f, textPaint)
    }

    private fun measureHistopathologyHeight(block: ReportLineItem.HistopathologyBlock): Float {
        var h = 18f // study type heading
        val bodyW = (CONTENT_WIDTH - 14f).toInt()
        val sections = listOf(
            "SPECIMEN / SITE" to block.specimen,
            "CLINICAL HISTORY" to block.clinicalHistory,
            "GROSS EXAMINATION" to block.gross,
            "MICROSCOPIC EXAMINATION" to block.microscopy
        ).filter { it.second.isNotBlank() }

        sections.forEach { (_, body) ->
            val layout = buildTextLayout(
                text = body,
                textSize = 9.4f,
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL),
                color = COLOR_INK,
                widthPx = bodyW
            )
            h += 13f + layout.height + 8f
        }

        if (block.impression.isNotBlank()) {
            val impLayout = buildTextLayout(
                text = block.impression,
                textSize = 9.8f,
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD),
                color = COLOR_BURGUNDY,
                widthPx = (CONTENT_WIDTH - 24f).toInt()
            )
            h += 16f + impLayout.height + 16f
        }

        if (block.advice.isNotBlank()) {
            val advLayout = buildTextLayout(
                text = "ADVICE / NOTE: ${block.advice}",
                textSize = 8.9f,
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC),
                color = COLOR_BLUE_TEXT,
                widthPx = bodyW
            )
            h += advLayout.height + 8f
        }
        return h + 4f
    }

    private fun drawHistopathologyBlock(
        canvas: Canvas,
        block: ReportLineItem.HistopathologyBlock,
        startY: Float
    ): Float {
        var y = startY
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BURGUNDY
            textSize = 10.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(block.studyType.uppercase(), PAGE_WIDTH / 2f, y + 12.5f, subPaint)
        y += 18f

        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ROW_DIVIDER
            strokeWidth = 0.6f
        }
        val bodyW = (CONTENT_WIDTH - 14f).toInt()
        val sections = listOf(
            "SPECIMEN / SITE :" to block.specimen,
            "CLINICAL HISTORY :" to block.clinicalHistory,
            "GROSS EXAMINATION :" to block.gross,
            "MICROSCOPIC EXAMINATION :" to block.microscopy
        ).filter { it.second.isNotBlank() }

        sections.forEach { (title, body) ->
            canvas.drawText(title, MARGIN_LEFT + 4f, y + 9.5f, headingPaint)
            y += 13f
            val layout = buildTextLayout(
                text = body,
                textSize = 9.4f,
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL),
                color = COLOR_INK,
                widthPx = bodyW
            )
            canvas.save()
            canvas.translate(MARGIN_LEFT + 8f, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 4f
            canvas.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, rulePaint)
            y += 4f
        }

        if (block.impression.isNotBlank()) {
            val impLayout = buildTextLayout(
                text = block.impression,
                textSize = 9.8f,
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD),
                color = COLOR_BURGUNDY,
                widthPx = (CONTENT_WIDTH - 24f).toInt()
            )
            val boxH = 16f + impLayout.height + 10f
            val boxRect = RectF(MARGIN_LEFT, y + 2f, MARGIN_RIGHT, y + 2f + boxH)
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(252, 244, 246)
                style = Paint.Style.FILL
            }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BURGUNDY
                style = Paint.Style.STROKE
                strokeWidth = 0.85f
            }
            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BURGUNDY
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(boxRect, 4f, 4f, bgPaint)
            canvas.drawRoundRect(boxRect, 4f, 4f, borderPaint)
            canvas.drawRect(MARGIN_LEFT, y + 2f, MARGIN_LEFT + 4f, y + 2f + boxH, accentPaint)

            val impHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BURGUNDY
                textSize = 8.9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("FINAL IMPRESSION / DIAGNOSIS :", MARGIN_LEFT + 12f, y + 14.5f, impHeaderPaint)
            canvas.save()
            canvas.translate(MARGIN_LEFT + 12f, y + 19f)
            impLayout.draw(canvas)
            canvas.restore()
            y += boxH + 8f
        }

        if (block.advice.isNotBlank()) {
            val advLayout = buildTextLayout(
                text = "ADVICE / NOTE: ${block.advice}",
                textSize = 8.9f,
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC),
                color = COLOR_BLUE_TEXT,
                widthPx = bodyW
            )
            canvas.save()
            canvas.translate(MARGIN_LEFT + 6f, y + 2f)
            advLayout.draw(canvas)
            canvas.restore()
            y += advLayout.height + 8f
        }

        return (y - startY) + 4f
    }

    private fun measureClinicalImpressionHeight(block: ReportLineItem.ClinicalImpressionBox): Float {
        var h = 14f
        if (!block.methodLine.isNullOrBlank()) h += 13f
        if (block.body.isNotBlank()) {
            val layout = buildTextLayout(
                text = block.body,
                textSize = 9.2f,
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD),
                color = COLOR_INK,
                widthPx = (CONTENT_WIDTH - 24f).toInt()
            )
            h += layout.height + 6f
        }
        return h + 12f
    }

    private fun drawClinicalImpressionBox(
        canvas: Canvas,
        block: ReportLineItem.ClinicalImpressionBox,
        startY: Float
    ): Float {
        val totalH = measureClinicalImpressionHeight(block)
        val boxRect = RectF(MARGIN_LEFT, startY + 4f, MARGIN_RIGHT, startY + totalH - 4f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_BOX_BG
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_BOX_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.75f
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(boxRect, 4f, 4f, bgPaint)
        canvas.drawRoundRect(boxRect, 4f, 4f, borderPaint)
        canvas.drawRect(MARGIN_LEFT, boxRect.top, MARGIN_LEFT + 3.5f, boxRect.bottom, accentPaint)

        var cy = boxRect.top + 12.5f
        val hdrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BLUE_TEXT
            textSize = 8.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(block.title, MARGIN_LEFT + 10f, cy, hdrPaint)
        cy += 4f

        if (!block.methodLine.isNullOrBlank()) {
            val mPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK_MUTED
                textSize = 8.6f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            cy += 10f
            canvas.drawText("Method: ${block.methodLine}", MARGIN_LEFT + 10f, cy, mPaint)
            cy += 3f
        }

        if (block.body.isNotBlank()) {
            val bodyLayout = buildTextLayout(
                text = block.body,
                textSize = 9.2f,
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD),
                color = COLOR_INK,
                widthPx = (CONTENT_WIDTH - 24f).toInt()
            )
            canvas.save()
            canvas.translate(MARGIN_LEFT + 10f, cy + 2f)
            bodyLayout.draw(canvas)
            canvas.restore()
        }
        return totalH
    }
}
