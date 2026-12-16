// Exact parity catalog with Android CbcModels.kt so Android & Desktop Web sync 100% cleanly
import {
  CS_COLONY,
  CS_INCUBATION,
  CS_INTERPRETATION,
  CS_METHOD,
  CS_ORGANISM,
  CS_RESULT,
  CS_SPECIMEN,
  CULTURE_ALL_KEYS,
  CULTURE_COLONIES,
  CULTURE_INCUBATIONS,
  CULTURE_ORGANISMS,
  CULTURE_PRESETS,
  CULTURE_RESULTS,
  CULTURE_SPECIMENS,
  HISTO_ADVICE,
  HISTO_CLINICAL,
  HISTO_GROSS,
  HISTO_IMPRESSION,
  HISTO_MICROSCOPY,
  HISTO_PRESETS,
  HISTO_SPECIMEN,
  HISTO_STUDY_TYPES,
  HISTO_TYPE,
  SEMEN_IMPRESSION,
  SEMEN_IMPRESSION_OPTIONS,
  SEMEN_PRESETS,
  WIDAL_IMPRESSION,
  WIDAL_METHOD
} from './clinical-templates.js?v=20261216d';

export const PANELS = [
  { id: 'CBC', shortTitle: 'CBC', reportHeading: '**  REPORT  OF  COMPLETE  BLOOD  COUNT  (CBC)' },
  { id: 'LFT', shortTitle: 'LFT', reportHeading: '**  REPORT  OF  LIVER  FUNCTION  TEST  (LFT)' },
  { id: 'SGPT_SGOT', shortTitle: 'SGPT / SGOT', reportHeading: '**  REPORT  OF  SGPT  /  SGOT  (LIVER  ENZYMES)' },
  { id: 'KFT', shortTitle: 'KFT / RFT', reportHeading: '**  REPORT  OF  KIDNEY  FUNCTION  TEST  (KFT / RFT)' },
  { id: 'SUGAR', shortTitle: 'Blood Sugar', reportHeading: '**  REPORT  OF  BLOOD  SUGAR  /  DIABETES  PROFILE' },
  { id: 'LIPID', shortTitle: 'Lipid Profile', reportHeading: '**  REPORT  OF  LIPID  PROFILE' },
  { id: 'THYROID', shortTitle: 'Thyroid', reportHeading: '**  REPORT  OF  THYROID  FUNCTION  TEST  (TFT)' },
  { id: 'WIDAL', shortTitle: 'Widal', reportHeading: '**  REPORT  ON  THE  WIDAL  TEST' },
  { id: 'FEVER_SEROLOGY', shortTitle: 'Malaria / Dengue', reportHeading: '**  REPORT  OF  FEVER  &  INFECTIOUS  PROFILE' },
  { id: 'VIRAL_SEROLOGY', shortTitle: 'HIV / HBsAg / HCV', reportHeading: '**  REPORT  OF  VIRAL  MARKERS  &  SEROLOGY' },
  { id: 'ELECTROLYTES', shortTitle: 'Electrolytes', reportHeading: '**  REPORT  OF  SERUM  ELECTROLYTES  &  MINERALS' },
  { id: 'VIT_CARDIAC', shortTitle: 'Vitamins & Iron', reportHeading: '**  REPORT  OF  VITAMINS  &  IRON  PROFILE' },
  { id: 'CARDIAC', shortTitle: 'Cardiac & Pancreas', reportHeading: '**  REPORT  OF  CARDIAC  &  PANCREATIC  PROFILE' },
  { id: 'HORMONES', shortTitle: 'Hormones', reportHeading: '**  REPORT  OF  HORMONE  &  FERTILITY  PROFILE' },
  { id: 'ARTHRITIS', shortTitle: 'Arthritis / CRP', reportHeading: '**  REPORT  OF  ARTHRITIS  &  IMMUNOLOGY  PROFILE' },
  { id: 'URINE', shortTitle: 'Urine R/E', reportHeading: '**  REPORT  OF  URINE  ROUTINE  &  MICROSCOPY' },
  { id: 'PREGNANCY', shortTitle: 'Pregnancy / UPT', reportHeading: '**  REPORT  OF  PREGNANCY  &  ANC  EXAMINATION' },
  { id: 'STOOL_SEMEN', shortTitle: 'Stool R/E', reportHeading: '**  REPORT  OF  STOOL  ROUTINE  &  MICROSCOPY' },
  { id: 'SEMEN', shortTitle: 'Semen Analysis', reportHeading: '**  REPORT  OF  SEMEN  ANALYSIS' },
  { id: 'HAEM_COAG', shortTitle: 'Blood Group', reportHeading: '**  REPORT  OF  BLOOD  GROUP  &  RH' },
  { id: 'ESR', shortTitle: 'ESR (Westergren)', reportHeading: '**  REPORT  OF  ERYTHROCYTE  SEDIMENTATION  RATE' },
  { id: 'COAGULATION', shortTitle: 'PT / INR & Coag', reportHeading: '**  REPORT  OF  COAGULATION  PROFILE' },
  { id: 'CULTURE_SENSITIVITY', shortTitle: 'Culture & S/I/R', reportHeading: '**  REPORT  ON  THE  BACTERIOLOGY  (CULTURE & SENSITIVITY)' },
  { id: 'HISTOPATHOLOGY', shortTitle: 'Histopath / FNAC', reportHeading: '**  REPORT  OF  HISTOPATHOLOGY  /  CYTOLOGY' },
  { id: 'SPUTUM_CULTURE', shortTitle: 'Sputum / TB / Culture', reportHeading: '**  REPORT  OF  MICROBIOLOGY,  TB  &  CULTURE' },
  { id: 'TUMOR_MARKERS', shortTitle: 'Tumor Markers', reportHeading: '**  REPORT  OF  TUMOR  MARKERS  PROFILE' }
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
  centerDoctorName: '',
  centerDoctorQualification: '',
  rightDoctorName: 'Dr. Mrigendra Kumar',
  rightDoctorQualification: 'MBBS (Ranchi)',
  rightDoctorReg: 'Reg.No - 21265',
  rightRoleLabel: '',
  footerBadge: 'SERUM',
  footerTagline: 'Home Collection Facility available here',
  disclaimer: 'Note: Findings may vary from Lab to Lab due to type of kits used and change in procedure Insulated laboratory finding never convince the final diagnosis of the disease. Please co-relate. This is not meant for Medical Legal Purpose.',
  showHeader: true,
  showFooter: true,
  showSignature: true,
  headerOffsetMm: 0,
  reportInHindi: false,
  logoDataUrl: '',
  signatureDataUrl: '',
  panelRates: {}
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

  // Standalone SGPT / SGOT
  { id: 'sgpt_only', panelId: 'SGPT_SGOT', group: 'LIVER ENZYMES', label: 'SGPT (ALT)', unit: 'U/L', normal: '0 - 45 U/L', min: 0, max: 45 },
  { id: 'sgot_only', panelId: 'SGPT_SGOT', group: 'LIVER ENZYMES', label: 'SGOT (AST)', unit: 'U/L', normal: '0 - 40 U/L', min: 0, max: 40 },
  { id: 'sgot_sgpt_ratio_only', panelId: 'SGPT_SGOT', group: 'LIVER ENZYMES', label: 'SGOT / SGPT Ratio', unit: '', normal: '0.8 - 1.5', min: 0.8, max: 1.5, autoHint: 'Auto: SGOT / SGPT' },

  // KFT / RFT
  { id: 'urea', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Blood Urea', unit: 'mg/dl', normal: '15 - 45 mg/dl', min: 15, max: 45 },
  { id: 'bun', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Blood Urea Nitrogen (BUN)', unit: 'mg/dl', normal: '7 - 20 mg/dl', min: 7, max: 20, autoHint: 'Auto: Urea / 2.14' },
  { id: 'creatinine', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Serum Creatinine', unit: 'mg/dl', normal: '0.6 - 1.3 mg/dl', min: 0.6, max: 1.3 },
  { id: 'uric_acid', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Serum Uric Acid', unit: 'mg/dl', normal: '3.5 - 7.2 mg/dl', min: 3.5, max: 7.2 },
  { id: 'egfr', panelId: 'KFT', group: 'RENAL PROFILE', label: 'eGFR (Kidney Filtration)', unit: 'mL/min', normal: '60 - 120 mL/min', min: 60, max: 120 },

  // Electrolytes & Minerals
  { id: 'sodium', panelId: 'ELECTROLYTES', group: 'SERUM ELECTROLYTES', label: 'Serum Sodium (Na+)', unit: 'mEq/L', normal: '135 - 145 mEq/L', min: 135, max: 145 },
  { id: 'potassium', panelId: 'ELECTROLYTES', group: 'SERUM ELECTROLYTES', label: 'Serum Potassium (K+)', unit: 'mEq/L', normal: '3.5 - 5.1 mEq/L', min: 3.5, max: 5.1 },
  { id: 'chloride', panelId: 'ELECTROLYTES', group: 'SERUM ELECTROLYTES', label: 'Serum Chloride (Cl-)', unit: 'mEq/L', normal: '98 - 107 mEq/L', min: 98, max: 107 },
  { id: 'bicarbonate', panelId: 'ELECTROLYTES', group: 'SERUM ELECTROLYTES', label: 'Serum Bicarbonate (HCO3)', unit: 'mEq/L', normal: '22 - 29 mEq/L', min: 22, max: 29 },
  { id: 'calcium', panelId: 'ELECTROLYTES', group: 'MINERALS', label: 'Serum Calcium (Total)', unit: 'mg/dl', normal: '8.5 - 10.5 mg/dl', min: 8.5, max: 10.5 },
  { id: 'ionized_calcium', panelId: 'ELECTROLYTES', group: 'MINERALS', label: 'Ionized Calcium', unit: 'mg/dl', normal: '4.5 - 5.3 mg/dl', min: 4.5, max: 5.3 },
  { id: 'phosphorus', panelId: 'ELECTROLYTES', group: 'MINERALS', label: 'Serum Phosphorus', unit: 'mg/dl', normal: '2.5 - 4.5 mg/dl', min: 2.5, max: 4.5 },
  { id: 'magnesium', panelId: 'ELECTROLYTES', group: 'MINERALS', label: 'Serum Magnesium', unit: 'mg/dl', normal: '1.7 - 2.4 mg/dl', min: 1.7, max: 2.4 },

  // Lipid
  { id: 'chol_total', panelId: 'LIPID', label: 'Total Cholesterol', unit: 'mg/dl', normal: '0 - 200 mg/dl', min: 0, max: 200 },
  { id: 'triglycerides', panelId: 'LIPID', label: 'Triglycerides', unit: 'mg/dl', normal: '0 - 150 mg/dl', min: 0, max: 150 },
  { id: 'hdl', panelId: 'LIPID', label: 'HDL Cholesterol', unit: 'mg/dl', normal: '40 - 60 mg/dl', min: 40, max: 60 },
  { id: 'vldl', panelId: 'LIPID', label: 'VLDL Cholesterol', unit: 'mg/dl', normal: '5 - 30 mg/dl', min: 5, max: 30, autoHint: 'Auto: TG / 5' },
  { id: 'ldl', panelId: 'LIPID', label: 'LDL Cholesterol', unit: 'mg/dl', normal: '0 - 100 mg/dl', min: 0, max: 100, autoHint: 'Auto: Total - HDL - VLDL' },
  { id: 'non_hdl', panelId: 'LIPID', label: 'Non-HDL Cholesterol', unit: 'mg/dl', normal: '0 - 130 mg/dl', min: 0, max: 130, autoHint: 'Auto: Total - HDL' },
  { id: 'chol_hdl_ratio', panelId: 'LIPID', label: 'Total Chol / HDL Ratio', unit: '', normal: '0 - 4.5', min: 0, max: 4.5, autoHint: 'Auto: Total / HDL' },
  { id: 'ldl_hdl_ratio', panelId: 'LIPID', label: 'LDL / HDL Ratio', unit: '', normal: '0 - 3.5', min: 0, max: 3.5, autoHint: 'Auto: LDL / HDL' },

  // Thyroid
  { id: 't3', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'T3 (Triiodothyronine)', unit: 'ng/dl', normal: '80 - 200 ng/dl', min: 80, max: 200 },
  { id: 't4', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'T4 (Thyroxine)', unit: 'ug/dl', normal: '4.5 - 12.0 ug/dl', min: 4.5, max: 12.0 },
  { id: 'tsh', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'TSH', unit: 'uIU/ml', normal: '0.4 - 4.5 uIU/ml', min: 0.4, max: 4.5 },
  { id: 'ft3', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'Free T3 (FT3)', unit: 'pg/ml', normal: '2.0 - 4.4 pg/ml', min: 2.0, max: 4.4 },
  { id: 'ft4', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'Free T4 (FT4)', unit: 'ng/dl', normal: '0.9 - 1.7 ng/dl', min: 0.9, max: 1.7 },
  { id: 'anti_tpo', panelId: 'THYROID', group: 'THYROID FUNCTION (TFT)', label: 'Anti-TPO Antibody', unit: 'IU/ml', normal: '0 - 35 IU/ml', min: 0, max: 35 },

  // Hormones & Fertility
  { id: 'prolactin', panelId: 'HORMONES', group: 'REPRODUCTIVE HORMONES', label: 'Serum Prolactin', unit: 'ng/ml', normal: '4.0 - 25.0 ng/ml', min: 4.0, max: 25.0 },
  { id: 'lh', panelId: 'HORMONES', group: 'REPRODUCTIVE HORMONES', label: 'LH (Luteinizing Hormone)', unit: 'mIU/ml', normal: '1.5 - 12.0 mIU/ml', min: 1.5, max: 12.0 },
  { id: 'fsh', panelId: 'HORMONES', group: 'REPRODUCTIVE HORMONES', label: 'FSH', unit: 'mIU/ml', normal: '1.5 - 12.5 mIU/ml', min: 1.5, max: 12.5 },
  { id: 'estradiol', panelId: 'HORMONES', group: 'REPRODUCTIVE HORMONES', label: 'Estradiol (E2)', unit: 'pg/ml', normal: '20 - 350 pg/ml', min: 20, max: 350 },
  { id: 'progesterone', panelId: 'HORMONES', group: 'REPRODUCTIVE HORMONES', label: 'Serum Progesterone', unit: 'ng/ml', normal: '0.2 - 25.0 ng/ml', min: 0.2, max: 25.0 },
  { id: 'testosterone', panelId: 'HORMONES', group: 'REPRODUCTIVE HORMONES', label: 'Total Testosterone', unit: 'ng/dl', normal: '250 - 850 ng/dl', min: 250, max: 850 },
  { id: 'amh', panelId: 'HORMONES', group: 'FERTILITY & ADRENAL', label: 'AMH (Anti-Mullerian Hormone)', unit: 'ng/ml', normal: '1.0 - 4.0 ng/ml', min: 1.0, max: 4.0 },
  { id: 'cortisol', panelId: 'HORMONES', group: 'FERTILITY & ADRENAL', label: 'Serum Cortisol (Morning)', unit: 'ug/dl', normal: '5.0 - 25.0 ug/dl', min: 5.0, max: 25.0 },

  // Pregnancy / UPT
  { id: 'upt', panelId: 'PREGNANCY', group: 'PREGNANCY SCREENING', label: 'Urine Pregnancy Test (UPT)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE', 'Weakly Positive'], abnormal: ['positive'] },
  { id: 'beta_hcg', panelId: 'PREGNANCY', group: 'PREGNANCY SCREENING', label: 'Serum Beta-hCG (Quantitative)', unit: 'mIU/ml', normal: '0.0 - 5.0 mIU/ml', min: 0, max: 5.0 },
  { id: 'hcg_qualitative', panelId: 'PREGNANCY', group: 'PREGNANCY SCREENING', label: 'Serum hCG (Card Test)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive'] },

  // Malaria / Dengue / Fever
  { id: 'malaria_mp', panelId: 'FEVER_SEROLOGY', group: 'FEVER PANEL', label: 'Malaria Antigen Test (Rapid)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE', 'Positive (Pv)', 'Positive (Pf)'], abnormal: ['positive', 'detected'] },
  { id: 'malaria_slide', panelId: 'FEVER_SEROLOGY', group: 'FEVER PANEL', label: 'Malaria Parasite (MP Slide)', unit: '', normal: 'Not Seen', kind: 'QUAL', options: ['Not Seen', 'P. Vivax Seen', 'P. Falciparum Seen'], abnormal: ['vivax', 'falciparum', 'seen', 'positive'] },
  { id: 'dengue_ns1', panelId: 'FEVER_SEROLOGY', group: 'FEVER PANEL', label: 'Dengue NS1 Antigen', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive', 'reactive'] },
  { id: 'dengue_igm_igg', panelId: 'FEVER_SEROLOGY', group: 'FEVER PANEL', label: 'Dengue IgG / IgM', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'IgM Positive', 'IgG Positive'], abnormal: ['positive', 'reactive'] },
  { id: 'typhidot', panelId: 'FEVER_SEROLOGY', group: 'FEVER PANEL', label: 'Typhidot (IgM / IgG)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'IgM Positive', 'IgG Positive'], abnormal: ['positive'] },
  { id: 'chikungunya', panelId: 'FEVER_SEROLOGY', group: 'FEVER PANEL', label: 'Chikungunya IgM', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive', 'reactive'] },
  { id: 'scrub_typhus', panelId: 'FEVER_SEROLOGY', group: 'FEVER PANEL', label: 'Scrub Typhus Antibody', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive', 'reactive'] },
  { id: 'leptospira', panelId: 'FEVER_SEROLOGY', group: 'FEVER PANEL', label: 'Leptospira IgM', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive', 'reactive'] },

  // Widal
  { id: 'widal_result', panelId: 'WIDAL', label: 'WIDAL TEST', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['POSITIVE', 'NEGATIVE'], abnormal: ['positive'] },
  { id: 'widal_o', panelId: 'WIDAL', label: 'S. Typhi  " O "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: 'widal_h', panelId: 'WIDAL', label: 'S. Typhi  " H "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: 'widal_ah', panelId: 'WIDAL', label: 'S. Para Typhi  " A H "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: 'widal_bh', panelId: 'WIDAL', label: 'S. Para Typhi  " B H "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: WIDAL_METHOD, panelId: 'WIDAL', label: 'Method', unit: '', normal: 'Slide / Tube Agglutination', kind: 'QUAL', options: ['Slide Agglutination', 'Tube Agglutination'] },
  { id: WIDAL_IMPRESSION, panelId: 'WIDAL', label: 'Clinical Interpretation', unit: '', normal: '', kind: 'QUAL' },

  // HIV / HBsAg / HCV / Viral Markers
  { id: 'hiv', panelId: 'VIRAL_SEROLOGY', group: 'VIRAL MARKERS', label: 'HIV I & II', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'hbsag', panelId: 'VIRAL_SEROLOGY', group: 'VIRAL MARKERS', label: 'HBsAg (Hepatitis B)', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'hcv', panelId: 'VIRAL_SEROLOGY', group: 'VIRAL MARKERS', label: 'Anti-HCV (Hepatitis C)', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'vdrl', panelId: 'VIRAL_SEROLOGY', group: 'VIRAL MARKERS', label: 'VDRL / Syphilis', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'hav_igm', panelId: 'VIRAL_SEROLOGY', group: 'HEPATITIS & TORCH', label: 'Hepatitis A (HAV IgM)', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'hev_igm', panelId: 'VIRAL_SEROLOGY', group: 'HEPATITIS & TORCH', label: 'Hepatitis E (HEV IgM)', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'torch_igm', panelId: 'VIRAL_SEROLOGY', group: 'HEPATITIS & TORCH', label: 'TORCH Panel (IgM)', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive', 'reactive'] },

  // Arthritis / CRP / Immunology
  { id: 'crp', panelId: 'ARTHRITIS', group: 'INFLAMMATION & ARTHRITIS', label: 'CRP (C-Reactive Protein)', unit: 'mg/L', normal: '0.0 - 6.0 mg/L', min: 0, max: 6 },
  { id: 'hs_crp', panelId: 'ARTHRITIS', group: 'INFLAMMATION & ARTHRITIS', label: 'hs-CRP (High Sensitivity)', unit: 'mg/L', normal: '0.0 - 3.0 mg/L', min: 0, max: 3 },
  { id: 'ra_factor', panelId: 'ARTHRITIS', group: 'INFLAMMATION & ARTHRITIS', label: 'RA Factor', unit: '', normal: 'Negative (< 20)', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive', 'reactive'] },
  { id: 'anti_ccp', panelId: 'ARTHRITIS', group: 'INFLAMMATION & ARTHRITIS', label: 'Anti-CCP Antibody', unit: 'U/ml', normal: '0 - 20 U/ml', min: 0, max: 20 },
  { id: 'aso_titre', panelId: 'ARTHRITIS', group: 'INFLAMMATION & ARTHRITIS', label: 'ASO Titre', unit: 'IU/ml', normal: '0 - 200 IU/ml', min: 0, max: 200 },
  { id: 'ana', panelId: 'ARTHRITIS', group: 'AUTOIMMUNE & ALLERGY', label: 'ANA (Antinuclear Antibody)', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive', 'reactive'] },
  { id: 'ige_total', panelId: 'ARTHRITIS', group: 'AUTOIMMUNE & ALLERGY', label: 'Total IgE (Allergy)', unit: 'IU/ml', normal: '0 - 150 IU/ml', min: 0, max: 150 },
  { id: 'pth', panelId: 'ARTHRITIS', group: 'AUTOIMMUNE & ALLERGY', label: 'Parathyroid Hormone (PTH)', unit: 'pg/ml', normal: '15 - 65 pg/ml', min: 15, max: 65 },

  // Vitamins & Iron
  { id: 'vit_d', panelId: 'VIT_CARDIAC', group: 'VITAMINS', label: 'Vitamin D (25-OH)', unit: 'ng/ml', normal: '30 - 100 ng/ml', min: 30, max: 100 },
  { id: 'vit_b12', panelId: 'VIT_CARDIAC', group: 'VITAMINS', label: 'Vitamin B12', unit: 'pg/ml', normal: '200 - 900 pg/ml', min: 200, max: 900 },
  { id: 'folate', panelId: 'VIT_CARDIAC', group: 'VITAMINS', label: 'Folic Acid (Folate)', unit: 'ng/ml', normal: '3.0 - 17.0 ng/ml', min: 3.0, max: 17.0 },
  { id: 'serum_iron', panelId: 'VIT_CARDIAC', group: 'IRON STUDIES', label: 'Serum Iron', unit: 'ug/dl', normal: '50 - 170 ug/dl', min: 50, max: 170 },
  { id: 'tibc', panelId: 'VIT_CARDIAC', group: 'IRON STUDIES', label: 'TIBC', unit: 'ug/dl', normal: '250 - 450 ug/dl', min: 250, max: 450 },
  { id: 'ferritin', panelId: 'VIT_CARDIAC', group: 'IRON STUDIES', label: 'Serum Ferritin', unit: 'ng/ml', normal: '20 - 250 ng/ml', min: 20, max: 250 },
  { id: 'transferrin_sat', panelId: 'VIT_CARDIAC', group: 'IRON STUDIES', label: 'Transferrin Saturation', unit: '%', normal: '20 - 50 %', min: 20, max: 50, autoHint: 'Auto: Iron / TIBC × 100' },

  // Cardiac & Pancreas
  { id: 'troponin_i', panelId: 'CARDIAC', group: 'CARDIAC MARKERS', label: 'Troponin-I (Rapid)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive'] },
  { id: 'troponin_t', panelId: 'CARDIAC', group: 'CARDIAC MARKERS', label: 'Troponin-T (hs-cTnT)', unit: 'ng/L', normal: '0 - 14 ng/L', min: 0, max: 14 },
  { id: 'cpk_mb', panelId: 'CARDIAC', group: 'CARDIAC MARKERS', label: 'CPK-MB', unit: 'U/L', normal: '0 - 25 U/L', min: 0, max: 25 },
  { id: 'cpk_total', panelId: 'CARDIAC', group: 'CARDIAC MARKERS', label: 'CPK Total', unit: 'U/L', normal: '24 - 195 U/L', min: 24, max: 195 },
  { id: 'ldh', panelId: 'CARDIAC', group: 'CARDIAC MARKERS', label: 'Serum LDH', unit: 'U/L', normal: '135 - 225 U/L', min: 135, max: 225 },
  { id: 'nt_probnp', panelId: 'CARDIAC', group: 'CARDIAC MARKERS', label: 'NT-proBNP', unit: 'pg/ml', normal: '0 - 125 pg/ml', min: 0, max: 125 },
  { id: 'homocysteine', panelId: 'CARDIAC', group: 'CARDIAC MARKERS', label: 'Serum Homocysteine', unit: 'umol/L', normal: '5.0 - 15.0 umol/L', min: 5, max: 15 },
  { id: 'd_dimer', panelId: 'CARDIAC', group: 'CARDIAC MARKERS', label: 'D-Dimer', unit: 'ng/ml', normal: '0 - 500 ng/ml', min: 0, max: 500 },
  { id: 'amylase', panelId: 'CARDIAC', group: 'PANCREATIC ENZYMES', label: 'Serum Amylase', unit: 'U/L', normal: '28 - 100 U/L', min: 28, max: 100 },
  { id: 'lipase', panelId: 'CARDIAC', group: 'PANCREATIC ENZYMES', label: 'Serum Lipase', unit: 'U/L', normal: '0 - 60 U/L', min: 0, max: 60 },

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
  { id: 'urine_microalbumin', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Urine Microalbumin', unit: 'mg/L', normal: '0 - 30 mg/L', min: 0, max: 30 },
  { id: 'urine_pus_cells', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Pus Cells', unit: '/hpf', normal: '0 - 5 /hpf', min: 0, max: 5 },
  { id: 'urine_rbc', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'RBCs', unit: '/hpf', normal: '0 - 2 /hpf', min: 0, max: 2 },
  { id: 'urine_epi_cells', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Epithelial Cells', unit: '/hpf', normal: '0 - 5 /hpf', min: 0, max: 5 },
  { id: 'urine_crystals', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Crystals / Casts', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Ca-Oxalate Seen', 'Amorphous Urates'], abnormal: ['seen', 'present'] },
  { id: 'urine_bacteria', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Bacteria', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Few Seen', 'Plenty Seen'], abnormal: ['seen', 'plenty', 'present'] },
  { id: 'urine_culture', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Urine Culture & Sensitivity', unit: '', normal: 'No Growth', kind: 'QUAL', options: ['No Growth', 'E. coli Grown', 'Klebsiella Grown'], abnormal: ['grown', 'positive'] },

  // Stool R/E
  { id: 'stool_colour', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Stool Colour', unit: '', normal: 'Yellowish Brown', kind: 'QUAL', options: ['Yellowish Brown', 'Brown', 'Greenish', 'Blackish'], abnormal: ['blackish', 'reddish'] },
  { id: 'stool_consistency', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Consistency', unit: '', normal: 'Semi-Solid', kind: 'QUAL', options: ['Semi-Solid', 'Formed', 'Loose', 'Watery'], abnormal: ['watery', 'loose'] },
  { id: 'stool_mucus', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Mucus', unit: '', normal: 'Absent', kind: 'QUAL', options: ['Absent', 'Present'], abnormal: ['present'] },
  { id: 'stool_occult_blood', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Occult Blood', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive'] },
  { id: 'stool_reducing_sub', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Reducing Substances', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive'] },
  { id: 'stool_pus_cells', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Stool Pus Cells', unit: '/hpf', normal: '0 - 2 /hpf', min: 0, max: 2 },
  { id: 'stool_rbc', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Stool RBCs', unit: '/hpf', normal: '0 - 1 /hpf', min: 0, max: 1 },
  { id: 'stool_ova_cyst', panelId: 'STOOL_SEMEN', group: 'STOOL ROUTINE & MICROSCOPY', label: 'Ova / Cyst', unit: '', normal: 'Not Seen', kind: 'QUAL', options: ['Not Seen', 'E. histolytica Seen', 'Giardia Seen'], abnormal: ['histolytica', 'giardia', 'positive'] },

  // Semen Analysis (WHO 6th Edition Descriptive Template)
  { id: 'semen_abstinence', panelId: 'SEMEN', group: 'PHYSICAL EXAMINATION', label: 'Abstinence Period', unit: '', normal: '2 - 7 Days', kind: 'QUAL', options: ['2 Days', '3 Days', '4 Days', '5 Days'] },
  { id: 'semen_collection_mode', panelId: 'SEMEN', group: 'PHYSICAL EXAMINATION', label: 'Mode of Collection', unit: '', normal: 'Masturbation', kind: 'QUAL', options: ['Masturbation', 'At Lab', 'Home Collection'] },
  { id: 'semen_colour', panelId: 'SEMEN', group: 'PHYSICAL EXAMINATION', label: 'Colour / Appearance', unit: '', normal: 'Greyish White', kind: 'QUAL', options: ['Greyish White', 'Opalescent White', 'Yellowish', 'Translucent White'], abnormal: ['yellowish', 'reddish'] },
  { id: 'semen_volume', panelId: 'SEMEN', group: 'PHYSICAL EXAMINATION', label: 'Semen Volume', unit: 'ml', normal: '1.5 - 5.0 ml', min: 1.5, max: 5.0 },
  { id: 'semen_ph', panelId: 'SEMEN', group: 'PHYSICAL EXAMINATION', label: 'Semen pH', unit: '', normal: '7.2 - 8.0', min: 7.2, max: 8.0 },
  { id: 'semen_liquefaction', panelId: 'SEMEN', group: 'PHYSICAL EXAMINATION', label: 'Liquefaction Time', unit: 'min', normal: '15 - 30 min', min: 15, max: 30 },
  { id: 'semen_viscosity', panelId: 'SEMEN', group: 'PHYSICAL EXAMINATION', label: 'Viscosity', unit: '', normal: 'Normal', kind: 'QUAL', options: ['Normal', 'Slightly Increased', 'High / Viscous'], abnormal: ['high', 'viscous'] },
  { id: 'semen_count', panelId: 'SEMEN', group: 'SPERM COUNT & MOTILITY', label: 'Sperm Concentration', unit: 'mill/ml', normal: '15 - 150 mill/ml', min: 15, max: 150 },
  { id: 'semen_motility', panelId: 'SEMEN', group: 'SPERM COUNT & MOTILITY', label: 'Total Motility (PR + NP)', unit: '%', normal: '40 - 100 %', min: 40, max: 100 },
  { id: 'semen_prog_motility', panelId: 'SEMEN', group: 'SPERM COUNT & MOTILITY', label: 'Progressive Motility (PR)', unit: '%', normal: '32 - 100 %', min: 32, max: 100 },
  { id: 'semen_non_prog', panelId: 'SEMEN', group: 'SPERM COUNT & MOTILITY', label: 'Non-Progressive Motility (NP)', unit: '%', normal: '5 - 30 %', min: 5, max: 30 },
  { id: 'semen_immotile', panelId: 'SEMEN', group: 'SPERM COUNT & MOTILITY', label: 'Immotile Sperms (IM)', unit: '%', normal: '0 - 60 %', min: 0, max: 60 },
  { id: 'semen_vitality', panelId: 'SEMEN', group: 'SPERM COUNT & MOTILITY', label: 'Sperm Vitality', unit: '%', normal: '58 - 100 %', min: 58, max: 100 },
  { id: 'semen_morphology', panelId: 'SEMEN', group: 'SPERM COUNT & MOTILITY', label: 'Normal Morphology', unit: '%', normal: '4 - 100 %', min: 4, max: 100 },
  { id: 'semen_pus_cells', panelId: 'SEMEN', group: 'MICROSCOPIC EXAMINATION', label: 'Pus Cells / WBCs', unit: '/hpf', normal: '0 - 5 /hpf', min: 0, max: 5 },
  { id: 'semen_rbc', panelId: 'SEMEN', group: 'MICROSCOPIC EXAMINATION', label: 'RBCs', unit: '/hpf', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Occasional', '2 - 4 /hpf'], abnormal: ['2 - 4', 'plenty'] },
  { id: 'semen_epi_cells', panelId: 'SEMEN', group: 'MICROSCOPIC EXAMINATION', label: 'Epithelial Cells', unit: '/hpf', normal: '0 - 4 /hpf', kind: 'QUAL', options: ['Nil', '1 - 2', '2 - 4'] },
  { id: 'semen_agglutination', panelId: 'SEMEN', group: 'MICROSCOPIC EXAMINATION', label: 'Agglutination', unit: '', normal: 'Absent', kind: 'QUAL', options: ['Absent', 'Present (+)', 'Present (++)'], abnormal: ['present'] },
  { id: SEMEN_IMPRESSION, panelId: 'SEMEN', group: 'CLINICAL IMPRESSION', label: 'Clinical Impression', unit: '', normal: 'Normozoospermia', kind: 'QUAL', options: SEMEN_IMPRESSION_OPTIONS, abnormal: ['oligo', 'astheno', 'azoo', 'leuko'] },

  // Blood Group
  { id: 'blood_group', panelId: 'HAEM_COAG', group: 'BLOOD GROUP', label: 'Blood Group (ABO)', unit: '', normal: '-', kind: 'QUAL', options: ['O', 'A', 'B', 'AB'] },
  { id: 'rh_factor', panelId: 'HAEM_COAG', group: 'BLOOD GROUP', label: 'Rh Factor', unit: '', normal: '-', kind: 'QUAL', options: ['Positive', 'Negative'] },

  // ESR (Westergren)
  { id: 'esr_1hr', panelId: 'ESR', group: 'ESR (WESTERGREN)', label: '1st Hour ESR', unit: 'mm/1st hr', normal: '0 - 15 mm/1st hr', min: 0, max: 15 },
  { id: 'esr_2hr', panelId: 'ESR', group: 'ESR (WESTERGREN)', label: '2nd Hour ESR', unit: 'mm/2nd hr', normal: '0 - 30 mm/2nd hr', min: 0, max: 30 },
  { id: 'esr_avg', panelId: 'ESR', group: 'ESR (WESTERGREN)', label: 'Average ESR', unit: 'mm/hr', normal: '0 - 20 mm/hr', min: 0, max: 20, autoHint: 'Auto: (1st + 2nd) / 2' },

  { id: 'g6pd', panelId: 'HAEM_COAG', group: 'SPECIAL HAEMATOLOGY', label: 'G6PD Screening', unit: '', normal: 'Normal', kind: 'QUAL', options: ['Normal', 'Deficient'], abnormal: ['deficient', 'abnormal'] },
  { id: 'sickling_test', panelId: 'HAEM_COAG', group: 'SPECIAL HAEMATOLOGY', label: 'Sickling Test', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive'] },
  { id: 'coombs_direct', panelId: 'HAEM_COAG', group: 'SPECIAL HAEMATOLOGY', label: 'Direct Coombs Test (DCT)', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive'] },
  { id: 'coombs_indirect', panelId: 'HAEM_COAG', group: 'SPECIAL HAEMATOLOGY', label: 'Indirect Coombs Test (ICT)', unit: '', normal: 'Negative', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive'] },

  // PT / INR & Coagulation
  { id: 'bleeding_time', panelId: 'COAGULATION', group: 'COAGULATION PROFILE', label: 'Bleeding Time (BT)', unit: 'min', normal: '1 - 5 min', min: 1, max: 5 },
  { id: 'clotting_time', panelId: 'COAGULATION', group: 'COAGULATION PROFILE', label: 'Clotting Time (CT)', unit: 'min', normal: '4 - 10 min', min: 4, max: 10 },
  { id: 'pt_sec', panelId: 'COAGULATION', group: 'COAGULATION PROFILE', label: 'Prothrombin Time (PT)', unit: 'sec', normal: '11 - 15 sec', min: 11, max: 15 },
  { id: 'inr', panelId: 'COAGULATION', group: 'COAGULATION PROFILE', label: 'INR', unit: '', normal: '0.8 - 1.2', min: 0.8, max: 1.2 },
  { id: 'aptt', panelId: 'COAGULATION', group: 'COAGULATION PROFILE', label: 'aPTT', unit: 'sec', normal: '25 - 36 sec', min: 25, max: 36 },
  { id: 'fibrinogen', panelId: 'COAGULATION', group: 'COAGULATION PROFILE', label: 'Serum Fibrinogen', unit: 'mg/dl', normal: '200 - 400 mg/dl', min: 200, max: 400 },

  // Culture & Sensitivity (Descriptive + Antibiotic Sensitivity S/I/R)
  { id: CS_SPECIMEN, panelId: 'CULTURE_SENSITIVITY', group: 'BACTERIOLOGY CULTURE', label: 'Specimen', unit: '', normal: '-', kind: 'QUAL', options: CULTURE_SPECIMENS },
  { id: CS_RESULT, panelId: 'CULTURE_SENSITIVITY', group: 'BACTERIOLOGY CULTURE', label: 'Culture Result', unit: '', normal: 'No Growth', kind: 'QUAL', options: CULTURE_RESULTS, abnormal: ['significant', 'heavy', 'moderate', 'scanty', 'growth'] },
  { id: CS_ORGANISM, panelId: 'CULTURE_SENSITIVITY', group: 'BACTERIOLOGY CULTURE', label: 'Organism Isolated', unit: '', normal: 'None', kind: 'QUAL', options: CULTURE_ORGANISMS, abnormal: ['coli', 'klebsiella', 'staph', 'pseudomonas', 'enterococcus', 'salmonella', 'proteus'] },
  { id: CS_COLONY, panelId: 'CULTURE_SENSITIVITY', group: 'BACTERIOLOGY CULTURE', label: 'Colony Count / Smear', unit: '', normal: '-', kind: 'QUAL', options: CULTURE_COLONIES },
  { id: CS_INCUBATION, panelId: 'CULTURE_SENSITIVITY', group: 'BACTERIOLOGY CULTURE', label: 'Incubation', unit: '', normal: '48 hours at 37°C (Aerobic)', kind: 'QUAL', options: CULTURE_INCUBATIONS },
  { id: CS_METHOD, panelId: 'CULTURE_SENSITIVITY', group: 'BACTERIOLOGY CULTURE', label: 'Sensitivity Method', unit: '', normal: 'Kirby-Bauer Disc Diffusion', kind: 'QUAL', options: ['Kirby-Bauer Disc Diffusion', 'Automated MIC (VITEK)'] },
  { id: CS_INTERPRETATION, panelId: 'CULTURE_SENSITIVITY', group: 'BACTERIOLOGY CULTURE', label: 'Interpretation', unit: '', normal: '', kind: 'QUAL' },

  // Histopathology / Cytology / FNAC (Narrative Descriptive Template)
  { id: HISTO_TYPE, panelId: 'HISTOPATHOLOGY', group: 'HISTOPATHOLOGY / CYTOLOGY', label: 'Study Type', unit: '', normal: '-', kind: 'QUAL', options: HISTO_STUDY_TYPES },
  { id: HISTO_SPECIMEN, panelId: 'HISTOPATHOLOGY', group: 'HISTOPATHOLOGY / CYTOLOGY', label: 'Specimen / Site', unit: '', normal: '-', kind: 'QUAL' },
  { id: HISTO_CLINICAL, panelId: 'HISTOPATHOLOGY', group: 'HISTOPATHOLOGY / CYTOLOGY', label: 'Clinical History', unit: '', normal: '-', kind: 'QUAL' },
  { id: HISTO_GROSS, panelId: 'HISTOPATHOLOGY', group: 'HISTOPATHOLOGY / CYTOLOGY', label: 'Gross Examination', unit: '', normal: '-', kind: 'QUAL' },
  { id: HISTO_MICROSCOPY, panelId: 'HISTOPATHOLOGY', group: 'HISTOPATHOLOGY / CYTOLOGY', label: 'Microscopic Examination', unit: '', normal: '-', kind: 'QUAL' },
  { id: HISTO_IMPRESSION, panelId: 'HISTOPATHOLOGY', group: 'HISTOPATHOLOGY / CYTOLOGY', label: 'Final Impression / Diagnosis', unit: '', normal: '-', kind: 'QUAL' },
  { id: HISTO_ADVICE, panelId: 'HISTOPATHOLOGY', group: 'HISTOPATHOLOGY / CYTOLOGY', label: 'Advice / Correlation', unit: '', normal: '-', kind: 'QUAL' },

  // Sputum / TB / Culture
  { id: 'sputum_afb', panelId: 'SPUTUM_CULTURE', group: 'TB SCREENING', label: 'Sputum for AFB (ZN Stain)', unit: '', normal: 'Not Seen (Negative)', kind: 'QUAL', options: ['Not Seen (Negative)', 'AFB Seen (Positive)'], abnormal: ['positive', 'afb seen'] },
  { id: 'mantoux', panelId: 'SPUTUM_CULTURE', group: 'TB SCREENING', label: 'Mantoux / Tuberculin Test', unit: '', normal: 'Negative (<10 mm)', kind: 'QUAL', options: ['Negative', 'Positive (>10 mm)'], abnormal: ['positive'] },
  { id: 'tb_gold', panelId: 'SPUTUM_CULTURE', group: 'TB SCREENING', label: 'TB Gold / GeneXpert (CBNAAT)', unit: '', normal: 'Not Detected', kind: 'QUAL', options: ['Not Detected', 'MTB Detected'], abnormal: ['detected', 'positive'] },
  { id: 'gram_stain', panelId: 'SPUTUM_CULTURE', group: 'CULTURE & STAINING', label: 'Gram Stain', unit: '', normal: 'No Organism Seen', kind: 'QUAL', options: ['No Organism Seen', 'Gram +ve Cocci Seen', 'Gram -ve Bacilli Seen'], abnormal: ['cocci', 'bacilli', 'positive'] },
  { id: 'pus_culture', panelId: 'SPUTUM_CULTURE', group: 'CULTURE & STAINING', label: 'Pus / Swab Culture & Sensitivity', unit: '', normal: 'No Growth', kind: 'QUAL', options: ['No Growth', 'Staph. aureus Grown', 'Pseudomonas Grown'], abnormal: ['grown', 'positive'] },
  { id: 'blood_culture', panelId: 'SPUTUM_CULTURE', group: 'CULTURE & STAINING', label: 'Blood Culture & Sensitivity', unit: '', normal: 'No Growth after 48 hrs', kind: 'QUAL', options: ['No Growth after 48 hrs', 'Growth Seen'], abnormal: ['growth seen', 'positive'] },
  { id: 'throat_swab', panelId: 'SPUTUM_CULTURE', group: 'CULTURE & STAINING', label: 'Throat Swab Culture', unit: '', normal: 'Normal Flora', kind: 'QUAL', options: ['Normal Flora', 'Streptococcus Grown'], abnormal: ['grown', 'positive'] },

  // Tumor Markers
  { id: 'psa_total', panelId: 'TUMOR_MARKERS', group: 'TUMOR MARKERS', label: 'Total PSA', unit: 'ng/ml', normal: '0.0 - 4.0 ng/ml', min: 0, max: 4.0 },
  { id: 'free_psa', panelId: 'TUMOR_MARKERS', group: 'TUMOR MARKERS', label: 'Free PSA', unit: 'ng/ml', normal: '0.0 - 1.0 ng/ml', min: 0, max: 1.0 },
  { id: 'ca_125', panelId: 'TUMOR_MARKERS', group: 'TUMOR MARKERS', label: 'CA-125 (Ovarian Marker)', unit: 'U/ml', normal: '0 - 35 U/ml', min: 0, max: 35 },
  { id: 'cea', panelId: 'TUMOR_MARKERS', group: 'TUMOR MARKERS', label: 'CEA (Carcinoembryonic Ag)', unit: 'ng/ml', normal: '0.0 - 5.0 ng/ml', min: 0, max: 5.0 },
  { id: 'afp', panelId: 'TUMOR_MARKERS', group: 'TUMOR MARKERS', label: 'AFP (Alpha-Fetoprotein)', unit: 'ng/ml', normal: '0.0 - 10.0 ng/ml', min: 0, max: 10.0 },
  { id: 'ca_19_9', panelId: 'TUMOR_MARKERS', group: 'TUMOR MARKERS', label: 'CA 19-9', unit: 'U/ml', normal: '0 - 37 U/ml', min: 0, max: 37 }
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

export function parseAgeYears(rawAge) {
  const s = String(rawAge || '').trim().toLowerCase();
  if (!s) return null;
  const m = /(\d+(?:\.\d+)?)/.exec(s);
  if (!m) return null;
  const num = parseFloat(m[1]);
  if (!Number.isFinite(num)) return null;
  if (s.includes('month') || s.includes('mo')) return num / 12;
  if (s.includes('day')) return num / 365;
  return num;
}

export function patientCategoryLabel(sex = 'Male', ageRaw = '') {
  const age = parseAgeYears(ageRaw);
  if (age != null && age < 12) return 'Child (<12Y)';
  return String(sex || '').trim().toLowerCase() === 'female' ? 'Female' : 'Male';
}

export function resolveTestDefinition(def, sex = 'Male', ageRaw = '') {
  const age = parseAgeYears(ageRaw);
  const isChild = age != null && age < 12;
  const isFemale = String(sex || '').trim().toLowerCase() === 'female';

  let ov = null;
  switch (def.id) {
    case 'hb':
      if (isChild) ov = { min: 11.0, max: 14.0, normal: '11.0 - 14.0 g/dl' };
      else if (isFemale) ov = { min: 12.0, max: 15.0, normal: '12.0 - 15.0 g/dl' };
      break;
    case 'rbc':
      if (isChild) ov = { min: 3.8, max: 5.5, normal: '3.8 - 5.5 mill/cumm' };
      else if (isFemale) ov = { min: 3.8, max: 5.2, normal: '3.8 - 5.2 mill/cumm' };
      break;
    case 'hct':
      if (isChild) ov = { min: 32.0, max: 44.0, normal: '32 - 44 %' };
      else if (isFemale) ov = { min: 34.0, max: 46.0, normal: '34 - 46 %' };
      break;
    case 'wbc':
      if (isChild) ov = { min: 5000, max: 14500, normal: '5000 - 14500/cumm' };
      break;
    case 'esr_1hr':
    case 'esr_2hr':
    case 'esr_avg':
      if (isChild) ov = { min: 0, max: 10, normal: '0 - 10 mm/hr' };
      else if (isFemale) ov = { min: 0, max: 20, normal: '0 - 20 mm/hr' };
      else ov = { min: 0, max: 15, normal: '0 - 15 mm/hr' };
      break;
    case 'creatinine':
      if (isChild) ov = { min: 0.3, max: 0.7, normal: '0.3 - 0.7 mg/dl' };
      else if (isFemale) ov = { min: 0.5, max: 1.1, normal: '0.5 - 1.1 mg/dl' };
      else ov = { min: 0.7, max: 1.3, normal: '0.7 - 1.3 mg/dl' };
      break;
    case 'uric_acid':
      if (isChild) ov = { min: 2.0, max: 5.5, normal: '2.0 - 5.5 mg/dl' };
      else if (isFemale) ov = { min: 2.6, max: 6.0, normal: '2.6 - 6.0 mg/dl' };
      else ov = { min: 3.5, max: 7.2, normal: '3.5 - 7.2 mg/dl' };
      break;
    case 'sgpt':
    case 'sgpt_only':
      if (isChild || isFemale) ov = { min: 0, max: 35, normal: '0 - 35 U/L' };
      break;
    case 'sgot':
    case 'sgot_only':
      if (isChild) ov = { min: 0, max: 45, normal: '0 - 45 U/L' };
      else if (isFemale) ov = { min: 0, max: 32, normal: '0 - 32 U/L' };
      break;
    case 'ggt':
      if (isChild) ov = { min: 0, max: 30, normal: '0 - 30 U/L' };
      else if (isFemale) ov = { min: 0, max: 38, normal: '0 - 38 U/L' };
      break;
    case 'alp':
      if (isChild) ov = { min: 100, max: 350, normal: '100 - 350 U/L' };
      break;
    case 'hdl':
      if (isFemale && !isChild) ov = { min: 50, max: 65, normal: '50 - 65 mg/dl' };
      break;
    case 'ferritin':
      if (isChild) ov = { min: 7, max: 140, normal: '7 - 140 ng/ml' };
      else if (isFemale) ov = { min: 11, max: 307, normal: '11 - 307 ng/ml' };
      else ov = { min: 24, max: 336, normal: '24 - 336 ng/ml' };
      break;
    case 'serum_iron':
      if (isChild) ov = { min: 50, max: 120, normal: '50 - 120 ug/dl' };
      else if (isFemale) ov = { min: 50, max: 170, normal: '50 - 170 ug/dl' };
      else ov = { min: 65, max: 175, normal: '65 - 175 ug/dl' };
      break;
    case 'testosterone':
      if (isChild) ov = { min: 0, max: 30, normal: '0 - 30 ng/dl' };
      else if (isFemale) ov = { min: 15, max: 70, normal: '15 - 70 ng/dl' };
      break;
    case 'prolactin':
      if (!isFemale && !isChild) ov = { min: 2.0, max: 18.0, normal: '2.0 - 18.0 ng/ml' };
      break;
    case 'estradiol':
      if (!isFemale && !isChild) ov = { min: 10, max: 40, normal: '10 - 40 pg/ml' };
      break;
    case 'cpk_total':
    case 'ck_total':
      if (isFemale && !isChild) ov = { min: 26, max: 192, normal: '26 - 192 U/L' };
      break;
    default:
      break;
  }
  return ov ? { ...def, ...ov } : def;
}

export function evaluateTest(def, rawValue, sex = 'Male', age = '') {
  const resolved = resolveTestDefinition(def, sex, age);
  const trimmed = (rawValue || '').trim();
  if (!trimmed) return { flag: 'NORMAL', red: false, display: '', normal: resolved.normal || '' };

  if (resolved.kind === 'QUAL') {
    const lower = trimmed.toLowerCase();
    const isNegative = lower.includes('non-reactive') || lower.includes('negative') || lower === 'nil';
    const red = !isNegative && (resolved.abnormal || []).some(k => lower.includes(k));
    return { flag: 'NORMAL', red, display: trimmed, normal: resolved.normal || '' };
  }

  const num = Number(trimmed);
  if (Number.isNaN(num) || resolved.min == null || resolved.max == null) {
    return { flag: 'NORMAL', red: false, display: trimmed, normal: resolved.normal || '' };
  }
  if (num > resolved.max) return { flag: 'HIGH', red: true, display: `↑${trimmed}`, normal: resolved.normal || '' };
  if (num < resolved.min) return { flag: 'LOW', red: true, display: `↓${trimmed}`, normal: resolved.normal || '' };
  return { flag: 'NORMAL', red: false, display: trimmed, normal: resolved.normal || '' };
}

export const KEY_PATIENT_PHONE = '_meta_phone';
export const KEY_REMARKS_1 = '_meta_remarks';
export const KEY_REMARKS_2 = '_meta_remarks2';
export const KEY_STATUS = '_meta_status';
export const KEY_BILL = '_meta_bill';
export const KEY_BILL_ITEMS = '_meta_bill_items';
export const KEY_BILL_META = '_meta_bill_meta';
export const KEY_ROW_EDITS = '_meta_row_edits';
export const KEY_PACKAGE = '_meta_pkg';
export const CUSTOM_TEST_PREFIX = '__ct_';
export const MAX_CUSTOM_TESTS = 15;

export function isMetaKey(key) {
  return (
    key === KEY_PATIENT_PHONE ||
    key === KEY_REMARKS_1 ||
    key === KEY_REMARKS_2 ||
    key === KEY_STATUS ||
    key === KEY_BILL ||
    key === KEY_BILL_ITEMS ||
    key === KEY_BILL_META ||
    key === KEY_ROW_EDITS ||
    key === KEY_PACKAGE ||
    String(key || '').startsWith(CUSTOM_TEST_PREFIX)
  );
}

export function getPatientPhone(values) {
  return String((values || {})[KEY_PATIENT_PHONE] || '');
}

export function withPatientPhone(values, phone) {
  const next = { ...(values || {}) };
  const clean = String(phone || '').replace(/[^0-9+\-\s]/g, '').slice(0, 20);
  if (!clean.trim()) delete next[KEY_PATIENT_PHONE];
  else next[KEY_PATIENT_PHONE] = clean;
  return next;
}

export function getRemarks(values) {
  const v = values || {};
  return `${v[KEY_REMARKS_1] || ''}${v[KEY_REMARKS_2] || ''}`.trim();
}

export function withRemarks(values, remarks) {
  const next = { ...(values || {}) };
  const clean = String(remarks || '').replace(/[\r\n]+/g, ' ').slice(0, 240);
  if (!clean.trim()) {
    delete next[KEY_REMARKS_1];
    delete next[KEY_REMARKS_2];
  } else {
    next[KEY_REMARKS_1] = clean.slice(0, 120);
    if (clean.length > 120) next[KEY_REMARKS_2] = clean.slice(120);
    else delete next[KEY_REMARKS_2];
  }
  return next;
}

const CUSTOM_RANGE_RE = /(-?\d+(?:\.\d+)?)\s*(?:-|to)\s*(-?\d+(?:\.\d+)?)/i;

export function inferCustomFlag(rawResult, rawRange) {
  const value = Number(String(rawResult || '').trim());
  if (!Number.isFinite(value)) return 'NORMAL';
  const m = CUSTOM_RANGE_RE.exec(String(rawRange || ''));
  if (!m) return 'NORMAL';
  const min = parseFloat(m[1]);
  const max = parseFloat(m[2]);
  if (!Number.isFinite(min) || !Number.isFinite(max)) return 'NORMAL';
  if (value > max) return 'HIGH';
  if (value < min) return 'LOW';
  return 'NORMAL';
}

export function getCustomTests(values) {
  const v = values || {};
  return Object.entries(v)
    .filter(([k, val]) => k.startsWith(CUSTOM_TEST_PREFIX) && String(val || '').trim())
    .sort(([a], [b]) => {
      const na = parseInt(a.slice(CUSTOM_TEST_PREFIX.length), 10) || 999;
      const nb = parseInt(b.slice(CUSTOM_TEST_PREFIX.length), 10) || 999;
      return na - nb;
    })
    .map(([key, encoded]) => {
      const parts = String(encoded).split('|');
      const name = (parts[0] || '').trim();
      const result = (parts[1] || '').trim();
      if (!name || !result) return null;
      const unit = (parts[2] || '').trim();
      const normalRange = (parts[3] || '').trim();
      const manualFlag = (parts[4] || '').trim().toUpperCase();
      const flag = manualFlag === 'H' ? 'HIGH' : manualFlag === 'L' ? 'LOW' : manualFlag === 'A' ? 'NORMAL' : inferCustomFlag(result, normalRange);
      const red = flag !== 'NORMAL' || manualFlag === 'A';
      const display = flag === 'HIGH' ? `↑${result}` : flag === 'LOW' ? `↓${result}` : result;
      return { key, name, result, unit, normalRange, manualFlag, flag, red, display };
    })
    .filter(Boolean);
}

export function addCustomTest(values, { name, result, unit = '', normalRange = '', manualFlag = '' }) {
  const cleanName = String(name || '').replace(/\|/g, '/').trim().slice(0, 44);
  const cleanResult = String(result || '').replace(/\|/g, '/').trim().slice(0, 24);
  if (!cleanName || !cleanResult) return values || {};

  const v = { ...(values || {}) };
  const existingKeys = Object.keys(v).filter(k => k.startsWith(CUSTOM_TEST_PREFIX));
  if (existingKeys.length >= MAX_CUSTOM_TESTS) return v;
  const maxIdx = existingKeys.reduce((acc, k) => Math.max(acc, parseInt(k.slice(CUSTOM_TEST_PREFIX.length), 10) || 0), 0);
  const cleanUnit = String(unit || '').replace(/\|/g, '/').trim().slice(0, 18);
  const cleanRange = String(normalRange || '').replace(/\|/g, '/').trim().slice(0, 28);
  const cleanFlag = String(manualFlag || '').trim().toUpperCase().slice(0, 1);
  const encoded = `${cleanName}|${cleanResult}|${cleanUnit}|${cleanRange}|${cleanFlag}`.slice(0, 120);
  v[`${CUSTOM_TEST_PREFIX}${maxIdx + 1}`] = encoded;
  return v;
}

export function removeCustomTest(values, key) {
  const next = { ...(values || {}) };
  delete next[key];
  return next;
}

export function normalizeWhatsAppPhone(rawPhone) {
  const digits = String(rawPhone || '').replace(/\D/g, '');
  if (digits.length === 10) return `91${digits}`;
  if (digits.length === 11 && digits.startsWith('0')) return `91${digits.slice(1)}`;
  return digits;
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
  if (changedId === 'esr_1hr' || changedId === 'esr_2hr') {
    const e1 = num('esr_1hr'), e2 = num('esr_2hr');
    if (e1 != null && e2 != null) next.esr_avg = ((e1 + e2) / 2.0).toFixed(1);
    else if (e1 != null) next.esr_avg = e1.toFixed(1);
    else if (e2 != null) next.esr_avg = e2.toFixed(1);
  }
  if (changedId === 'sgot' || changedId === 'sgpt') {
    const sgot = num('sgot'), sgpt = num('sgpt');
    if (sgot != null && sgpt != null && sgpt > 0) next.sgot_sgpt_ratio = (sgot / sgpt).toFixed(2);
  }
  if (changedId === 'sgot_only' || changedId === 'sgpt_only') {
    const sgot = num('sgot_only'), sgpt = num('sgpt_only');
    if (sgot != null && sgpt != null && sgpt > 0) next.sgot_sgpt_ratio_only = (sgot / sgpt).toFixed(2);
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

export function getAllTests(profile = null) {
  const customPanels = profile?.customPanels || [];
  const extra = [];
  customPanels.forEach(cp => {
    if (Array.isArray(cp.tests)) {
      cp.tests.forEach(t => {
        if (t && t.id && t.label) {
          extra.push({
            id: t.id,
            panelId: cp.id,
            label: t.label,
            unit: t.unit || '',
            normal: t.normal || '',
            group: t.group || null
          });
        }
      });
    }
  });
  return extra.length > 0 ? [...ALL_TESTS, ...extra] : ALL_TESTS;
}

export function countFilledInPanel(values, panelId, profile = null) {
  const v = values || {};
  if (panelId === 'CULTURE_SENSITIVITY') {
    return CULTURE_ALL_KEYS.filter(k => String(v[k] || '').trim()).length;
  }
  return getAllTests(profile).filter(t => t.panelId === panelId && String(v[t.id] || '').trim()).length;
}

export function activePanelsFor(values, profile = null) {
  const v = values || {};
  const set = new Set();
  getAllTests(profile).forEach(t => {
    if (String(v[t.id] || '').trim()) set.add(t.panelId);
  });
  if (CULTURE_ALL_KEYS.some(k => String(v[k] || '').trim())) {
    set.add('CULTURE_SENSITIVITY');
  }
  return getAllPanels(profile).filter(p => set.has(p.id)).map(p => p.id);
}

export function countEnteredTests(values) {
  const v = values || {};
  const std = Object.entries(v).filter(([k, val]) => !isMetaKey(k) && String(val || '').trim()).length;
  return std + getCustomTests(v).length;
}

export function countAbnormalFlags(values, sex = 'Male', age = '') {
  let count = 0;
  const v = values || {};
  ALL_TESTS.forEach(t => {
    const raw = v[t.id];
    if (raw && evaluateTest(t, raw, sex, age).red) count++;
  });
  getCustomTests(v).forEach(ct => {
    if (ct.red) count++;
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
  if (panelId === 'SGPT_SGOT') {
    return {
      patientName: 'BISHEMBER KUMAR', age: '32', sex: 'Male',
      referredBy: 'Dr. MANISH KUMAR', patientCode: '140/26/MU01',
      values: { sgpt_only: '38', sgot_only: '34', sgot_sgpt_ratio_only: '0.89' }
    };
  }
  if (panelId === 'WIDAL') {
    return {
      patientName: 'RAJIV KUMAR SINGH', age: '--', sex: 'Male',
      referredBy: 'Dr. R.S PANDIT', patientCode: '140/12/MU03',
      values: {
        malaria_mp: 'NEGATIVE',
        widal_result: 'POSITIVE',
        widal_o: '1:320',
        widal_h: '1:80',
        widal_ah: 'NEGATIVE',
        widal_bh: 'NEGATIVE',
        [WIDAL_METHOD]: 'Slide Agglutination',
        [WIDAL_IMPRESSION]: 'Significant agglutinin titre (>= 1:80) detected against Salmonella antigen(s). Suggestive of Enteric Fever (Typhoid). Correlate clinically and with Blood Culture / CBC.'
      }
    };
  }
  if (panelId === 'CULTURE_SENSITIVITY') {
    return {
      patientName: 'SUNITA DEVI', age: '34', sex: 'Female',
      referredBy: 'Dr. MANISH KUMAR', patientCode: '140/15/MU04',
      values: { ...CULTURE_PRESETS[1].values }
    };
  }
  if (panelId === 'SEMEN') {
    return {
      patientName: 'AMIT KUMAR', age: '29', sex: 'Male',
      referredBy: 'Dr. R.S PANDIT', patientCode: '140/15/MU05',
      values: { ...SEMEN_PRESETS[0].values }
    };
  }
  if (panelId === 'HISTOPATHOLOGY') {
    return {
      patientName: 'REKHA DEVI', age: '41', sex: 'Female',
      referredBy: 'Dr. S.K. VERMA', patientCode: '140/15/MU06',
      values: { ...HISTO_PRESETS[1].values }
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

// ---------- Report Status, Billing, Packages, Rates & Patient History ----------

export const REPORT_STATUSES = ['PENDING', 'READY', 'DELIVERED'];
export const PAYMENT_MODES = ['Cash', 'UPI', 'Card', 'Online'];
export const DEFAULT_CUSTOM_TEST_RATE = 150;

export function reportStatusLabel(code) {
  const clean = String(code || '').trim().toUpperCase();
  if (clean === 'PENDING') return 'Pending';
  if (clean === 'DELIVERED') return 'Delivered';
  return 'Ready';
}

export function getReportStatus(values) {
  const clean = String((values || {})[KEY_STATUS] || '').trim().toUpperCase();
  return REPORT_STATUSES.includes(clean) ? clean : 'READY';
}

export function withReportStatus(values, status) {
  const next = { ...(values || {}) };
  const clean = String(status || '').trim().toUpperCase();
  next[KEY_STATUS] = REPORT_STATUSES.includes(clean) ? clean : 'READY';
  return next;
}

export function nextReportStatus(status) {
  const cur = String(status || '').trim().toUpperCase();
  if (cur === 'PENDING') return 'READY';
  if (cur === 'READY') return 'DELIVERED';
  return 'PENDING';
}

export function getBillingInfo(values) {
  const raw = String((values || {})[KEY_BILL] || '').trim();
  if (!raw) {
    return {
      totalAmount: 0,
      discount: 0,
      paidAmount: 0,
      paymentMode: 'Cash',
      netAmount: 0,
      dueAmount: 0,
      isConfigured: false,
      isFullyPaid: false
    };
  }
  const parts = raw.split('|');
  const totalAmount = Math.max(0, parseInt(parts[0], 10) || 0);
  const rawDisc = Math.max(0, parseInt(parts[1], 10) || 0);
  const discount = Math.min(rawDisc, totalAmount);
  const paidAmount = Math.max(0, parseInt(parts[2], 10) || 0);
  const paymentMode = (parts[3] || '').trim() || 'Cash';
  const netAmount = Math.max(0, totalAmount - discount);
  const dueAmount = Math.max(0, netAmount - paidAmount);
  const isConfigured = totalAmount > 0 || paidAmount > 0 || discount > 0;
  const isFullyPaid = netAmount > 0 && dueAmount === 0;
  return { totalAmount, discount, paidAmount, paymentMode, netAmount, dueAmount, isConfigured, isFullyPaid };
}

export function withBillingInfo(values, info) {
  const next = { ...(values || {}) };
  const total = Math.max(0, parseInt(info?.totalAmount, 10) || 0);
  const discount = Math.min(Math.max(0, parseInt(info?.discount, 10) || 0), total);
  const paid = Math.max(0, parseInt(info?.paidAmount, 10) || 0);
  const mode = String(info?.paymentMode || 'Cash').replace(/\|/g, '/').trim().slice(0, 16) || 'Cash';
  if (total === 0 && discount === 0 && paid === 0) {
    delete next[KEY_BILL];
  } else {
    next[KEY_BILL] = `${total}|${discount}|${paid}|${mode}`.slice(0, 60);
  }
  return next;
}

export function getBillItems(values) {
  const raw = String((values || {})[KEY_BILL_ITEMS] || '').trim();
  if (!raw) return null;
  try {
    const parsed = JSON.parse(raw);
    if (!Array.isArray(parsed) || parsed.length === 0) return null;
    const cleaned = parsed
      .map(item => ({
        title: String(item?.t ?? item?.title ?? '').trim().slice(0, 80),
        amount: Math.max(0, Math.min(99999, parseInt(item?.a ?? item?.amount ?? 0, 10) || 0))
      }))
      .filter(item => item.title.length > 0)
      .slice(0, 20);
    return cleaned.length > 0 ? cleaned : null;
  } catch {
    return null;
  }
}

export function withBillItems(values, items) {
  const next = { ...(values || {}) };
  if (!Array.isArray(items) || items.length === 0) {
    delete next[KEY_BILL_ITEMS];
    return next;
  }
  const compact = items
    .map(item => ({
      t: String(item?.title || '').trim().slice(0, 80),
      a: Math.max(0, Math.min(99999, parseInt(item?.amount ?? 0, 10) || 0))
    }))
    .filter(item => item.t.length > 0)
    .slice(0, 20);
  if (compact.length === 0) {
    delete next[KEY_BILL_ITEMS];
  } else {
    next[KEY_BILL_ITEMS] = JSON.stringify(compact);
  }
  return next;
}

export function getBillMeta(values) {
  const raw = String((values || {})[KEY_BILL_META] || '').trim();
  if (!raw) return { receiptNo: '', billDate: '', note: '' };
  try {
    const p = JSON.parse(raw);
    return {
      receiptNo: String(p?.receiptNo || '').trim().slice(0, 32),
      billDate: String(p?.billDate || '').trim().slice(0, 24),
      note: String(p?.note || '').trim().slice(0, 180)
    };
  } catch {
    return { receiptNo: '', billDate: '', note: '' };
  }
}

export function withBillMeta(values, meta) {
  const next = { ...(values || {}) };
  const receiptNo = String(meta?.receiptNo || '').trim().slice(0, 32);
  const billDate = String(meta?.billDate || '').trim().slice(0, 24);
  const note = String(meta?.note || '').trim().slice(0, 180);
  if (!receiptNo && !billDate && !note) {
    delete next[KEY_BILL_META];
  } else {
    next[KEY_BILL_META] = JSON.stringify({ receiptNo, billDate, note });
  }
  return next;
}

export function clampHeaderOffsetMm(val) {
  const n = parseInt(val, 10);
  if (!Number.isFinite(n)) return 0;
  return Math.max(-12, Math.min(45, n));
}

export function getRowEdits(values) {
  const raw = String((values || {})[KEY_ROW_EDITS] || '').trim();
  if (!raw) return {};
  try {
    const parsed = JSON.parse(raw);
    if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) return {};
    const clean = {};
    Object.entries(parsed).forEach(([k, v]) => {
      if (!k || !v || typeof v !== 'object') return;
      clean[k] = {
        label: v.label !== undefined ? String(v.label).slice(0, 80) : undefined,
        value: v.value !== undefined ? String(v.value).slice(0, 60) : undefined,
        unit: v.unit !== undefined ? String(v.unit).slice(0, 30) : undefined,
        normal: v.normal !== undefined ? String(v.normal).slice(0, 80) : undefined,
        flag: ['H', 'L', 'A', 'N', ''].includes(v.flag) ? v.flag : '',
        hidden: Boolean(v.hidden)
      };
    });
    return clean;
  } catch {
    return {};
  }
}

export function withRowEdits(values, editsMap) {
  const next = { ...(values || {}) };
  const cleaned = {};
  if (editsMap && typeof editsMap === 'object') {
    Object.entries(editsMap).forEach(([k, v]) => {
      if (!k || !v || typeof v !== 'object') return;
      const entry = {};
      if (v.label !== undefined && v.label !== '') entry.label = String(v.label).slice(0, 80);
      if (v.value !== undefined && v.value !== '') entry.value = String(v.value).slice(0, 60);
      if (v.unit !== undefined) entry.unit = String(v.unit).slice(0, 30);
      if (v.normal !== undefined) entry.normal = String(v.normal).slice(0, 80);
      if (v.flag && ['H', 'L', 'A', 'N'].includes(v.flag)) entry.flag = v.flag;
      if (v.hidden) entry.hidden = true;
      if (Object.keys(entry).length > 0) cleaned[k] = entry;
    });
  }
  if (Object.keys(cleaned).length === 0) {
    delete next[KEY_ROW_EDITS];
  } else {
    next[KEY_ROW_EDITS] = JSON.stringify(cleaned);
  }
  return next;
}

export function getPackageId(values) {
  const raw = String((values || {})[KEY_PACKAGE] || '').trim();
  return raw || null;
}

export function withPackageId(values, packageId) {
  const next = { ...(values || {}) };
  const clean = String(packageId || '').trim().slice(0, 40);
  if (!clean) delete next[KEY_PACKAGE];
  else next[KEY_PACKAGE] = clean;
  return next;
}

export const LAB_PACKAGES = [
  {
    id: 'FEVER_PROFILE',
    title: 'Fever Profile',
    subtitle: 'CBC • Widal • Malaria/Dengue',
    panels: ['CBC', 'WIDAL', 'FEVER_SEROLOGY'],
    packageRate: 650
  },
  {
    id: 'ANC_PREGNANCY',
    title: 'ANC / Pregnancy',
    subtitle: 'CBC • Blood Grp • Viral • Sugar • Urine • UPT',
    panels: ['CBC', 'HAEM_COAG', 'VIRAL_SEROLOGY', 'SUGAR', 'URINE', 'PREGNANCY'],
    packageRate: 1100
  },
  {
    id: 'LIVER_KIDNEY',
    title: 'Liver & Kidney',
    subtitle: 'LFT • KFT • Electrolytes',
    panels: ['LFT', 'KFT', 'ELECTROLYTES'],
    packageRate: 950
  },
  {
    id: 'DIABETES_PROFILE',
    title: 'Diabetes Care',
    subtitle: 'Blood Sugar • Lipid • KFT',
    panels: ['SUGAR', 'LIPID', 'KFT'],
    packageRate: 850
  },
  {
    id: 'HEART_LIPID',
    title: 'Heart & Lipid',
    subtitle: 'Lipid • Cardiac • Sugar',
    panels: ['LIPID', 'CARDIAC', 'SUGAR'],
    packageRate: 1200
  },
  {
    id: 'FULL_BODY',
    title: 'Full Body Checkup',
    subtitle: 'CBC • LFT • KFT • Sugar • Lipid • Thyroid • Urine',
    panels: ['CBC', 'LFT', 'KFT', 'SUGAR', 'LIPID', 'THYROID', 'URINE'],
    packageRate: 1650
  }
];

export function getAllLabPackages(profile) {
  const custom = profile?.customPackages || [];
  const edited = profile?.editedPackages || {};
  const deleted = new Set(profile?.deletedPackages || []);
  const base = LAB_PACKAGES
    .filter(p => !deleted.has(p.id))
    .map(p => edited[p.id] ? { ...p, ...edited[p.id] } : p);
  return [...base, ...custom];
}

export function findPackageById(id, profile = null) {
  if (!id) return null;
  const list = profile ? getAllLabPackages(profile) : LAB_PACKAGES;
  return list.find(p => p.id === id) || null;
}

export function addCustomPackage(profile, pkgData) {
  const nextProfile = { ...(profile || {}) };
  const custom = [...(nextProfile.customPackages || [])];
  const id = `pkg_custom_${Date.now()}`;
  const title = String(pkgData.title || 'Custom Package').trim().slice(0, 40);
  const subtitle = String(pkgData.subtitle || '').trim().slice(0, 80);
  const packageRate = Math.max(0, parseInt(pkgData.packageRate, 10) || 500);
  const panels = Array.isArray(pkgData.panels) ? pkgData.panels : ['CBC'];
  custom.push({ id, title, subtitle, packageRate, panels });
  nextProfile.customPackages = custom;
  return nextProfile;
}

export function updatePackage(profile, pkgId, pkgData) {
  const nextProfile = { ...(profile || {}) };
  const custom = [...(nextProfile.customPackages || [])];
  const cIndex = custom.findIndex(p => p.id === pkgId);
  if (cIndex >= 0) {
    custom[cIndex] = {
      ...custom[cIndex],
      title: String(pkgData.title || custom[cIndex].title).trim().slice(0, 40),
      subtitle: String(pkgData.subtitle || custom[cIndex].subtitle).trim().slice(0, 80),
      packageRate: Math.max(0, parseInt(pkgData.packageRate, 10) || custom[cIndex].packageRate),
      panels: Array.isArray(pkgData.panels) ? pkgData.panels : custom[cIndex].panels
    };
    nextProfile.customPackages = custom;
  } else {
    const edited = { ...(nextProfile.editedPackages || {}) };
    edited[pkgId] = {
      title: String(pkgData.title || '').trim().slice(0, 40),
      subtitle: String(pkgData.subtitle || '').trim().slice(0, 80),
      packageRate: Math.max(0, parseInt(pkgData.packageRate, 10) || 500),
      panels: Array.isArray(pkgData.panels) ? pkgData.panels : ['CBC']
    };
    nextProfile.editedPackages = edited;
  }
  return nextProfile;
}

export function deletePackage(profile, pkgId) {
  const nextProfile = { ...(profile || {}) };
  const custom = (nextProfile.customPackages || []).filter(p => p.id !== pkgId);
  nextProfile.customPackages = custom;
  const edited = { ...(nextProfile.editedPackages || {}) };
  delete edited[pkgId];
  nextProfile.editedPackages = edited;
  if (LAB_PACKAGES.some(p => p.id === pkgId)) {
    const deleted = new Set(nextProfile.deletedPackages || []);
    deleted.add(pkgId);
    nextProfile.deletedPackages = Array.from(deleted);
  }
  return nextProfile;
}

export function getAllPanels(profile) {
  const custom = profile?.customPanels || [];
  const edited = profile?.editedPanels || {};
  const deleted = new Set(profile?.deletedPanels || []);
  const base = PANELS
    .filter(p => !deleted.has(p.id))
    .map(p => edited[p.id] ? { ...p, ...edited[p.id] } : p);
  return [...base, ...custom];
}

export function findPanelById(id, profile = null) {
  if (!id) return null;
  const list = profile ? getAllPanels(profile) : PANELS;
  return list.find(p => p.id === id) || null;
}

function sanitizePanelTests(tests, panelId) {
  if (!Array.isArray(tests)) return [];
  return tests
    .map((t, idx) => {
      const label = String(t?.label || '').trim().slice(0, 60);
      if (!label) return null;
      const cleanId = String(t?.id || `${panelId}_t_${idx}_${Date.now()}`)
        .replace(/[^a-zA-Z0-9_]/g, '_')
        .slice(0, 48);
      return {
        id: cleanId,
        label,
        unit: String(t?.unit || '').trim().slice(0, 24),
        normal: String(t?.normal || '').trim().slice(0, 60)
      };
    })
    .filter(Boolean);
}

export function addCustomPanel(profile, panelData) {
  const nextProfile = { ...(profile || {}) };
  const custom = [...(nextProfile.customPanels || [])];
  const id = `panel_custom_${Date.now()}`;
  const shortTitle = String(panelData.shortTitle || 'Custom Panel').trim().slice(0, 30);
  const reportHeading = String(panelData.reportHeading || `**  REPORT  OF  ${shortTitle.toUpperCase()}`).trim().slice(0, 80);
  const tests = sanitizePanelTests(panelData.tests, id);
  custom.push({ id, shortTitle, reportHeading, tests });
  nextProfile.customPanels = custom;
  if (panelData.rate !== undefined && panelData.rate !== null && panelData.rate !== '') {
    const rate = Math.max(0, Math.min(99999, parseInt(panelData.rate, 10) || 200));
    nextProfile.panelRates = { ...(nextProfile.panelRates || {}), [id]: rate };
  }
  return nextProfile;
}

export function updatePanel(profile, panelId, panelData) {
  const nextProfile = { ...(profile || {}) };
  const custom = [...(nextProfile.customPanels || [])];
  const cIndex = custom.findIndex(p => p.id === panelId);
  if (cIndex >= 0) {
    const nextTitle = String(panelData.shortTitle || custom[cIndex].shortTitle).trim().slice(0, 30);
    const nextHeading = String(panelData.reportHeading || custom[cIndex].reportHeading).trim().slice(0, 80);
    const nextTests = panelData.tests !== undefined ? sanitizePanelTests(panelData.tests, panelId) : (custom[cIndex].tests || []);
    custom[cIndex] = {
      ...custom[cIndex],
      shortTitle: nextTitle,
      reportHeading: nextHeading,
      tests: nextTests
    };
    nextProfile.customPanels = custom;
  } else {
    const edited = { ...(nextProfile.editedPanels || {}) };
    const existing = PANELS.find(p => p.id === panelId);
    edited[panelId] = {
      shortTitle: String(panelData.shortTitle || existing?.shortTitle || '').trim().slice(0, 30),
      reportHeading: String(panelData.reportHeading || existing?.reportHeading || '').trim().slice(0, 80)
    };
    nextProfile.editedPanels = edited;
  }
  if (panelData.rate !== undefined && panelData.rate !== null && panelData.rate !== '') {
    const rate = Math.max(0, Math.min(99999, parseInt(panelData.rate, 10) || 0));
    nextProfile.panelRates = { ...(nextProfile.panelRates || {}), [panelId]: rate };
  }
  return nextProfile;
}

export function deletePanel(profile, panelId) {
  const nextProfile = { ...(profile || {}) };
  const custom = (nextProfile.customPanels || []).filter(p => p.id !== panelId);
  nextProfile.customPanels = custom;
  const edited = { ...(nextProfile.editedPanels || {}) };
  delete edited[panelId];
  nextProfile.editedPanels = edited;
  if (PANELS.some(p => p.id === panelId)) {
    const deleted = new Set(nextProfile.deletedPanels || []);
    deleted.add(panelId);
    nextProfile.deletedPanels = Array.from(deleted);
  }
  return nextProfile;
}

export function restoreDefaultPanels(profile) {
  const nextProfile = { ...(profile || {}) };
  delete nextProfile.deletedPanels;
  delete nextProfile.editedPanels;
  return nextProfile;
}

export const DEFAULT_PANEL_RATES = {
  CBC: 250,
  LFT: 400,
  SGPT_SGOT: 200,
  KFT: 400,
  SUGAR: 100,
  LIPID: 450,
  THYROID: 450,
  WIDAL: 150,
  FEVER_SEROLOGY: 350,
  VIRAL_SEROLOGY: 450,
  ELECTROLYTES: 350,
  VIT_CARDIAC: 800,
  CARDIAC: 650,
  HORMONES: 750,
  ARTHRITIS: 450,
  URINE: 100,
  PREGNANCY: 150,
  STOOL_SEMEN: 120,
  SEMEN: 300,
  HAEM_COAG: 150,
  ESR: 100,
  COAGULATION: 350,
  CULTURE_SENSITIVITY: 600,
  HISTOPATHOLOGY: 850,
  SPUTUM_CULTURE: 450,
  TUMOR_MARKERS: 900
};

export function resolvePanelRates(customRates, profile = null) {
  const out = { ...DEFAULT_PANEL_RATES };
  if (profile?.customPanels) {
    profile.customPanels.forEach(p => {
      if (out[p.id] === undefined) out[p.id] = 200;
    });
  }
  const allPanels = profile ? getAllPanels(profile) : PANELS;
  if (customRates && typeof customRates === 'object') {
    allPanels.forEach(p => {
      const val = parseInt(customRates[p.id], 10);
      if (Number.isFinite(val) && val >= 0 && val <= 99999) {
        out[p.id] = val;
      }
    });
  }
  return out;
}

export const DEFAULT_TEST_RATES = {};
ALL_TESTS.forEach(t => {
  DEFAULT_TEST_RATES[t.id] = t.panelId === 'CBC' ? 80 : t.panelId === 'LFT' || t.panelId === 'KFT' || t.panelId === 'LIPID' || t.panelId === 'THYROID' ? 120 : 100;
});

export function resolveTestRates(customRates) {
  const out = { ...DEFAULT_TEST_RATES };
  if (customRates && typeof customRates === 'object') {
    Object.entries(customRates).forEach(([id, val]) => {
      const num = parseInt(val, 10);
      if (Number.isFinite(num) && num >= 0 && num <= 99999) {
        out[id] = num;
      }
    });
  }
  return out;
}

export function buildAutoBillLineItems(values, rates, packageIdOverride, testRates, profile) {
  const v = values || {};
  const rPanel = resolvePanelRates(rates, profile);
  const activePanels = activePanelsFor(v, profile);
  const pkg = findPackageById(packageIdOverride !== undefined ? packageIdOverride : getPackageId(v), profile);
  const items = [];

  if (pkg && (activePanels.length === 0 || pkg.panels.some(pid => activePanels.includes(pid)))) {
    items.push({ title: `${pkg.title} Package (${pkg.subtitle})`, amount: pkg.packageRate });
    activePanels
      .filter(pid => !pkg.panels.includes(pid))
      .forEach(pid => {
        const panel = findPanelById(pid, profile);
        items.push({ title: panel ? panel.shortTitle : pid, amount: rPanel[pid] ?? 200 });
      });
  } else if (activePanels.length > 0) {
    activePanels.forEach(pid => {
      const panel = findPanelById(pid, profile);
      items.push({ title: panel ? panel.shortTitle : pid, amount: rPanel[pid] ?? 200 });
    });
  }

  getCustomTests(v).forEach(ct => {
    items.push({ title: ct.name, amount: DEFAULT_CUSTOM_TEST_RATE });
  });

  if (items.length === 0) {
    const bill = getBillingInfo(v);
    items.push({
      title: 'Pathology Investigation Charges',
      amount: bill.totalAmount > 0 ? bill.totalAmount : (rPanel.CBC ?? 250)
    });
  }
  return items;
}

export function buildBillLineItems(values, rates, packageIdOverride, testRates, profile) {
  const customItems = getBillItems(values);
  if (customItems && customItems.length > 0) {
    return customItems;
  }
  return buildAutoBillLineItems(values, rates, packageIdOverride, testRates, profile);
}

export function calculateSuggestedTotal(values, rates, packageIdOverride, testRates, profile) {
  const v = values || {};
  const customItems = getBillItems(v);
  if (customItems && customItems.length > 0) {
    return customItems.reduce((sum, item) => sum + item.amount, 0);
  }
  const activePanels = activePanelsFor(v, profile);
  const pkg = findPackageById(packageIdOverride !== undefined ? packageIdOverride : getPackageId(v), profile);
  if (activePanels.length === 0 && getCustomTests(v).length === 0 && !pkg && getAllTests(profile).every(t => !String(v[t.id] || '').trim())) return 0;
  return buildAutoBillLineItems(v, rates, packageIdOverride, testRates, profile).reduce((sum, item) => sum + item.amount, 0);
}

export function normalizePhoneDigits(raw) {
  const digits = String(raw || '').replace(/\D/g, '');
  return digits.length > 10 ? digits.slice(-10) : digits;
}

export function findMatchingPatientHistory(allReports, patientName, patientPhone, excludeReportId = null) {
  const cleanPhone = normalizePhoneDigits(patientPhone);
  const cleanName = String(patientName || '').trim().toLowerCase().replace(/\s+/g, ' ');
  if (cleanPhone.length < 7 && cleanName.length < 3) return [];

  return (allReports || [])
    .filter(rep => {
      if (excludeReportId && rep.id === excludeReportId) return false;
      const repPhone = normalizePhoneDigits(getPatientPhone(rep.values));
      const repName = String(rep.patientName || '').trim().toLowerCase().replace(/\s+/g, ' ');
      const phoneMatch = cleanPhone.length >= 7 && repPhone.length >= 7 && repPhone === cleanPhone;
      const nameMatch =
        cleanName.length >= 3 &&
        repName.length > 0 &&
        (repName === cleanName || repName.includes(cleanName) || cleanName.includes(repName));
      return phoneMatch || nameMatch;
    })
    .sort((a, b) => {
      const isoCmp = String(b.reportDateIso || '').localeCompare(String(a.reportDateIso || ''));
      if (isoCmp !== 0) return isoCmp;
      return (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0);
    })
    .slice(0, 5);
}

function formatDeltaNum(diff) {
  const abs = Math.abs(diff);
  if (abs >= 100 || abs === Math.floor(abs)) return String(Math.round(diff));
  return diff.toFixed(2).replace(/0+$/, '').replace(/\.$/, '');
}

export function compareWithPreviousReport(currentValues, previousReport) {
  if (!previousReport || !previousReport.values) return [];
  const prevVals = previousReport.values;
  const curVals = currentValues || {};
  const prevDate = previousReport.reportedOn || previousReport.reportDateIso || '--';
  const rows = [];

  ALL_TESTS.forEach(def => {
    const prevRaw = String(prevVals[def.id] || '').trim();
    const curRaw = String(curVals[def.id] || '').trim();
    if (!prevRaw || !curRaw) return;
    const prevNum = Number(prevRaw);
    const curNum = Number(curRaw);
    let deltaText;
    if (Number.isFinite(prevNum) && Number.isFinite(curNum)) {
      const diff = curNum - prevNum;
      if (Math.abs(diff) < 0.005) deltaText = 'Same';
      else deltaText = diff > 0 ? `+${formatDeltaNum(diff)}` : formatDeltaNum(diff);
    } else if (prevRaw.toLowerCase() === curRaw.toLowerCase()) {
      deltaText = 'Same';
    } else {
      deltaText = 'Changed';
    }
    rows.push({
      testId: def.id,
      label: def.label,
      unit: def.unit || '',
      previousValue: prevRaw,
      currentValue: curRaw,
      deltaText,
      previousDate: prevDate
    });
  });
  return rows;
}

