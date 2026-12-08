package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class ValueFlag {
    NORMAL,
    HIGH,
    LOW
}

enum class TestPanelId(
    val shortTitle: String,
    val reportHeading: String
) {
    CBC("CBC", "**  REPORT  OF  COMPLETE  BLOOD  COUNT  (CBC)"),
    SUGAR("Sugar", "**  REPORT  OF  BLOOD  SUGAR  /  DIABETES  PROFILE"),
    LFT("LFT", "**  REPORT  OF  LIVER  FUNCTION  TEST  (LFT)"),
    KFT("KFT", "**  REPORT  OF  KIDNEY  FUNCTION  TEST  (KFT / RFT)"),
    LIPID("Lipid", "**  REPORT  OF  LIPID  PROFILE"),
    THYROID("Thyroid", "**  REPORT  OF  THYROID  FUNCTION  TEST  (TFT)"),
    FEVER_SEROLOGY("Serology", "**  REPORT  OF  SEROLOGICAL  EXAMINATION"),
    WIDAL("Widal", "**  REPORT  ON  THE  WIDAL  TEST"),
    URINE("Urine R/E", "**  REPORT  OF  URINE  ROUTINE  &  MICROSCOPY"),
    HAEM_COAG("Coag & Blood Grp", "**  REPORT  OF  HAEMATOLOGY  &  COAGULATION")
}

enum class LabInputKind {
    NUMERIC,
    QUALITATIVE
}

data class LabTestDefinition(
    val id: String,
    val panelId: TestPanelId,
    val groupHeading: String? = null,
    val label: String,
    val unit: String = "",
    val normalRangeText: String = "",
    val min: Double? = null,
    val max: Double? = null,
    val inputKind: LabInputKind = LabInputKind.NUMERIC,
    val quickOptions: List<String> = emptyList(),
    val abnormalKeywords: List<String> = emptyList(),
    val autoHint: String? = null
)

data class LabProfile(
    val labName: String = "SERUM GROUP",
    val authLine: String = "Auth : Bijay Janch Ghar",
    val centreSubtitle: String = "Blood Collection Centre",
    val address: String = "Masumganj, Munger (Bihar)",
    val mobile: String = "Mob.- 6201551500",
    val wishLine: String = "We wish a good health : : BIJAY JANCH GHAR, Sultanganj (Bhagalpur)",
    val collectionNote: String = "Sample Collected Inside the Lab",
    val technicianLabel: String = "Lab Technician",
    val centerDoctorName: String = "Dr. Mirgendra Kumar",
    val centerDoctorQualification: String = "M.B.B.S. (Ranchi)",
    val rightDoctorName: String = "Dr. Mrigendra Kumar",
    val rightDoctorQualification: String = "MBBS (Ranchi)",
    val rightDoctorReg: String = "Reg.No - 21265",
    val rightRoleLabel: String = "Technician",
    val footerBadge: String = "SERUM",
    val footerTagline: String = "Home Collection Facility available here",
    val disclaimer: String = "Note: Findings may vary from Lab to Lab due to type of kits used and change in procedure Insulated laboratory finding never convince the final diagnosis of the disease. Please co-relate. This is not meant for Medical Legal Purpose.",
    val showHeader: Boolean = true,
    val showFooter: Boolean = true,
    val showSignature: Boolean = true
)

data class CbcReportInput(
    val patientName: String = "",
    val age: String = "",
    val sex: String = "Male",
    val referredBy: String = "",
    val patientCode: String = "",
    val receivedOn: String = todayDateString(),
    val reportedOn: String = todayDateString(),
    val values: Map<String, String> = emptyMap()
) {
    fun valueOf(id: String): String = values[id].orEmpty()
}

data class EvaluatedTestRow(
    val definition: LabTestDefinition,
    val rawValue: String,
    val flag: ValueFlag,
    val isQualitativeAbnormal: Boolean
) {
    val formattedResult: String
        get() {
            val trimmed = rawValue.trim()
            if (trimmed.isEmpty()) return ""
            return when (flag) {
                ValueFlag.HIGH -> "↑$trimmed"
                ValueFlag.LOW -> "↓$trimmed"
                ValueFlag.NORMAL -> trimmed
            }
        }

    val highlightRed: Boolean
        get() = flag != ValueFlag.NORMAL || isQualitativeAbnormal
}

object LabTestCatalog {

    val allTests: List<LabTestDefinition> = listOf(
        // 1. COMPLETE BLOOD COUNT (CBC) - Exact photo rows
        LabTestDefinition(
            id = "hb",
            panelId = TestPanelId.CBC,
            label = "Hemoglobin",
            unit = "g/dl",
            normalRangeText = "13.0 - 14.6 g/dl",
            min = 13.0,
            max = 14.6
        ),
        LabTestDefinition(
            id = "hb_pct",
            panelId = TestPanelId.CBC,
            label = "Hb. %",
            unit = "%",
            normalRangeText = "",
            autoHint = "Auto from Hb"
        ),
        LabTestDefinition(
            id = "plt",
            panelId = TestPanelId.CBC,
            groupHeading = "TOTAL COUNT",
            label = "Platelets",
            unit = "Lac/cumm",
            normalRangeText = "1.5 - 4.5 Lac/cumm",
            min = 1.5,
            max = 4.5
        ),
        LabTestDefinition(
            id = "rbc",
            panelId = TestPanelId.CBC,
            groupHeading = "TOTAL COUNT",
            label = "Erythrocytes (RBC)",
            unit = "milli./cumm",
            normalRangeText = "4.0 - 5.8 mill/cumm",
            min = 4.0,
            max = 5.8
        ),
        LabTestDefinition(
            id = "wbc",
            panelId = TestPanelId.CBC,
            groupHeading = "TOTAL COUNT",
            label = "Leucocytes(WBC)",
            unit = "/cumm",
            normalRangeText = "4000 - 11000/cumm",
            min = 4000.0,
            max = 11000.0
        ),
        LabTestDefinition(
            id = "neut",
            panelId = TestPanelId.CBC,
            groupHeading = "DIFFERENTIAL COUNT  OF  W.B.C",
            label = "Neutrophil",
            unit = "%",
            normalRangeText = "40 - 70 %",
            min = 40.0,
            max = 70.0
        ),
        LabTestDefinition(
            id = "lymph",
            panelId = TestPanelId.CBC,
            groupHeading = "DIFFERENTIAL COUNT  OF  W.B.C",
            label = "Lymphocyte",
            unit = "%",
            normalRangeText = "20 - 40 %",
            min = 20.0,
            max = 40.0
        ),
        LabTestDefinition(
            id = "eos",
            panelId = TestPanelId.CBC,
            groupHeading = "DIFFERENTIAL COUNT  OF  W.B.C",
            label = "Eosinophil",
            unit = "%",
            normalRangeText = "01 - 05 %",
            min = 1.0,
            max = 5.0
        ),
        LabTestDefinition(
            id = "mono",
            panelId = TestPanelId.CBC,
            groupHeading = "DIFFERENTIAL COUNT  OF  W.B.C",
            label = "Monocyte",
            unit = "%",
            normalRangeText = "01 - 25 %",
            min = 1.0,
            max = 25.0
        ),
        LabTestDefinition(
            id = "baso",
            panelId = TestPanelId.CBC,
            groupHeading = "DIFFERENTIAL COUNT  OF  W.B.C",
            label = "Basophils",
            unit = "%",
            normalRangeText = "00 - 01 %",
            min = 0.0,
            max = 1.0
        ),
        LabTestDefinition(
            id = "hct",
            panelId = TestPanelId.CBC,
            groupHeading = "OTHER  PARAMETERS",
            label = "HCT(PCV)",
            unit = "%",
            normalRangeText = "35 - 55 %",
            min = 35.0,
            max = 55.0
        ),
        LabTestDefinition(
            id = "mcv",
            panelId = TestPanelId.CBC,
            groupHeading = "OTHER  PARAMETERS",
            label = "MCV",
            unit = "fl",
            normalRangeText = "76 - 100 fl",
            min = 76.0,
            max = 100.0
        ),
        LabTestDefinition(
            id = "mch",
            panelId = TestPanelId.CBC,
            groupHeading = "OTHER  PARAMETERS",
            label = "MCH",
            unit = "pg",
            normalRangeText = "27 - 32 pg",
            min = 27.0,
            max = 32.0
        ),
        LabTestDefinition(
            id = "mchc",
            panelId = TestPanelId.CBC,
            groupHeading = "OTHER  PARAMETERS",
            label = "MCHC",
            unit = "g/dl",
            normalRangeText = "30 - 35 g/dl",
            min = 30.0,
            max = 35.0
        ),
        LabTestDefinition(
            id = "abs_neut",
            panelId = TestPanelId.CBC,
            groupHeading = "ABSOLUTE  COUNT",
            label = "Neutrophil",
            unit = "",
            normalRangeText = "4400 - 7700",
            min = 4400.0,
            max = 7700.0,
            autoHint = "Auto from WBC × %"
        ),
        LabTestDefinition(
            id = "abs_lymph",
            panelId = TestPanelId.CBC,
            groupHeading = "ABSOLUTE  COUNT",
            label = "Lymphocyte",
            unit = "",
            normalRangeText = "2200 - 4950",
            min = 2200.0,
            max = 4950.0,
            autoHint = "Auto from WBC × %"
        ),
        LabTestDefinition(
            id = "abs_mono",
            panelId = TestPanelId.CBC,
            groupHeading = "ABSOLUTE  COUNT",
            label = "Monocyte",
            unit = "",
            normalRangeText = "220 - 550",
            min = 220.0,
            max = 550.0,
            autoHint = "Auto from WBC × %"
        ),
        LabTestDefinition(
            id = "abs_eos",
            panelId = TestPanelId.CBC,
            groupHeading = "ABSOLUTE  COUNT",
            label = "Eosinophil",
            unit = "",
            normalRangeText = "110 - 660",
            min = 110.0,
            max = 660.0,
            autoHint = "Auto from WBC × %"
        ),
        LabTestDefinition(
            id = "abs_baso",
            panelId = TestPanelId.CBC,
            groupHeading = "ABSOLUTE  COUNT",
            label = "Basophils",
            unit = "",
            normalRangeText = "0 - 300",
            min = 0.0,
            max = 300.0,
            autoHint = "Auto from WBC × %"
        ),

        // 2. BLOOD SUGAR / DIABETES PROFILE
        LabTestDefinition(
            id = "fbs",
            panelId = TestPanelId.SUGAR,
            label = "Fasting Blood Sugar (FBS)",
            unit = "mg/dl",
            normalRangeText = "70 - 110 mg/dl",
            min = 70.0,
            max = 110.0
        ),
        LabTestDefinition(
            id = "ppbs",
            panelId = TestPanelId.SUGAR,
            label = "Post Prandial Sugar (PPBS)",
            unit = "mg/dl",
            normalRangeText = "70 - 140 mg/dl",
            min = 70.0,
            max = 140.0
        ),
        LabTestDefinition(
            id = "rbs",
            panelId = TestPanelId.SUGAR,
            label = "Random Blood Sugar (RBS)",
            unit = "mg/dl",
            normalRangeText = "70 - 140 mg/dl",
            min = 70.0,
            max = 140.0
        ),
        LabTestDefinition(
            id = "hba1c",
            panelId = TestPanelId.SUGAR,
            label = "HbA1c (Glycated Hb)",
            unit = "%",
            normalRangeText = "4.0 - 5.6 %",
            min = 4.0,
            max = 5.6
        ),

        // 3. LIVER FUNCTION TEST (LFT)
        LabTestDefinition(
            id = "bili_total",
            panelId = TestPanelId.LFT,
            groupHeading = "BILIRUBIN",
            label = "Total Bilirubin",
            unit = "mg/dl",
            normalRangeText = "0.2 - 1.2 mg/dl",
            min = 0.2,
            max = 1.2
        ),
        LabTestDefinition(
            id = "bili_direct",
            panelId = TestPanelId.LFT,
            groupHeading = "BILIRUBIN",
            label = "Direct Bilirubin",
            unit = "mg/dl",
            normalRangeText = "0.0 - 0.3 mg/dl",
            min = 0.0,
            max = 0.3
        ),
        LabTestDefinition(
            id = "bili_indirect",
            panelId = TestPanelId.LFT,
            groupHeading = "BILIRUBIN",
            label = "Indirect Bilirubin",
            unit = "mg/dl",
            normalRangeText = "0.2 - 0.9 mg/dl",
            min = 0.2,
            max = 0.9,
            autoHint = "Auto: Total - Direct"
        ),
        LabTestDefinition(
            id = "sgot",
            panelId = TestPanelId.LFT,
            groupHeading = "LIVER ENZYMES",
            label = "SGOT (AST)",
            unit = "U/L",
            normalRangeText = "0 - 40 U/L",
            min = 0.0,
            max = 40.0
        ),
        LabTestDefinition(
            id = "sgpt",
            panelId = TestPanelId.LFT,
            groupHeading = "LIVER ENZYMES",
            label = "SGPT (ALT)",
            unit = "U/L",
            normalRangeText = "0 - 45 U/L",
            min = 0.0,
            max = 45.0
        ),
        LabTestDefinition(
            id = "alp",
            panelId = TestPanelId.LFT,
            groupHeading = "LIVER ENZYMES",
            label = "Alkaline Phosphatase (ALP)",
            unit = "U/L",
            normalRangeText = "44 - 147 U/L",
            min = 44.0,
            max = 147.0
        ),
        LabTestDefinition(
            id = "total_protein",
            panelId = TestPanelId.LFT,
            groupHeading = "SERUM PROTEINS",
            label = "Total Protein",
            unit = "g/dl",
            normalRangeText = "6.0 - 8.3 g/dl",
            min = 6.0,
            max = 8.3
        ),
        LabTestDefinition(
            id = "albumin",
            panelId = TestPanelId.LFT,
            groupHeading = "SERUM PROTEINS",
            label = "Albumin",
            unit = "g/dl",
            normalRangeText = "3.5 - 5.2 g/dl",
            min = 3.5,
            max = 5.2
        ),
        LabTestDefinition(
            id = "globulin",
            panelId = TestPanelId.LFT,
            groupHeading = "SERUM PROTEINS",
            label = "Globulin",
            unit = "g/dl",
            normalRangeText = "2.0 - 3.5 g/dl",
            min = 2.0,
            max = 3.5,
            autoHint = "Auto: Protein - Albumin"
        ),
        LabTestDefinition(
            id = "ag_ratio",
            panelId = TestPanelId.LFT,
            groupHeading = "SERUM PROTEINS",
            label = "A / G Ratio",
            unit = "",
            normalRangeText = "1.0 - 2.2",
            min = 1.0,
            max = 2.2,
            autoHint = "Auto: Albumin / Globulin"
        ),

        // 4. KIDNEY FUNCTION TEST (KFT / RFT)
        LabTestDefinition(
            id = "urea",
            panelId = TestPanelId.KFT,
            groupHeading = "RENAL PROFILE",
            label = "Blood Urea",
            unit = "mg/dl",
            normalRangeText = "15 - 45 mg/dl",
            min = 15.0,
            max = 45.0
        ),
        LabTestDefinition(
            id = "bun",
            panelId = TestPanelId.KFT,
            groupHeading = "RENAL PROFILE",
            label = "Blood Urea Nitrogen (BUN)",
            unit = "mg/dl",
            normalRangeText = "7 - 20 mg/dl",
            min = 7.0,
            max = 20.0,
            autoHint = "Auto: Urea / 2.14"
        ),
        LabTestDefinition(
            id = "creatinine",
            panelId = TestPanelId.KFT,
            groupHeading = "RENAL PROFILE",
            label = "Serum Creatinine",
            unit = "mg/dl",
            normalRangeText = "0.6 - 1.3 mg/dl",
            min = 0.6,
            max = 1.3
        ),
        LabTestDefinition(
            id = "uric_acid",
            panelId = TestPanelId.KFT,
            groupHeading = "RENAL PROFILE",
            label = "Serum Uric Acid",
            unit = "mg/dl",
            normalRangeText = "3.5 - 7.2 mg/dl",
            min = 3.5,
            max = 7.2
        ),
        LabTestDefinition(
            id = "sodium",
            panelId = TestPanelId.KFT,
            groupHeading = "SERUM ELECTROLYTES",
            label = "Serum Sodium (Na+)",
            unit = "mEq/L",
            normalRangeText = "135 - 145 mEq/L",
            min = 135.0,
            max = 145.0
        ),
        LabTestDefinition(
            id = "potassium",
            panelId = TestPanelId.KFT,
            groupHeading = "SERUM ELECTROLYTES",
            label = "Serum Potassium (K+)",
            unit = "mEq/L",
            normalRangeText = "3.5 - 5.1 mEq/L",
            min = 3.5,
            max = 5.1
        ),
        LabTestDefinition(
            id = "chloride",
            panelId = TestPanelId.KFT,
            groupHeading = "SERUM ELECTROLYTES",
            label = "Serum Chloride (Cl-)",
            unit = "mEq/L",
            normalRangeText = "98 - 107 mEq/L",
            min = 98.0,
            max = 107.0
        ),
        LabTestDefinition(
            id = "calcium",
            panelId = TestPanelId.KFT,
            groupHeading = "SERUM ELECTROLYTES",
            label = "Serum Calcium",
            unit = "mg/dl",
            normalRangeText = "8.5 - 10.5 mg/dl",
            min = 8.5,
            max = 10.5
        ),

        // 5. LIPID PROFILE
        LabTestDefinition(
            id = "chol_total",
            panelId = TestPanelId.LIPID,
            label = "Total Cholesterol",
            unit = "mg/dl",
            normalRangeText = "0 - 200 mg/dl",
            min = 0.0,
            max = 200.0
        ),
        LabTestDefinition(
            id = "triglycerides",
            panelId = TestPanelId.LIPID,
            label = "Triglycerides",
            unit = "mg/dl",
            normalRangeText = "0 - 150 mg/dl",
            min = 0.0,
            max = 150.0
        ),
        LabTestDefinition(
            id = "hdl",
            panelId = TestPanelId.LIPID,
            label = "HDL Cholesterol",
            unit = "mg/dl",
            normalRangeText = "40 - 60 mg/dl",
            min = 40.0,
            max = 60.0
        ),
        LabTestDefinition(
            id = "vldl",
            panelId = TestPanelId.LIPID,
            label = "VLDL Cholesterol",
            unit = "mg/dl",
            normalRangeText = "5 - 30 mg/dl",
            min = 5.0,
            max = 30.0,
            autoHint = "Auto: TG / 5"
        ),
        LabTestDefinition(
            id = "ldl",
            panelId = TestPanelId.LIPID,
            label = "LDL Cholesterol",
            unit = "mg/dl",
            normalRangeText = "0 - 100 mg/dl",
            min = 0.0,
            max = 100.0,
            autoHint = "Auto: Total - HDL - VLDL"
        ),
        LabTestDefinition(
            id = "chol_hdl_ratio",
            panelId = TestPanelId.LIPID,
            label = "Total Chol / HDL Ratio",
            unit = "",
            normalRangeText = "0 - 4.5",
            min = 0.0,
            max = 4.5,
            autoHint = "Auto: Total / HDL"
        ),

        // 6. THYROID PROFILE (TFT)
        LabTestDefinition(
            id = "t3",
            panelId = TestPanelId.THYROID,
            label = "T3 (Triiodothyronine)",
            unit = "ng/dl",
            normalRangeText = "80 - 200 ng/dl",
            min = 80.0,
            max = 200.0
        ),
        LabTestDefinition(
            id = "t4",
            panelId = TestPanelId.THYROID,
            label = "T4 (Thyroxine)",
            unit = "ug/dl",
            normalRangeText = "4.5 - 12.0 ug/dl",
            min = 4.5,
            max = 12.0
        ),
        LabTestDefinition(
            id = "tsh",
            panelId = TestPanelId.THYROID,
            label = "TSH",
            unit = "uIU/ml",
            normalRangeText = "0.4 - 4.5 uIU/ml",
            min = 0.4,
            max = 4.5
        ),

        // 7. FEVER & SEROLOGY PANEL
        LabTestDefinition(
            id = "malaria_mp",
            panelId = TestPanelId.FEVER_SEROLOGY,
            label = "Malaria Antigen Test (Rapid)",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE", "Positive (Pv)", "Positive (Pf)"),
            abnormalKeywords = listOf("positive", "detected")
        ),
        LabTestDefinition(
            id = "dengue_ns1",
            panelId = TestPanelId.FEVER_SEROLOGY,
            label = "Dengue NS1 Antigen",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE"),
            abnormalKeywords = listOf("positive", "reactive")
        ),
        LabTestDefinition(
            id = "dengue_igm_igg",
            panelId = TestPanelId.FEVER_SEROLOGY,
            label = "Dengue IgG / IgM",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "IgM Positive", "IgG Positive"),
            abnormalKeywords = listOf("positive", "reactive")
        ),
        LabTestDefinition(
            id = "typhidot",
            panelId = TestPanelId.FEVER_SEROLOGY,
            label = "Typhidot (IgM / IgG)",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "IgM Positive", "IgG Positive"),
            abnormalKeywords = listOf("positive")
        ),

        // 7B. WIDAL TEST MATRIX PANEL
        LabTestDefinition(
            id = "widal_result",
            panelId = TestPanelId.WIDAL,
            label = "WIDAL TEST",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("POSITIVE", "NEGATIVE"),
            abnormalKeywords = listOf("positive")
        ),
        LabTestDefinition(
            id = "widal_o",
            panelId = TestPanelId.WIDAL,
            label = "S. Typhi  \" O \"",
            normalRangeText = "< 1:80",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "1:20", "1:40", "1:80", "1:160", "1:320", "1:640"),
            abnormalKeywords = listOf("1:80", "1:160", "1:320", "1:640", "positive")
        ),
        LabTestDefinition(
            id = "widal_h",
            panelId = TestPanelId.WIDAL,
            label = "S. Typhi  \" H \"",
            normalRangeText = "< 1:80",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "1:20", "1:40", "1:80", "1:160", "1:320", "1:640"),
            abnormalKeywords = listOf("1:80", "1:160", "1:320", "1:640", "positive")
        ),
        LabTestDefinition(
            id = "widal_ah",
            panelId = TestPanelId.WIDAL,
            label = "S. Para Typhi  \" A H \"",
            normalRangeText = "< 1:80",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "1:20", "1:40", "1:80", "1:160", "1:320", "1:640"),
            abnormalKeywords = listOf("1:80", "1:160", "1:320", "1:640", "positive")
        ),
        LabTestDefinition(
            id = "widal_bh",
            panelId = TestPanelId.WIDAL,
            label = "S. Para Typhi  \" B H \"",
            normalRangeText = "< 1:80",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "1:20", "1:40", "1:80", "1:160", "1:320", "1:640"),
            abnormalKeywords = listOf("1:80", "1:160", "1:320", "1:640", "positive")
        ),
        LabTestDefinition(
            id = "crp",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "INFLAMMATION & SEROLOGY",
            label = "CRP (C-Reactive Protein)",
            unit = "mg/L",
            normalRangeText = "0.0 - 6.0 mg/L",
            min = 0.0,
            max = 6.0
        ),
        LabTestDefinition(
            id = "ra_factor",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "INFLAMMATION & SEROLOGY",
            label = "RA Factor",
            normalRangeText = "Negative (< 20)",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive"),
            abnormalKeywords = listOf("positive", "reactive")
        ),
        LabTestDefinition(
            id = "aso_titre",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "INFLAMMATION & SEROLOGY",
            label = "ASO Titre",
            unit = "IU/ml",
            normalRangeText = "0 - 200 IU/ml",
            min = 0.0,
            max = 200.0
        ),
        LabTestDefinition(
            id = "hbsag",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "VIRAL MARKERS",
            label = "HBsAg",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),
        LabTestDefinition(
            id = "hcv",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "VIRAL MARKERS",
            label = "Anti-HCV",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),
        LabTestDefinition(
            id = "hiv",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "VIRAL MARKERS",
            label = "HIV I & II",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),
        LabTestDefinition(
            id = "vdrl",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "VIRAL MARKERS",
            label = "VDRL",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),

        // 8. URINE ROUTINE & MICROSCOPY (URINE R/E)
        LabTestDefinition(
            id = "urine_colour",
            panelId = TestPanelId.URINE,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Colour",
            normalRangeText = "Pale Yellow",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Pale Yellow", "Yellow", "Dark Yellow", "Reddish"),
            abnormalKeywords = listOf("reddish", "cloudy")
        ),
        LabTestDefinition(
            id = "urine_appearance",
            panelId = TestPanelId.URINE,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Appearance",
            normalRangeText = "Clear",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Clear", "Slightly Turbid", "Turbid"),
            abnormalKeywords = listOf("turbid")
        ),
        LabTestDefinition(
            id = "urine_sp_gravity",
            panelId = TestPanelId.URINE,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Specific Gravity",
            normalRangeText = "1.005 - 1.030",
            min = 1.005,
            max = 1.030
        ),
        LabTestDefinition(
            id = "urine_ph",
            panelId = TestPanelId.URINE,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Urine pH",
            normalRangeText = "5.0 - 7.5",
            min = 5.0,
            max = 7.5
        ),
        LabTestDefinition(
            id = "urine_sugar",
            panelId = TestPanelId.URINE,
            groupHeading = "CHEMICAL EXAMINATION",
            label = "Urine Sugar",
            normalRangeText = "Nil",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Nil", "Trace", "+", "++", "+++"),
            abnormalKeywords = listOf("trace", "+")
        ),
        LabTestDefinition(
            id = "urine_albumin",
            panelId = TestPanelId.URINE,
            groupHeading = "CHEMICAL EXAMINATION",
            label = "Urine Albumin (Protein)",
            normalRangeText = "Nil",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Nil", "Trace", "+", "++", "+++"),
            abnormalKeywords = listOf("trace", "+")
        ),
        LabTestDefinition(
            id = "urine_ketone",
            panelId = TestPanelId.URINE,
            groupHeading = "CHEMICAL EXAMINATION",
            label = "Ketone Bodies",
            normalRangeText = "Nil",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Nil", "Present"),
            abnormalKeywords = listOf("present", "positive")
        ),
        LabTestDefinition(
            id = "urine_pus_cells",
            panelId = TestPanelId.URINE,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "Pus Cells",
            unit = "/hpf",
            normalRangeText = "0 - 5 /hpf",
            min = 0.0,
            max = 5.0
        ),
        LabTestDefinition(
            id = "urine_rbc",
            panelId = TestPanelId.URINE,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "RBCs",
            unit = "/hpf",
            normalRangeText = "0 - 2 /hpf",
            min = 0.0,
            max = 2.0
        ),
        LabTestDefinition(
            id = "urine_epi_cells",
            panelId = TestPanelId.URINE,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "Epithelial Cells",
            unit = "/hpf",
            normalRangeText = "0 - 5 /hpf",
            min = 0.0,
            max = 5.0
        ),
        LabTestDefinition(
            id = "urine_crystals",
            panelId = TestPanelId.URINE,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "Crystals / Casts",
            normalRangeText = "Nil",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Nil", "Ca-Oxalate Seen", "Amorphous Urates"),
            abnormalKeywords = listOf("seen", "present")
        ),

        // 9. HAEMATOLOGY & COAGULATION (ESR, Blood Group, BT, CT, PT/INR)
        LabTestDefinition(
            id = "esr",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "HAEMATOLOGY EXTRA",
            label = "ESR (Westergren)",
            unit = "mm/1st hr",
            normalRangeText = "0 - 20 mm/1st hr",
            min = 0.0,
            max = 20.0
        ),
        LabTestDefinition(
            id = "blood_group",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "HAEMATOLOGY EXTRA",
            label = "Blood Group (ABO)",
            normalRangeText = "-",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("O", "A", "B", "AB")
        ),
        LabTestDefinition(
            id = "rh_factor",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "HAEMATOLOGY EXTRA",
            label = "Rh Factor",
            normalRangeText = "-",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Positive", "Negative")
        ),
        LabTestDefinition(
            id = "bleeding_time",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "COAGULATION PROFILE",
            label = "Bleeding Time (BT)",
            unit = "min",
            normalRangeText = "1 - 5 min",
            min = 1.0,
            max = 5.0
        ),
        LabTestDefinition(
            id = "clotting_time",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "COAGULATION PROFILE",
            label = "Clotting Time (CT)",
            unit = "min",
            normalRangeText = "4 - 10 min",
            min = 4.0,
            max = 10.0
        ),
        LabTestDefinition(
            id = "pt_sec",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "COAGULATION PROFILE",
            label = "Prothrombin Time (PT)",
            unit = "sec",
            normalRangeText = "11 - 15 sec",
            min = 11.0,
            max = 15.0
        ),
        LabTestDefinition(
            id = "inr",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "COAGULATION PROFILE",
            label = "INR",
            unit = "",
            normalRangeText = "0.8 - 1.2",
            min = 0.8,
            max = 1.2
        )
    )

    fun testsForPanel(panelId: TestPanelId): List<LabTestDefinition> =
        allTests.filter { it.panelId == panelId }
}

object CbcCalculator {
    fun evaluateFlag(rawValue: String, min: Double, max: Double): ValueFlag {
        val numeric = rawValue.trim().toDoubleOrNull() ?: return ValueFlag.NORMAL
        return when {
            numeric > max -> ValueFlag.HIGH
            numeric < min -> ValueFlag.LOW
            else -> ValueFlag.NORMAL
        }
    }

    fun evaluateRow(def: LabTestDefinition, rawValue: String): EvaluatedTestRow {
        val trimmed = rawValue.trim()
        val flag = if (def.inputKind == LabInputKind.NUMERIC && def.min != null && def.max != null) {
            evaluateFlag(trimmed, def.min, def.max)
        } else {
            ValueFlag.NORMAL
        }
        val qualAbnormal = def.inputKind == LabInputKind.QUALITATIVE &&
            trimmed.isNotEmpty() &&
            def.abnormalKeywords.any { kw ->
                val lower = trimmed.lowercase(Locale.ROOT)
                when (kw) {
                    "positive" -> lower.contains("positive")
                    "reactive" -> lower.contains("reactive") && !lower.contains("non-reactive") && !lower.contains("non reactive")
                    else -> lower.contains(kw)
                }
            }
        return EvaluatedTestRow(
            definition = def,
            rawValue = trimmed,
            flag = flag,
            isQualitativeAbnormal = qualAbnormal
        )
    }

    fun formatWithFlag(rawValue: String, flag: ValueFlag): String {
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty()) return ""
        return when (flag) {
            ValueFlag.HIGH -> "↑$trimmed"
            ValueFlag.LOW -> "↓$trimmed"
            ValueFlag.NORMAL -> trimmed
        }
    }

    fun calculateHbPercent(hemoglobinRaw: String): String {
        val hb = hemoglobinRaw.trim().toDoubleOrNull() ?: return ""
        if (hb <= 0.0) return ""
        val pct = (hb / 14.6) * 100.0
        return String.format(Locale.US, "%.2f", pct)
    }

    fun calculateAbsoluteCount(wbcRaw: String, pctRaw: String): String {
        val wbc = wbcRaw.trim().toDoubleOrNull() ?: return ""
        val pct = pctRaw.trim().toDoubleOrNull() ?: return ""
        if (wbc < 0.0 || pct < 0.0) return ""
        val count = ((wbc * pct) / 100.0).roundToInt()
        return count.toString()
    }

    fun calculateMcv(hctRaw: String, rbcRaw: String): String {
        val hct = hctRaw.trim().toDoubleOrNull() ?: return ""
        val rbc = rbcRaw.trim().toDoubleOrNull() ?: return ""
        if (rbc <= 0.0) return ""
        return String.format(Locale.US, "%.1f", (hct * 10.0) / rbc)
    }

    fun calculateMch(hbRaw: String, rbcRaw: String): String {
        val hb = hbRaw.trim().toDoubleOrNull() ?: return ""
        val rbc = rbcRaw.trim().toDoubleOrNull() ?: return ""
        if (rbc <= 0.0) return ""
        return String.format(Locale.US, "%.1f", (hb * 10.0) / rbc)
    }

    fun calculateMchc(hbRaw: String, hctRaw: String): String {
        val hb = hbRaw.trim().toDoubleOrNull() ?: return ""
        val hct = hctRaw.trim().toDoubleOrNull() ?: return ""
        if (hct <= 0.0) return ""
        return String.format(Locale.US, "%.1f", (hb * 100.0) / hct)
    }

    fun applyAutoCalculations(
        values: Map<String, String>,
        changedId: String?
    ): Map<String, String> {
        val mutable = values.toMutableMap()

        // CBC auto-calculations
        if (changedId == null || changedId == "hb") {
            val hbPct = calculateHbPercent(mutable["hb"].orEmpty())
            if (hbPct.isNotEmpty()) mutable["hb_pct"] = hbPct else if (changedId == "hb") mutable.remove("hb_pct")
        }

        val cbcAbsTrigger = changedId == null || changedId in setOf("wbc", "neut", "lymph", "eos", "mono", "baso")
        if (cbcAbsTrigger) {
            val wbc = mutable["wbc"].orEmpty()
            val mapping = listOf(
                "neut" to "abs_neut",
                "lymph" to "abs_lymph",
                "mono" to "abs_mono",
                "eos" to "abs_eos",
                "baso" to "abs_baso"
            )
            mapping.forEach { (pctKey, absKey) ->
                val calc = calculateAbsoluteCount(wbc, mutable[pctKey].orEmpty())
                if (calc.isNotEmpty()) mutable[absKey] = calc else if (wbc.isBlank() || mutable[pctKey].isNullOrBlank()) mutable.remove(absKey)
            }
        }

        // LFT auto-calculations
        if (changedId == null || changedId == "bili_total" || changedId == "bili_direct") {
            val tot = mutable["bili_total"]?.toDoubleOrNull()
            val dir = mutable["bili_direct"]?.toDoubleOrNull()
            if (tot != null && dir != null && tot >= dir) {
                mutable["bili_indirect"] = String.format(Locale.US, "%.2f", tot - dir)
            }
        }
        if (changedId == null || changedId == "total_protein" || changedId == "albumin") {
            val tp = mutable["total_protein"]?.toDoubleOrNull()
            val alb = mutable["albumin"]?.toDoubleOrNull()
            if (tp != null && alb != null && tp > alb) {
                val glob = tp - alb
                mutable["globulin"] = String.format(Locale.US, "%.2f", glob)
                if (glob > 0.0) {
                    mutable["ag_ratio"] = String.format(Locale.US, "%.2f", alb / glob)
                }
            }
        }

        // KFT BUN auto-calculation from Urea
        if (changedId == null || changedId == "urea") {
            val urea = mutable["urea"]?.toDoubleOrNull()
            if (urea != null && urea > 0.0) {
                mutable["bun"] = String.format(Locale.US, "%.1f", urea / 2.14)
            }
        }

        // Lipid auto-calculations
        if (changedId == null || changedId in setOf("chol_total", "triglycerides", "hdl")) {
            val total = mutable["chol_total"]?.toDoubleOrNull()
            val tg = mutable["triglycerides"]?.toDoubleOrNull()
            val hdl = mutable["hdl"]?.toDoubleOrNull()
            if (tg != null && tg > 0.0) {
                val vldl = tg / 5.0
                mutable["vldl"] = String.format(Locale.US, "%.1f", vldl)
                if (total != null && hdl != null) {
                    val ldl = (total - hdl - vldl).coerceAtLeast(0.0)
                    mutable["ldl"] = String.format(Locale.US, "%.1f", ldl)
                }
            }
            if (total != null && hdl != null && hdl > 0.0) {
                mutable["chol_hdl_ratio"] = String.format(Locale.US, "%.2f", total / hdl)
            }
        }

        // Widal auto overall POSITIVE / NEGATIVE
        if (changedId == null || changedId in WidalMatrixHelper.ANTIGEN_IDS) {
            val anyWidalEntered = WidalMatrixHelper.ANTIGEN_IDS.any { !mutable[it].isNullOrBlank() }
            if (anyWidalEntered) {
                mutable["widal_result"] = WidalMatrixHelper.autoOverallResult(mutable)
            }
        }

        return mutable
    }

    fun differentialSum(input: CbcReportInput): Double {
        return listOf("neut", "lymph", "eos", "mono", "baso")
            .sumOf { input.valueOf(it).trim().toDoubleOrNull() ?: 0.0 }
    }

    fun countFilledInPanel(input: CbcReportInput, panelId: TestPanelId): Int {
        return LabTestCatalog.testsForPanel(panelId).count { def ->
            input.valueOf(def.id).isNotBlank()
        }
    }

    fun activePanels(input: CbcReportInput): List<TestPanelId> {
        return TestPanelId.entries.filter { panel ->
            countFilledInPanel(input, panel) > 0
        }
    }

    fun countAbnormalFlags(input: CbcReportInput): Int {
        return LabTestCatalog.allTests.count { def ->
            val v = input.valueOf(def.id)
            v.isNotBlank() && evaluateRow(def, v).highlightRed
        }
    }

    fun sampleForPanel(panelId: TestPanelId): Map<String, String> = when (panelId) {
        TestPanelId.CBC -> mapOf(
            "hb" to "13.85",
            "hb_pct" to "94.87",
            "plt" to "1.94",
            "rbc" to "4.45",
            "wbc" to "10900",
            "neut" to "56",
            "lymph" to "37",
            "eos" to "06",
            "mono" to "01",
            "baso" to "00",
            "hct" to "40.8",
            "mcv" to "91.7",
            "mch" to "31.1",
            "mchc" to "33.9",
            "abs_neut" to "6104",
            "abs_lymph" to "4033",
            "abs_mono" to "109",
            "abs_eos" to "654",
            "abs_baso" to "0"
        )
        TestPanelId.SUGAR -> mapOf(
            "fbs" to "98",
            "ppbs" to "132",
            "hba1c" to "5.5"
        )
        TestPanelId.LFT -> mapOf(
            "bili_total" to "0.9",
            "bili_direct" to "0.2",
            "bili_indirect" to "0.70",
            "sgot" to "34",
            "sgpt" to "38",
            "alp" to "96",
            "total_protein" to "7.1",
            "albumin" to "4.2",
            "globulin" to "2.90",
            "ag_ratio" to "1.45"
        )
        TestPanelId.KFT -> mapOf(
            "urea" to "28",
            "bun" to "13.1",
            "creatinine" to "0.9",
            "uric_acid" to "5.4",
            "sodium" to "139",
            "potassium" to "4.2"
        )
        TestPanelId.LIPID -> mapOf(
            "chol_total" to "182",
            "triglycerides" to "135",
            "hdl" to "46",
            "vldl" to "27.0",
            "ldl" to "109.0",
            "chol_hdl_ratio" to "3.96"
        )
        TestPanelId.THYROID -> mapOf(
            "t3" to "124",
            "t4" to "8.2",
            "tsh" to "2.45"
        )
        TestPanelId.FEVER_SEROLOGY -> mapOf(
            "malaria_mp" to "NEGATIVE"
        )
        TestPanelId.WIDAL -> mapOf(
            "widal_result" to "POSITIVE",
            "widal_o" to "1:320",
            "widal_h" to "1:80",
            "widal_ah" to "NEGATIVE",
            "widal_bh" to "NEGATIVE"
        )
        TestPanelId.URINE -> mapOf(
            "urine_colour" to "Pale Yellow",
            "urine_appearance" to "Clear",
            "urine_sp_gravity" to "1.015",
            "urine_ph" to "6.0",
            "urine_sugar" to "Nil",
            "urine_albumin" to "Nil",
            "urine_pus_cells" to "2",
            "urine_rbc" to "0",
            "urine_epi_cells" to "2"
        )
        TestPanelId.HAEM_COAG -> mapOf(
            "esr" to "14",
            "blood_group" to "O",
            "rh_factor" to "Positive",
            "bleeding_time" to "2.5",
            "clotting_time" to "5.5"
        )
    }

    fun sampleReport(): CbcReportInput = CbcReportInput(
        patientName = "BISHEMBER KUMAR",
        age = "32",
        sex = "Male",
        referredBy = "Dr. MANISH KUMAR",
        patientCode = "140/26/MU01",
        receivedOn = "26/11/2026",
        reportedOn = "26/11/2026",
        values = sampleForPanel(TestPanelId.CBC)
    )
}

object WidalMatrixHelper {
    val DILUTIONS = listOf("1:20", "1:40", "1:80", "1:160", "1:320", "1:640")
    val ANTIGEN_IDS = listOf("widal_o", "widal_h", "widal_ah", "widal_bh")
    val ANTIGEN_LABELS = listOf(
        "widal_o" to "S. Typhi  \" O \"",
        "widal_h" to "S. Typhi  \" H \"",
        "widal_ah" to "S. Para Typhi  \" A H \"",
        "widal_bh" to "S. Para Typhi  \" B H \""
    )

    fun cellsFor(rawValue: String): List<Boolean> {
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty()) return List(DILUTIONS.size) { false }
        if (trimmed.contains(",")) {
            val parts = trimmed.split(",")
            return List(DILUTIONS.size) { idx ->
                parts.getOrNull(idx)?.trim() == "+"
            }
        }
        val titreIdx = DILUTIONS.indexOfFirst { it.equals(trimmed, ignoreCase = true) }
        if (titreIdx >= 0) {
            return List(DILUTIONS.size) { idx -> idx <= titreIdx }
        }
        return List(DILUTIONS.size) { false }
    }

    fun encodeCells(cells: List<Boolean>): String {
        val lastPosIdx = cells.indexOfLast { it }
        if (lastPosIdx < 0) return "NEGATIVE"
        val isPrefixOnly = cells.indices.all { idx -> cells[idx] == (idx <= lastPosIdx) }
        return if (isPrefixOnly) {
            DILUTIONS[lastPosIdx]
        } else {
            cells.joinToString(",") { if (it) "+" else "-" }
        }
    }

    fun toggleCell(rawValue: String, index: Int): String {
        val cells = cellsFor(rawValue).toMutableList()
        if (index in cells.indices) {
            cells[index] = !cells[index]
        }
        return encodeCells(cells)
    }

    fun autoOverallResult(values: Map<String, String>): String {
        val isSignificant = ANTIGEN_IDS.any { id ->
            val cells = cellsFor(values[id].orEmpty())
            // Significant positive if 1:80 (index 2) or higher is (+)
            cells.drop(2).any { it }
        }
        return if (isSignificant) "POSITIVE" else "NEGATIVE"
    }
}

fun todayDateString(): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
}
