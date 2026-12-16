package com.example.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class ReferenceRangeOverride(
    val min: Double,
    val max: Double,
    val normalRangeText: String
)

data class RowEditOverride(
    val label: String? = null,
    val value: String? = null,
    val unit: String? = null,
    val normal: String? = null,
    val flag: String = "", // "", "H", "L", "A", "N"
    val hidden: Boolean = false
) {
    fun isMeaningful(): Boolean =
        hidden || label != null || value != null || unit != null || normal != null || flag.isNotEmpty()
}

data class CustomTestItem(
    val key: String,
    val name: String,
    val result: String,
    val unit: String = "",
    val normalRange: String = "",
    val manualFlag: String = "" // "", "H", "L", "A"
) {
    val resolvedFlag: ValueFlag
        get() = when (manualFlag.uppercase(Locale.ROOT)) {
            "H" -> ValueFlag.HIGH
            "L" -> ValueFlag.LOW
            "A" -> ValueFlag.NORMAL
            else -> inferNumericFlag(result, normalRange)
        }

    val highlightRed: Boolean
        get() = resolvedFlag != ValueFlag.NORMAL || manualFlag.equals("A", ignoreCase = true)

    val formattedResult: String
        get() {
            val trimmed = result.trim()
            if (trimmed.isEmpty()) return ""
            return when (resolvedFlag) {
                ValueFlag.HIGH -> "↑$trimmed"
                ValueFlag.LOW -> "↓$trimmed"
                ValueFlag.NORMAL -> trimmed
            }
        }

    companion object {
        private val rangeRegex = Regex("""(-?\d+(?:\.\d+)?)\s*(?:-|to)\s*(-?\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)

        fun inferNumericFlag(rawResult: String, rawRange: String): ValueFlag {
            val value = rawResult.trim().toDoubleOrNull() ?: return ValueFlag.NORMAL
            val match = rangeRegex.find(rawRange) ?: return ValueFlag.NORMAL
            val min = match.groupValues[1].toDoubleOrNull() ?: return ValueFlag.NORMAL
            val max = match.groupValues[2].toDoubleOrNull() ?: return ValueFlag.NORMAL
            return when {
                value > max -> ValueFlag.HIGH
                value < min -> ValueFlag.LOW
                else -> ValueFlag.NORMAL
            }
        }
    }
}

object LabReferenceRanges {

    fun parseAgeYears(rawAge: String): Double? {
        val s = rawAge.trim().lowercase(Locale.ROOT)
        if (s.isEmpty()) return null
        val match = Regex("""(\d+(?:\.\d+)?)""").find(s) ?: return null
        val num = match.groupValues[1].toDoubleOrNull() ?: return null
        return when {
            s.contains("month") || s.contains("mo") -> num / 12.0
            s.contains("day") -> num / 365.0
            else -> num
        }
    }

    fun patientCategoryLabel(sex: String, ageRaw: String): String {
        val age = parseAgeYears(ageRaw)
        if (age != null && age < 12.0) return "Child (<12Y)"
        return if (sex.trim().equals("Female", ignoreCase = true)) "Female" else "Male"
    }

    fun resolveDefinition(
        def: LabTestDefinition,
        sex: String,
        ageRaw: String
    ): LabTestDefinition {
        val age = parseAgeYears(ageRaw)
        val isChild = age != null && age < 12.0
        val isFemale = sex.trim().equals("Female", ignoreCase = true)

        val override = when (def.id) {
            "hb" -> when {
                isChild -> ReferenceRangeOverride(11.0, 14.0, "11.0 - 14.0 g/dl")
                isFemale -> ReferenceRangeOverride(12.0, 15.0, "12.0 - 15.0 g/dl")
                else -> null
            }
            "rbc" -> when {
                isChild -> ReferenceRangeOverride(3.8, 5.5, "3.8 - 5.5 mill/cumm")
                isFemale -> ReferenceRangeOverride(3.8, 5.2, "3.8 - 5.2 mill/cumm")
                else -> null
            }
            "hct" -> when {
                isChild -> ReferenceRangeOverride(32.0, 44.0, "32 - 44 %")
                isFemale -> ReferenceRangeOverride(34.0, 46.0, "34 - 46 %")
                else -> null
            }
            "wbc" -> if (isChild) ReferenceRangeOverride(5000.0, 14500.0, "5000 - 14500/cumm") else null
            "esr_1hr", "esr_2hr", "esr_avg" -> when {
                isChild -> ReferenceRangeOverride(0.0, 10.0, "0 - 10 mm/hr")
                isFemale -> ReferenceRangeOverride(0.0, 20.0, "0 - 20 mm/hr")
                else -> ReferenceRangeOverride(0.0, 15.0, "0 - 15 mm/hr")
            }
            "creatinine" -> when {
                isChild -> ReferenceRangeOverride(0.3, 0.7, "0.3 - 0.7 mg/dl")
                isFemale -> ReferenceRangeOverride(0.5, 1.1, "0.5 - 1.1 mg/dl")
                else -> ReferenceRangeOverride(0.7, 1.3, "0.7 - 1.3 mg/dl")
            }
            "uric_acid" -> when {
                isChild -> ReferenceRangeOverride(2.0, 5.5, "2.0 - 5.5 mg/dl")
                isFemale -> ReferenceRangeOverride(2.6, 6.0, "2.6 - 6.0 mg/dl")
                else -> ReferenceRangeOverride(3.5, 7.2, "3.5 - 7.2 mg/dl")
            }
            "sgpt", "sgpt_only" -> when {
                isChild -> ReferenceRangeOverride(0.0, 35.0, "0 - 35 U/L")
                isFemale -> ReferenceRangeOverride(0.0, 35.0, "0 - 35 U/L")
                else -> null
            }
            "sgot", "sgot_only" -> when {
                isChild -> ReferenceRangeOverride(0.0, 45.0, "0 - 45 U/L")
                isFemale -> ReferenceRangeOverride(0.0, 32.0, "0 - 32 U/L")
                else -> null
            }
            "ggt" -> when {
                isChild -> ReferenceRangeOverride(0.0, 30.0, "0 - 30 U/L")
                isFemale -> ReferenceRangeOverride(0.0, 38.0, "0 - 38 U/L")
                else -> null
            }
            "alp" -> if (isChild) ReferenceRangeOverride(100.0, 350.0, "100 - 350 U/L") else null
            "hdl" -> if (isFemale && !isChild) ReferenceRangeOverride(50.0, 65.0, "50 - 65 mg/dl") else null
            "ferritin" -> when {
                isChild -> ReferenceRangeOverride(7.0, 140.0, "7 - 140 ng/ml")
                isFemale -> ReferenceRangeOverride(11.0, 307.0, "11 - 307 ng/ml")
                else -> ReferenceRangeOverride(24.0, 336.0, "24 - 336 ng/ml")
            }
            "serum_iron" -> when {
                isChild -> ReferenceRangeOverride(50.0, 120.0, "50 - 120 ug/dl")
                isFemale -> ReferenceRangeOverride(50.0, 170.0, "50 - 170 ug/dl")
                else -> ReferenceRangeOverride(65.0, 175.0, "65 - 175 ug/dl")
            }
            "testosterone" -> when {
                isChild -> ReferenceRangeOverride(0.0, 30.0, "0 - 30 ng/dl")
                isFemale -> ReferenceRangeOverride(15.0, 70.0, "15 - 70 ng/dl")
                else -> null
            }
            "prolactin" -> if (!isFemale && !isChild) ReferenceRangeOverride(2.0, 18.0, "2.0 - 18.0 ng/ml") else null
            "estradiol" -> if (!isFemale && !isChild) ReferenceRangeOverride(10.0, 40.0, "10 - 40 pg/ml") else null
            "cpk_total", "ck_total" -> if (isFemale && !isChild) ReferenceRangeOverride(26.0, 192.0, "26 - 192 U/L") else null
            else -> null
        }

        return if (override != null) {
            def.copy(
                min = override.min,
                max = override.max,
                normalRangeText = override.normalRangeText
            )
        } else {
            def
        }
    }
}

object ReportExtrasCodec {
    const val KEY_PATIENT_PHONE = "_meta_phone"
    const val KEY_REMARKS_1 = "_meta_remarks"
    const val KEY_REMARKS_2 = "_meta_remarks2"
    const val KEY_STATUS = "_meta_status"
    const val KEY_BILL = "_meta_bill"
    const val KEY_BILL_ITEMS = "_meta_bill_items"
    const val KEY_BILL_META = "_meta_bill_meta"
    const val KEY_PACKAGE = "_meta_pkg"
    const val KEY_ROW_EDITS = "_meta_row_edits"
    const val CUSTOM_TEST_PREFIX = "__ct_"
    const val MAX_CUSTOM_TESTS = 15

    fun isMetaKey(key: String): Boolean {
        return key == KEY_PATIENT_PHONE ||
            key == KEY_REMARKS_1 ||
            key == KEY_REMARKS_2 ||
            key == KEY_STATUS ||
            key == KEY_BILL ||
            key == KEY_BILL_ITEMS ||
            key == KEY_BILL_META ||
            key == KEY_PACKAGE ||
            key == KEY_ROW_EDITS ||
            key.startsWith(CUSTOM_TEST_PREFIX)
    }

    fun getStatus(values: Map<String, String>): ReportStatus =
        ReportStatus.fromCode(values[KEY_STATUS])

    fun withStatus(values: Map<String, String>, status: ReportStatus): Map<String, String> {
        return values.toMutableMap().apply {
            put(KEY_STATUS, status.code)
        }
    }

    fun getBilling(values: Map<String, String>): ReportBillingInfo =
        ReportBillingInfo.decode(values[KEY_BILL])

    fun withBilling(values: Map<String, String>, billing: ReportBillingInfo): Map<String, String> {
        val next = values.toMutableMap()
        val encoded = billing.encode()
        if (encoded.isBlank()) next.remove(KEY_BILL) else next[KEY_BILL] = encoded
        return next
    }

    fun getBillItems(values: Map<String, String>): List<BillLineItem>? {
        val raw = values[KEY_BILL_ITEMS]?.trim().orEmpty()
        if (raw.isEmpty()) return null
        return runCatching {
            val arr = JSONArray(raw)
            val list = mutableListOf<BillLineItem>()
            for (i in 0 until arr.length().coerceAtMost(20)) {
                val obj = arr.optJSONObject(i) ?: continue
                val title = obj.optString("t", obj.optString("title", "")).trim().take(80)
                val amt = obj.optInt("a", obj.optInt("amount", 0)).coerceIn(0, 99999)
                if (title.isNotEmpty()) {
                    list += BillLineItem(title = title, amount = amt)
                }
            }
            list.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    fun withBillItems(values: Map<String, String>, items: List<BillLineItem>?): Map<String, String> {
        val next = values.toMutableMap()
        val cleaned = items.orEmpty()
            .mapNotNull { item ->
                val cleanTitle = item.title.trim().take(80)
                if (cleanTitle.isEmpty()) null else BillLineItem(cleanTitle, item.amount.coerceIn(0, 99999))
            }
            .take(20)
        if (cleaned.isEmpty()) {
            next.remove(KEY_BILL_ITEMS)
        } else {
            val arr = JSONArray()
            cleaned.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("t", item.title)
                        put("a", item.amount)
                    }
                )
            }
            next[KEY_BILL_ITEMS] = arr.toString()
        }
        return next
    }

    fun getBillMeta(values: Map<String, String>): BillMetaInfo {
        val raw = values[KEY_BILL_META]?.trim().orEmpty()
        if (raw.isEmpty()) return BillMetaInfo()
        return runCatching {
            val obj = JSONObject(raw)
            BillMetaInfo(
                receiptNo = obj.optString("receiptNo", "").trim().take(32),
                billDate = obj.optString("billDate", "").trim().take(24),
                note = obj.optString("note", "").trim().take(180)
            )
        }.getOrDefault(BillMetaInfo())
    }

    fun withBillMeta(values: Map<String, String>, meta: BillMetaInfo): Map<String, String> {
        val next = values.toMutableMap()
        val rNo = meta.receiptNo.trim().take(32)
        val bDate = meta.billDate.trim().take(24)
        val note = meta.note.trim().take(180)
        if (rNo.isEmpty() && bDate.isEmpty() && note.isEmpty()) {
            next.remove(KEY_BILL_META)
        } else {
            next[KEY_BILL_META] = JSONObject().apply {
                put("receiptNo", rNo)
                put("billDate", bDate)
                put("note", note)
            }.toString()
        }
        return next
    }

    fun getPackageId(values: Map<String, String>): String? =
        values[KEY_PACKAGE]?.trim()?.takeIf { it.isNotEmpty() }

    fun withPackageId(values: Map<String, String>, packageId: String?): Map<String, String> {
        val next = values.toMutableMap()
        val clean = packageId?.trim().orEmpty().take(40)
        if (clean.isEmpty()) next.remove(KEY_PACKAGE) else next[KEY_PACKAGE] = clean
        return next
    }

    fun getRowEdits(values: Map<String, String>): Map<String, RowEditOverride> {
        val raw = values[KEY_ROW_EDITS]?.trim().orEmpty()
        if (raw.isEmpty()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = LinkedHashMap<String, RowEditOverride>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val obj = root.optJSONObject(id) ?: continue
                val label = if (obj.has("label") && !obj.isNull("label")) obj.optString("label").take(64) else null
                val value = if (obj.has("value") && !obj.isNull("value")) obj.optString("value").take(36) else null
                val unit = if (obj.has("unit") && !obj.isNull("unit")) obj.optString("unit").take(28) else null
                val normal = if (obj.has("normal") && !obj.isNull("normal")) obj.optString("normal").take(44) else null
                val flag = obj.optString("flag", "").trim().uppercase(Locale.ROOT).take(1)
                val hidden = obj.optBoolean("hidden", false)
                val item = RowEditOverride(
                    label = label,
                    value = value,
                    unit = unit,
                    normal = normal,
                    flag = flag,
                    hidden = hidden
                )
                if (item.isMeaningful()) {
                    result[id] = item
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    fun withRowEdits(
        values: Map<String, String>,
        edits: Map<String, RowEditOverride>
    ): Map<String, String> {
        val next = values.toMutableMap()
        val cleaned = edits.filterValues { it.isMeaningful() }
        if (cleaned.isEmpty()) {
            next.remove(KEY_ROW_EDITS)
        } else {
            val root = JSONObject()
            cleaned.forEach { (id, item) ->
                val obj = JSONObject()
                if (item.label != null) obj.put("label", item.label.take(64))
                if (item.value != null) obj.put("value", item.value.take(36))
                if (item.unit != null) obj.put("unit", item.unit.take(28))
                if (item.normal != null) obj.put("normal", item.normal.take(44))
                if (item.flag.isNotEmpty()) obj.put("flag", item.flag.uppercase(Locale.ROOT).take(1))
                if (item.hidden) obj.put("hidden", true)
                root.put(id, obj)
            }
            next[KEY_ROW_EDITS] = root.toString()
        }
        return next
    }

    fun getPatientPhone(values: Map<String, String>): String =
        values[KEY_PATIENT_PHONE].orEmpty()

    fun withPatientPhone(values: Map<String, String>, phone: String): Map<String, String> {
        val next = values.toMutableMap()
        val clean = phone.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }.take(20)
        if (clean.isBlank()) next.remove(KEY_PATIENT_PHONE) else next[KEY_PATIENT_PHONE] = clean
        return next
    }

    fun getRemarks(values: Map<String, String>): String {
        val p1 = values[KEY_REMARKS_1].orEmpty()
        val p2 = values[KEY_REMARKS_2].orEmpty()
        return (p1 + p2).trim()
    }

    fun withRemarks(values: Map<String, String>, remarks: String): Map<String, String> {
        val next = values.toMutableMap()
        val clean = remarks.replace("\r", " ").replace("\n", " ").take(240)
        if (clean.isBlank()) {
            next.remove(KEY_REMARKS_1)
            next.remove(KEY_REMARKS_2)
        } else {
            next[KEY_REMARKS_1] = clean.take(120)
            if (clean.length > 120) {
                next[KEY_REMARKS_2] = clean.substring(120)
            } else {
                next.remove(KEY_REMARKS_2)
            }
        }
        return next
    }

    fun getCustomTests(values: Map<String, String>): List<CustomTestItem> {
        return values.entries
            .filter { it.key.startsWith(CUSTOM_TEST_PREFIX) && it.value.isNotBlank() }
            .sortedBy { it.key.removePrefix(CUSTOM_TEST_PREFIX).toIntOrNull() ?: 999 }
            .mapNotNull { (key, encoded) -> decodeCustomTest(key, encoded) }
    }

    fun addCustomTest(
        values: Map<String, String>,
        name: String,
        result: String,
        unit: String,
        normalRange: String,
        manualFlag: String = ""
    ): Map<String, String> {
        val cleanName = name.replace("|", "/").trim().take(44)
        val cleanResult = result.replace("|", "/").trim().take(24)
        if (cleanName.isEmpty() || cleanResult.isEmpty()) return values

        val existingKeys = values.keys.filter { it.startsWith(CUSTOM_TEST_PREFIX) }
        if (existingKeys.size >= MAX_CUSTOM_TESTS) return values
        val nextIndex = (existingKeys.mapNotNull {
            it.removePrefix(CUSTOM_TEST_PREFIX).toIntOrNull()
        }.maxOrNull() ?: 0) + 1

        val cleanUnit = unit.replace("|", "/").trim().take(18)
        val cleanRange = normalRange.replace("|", "/").trim().take(28)
        val cleanFlag = manualFlag.trim().uppercase(Locale.ROOT).take(1)
        val encoded = "$cleanName|$cleanResult|$cleanUnit|$cleanRange|$cleanFlag".take(120)

        return values.toMutableMap().apply {
            put("$CUSTOM_TEST_PREFIX$nextIndex", encoded)
        }
    }

    fun removeCustomTest(values: Map<String, String>, key: String): Map<String, String> {
        return values.toMutableMap().apply { remove(key) }
    }

    private fun decodeCustomTest(key: String, encoded: String): CustomTestItem? {
        val parts = encoded.split("|")
        val name = parts.getOrNull(0)?.trim().orEmpty()
        val result = parts.getOrNull(1)?.trim().orEmpty()
        if (name.isEmpty() || result.isEmpty()) return null
        return CustomTestItem(
            key = key,
            name = name,
            result = result,
            unit = parts.getOrNull(2)?.trim().orEmpty(),
            normalRange = parts.getOrNull(3)?.trim().orEmpty(),
            manualFlag = parts.getOrNull(4)?.trim().orEmpty()
        )
    }

    fun normalizeWhatsAppPhone(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
            else -> digits
        }
    }
}
