// Exact parity catalog with Android CbcModels.kt so Android & Desktop Web sync 100% cleanly

export const PANELS = [
  { id: 'CBC', shortTitle: 'CBC', reportHeading: '**  REPORT  OF  COMPLETE  BLOOD  COUNT  (CBC)' },
  { id: 'SUGAR', shortTitle: 'Sugar', reportHeading: '**  REPORT  OF  BLOOD  SUGAR  /  DIABETES  PROFILE' },
  { id: 'LFT', shortTitle: 'LFT', reportHeading: '**  REPORT  OF  LIVER  FUNCTION  TEST  (LFT)' },
  { id: 'KFT', shortTitle: 'KFT', reportHeading: '**  REPORT  OF  KIDNEY  FUNCTION  TEST  (KFT / RFT)' },
  { id: 'LIPID', shortTitle: 'Lipid', reportHeading: '**  REPORT  OF  LIPID  PROFILE' },
  { id: 'THYROID', shortTitle: 'Thyroid', reportHeading: '**  REPORT  OF  THYROID  FUNCTION  TEST  (TFT)' },
  { id: 'FEVER_SEROLOGY', shortTitle: 'Serology', reportHeading: '**  REPORT  OF  SEROLOGICAL  EXAMINATION' },
  { id: 'WIDAL', shortTitle: 'Widal', reportHeading: '**  REPORT  ON  THE  WIDAL  TEST' },
  { id: 'URINE', shortTitle: 'Urine R/E', reportHeading: '**  REPORT  OF  URINE  ROUTINE  &  MICROSCOPY' },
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

  // Sugar
  { id: 'fbs', panelId: 'SUGAR', label: 'Fasting Blood Sugar (FBS)', unit: 'mg/dl', normal: '70 - 110 mg/dl', min: 70, max: 110 },
  { id: 'ppbs', panelId: 'SUGAR', label: 'Post Prandial Sugar (PPBS)', unit: 'mg/dl', normal: '70 - 140 mg/dl', min: 70, max: 140 },
  { id: 'rbs', panelId: 'SUGAR', label: 'Random Blood Sugar (RBS)', unit: 'mg/dl', normal: '70 - 140 mg/dl', min: 70, max: 140 },
  { id: 'hba1c', panelId: 'SUGAR', label: 'HbA1c (Glycated Hb)', unit: '%', normal: '4.0 - 5.6 %', min: 4.0, max: 5.6 },

  // LFT
  { id: 'bili_total', panelId: 'LFT', group: 'BILIRUBIN', label: 'Total Bilirubin', unit: 'mg/dl', normal: '0.2 - 1.2 mg/dl', min: 0.2, max: 1.2 },
  { id: 'bili_direct', panelId: 'LFT', group: 'BILIRUBIN', label: 'Direct Bilirubin', unit: 'mg/dl', normal: '0.0 - 0.3 mg/dl', min: 0.0, max: 0.3 },
  { id: 'bili_indirect', panelId: 'LFT', group: 'BILIRUBIN', label: 'Indirect Bilirubin', unit: 'mg/dl', normal: '0.2 - 0.9 mg/dl', min: 0.2, max: 0.9, autoHint: 'Auto: Total - Direct' },
  { id: 'sgot', panelId: 'LFT', group: 'LIVER ENZYMES', label: 'SGOT (AST)', unit: 'U/L', normal: '0 - 40 U/L', min: 0, max: 40 },
  { id: 'sgpt', panelId: 'LFT', group: 'LIVER ENZYMES', label: 'SGPT (ALT)', unit: 'U/L', normal: '0 - 45 U/L', min: 0, max: 45 },
  { id: 'alp', panelId: 'LFT', group: 'LIVER ENZYMES', label: 'Alkaline Phosphatase (ALP)', unit: 'U/L', normal: '44 - 147 U/L', min: 44, max: 147 },
  { id: 'total_protein', panelId: 'LFT', group: 'SERUM PROTEINS', label: 'Total Protein', unit: 'g/dl', normal: '6.0 - 8.3 g/dl', min: 6.0, max: 8.3 },
  { id: 'albumin', panelId: 'LFT', group: 'SERUM PROTEINS', label: 'Albumin', unit: 'g/dl', normal: '3.5 - 5.2 g/dl', min: 3.5, max: 5.2 },
  { id: 'globulin', panelId: 'LFT', group: 'SERUM PROTEINS', label: 'Globulin', unit: 'g/dl', normal: '2.0 - 3.5 g/dl', min: 2.0, max: 3.5, autoHint: 'Auto: Protein - Albumin' },
  { id: 'ag_ratio', panelId: 'LFT', group: 'SERUM PROTEINS', label: 'A / G Ratio', unit: '', normal: '1.0 - 2.2', min: 1.0, max: 2.2, autoHint: 'Auto: Albumin / Globulin' },

  // KFT
  { id: 'urea', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Blood Urea', unit: 'mg/dl', normal: '15 - 45 mg/dl', min: 15, max: 45 },
  { id: 'bun', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Blood Urea Nitrogen (BUN)', unit: 'mg/dl', normal: '7 - 20 mg/dl', min: 7, max: 20, autoHint: 'Auto: Urea / 2.14' },
  { id: 'creatinine', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Serum Creatinine', unit: 'mg/dl', normal: '0.6 - 1.3 mg/dl', min: 0.6, max: 1.3 },
  { id: 'uric_acid', panelId: 'KFT', group: 'RENAL PROFILE', label: 'Serum Uric Acid', unit: 'mg/dl', normal: '3.5 - 7.2 mg/dl', min: 3.5, max: 7.2 },
  { id: 'sodium', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Sodium (Na+)', unit: 'mEq/L', normal: '135 - 145 mEq/L', min: 135, max: 145 },
  { id: 'potassium', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Potassium (K+)', unit: 'mEq/L', normal: '3.5 - 5.1 mEq/L', min: 3.5, max: 5.1 },
  { id: 'chloride', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Chloride (Cl-)', unit: 'mEq/L', normal: '98 - 107 mEq/L', min: 98, max: 107 },
  { id: 'calcium', panelId: 'KFT', group: 'SERUM ELECTROLYTES', label: 'Serum Calcium', unit: 'mg/dl', normal: '8.5 - 10.5 mg/dl', min: 8.5, max: 10.5 },

  // Lipid
  { id: 'chol_total', panelId: 'LIPID', label: 'Total Cholesterol', unit: 'mg/dl', normal: '0 - 200 mg/dl', min: 0, max: 200 },
  { id: 'triglycerides', panelId: 'LIPID', label: 'Triglycerides', unit: 'mg/dl', normal: '0 - 150 mg/dl', min: 0, max: 150 },
  { id: 'hdl', panelId: 'LIPID', label: 'HDL Cholesterol', unit: 'mg/dl', normal: '40 - 60 mg/dl', min: 40, max: 60 },
  { id: 'vldl', panelId: 'LIPID', label: 'VLDL Cholesterol', unit: 'mg/dl', normal: '5 - 30 mg/dl', min: 5, max: 30, autoHint: 'Auto: TG / 5' },
  { id: 'ldl', panelId: 'LIPID', label: 'LDL Cholesterol', unit: 'mg/dl', normal: '0 - 100 mg/dl', min: 0, max: 100, autoHint: 'Auto: Total - HDL - VLDL' },
  { id: 'chol_hdl_ratio', panelId: 'LIPID', label: 'Total Chol / HDL Ratio', unit: '', normal: '0 - 4.5', min: 0, max: 4.5, autoHint: 'Auto: Total / HDL' },

  // Thyroid
  { id: 't3', panelId: 'THYROID', label: 'T3 (Triiodothyronine)', unit: 'ng/dl', normal: '80 - 200 ng/dl', min: 80, max: 200 },
  { id: 't4', panelId: 'THYROID', label: 'T4 (Thyroxine)', unit: 'ug/dl', normal: '4.5 - 12.0 ug/dl', min: 4.5, max: 12.0 },
  { id: 'tsh', panelId: 'THYROID', label: 'TSH', unit: 'uIU/ml', normal: '0.4 - 4.5 uIU/ml', min: 0.4, max: 4.5 },

  // Serology
  { id: 'malaria_mp', panelId: 'FEVER_SEROLOGY', label: 'Malaria Antigen Test (Rapid)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE', 'Positive (Pv)', 'Positive (Pf)'], abnormal: ['positive', 'detected'] },
  { id: 'dengue_ns1', panelId: 'FEVER_SEROLOGY', label: 'Dengue NS1 Antigen', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'POSITIVE'], abnormal: ['positive', 'reactive'] },
  { id: 'dengue_igm_igg', panelId: 'FEVER_SEROLOGY', label: 'Dengue IgG / IgM', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'IgM Positive', 'IgG Positive'], abnormal: ['positive', 'reactive'] },
  { id: 'typhidot', panelId: 'FEVER_SEROLOGY', label: 'Typhidot (IgM / IgG)', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['NEGATIVE', 'IgM Positive', 'IgG Positive'], abnormal: ['positive'] },
  { id: 'crp', panelId: 'FEVER_SEROLOGY', group: 'INFLAMMATION & SEROLOGY', label: 'CRP (C-Reactive Protein)', unit: 'mg/L', normal: '0.0 - 6.0 mg/L', min: 0, max: 6 },
  { id: 'ra_factor', panelId: 'FEVER_SEROLOGY', group: 'INFLAMMATION & SEROLOGY', label: 'RA Factor', unit: '', normal: 'Negative (< 20)', kind: 'QUAL', options: ['Negative', 'Positive'], abnormal: ['positive', 'reactive'] },
  { id: 'aso_titre', panelId: 'FEVER_SEROLOGY', group: 'INFLAMMATION & SEROLOGY', label: 'ASO Titre', unit: 'IU/ml', normal: '0 - 200 IU/ml', min: 0, max: 200 },
  { id: 'hbsag', panelId: 'FEVER_SEROLOGY', group: 'VIRAL MARKERS', label: 'HBsAg', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'hcv', panelId: 'FEVER_SEROLOGY', group: 'VIRAL MARKERS', label: 'Anti-HCV', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'hiv', panelId: 'FEVER_SEROLOGY', group: 'VIRAL MARKERS', label: 'HIV I & II', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },
  { id: 'vdrl', panelId: 'FEVER_SEROLOGY', group: 'VIRAL MARKERS', label: 'VDRL', unit: '', normal: 'Non-Reactive', kind: 'QUAL', options: ['Non-Reactive', 'Reactive'], abnormal: ['reactive', 'positive'] },

  // Widal
  { id: 'widal_result', panelId: 'WIDAL', label: 'WIDAL TEST', unit: '', normal: 'NEGATIVE', kind: 'QUAL', options: ['POSITIVE', 'NEGATIVE'], abnormal: ['positive'] },
  { id: 'widal_o', panelId: 'WIDAL', label: 'S. Typhi  " O "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: 'widal_h', panelId: 'WIDAL', label: 'S. Typhi  " H "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: 'widal_ah', panelId: 'WIDAL', label: 'S. Para Typhi  " A H "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },
  { id: 'widal_bh', panelId: 'WIDAL', label: 'S. Para Typhi  " B H "', unit: '', normal: '< 1:80', kind: 'QUAL', options: ['NEGATIVE', '1:20', '1:40', '1:80', '1:160', '1:320', '1:640'], abnormal: ['1:80', '1:160', '1:320', '1:640', 'positive'] },

  // Urine R/E
  { id: 'urine_colour', panelId: 'URINE', group: 'PHYSICAL EXAMINATION', label: 'Colour', unit: '', normal: 'Pale Yellow', kind: 'QUAL', options: ['Pale Yellow', 'Yellow', 'Dark Yellow', 'Reddish'], abnormal: ['reddish', 'cloudy'] },
  { id: 'urine_appearance', panelId: 'URINE', group: 'PHYSICAL EXAMINATION', label: 'Appearance', unit: '', normal: 'Clear', kind: 'QUAL', options: ['Clear', 'Slightly Turbid', 'Turbid'], abnormal: ['turbid'] },
  { id: 'urine_sp_gravity', panelId: 'URINE', group: 'PHYSICAL EXAMINATION', label: 'Specific Gravity', unit: '', normal: '1.005 - 1.030', min: 1.005, max: 1.030 },
  { id: 'urine_ph', panelId: 'URINE', group: 'PHYSICAL EXAMINATION', label: 'Urine pH', unit: '', normal: '5.0 - 7.5', min: 5.0, max: 7.5 },
  { id: 'urine_sugar', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Urine Sugar', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Trace', '+', '++', '+++'], abnormal: ['trace', '+'] },
  { id: 'urine_albumin', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Urine Albumin (Protein)', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Trace', '+', '++', '+++'], abnormal: ['trace', '+'] },
  { id: 'urine_ketone', panelId: 'URINE', group: 'CHEMICAL EXAMINATION', label: 'Ketone Bodies', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Present'], abnormal: ['present', 'positive'] },
  { id: 'urine_pus_cells', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Pus Cells', unit: '/hpf', normal: '0 - 5 /hpf', min: 0, max: 5 },
  { id: 'urine_rbc', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'RBCs', unit: '/hpf', normal: '0 - 2 /hpf', min: 0, max: 2 },
  { id: 'urine_epi_cells', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Epithelial Cells', unit: '/hpf', normal: '0 - 5 /hpf', min: 0, max: 5 },
  { id: 'urine_crystals', panelId: 'URINE', group: 'MICROSCOPIC EXAMINATION', label: 'Crystals / Casts', unit: '', normal: 'Nil', kind: 'QUAL', options: ['Nil', 'Ca-Oxalate Seen', 'Amorphous Urates'], abnormal: ['seen', 'present'] },

  // Coag & Blood Grp
  { id: 'esr', panelId: 'HAEM_COAG', group: 'HAEMATOLOGY EXTRA', label: 'ESR (Westergren)', unit: 'mm/1st hr', normal: '0 - 20 mm/1st hr', min: 0, max: 20 },
  { id: 'blood_group', panelId: 'HAEM_COAG', group: 'HAEMATOLOGY EXTRA', label: 'Blood Group (ABO)', unit: '', normal: '-', kind: 'QUAL', options: ['O', 'A', 'B', 'AB'] },
  { id: 'rh_factor', panelId: 'HAEM_COAG', group: 'HAEMATOLOGY EXTRA', label: 'Rh Factor', unit: '', normal: '-', kind: 'QUAL', options: ['Positive', 'Negative'] },
  { id: 'bleeding_time', panelId: 'HAEM_COAG', group: 'COAGULATION PROFILE', label: 'Bleeding Time (BT)', unit: 'min', normal: '1 - 5 min', min: 1, max: 5 },
  { id: 'clotting_time', panelId: 'HAEM_COAG', group: 'COAGULATION PROFILE', label: 'Clotting Time (CT)', unit: 'min', normal: '4 - 10 min', min: 4, max: 10 },
  { id: 'pt_sec', panelId: 'HAEM_COAG', group: 'COAGULATION PROFILE', label: 'Prothrombin Time (PT)', unit: 'sec', normal: '11 - 15 sec', min: 11, max: 15 },
  { id: 'inr', panelId: 'HAEM_COAG', group: 'COAGULATION PROFILE', label: 'INR', unit: '', normal: '0.8 - 1.2', min: 0.8, max: 1.2 }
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
  if (changedId === 'urea') {
    const u = num('urea');
    if (u != null) next.bun = (u / 2.14).toFixed(1);
  }
  if (['chol_total', 'triglycerides', 'hdl'].includes(changedId)) {
    const tc = num('chol_total'), tg = num('triglycerides'), hdl = num('hdl');
    if (tg != null) next.vldl = (tg / 5).toFixed(1);
    const vldl = num('vldl');
    if (tc != null && hdl != null && vldl != null) next.ldl = Math.max(0, tc - hdl - vldl).toFixed(1);
    if (tc != null && hdl != null && hdl > 0) next.chol_hdl_ratio = (tc / hdl).toFixed(2);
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
