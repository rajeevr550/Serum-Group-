package com.example.pdf

import com.example.model.TestPanelId
import java.util.Locale

/**
 * Instant, offline, medically accurate Hindi (Devanagari) translator for pathology reports
 * and cash receipts. Keeps standard clinical abbreviations in parentheses where doctors
 * expect them while making every heading, test name, result, and note crystal clear in Hindi.
 */
object LabReportHindiTranslator {

    private val panelHeadingsHi: Map<TestPanelId, String> = mapOf(
        TestPanelId.CBC to "**  सम्पूर्ण रक्त गणना जांच रिपोर्ट (CBC)  **",
        TestPanelId.LFT to "**  लिवर कार्य जांच रिपोर्ट (LFT)  **",
        TestPanelId.SGPT_SGOT to "**  एसजीपीटी / एसजीओटी जांच रिपोर्ट (SGPT / SGOT)  **",
        TestPanelId.KFT to "**  किडनी कार्य जांच रिपोर्ट (KFT / RFT)  **",
        TestPanelId.SUGAR to "**  ब्लड शुगर / मधुमेह जांच रिपोर्ट  **",
        TestPanelId.LIPID to "**  लिपिड प्रोफाइल (कोलेस्ट्रॉल) जांच रिपोर्ट  **",
        TestPanelId.THYROID to "**  थायराइड जांच रिपोर्ट (TFT)  **",
        TestPanelId.WIDAL to "**  विडाल जांच रिपोर्ट (टाइफाइड - WIDAL)  **",
        TestPanelId.FEVER_SEROLOGY to "**  बुखार एवं संक्रमण जांच रिपोर्ट (मलेरिया / डेंगू)  **",
        TestPanelId.VIRAL_SEROLOGY to "**  वायरल मार्कर जांच रिपोर्ट (HIV / HBsAg / HCV)  **",
        TestPanelId.ELECTROLYTES to "**  इलेक्ट्रोलाइट्स एवं खनिज जांच रिपोर्ट  **",
        TestPanelId.VIT_CARDIAC to "**  विटामिन एवं आयरन जांच रिपोर्ट  **",
        TestPanelId.CARDIAC to "**  हृदय एवं अग्न्याशय जांच रिपोर्ट  **",
        TestPanelId.HORMONES to "**  हार्मोन एवं प्रजनन जांच रिपोर्ट  **",
        TestPanelId.ARTHRITIS to "**  गठिया एवं सूजन जांच रिपोर्ट (CRP / RA)  **",
        TestPanelId.URINE to "**  पेशाब जांच रिपोर्ट (Urine R/E)  **",
        TestPanelId.PREGNANCY to "**  गर्भावस्था जांच रिपोर्ट (UPT / ANC)  **",
        TestPanelId.STOOL_SEMEN to "**  मल जांच रिपोर्ट (Stool R/E)  **",
        TestPanelId.SEMEN to "**  वीर्य जांच रिपोर्ट (Semen Analysis)  **",
        TestPanelId.HAEM_COAG to "**  रक्त समूह जांच रिपोर्ट (Blood Group)  **",
        TestPanelId.ESR to "**  ईएसआर जांच रिपोर्ट (ESR - Westergren)  **",
        TestPanelId.COAGULATION to "**  रक्त का थक्का जांच रिपोर्ट (PT / INR)  **",
        TestPanelId.SPUTUM_CULTURE to "**  REPORT  ON  THE  BACTERIOLOGY  **",
        TestPanelId.CULTURE_SENSITIVITY to "**  कल्चर एवं एंटीबायोटिक सेंसिटिविटी रिपोर्ट  **",
        TestPanelId.HISTOPATHOLOGY to "**  हिस्टोपैथोलॉजी / साइटोलॉजी रिपोर्ट  **",
        TestPanelId.TUMOR_MARKERS to "**  ट्यूमर मार्कर जांच रिपोर्ट  **"
    )

    private val groupHeadingsHi: Map<String, String> = mapOf(
        "TOTAL COUNT" to "कुल कोशिका गिनती (TOTAL COUNT)",
        "DIFFERENTIAL COUNT  OF  W.B.C" to "श्वेत रक्त कोशिका विवरण (DLC)",
        "DIFFERENTIAL COUNT OF W.B.C" to "श्वेत रक्त कोशिका विवरण (DLC)",
        "OTHER  PARAMETERS" to "अन्य मानदंड (OTHER PARAMETERS)",
        "OTHER PARAMETERS" to "अन्य मानदंड (OTHER PARAMETERS)",
        "ABSOLUTE  COUNT" to "पूर्ण गिनती (ABSOLUTE COUNT)",
        "ABSOLUTE COUNT" to "पूर्ण गिनती (ABSOLUTE COUNT)",
        "EXTENDED CBC INDICES" to "विस्तृत सीबीसी मानदंड",
        "GTT & INSULIN" to "जीटीटी एवं इंसुलिन",
        "LIVER ENZYMES (SGPT / SGOT)" to "लिवर एंजाइम (SGPT / SGOT)",
        "LIVER ENZYMES" to "लिवर एंजाइम (SGPT / SGOT)",
        "BILIRUBIN" to "बिलिरुबिन (पीलिया जांच)",
        "SERUM PROTEINS" to "सीरम प्रोटीन",
        "RENAL PROFILE" to "किडनी प्रोफाइल (RENAL)",
        "SERUM ELECTROLYTES" to "सीरम इलेक्ट्रोलाइट्स",
        "MINERALS" to "खनिज तत्व (MINERALS)",
        "THYROID FUNCTION (TFT)" to "थायराइड प्रोफाइल (TFT)",
        "REPRODUCTIVE HORMONES" to "प्रजनन हार्मोन",
        "FERTILITY & ADRENAL" to "प्रजनन एवं एड्रिनल हार्मोन",
        "PREGNANCY SCREENING" to "गर्भावस्था जांच",
        "FEVER PANEL" to "बुखार जांच पैनल",
        "VIRAL MARKERS" to "वायरल मार्कर",
        "HEPATITIS & TORCH" to "हेपेटाइटिस एवं टॉर्च जांच",
        "INFLAMMATION & ARTHRITIS" to "सूजन एवं गठिया जांच",
        "AUTOIMMUNE & ALLERGY" to "ऑटोइम्यून एवं एलर्जी",
        "VITAMINS" to "विटामिन जांच",
        "IRON STUDIES" to "आयरन प्रोफाइल",
        "CARDIAC MARKERS" to "हृदय मार्कर जांच",
        "PANCREATIC ENZYMES" to "अग्न्याशय एंजाइम",
        "PHYSICAL EXAMINATION" to "भौतिक जांच",
        "CHEMICAL EXAMINATION" to "रासायनिक जांच",
        "MICROSCOPIC EXAMINATION" to "सूक्ष्मदर्शी जांच",
        "STOOL ROUTINE & MICROSCOPY" to "मल सामान्य एवं सूक्ष्मदर्शी जांच",
        "SEMEN ANALYSIS" to "वीर्य विश्लेषण जांच",
        "BLOOD GROUP & ESR" to "रक्त समूह एवं ईएसआर",
        "SPECIAL HAEMATOLOGY" to "विशेष रक्त जांच",
        "COAGULATION PROFILE" to "रक्त का थक्का प्रोफाइल",
        "TB SCREENING" to "टीबी जांच (TB SCREENING)",
        "CULTURE & STAINING" to "कल्चर एवं स्टेनिंग जांच",
        "TUMOR MARKERS" to "ट्यूमर मार्कर"
    )

    private val testNamesHi: Map<String, String> = mapOf(
        // CBC
        "hb" to "हीमोग्लोबिन (Hemoglobin)",
        "hb_pct" to "हीमोग्लोबिन % (Hb %)",
        "plt" to "प्लेटलेट्स (Platelets)",
        "rbc" to "लाल रक्त कण (RBC)",
        "wbc" to "श्वेत रक्त कण (WBC)",
        "neut" to "न्यूट्रोफिल (Neutrophil)",
        "lymph" to "लिम्फोसाइट (Lymphocyte)",
        "eos" to "इओसिनोफिल (Eosinophil)",
        "mono" to "मोनोसाइट (Monocyte)",
        "baso" to "बेसोफिल (Basophils)",
        "hct" to "एचसीटी / पीसीवी (HCT/PCV)",
        "mcv" to "एमसीवी (MCV)",
        "mch" to "एमसीएच (MCH)",
        "mchc" to "एमसीएचसी (MCHC)",
        "abs_neut" to "पूर्ण न्यूट्रोफिल",
        "abs_lymph" to "पूर्ण लिम्फोसाइट",
        "abs_mono" to "पूर्ण मोनोसाइट",
        "abs_eos" to "पूर्ण इओसिनोफिल",
        "abs_baso" to "पूर्ण बेसोफिल",
        "rdw_cv" to "आरडीडब्ल्यू-सीवी (RDW-CV)",
        "mpv" to "एमपीवी (MPV)",
        "retic_count" to "रेटिकुलोसाइट काउंट",
        "aec" to "एईसी (AEC)",
        "peripheral_smear" to "पेरिफेरल ब्लड स्मीयर",
        // Sugar
        "fbs" to "खाली पेट शुगर (FBS)",
        "ppbs" to "खाने के बाद शुगर (PPBS)",
        "rbs" to "रैंडम ब्लड शुगर (RBS)",
        "hba1c" to "एचबीए1सी (3 माह की शुगर)",
        "avg_blood_glucose" to "औसत ब्लड ग्लूकोज (eAG)",
        "ogtt_1hr" to "ओजीटीटी 1 घंटा (OGTT 1 Hr)",
        "ogtt_2hr" to "ओजीटीटी 2 घंटा (OGTT 2 Hr)",
        "fasting_insulin" to "फास्टिंग इंसुलिन",
        // LFT & SGPT/SGOT
        "sgpt" to "एसजीपीटी (SGPT / ALT)",
        "sgot" to "एसजीओटी (SGOT / AST)",
        "sgot_sgpt_ratio" to "एसजीओटी / एसजीपीटी अनुपात",
        "alp" to "अल्कलाइन फॉस्फेटेज (ALP)",
        "ggt" to "जीजीटी (GGT)",
        "bili_total" to "कुल बिलिरुबिन (Total)",
        "bili_direct" to "डायरेक्ट बिलिरुबिन",
        "bili_indirect" to "इनडायरेक्ट बिलिरुबिन",
        "total_protein" to "कुल प्रोटीन",
        "albumin" to "एल्ब्यूमिन (Albumin)",
        "globulin" to "ग्लोब्युलिन (Globulin)",
        "ag_ratio" to "ए / जी अनुपात",
        "sgpt_only" to "एसजीपीटी (SGPT / ALT)",
        "sgot_only" to "एसजीओटी (SGOT / AST)",
        "sgot_sgpt_ratio_only" to "एसजीओटी / एसजीपीटी अनुपात",
        // KFT
        "urea" to "ब्लड यूरिया (Blood Urea)",
        "bun" to "ब्लड यूरिया नाइट्रोजन (BUN)",
        "creatinine" to "सीरम क्रिएटिनिन",
        "uric_acid" to "सीरम यूरिक एसिड",
        "egfr" to "ईजीएफआर (किडनी क्षमता)",
        // Electrolytes
        "sodium" to "सीरम सोडियम (Na+)",
        "potassium" to "सीरम पोटैशियम (K+)",
        "chloride" to "सीरम क्लोराइड (Cl-)",
        "bicarbonate" to "सीरम बाइकार्बोनेट (HCO3)",
        "calcium" to "सीरम कैल्शियम (कुल)",
        "ionized_calcium" to "आयोनाइज्ड कैल्शियम",
        "phosphorus" to "सीरम फॉस्फोरस",
        "magnesium" to "सीरम मैग्नीशियम",
        // Lipid
        "chol_total" to "कुल कोलेस्ट्रॉल",
        "triglycerides" to "ट्राइग्लिसराइड्स",
        "hdl" to "एचडीएल (अच्छा कोलेस्ट्रॉल)",
        "vldl" to "वीएलडीएल कोलेस्ट्रॉल",
        "ldl" to "एलडीएल (खराब कोलेस्ट्रॉल)",
        "non_hdl" to "नॉन-एचडीएल कोलेस्ट्रॉल",
        "chol_hdl_ratio" to "कुल कोलेस्ट्रॉल / HDL अनुपात",
        "ldl_hdl_ratio" to "LDL / HDL अनुपात",
        // Thyroid
        "t3" to "टी3 (T3)",
        "t4" to "टी4 (T4)",
        "tsh" to "टीएसएच (TSH)",
        "ft3" to "फ्री टी3 (FT3)",
        "ft4" to "फ्री टी4 (FT4)",
        "anti_tpo" to "एंटी-टीपीओ एंटीबॉडी",
        // Hormones
        "prolactin" to "सीरम प्रोलैक्टिन",
        "lh" to "एलएच हार्मोन (LH)",
        "fsh" to "एफएसएच हार्मोन (FSH)",
        "estradiol" to "एस्ट्राडियोल (E2)",
        "progesterone" to "सीरम प्रोजेस्टेरोन",
        "testosterone" to "कुल टेस्टोस्टेरोन",
        "amh" to "एएमएच हार्मोन (AMH)",
        "cortisol" to "सीरम कोर्टिसोल",
        // Pregnancy
        "upt" to "पेशाब गर्भावस्था जांच (UPT)",
        "beta_hcg" to "सीरम बीटा-एचसीजी",
        "hcg_qualitative" to "सीरम एचसीजी (कार्ड टेस्ट)",
        // Fever
        "malaria_mp" to "मलेरिया एंटीजन जांच (Rapid)",
        "malaria_slide" to "मलेरिया परजीवी (स्लाइड)",
        "dengue_ns1" to "डेंगू NS1 एंटीजन",
        "dengue_igm_igg" to "डेंगू IgG / IgM",
        "typhidot" to "टाइफीडॉट (IgM / IgG)",
        "chikungunya" to "चिकनगुनिया IgM",
        "scrub_typhus" to "स्क्रब टाइफस एंटीबॉडी",
        "leptospira" to "लेप्टोस्पायरा IgM",
        // Widal
        "widal_result" to "विडाल जांच (WIDAL TEST)",
        "widal_o" to "एस. टाइफी  \" O \"",
        "widal_h" to "एस. टाइफी  \" H \"",
        "widal_ah" to "एस. पैरा टाइफी  \" A H \"",
        "widal_bh" to "एस. पैरा टाइफी  \" B H \"",
        // Viral
        "hiv" to "एचआईवी I & II (HIV)",
        "hbsag" to "हेपेटाइटिस बी (HBsAg)",
        "hcv" to "हेपेटाइटिस सी (Anti-HCV)",
        "vdrl" to "वीडीआरएल / सिफलिस",
        "hav_igm" to "हेपेटाइटिस ए (HAV IgM)",
        "hev_igm" to "हेपेटाइटिस ई (HEV IgM)",
        "torch_igm" to "टॉर्च पैनल (TORCH IgM)",
        // Arthritis
        "crp" to "सीआरपी (CRP)",
        "hs_crp" to "एचएस-सीआरपी (hs-CRP)",
        "ra_factor" to "गठिया जांच (RA Factor)",
        "anti_ccp" to "एंटी-सीसीपी एंटीबॉडी",
        "aso_titre" to "एएसओ टाइटर (ASO)",
        "ana" to "एएनए जांच (ANA)",
        "ige_total" to "कुल आईजीई (एलर्जी जांच)",
        "pth" to "पैराथायराइड हार्मोन (PTH)",
        // Vitamins & Iron
        "vit_d" to "विटामिन डी (25-OH)",
        "vit_b12" to "विटामिन बी12",
        "folate" to "फोलिक एसिड (Folate)",
        "serum_iron" to "सीरम आयरन",
        "tibc" to "टीआईबीसी (TIBC)",
        "ferritin" to "सीरम फेरिटिन",
        "transferrin_sat" to "ट्रांसफरिन सैचुरेशन",
        // Cardiac & Pancreas
        "troponin_i" to "ट्रोपोनिन-I (रैपिड)",
        "troponin_t" to "ट्रोपोनिन-T (hs-cTnT)",
        "cpk_mb" to "सीपीके-एमबी (CPK-MB)",
        "cpk_total" to "सीपीके कुल (CPK Total)",
        "ldh" to "सीरम एलडीएच (LDH)",
        "nt_probnp" to "एनटी-प्रोबीएनपी (NT-proBNP)",
        "homocysteine" to "सीरम होमोसिस्टीन",
        "d_dimer" to "डी-डाइमर (D-Dimer)",
        "amylase" to "सीरम एमाइलेज",
        "lipase" to "सीरम लाइपेज",
        // Urine
        "urine_colour" to "रंग (Colour)",
        "urine_appearance" to "दिखावट (Appearance)",
        "urine_sp_gravity" to "विशिष्ट गुरुत्व (Sp. Gravity)",
        "urine_ph" to "पेशाब पीएच (pH)",
        "urine_sugar" to "पेशाब में शुगर",
        "urine_albumin" to "पेशाब में एल्ब्यूमिन (प्रोटीन)",
        "urine_ketone" to "कीटोन बॉडीज",
        "urine_bile_salts" to "पित्त लवण (Bile Salts)",
        "urine_bile_pigments" to "पित्त वर्णक (Bile Pigments)",
        "urine_urobilinogen" to "यूरोबिलिनोजेन",
        "urine_microalbumin" to "पेशाब माइक्रोएल्ब्यूमिन",
        "urine_pus_cells" to "पस सेल्स (Pus Cells)",
        "urine_rbc" to "लाल रक्त कण (RBCs)",
        "urine_epi_cells" to "एपिथीलियल सेल्स",
        "urine_crystals" to "क्रिस्टल / कास्ट्स",
        "urine_bacteria" to "बैक्टीरिया",
        "urine_culture" to "पेशाब कल्चर एवं सेंसिटिविटी",
        // Stool
        "stool_colour" to "मल का रंग",
        "stool_consistency" to "मल की स्थिति",
        "stool_mucus" to "म्यूकस (श्लेष्मा)",
        "stool_occult_blood" to "गुप्त रक्त (Occult Blood)",
        "stool_reducing_sub" to "रिड्यूसिंग पदार्थ",
        "stool_pus_cells" to "मल पस सेल्स",
        "stool_rbc" to "मल लाल रक्त कण",
        "stool_ova_cyst" to "ओवा / सिस्ट (कृमि)",
        // Semen
        "semen_volume" to "वीर्य की मात्रा (Volume)",
        "semen_ph" to "वीर्य पीएच (pH)",
        "semen_liquefaction" to "द्रवीकरण समय",
        "semen_count" to "शुक्राणु संख्या (Count)",
        "semen_motility" to "सक्रिय गतिशीलता (Motility)",
        "semen_vitality" to "शुक्राणु जीवंतता",
        "semen_morphology" to "सामान्य संरचना",
        "semen_pus_cells" to "पस सेल्स",
        "BLOOD GROUP" to "रक्त समूह (Blood Group)",
        "ESR (WESTERGREN)" to "ईएसआर (ESR Westergren)",
        // Blood Group & ESR
        "blood_group" to "रक्त समूह (Blood Group)",
        "rh_factor" to "आरएच फैक्टर (Rh)",
        "esr_1hr" to "पहला घंटा ईएसआर (1st Hour ESR)",
        "esr_2hr" to "दूसरा घंटा ईएसआर (2nd Hour ESR)",
        "esr_avg" to "औसत ईएसआर (Average ESR)",
        "g6pd" to "जी6पीडी जांच (G6PD)",
        "sickling_test" to "सिकलिंग टेस्ट",
        "coombs_direct" to "डायरेक्ट कूम्ब्स (DCT)",
        "coombs_indirect" to "इनडायरेक्ट कूम्ब्स (ICT)",
        // Coagulation
        "bleeding_time" to "रक्तस्राव समय (BT)",
        "clotting_time" to "थक्का जमने का समय (CT)",
        "pt_sec" to "प्रोथ्रोम्बिन समय (PT)",
        "inr" to "आईएनआर (INR)",
        "aptt" to "एपीटीटी (aPTT)",
        "fibrinogen" to "सीरम फाइब्रिनोजेन",
        // Sputum / TB / Culture
        "sputum_afb" to "बलगम एएफबी जांच (TB)",
        "mantoux" to "मैंटॉक्स / ट्यूबरकुलिन जांच",
        "tb_gold" to "टीबी गोल्ड / जीनएक्सपर्ट",
        "gram_stain" to "ग्राम स्टेन",
        "pus_culture" to "पस / स्वैब कल्चर जांच",
        "blood_culture" to "ब्लड कल्चर जांच",
        "throat_swab" to "गले के स्वैब का कल्चर",
        // Tumor Markers
        "psa_total" to "कुल पीएसए (Total PSA)",
        "free_psa" to "फ्री पीएसए (Free PSA)",
        "ca_125" to "सीए-125 (CA-125)",
        "cea" to "सीईए (CEA)",
        "afp" to "एएफपी (AFP)",
        "ca_19_9" to "सीए 19-9 (CA 19-9)"
    )

    private val exactValueHi: Map<String, String> = mapOf(
        "positive" to "पॉजिटिव (+)",
        "negative" to "नेगेटिव (-)",
        "non-reactive" to "नॉन-रिएक्टिव (नेगेटिव)",
        "reactive" to "रिएक्टिव (पॉजिटिव)",
        "nil" to "निल (नहीं)",
        "trace" to "अल्प (Trace)",
        "absent" to "अनुपस्थित",
        "present" to "उपस्थित",
        "clear" to "साफ",
        "slightly turbid" to "हल्का धुंधला",
        "turbid" to "धुंधला",
        "pale yellow" to "हल्का पीला",
        "yellow" to "पीला",
        "dark yellow" to "गहरा पीला",
        "reddish" to "लालिमायुक्त",
        "normal" to "सामान्य",
        "increased" to "बढ़ा हुआ",
        "deficient" to "कमी (Deficient)",
        "not seen" to "नहीं देखा गया",
        "not seen (negative)" to "नहीं देखा गया (नेगेटिव)",
        "afb seen (positive)" to "एएफबी पाया गया (पॉजिटिव)",
        "not detected" to "नहीं पाया गया",
        "mtb detected" to "एमटीबी पाया गया (पॉजिटिव)",
        "no growth" to "कोई वृद्धि नहीं",
        "no growth after 48 hrs" to "48 घंटे बाद कोई वृद्धि नहीं",
        "growth seen" to "वृद्धि देखी गई",
        "no organism seen" to "कोई जीवाणु नहीं दिखा",
        "normal flora" to "सामान्य फ्लोरा",
        "weakly positive" to "हल्का पॉजिटिव",
        "igm positive" to "IgM पॉजिटिव",
        "igg positive" to "IgG पॉजिटिव",
        "positive (pv)" to "पॉजिटिव (P. Vivax)",
        "positive (pf)" to "पॉजिटिव (P. Falciparum)",
        "yellowish brown" to "पीला-भूरा",
        "brown" to "भूरा",
        "greenish" to "हरापन",
        "blackish" to "कालापन",
        "semi-solid" to "अर्ध-ठोस",
        "formed" to "सामान्य ठोस",
        "loose" to "पतला",
        "watery" to "पानी जैसा",
        "few seen" to "कम मात्रा में",
        "plenty seen" to "अधिक मात्रा में",
        "negative (< 20)" to "नेगेटिव (< 20)",
        "negative (<10 mm)" to "नेगेटिव (<10 mm)",
        "positive (>10 mm)" to "पॉजिटिव (>10 mm)",
        "normocytic normochromic" to "सामान्य (Normocytic)"
    )

    private val remarkPresetHi: Map<String, String> = mapOf(
        "correlate clinically." to "कृपया चिकित्सकीय लक्षणों से मिलान करें।",
        "fasting sample recommended for repeat test." to "दोबारा जांच के लिए खाली पेट सैंपल की सलाह दी जाती है।",
        "repeat test advised after 1 week if symptoms persist." to "लक्षण बने रहने पर 1 सप्ताह बाद दोबारा जांच की सलाह दी जाती है।",
        "consult your physician with this report." to "कृपया इस रिपोर्ट के साथ अपने चिकित्सक से परामर्श लें।"
    )

    const val HINDI_DISCLAIMER =
        "नोट: विभिन्न लैब में प्रयुक्त किट एवं जांच विधि के अनुसार परिणामों में आंशिक अंतर हो सकता है। केवल लैब रिपोर्ट अंतिम निदान नहीं है, कृपया चिकित्सकीय परामर्श से मिलान करें। यह रिपोर्ट मेडिको-लीगल उद्देश्य के लिए मान्य नहीं है।"

    const val HINDI_HOME_TAGLINE = "यहाँ होम कलेक्शन सुविधा उपलब्ध है"

    fun panelHeading(panelId: TestPanelId, hindi: Boolean): String =
        if (!hindi) panelId.reportHeading else (panelHeadingsHi[panelId] ?: panelId.reportHeading)

    fun customPanelHeading(hindi: Boolean): String =
        if (!hindi) "**  ADDITIONAL  /  CUSTOM  INVESTIGATIONS" else "**  अतिरिक्त  /  विशेष  जांच  रिपोर्ट  **"

    fun groupHeading(raw: String, hindi: Boolean): String {
        if (!hindi) return raw
        val normalized = raw.trim().uppercase(Locale.ROOT)
        return groupHeadingsHi[normalized] ?: raw
    }

    fun testLabel(testId: String, fallback: String, hindi: Boolean): String =
        if (!hindi) fallback else (testNamesHi[testId] ?: fallback)

    fun widalAntigenLabel(raw: String, hindi: Boolean): String {
        if (!hindi) return raw
        return when {
            raw.contains("A H", ignoreCase = true) -> "एस. पैरा टाइफी  \" A H \""
            raw.contains("B H", ignoreCase = true) -> "एस. पैरा टाइफी  \" B H \""
            raw.contains("\" O \"", ignoreCase = true) -> "एस. टाइफी  \" O \""
            raw.contains("\" H \"", ignoreCase = true) -> "एस. टाइफी  \" H \""
            else -> raw
        }
    }

    fun resultText(raw: String, hindi: Boolean): String {
        if (!hindi || raw.isBlank()) return raw
        val trimmed = raw.trim()
        val prefix = when {
            trimmed.startsWith("↑") -> "↑"
            trimmed.startsWith("↓") -> "↓"
            else -> ""
        }
        val body = trimmed.removePrefix(prefix).trim()
        val translated = exactValueHi[body.lowercase(Locale.ROOT)] ?: body
        return if (prefix.isNotEmpty()) "$prefix$translated" else translated
    }

    fun normalRangeText(raw: String, hindi: Boolean): String {
        if (!hindi || raw.isBlank()) return raw
        val lower = raw.trim().lowercase(Locale.ROOT)
        return exactValueHi[lower] ?: raw
    }

    fun sexText(raw: String, hindi: Boolean): String {
        if (!hindi) return raw
        return when (raw.trim().lowercase(Locale.ROOT)) {
            "male", "m" -> "पुरुष"
            "female", "f" -> "महिला"
            "other" -> "अन्य"
            else -> raw
        }
    }

    fun ageSexFormatted(age: String, sex: String, hindi: Boolean): String {
        val cleanAge = age.trim()
        val unitWord = if (hindi) "वर्ष" else "Years"
        val agePart = if (cleanAge.isNotEmpty()) {
            if (cleanAge.contains("year", ignoreCase = true) || cleanAge.contains("वर्ष")) cleanAge
            else "$cleanAge $unitWord"
        } else {
            "-- $unitWord"
        }
        val sexPart = sexText(sex.trim(), hindi)
        return if (sexPart.isNotBlank()) "$agePart  /  $sexPart" else agePart
    }

    fun remarksText(raw: String, hindi: Boolean): String {
        if (!hindi || raw.isBlank()) return raw
        var out = raw.trim()
        remarkPresetHi.forEach { (en, hi) ->
            if (out.equals(en, ignoreCase = true)) return hi
            if (out.lowercase(Locale.ROOT).contains(en)) {
                out = out.replace(Regex(Regex.escape(en), RegexOption.IGNORE_CASE), hi)
            }
        }
        return out
    }

    fun collectionNote(raw: String, hindi: Boolean): String {
        if (!hindi) return raw
        return if (raw.equals("Sample Collected Inside the Lab", ignoreCase = true)) {
            "लैब में सैंपल एकत्र किया गया"
        } else {
            raw
        }
    }

    fun technicianLabel(raw: String, hindi: Boolean): String {
        if (!hindi) return raw
        return if (raw.equals("Lab Technician", ignoreCase = true)) "लैब तकनीशियन" else raw
    }

    fun rightRoleLabel(raw: String, hindi: Boolean): String {
        if (!hindi) return raw
        return if (raw.equals("Technician", ignoreCase = true)) "तकनीशियन" else raw
    }

    fun footerTagline(raw: String, hindi: Boolean): String {
        if (!hindi) return raw
        return if (raw.equals("Home Collection Facility available here", ignoreCase = true)) {
            HINDI_HOME_TAGLINE
        } else {
            raw
        }
    }

    fun disclaimer(raw: String, hindi: Boolean): String {
        if (!hindi) return raw
        return if (raw.startsWith("Note: Findings may vary", ignoreCase = true)) {
            HINDI_DISCLAIMER
        } else {
            raw
        }
    }

    fun paymentMode(raw: String, hindi: Boolean): String {
        if (!hindi) return raw
        return when (raw.trim().lowercase(Locale.ROOT)) {
            "cash" -> "नकद (Cash)"
            "upi" -> "यूपीआई (UPI)"
            "card" -> "कार्ड (Card)"
            "online" -> "ऑनलाइन"
            else -> raw
        }
    }

    fun reportStatusLabel(code: String, fallback: String, hindi: Boolean): String {
        if (!hindi) return fallback
        return when (code.trim().uppercase(Locale.ROOT)) {
            "PENDING" -> "लंबित (Pending)"
            "DELIVERED" -> "डिलीवर (Delivered)"
            else -> "तैयार (Ready)"
        }
    }
}
