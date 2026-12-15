package com.example.model

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val LABTRACK_PRO_HOME_URL = "https://rajeevr550.github.io/Labtrack-Pro/"
const val LABTRACK_ALLOWED_HOST = "rajeevr550.github.io"

data class LabTrackPatientEntry(
    val id: String,
    val patientName: String,
    val age: String = "",
    val sex: String = "Male",
    val referredBy: String = "",
    val patientCode: String = "",
    val phone: String = "",
    val receivedOn: String = "",
    val reportedOn: String = "",
    val testNames: List<String> = emptyList(),
    val matchedPanels: List<TestPanelId> = emptyList(),
    val totalAmount: Int = 0,
    val discount: Int = 0,
    val paidAmount: Int = 0,
    val paymentMode: String = "Cash",
    val remarks: String = "",
    val deliveredInLabTrack: Boolean = false,
    val capturedAtMs: Long = System.currentTimeMillis(),
    val completedInLab: Boolean = false
)

object LabTrackPatientParser {

    private const val MAX_PAYLOAD_CHARS = 150_000
    private const val MAX_ENTRIES = 60

    private val EXPLICIT_PATIENT_NAME_KEYS = listOf(
        "patientName", "patient_name", "pName", "ptName", "pt_name"
    )
    private val NAME_KEYS = EXPLICIT_PATIENT_NAME_KEYS + listOf("name", "fullName", "full_name", "patient")

    private val EXPLICIT_SAMPLE_CODE_KEYS = listOf(
        "sampleCode", "sample_code", "sampleId", "sample_id", "sampleNo", "sample_no",
        "sampleNumber", "sample_number", "labNo", "lab_no", "patientCode", "patient_code",
        "bookingId", "booking_id", "trackingId", "tracking_id"
    )
    private val PATIENT_CODE_KEYS = EXPLICIT_SAMPLE_CODE_KEYS + listOf(
        "regNo", "reg_no", "receiptNo", "receipt_no", "uhid", "caseId", "case_id", "code"
    )

    private val MEDIRX_ONLY_KEYS = listOf(
        "medicines", "medicineList", "drugs", "dosage", "frequency", "prescriptions",
        "rxId", "rxNo", "chiefComplaint", "complaints", "vitals", "advice", "followUpDate"
    )
    private val MASTER_ONLY_KEYS = listOf(
        "specialization", "qualification", "degree", "commission", "commissionRate",
        "mciNo", "regNumber", "password", "passwordHash", "normalRange", "refRange",
        "turnaroundTime", "tat", "isMaster", "labType", "centreType", "outsourceRate", "b2bPrice"
    )
    private val PRIORITY_COLLECTION_KEYS = listOf(
        "samples", "sampleList", "sample_list", "labSamples", "lab_samples",
        "sampleEntries", "sample_entries", "patients", "patientList", "patient_list",
        "bookings", "labEntries", "lab_entries", "entries", "records", "items", "data"
    )

    fun parsePayload(rawJson: String?): List<LabTrackPatientEntry> {
        if (rawJson.isNullOrBlank() || rawJson.length > MAX_PAYLOAD_CHARS) return emptyList()
        val trimmed = rawJson.trim()
        val rawObjects = mutableListOf<JSONObject>()

        runCatching {
            when {
                trimmed.startsWith("[") -> {
                    val arr = JSONArray(trimmed)
                    for (i in 0 until minOf(arr.length(), MAX_ENTRIES)) {
                        arr.optJSONObject(i)?.let { rawObjects.add(it) }
                    }
                }
                trimmed.startsWith("{") -> {
                    val obj = JSONObject(trimmed)
                    val listArr = PRIORITY_COLLECTION_KEYS.firstNotNullOfOrNull { key ->
                        obj.optJSONArray(key)
                    }
                    if (listArr != null) {
                        for (i in 0 until minOf(listArr.length(), MAX_ENTRIES)) {
                            listArr.optJSONObject(i)?.let { rawObjects.add(it) }
                        }
                    } else if (obj.optJSONObject("patient") != null) {
                        rawObjects.add(obj.getJSONObject("patient"))
                    } else if (obj.optJSONObject("sample") != null) {
                        rawObjects.add(obj.getJSONObject("sample"))
                    } else {
                        rawObjects.add(obj)
                    }
                }
            }
        }

        val byKey = LinkedHashMap<String, LabTrackPatientEntry>()
        rawObjects.forEach { obj ->
            if (!looksLikePatient(obj)) return@forEach
            val parsed = parseSingleObject(obj) ?: return@forEach
            val key = canonicalDedupeKey(parsed)
            val existing = byKey[key]
            if (existing == null || richnessScore(parsed) > richnessScore(existing)) {
                byKey[key] = if (existing != null) {
                    parsed.copy(completedInLab = existing.completedInLab || parsed.completedInLab)
                } else {
                    parsed
                }
            }
        }
        return byKey.values.toList()
    }

    private fun looksLikeSampleCodeValue(raw: String): Boolean {
        val s = raw.trim()
        if (s.length < 3 || s.length > 40) return false
        return Regex("^(smp|lab|pt|pat|mu|reg|bk)[-_\\s/]?\\d", RegexOption.IGNORE_CASE).containsMatchIn(s) ||
            Regex("\\d{4}[-_/]\\d{2,}").containsMatchIn(s)
    }

    private fun hasAnyValue(obj: JSONObject, keys: List<String>): Boolean {
        for (k in keys) {
            if (!obj.has(k) || obj.isNull(k)) continue
            when (val v = obj.opt(k)) {
                is JSONArray -> if (v.length() > 0) return true
                is JSONObject -> if (v.length() > 0) return true
                is Boolean -> return true
                is Number -> return true
                is String -> if (v.isNotBlank()) return true
            }
        }
        return false
    }

    private fun looksLikePatient(obj: JSONObject): Boolean {
        val explicitName = firstString(obj, EXPLICIT_PATIENT_NAME_KEYS).trim()
        val anyName = explicitName.ifBlank { firstString(obj, NAME_KEYS).trim() }
        if (anyName.length < 2 || anyName.length > 90 || anyName.all { it.isDigit() }) return false

        val explicitSampleCode = firstString(obj, EXPLICIT_SAMPLE_CODE_KEYS).trim()
        val genericCode = firstString(obj, listOf("code", "regNo", "receiptNo")).trim()
        val hasExplicitSampleCode = explicitSampleCode.isNotBlank() || looksLikeSampleCodeValue(genericCode)

        if (!hasExplicitSampleCode && hasAnyValue(obj, MEDIRX_ONLY_KEYS)) return false

        if (explicitName.isBlank() && !hasExplicitSampleCode) {
            if (hasAnyValue(obj, MASTER_ONLY_KEYS)) return false
            if (Regex("^dr\\.?\\s", RegexOption.IGNORE_CASE).containsMatchIn(anyName)) return false
            if (obj.has("role") || obj.has("email")) return false
        }

        val hasAge = hasAnyValue(obj, listOf("age", "patientAge", "patient_age", "pAge", "ageSex", "age_sex"))
        val hasSex = hasAnyValue(obj, listOf("sex", "gender", "patientSex", "patient_sex", "pSex"))
        val hasDoctor = hasAnyValue(
            obj,
            listOf(
                "referredBy", "referred_by", "refBy", "ref_by", "refDoctor", "ref_doctor",
                "doctor", "doctorName", "doctor_name", "drName", "consultant"
            )
        )
        val hasTests = hasAnyValue(
            obj,
            listOf(
                "tests", "selectedTests", "selected_tests", "testNames", "test_names",
                "panels", "investigations", "testList", "test_list", "test", "testName", "test_name"
            )
        )
        val hasSampleStatusOrBilling = hasAnyValue(
            obj,
            listOf(
                "totalAmount", "total_amount", "paidAmount", "paid_amount", "dueAmount", "balance",
                "paymentStatus", "payment_status", "payStatus", "labStatus", "lab_status",
                "deliveryStatus", "delivery_status", "dispatchStatus", "sampleStatus", "reportStatus",
                "delivered", "isDelivered", "reportDelivered", "inHouseLab", "collectionDate"
            )
        )
        val hasPhone = hasAnyValue(
            obj,
            listOf("phone", "mobile", "mobileNo", "mobile_no", "phoneNumber", "whatsapp", "contact")
        )

        val clinicalSignals = listOf(hasAge, hasSex, hasDoctor, hasTests, hasSampleStatusOrBilling).count { it }

        if (explicitName.isNotBlank()) {
            return hasExplicitSampleCode || clinicalSignals >= 1 || hasPhone
        }
        if (hasExplicitSampleCode) {
            return clinicalSignals >= 1 || hasPhone
        }
        return clinicalSignals >= 2
    }

    private fun isDeliveredInLabTrack(obj: JSONObject): Boolean {
        if (obj.optBoolean("delivered", false) ||
            obj.optBoolean("isDelivered", false) ||
            obj.optBoolean("reportDelivered", false)
        ) {
            return true
        }
        val statusKeys = listOf(
            "deliveryStatus", "delivery_status", "reportStatus", "report_status",
            "status", "sampleStatus", "sample_status", "dispatchStatus", "labStatus"
        )
        for (k in statusKeys) {
            val low = firstString(obj, listOf(k)).trim().lowercase(Locale.ROOT)
            if (low.isBlank()) continue
            if (low == "delivered" || (low.contains("delivered") && !low.contains("undelivered") && !low.contains("not delivered"))) {
                return true
            }
        }
        return false
    }

    private fun richnessScore(entry: LabTrackPatientEntry): Int {
        var score = 0
        if (entry.patientCode.isNotBlank()) score += 3
        if (entry.age.isNotBlank()) score += 2
        if (entry.referredBy.isNotBlank()) score += 2
        if (entry.phone.isNotBlank()) score += 2
        if (entry.testNames.isNotEmpty()) score += 3
        if (entry.totalAmount > 0) score += 1
        if (entry.receivedOn.isNotBlank()) score += 1
        return score
    }

    private fun canonicalDedupeKey(entry: LabTrackPatientEntry): String {
        val normCode = entry.patientCode.trim().lowercase(Locale.ROOT)
        if (normCode.isNotBlank()) return "code:$normCode"
        val normName = entry.patientName.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
        return "sig:$normName|${entry.phone}|${entry.age}|${entry.receivedOn}"
    }

    private fun parseSingleObject(obj: JSONObject): LabTrackPatientEntry? {
        val rawName = firstString(obj, NAME_KEYS).trim()
        if (rawName.length < 2) return null

        val cleanName = rawName.take(80)
        val rawAge = firstString(obj, "age", "patientAge", "patient_age", "pAge", "ageSex", "age_sex")
        val rawSex = firstString(obj, "sex", "gender", "patientSex", "patient_sex", "pSex")
        val (age, sex) = parseAgeAndSex(rawAge, rawSex)

        val referredBy = firstString(
            obj,
            "referredBy", "referred_by", "refBy", "ref_by", "doctor", "doctorName",
            "doctor_name", "refDoctor", "ref_doctor", "drName", "consultant"
        ).trim().take(80)

        val patientCode = firstString(obj, PATIENT_CODE_KEYS).trim().take(40)

        val rawPhone = firstString(
            obj,
            "phone", "mobile", "mobileNo", "mobile_no", "phoneNumber", "phone_number",
            "whatsapp", "contact", "contactNo", "contact_no"
        )
        val phoneDigits = rawPhone.filter { it.isDigit() }.let { d ->
            if (d.length > 10 && d.startsWith("91") && d.length == 12) d.takeLast(10) else d.take(15)
        }

        val rawDate = firstString(
            obj,
            "receivedOn", "received_on", "collectionDate", "collection_date", "sampleDate", "sample_date",
            "date", "visitDate", "visit_date", "entryDate", "entry_date", "regDate", "reg_date",
            "createdAt", "created_at", "timestamp"
        )
        val receivedOn = normalizeDisplayDate(rawDate)
        val rawReported = firstString(obj, "reportedOn", "reported_on", "reportDate", "report_date")
        val reportedOn = normalizeDisplayDate(rawReported).ifBlank { receivedOn }

        val testNames = extractTestNames(obj)
        val matchedPanels = mapTestNamesToPanels(testNames)

        val totalAmount = firstInt(
            obj,
            "totalAmount", "total_amount", "total", "amount", "billAmount", "bill_amount",
            "grossTotal", "gross_total", "fees", "fee", "charges", "price", "netAmount", "net_amount"
        )
        val discount = firstInt(obj, "discount", "discountAmount", "discount_amount", "disc")
            .coerceAtMost(totalAmount.coerceAtLeast(0))
        val paidRaw = firstInt(
            obj,
            "paidAmount", "paid_amount", "paid", "advance", "receivedAmount",
            "received_amount", "deposit", "collected"
        )
        val net = (totalAmount - discount).coerceAtLeast(0)
        val paidAmount = if (paidRaw > 0) paidRaw else {
            val statusStr = firstString(obj, "paymentStatus", "payment_status", "payStatus", "status").lowercase(Locale.ROOT)
            if (statusStr.contains("paid") && !statusStr.contains("unpaid")) net else 0
        }

        val rawMode = firstString(obj, "paymentMode", "payment_mode", "payMode", "pay_mode", "mode")
        val paymentMode = normalizePaymentMode(rawMode)

        val remarks = firstString(obj, "remarks", "remark", "notes", "note", "comment", "clinicalNote")
            .trim().take(240)

        val delivered = isDeliveredInLabTrack(obj)

        val rawId = firstString(obj, "id", "_id", "uid", "entryId", "recordId").trim().take(48)
        val fingerprint = (if (patientCode.isNotBlank()) "smp:${patientCode.lowercase(Locale.ROOT)}" else "")
            .ifBlank { rawId }
            .ifBlank {
                listOf(
                    cleanName.lowercase(Locale.ROOT).replace(Regex("\\s+"), " "),
                    phoneDigits,
                    age,
                    receivedOn
                ).joinToString("|")
            }

        return LabTrackPatientEntry(
            id = fingerprint,
            patientName = cleanName,
            age = age,
            sex = sex,
            referredBy = referredBy,
            patientCode = patientCode,
            phone = phoneDigits,
            receivedOn = receivedOn,
            reportedOn = reportedOn,
            testNames = testNames,
            matchedPanels = matchedPanels,
            totalAmount = totalAmount,
            discount = discount,
            paidAmount = paidAmount,
            paymentMode = paymentMode,
            remarks = remarks,
            deliveredInLabTrack = delivered,
            completedInLab = delivered
        )
    }

    private fun firstString(obj: JSONObject, keys: List<String>): String {
        for (k in keys) {
            if (!obj.has(k) || obj.isNull(k)) continue
            val value = obj.opt(k) ?: continue
            if (value is String && value.isNotBlank()) return value
            if (value is Number) return value.toString()
        }
        return ""
    }

    private fun firstString(obj: JSONObject, vararg keys: String): String = firstString(obj, keys.toList())

    private fun firstInt(obj: JSONObject, vararg keys: String): Int {
        for (k in keys) {
            if (!obj.has(k) || obj.isNull(k)) continue
            val raw = obj.opt(k) ?: continue
            val num = when (raw) {
                is Number -> raw.toInt()
                is String -> raw.replace(Regex("[^0-9.]"), "").toDoubleOrNull()?.toInt()
                else -> null
            }
            if (num != null && num in 0..999999) return num
        }
        return 0
    }

    private fun parseAgeAndSex(rawAge: String, rawSex: String): Pair<String, String> {
        var ageText = rawAge.trim()
        var sexText = rawSex.trim()

        if (sexText.isBlank() && ageText.isNotBlank()) {
            val lower = ageText.lowercase(Locale.ROOT)
            when {
                lower.contains("female") || Regex("(?:/|\\s)f\\b").containsMatchIn(lower) -> sexText = "Female"
                lower.contains("male") || Regex("(?:/|\\s)m\\b").containsMatchIn(lower) -> sexText = "Male"
            }
        }

        val ageMatch = Regex("(\\d{1,3})").find(ageText)
        val cleanAge = ageMatch?.groupValues?.getOrNull(1) ?: ""

        val lowerSex = sexText.lowercase(Locale.ROOT)
        val cleanSex = when {
            lowerSex.startsWith("f") || lowerSex.contains("female") -> "Female"
            lowerSex.startsWith("o") || lowerSex.contains("other") -> "Other"
            else -> "Male"
        }
        return cleanAge to cleanSex
    }

    private fun normalizePaymentMode(raw: String): String {
        val lower = raw.trim().lowercase(Locale.ROOT)
        return when {
            lower.contains("upi") || lower.contains("gpay") || lower.contains("phonepe") || lower.contains("paytm") -> "UPI"
            lower.contains("card") || lower.contains("debit") || lower.contains("credit") -> "Card"
            lower.contains("online") || lower.contains("net") || lower.contains("bank") -> "Online"
            else -> "Cash"
        }
    }

    private fun normalizeDisplayDate(raw: String): String {
        val clean = raw.trim()
        if (clean.isBlank()) return ""

        // DD/MM/YYYY or DD-MM-YYYY
        Regex("^(\\d{1,2})[/\\-.](\\d{1,2})[/\\-.](\\d{4})").find(clean)?.let { m ->
            val dd = m.groupValues[1].padStart(2, '0')
            val mm = m.groupValues[2].padStart(2, '0')
            val yyyy = m.groupValues[3]
            return "$dd/$mm/$yyyy"
        }
        // YYYY-MM-DD (ISO)
        Regex("^(\\d{4})[/\\-.](\\d{1,2})[/\\-.](\\d{1,2})").find(clean)?.let { m ->
            val yyyy = m.groupValues[1]
            val mm = m.groupValues[2].padStart(2, '0')
            val dd = m.groupValues[3].padStart(2, '0')
            return "$dd/$mm/$yyyy"
        }
        // Epoch millis or seconds
        clean.toLongOrNull()?.let { ts ->
            val millis = if (ts in 1_000_000_000L..9_999_999_999L) ts * 1000L else ts
            if (millis > 1_500_000_000_000L) {
                return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis))
            }
        }
        // Human-readable date like "14 Dec 2026, 03:06 pm"
        for (pattern in listOf("dd MMM yyyy, hh:mm a", "dd MMM yyyy", "MMM dd, yyyy")) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.ENGLISH).parse(clean)
            }.getOrNull()
            if (parsed != null) {
                return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(parsed)
            }
        }
        return ""
    }

    private fun extractTestNames(obj: JSONObject): List<String> {
        val keys = listOf(
            "tests", "selectedTests", "selected_tests", "testNames", "test_names",
            "panels", "investigations", "testList", "test_list", "test", "testName", "test_name", "package"
        )
        val out = LinkedHashSet<String>()
        for (k in keys) {
            if (!obj.has(k) || obj.isNull(k)) continue
            when (val raw = obj.opt(k)) {
                is JSONArray -> {
                    for (i in 0 until minOf(raw.length(), 30)) {
                        val item = raw.opt(i)
                        val label = when (item) {
                            is String -> item.trim()
                            is JSONObject -> firstString(item, "name", "title", "label", "testName", "test", "panel", "id").trim()
                            else -> ""
                        }
                        if (label.isNotBlank()) out.add(label.take(60))
                    }
                }
                is String -> {
                    raw.split(Regex("[,;•+|\\n]+")).forEach { part ->
                        val clean = part.trim()
                        if (clean.isNotBlank()) out.add(clean.take(60))
                    }
                }
            }
        }
        return out.take(30)
    }

    fun mapTestNamesToPanels(testNames: List<String>): List<TestPanelId> {
        if (testNames.isEmpty()) return emptyList()
        val matched = LinkedHashSet<TestPanelId>()
        testNames.forEach { raw ->
            val t = raw.lowercase(Locale.ROOT).trim()
            if (t.isBlank()) return@forEach
            when {
                t.contains("cbc") || t.contains("complete blood") || t.contains("hemogram") ||
                    t.contains("haemogram") || t == "hb" || t.contains("hemoglobin") || t.contains("platelet") ->
                    matched.add(TestPanelId.CBC)
                t.contains("lft") || t.contains("liver") || t.contains("bilirubin") ->
                    matched.add(TestPanelId.LFT)
                t.contains("sgpt") || t.contains("sgot") || t.contains("alt") || t.contains("ast") ->
                    matched.add(TestPanelId.SGPT_SGOT)
                t.contains("kft") || t.contains("rft") || t.contains("kidney") || t.contains("renal") ||
                    t.contains("creatinine") || t.contains("urea") || t.contains("uric") ->
                    matched.add(TestPanelId.KFT)
                t.contains("sugar") || t.contains("fbs") || t.contains("ppbs") || t.contains("rbs") ||
                    t.contains("glucose") || t.contains("hba1c") || t.contains("diabet") ->
                    matched.add(TestPanelId.SUGAR)
                t.contains("lipid") || t.contains("cholesterol") || t.contains("triglyceride") ->
                    matched.add(TestPanelId.LIPID)
                t.contains("thyroid") || t.contains("tft") || t.contains("tsh") || t.contains("t3") || t.contains("t4") ->
                    matched.add(TestPanelId.THYROID)
                t.contains("widal") || t.contains("typhoid") ->
                    matched.add(TestPanelId.WIDAL)
                t.contains("malaria") || t.contains("dengue") || t.contains("ns1") || t.contains("mp") ||
                    t.contains("typhidot") || t.contains("chikungunya") || t.contains("fever") ->
                    matched.add(TestPanelId.FEVER_SEROLOGY)
                t.contains("hiv") || t.contains("hbsag") || t.contains("hcv") || t.contains("vdrl") || t.contains("viral") ->
                    matched.add(TestPanelId.VIRAL_SEROLOGY)
                t.contains("electrolyte") || t.contains("sodium") || t.contains("potassium") || t.contains("calcium") ->
                    matched.add(TestPanelId.ELECTROLYTES)
                t.contains("vitamin") || t.contains("vit d") || t.contains("b12") || t.contains("iron") || t.contains("ferritin") ->
                    matched.add(TestPanelId.VIT_CARDIAC)
                t.contains("cardiac") || t.contains("troponin") || t.contains("cpk") ->
                    matched.add(TestPanelId.CARDIAC)
                t.contains("hormone") || t.contains("prolactin") || t.contains("testosterone") ||
                    t.contains("fsh") || t.contains("lh") || t.contains("amh") || t.contains("cortisol") ->
                    matched.add(TestPanelId.HORMONES)
                t.contains("ra factor") || t.contains("rheumat") || t.contains("crp") || t.contains("aso") || t.contains("arthritis") ->
                    matched.add(TestPanelId.ARTHRITIS)
                t.contains("culture") || t.contains("c/s") || t.contains("sensitivity") || t.contains("bacteriology") ->
                    matched.add(TestPanelId.CULTURE_SENSITIVITY)
                t.contains("biopsy") || t.contains("fnac") || t.contains("histopath") || t.contains("pap smear") || t.contains("cytology") ->
                    matched.add(TestPanelId.HISTOPATHOLOGY)
                t.contains("urine") ->
                    matched.add(TestPanelId.URINE)
                t.contains("upt") || t.contains("pregnancy") || t.contains("hcg") ->
                    matched.add(TestPanelId.PREGNANCY)
                t.contains("stool") ->
                    matched.add(TestPanelId.STOOL_SEMEN)
                t.contains("semen") ->
                    matched.add(TestPanelId.SEMEN)
                t.contains("blood group") || t.contains("abo") || t.contains("rh") || t.contains("bg") ->
                    matched.add(TestPanelId.HAEM_COAG)
                t.contains("esr") ->
                    matched.add(TestPanelId.ESR)
                t.contains("pt/inr") || t.contains("pt inr") || t.contains("aptt") || t.contains("bt/ct") || t.contains("coag") ->
                    matched.add(TestPanelId.COAGULATION)
                t.contains("sputum") || t.contains("afb") || t.contains("mantoux") || t.contains("tb") ->
                    matched.add(TestPanelId.SPUTUM_CULTURE)
                t.contains("psa") || t.contains("cea") || t.contains("ca-125") || t.contains("afp") || t.contains("tumor") ->
                    matched.add(TestPanelId.TUMOR_MARKERS)
            }
        }
        return matched.toList()
    }
}

/**
 * Non-invasive JS observer injected strictly on https://rajeevr550.github.io/Labtrack-Pro/
 * to detect genuine LabTrack Pro sample/patient entries from localStorage, IndexedDB, or form submits
 * (filtering out Masters, Doctors, Tests, Labs, and same-origin MediRx records) and forward sanitized JSON
 * to AndroidLabTrackBridge.
 */
const val LABTRACK_BRIDGE_INJECT_JS = """
(function() {
  if (window.__cbcLabTrackBridgeInstalled) return;
  window.__cbcLabTrackBridgeInstalled = true;

  var bridge = window.AndroidLabTrackBridge;
  if (!bridge) return;

  if (!window.__labTrackPrintPatched) {
    window.__labTrackPrintPatched = true;
    window.print = function() { try { bridge.printPage(); } catch (e) {} };
  }

  var EXPLICIT_NAME_KEYS = ['patientName','patient_name','pName','ptName','pt_name'];
  var NAME_KEYS = EXPLICIT_NAME_KEYS.concat(['name','fullName','full_name','patient']);
  var EXPLICIT_CODE_KEYS = ['sampleCode','sample_code','sampleId','sample_id','sampleNo','sample_no','sampleNumber','sample_number','labNo','lab_no','patientCode','patient_code','bookingId','booking_id','trackingId','tracking_id'];
  var SKIP_STORAGE_KEYS = /^(cbc_|medirx|medi_rx|medi-rx|rx_|rx-|prescription|pharmacy|clinic_|firebase:|loglevel|theme|darkMode|__|google|gapi|auth|token|session|sw_|workbox)/i;
  var NON_SAMPLE_STORAGE_KEY = /(^|[_\-.])(doctors?|refdoctors?|referringdoctors?|tests?|testlist|testmaster|testcatalog|panels?|labs?|outsourcelabs?|centres?|centers?|branches?|masters?|staff|agents?|collectors?|phlebotom\w*|users?|profiles?|settings?|config|preferences?|medicines?|drugs?|prescriptions?|rx|rxlist|templates?|packages?|rates?|prices?|audit|logs?|notifications?|medirx)([_\-.]|$)/i;
  var PRIORITY_STORAGE_KEY = /(labtrack|lab_track|lab-track|samples?|smp|bookings?)/i;
  var SKIP_CONTAINER_KEYS = /^(doctors?|refDoctors?|referringDoctors?|tests?|testList|testMaster|testCatalog|panels?|labs?|outsourceLabs?|centres?|centers?|branches?|masters?|staff|collectors?|phlebotomists?|agents?|users?|profiles?|settings?|config|preferences?|medicines?|drugs?|prescriptions?|rx|rxList|templates?|packages?|rates?|prices?|audit|logs?|notifications?|categories?|departments?|syncMeta|meta|labProfile|clinicProfile|doctorProfile)$/i;
  var PRIORITY_COLLECTION_KEYS = ['samples','sampleList','sample_list','labSamples','lab_samples','sampleEntries','sample_entries','patients','patientList','patient_list','bookings','labEntries','lab_entries'];
  var MEDIRX_ONLY_KEYS = ['medicines','medicineList','drugs','dosage','frequency','prescriptions','rxId','rxNo','chiefComplaint','complaints','vitals','advice','followUpDate'];
  var MASTER_ONLY_KEYS = ['specialization','qualification','degree','commission','commissionRate','mciNo','regNumber','password','passwordHash','normalRange','refRange','turnaroundTime','tat','isMaster','labType','centreType','outsourceRate','b2bPrice'];
  var knownFingerprints = new Set();

  function isIgnoredStorageKey(k) {
    if (!k) return true;
    if (SKIP_STORAGE_KEYS.test(k)) return true;
    if (NON_SAMPLE_STORAGE_KEY.test(k) && !/(labtrack|sample)/i.test(k)) return true;
    return false;
  }

  function pick(obj, keys) {
    for (var i = 0; i < keys.length; i++) {
      var v = obj[keys[i]];
      if (v !== undefined && v !== null && String(v).trim() !== '') return v;
    }
    return '';
  }

  function hasAnyValue(obj, keys) {
    for (var i = 0; i < keys.length; i++) {
      var v = obj[keys[i]];
      if (v === undefined || v === null) continue;
      if (Array.isArray(v)) { if (v.length > 0) return true; }
      else if (typeof v === 'boolean') { return true; }
      else if (typeof v === 'object') { if (Object.keys(v).length > 0) return true; }
      else if (String(v).trim() !== '') { return true; }
    }
    return false;
  }

  function looksLikeSampleCodeValue(val) {
    var s = String(val || '').trim();
    if (s.length < 3 || s.length > 40) return false;
    return /^(smp|lab|pt|pat|mu|reg|bk)[-_/\s]?\d/i.test(s) || /\d{4}[-_/]\d{2,}/.test(s);
  }

  function looksLikePatient(obj) {
    if (!obj || typeof obj !== 'object' || Array.isArray(obj)) return false;
    var explicitName = String(pick(obj, EXPLICIT_NAME_KEYS)).trim();
    var anyName = explicitName || String(pick(obj, NAME_KEYS)).trim();
    if (anyName.length < 2 || anyName.length > 90 || /^\d+$/.test(anyName)) return false;

    var explicitCode = String(pick(obj, EXPLICIT_CODE_KEYS)).trim();
    var genericCode = String(pick(obj, ['code','regNo','receiptNo'])).trim();
    var hasExplicitCode = Boolean(explicitCode) || looksLikeSampleCodeValue(genericCode);

    if (!hasExplicitCode && hasAnyValue(obj, MEDIRX_ONLY_KEYS)) return false;
    if (!explicitName && !hasExplicitCode) {
      if (hasAnyValue(obj, MASTER_ONLY_KEYS)) return false;
      if (/^dr\.?\s/i.test(anyName)) return false;
      if (obj.role !== undefined || obj.email !== undefined) return false;
    }

    var hasAge = hasAnyValue(obj, ['age','patientAge','patient_age','pAge','ageSex','age_sex']);
    var hasSex = hasAnyValue(obj, ['sex','gender','patientSex','patient_sex','pSex']);
    var hasDoctor = hasAnyValue(obj, ['referredBy','referred_by','refBy','ref_by','refDoctor','ref_doctor','doctor','doctorName','doctor_name','drName','consultant']);
    var hasTests = hasAnyValue(obj, ['tests','selectedTests','selected_tests','testNames','test_names','panels','investigations','testList','test_list','test','testName','test_name']);
    var hasBillingOrStatus = hasAnyValue(obj, ['totalAmount','total_amount','paidAmount','paid_amount','dueAmount','balance','paymentStatus','payment_status','payStatus','labStatus','lab_status','deliveryStatus','delivery_status','dispatchStatus','sampleStatus','reportStatus','delivered','isDelivered','reportDelivered','inHouseLab','collectionDate']);
    var hasPhone = hasAnyValue(obj, ['phone','mobile','mobileNo','mobile_no','phoneNumber','whatsapp','contact']);

    var signals = (hasAge ? 1 : 0) + (hasSex ? 1 : 0) + (hasDoctor ? 1 : 0) + (hasTests ? 1 : 0) + (hasBillingOrStatus ? 1 : 0);
    if (explicitName) return hasExplicitCode || signals >= 1 || hasPhone;
    if (hasExplicitCode) return signals >= 1 || hasPhone;
    return signals >= 2;
  }

  function fingerprintOf(obj) {
    var code = String(pick(obj, EXPLICIT_CODE_KEYS.concat(['code']))).trim().toLowerCase();
    if (code) return 'code:' + code;
    return [
      'sig',
      String(pick(obj, NAME_KEYS)).trim().toLowerCase().replace(/\s+/g, ' '),
      String(pick(obj, ['phone','mobile','mobileNo','contact'])).replace(/\D/g, ''),
      String(pick(obj, ['age','patientAge','pAge'])).trim(),
      String(pick(obj, ['date','visitDate','receivedOn','collectionDate','createdAt'])).trim()
    ].join('|');
  }

  function collectFromValue(val, out, depth) {
    if (!val || depth > 4 || out.length >= 60) return;
    if (Array.isArray(val)) {
      for (var i = val.length - 1; i >= 0 && out.length < 60; i--) {
        collectFromValue(val[i], out, depth + 1);
      }
      return;
    }
    if (typeof val === 'object') {
      if (looksLikePatient(val)) {
        out.push(val);
        return;
      }
      var matchedCols = [];
      for (var c = 0; c < PRIORITY_COLLECTION_KEYS.length; c++) {
        var ck = PRIORITY_COLLECTION_KEYS[c];
        if (Array.isArray(val[ck])) matchedCols.push(ck);
      }
      if (matchedCols.length > 0) {
        for (var m = 0; m < matchedCols.length && out.length < 60; m++) {
          collectFromValue(val[matchedCols[m]], out, depth + 1);
        }
        return;
      }
      var nestedKeys = Object.keys(val);
      for (var j = 0; j < nestedKeys.length && out.length < 60; j++) {
        var nk = nestedKeys[j];
        if (SKIP_CONTAINER_KEYS.test(nk)) continue;
        var child = val[nk];
        if (child && typeof child === 'object') {
          collectFromValue(child, out, depth + 1);
        }
      }
    }
  }

  function scanLocalStorage() {
    var priorityOut = [];
    var fallbackOut = [];
    try {
      for (var i = 0; i < window.localStorage.length; i++) {
        var k = window.localStorage.key(i);
        if (isIgnoredStorageKey(k)) continue;
        var raw = window.localStorage.getItem(k);
        if (!raw || (raw[0] !== '[' && raw[0] !== '{')) continue;
        try {
          var parsed = JSON.parse(raw);
          collectFromValue(parsed, PRIORITY_STORAGE_KEY.test(k) ? priorityOut : fallbackOut, 0);
        } catch (e) {}
      }
    } catch (e) {}
    return { priority: priorityOut, fallback: fallbackOut };
  }

  function scanIndexedDb(cb) {
    if (!window.indexedDB || typeof window.indexedDB.databases !== 'function') {
      cb({ priority: [], fallback: [] });
      return;
    }
    window.indexedDB.databases().then(function(dbs) {
      var targets = (dbs || []).filter(function(d) {
        return d && d.name && !/firebase|workbox|analytics|medirx|medi_rx|cbc_/i.test(d.name);
      }).slice(0, 4);
      if (targets.length === 0) { cb({ priority: [], fallback: [] }); return; }
      var priorityRes = [];
      var fallbackRes = [];
      var pending = targets.length;
      function doneOne() {
        pending--;
        if (pending <= 0) cb({ priority: priorityRes, fallback: fallbackRes });
      }
      targets.forEach(function(dbInfo) {
        var isPrioDb = PRIORITY_STORAGE_KEY.test(dbInfo.name);
        try {
          var req = window.indexedDB.open(dbInfo.name);
          req.onerror = doneOne;
          req.onsuccess = function() {
            var db = req.result;
            var storeNames = Array.from(db.objectStoreNames || []).filter(function(sn) {
              return !SKIP_CONTAINER_KEYS.test(sn);
            }).slice(0, 6);
            if (storeNames.length === 0) { db.close(); doneOne(); return; }
            var sp = storeNames.length;
            storeNames.forEach(function(sn) {
              try {
                var tx = db.transaction(sn, 'readonly');
                var getAll = tx.objectStore(sn).getAll();
                getAll.onsuccess = function() {
                  var targetArr = (isPrioDb || PRIORITY_STORAGE_KEY.test(sn)) ? priorityRes : fallbackRes;
                  collectFromValue(getAll.result || [], targetArr, 0);
                  sp--; if (sp <= 0) { db.close(); doneOne(); }
                };
                getAll.onerror = function() { sp--; if (sp <= 0) { db.close(); doneOne(); } };
              } catch (e) { sp--; if (sp <= 0) { db.close(); doneOne(); } }
            });
          };
        } catch (e) { doneOne(); }
      });
    }).catch(function() { cb({ priority: [], fallback: [] }); });
  }

  function labelForInput(el) {
    var parts = [
      el.name || '',
      el.id || '',
      el.placeholder || '',
      el.getAttribute('aria-label') || ''
    ];
    if (el.id) {
      var lbl = document.querySelector('label[for="' + CSS.escape(el.id) + '"]');
      if (lbl && lbl.textContent) parts.push(lbl.textContent);
    }
    var parentLabel = el.closest && el.closest('label');
    if (parentLabel && parentLabel.textContent) parts.push(parentLabel.textContent);
    var prev = el.previousElementSibling;
    if (prev && prev.textContent && prev.textContent.length < 40) parts.push(prev.textContent);
    return parts.join(' ').toLowerCase();
  }

  function captureFormFields(root) {
    var scope = root || document;
    var inputs = scope.querySelectorAll('input, select, textarea');
    var p = {};
    var checkedTests = [];
    for (var i = 0; i < inputs.length; i++) {
      var el = inputs[i];
      if (el.disabled) continue;
      var type = (el.type || '').toLowerCase();
      if (type === 'hidden' || type === 'password' || type === 'file' || type === 'submit' || type === 'button') continue;
      var meta = labelForInput(el);
      if (type === 'checkbox') {
        if (el.checked) {
          var tLbl = (el.closest('label') && el.closest('label').textContent || el.value || '').trim();
          if (tLbl && tLbl.length < 60) checkedTests.push(tLbl);
        }
        continue;
      }
      if (type === 'radio') {
        if (!el.checked) continue;
      }
      var val = String(el.value || '').trim();
      if (!val) continue;
      if (!p.patientName && /(patient.*name|^name\b|full.?name|pt.?name)/i.test(meta) && !/(doctor|dr|ref|lab|test|father)/i.test(meta)) {
        p.patientName = val;
      } else if (!p.age && /\bage\b/i.test(meta)) {
        p.age = val;
      } else if (!p.sex && /(sex|gender)/i.test(meta)) {
        p.sex = val;
      } else if (!p.phone && /(phone|mobile|whatsapp|contact|tel)/i.test(meta)) {
        p.phone = val;
      } else if (!p.referredBy && /(doctor|refer|ref.?by|dr\.?\s|consultant)/i.test(meta)) {
        p.referredBy = val;
      } else if (!p.patientCode && /(code|lab.?no|reg.?no|sample.?id|sample.?code|uhid|case.?id|receipt)/i.test(meta)) {
        p.patientCode = val;
      } else if (!p.date && /(date|received|visit)/i.test(meta)) {
        p.date = val;
      } else if (!p.totalAmount && /(total|amount|bill|fee|charge|price)/i.test(meta) && !/(paid|discount|due|balance)/i.test(meta)) {
        p.totalAmount = val;
      } else if (!p.discount && /(discount|disc)/i.test(meta)) {
        p.discount = val;
      } else if (!p.paidAmount && /(paid|advance|deposit|received.?amt)/i.test(meta)) {
        p.paidAmount = val;
      } else if (!p.paymentMode && /(mode|method|upi|cash)/i.test(meta)) {
        p.paymentMode = val;
      } else if (!p.tests && /(test|panel|investigation|profile)/i.test(meta)) {
        p.tests = val;
      } else if (!p.remarks && /(remark|note|comment)/i.test(meta)) {
        p.remarks = val;
      }
    }
    if (checkedTests.length > 0 && !p.tests) p.tests = checkedTests;
    return looksLikePatient(p) ? p : null;
  }

  function dedupeList(items) {
    var seen = new Set();
    var out = [];
    for (var i = 0; i < items.length; i++) {
      var fp = fingerprintOf(items[i]);
      if (seen.has(fp)) continue;
      seen.add(fp);
      out.push(items[i]);
    }
    return out;
  }

  function emitNewPatients(items) {
    var fresh = [];
    var unique = dedupeList(items);
    for (var i = 0; i < unique.length; i++) {
      var fp = fingerprintOf(unique[i]);
      if (!knownFingerprints.has(fp)) {
        knownFingerprints.add(fp);
        fresh.push(unique[i]);
      }
    }
    if (fresh.length > 0) {
      try { bridge.onPatientCaptured(JSON.stringify(fresh)); } catch (e) {}
    }
  }

  function scanAllAndSend(isManual) {
    var ls = scanLocalStorage();
    scanIndexedDb(function(idb) {
      var allPriority = ls.priority.concat(idb.priority);
      var allFallback = ls.fallback.concat(idb.fallback);
      var chosen = allPriority.length > 0 ? allPriority : allFallback;
      var formEntry = captureFormFields(document);
      if (formEntry) chosen.unshift(formEntry);
      var combined = dedupeList(chosen);
      knownFingerprints = new Set();
      combined.forEach(function(item) { knownFingerprints.add(fingerprintOf(item)); });
      try {
        if (isManual) {
          bridge.onPatientsScanned(JSON.stringify(combined));
        } else {
          bridge.onPatientsSeeded(JSON.stringify(combined));
        }
      } catch (e) {}
    });
  }

  window.__cbcLabTrackScanAll = function() { scanAllAndSend(true); };
  window.sendToCbcLabPdf = function(patientObj) {
    if (patientObj) {
      try { bridge.onPatientCaptured(JSON.stringify(Array.isArray(patientObj) ? patientObj : [patientObj])); } catch (e) {}
    }
  };

  try {
    var origSetItem = Storage.prototype.setItem;
    Storage.prototype.setItem = function(key, value) {
      origSetItem.apply(this, arguments);
      if (this === window.localStorage && !isIgnoredStorageKey(key) && typeof value === 'string' && (value[0] === '[' || value[0] === '{')) {
        try {
          var parsed = JSON.parse(value);
          var found = [];
          collectFromValue(parsed, found, 0);
          if (found.length > 0) emitNewPatients(found);
        } catch (e) {}
      }
    };
  } catch (e) {}

  document.addEventListener('submit', function(ev) {
    var captured = captureFormFields(ev.target) || captureFormFields(document);
    if (captured) emitNewPatients([captured]);
    setTimeout(function() { scanAllAndSend(false); }, 450);
  }, true);

  document.addEventListener('click', function(ev) {
    var btn = ev.target && ev.target.closest ? ev.target.closest('button, [role="button"], input[type="submit"]') : null;
    if (!btn) return;
    var txt = (btn.textContent || btn.value || '').trim().toLowerCase();
    if (/(save|add|submit|register|create|entry|book|confirm|done|deliver)/i.test(txt)) {
      var preCaptured = captureFormFields(btn.closest('form') || document);
      if (preCaptured) emitNewPatients([preCaptured]);
      setTimeout(function() { scanAllAndSend(false); }, 500);
    }
  }, true);

  setTimeout(function() { scanAllAndSend(false); }, 1200);
})();
"""
