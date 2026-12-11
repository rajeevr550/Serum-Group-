// Exact parity catalog with Android CbcModels.kt so Android & Desktop Web sync 100% cleanly

export const PANELS = [
  { id: 'CBC', shortTitle: 'CBC', reportHeading: '**  REPORT  OF  COMPLETE  BLOOD  COUNT  (CBC)' },
  { id: 'LFT', shortTitle: 'LFT (SGPT/SGOT)', reportHeading: '**  REPORT  OF  LIVER  FUNCTION  TEST  (LFT)' },
  { id: 'SUGAR', shortTitle: 'Sugar', reportHeading: '**  REPORT  OF  BLOOD  SUGAR  /  DIABETES  PROFILE' },
  { id: 'KFT', shortTitle: 'KFT & Electrolytes', reportHeading: '**  REPORT  OF  KIDNEY  FUNCTION  TEST  (KFT / RFT)' },
  { id: 'LIPID', shortTitle: 'Lipid', reportHeading: '**  REPORT  OF  LIPID  PROFILE' },
  { id: 'THYROID', shortTitle: 'Thyroid & Hormones', reportHeading: '**  REPORT  OF  THYROID  &  HORMONE  PROFILE' },
  { id: 'FEVER_SEROLOGY', shortTitle: 'Fever & Serology', reportHeading: '**  REPORT  OF  SEROLOGICAL  EXAMINATION' },
  { id: 'WIDAL', shortTitle: 'Widal', reportHeading: '**  REPORT  ON  THE  WIDAL  TEST' },
  { id: 'VIT_CARDIAC', shortTitle: 'Vitamins & Cardiac', reportHeading: '**  REPORT  OF  VITAMINS,  IRON  &  CARDIAC  PROFILE' },
  { id: 'URINE', shortTitle: 'Urine R/E', reportHeading: '**  REPORT  OF  URINE  ROUTINE  &  MICROSCOPY' },
  { id: 'STOOL_SEMEN', shortTitle: 'Stool & Semen', reportHeading: '**  REPORT  OF  STOOL  &  SEMEN  EXAMINATION' },
  { id: 'HAEM_COAG', shortTitle: 'Coag & Blood Grp', reportHeading: '**  REPORT  OF  HAEMATOLOGY  &  COAGULATION' }
];

export const WIDAL_DILUTIONS = ['1:20', '1:40', '1:80', '1:160', '1:320', '1:640'];

export const WIDAL_ANTIGENS = [
  { id: 'widal_o', label: 'S. Typhi  " O "' },
  { id: 'widal_h', label: 'S. Typhi  " H "' },
  { id: 'widal_ah', label: 'S. Para Typhi  " A H "' },
  { id: 'widal_bh', label: 'S. Para Typhi  " B H "' }
];

export const DEFAULT_LAB_PROFILE = {
  labName: 'SERUM GROUP',
  authLine: 'Auth : Bijay Janch Ghar',
  centreSubtitle: 'Blood Collection Centre',
  address: 'Masumganj, Munger (Bihar)',
  mobile: 'Mob.- 6201551500',
  wishLine: 'We wish a good health : : BIJAY JANCH GHAR, Sultanganj (Bhagalpur)',
  collectionNote: 'Sample Collected Inside the Lab',
  technicianLabel: 'Lab Technician',
  centerDoctorName: 'Dr. Mirgendra Kumar',
  centerDoctorQualification: 'M.B.B.S. (Ranchi)',
  rightDoctorName: 'Dr. Mrigendra Kumar',
  rightDoctorQualification: 'MBBS (Ranchi)',
  rightDoctorReg: 'Reg.No - 21265',
  rightRoleLabel: 'Technician',
  footerBadge: 'SERUM',
  footerTagline: 'Home Collection Facility available here',
  disclaimer: 'Note: Findings may vary from Lab to Lab due to type of kits used and change in procedure Insulated laboratory finding never convince the final diagnosis of the disease. Please co-relate. This is not meant for Medical Legal Purpose.',
  showHeader: true,
  showFooter: true,
  showSignature: true
};

export const ALL_TESTS = [
  // CBC
  { id: 'hb', panelId: 'CBC', label: 'Hemoglobin', unit: 'g/dl', normal: '13.0 - 14.6 g/dl', min: 13.0, max: 14.6 },
  { id: 'hb_pct', panelId: 'CBC', label: 'Hb. %', unit: '%', normal: '', autoHint: 'Auto from Hb' },
  { id: 'plt', panelId: 'CBC', group: 'TOTAL COUNT', label: 'Platelets', unit: 'Lac/cumm', normal: '1.5 - 4.5 Lac/cumm', min: 1.5, max: 4.5 },
  { id: 'rbc', panelId: 'CBC', group: 'TOTAL COUNT', label: 'Erythrocytes (RBC)', unit: 'milli./cumm', normal: '4.0 - 5.8 mill/cumm', min: 4.0, max: 5.8 },
  { id: 'wbc', panelId: 'CBC', group: 'TOTAL COUNT', label: 'Leucocytes(WBC)', unit: '/cumm', normal: '4000 - 11000/cumm', min: 4000, max: 11000 },
  { id: 'neut', panelId: 'CBC', group: 'DIFFERENTIAL COUNT  OF  W.B.C', label: 'Neutrophil', unit: '%', normal: '40 - 70 %', min: 40, max: 70 },
  { id: 'lymph', panelId: 'CBC', group: 'DIFFERENTIAL COUNT  OF  W.B.C', label: 'Lymphocyte', unit: '%', normal: '20 - 40 %', min: 20, max: 40 },
  { id: 'eos', panelId: 'CBC', group: 'DIFFERENTIAL COUNT  OF  W.B.C', label: 'Eosinophil', unit: '%', normal: '01 - 05 %', min: 1, max: 5 },
  { id: 'mono', panelId: 'CBC', group: 'DIFFERENTIAL COUNT  OF  W.B.C', label: 'Monocyte', unit: '%', normal: '01 - 25 %', min: 1, max: 25 },
  { id: 'baso', panelId: 'CBC', group: 'DIFFERENTIAL COUNT  OF  W.B.C', label: 'Basophils', unit: '%', normal: '00 - 01 %', min: 0, max: 1 },
  { id: 'hct', panelId: 'CBC', group: 'OTHER  PARAMETERS', label: 'HCT(PCV)', unit: '%', normal: '35 - 55 %', min: 35, max: 55 },
  { id: 'mcv', panelId: 'CBC', group: 'OTHER  PARAMETERS', label: 'MCV', unit: 'fl', normal: '76 - 100 fl', min: 76, max: 100 },
  { id: 'mch', panelId: 'CBC', group: 'OTHER  PARAMETERS', label: 'MCH', unit: 'pg', normal: '27 - 32 pg', min: 27, max: 32 },
  { id: 'mchc', panelId: 'CBC', group: 'OTHER  PARAMETERS', label: 'MCHC', unit: 'g/dl', normal: '30 - 35 g/dl', min: 30, max: 35 },
  { id: 'abs_neut', panelId: 'CBC', group: 'ABSOLUTE  COUNT', label: 'Neutrophil', unit: '', normal: '4400 - 7700', min: 4400, max: 7700, autoHint: 'Auto from WBC × %' },
  { id: 'abs_lymph', panelId: 'CBC', group: 'ABSOLUTE  COUNT', label: 'Lymphocyte', unit: '', normal: '2200 - 4950', min: 2200, max: 4950, autoHint: 'Auto from WBC × %' },
  { id: 'abs_mono', panelId: 'CBC', group: 'ABSOLUTE  COUNT', label: 'Monocyte', unit: '', normal: '220 - 550', min: 220, max: 550, autoHint: 'Auto from WBC × %' },
  { id: 'abs_eos', panelId: 'CBC', group: 'ABSOLUTE  COUNT', label: 'Eosinophil', unit: '', normal: '110 - 660', min: 110, max: 660, autoHint: 'Auto from WBC × %' },
  { id: 'abs_baso', panelId: 'CBC', group: 'ABSOLUTE  COUNT', label: 'Basophils', unit: '', normal: '0 - 300', min: 0, max: 300, autoHint: 'Auto from WBC × %' },
  { id: 'rdw_cv', panelId: 'CBC', group: 'EXTENDED CBC INDICES', label: 'RDW-CV', unit: '%', normal: '11.5 - 14.5 %', min: 11.5, max: 14.5 },
  { id: 'mpv', panelId: 'CBC', group: 'EXTENDED CBC INDICES', label: 'MPV (Mean Platelet Vol)', unit: 'fl', normal: '7.5 - 11.5 fl', min: 7.5, max: 11.5 },
  { id: 'retic_count', panelId: 'CBC', group: 'EXTENDED CBC INDICES', label: 'Reticulocyte Count', unit: '%', normal: '0.5 - 2.5 %', min: 0.5, max: 2.5 },
  { id: 'aec', panelId: 'CBC', group: 'EXTENDED CBC INDICES', label: 'AEC (Abs. Eosinophil)', unit: '/cumm', normal: '40 - 440 /cumm', min: 40, max: 440 },
  { id: 'peripheral_smear', panelId: 'CBC', group: 'EXTENDED CBC INDICES', label: 'Peripheral Blood Smear', unit: '', normal: 'Normocytic Normochromic', kind: 'QUAL', options: ['Normocytic Normochromic', 'Microcytic Hypochromic', 'Macrocytic', 'Dimorphic'], abnormal: ['microcytic', 'hypochromic', 'macrocytic', 'dimorphic'] },

  // Sugar
  { id: 'fbs', panelId: 'SUGAR', label: 'Fasting Blood Sugar (FBS)', unit: 'mg/dl', normal: '70 - 110 mg/dl', min: 70, max: 110 },
  { id: 'ppbs', panelId: 'SUGAR', label: 'Post Prandial Sugar (PPBS)', unit: 'mg/dl', normal: '70 - 140 mg/dl', min: 70, max: 140 },
  { id: 'rbs', panelId: 'SUGAR', label: 'Random Blood Sugar (RBS)', unit: 'mg/dl', normal: '70 - 140 mg/dl', min: 70, max: 140 },
  { id: 'hba1c', panelId: 'SUGAR', label: 'HbA1c (Glycated Hb)', unit: '%', normal: '4.0 - 5.6 %', min: 4.0, max: 5.6 },
  { id: 'avg_blood_glucose', panelId: 'SUGAR', label: 'Estimated Avg Glucose (eAG)', unit: 'mg/dl', normal: '70 - 126 mg/dl', min: 70, max: 126, autoHint: 'Auto from HbA1c' },
  { id: 'ogtt_1hr', panelId: 'SUGAR', group: 'GTT & INSULIN', label: 'OGTT 1 Hr (75g Glucose)', unit: 'mg/dl', normal: '70 - 180 mg/dl', min: 70, max: 180 },
  { id: 'ogtt_2hr', panelId: 'SUGAR', group: 'GTT & INSULIN', label: 'OGTT 2 Hr (75g Glucose)', unit: 'mg/dl', normal: '70 - 140 mg/dl', min: 70, max: 140 },
  { id: 'fasting_insulin', panelId: 'SUGAR', group: 'GTT & INSULIN', label: 'Fasting Insulin', unit: 'uIU/ml', normal: '2.6 - 24.9 uIU/ml', min: 2.6, max: 24.9 },

  // LFT (SGPT / SGOT prominent)
  { id: 'sgpt', panelId: 'LFT', group: 'LIVER ENZYMES (SGPT / SGOT)', label: 'SGPT (ALT)', unit: 'U/L', normal: '0 - 45 U/L', min: 0, max: 45 },
  { id: 'sgot', panelId: 'LFT', group: 'LIVER ENZYMES (SGPT / SGOT)', label: 'SGOT (AST)', unit: 'U/L', normal: '0 - 40 U/L', min: 0, max: 40 },
  { id: 'sgot_sgpt_ratio', panelId: 'LFT', group: 'LIVER ENZYMES (SGPT / SGOT)', label: 'SGOT / SGPT Ratio', unit: '', normal: '0.8 - 1.5', min: 0.8, max: 1.5, autoHint: 'Auto: SGOT / SGPT' },
  { id: 'alp', panelId: 'LFT', group: 'LIVER ENZYMES (SGPT / SGOT)', label: 'Alkaline Phosphatase (ALP)', unit: 'U/L', normal: '44 - 147 U/L', min: 44, max: 147 },
  { id: 'ggt', panelId: 'LFT', group: 'LIVER ENZYMES (SGPT / SGOT)', label: 'GGT (Gamma-GT)', unit: 'U/L', normal: '0 - 55 U/L', min: 0, max: 55 },
  { id: 'bili_total', panelId: 'LFT', group: 'BILIRUBIN', label: 'Total Bilirubin', unit: 'mg/dl', normal: '0.2 - 1.2 mg/dl', min: 0.2, max: 1.2 },
  { id: 'bili_direct', panelId: 'LFT', group: 'BILIRUBIN', label: 'Direct Bilirubin', unit: 'mg/dl', normal: '0.0 - 0.3 mg/dl', min: 0.0, max: 0.3 },
  { id: 'bili_indirect', panelId: 'LFT', group: 'BILIRUBIN', label: 'Indirect Bilirubin', unit: 'mg/dl', normal: '0.2 - 0.9 mg/dl', min: 0.2, max: 0.9, autoHint: 'Auto: Total - Direct' },
  { id: 'total_protein', panelId: 'LFT', group: 'SERUM PROTEINS', label: 'Total Protein', unit: 'g/dl', normal: '6.0 - 8.3 g/dl', min: 6.0, max: 8.3 },
  { id: 'albumin', panelId: 'LFT', group: 'SERUM PROTEINS', label: 'Albumin', unit: 'g/dl', normal: '3.5 - 5.2 g/dl', min: 3.5, max: 5.2 },
  { id: 'globulin', panelId: 'LFT', group: 'SERUM PROTEINS', label: 'Globulin', unit: 'g/dl', normal: '2.0 - 3.5 g/dl', min: 2.0, max: 3.5, autoHint: 'Auto: Protein - Albumin' },
  { id: 'ag_ratio', panelId: 'LFT', group: 'SERUM PROTEINS', label: 'A / G Ratio', unit: '', normal: '1.0 - 2.2', min: 1.0, max: 2.2, autoHint: 'Auto: Albumin / Globulin' },

  // KFT & Electrolytes
  { id: 'urea', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Blood Urea', unit: 'mg/dl', normal: '15 - 45 mg/dl', min: 15, max: 45 },
  { id: 'bun', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Blood Urea Nitrogen (BUN)', unit: 'mg/dl', normal: '7 - 20 mg/dl', min: 7, max: 20, autoHint: 'Auto: Urea / 2.14' },
  { id: 'creatinine', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Serum Creatinine', unit: 'mg/dl', normal: '0.6 - 1.3 mg/dl', min: 0.6, max: 1.3 },
  { id: 'uric_acid', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Serum Uric Acid', unit: 'mg/dl', normal: '3.5 - 7.2 mg/dl', min: 3.5, max: 7.2 },
  { id: 'egfr', panelId: 'KFT', group: 'RENAL PROFILE', label: 'eGFR (Kidney Filtration)', unit: 'mL/min', normal: '60 - 120 mL/min', min: 60, max: 120 },
  { id: 'sodium', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Sodium (Na+)', unit: 'mEq/L', normal: '135 - 145 mEq/L', min: 135, max: 145 },
  { id: 'potassium', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Potassium (K+)', unit: 'mEq/L', normal: '3.5 - 5.1 mEq/L', min: 3.5, max: 5.1 },
  { id: 'chloride', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Chloride (Cl-)', unit: 'mEq/L', normal: '98 - 107 mEq/L', min: 98, max: 107 },
  { id: 'calcium', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Calcium', unit: 'mg/dl', normal: '8.5 - 10.5 mg/dl', min: 8.5, max: 10.5 },
  { id: 'phosphorus', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Phosphorus', unit: 'mg/dl', normal: '2.5 - 4.5 mg/dl', min: 2.5, max: 4.5 },
  { id: 'magnesium', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Magnesium', unit: 'mg/dl', normal: '1.7 - 2.4 mg/dl', min: 1.7, max: 2.4 },

  // Lipid
  { id: 'chol_total', panelId: 'LIPID', label: 'Total Cholesterol', unit: 'mg/dl', normal: '0 - 200 mg/dl', min: 0, max: 200 },
  { id: 'triglycerides', panelId: 'LIPID', label: 'Triglycerides', unit: 'mg/dl', normal: '0 - 150 mg/dl', min: 0, max: 150 },
  { id: 'hdl', panelId: 'LIPID', label: 'HDL Cholesterol', unit: 'mg/dl', normal: '40 - 60 mg/dl', min: 40, max: 60 },
  { id: 'vldl', panelId: 'LIPID', label: 'VLDL Cholesterol', unit: 'mg/dl', normal: '5 - 30 mg/dl', min: 5, max: 30, autoHint: 'Auto: TG / 5' },
  { id: 'ldl', panelId: 'LIPID', label: 'LDL Cholesterol', unit: 'mg/dl', normal: '0 - 100 mg/dl', min: 0, max: 100, autoHint: 'Auto: Total - HDL - VLDL' },
  { id: 'non_hdl', panelId: 'LIPID', label: 'Non-HDL Cholesterol', unit: 'mg/dl', normal: '0 - 130 mg/dl', min: 0, max: 130, autoHint: 'Auto: Total - HDL' },
  { id: 'chol_hdl_ratio', panelId: 'LIPID', label: 'Total Chol / HDL Ratio', unit: '', normal: '0 - 4.5', min: 0, max: 4.5, autoHint: 'Auto: Total / HDL' },
  { id: 'ldl_hdl_ratio', panelId: 'LIPID', label: 'LDL / HDL Ratio', unit: '', normal: '0 - 3.5', min: 0, max: 3.5, autoHint: 'Auto: LDL / HDL' },

  // Thyroid & Hormones
  { id: 't3', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'T3 (Triiodothyronine)', unit: 'ng/dl', normal: '80 - 200 ng/dl', min: 80, max: 200 },
  { id: 't4', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'T4 (Thyroxine)', unit: 'ug/dl', normal: '4.5 - 12.0 ug/dl', min: 4.5, max: 12.0 },
  { id: 'tsh', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'TSH', unit: 'uIU/ml', normal: '0.4 - 4.5 uIU/ml', min: 0.4, max: 4.5 },
  { id: 'ft3', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'Free T3 (FT3)', unit: 'pg/ml', normal: '2.0 - 4.4 pg/ml', min: 2.0, max: 4.4 },
  { id: 'ft4', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'Free T4 (FT4)', unit: 'ng/dl', normal: '0.9 - 1.7 ng/dl', min: 0.9, max: 1.7 },
  { id: 'anti_tpo', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'Anti-TPO Antibody', unit: 'IU/ml', normal: '0 - 35 IU/ml', min: 0, max: 35 },
  { id: 'prolactin', panelId: 'THYROID', group: 'REPRODUCTIVE & PREGNANCY', label: 'Serum Prolactin', unit: 'ng/ml', normal: '4.0 - 25.0 ng/ml', min: 4.0, max: 25.0 },
  { id: 'lh', panelId: 'THYROID', group: 'REPRODUCTIVE & PREGNANCY', label: 'LH (Luteinizing Hormone)', unit: 'mIU/ml', normal: '1.5 - 12.0 mIU/ml', min: 1.5, max: 12.0 },
  { id: 'fsh', panelId: 'THYROID', group: 'REPRODUCTIVE & PREGNANCY', label: 'FSH', unit: 'mIU/ml', normal: '1.5 - 12.5 mIU/ml', min: 1.5, max: 12.5 },
  { id: 'testosterone', panelId: 'THYROID', group: 'REPRODUCTIVE & PREGNANCY', label: 'Total Testosterone', unit: 'ng/dl', normal: '250 - 850 ng/dl', min: 250, max: 850 },
  { id: 'beta_hcg', panelId: 'THYROID', group: 'REPRODUCTIVE & PREGNANCY', label: 'Serum Beta-hCG', unit: 'mIU/ml', normal: '0.0 - 5.0 mIU/ml', min: 0, max: 5.0 },
  { id: 'upt', panelId: 'THYROID', group: 'REPRODUCTIVE & PREGNANCY', label: 'Urine Pregnancy Test (UPT)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE', 'Weakly Positive'], abnormal: ['positive'] },

  // Serology
  { id: 'malaria_mp', panelId: 'FEVER_SEROLOGY', label: 'Malaria Antigen Test (Rapid)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE', 'Positive (Pv)', 'Positive (Pf)'], abnormal: ['positive', 'detected'] },
  { id: 'malaria_slide', panelId: 'FEVER_SEROLOGY', label: 'Malaria Parasite (MP Slide)', unit: '', normal: 'Not Seen', kind: 'QUAL', options: ['Not Seen', 'P. Vivax Seen', 'P. Falciparum Seen'], abnormal: ['vivax', 'falciparum', 'seen', 'positive'] },
  { id: 'dengue_ns1', panelId: 'FEVER_SEROLOGY', label: 'Dengue NS1 Antigen', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive', 'reactive'] },
  { id: 'dengue_igm_igg', panelId: 'FEVER_SEROLOGY', label: 'Dengue IgG / IgM', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'IgM Positive', 'IgG Positive'], abnormal: ['positive', 'reactive'] },
  { id: 'typhidot', panelId: 'FEVER_SEROLOGY', label: 'Typhidot (IgM / IgG)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'IgM Positive', 'IgG Positive'], abnormal: ['positive'] },
  { id: 'chikungunya', panelId: 'FEVER_SEROLOGY', label: 'Chikungunya IgM', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive', 'reactive'] },
  { id: 'scrub_typhus', panelId: 'FEVER_SEROLOGY', label: 'Scrub Typhus Antibody', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive', 'reactive'] },
  { id: 'crp', panelId: 'FEVER_SEROLOGY', group: 'INFLAMMATION & SEROLOGY', label: 'CRP (C-Reactive Protein)', unit: 'mg/L', normal: '0.0 - 6.0 mg/L', min: 0, max: 6 },
  { id: 'ra_factor', panelId: 'FEVER_SEROLOGY', group: 'INFLAMMATION & SEROLOGY', label: 'RA Factor', unit: '', normal: 'Negative (< 20)', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive', 'reactive'] },
  { id: 'aso_titre', panelId: 'FEVER_SEROLOGY', group: 'INFLAMMATION & SEROLOGY', label: 'ASO Titre', unit: 'IU/ml', normal: '0 - 200 IU/ml', min: 0, max: 200 },
  { id: 'hbsag', panelId: 'FEVER_SEROLOGY', group: 'VIRAL MARKERS', label: 'HBsAg', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'hcv', panelId: 'FEVER_SEROLOGY', group: 'VIRAL MARKERS', label: 'Anti-HCV', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'hiv', panelId: 'FEVER_SEROLOGY', group: 'VIRAL MARKERS', label: 'HIV I & II', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'vdrl', panelId: 'FEVER_SEROLOGY', group: 'VIRAL MARKERS', label: 'VDRL', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'mantoux', panelId: 'FEVER_SEROLOGY', group: 'TB & INFECTIOUS SCREENING', label: 'Mantoux / Tuberculin Test', unit: '', normal: 'Negative (<10 mm)', kind: 'QUAL', options: ['Negative', 'Positive (>10 mm)'], abnormal: ['positive'] },
  { id: 'sputum_afb', panelId: 'FEVER_SEROLOGY', group: 'TB & INFECTIOUS SCREENING', label: 'Sputum for AFB', unit: '', normal: 'Not Seen (Negative)', kind: 'QUAL', options: ['Not Seen (Negative)', 'AFB Seen (Positive)'], abnormal: ['positive', 'afb seen'] },

  // Widal
  { id: 'widal_result', panelId: 'WIDAL', label: 'WIDAL TEST', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['POSITIVE', 'NEGATIVE'], abnormal: ['positive'] },
  { id: 'widal_o', panelId: 'WIDAL', label: 'S. Typhi  " O "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: 'widal_h', panelId: 'WIDAL', label: 'S. Typhi  " H "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: 'widal_ah', panelId: 'WIDAL', label: 'S. Para Typhi  " A H "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: 'widal_bh', panelId: 'WIDAL', label: 'S. Para Typhi  " B H "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },

  // Vitamins, Iron, Cardiac & Pancreatic
  { id: 'vit_d', panelId: 'VIT_CARDIAC', group: 'VITAMINS & IRON PROFILE', label: 'Vitamin D (25-OH)', unit: 'ng/ml', normal: '30 - 100 ng/ml', min: 30, max: 100 },
  { id: 'vit_b12', panelId: 'VIT_CARDIAC', group: 'VITAMINS & IRON PROFILE', label: 'Vitamin B12', unit: 'pg/ml', normal: '200 - 900 pg/ml', min: 200, max: 900 },
  { id: 'folate', panelId: 'VIT_CARDIAC', group: 'VITAMINS & IRON PROFILE', label: 'Folic Acid (Folate)', unit: 'ng/ml', normal: '3.0 - 17.0 ng/ml', min: 3.0, max: 17.0 },
  { id: 'serum_iron', panelId: 'VIT_CARDIAC', group: 'VITAMINS & IRON PROFILE', label: 'Serum Iron', unit: 'ug/dl', normal: '50 - 170 ug/dl', min: 50, max: 170 },
  { id: 'tibc', panelId: 'VIT_CARDIAC', group: 'VITAMINS & IRON PROFILE', label: 'TIBC', unit: 'ug/dl', normal: '250 - 450 ug/dl', min: 250, max: 450 },
  { id: 'ferritin', panelId: 'VIT_CARDIAC', group: 'VITAMINS & IRON PROFILE', label: 'Serum Ferritin', unit: 'ng/ml', normal: '20 - 250 ng/ml', min: 20, max: 250 },
  { id: 'transferrin_sat', panelId: 'VIT_CARDIAC', group: 'VITAMINS & IRON PROFILE', label: 'Transferrin Saturation', unit: '%', normal: '20 - 50 %', min: 20, max: 50, autoHint: 'Auto: Iron / TIBC × 100' },
  { id: 'amylase', panelId: 'VIT_CARDIAC', group: 'CARDIAC & PANCREATIC ENZYMES', label: 'Serum Amylase', unit: 'U/L', normal: '28 - 100 U/L', min: 28, max: 100 },
  { id: 'lipase', panelId: 'VIT_CARDIAC', group: 'CARDIAC & PANCREATIC ENZYMES', label: 'Serum Lipase', unit: 'U/L', normal: '0 - 60 U/L', min: 0, max: 60 },
  { id: 'cpk_total', panelId: 'VIT_CARDIAC', group: 'CARDIAC & PANCREATIC ENZYMES', label: 'CPK Total', unit: 'U/L', normal: '24 - 195 U/L', min: 24, max: 195 },
  { id: 'cpk_mb', panelId: 'VIT_CARDIAC', group: 'CARDIAC & PANCREATIC ENZYMES', label: 'CPK-MB', unit: 'U/L', normal: '0 - 25 U/L', min: 0, max: 25 },
  { id: 'ldh', panelId: 'VIT_CARDIAC', group: 'CARDIAC & PANCREATIC ENZYMES', label: 'Serum LDH', unit: 'U/L', normal: '135 - 225 U/L', min: 135, max: 225 },
  { id: 'troponin_i', panelId: 'VIT_CARDIAC', group: 'CARDIAC & PANCREATIC ENZYMES', label: 'Troponin-I (Rapid)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive'] },
  { id: 'd_dimer', panelId: 'VIT_CARDIAC', group: 'CARDIAC & PANCREATIC ENZYMES', label: 'D-Dimer', unit: 'ng/ml', normal: '0 - 500 ng/ml', min: 0, max: 500 },
  { id: 'psa_total', panelId: 'VIT_CARDIAC', group: 'CARDIAC & PANCREATIC ENZYMES', label: 'Total PSA', unit: 'ng/ml', normal: '0.0 - 4.0 ng/ml', min: 0, max: 4.0 },

  // Urine R/E
  { id: 'urine_colour', panelId: 'URINE', group: 'PHYSICAL EXAMINATION', label: 'Colour', unit: '', normal: 'Pale Yellow', kind: 'QUAL', options: ['Pale Yellow', 'Yellow', 'Dark Yellow', 'Reddish'], abnormal: ['reddish', 'cloudy'] },
  { id: 'urine_appearance', panelId: 'URINE', group: 'PHYSICAL EXAMINATION', label: 'Appearance', unit: '', normal: 'Clear', kind: 'QUAL', options: ['Clear', 'Slightly Turbid', 'Turbid'], abnormal: ['turbid'] },
  { id: 'urine_sp_gravity', panelId: 'URINE', group: 'PHYSICAL EXAMINATION', label: 'Specific Gravity', unit: '', normal: '1.005 - 1.030', min: 1.005, max: 1.030 },
  { id: 'urine_ph', panelId: 'URINE', group: 'PHYSICAL EXAMINATION', label: 'Urine pH', unit: '', normal: '5.0 - 7.5', min: 5.0, max: 7.5 },
  { id: 'urine_sugar', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Urine Sugar', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Trace', '+', '++', '+++'], abnormal: ['trace', '+'] },
  { id: 'urine_albumin', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Urine Albumin (Protein)', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Trace', '+', '++', '+++'], abnormal: ['trace', '+'] },
  { id: 'urine_ketone', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Ketone Bodies', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Present'], abnormal: ['present', 'positive'] },
  { id: 'urine_bile_salts', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Bile Salts', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Present'], abnormal: ['present', 'positive'] },
  { id: 'urine_bile_pigments', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Bile Pigments', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Present'], abnormal: ['present', 'positive'] },
  { id: 'urine_urobilinogen', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Urobilinogen', unit: '', normal: 'Normal', kind: 'QUAL', options: ['Normal', 'Increased'], abnormal: ['increased', 'positive'] },
  { id: 'urine_pus_cells', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Pus Cells', unit: '/hpf', normal: '0 - 5 /hpf', min: 0, max: 5 },
  { id: 'urine_rbc', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'RBCs', unit: '/hpf', normal: '0 - 2 /hpf', min: 0, max: 2 },
  { id: 'urine_epi_cells', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Epithelial Cells', unit: '/hpf', normal: '0 - 5 /hpf', min: 0, max: 5 },
  { id: 'urine_crystals', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Crystals / Casts', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Ca-Oxalate Seen', 'Amorphous Urates'], abnormal: ['seen', 'present'] },
  { id: 'urine_bacteria', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Bacteria', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Few Seen', 'Plenty Seen'], abnormal: ['seen', 'plenty', 'present'] },
  { id: 'urine_culture', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Urine Culture & Sensitivity', unit: '', normal: 'No Growth', kind: 'QUAL', options: ['No Growth', 'E. coli Grown', 'Klebsiella Grown'], abnormal: ['grown', 'positive'] },

  // Stool & Semen
  { id: 'stool_colour', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Stool Colour', unit: '', normal: 'Yellowish Brown', kind: 'QUAL', options: ['Yellowish Brown', 'Brown', 'Greenish', 'Blackish'], abnormal: ['blackish', 'reddish'] },
  { id: 'stool_consistency', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Consistency', unit: '', normal: 'Semi-Solid', kind: 'QUAL', options: ['Semi-Solid', 'Formed', 'Loose', 'Watery'], abnormal: ['watery', 'loose'] },
  { id: 'stool_mucus', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Mucus', unit: '', normal: 'Absent', kind: 'QUAL', options: ['Absent', 'Present'], abnormal: ['present'] },
  { id: 'stool_occult_blood', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Occult Blood', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive'] },
  { id: 'stool_pus_cells', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Stool Pus Cells', unit: '/hpf', normal: '0 - 2 /hpf', min: 0, max: 2 },
  { id: 'stool_rbc', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Stool RBCs', unit: '/hpf', normal: '0 - 1 /hpf', min: 0, max: 1 },
  { id: 'stool_ova_cyst', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Ova / Cyst', unit: '', normal: 'Not Seen', kind: 'QUAL', options: ['Not Seen', 'E. histolytica Seen', 'Giardia Seen'], abnormal: ['histolytica', 'giardia', 'positive'] },
  { id: 'semen_volume', panelId: 'STOOL_SEMEN', group: 'SEMEN ANALYSIS', label: 'Semen Volume', unit: 'ml', normal: '1.5 - 5.0 ml', min: 1.5, max: 5.0 },
  { id: 'semen_ph', panelId: 'STOOL_SEMEN', group: 'SEMEN ANALYSIS', label: 'Semen pH', unit: '', normal: '7.2 - 8.0', min: 7.2, max: 8.0 },
  { id: 'semen_liquefaction', panelId: 'STOOL_SEMEN', group: 'SEMEN ANALYSIS', label: 'Liquefaction Time', unit: 'min', normal: '15 - 30 min', min: 15, max: 30 },
  { id: 'semen_count', panelId: 'STOOL_SEMEN', group: 'SEMEN ANALYSIS', label: 'Sperm Count', unit: 'mill/ml', normal: '15 - 150 mill/ml', min: 15, max: 150 },
  { id: 'semen_motility', panelId: 'STOOL_SEMEN', group: 'SEMEN ANALYSIS', label: 'Active Motility', unit: '%', normal: '40 - 100 %', min: 40, max: 100 },
  { id: 'semen_morphology', panelId: 'STOOL_SEMEN', group: 'SEMEN ANALYSIS', label: 'Normal Morphology', unit: '%', normal: '4 - 100 %', min: 4, max: 100 },
  { id: 'semen_pus_cells', panelId: 'STOOL_SEMEN', group: 'SEMEN ANALYSIS', label: 'Semen Pus Cells', unit: '/hpf', normal: '0 - 5 /hpf', min: 0, max: 5 },

  // Coag & Blood Grp
  { id: 'esr', panelId: 'HAEM_COAG', group: 'HAEMATOLOGY EXTRA', label: 'ESR (Westergren)', unit: 'mm/1st hr', normal: '0 - 20 mm/1st hr', min: 0, max: 20 },
  { id: 'blood_group', panelId: 'HAEM_COAG', group: 'HAEMATOLOGY EXTRA', label: 'Blood Group (ABO)', unit: '', normal: '-', kind: 'QUAL', options: ['O', 'A', 'B', 'AB'] },
  { id: 'rh_factor', panelId: 'HAEM_COAG', group: 'HAEMATOLOGY EXTRA', label: 'Rh Factor', unit: '', normal: '-', kind: 'QUAL', options: ['Positive', 'Negative'] },
  { id: 'sickling_test', panelId: 'HAEM_COAG', group: 'HAEMATOLOGY EXTRA', label: 'Sickling Test', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive'] },
  { id: 'coombs_direct', panelId: 'HAEM_COAG', group: 'HAEMATOLOGY EXTRA', label: 'Direct Coombs Test (DCT)', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive'] },
  { id: 'coombs_indirect', panelId: 'HAEM_COAG', group: 'HAEMATOLOGY EXTRA', label: 'Indirect Coombs Test (ICT)', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive'] },
  { id: 'bleeding_time', panelId: 'HAEM_COAG', group: 'COAGULATION PROFILE', label: 'Bleeding Time (BT)', unit: 'min', normal: '1 - 5 min', min: 1, max: 5 },
  { id: 'clotting_time', panelId: 'HAEM_COAG', group: 'COAGULATION PROFILE', label: 'Clotting Time (CT)', unit: 'min', normal: '4 - 10 min', min: 4, max: 10 },
  { id: 'pt_sec', panelId: 'HAEM_COAG', group: 'COAGULATION PROFILE', label: 'Prothrombin Time (PT)', unit: 'sec', normal: '11 - 15 sec', min: 11, max: 15 },
  { id: 'inr', panelId: 'HAEM_COAG', group: 'COAGULATION PROFILE', label: 'INR', unit: '', normal: '0.8 - 1.2', min: 0.8, max: 1.2 },
  { id: 'aptt', panelId: 'HAEM_COAG', group: 'COAGULATION PROFILE', label: 'aPTT', unit: 'sec', normal: '25 - 36 sec', min: 25, max: 36 }
];

export function todayDDMMYYYY() {
  const d = new Date();
  const dd = String(d.getDate()).padStart(2, '0');
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  return `${dd}/${mm}/${d.getFullYear()}`;
}

export function todayIso() {
  const d = new Date();
  const dd = String(d.getDate()).padStart(2, '0');
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  return `${d.getFullYear()}-${mm}-${dd}`;
}

export function ddMMyyyyToIso(str) {
  const m = /^(\d{1,2})[/-](\d{1,2})[/-](\d{4})$/.exec((str || '').trim());
  if (!m) return todayIso();
  return `${m[3]}-${m[2].padStart(2, '0')}-${m[1].padStart(2, '0')}`;
}

export function normalizeDoctorName(name) {
  return (name || '').trim().toLowerCase().replace(/^dr\.?\s*/, '').replace(/\s+/g, ' ').trim();
}

export function displayDoctorName(name) {
  const t = (name || '').trim();
  return t ? t : 'Self / Direct';
}

export function widalCellsFor(raw) {
  const val = (raw || '').trim().toUpperCase();
  if (!val || val === 'NEGATIVE' || val === 'NEG') return [false, false, false, false, false, false];
  const idx = WIDAL_DILUTIONS.indexOf(val);
  if (idx >= 0) return WIDAL_DILUTIONS.map((_, i) => i <= idx);
  if (val.includes('(+)')) {
    const parts = val.split(',');
    if (parts.length === 6) return parts.map(p => p.trim() === '(+)');
  }
  return [false, false, false, false, false, false];
}

export function toggleWidalCell(raw, colIdx) {
  const cells = widalCellsFor(raw);
  const nextPos = !cells[colIdx];
  const targetIdx = nextPos ? colIdx : colIdx - 1;
  return targetIdx < 0 ? 'NEGATIVE' : WIDAL_DILUTIONS[targetIdx];
}

export function widalOverallResult(values) {
  if ((values.widal_result || '').trim()) return values.widal_result.trim().toUpperCase();
  const anySig = WIDAL_ANTIGENS.some(a => {
    const cells = widalCellsFor(values[a.id]);
    return cells[2] || cells[3] || cells[4] || cells[5];
  });
  return anySig ? 'POSITIVE' : 'NEGATIVE';
}

export function evaluateTest(def, rawValue) {
  const trimmed = (rawValue || '').trim();
  if (!trimmed) return { flag: 'NORMAL', red: false, display: '' };

  if (def.kind === 'QUAL') {
    const lower = trimmed.toLowerCase();
    const isNegative = lower.includes('non-reactive') || lower.includes('negative') || lower === 'nil';
    const red = !isNegative && (def.abnormal || []).some(k => lower.includes(k));
    return { flag: 'NORMAL', red, display: trimmed };
  }

  const num = Number(trimmed);
  if (Number.isNaN(num) || def.min == null || def.max == null) {
    return { flag: 'NORMAL', red: false, display: trimmed };
  }
  if (num > def.max) return { flag: 'HIGH', red: true, display: `↑${trimmed}` };
  if (num < def.min) return { flag: 'LOW', red: true, display: `↓${trimmed}` };
  return { flag: 'NORMAL', red: false, display: trimmed };
}

export function applyAutoCalculations(values, changedId) {
  const next = { ...values };
  const num = id => {
    const v = parseFloat(next[id]);
    return Number.isFinite(v) ? v : null;
  };

  if (changedId === 'hb') {
    const hb = num('hb');
    if (hb != null) next.hb_pct = ((hb / 14.6) * 100).toFixed(2);
  }
  if (['wbc', 'neut', 'lymph', 'mono', 'eos', 'baso'].includes(changedId)) {
    const wbc = num('wbc');
    if (wbc != null) {
      const pairs = [['neut', 'abs_neut'], ['lymph', 'abs_lymph'], ['mono', 'abs_mono'], ['eos', 'abs_eos'], ['baso', 'abs_baso']];
      pairs.forEach(([pctKey, absKey]) => {
        const p = num(pctKey);
        if (p != null) next[absKey] = String(Math.round((wbc * p) / 100));
      });
    }
  }
  if (changedId === 'sgot' || changedId === 'sgpt') {
    const sgot = num('sgot'), sgpt = num('sgpt');
    if (sgot != null && sgpt != null && sgpt > 0) next.sgot_sgpt_ratio = (sgot / sgpt).toFixed(2);
  }
  if (changedId === 'bili_total' || changedId === 'bili_direct') {
    const t = num('bili_total'), d = num('bili_direct');
    if (t != null && d != null && t >= d) next.bili_indirect = (t - d).toFixed(2);
  }
  if (changedId === 'total_protein' || changedId === 'albumin') {
    const tp = num('total_protein'), alb = num('albumin');
    if (tp != null && alb != null && tp > alb) {
      const glob = tp - alb;
      next.globulin = glob.toFixed(2);
      if (glob > 0) next.ag_ratio = (alb / glob).toFixed(2);
    }
  }
  if (changedId === 'hba1c') {
    const a1c = num('hba1c');
    if (a1c != null && a1c > 2) next.avg_blood_glucose = String(Math.max(0, Math.round(28.7 * a1c - 46.7)));
  }
  if (changedId === 'urea') {
    const u = num('urea');
    if (u != null) next.bun = (u / 2.14).toFixed(1);
  }
  if (['chol_total', 'triglycerides', 'hdl'].includes(changedId)) {
    const tc = num('chol_total'), tg = num('triglycerides'), hdl = num('hdl');
    if (tg != null) next.vldl = (tg / 5).toFixed(1);
    const vldl = num('vldl');
    if (tc != null && hdl != null && vldl != null) {
      const ldl = Math.max(0, tc - hdl - vldl);
      next.ldl = ldl.toFixed(1);
      if (hdl > 0) next.ldl_hdl_ratio = (ldl / hdl).toFixed(2);
    }
    if (tc != null && hdl != null && hdl > 0) {
      next.non_hdl = Math.max(0, tc - hdl).toFixed(1);
      next.chol_hdl_ratio = (tc / hdl).toFixed(2);
    }
  }
  if (changedId === 'serum_iron' || changedId === 'tibc') {
    const iron = num('serum_iron'), tibc = num('tibc');
    if (iron != null && tibc != null && tibc > 0) next.transferrin_sat = ((iron / tibc) * 100).toFixed(1);
  }
  if (['widal_o', 'widal_h', 'widal_ah', 'widal_bh'].includes(changedId)) {
    const anySig = WIDAL_ANTIGENS.some(a => {
      const c = widalCellsFor(next[a.id]);
      return c[2] || c[3] || c[4] || c[5];
    });
    next.widal_result = anySig ? 'POSITIVE' : 'NEGATIVE';
  }
  return next;
}

export function extractDaySegment(displayDate) {
  const s = (displayDate || '').trim();
  const dmy = /^(\d{1,2})[/\-.](\d{1,2})[/\-.](\d{4})$/.exec(s);
  if (dmy) {
    const day = parseInt(dmy[1], 10);
    if (day >= 1 && day <= 31) return String(day).padStart(2, '0');
  }
  const iso = /^\d{4}-(\d{2})-(\d{2})$/.exec(s);
  if (iso) return iso[2];
  return String(new Date().getDate()).padStart(2, '0');
}

export function defaultMuPatientCode(dateDisplay = todayDDMMYYYY(), sequence = 1) {
  const day = extractDaySegment(dateDisplay);
  const seq = String(Math.max(1, sequence)).padStart(2, '0');
  return `140/${day}/MU${seq}`;
}

export function extractMuNumber(code) {
  const m = /(?:^|[^A-Z0-9])MU0*([0-9]+)$/i.exec((code || '').trim());
  return m ? parseInt(m[1], 10) : 0;
}

export function nextMuPatientCode(reports, localHighWater = 0, targetDateDisplay = todayDDMMYYYY()) {
  const targetIso = ddMMyyyyToIso(targetDateDisplay);
  const daySegment = targetIso.split('-')[2] || extractDaySegment(targetDateDisplay);
  let maxNum = localHighWater || 0;
  (reports || []).forEach(r => {
    const reportIso = (r.reportDateIso || '').trim() || ddMMyyyyToIso(r.receivedOn || r.reportedOn || '');
    if (reportIso === targetIso) {
      const n = extractMuNumber(r.patientCode);
      if (n > maxNum) maxNum = n;
    }
  });
  return `140/${daySegment}/MU${String(maxNum + 1).padStart(2, '0')}`;
}

export function activePanelsFor(values) {
  const set = new Set();
  ALL_TESTS.forEach(t => {
    if ((values[t.id] || '').trim()) set.add(t.panelId);
  });
  return PANELS.filter(p => set.has(p.id)).map(p => p.id);
}

export function countAbnormalFlags(values) {
  let count = 0;
  ALL_TESTS.forEach(t => {
    const v = values[t.id];
    if (v && evaluateTest(t, v).red) count++;
  });
  return count;
}

export function sampleForPanel(panelId) {
  if (panelId === 'LFT') {
    return {
      patientName: 'BISHEMBER KUMAR', age: '32', sex: 'Male',
      referredBy: 'Dr. MANISH KUMAR', patientCode: '140/26/MU01',
      values: { sgpt: '38', sgot: '34', sgot_sgpt_ratio: '0.89', alp: '96', ggt: '28', bili_total: '0.9', bili_direct: '0.2', bili_indirect: '0.70', total_protein: '7.1', albumin: '4.2', globulin: '2.90', ag_ratio: '1.45' }
    };
  }
  if (panelId === 'WIDAL') {
    return {
      patientName: 'RAJIV KUMAR SINGH', age: '--', sex: 'Male',
      referredBy: 'Dr. R.S PANDIT', patientCode: '140/12/MU03',
      values: { malaria_mp: 'NEGATIVE', widal_result: 'POSITIVE', widal_o: '1:320', widal_h: '1:80', widal_ah: 'NEGATIVE', widal_bh: 'NEGATIVE' }
    };
  }
  return {
    patientName: 'BISHEMBER KUMAR', age: '32', sex: 'Male',
    referredBy: 'Dr. MANISH KUMAR', patientCode: '140/26/MU01',
    values: {
      hb: '13.85', hb_pct: '94.87', plt: '1.94', rbc: '4.45', wbc: '10900',
      neut: '56', lymph: '37', eos: '06', mono: '01', baso: '00',
      hct: '40.8', mcv: '91.7', mch: '31.1', mchc: '33.9',
      abs_neut: '6104', abs_lymph: '4033', abs_mono: '654', abs_eos: '109', abs_baso: '0'
    }
  };
}
