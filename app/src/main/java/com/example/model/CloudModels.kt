package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class UserWorkspaceDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val activeLabId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LabWorkspaceDoc(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val labName: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SyncedLabReport(
    @DocumentId val id: String = "",
    val labId: String = "",
    val createdByUid: String = "",
    val memberUids: List<String> = emptyList(),
    val patientName: String = "",
    val patientNameLower: String = "",
    val age: String = "",
    val sex: String = "Male",
    val referredBy: String = "",
    val referredByNormalized: String = "",
    val patientCode: String = "",
    val receivedOn: String = "",
    val reportedOn: String = "",
    val reportDateIso: String = "",
    val panels: List<String> = emptyList(),
    val values: Map<String, String> = emptyMap(),
    val abnormalCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCbcReportInput(): CbcReportInput = CbcReportInput(
        patientName = patientName,
        age = age,
        sex = sex.ifBlank { "Male" },
        referredBy = referredBy,
        patientCode = patientCode,
        receivedOn = receivedOn.ifBlank { todayDateString() },
        reportedOn = reportedOn.ifBlank { todayDateString() },
        values = values
    )

    fun panelShortTitles(): List<String> {
        if (panels.isEmpty()) return listOf(TestPanelId.CBC.shortTitle)
        return panels.mapNotNull { raw ->
            TestPanelId.entries.firstOrNull { it.name == raw }?.shortTitle
        }.ifEmpty { listOf(TestPanelId.CBC.shortTitle) }
    }
}

enum class ReportsViewMode {
    DATE_WISE,
    DOCTOR_WISE
}

enum class DateFilterPreset(val label: String) {
    ALL("All Dates"),
    TODAY("Today"),
    YESTERDAY("Yesterday"),
    LAST_7_DAYS("Last 7 Days"),
    THIS_MONTH("This Month"),
    LAST_MONTH("Last Month"),
    SINGLE_DATE("Pick Date"),
    CUSTOM_RANGE("Date Range")
}

data class DoctorReportSummary(
    val doctorDisplayName: String,
    val normalizedKey: String,
    val reportCount: Int,
    val latestDateDisplay: String,
    val reports: List<SyncedLabReport>,
    val totalBilled: Int = 0,
    val totalCollected: Int = 0,
    val totalDue: Int = 0
)

object ReportQueryHelper {

    const val SELF_WALK_IN_LABEL = "Self / Walk-in"

    fun normalizeDoctorName(raw: String): String {
        val cleaned = raw.trim().replace(Regex("\\s+"), " ")
        return if (cleaned.isEmpty()) "" else cleaned.uppercase(Locale.ROOT)
    }

    fun displayDoctorName(raw: String): String {
        val cleaned = raw.trim().replace(Regex("\\s+"), " ")
        return cleaned.ifEmpty { SELF_WALK_IN_LABEL }
    }

    fun todayIsoDate(nowMillis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    }

    fun formatIsoToDisplay(isoDate: String): String {
        val parts = isoDate.split("-")
        if (parts.size != 3) return isoDate
        return "${parts[2]}/${parts[1]}/${parts[0]}"
    }

    fun parseDisplayDateToIso(
        displayDate: String,
        fallbackIso: String = todayIsoDate()
    ): String {
        val trimmed = displayDate.trim()
        if (Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(trimmed)) {
            return trimmed
        }
        val slashMatch = Regex("^([0-9]{1,2})[/\\-.]([0-9]{1,2})[/\\-.]([0-9]{4})$").find(trimmed)
        if (slashMatch != null) {
            val day = slashMatch.groupValues[1].toIntOrNull()
            val month = slashMatch.groupValues[2].toIntOrNull()
            val year = slashMatch.groupValues[3].toIntOrNull()
            if (day != null && month != null && year != null &&
                month in 1..12 && day in 1..31 && year in 1900..2100
            ) {
                return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
            }
        }
        return fallbackIso
    }

    fun resolveDateRange(
        preset: DateFilterPreset,
        singleDateIso: String,
        rangeStartIso: String,
        rangeEndIso: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<String?, String?> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val today = fmt.format(cal.time)
        return when (preset) {
            DateFilterPreset.ALL -> null to null
            DateFilterPreset.TODAY -> today to today
            DateFilterPreset.YESTERDAY -> {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                val yest = fmt.format(cal.time)
                yest to yest
            }
            DateFilterPreset.LAST_7_DAYS -> {
                cal.add(Calendar.DAY_OF_YEAR, -6)
                fmt.format(cal.time) to today
            }
            DateFilterPreset.THIS_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                fmt.format(cal.time) to today
            }
            DateFilterPreset.LAST_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.add(Calendar.MONTH, -1)
                val start = fmt.format(cal.time)
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                val end = fmt.format(cal.time)
                start to end
            }
            DateFilterPreset.SINGLE_DATE -> {
                val target = singleDateIso.ifBlank { today }
                target to target
            }
            DateFilterPreset.CUSTOM_RANGE -> {
                val start = rangeStartIso.ifBlank { today }
                val end = rangeEndIso.ifBlank { start }
                if (start <= end) start to end else end to start
            }
        }
    }

    fun describePeriod(
        preset: DateFilterPreset,
        startIso: String?,
        endIso: String?
    ): String {
        if (startIso == null && endIso == null) return "All Dates"
        if (startIso != null && endIso != null && startIso == endIso) {
            return formatIsoToDisplay(startIso)
        }
        val startDisplay = startIso?.let { formatIsoToDisplay(it) } ?: "Start"
        val endDisplay = endIso?.let { formatIsoToDisplay(it) } ?: "Today"
        return "$startDisplay to $endDisplay"
    }

    fun filterReports(
        reports: List<SyncedLabReport>,
        searchQuery: String,
        selectedDoctorKey: String?,
        startDateIso: String?,
        endDateIso: String?,
        statusFilter: ReportStatus? = null
    ): List<SyncedLabReport> {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        return reports.filter { report ->
            val dateIso = report.reportDateIso.ifBlank { parseDisplayDateToIso(report.reportedOn) }
            val matchesDate = (startDateIso == null || dateIso >= startDateIso) &&
                (endDateIso == null || dateIso <= endDateIso)

            val docKey = report.referredByNormalized.ifBlank { normalizeDoctorName(report.referredBy) }
            val matchesDoctor = selectedDoctorKey == null || docKey == selectedDoctorKey

            val matchesStatus = statusFilter == null || ReportExtrasCodec.getStatus(report.values) == statusFilter

            val matchesSearch = q.isEmpty() ||
                report.patientName.lowercase(Locale.ROOT).contains(q) ||
                report.patientCode.lowercase(Locale.ROOT).contains(q) ||
                report.referredBy.lowercase(Locale.ROOT).contains(q) ||
                report.reportedOn.lowercase(Locale.ROOT).contains(q) ||
                ReportExtrasCodec.getPatientPhone(report.values).lowercase(Locale.ROOT).contains(q)

            matchesDate && matchesDoctor && matchesStatus && matchesSearch
        }
    }

    fun groupByDoctor(reports: List<SyncedLabReport>): List<DoctorReportSummary> {
        return reports
            .groupBy { it.referredByNormalized.ifBlank { normalizeDoctorName(it.referredBy) } }
            .map { (key, list) ->
                val sorted = list.sortedWith(
                    compareByDescending<SyncedLabReport> { it.reportDateIso }
                        .thenByDescending { it.createdAt?.seconds ?: 0L }
                )
                val preferredName = sorted.firstNotNullOfOrNull { r ->
                    r.referredBy.trim().takeIf { it.isNotEmpty() }
                } ?: SELF_WALK_IN_LABEL
                val latestDate = sorted.firstOrNull()?.let {
                    it.reportedOn.ifBlank { formatIsoToDisplay(it.reportDateIso) }
                }.orEmpty()
                val billed = sorted.sumOf { ReportExtrasCodec.getBilling(it.values).netAmount }
                val collected = sorted.sumOf { ReportExtrasCodec.getBilling(it.values).cleanPaid }
                val due = sorted.sumOf { ReportExtrasCodec.getBilling(it.values).dueAmount }
                DoctorReportSummary(
                    doctorDisplayName = preferredName,
                    normalizedKey = key,
                    reportCount = sorted.size,
                    latestDateDisplay = latestDate,
                    reports = sorted,
                    totalBilled = billed,
                    totalCollected = collected,
                    totalDue = due
                )
            }
            .sortedWith(
                compareByDescending<DoctorReportSummary> { it.reportCount }
                    .thenBy { it.doctorDisplayName.lowercase(Locale.ROOT) }
            )
    }

    fun groupByDate(reports: List<SyncedLabReport>): List<Pair<String, List<SyncedLabReport>>> {
        return reports
            .groupBy { it.reportDateIso.ifBlank { parseDisplayDateToIso(it.reportedOn) } }
            .entries
            .sortedByDescending { it.key }
            .map { (iso, list) ->
                formatIsoToDisplay(iso) to list.sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
    }

    fun distinctDoctorSuggestions(reports: List<SyncedLabReport>): List<String> {
        val seen = LinkedHashMap<String, String>()
        reports.forEach { report ->
            val raw = report.referredBy.trim().replace(Regex("\\s+"), " ")
            if (raw.isNotEmpty()) {
                val key = raw.uppercase(Locale.ROOT)
                if (!seen.containsKey(key)) {
                    seen[key] = raw
                }
            }
        }
        return seen.values.take(12)
    }

    private val muCodeRegex = Regex("(?i)(?:^|[^A-Z0-9])MU0*([0-9]+)$")

    fun extractMuNumber(code: String): Int {
        val match = muCodeRegex.find(code.trim())
        return match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
    }

    fun nextMuPatientCode(
        existingReports: List<SyncedLabReport>,
        targetDateDisplay: String = todayDateString(),
        localHighWater: Int = 0
    ): String {
        val targetIso = parseDisplayDateToIso(targetDateDisplay)
        val daySegment = targetIso.split("-").getOrNull(2)
            ?: extractDaySegment(targetDateDisplay)
        val maxFromReports = existingReports
            .filter { report ->
                val reportIso = report.reportDateIso.ifBlank {
                    parseDisplayDateToIso(
                        report.receivedOn.ifBlank { report.reportedOn },
                        fallbackIso = ""
                    )
                }
                reportIso == targetIso
            }
            .maxOfOrNull { report -> extractMuNumber(report.patientCode) } ?: 0
        val nextNum = maxOf(maxFromReports, localHighWater) + 1
        return "140/$daySegment/MU${nextNum.toString().padStart(2, '0')}"
    }
}
