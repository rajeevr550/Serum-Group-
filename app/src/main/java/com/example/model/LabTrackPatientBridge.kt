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
    val capturedAtMs: Long = System.currentTimeMillis(),
    val completedInLab: Boolean = false
)

object LabTrackPatientParser {

    private const val MAX_PAYLOAD_CHARS = 150_000
    private const val MAX_ENTRIES = 60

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
                    val listArr = obj.optJSONArray("patients")
                        ?: obj.optJSONArray("entries")
                        ?: obj.optJSONArray("records")
                        ?: obj.optJSONArray("items")
                        ?: obj.optJSONArray("data")
                    if (listArr != null) {
                        for (i in 0 until minOf(listArr.length(), MAX_ENTRIES)) {
                            listArr.optJSONObject(i)?.let { rawObjects.add(it) }
                        }
                    } else if (obj.optJSONObject("patient") != null) {
                        rawObjects.add(obj.getJSONObject("patient"))
                    } else {
                        rawObjects.add(obj)
                    }
                }
            }
        }

        val dedup = LinkedHashMap<String, LabTrackPatientEntry>()
        rawObjects.forEach { obj ->
            val parsed = parseSingleObject(obj) ?: return@forEach
            dedup[parsed.id] = parsed
        }
        return dedup.values.toList()
    }

    private fun parseSingleObject(obj: JSONObject): LabTrackPatientEntry? {
        val rawName = firstString(
            obj,
            "patientName", "patient_name", "name", "fullName", "full_name", "pName", "patient"
        ).trim()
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

        val patientCode = firstString(
            obj,
            "patientCode", "patient_code", "labNo", "lab_no", "sampleId", "sample_id",
            "regNo", "reg_no", "receiptNo", "receipt_no", "uhid", "code", "caseId", "case_id"
        ).trim().take(40)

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
            "receivedOn", "received_on", "date", "visitDate", "visit_date",
            "entryDate", "entry_date", "regDate", "reg_date", "createdAt", "created_at", "timestamp"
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

        val rawId = firstString(obj, "id", "_id", "uid", "entryId", "recordId").trim().take(48)
        val fingerprint = rawId.ifBlank {
            listOf(
                cleanName.lowercase(Locale.ROOT).replace(Regex("\\s+"), " "),
                patientCode.lowercase(Locale.ROOT),
                phoneDigits,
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
            remarks = remarks
        )
    }

    private fun firstString(obj: JSONObject, vararg keys: String): String {
        for (k in keys) {
            if (!obj.has(k) || obj.isNull(k)) continue
            val value = obj.opt(k) ?: continue
            if (value is String && value.isNotBlank()) return value
            if (value is Number) return value.toString()
        }
        return ""
    }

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
 * to detect patient entries from localStorage, IndexedDB, form submits, or postMessage
 * and forward sanitized JSON to AndroidLabTrackBridge.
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

  var NAME_KEYS = ['patientName','patient_name','name','fullName','full_name','pName','patient'];
  var EXTRA_KEYS = ['age','patientAge','sex','gender','phone','mobile','mobileNo','doctor','referredBy','refBy','refDoctor','doctorName','tests','selectedTests','testNames','panels','investigations','total','totalAmount','amount','paid','paidAmount','fees','patientCode','labNo','sampleId','regNo','date','visitDate','receivedOn','createdAt'];
  var SKIP_STORAGE_KEYS = /^(cbc_|firebase:|loglevel|theme|darkMode|__)/i;
  var knownFingerprints = new Set();

  function pick(obj, keys) {
    for (var i = 0; i < keys.length; i++) {
      var v = obj[keys[i]];
      if (v !== undefined && v !== null && String(v).trim() !== '') return v;
    }
    return '';
  }

  function looksLikePatient(obj) {
    if (!obj || typeof obj !== 'object' || Array.isArray(obj)) return false;
    var n = String(pick(obj, NAME_KEYS)).trim();
    if (n.length < 2 || n.length > 90 || /^\d+$/.test(n)) return false;
    var hits = 0;
    for (var i = 0; i < EXTRA_KEYS.length; i++) {
      if (obj[EXTRA_KEYS[i]] !== undefined && obj[EXTRA_KEYS[i]] !== null && String(obj[EXTRA_KEYS[i]]).trim() !== '') {
        hits++;
      }
    }
    return hits >= 1;
  }

  function fingerprintOf(obj) {
    return [
      String(pick(obj, ['id','_id','uid','entryId','recordId'])).trim(),
      String(pick(obj, NAME_KEYS)).trim().toLowerCase(),
      String(pick(obj, ['patientCode','labNo','sampleId','regNo','code'])).trim().toLowerCase(),
      String(pick(obj, ['phone','mobile','mobileNo','contact'])).replace(/\D/g, ''),
      String(pick(obj, ['date','visitDate','receivedOn','createdAt'])).trim()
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
      var nestedKeys = Object.keys(val);
      for (var j = 0; j < nestedKeys.length && out.length < 60; j++) {
        var child = val[nestedKeys[j]];
        if (child && typeof child === 'object') {
          collectFromValue(child, out, depth + 1);
        }
      }
    }
  }

  function scanLocalStorage() {
    var out = [];
    try {
      for (var i = 0; i < window.localStorage.length; i++) {
        var k = window.localStorage.key(i);
        if (!k || SKIP_STORAGE_KEYS.test(k)) continue;
        var raw = window.localStorage.getItem(k);
        if (!raw || (raw[0] !== '[' && raw[0] !== '{')) continue;
        try {
          var parsed = JSON.parse(raw);
          collectFromValue(parsed, out, 0);
        } catch (e) {}
      }
    } catch (e) {}
    return out;
  }

  function scanIndexedDb(cb) {
    if (!window.indexedDB || typeof window.indexedDB.databases !== 'function') {
      cb([]);
      return;
    }
    window.indexedDB.databases().then(function(dbs) {
      var targets = (dbs || []).filter(function(d) {
        return d && d.name && !/firebase|workbox|analytics/i.test(d.name);
      }).slice(0, 4);
      if (targets.length === 0) { cb([]); return; }
      var results = [];
      var pending = targets.length;
      function doneOne() {
        pending--;
        if (pending <= 0) cb(results);
      }
      targets.forEach(function(dbInfo) {
        try {
          var req = window.indexedDB.open(dbInfo.name);
          req.onerror = doneOne;
          req.onsuccess = function() {
            var db = req.result;
            var storeNames = Array.from(db.objectStoreNames || []).slice(0, 6);
            if (storeNames.length === 0) { db.close(); doneOne(); return; }
            var sp = storeNames.length;
            storeNames.forEach(function(sn) {
              try {
                var tx = db.transaction(sn, 'readonly');
                var getAll = tx.objectStore(sn).getAll();
                getAll.onsuccess = function() {
                  collectFromValue(getAll.result || [], results, 0);
                  sp--; if (sp <= 0) { db.close(); doneOne(); }
                };
                getAll.onerror = function() { sp--; if (sp <= 0) { db.close(); doneOne(); } };
              } catch (e) { sp--; if (sp <= 0) { db.close(); doneOne(); } }
            });
          };
        } catch (e) { doneOne(); }
      });
    }).catch(function() { cb([]); });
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
      } else if (!p.patientCode && /(code|lab.?no|reg.?no|sample.?id|uhid|case.?id|receipt)/i.test(meta)) {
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

  // Initial silent seed of existing patients into CBC Lab PDF
  function scanAllAndSend(isManual) {
    var fromLs = scanLocalStorage();
    var formEntry = captureFormFields(document);
    if (formEntry) fromLs.unshift(formEntry);
    scanIndexedDb(function(fromIdb) {
      var combined = dedupeList(fromLs.concat(fromIdb));
      combined.forEach(function(item) { knownFingerprints.add(fingerprintOf(item)); });
      try {
        if (isManual) {
          bridge.onPatientsScanned(JSON.stringify(combined));
        } else if (combined.length > 0) {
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

  // Hook localStorage.setItem for instant live capture
  try {
    var origSetItem = Storage.prototype.setItem;
    Storage.prototype.setItem = function(key, value) {
      origSetItem.apply(this, arguments);
      if (this === window.localStorage && key && !SKIP_STORAGE_KEYS.test(key) && typeof value === 'string' && (value[0] === '[' || value[0] === '{')) {
        try {
          var parsed = JSON.parse(value);
          var found = [];
          collectFromValue(parsed, found, 0);
          if (found.length > 0) emitNewPatients(found);
        } catch (e) {}
      }
    };
  } catch (e) {}

  // Hook form submits and Save/Add button clicks
  document.addEventListener('submit', function(ev) {
    var captured = captureFormFields(ev.target) || captureFormFields(document);
    if (captured) emitNewPatients([captured]);
    setTimeout(function() {
      var afterLs = scanLocalStorage();
      if (afterLs.length > 0) emitNewPatients(afterLs);
    }, 450);
  }, true);

  document.addEventListener('click', function(ev) {
    var btn = ev.target && ev.target.closest ? ev.target.closest('button, [role="button"], input[type="submit"]') : null;
    if (!btn) return;
    var txt = (btn.textContent || btn.value || '').trim().toLowerCase();
    if (/(save|add|submit|register|create|entry|book|confirm|done)/i.test(txt)) {
      var preCaptured = captureFormFields(btn.closest('form') || document);
      if (preCaptured) emitNewPatients([preCaptured]);
      setTimeout(function() {
        var afterLs = scanLocalStorage();
        if (afterLs.length > 0) emitNewPatients(afterLs);
        scanIndexedDb(function(fromIdb) {
          if (fromIdb.length > 0) emitNewPatients(fromIdb);
        });
      }, 500);
    }
  }, true);

  setTimeout(function() { scanAllAndSend(false); }, 1200);
})();
"""
