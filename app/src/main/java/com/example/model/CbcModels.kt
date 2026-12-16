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
    LFT("LFT", "**  REPORT  OF  LIVER  FUNCTION  TEST  (LFT)"),
    SGPT_SGOT("SGPT / SGOT", "**  REPORT  OF  SGPT  /  SGOT  (LIVER  ENZYMES)"),
    KFT("KFT / RFT", "**  REPORT  OF  KIDNEY  FUNCTION  TEST  (KFT / RFT)"),
    SUGAR("Blood Sugar", "**  REPORT  OF  BLOOD  SUGAR  /  DIABETES  PROFILE"),
    LIPID("Lipid Profile", "**  REPORT  OF  LIPID  PROFILE"),
    THYROID("Thyroid", "**  REPORT  OF  THYROID  FUNCTION  TEST  (TFT)"),
    WIDAL("Widal", "**  REPORT  ON  THE  WIDAL  TEST"),
    FEVER_SEROLOGY("Malaria / Dengue", "**  REPORT  OF  FEVER  &  INFECTIOUS  PROFILE"),
    VIRAL_SEROLOGY("HIV / HBsAg / HCV", "**  REPORT  OF  VIRAL  MARKERS  &  SEROLOGY"),
    ELECTROLYTES("Electrolytes", "**  REPORT  OF  SERUM  ELECTROLYTES  &  MINERALS"),
    VIT_CARDIAC("Vitamins & Iron", "**  REPORT  OF  VITAMINS  &  IRON  PROFILE"),
    CARDIAC("Cardiac & Pancreas", "**  REPORT  OF  CARDIAC  &  PANCREATIC  PROFILE"),
    HORMONES("Hormones", "**  REPORT  OF  HORMONE  &  FERTILITY  PROFILE"),
    ARTHRITIS("Arthritis / CRP", "**  REPORT  OF  ARTHRITIS  &  IMMUNOLOGY  PROFILE"),
    URINE("Urine R/E", "**  REPORT  OF  URINE  ROUTINE  &  MICROSCOPY"),
    PREGNANCY("Pregnancy / UPT", "**  REPORT  OF  PREGNANCY  &  ANC  EXAMINATION"),
    STOOL_SEMEN("Stool R/E", "**  REPORT  OF  STOOL  ROUTINE  &  MICROSCOPY"),
    SEMEN("Semen Analysis", "**  REPORT  OF  SEMEN  ANALYSIS"),
    HAEM_COAG("Blood Group", "**  REPORT  OF  BLOOD  GROUP  &  RH"),
    ESR("ESR (Westergren)", "**  REPORT  OF  ERYTHROCYTE  SEDIMENTATION  RATE"),
    COAGULATION("PT / INR & Coag", "**  REPORT  OF  COAGULATION  PROFILE"),
    SPUTUM_CULTURE("Sputum / TB / Culture", "**  REPORT  OF  MICROBIOLOGY,  TB  &  CULTURE"),
    CULTURE_SENSITIVITY("Culture & C/S", "**  REPORT  ON  THE  BACTERIOLOGY  **"),
    HISTOPATHOLOGY("Histopathology / FNAC", "**  REPORT  OF  HISTOPATHOLOGY  /  CYTOLOGY  **"),
    TUMOR_MARKERS("Tumor Markers", "**  REPORT  OF  TUMOR  MARKERS  PROFILE")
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
    val centerDoctorName: String = "",
    val centerDoctorQualification: String = "",
    val rightDoctorName: String = "Dr. Mrigendra Kumar",
    val rightDoctorQualification: String = "MBBS (Ranchi)",
    val rightDoctorReg: String = "Reg.No - 21265",
    val rightRoleLabel: String = "",
    val footerBadge: String = "SERUM",
    val footerTagline: String = "Home Collection Facility available here",
    val disclaimer: String = "Note: Findings may vary from Lab to Lab due to type of kits used and change in procedure Insulated laboratory finding never convince the final diagnosis of the disease. Please co-relate. This is not meant for Medical Legal Purpose.",
    val showHeader: Boolean = true,
    val showFooter: Boolean = true,
    val showSignature: Boolean = true,
    val reportInHindi: Boolean = false,
    val logoImagePath: String = "",
    val signatureImagePath: String = "",
    val customRatesEncoded: String = "",
    val headerOffsetMm: Int = 0
) {
    fun resolvedPanelRates(): Map<TestPanelId, Int> =
        LabRateListDefaults.resolveRates(customRatesEncoded)
}

data class CbcReportInput(
    val patientName: String = "",
    val age: String = "",
    val sex: String = "Male",
    val referredBy: String = "",
    val patientCode: String = defaultMuPatientCode(),
    val receivedOn: String = todayDateString(),
    val reportedOn: String = todayDateString(),
    val values: Map<String, String> = emptyMap()
) {
    fun valueOf(id: String): String = values[id].orEmpty()

    val patientPhone: String
        get() = ReportExtrasCodec.getPatientPhone(values)

    val remarks: String
        get() = ReportExtrasCodec.getRemarks(values)

    val customTests: List<CustomTestItem>
        get() = ReportExtrasCodec.getCustomTests(values)

    val reportStatus: ReportStatus
        get() = ReportExtrasCodec.getStatus(values)

    val billingInfo: ReportBillingInfo
        get() = ReportExtrasCodec.getBilling(values)

    val selectedPackageId: String?
        get() = ReportExtrasCodec.getPackageId(values)

    fun countEnteredTests(): Int {
        val standardCount = values.count { (k, v) -> !ReportExtrasCodec.isMetaKey(k) && v.isNotBlank() }
        return standardCount + customTests.size
    }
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
        LabTestDefinition(
            id = "rdw_cv",
            panelId = TestPanelId.CBC,
            groupHeading = "EXTENDED CBC INDICES",
            label = "RDW-CV",
            unit = "%",
            normalRangeText = "11.5 - 14.5 %",
            min = 11.5,
            max = 14.5
        ),
        LabTestDefinition(
            id = "mpv",
            panelId = TestPanelId.CBC,
            groupHeading = "EXTENDED CBC INDICES",
            label = "MPV (Mean Platelet Vol)",
            unit = "fl",
            normalRangeText = "7.5 - 11.5 fl",
            min = 7.5,
            max = 11.5
        ),
        LabTestDefinition(
            id = "retic_count",
            panelId = TestPanelId.CBC,
            groupHeading = "EXTENDED CBC INDICES",
            label = "Reticulocyte Count",
            unit = "%",
            normalRangeText = "0.5 - 2.5 %",
            min = 0.5,
            max = 2.5
        ),
        LabTestDefinition(
            id = "aec",
            panelId = TestPanelId.CBC,
            groupHeading = "EXTENDED CBC INDICES",
            label = "AEC (Abs. Eosinophil)",
            unit = "/cumm",
            normalRangeText = "40 - 440 /cumm",
            min = 40.0,
            max = 440.0
        ),
        LabTestDefinition(
            id = "peripheral_smear",
            panelId = TestPanelId.CBC,
            groupHeading = "EXTENDED CBC INDICES",
            label = "Peripheral Blood Smear",
            normalRangeText = "Normocytic Normochromic",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Normocytic Normochromic", "Microcytic Hypochromic", "Macrocytic", "Dimorphic"),
            abnormalKeywords = listOf("microcytic", "hypochromic", "macrocytic", "dimorphic")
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
        LabTestDefinition(
            id = "avg_blood_glucose",
            panelId = TestPanelId.SUGAR,
            label = "Estimated Avg Glucose (eAG)",
            unit = "mg/dl",
            normalRangeText = "70 - 126 mg/dl",
            min = 70.0,
            max = 126.0,
            autoHint = "Auto from HbA1c"
        ),
        LabTestDefinition(
            id = "ogtt_1hr",
            panelId = TestPanelId.SUGAR,
            groupHeading = "GTT & INSULIN",
            label = "OGTT 1 Hr (75g Glucose)",
            unit = "mg/dl",
            normalRangeText = "70 - 180 mg/dl",
            min = 70.0,
            max = 180.0
        ),
        LabTestDefinition(
            id = "ogtt_2hr",
            panelId = TestPanelId.SUGAR,
            groupHeading = "GTT & INSULIN",
            label = "OGTT 2 Hr (75g Glucose)",
            unit = "mg/dl",
            normalRangeText = "70 - 140 mg/dl",
            min = 70.0,
            max = 140.0
        ),
        LabTestDefinition(
            id = "fasting_insulin",
            panelId = TestPanelId.SUGAR,
            groupHeading = "GTT & INSULIN",
            label = "Fasting Insulin",
            unit = "uIU/ml",
            normalRangeText = "2.6 - 24.9 uIU/ml",
            min = 2.6,
            max = 24.9
        ),

        // 3. LIVER FUNCTION TEST (LFT) — SGPT, SGOT, Bilirubin, ALP, GGT, Proteins
        LabTestDefinition(
            id = "sgpt",
            panelId = TestPanelId.LFT,
            groupHeading = "LIVER ENZYMES (SGPT / SGOT)",
            label = "SGPT (ALT)",
            unit = "U/L",
            normalRangeText = "0 - 45 U/L",
            min = 0.0,
            max = 45.0
        ),
        LabTestDefinition(
            id = "sgot",
            panelId = TestPanelId.LFT,
            groupHeading = "LIVER ENZYMES (SGPT / SGOT)",
            label = "SGOT (AST)",
            unit = "U/L",
            normalRangeText = "0 - 40 U/L",
            min = 0.0,
            max = 40.0
        ),
        LabTestDefinition(
            id = "sgot_sgpt_ratio",
            panelId = TestPanelId.LFT,
            groupHeading = "LIVER ENZYMES (SGPT / SGOT)",
            label = "SGOT / SGPT Ratio",
            unit = "",
            normalRangeText = "0.8 - 1.5",
            min = 0.8,
            max = 1.5,
            autoHint = "Auto: SGOT / SGPT"
        ),
        LabTestDefinition(
            id = "alp",
            panelId = TestPanelId.LFT,
            groupHeading = "LIVER ENZYMES (SGPT / SGOT)",
            label = "Alkaline Phosphatase (ALP)",
            unit = "U/L",
            normalRangeText = "44 - 147 U/L",
            min = 44.0,
            max = 147.0
        ),
        LabTestDefinition(
            id = "ggt",
            panelId = TestPanelId.LFT,
            groupHeading = "LIVER ENZYMES (SGPT / SGOT)",
            label = "GGT (Gamma-GT)",
            unit = "U/L",
            normalRangeText = "0 - 55 U/L",
            min = 0.0,
            max = 55.0
        ),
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

        // 3B. STANDALONE SGPT / SGOT (LIVER ENZYMES)
        LabTestDefinition(
            id = "sgpt_only",
            panelId = TestPanelId.SGPT_SGOT,
            groupHeading = "LIVER ENZYMES",
            label = "SGPT (ALT)",
            unit = "U/L",
            normalRangeText = "0 - 45 U/L",
            min = 0.0,
            max = 45.0
        ),
        LabTestDefinition(
            id = "sgot_only",
            panelId = TestPanelId.SGPT_SGOT,
            groupHeading = "LIVER ENZYMES",
            label = "SGOT (AST)",
            unit = "U/L",
            normalRangeText = "0 - 40 U/L",
            min = 0.0,
            max = 40.0
        ),
        LabTestDefinition(
            id = "sgot_sgpt_ratio_only",
            panelId = TestPanelId.SGPT_SGOT,
            groupHeading = "LIVER ENZYMES",
            label = "SGOT / SGPT Ratio",
            unit = "",
            normalRangeText = "0.8 - 1.5",
            min = 0.8,
            max = 1.5,
            autoHint = "Auto: SGOT / SGPT"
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
            id = "egfr",
            panelId = TestPanelId.KFT,
            groupHeading = "RENAL PROFILE",
            label = "eGFR (Kidney Filtration)",
            unit = "mL/min",
            normalRangeText = "60 - 120 mL/min",
            min = 60.0,
            max = 120.0
        ),
        // 4B. SERUM ELECTROLYTES & MINERALS
        LabTestDefinition(
            id = "sodium",
            panelId = TestPanelId.ELECTROLYTES,
            groupHeading = "SERUM ELECTROLYTES",
            label = "Serum Sodium (Na+)",
            unit = "mEq/L",
            normalRangeText = "135 - 145 mEq/L",
            min = 135.0,
            max = 145.0
        ),
        LabTestDefinition(
            id = "potassium",
            panelId = TestPanelId.ELECTROLYTES,
            groupHeading = "SERUM ELECTROLYTES",
            label = "Serum Potassium (K+)",
            unit = "mEq/L",
            normalRangeText = "3.5 - 5.1 mEq/L",
            min = 3.5,
            max = 5.1
        ),
        LabTestDefinition(
            id = "chloride",
            panelId = TestPanelId.ELECTROLYTES,
            groupHeading = "SERUM ELECTROLYTES",
            label = "Serum Chloride (Cl-)",
            unit = "mEq/L",
            normalRangeText = "98 - 107 mEq/L",
            min = 98.0,
            max = 107.0
        ),
        LabTestDefinition(
            id = "bicarbonate",
            panelId = TestPanelId.ELECTROLYTES,
            groupHeading = "SERUM ELECTROLYTES",
            label = "Serum Bicarbonate (HCO3)",
            unit = "mEq/L",
            normalRangeText = "22 - 29 mEq/L",
            min = 22.0,
            max = 29.0
        ),
        LabTestDefinition(
            id = "calcium",
            panelId = TestPanelId.ELECTROLYTES,
            groupHeading = "MINERALS",
            label = "Serum Calcium (Total)",
            unit = "mg/dl",
            normalRangeText = "8.5 - 10.5 mg/dl",
            min = 8.5,
            max = 10.5
        ),
        LabTestDefinition(
            id = "ionized_calcium",
            panelId = TestPanelId.ELECTROLYTES,
            groupHeading = "MINERALS",
            label = "Ionized Calcium",
            unit = "mg/dl",
            normalRangeText = "4.5 - 5.3 mg/dl",
            min = 4.5,
            max = 5.3
        ),
        LabTestDefinition(
            id = "phosphorus",
            panelId = TestPanelId.ELECTROLYTES,
            groupHeading = "MINERALS",
            label = "Serum Phosphorus",
            unit = "mg/dl",
            normalRangeText = "2.5 - 4.5 mg/dl",
            min = 2.5,
            max = 4.5
        ),
        LabTestDefinition(
            id = "magnesium",
            panelId = TestPanelId.ELECTROLYTES,
            groupHeading = "MINERALS",
            label = "Serum Magnesium",
            unit = "mg/dl",
            normalRangeText = "1.7 - 2.4 mg/dl",
            min = 1.7,
            max = 2.4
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
            id = "non_hdl",
            panelId = TestPanelId.LIPID,
            label = "Non-HDL Cholesterol",
            unit = "mg/dl",
            normalRangeText = "0 - 130 mg/dl",
            min = 0.0,
            max = 130.0,
            autoHint = "Auto: Total - HDL"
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
        LabTestDefinition(
            id = "ldl_hdl_ratio",
            panelId = TestPanelId.LIPID,
            label = "LDL / HDL Ratio",
            unit = "",
            normalRangeText = "0 - 3.5",
            min = 0.0,
            max = 3.5,
            autoHint = "Auto: LDL / HDL"
        ),

        // 6. THYROID & HORMONES PROFILE
        LabTestDefinition(
            id = "t3",
            panelId = TestPanelId.THYROID,
            groupHeading = "THYROID FUNCTION (TFT)",
            label = "T3 (Triiodothyronine)",
            unit = "ng/dl",
            normalRangeText = "80 - 200 ng/dl",
            min = 80.0,
            max = 200.0
        ),
        LabTestDefinition(
            id = "t4",
            panelId = TestPanelId.THYROID,
            groupHeading = "THYROID FUNCTION (TFT)",
            label = "T4 (Thyroxine)",
            unit = "ug/dl",
            normalRangeText = "4.5 - 12.0 ug/dl",
            min = 4.5,
            max = 12.0
        ),
        LabTestDefinition(
            id = "tsh",
            panelId = TestPanelId.THYROID,
            groupHeading = "THYROID FUNCTION (TFT)",
            label = "TSH",
            unit = "uIU/ml",
            normalRangeText = "0.4 - 4.5 uIU/ml",
            min = 0.4,
            max = 4.5
        ),
        LabTestDefinition(
            id = "ft3",
            panelId = TestPanelId.THYROID,
            groupHeading = "THYROID FUNCTION (TFT)",
            label = "Free T3 (FT3)",
            unit = "pg/ml",
            normalRangeText = "2.0 - 4.4 pg/ml",
            min = 2.0,
            max = 4.4
        ),
        LabTestDefinition(
            id = "ft4",
            panelId = TestPanelId.THYROID,
            groupHeading = "THYROID FUNCTION (TFT)",
            label = "Free T4 (FT4)",
            unit = "ng/dl",
            normalRangeText = "0.9 - 1.7 ng/dl",
            min = 0.9,
            max = 1.7
        ),
        LabTestDefinition(
            id = "anti_tpo",
            panelId = TestPanelId.THYROID,
            groupHeading = "THYROID FUNCTION (TFT)",
            label = "Anti-TPO Antibody",
            unit = "IU/ml",
            normalRangeText = "0 - 35 IU/ml",
            min = 0.0,
            max = 35.0
        ),
        // 6B. HORMONES & FERTILITY PROFILE
        LabTestDefinition(
            id = "prolactin",
            panelId = TestPanelId.HORMONES,
            groupHeading = "REPRODUCTIVE HORMONES",
            label = "Serum Prolactin",
            unit = "ng/ml",
            normalRangeText = "4.0 - 25.0 ng/ml",
            min = 4.0,
            max = 25.0
        ),
        LabTestDefinition(
            id = "lh",
            panelId = TestPanelId.HORMONES,
            groupHeading = "REPRODUCTIVE HORMONES",
            label = "LH (Luteinizing Hormone)",
            unit = "mIU/ml",
            normalRangeText = "1.5 - 12.0 mIU/ml",
            min = 1.5,
            max = 12.0
        ),
        LabTestDefinition(
            id = "fsh",
            panelId = TestPanelId.HORMONES,
            groupHeading = "REPRODUCTIVE HORMONES",
            label = "FSH",
            unit = "mIU/ml",
            normalRangeText = "1.5 - 12.5 mIU/ml",
            min = 1.5,
            max = 12.5
        ),
        LabTestDefinition(
            id = "estradiol",
            panelId = TestPanelId.HORMONES,
            groupHeading = "REPRODUCTIVE HORMONES",
            label = "Estradiol (E2)",
            unit = "pg/ml",
            normalRangeText = "20 - 350 pg/ml",
            min = 20.0,
            max = 350.0
        ),
        LabTestDefinition(
            id = "progesterone",
            panelId = TestPanelId.HORMONES,
            groupHeading = "REPRODUCTIVE HORMONES",
            label = "Serum Progesterone",
            unit = "ng/ml",
            normalRangeText = "0.2 - 25.0 ng/ml",
            min = 0.2,
            max = 25.0
        ),
        LabTestDefinition(
            id = "testosterone",
            panelId = TestPanelId.HORMONES,
            groupHeading = "REPRODUCTIVE HORMONES",
            label = "Total Testosterone",
            unit = "ng/dl",
            normalRangeText = "250 - 850 ng/dl",
            min = 250.0,
            max = 850.0
        ),
        LabTestDefinition(
            id = "amh",
            panelId = TestPanelId.HORMONES,
            groupHeading = "FERTILITY & ADRENAL",
            label = "AMH (Anti-Mullerian Hormone)",
            unit = "ng/ml",
            normalRangeText = "1.0 - 4.0 ng/ml",
            min = 1.0,
            max = 4.0
        ),
        LabTestDefinition(
            id = "cortisol",
            panelId = TestPanelId.HORMONES,
            groupHeading = "FERTILITY & ADRENAL",
            label = "Serum Cortisol (Morning)",
            unit = "ug/dl",
            normalRangeText = "5.0 - 25.0 ug/dl",
            min = 5.0,
            max = 25.0
        ),

        // 6C. PREGNANCY / UPT PANEL
        LabTestDefinition(
            id = "upt",
            panelId = TestPanelId.PREGNANCY,
            groupHeading = "PREGNANCY SCREENING",
            label = "Urine Pregnancy Test (UPT)",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE", "Weakly Positive"),
            abnormalKeywords = listOf("positive")
        ),
        LabTestDefinition(
            id = "beta_hcg",
            panelId = TestPanelId.PREGNANCY,
            groupHeading = "PREGNANCY SCREENING",
            label = "Serum Beta-hCG (Quantitative)",
            unit = "mIU/ml",
            normalRangeText = "0.0 - 5.0 mIU/ml",
            min = 0.0,
            max = 5.0
        ),
        LabTestDefinition(
            id = "hcg_qualitative",
            panelId = TestPanelId.PREGNANCY,
            groupHeading = "PREGNANCY SCREENING",
            label = "Serum hCG (Card Test)",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE"),
            abnormalKeywords = listOf("positive")
        ),

        // 7. MALARIA / DENGUE / FEVER PANEL
        LabTestDefinition(
            id = "malaria_mp",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "FEVER PANEL",
            label = "Malaria Antigen Test (Rapid)",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE", "Positive (Pv)", "Positive (Pf)"),
            abnormalKeywords = listOf("positive", "detected")
        ),
        LabTestDefinition(
            id = "malaria_slide",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "FEVER PANEL",
            label = "Malaria Parasite (MP Slide)",
            normalRangeText = "Not Seen",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Not Seen", "P. Vivax Seen", "P. Falciparum Seen"),
            abnormalKeywords = listOf("vivax", "falciparum", "seen", "positive")
        ),
        LabTestDefinition(
            id = "dengue_ns1",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "FEVER PANEL",
            label = "Dengue NS1 Antigen",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE"),
            abnormalKeywords = listOf("positive", "reactive")
        ),
        LabTestDefinition(
            id = "dengue_igm_igg",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "FEVER PANEL",
            label = "Dengue IgG / IgM",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "IgM Positive", "IgG Positive"),
            abnormalKeywords = listOf("positive", "reactive")
        ),
        LabTestDefinition(
            id = "typhidot",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "FEVER PANEL",
            label = "Typhidot (IgM / IgG)",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "IgM Positive", "IgG Positive"),
            abnormalKeywords = listOf("positive")
        ),
        LabTestDefinition(
            id = "chikungunya",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "FEVER PANEL",
            label = "Chikungunya IgM",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE"),
            abnormalKeywords = listOf("positive", "reactive")
        ),
        LabTestDefinition(
            id = "scrub_typhus",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "FEVER PANEL",
            label = "Scrub Typhus Antibody",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE"),
            abnormalKeywords = listOf("positive", "reactive")
        ),
        LabTestDefinition(
            id = "leptospira",
            panelId = TestPanelId.FEVER_SEROLOGY,
            groupHeading = "FEVER PANEL",
            label = "Leptospira IgM",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE"),
            abnormalKeywords = listOf("positive", "reactive")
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
            id = ClinicalTemplatesCatalog.WIDAL_METHOD,
            panelId = TestPanelId.WIDAL,
            label = "Method",
            normalRangeText = "Slide / Tube Agglutination",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Slide Agglutination Method", "Tube Agglutination Method")
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.WIDAL_IMPRESSION,
            panelId = TestPanelId.WIDAL,
            label = "Clinical Interpretation",
            normalRangeText = "",
            inputKind = LabInputKind.QUALITATIVE
        ),

        // 7C. VIRAL MARKERS & SEROLOGY (HIV / HBsAg / HCV / VDRL)
        LabTestDefinition(
            id = "hiv",
            panelId = TestPanelId.VIRAL_SEROLOGY,
            groupHeading = "VIRAL MARKERS",
            label = "HIV I & II",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),
        LabTestDefinition(
            id = "hbsag",
            panelId = TestPanelId.VIRAL_SEROLOGY,
            groupHeading = "VIRAL MARKERS",
            label = "HBsAg (Hepatitis B)",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),
        LabTestDefinition(
            id = "hcv",
            panelId = TestPanelId.VIRAL_SEROLOGY,
            groupHeading = "VIRAL MARKERS",
            label = "Anti-HCV (Hepatitis C)",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),
        LabTestDefinition(
            id = "vdrl",
            panelId = TestPanelId.VIRAL_SEROLOGY,
            groupHeading = "VIRAL MARKERS",
            label = "VDRL / Syphilis",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),
        LabTestDefinition(
            id = "hav_igm",
            panelId = TestPanelId.VIRAL_SEROLOGY,
            groupHeading = "HEPATITIS & TORCH",
            label = "Hepatitis A (HAV IgM)",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),
        LabTestDefinition(
            id = "hev_igm",
            panelId = TestPanelId.VIRAL_SEROLOGY,
            groupHeading = "HEPATITIS & TORCH",
            label = "Hepatitis E (HEV IgM)",
            normalRangeText = "Non-Reactive",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Non-Reactive", "Reactive"),
            abnormalKeywords = listOf("reactive", "positive")
        ),
        LabTestDefinition(
            id = "torch_igm",
            panelId = TestPanelId.VIRAL_SEROLOGY,
            groupHeading = "HEPATITIS & TORCH",
            label = "TORCH Panel (IgM)",
            normalRangeText = "Negative",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive"),
            abnormalKeywords = listOf("positive", "reactive")
        ),

        // 7D. ARTHRITIS & IMMUNOLOGY (CRP / RA / ASO / ANA)
        LabTestDefinition(
            id = "crp",
            panelId = TestPanelId.ARTHRITIS,
            groupHeading = "INFLAMMATION & ARTHRITIS",
            label = "CRP (C-Reactive Protein)",
            unit = "mg/L",
            normalRangeText = "0.0 - 6.0 mg/L",
            min = 0.0,
            max = 6.0
        ),
        LabTestDefinition(
            id = "hs_crp",
            panelId = TestPanelId.ARTHRITIS,
            groupHeading = "INFLAMMATION & ARTHRITIS",
            label = "hs-CRP (High Sensitivity)",
            unit = "mg/L",
            normalRangeText = "0.0 - 3.0 mg/L",
            min = 0.0,
            max = 3.0
        ),
        LabTestDefinition(
            id = "ra_factor",
            panelId = TestPanelId.ARTHRITIS,
            groupHeading = "INFLAMMATION & ARTHRITIS",
            label = "RA Factor",
            normalRangeText = "Negative (< 20)",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive"),
            abnormalKeywords = listOf("positive", "reactive")
        ),
        LabTestDefinition(
            id = "anti_ccp",
            panelId = TestPanelId.ARTHRITIS,
            groupHeading = "INFLAMMATION & ARTHRITIS",
            label = "Anti-CCP Antibody",
            unit = "U/ml",
            normalRangeText = "0 - 20 U/ml",
            min = 0.0,
            max = 20.0
        ),
        LabTestDefinition(
            id = "aso_titre",
            panelId = TestPanelId.ARTHRITIS,
            groupHeading = "INFLAMMATION & ARTHRITIS",
            label = "ASO Titre",
            unit = "IU/ml",
            normalRangeText = "0 - 200 IU/ml",
            min = 0.0,
            max = 200.0
        ),
        LabTestDefinition(
            id = "ana",
            panelId = TestPanelId.ARTHRITIS,
            groupHeading = "AUTOIMMUNE & ALLERGY",
            label = "ANA (Antinuclear Antibody)",
            normalRangeText = "Negative",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive"),
            abnormalKeywords = listOf("positive", "reactive")
        ),
        LabTestDefinition(
            id = "ige_total",
            panelId = TestPanelId.ARTHRITIS,
            groupHeading = "AUTOIMMUNE & ALLERGY",
            label = "Total IgE (Allergy)",
            unit = "IU/ml",
            normalRangeText = "0 - 150 IU/ml",
            min = 0.0,
            max = 150.0
        ),
        LabTestDefinition(
            id = "pth",
            panelId = TestPanelId.ARTHRITIS,
            groupHeading = "AUTOIMMUNE & ALLERGY",
            label = "Parathyroid Hormone (PTH)",
            unit = "pg/ml",
            normalRangeText = "15 - 65 pg/ml",
            min = 15.0,
            max = 65.0
        ),

        // 7E. VITAMINS & IRON PROFILE
        LabTestDefinition(
            id = "vit_d",
            panelId = TestPanelId.VIT_CARDIAC,
            groupHeading = "VITAMINS",
            label = "Vitamin D (25-OH)",
            unit = "ng/ml",
            normalRangeText = "30 - 100 ng/ml",
            min = 30.0,
            max = 100.0
        ),
        LabTestDefinition(
            id = "vit_b12",
            panelId = TestPanelId.VIT_CARDIAC,
            groupHeading = "VITAMINS",
            label = "Vitamin B12",
            unit = "pg/ml",
            normalRangeText = "200 - 900 pg/ml",
            min = 200.0,
            max = 900.0
        ),
        LabTestDefinition(
            id = "folate",
            panelId = TestPanelId.VIT_CARDIAC,
            groupHeading = "VITAMINS",
            label = "Folic Acid (Folate)",
            unit = "ng/ml",
            normalRangeText = "3.0 - 17.0 ng/ml",
            min = 3.0,
            max = 17.0
        ),
        LabTestDefinition(
            id = "serum_iron",
            panelId = TestPanelId.VIT_CARDIAC,
            groupHeading = "IRON STUDIES",
            label = "Serum Iron",
            unit = "ug/dl",
            normalRangeText = "50 - 170 ug/dl",
            min = 50.0,
            max = 170.0
        ),
        LabTestDefinition(
            id = "tibc",
            panelId = TestPanelId.VIT_CARDIAC,
            groupHeading = "IRON STUDIES",
            label = "TIBC",
            unit = "ug/dl",
            normalRangeText = "250 - 450 ug/dl",
            min = 250.0,
            max = 450.0
        ),
        LabTestDefinition(
            id = "ferritin",
            panelId = TestPanelId.VIT_CARDIAC,
            groupHeading = "IRON STUDIES",
            label = "Serum Ferritin",
            unit = "ng/ml",
            normalRangeText = "20 - 250 ng/ml",
            min = 20.0,
            max = 250.0
        ),
        LabTestDefinition(
            id = "transferrin_sat",
            panelId = TestPanelId.VIT_CARDIAC,
            groupHeading = "IRON STUDIES",
            label = "Transferrin Saturation",
            unit = "%",
            normalRangeText = "20 - 50 %",
            min = 20.0,
            max = 50.0,
            autoHint = "Auto: Iron / TIBC × 100"
        ),

        // 7F. CARDIAC & PANCREATIC PROFILE
        LabTestDefinition(
            id = "troponin_i",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "CARDIAC MARKERS",
            label = "Troponin-I (Rapid)",
            normalRangeText = "NEGATIVE",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("NEGATIVE", "POSITIVE"),
            abnormalKeywords = listOf("positive")
        ),
        LabTestDefinition(
            id = "troponin_t",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "CARDIAC MARKERS",
            label = "Troponin-T (hs-cTnT)",
            unit = "ng/L",
            normalRangeText = "0 - 14 ng/L",
            min = 0.0,
            max = 14.0
        ),
        LabTestDefinition(
            id = "cpk_mb",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "CARDIAC MARKERS",
            label = "CPK-MB",
            unit = "U/L",
            normalRangeText = "0 - 25 U/L",
            min = 0.0,
            max = 25.0
        ),
        LabTestDefinition(
            id = "cpk_total",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "CARDIAC MARKERS",
            label = "CPK Total",
            unit = "U/L",
            normalRangeText = "24 - 195 U/L",
            min = 24.0,
            max = 195.0
        ),
        LabTestDefinition(
            id = "ldh",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "CARDIAC MARKERS",
            label = "Serum LDH",
            unit = "U/L",
            normalRangeText = "135 - 225 U/L",
            min = 135.0,
            max = 225.0
        ),
        LabTestDefinition(
            id = "nt_probnp",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "CARDIAC MARKERS",
            label = "NT-proBNP",
            unit = "pg/ml",
            normalRangeText = "0 - 125 pg/ml",
            min = 0.0,
            max = 125.0
        ),
        LabTestDefinition(
            id = "homocysteine",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "CARDIAC MARKERS",
            label = "Serum Homocysteine",
            unit = "umol/L",
            normalRangeText = "5.0 - 15.0 umol/L",
            min = 5.0,
            max = 15.0
        ),
        LabTestDefinition(
            id = "d_dimer",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "CARDIAC MARKERS",
            label = "D-Dimer",
            unit = "ng/ml",
            normalRangeText = "0 - 500 ng/ml",
            min = 0.0,
            max = 500.0
        ),
        LabTestDefinition(
            id = "amylase",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "PANCREATIC ENZYMES",
            label = "Serum Amylase",
            unit = "U/L",
            normalRangeText = "28 - 100 U/L",
            min = 28.0,
            max = 100.0
        ),
        LabTestDefinition(
            id = "lipase",
            panelId = TestPanelId.CARDIAC,
            groupHeading = "PANCREATIC ENZYMES",
            label = "Serum Lipase",
            unit = "U/L",
            normalRangeText = "0 - 60 U/L",
            min = 0.0,
            max = 60.0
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
        LabTestDefinition(
            id = "urine_bile_salts",
            panelId = TestPanelId.URINE,
            groupHeading = "CHEMICAL EXAMINATION",
            label = "Bile Salts",
            normalRangeText = "Nil",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Nil", "Present"),
            abnormalKeywords = listOf("present", "positive")
        ),
        LabTestDefinition(
            id = "urine_bile_pigments",
            panelId = TestPanelId.URINE,
            groupHeading = "CHEMICAL EXAMINATION",
            label = "Bile Pigments",
            normalRangeText = "Nil",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Nil", "Present"),
            abnormalKeywords = listOf("present", "positive")
        ),
        LabTestDefinition(
            id = "urine_urobilinogen",
            panelId = TestPanelId.URINE,
            groupHeading = "CHEMICAL EXAMINATION",
            label = "Urobilinogen",
            normalRangeText = "Normal",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Normal", "Increased"),
            abnormalKeywords = listOf("increased", "positive")
        ),
        LabTestDefinition(
            id = "urine_bacteria",
            panelId = TestPanelId.URINE,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "Bacteria",
            normalRangeText = "Nil",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Nil", "Few Seen", "Plenty Seen"),
            abnormalKeywords = listOf("seen", "plenty", "present")
        ),
        LabTestDefinition(
            id = "urine_culture",
            panelId = TestPanelId.URINE,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "Urine Culture & Sensitivity",
            normalRangeText = "No Growth",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("No Growth", "E. coli Grown", "Klebsiella Grown"),
            abnormalKeywords = listOf("grown", "positive")
        ),
        LabTestDefinition(
            id = "urine_microalbumin",
            panelId = TestPanelId.URINE,
            groupHeading = "CHEMICAL EXAMINATION",
            label = "Urine Microalbumin",
            unit = "mg/L",
            normalRangeText = "0 - 30 mg/L",
            min = 0.0,
            max = 30.0
        ),

        // 8B. STOOL ROUTINE & MICROSCOPY
        LabTestDefinition(
            id = "stool_colour",
            panelId = TestPanelId.STOOL_SEMEN,
            groupHeading = "STOOL ROUTINE & MICROSCOPY",
            label = "Stool Colour",
            normalRangeText = "Yellowish Brown",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Yellowish Brown", "Brown", "Greenish", "Blackish"),
            abnormalKeywords = listOf("blackish", "reddish")
        ),
        LabTestDefinition(
            id = "stool_consistency",
            panelId = TestPanelId.STOOL_SEMEN,
            groupHeading = "STOOL ROUTINE & MICROSCOPY",
            label = "Consistency",
            normalRangeText = "Semi-Solid",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Semi-Solid", "Formed", "Loose", "Watery"),
            abnormalKeywords = listOf("watery", "loose")
        ),
        LabTestDefinition(
            id = "stool_mucus",
            panelId = TestPanelId.STOOL_SEMEN,
            groupHeading = "STOOL ROUTINE & MICROSCOPY",
            label = "Mucus",
            normalRangeText = "Absent",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Absent", "Present"),
            abnormalKeywords = listOf("present")
        ),
        LabTestDefinition(
            id = "stool_occult_blood",
            panelId = TestPanelId.STOOL_SEMEN,
            groupHeading = "STOOL ROUTINE & MICROSCOPY",
            label = "Occult Blood",
            normalRangeText = "Negative",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive"),
            abnormalKeywords = listOf("positive")
        ),
        LabTestDefinition(
            id = "stool_reducing_sub",
            panelId = TestPanelId.STOOL_SEMEN,
            groupHeading = "STOOL ROUTINE & MICROSCOPY",
            label = "Reducing Substances",
            normalRangeText = "Negative",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive"),
            abnormalKeywords = listOf("positive")
        ),
        LabTestDefinition(
            id = "stool_pus_cells",
            panelId = TestPanelId.STOOL_SEMEN,
            groupHeading = "STOOL ROUTINE & MICROSCOPY",
            label = "Stool Pus Cells",
            unit = "/hpf",
            normalRangeText = "0 - 2 /hpf",
            min = 0.0,
            max = 2.0
        ),
        LabTestDefinition(
            id = "stool_rbc",
            panelId = TestPanelId.STOOL_SEMEN,
            groupHeading = "STOOL ROUTINE & MICROSCOPY",
            label = "Stool RBCs",
            unit = "/hpf",
            normalRangeText = "0 - 1 /hpf",
            min = 0.0,
            max = 1.0
        ),
        LabTestDefinition(
            id = "stool_ova_cyst",
            panelId = TestPanelId.STOOL_SEMEN,
            groupHeading = "STOOL ROUTINE & MICROSCOPY",
            label = "Ova / Cyst",
            normalRangeText = "Not Seen",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Not Seen", "E. histolytica Seen", "Giardia Seen"),
            abnormalKeywords = listOf("histolytica", "giardia", "positive")
        ),

        // 8C. SEMEN ANALYSIS (WHO 6th Edition Descriptive Template)
        LabTestDefinition(
            id = "semen_abstinence",
            panelId = TestPanelId.SEMEN,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Period of Abstinence",
            normalRangeText = "2 - 7 Days",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("2 Days", "3 Days", "4 Days", "5 Days")
        ),
        LabTestDefinition(
            id = "semen_collection_mode",
            panelId = TestPanelId.SEMEN,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Mode of Collection",
            normalRangeText = "Masturbation",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Masturbation", "Coitus Interruptus")
        ),
        LabTestDefinition(
            id = "semen_colour",
            panelId = TestPanelId.SEMEN,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Colour / Appearance",
            normalRangeText = "Greyish White",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Greyish White", "Opalescent White", "Yellowish", "Translucent White"),
            abnormalKeywords = listOf("reddish", "brownish", "yellowish")
        ),
        LabTestDefinition(
            id = "semen_viscosity",
            panelId = TestPanelId.SEMEN,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Viscosity",
            normalRangeText = "Normal",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Normal", "Slightly Increased", "Viscous", "Thin"),
            abnormalKeywords = listOf("viscous")
        ),
        LabTestDefinition(
            id = "semen_volume",
            panelId = TestPanelId.SEMEN,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Semen Volume",
            unit = "ml",
            normalRangeText = "1.5 - 5.0 ml",
            min = 1.5,
            max = 5.0
        ),
        LabTestDefinition(
            id = "semen_ph",
            panelId = TestPanelId.SEMEN,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Semen pH",
            unit = "",
            normalRangeText = "7.2 - 8.0",
            min = 7.2,
            max = 8.0
        ),
        LabTestDefinition(
            id = "semen_liquefaction",
            panelId = TestPanelId.SEMEN,
            groupHeading = "PHYSICAL EXAMINATION",
            label = "Liquefaction Time",
            unit = "min",
            normalRangeText = "15 - 30 min",
            min = 15.0,
            max = 30.0
        ),
        LabTestDefinition(
            id = "semen_count",
            panelId = TestPanelId.SEMEN,
            groupHeading = "SPERM COUNT & MOTILITY",
            label = "Sperm Count",
            unit = "mill/ml",
            normalRangeText = "15 - 150 mill/ml",
            min = 15.0,
            max = 150.0
        ),
        LabTestDefinition(
            id = "semen_motility",
            panelId = TestPanelId.SEMEN,
            groupHeading = "SPERM COUNT & MOTILITY",
            label = "Total Motility",
            unit = "%",
            normalRangeText = "40 - 100 %",
            min = 40.0,
            max = 100.0
        ),
        LabTestDefinition(
            id = "semen_prog_motility",
            panelId = TestPanelId.SEMEN,
            groupHeading = "SPERM COUNT & MOTILITY",
            label = "Progressive Motility (PR)",
            unit = "%",
            normalRangeText = "32 - 100 %",
            min = 32.0,
            max = 100.0
        ),
        LabTestDefinition(
            id = "semen_non_prog",
            panelId = TestPanelId.SEMEN,
            groupHeading = "SPERM COUNT & MOTILITY",
            label = "Non-Progressive Motility (NP)",
            unit = "%",
            normalRangeText = "0 - 30 %",
            min = 0.0,
            max = 30.0
        ),
        LabTestDefinition(
            id = "semen_immotile",
            panelId = TestPanelId.SEMEN,
            groupHeading = "SPERM COUNT & MOTILITY",
            label = "Immotile Sperms (IM)",
            unit = "%",
            normalRangeText = "0 - 60 %",
            min = 0.0,
            max = 60.0
        ),
        LabTestDefinition(
            id = "semen_vitality",
            panelId = TestPanelId.SEMEN,
            groupHeading = "SPERM COUNT & MOTILITY",
            label = "Sperm Vitality",
            unit = "%",
            normalRangeText = "58 - 100 %",
            min = 58.0,
            max = 100.0
        ),
        LabTestDefinition(
            id = "semen_morphology",
            panelId = TestPanelId.SEMEN,
            groupHeading = "SPERM COUNT & MOTILITY",
            label = "Normal Morphology",
            unit = "%",
            normalRangeText = "4 - 100 %",
            min = 4.0,
            max = 100.0
        ),
        LabTestDefinition(
            id = "semen_pus_cells",
            panelId = TestPanelId.SEMEN,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "Pus Cells (Leucocytes)",
            unit = "/hpf",
            normalRangeText = "0 - 5 /hpf",
            min = 0.0,
            max = 5.0
        ),
        LabTestDefinition(
            id = "semen_rbc",
            panelId = TestPanelId.SEMEN,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "Red Blood Cells (RBC)",
            normalRangeText = "Nil",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Nil", "Occasional", "2 - 4 /hpf"),
            abnormalKeywords = listOf("2 - 4", "plenty", "present")
        ),
        LabTestDefinition(
            id = "semen_epi_cells",
            panelId = TestPanelId.SEMEN,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "Epithelial Cells",
            normalRangeText = "0 - 2 /hpf",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Nil", "1 - 2", "2 - 4")
        ),
        LabTestDefinition(
            id = "semen_agglutination",
            panelId = TestPanelId.SEMEN,
            groupHeading = "MICROSCOPIC EXAMINATION",
            label = "Sperm Agglutination",
            normalRangeText = "Absent",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Absent", "Mild (+)", "Moderate (++)"),
            abnormalKeywords = listOf("mild", "moderate", "present")
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.SEMEN_IMPRESSION,
            panelId = TestPanelId.SEMEN,
            groupHeading = "CLINICAL IMPRESSION",
            label = "Clinical Impression",
            normalRangeText = "Normozoospermia",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = ClinicalTemplatesCatalog.SEMEN_IMPRESSION_OPTIONS
        ),

        // 9. BLOOD GROUP
        LabTestDefinition(
            id = "blood_group",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "BLOOD GROUP",
            label = "Blood Group (ABO)",
            normalRangeText = "-",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("O", "A", "B", "AB")
        ),
        LabTestDefinition(
            id = "rh_factor",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "BLOOD GROUP",
            label = "Rh Factor",
            normalRangeText = "-",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Positive", "Negative")
        ),

        // 10. ESR (Westergren)
        LabTestDefinition(
            id = "esr_1hr",
            panelId = TestPanelId.ESR,
            groupHeading = "ESR (WESTERGREN)",
            label = "1st Hour ESR",
            unit = "mm/1st hr",
            normalRangeText = "0 - 15 mm/1st hr",
            min = 0.0,
            max = 15.0
        ),
        LabTestDefinition(
            id = "esr_2hr",
            panelId = TestPanelId.ESR,
            groupHeading = "ESR (WESTERGREN)",
            label = "2nd Hour ESR",
            unit = "mm/2nd hr",
            normalRangeText = "0 - 30 mm/2nd hr",
            min = 0.0,
            max = 30.0
        ),
        LabTestDefinition(
            id = "esr_avg",
            panelId = TestPanelId.ESR,
            groupHeading = "ESR (WESTERGREN)",
            label = "Average ESR",
            unit = "mm/hr",
            normalRangeText = "0 - 20 mm/hr",
            min = 0.0,
            max = 20.0,
            autoHint = "Auto: (1st + 2nd) / 2"
        ),
        LabTestDefinition(
            id = "g6pd",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "SPECIAL HAEMATOLOGY",
            label = "G6PD Screening",
            normalRangeText = "Normal",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Normal", "Deficient"),
            abnormalKeywords = listOf("deficient", "abnormal")
        ),
        LabTestDefinition(
            id = "sickling_test",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "SPECIAL HAEMATOLOGY",
            label = "Sickling Test",
            normalRangeText = "Negative",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive"),
            abnormalKeywords = listOf("positive")
        ),
        LabTestDefinition(
            id = "coombs_direct",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "SPECIAL HAEMATOLOGY",
            label = "Direct Coombs Test (DCT)",
            normalRangeText = "Negative",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive"),
            abnormalKeywords = listOf("positive")
        ),
        LabTestDefinition(
            id = "coombs_indirect",
            panelId = TestPanelId.HAEM_COAG,
            groupHeading = "SPECIAL HAEMATOLOGY",
            label = "Indirect Coombs Test (ICT)",
            normalRangeText = "Negative",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive"),
            abnormalKeywords = listOf("positive")
        ),

        // 10. COAGULATION PROFILE (PT / INR / BT / CT / aPTT)
        LabTestDefinition(
            id = "bleeding_time",
            panelId = TestPanelId.COAGULATION,
            groupHeading = "COAGULATION PROFILE",
            label = "Bleeding Time (BT)",
            unit = "min",
            normalRangeText = "1 - 5 min",
            min = 1.0,
            max = 5.0
        ),
        LabTestDefinition(
            id = "clotting_time",
            panelId = TestPanelId.COAGULATION,
            groupHeading = "COAGULATION PROFILE",
            label = "Clotting Time (CT)",
            unit = "min",
            normalRangeText = "4 - 10 min",
            min = 4.0,
            max = 10.0
        ),
        LabTestDefinition(
            id = "pt_sec",
            panelId = TestPanelId.COAGULATION,
            groupHeading = "COAGULATION PROFILE",
            label = "Prothrombin Time (PT)",
            unit = "sec",
            normalRangeText = "11 - 15 sec",
            min = 11.0,
            max = 15.0
        ),
        LabTestDefinition(
            id = "inr",
            panelId = TestPanelId.COAGULATION,
            groupHeading = "COAGULATION PROFILE",
            label = "INR",
            unit = "",
            normalRangeText = "0.8 - 1.2",
            min = 0.8,
            max = 1.2
        ),
        LabTestDefinition(
            id = "aptt",
            panelId = TestPanelId.COAGULATION,
            groupHeading = "COAGULATION PROFILE",
            label = "aPTT",
            unit = "sec",
            normalRangeText = "25 - 36 sec",
            min = 25.0,
            max = 36.0
        ),
        LabTestDefinition(
            id = "fibrinogen",
            panelId = TestPanelId.COAGULATION,
            groupHeading = "COAGULATION PROFILE",
            label = "Serum Fibrinogen",
            unit = "mg/dl",
            normalRangeText = "200 - 400 mg/dl",
            min = 200.0,
            max = 400.0
        ),

        // 11. SPUTUM / TB / CULTURE & MICROBIOLOGY
        LabTestDefinition(
            id = "sputum_afb",
            panelId = TestPanelId.SPUTUM_CULTURE,
            groupHeading = "TB SCREENING",
            label = "Sputum for AFB (ZN Stain)",
            normalRangeText = "Not Seen (Negative)",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Not Seen (Negative)", "AFB Seen (Positive)"),
            abnormalKeywords = listOf("positive", "afb seen")
        ),
        LabTestDefinition(
            id = "mantoux",
            panelId = TestPanelId.SPUTUM_CULTURE,
            groupHeading = "TB SCREENING",
            label = "Mantoux / Tuberculin Test",
            normalRangeText = "Negative (<10 mm)",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Negative", "Positive (>10 mm)"),
            abnormalKeywords = listOf("positive")
        ),
        LabTestDefinition(
            id = "tb_gold",
            panelId = TestPanelId.SPUTUM_CULTURE,
            groupHeading = "TB SCREENING",
            label = "TB Gold / GeneXpert (CBNAAT)",
            normalRangeText = "Not Detected",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Not Detected", "MTB Detected"),
            abnormalKeywords = listOf("detected", "positive")
        ),
        LabTestDefinition(
            id = "gram_stain",
            panelId = TestPanelId.SPUTUM_CULTURE,
            groupHeading = "CULTURE & STAINING",
            label = "Gram Stain",
            normalRangeText = "No Organism Seen",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("No Organism Seen", "Gram +ve Cocci Seen", "Gram -ve Bacilli Seen"),
            abnormalKeywords = listOf("cocci", "bacilli", "positive")
        ),
        LabTestDefinition(
            id = "pus_culture",
            panelId = TestPanelId.SPUTUM_CULTURE,
            groupHeading = "CULTURE & STAINING",
            label = "Pus / Swab Culture & Sensitivity",
            normalRangeText = "No Growth",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("No Growth", "Staph. aureus Grown", "Pseudomonas Grown"),
            abnormalKeywords = listOf("grown", "positive")
        ),
        LabTestDefinition(
            id = "blood_culture",
            panelId = TestPanelId.SPUTUM_CULTURE,
            groupHeading = "CULTURE & STAINING",
            label = "Blood Culture & Sensitivity",
            normalRangeText = "No Growth after 48 hrs",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("No Growth after 48 hrs", "Growth Seen"),
            abnormalKeywords = listOf("growth seen", "positive")
        ),
        LabTestDefinition(
            id = "throat_swab",
            panelId = TestPanelId.SPUTUM_CULTURE,
            groupHeading = "CULTURE & STAINING",
            label = "Throat Swab Culture",
            normalRangeText = "Normal Flora",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Normal Flora", "Streptococcus Grown"),
            abnormalKeywords = listOf("grown", "positive")
        ),

        // 11B. CULTURE & SENSITIVITY (BACTERIOLOGY + ANTIBIOTIC S/I/R TEMPLATE)
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.CS_SPECIMEN,
            panelId = TestPanelId.CULTURE_SENSITIVITY,
            groupHeading = "CULTURE & SENSITIVITY",
            label = "Specimen",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = ClinicalTemplatesCatalog.CULTURE_SPECIMENS
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.CS_RESULT,
            panelId = TestPanelId.CULTURE_SENSITIVITY,
            groupHeading = "CULTURE & SENSITIVITY",
            label = "Culture Result",
            normalRangeText = "No Growth",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = ClinicalTemplatesCatalog.CULTURE_RESULTS,
            abnormalKeywords = listOf("significant", "heavy", "moderate", "scanty")
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.CS_ORGANISM,
            panelId = TestPanelId.CULTURE_SENSITIVITY,
            groupHeading = "CULTURE & SENSITIVITY",
            label = "Organism Isolated",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = ClinicalTemplatesCatalog.CULTURE_ORGANISMS
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.CS_COLONY,
            panelId = TestPanelId.CULTURE_SENSITIVITY,
            groupHeading = "CULTURE & SENSITIVITY",
            label = "Colony Count / Smear",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = ClinicalTemplatesCatalog.CULTURE_COLONIES
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.CS_INCUBATION,
            panelId = TestPanelId.CULTURE_SENSITIVITY,
            groupHeading = "CULTURE & SENSITIVITY",
            label = "Incubation",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = ClinicalTemplatesCatalog.CULTURE_INCUBATIONS
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.CS_METHOD,
            panelId = TestPanelId.CULTURE_SENSITIVITY,
            groupHeading = "CULTURE & SENSITIVITY",
            label = "Sensitivity Method",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = listOf("Kirby-Bauer Disc Diffusion", "Automated MIC (VITEK)")
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.CS_INTERPRETATION,
            panelId = TestPanelId.CULTURE_SENSITIVITY,
            groupHeading = "CULTURE & SENSITIVITY",
            label = "Interpretation",
            inputKind = LabInputKind.QUALITATIVE
        ),

        // 11C. HISTOPATHOLOGY / CYTOLOGY (DESCRIPTIVE NARRATIVE TEMPLATE)
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.HISTO_TYPE,
            panelId = TestPanelId.HISTOPATHOLOGY,
            groupHeading = "HISTOPATHOLOGY / CYTOLOGY",
            label = "Study Type",
            inputKind = LabInputKind.QUALITATIVE,
            quickOptions = ClinicalTemplatesCatalog.HISTO_STUDY_TYPES
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.HISTO_SPECIMEN,
            panelId = TestPanelId.HISTOPATHOLOGY,
            groupHeading = "HISTOPATHOLOGY / CYTOLOGY",
            label = "Specimen / Site",
            inputKind = LabInputKind.QUALITATIVE
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.HISTO_CLINICAL,
            panelId = TestPanelId.HISTOPATHOLOGY,
            groupHeading = "HISTOPATHOLOGY / CYTOLOGY",
            label = "Clinical History",
            inputKind = LabInputKind.QUALITATIVE
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.HISTO_GROSS,
            panelId = TestPanelId.HISTOPATHOLOGY,
            groupHeading = "HISTOPATHOLOGY / CYTOLOGY",
            label = "Gross Examination",
            inputKind = LabInputKind.QUALITATIVE
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.HISTO_MICROSCOPY,
            panelId = TestPanelId.HISTOPATHOLOGY,
            groupHeading = "HISTOPATHOLOGY / CYTOLOGY",
            label = "Microscopic Examination",
            inputKind = LabInputKind.QUALITATIVE
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.HISTO_IMPRESSION,
            panelId = TestPanelId.HISTOPATHOLOGY,
            groupHeading = "HISTOPATHOLOGY / CYTOLOGY",
            label = "Final Impression / Diagnosis",
            inputKind = LabInputKind.QUALITATIVE
        ),
        LabTestDefinition(
            id = ClinicalTemplatesCatalog.HISTO_ADVICE,
            panelId = TestPanelId.HISTOPATHOLOGY,
            groupHeading = "HISTOPATHOLOGY / CYTOLOGY",
            label = "Advice / Clinical Correlation",
            inputKind = LabInputKind.QUALITATIVE
        ),

        // 12. TUMOR MARKERS
        LabTestDefinition(
            id = "psa_total",
            panelId = TestPanelId.TUMOR_MARKERS,
            groupHeading = "TUMOR MARKERS",
            label = "Total PSA",
            unit = "ng/ml",
            normalRangeText = "0.0 - 4.0 ng/ml",
            min = 0.0,
            max = 4.0
        ),
        LabTestDefinition(
            id = "free_psa",
            panelId = TestPanelId.TUMOR_MARKERS,
            groupHeading = "TUMOR MARKERS",
            label = "Free PSA",
            unit = "ng/ml",
            normalRangeText = "0.0 - 1.0 ng/ml",
            min = 0.0,
            max = 1.0
        ),
        LabTestDefinition(
            id = "ca_125",
            panelId = TestPanelId.TUMOR_MARKERS,
            groupHeading = "TUMOR MARKERS",
            label = "CA-125 (Ovarian Marker)",
            unit = "U/ml",
            normalRangeText = "0 - 35 U/ml",
            min = 0.0,
            max = 35.0
        ),
        LabTestDefinition(
            id = "cea",
            panelId = TestPanelId.TUMOR_MARKERS,
            groupHeading = "TUMOR MARKERS",
            label = "CEA (Carcinoembryonic Ag)",
            unit = "ng/ml",
            normalRangeText = "0.0 - 5.0 ng/ml",
            min = 0.0,
            max = 5.0
        ),
        LabTestDefinition(
            id = "afp",
            panelId = TestPanelId.TUMOR_MARKERS,
            groupHeading = "TUMOR MARKERS",
            label = "AFP (Alpha-Fetoprotein)",
            unit = "ng/ml",
            normalRangeText = "0.0 - 10.0 ng/ml",
            min = 0.0,
            max = 10.0
        ),
        LabTestDefinition(
            id = "ca_19_9",
            panelId = TestPanelId.TUMOR_MARKERS,
            groupHeading = "TUMOR MARKERS",
            label = "CA 19-9",
            unit = "U/ml",
            normalRangeText = "0 - 37 U/ml",
            min = 0.0,
            max = 37.0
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

    fun evaluateRow(
        def: LabTestDefinition,
        rawValue: String,
        sex: String = "Male",
        age: String = ""
    ): EvaluatedTestRow {
        val resolvedDef = LabReferenceRanges.resolveDefinition(def, sex, age)
        val trimmed = rawValue.trim()
        val flag = if (resolvedDef.inputKind == LabInputKind.NUMERIC && resolvedDef.min != null && resolvedDef.max != null) {
            evaluateFlag(trimmed, resolvedDef.min, resolvedDef.max)
        } else {
            ValueFlag.NORMAL
        }
        val qualAbnormal = resolvedDef.inputKind == LabInputKind.QUALITATIVE &&
            trimmed.isNotEmpty() &&
            resolvedDef.abnormalKeywords.any { kw ->
                val lower = trimmed.lowercase(Locale.ROOT)
                when (kw) {
                    "positive" -> lower.contains("positive")
                    "reactive" -> lower.contains("reactive") && !lower.contains("non-reactive") && !lower.contains("non reactive")
                    else -> lower.contains(kw)
                }
            }
        return EvaluatedTestRow(
            definition = resolvedDef,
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

        // LFT & standalone SGPT/SGOT auto-calculations
        if (changedId == null || changedId == "sgot" || changedId == "sgpt") {
            val sgot = mutable["sgot"]?.toDoubleOrNull()
            val sgpt = mutable["sgpt"]?.toDoubleOrNull()
            if (sgot != null && sgpt != null && sgpt > 0.0) {
                mutable["sgot_sgpt_ratio"] = String.format(Locale.US, "%.2f", sgot / sgpt)
            }
        }
        if (changedId == null || changedId == "sgot_only" || changedId == "sgpt_only") {
            val sgot = mutable["sgot_only"]?.toDoubleOrNull()
            val sgpt = mutable["sgpt_only"]?.toDoubleOrNull()
            if (sgot != null && sgpt != null && sgpt > 0.0) {
                mutable["sgot_sgpt_ratio_only"] = String.format(Locale.US, "%.2f", sgot / sgpt)
            }
        }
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

        // Sugar HbA1c -> Estimated Avg Glucose (eAG)
        if (changedId == null || changedId == "hba1c") {
            val a1c = mutable["hba1c"]?.toDoubleOrNull()
            if (a1c != null && a1c > 2.0) {
                val eag = (28.7 * a1c - 46.7).coerceAtLeast(0.0).roundToInt()
                mutable["avg_blood_glucose"] = eag.toString()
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
                    if (hdl > 0.0) {
                        mutable["ldl_hdl_ratio"] = String.format(Locale.US, "%.2f", ldl / hdl)
                    }
                }
            }
            if (total != null && hdl != null && hdl > 0.0) {
                mutable["non_hdl"] = String.format(Locale.US, "%.1f", (total - hdl).coerceAtLeast(0.0))
                mutable["chol_hdl_ratio"] = String.format(Locale.US, "%.2f", total / hdl)
            }
        }

        // Iron Transferrin Saturation auto-calculation
        if (changedId == null || changedId == "serum_iron" || changedId == "tibc") {
            val iron = mutable["serum_iron"]?.toDoubleOrNull()
            val tibc = mutable["tibc"]?.toDoubleOrNull()
            if (iron != null && tibc != null && tibc > 0.0) {
                mutable["transferrin_sat"] = String.format(Locale.US, "%.1f", (iron / tibc) * 100.0)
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
        if (panelId == TestPanelId.CULTURE_SENSITIVITY) {
            return ClinicalTemplatesCatalog.CULTURE_ALL_KEYS.count { key ->
                input.valueOf(key).isNotBlank()
            }
        }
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
        val standardFlags = LabTestCatalog.allTests.count { def ->
            val v = input.valueOf(def.id)
            v.isNotBlank() && evaluateRow(def, v, input.sex, input.age).highlightRed
        }
        val customFlags = input.customTests.count { it.highlightRed }
        return standardFlags + customFlags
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
        TestPanelId.SGPT_SGOT -> mapOf(
            "sgpt_only" to "38",
            "sgot_only" to "34",
            "sgot_sgpt_ratio_only" to "0.89"
        )
        TestPanelId.KFT -> mapOf(
            "urea" to "28",
            "bun" to "13.1",
            "creatinine" to "0.9",
            "uric_acid" to "5.4"
        )
        TestPanelId.ELECTROLYTES -> mapOf(
            "sodium" to "139",
            "potassium" to "4.2",
            "chloride" to "102",
            "calcium" to "9.4"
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
        TestPanelId.HORMONES -> mapOf(
            "prolactin" to "12.4",
            "lh" to "5.8",
            "fsh" to "6.2"
        )
        TestPanelId.PREGNANCY -> mapOf(
            "upt" to "POSITIVE",
            "beta_hcg" to "1250"
        )
        TestPanelId.FEVER_SEROLOGY -> mapOf(
            "malaria_mp" to "NEGATIVE",
            "dengue_ns1" to "NEGATIVE"
        )
        TestPanelId.VIRAL_SEROLOGY -> mapOf(
            "hiv" to "Non-Reactive",
            "hbsag" to "Non-Reactive",
            "hcv" to "Non-Reactive",
            "vdrl" to "Non-Reactive"
        )
        TestPanelId.ARTHRITIS -> mapOf(
            "crp" to "3.2",
            "ra_factor" to "Negative",
            "aso_titre" to "110"
        )
        TestPanelId.WIDAL -> mapOf(
            "widal_result" to "POSITIVE",
            "widal_o" to "1:320",
            "widal_h" to "1:80",
            "widal_ah" to "NEGATIVE",
            "widal_bh" to "NEGATIVE",
            ClinicalTemplatesCatalog.WIDAL_METHOD to "Slide Agglutination Method",
            ClinicalTemplatesCatalog.WIDAL_IMPRESSION to "Significant agglutinin titre (>= 1:80) detected against S. Typhi O & H antigens. Suggestive of Enteric Fever (Typhoid). Correlate clinically."
        )
        TestPanelId.VIT_CARDIAC -> mapOf(
            "vit_d" to "34.5",
            "vit_b12" to "420",
            "serum_iron" to "98",
            "tibc" to "320",
            "transferrin_sat" to "30.6"
        )
        TestPanelId.CARDIAC -> mapOf(
            "troponin_i" to "NEGATIVE",
            "cpk_mb" to "16",
            "amylase" to "64",
            "lipase" to "32"
        )
        TestPanelId.STOOL_SEMEN -> mapOf(
            "stool_colour" to "Yellowish Brown",
            "stool_consistency" to "Semi-Solid",
            "stool_mucus" to "Absent",
            "stool_occult_blood" to "Negative",
            "stool_pus_cells" to "1",
            "stool_ova_cyst" to "Not Seen"
        )
        TestPanelId.SEMEN -> ClinicalTemplatesCatalog.SEMEN_PRESETS.first().values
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
            "blood_group" to "O",
            "rh_factor" to "Positive"
        )
        TestPanelId.ESR -> mapOf(
            "esr_1hr" to "12",
            "esr_2hr" to "16",
            "esr_avg" to "14.0"
        )
        TestPanelId.COAGULATION -> mapOf(
            "bleeding_time" to "2.5",
            "clotting_time" to "5.5",
            "pt_sec" to "12.8",
            "inr" to "1.02",
            "aptt" to "29.5"
        )
        TestPanelId.SPUTUM_CULTURE -> mapOf(
            "sputum_afb" to "Not Seen (Negative)",
            "mantoux" to "Negative"
        )
        TestPanelId.CULTURE_SENSITIVITY -> ClinicalTemplatesCatalog.CULTURE_PRESETS[1].values
        TestPanelId.HISTOPATHOLOGY -> ClinicalTemplatesCatalog.HISTO_PRESETS[1].values
        TestPanelId.TUMOR_MARKERS -> mapOf(
            "psa_total" to "1.8",
            "cea" to "2.1"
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

fun extractDaySegment(displayDate: String): String {
    val trimmed = displayDate.trim()
    val slashMatch = Regex("^([0-9]{1,2})[/\\-.]([0-9]{1,2})[/\\-.]([0-9]{4})$").find(trimmed)
    if (slashMatch != null) {
        val day = slashMatch.groupValues[1].toIntOrNull()
        if (day != null && day in 1..31) {
            return day.toString().padStart(2, '0')
        }
    }
    val isoMatch = Regex("^[0-9]{4}-([0-9]{2})-([0-9]{2})$").find(trimmed)
    if (isoMatch != null) {
        return isoMatch.groupValues[2]
    }
    return SimpleDateFormat("dd", Locale.US).format(Date())
}

fun defaultMuPatientCode(dateDisplay: String = todayDateString(), sequence: Int = 1): String {
    val day = extractDaySegment(dateDisplay)
    val seq = sequence.coerceAtLeast(1).toString().padStart(2, '0')
    return "140/$day/MU$seq"
}
