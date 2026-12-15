// Clinical descriptive report templates & antibiotic sensitivity catalog
// Exact parity with Android ClinicalTemplates.kt for seamless Firestore cloud sync

export const CS_SPECIMEN = 'cs_specimen';
export const CS_RESULT = 'cs_result';
export const CS_ORGANISM = 'cs_organism';
export const CS_COLONY = 'cs_colony';
export const CS_INCUBATION = 'cs_incubation';
export const CS_METHOD = 'cs_method';
export const CS_INTERPRETATION = 'cs_interpretation';

export const HISTO_TYPE = 'histo_type';
export const HISTO_SPECIMEN = 'histo_specimen';
export const HISTO_CLINICAL = 'histo_clinical';
export const HISTO_GROSS = 'histo_gross';
export const HISTO_MICROSCOPY = 'histo_microscopy';
export const HISTO_IMPRESSION = 'histo_impression';
export const HISTO_ADVICE = 'histo_advice';

export const WIDAL_METHOD = 'widal_method';
export const WIDAL_IMPRESSION = 'widal_impression';

export const SEMEN_IMPRESSION = 'semen_impression';

export const CULTURE_SPECIMENS = [
  'Urine (Mid-Stream)',
  'Blood (Aerobic Bottle)',
  'Pus / Wound Swab',
  'Sputum',
  'Throat Swab',
  'Stool'
];

export const CULTURE_RESULTS = [
  'No Growth',
  'Significant Growth',
  'Heavy Growth',
  'Moderate Growth',
  'Scanty Growth'
];

export const CULTURE_ORGANISMS = [
  'Escherichia coli',
  'Klebsiella pneumoniae',
  'Staphylococcus aureus',
  'Pseudomonas aeruginosa',
  'Enterococcus faecalis',
  'Salmonella Typhi',
  'Proteus mirabilis'
];

export const CULTURE_COLONIES = [
  '> 10^5 CFU/ml',
  '10^4 - 10^5 CFU/ml',
  'Gram Negative Bacilli',
  'Gram Positive Cocci',
  'Pure Culture Isolated'
];

export const CULTURE_INCUBATIONS = [
  '48 hours at 37°C (Aerobic)',
  '5 days at 37°C (Aerobic Blood Culture)',
  '72 hours at 37°C (Aerobic)'
];

export const CULTURE_ANTIBIOTICS = [
  { id: 'cs_ab_amikacin', name: 'Amikacin' },
  { id: 'cs_ab_amoxiclav', name: 'Amoxicillin + Clavulanic Acid' },
  { id: 'cs_ab_azithromycin', name: 'Azithromycin' },
  { id: 'cs_ab_cefixime', name: 'Cefixime' },
  { id: 'cs_ab_cefoperazone', name: 'Cefoperazone + Sulbactam' },
  { id: 'cs_ab_ceftriaxone', name: 'Ceftriaxone' },
  { id: 'cs_ab_ciprofloxacin', name: 'Ciprofloxacin' },
  { id: 'cs_ab_cotrimoxazole', name: 'Co-trimoxazole' },
  { id: 'cs_ab_doxycycline', name: 'Doxycycline' },
  { id: 'cs_ab_gentamicin', name: 'Gentamicin' },
  { id: 'cs_ab_imipenem', name: 'Imipenem' },
  { id: 'cs_ab_levofloxacin', name: 'Levofloxacin' },
  { id: 'cs_ab_linezolid', name: 'Linezolid' },
  { id: 'cs_ab_meropenem', name: 'Meropenem' },
  { id: 'cs_ab_nitrofurantoin', name: 'Nitrofurantoin' },
  { id: 'cs_ab_norfloxacin', name: 'Norfloxacin' },
  { id: 'cs_ab_ofloxacin', name: 'Ofloxacin' },
  { id: 'cs_ab_piptaz', name: 'Piperacillin + Tazobactam' }
];

export const CULTURE_ALL_KEYS = [
  CS_SPECIMEN,
  CS_RESULT,
  CS_ORGANISM,
  CS_COLONY,
  CS_INCUBATION,
  CS_METHOD,
  CS_INTERPRETATION,
  ...CULTURE_ANTIBIOTICS.map(ab => ab.id)
];

export const HISTO_ALL_KEYS = [
  HISTO_TYPE,
  HISTO_SPECIMEN,
  HISTO_CLINICAL,
  HISTO_GROSS,
  HISTO_MICROSCOPY,
  HISTO_IMPRESSION,
  HISTO_ADVICE
];

export const CULTURE_PRESETS = [
  {
    id: 'urine_no_growth',
    title: 'Urine C/S — No Growth',
    subtitle: 'Standard 48 hrs sterile urine report',
    values: {
      [CS_SPECIMEN]: 'Urine (Mid-Stream)',
      [CS_RESULT]: 'No Growth',
      [CS_INCUBATION]: '48 hours at 37°C (Aerobic)',
      [CS_INTERPRETATION]: 'No significant bacterial growth isolated in the given specimen.'
    }
  },
  {
    id: 'urine_ecoli_sir',
    title: 'Urine C/S — E. coli (S/I/R)',
    subtitle: 'Growth + Antibiotic Sensitivity table',
    values: {
      [CS_SPECIMEN]: 'Urine (Mid-Stream)',
      [CS_RESULT]: 'Significant Growth',
      [CS_ORGANISM]: 'Escherichia coli',
      [CS_COLONY]: '> 10^5 CFU/ml',
      [CS_INCUBATION]: '48 hours at 37°C (Aerobic)',
      [CS_METHOD]: 'Kirby-Bauer Disc Diffusion',
      [CS_INTERPRETATION]: 'Significant growth of Escherichia coli (> 10^5 CFU/ml) isolated. Antibiotic sensitivity pattern tabulated below.',
      cs_ab_amikacin: 'S',
      cs_ab_nitrofurantoin: 'S',
      cs_ab_meropenem: 'S',
      cs_ab_imipenem: 'S',
      cs_ab_piptaz: 'S',
      cs_ab_gentamicin: 'S',
      cs_ab_ceftriaxone: 'I',
      cs_ab_amoxiclav: 'I',
      cs_ab_ciprofloxacin: 'R',
      cs_ab_norfloxacin: 'R',
      cs_ab_cefixime: 'R',
      cs_ab_cotrimoxazole: 'R'
    }
  },
  {
    id: 'blood_no_growth',
    title: 'Blood Culture — No Growth',
    subtitle: '5-day aerobic sterile blood culture',
    values: {
      [CS_SPECIMEN]: 'Blood (Aerobic Bottle)',
      [CS_RESULT]: 'No Growth',
      [CS_INCUBATION]: '5 days at 37°C (Aerobic Blood Culture)',
      [CS_INTERPRETATION]: 'No aerobic bacterial growth detected after 5 days of incubation at 37°C.'
    }
  },
  {
    id: 'blood_styphi_sir',
    title: 'Blood Culture — S. Typhi (S/I/R)',
    subtitle: 'Enteric fever isolate + sensitivity',
    values: {
      [CS_SPECIMEN]: 'Blood (Aerobic Bottle)',
      [CS_RESULT]: 'Significant Growth',
      [CS_ORGANISM]: 'Salmonella Typhi',
      [CS_COLONY]: 'Gram Negative Bacilli',
      [CS_INCUBATION]: '48 hours at 37°C (Aerobic)',
      [CS_METHOD]: 'Kirby-Bauer Disc Diffusion',
      [CS_INTERPRETATION]: 'Blood culture positive for Salmonella Typhi. Treat as per antibiotic susceptibility profile.',
      cs_ab_ceftriaxone: 'S',
      cs_ab_azithromycin: 'S',
      cs_ab_cefixime: 'S',
      cs_ab_meropenem: 'S',
      cs_ab_cotrimoxazole: 'S',
      cs_ab_amoxiclav: 'I',
      cs_ab_ofloxacin: 'I',
      cs_ab_ciprofloxacin: 'R'
    }
  },
  {
    id: 'pus_staph_sir',
    title: 'Pus / Swab C/S — Staph. aureus',
    subtitle: 'Wound swab isolate + S/I/R',
    values: {
      [CS_SPECIMEN]: 'Pus / Wound Swab',
      [CS_RESULT]: 'Heavy Growth',
      [CS_ORGANISM]: 'Staphylococcus aureus',
      [CS_COLONY]: 'Gram Positive Cocci',
      [CS_INCUBATION]: '48 hours at 37°C (Aerobic)',
      [CS_METHOD]: 'Kirby-Bauer Disc Diffusion',
      [CS_INTERPRETATION]: 'Heavy growth of Staphylococcus aureus isolated from specimen. Correlate clinically.',
      cs_ab_linezolid: 'S',
      cs_ab_amikacin: 'S',
      cs_ab_gentamicin: 'S',
      cs_ab_doxycycline: 'S',
      cs_ab_amoxiclav: 'I',
      cs_ab_levofloxacin: 'I',
      cs_ab_ciprofloxacin: 'R',
      cs_ab_azithromycin: 'R'
    }
  }
];

export const SEMEN_IMPRESSION_OPTIONS = [
  'Normozoospermia (Normal Semen Parameters as per WHO Criteria)',
  'Oligozoospermia (Reduced Sperm Concentration)',
  'Asthenozoospermia (Reduced Sperm Motility)',
  'Oligoasthenozoospermia (Low Count & Motility)',
  'Azoospermia (No Spermatozoa Seen in Centrifuged Deposit)',
  'Leukocytospermia — Correlate Clinically & Advise Semen Culture'
];

export const SEMEN_PRESETS = [
  {
    id: 'semen_normal',
    title: 'Normozoospermia (Normal)',
    subtitle: 'WHO normal count & motility',
    values: {
      semen_abstinence: '3 Days',
      semen_collection_mode: 'Masturbation',
      semen_colour: 'Greyish White',
      semen_viscosity: 'Normal',
      semen_volume: '2.5',
      semen_ph: '7.5',
      semen_liquefaction: '20',
      semen_count: '54',
      semen_motility: '65',
      semen_prog_motility: '45',
      semen_non_prog: '20',
      semen_immotile: '35',
      semen_vitality: '74',
      semen_morphology: '14',
      semen_pus_cells: '2',
      semen_rbc: 'Nil',
      semen_epi_cells: '1 - 2',
      semen_agglutination: 'Absent',
      [SEMEN_IMPRESSION]: 'Normozoospermia (Normal Semen Parameters as per WHO Criteria)'
    }
  },
  {
    id: 'semen_oligo',
    title: 'Oligozoospermia',
    subtitle: 'Low sperm count (< 15 mill/ml)',
    values: {
      semen_abstinence: '3 Days',
      semen_collection_mode: 'Masturbation',
      semen_colour: 'Greyish White',
      semen_viscosity: 'Normal',
      semen_volume: '2.0',
      semen_ph: '7.6',
      semen_liquefaction: '25',
      semen_count: '8.5',
      semen_motility: '44',
      semen_prog_motility: '32',
      semen_non_prog: '12',
      semen_immotile: '56',
      semen_vitality: '60',
      semen_morphology: '6',
      semen_pus_cells: '3',
      semen_rbc: 'Nil',
      semen_agglutination: 'Absent',
      [SEMEN_IMPRESSION]: 'Oligozoospermia (Reduced Sperm Concentration). Repeat semen analysis advised after 2 - 4 weeks.'
    }
  },
  {
    id: 'semen_astheno',
    title: 'Asthenozoospermia',
    subtitle: 'Reduced progressive motility',
    values: {
      semen_abstinence: '4 Days',
      semen_collection_mode: 'Masturbation',
      semen_colour: 'Greyish White',
      semen_viscosity: 'Slightly Increased',
      semen_volume: '2.4',
      semen_ph: '7.5',
      semen_liquefaction: '30',
      semen_count: '38',
      semen_motility: '28',
      semen_prog_motility: '14',
      semen_non_prog: '14',
      semen_immotile: '72',
      semen_vitality: '52',
      semen_morphology: '8',
      semen_pus_cells: '6',
      semen_rbc: 'Nil',
      semen_agglutination: 'Absent',
      [SEMEN_IMPRESSION]: 'Asthenozoospermia (Reduced Sperm Motility). Correlate clinically.'
    }
  },
  {
    id: 'semen_azoo',
    title: 'Azoospermia',
    subtitle: 'No spermatozoa seen',
    values: {
      semen_abstinence: '3 Days',
      semen_collection_mode: 'Masturbation',
      semen_colour: 'Translucent White',
      semen_viscosity: 'Normal',
      semen_volume: '1.8',
      semen_ph: '7.4',
      semen_liquefaction: '20',
      semen_count: '0',
      semen_motility: '0',
      semen_pus_cells: '2',
      semen_rbc: 'Nil',
      semen_agglutination: 'Absent',
      [SEMEN_IMPRESSION]: 'Azoospermia (No Spermatozoa Seen in Wet Mount & Centrifuged Deposit). Advise repeat sample & FSH/LH correlation.'
    }
  }
];

export const HISTO_STUDY_TYPES = [
  'HISTOPATHOLOGY (BIOPSY)',
  'CYTOLOGY (FNAC)',
  'CERVICAL PAP SMEAR (BETHESDA)',
  'FLUID CYTOLOGY'
];

export const HISTO_PRESETS = [
  {
    id: 'histo_biopsy_benign',
    title: 'Biopsy — Chronic Inflammation',
    subtitle: 'Benign non-specific inflammatory biopsy',
    values: {
      [HISTO_TYPE]: 'HISTOPATHOLOGY (BIOPSY)',
      [HISTO_SPECIMEN]: 'Soft tissue / mucosal biopsy in 10% neutral buffered formalin',
      [HISTO_CLINICAL]: 'Localized swelling / chronic lesion — rule out malignancy',
      [HISTO_GROSS]: 'Received single grey-white soft tissue bit measuring 1.2 x 0.8 x 0.5 cm. Entire tissue processed in one cassette.',
      [HISTO_MICROSCOPY]: 'H&E stained sections show benign lining epithelium with underlying fibrocollagenous stroma exhibiting dense lymphoplasmacytic infiltrate, scattered macrophages, and proliferating capillaries. No atypia, granuloma, or malignancy seen.',
      [HISTO_IMPRESSION]: 'CHRONIC NON-SPECIFIC INFLAMMATION. NEGATIVE FOR MALIGNANCY.',
      [HISTO_ADVICE]: 'Correlate clinically and radiologically.'
    }
  },
  {
    id: 'histo_fnac_lymph',
    title: 'FNAC — Reactive Lymphadenitis',
    subtitle: 'Benign cervical/axillary node FNAC',
    values: {
      [HISTO_TYPE]: 'CYTOLOGY (FNAC)',
      [HISTO_SPECIMEN]: 'Right cervical lymph node — FNAC smears (Giemsa & Pap stained)',
      [HISTO_CLINICAL]: 'Palpable cervical lymphadenopathy (1.5 cm, mobile, non-tender)',
      [HISTO_GROSS]: 'Aspirate yielded blood-mixed particulate material. Four air-dried and alcohol-fixed smears prepared.',
      [HISTO_MICROSCOPY]: 'Cellular smears show a polymorphous population of lymphoid cells comprising mature small lymphocytes, centrocytes, centroblasts, immunoblasts, and tingible body macrophages in a reactive background. No epithelioid granuloma, Reed-Sternberg cell, or atypical cells seen.',
      [HISTO_IMPRESSION]: 'REACTIVE LYMPHOID HYPERPLASIA (REACTIVE LYMPHADENITIS).',
      [HISTO_ADVICE]: 'Follow-up clinically; repeat FNAC or excision biopsy if node persists or enlarges.'
    }
  },
  {
    id: 'histo_fnac_fibroadenoma',
    title: 'FNAC — Fibroadenoma Breast',
    subtitle: 'Benign proliferative breast lump',
    values: {
      [HISTO_TYPE]: 'CYTOLOGY (FNAC)',
      [HISTO_SPECIMEN]: 'Breast lump (Upper outer quadrant) — FNAC smears',
      [HISTO_CLINICAL]: 'Well-circumscribed, mobile, painless breast lump',
      [HISTO_GROSS]: 'Aspirate yielded cellular whitish material. Four smears stained with MGG and H&E.',
      [HISTO_MICROSCOPY]: 'Smears are moderately cellular showing cohesive staghorn-like branching monolayered sheets of benign ductal epithelial cells with interspersed myoepithelial cells, numerous bare bipolar nuclei, and fibromyxoid stromal fragments in the background. No nuclear pleomorphism or atypia.',
      [HISTO_IMPRESSION]: 'FIBROADENOMA OF BREAST (BENIGN PROLIFERATIVE BREAST DISEASE — C2).',
      [HISTO_ADVICE]: 'Correlate with Triple Assessment (Clinical + USG / Mammography).'
    }
  },
  {
    id: 'histo_pap_nilm',
    title: 'Pap Smear — NILM (Normal)',
    subtitle: 'Bethesda System negative smear',
    values: {
      [HISTO_TYPE]: 'CERVICAL PAP SMEAR (BETHESDA)',
      [HISTO_SPECIMEN]: 'Cervical scrape smear (Ectocervix & Endocervix) — Conventional Pap',
      [HISTO_CLINICAL]: 'Routine cervical screening / discharge per vaginum',
      [HISTO_GROSS]: 'Received two alcohol-fixed glass slides stained by Papanicolaou method. Satisfactory for evaluation; endocervical / transformation zone component present.',
      [HISTO_MICROSCOPY]: 'Smears show predominantly superficial and intermediate squamous epithelial cells with normal N:C ratio and regular chromatin, admixed with benign endocervical cells and mild neutrophilic infiltrate. No koilocytosis, dysplasia, or intraepithelial lesion seen.',
      [HISTO_IMPRESSION]: 'NEGATIVE FOR INTRAEPITHELIAL LESION OR MALIGNANCY (NILM) — MILD NON-SPECIFIC INFLAMMATION.',
      [HISTO_ADVICE]: 'Routine follow-up screening as per clinical guidelines.'
    }
  },
  {
    id: 'histo_fluid_benign',
    title: 'Fluid Cytology — Benign Effusion',
    subtitle: 'Pleural / Ascitic fluid cytology',
    values: {
      [HISTO_TYPE]: 'FLUID CYTOLOGY',
      [HISTO_SPECIMEN]: 'Pleural / Ascitic fluid — Cytospin centrifuged smears',
      [HISTO_CLINICAL]: 'Serous effusion — rule out malignant cells',
      [HISTO_GROSS]: 'Received 15 ml slightly turbid straw-colored fluid. Centrifuged deposit smears stained with MGG and Pap.',
      [HISTO_MICROSCOPY]: 'Smears show reactive mesothelial cells in small clusters and singly, admixed with mature lymphocytes, macrophages, and occasional neutrophils in a proteinaceous background. No malignant cells identified.',
      [HISTO_IMPRESSION]: 'BENIGN REACTIVE EFFUSION — NEGATIVE FOR MALIGNANT CELLS.',
      [HISTO_ADVICE]: 'Correlate with fluid biochemistry (ADA / Protein / Sugar) and imaging.'
    }
  }
];

export function isCultureGrowth(values) {
  const v = values || {};
  const res = String(v[CS_RESULT] || '').trim().toLowerCase();
  const org = String(v[CS_ORGANISM] || '').trim();
  const anyAb = CULTURE_ANTIBIOTICS.some(ab => String(v[ab.id] || '').trim().length > 0);
  if (res.includes('no growth') || res.includes('sterile') || res.includes('negative')) {
    return anyAb && org.length > 0;
  }
  return res.length > 0 || org.length > 0 || anyAb;
}

export function selectedAntibiotics(values) {
  const v = values || {};
  const out = [];
  CULTURE_ANTIBIOTICS.forEach(ab => {
    const grade = String(v[ab.id] || '').trim().toUpperCase();
    if (grade === 'S' || grade === 'I' || grade === 'R') {
      out.push({ id: ab.id, name: ab.name, grade });
    }
  });
  return out;
}

export function defaultCultureRemarks(specimen) {
  const isUrine = String(specimen || '').toLowerCase().includes('urine');
  if (isUrine) {
    return [
      'There may be an alteration in the growth characteristic of an organism if the Patient is under treatment with any antibiotic and if not withdrawn at least 48 hours prior to this specimen. Hence the interpretation may be done accordingly.',
      'Urine sample containing over 10^5 colonies of organism/ml is reported as significant bacteriuria.'
    ];
  }
  return [
    'Prior antibiotic administration may suppress bacterial growth and yield false-negative culture results. Please correlate clinically.',
    'Sensitivity Legend: S = Sensitive, I = Intermediate, R = Resistant (Kirby-Bauer Disc Diffusion Method — CLSI Guidelines).'
  ];
}

export function suggestedWidalImpression(values, widalOverallFn) {
  const v = values || {};
  const overall = String(v.widal_result || '').trim() || (typeof widalOverallFn === 'function' ? widalOverallFn(v) : 'NEGATIVE');
  if (overall.toUpperCase().includes('POSITIVE')) {
    return 'Significant agglutinin titre (>= 1:80) detected against Salmonella antigen(s). Suggestive of Enteric Fever (Typhoid). Correlate clinically and with Blood Culture / CBC.';
  }
  return 'No significant agglutinin titre (< 1:80) detected against S. Typhi or S. Paratyphi antigens. A single negative test does not rule out early infection; repeat after 5 - 7 days if fever persists.';
}
