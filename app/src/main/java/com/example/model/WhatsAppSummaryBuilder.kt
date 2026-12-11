package com.example.model

import com.example.pdf.LabReportHindiTranslator
import java.util.Locale

object WhatsAppSummaryBuilder {

    private data class HighlightEntry(
        val id: String,
        val label: String,
        val result: String,
        val unit: String,
        val isFlagged: Boolean,
        val statusSuffix: String
    )

    private val priorityHighlightIds = listOf(
        "hb", "plt", "wbc", "rbc",
        "fbs", "ppbs", "rbs", "hba1c",
        "sgpt", "sgot", "bili_total", "sgpt_only", "sgot_only",
        "creatinine", "urea", "uric_acid",
        "tsh", "chol_total", "triglycerides",
        "malaria_mp", "dengue_ns1", "widal_result",
        "blood_group", "rh_factor", "upt", "crp"
    )

    fun buildSummary(
        input: CbcReportInput,
        profile: LabProfile,
        hindi: Boolean = profile.reportInHindi
    ): String {
        val labName = profile.labName.trim().ifEmpty { "SERUM GROUP" }
        val patientName = input.patientName.trim().ifEmpty { if (hindi) "मरीज" else "Patient" }
        val patientCode = input.patientCode.trim().ifEmpty { "--" }
        val dateText = input.reportedOn.trim().ifEmpty { input.receivedOn.trim().ifEmpty { "--" } }
        val ageSex = LabReportHindiTranslator.ageSexFormatted(input.age, input.sex, hindi)
        val status = input.reportStatus
        val statusLabel = LabReportHindiTranslator.reportStatusLabel(status.code, status.label, hindi)
        val activePanels = CbcCalculator.activePanels(input)
        val customTests = input.customTests

        val panelNames = activePanels.map { it.shortTitle }.toMutableList()
        if (customTests.isNotEmpty()) {
            panelNames += if (hindi) "+${customTests.size} अन्य" else "+${customTests.size} Custom"
        }
        val panelsText = panelNames.joinToString(", ").ifEmpty {
            if (hindi) "पैथोलॉजी जांच" else "Pathology Report"
        }

        val allEntries = collectEvaluatedEntries(input, hindi)
        val flaggedEntries = allEntries.filter { it.isFlagged }
        val widalSummary = buildWidalSummaryLine(input, hindi)

        val sb = StringBuilder()
        sb.append("*").append(labName).append("*").append('\n')
        if (hindi) {
            sb.append("📄 *लैब रिपोर्ट सारांश* • ").append(statusLabel).append('\n')
            sb.append("👤 मरीज: *").append(patientName.uppercase(Locale.ROOT)).append("* (").append(ageSex).append(")\n")
            sb.append("🆔 कोड: ").append(patientCode).append(" | 📅 तारीख: ").append(dateText).append('\n')
            if (input.referredBy.isNotBlank()) {
                sb.append("🩺 डॉक्टर: ").append(input.referredBy.trim()).append('\n')
            }
            sb.append("🧪 जांच: ").append(panelsText).append('\n')
        } else {
            sb.append("📄 *Lab Report Summary* • ").append(statusLabel).append('\n')
            sb.append("👤 Patient: *").append(patientName.uppercase(Locale.ROOT)).append("* (").append(ageSex).append(")\n")
            sb.append("🆔 Code: ").append(patientCode).append(" | 📅 Date: ").append(dateText).append('\n')
            if (input.referredBy.isNotBlank()) {
                sb.append("🩺 Ref. By: ").append(input.referredBy.trim()).append('\n')
            }
            sb.append("🧪 Panels: ").append(panelsText).append('\n')
        }

        if (flaggedEntries.isNotEmpty()) {
            sb.append('\n')
            sb.append(
                if (hindi) "⚠️ *मुख्य / असामान्य परिणाम (${flaggedEntries.size}):*"
                else "⚠️ *Flagged / Attention Values (${flaggedEntries.size}):*"
            ).append('\n')
            flaggedEntries.take(10).forEach { entry ->
                sb.append("🔴 *").append(entry.label).append("*: ").append(entry.result)
                if (entry.unit.isNotBlank()) sb.append(' ').append(entry.unit)
                if (entry.statusSuffix.isNotBlank()) sb.append(" (").append(entry.statusSuffix).append(')')
                sb.append('\n')
            }
            if (flaggedEntries.size > 10) {
                val extra = flaggedEntries.size - 10
                sb.append(
                    if (hindi) "...और $extra अन्य मान पूर्ण PDF रिपोर्ट में देखें।\n"
                    else "...+$extra more flagged values in the full PDF report.\n"
                )
            }
        } else if (allEntries.isNotEmpty() || widalSummary != null) {
            sb.append('\n')
            sb.append(
                if (hindi) "✅ *सभी जांचे सामान्य सीमा में हैं।*"
                else "✅ *All tested parameters are within normal range.*"
            ).append('\n')
            val highlights = pickNormalHighlights(allEntries)
            highlights.forEach { entry ->
                sb.append("• ").append(entry.label).append(": *").append(entry.result).append('*')
                if (entry.unit.isNotBlank()) sb.append(' ').append(entry.unit)
                sb.append('\n')
            }
        }

        if (widalSummary != null && flaggedEntries.none { it.label.contains("WIDAL", ignoreCase = true) || it.label.contains("विडाल") }) {
            sb.append("• ").append(widalSummary).append('\n')
        }

        val remarks = LabReportHindiTranslator.remarksText(input.remarks, hindi)
        if (remarks.isNotBlank()) {
            sb.append('\n')
            sb.append(if (hindi) "📝 *नोट:* " else "📝 *Note:* ").append(remarks).append('\n')
        }

        val billing = input.billingInfo
        if (billing.isConfigured) {
            val modeText = LabReportHindiTranslator.paymentMode(billing.paymentMode, hindi)
            sb.append('\n')
            if (billing.dueAmount > 0) {
                sb.append(
                    if (hindi) "💰 बिल: ₹${billing.netAmount} | जमा: ₹${billing.cleanPaid} | *बकाया: ₹${billing.dueAmount}*"
                    else "💰 Bill: ₹${billing.netAmount} | Paid: ₹${billing.cleanPaid} | *Balance Due: ₹${billing.dueAmount}*"
                ).append('\n')
            } else {
                sb.append(
                    if (hindi) "💰 भुगतान पूर्ण: ₹${billing.cleanPaid} ($modeText)"
                    else "💰 Paid in Full: ₹${billing.cleanPaid} ($modeText)"
                ).append('\n')
            }
        }

        sb.append('\n')
        sb.append(
            if (hindi) "कृपया पूर्ण PDF रिपोर्ट के साथ चिकित्सक से परामर्श लें।"
            else "Please consult your physician with the full PDF report."
        )
        if (profile.mobile.isNotBlank()) {
            sb.append('\n').append("📞 ").append(profile.mobile.trim())
        }
        return sb.toString().trim()
    }

    private fun collectEvaluatedEntries(input: CbcReportInput, hindi: Boolean): List<HighlightEntry> {
        val entries = mutableListOf<HighlightEntry>()
        LabTestCatalog.allTests.forEach { def ->
            if (def.id in WidalMatrixHelper.ANTIGEN_IDS) return@forEach
            val raw = input.valueOf(def.id).trim()
            if (raw.isEmpty()) return@forEach
            val ev = CbcCalculator.evaluateRow(def, raw, input.sex, input.age)
            val label = LabReportHindiTranslator.testLabel(def.id, def.label, hindi)
            var result = LabReportHindiTranslator.resultText(raw, hindi)
            if (def.id == "widal_result") {
                val titres = positiveWidalAntigens(input)
                if (titres.isNotEmpty()) {
                    result = "$result — ${titres.joinToString(", ")}"
                }
            }
            val suffix = when {
                ev.flag == ValueFlag.HIGH -> if (hindi) "↑ अधिक" else "↑ High"
                ev.flag == ValueFlag.LOW -> if (hindi) "↓ कम" else "↓ Low"
                ev.isQualitativeAbnormal -> if (hindi) "ध्यान दें" else "Abnormal"
                else -> ""
            }
            entries += HighlightEntry(
                id = def.id,
                label = label,
                result = result,
                unit = def.unit,
                isFlagged = ev.highlightRed,
                statusSuffix = suffix
            )
        }
        input.customTests.forEach { ct ->
            val result = LabReportHindiTranslator.resultText(ct.result.trim(), hindi)
            val suffix = when {
                ct.resolvedFlag == ValueFlag.HIGH -> if (hindi) "↑ अधिक" else "↑ High"
                ct.resolvedFlag == ValueFlag.LOW -> if (hindi) "↓ कम" else "↓ Low"
                ct.highlightRed -> if (hindi) "ध्यान दें" else "Abnormal"
                else -> ""
            }
            entries += HighlightEntry(
                id = ct.key,
                label = ct.name,
                result = result,
                unit = ct.unit,
                isFlagged = ct.highlightRed,
                statusSuffix = suffix
            )
        }
        return entries
    }

    private fun pickNormalHighlights(entries: List<HighlightEntry>): List<HighlightEntry> {
        val picked = mutableListOf<HighlightEntry>()
        priorityHighlightIds.forEach { pid ->
            if (picked.size < 4) {
                entries.firstOrNull { it.id == pid }?.let { picked += it }
            }
        }
        if (picked.size < 4) {
            entries.forEach { entry ->
                if (picked.size < 4 && picked.none { it.id == entry.id }) {
                    picked += entry
                }
            }
        }
        return picked
    }

    private fun positiveWidalAntigens(input: CbcReportInput): List<String> {
        return WidalMatrixHelper.ANTIGEN_LABELS.mapNotNull { (id, label) ->
            val raw = input.valueOf(id).trim()
            if (raw.isEmpty()) return@mapNotNull null
            val cells = WidalMatrixHelper.cellsFor(raw)
            val lastPosIdx = cells.indexOfLast { it }
            if (lastPosIdx >= 2) {
                val cleanAntigen = label.replace("\"", "").replace(Regex("\\s+"), " ").trim()
                "$cleanAntigen ${WidalMatrixHelper.DILUTIONS[lastPosIdx]}"
            } else null
        }
    }

    private fun buildWidalSummaryLine(input: CbcReportInput, hindi: Boolean): String? {
        val widalOverall = input.valueOf("widal_result").trim()
        val anyMatrix = WidalMatrixHelper.ANTIGEN_IDS.any { input.valueOf(it).isNotBlank() }
        if (widalOverall.isEmpty() && !anyMatrix) return null
        val resolvedOverall = widalOverall.ifEmpty { WidalMatrixHelper.autoOverallResult(input.values) }
        val resultLabel = LabReportHindiTranslator.resultText(resolvedOverall, hindi)
        val positiveAntigens = positiveWidalAntigens(input)
        return if (hindi) {
            if (positiveAntigens.isNotEmpty()) {
                "विडाल (Widal): *$resultLabel* (${positiveAntigens.joinToString(", ")})"
            } else {
                "विडाल (Widal): *$resultLabel*"
            }
        } else {
            if (positiveAntigens.isNotEmpty()) {
                "Widal Test: *$resultLabel* (${positiveAntigens.joinToString(", ")})"
            } else {
                "Widal Test: *$resultLabel*"
            }
        }
    }
}
