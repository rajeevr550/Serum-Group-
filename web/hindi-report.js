// Instant, offline, medically accurate Hindi (Devanagari) translator for pathology reports
// and cash receipts — exact parity with Android LabReportHindiTranslator.kt & WhatsAppSummaryBuilder.kt.
import {
  WIDAL_ANTIGENS,
  WIDAL_DILUTIONS,
  activePanelsFor,
  evaluateTest,
  findPanelById,
  getAllTests,
  getBillingInfo,
  getCustomTests,
  getRemarks,
  getReportStatus,
  reportStatusLabel,
  widalCellsFor,
  widalOverallResult
} from './catalog.js?v=20261215c';

export const PANEL_HEADINGS_HI = {
  CBC: '**  सम्पूर्ण रक्त गणना जांच रिपोर्ट (CBC)  **',
  LFT: '**  लिवर कार्य जांच रिपोर्ट (LFT)  **',
  SGPT_SGOT: '**  एसजीपीटी / एसजीओटी जांच रिपोर्ट (SGPT / SGOT)  **',
  KFT: '**  किडनी कार्य जांच रिपोर्ट (KFT / RFT)  **',
  SUGAR: '**  ब्लड शुगर / मधुमेह जांच रिपोर्ट  **',
  LIPID: '**  लिपिड प्रोफाइल (कोलेस्ट्रॉल) जांच रिपोर्ट  **',
  THYROID: '**  थायराइड जांच रिपोर्ट (TFT)  **',
  WIDAL: '**  विडाल जांच रिपोर्ट (टाइफाइड - WIDAL)  **',
  FEVER_SEROLOGY: '**  बुखार एवं संक्रमण जांच रिपोर्ट (मलेरिया / डेंगू)  **',
  VIRAL_SEROLOGY: '**  वायरल मार्कर जांच रिपोर्ट (HIV / HBsAg / HCV)  **',
  ELECTROLYTES: '**  इलेक्ट्रोलाइट्स एवं खनिज जांच रिपोर्ट  **',
  VIT_CARDIAC: '**  विटामिन एवं आयरन जांच रिपोर्ट  **',
  CARDIAC: '**  हृदय एवं अग्न्याशय जांच रिपोर्ट  **',
  HORMONES: '**  हार्मोन एवं प्रजनन जांच रिपोर्ट  **',
  ARTHRITIS: '**  गठिया एवं सूजन जांच रिपोर्ट (CRP / RA)  **',
  URINE: '**  पेशाब जांच रिपोर्ट (Urine R/E)  **',
  PREGNANCY: '**  गर्भावस्था जांच रिपोर्ट (UPT / ANC)  **',
  STOOL_SEMEN: '**  मल जांच रिपोर्ट (Stool R/E)  **',
  SEMEN: '**  वीर्य जांच रिपोर्ट (Semen Analysis)  **',
  HAEM_COAG: '**  रक्त समूह जांच रिपोर्ट (Blood Group)  **',
  ESR: '**  ईएसआर जांच रिपोर्ट (ESR Westergren)  **',
  COAGULATION: '**  रक्त का थक्का जांच रिपोर्ट (PT / INR)  **',
  CULTURE_SENSITIVITY: '**  कल्चर एवं एंटीबायोटिक सेंसिटिविटी जांच रिपोर्ट (C/S)  **',
  HISTOPATHOLOGY: '**  हिस्टोपैथोलॉजी / बायोप्सी / साइटोलॉजी रिपोर्ट  **',
  SPUTUM_CULTURE: '**  बलगम / टीबी एवं कल्चर जांच रिपोर्ट  **',
  TUMOR_MARKERS: '**  ट्यूमर मार्कर जांच रिपोर्ट  **'
};

export const GROUP_HEADINGS_HI = {
  'TOTAL COUNT': 'कुल कोशिका गिनती (TOTAL COUNT)',
  'DIFFERENTIAL COUNT  OF  W.B.C': 'श्वेत रक्त कोशिका विवरण (DLC)',
  'DIFFERENTIAL COUNT OF W.B.C': 'श्वेत रक्त कोशिका विवरण (DLC)',
  'OTHER  PARAMETERS': 'अन्य मानदंड (OTHER PARAMETERS)',
  'OTHER PARAMETERS': 'अन्य मानदंड (OTHER PARAMETERS)',
  'ABSOLUTE  COUNT': 'पूर्ण गिनती (ABSOLUTE COUNT)',
  'ABSOLUTE COUNT': 'पूर्ण गिनती (ABSOLUTE COUNT)',
  'EXTENDED CBC INDICES': 'विस्तृत सीबीसी मानदंड',
  'GTT & INSULIN': 'जीटीटी एवं इंसुलिन',
  'LIVER ENZYMES (SGPT / SGOT)': 'लिवर एंजाइम (SGPT / SGOT)',
  'LIVER ENZYMES': 'लिवर एंजाइम (SGPT / SGOT)',
  'BILIRUBIN': 'बिलिरुबिन (पीलिया जांच)',
  'SERUM PROTEINS': 'सीरम प्रोटीन',
  'RENAL PROFILE': 'किडनी प्रोफाइल (RENAL)',
  'SERUM ELECTROLYTES': 'सीरम इलेक्ट्रोलाइट्स',
  'MINERALS': 'खनिज तत्व (MINERALS)',
  'THYROID FUNCTION (TFT)': 'थायराइड प्रोफाइल (TFT)',
  'REPRODUCTIVE HORMONES': 'प्रजनन हार्मोन',
  'FERTILITY & ADRENAL': 'प्रजनन एवं एड्रिनल हार्मोन',
  'PREGNANCY SCREENING': 'गर्भावस्था जांच',
  'FEVER PANEL': 'बुखार जांच पैनल',
  'VIRAL MARKERS': 'वायरल मार्कर',
  'HEPATITIS & TORCH': 'हेपेटाइटिस एवं टॉर्च जांच',
  'INFLAMMATION & ARTHRITIS': 'सूजन एवं गठिया जांच',
  'AUTOIMMUNE & ALLERGY': 'ऑटोइम्यून एवं एलर्जी',
  'VITAMINS': 'विटामिन जांच',
  'IRON STUDIES': 'आयरन प्रोफाइल',
  'CARDIAC MARKERS': 'हृदय मार्कर जांच',
  'PANCREATIC ENZYMES': 'अग्न्याशय एंजाइम',
  'PHYSICAL EXAMINATION': 'भौतिक जांच',
  'CHEMICAL EXAMINATION': 'रासायनिक जांच',
  'MICROSCOPIC EXAMINATION': 'सूक्ष्मदर्शी जांच',
  'STOOL ROUTINE & MICROSCOPY': 'मल सामान्य एवं सूक्ष्मदर्शी जांच',
  'SEMEN ANALYSIS': 'वीर्य विश्लेषण जांच',
  'SPERM COUNT & MOTILITY': 'शुक्राणु संख्या एवं गतिशीलता',
  'CLINICAL IMPRESSION': 'चिकित्सकीय निष्कर्ष (IMPRESSION)',
  'BLOOD GROUP': 'रक्त समूह (Blood Group)',
  'ESR (WESTERGREN)': 'ईएसआर (ESR Westergren)',
  'SPECIAL HAEMATOLOGY': 'विशेष रक्त जांच',
  'COAGULATION PROFILE': 'रक्त का थक्का प्रोफाइल',
  'TB SCREENING': 'टीबी जांच (TB SCREENING)',
  'CULTURE & STAINING': 'कल्चर एवं स्टेनिंग जांच',
  'TUMOR MARKERS': 'ट्यूमर मार्कर'
};

export const TEST_NAMES_HI = {
  // CBC
  hb: 'हीमोग्लोबिन (Hemoglobin)',
  hb_pct: 'हीमोग्लोबिन % (Hb %)',
  plt: 'प्लेटलेट्स (Platelets)',
  rbc: 'लाल रक्त कण (RBC)',
  wbc: 'श्वेत रक्त कण (WBC)',
  neut: 'न्यूट्रोफिल (Neutrophil)',
  lymph: 'लिम्फोसाइट (Lymphocyte)',
  eos: 'इओसिनोफिल (Eosinophil)',
  mono: 'मोनोसाइट (Monocyte)',
  baso: 'बेसोफिल (Basophils)',
  hct: 'एचसीटी / पीसीवी (HCT/PCV)',
  mcv: 'एमसीवी (MCV)',
  mch: 'एमसीएच (MCH)',
  mchc: 'एमसीएचसी (MCHC)',
  abs_neut: 'पूर्ण न्यूट्रोफिल',
  abs_lymph: 'पूर्ण लिम्फोसाइट',
  abs_mono: 'पूर्ण मोनोसाइट',
  abs_eos: 'पूर्ण इओसिनोफिल',
  abs_baso: 'पूर्ण बेसोफिल',
  rdw_cv: 'आरडीडब्ल्यू-सीवी (RDW-CV)',
  mpv: 'एमपीवी (MPV)',
  retic_count: 'रेटिकुलोसाइट काउंट',
  aec: 'एईसी (AEC)',
  peripheral_smear: 'पेरिफेरल ब्लड स्मीयर',
  // Sugar
  fbs: 'खाली पेट शुगर (FBS)',
  ppbs: 'खाने के बाद शुगर (PPBS)',
  rbs: 'रैंडम ब्लड शुगर (RBS)',
  hba1c: 'एचबीए1सी (3 माह की शुगर)',
  avg_blood_glucose: 'औसत ब्लड ग्लूकोज (eAG)',
  ogtt_1hr: 'ओजीटीटी 1 घंटा (OGTT 1 Hr)',
  ogtt_2hr: 'ओजीटीटी 2 घंटा (OGTT 2 Hr)',
  fasting_insulin: 'फास्टिंग इंसुलिन',
  // LFT & SGPT/SGOT
  sgpt: 'एसजीपीटी (SGPT / ALT)',
  sgot: 'एसजीओटी (SGOT / AST)',
  sgot_sgpt_ratio: 'एसजीओटी / एसजीपीटी अनुपात',
  alp: 'अल्कलाइन फॉस्फेटेज (ALP)',
  ggt: 'जीजीटी (GGT)',
  bili_total: 'कुल बिलिरुबिन (Total)',
  bili_direct: 'डायरेक्ट बिलिरुबिन',
  bili_indirect: 'इनडायरेक्ट बिलिरुबिन',
  total_protein: 'कुल प्रोटीन',
  albumin: 'एल्ब्यूमिन (Albumin)',
  globulin: 'ग्लोब्युलिन (Globulin)',
  ag_ratio: 'ए / जी अनुपात',
  sgpt_only: 'एसजीपीटी (SGPT / ALT)',
  sgot_only: 'एसजीओटी (SGOT / AST)',
  sgot_sgpt_ratio_only: 'एसजीओटी / एसजीपीटी अनुपात',
  // KFT
  urea: 'ब्लड यूरिया (Blood Urea)',
  bun: 'ब्लड यूरिया नाइट्रोजन (BUN)',
  creatinine: 'सीरम क्रिएटिनिन',
  uric_acid: 'सीरम यूरिक एसिड',
  egfr: 'ईजीएफआर (किडनी क्षमता)',
  // Electrolytes
  sodium: 'सीरम सोडियम (Na+)',
  potassium: 'सीरम पोटैशियम (K+)',
  chloride: 'सीरम क्लोराइड (Cl-)',
  bicarbonate: 'सीरम बाइकार्बोनेट (HCO3)',
  calcium: 'सीरम कैल्शियम (कुल)',
  ionized_calcium: 'आयोनाइज्ड कैल्शियम',
  phosphorus: 'सीरम फॉस्फोरस',
  magnesium: 'सीरम मैग्नीशियम',
  // Lipid
  chol_total: 'कुल कोलेस्ट्रॉल',
  triglycerides: 'ट्राइग्लिसराइड्स',
  hdl: 'एचडीएल (अच्छा कोलेस्ट्रॉल)',
  vldl: 'वीएलडीएल कोलेस्ट्रॉल',
  ldl: 'एलडीएल (खराब कोलेस्ट्रॉल)',
  non_hdl: 'नॉन-एचडीएल कोलेस्ट्रॉल',
  chol_hdl_ratio: 'कुल कोलेस्ट्रॉल / HDL अनुपात',
  ldl_hdl_ratio: 'LDL / HDL अनुपात',
  // Thyroid
  t3: 'टी3 (T3)',
  t4: 'टी4 (T4)',
  tsh: 'टीएसएच (TSH)',
  ft3: 'फ्री टी3 (FT3)',
  ft4: 'फ्री टी4 (FT4)',
  anti_tpo: 'एंटी-टीपीओ एंटीबॉडी',
  // Hormones
  prolactin: 'सीरम प्रोलैक्टिन',
  lh: 'एलएच हार्मोन (LH)',
  fsh: 'एफएसएच हार्मोन (FSH)',
  estradiol: 'एस्ट्राडियोल (E2)',
  progesterone: 'सीरम प्रोजेस्टेरोन',
  testosterone: 'कुल टेस्टोस्टेरोन',
  amh: 'एएमएच हार्मोन (AMH)',
  cortisol: 'सीरम कोर्टिसोल',
  // Pregnancy
  upt: 'पेशाब गर्भावस्था जांच (UPT)',
  beta_hcg: 'सीरम बीटा-एचसीजी',
  hcg_qualitative: 'सीरम एचसीजी (कार्ड टेस्ट)',
  // Fever
  malaria_mp: 'मलेरिया एंटीजन जांच (Rapid)',
  malaria_slide: 'मलेरिया परजीवी (स्लाइड)',
  dengue_ns1: 'डेंगू NS1 एंटीजन',
  dengue_igm_igg: 'डेंगू IgG / IgM',
  typhidot: 'टाइफीडॉट (IgM / IgG)',
  chikungunya: 'चिकनगुनिया IgM',
  scrub_typhus: 'स्क्रब टाइफस एंटीबॉडी',
  leptospira: 'लेप्टोस्पायरा IgM',
  // Widal
  widal_result: 'विडाल जांच (WIDAL TEST)',
  widal_o: 'एस. टाइफी  " O "',
  widal_h: 'एस. टाइफी  " H "',
  widal_ah: 'एस. पैरा टाइफी  " A H "',
  widal_bh: 'एस. पैरा टाइफी  " B H "',
  // Viral
  hiv: 'एचआईवी I & II (HIV)',
  hbsag: 'हेपेटाइटिस बी (HBsAg)',
  hcv: 'हेपेटाइटिस सी (Anti-HCV)',
  vdrl: 'वीडीआरएल / सिफलिस',
  hav_igm: 'हेपेटाइटिस ए (HAV IgM)',
  hev_igm: 'हेपेटाइटिस ई (HEV IgM)',
  torch_igm: 'टॉर्च पैनल (TORCH IgM)',
  // Arthritis
  crp: 'सीआरपी (CRP)',
  hs_crp: 'एचएस-सीआरपी (hs-CRP)',
  ra_factor: 'गठिया जांच (RA Factor)',
  anti_ccp: 'एंटी-सीसीपी एंटीबॉडी',
  aso_titre: 'एएसओ टाइटर (ASO)',
  ana: 'एएनए जांच (ANA)',
  ige_total: 'कुल आईजीई (एलर्जी जांच)',
  pth: 'पैराथायराइड हार्मोन (PTH)',
  // Vitamins & Iron
  vit_d: 'विटामिन डी (25-OH)',
  vit_b12: 'विटामिन बी12',
  folate: 'फोलिक एसिड (Folate)',
  serum_iron: 'सीरम आयरन',
  tibc: 'टीआईबीसी (TIBC)',
  ferritin: 'सीरम फेरिटिन',
  transferrin_sat: 'ट्रांसफरिन सैचुरेशन',
  // Cardiac & Pancreas
  troponin_i: 'ट्रोपोनिन-I (रैपिड)',
  troponin_t: 'ट्रोपोनिन-T (hs-cTnT)',
  cpk_mb: 'सीपीके-एमबी (CPK-MB)',
  cpk_total: 'सीपीके कुल (CPK Total)',
  ldh: 'सीरम एलडीएच (LDH)',
  nt_probnp: 'एनटी-प्रोबीएनपी (NT-proBNP)',
  homocysteine: 'सीरम होमोसिस्टीन',
  d_dimer: 'डी-डाइमर (D-Dimer)',
  amylase: 'सीरम एमाइलेज',
  lipase: 'सीरम लाइपेज',
  // Urine
  urine_colour: 'रंग (Colour)',
  urine_appearance: 'दिखावट (Appearance)',
  urine_sp_gravity: 'विशिष्ट गुरुत्व (Sp. Gravity)',
  urine_ph: 'पेशाब पीएच (pH)',
  urine_sugar: 'पेशाब में शुगर',
  urine_albumin: 'पेशाब में एल्ब्यूमिन (प्रोटीन)',
  urine_ketone: 'कीटोन बॉडीज',
  urine_bile_salts: 'पित्त लवण (Bile Salts)',
  urine_bile_pigments: 'पित्त वर्णक (Bile Pigments)',
  urine_urobilinogen: 'यूरोबिलिनोजेन',
  urine_microalbumin: 'पेशाब माइक्रोएल्ब्यूमिन',
  urine_pus_cells: 'पस सेल्स (Pus Cells)',
  urine_rbc: 'लाल रक्त कण (RBCs)',
  urine_epi_cells: 'एपिथीलियल सेल्स',
  urine_crystals: 'क्रिस्टल / कास्ट्स',
  urine_bacteria: 'बैक्टीरिया',
  urine_culture: 'पेशाब कल्चर एवं सेंसिटिविटी',
  // Stool
  stool_colour: 'मल का रंग',
  stool_consistency: 'मल की स्थिति',
  stool_mucus: 'म्यूकस (श्लेष्मा)',
  stool_occult_blood: 'गुप्त रक्त (Occult Blood)',
  stool_reducing_sub: 'रिड्यूसिंग पदार्थ',
  stool_pus_cells: 'मल पस सेल्स',
  stool_rbc: 'मल लाल रक्त कण',
  stool_ova_cyst: 'ओवा / सिस्ट (कृमि)',
  // Semen
  semen_abstinence: 'संयम अवधि (Abstinence)',
  semen_collection_mode: 'सैंपल संग्रह विधि',
  semen_colour: 'रंग / दिखावट (Colour)',
  semen_volume: 'वीर्य की मात्रा (Volume)',
  semen_ph: 'वीर्य पीएच (pH)',
  semen_liquefaction: 'द्रवीकरण समय',
  semen_viscosity: 'चिपचिपाहट (Viscosity)',
  semen_count: 'शुक्राणु संख्या (Concentration)',
  semen_motility: 'कुल गतिशीलता (PR + NP)',
  semen_prog_motility: 'प्रगतिशील गतिशीलता (PR)',
  semen_non_prog: 'अप्रगतिशील गतिशीलता (NP)',
  semen_immotile: 'अगतिशील शुक्राणु (IM)',
  semen_vitality: 'शुक्राणु जीवंतता',
  semen_morphology: 'सामान्य संरचना',
  semen_pus_cells: 'पस सेल्स / WBCs',
  semen_rbc: 'लाल रक्त कण (RBCs)',
  semen_epi_cells: 'एपिथीलियल सेल्स',
  semen_agglutination: 'एग्लूटिनेशन (Agglutination)',
  semen_impression: 'चिकित्सकीय निष्कर्ष (Impression)',
  // Blood Group & ESR
  blood_group: 'रक्त समूह (Blood Group)',
  rh_factor: 'आरएच फैक्टर (Rh)',
  esr_1hr: 'पहला घंटा ईएसआर (1st Hour ESR)',
  esr_2hr: 'दूसरा घंटा ईएसआर (2nd Hour ESR)',
  esr_avg: 'औसत ईएसआर (Average ESR)',
  g6pd: 'जी6पीडी जांच (G6PD)',
  sickling_test: 'सिकलिंग टेस्ट',
  coombs_direct: 'डायरेक्ट कूम्ब्स (DCT)',
  coombs_indirect: 'इनडायरेक्ट कूम्ब्स (ICT)',
  // Coagulation
  bleeding_time: 'रक्तस्राव समय (BT)',
  clotting_time: 'थक्का जमने का समय (CT)',
  pt_sec: 'प्रोथ्रोम्बिन समय (PT)',
  inr: 'आईएनआर (INR)',
  aptt: 'एपीटीटी (aPTT)',
  fibrinogen: 'सीरम फाइब्रिनोजेन',
  // Sputum / TB / Culture
  sputum_afb: 'बलगम एएफबी जांच (TB)',
  mantoux: 'मैंटॉक्स / ट्यूबरकुलिन जांच',
  tb_gold: 'टीबी गोल्ड / जीनएक्सपर्ट',
  gram_stain: 'ग्राम स्टेन',
  pus_culture: 'पस / स्वैब कल्चर जांच',
  blood_culture: 'ब्लड कल्चर जांच',
  throat_swab: 'गले के स्वैब का कल्चर',
  // Tumor Markers
  psa_total: 'कुल पीएसए (Total PSA)',
  free_psa: 'फ्री पीएसए (Free PSA)',
  ca_125: 'सीए-125 (CA-125)',
  cea: 'सीईए (CEA)',
  afp: 'एएफपी (AFP)',
  ca_19_9: 'सीए 19-9 (CA 19-9)'
};

const EXACT_VALUE_HI = {
  positive: 'पॉजिटिव (+)',
  negative: 'नेगेटिव (-)',
  'non-reactive': 'नॉन-रिएक्टिव (नेगेटिव)',
  reactive: 'रिएक्टिव (पॉजिटिव)',
  nil: 'निल (नहीं)',
  trace: 'अल्प (Trace)',
  absent: 'अनुपस्थित',
  present: 'उपस्थित',
  clear: 'साफ',
  'slightly turbid': 'हल्का धुंधला',
  turbid: 'धुंधला',
  'pale yellow': 'हल्का पीला',
  yellow: 'पीला',
  'dark yellow': 'गहरा पीला',
  reddish: 'लालिमायुक्त',
  normal: 'सामान्य',
  increased: 'बढ़ा हुआ',
  deficient: 'कमी (Deficient)',
  'not seen': 'नहीं देखा गया',
  'not seen (negative)': 'नहीं देखा गया (नेगेटिव)',
  'afb seen (positive)': 'एएफबी पाया गया (पॉजिटिव)',
  'not detected': 'नहीं पाया गया',
  'mtb detected': 'एमटीबी पाया गया (पॉजिटिव)',
  'no growth': 'कोई वृद्धि नहीं',
  'no growth after 48 hrs': '48 घंटे बाद कोई वृद्धि नहीं',
  'growth seen': 'वृद्धि देखी गई',
  'no organism seen': 'कोई जीवाणु नहीं दिखा',
  'normal flora': 'सामान्य फ्लोरा',
  'weakly positive': 'हल्का पॉजिटिव',
  'igm positive': 'IgM पॉजिटिव',
  'igg positive': 'IgG पॉजिटिव',
  'positive (pv)': 'पॉजिटिव (P. Vivax)',
  'positive (pf)': 'पॉजिटिव (P. Falciparum)',
  'yellowish brown': 'पीला-भूरा',
  brown: 'भूरा',
  greenish: 'हरापन',
  blackish: 'कालापन',
  'semi-solid': 'अर्ध-ठोस',
  formed: 'सामान्य ठोस',
  loose: 'पतला',
  watery: 'पानी जैसा',
  'few seen': 'कम मात्रा में',
  'plenty seen': 'अधिक मात्रा में',
  'negative (< 20)': 'नेगेटिव (< 20)',
  'negative (<10 mm)': 'नेगेटिव (<10 mm)',
  'positive (>10 mm)': 'पॉजिटिव (>10 mm)',
  'normocytic normochromic': 'सामान्य (Normocytic)'
};

const REMARK_PRESET_HI = [
  ['correlate clinically.', 'कृपया चिकित्सकीय लक्षणों से मिलान करें।'],
  ['fasting sample recommended for repeat test.', 'दोबारा जांच के लिए खाली पेट सैंपल की सलाह दी जाती है।'],
  ['repeat test advised after 1 week if symptoms persist.', 'लक्षण बने रहने पर 1 सप्ताह बाद दोबारा जांच की सलाह दी जाती है।'],
  ['consult your physician with this report.', 'कृपया इस रिपोर्ट के साथ अपने चिकित्सक से परामर्श लें।']
];

export const HINDI_DISCLAIMER =
  'नोट: विभिन्न लैब में प्रयुक्त किट एवं जांच विधि के अनुसार परिणामों में आंशिक अंतर हो सकता है। केवल लैब रिपोर्ट अंतिम निदान नहीं है, कृपया चिकित्सकीय परामर्श से मिलान करें। यह रिपोर्ट मेडिको-लीगल उद्देश्य के लिए मान्य नहीं है।';

export function panelHeadingHi(panelId, fallback, hindi) {
  if (!hindi) return fallback;
  return PANEL_HEADINGS_HI[panelId] || fallback;
}

export function customPanelHeadingHi(hindi) {
  return hindi ? '**  अतिरिक्त  /  विशेष  जांच  रिपोर्ट  **' : '**  ADDITIONAL  /  CUSTOM  INVESTIGATIONS';
}

export function groupHeadingHi(raw, hindi) {
  if (!hindi || !raw) return raw;
  return GROUP_HEADINGS_HI[raw.trim().toUpperCase()] || raw;
}

export function testLabelHi(testId, fallback, hindi) {
  if (!hindi) return fallback;
  return TEST_NAMES_HI[testId] || fallback;
}

export function widalAntigenHi(id, fallback, hindi) {
  if (!hindi) return fallback;
  return TEST_NAMES_HI[id] || fallback;
}

export function resultTextHi(raw, hindi) {
  if (!hindi || !raw) return raw || '';
  const trimmed = String(raw).trim();
  const prefix = trimmed.startsWith('↑') ? '↑' : trimmed.startsWith('↓') ? '↓' : '';
  const body = prefix ? trimmed.slice(prefix.length).trim() : trimmed;
  const mapped = EXACT_VALUE_HI[body.toLowerCase()] || body;
  return prefix ? `${prefix}${mapped}` : mapped;
}

export function normalRangeHi(raw, hindi) {
  if (!hindi || !raw) return raw || '';
  return EXACT_VALUE_HI[String(raw).trim().toLowerCase()] || raw;
}

export function sexTextHi(raw, hindi) {
  if (!hindi) return raw || 'Male';
  const low = String(raw || 'Male').trim().toLowerCase();
  if (low === 'male' || low === 'm') return 'पुरुष';
  if (low === 'female' || low === 'f') return 'महिला';
  if (low === 'other') return 'अन्य';
  return raw;
}

export function ageSexHi(age, sex, hindi) {
  const cleanAge = String(age || '').trim();
  const unit = hindi ? 'वर्ष' : 'Years';
  let agePart;
  if (cleanAge) {
    agePart = /year|वर्ष/i.test(cleanAge) ? cleanAge : `${cleanAge} ${unit}`;
  } else {
    agePart = `-- ${unit}`;
  }
  return `${agePart} / ${sexTextHi(sex || 'Male', hindi)}`;
}

export function remarksTextHi(raw, hindi) {
  if (!hindi || !raw) return raw || '';
  let out = String(raw).trim();
  for (const [en, hi] of REMARK_PRESET_HI) {
    if (out.toLowerCase() === en) return hi;
    const idx = out.toLowerCase().indexOf(en);
    if (idx !== -1) {
      out = out.slice(0, idx) + hi + out.slice(idx + en.length);
    }
  }
  return out;
}

export function collectionNoteHi(raw, hindi) {
  if (!hindi) return raw;
  return String(raw || '').toLowerCase() === 'sample collected inside the lab'
    ? 'लैब में सैंपल एकत्र किया गया'
    : raw;
}

export function technicianLabelHi(raw, hindi) {
  if (!hindi) return raw;
  return String(raw || '').toLowerCase() === 'lab technician' ? 'लैब तकनीशियन' : raw;
}

export function rightRoleLabelHi(raw, hindi) {
  if (!hindi) return raw;
  return String(raw || '').toLowerCase() === 'technician' ? 'तकनीशियन' : raw;
}

export function footerTaglineHi(raw, hindi) {
  if (!hindi) return raw;
  return String(raw || '').toLowerCase() === 'home collection facility available here'
    ? 'यहाँ होम कलेक्शन सुविधा उपलब्ध है'
    : raw;
}

export function disclaimerHi(raw, hindi) {
  if (!hindi) return raw;
  return String(raw || '').toLowerCase().startsWith('note: findings may vary')
    ? HINDI_DISCLAIMER
    : raw;
}

export function paymentModeHi(raw, hindi) {
  if (!hindi) return raw || 'Cash';
  const low = String(raw || 'Cash').trim().toLowerCase();
  if (low === 'cash') return 'नकद (Cash)';
  if (low === 'upi') return 'यूपीआई (UPI)';
  if (low === 'card') return 'कार्ड (Card)';
  if (low === 'online') return 'ऑनलाइन';
  return raw;
}

export function reportStatusHi(code, fallback, hindi) {
  if (!hindi) return fallback;
  const clean = String(code || '').trim().toUpperCase();
  if (clean === 'PENDING') return 'लंबित (Pending)';
  if (clean === 'DELIVERED') return 'डिलीवर (Delivered)';
  return 'तैयार (Ready)';
}

const PRIORITY_HIGHLIGHT_IDS = [
  'hb', 'plt', 'wbc', 'rbc',
  'fbs', 'ppbs', 'rbs', 'hba1c',
  'sgpt', 'sgot', 'bili_total', 'sgpt_only', 'sgot_only',
  'creatinine', 'urea', 'uric_acid',
  'tsh', 'chol_total', 'triglycerides',
  'malaria_mp', 'dengue_ns1', 'widal_result',
  'blood_group', 'rh_factor', 'upt', 'crp'
];

const WIDAL_ANTIGEN_ID_SET = new Set(WIDAL_ANTIGENS.map(a => a.id));

function getPositiveWidalTitres(values) {
  const positiveAntigens = [];
  WIDAL_ANTIGENS.forEach(a => {
    const raw = String(values[a.id] || '').trim();
    if (!raw) return;
    const cells = widalCellsFor(raw);
    const lastPosIdx = cells.lastIndexOf(true);
    if (lastPosIdx >= 2) {
      const cleanAntigen = a.label.replace(/"/g, '').replace(/\s+/g, ' ').trim();
      positiveAntigens.push(`${cleanAntigen} ${WIDAL_DILUTIONS[lastPosIdx]}`);
    }
  });
  return positiveAntigens;
}

function buildWidalSummaryLine(values, hindi) {
  const widalOverall = String(values.widal_result || '').trim();
  const anyMatrix = WIDAL_ANTIGENS.some(a => String(values[a.id] || '').trim());
  if (!widalOverall && !anyMatrix) return null;
  const resolved = widalOverall || widalOverallResult(values);
  const resultLabel = resultTextHi(resolved, hindi);
  const positiveAntigens = getPositiveWidalTitres(values);
  if (hindi) {
    return positiveAntigens.length > 0
      ? `विडाल (Widal): *${resultLabel}* (${positiveAntigens.join(', ')})`
      : `विडाल (Widal): *${resultLabel}*`;
  }
  return positiveAntigens.length > 0
    ? `Widal Test: *${resultLabel}* (${positiveAntigens.join(', ')})`
    : `Widal Test: *${resultLabel}*`;
}

export function buildWhatsAppSummaryText(input, profile = {}, hindi = Boolean(profile?.reportInHindi)) {
  const rep = input || {};
  const values = rep.values || {};
  const labName = (profile.labName || 'SERUM GROUP').trim() || 'SERUM GROUP';
  const patientName = (rep.patientName || '').trim() || (hindi ? 'मरीज' : 'Patient');
  const patientCode = (rep.patientCode || '').trim() || '--';
  const dateText = (rep.reportedOn || rep.receivedOn || '').trim() || '--';
  const ageSex = ageSexHi(rep.age, rep.sex || 'Male', hindi);
  const statusCode = getReportStatus(values);
  const statusText = reportStatusHi(statusCode, reportStatusLabel(statusCode), hindi);

  const activePanels = activePanelsFor(values, profile).map(pid => findPanelById(pid, profile)?.shortTitle || pid);
  const customTests = getCustomTests(values);
  if (customTests.length > 0) {
    activePanels.push(hindi ? `+${customTests.length} अन्य` : `+${customTests.length} Custom`);
  }
  const panelsText = activePanels.join(', ') || (hindi ? 'पैथोलॉजी जांच' : 'Pathology Report');

  const allEntries = [];
  getAllTests(profile).forEach(def => {
    if (WIDAL_ANTIGEN_ID_SET.has(def.id)) return;
    const raw = String(values[def.id] || '').trim();
    if (!raw) return;
    const ev = evaluateTest(def, raw, rep.sex || 'Male', rep.age || '');
    const label = testLabelHi(def.id, def.label, hindi);
    let result = resultTextHi(raw, hindi);
    if (def.id === 'widal_result') {
      const titres = getPositiveWidalTitres(values);
      if (titres.length > 0) result = `${result} — ${titres.join(', ')}`;
    }
    let suffix = '';
    if (ev.flag === 'HIGH') suffix = hindi ? '↑ अधिक' : '↑ High';
    else if (ev.flag === 'LOW') suffix = hindi ? '↓ कम' : '↓ Low';
    else if (ev.red) suffix = hindi ? 'ध्यान दें' : 'Abnormal';
    allEntries.push({
      id: def.id,
      label,
      result,
      unit: def.unit || '',
      isFlagged: Boolean(ev.red),
      suffix
    });
  });

  customTests.forEach(ct => {
    const result = resultTextHi(ct.result, hindi);
    let suffix = '';
    if (ct.flag === 'HIGH') suffix = hindi ? '↑ अधिक' : '↑ High';
    else if (ct.flag === 'LOW') suffix = hindi ? '↓ कम' : '↓ Low';
    else if (ct.red) suffix = hindi ? 'ध्यान दें' : 'Abnormal';
    allEntries.push({
      id: ct.key,
      label: ct.name,
      result,
      unit: ct.unit || '',
      isFlagged: Boolean(ct.red),
      suffix
    });
  });

  const flagged = allEntries.filter(e => e.isFlagged);
  const widalSummary = buildWidalSummaryLine(values, hindi);

  const lines = [];
  lines.push(`*${labName}*`);
  if (hindi) {
    lines.push(`📄 *लैब रिपोर्ट सारांश* • ${statusText}`);
    lines.push(`👤 मरीज: *${patientName.toUpperCase()}* (${ageSex})`);
    lines.push(`🆔 कोड: ${patientCode} | 📅 तारीख: ${dateText}`);
    if ((rep.referredBy || '').trim()) lines.push(`🩺 डॉक्टर: ${rep.referredBy.trim()}`);
    lines.push(`🧪 जांच: ${panelsText}`);
  } else {
    lines.push(`📄 *Lab Report Summary* • ${statusText}`);
    lines.push(`👤 Patient: *${patientName.toUpperCase()}* (${ageSex})`);
    lines.push(`🆔 Code: ${patientCode} | 📅 Date: ${dateText}`);
    if ((rep.referredBy || '').trim()) lines.push(`🩺 Ref. By: ${rep.referredBy.trim()}`);
    lines.push(`🧪 Panels: ${panelsText}`);
  }

  if (flagged.length > 0) {
    lines.push('');
    lines.push(
      hindi
        ? `⚠️ *मुख्य / असामान्य परिणाम (${flagged.length}):*`
        : `⚠️ *Flagged / Attention Values (${flagged.length}):*`
    );
    flagged.slice(0, 10).forEach(entry => {
      const unitPart = entry.unit ? ` ${entry.unit}` : '';
      const suffixPart = entry.suffix ? ` (${entry.suffix})` : '';
      lines.push(`🔴 *${entry.label}*: ${entry.result}${unitPart}${suffixPart}`);
    });
    if (flagged.length > 10) {
      const extra = flagged.length - 10;
      lines.push(
        hindi
          ? `...और ${extra} अन्य मान पूर्ण PDF रिपोर्ट में देखें।`
          : `...+${extra} more flagged values in the full PDF report.`
      );
    }
  } else if (allEntries.length > 0 || widalSummary) {
    lines.push('');
    lines.push(
      hindi
        ? '✅ *सभी जांचे सामान्य सीमा में हैं।*'
        : '✅ *All tested parameters are within normal range.*'
    );
    const highlights = [];
    PRIORITY_HIGHLIGHT_IDS.forEach(pid => {
      if (highlights.length < 4) {
        const hit = allEntries.find(e => e.id === pid);
        if (hit) highlights.push(hit);
      }
    });
    allEntries.forEach(entry => {
      if (highlights.length < 4 && !highlights.some(h => h.id === entry.id)) {
        highlights.push(entry);
      }
    });
    highlights.forEach(entry => {
      const unitPart = entry.unit ? ` ${entry.unit}` : '';
      lines.push(`• ${entry.label}: *${entry.result}*${unitPart}`);
    });
  }

  if (widalSummary && !flagged.some(e => /widal|विडाल/i.test(e.label))) {
    lines.push(`• ${widalSummary}`);
  }

  const remarks = remarksTextHi(getRemarks(values), hindi);
  if (remarks) {
    lines.push('');
    lines.push(`${hindi ? '📝 *नोट:*' : '📝 *Note:*'} ${remarks}`);
  }

  const billing = getBillingInfo(values);
  if (billing.isConfigured) {
    const modeText = paymentModeHi(billing.paymentMode, hindi);
    lines.push('');
    if (billing.dueAmount > 0) {
      lines.push(
        hindi
          ? `💰 बिल: ₹${billing.netAmount} | जमा: ₹${billing.paidAmount} | *बकाया: ₹${billing.dueAmount}*`
          : `💰 Bill: ₹${billing.netAmount} | Paid: ₹${billing.paidAmount} | *Balance Due: ₹${billing.dueAmount}*`
      );
    } else {
      lines.push(
        hindi
          ? `💰 भुगतान पूर्ण: ₹${billing.paidAmount} (${modeText})`
          : `💰 Paid in Full: ₹${billing.paidAmount} (${modeText})`
      );
    }
  }

  lines.push('');
  lines.push(
    hindi
      ? 'कृपया पूर्ण PDF रिपोर्ट के साथ चिकित्सक से परामर्श लें।'
      : 'Please consult your physician with the full PDF report.'
  );
  if ((profile.mobile || '').trim()) {
    lines.push(`📞 ${profile.mobile.trim()}`);
  }

  return lines.join('\n').trim();
}

