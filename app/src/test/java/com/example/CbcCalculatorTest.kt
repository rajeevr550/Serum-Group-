package com.example

import com.example.model.CbcCalculator
import com.example.model.CbcReportInput
import com.example.model.LabProfile
import com.example.model.LabTestCatalog
import com.example.model.TestPanelId
import com.example.model.ValueFlag
import com.example.model.WidalMatrixHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CbcCalculatorTest {

    @Test
    fun `evaluates high low and normal flags accurately`() {
        assertEquals(ValueFlag.NORMAL, CbcCalculator.evaluateFlag("13.85", 13.0, 14.6))
        assertEquals(ValueFlag.HIGH, CbcCalculator.evaluateFlag("06", 1.0, 5.0))
        assertEquals(ValueFlag.LOW, CbcCalculator.evaluateFlag("109", 110.0, 660.0))
    }

    @Test
    fun `formats values with arrow prefixes when abnormal`() {
        assertEquals("↑06", CbcCalculator.formatWithFlag("06", ValueFlag.HIGH))
        assertEquals("↓109", CbcCalculator.formatWithFlag("109", ValueFlag.LOW))
        assertEquals("56", CbcCalculator.formatWithFlag("56", ValueFlag.NORMAL))
    }

    @Test
    fun `calculates cbc lft kft and lipid derived parameters`() {
        val values = mapOf(
            "hb" to "13.85",
            "wbc" to "10900",
            "neut" to "56",
            "bili_total" to "1.4",
            "bili_direct" to "0.4",
            "urea" to "42.8",
            "chol_total" to "200",
            "triglycerides" to "150",
            "hdl" to "50"
        )
        val result = CbcCalculator.applyAutoCalculations(values, changedId = null)
        assertEquals("94.86", result["hb_pct"])
        assertEquals("6104", result["abs_neut"])
        assertEquals("1.00", result["bili_indirect"])
        assertEquals("20.0", result["bun"])
        assertEquals("30.0", result["vldl"])
        assertEquals("120.0", result["ldl"])
        assertEquals("4.00", result["chol_hdl_ratio"])
    }

    @Test
    fun `evaluates qualitative viral markers without false positives on non-reactive`() {
        val hbsag = LabTestCatalog.allTests.first { it.id == "hbsag" }
        assertFalse(CbcCalculator.evaluateRow(hbsag, "Non-Reactive").highlightRed)
        assertTrue(CbcCalculator.evaluateRow(hbsag, "Reactive").highlightRed)
    }

    @Test
    fun `detects active panels from entered values`() {
        val input = CbcReportInput(
            values = mapOf("fbs" to "128", "tsh" to "5.2")
        )
        assertEquals(listOf(TestPanelId.SUGAR, TestPanelId.THYROID), CbcCalculator.activePanels(input))
    }

    @Test
    fun `lab profile defaults to header footer and signature shown and supports hiding`() {
        val defaultProfile = LabProfile()
        assertTrue(defaultProfile.showHeader)
        assertTrue(defaultProfile.showFooter)
        assertTrue(defaultProfile.showSignature)

        val letterheadProfile = defaultProfile.copy(
            showHeader = false,
            showFooter = false,
            showSignature = false
        )
        assertFalse(letterheadProfile.showHeader)
        assertFalse(letterheadProfile.showFooter)
        assertFalse(letterheadProfile.showSignature)
    }

    @Test
    fun `widal matrix encodes dilutions and computes overall result accurately`() {
        assertEquals(
            listOf(true, true, true, true, true, false),
            WidalMatrixHelper.cellsFor("1:320")
        )
        assertEquals(
            listOf(false, false, false, false, false, false),
            WidalMatrixHelper.cellsFor("NEGATIVE")
        )
        assertEquals(
            "POSITIVE",
            WidalMatrixHelper.autoOverallResult(mapOf("widal_o" to "1:320", "widal_h" to "1:80"))
        )
        assertEquals(
            "NEGATIVE",
            WidalMatrixHelper.autoOverallResult(mapOf("widal_o" to "1:40", "widal_h" to "NEGATIVE"))
        )
    }
}
