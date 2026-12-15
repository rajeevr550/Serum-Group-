// Bridge & smart patient extractor for https://rajeevr550.github.io/Labtrack-Pro/
// Supports same-origin live localStorage/IndexedDB/form sync (e.g. GitHub Pages on rajeevr550.github.io),
// strict-origin postMessage sync, and fallback JSON/text quick import.

import { getAllPanels } from './catalog.js?v=20261215d';

export const LABTRACK_URL = 'https://rajeevr550.github.io/Labtrack-Pro/';
export const LABTRACK_ALLOWED_ORIGIN = 'https://rajeevr550.github.io';
// Bumped to v2 so previously polluted same-origin caches (MediRx / Masters) are cleared automatically
export const LABTRACK_QUEUE_STORAGE_KEY = 'cbc_labtrack_queue_v2';
const LEGACY_QUEUE_STORAGE_KEY = 'cbc_labtrack_queue_v1';

const EXPLICIT_PATIENT_NAME_KEYS = ['patientName', 'patient_name', 'pName', 'ptName', 'pt_name'];
const NAME_KEYS = [...EXPLICIT_PATIENT_NAME_KEYS, 'name', 'fullName', 'full_name', 'patient'];

const EXPLICIT_SAMPLE_CODE_KEYS = [
  'sampleCode', 'sample_code', 'sampleId', 'sample_id', 'sampleNo', 'sample_no',
  'sampleNumber', 'sample_number', 'labNo', 'lab_no', 'patientCode', 'patient_code',
  'bookingId', 'booking_id', 'trackingId', 'tracking_id'
];

const PATIENT_CODE_KEYS = [
  ...EXPLICIT_SAMPLE_CODE_KEYS,
  'regNo', 'reg_no', 'receiptNo', 'receipt_no', 'uhid', 'caseId', 'case_id', 'code'
];

// Keys belonging to CBC Lab PDF, MediRx, Firebase, or system state — never scan as LabTrack Pro
const SKIP_STORAGE_KEYS = /^(cbc_|medirx|medi_rx|medi-rx|rx_|rx-|prescription|pharmacy|clinic_|firebase:|loglevel|theme|darkMode|__|google|gapi|auth|token|session|sw_|workbox)/i;

// Storage key names that clearly store Masters/Doctors/Tests/Labs/Settings rather than LabTrack samples
const NON_SAMPLE_STORAGE_KEY = /(^|[_\-.])(doctors?|refdoctors?|referringdoctors?|tests?|testlist|testmaster|testcatalog|panels?|labs?|outsourcelabs?|centres?|centers?|branches?|masters?|staff|agents?|collectors?|phlebotom\w*|users?|profiles?|settings?|config|preferences?|medicines?|drugs?|prescriptions?|rx|rxlist|templates?|packages?|rates?|prices?|audit|logs?|notifications?|medirx)([_\-.]|$)/i;

// Keys strongly associated with LabTrack Pro sample/patient storage
const PRIORITY_STORAGE_KEY = /(labtrack|lab_track|lab-track|samples?|smp|bookings?)/i;

// Inside a state JSON object, skip these master/config/MediRx branches completely
const SKIP_CONTAINER_KEYS = /^(doctors?|refDoctors?|referringDoctors?|tests?|testList|testMaster|testCatalog|panels?|labs?|outsourceLabs?|centres?|centers?|branches?|masters?|staff|collectors?|phlebotomists?|agents?|users?|profiles?|settings?|config|preferences?|medicines?|drugs?|prescriptions?|rx|rxList|templates?|packages?|rates?|prices?|audit|logs?|notifications?|categories?|departments?|syncMeta|meta|labProfile|clinicProfile|doctorProfile)$/i;

// Inside a root/state JSON object, if any of these sample/patient collection keys exist as an array,
// read ONLY from them and ignore sibling master arrays (doctors/tests/labs/etc.).
const PRIORITY_COLLECTION_KEYS = [
  'samples', 'sampleList', 'sample_list', 'labSamples', 'lab_samples',
  'sampleEntries', 'sample_entries', 'patients', 'patientList', 'patient_list',
  'bookings', 'labEntries', 'lab_entries'
];

// Keys that indicate MediRx / prescription records rather than LabTrack Pro samples
const MEDIRX_ONLY_KEYS = [
  'medicines', 'medicineList', 'drugs', 'dosage', 'frequency', 'prescriptions',
  'rxId', 'rxNo', 'chiefComplaint', 'complaints', 'vitals', 'advice', 'followUpDate'
];

// Keys that indicate Master records (Doctors / Tests / Labs / Staff / Users)
const MASTER_ONLY_KEYS = [
  'specialization', 'qualification', 'degree', 'commission', 'commissionRate',
  'mciNo', 'regNumber', 'password', 'passwordHash', 'normalRange', 'refRange',
  'turnaroundTime', 'tat', 'isMaster', 'labType', 'centreType', 'outsourceRate', 'b2bPrice'
];

export function isIgnoredLabTrackStorageKey(key) {
  if (!key) return true;
  if (key === LABTRACK_QUEUE_STORAGE_KEY || key === LEGACY_QUEUE_STORAGE_KEY) return true;
  if (SKIP_STORAGE_KEYS.test(key)) return true;
  // Skip pure master/medirx keys unless the key itself also names labtrack/sample
  if (NON_SAMPLE_STORAGE_KEY.test(key) && !/(labtrack|sample)/i.test(key)) return true;
  return false;
}

function pick(obj, keys) {
  if (!obj || typeof obj !== 'object') return '';
  for (const k of keys) {
    const v = obj[k];
    if (v !== undefined && v !== null && String(v).trim() !== '') return v;
  }
  return '';
}

function hasAnyValue(obj, keys) {
  if (!obj || typeof obj !== 'object') return false;
  for (const k of keys) {
    const v = obj[k];
    if (v === undefined || v === null) continue;
    if (Array.isArray(v)) {
      if (v.length > 0) return true;
    } else if (typeof v === 'boolean') {
      return true;
    } else if (typeof v === 'object') {
      if (Object.keys(v).length > 0) return true;
    } else if (String(v).trim() !== '') {
      return true;
    }
  }
  return false;
}

function pickInt(obj, keys) {
  if (!obj || typeof obj !== 'object') return 0;
  for (const k of keys) {
    const raw = obj[k];
    if (raw === undefined || raw === null || raw === '') continue;
    const cleaned = typeof raw === 'number' ? raw : parseFloat(String(raw).replace(/[^0-9.]/g, ''));
    if (Number.isFinite(cleaned) && cleaned >= 0 && cleaned <= 999999) {
      return Math.round(cleaned);
    }
  }
  return 0;
}

function looksLikeSampleCodeValue(val) {
  const s = String(val || '').trim();
  if (s.length < 3 || s.length > 40) return false;
  return /^(smp|lab|pt|pat|mu|reg|bk)[-_/\s]?\d/i.test(s) || /\d{4}[-_/]\d{2,}/.test(s);
}

function looksLikePatient(obj) {
  if (!obj || typeof obj !== 'object' || Array.isArray(obj)) return false;

  const explicitName = String(pick(obj, EXPLICIT_PATIENT_NAME_KEYS)).trim();
  const anyName = explicitName || String(pick(obj, NAME_KEYS)).trim();
  if (anyName.length < 2 || anyName.length > 90 || /^\d+$/.test(anyName)) return false;

  const explicitSampleCode = String(pick(obj, EXPLICIT_SAMPLE_CODE_KEYS)).trim();
  const genericCode = String(pick(obj, ['code', 'regNo', 'receiptNo'])).trim();
  const hasExplicitSampleCode = Boolean(explicitSampleCode) || looksLikeSampleCodeValue(genericCode);

  // Hard reject MediRx prescriptions unless explicitly carrying a LabTrack sample code
  if (!hasExplicitSampleCode && hasAnyValue(obj, MEDIRX_ONLY_KEYS)) return false;

  // Hard reject Doctor/Test/Lab/Staff Master objects
  if (!explicitName && !hasExplicitSampleCode) {
    if (hasAnyValue(obj, MASTER_ONLY_KEYS)) return false;
    if (/^dr\.?\s/i.test(anyName)) return false;
    if (obj.role !== undefined || obj.email !== undefined) return false;
  }

  // Clinical / Sample signals (bare phone, price, or createdAt alone are NOT enough!)
  const hasAge = hasAnyValue(obj, ['age', 'patientAge', 'patient_age', 'pAge', 'ageSex', 'age_sex']);
  const hasSex = hasAnyValue(obj, ['sex', 'gender', 'patientSex', 'patient_sex', 'pSex']);
  const hasDoctor = hasAnyValue(obj, [
    'referredBy', 'referred_by', 'refBy', 'ref_by', 'refDoctor', 'ref_doctor',
    'doctor', 'doctorName', 'doctor_name', 'drName', 'consultant'
  ]);
  const hasTests = hasAnyValue(obj, [
    'tests', 'selectedTests', 'selected_tests', 'testNames', 'test_names',
    'panels', 'investigations', 'testList', 'test_list', 'test', 'testName', 'test_name'
  ]);
  const hasSampleStatusOrBilling = hasAnyValue(obj, [
    'totalAmount', 'total_amount', 'paidAmount', 'paid_amount', 'dueAmount', 'balance',
    'paymentStatus', 'payment_status', 'payStatus', 'labStatus', 'lab_status',
    'deliveryStatus', 'delivery_status', 'dispatchStatus', 'sampleStatus', 'reportStatus',
    'delivered', 'isDelivered', 'reportDelivered', 'inHouseLab', 'collectionDate'
  ]);
  const hasPhone = hasAnyValue(obj, ['phone', 'mobile', 'mobileNo', 'mobile_no', 'phoneNumber', 'whatsapp', 'contact']);

  const clinicalSignals =
    (hasAge ? 1 : 0) +
    (hasSex ? 1 : 0) +
    (hasDoctor ? 1 : 0) +
    (hasTests ? 1 : 0) +
    (hasSampleStatusOrBilling ? 1 : 0);

  if (explicitName) {
    return hasExplicitSampleCode || clinicalSignals >= 1 || hasPhone;
  }
  if (hasExplicitSampleCode) {
    return clinicalSignals >= 1 || hasPhone;
  }
  // Without explicit patientName or sampleCode, require at least 2 distinct clinical signals
  // so Test Masters ({name, price}), Doctor Masters ({name, phone}), and Profiles ({name, createdAt}) never match.
  return clinicalSignals >= 2;
}

function isDeliveredInLabTrack(obj) {
  if (!obj || typeof obj !== 'object') return false;
  if (obj.delivered === true || obj.isDelivered === true || obj.reportDelivered === true) return true;
  const statusFields = [
    obj.deliveryStatus, obj.delivery_status, obj.reportStatus, obj.report_status,
    obj.status, obj.sampleStatus, obj.sample_status, obj.dispatchStatus, obj.labStatus
  ];
  for (const raw of statusFields) {
    if (typeof raw !== 'string') continue;
    const low = raw.trim().toLowerCase();
    if (!low) continue;
    if (low === 'delivered' || (low.includes('delivered') && !low.includes('undelivered') && !low.includes('not delivered'))) {
      return true;
    }
  }
  return false;
}

function normalizeDisplayDate(raw) {
  const clean = String(raw || '').trim();
  if (!clean) return '';
  let m = clean.match(/^(\d{1,2})[/\-.](\d{1,2})[/\-.](\d{4})/);
  if (m) return `${m[1].padStart(2, '0')}/${m[2].padStart(2, '0')}/${m[3]}`;
  m = clean.match(/^(\d{4})[/\-.](\d{1,2})[/\-.](\d{1,2})/);
  if (m) return `${m[3].padStart(2, '0')}/${m[2].padStart(2, '0')}/${m[1]}`;
  if (/^\d{10,13}$/.test(clean)) {
    const num = Number(clean);
    const ms = clean.length === 10 ? num * 1000 : num;
    const d = new Date(ms);
    if (!Number.isNaN(d.getTime())) {
      return `${String(d.getDate()).padStart(2, '0')}/${String(d.getMonth() + 1).padStart(2, '0')}/${d.getFullYear()}`;
    }
  }
  // Parse human-readable dates like "14 Dec 2026, 03:06 pm"
  const parsed = new Date(clean);
  if (!Number.isNaN(parsed.getTime()) && parsed.getFullYear() >= 2020 && parsed.getFullYear() <= 2100) {
    return `${String(parsed.getDate()).padStart(2, '0')}/${String(parsed.getMonth() + 1).padStart(2, '0')}/${parsed.getFullYear()}`;
  }
  return '';
}

function parseAgeAndSex(rawAge, rawSex) {
  const ageStr = String(rawAge || '').trim();
  let sexStr = String(rawSex || '').trim();
  if (!sexStr && ageStr) {
    const low = ageStr.toLowerCase();
    if (low.includes('female') || /(?:\/|\s)f\b/.test(low)) sexStr = 'Female';
    else if (low.includes('male') || /(?:\/|\s)m\b/.test(low)) sexStr = 'Male';
  }
  const ageMatch = ageStr.match(/(\d{1,3})/);
  const age = ageMatch ? ageMatch[1] : '';
  const lowSex = sexStr.toLowerCase();
  const sex = lowSex.startsWith('f') || lowSex.includes('female')
    ? 'Female'
    : lowSex.startsWith('o') || lowSex.includes('other')
      ? 'Other'
      : 'Male';
  return { age, sex };
}

function normalizePaymentMode(raw) {
  const low = String(raw || '').trim().toLowerCase();
  if (low.includes('upi') || low.includes('gpay') || low.includes('phonepe') || low.includes('paytm')) return 'UPI';
  if (low.includes('card') || low.includes('debit') || low.includes('credit')) return 'Card';
  if (low.includes('online') || low.includes('net') || low.includes('bank')) return 'Online';
  return 'Cash';
}

function extractTestNames(obj) {
  const keys = [
    'tests', 'selectedTests', 'selected_tests', 'testNames', 'test_names',
    'panels', 'investigations', 'testList', 'test_list', 'test', 'testName', 'test_name', 'package'
  ];
  const out = new Set();
  for (const k of keys) {
    const raw = obj[k];
    if (!raw) continue;
    if (Array.isArray(raw)) {
      raw.slice(0, 30).forEach(item => {
        const lbl = typeof item === 'string'
          ? item.trim()
          : String(pick(item, ['name', 'title', 'label', 'testName', 'test', 'panel', 'id'])).trim();
        if (lbl) out.add(lbl.slice(0, 60));
      });
    } else if (typeof raw === 'string') {
      raw.split(/[,;•+|\n]+/).forEach(part => {
        const clean = part.trim();
        if (clean) out.add(clean.slice(0, 60));
      });
    }
  }
  return Array.from(out).slice(0, 30);
}

export function mapTestNamesToPanels(testNames, profile = null) {
  if (!Array.isArray(testNames) || testNames.length === 0) return [];
  const allPanels = getAllPanels(profile);
  const matched = new Set();

  testNames.forEach(raw => {
    const t = String(raw || '').trim().toLowerCase();
    if (!t) return;

    const direct = allPanels.find(p =>
      p.shortTitle.toLowerCase() === t || p.id.toLowerCase() === t
    );
    if (direct) {
      matched.add(direct.id);
      return;
    }

    if (t.includes('cbc') || t.includes('complete blood') || t.includes('hemogram') || t.includes('haemogram') || t === 'hb' || t.includes('hemoglobin') || t.includes('platelet')) matched.add('CBC');
    else if (t.includes('lft') || t.includes('liver') || t.includes('bilirubin')) matched.add('LFT');
    else if (t.includes('sgpt') || t.includes('sgot') || t.includes('alt') || t.includes('ast')) matched.add('SGPT_SGOT');
    else if (t.includes('kft') || t.includes('rft') || t.includes('kidney') || t.includes('renal') || t.includes('creatinine') || t.includes('urea') || t.includes('uric')) matched.add('KFT');
    else if (t.includes('sugar') || t.includes('fbs') || t.includes('ppbs') || t.includes('rbs') || t.includes('glucose') || t.includes('hba1c') || t.includes('diabet')) matched.add('SUGAR');
    else if (t.includes('lipid') || t.includes('cholesterol') || t.includes('triglyceride')) matched.add('LIPID');
    else if (t.includes('thyroid') || t.includes('tft') || t.includes('tsh') || t.includes('t3') || t.includes('t4')) matched.add('THYROID');
    else if (t.includes('widal') || t.includes('typhoid')) matched.add('WIDAL');
    else if (t.includes('malaria') || t.includes('dengue') || t.includes('ns1') || t.includes('mp') || t.includes('typhidot') || t.includes('chikungunya') || t.includes('fever')) matched.add('FEVER_SEROLOGY');
    else if (t.includes('hiv') || t.includes('hbsag') || t.includes('hcv') || t.includes('vdrl') || t.includes('viral')) matched.add('VIRAL_SEROLOGY');
    else if (t.includes('electrolyte') || t.includes('sodium') || t.includes('potassium') || t.includes('calcium')) matched.add('ELECTROLYTES');
    else if (t.includes('vitamin') || t.includes('vit d') || t.includes('b12') || t.includes('iron') || t.includes('ferritin')) matched.add('VIT_CARDIAC');
    else if (t.includes('cardiac') || t.includes('troponin') || t.includes('cpk')) matched.add('CARDIAC');
    else if (t.includes('hormone') || t.includes('prolactin') || t.includes('testosterone') || t.includes('fsh') || t.includes('lh') || t.includes('amh') || t.includes('cortisol')) matched.add('HORMONES');
    else if (t.includes('ra factor') || t.includes('rheumat') || t.includes('crp') || t.includes('aso') || t.includes('arthritis')) matched.add('ARTHRITIS');
    else if (t.includes('culture') || t.includes('c/s') || t.includes('sensitivity') || t.includes('bacteriology')) matched.add('CULTURE_SENSITIVITY');
    else if (t.includes('histopath') || t.includes('biopsy') || t.includes('fnac') || t.includes('pap smear') || t.includes('cytology')) matched.add('HISTOPATHOLOGY');
    else if (t.includes('urine')) matched.add('URINE');
    else if (t.includes('upt') || t.includes('pregnancy') || t.includes('hcg')) matched.add('PREGNANCY');
    else if (t.includes('stool')) matched.add('STOOL_SEMEN');
    else if (t.includes('semen')) matched.add('SEMEN');
    else if (t.includes('blood group') || t.includes('abo') || t.includes('rh') || t === 'bg') matched.add('HAEM_COAG');
    else if (t.includes('esr')) matched.add('ESR');
    else if (t.includes('pt/inr') || t.includes('pt inr') || t.includes('aptt') || t.includes('bt/ct') || t.includes('coag')) matched.add('COAGULATION');
    else if (t.includes('sputum') || t.includes('afb') || t.includes('pus')) matched.add('SPUTUM_CULTURE');
    else if (t.includes('psa') || t.includes('cea') || t.includes('ca-125') || t.includes('afp') || t.includes('tumor')) matched.add('TUMOR_MARKERS');
  });

  const validIds = new Set(allPanels.map(p => p.id));
  return Array.from(matched).filter(id => validIds.has(id));
}

function richnessScore(entry) {
  let s = 0;
  if (entry.patientCode) s += 3;
  if (entry.age) s += 2;
  if (entry.referredBy) s += 2;
  if (entry.phone) s += 2;
  if (entry.testNames?.length) s += 3;
  if (entry.totalAmount > 0) s += 1;
  if (entry.receivedOn) s += 1;
  return s;
}

function canonicalDedupeKey(entry) {
  const normCode = (entry.patientCode || '').trim().toLowerCase();
  if (normCode) return `code:${normCode}`;
  const normName = (entry.patientName || '').trim().toLowerCase().replace(/\s+/g, ' ');
  return `sig:${normName}|${entry.phone || ''}|${entry.age || ''}|${entry.receivedOn || ''}`;
}

function dedupeNormalized(entries) {
  const byKey = new Map();
  const byId = new Map();
  entries.forEach(norm => {
    if (!norm) return;
    const key = canonicalDedupeKey(norm);
    const existing = byKey.get(key) || byId.get(norm.id);
    if (!existing) {
      byKey.set(key, norm);
      byId.set(norm.id, norm);
    } else if (richnessScore(norm) > richnessScore(existing)) {
      byKey.set(key, {
        ...norm,
        completedInLab: Boolean(existing.completedInLab || norm.completedInLab)
      });
      byId.set(norm.id, byKey.get(key));
    }
  });
  return Array.from(new Set(byKey.values()));
}

export function normalizeLabTrackPatient(raw, profile = null) {
  if (!raw || typeof raw !== 'object') return null;
  const rawName = String(pick(raw, NAME_KEYS)).trim();
  if (rawName.length < 2) return null;
  const patientName = rawName.slice(0, 80);

  const { age, sex } = parseAgeAndSex(
    pick(raw, ['age', 'patientAge', 'patient_age', 'pAge', 'ageSex', 'age_sex']),
    pick(raw, ['sex', 'gender', 'patientSex', 'patient_sex', 'pSex'])
  );

  const referredBy = String(pick(raw, [
    'referredBy', 'referred_by', 'refBy', 'ref_by', 'doctor', 'doctorName',
    'doctor_name', 'refDoctor', 'ref_doctor', 'drName', 'consultant'
  ])).trim().slice(0, 80);

  const patientCode = String(pick(raw, PATIENT_CODE_KEYS)).trim().slice(0, 40);

  const rawPhone = String(pick(raw, [
    'phone', 'mobile', 'mobileNo', 'mobile_no', 'phoneNumber', 'phone_number',
    'whatsapp', 'contact', 'contactNo', 'contact_no'
  ])).replace(/\D/g, '');
  const phone = rawPhone.length === 12 && rawPhone.startsWith('91') ? rawPhone.slice(-10) : rawPhone.slice(0, 15);

  const receivedOn = normalizeDisplayDate(pick(raw, [
    'receivedOn', 'received_on', 'collectionDate', 'collection_date', 'sampleDate', 'sample_date',
    'date', 'visitDate', 'visit_date', 'entryDate', 'entry_date', 'regDate', 'reg_date',
    'createdAt', 'created_at', 'timestamp'
  ]));
  const reportedOn = normalizeDisplayDate(pick(raw, ['reportedOn', 'reported_on', 'reportDate', 'report_date'])) || receivedOn;

  const testNames = extractTestNames(raw);
  const matchedPanels = mapTestNamesToPanels(testNames, profile);

  const totalAmount = pickInt(raw, [
    'totalAmount', 'total_amount', 'total', 'amount', 'billAmount', 'bill_amount',
    'grossTotal', 'gross_total', 'fees', 'fee', 'charges', 'price', 'netAmount', 'net_amount'
  ]);
  const discount = Math.min(pickInt(raw, ['discount', 'discountAmount', 'discount_amount', 'disc']), totalAmount);
  const paidRaw = pickInt(raw, [
    'paidAmount', 'paid_amount', 'paid', 'advance', 'receivedAmount',
    'received_amount', 'deposit', 'collected'
  ]);
  const statusStr = String(pick(raw, ['paymentStatus', 'payment_status', 'payStatus', 'status'])).toLowerCase();
  const net = Math.max(0, totalAmount - discount);
  const paidAmount = paidRaw > 0 ? paidRaw : (statusStr.includes('paid') && !statusStr.includes('unpaid') ? net : 0);

  const paymentMode = normalizePaymentMode(pick(raw, ['paymentMode', 'payment_mode', 'payMode', 'pay_mode', 'mode']));
  const remarks = String(pick(raw, ['remarks', 'remark', 'notes', 'note', 'comment', 'clinicalNote'])).trim().slice(0, 240);

  const deliveredInLabTrack = isDeliveredInLabTrack(raw);

  const rawId = String(pick(raw, ['id', '_id', 'uid', 'entryId', 'recordId'])).trim().slice(0, 48);
  const id = (patientCode ? `smp:${patientCode.toLowerCase()}` : '') || rawId || [
    patientName.toLowerCase().replace(/\s+/g, ' '),
    phone,
    age,
    receivedOn
  ].join('|');

  return {
    id,
    patientName,
    age,
    sex,
    referredBy,
    patientCode,
    phone,
    receivedOn,
    reportedOn,
    testNames,
    matchedPanels,
    totalAmount,
    discount,
    paidAmount,
    paymentMode,
    remarks,
    deliveredInLabTrack,
    capturedAtMs: Date.now(),
    completedInLab: deliveredInLabTrack
  };
}

function collectFromValue(val, out, depth = 0) {
  if (!val || depth > 4 || out.length >= 60) return;
  if (Array.isArray(val)) {
    for (let i = val.length - 1; i >= 0 && out.length < 60; i--) {
      collectFromValue(val[i], out, depth + 1);
    }
    return;
  }
  if (typeof val === 'object') {
    if (looksLikePatient(val)) {
      out.push(val);
      return;
    }

    // If this object explicitly exposes sample/patient collections (e.g. LabTrack Pro root state
    // { samples: [...], doctors: [...], tests: [...], labs: [...] }), read ONLY those collections
    // and never descend into sibling master arrays.
    const matchedCollectionKeys = PRIORITY_COLLECTION_KEYS.filter(k => Array.isArray(val[k]));
    if (matchedCollectionKeys.length > 0) {
      for (const ck of matchedCollectionKeys) {
        if (out.length >= 60) break;
        collectFromValue(val[ck], out, depth + 1);
      }
      return;
    }

    for (const key of Object.keys(val)) {
      if (out.length >= 60) break;
      if (SKIP_CONTAINER_KEYS.test(key)) continue;
      const child = val[key];
      if (child && typeof child === 'object') collectFromValue(child, out, depth + 1);
    }
  }
}

export function extractPatientsFromPayload(payload, profile = null) {
  const rawList = [];
  if (typeof payload === 'string') {
    const trimmed = payload.trim();
    if (!trimmed || trimmed.length > 150000) return [];
    try {
      const parsed = JSON.parse(trimmed);
      collectFromValue(parsed, rawList, 0);
    } catch {
      const quick = parseQuickTextPatient(trimmed);
      if (quick) rawList.push(quick);
    }
  } else if (payload && typeof payload === 'object') {
    collectFromValue(payload, rawList, 0);
  }
  const normalized = rawList.map(item => normalizeLabTrackPatient(item, profile)).filter(Boolean);
  return dedupeNormalized(normalized);
}

function parseQuickTextPatient(text) {
  const lines = String(text || '').split(/\r?\n/).map(l => l.trim()).filter(Boolean);
  if (lines.length === 0) return null;
  const out = {};
  lines.forEach(line => {
    const m = line.match(/^([^:=-]{2,30})\s*[:=-]\s*(.+)$/);
    if (!m) return;
    const k = m[1].trim().toLowerCase();
    const v = m[2].trim();
    if (!out.patientName && /(patient|name)/.test(k) && !/(doctor|dr|ref)/.test(k)) out.patientName = v;
    else if (!out.age && /age/.test(k)) out.age = v;
    else if (!out.sex && /(sex|gender)/.test(k)) out.sex = v;
    else if (!out.phone && /(phone|mobile|whatsapp|contact)/.test(k)) out.phone = v;
    else if (!out.referredBy && /(doctor|ref|dr)/.test(k)) out.referredBy = v;
    else if (!out.patientCode && /(code|lab|reg|id|receipt|sample)/.test(k)) out.patientCode = v;
    else if (!out.tests && /(test|panel|investigation)/.test(k)) out.tests = v;
    else if (!out.totalAmount && /(total|amount|bill|fee)/.test(k)) out.totalAmount = v;
    else if (!out.paidAmount && /(paid|advance)/.test(k)) out.paidAmount = v;
    else if (!out.date && /date/.test(k)) out.date = v;
  });
  return out.patientName ? out : null;
}

function labelForInput(doc, el) {
  const parts = [el.name || '', el.id || '', el.placeholder || '', el.getAttribute('aria-label') || ''];
  if (el.id && doc.querySelector) {
    try {
      const lbl = doc.querySelector(`label[for="${CSS.escape(el.id)}"]`);
      if (lbl?.textContent) parts.push(lbl.textContent);
    } catch (_) {}
  }
  const parentLabel = el.closest?.('label');
  if (parentLabel?.textContent) parts.push(parentLabel.textContent);
  const prev = el.previousElementSibling;
  if (prev?.textContent && prev.textContent.length < 40) parts.push(prev.textContent);
  return parts.join(' ').toLowerCase();
}

function captureFormFieldsFromDoc(doc, root = null) {
  if (!doc) return null;
  const scope = root || doc;
  const inputs = scope.querySelectorAll('input, select, textarea');
  const p = {};
  const checkedTests = [];
  inputs.forEach(el => {
    if (el.disabled) return;
    const type = (el.type || '').toLowerCase();
    if (type === 'hidden' || type === 'password' || type === 'file' || type === 'submit' || type === 'button') return;
    const meta = labelForInput(doc, el);
    if (type === 'checkbox') {
      if (el.checked) {
        const tLbl = (el.closest?.('label')?.textContent || el.value || '').trim();
        if (tLbl && tLbl.length < 60) checkedTests.push(tLbl);
      }
      return;
    }
    if (type === 'radio' && !el.checked) return;
    const val = String(el.value || '').trim();
    if (!val) return;
    if (!p.patientName && /(patient.*name|^name\b|full.?name|pt.?name)/i.test(meta) && !/(doctor|dr|ref|lab|test|father)/i.test(meta)) p.patientName = val;
    else if (!p.age && /\bage\b/i.test(meta)) p.age = val;
    else if (!p.sex && /(sex|gender)/i.test(meta)) p.sex = val;
    else if (!p.phone && /(phone|mobile|whatsapp|contact|tel)/i.test(meta)) p.phone = val;
    else if (!p.referredBy && /(doctor|refer|ref.?by|dr\.?\s|consultant)/i.test(meta)) p.referredBy = val;
    else if (!p.patientCode && /(code|lab.?no|reg.?no|sample.?id|sample.?code|uhid|case.?id|receipt)/i.test(meta)) p.patientCode = val;
    else if (!p.date && /(date|received|visit)/i.test(meta)) p.date = val;
    else if (!p.totalAmount && /(total|amount|bill|fee|charge|price)/i.test(meta) && !/(paid|discount|due|balance)/i.test(meta)) p.totalAmount = val;
    else if (!p.discount && /(discount|disc)/i.test(meta)) p.discount = val;
    else if (!p.paidAmount && /(paid|advance|deposit|received.?amt)/i.test(meta)) p.paidAmount = val;
    else if (!p.paymentMode && /(mode|method|upi|cash)/i.test(meta)) p.paymentMode = val;
    else if (!p.tests && /(test|panel|investigation|profile)/i.test(meta)) p.tests = val;
    else if (!p.remarks && /(remark|note|comment)/i.test(meta)) p.remarks = val;
  });
  if (checkedTests.length > 0 && !p.tests) p.tests = checkedTests;
  return looksLikePatient(p) ? p : null;
}

export function isSameOriginLabTrackWindow(win) {
  try {
    return Boolean(win && win.location && win.location.origin === window.location.origin);
  } catch {
    return false;
  }
}

export async function scanLabTrackOriginData(targetWin, profile = null) {
  const priorityItems = [];
  const fallbackItems = [];
  const win = targetWin || window;

  try {
    const ls = win.localStorage;
    for (let i = 0; i < ls.length; i++) {
      const k = ls.key(i);
      if (isIgnoredLabTrackStorageKey(k)) continue;
      const raw = ls.getItem(k);
      if (!raw || (raw[0] !== '[' && raw[0] !== '{')) continue;
      try {
        const parsed = JSON.parse(raw);
        const bucket = PRIORITY_STORAGE_KEY.test(k) ? priorityItems : fallbackItems;
        collectFromValue(parsed, bucket, 0);
      } catch (_) {}
    }
  } catch (_) {}

  try {
    if (win.indexedDB && typeof win.indexedDB.databases === 'function') {
      const dbs = await win.indexedDB.databases();
      const targets = (dbs || [])
        .filter(d => d?.name && !/firebase|workbox|analytics|medirx|medi_rx|cbc_/i.test(d.name))
        .slice(0, 4);
      for (const dbInfo of targets) {
        const isPriorityDb = PRIORITY_STORAGE_KEY.test(dbInfo.name);
        await new Promise(resolve => {
          try {
            const req = win.indexedDB.open(dbInfo.name);
            req.onerror = () => resolve();
            req.onsuccess = () => {
              const db = req.result;
              const stores = Array.from(db.objectStoreNames || [])
                .filter(sn => !SKIP_CONTAINER_KEYS.test(sn))
                .slice(0, 6);
              if (stores.length === 0) { db.close(); resolve(); return; }
              let left = stores.length;
              stores.forEach(sn => {
                try {
                  const tx = db.transaction(sn, 'readonly');
                  const getAll = tx.objectStore(sn).getAll();
                  getAll.onsuccess = () => {
                    const bucket = (isPriorityDb || PRIORITY_STORAGE_KEY.test(sn)) ? priorityItems : fallbackItems;
                    collectFromValue(getAll.result || [], bucket, 0);
                    left--;
                    if (left <= 0) { db.close(); resolve(); }
                  };
                  getAll.onerror = () => { left--; if (left <= 0) { db.close(); resolve(); } };
                } catch (_) {
                  left--;
                  if (left <= 0) { db.close(); resolve(); }
                }
              });
            };
          } catch (_) {
            resolve();
          }
        });
      }
    }
  } catch (_) {}

  // Prefer explicit LabTrack / Samples storage keys over generic same-origin keys (isolates from MediRx etc.)
  const chosenRaw = priorityItems.length > 0 ? priorityItems : fallbackItems;

  // Only inspect DOM form fields if targetWin is actually the LabTrack Pro iframe document (not parent CBC Lab PDF!)
  try {
    if (win !== window && win.document) {
      const formEntry = captureFormFieldsFromDoc(win.document);
      if (formEntry) chosenRaw.unshift(formEntry);
    }
  } catch (_) {}

  const normalized = chosenRaw.map(item => normalizeLabTrackPatient(item, profile)).filter(Boolean);
  return dedupeNormalized(normalized);
}

export function attachSameOriginIframeHooks(iframe, onPatientsDetected, getProfile) {
  if (!iframe) return false;
  let win;
  let doc;
  try {
    win = iframe.contentWindow;
    if (!isSameOriginLabTrackWindow(win)) return false;
    doc = win.document;
    if (!doc) return false;
  } catch {
    return false;
  }

  if (win.__cbcParentLabTrackHooked) return true;
  win.__cbcParentLabTrackHooked = true;

  try {
    const origSetItem = win.Storage.prototype.setItem;
    win.Storage.prototype.setItem = function (key, value) {
      origSetItem.apply(this, arguments);
      if (this === win.localStorage && !isIgnoredLabTrackStorageKey(key) && typeof value === 'string' && (value[0] === '[' || value[0] === '{')) {
        const items = extractPatientsFromPayload(value, getProfile());
        if (items.length > 0) onPatientsDetected(items, true);
      }
    };
  } catch (_) {}

  try {
    doc.addEventListener('submit', ev => {
      const captured = captureFormFieldsFromDoc(doc, ev.target) || captureFormFieldsFromDoc(doc);
      if (captured) {
        const norm = normalizeLabTrackPatient(captured, getProfile());
        if (norm) onPatientsDetected([norm], true);
      }
      setTimeout(() => {
        scanLabTrackOriginData(win, getProfile()).then(list => {
          onPatientsDetected(list, false, true);
        });
      }, 450);
    }, true);

    doc.addEventListener('click', ev => {
      const btn = ev.target?.closest?.('button, [role="button"], input[type="submit"]');
      if (!btn) return;
      const txt = (btn.textContent || btn.value || '').trim().toLowerCase();
      if (/(save|add|submit|register|create|entry|book|confirm|done|deliver)/i.test(txt)) {
        const captured = captureFormFieldsFromDoc(doc, btn.closest('form') || doc);
        if (captured) {
          const norm = normalizeLabTrackPatient(captured, getProfile());
          if (norm) onPatientsDetected([norm], true);
        }
        setTimeout(() => {
          scanLabTrackOriginData(win, getProfile()).then(list => {
            onPatientsDetected(list, false, true);
          });
        }, 500);
      }
    }, true);
  } catch (_) {}

  return true;
}

export function loadSavedLabTrackQueue() {
  try {
    // Automatically clear legacy v1 queue that may contain polluted same-origin items
    if (localStorage.getItem(LEGACY_QUEUE_STORAGE_KEY)) {
      localStorage.removeItem(LEGACY_QUEUE_STORAGE_KEY);
    }
    const parsed = JSON.parse(localStorage.getItem(LABTRACK_QUEUE_STORAGE_KEY) || '[]');
    return Array.isArray(parsed) ? dedupeNormalized(parsed).slice(0, 50) : [];
  } catch {
    return [];
  }
}

export function saveLabTrackQueue(list) {
  try {
    localStorage.setItem(LABTRACK_QUEUE_STORAGE_KEY, JSON.stringify((list || []).slice(0, 50)));
  } catch (_) {}
}
