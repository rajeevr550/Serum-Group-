// Bridge & smart patient extractor for https://rajeevr550.github.io/Labtrack-Pro/
// Supports same-origin live localStorage/IndexedDB/form sync (e.g. GitHub Pages on rajeevr550.github.io),
// strict-origin postMessage sync, and fallback JSON/text quick import.

import { getAllPanels } from './catalog.js?v=20261215c';

export const LABTRACK_URL = 'https://rajeevr550.github.io/Labtrack-Pro/';
export const LABTRACK_ALLOWED_ORIGIN = 'https://rajeevr550.github.io';
export const LABTRACK_QUEUE_STORAGE_KEY = 'cbc_labtrack_queue_v1';

const NAME_KEYS = ['patientName', 'patient_name', 'name', 'fullName', 'full_name', 'pName', 'patient'];
const EXTRA_KEYS = [
  'age', 'patientAge', 'sex', 'gender', 'phone', 'mobile', 'mobileNo',
  'doctor', 'referredBy', 'refBy', 'refDoctor', 'doctorName',
  'tests', 'selectedTests', 'testNames', 'panels', 'investigations',
  'total', 'totalAmount', 'amount', 'paid', 'paidAmount', 'fees',
  'patientCode', 'labNo', 'sampleId', 'regNo', 'date', 'visitDate', 'receivedOn', 'createdAt'
];
const SKIP_STORAGE_KEYS = /^(cbc_|firebase:|loglevel|theme|darkMode|__)/i;

function pick(obj, keys) {
  if (!obj || typeof obj !== 'object') return '';
  for (const k of keys) {
    const v = obj[k];
    if (v !== undefined && v !== null && String(v).trim() !== '') return v;
  }
  return '';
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

function looksLikePatient(obj) {
  if (!obj || typeof obj !== 'object' || Array.isArray(obj)) return false;
  const n = String(pick(obj, NAME_KEYS)).trim();
  if (n.length < 2 || n.length > 90 || /^\d+$/.test(n)) return false;
  let hits = 0;
  for (const k of EXTRA_KEYS) {
    if (obj[k] !== undefined && obj[k] !== null && String(obj[k]).trim() !== '') hits++;
  }
  return hits >= 1;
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

    // First try direct match against custom/renamed panel titles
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

  const patientCode = String(pick(raw, [
    'patientCode', 'patient_code', 'labNo', 'lab_no', 'sampleId', 'sample_id',
    'regNo', 'reg_no', 'receiptNo', 'receipt_no', 'uhid', 'code', 'caseId', 'case_id'
  ])).trim().slice(0, 40);

  const rawPhone = String(pick(raw, [
    'phone', 'mobile', 'mobileNo', 'mobile_no', 'phoneNumber', 'phone_number',
    'whatsapp', 'contact', 'contactNo', 'contact_no'
  ])).replace(/\D/g, '');
  const phone = rawPhone.length === 12 && rawPhone.startsWith('91') ? rawPhone.slice(-10) : rawPhone.slice(0, 15);

  const receivedOn = normalizeDisplayDate(pick(raw, [
    'receivedOn', 'received_on', 'date', 'visitDate', 'visit_date',
    'entryDate', 'entry_date', 'regDate', 'reg_date', 'createdAt', 'created_at', 'timestamp'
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

  const rawId = String(pick(raw, ['id', '_id', 'uid', 'entryId', 'recordId'])).trim().slice(0, 48);
  const id = rawId || [
    patientName.toLowerCase().replace(/\s+/g, ' '),
    patientCode.toLowerCase(),
    phone,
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
    capturedAtMs: Date.now(),
    completedInLab: false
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
    for (const key of Object.keys(val)) {
      if (out.length >= 60) break;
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
  const byId = new Map();
  rawList.forEach(item => {
    const norm = normalizeLabTrackPatient(item, profile);
    if (norm && !byId.has(norm.id)) byId.set(norm.id, norm);
  });
  return Array.from(byId.values());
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
    else if (!out.patientCode && /(code|lab|reg|id|receipt)/.test(k)) out.patientCode = v;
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
    else if (!p.patientCode && /(code|lab.?no|reg.?no|sample.?id|uhid|case.?id|receipt)/i.test(meta)) p.patientCode = val;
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
  const rawItems = [];
  const win = targetWin || window;
  try {
    const ls = win.localStorage;
    for (let i = 0; i < ls.length; i++) {
      const k = ls.key(i);
      if (!k || SKIP_STORAGE_KEYS.test(k)) continue;
      const raw = ls.getItem(k);
      if (!raw || (raw[0] !== '[' && raw[0] !== '{')) continue;
      try {
        collectFromValue(JSON.parse(raw), rawItems, 0);
      } catch (_) {}
    }
  } catch (_) {}

  try {
    if (win.document) {
      const formEntry = captureFormFieldsFromDoc(win.document);
      if (formEntry) rawItems.unshift(formEntry);
    }
  } catch (_) {}

  try {
    if (win.indexedDB && typeof win.indexedDB.databases === 'function') {
      const dbs = await win.indexedDB.databases();
      const targets = (dbs || []).filter(d => d?.name && !/firebase|workbox|analytics/i.test(d.name)).slice(0, 4);
      for (const dbInfo of targets) {
        await new Promise(resolve => {
          try {
            const req = win.indexedDB.open(dbInfo.name);
            req.onerror = () => resolve();
            req.onsuccess = () => {
              const db = req.result;
              const stores = Array.from(db.objectStoreNames || []).slice(0, 6);
              if (stores.length === 0) { db.close(); resolve(); return; }
              let left = stores.length;
              stores.forEach(sn => {
                try {
                  const tx = db.transaction(sn, 'readonly');
                  const getAll = tx.objectStore(sn).getAll();
                  getAll.onsuccess = () => {
                    collectFromValue(getAll.result || [], rawItems, 0);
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

  const byId = new Map();
  rawItems.forEach(item => {
    const norm = normalizeLabTrackPatient(item, profile);
    if (norm && !byId.has(norm.id)) byId.set(norm.id, norm);
  });
  return Array.from(byId.values());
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
      if (this === win.localStorage && key && !SKIP_STORAGE_KEYS.test(key) && typeof value === 'string' && (value[0] === '[' || value[0] === '{')) {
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
          if (list.length > 0) onPatientsDetected(list, true);
        });
      }, 450);
    }, true);

    doc.addEventListener('click', ev => {
      const btn = ev.target?.closest?.('button, [role="button"], input[type="submit"]');
      if (!btn) return;
      const txt = (btn.textContent || btn.value || '').trim().toLowerCase();
      if (/(save|add|submit|register|create|entry|book|confirm|done)/i.test(txt)) {
        const captured = captureFormFieldsFromDoc(doc, btn.closest('form') || doc);
        if (captured) {
          const norm = normalizeLabTrackPatient(captured, getProfile());
          if (norm) onPatientsDetected([norm], true);
        }
        setTimeout(() => {
          scanLabTrackOriginData(win, getProfile()).then(list => {
            if (list.length > 0) onPatientsDetected(list, true);
          });
        }, 500);
      }
    }, true);
  } catch (_) {}

  return true;
}

export function loadSavedLabTrackQueue() {
  try {
    const parsed = JSON.parse(localStorage.getItem(LABTRACK_QUEUE_STORAGE_KEY) || '[]');
    return Array.isArray(parsed) ? parsed.slice(0, 50) : [];
  } catch {
    return [];
  }
}

export function saveLabTrackQueue(list) {
  try {
    localStorage.setItem(LABTRACK_QUEUE_STORAGE_KEY, JSON.stringify((list || []).slice(0, 50)));
  } catch (_) {}
}
