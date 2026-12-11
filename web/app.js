import {
  ALL_TESTS,
  DEFAULT_LAB_PROFILE,
  MAX_CUSTOM_TESTS,
  PANELS,
  WIDAL_ANTIGENS,
  WIDAL_DILUTIONS,
  activePanelsFor,
  addCustomTest,
  applyAutoCalculations,
  countAbnormalFlags,
  countEnteredTests,
  ddMMyyyyToIso,
  defaultMuPatientCode,
  displayDoctorName,
  evaluateTest,
  extractMuNumber,
  getCustomTests,
  getPatientPhone,
  getRemarks,
  nextMuPatientCode,
  normalizeDoctorName,
  normalizeWhatsAppPhone,
  patientCategoryLabel,
  removeCustomTest,
  resolveTestDefinition,
  sampleForPanel,
  todayDDMMYYYY,
  todayIso,
  toggleWidalCell,
  widalCellsFor,
  widalOverallResult,
  withPatientPhone,
  withRemarks
} from './catalog.js?v=20261211g';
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
} from './firebase-sync.js?v=20261211g';
import { buildPatientA4Sheet, buildRegisterA4Sheet } from './render-a4.js?v=20261211g';

const PROFILE_KEY = 'cbc_lab_web_profile_v1';
const PENDING_LAB_CODE_KEY = 'cbc_pending_lab_join_code_v1';

const state = {
  user: null,
  offlineMode: false,
  activeTab: 'entry',
  selectedPanel: 'CBC',
  autoCalc: true,
  editingReportId: null,
  activeLab: null,
  activeLabIdPref: null,
  userLabs: [],
  allReports: [],
  reportsMode: 'DATE_WISE',
  datePreset: 'ALL',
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
  previewNodeBuilder: null,
  previewReportInput: null,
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
      refreshAutoPatientCodeIfUntouched();
      updateDoctorSuggestions();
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

function switchTab(tab) {
  state.activeTab = tab;
  ['entry', 'reports', 'preview', 'settings'].forEach(t => {
    $(`tab-${t}`).classList.toggle('hidden', t !== tab);
  });
  document.querySelectorAll('.nav-btn').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.tab === tab);
  });
  if (tab === 'reports') renderReportsTab();
  if (tab === 'preview') renderFullPreview();
  if (tab === 'settings') renderHeaderAndSettings();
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
}

function renderHeaderAndSettings() {
  $('topbar-lab-name').textContent = state.profile.labName;
  $('topbar-lab-sub').textContent = state.profile.centreSubtitle || 'Desktop Pathology Workstation';
  const pill = $('sync-status-pill');
  const pillText = $('sync-status-text');
  if (state.user) {
    pill.classList.remove('offline');
    pillText.textContent = state.activeLab ? `Live • ${state.activeLab.id}` : 'Live Sync';
  } else {
    pill.classList.add('offline');
    pillText.textContent = 'Local Mode';
  }

  const badge = $('nav-reports-badge');
  const activeReports = getActiveLabReports();
  badge.textContent = activeReports.length > 99 ? '99+' : String(activeReports.length);
  badge.classList.toggle('hidden', activeReports.length === 0);

  $('account-info').textContent = state.user
    ? `Signed in as ${state.user.displayName || 'Lab User'} (${state.user.email || ''})`
    : 'Currently in Local Desktop Print Mode. Sign in with Google to sync with your 3 Android devices.';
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
  renderToggleButtons();
}

function renderPanelStrip() {
  const strip = $('panel-strip');
  strip.replaceChildren();
  PANELS.forEach(p => {
    const count = ALL_TESTS.filter(t => t.panelId === p.id && (state.input.values[t.id] || '').trim()).length;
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
}

function updateValue(id, rawVal) {
  const nextVals = { ...state.input.values };
  if ((rawVal || '').trim() === '') delete nextVals[id];
  else nextVals[id] = rawVal;
  state.input.values = state.autoCalc ? applyAutoCalculations(nextVals, id) : nextVals;
  renderPanelStrip();
  renderEntrySummaryAndLiveA4();
}

function renderEntryForm() {
  syncPatientInputsToDom();
  renderPanelStrip();

  const container = $('test-fields-container');
  container.replaceChildren();

  const q = (state.testSearchQuery || '').trim().toLowerCase();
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
    container.appendChild(tbl);
  } else {
    const tests = q
      ? ALL_TESTS.filter(t => {
          const panelTitle = (PANELS.find(p => p.id === t.panelId)?.shortTitle || '').toLowerCase();
          return t.label.toLowerCase().includes(q) || t.id.toLowerCase().includes(q) || (t.group || '').toLowerCase().includes(q) || panelTitle.includes(q);
        })
      : ALL_TESTS.filter(t => t.panelId === state.selectedPanel);
    if (q && tests.length === 0) {
      const emptyMsg = document.createElement('div');
      emptyMsg.style.padding = '16px';
      emptyMsg.style.color = 'var(--ink-muted)';
      emptyMsg.textContent = `No tests found for "${state.testSearchQuery}". Try SGPT, SGOT, CBC, Vitamin D, HbA1c, Iron, Urine, or Stool.`;
      container.appendChild(emptyMsg);
    }
    let lastGroup = null;
    tests.forEach(def => {
      const groupHeading = q
        ? (PANELS.find(p => p.id === def.panelId)?.shortTitle || def.panelId).toUpperCase()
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
    const def = ALL_TESTS.find(t => t.id === id);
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
  const panels = activePanelsFor(state.input.values);
  const count = countEnteredTests(state.input.values);
  const flags = countAbnormalFlags(state.input.values, state.input.sex, state.input.age);
  $('entry-summary').textContent = count === 0
    ? 'Enter values to build PDF'
    : panels.length === 0
      ? `${count} custom test${count === 1 ? '' : 's'}${flags > 0 ? ` • ${flags} flagged` : ''}`
      : `${count} test${count === 1 ? '' : 's'} (${panels.length} panel${panels.length === 1 ? '' : 's'})${flags > 0 ? ` • ${flags} flagged` : ''}`;

  const live = $('live-a4-container');
  live.replaceChildren(buildPatientA4Sheet(state.input, state.profile));
}

function renderFullPreview() {
  const builder = state.previewNodeBuilder || (() => buildPatientA4Sheet(state.input, state.profile));
  const full = $('full-a4-container');
  full.replaceChildren(builder());
}

function printCurrentPreview(builderFn) {
  const stage = $('print-stage');
  const build = builderFn || state.previewNodeBuilder || (() => buildPatientA4Sheet(state.input, state.profile));
  stage.replaceChildren(build());
  window.print();
}

function getActiveLabReports() {
  if (!state.activeLab) return state.allReports;
  return state.allReports.filter(r => r.labId === state.activeLab.id);
}

function getFilteredReports() {
  const base = getActiveLabReports();
  const today = todayIso();
  const yDate = new Date(); yDate.setDate(yDate.getDate() - 1);
  const yesterday = yDate.toISOString().slice(0, 10);
  const wDate = new Date(); wDate.setDate(wDate.getDate() - 6);
  const last7 = wDate.toISOString().slice(0, 10);
  const q = state.searchQuery.trim().toLowerCase();

  return base.filter(r => {
    const iso = r.reportDateIso || '';
    if (state.datePreset === 'TODAY' && iso !== today) return false;
    if (state.datePreset === 'YESTERDAY' && iso !== yesterday) return false;
    if (state.datePreset === 'LAST_7' && iso < last7) return false;
    if (state.startDateIso && iso < state.startDateIso) return false;
    if (state.endDateIso && iso > state.endDateIso) return false;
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
      map.set(key, { key, doctorDisplayName: displayDoctorName(r.referredBy), count: 0, latestDate: r.reportedOn || r.reportDateIso || '--', reports: [] });
    }
    const entry = map.get(key);
    entry.count++;
    entry.reports.push(r);
  });
  return Array.from(map.values()).sort((a, b) => b.count - a.count);
}

function renderReportsTab() {
  const activeReports = getActiveLabReports();
  const today = todayIso();
  const filtered = getFilteredReports();
  const doctors = buildDoctorSummaries(filtered);

  $('kpi-today').textContent = String(activeReports.filter(r => r.reportDateIso === today).length);
  $('kpi-total').textContent = String(activeReports.length);
  $('kpi-doctors').textContent = String(buildDoctorSummaries(activeReports).length);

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
    empty.textContent = state.user ? 'No reports found for this filter.' : 'Sign in with Google from Lab Setup to view synced reports across all devices.';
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
      sub.textContent = `${docSum.count} patient${docSum.count === 1 ? '' : 's'} • Latest: ${docSum.latestDate}`;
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

    const left = document.createElement('div');
    const title = document.createElement('div');
    title.style.fontWeight = '800';
    title.textContent = `${(rep.patientName || '').toUpperCase()}`;
    if ((rep.abnormalCount || 0) > 0) {
      const f = document.createElement('span');
      f.className = 'flag-pill';
      f.textContent = `${rep.abnormalCount} Flagged`;
      title.appendChild(f);
    }
    const meta = document.createElement('div');
    meta.style.fontSize = '12.5px';
    meta.style.color = 'var(--ink-muted)';
    const pNames = (rep.panels || []).map(pid => PANELS.find(p => p.id === pid)?.shortTitle || pid).join(', ');
    meta.textContent = `${rep.reportedOn || rep.reportDateIso} • ${rep.patientCode || '--'} • ${rep.age || '--'}Y/${rep.sex || 'M'} • ${displayDoctorName(rep.referredBy)} • ${pNames || 'Lab'}`;
    left.appendChild(title);
    left.appendChild(meta);

    const actions = document.createElement('div');
    actions.style.display = 'flex';
    actions.style.gap = '8px';

    const openBtn = document.createElement('button');
    openBtn.className = 'btn btn-primary btn-sm';
    openBtn.textContent = 'Preview / Print PDF';
    openBtn.onclick = () => {
      const repInput = {
        patientName: rep.patientName || '', age: rep.age || '', sex: rep.sex || 'Male',
        referredBy: rep.referredBy || '', patientCode: rep.patientCode || '',
        receivedOn: rep.receivedOn || '', reportedOn: rep.reportedOn || '', values: rep.values || {}
      };
      $('full-preview-title').textContent = `${repInput.patientName} — A4 Report Preview`;
      state.previewReportInput = repInput;
      state.previewNodeBuilder = () => buildPatientA4Sheet(repInput, state.profile);
      switchTab('preview');
    };

    const editBtn = document.createElement('button');
    editBtn.className = 'btn btn-outline btn-sm';
    editBtn.textContent = 'Edit';
    editBtn.onclick = () => {
      state.editingReportId = rep.id;
      state.input = {
        patientName: rep.patientName || '', age: rep.age || '', sex: rep.sex || 'Male',
        referredBy: rep.referredBy || '', patientCode: rep.patientCode || '',
        receivedOn: rep.receivedOn || todayDDMMYYYY(), reportedOn: rep.reportedOn || todayDDMMYYYY(),
        values: { ...(rep.values || {}) }
      };
      state.selectedPanel = (rep.panels && rep.panels[0]) || 'CBC';
      renderEntryForm();
      switchTab('entry');
    };

    const delBtn = document.createElement('button');
    delBtn.className = 'btn btn-danger btn-sm';
    delBtn.textContent = 'Delete';
    delBtn.onclick = async () => {
      if (!confirm(`Delete ${rep.patientName}'s report from all devices?`)) return;
      await deleteSyncedReport(rep.id);
      showToast('Report deleted across all devices');
    };

    actions.appendChild(openBtn);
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
  const panels = activePanelsFor(rep.values || {}).map(pid => PANELS.find(p => p.id === pid)?.shortTitle || pid);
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

// Wire Event Handlers
document.querySelectorAll('.nav-btn').forEach(btn => {
  btn.onclick = () => switchTab(btn.dataset.tab);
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
  $('full-preview-title').textContent = `${state.input.patientName || 'Patient'} — A4 Report Preview`;
  const snapshot = { ...state.input, values: { ...state.input.values } };
  state.previewReportInput = snapshot;
  state.previewNodeBuilder = () => buildPatientA4Sheet(snapshot, state.profile);
  switchTab('preview');

  if (state.user) {
    try {
      const lab = state.activeLab || await ensureWorkspaceReady(state.user, state.profile.labName);
      state.activeLab = lab;
      const docId = await saveSyncedReport(state.user, lab, snapshot, state.editingReportId);
      state.editingReportId = docId;
      showToast('Saved & synced across all 3 devices!');
    } catch (err) {
      showToast(`Preview ready (cloud sync error: ${err.message})`);
    }
  } else {
    showToast('A4 Preview ready — click Print / Save PDF');
  }
};

document.querySelectorAll('.toggle-header-btn').forEach(b => b.onclick = () => {
  state.profile.showHeader = !state.profile.showHeader; persistProfile(); renderToggleButtons(); renderEntrySummaryAndLiveA4(); renderFullPreview();
});
document.querySelectorAll('.toggle-footer-btn').forEach(b => b.onclick = () => {
  state.profile.showFooter = !state.profile.showFooter; persistProfile(); renderToggleButtons(); renderEntrySummaryAndLiveA4(); renderFullPreview();
});
document.querySelectorAll('.toggle-sign-btn').forEach(b => b.onclick = () => {
  state.profile.showSignature = !state.profile.showSignature; persistProfile(); renderToggleButtons(); renderEntrySummaryAndLiveA4(); renderFullPreview();
});

$('btn-quick-whatsapp').onclick = () => openWhatsAppShare(state.input);
$('btn-full-whatsapp').onclick = () => openWhatsAppShare(state.previewReportInput || state.input);
$('btn-quick-print').onclick = () => printCurrentPreview(() => buildPatientA4Sheet(state.input, state.profile));
$('btn-full-print').onclick = () => printCurrentPreview();
$('btn-back-entry').onclick = () => switchTab('entry');

// Reports filters
$('reports-search').oninput = e => { state.searchQuery = e.target.value; renderReportsTab(); };
$('mode-date-btn').onclick = () => { state.reportsMode = 'DATE_WISE'; renderReportsTab(); };
$('mode-doctor-btn').onclick = () => { state.reportsMode = 'DOCTOR_WISE'; renderReportsTab(); };
$('kpi-today-card').onclick = () => { state.datePreset = 'TODAY'; state.startDateIso = ''; state.endDateIso = ''; renderReportsTab(); };
$('kpi-total-card').onclick = () => { state.datePreset = 'ALL'; state.startDateIso = ''; state.endDateIso = ''; renderReportsTab(); };
$('kpi-doctors-card').onclick = () => { state.reportsMode = 'DOCTOR_WISE'; renderReportsTab(); };
document.querySelectorAll('#date-presets .chip').forEach(chip => {
  chip.onclick = () => {
    state.datePreset = chip.dataset.preset;
    state.startDateIso = ''; state.endDateIso = '';
    $('filter-start-date').value = ''; $('filter-end-date').value = '';
    document.querySelectorAll('#date-presets .chip').forEach(c => c.classList.toggle('active', c === chip));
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
$('btn-save-settings').onclick = () => {
  state.profile.labName = $('set-lab-name').value.trim() || 'SERUM GROUP';
  state.profile.authLine = $('set-auth-line').value.trim();
  state.profile.centreSubtitle = $('set-subtitle').value.trim();
  state.profile.address = $('set-address').value.trim();
  state.profile.mobile = $('set-mobile').value.trim();
  state.profile.rightDoctorName = $('set-doc-right').value.trim();
  persistProfile();
  renderHeaderAndSettings();
  renderEntrySummaryAndLiveA4();
  showToast('Lab header saved');
};
$('btn-reset-settings').onclick = () => {
  state.profile = { ...DEFAULT_LAB_PROFILE };
  persistProfile();
  renderHeaderAndSettings();
  renderEntrySummaryAndLiveA4();
  showToast('Reset to SERUM GROUP defaults');
};

// Boot auth state listener
checkRedirectSignInError().then(err => { if (err) showAuthError(err); });
subscribeAuth(user => {
  state.user = user;
  if (user) {
    state.offlineMode = false;
    $('auth-screen').classList.add('hidden');
    $('app-shell').classList.remove('hidden');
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
  }
});
