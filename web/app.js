import {
  ALL_TESTS,
  DEFAULT_LAB_PROFILE,
  DEFAULT_PANEL_RATES,
  MAX_CUSTOM_TESTS,
  WIDAL_ANTIGENS,
  WIDAL_DILUTIONS,
  activePanelsFor,
  addCustomTest,
  addCustomPackage,
  updatePackage,
  deletePackage,
  getAllLabPackages,
  getAllPanels,
  getAllTests,
  findPanelById,
  addCustomPanel,
  updatePanel,
  deletePanel,
  restoreDefaultPanels,
  applyAutoCalculations,
  buildAutoBillLineItems,
  buildBillLineItems,
  calculateSuggestedTotal,
  clampHeaderOffsetMm,
  compareWithPreviousReport,
  countAbnormalFlags,
  countEnteredTests,
  countFilledInPanel,
  ddMMyyyyToIso,
  defaultMuPatientCode,
  displayDoctorName,
  evaluateTest,
  extractMuNumber,
  findMatchingPatientHistory,
  findPackageById,
  getBillItems,
  getBillMeta,
  getBillingInfo,
  getCustomTests,
  getPackageId,
  getPatientPhone,
  getRemarks,
  getReportStatus,
  nextMuPatientCode,
  nextReportStatus,
  normalizeDoctorName,
  normalizeWhatsAppPhone,
  patientCategoryLabel,
  removeCustomTest,
  reportStatusLabel,
  resolvePanelRates,
  resolveTestDefinition,
  sampleForPanel,
  todayDDMMYYYY,
  todayIso,
  toggleWidalCell,
  widalCellsFor,
  widalOverallResult,
  withBillItems,
  withBillMeta,
  withBillingInfo,
  withPackageId,
  withPatientPhone,
  withRemarks,
  withReportStatus
} from './catalog.js?v=20261216d';
import {
  CS_COLONY,
  CS_INCUBATION,
  CS_INTERPRETATION,
  CS_METHOD,
  CS_ORGANISM,
  CS_RESULT,
  CS_SPECIMEN,
  CULTURE_ALL_KEYS,
  CULTURE_ANTIBIOTICS,
  CULTURE_COLONIES,
  CULTURE_INCUBATIONS,
  CULTURE_ORGANISMS,
  CULTURE_PRESETS,
  CULTURE_RESULTS,
  CULTURE_SPECIMENS,
  HISTO_ADVICE,
  HISTO_ALL_KEYS,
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
  WIDAL_METHOD,
  isCultureGrowth,
  selectedAntibiotics,
  suggestedWidalImpression
} from './clinical-templates.js?v=20261216d';
import {
  checkRedirectSignInError,
  deleteSyncedReport,
  ensureWorkspaceReady,
  joinLabByCode,
  sanitizeLabCode,
  saveSyncedReport,
  signInWithGoogle,
  signOutAccount,
  subscribeAuth,
  subscribeLabReports,
  subscribeUserLabs,
  subscribeUserWorkspace,
  switchActiveLab
} from './firebase-sync.js?v=20261216d';
import {
  buildBillReceiptA4Sheet,
  buildMonthlyDoctorReferralA4Sheet,
  buildPatientA4Sheet,
  buildRegisterA4Sheet
} from './render-a4.js?v=20261216d';
import { buildWhatsAppSummaryText } from './hindi-report.js?v=20261216d';
import {
  LABTRACK_ALLOWED_ORIGIN,
  LABTRACK_QUEUE_STORAGE_KEY,
  LABTRACK_URL,
  attachSameOriginIframeHooks,
  extractPatientsFromPayload,
  isIgnoredLabTrackStorageKey,
  isSameOriginLabTrackWindow,
  loadSavedLabTrackQueue,
  mapTestNamesToPanels,
  saveLabTrackQueue,
  scanLabTrackOriginData
} from './labtrack-bridge.js?v=20261216d';

const MEDIRX_URL = 'https://rajeevr550.github.io/MediRx-/';

const PROFILE_KEY = 'cbc_lab_web_profile_v1';
const PENDING_LAB_CODE_KEY = 'cbc_pending_lab_join_code_v1';
const OFFLINE_QUEUE_KEY = 'cbc_offline_sync_queue_v1';
const OFFLINE_CACHE_KEY = 'cbc_offline_reports_cache_v1';

const state = {
  user: null,
  offlineMode: false,
  isOnline: typeof navigator !== 'undefined' ? navigator.onLine !== false : true,
  isFlushingQueue: false,
  activeTab: 'entry',
  selectedPanel: 'CBC',
  autoCalc: true,
  editingReportId: null,
  activeLab: null,
  activeLabIdPref: null,
  userLabs: [],
  allReports: [],
  cachedCloudReports: loadCachedCloudReports(),
  offlineQueue: loadOfflineQueue(),
  labTrackPatients: loadSavedLabTrackQueue(),
  labTrackAutoFill: true,
  activeLabTrackPatientId: null,
  activeLabTrackPanels: [],
  activeLabTrackTestNames: [],
  reportsMode: 'DATE_WISE',
  datePreset: 'ALL',
  statusFilter: '',
  startDateIso: '',
  endDateIso: '',
  searchQuery: '',
  selectedDoctorKey: null,
  selectedDoctorName: null,
  profile: loadProfile(),
  input: freshInput(defaultMuPatientCode()),
  lastAutoCode: defaultMuPatientCode(),
  localMuHighWaterByIso: {},
  testSearchQuery: '',
  historyExpanded: false,
  previewNodeBuilder: null,
  previewReportInput: null,
  previewSavedReportId: null,
  previewIsBill: false,
  editableReportMode: false,
  billEditorCtx: null,
  unsubs: []
};

function freshInput(patientCode = defaultMuPatientCode()) {
  const today = todayDDMMYYYY();
  return { patientName: '', age: '', sex: 'Male', referredBy: '', patientCode, receivedOn: today, reportedOn: today, values: {} };
}

function activeDateDisplay() {
  return (state.input.receivedOn || state.input.reportedOn || todayDDMMYYYY()).trim();
}

function computeNextCode(targetDate = activeDateDisplay()) {
  const iso = ddMMyyyyToIso(targetDate);
  const localHigh = state.localMuHighWaterByIso[iso] || 0;
  return nextMuPatientCode(getActiveLabReports(), localHigh, targetDate);
}

function refreshAutoPatientCodeIfUntouched(targetDate = activeDateDisplay()) {
  if (!state.editingReportId && (!state.input.patientCode || state.input.patientCode === state.lastAutoCode)) {
    const nextAuto = computeNextCode(targetDate);
    state.input.patientCode = nextAuto;
    state.lastAutoCode = nextAuto;
    syncPatientInputsToDom();
    renderEntrySummaryAndLiveA4();
  }
}

function loadProfile() {
  try {
    const saved = JSON.parse(localStorage.getItem(PROFILE_KEY) || 'null');
    return saved ? { ...DEFAULT_LAB_PROFILE, ...saved } : { ...DEFAULT_LAB_PROFILE };
  } catch {
    return { ...DEFAULT_LAB_PROFILE };
  }
}

function persistProfile() {
  localStorage.setItem(PROFILE_KEY, JSON.stringify(state.profile));
}

function loadOfflineQueue() {
  try {
    const raw = JSON.parse(localStorage.getItem(OFFLINE_QUEUE_KEY) || '[]');
    return Array.isArray(raw) ? raw : [];
  } catch {
    return [];
  }
}

function persistOfflineQueue() {
  try {
    localStorage.setItem(OFFLINE_QUEUE_KEY, JSON.stringify(state.offlineQueue));
  } catch (_) {}
}

function loadCachedCloudReports() {
  try {
    const raw = JSON.parse(localStorage.getItem(OFFLINE_CACHE_KEY) || '[]');
    return Array.isArray(raw) ? raw : [];
  } catch {
    return [];
  }
}

function persistCachedCloudReports(reports) {
  try {
    const plain = (reports || []).slice(0, 350).map(r => ({
      id: r.id,
      labId: r.labId || '',
      patientName: r.patientName || '',
      patientNameLower: r.patientNameLower || '',
      age: r.age || '',
      sex: r.sex || 'Male',
      referredBy: r.referredBy || '',
      referredByNormalized: r.referredByNormalized || '',
      patientCode: r.patientCode || '',
      receivedOn: r.receivedOn || '',
      reportedOn: r.reportedOn || '',
      reportDateIso: r.reportDateIso || '',
      panels: Array.isArray(r.panels) ? r.panels : [],
      values: r.values || {},
      abnormalCount: r.abnormalCount || 0,
      createdAtMs: r.createdAt?.toMillis ? r.createdAt.toMillis() : (r.createdAtMs || Date.now())
    }));
    state.cachedCloudReports = plain;
    localStorage.setItem(OFFLINE_CACHE_KEY, JSON.stringify(plain));
  } catch (_) {}
}

function isLocalTempId(id) {
  return String(id || '').startsWith('LOCAL_');
}

function buildLocalQueuedReportRecord(item) {
  const snap = item.snapshot || {};
  const vals = snap.values || {};
  const dateIso = ddMMyyyyToIso(snap.reportedOn || snap.receivedOn || '');
  return {
    id: item.targetReportId || item.localId,
    labId: item.labId || state.activeLab?.id || 'LOCAL',
    patientName: (snap.patientName || '').trim() || 'Unnamed Patient',
    patientNameLower: ((snap.patientName || '').trim() || 'Unnamed Patient').toLowerCase(),
    age: snap.age || '',
    sex: snap.sex || 'Male',
    referredBy: snap.referredBy || '',
    referredByNormalized: normalizeDoctorName(snap.referredBy),
    patientCode: snap.patientCode || '',
    receivedOn: snap.receivedOn || '',
    reportedOn: snap.reportedOn || '',
    reportDateIso: dateIso,
    panels: activePanelsFor(vals, state.profile),
    values: { ...vals },
    abnormalCount: countAbnormalFlags(vals, snap.sex || 'Male', snap.age || ''),
    createdAtMs: item.updatedAtMs || Date.now(),
    _pendingSync: true
  };
}

function queueReportUpsert(snapshot, targetReportId = null, labId = state.activeLab?.id || 'LOCAL') {
  const safeId = targetReportId || `LOCAL_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`;
  const entry = {
    localId: isLocalTempId(safeId) ? safeId : `QUEUE_${safeId}`,
    targetReportId: safeId,
    labId: labId || 'LOCAL',
    action: 'UPSERT',
    snapshot: {
      patientName: snapshot.patientName || '',
      age: snapshot.age || '',
      sex: snapshot.sex || 'Male',
      referredBy: snapshot.referredBy || '',
      patientCode: snapshot.patientCode || '',
      receivedOn: snapshot.receivedOn || '',
      reportedOn: snapshot.reportedOn || '',
      values: { ...(snapshot.values || {}) }
    },
    updatedAtMs: Date.now()
  };

  const idx = state.offlineQueue.findIndex(
    q => q.action === 'UPSERT' && (q.targetReportId === safeId || q.localId === safeId)
  );
  if (idx >= 0) state.offlineQueue[idx] = entry;
  else state.offlineQueue.unshift(entry);
  persistOfflineQueue();
  refreshAutoPatientCodeIfUntouched();
  renderHeaderAndSettings();
  renderReportsTab();
  return safeId;
}

function queueReportDelete(reportId) {
  // Remove any pending upsert for this local or cloud id first
  state.offlineQueue = state.offlineQueue.filter(
    q => !(q.action === 'UPSERT' && (q.targetReportId === reportId || q.localId === reportId))
  );
  if (!isLocalTempId(reportId)) {
    state.offlineQueue.push({
      localId: `DEL_${reportId}`,
      targetReportId: reportId,
      labId: state.activeLab?.id || 'LOCAL',
      action: 'DELETE',
      updatedAtMs: Date.now()
    });
  }
  state.cachedCloudReports = state.cachedCloudReports.filter(r => r.id !== reportId);
  persistCachedCloudReports(state.cachedCloudReports);
  persistOfflineQueue();
  renderHeaderAndSettings();
  renderReportsTab();
}

async function flushOfflineSyncQueue(showFeedback = false) {
  if (state.isFlushingQueue) return;
  if (!state.isOnline || !state.user || state.offlineQueue.length === 0) return;

  state.isFlushingQueue = true;
  renderHeaderAndSettings();
  let syncedCount = 0;

  try {
    const lab = state.activeLab || await ensureWorkspaceReady(state.user, state.profile.labName);
    state.activeLab = lab;

    while (state.offlineQueue.length > 0 && state.isOnline && state.user) {
      const item = state.offlineQueue[0];
      if (item.action === 'DELETE') {
        if (!isLocalTempId(item.targetReportId)) {
          await deleteSyncedReport(item.targetReportId);
        }
        state.offlineQueue.shift();
        persistOfflineQueue();
        syncedCount++;
      } else {
        const targetLab = state.userLabs.find(l => l.id === item.labId) || lab;
        const existingCloudId = isLocalTempId(item.targetReportId) ? null : item.targetReportId;
        const cloudId = await saveSyncedReport(state.user, targetLab, item.snapshot, existingCloudId);
        if (existingCloudId == null && state.editingReportId === item.targetReportId) {
          state.editingReportId = cloudId;
        }
        // Remap any subsequent queued entries that referenced the temporary local ID
        state.offlineQueue.forEach((other, idx) => {
          if (idx > 0 && other.targetReportId === item.targetReportId) {
            other.targetReportId = cloudId;
          }
        });
        state.offlineQueue.shift();
        persistOfflineQueue();
        syncedCount++;
      }
    }

    if (syncedCount > 0 && showFeedback) {
      showToast(`Auto-synced ${syncedCount} offline report${syncedCount === 1 ? '' : 's'} across devices!`);
    }
  } catch (err) {
    if (showFeedback) {
      showToast(`Sync paused (${state.offlineQueue.length} pending): ${err?.message || 'Check connection'}`);
    }
  } finally {
    state.isFlushingQueue = false;
    renderHeaderAndSettings();
    renderReportsTab();
  }
}

const $ = id => document.getElementById(id);
let toastTimer = null;
function showToast(msg) {
  const t = $('toast');
  t.textContent = msg;
  t.classList.remove('hidden');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.add('hidden'), 3200);
}

function clearSubscriptions() {
  state.unsubs.forEach(fn => { try { fn(); } catch (_) {} });
  state.unsubs = [];
}

function readPendingLabCode() {
  try {
    return sanitizeLabCode(sessionStorage.getItem(PENDING_LAB_CODE_KEY) || '');
  } catch {
    return '';
  }
}

function savePendingLabCode(code) {
  try {
    if (code) sessionStorage.setItem(PENDING_LAB_CODE_KEY, code);
    else sessionStorage.removeItem(PENDING_LAB_CODE_KEY);
  } catch (_) {}
}

function startCloudListeners(user) {
  clearSubscriptions();
  const pendingCode = readPendingLabCode();

  ensureWorkspaceReady(user, state.profile.labName)
    .then(async lab => {
      state.activeLab = lab;
      if (pendingCode) {
        savePendingLabCode('');
        try {
          const joinedCode = await joinLabByCode(user.uid, user.displayName, pendingCode);
          state.activeLabIdPref = joinedCode;
          showToast(`Joined Lab ${joinedCode}! Live reports syncing...`);
        } catch (joinErr) {
          showToast(joinErr.message || `Could not join ${pendingCode}`);
        }
      }
      renderHeaderAndSettings();
      flushOfflineSyncQueue(true);
    })
    .catch(err => showToast(`Sync setup note: ${err.message || 'Check connection'}`));

  state.unsubs.push(
    subscribeUserWorkspace(user.uid, ws => {
      state.activeLabIdPref = ws?.activeLabId || null;
      resolveActiveLab();
    }),
    subscribeUserLabs(user.uid, labs => {
      state.userLabs = labs;
      resolveActiveLab();
    }),
    subscribeLabReports(user.uid, reports => {
      state.allReports = reports;
      persistCachedCloudReports(reports);
      refreshAutoPatientCodeIfUntouched();
      updateDoctorSuggestions();
      renderReturningPatientBanner();
      renderReportsTab();
      renderHeaderAndSettings();
    }, err => showToast(`Reports sync error: ${err.message}`))
  );
}

function resolveActiveLab() {
  if (state.userLabs.length > 0) {
    state.activeLab = state.userLabs.find(l => l.id === state.activeLabIdPref) || state.userLabs[0];
  }
  refreshAutoPatientCodeIfUntouched();
  renderHeaderAndSettings();
  renderReportsTab();
}

function updateDoctorSuggestions() {
  const dl = $('doctor-datalist');
  dl.replaceChildren();
  const seen = new Set();
  state.allReports.forEach(r => {
    const d = (r.referredBy || '').trim();
    if (d && !seen.has(d.toLowerCase())) {
      seen.add(d.toLowerCase());
      const opt = document.createElement('option');
      opt.value = d;
      dl.appendChild(opt);
    }
  });
}

function ensureMediRxLoaded(forceReload = false) {
  const frame = $('medirx-iframe');
  if (!frame) return;
  if (!frame.dataset.loaded || forceReload) {
    frame.dataset.loaded = '1';
    frame.src = forceReload ? `${MEDIRX_URL}?r=${Date.now()}` : MEDIRX_URL;
  }
}

function ensureLabTrackLoaded(forceReload = false) {
  const frame = $('labtrack-iframe');
  if (!frame) return;
  if (!frame.dataset.bridgeListener) {
    frame.dataset.bridgeListener = '1';
    frame.addEventListener('load', () => {
      const hooked = attachSameOriginIframeHooks(
        frame,
        (entries, isLive) => onLabTrackPatientsReceived(entries, isLive, false),
        () => state.profile
      );
      if (hooked) {
        setTimeout(() => {
          scanLabTrackOriginData(frame.contentWindow, state.profile).then(list => {
            if (list.length > 0) onLabTrackPatientsReceived(list, false, false);
          });
        }, 700);
      }
    });
  }
  if (!frame.dataset.loaded || forceReload) {
    frame.dataset.loaded = '1';
    frame.src = forceReload ? `${LABTRACK_URL}?r=${Date.now()}` : LABTRACK_URL;
  }
}

async function scanLabTrackNow(showFeedback = false) {
  const frame = $('labtrack-iframe');
  let targetWin = null;
  try {
    if (frame?.contentWindow && isSameOriginLabTrackWindow(frame.contentWindow)) {
      targetWin = frame.contentWindow;
      attachSameOriginIframeHooks(
        frame,
        (entries, isLive, replaceSynced = false) =>
          onLabTrackPatientsReceived(entries, isLive, false, { replaceSynced }),
        () => state.profile
      );
    } else if (window.location.origin === LABTRACK_ALLOWED_ORIGIN) {
      targetWin = window;
    }
  } catch (_) {}

  if (!targetWin) {
    if (showFeedback) {
      showToast('Cross-origin preview: use Quick Import or open both apps on rajeevr550.github.io for automatic sync');
    }
    return;
  }

  const found = await scanLabTrackOriginData(targetWin, state.profile);
  onLabTrackPatientsReceived(found, false, showFeedback, { replaceSynced: true });
}

function onLabTrackPatientsReceived(entries, isLiveCapture = false, isManualScan = false, options = {}) {
  const { replaceSynced = false, source = 'synced' } = options || {};
  const incoming = Array.isArray(entries) ? entries.filter(e => e && e.patientName) : [];

  if (incoming.length === 0) {
    if (replaceSynced) {
      // Prune stale auto-synced items while preserving any manually quick-imported entries
      state.labTrackPatients = state.labTrackPatients.filter(p => p.source === 'manual');
      saveLabTrackQueue(state.labTrackPatients);
      renderLabTrackBadgeAndBar();
      renderLabTrackEntryCard();
    }
    if (isManualScan) showToast('No patient entries found in LabTrack Pro yet');
    return;
  }

  const existingMap = new Map(state.labTrackPatients.map(p => [p.id, p]));
  let newlyAdded = 0;
  let newlyDeliveredEntry = null;

  const mergedIncoming = incoming.map(item => {
    const prev = existingMap.get(item.id);
    if (!prev) newlyAdded++;
    if (item.deliveredInLabTrack && (!prev || !prev.deliveredInLabTrack)) {
      newlyDeliveredEntry = item;
    }
    return {
      ...item,
      source: prev?.source === 'manual' ? 'manual' : source,
      completedInLab: Boolean((prev && prev.completedInLab) || item.deliveredInLabTrack),
      capturedAtMs: prev ? prev.capturedAtMs : (item.capturedAtMs || Date.now())
    };
  });

  const incomingIds = new Set(mergedIncoming.map(p => p.id));
  const remainingOld = replaceSynced
    ? state.labTrackPatients.filter(p => p.source === 'manual' && !incomingIds.has(p.id))
    : state.labTrackPatients.filter(p => !incomingIds.has(p.id));
  state.labTrackPatients = [...mergedIncoming, ...remainingOld].slice(0, 50);
  saveLabTrackQueue(state.labTrackPatients);

  const newest = mergedIncoming[0];
  const targetAutoFill = newlyDeliveredEntry || mergedIncoming.find(p => p.deliveredInLabTrack && !p.completedInLab) || mergedIncoming.find(p => p.deliveredInLabTrack) || newest;
  const isEntryBlank = !state.input.patientName.trim() && countEnteredTests(state.input.values) === 0;
  if ((isLiveCapture || newlyDeliveredEntry) && targetAutoFill && isEntryBlank) {
    applyLabTrackPatient(targetAutoFill, false);
    showToast(`LabTrack Pro delivered: ${targetAutoFill.patientName} auto-filled with tests!`);
  } else if (isLiveCapture && newest) {
    showToast(`LabTrack Pro: ${newest.patientName} ready in CBC Entry!`);
  } else if (isManualScan) {
    const pendingCount = state.labTrackPatients.filter(p => !p.completedInLab).length;
    showToast(
      newlyAdded > 0
        ? `Synced ${newlyAdded} new patient${newlyAdded === 1 ? '' : 's'} (${pendingCount} pending of ${state.labTrackPatients.length})`
        : `LabTrack Pro synced (${pendingCount} pending of ${state.labTrackPatients.length})`
    );
  }

  renderLabTrackBadgeAndBar();
  renderLabTrackEntryCard();
}

function applyLabTrackPatient(entry, switchToEntry = true) {
  if (!entry) return;
  const today = todayDDMMYYYY();
  const nextCode = entry.patientCode?.trim() || state.input.patientCode || computeNextCode(entry.receivedOn || today);
  const receivedOn = entry.receivedOn?.trim() || today;
  const reportedOn = entry.reportedOn?.trim() || receivedOn;

  let vals = {};
  if (entry.phone) vals = withPatientPhone(vals, entry.phone);
  if (entry.remarks) vals = withRemarks(vals, entry.remarks);
  if ((entry.totalAmount || 0) > 0) {
    vals = withBillingInfo(vals, {
      totalAmount: entry.totalAmount,
      discount: entry.discount || 0,
      paidAmount: entry.paidAmount || 0,
      paymentMode: entry.paymentMode || 'Cash'
    });
  }

  const matchedPanels = (Array.isArray(entry.matchedPanels) && entry.matchedPanels.length > 0)
    ? entry.matchedPanels
    : mapTestNamesToPanels(entry.testNames || [], state.profile);
  const validPanelIds = new Set(getAllPanels(state.profile).map(p => p.id));
  const validMatched = matchedPanels.filter(pid => validPanelIds.has(pid));

  state.editingReportId = null;
  state.activeLabTrackPatientId = entry.id;
  state.activeLabTrackPanels = validMatched;
  state.activeLabTrackTestNames = Array.isArray(entry.testNames) ? entry.testNames : [];
  state.input = {
    patientName: entry.patientName || '',
    age: entry.age || '',
    sex: entry.sex || 'Male',
    referredBy: entry.referredBy || '',
    patientCode: nextCode,
    receivedOn,
    reportedOn,
    values: vals
  };
  if (validMatched.length > 0) {
    state.selectedPanel = validMatched[0];
  }

  renderEntryForm();
  renderLabTrackBadgeAndBar();
  if (switchToEntry) {
    switchTab('entry');
    showToast(`Loaded ${entry.patientName} from LabTrack Pro`);
  }
}

function dismissLabTrackPatient(id) {
  state.labTrackPatients = state.labTrackPatients.filter(p => p.id !== id);
  if (state.activeLabTrackPatientId === id) {
    state.activeLabTrackPatientId = null;
    state.activeLabTrackPanels = [];
    state.activeLabTrackTestNames = [];
  }
  saveLabTrackQueue(state.labTrackPatients);
  renderLabTrackBadgeAndBar();
  renderLabTrackEntryCard();
}

function markActiveLabTrackCompleted() {
  if (!state.activeLabTrackPatientId) return;
  let changed = false;
  state.labTrackPatients = state.labTrackPatients.map(p => {
    if (p.id === state.activeLabTrackPatientId && !p.completedInLab) {
      changed = true;
      return { ...p, completedInLab: true };
    }
    return p;
  });
  if (changed) {
    saveLabTrackQueue(state.labTrackPatients);
    renderLabTrackBadgeAndBar();
    renderLabTrackEntryCard();
  }
}

function renderLabTrackBadgeAndBar() {
  const pendingCount = state.labTrackPatients.filter(p => !p.completedInLab).length;
  const badge = $('nav-labtrack-badge');
  if (badge) {
    badge.textContent = pendingCount > 99 ? '99+' : String(pendingCount);
    badge.classList.toggle('hidden', pendingCount === 0);
  }

  const autoBtn = $('btn-labtrack-autofill');
  if (autoBtn) {
    autoBtn.textContent = state.labTrackAutoFill ? 'Auto-Fill: ON' : 'Auto-Fill: OFF';
    autoBtn.classList.toggle('btn-tonal', state.labTrackAutoFill);
    autoBtn.classList.toggle('btn-outline', !state.labTrackAutoFill);
  }

  const bar = $('labtrack-sync-bar');
  if (!bar) return;
  const latest = state.labTrackPatients.find(p => !p.completedInLab) || state.labTrackPatients[0];
  bar.replaceChildren();
  if (!latest) {
    bar.classList.add('hidden');
    return;
  }
  bar.classList.remove('hidden');

  const info = document.createElement('span');
  const testHint = latest.testNames?.length ? ` (${latest.testNames.slice(0, 3).join(', ')})` : '';
  info.textContent = `✓ Synced: ${latest.patientName.toUpperCase()}${testHint}${pendingCount > 1 ? ` + ${pendingCount - 1} more` : ''}`;

  const openBtn = document.createElement('button');
  openBtn.type = 'button';
  openBtn.className = 'btn btn-primary btn-sm';
  openBtn.textContent = 'Open in CBC Entry →';
  openBtn.onclick = () => applyLabTrackPatient(latest, true);

  bar.appendChild(info);
  bar.appendChild(openBtn);
}

function renderLabTrackEntryCard() {
  const card = $('labtrack-entry-card');
  if (!card) return;
  card.replaceChildren();
  if (state.labTrackPatients.length === 0) {
    card.classList.add('hidden');
    return;
  }
  card.classList.remove('hidden');

  const pendingCount = state.labTrackPatients.filter(p => !p.completedInLab).length;
  const head = document.createElement('div');
  head.className = 'labtrack-card-head';

  const left = document.createElement('div');
  const title = document.createElement('strong');
  title.style.color = 'var(--teal)';
  title.style.fontSize = '12.5px';
  title.textContent = 'LabTrack Pro Synced Patients';
  const sub = document.createElement('div');
  sub.style.fontSize = '11px';
  sub.style.color = 'var(--ink-muted)';
  sub.textContent = pendingCount > 0
    ? `${pendingCount} pending (${state.labTrackPatients.length} total in LabTrack) • Click any patient to auto-fill`
    : `${state.labTrackPatients.length} synced (all done) • Click any patient to reload`;
  left.appendChild(title);
  left.appendChild(sub);

  const right = document.createElement('div');
  right.style.display = 'flex';
  right.style.gap = '6px';
  const openTabBtn = document.createElement('button');
  openTabBtn.type = 'button';
  openTabBtn.className = 'btn btn-outline btn-sm';
  openTabBtn.textContent = 'Open LabTrack';
  openTabBtn.onclick = () => switchTab('labtrack');
  right.appendChild(openTabBtn);

  head.appendChild(left);
  head.appendChild(right);
  card.appendChild(head);

  const strip = document.createElement('div');
  strip.className = 'labtrack-patient-strip';

  state.labTrackPatients.forEach(entry => {
    const isActive = entry.id === state.activeLabTrackPatientId;
    const chip = document.createElement('div');
    chip.className = `labtrack-patient-chip ${isActive ? 'active' : entry.completedInLab ? 'done' : ''}`;
    chip.setAttribute('role', 'button');
    chip.tabIndex = 0;
    chip.onclick = () => applyLabTrackPatient(entry, false);
    chip.onkeydown = e => {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        applyLabTrackPatient(entry, false);
      }
    };

    const top = document.createElement('div');
    top.className = 'labtrack-chip-top';
    const nameEl = document.createElement('span');
    nameEl.className = 'labtrack-chip-name';
    nameEl.textContent = entry.patientName.toUpperCase();

    const dismissBtn = document.createElement('button');
    dismissBtn.type = 'button';
    dismissBtn.className = 'labtrack-chip-dismiss';
    dismissBtn.title = 'Dismiss patient';
    dismissBtn.textContent = '✕';
    dismissBtn.onclick = ev => {
      ev.stopPropagation();
      dismissLabTrackPatient(entry.id);
    };
    top.appendChild(nameEl);
    top.appendChild(dismissBtn);

    const metaParts = [];
    if (entry.age) metaParts.push(`${entry.age}Y`);
    if (entry.sex) metaParts.push(entry.sex.slice(0, 1));
    if (entry.referredBy) metaParts.push(entry.referredBy);
    else if (entry.patientCode) metaParts.push(entry.patientCode);

    const metaEl = document.createElement('div');
    metaEl.className = 'labtrack-chip-meta';
    metaEl.textContent = metaParts.join(' • ') || 'Ready for lab report';

    const foot = document.createElement('div');
    foot.className = 'labtrack-chip-foot';
    const pill = document.createElement('span');
    pill.className = `labtrack-pill ${isActive ? 'loaded' : ''}`;
    pill.textContent = isActive ? 'Loaded' : entry.completedInLab ? '✓ Done' : 'Fill';
    foot.appendChild(pill);

    const summaryParts = [];
    if (entry.matchedPanels?.length) {
      summaryParts.push(entry.matchedPanels.slice(0, 2).map(pid => findPanelById(pid, state.profile)?.shortTitle || pid).join('+'));
    } else if (entry.testNames?.length) {
      summaryParts.push(entry.testNames.slice(0, 2).join(', '));
    }
    if ((entry.totalAmount || 0) > 0) summaryParts.push(`₹${entry.totalAmount}`);
    if (summaryParts.length > 0) {
      const sumSpan = document.createElement('span');
      sumSpan.style.overflow = 'hidden';
      sumSpan.style.textOverflow = 'ellipsis';
      sumSpan.style.whiteSpace = 'nowrap';
      sumSpan.textContent = summaryParts.join(' • ');
      foot.appendChild(sumSpan);
    }

    chip.appendChild(top);
    chip.appendChild(metaEl);
    chip.appendChild(foot);
    strip.appendChild(chip);
  });
  card.appendChild(strip);

  if (state.activeLabTrackPatientId && (state.activeLabTrackPanels.length > 0 || state.activeLabTrackTestNames.length > 0)) {
    const ordered = document.createElement('div');
    ordered.className = 'labtrack-ordered-row';
    const lbl = document.createElement('strong');
    lbl.style.color = 'var(--teal)';
    lbl.textContent = 'Ordered Tests:';
    ordered.appendChild(lbl);

    const allTests = getAllTests(state.profile);
    state.activeLabTrackPanels.forEach(pid => {
      const pMeta = findPanelById(pid, state.profile);
      const count = allTests.filter(t => t.panelId === pid && (state.input.values[t.id] || '').trim()).length;
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `mini-chip ${state.selectedPanel === pid ? 'active' : ''}`;
      btn.textContent = count > 0 ? `✓ ${pMeta?.shortTitle || pid} (${count})` : (pMeta?.shortTitle || pid);
      btn.onclick = () => {
        state.selectedPanel = pid;
        renderEntryForm();
      };
      ordered.appendChild(btn);
    });

    if (state.activeLabTrackTestNames.length > 0) {
      const rawTxt = document.createElement('span');
      rawTxt.style.color = 'var(--ink-muted)';
      rawTxt.textContent = `(${state.activeLabTrackTestNames.join(', ')})`;
      ordered.appendChild(rawTxt);
    }
    card.appendChild(ordered);
  }
}

function syncResponsiveNavLabels() {
  const isMobile = window.innerWidth <= 768;
  document.querySelectorAll('.nav-btn .nav-lbl').forEach(span => {
    if (!span.dataset.full) span.dataset.full = span.textContent || '';
    span.textContent = isMobile && span.dataset.short ? span.dataset.short : span.dataset.full;
  });
}

function fitA4Frame(container) {
  if (!container) return;
  const frames = Array.from(container.querySelectorAll('.a4-scale-frame'));
  if (frames.length === 0) return;

  const isDesktopLive = container.id === 'live-a4-container' && window.innerWidth > 768;
  const cs = window.getComputedStyle(container);
  const padX = (parseFloat(cs.paddingLeft) || 0) + (parseFloat(cs.paddingRight) || 0);
  const availW = container.clientWidth - padX;

  frames.forEach(frame => {
    const sheet = frame.querySelector('.a4-sheet');
    if (!sheet) return;

    // Desktop split-screen live preview stays fluid 100% inside right pane
    if (isDesktopLive) {
      sheet.style.transform = 'none';
      frame.style.width = '100%';
      frame.style.height = 'auto';
      return;
    }

    if (availW <= 0) return;

    // Temporarily reset transform to measure natural 210mm A4 width/height
    sheet.style.transform = 'none';
    frame.style.width = '';
    frame.style.height = '';
    const sheetW = sheet.offsetWidth;
    const sheetH = sheet.offsetHeight;
    if (sheetW <= 0 || sheetH <= 0) return;

    if (availW < sheetW - 2) {
      const scale = Math.max(0.32, Math.min(1, availW / sheetW));
      sheet.style.transform = `scale(${scale})`;
      frame.style.width = `${Math.floor(sheetW * scale)}px`;
      frame.style.height = `${Math.ceil(sheetH * scale)}px`;
    } else {
      sheet.style.transform = 'none';
      frame.style.width = `${sheetW}px`;
      frame.style.height = 'auto';
    }
  });
}

function fitVisibleA4Sheets() {
  requestAnimationFrame(() => {
    fitA4Frame($('live-a4-container'));
    fitA4Frame($('full-a4-container'));
  });
}

function makeCellInlineEditable(td, rowEl) {
  if (!td || td.dataset.editBound === '1') return;
  td.dataset.editBound = '1';
  const text = td.textContent || '';
  const span = document.createElement('span');
  span.className = 'a4-edit-span';
  span.contentEditable = 'true';
  span.spellcheck = false;
  span.textContent = text;
  td.replaceChildren(span);
}

function attachRowEditTools(tr, lastTd, resultTd) {
  if (!lastTd || lastTd.querySelector('.a4-row-tools')) return;
  const tools = document.createElement('span');
  tools.className = 'a4-row-tools no-print';
  tools.contentEditable = 'false';

  if (resultTd) {
    const flagBtn = document.createElement('button');
    flagBtn.type = 'button';
    const isRed = resultTd.classList.contains('a4-val-red');
    flagBtn.className = `a4-row-tool-btn ${isRed ? 'flag-on' : ''}`;
    flagBtn.title = 'Toggle Red Highlight (High/Low Flag)';
    flagBtn.textContent = isRed ? '⚑ Red' : '⚑';
    flagBtn.onclick = ev => {
      ev.stopPropagation();
      const nextRed = !resultTd.classList.contains('a4-val-red');
      resultTd.classList.toggle('a4-val-red', nextRed);
      resultTd.classList.toggle('a4-val-bold', !nextRed);
      flagBtn.classList.toggle('flag-on', nextRed);
      flagBtn.textContent = nextRed ? '⚑ Red' : '⚑';
      const wrap = tr.closest('.a4-canvas-wrap');
      if (wrap) wrap.dataset.hasManualEdits = 'true';
    };
    tools.appendChild(flagBtn);
  }

  const delBtn = document.createElement('button');
  delBtn.type = 'button';
  delBtn.className = 'a4-row-tool-btn del';
  delBtn.title = 'Remove this row from printable report';
  delBtn.textContent = '✕';
  delBtn.onclick = ev => {
    ev.stopPropagation();
    const wrap = tr.closest('.a4-canvas-wrap');
    tr.remove();
    if (wrap) wrap.dataset.hasManualEdits = 'true';
  };
  tools.appendChild(delBtn);
  lastTd.appendChild(tools);
}

function createEditableReportRow(colCount = 4) {
  const tr = document.createElement('tr');
  const defaults = colCount === 3
    ? ['', 'Additional Investigation / Item', '₹ 0']
    : ['New Investigation', '--', '', ''];
  const cells = [];
  for (let i = 0; i < colCount; i++) {
    const td = document.createElement('td');
    if (i === 1 && colCount === 4) td.className = 'a4-val-bold';
    if (colCount === 3 && i === 2) {
      td.className = 'a4-val-bold';
      td.style.textAlign = 'right';
    }
    td.textContent = defaults[i] ?? '';
    tr.appendChild(td);
    cells.push(td);
  }
  cells.forEach(td => makeCellInlineEditable(td, tr));
  attachRowEditTools(tr, cells[cells.length - 1], colCount === 4 ? cells[1] : null);
  return tr;
}

function enableEditableReportDom(container) {
  if (!container) return;
  container.classList.toggle('a4-editable-active', Boolean(state.editableReportMode));
  if (!state.editableReportMode) return;

  const editableSelectors = [
    '.a4-lab-name',
    '.a4-auth-line',
    '.a4-ribbon',
    '.a4-contact > div',
    '.a4-patient-row span',
    '.a4-patient-row strong',
    '.a4-panel-heading',
    '.a4-group-row td',
    '.a4-table th',
    '.a4-impression-box > div',
    '.a4-remarks-box',
    '.a4-end-line',
    '.a4-wish',
    '.a4-sign-row > div > div',
    '.a4-footer-bar > div',
    '.a4-page-meta',
    '.a4-cs-subhead',
    '.a4-cs-kv-key',
    '.a4-cs-kv-val',
    '.a4-cs-remarks > div',
    '.a4-sir-section-title',
    '.a4-sir-grid td',
    '.a4-histo-subhead',
    '.a4-histo-sec-title',
    '.a4-histo-sec-body',
    '.a4-histo-impression-title',
    '.a4-histo-impression-body',
    '.a4-bill-stamp',
    '.a4-bill-total-row span',
    '.a4-bill-total-row strong'
  ];

  container.querySelectorAll(editableSelectors.join(',')).forEach(node => {
    node.contentEditable = 'true';
    node.spellcheck = false;
  });

  container.querySelectorAll('.a4-table').forEach(table => {
    const colCount = table.querySelector('tr th') ? table.querySelectorAll('tr:first-child th').length : 4;
    table.querySelectorAll('tr').forEach(tr => {
      if (tr.querySelector('th') || tr.classList.contains('a4-group-row')) return;
      const tds = Array.from(tr.children).filter(c => c.tagName === 'TD');
      if (tds.length === 0) return;
      tds.forEach(td => makeCellInlineEditable(td, tr));
      attachRowEditTools(tr, tds[tds.length - 1], tds.length >= 4 ? tds[1] : null);
    });

    const nextSib = table.nextElementSibling;
    if (!nextSib || !nextSib.classList.contains('a4-add-row-wrap')) {
      const addWrap = document.createElement('div');
      addWrap.className = 'a4-add-row-wrap no-print';
      const addBtn = document.createElement('button');
      addBtn.type = 'button';
      addBtn.className = 'a4-add-row-btn';
      addBtn.textContent = '+ Add Editable Row';
      addBtn.onclick = () => {
        const row = createEditableReportRow(colCount);
        table.appendChild(row);
        container.dataset.hasManualEdits = 'true';
        fitVisibleA4Sheets();
        row.querySelector('.a4-edit-span')?.focus();
      };
      addWrap.appendChild(addBtn);
      table.insertAdjacentElement('afterend', addWrap);
    }
  });

  if (container.dataset.editInputBound !== '1') {
    container.dataset.editInputBound = '1';
    container.addEventListener('input', e => {
      if (e.target && e.target.closest?.('.a4-sheet')) {
        container.dataset.hasManualEdits = 'true';
      }
    });
  }
}

function appendEditableBlankRowToActive(container) {
  if (!container) return;
  const tables = container.querySelectorAll('.a4-table');
  let targetTable = tables.length > 0 ? tables[tables.length - 1] : null;
  let colCount = 4;
  if (targetTable) {
    const ths = targetTable.querySelectorAll('tr:first-child th').length;
    if (ths > 0) colCount = ths;
  } else {
    const topSec = container.querySelector('.a4-top-section');
    if (!topSec) return;
    targetTable = document.createElement('table');
    targetTable.className = 'a4-table';
    const h = document.createElement('tr');
    ['INVESTIGATION', 'RESULT', 'UNITS', 'NORMAL RANGE'].forEach(txt => {
      const th = document.createElement('th');
      th.textContent = txt;
      h.appendChild(th);
    });
    targetTable.appendChild(h);
    const pBox = topSec.querySelector('.a4-patient-box');
    if (pBox) pBox.insertAdjacentElement('afterend', targetTable);
    else topSec.appendChild(targetTable);
  }
  const row = createEditableReportRow(colCount);
  targetTable.appendChild(row);
  container.dataset.hasManualEdits = 'true';
  enableEditableReportDom(container);
  fitVisibleA4Sheets();
  row.querySelector('.a4-edit-span')?.focus();
}

function buildSanitizedPrintNodeFromContainer(container) {
  if (!container) return null;
  const sheets = Array.from(container.querySelectorAll('.a4-sheet'));
  if (sheets.length === 0) return null;
  const stack = document.createElement('div');
  stack.className = 'a4-pages-stack';
  sheets.forEach(sheet => {
    const clone = sheet.cloneNode(true);
    clone.style.transform = '';
    clone.querySelectorAll('.no-print').forEach(node => node.remove());
    clone.querySelectorAll('[contenteditable]').forEach(node => {
      node.removeAttribute('contenteditable');
      node.removeAttribute('spellcheck');
    });
    stack.appendChild(clone);
  });
  return stack;
}

function mountScaledA4Sheet(container, rootNode) {
  if (!container || !rootNode) return;
  delete container.dataset.hasManualEdits;
  const sheets = rootNode.classList && rootNode.classList.contains('a4-sheet')
    ? [rootNode]
    : Array.from(rootNode.querySelectorAll('.a4-sheet'));
  const stack = document.createElement('div');
  stack.className = 'a4-pages-stack';
  sheets.forEach(sheet => {
    const frame = document.createElement('div');
    frame.className = 'a4-scale-frame';
    frame.appendChild(sheet);
    stack.appendChild(frame);
  });
  container.replaceChildren(stack);
  enableEditableReportDom(container);
  requestAnimationFrame(() => fitA4Frame(container));
}

function switchTab(tab) {
  state.activeTab = tab;
  ['entry', 'reports', 'preview', 'labtrack', 'medirx', 'settings'].forEach(t => {
    $(`tab-${t}`).classList.toggle('hidden', t !== tab);
  });
  document.querySelectorAll('.nav-btn').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.tab === tab);
  });
  if (tab === 'entry') {
    renderLabTrackEntryCard();
    fitVisibleA4Sheets();
  }
  if (tab === 'reports') renderReportsTab();
  if (tab === 'preview') renderFullPreview();
  if (tab === 'labtrack') {
    ensureLabTrackLoaded(false);
    renderLabTrackBadgeAndBar();
  }
  if (tab === 'medirx') ensureMediRxLoaded(false);
  if (tab === 'settings') renderHeaderAndSettings();
  if (window.innerWidth <= 768) {
    window.scrollTo({ top: 0, behavior: 'instant' });
  }
}

function renderToggleButtons() {
  const labels = [
    ['.toggle-header-btn', state.profile.showHeader, 'Header ✓', 'No Header'],
    ['.toggle-footer-btn', state.profile.showFooter, 'Footer ✓', 'No Footer'],
    ['.toggle-sign-btn', state.profile.showSignature, 'Sign ✓', 'No Sign']
  ];
  labels.forEach(([sel, active, onLbl, offLbl]) => {
    document.querySelectorAll(sel).forEach(btn => {
      btn.textContent = active ? onLbl : offLbl;
      btn.classList.toggle('btn-tonal', active);
      btn.classList.toggle('btn-outline', !active);
    });
  });

  const offsetMm = clampHeaderOffsetMm(state.profile.headerOffsetMm);
  const offsetText = offsetMm > 0 ? `+${offsetMm}mm` : `${offsetMm}mm`;
  document.querySelectorAll('.header-size-lbl').forEach(lbl => {
    lbl.textContent = `Hdr ${offsetText}`;
  });
  const slider = $('set-header-offset');
  const sliderVal = $('set-header-offset-val');
  if (slider) slider.value = String(offsetMm);
  if (sliderVal) sliderVal.textContent = `${offsetMm > 0 ? '+' : ''}${offsetMm} mm`;

  const editActive = Boolean(state.editableReportMode);
  document.querySelectorAll('.toggle-editable-report-btn').forEach(btn => {
    const isLiveShort = Boolean(btn.closest('#tab-entry'));
    btn.textContent = editActive ? (isLiveShort ? '✎ Edit ON' : '✎ Editable ON') : (isLiveShort ? '✎ Editable' : '✎ Editable Format');
    btn.classList.toggle('btn-amber', editActive);
    btn.classList.toggle('btn-outline', !editActive);
    btn.setAttribute('aria-pressed', editActive ? 'true' : 'false');
  });
  document.querySelectorAll('.editable-report-banner').forEach(b => {
    b.classList.toggle('hidden', !editActive);
  });

  const hindiActive = Boolean(state.profile.reportInHindi);
  document.querySelectorAll('.toggle-hindi-btn').forEach(btn => {
    btn.textContent = hindiActive ? 'हिंदी ✓' : 'हिंदी';
    btn.classList.toggle('btn-primary', hindiActive);
    btn.classList.toggle('btn-outline', !hindiActive);
    btn.setAttribute('aria-pressed', hindiActive ? 'true' : 'false');
  });
  document.querySelectorAll('.wa-summary-btn').forEach(btn => {
    btn.textContent = hindiActive ? 'WA सारांश' : 'WA Summary';
  });
}

function renderHeaderAndSettings() {
  $('topbar-lab-name').textContent = state.profile.labName;
  $('topbar-lab-sub').textContent = state.profile.centreSubtitle || 'Desktop Pathology Workstation';
  const pill = $('sync-status-pill');
  const pillText = $('sync-status-text');
  const queueCount = state.offlineQueue.length;
  pill.classList.remove('offline', 'pending-queue');

  if (!state.isOnline) {
    pill.classList.add('offline');
    pillText.textContent = queueCount > 0 ? `Offline • ${queueCount}` : 'Offline';
  } else if (state.isFlushingQueue) {
    pill.classList.add('pending-queue');
    pillText.textContent = `Syncing ${queueCount}...`;
  } else if (queueCount > 0) {
    pill.classList.add('pending-queue');
    pillText.textContent = state.user ? `Pending ${queueCount}` : `Local ${queueCount}`;
  } else if (state.user) {
    pillText.textContent = state.activeLab ? `Live • ${state.activeLab.id}` : 'Live Sync';
  } else {
    pill.classList.add('offline');
    pillText.textContent = 'Local Mode';
  }

  const syncBtn = $('btn-sync-queue');
  const syncCountEl = $('sync-queue-count');
  if (syncBtn && syncCountEl) {
    syncCountEl.textContent = String(queueCount);
    syncBtn.classList.toggle('hidden', queueCount === 0 || !state.user || !state.isOnline);
  }

  const queueBanner = $('offline-sync-banner');
  const queueLabel = $('offline-queue-label');
  const bannerBtn = $('btn-banner-sync-now');
  if (queueBanner && queueLabel && bannerBtn) {
    queueBanner.classList.toggle('hidden', queueCount === 0);
    if (queueCount > 0) {
      queueLabel.textContent = !state.isOnline
        ? `📴 ${queueCount} report${queueCount === 1 ? '' : 's'} saved offline — will auto-sync as soon as internet reconnects.`
        : state.user
          ? `⏳ ${queueCount} offline report${queueCount === 1 ? '' : 's'} ready to sync across your lab devices.`
          : `💾 ${queueCount} report${queueCount === 1 ? '' : 's'} saved locally. Sign in with Google anytime to cloud sync.`;
      bannerBtn.textContent = state.user ? (state.isOnline ? 'Sync Now' : 'Waiting...') : 'Sign In & Sync';
      bannerBtn.disabled = !state.isOnline && Boolean(state.user);
    }
  }

  const badge = $('nav-reports-badge');
  const activeReports = getActiveLabReports();
  badge.textContent = activeReports.length > 99 ? '99+' : String(activeReports.length);
  badge.classList.toggle('hidden', activeReports.length === 0);

  $('account-info').textContent = state.user
    ? `Signed in as ${state.user.displayName || 'Lab User'} (${state.user.email || ''})`
    : 'Currently in Local Offline Mode. Reports save locally and auto-sync after Google Sign-In.';
  $('active-lab-code').textContent = state.activeLab?.id || 'Not connected';
  $('btn-signout').classList.toggle('hidden', !state.user);
  $('btn-settings-signin').classList.toggle('hidden', !!state.user);

  const labChips = $('user-labs-chips');
  labChips.replaceChildren();
  if (state.userLabs.length > 1) {
    state.userLabs.forEach(lab => {
      const b = document.createElement('button');
      b.className = `chip ${state.activeLab?.id === lab.id ? 'active' : ''}`;
      b.textContent = `${lab.id} (${(lab.memberUids || []).length})`;
      b.onclick = async () => {
        await switchActiveLab(state.user.uid, state.user.displayName, lab.id);
        showToast(`Switched to ${lab.id}`);
      };
      labChips.appendChild(b);
    });
  }

  $('set-lab-name').value = state.profile.labName;
  $('set-auth-line').value = state.profile.authLine;
  $('set-subtitle').value = state.profile.centreSubtitle;
  $('set-address').value = state.profile.address;
  $('set-mobile').value = state.profile.mobile;
  $('set-doc-right').value = state.profile.rightDoctorName;
  renderBrandingAndRatesSettings();
  renderToggleButtons();
  renderLabTrackBadgeAndBar();
}

function renderBrandingAndRatesSettings() {
  const renderPreview = (boxId, dataUrl, placeholder) => {
    const box = $(boxId);
    if (!box) return;
    box.replaceChildren();
    if (dataUrl && /^data:image\/(png|jpeg|jpg|webp);base64,/i.test(dataUrl)) {
      const img = document.createElement('img');
      img.src = dataUrl;
      img.alt = placeholder;
      box.appendChild(img);
    } else {
      const span = document.createElement('span');
      span.style.fontSize = '11.5px';
      span.style.color = 'var(--ink-muted)';
      span.textContent = placeholder;
      box.appendChild(span);
    }
  };
  renderPreview('logo-preview-box', state.profile.logoDataUrl, 'No logo uploaded');
  renderPreview('sign-preview-box', state.profile.signatureDataUrl, 'No signature uploaded');

  const ratesGrid = $('rates-grid');
  if (ratesGrid) {
    const query = String(state.rateSearchQuery || '').trim().toLowerCase();
    ratesGrid.replaceChildren();

    const resolvedPanels = resolvePanelRates(state.profile.panelRates, state.profile);
    const filteredPanels = getAllPanels(state.profile).filter(p => {
      if (!query) return true;
      return p.shortTitle.toLowerCase().includes(query) || p.id.toLowerCase().includes(query);
    });

    filteredPanels.forEach(panel => {
      const row = document.createElement('div');
      row.className = 'rate-row';
      const lbl = document.createElement('span');
      lbl.textContent = panel.shortTitle;
      const inp = document.createElement('input');
      inp.type = 'number';
      inp.min = '0';
      inp.max = '99999';
      inp.className = 'input';
      inp.dataset.ratePanel = panel.id;
      inp.value = String(resolvedPanels[panel.id] ?? 200);
      row.appendChild(lbl);
      row.appendChild(inp);
      ratesGrid.appendChild(row);
    });
  }

  renderPackagesMgmtList();
  renderPanelsMgmtList();
}

function renderPackagesMgmtList() {
  const container = $('packages-mgmt-list');
  if (!container) return;
  const packages = getAllLabPackages(state.profile);
  container.replaceChildren();

  packages.forEach(pkg => {
    const row = document.createElement('div');
    row.className = 'rate-row';
    row.style.alignItems = 'flex-start';
    row.style.background = '#fafafa';

    const info = document.createElement('div');
    info.style.display = 'flex';
    info.style.flexDirection = 'column';
    info.style.gap = '3px';
    info.style.flex = '1';

    const titleEl = document.createElement('strong');
    titleEl.textContent = `${pkg.title} — ₹${pkg.packageRate}`;
    const subEl = document.createElement('span');
    subEl.style.fontSize = '11px';
    subEl.style.color = 'var(--ink-muted)';
    subEl.textContent = pkg.subtitle || pkg.panels.join(', ');

    info.appendChild(titleEl);
    info.appendChild(subEl);

    const actions = document.createElement('div');
    actions.style.display = 'flex';
    actions.style.gap = '4px';

    const editBtn = document.createElement('button');
    editBtn.type = 'button';
    editBtn.className = 'btn btn-tonal btn-sm';
    editBtn.textContent = 'Edit';
    editBtn.onclick = () => openPackageModal(pkg);

    const delBtn = document.createElement('button');
    delBtn.type = 'button';
    delBtn.className = 'btn btn-outline btn-sm';
    delBtn.style.color = 'var(--error, #d32f2f)';
    delBtn.textContent = 'Delete';
    delBtn.onclick = () => {
      state.profile = deletePackage(state.profile, pkg.id);
      persistProfile();
      renderBrandingAndRatesSettings();
      renderPackagesStrip();
      showToast(`Package "${pkg.title}" deleted`);
    };

    actions.appendChild(editBtn);
    actions.appendChild(delBtn);

    row.appendChild(info);
    row.appendChild(actions);
    container.appendChild(row);
  });
}

function openPackageModal(pkg = null) {
  const modal = $('modal-pkg');
  if (!modal) return;
  $('modal-pkg-id').value = pkg ? pkg.id : '';
  $('modal-pkg-title').textContent = pkg ? 'Edit Lab Package' : 'Add Lab Package';
  $('modal-pkg-name').value = pkg ? pkg.title : '';
  $('modal-pkg-subtitle').value = pkg ? pkg.subtitle : '';
  $('modal-pkg-price').value = pkg ? pkg.packageRate : '1000';

  const grid = $('modal-pkg-panels-grid');
  if (grid) {
    grid.replaceChildren();
    const selPanels = pkg ? pkg.panels : ['CBC', 'LFT', 'KFT'];
    getAllPanels(state.profile).forEach(p => {
      const label = document.createElement('label');
      label.style.display = 'flex';
      label.style.alignItems = 'center';
      label.style.gap = '6px';
      label.style.fontSize = '12px';
      label.style.cursor = 'pointer';

      const chk = document.createElement('input');
      chk.type = 'checkbox';
      chk.value = p.id;
      chk.checked = selPanels.includes(p.id);
      chk.dataset.pkgPanelChk = 'true';

      const txt = document.createElement('span');
      txt.textContent = p.shortTitle;

      label.appendChild(chk);
      label.appendChild(txt);
      grid.appendChild(label);
    });
  }

  modal.classList.remove('hidden');
}

function closePackageModal() {
  const modal = $('modal-pkg');
  if (modal) modal.classList.add('hidden');
}

function appendPanelTestModalRow(test = {}) {
  const list = $('modal-panel-tests-list');
  if (!list) return;

  const row = document.createElement('div');
  row.className = 'panel-modal-test-row';
  row.style.cssText = 'display:grid; grid-template-columns: 1.5fr 0.8fr 1.2fr auto; gap:6px; align-items:center;';
  if (test.id) row.dataset.testId = test.id;

  const nameInp = document.createElement('input');
  nameInp.className = 'input';
  nameInp.placeholder = 'Test Name (e.g. IgE Total)';
  nameInp.value = test.label || '';
  nameInp.dataset.field = 'label';

  const unitInp = document.createElement('input');
  unitInp.className = 'input';
  unitInp.placeholder = 'Unit';
  unitInp.value = test.unit || '';
  unitInp.dataset.field = 'unit';

  const normalInp = document.createElement('input');
  normalInp.className = 'input';
  normalInp.placeholder = 'Normal Range';
  normalInp.value = test.normal || '';
  normalInp.dataset.field = 'normal';

  const rmBtn = document.createElement('button');
  rmBtn.type = 'button';
  rmBtn.className = 'btn btn-outline btn-sm';
  rmBtn.textContent = '✕';
  rmBtn.title = 'Remove test';
  rmBtn.onclick = () => row.remove();

  row.appendChild(nameInp);
  row.appendChild(unitInp);
  row.appendChild(normalInp);
  row.appendChild(rmBtn);
  list.appendChild(row);
}

function renderPanelsMgmtList() {
  const container = $('panels-mgmt-list');
  if (!container) return;
  const panels = getAllPanels(state.profile);
  const resolvedRates = resolvePanelRates(state.profile.panelRates, state.profile);
  container.replaceChildren();

  panels.forEach(panel => {
    const isCustom = String(panel.id || '').startsWith('panel_custom_');
    const row = document.createElement('div');
    row.className = 'rate-row';
    row.style.alignItems = 'flex-start';
    row.style.background = '#fafafa';

    const info = document.createElement('div');
    info.style.display = 'flex';
    info.style.flexDirection = 'column';
    info.style.gap = '3px';
    info.style.flex = '1';
    info.style.minWidth = '0';

    const titleEl = document.createElement('strong');
    titleEl.textContent = `${panel.shortTitle} — ₹${resolvedRates[panel.id] ?? 200}`;

    const subEl = document.createElement('span');
    subEl.style.fontSize = '11px';
    subEl.style.color = 'var(--ink-muted)';
    subEl.style.wordBreak = 'break-word';
    const cleanHeading = String(panel.reportHeading || '').replace(/^\*+\s*/, '').trim();
    const testsCount = isCustom ? (panel.tests?.length || 0) : ALL_TESTS.filter(t => t.panelId === panel.id).length;
    subEl.textContent = `${cleanHeading || panel.shortTitle} • ${testsCount} test${testsCount === 1 ? '' : 's'}`;

    info.appendChild(titleEl);
    info.appendChild(subEl);

    const actions = document.createElement('div');
    actions.style.display = 'flex';
    actions.style.gap = '4px';
    actions.style.flexShrink = '0';

    const editBtn = document.createElement('button');
    editBtn.type = 'button';
    editBtn.className = 'btn btn-tonal btn-sm';
    editBtn.textContent = 'Edit';
    editBtn.onclick = () => openPanelModal(panel);

    const delBtn = document.createElement('button');
    delBtn.type = 'button';
    delBtn.className = 'btn btn-outline btn-sm';
    delBtn.style.color = 'var(--error, #d32f2f)';
    delBtn.textContent = 'Delete';
    delBtn.onclick = () => {
      if (panels.length <= 1) {
        showToast('At least one panel is required');
        return;
      }
      state.profile = deletePanel(state.profile, panel.id);
      if (state.selectedPanel === panel.id) {
        const remaining = getAllPanels(state.profile);
        state.selectedPanel = remaining[0]?.id || 'CBC';
      }
      persistProfile();
      renderBrandingAndRatesSettings();
      renderPanelStrip();
      renderPackagesStrip();
      renderEntryForm();
      renderFullPreview();
      showToast(`Panel "${panel.shortTitle}" deleted`);
    };

    actions.appendChild(editBtn);
    actions.appendChild(delBtn);

    row.appendChild(info);
    row.appendChild(actions);
    container.appendChild(row);
  });
}

function openPanelModal(panel = null) {
  const modal = $('modal-panel');
  if (!modal) return;
  const resolvedRates = resolvePanelRates(state.profile.panelRates, state.profile);
  const isCustom = !panel || String(panel.id || '').startsWith('panel_custom_');

  $('modal-panel-id').value = panel ? panel.id : '';
  $('modal-panel-title').textContent = panel ? `Edit / Rename Panel: ${panel.shortTitle}` : 'Add Test Panel';
  $('modal-panel-name').value = panel ? panel.shortTitle : '';
  $('modal-panel-heading').value = panel ? panel.reportHeading : '';
  $('modal-panel-rate').value = panel ? String(resolvedRates[panel.id] ?? 200) : '200';

  const testsWrap = $('modal-panel-tests-wrap');
  const testsList = $('modal-panel-tests-list');
  if (testsWrap && testsList) {
    testsWrap.classList.toggle('hidden', !isCustom);
    testsList.replaceChildren();
    if (isCustom) {
      const existingTests = Array.isArray(panel?.tests) && panel.tests.length > 0
        ? panel.tests
        : [{ label: '', unit: '', normal: '' }];
      existingTests.forEach(t => appendPanelTestModalRow(t));
    }
  }

  modal.classList.remove('hidden');
  setTimeout(() => $('modal-panel-name')?.focus(), 40);
}

function closePanelModal() {
  const modal = $('modal-panel');
  if (modal) modal.classList.add('hidden');
}

function readResizedImageDataUrl(file, maxPx = 420) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onerror = () => reject(new Error('Could not read selected image'));
    reader.onload = () => {
      const img = new Image();
      img.onerror = () => reject(new Error('Unsupported image format'));
      img.onload = () => {
        const scale = Math.min(1, maxPx / Math.max(img.width || 1, img.height || 1));
        const w = Math.max(1, Math.round(img.width * scale));
        const h = Math.max(1, Math.round(img.height * scale));
        const canvas = document.createElement('canvas');
        canvas.width = w;
        canvas.height = h;
        const ctx = canvas.getContext('2d');
        ctx.drawImage(img, 0, 0, w, h);
        resolve(canvas.toDataURL('image/png'));
      };
      img.src = String(reader.result || '');
    };
    reader.readAsDataURL(file);
  });
}

function renderPackagesStrip() {
  const strip = $('packages-strip');
  const bar = $('package-panels-bar');
  if (!strip || !bar) return;
  const activePkgId = getPackageId(state.input.values);
  strip.replaceChildren();

  getAllLabPackages(state.profile).forEach(pkg => {
    const isSel = activePkgId === pkg.id;
    const card = document.createElement('button');
    card.type = 'button';
    card.className = `pkg-card ${isSel ? 'active' : ''}`;

    const head = document.createElement('div');
    head.className = 'pkg-card-head';
    const t = document.createElement('span');
    t.textContent = pkg.title;
    const p = document.createElement('span');
    p.className = 'pkg-price';
    p.textContent = `₹${pkg.packageRate}`;
    head.appendChild(t);
    head.appendChild(p);

    const sub = document.createElement('div');
    sub.className = 'pkg-sub';
    sub.textContent = pkg.subtitle;

    card.appendChild(head);
    card.appendChild(sub);
    card.onclick = () => {
      if (isSel) {
        state.input.values = withPackageId(state.input.values, null);
      } else {
        state.input.values = withPackageId(state.input.values, pkg.id);
        state.selectedPanel = pkg.panels[0] || 'CBC';
        const curBill = getBillingInfo(state.input.values);
        if (!curBill.isConfigured) {
          state.input.values = withBillingInfo(state.input.values, {
            totalAmount: pkg.packageRate,
            discount: 0,
            paidAmount: pkg.packageRate,
            paymentMode: curBill.paymentMode || 'Cash'
          });
        }
        showToast(`${pkg.title} selected (₹${pkg.packageRate})`);
      }
      renderEntryForm();
    };
    strip.appendChild(card);
  });

  const activePkg = findPackageById(activePkgId, state.profile);
  bar.replaceChildren();
  bar.classList.toggle('hidden', !activePkg);
  if (activePkg) {
    const lbl = document.createElement('strong');
    lbl.style.color = 'var(--teal)';
    lbl.textContent = `${activePkg.title}:`;
    bar.appendChild(lbl);

    activePkg.panels.forEach(pid => {
      const pMeta = findPanelById(pid, state.profile);
      const count = countFilledInPanel(state.input.values, pid, state.profile);
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `mini-chip ${state.selectedPanel === pid ? 'active' : ''}`;
      btn.textContent = count > 0 ? `✓ ${pMeta?.shortTitle || pid} (${count})` : (pMeta?.shortTitle || pid);
      btn.onclick = () => {
        state.selectedPanel = pid;
        renderEntryForm();
      };
      bar.appendChild(btn);
    });

    const clearBtn = document.createElement('button');
    clearBtn.type = 'button';
    clearBtn.className = 'btn btn-outline btn-sm';
    clearBtn.style.marginLeft = 'auto';
    clearBtn.textContent = 'Clear Pkg';
    clearBtn.onclick = () => {
      state.input.values = withPackageId(state.input.values, null);
      renderPackagesStrip();
      syncBillingAndStatusToDom();
    };
    bar.appendChild(clearBtn);
  }
}

function renderReturningPatientBanner() {
  const card = $('returning-patient-card');
  if (!card) return;
  const matches = findMatchingPatientHistory(
    getActiveLabReports(),
    state.input.patientName,
    getPatientPhone(state.input.values),
    state.editingReportId
  );
  card.replaceChildren();
  if (matches.length === 0) {
    card.classList.add('hidden');
    return;
  }
  card.classList.remove('hidden');
  const latest = matches[0];
  const diffs = compareWithPreviousReport(state.input.values, latest);

  const head = document.createElement('div');
  head.className = 'history-banner-head';

  const left = document.createElement('div');
  const strong = document.createElement('strong');
  strong.style.color = 'var(--slate)';
  strong.style.fontSize = '12.5px';
  strong.textContent = `Returning Patient • ${matches.length} previous report${matches.length === 1 ? '' : 's'} (Last: ${latest.reportedOn || latest.reportDateIso || '--'})`;
  const sub = document.createElement('div');
  sub.style.fontSize = '11.5px';
  sub.style.color = 'var(--ink-muted)';
  sub.textContent = `${(latest.patientName || '').toUpperCase()} • ${latest.age || '--'}Y/${latest.sex || 'M'} • ${displayDoctorName(latest.referredBy)}`;
  left.appendChild(strong);
  left.appendChild(sub);

  const right = document.createElement('div');
  right.style.display = 'flex';
  right.style.gap = '6px';

  const fillBtn = document.createElement('button');
  fillBtn.type = 'button';
  fillBtn.className = 'btn btn-tonal btn-sm';
  fillBtn.textContent = 'Auto-Fill Details';
  fillBtn.onclick = () => {
    if (latest.patientName) state.input.patientName = latest.patientName;
    if (latest.age) state.input.age = latest.age;
    if (latest.sex) state.input.sex = latest.sex;
    if (latest.referredBy) state.input.referredBy = latest.referredBy;
    const prevPhone = getPatientPhone(latest.values);
    if (prevPhone) state.input.values = withPatientPhone(state.input.values, prevPhone);
    syncPatientInputsToDom();
    refreshNumericFieldStyles($('test-fields-container'));
    renderEntrySummaryAndLiveA4();
    showToast('Patient details filled from previous visit');
  };
  right.appendChild(fillBtn);

  if (diffs.length > 0) {
    const cmpBtn = document.createElement('button');
    cmpBtn.type = 'button';
    cmpBtn.className = 'btn btn-outline btn-sm';
    cmpBtn.textContent = state.historyExpanded ? `Hide Compare (${diffs.length})` : `Compare (${diffs.length})`;
    cmpBtn.onclick = () => {
      state.historyExpanded = !state.historyExpanded;
      renderReturningPatientBanner();
    };
    right.appendChild(cmpBtn);
  }

  head.appendChild(left);
  head.appendChild(right);
  card.appendChild(head);

  if (state.historyExpanded && diffs.length > 0) {
    const tbl = document.createElement('table');
    tbl.className = 'history-compare-table';
    const hr = document.createElement('tr');
    ['Test', `Previous (${latest.reportedOn || latest.reportDateIso || '--'})`, 'Current', 'Change'].forEach(h => {
      const th = document.createElement('th');
      th.textContent = h;
      hr.appendChild(th);
    });
    tbl.appendChild(hr);
    diffs.forEach(row => {
      const tr = document.createElement('tr');
      const td1 = document.createElement('td'); td1.textContent = row.label;
      const td2 = document.createElement('td'); td2.textContent = `${row.previousValue}${row.unit ? ` ${row.unit}` : ''}`;
      const td3 = document.createElement('td'); td3.style.fontWeight = '700'; td3.textContent = `${row.currentValue}${row.unit ? ` ${row.unit}` : ''}`;
      const td4 = document.createElement('td');
      const badge = document.createElement('span');
      badge.className = 'delta-pill';
      badge.textContent = row.deltaText || 'Same';
      td4.appendChild(badge);
      tr.appendChild(td1); tr.appendChild(td2); tr.appendChild(td3); tr.appendChild(td4);
      tbl.appendChild(tr);
    });
    card.appendChild(tbl);
  }
}

function syncBillingAndStatusToDom() {
  const status = getReportStatus(state.input.values);
  document.querySelectorAll('#status-chips-row [data-status]').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.status === status);
  });

  const bill = getBillingInfo(state.input.values);
  const setIfNotFocused = (id, val) => {
    const elNode = $(id);
    if (elNode && document.activeElement !== elNode) {
      elNode.value = val;
    }
  };
  setIfNotFocused('in-bill-total', bill.totalAmount > 0 ? String(bill.totalAmount) : '');
  setIfNotFocused('in-bill-discount', bill.discount > 0 ? String(bill.discount) : '');
  setIfNotFocused('in-bill-paid', bill.paidAmount > 0 ? String(bill.paidAmount) : '');
  const modeEl = $('in-bill-mode');
  if (modeEl && document.activeElement !== modeEl) modeEl.value = bill.paymentMode || 'Cash';

  const summary = $('bill-summary-text');
  if (summary) {
    if (bill.isConfigured) {
      summary.textContent = `Net Payable: ₹${bill.netAmount}  •  Paid (${bill.paymentMode}): ₹${bill.paidAmount}  •  Balance Due: ₹${bill.dueAmount}`;
      summary.style.color = bill.dueAmount > 0 ? 'var(--crimson)' : 'var(--teal)';
    } else {
      const suggested = calculateSuggestedTotal(state.input.values, state.profile.panelRates, undefined, state.profile.testRates, state.profile);
      summary.textContent = suggested > 0
        ? `Suggested Total from Rate List: ₹${suggested} — click Auto Rate to fill`
        : 'Enter bill amount or tap Auto Rate for 1-click Cash Receipt PDF';
      summary.style.color = 'var(--ink-muted)';
    }
  }
}

function openBillReceiptPreview(targetInput, savedReportId = null) {
  const rep = targetInput || { ...state.input, values: { ...state.input.values } };
  $('full-preview-title').textContent = `${rep.patientName || 'Patient'} — Cash Receipt / Bill PDF`;
  state.previewReportInput = rep;
  state.previewSavedReportId = savedReportId;
  state.previewIsBill = true;
  state.previewNodeBuilder = () => buildBillReceiptA4Sheet(rep, state.profile);
  switchTab('preview');
}

function renderPanelStrip() {
  const strip = $('panel-strip');
  if (!strip) return;
  strip.replaceChildren();
  const allPanels = getAllPanels(state.profile);
  if (allPanels.length > 0 && !allPanels.some(p => p.id === state.selectedPanel)) {
    state.selectedPanel = allPanels[0].id;
  }
  allPanels.forEach(p => {
    const count = countFilledInPanel(state.input.values, p.id, state.profile);
    const btn = document.createElement('button');
    btn.className = `chip ${state.selectedPanel === p.id ? 'active' : count > 0 ? 'filled' : ''}`;
    btn.textContent = count > 0 ? `${p.shortTitle} (${count})` : p.shortTitle;
    btn.onclick = () => { state.selectedPanel = p.id; renderEntryForm(); };
    strip.appendChild(btn);
  });
}

function updateRangeCategoryBadge() {
  const pill = $('range-category-pill');
  if (pill) {
    pill.textContent = `✓ Auto Normal Range: ${patientCategoryLabel(state.input.sex, state.input.age)}`;
  }
}

function renderCustomTestsList() {
  const list = $('custom-tests-list');
  const countEl = $('custom-tests-count');
  if (!list) return;
  const items = getCustomTests(state.input.values);
  if (countEl) countEl.textContent = `${items.length} / ${MAX_CUSTOM_TESTS}`;
  list.replaceChildren();
  items.forEach(ct => {
    const row = document.createElement('div');
    row.className = `custom-test-row ${ct.red ? 'flagged' : ''}`;

    const info = document.createElement('div');
    const title = document.createElement('div');
    title.style.fontWeight = '700';
    title.textContent = `${ct.name}: `;
    const valSpan = document.createElement('span');
    valSpan.style.fontWeight = '800';
    if (ct.red) valSpan.style.color = 'var(--crimson)';
    valSpan.textContent = `${ct.display}${ct.unit ? ` ${ct.unit}` : ''}`;
    title.appendChild(valSpan);
    info.appendChild(title);

    if (ct.normalRange) {
      const sub = document.createElement('div');
      sub.style.fontSize = '11px';
      sub.style.color = 'var(--ink-muted)';
      sub.textContent = `Normal: ${ct.normalRange}`;
      info.appendChild(sub);
    }

    const del = document.createElement('button');
    del.type = 'button';
    del.className = 'btn btn-danger btn-sm';
    del.textContent = 'Remove';
    del.onclick = () => {
      state.input.values = removeCustomTest(state.input.values, ct.key);
      renderCustomTestsList();
      renderEntrySummaryAndLiveA4();
    };

    row.appendChild(info);
    row.appendChild(del);
    list.appendChild(row);
  });
}

function syncPatientInputsToDom() {
  $('in-patient-name').value = state.input.patientName;
  $('in-age').value = state.input.age;
  $('in-sex').value = state.input.sex;
  $('in-patient-code').value = state.input.patientCode;
  $('in-referred-by').value = state.input.referredBy;
  $('in-patient-phone').value = getPatientPhone(state.input.values);
  $('in-received-on').value = state.input.receivedOn;
  $('in-reported-on').value = state.input.reportedOn;
  const rem = getRemarks(state.input.values);
  $('in-remarks').value = rem;
  $('remarks-char-count').textContent = `${rem.length} / 240`;
  $('editing-banner').classList.toggle('hidden', !state.editingReportId);
  updateRangeCategoryBadge();
  renderCustomTestsList();
  renderPackagesStrip();
  syncBillingAndStatusToDom();
  renderReturningPatientBanner();
}

function updateValue(id, rawVal) {
  const nextVals = { ...state.input.values };
  if ((rawVal || '').trim() === '') delete nextVals[id];
  else nextVals[id] = rawVal;
  state.input.values = state.autoCalc ? applyAutoCalculations(nextVals, id) : nextVals;
  renderPackagesStrip();
  renderPanelStrip();
  renderLabTrackEntryCard();
  syncBillingAndStatusToDom();
  renderReturningPatientBanner();
  renderEntrySummaryAndLiveA4();
}

function applyTemplatePreset(clearKeys, presetValues, toastMessage) {
  const nextVals = { ...state.input.values };
  (clearKeys || []).forEach(k => { delete nextVals[k]; });
  Object.entries(presetValues || {}).forEach(([k, v]) => {
    if (String(v || '').trim() === '') delete nextVals[k];
    else nextVals[k] = String(v);
  });
  state.input.values = nextVals;
  renderEntryForm();
  if (toastMessage) showToast(toastMessage);
}

function buildTemplatePresetStrip(headingText, presets, clearKeys) {
  const wrap = document.createElement('div');
  wrap.className = 'template-preset-box';

  const head = document.createElement('div');
  head.className = 'template-preset-head';
  head.textContent = headingText;
  wrap.appendChild(head);

  const strip = document.createElement('div');
  strip.className = 'template-preset-strip';
  presets.forEach(preset => {
    const card = document.createElement('button');
    card.type = 'button';
    card.className = 'template-preset-card';
    const t = document.createElement('div');
    t.className = 'template-preset-title';
    t.textContent = preset.title;
    const s = document.createElement('div');
    s.className = 'template-preset-sub';
    s.textContent = preset.subtitle;
    card.appendChild(t);
    card.appendChild(s);
    card.onclick = () => applyTemplatePreset(clearKeys, preset.values, `Loaded: ${preset.title}`);
    strip.appendChild(card);
  });
  wrap.appendChild(strip);
  return wrap;
}

function buildLabeledFieldWithChips({ label, id, placeholder, options = [], multiline = false, rows = 2, maxLength = 850 }) {
  const block = document.createElement('div');
  block.className = 'template-field-block';

  const lbl = document.createElement('label');
  lbl.className = 'template-field-label';
  lbl.textContent = label;
  block.appendChild(lbl);

  const curVal = state.input.values[id] || '';
  if (options.length > 0) {
    const chips = document.createElement('div');
    chips.className = 'quick-opts';
    chips.style.marginBottom = '6px';
    options.forEach(opt => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `mini-chip ${curVal.trim().toLowerCase() === opt.toLowerCase() ? 'active' : ''}`;
      btn.textContent = opt;
      btn.onclick = () => {
        updateValue(id, curVal.trim().toLowerCase() === opt.toLowerCase() ? '' : opt);
        renderEntryForm();
      };
      chips.appendChild(btn);
    });
    block.appendChild(chips);
  }

  const inputEl = document.createElement(multiline ? 'textarea' : 'input');
  inputEl.className = 'input';
  if (multiline) inputEl.rows = rows;
  inputEl.maxLength = maxLength;
  inputEl.placeholder = placeholder || '';
  inputEl.value = curVal;
  inputEl.oninput = e => {
    updateValue(id, e.target.value);
  };
  block.appendChild(inputEl);
  return block;
}

function buildCultureSensitivityEditor(container) {
  const values = state.input.values || {};
  container.appendChild(
    buildTemplatePresetStrip('1-Tap Culture & Sensitivity Presets', CULTURE_PRESETS, CULTURE_ALL_KEYS)
  );

  const detailsCard = document.createElement('div');
  detailsCard.className = 'template-editor-card';

  const hdr = document.createElement('div');
  hdr.className = 'template-editor-title';
  hdr.textContent = 'Specimen & Culture Findings';
  detailsCard.appendChild(hdr);

  detailsCard.appendChild(buildLabeledFieldWithChips({
    label: 'Specimen',
    id: CS_SPECIMEN,
    placeholder: 'e.g. Urine (Mid-Stream), Blood (Aerobic Bottle)',
    options: CULTURE_SPECIMENS,
    maxLength: 160
  }));

  detailsCard.appendChild(buildLabeledFieldWithChips({
    label: 'Culture Result',
    id: CS_RESULT,
    placeholder: 'No Growth / Significant Growth / Heavy Growth',
    options: CULTURE_RESULTS,
    maxLength: 160
  }));

  detailsCard.appendChild(buildLabeledFieldWithChips({
    label: 'Incubation Period & Condition',
    id: CS_INCUBATION,
    placeholder: '48 hours at 37°C (Aerobic)',
    options: CULTURE_INCUBATIONS,
    maxLength: 160
  }));

  const growth = isCultureGrowth(values);
  if (growth) {
    detailsCard.appendChild(buildLabeledFieldWithChips({
      label: 'Organism Isolated',
      id: CS_ORGANISM,
      placeholder: 'e.g. Escherichia coli, Salmonella Typhi',
      options: CULTURE_ORGANISMS,
      maxLength: 180
    }));

    detailsCard.appendChild(buildLabeledFieldWithChips({
      label: 'Colony Count / Gram Smear',
      id: CS_COLONY,
      placeholder: 'e.g. > 10^5 CFU/ml',
      options: CULTURE_COLONIES,
      maxLength: 180
    }));

    detailsCard.appendChild(buildLabeledFieldWithChips({
      label: 'Antibiotic Sensitivity Method',
      id: CS_METHOD,
      placeholder: 'Kirby-Bauer Disc Diffusion',
      options: ['Kirby-Bauer Disc Diffusion', 'Automated MIC (VITEK)'],
      maxLength: 160
    }));
  }

  detailsCard.appendChild(buildLabeledFieldWithChips({
    label: 'Interpretation / Comment',
    id: CS_INTERPRETATION,
    placeholder: 'e.g. No significant bacterial growth isolated in the given specimen.',
    multiline: true,
    rows: 2,
    maxLength: 450
  }));
  container.appendChild(detailsCard);

  // Interactive Antibiotic Sensitivity (S / I / R) Table
  const selectedAb = selectedAntibiotics(values);
  const sCount = selectedAb.filter(a => a.grade === 'S').length;
  const iCount = selectedAb.filter(a => a.grade === 'I').length;
  const rCount = selectedAb.filter(a => a.grade === 'R').length;

  const sirCard = document.createElement('div');
  sirCard.className = 'template-editor-card';

  const sirHead = document.createElement('div');
  sirHead.className = 'cs-sir-header';

  const sirLeft = document.createElement('div');
  const sirTitle = document.createElement('div');
  sirTitle.className = 'template-editor-title';
  sirTitle.style.marginBottom = '2px';
  sirTitle.textContent = 'Antibiotic Sensitivity Table (S / I / R)';
  const sirSub = document.createElement('div');
  sirSub.style.fontSize = '11.5px';
  sirSub.style.color = 'var(--ink-muted)';
  sirSub.textContent = selectedAb.length === 0
    ? 'Tap S (Sensitive), I (Intermediate), or R (Resistant) for tested antibiotics (leave — for No Growth).'
    : `Selected: ${selectedAb.length}  •  S: ${sCount}  |  I: ${iCount}  |  R: ${rCount}`;
  sirLeft.appendChild(sirTitle);
  sirLeft.appendChild(sirSub);
  sirHead.appendChild(sirLeft);

  if (selectedAb.length > 0) {
    const clearAbBtn = document.createElement('button');
    clearAbBtn.type = 'button';
    clearAbBtn.className = 'btn btn-outline btn-sm';
    clearAbBtn.textContent = 'Clear S/I/R';
    clearAbBtn.onclick = () => {
      const next = { ...state.input.values };
      CULTURE_ANTIBIOTICS.forEach(ab => { delete next[ab.id]; });
      state.input.values = next;
      renderEntryForm();
      showToast('Cleared antibiotic sensitivity selections');
    };
    sirHead.appendChild(clearAbBtn);
  }
  sirCard.appendChild(sirHead);

  const sirList = document.createElement('div');
  sirList.className = 'cs-sir-table';
  CULTURE_ANTIBIOTICS.forEach(ab => {
    const cur = String(values[ab.id] || '').trim().toUpperCase();
    const row = document.createElement('div');
    row.className = `cs-sir-row ${cur ? `grade-${cur.toLowerCase()}` : ''}`;

    const nameEl = document.createElement('div');
    nameEl.className = 'cs-sir-name';
    nameEl.textContent = ab.name;

    const btnGroup = document.createElement('div');
    btnGroup.className = 'cs-sir-btns';
    [
      { code: '', label: '—' },
      { code: 'S', label: 'S' },
      { code: 'I', label: 'I' },
      { code: 'R', label: 'R' }
    ].forEach(opt => {
      const btn = document.createElement('button');
      btn.type = 'button';
      const isSelected = cur === opt.code;
      btn.className = `sir-btn ${opt.code ? opt.code.toLowerCase() : 'none'} ${isSelected ? 'active' : ''}`;
      btn.textContent = opt.label;
      btn.title = opt.code === 'S' ? 'Sensitive' : opt.code === 'I' ? 'Intermediate' : opt.code === 'R' ? 'Resistant' : 'Not Tested';
      btn.onclick = () => {
        updateValue(ab.id, opt.code);
        renderEntryForm();
      };
      btnGroup.appendChild(btn);
    });

    row.appendChild(nameEl);
    row.appendChild(btnGroup);
    sirList.appendChild(row);
  });
  sirCard.appendChild(sirList);
  container.appendChild(sirCard);
}

function buildHistopathologyEditor(container) {
  container.appendChild(
    buildTemplatePresetStrip('1-Tap Histopathology / FNAC / Pap Smear Presets', HISTO_PRESETS, HISTO_ALL_KEYS)
  );

  const card = document.createElement('div');
  card.className = 'template-editor-card';

  const hdr = document.createElement('div');
  hdr.className = 'template-editor-title';
  hdr.textContent = 'Descriptive Pathology Report Sections';
  card.appendChild(hdr);

  card.appendChild(buildLabeledFieldWithChips({
    label: 'Study Type / Report Subheading',
    id: HISTO_TYPE,
    placeholder: 'HISTOPATHOLOGY (BIOPSY) / CYTOLOGY (FNAC) / PAP SMEAR',
    options: HISTO_STUDY_TYPES,
    maxLength: 160
  }));

  card.appendChild(buildLabeledFieldWithChips({
    label: 'Specimen / Biopsy Site',
    id: HISTO_SPECIMEN,
    placeholder: 'e.g. Right cervical lymph node FNAC smears / Soft tissue biopsy',
    maxLength: 320
  }));

  card.appendChild(buildLabeledFieldWithChips({
    label: 'Clinical History',
    id: HISTO_CLINICAL,
    placeholder: 'Relevant clinical symptoms, duration, imaging findings...',
    multiline: true,
    rows: 2,
    maxLength: 500
  }));

  card.appendChild(buildLabeledFieldWithChips({
    label: 'Gross Examination',
    id: HISTO_GROSS,
    placeholder: 'Received specimen size, colour, consistency, smears prepared...',
    multiline: true,
    rows: 3,
    maxLength: 850
  }));

  card.appendChild(buildLabeledFieldWithChips({
    label: 'Microscopic Examination',
    id: HISTO_MICROSCOPY,
    placeholder: 'Histological / cytological architecture, cell morphology, background...',
    multiline: true,
    rows: 4,
    maxLength: 880
  }));

  const impCard = document.createElement('div');
  impCard.className = 'histo-impression-card';
  impCard.appendChild(buildLabeledFieldWithChips({
    label: 'FINAL IMPRESSION / DIAGNOSIS (Highlighted on PDF)',
    id: HISTO_IMPRESSION,
    placeholder: 'e.g. REACTIVE LYMPHOID HYPERPLASIA. NEGATIVE FOR MALIGNANCY.',
    multiline: true,
    rows: 2,
    maxLength: 500
  }));
  card.appendChild(impCard);

  card.appendChild(buildLabeledFieldWithChips({
    label: 'Advice / Clinical Correlation',
    id: HISTO_ADVICE,
    placeholder: 'e.g. Correlate clinically and radiologically.',
    multiline: true,
    rows: 2,
    maxLength: 400
  }));

  container.appendChild(card);
}

function buildWidalClinicalNotesCard(container) {
  const card = document.createElement('div');
  card.className = 'template-editor-card';
  card.style.marginTop = '12px';

  const top = document.createElement('div');
  top.style.cssText = 'display:flex; justify-content:space-between; align-items:center; gap:8px; flex-wrap:wrap; margin-bottom:8px;';
  const title = document.createElement('div');
  title.className = 'template-editor-title';
  title.style.marginBottom = '0';
  title.textContent = 'Widal Method & Clinical Interpretation';

  const autoBtn = document.createElement('button');
  autoBtn.type = 'button';
  autoBtn.className = 'btn btn-tonal btn-sm';
  autoBtn.textContent = '⚡ Auto Interpret';
  autoBtn.onclick = () => {
    const text = suggestedWidalImpression(state.input.values, widalOverallResult);
    updateValue(WIDAL_IMPRESSION, text);
    if (!state.input.values[WIDAL_METHOD]) {
      updateValue(WIDAL_METHOD, 'Slide Agglutination');
    }
    renderEntryForm();
    showToast('Widal clinical interpretation filled');
  };

  top.appendChild(title);
  top.appendChild(autoBtn);
  card.appendChild(top);

  card.appendChild(buildLabeledFieldWithChips({
    label: 'Method',
    id: WIDAL_METHOD,
    placeholder: 'Slide Agglutination / Tube Agglutination',
    options: ['Slide Agglutination', 'Tube Agglutination'],
    maxLength: 140
  }));

  card.appendChild(buildLabeledFieldWithChips({
    label: 'Clinical Interpretation (Printed below Widal Matrix)',
    id: WIDAL_IMPRESSION,
    placeholder: 'Tap Auto Interpret or type clinical interpretation...',
    multiline: true,
    rows: 2,
    maxLength: 500
  }));

  container.appendChild(card);
}

function renderEntryForm() {
  syncPatientInputsToDom();
  renderPanelStrip();
  renderLabTrackEntryCard();

  const container = $('test-fields-container');
  container.replaceChildren();

  const q = (state.testSearchQuery || '').trim().toLowerCase();
  if (!q && state.selectedPanel === 'CULTURE_SENSITIVITY') {
    buildCultureSensitivityEditor(container);
    renderEntrySummaryAndLiveA4();
    return;
  }

  if (!q && state.selectedPanel === 'HISTOPATHOLOGY') {
    buildHistopathologyEditor(container);
    renderEntrySummaryAndLiveA4();
    return;
  }

  if (!q && state.selectedPanel === 'WIDAL') {
    const topRow = document.createElement('div');
    topRow.style.display = 'flex';
    topRow.style.justifyContent = 'space-between';
    topRow.style.alignItems = 'center';
    topRow.style.marginBottom = '8px';
    const title = document.createElement('strong');
    title.textContent = 'WIDAL 6-Dilution Matrix (Click any cell or titre)';
    title.style.color = 'var(--burgundy)';
    topRow.appendChild(title);

    const overall = widalOverallResult(state.input.values);
    const toggleWrap = document.createElement('div');
    toggleWrap.style.display = 'flex';
    toggleWrap.style.gap = '6px';
    ['POSITIVE', 'NEGATIVE'].forEach(opt => {
      const b = document.createElement('button');
      b.className = `mini-chip ${overall === opt ? 'active' : ''}`;
      b.textContent = opt;
      b.onclick = () => { updateValue('widal_result', opt); renderEntryForm(); };
      toggleWrap.appendChild(b);
    });
    topRow.appendChild(toggleWrap);
    container.appendChild(topRow);

    const tbl = document.createElement('table');
    tbl.className = 'widal-grid';
    const hr = document.createElement('tr');
    const th0 = document.createElement('th');
    th0.textContent = 'Antigen';
    hr.appendChild(th0);
    WIDAL_DILUTIONS.forEach(d => {
      const th = document.createElement('th');
      th.textContent = d;
      hr.appendChild(th);
    });
    tbl.appendChild(hr);

    WIDAL_ANTIGENS.forEach(ant => {
      const tr = document.createElement('tr');
      const tdLabel = document.createElement('td');
      tdLabel.textContent = ant.label;
      tr.appendChild(tdLabel);
      const raw = state.input.values[ant.id] || '';
      const cells = widalCellsFor(raw);
      cells.forEach((isPos, colIdx) => {
        const td = document.createElement('td');
        const btn = document.createElement('button');
        btn.className = `widal-cell-btn ${isPos ? 'pos' : ''}`;
        btn.textContent = isPos ? '(+)' : '(-)';
        btn.onclick = () => {
          updateValue(ant.id, toggleWidalCell(raw, colIdx));
          renderEntryForm();
        };
        td.appendChild(btn);
        tr.appendChild(td);
      });
      tbl.appendChild(tr);
    });
    const widalWrap = document.createElement('div');
    widalWrap.className = 'widal-scroll-wrap';
    widalWrap.appendChild(tbl);
    container.appendChild(widalWrap);

    buildWidalClinicalNotesCard(container);
  } else {
    const allTests = getAllTests(state.profile);
    const isSemenPanel = !q && state.selectedPanel === 'SEMEN';
    if (isSemenPanel) {
      const semenKeys = allTests.filter(t => t.panelId === 'SEMEN').map(t => t.id);
      container.appendChild(
        buildTemplatePresetStrip('1-Tap Semen Analysis (WHO) Presets', SEMEN_PRESETS, semenKeys)
      );
    }

    const tests = q
      ? allTests.filter(t => {
          const panelTitle = (findPanelById(t.panelId, state.profile)?.shortTitle || '').toLowerCase();
          return t.label.toLowerCase().includes(q) || t.id.toLowerCase().includes(q) || (t.group || '').toLowerCase().includes(q) || panelTitle.includes(q);
        })
      : allTests.filter(t => t.panelId === state.selectedPanel && !(isSemenPanel && t.id === SEMEN_IMPRESSION));
    if (q && tests.length === 0) {
      const emptyMsg = document.createElement('div');
      emptyMsg.style.padding = '16px';
      emptyMsg.style.color = 'var(--ink-muted)';
      emptyMsg.textContent = `No tests found for "${state.testSearchQuery}". Try SGPT, SGOT, CBC, Culture, Histopathology, Semen, Vitamin D, HbA1c, or Urine.`;
      container.appendChild(emptyMsg);
    } else if (!q && tests.length === 0) {
      const curPanel = findPanelById(state.selectedPanel, state.profile);
      const box = document.createElement('div');
      box.style.cssText = 'padding:16px; border:1px dashed var(--border); border-radius:12px; background:#faf7f6; display:flex; flex-direction:column; gap:8px; align-items:flex-start;';
      const msg = document.createElement('div');
      msg.style.fontSize = '13px';
      msg.style.color = 'var(--ink-muted)';
      msg.textContent = `No parameters added in "${curPanel?.shortTitle || state.selectedPanel}" yet.`;
      const editBtn = document.createElement('button');
      editBtn.type = 'button';
      editBtn.className = 'btn btn-tonal btn-sm';
      editBtn.textContent = '+ Add Tests to this Panel';
      editBtn.onclick = () => {
        if (curPanel) openPanelModal(curPanel);
      };
      box.appendChild(msg);
      box.appendChild(editBtn);
      container.appendChild(box);
    }
    let lastGroup = null;
    tests.forEach(def => {
      const groupHeading = q
        ? (findPanelById(def.panelId, state.profile)?.shortTitle || def.panelId).toUpperCase()
        : def.group;
      if (groupHeading && groupHeading !== lastGroup) {
        const g = document.createElement('div');
        g.className = 'test-group-title';
        g.textContent = groupHeading;
        container.appendChild(g);
        lastGroup = groupHeading;
      }
      const val = state.input.values[def.id] || '';
      const resolved = resolveTestDefinition(def, state.input.sex, state.input.age);
      const ev = evaluateTest(def, val, state.input.sex, state.input.age);
      const row = document.createElement('div');
      row.className = `test-row ${val ? (ev.red ? 'flagged' : 'normal-filled') : ''}`;

      const info = document.createElement('div');
      const lbl = document.createElement('div');
      lbl.className = 'test-label';
      lbl.textContent = resolved.label;
      if (val && ev.red) {
        const fp = document.createElement('span');
        fp.className = 'flag-pill';
        fp.textContent = ev.flag === 'HIGH' ? '↑ HIGH' : ev.flag === 'LOW' ? '↓ LOW' : 'ABNORMAL';
        lbl.appendChild(fp);
      }
      const meta = document.createElement('div');
      meta.className = 'test-meta';
      meta.dataset.metaFor = def.id;
      meta.textContent = [resolved.normal ? `Normal: ${resolved.normal}` : '', resolved.autoHint || ''].filter(Boolean).join(' • ');
      info.appendChild(lbl);
      info.appendChild(meta);

      const inp = document.createElement('input');
      inp.className = `input test-input ${val && ev.red ? 'flagged-text' : ''}`;
      inp.value = val;
      inp.placeholder = resolved.unit || 'Value';
      inp.oninput = e => {
        updateValue(def.id, e.target.value);
        // Refresh auto-calculated sibling inputs without losing cursor focus
        refreshNumericFieldStyles(container);
      };

      row.appendChild(info);
      row.appendChild(inp);

      if (resolved.options && resolved.options.length > 0) {
        const opts = document.createElement('div');
        opts.className = 'quick-opts';
        resolved.options.forEach(opt => {
          const b = document.createElement('button');
          b.className = `mini-chip ${val.toLowerCase() === opt.toLowerCase() ? 'active' : ''}`;
          b.textContent = opt;
          b.onclick = () => {
            updateValue(def.id, val.toLowerCase() === opt.toLowerCase() ? '' : opt);
            renderEntryForm();
          };
          opts.appendChild(b);
        });
        row.appendChild(opts);
      }
      inp.dataset.testId = def.id;
      container.appendChild(row);
    });

    if (isSemenPanel) {
      const impCard = document.createElement('div');
      impCard.className = 'histo-impression-card';
      impCard.style.marginTop = '12px';
      impCard.appendChild(buildLabeledFieldWithChips({
        label: 'Semen Analysis Clinical Impression (Printed as Highlighted Box)',
        id: SEMEN_IMPRESSION,
        placeholder: 'e.g. Normozoospermia (Normal Semen Parameters as per WHO Criteria)',
        options: SEMEN_IMPRESSION_OPTIONS,
        multiline: true,
        rows: 2,
        maxLength: 450
      }));
      container.appendChild(impCard);
    }
  }

  renderEntrySummaryAndLiveA4();
}

function refreshNumericFieldStyles(container) {
  container.querySelectorAll('input[data-test-id]').forEach(inp => {
    const id = inp.dataset.testId;
    const latest = state.input.values[id] || '';
    if (document.activeElement !== inp && inp.value !== latest) {
      inp.value = latest;
    }
    const def = getAllTests(state.profile).find(t => t.id === id);
    if (!def) return;
    const resolved = resolveTestDefinition(def, state.input.sex, state.input.age);
    const ev = evaluateTest(def, latest, state.input.sex, state.input.age);
    const row = inp.closest('.test-row');
    if (row) {
      row.classList.toggle('flagged', Boolean(latest && ev.red));
      row.classList.toggle('normal-filled', Boolean(latest && !ev.red));
      const meta = row.querySelector(`[data-meta-for="${id}"]`);
      if (meta) {
        meta.textContent = [resolved.normal ? `Normal: ${resolved.normal}` : '', resolved.autoHint || ''].filter(Boolean).join(' • ');
      }
    }
    inp.classList.toggle('flagged-text', Boolean(latest && ev.red));
  });
}

function renderEntrySummaryAndLiveA4() {
  const panels = activePanelsFor(state.input.values, state.profile);
  const count = countEnteredTests(state.input.values);
  const flags = countAbnormalFlags(state.input.values, state.input.sex, state.input.age);
  $('entry-summary').textContent = count === 0
    ? 'Enter values to build PDF'
    : panels.length === 0
      ? `${count} custom test${count === 1 ? '' : 's'}${flags > 0 ? ` • ${flags} flagged` : ''}`
      : `${count} test${count === 1 ? '' : 's'} (${panels.length} panel${panels.length === 1 ? '' : 's'})${flags > 0 ? ` • ${flags} flagged` : ''}`;

  const live = $('live-a4-container');
  mountScaledA4Sheet(live, buildPatientA4Sheet(state.input, state.profile));
}

function renderFullPreview() {
  const builder = state.previewNodeBuilder || (() => buildPatientA4Sheet(state.input, state.profile));
  const full = $('full-a4-container');
  mountScaledA4Sheet(full, builder());
}

function printCurrentPreview(builderFn, preferContainer = null) {
  const stage = $('print-stage');
  const activeContainer = preferContainer || (state.activeTab === 'preview' ? $('full-a4-container') : $('live-a4-container'));
  if (state.editableReportMode || activeContainer?.dataset.hasManualEdits === 'true') {
    const editedClone = buildSanitizedPrintNodeFromContainer(activeContainer);
    if (editedClone) {
      stage.replaceChildren(editedClone);
      window.print();
      return;
    }
  }
  const build = builderFn || state.previewNodeBuilder || (() => buildPatientA4Sheet(state.input, state.profile));
  stage.replaceChildren(build());
  window.print();
}

function getActiveLabReports() {
  const source = state.allReports.length > 0 ? state.allReports : state.cachedCloudReports;
  const activeLabId = state.activeLab?.id || null;
  const base = activeLabId
    ? source.filter(r => !r.labId || r.labId === activeLabId || r.labId === 'LOCAL')
    : source;

  const deletedIds = new Set(
    state.offlineQueue.filter(q => q.action === 'DELETE').map(q => q.targetReportId)
  );
  const byId = new Map();
  base.forEach(r => {
    if (r && r.id && !deletedIds.has(r.id)) {
      byId.set(r.id, r);
    }
  });
  state.offlineQueue.forEach(item => {
    if (item.action === 'UPSERT') {
      const rec = buildLocalQueuedReportRecord(item);
      if (!activeLabId || rec.labId === activeLabId || rec.labId === 'LOCAL') {
        byId.set(rec.id, rec);
      }
    }
  });

  return Array.from(byId.values()).sort((a, b) => {
    const dateCmp = String(b.reportDateIso || '').localeCompare(String(a.reportDateIso || ''));
    if (dateCmp !== 0) return dateCmp;
    const tA = a.createdAt?.toMillis ? a.createdAt.toMillis() : (a.createdAtMs || 0);
    const tB = b.createdAt?.toMillis ? b.createdAt.toMillis() : (b.createdAtMs || 0);
    return tB - tA;
  });
}

function monthRangeIso(offsetMonths = 0) {
  const now = new Date();
  const y = now.getFullYear();
  const m = now.getMonth() + offsetMonths;
  const start = new Date(y, m, 1);
  const end = new Date(y, m + 1, 0);
  const fmt = d => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  return { startIso: fmt(start), endIso: fmt(end) };
}

function getFilteredReports() {
  const base = getActiveLabReports();
  const today = todayIso();
  const yDate = new Date(); yDate.setDate(yDate.getDate() - 1);
  const yesterday = yDate.toISOString().slice(0, 10);
  const wDate = new Date(); wDate.setDate(wDate.getDate() - 6);
  const last7 = wDate.toISOString().slice(0, 10);
  const thisMonth = monthRangeIso(0);
  const lastMonth = monthRangeIso(-1);
  const q = state.searchQuery.trim().toLowerCase();

  return base.filter(r => {
    const iso = r.reportDateIso || '';
    if (state.datePreset === 'TODAY' && iso !== today) return false;
    if (state.datePreset === 'YESTERDAY' && iso !== yesterday) return false;
    if (state.datePreset === 'LAST_7' && iso < last7) return false;
    if (state.datePreset === 'THIS_MONTH' && (iso < thisMonth.startIso || iso > thisMonth.endIso)) return false;
    if (state.datePreset === 'LAST_MONTH' && (iso < lastMonth.startIso || iso > lastMonth.endIso)) return false;
    if (state.startDateIso && iso < state.startDateIso) return false;
    if (state.endDateIso && iso > state.endDateIso) return false;
    if (state.statusFilter && getReportStatus(r.values) !== state.statusFilter) return false;
    if (state.selectedDoctorKey != null) {
      const key = r.referredByNormalized || normalizeDoctorName(r.referredBy);
      if (key !== state.selectedDoctorKey) return false;
    }
    if (q) {
      const phone = getPatientPhone(r.values);
      const hay = `${r.patientName || ''} ${r.patientCode || ''} ${r.referredBy || ''} ${phone}`.toLowerCase();
      if (!hay.includes(q)) return false;
    }
    return true;
  });
}

function buildDoctorSummaries(reports) {
  const map = new Map();
  reports.forEach(r => {
    const key = r.referredByNormalized || normalizeDoctorName(r.referredBy);
    if (!map.has(key)) {
      map.set(key, {
        key,
        doctorDisplayName: displayDoctorName(r.referredBy),
        count: 0,
        latestDate: r.reportedOn || r.reportDateIso || '--',
        totalBilled: 0,
        totalCollected: 0,
        totalDue: 0,
        reports: []
      });
    }
    const entry = map.get(key);
    const bill = getBillingInfo(r.values);
    entry.count++;
    entry.totalBilled += bill.netAmount;
    entry.totalCollected += bill.paidAmount;
    entry.totalDue += bill.dueAmount;
    entry.reports.push(r);
  });
  return Array.from(map.values()).sort((a, b) => b.count - a.count);
}

function renderReportsTab() {
  const activeReports = getActiveLabReports();
  const today = todayIso();
  const todayReports = activeReports.filter(r => r.reportDateIso === today);
  const todayCash = todayReports.reduce((sum, r) => sum + getBillingInfo(r.values).paidAmount, 0);
  const todayDue = todayReports.reduce((sum, r) => sum + getBillingInfo(r.values).dueAmount, 0);
  const filtered = getFilteredReports();
  const doctors = buildDoctorSummaries(filtered);

  $('kpi-today').textContent = String(todayReports.length);
  $('kpi-cash').textContent = `₹${todayCash}`;
  $('kpi-cash-due').textContent = `Due: ₹${todayDue}`;
  $('kpi-total').textContent = String(activeReports.length);
  $('kpi-doctors').textContent = String(buildDoctorSummaries(activeReports).length);

  document.querySelectorAll('#date-presets .chip').forEach(c => {
    c.classList.toggle('active', !state.startDateIso && !state.endDateIso && c.dataset.preset === state.datePreset);
  });
  document.querySelectorAll('#status-filter-strip [data-status-filter]').forEach(btn => {
    btn.classList.toggle('active', (btn.dataset.statusFilter || '') === state.statusFilter);
  });

  $('mode-date-btn').classList.toggle('active', state.reportsMode === 'DATE_WISE');
  $('mode-doctor-btn').classList.toggle('active', state.reportsMode === 'DOCTOR_WISE');
  $('mode-date-btn').textContent = `Date-Wise (${filtered.length})`;
  $('mode-doctor-btn').textContent = `Doctor-Wise (${doctors.length})`;
  $('btn-export-register').textContent = state.reportsMode === 'DATE_WISE' ? 'Export Date-Wise PDF' : 'Export All Doctors PDF';

  const docBar = $('active-doctor-filter');
  docBar.classList.toggle('hidden', state.selectedDoctorKey == null);
  if (state.selectedDoctorKey != null) {
    $('active-doctor-label').textContent = `Doctor Filter: ${state.selectedDoctorName} (${filtered.length} reports)`;
  }

  const list = $('reports-list');
  list.replaceChildren();

  if (filtered.length === 0) {
    const empty = document.createElement('div');
    empty.className = 'card';
    empty.style.textAlign = 'center';
    empty.style.padding = '36px';
    empty.style.color = 'var(--ink-muted)';
    empty.textContent = state.user
      ? 'No reports found for this filter.'
      : 'No local reports yet. Save a report from Entry, or sign in with Google to view synced reports.';
    list.appendChild(empty);
    return;
  }

  if (state.reportsMode === 'DOCTOR_WISE') {
    doctors.forEach(docSum => {
      const item = document.createElement('div');
      item.className = 'report-item';
      const left = document.createElement('div');
      const h = document.createElement('strong');
      h.textContent = docSum.doctorDisplayName;
      const sub = document.createElement('div');
      sub.style.fontSize = '12.5px';
      sub.style.color = 'var(--ink-muted)';
      const fin = docSum.totalBilled > 0
        ? ` • Billed: ₹${docSum.totalBilled} • Paid: ₹${docSum.totalCollected}${docSum.totalDue > 0 ? ` • Due: ₹${docSum.totalDue}` : ''}`
        : '';
      sub.textContent = `${docSum.count} patient${docSum.count === 1 ? '' : 's'} • Latest: ${docSum.latestDate}${fin}`;
      left.appendChild(h);
      left.appendChild(sub);

      const right = document.createElement('div');
      right.style.display = 'flex';
      right.style.gap = '8px';
      const viewBtn = document.createElement('button');
      viewBtn.className = 'btn btn-outline btn-sm';
      viewBtn.textContent = 'View Patients';
      viewBtn.onclick = () => {
        state.selectedDoctorKey = docSum.key;
        state.selectedDoctorName = docSum.doctorDisplayName;
        state.reportsMode = 'DATE_WISE';
        renderReportsTab();
      };
      const pdfBtn = document.createElement('button');
      pdfBtn.className = 'btn btn-primary btn-sm';
      pdfBtn.textContent = 'Doctor PDF';
      pdfBtn.onclick = () => openRegisterPreview(`DOCTOR-WISE REGISTER: ${docSum.doctorDisplayName.toUpperCase()}`, `${docSum.count} Patients`, docSum.reports, [], 'DOCTOR');
      right.appendChild(viewBtn);
      right.appendChild(pdfBtn);

      item.appendChild(left);
      item.appendChild(right);
      list.appendChild(item);
    });
    return;
  }

  filtered.forEach(rep => {
    const item = document.createElement('div');
    item.className = `report-item ${(rep.abnormalCount || 0) > 0 ? 'has-flags' : ''}`;

    const repStatus = getReportStatus(rep.values);
    const repBill = getBillingInfo(rep.values);

    const left = document.createElement('div');
    const title = document.createElement('div');
    title.style.fontWeight = '800';
    title.style.display = 'flex';
    title.style.alignItems = 'center';
    title.style.flexWrap = 'wrap';
    title.style.gap = '6px';
    title.appendChild(document.createTextNode((rep.patientName || '').toUpperCase()));

    if (rep._pendingSync) {
      const syncPill = document.createElement('span');
      syncPill.className = 'pending-sync-badge';
      syncPill.textContent = 'Pending Sync';
      title.appendChild(syncPill);
    }

    const statusBtn = document.createElement('button');
    statusBtn.type = 'button';
    statusBtn.className = `status-pill ${repStatus.toLowerCase()}`;
    statusBtn.title = 'Click to cycle status (Pending → Ready → Delivered)';
    statusBtn.textContent = reportStatusLabel(repStatus);
    statusBtn.onclick = async () => {
      const nextSt = nextReportStatus(repStatus);
      const updatedValues = withReportStatus(rep.values || {}, nextSt);
      rep.values = updatedValues;
      const repInput = {
        patientName: rep.patientName || '', age: rep.age || '', sex: rep.sex || 'Male',
        referredBy: rep.referredBy || '', patientCode: rep.patientCode || '',
        receivedOn: rep.receivedOn || '', reportedOn: rep.reportedOn || '',
        values: updatedValues
      };
      if (state.user && state.activeLab && state.isOnline && !isLocalTempId(rep.id)) {
        try {
          await saveSyncedReport(state.user, state.activeLab, repInput, rep.id);
          renderReportsTab();
          showToast(`Status updated to ${reportStatusLabel(nextSt)}`);
          return;
        } catch (_) {
          // Fall back cleanly to offline queue below
        }
      }
      queueReportUpsert(repInput, rep.id, rep.labId || state.activeLab?.id || 'LOCAL');
      showToast(`Status set to ${reportStatusLabel(nextSt)} (queued for sync)`);
    };
    title.appendChild(statusBtn);

    if ((rep.abnormalCount || 0) > 0) {
      const f = document.createElement('span');
      f.className = 'flag-pill';
      f.textContent = `${rep.abnormalCount} Flagged`;
      title.appendChild(f);
    }

    if (repBill.isConfigured) {
      const bSpan = document.createElement('span');
      bSpan.className = `bill-badge ${repBill.dueAmount > 0 ? 'due' : ''}`;
      bSpan.textContent = repBill.dueAmount > 0
        ? `₹${repBill.paidAmount}/${repBill.netAmount} • Due ₹${repBill.dueAmount}`
        : `Paid ₹${repBill.paidAmount} (${repBill.paymentMode})`;
      title.appendChild(bSpan);
    }

    const meta = document.createElement('div');
    meta.style.fontSize = '12.5px';
    meta.style.color = 'var(--ink-muted)';
    const pNames = (rep.panels || []).map(pid => findPanelById(pid, state.profile)?.shortTitle || pid).join(', ');
    meta.textContent = `${rep.reportedOn || rep.reportDateIso} • ${rep.patientCode || '--'} • ${rep.age || '--'}Y/${rep.sex || 'M'} • ${displayDoctorName(rep.referredBy)} • ${pNames || 'Lab'}`;
    left.appendChild(title);
    left.appendChild(meta);

    const actions = document.createElement('div');
    actions.style.display = 'flex';
    actions.style.gap = '6px';
    actions.style.flexWrap = 'wrap';

    const buildRepInput = () => ({
      patientName: rep.patientName || '', age: rep.age || '', sex: rep.sex || 'Male',
      referredBy: rep.referredBy || '', patientCode: rep.patientCode || '',
      receivedOn: rep.receivedOn || '', reportedOn: rep.reportedOn || '', values: { ...(rep.values || {}) }
    });

    const openBtn = document.createElement('button');
    openBtn.className = 'btn btn-primary btn-sm';
    openBtn.textContent = 'Preview / Print PDF';
    openBtn.onclick = () => {
      const repInput = buildRepInput();
      $('full-preview-title').textContent = `${repInput.patientName} — A4 Report Preview`;
      state.previewReportInput = repInput;
      state.previewSavedReportId = rep.id;
      state.previewIsBill = false;
      state.previewNodeBuilder = () => buildPatientA4Sheet(repInput, state.profile);
      switchTab('preview');
    };

    const billBtn = document.createElement('button');
    billBtn.className = 'btn btn-tonal btn-sm';
    billBtn.textContent = 'Bill';
    billBtn.onclick = () => openBillReceiptPreview(buildRepInput(), rep.id);

    const waBtn = document.createElement('button');
    waBtn.className = 'btn btn-wa-summary btn-sm';
    waBtn.textContent = state.profile.reportInHindi ? 'WA सारांश' : 'WA Summary';
    waBtn.title = 'Send smart test & billing summary on WhatsApp';
    waBtn.onclick = () => openWhatsAppSummary(buildRepInput());

    const editBtn = document.createElement('button');
    editBtn.className = 'btn btn-outline btn-sm';
    editBtn.textContent = 'Edit';
    editBtn.onclick = () => {
      state.editingReportId = rep.id;
      state.input = {
        ...buildRepInput(),
        receivedOn: rep.receivedOn || todayDDMMYYYY(),
        reportedOn: rep.reportedOn || todayDDMMYYYY()
      };
      state.selectedPanel = (rep.panels && rep.panels[0]) || 'CBC';
      renderEntryForm();
      switchTab('entry');
    };

    const delBtn = document.createElement('button');
    delBtn.className = 'btn btn-danger btn-sm';
    delBtn.textContent = 'Delete';
    delBtn.onclick = async () => {
      if (!confirm(`Delete ${rep.patientName}'s report from register?`)) return;
      if (state.user && state.isOnline && !isLocalTempId(rep.id)) {
        try {
          await deleteSyncedReport(rep.id);
          showToast('Report deleted across all devices');
          return;
        } catch (_) {
          // Fall through to offline delete queue
        }
      }
      queueReportDelete(rep.id);
      showToast('Deleted locally (will sync deletion when online)');
    };

    actions.appendChild(openBtn);
    actions.appendChild(billBtn);
    actions.appendChild(waBtn);
    actions.appendChild(editBtn);
    actions.appendChild(delBtn);

    item.appendChild(left);
    item.appendChild(actions);
    list.appendChild(item);
  });
}

function openRegisterPreview(title, subtitle, reports, doctorSummaries, mode) {
  $('full-preview-title').textContent = title;
  state.previewReportInput = null;
  state.previewNodeBuilder = () => buildRegisterA4Sheet({ title, subtitle, reports, doctorSummaries, mode, profile: state.profile });
  switchTab('preview');
}

function openWhatsAppShare(targetInput) {
  const rep = targetInput || state.input;
  const phone = normalizeWhatsAppPhone(getPatientPhone(rep.values));
  const labName = (state.profile.labName || 'SERUM GROUP').trim();
  const ptName = (rep.patientName || 'Patient').trim();
  const ptCode = (rep.patientCode || '').trim();
  const panels = activePanelsFor(rep.values || {}, state.profile).map(pid => findPanelById(pid, state.profile)?.shortTitle || pid);
  const customCount = getCustomTests(rep.values || {}).length;
  if (customCount > 0) panels.push(`+${customCount} Custom`);
  const summary = panels.join(', ') || 'Pathology Report';
  const msg = `Namaste ${ptName}, aapki ${labName} Lab Report (${summary}${ptCode ? ` | Code: ${ptCode}` : ''}) ready hai. Kripya attached PDF report check karein.`;
  const url = phone
    ? `https://wa.me/${encodeURIComponent(phone)}?text=${encodeURIComponent(msg)}`
    : `https://wa.me/?text=${encodeURIComponent(msg)}`;
  window.open(url, '_blank', 'noopener,noreferrer');
  showToast(phone ? `Opening WhatsApp for +${phone} (attach saved PDF)` : 'Opening WhatsApp (select patient & attach saved PDF)');
}

function openWhatsAppSummary(targetInput, forceHindi = null) {
  const rep = targetInput || state.input;
  const hindi = forceHindi == null ? Boolean(state.profile.reportInHindi) : Boolean(forceHindi);
  const phone = normalizeWhatsAppPhone(getPatientPhone(rep.values));
  const msg = buildWhatsAppSummaryText(rep, state.profile, hindi);
  const url = phone
    ? `https://wa.me/${encodeURIComponent(phone)}?text=${encodeURIComponent(msg)}`
    : `https://wa.me/?text=${encodeURIComponent(msg)}`;
  window.open(url, '_blank', 'noopener,noreferrer');
  showToast(
    phone
      ? `WhatsApp ${hindi ? 'Hindi' : 'English'} Summary opened for +${phone}`
      : `WhatsApp ${hindi ? 'Hindi' : 'English'} Summary ready — choose patient`
  );
}

// Wire Event Handlers
document.querySelectorAll('.nav-btn').forEach(btn => {
  btn.onclick = () => switchTab(btn.dataset.tab);
});

const mediRxReloadBtn = $('btn-medirx-reload');
if (mediRxReloadBtn) {
  mediRxReloadBtn.onclick = () => {
    ensureMediRxLoaded(true);
    showToast('Reloading MediRx...');
  };
}

// LabTrack Pro Toolbar, Quick Import Modal & Cross-Tab/Origin Listeners
if ($('btn-labtrack-sync')) {
  $('btn-labtrack-sync').onclick = () => scanLabTrackNow(true);
}
if ($('btn-labtrack-autofill')) {
  $('btn-labtrack-autofill').onclick = () => {
    state.labTrackAutoFill = !state.labTrackAutoFill;
    renderLabTrackBadgeAndBar();
    showToast(state.labTrackAutoFill ? 'LabTrack Pro Auto-Fill ON' : 'LabTrack Pro Auto-Fill OFF (Manual tap)');
  };
}
if ($('btn-labtrack-reload')) {
  $('btn-labtrack-reload').onclick = () => {
    ensureLabTrackLoaded(true);
    showToast('Reloading LabTrack Pro...');
  };
}
if ($('btn-labtrack-import')) {
  $('btn-labtrack-import').onclick = () => {
    const m = $('modal-labtrack-import');
    if (m) {
      $('in-labtrack-import').value = '';
      m.classList.remove('hidden');
      setTimeout(() => $('in-labtrack-import')?.focus(), 40);
    }
  };
}
if ($('modal-labtrack-cancel')) {
  $('modal-labtrack-cancel').onclick = () => $('modal-labtrack-import')?.classList.add('hidden');
}
if ($('modal-labtrack-save')) {
  $('modal-labtrack-save').onclick = () => {
    const raw = ($('in-labtrack-import')?.value || '').trim();
    const parsed = extractPatientsFromPayload(raw, state.profile);
    if (parsed.length === 0) {
      showToast('Patient name not detected — paste JSON or "Name: ..." lines');
      return;
    }
    onLabTrackPatientsReceived(parsed, false, false, { source: 'manual' });
    applyLabTrackPatient(parsed[0], true);
    $('modal-labtrack-import')?.classList.add('hidden');
  };
}

// Strict-origin postMessage listener for LabTrack Pro
window.addEventListener('message', event => {
  if (event.origin !== LABTRACK_ALLOWED_ORIGIN) return;
  const data = event.data;
  if (!data || typeof data !== 'object') return;
  const parsed = extractPatientsFromPayload(data.patient || data.patients || data.payload || data, state.profile);
  if (parsed.length > 0) {
    onLabTrackPatientsReceived(parsed, true, false);
  }
});

// Same-origin storage listener (instant live sync when LabTrack Pro runs in another tab or iframe on rajeevr550.github.io)
let labTrackStorageSyncTimer = null;
window.addEventListener('storage', event => {
  if (isIgnoredLabTrackStorageKey(event.key)) return;
  if (labTrackStorageSyncTimer) clearTimeout(labTrackStorageSyncTimer);
  labTrackStorageSyncTimer = setTimeout(() => {
    scanLabTrackNow(false);
  }, 250);
});

function showAuthError(err) {
  if (!err) return;
  const elErr = $('auth-error');
  elErr.textContent = err?.code === 'auth/unauthorized-domain'
    ? `Add "${location.hostname}" in Firebase Console → Authentication → Settings → Authorized domains, or click "Continue Offline" below.`
    : (err?.message || 'Google Sign-In failed');
  elErr.classList.remove('hidden');
}

$('btn-google-signin').onclick = async () => {
  $('auth-error').classList.add('hidden');
  try {
    await signInWithGoogle();
  } catch (err) {
    showAuthError(err);
  }
};

const handleAuthLabCodeJoin = async () => {
  $('auth-error').classList.add('hidden');
  const code = sanitizeLabCode($('in-auth-lab-code').value);
  if (!code || code.length < 4) {
    showAuthError(new Error('Sahi Lab Sync Code dalein (jaise LAB-XXXXXX).'));
    return;
  }
  $('in-auth-lab-code').value = code;
  if (state.user) {
    try {
      await joinLabByCode(state.user.uid, state.user.displayName, code);
      showToast(`Joined Lab ${code}! Syncing reports...`);
    } catch (err) {
      showAuthError(err);
    }
    return;
  }
  savePendingLabCode(code);
  try {
    await signInWithGoogle();
  } catch (err) {
    showAuthError(err);
  }
};

$('btn-auth-join-code').onclick = handleAuthLabCodeJoin;
$('in-auth-lab-code').addEventListener('keydown', e => {
  if (e.key === 'Enter') handleAuthLabCodeJoin();
});
$('in-auth-lab-code').addEventListener('input', e => {
  e.target.value = e.target.value.toUpperCase();
});

// Pre-fill Lab Code if opened via ?lab=LAB-XXXXXX share link
(() => {
  const urlCode = sanitizeLabCode(new URLSearchParams(location.search).get('lab') || '');
  if (urlCode && urlCode.length >= 4) {
    $('in-auth-lab-code').value = urlCode;
    savePendingLabCode(urlCode);
    try {
      const cleanUrl = `${location.pathname}${location.hash}`;
      history.replaceState(null, '', cleanUrl);
    } catch (_) {}
  } else {
    const savedPending = readPendingLabCode();
    if (savedPending) $('in-auth-lab-code').value = savedPending;
  }
})();

$('btn-settings-signin').onclick = () => $('btn-google-signin').click();
$('btn-signout').onclick = async () => { clearSubscriptions(); await signOutAccount(); };

$('btn-offline-mode').onclick = () => {
  state.offlineMode = true;
  $('auth-screen').classList.add('hidden');
  $('app-shell').classList.remove('hidden');
  renderHeaderAndSettings();
  renderEntryForm();
};

const bindPatientField = (id, key) => {
  $(id).addEventListener('input', e => {
    state.input[key] = e.target.value;
    if (key === 'patientName') renderReturningPatientBanner();
    renderEntrySummaryAndLiveA4();
  });
};
bindPatientField('in-patient-name', 'patientName');
$('in-age').addEventListener('input', e => {
  state.input.age = e.target.value;
  updateRangeCategoryBadge();
  refreshNumericFieldStyles($('test-fields-container'));
  renderEntrySummaryAndLiveA4();
});
$('in-sex').addEventListener('change', e => {
  state.input.sex = e.target.value;
  updateRangeCategoryBadge();
  refreshNumericFieldStyles($('test-fields-container'));
  renderEntrySummaryAndLiveA4();
});
bindPatientField('in-patient-code', 'patientCode');
bindPatientField('in-referred-by', 'referredBy');
$('in-patient-phone').addEventListener('input', e => {
  state.input.values = withPatientPhone(state.input.values, e.target.value);
  renderReturningPatientBanner();
});
$('in-received-on').addEventListener('input', e => {
  state.input.receivedOn = e.target.value;
  if (/^\d{1,2}[/\-.]\d{1,2}[/\-.]\d{4}$/.test(e.target.value.trim())) {
    refreshAutoPatientCodeIfUntouched(e.target.value.trim());
  } else {
    renderEntrySummaryAndLiveA4();
  }
});
bindPatientField('in-reported-on', 'reportedOn');

// Report Status & Billing handlers
document.querySelectorAll('#status-chips-row [data-status]').forEach(btn => {
  btn.onclick = () => {
    state.input.values = withReportStatus(state.input.values, btn.dataset.status);
    syncBillingAndStatusToDom();
  };
});

const readBillingInputs = () => {
  const total = Math.max(0, parseInt($('in-bill-total').value, 10) || 0);
  const discount = Math.max(0, parseInt($('in-bill-discount').value, 10) || 0);
  const paid = Math.max(0, parseInt($('in-bill-paid').value, 10) || 0);
  const paymentMode = $('in-bill-mode').value || 'Cash';
  state.input.values = withBillingInfo(state.input.values, { totalAmount: total, discount, paidAmount: paid, paymentMode });
  syncBillingAndStatusToDom();
};
['in-bill-total', 'in-bill-discount', 'in-bill-paid'].forEach(id => $(id).addEventListener('input', readBillingInputs));
$('in-bill-mode').addEventListener('change', readBillingInputs);

$('btn-auto-rate').onclick = () => {
  const suggested = calculateSuggestedTotal(state.input.values, state.profile.panelRates, undefined, state.profile.testRates, state.profile);
  if (suggested <= 0) {
    showToast('Select a Lab Package or enter test values first');
    return;
  }
  const cur = getBillingInfo(state.input.values);
  const disc = Math.min(cur.discount, suggested);
  const net = Math.max(0, suggested - disc);
  state.input.values = withBillingInfo(state.input.values, {
    totalAmount: suggested,
    discount: disc,
    paidAmount: net,
    paymentMode: cur.paymentMode || 'Cash'
  });
  syncBillingAndStatusToDom();
  showToast(`Bill auto-calculated: ₹${suggested}`);
};
$('btn-edit-bill').onclick = () => openBillEditor({ ...state.input, values: { ...state.input.values } }, {
  savedReportId: state.editingReportId || null,
  returnToBillPreview: false
});
$('btn-entry-bill-pdf').onclick = () => openBillReceiptPreview({ ...state.input, values: { ...state.input.values } }, state.editingReportId || null);

const handleAddCustomTest = () => {
  const name = $('ct-name').value.trim();
  const result = $('ct-result').value.trim();
  if (!name || !result) {
    showToast('Enter Custom Test Name and Result first');
    return;
  }
  state.input.values = addCustomTest(state.input.values, {
    name,
    result,
    unit: $('ct-unit').value,
    normalRange: $('ct-range').value,
    manualFlag: $('ct-flag').value
  });
  $('ct-name').value = '';
  $('ct-result').value = '';
  $('ct-unit').value = '';
  $('ct-range').value = '';
  $('ct-flag').value = '';
  renderCustomTestsList();
  renderEntrySummaryAndLiveA4();
};
$('btn-add-custom-test').onclick = handleAddCustomTest;
['ct-name', 'ct-result', 'ct-unit', 'ct-range'].forEach(id => {
  $(id).addEventListener('keydown', e => { if (e.key === 'Enter') handleAddCustomTest(); });
});

$('in-remarks').addEventListener('input', e => {
  state.input.values = withRemarks(state.input.values, e.target.value);
  $('remarks-char-count').textContent = `${getRemarks(state.input.values).length} / 240`;
  renderEntrySummaryAndLiveA4();
});
document.querySelectorAll('#remarks-preset-strip .mini-chip').forEach(btn => {
  btn.onclick = () => {
    const preset = btn.dataset.remark || '';
    const existing = getRemarks(state.input.values);
    const next = existing.includes(preset) ? existing : (existing ? `${existing} ${preset}` : preset);
    state.input.values = withRemarks(state.input.values, next);
    const saved = getRemarks(state.input.values);
    $('in-remarks').value = saved;
    $('remarks-char-count').textContent = `${saved.length} / 240`;
    renderEntrySummaryAndLiveA4();
  };
});

$('in-test-search').addEventListener('input', e => {
  state.testSearchQuery = e.target.value;
  renderEntryForm();
});

$('chk-autocalc').onchange = e => { state.autoCalc = e.target.checked; };
$('btn-auto-code').onclick = () => {
  const code = computeNextCode(activeDateDisplay());
  state.input.patientCode = code;
  state.lastAutoCode = code;
  syncPatientInputsToDom();
  renderEntrySummaryAndLiveA4();
};

$('btn-load-sample').onclick = () => {
  const s = sampleForPanel(state.selectedPanel);
  const nextCode = state.input.patientCode || computeNextCode(activeDateDisplay());
  state.input = { ...freshInput(nextCode), ...s, patientCode: nextCode, values: { ...s.values } };
  state.editingReportId = null;
  renderEntryForm();
};

const resetToNewReport = () => {
  const today = todayDDMMYYYY();
  const nextCode = computeNextCode(today);
  state.lastAutoCode = nextCode;
  state.input = freshInput(nextCode);
  state.editingReportId = null;
  state.activeLabTrackPatientId = null;
  state.activeLabTrackPanels = [];
  state.activeLabTrackTestNames = [];
  renderEntryForm();
  switchTab('entry');
};
$('btn-clear-form').onclick = resetToNewReport;
$('btn-cancel-edit').onclick = resetToNewReport;
$('btn-new-report').onclick = resetToNewReport;

$('btn-save-preview').onclick = async () => {
  // Always switch to Preview FIRST immediately
  const activeDate = activeDateDisplay();
  if (!state.input.patientCode.trim()) {
    state.input.patientCode = computeNextCode(activeDate);
    state.lastAutoCode = state.input.patientCode;
    syncPatientInputsToDom();
  }
  const iso = ddMMyyyyToIso(activeDate);
  const usedMu = extractMuNumber(state.input.patientCode);
  if (usedMu > (state.localMuHighWaterByIso[iso] || 0)) {
    state.localMuHighWaterByIso[iso] = usedMu;
  }
  markActiveLabTrackCompleted();
  $('full-preview-title').textContent = `${state.input.patientName || 'Patient'} — A4 Report Preview`;
  const snapshot = { ...state.input, values: { ...state.input.values } };
  state.previewReportInput = snapshot;
  state.previewSavedReportId = state.editingReportId || null;
  state.previewIsBill = false;
  state.previewNodeBuilder = () => buildPatientA4Sheet(snapshot, state.profile);
  switchTab('preview');

  if (state.user && state.isOnline) {
    try {
      const lab = state.activeLab || await ensureWorkspaceReady(state.user, state.profile.labName);
      state.activeLab = lab;
      const existingCloudId = isLocalTempId(state.editingReportId) ? null : state.editingReportId;
      const docId = await saveSyncedReport(state.user, lab, snapshot, existingCloudId);
      state.editingReportId = docId;
      showToast('Saved & synced across all 3 devices!');
      return;
    } catch (err) {
      const queuedId = queueReportUpsert(snapshot, state.editingReportId, state.activeLab?.id || 'LOCAL');
      state.editingReportId = queuedId;
      showToast(`Saved offline (auto-sync queued): ${err?.message || 'Offline'}`);
      return;
    }
  }

  const savedLocalId = queueReportUpsert(snapshot, state.editingReportId, state.activeLab?.id || 'LOCAL');
  state.editingReportId = savedLocalId;
  showToast(
    state.user
      ? 'Saved offline — will auto-sync as soon as internet reconnects!'
      : 'Saved to Local Register — click Print / Save PDF or Sign in to sync!'
  );
};

function applyHeaderOffsetChange(nextOffsetMm) {
  const clamped = clampHeaderOffsetMm(nextOffsetMm);
  state.profile.headerOffsetMm = clamped;
  persistProfile();
  renderToggleButtons();

  // If manual inline report edits exist, adjust live CSS custom properties cleanly without discarding edits
  let updatedInPlace = false;
  [$('live-a4-container'), $('full-a4-container')].forEach(c => {
    if (c && c.dataset.hasManualEdits === 'true') {
      c.querySelectorAll('.a4-sheet').forEach(sh => {
        sh.style.setProperty('--a4-header-extra-mm', `${clamped}mm`);
        const hdr = sh.querySelector('.a4-header');
        if (hdr) hdr.classList.toggle('a4-header-compact', clamped <= -4);
      });
      updatedInPlace = true;
    }
  });
  if (!updatedInPlace || !state.editableReportMode) {
    renderEntrySummaryAndLiveA4();
    renderFullPreview();
  } else {
    fitVisibleA4Sheets();
  }
}

document.querySelectorAll('.header-size-dec').forEach(b => b.onclick = () => {
  applyHeaderOffsetChange(clampHeaderOffsetMm(state.profile.headerOffsetMm) - 2);
});
document.querySelectorAll('.header-size-inc').forEach(b => b.onclick = () => {
  applyHeaderOffsetChange(clampHeaderOffsetMm(state.profile.headerOffsetMm) + 2);
});

document.querySelectorAll('.toggle-editable-report-btn').forEach(b => b.onclick = () => {
  state.editableReportMode = !state.editableReportMode;
  renderToggleButtons();
  if (state.editableReportMode) {
    enableEditableReportDom($('live-a4-container'));
    enableEditableReportDom($('full-a4-container'));
    fitVisibleA4Sheets();
    showToast('Editable Report ON — Tap any field or test row on the A4 sheet to edit before print');
  } else {
    renderEntrySummaryAndLiveA4();
    renderFullPreview();
    showToast('Switched back to Standard View');
  }
});

document.querySelectorAll('.edit-sheet-add-row-btn').forEach(b => b.onclick = () => {
  const isFull = Boolean(b.closest('#tab-preview'));
  appendEditableBlankRowToActive(isFull ? $('full-a4-container') : $('live-a4-container'));
});

document.querySelectorAll('.edit-sheet-reset-btn').forEach(b => b.onclick = () => {
  const isFull = Boolean(b.closest('#tab-preview'));
  if (isFull) renderFullPreview();
  else renderEntrySummaryAndLiveA4();
  showToast('Report reset to latest form values');
});

document.querySelectorAll('.edit-sheet-print-btn').forEach(b => b.onclick = () => {
  const isFull = Boolean(b.closest('#tab-preview'));
  const targetContainer = isFull ? $('full-a4-container') : $('live-a4-container');
  printCurrentPreview(
    isFull ? null : () => buildPatientA4Sheet(state.input, state.profile),
    targetContainer
  );
});

document.querySelectorAll('.toggle-hindi-btn').forEach(b => b.onclick = () => {
  state.profile.reportInHindi = !state.profile.reportInHindi;
  persistProfile();
  renderToggleButtons();
  renderEntrySummaryAndLiveA4();
  renderFullPreview();
  renderReportsTab();
  showToast(state.profile.reportInHindi ? 'रिपोर्ट हिंदी में बदल गई (Hindi Mode)' : 'Report switched to English');
});
document.querySelectorAll('.toggle-header-btn').forEach(b => b.onclick = () => {
  state.profile.showHeader = !state.profile.showHeader; persistProfile(); renderToggleButtons(); renderEntrySummaryAndLiveA4(); renderFullPreview();
});
document.querySelectorAll('.toggle-footer-btn').forEach(b => b.onclick = () => {
  state.profile.showFooter = !state.profile.showFooter; persistProfile(); renderToggleButtons(); renderEntrySummaryAndLiveA4(); renderFullPreview();
});
document.querySelectorAll('.toggle-sign-btn').forEach(b => b.onclick = () => {
  state.profile.showSignature = !state.profile.showSignature; persistProfile(); renderToggleButtons(); renderEntrySummaryAndLiveA4(); renderFullPreview();
});

$('btn-quick-bill').onclick = () => openBillReceiptPreview({ ...state.input, values: { ...state.input.values } }, state.editingReportId || null);
$('btn-quick-edit-bill').onclick = () => openBillEditor({ ...state.input, values: { ...state.input.values } }, {
  savedReportId: state.editingReportId || null,
  returnToBillPreview: true
});
$('btn-full-bill').onclick = () => openBillReceiptPreview(
  state.previewReportInput || { ...state.input, values: { ...state.input.values } },
  state.previewSavedReportId || state.editingReportId || null
);
$('btn-full-edit-bill').onclick = () => openBillEditor(
  state.previewReportInput || { ...state.input, values: { ...state.input.values } },
  {
    savedReportId: state.previewSavedReportId || state.editingReportId || null,
    returnToBillPreview: true
  }
);
$('btn-quick-wa-summary').onclick = () => openWhatsAppSummary(state.input);
$('btn-full-wa-summary').onclick = () => openWhatsAppSummary(state.previewReportInput || state.input);
$('btn-quick-whatsapp').onclick = () => openWhatsAppShare(state.input);
$('btn-full-whatsapp').onclick = () => openWhatsAppShare(state.previewReportInput || state.input);
$('btn-quick-print').onclick = () => printCurrentPreview(() => buildPatientA4Sheet(state.input, state.profile), $('live-a4-container'));
$('btn-full-print').onclick = () => printCurrentPreview(null, $('full-a4-container'));
$('btn-back-entry').onclick = () => switchTab('entry');

// Bill Editor Modal Controller
function computeBillEditorLiveSummary() {
  const ctx = state.billEditorCtx;
  if (!ctx) return;
  const total = Math.max(0, parseInt($('be-total').value, 10) || 0);
  const disc = Math.min(Math.max(0, parseInt($('be-discount').value, 10) || 0), total);
  const net = Math.max(0, total - disc);
  const paid = Math.max(0, parseInt($('be-paid').value, 10) || 0);
  const due = Math.max(0, net - paid);
  const summaryEl = $('be-summary-live');
  if (summaryEl) {
    summaryEl.textContent = `Net Payable: ₹${net}  •  Paid: ₹${paid}  •  Due: ₹${due}`;
    const box = summaryEl.closest('.bill-editor-totals-box');
    if (box) {
      box.style.background = due > 0 ? 'var(--crimson-soft)' : 'var(--teal-soft)';
      box.style.borderColor = due > 0 ? 'rgba(198, 40, 40, 0.3)' : 'rgba(10, 117, 105, 0.25)';
      box.style.color = due > 0 ? 'var(--crimson)' : 'var(--teal)';
    }
  }
}

function syncTotalFromBillEditorItems(autoMatchPaidIfFull = false) {
  const ctx = state.billEditorCtx;
  if (!ctx) return;
  const prevTotal = Math.max(0, parseInt($('be-total').value, 10) || 0);
  const prevDisc = Math.min(Math.max(0, parseInt($('be-discount').value, 10) || 0), prevTotal);
  const prevNet = Math.max(0, prevTotal - prevDisc);
  const prevPaid = Math.max(0, parseInt($('be-paid').value, 10) || 0);
  const wasFullPaid = prevTotal > 0 && prevPaid === prevNet;

  const itemsSum = ctx.items.reduce((s, item) => s + (Math.max(0, parseInt(item.amount, 10) || 0)), 0);
  $('be-total').value = String(itemsSum);
  if (autoMatchPaidIfFull || wasFullPaid || !ctx.hadConfiguredBill) {
    const disc = Math.min(prevDisc, itemsSum);
    $('be-paid').value = String(Math.max(0, itemsSum - disc));
  }
  computeBillEditorLiveSummary();
}

function renderBillEditorItems() {
  const ctx = state.billEditorCtx;
  const container = $('bill-editor-items');
  if (!ctx || !container) return;
  container.replaceChildren();

  if (ctx.items.length === 0) {
    const empty = document.createElement('div');
    empty.style.cssText = 'font-size:12px; color:var(--ink-muted); text-align:center; padding:10px;';
    empty.textContent = 'No bill items yet — tap "+ Add Item" or "Reset from Tests".';
    container.appendChild(empty);
    return;
  }

  ctx.items.forEach((item, idx) => {
    const row = document.createElement('div');
    row.className = 'bill-editor-row';

    const titleInput = document.createElement('input');
    titleInput.className = 'input';
    titleInput.value = item.title || '';
    titleInput.placeholder = 'Test / Investigation / Charge';
    titleInput.maxLength = 80;
    titleInput.oninput = e => {
      ctx.items[idx].title = e.target.value;
    };

    const amtInput = document.createElement('input');
    amtInput.className = 'input bill-editor-amt';
    amtInput.type = 'number';
    amtInput.min = '0';
    amtInput.max = '99999';
    amtInput.value = String(item.amount ?? 0);
    amtInput.placeholder = '0';
    amtInput.oninput = e => {
      ctx.items[idx].amount = Math.max(0, parseInt(e.target.value, 10) || 0);
      syncTotalFromBillEditorItems(false);
    };

    const delBtn = document.createElement('button');
    delBtn.type = 'button';
    delBtn.className = 'bill-editor-del';
    delBtn.title = 'Remove item';
    delBtn.textContent = '✕';
    delBtn.onclick = () => {
      ctx.items.splice(idx, 1);
      renderBillEditorItems();
      syncTotalFromBillEditorItems(false);
    };

    row.appendChild(titleInput);
    row.appendChild(amtInput);
    row.appendChild(delBtn);
    container.appendChild(row);
  });
}

function openBillEditor(targetInput, opts = {}) {
  const rep = targetInput
    ? { ...targetInput, values: { ...(targetInput.values || {}) } }
    : { ...state.input, values: { ...state.input.values } };
  const rates = resolvePanelRates(state.profile.panelRates, state.profile);
  const existingCustom = getBillItems(rep.values);
  const initialItems = (existingCustom || buildBillLineItems(rep.values, rates, undefined, state.profile?.testRates, state.profile))
    .map(it => ({ title: String(it.title || ''), amount: Math.max(0, parseInt(it.amount, 10) || 0) }));
  const billing = getBillingInfo(rep.values);
  const billMeta = getBillMeta(rep.values);
  const itemsSum = initialItems.reduce((s, it) => s + it.amount, 0);
  const initialTotal = billing.totalAmount > 0 ? billing.totalAmount : itemsSum;
  const initialDisc = Math.min(billing.discount, initialTotal);
  const initialPaid = billing.isConfigured ? billing.paidAmount : Math.max(0, initialTotal - initialDisc);

  state.billEditorCtx = {
    rep,
    savedReportId: opts.savedReportId || null,
    returnToBillPreview: Boolean(opts.returnToBillPreview),
    hadConfiguredBill: billing.isConfigured,
    usedCustomItems: Boolean(existingCustom),
    items: initialItems
  };

  $('bill-editor-patient-sub').textContent = `${(rep.patientName || 'Patient').toUpperCase()} • ${rep.patientCode || '--'}`;
  $('be-receipt-no').value = billMeta.receiptNo || '';
  $('be-receipt-no').placeholder = rep.patientCode || 'Auto (Patient Code)';
  $('be-bill-date').value = billMeta.billDate || '';
  $('be-bill-date').placeholder = rep.reportedOn || rep.receivedOn || todayDDMMYYYY();
  $('be-total').value = String(initialTotal);
  $('be-discount').value = initialDisc > 0 ? String(initialDisc) : '';
  $('be-paid').value = String(initialPaid);
  $('be-mode').value = billing.paymentMode || 'Cash';
  $('be-note').value = billMeta.note || '';

  renderBillEditorItems();
  computeBillEditorLiveSummary();
  $('modal-bill-editor').classList.remove('hidden');
}

function closeBillEditor() {
  state.billEditorCtx = null;
  $('modal-bill-editor').classList.add('hidden');
}

async function applyAndSaveBillEditor(openPdfAfterSave) {
  const ctx = state.billEditorCtx;
  if (!ctx) return;

  const cleanItems = ctx.items
    .map(it => ({ title: String(it.title || '').trim(), amount: Math.max(0, parseInt(it.amount, 10) || 0) }))
    .filter(it => it.title.length > 0);
  const total = Math.max(0, parseInt($('be-total').value, 10) || 0);
  const discount = Math.min(Math.max(0, parseInt($('be-discount').value, 10) || 0), total);
  const paid = Math.max(0, parseInt($('be-paid').value, 10) || 0);
  const paymentMode = $('be-mode').value || 'Cash';
  const billMeta = {
    receiptNo: $('be-receipt-no').value.trim(),
    billDate: $('be-bill-date').value.trim(),
    note: $('be-note').value.trim()
  };

  let nextValues = { ...(ctx.rep.values || {}) };
  nextValues = withBillItems(nextValues, cleanItems.length > 0 ? cleanItems : null);
  nextValues = withBillMeta(nextValues, billMeta);
  nextValues = withBillingInfo(nextValues, { totalAmount: total, discount, paidAmount: paid, paymentMode });

  const updatedRep = { ...ctx.rep, values: nextValues };
  const isEditingCurrentEntry =
    !ctx.savedReportId ||
    ctx.savedReportId === state.editingReportId ||
    (!state.previewIsBill && state.activeTab === 'entry');

  if (isEditingCurrentEntry || !ctx.savedReportId) {
    state.input = { ...state.input, values: { ...nextValues } };
    syncBillingAndStatusToDom();
  }

  if (ctx.savedReportId) {
    const existingRep = getActiveLabReports().find(r => r.id === ctx.savedReportId);
    if (existingRep) {
      existingRep.values = { ...nextValues };
    }
    const cloudInput = {
      patientName: updatedRep.patientName || '',
      age: updatedRep.age || '',
      sex: updatedRep.sex || 'Male',
      referredBy: updatedRep.referredBy || '',
      patientCode: updatedRep.patientCode || '',
      receivedOn: updatedRep.receivedOn || '',
      reportedOn: updatedRep.reportedOn || '',
      values: { ...nextValues }
    };
    if (state.user && state.activeLab && state.isOnline && !isLocalTempId(ctx.savedReportId)) {
      saveSyncedReport(state.user, state.activeLab, cloudInput, ctx.savedReportId)
        .then(() => { renderReportsTab(); })
        .catch(() => { queueReportUpsert(cloudInput, ctx.savedReportId, state.activeLab?.id || 'LOCAL'); });
    } else {
      queueReportUpsert(cloudInput, ctx.savedReportId, state.activeLab?.id || 'LOCAL');
    }
    renderReportsTab();
  }

  const savedId = ctx.savedReportId;
  const shouldShowBill = openPdfAfterSave || (state.activeTab === 'preview' && state.previewIsBill);
  closeBillEditor();

  if (shouldShowBill) {
    openBillReceiptPreview(updatedRep, savedId);
  } else if (state.activeTab === 'preview') {
    state.previewReportInput = updatedRep;
    renderFullPreview();
  }
  showToast('Bill updated successfully!');
}

$('btn-bill-add-item').onclick = () => {
  if (!state.billEditorCtx) return;
  state.billEditorCtx.items.push({ title: '', amount: 0 });
  renderBillEditorItems();
  const rows = $('bill-editor-items').querySelectorAll('.bill-editor-row input');
  if (rows.length >= 2) rows[rows.length - 2].focus();
};

document.querySelectorAll('.bill-quick-add').forEach(btn => {
  btn.onclick = () => {
    if (!state.billEditorCtx) return;
    state.billEditorCtx.items.push({
      title: btn.dataset.title || 'Additional Charge',
      amount: parseInt(btn.dataset.amt, 10) || 0
    });
    renderBillEditorItems();
    syncTotalFromBillEditorItems(false);
  };
});

$('btn-bill-editor-reset').onclick = () => {
  const ctx = state.billEditorCtx;
  if (!ctx) return;
  const rates = resolvePanelRates(state.profile.panelRates, state.profile);
  const freshItems = buildAutoBillLineItems(ctx.rep.values, rates, undefined, state.profile?.testRates, state.profile);
  ctx.items = freshItems.map(it => ({ title: it.title, amount: it.amount }));
  renderBillEditorItems();
  syncTotalFromBillEditorItems(true);
  showToast('Bill items reset from active tests & rate list');
};

['be-total', 'be-discount', 'be-paid'].forEach(id => {
  $(id).addEventListener('input', computeBillEditorLiveSummary);
});
$('btn-be-full-paid').onclick = () => {
  const total = Math.max(0, parseInt($('be-total').value, 10) || 0);
  const disc = Math.min(Math.max(0, parseInt($('be-discount').value, 10) || 0), total);
  $('be-paid').value = String(Math.max(0, total - disc));
  computeBillEditorLiveSummary();
};
$('modal-bill-cancel').onclick = closeBillEditor;
$('modal-bill-save').onclick = () => applyAndSaveBillEditor(false);
$('modal-bill-save-pdf').onclick = () => applyAndSaveBillEditor(true);

// Reports filters
$('reports-search').oninput = e => { state.searchQuery = e.target.value; renderReportsTab(); };
$('mode-date-btn').onclick = () => { state.reportsMode = 'DATE_WISE'; renderReportsTab(); };
$('mode-doctor-btn').onclick = () => { state.reportsMode = 'DOCTOR_WISE'; renderReportsTab(); };
$('kpi-today-card').onclick = () => { state.datePreset = 'TODAY'; state.startDateIso = ''; state.endDateIso = ''; renderReportsTab(); };
$('kpi-cash-card').onclick = () => { state.datePreset = 'TODAY'; state.startDateIso = ''; state.endDateIso = ''; state.reportsMode = 'DATE_WISE'; renderReportsTab(); };
$('kpi-total-card').onclick = () => { state.datePreset = 'ALL'; state.startDateIso = ''; state.endDateIso = ''; renderReportsTab(); };
$('kpi-doctors-card').onclick = () => { state.reportsMode = 'DOCTOR_WISE'; renderReportsTab(); };
document.querySelectorAll('#date-presets .chip').forEach(chip => {
  chip.onclick = () => {
    state.datePreset = chip.dataset.preset;
    state.startDateIso = ''; state.endDateIso = '';
    $('filter-start-date').value = ''; $('filter-end-date').value = '';
    renderReportsTab();
  };
});
document.querySelectorAll('#status-filter-strip [data-status-filter]').forEach(btn => {
  btn.onclick = () => {
    state.statusFilter = btn.dataset.statusFilter || '';
    renderReportsTab();
  };
});
$('filter-start-date').onchange = e => { state.datePreset = 'ALL'; state.startDateIso = e.target.value; renderReportsTab(); };
$('filter-end-date').onchange = e => { state.datePreset = 'ALL'; state.endDateIso = e.target.value; renderReportsTab(); };
$('btn-clear-doctor-filter').onclick = () => { state.selectedDoctorKey = null; state.selectedDoctorName = null; renderReportsTab(); };
$('btn-export-selected-doc').onclick = () => {
  const f = getFilteredReports();
  openRegisterPreview(`DOCTOR-WISE REGISTER: ${(state.selectedDoctorName || '').toUpperCase()}`, `${f.length} Patients`, f, [], 'DOCTOR');
};
$('btn-export-monthly-referral').onclick = () => {
  const f = getFilteredReports();
  const docs = buildDoctorSummaries(f);
  if (docs.length === 0) {
    showToast('No reports in current date range for Referral Summary');
    return;
  }
  const presetLabel = {
    ALL: 'All Dates',
    TODAY: 'Today',
    YESTERDAY: 'Yesterday',
    LAST_7: 'Last 7 Days',
    THIS_MONTH: 'This Month',
    LAST_MONTH: 'Last Month'
  }[state.datePreset] || 'Selected Range';
  const subtitle = state.startDateIso || state.endDateIso
    ? `${state.startDateIso || '...'} to ${state.endDateIso || '...'} • ${docs.length} Doctors • ${f.length} Patients`
    : `${presetLabel} • ${docs.length} Doctors • ${f.length} Patients`;
  $('full-preview-title').textContent = 'Monthly Doctor Referral & Billing Summary';
  state.previewReportInput = null;
  state.previewNodeBuilder = () => buildMonthlyDoctorReferralA4Sheet({
    title: 'MONTHLY DOCTOR REFERRAL & BILLING SUMMARY',
    subtitle,
    doctorSummaries: docs,
    profile: state.profile
  });
  switchTab('preview');
};
$('btn-export-register').onclick = () => {
  const f = getFilteredReports();
  if (state.reportsMode === 'DOCTOR_WISE') {
    const docs = buildDoctorSummaries(f);
    openRegisterPreview('ALL DOCTORS SUMMARY REGISTER', `${docs.length} Doctors • ${f.length} Patients`, [], docs, 'ALL_DOCTORS');
  } else {
    openRegisterPreview('DATE-WISE LAB REGISTER', `${f.length} Patients`, f, [], 'DATE');
  }
};

// Settings actions
$('btn-copy-code').onclick = async () => {
  if (!state.activeLab?.id) return;
  await navigator.clipboard.writeText(state.activeLab.id);
  showToast(`Copied Lab Sync Code: ${state.activeLab.id}`);
};
$('btn-copy-link').onclick = async () => {
  if (!state.activeLab?.id) return;
  const link = `${location.origin}${location.pathname}?lab=${encodeURIComponent(state.activeLab.id)}`;
  await navigator.clipboard.writeText(link);
  showToast(`Copied Web Join Link for ${state.activeLab.id}`);
};
$('sync-status-pill').style.cursor = 'pointer';
$('sync-status-pill').title = 'Click to switch or join Lab Sync Code';
$('sync-status-pill').onclick = () => switchTab('settings');
$('btn-join-lab').onclick = async () => {
  const code = sanitizeLabCode($('in-join-code').value);
  if (!code || code.length < 4) return showToast('Valid Lab Sync Code dalein (e.g. LAB-XXXXXX)');
  if (!state.user) {
    savePendingLabCode(code);
    try {
      await signInWithGoogle();
    } catch (err) {
      showToast(err?.message || 'Sign in failed');
    }
    return;
  }
  try {
    const joined = await joinLabByCode(state.user.uid, state.user.displayName, code);
    $('in-join-code').value = '';
    showToast(`Joined Lab ${joined}! Syncing reports...`);
  } catch (err) {
    showToast(err.message || 'Could not join lab code');
  }
};
if ($('set-header-offset')) {
  $('set-header-offset').addEventListener('input', e => {
    applyHeaderOffsetChange(e.target.value);
  });
}
if ($('btn-reset-header-offset')) {
  $('btn-reset-header-offset').onclick = () => {
    applyHeaderOffsetChange(0);
    showToast('Header spacing reset to 0 mm');
  };
}

$('btn-save-settings').onclick = () => {
  state.profile.labName = $('set-lab-name').value.trim() || 'SERUM GROUP';
  state.profile.authLine = $('set-auth-line').value.trim();
  state.profile.centreSubtitle = $('set-subtitle').value.trim();
  state.profile.address = $('set-address').value.trim();
  state.profile.mobile = $('set-mobile').value.trim();
  state.profile.rightDoctorName = $('set-doc-right').value.trim();
  if ($('set-header-offset')) {
    state.profile.headerOffsetMm = clampHeaderOffsetMm($('set-header-offset').value);
  }
  persistProfile();
  renderHeaderAndSettings();
  renderEntrySummaryAndLiveA4();
  renderFullPreview();
  showToast('Lab header saved');
};
$('btn-reset-settings').onclick = () => {
  state.profile = { ...DEFAULT_LAB_PROFILE };
  persistProfile();
  renderHeaderAndSettings();
  renderEntrySummaryAndLiveA4();
  renderFullPreview();
  showToast('Reset to SERUM GROUP defaults');
};

// Logo & Signature Image Upload
$('in-logo-file').addEventListener('change', async e => {
  const file = e.target.files?.[0];
  if (!file) return;
  try {
    state.profile.logoDataUrl = await readResizedImageDataUrl(file, 360);
    persistProfile();
    renderBrandingAndRatesSettings();
    renderEntrySummaryAndLiveA4();
    renderFullPreview();
    showToast('Lab logo updated on PDF header');
  } catch (err) {
    showToast(err.message || 'Could not load logo image');
  }
  e.target.value = '';
});
$('btn-clear-logo').onclick = () => {
  state.profile.logoDataUrl = '';
  persistProfile();
  renderBrandingAndRatesSettings();
  renderEntrySummaryAndLiveA4();
  renderFullPreview();
  showToast('Lab logo removed');
};
$('in-sign-file').addEventListener('change', async e => {
  const file = e.target.files?.[0];
  if (!file) return;
  try {
    state.profile.signatureDataUrl = await readResizedImageDataUrl(file, 360);
    persistProfile();
    renderBrandingAndRatesSettings();
    renderEntrySummaryAndLiveA4();
    renderFullPreview();
    showToast('Doctor signature updated on PDF');
  } catch (err) {
    showToast(err.message || 'Could not load signature image');
  }
  e.target.value = '';
});
$('btn-clear-sign').onclick = () => {
  state.profile.signatureDataUrl = '';
  persistProfile();
  renderBrandingAndRatesSettings();
  renderEntrySummaryAndLiveA4();
  renderFullPreview();
  showToast('Doctor signature removed');
};

// Panel Rate List, Packages & Panels CRUD UI Handlers
$('in-rate-search').oninput = e => {
  state.rateSearchQuery = e.target.value;
  renderBrandingAndRatesSettings();
};

$('btn-save-rates').onclick = () => {
  const nextRates = { ...(state.profile.panelRates || {}) };
  document.querySelectorAll('#rates-grid input[data-rate-panel]').forEach(inp => {
    const pid = inp.dataset.ratePanel;
    const val = Math.max(0, Math.min(99999, parseInt(inp.value, 10) || 0));
    nextRates[pid] = val;
  });
  state.profile.panelRates = nextRates;
  persistProfile();
  renderPanelsMgmtList();
  syncBillingAndStatusToDom();
  showToast('Panel rates (₹) saved');
};
$('btn-reset-rates').onclick = () => {
  state.profile.panelRates = { ...DEFAULT_PANEL_RATES };
  persistProfile();
  renderBrandingAndRatesSettings();
  syncBillingAndStatusToDom();
  showToast('Panel rates reset to defaults');
};

$('btn-open-add-pkg').onclick = () => openPackageModal(null);
$('modal-pkg-cancel').onclick = closePackageModal;
$('modal-pkg-save').onclick = () => {
  const id = $('modal-pkg-id').value;
  const title = $('modal-pkg-name').value.trim();
  const subtitle = $('modal-pkg-subtitle').value.trim();
  const packageRate = parseInt($('modal-pkg-price').value, 10) || 500;
  const panels = [];
  document.querySelectorAll('#modal-pkg-panels-grid input[type="checkbox"]').forEach(chk => {
    if (chk.checked) panels.push(chk.value);
  });

  if (!title) {
    showToast('Please enter package name');
    return;
  }

  const pkgData = { title, subtitle, packageRate, panels: panels.length > 0 ? panels : ['CBC'] };
  if (id) {
    state.profile = updatePackage(state.profile, id, pkgData);
    showToast(`Package "${title}" updated`);
  } else {
    state.profile = addCustomPackage(state.profile, pkgData);
    showToast(`Package "${title}" added`);
  }
  persistProfile();
  renderBrandingAndRatesSettings();
  renderPackagesStrip();
  closePackageModal();
};

if ($('btn-open-add-panel')) $('btn-open-add-panel').onclick = () => openPanelModal(null);
if ($('btn-reset-panels')) {
  $('btn-reset-panels').onclick = () => {
    state.profile = restoreDefaultPanels(state.profile);
    persistProfile();
    renderBrandingAndRatesSettings();
    renderPanelStrip();
    renderPackagesStrip();
    renderEntryForm();
    renderFullPreview();
    showToast('Default panels restored');
  };
}
if ($('btn-modal-panel-add-test')) {
  $('btn-modal-panel-add-test').onclick = () => appendPanelTestModalRow({ label: '', unit: '', normal: '' });
}
if ($('modal-panel-cancel')) $('modal-panel-cancel').onclick = closePanelModal;
if ($('modal-panel-save')) {
  $('modal-panel-save').onclick = () => {
    const id = $('modal-panel-id').value.trim();
    const shortTitle = $('modal-panel-name').value.trim();
    if (!shortTitle) {
      showToast('Please enter panel name');
      return;
    }
    const rawHeading = $('modal-panel-heading').value.trim();
    const reportHeading = rawHeading || `**  REPORT  OF  ${shortTitle.toUpperCase()}`;
    const rate = Math.max(0, Math.min(99999, parseInt($('modal-panel-rate').value, 10) || 0));

    const isCustom = !id || id.startsWith('panel_custom_');
    const tests = [];
    if (isCustom) {
      document.querySelectorAll('#modal-panel-tests-list .panel-modal-test-row').forEach(row => {
        const label = row.querySelector('input[data-field="label"]')?.value.trim() || '';
        const unit = row.querySelector('input[data-field="unit"]')?.value.trim() || '';
        const normal = row.querySelector('input[data-field="normal"]')?.value.trim() || '';
        if (label) {
          tests.push({ id: row.dataset.testId || '', label, unit, normal });
        }
      });
    }

    const panelData = { shortTitle, reportHeading, rate, ...(isCustom ? { tests } : {}) };
    if (id) {
      state.profile = updatePanel(state.profile, id, panelData);
      showToast(`Panel "${shortTitle}" updated`);
    } else {
      state.profile = addCustomPanel(state.profile, panelData);
      const added = (state.profile.customPanels || []).slice(-1)[0];
      if (added) state.selectedPanel = added.id;
      showToast(`Panel "${shortTitle}" added`);
    }
    persistProfile();
    renderBrandingAndRatesSettings();
    renderPanelStrip();
    renderPackagesStrip();
    renderEntryForm();
    renderFullPreview();
    closePanelModal();
  };
}

// PWA Install Prompt & Service Worker Registration + Online/Offline Auto-Sync
let deferredInstallPrompt = null;
const isIosSafari = /iphone|ipad|ipod/i.test(navigator.userAgent || '') && !window.navigator.standalone;
const isStandaloneApp = Boolean(
  window.matchMedia?.('(display-mode: standalone)')?.matches || window.navigator.standalone
);

function updatePwaInstallButtons() {
  const canInstall = Boolean(deferredInstallPrompt) || (isIosSafari && !isStandaloneApp);
  document.querySelectorAll('.install-app-btn').forEach(btn => {
    btn.classList.toggle('hidden', !canInstall || isStandaloneApp);
  });
  const statusEl = $('pwa-install-status');
  if (statusEl) {
    if (isStandaloneApp) {
      statusEl.textContent = '✓ Installed as App (Works offline + auto-syncs online)';
    } else if (deferredInstallPrompt) {
      statusEl.textContent = 'Ready to install on Home Screen / Desktop for instant offline launch.';
    } else if (isIosSafari) {
      statusEl.textContent = 'iPhone/iPad: Tap Share (⬆️) → "Add to Home Screen" to install.';
    } else {
      statusEl.textContent = 'Offline shell caching active. Use browser menu → Install App if supported.';
    }
  }
}

document.querySelectorAll('.install-app-btn').forEach(btn => {
  btn.onclick = async () => {
    if (deferredInstallPrompt) {
      deferredInstallPrompt.prompt();
      try {
        const res = await deferredInstallPrompt.userChoice;
        if (res?.outcome === 'accepted') {
          showToast('Installing CBC Lab PDF app...');
        }
      } catch (_) {}
      deferredInstallPrompt = null;
      updatePwaInstallButtons();
    } else if (isIosSafari) {
      showToast('iPhone/iPad: Tap Share (⬆️) then choose "Add to Home Screen"');
    }
  };
});

window.addEventListener('beforeinstallprompt', e => {
  e.preventDefault();
  deferredInstallPrompt = e;
  updatePwaInstallButtons();
});

window.addEventListener('appinstalled', () => {
  deferredInstallPrompt = null;
  updatePwaInstallButtons();
  showToast('CBC Lab PDF installed on Home Screen!');
});

if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('./sw.js', { scope: './' }).catch(() => {});
  });
}

const syncNowAction = () => {
  if (!state.user) {
    switchTab('settings');
    showToast('Sign in with Google to sync your saved offline reports');
    return;
  }
  if (!state.isOnline) {
    showToast('Still offline — will auto-sync as soon as internet reconnects');
    return;
  }
  flushOfflineSyncQueue(true);
};
if ($('btn-sync-queue')) $('btn-sync-queue').onclick = syncNowAction;
if ($('btn-banner-sync-now')) $('btn-banner-sync-now').onclick = syncNowAction;

window.addEventListener('online', () => {
  state.isOnline = true;
  renderHeaderAndSettings();
  if (state.user && state.offlineQueue.length > 0) {
    showToast('Back online! Auto-syncing offline reports...');
    flushOfflineSyncQueue(true);
  } else {
    showToast('Internet connected');
  }
});

window.addEventListener('offline', () => {
  state.isOnline = false;
  renderHeaderAndSettings();
  showToast('Offline Mode — reports save locally & auto-sync when online');
});

updatePwaInstallButtons();

// Responsive mobile navigation & A4 auto-fit listeners
let resizeFitTimer = null;
function handleViewportResize() {
  syncResponsiveNavLabels();
  if (resizeFitTimer) clearTimeout(resizeFitTimer);
  resizeFitTimer = setTimeout(() => fitVisibleA4Sheets(), 60);
}
window.addEventListener('resize', handleViewportResize, { passive: true });
window.addEventListener('orientationchange', handleViewportResize, { passive: true });
syncResponsiveNavLabels();

// Boot auth state listener
checkRedirectSignInError().then(err => { if (err) showAuthError(err); });
if (window.location.origin === LABTRACK_ALLOWED_ORIGIN) {
  setTimeout(() => { scanLabTrackNow(false); }, 900);
}
subscribeAuth(user => {
  state.user = user;
  if (user) {
    state.offlineMode = false;
    $('auth-screen').classList.add('hidden');
    $('app-shell').classList.remove('hidden');
    syncResponsiveNavLabels();
    renderHeaderAndSettings();
    renderEntryForm();
    startCloudListeners(user);
  } else if (!state.offlineMode) {
    clearSubscriptions();
    state.allReports = [];
    state.userLabs = [];
    state.activeLab = null;
    $('auth-screen').classList.remove('hidden');
    $('app-shell').classList.add('hidden');
    updatePwaInstallButtons();
  }
});
