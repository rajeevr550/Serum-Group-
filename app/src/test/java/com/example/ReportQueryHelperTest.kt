package com.example

import com.example.model.DateFilterPreset
import com.example.model.ReportQueryHelper
import com.example.model.SyncedLabReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReportQueryHelperTest {

    private val sampleReports = listOf(
        SyncedLabReport(
            id = "r1",
            patientName = "BISHEMBER KUMAR",
            patientNameLower = "bishember kumar",
            patientCode = "140/26/MU01",
            referredBy = "Dr. Manish Kumar",
            referredByNormalized = "DR. MANISH KUMAR",
            reportedOn = "08/12/2026",
            reportDateIso = "2026-12-08",
            panels = listOf("CBC")
        ),
        SyncedLabReport(
            id = "r2",
            patientName = "RAJIV KUMAR SINGH",
            patientNameLower = "rajiv kumar singh",
            patientCode = "140/12/MU03",
            referredBy = "Dr. R.S PANDIT",
            referredByNormalized = "DR. R.S PANDIT",
            reportedOn = "07/12/2026",
            reportDateIso = "2026-12-07",
            panels = listOf("FEVER_SEROLOGY", "WIDAL")
        ),
        SyncedLabReport(
            id = "r3",
            patientName = "ANITA DEVI",
            patientNameLower = "anita devi",
            patientCode = "140/12/MU04",
            referredBy = "  dr. manish   kumar ",
            referredByNormalized = "DR. MANISH KUMAR",
            reportedOn = "08/12/2026",
            reportDateIso = "2026-12-08",
            panels = listOf("THYROID")
        ),
        SyncedLabReport(
            id = "r4",
            patientName = "SUNIL YADAV",
            patientNameLower = "sunil yadav",
            patientCode = "140/12/MU05",
            referredBy = "",
            referredByNormalized = "",
            reportedOn = "01/12/2026",
            reportDateIso = "2026-12-01",
            panels = listOf("SUGAR")
        )
    )

    @Test
    fun parseDisplayDateToIso_handlesDdMmYyyyAndIso() {
        assertEquals("2026-12-08", ReportQueryHelper.parseDisplayDateToIso("08/12/2026"))
        assertEquals("2026-11-05", ReportQueryHelper.parseDisplayDateToIso("5-11-2026"))
        assertEquals("2026-12-08", ReportQueryHelper.parseDisplayDateToIso("2026-12-08"))
        assertEquals("2026-12-08", ReportQueryHelper.parseDisplayDateToIso("invalid", fallbackIso = "2026-12-08"))
    }

    @Test
    fun filterReports_searchesByPatientNameCodeAndDoctor() {
        val byName = ReportQueryHelper.filterReports(
            reports = sampleReports,
            searchQuery = "rajiv",
            selectedDoctorKey = null,
            startDateIso = null,
            endDateIso = null
        )
        assertEquals(listOf("r2"), byName.map { it.id })

        val byCode = ReportQueryHelper.filterReports(
            reports = sampleReports,
            searchQuery = "MU04",
            selectedDoctorKey = null,
            startDateIso = null,
            endDateIso = null
        )
        assertEquals(listOf("r3"), byCode.map { it.id })
    }

    @Test
    fun filterReports_filtersByDateRangeAndDoctor() {
        val dateFiltered = ReportQueryHelper.filterReports(
            reports = sampleReports,
            searchQuery = "",
            selectedDoctorKey = null,
            startDateIso = "2026-12-07",
            endDateIso = "2026-12-08"
        )
        assertEquals(3, dateFiltered.size)

        val doctorFiltered = ReportQueryHelper.filterReports(
            reports = sampleReports,
            searchQuery = "",
            selectedDoctorKey = "DR. MANISH KUMAR",
            startDateIso = "2026-12-08",
            endDateIso = "2026-12-08"
        )
        assertEquals(listOf("r1", "r3"), doctorFiltered.map { it.id })
    }

    @Test
    fun groupByDoctor_mergesCaseInsensitiveDoctorNamesAndWalkIns() {
        val groups = ReportQueryHelper.groupByDoctor(sampleReports)
        assertEquals(3, groups.size)
        assertEquals("DR. MANISH KUMAR", groups[0].normalizedKey)
        assertEquals(2, groups[0].reportCount)
        assertEquals(ReportQueryHelper.SELF_WALK_IN_LABEL, groups.first { it.normalizedKey == "" }.doctorDisplayName)
    }

    @Test
    fun resolveDateRange_returnsNullBoundsForAll() {
        val (start, end) = ReportQueryHelper.resolveDateRange(
            preset = DateFilterPreset.ALL,
            singleDateIso = "",
            rangeStartIso = "",
            rangeEndIso = ""
        )
        assertNull(start)
        assertNull(end)
    }

    @Test
    fun nextMuPatientCode_generatesDateScoped140Format() {
        // On 08/12/2026 sampleReports has MU01 (r1) and MU04 (r3) -> next is 140/08/MU05
        assertEquals(
            "140/08/MU05",
            ReportQueryHelper.nextMuPatientCode(sampleReports, targetDateDisplay = "08/12/2026")
        )
        // On 30/11/2026 no reports exist -> starts fresh at 140/30/MU01
        assertEquals(
            "140/30/MU01",
            ReportQueryHelper.nextMuPatientCode(sampleReports, targetDateDisplay = "30/11/2026")
        )
        // Respects local high-water mark when offline
        assertEquals(
            "140/30/MU03",
            ReportQueryHelper.nextMuPatientCode(
                sampleReports,
                targetDateDisplay = "30/11/2026",
                localHighWater = 2
            )
        )
    }
}
