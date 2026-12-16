import {
  WIDAL_ANTIGENS,
  WIDAL_DILUTIONS,
  activePanelsFor,
  buildBillLineItems,
  clampHeaderOffsetMm,
  displayDoctorName,
  evaluateTest,
  findPanelById,
  getAllTests,
  getBillMeta,
  getBillingInfo,
  getCustomTests,
  getPatientPhone,
  getRemarks,
  getRowEdits,
  resolvePanelRates,
  resolveTestDefinition,
  widalCellsFor,
  widalOverallResult
} from './catalog.js?v=20261216d';
import {
  CS_COLONY,
  CS_INCUBATION,
  CS_INTERPRETATION,
  CS_METHOD,
  CS_ORGANISM,
  CS_RESULT,
  CS_SPECIMEN,
  HISTO_ADVICE,
  HISTO_CLINICAL,
  HISTO_GROSS,
  HISTO_IMPRESSION,
  HISTO_MICROSCOPY,
  HISTO_SPECIMEN,
  HISTO_TYPE,
  SEMEN_IMPRESSION,
  WIDAL_IMPRESSION,
  WIDAL_METHOD,
  defaultCultureRemarks,
  isCultureGrowth,
  selectedAntibiotics
} from './clinical-templates.js?v=20261216d';
import {
  ageSexHi,
  collectionNoteHi,
  customPanelHeadingHi,
  disclaimerHi,
  footerTaglineHi,
  groupHeadingHi,
  normalRangeHi,
  panelHeadingHi,
  paymentModeHi,
  remarksTextHi,
  resultTextHi,
  technicianLabelHi,
  testLabelHi,
  widalAntigenHi
} from './hindi-report.js?v=20261216d';
import { buildQrSvg } from './qr-code.js?v=20261216d';

// Calibrated A4 body budget (mm) after reserving header, patient box, signature, footer & page meta
const HEADING_MM = 8.0;
const THEAD_MM = 5.3;
const GROUP_MM = 5.7;
const TABLE_GAP_MM = 1.2;
const WIDAL_BLOCK_MM = 48.0;
const END_QR_MM = 21.0;

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined && text !== null) node.textContent = String(text);
  return node;
}

function isSafeImageDataUrl(url) {
  return typeof url === 'string' && /^data:image\/(png|jpeg|jpg|webp);base64,/i.test(url);
}

function applyHeaderSpacing(sheet, profile) {
  const offsetMm = clampHeaderOffsetMm(profile?.headerOffsetMm);
  sheet.style.setProperty('--a4-header-extra-mm', `${offsetMm}mm`);
}

function buildHeader(profile) {
  const offsetMm = clampHeaderOffsetMm(profile?.headerOffsetMm);
  const classes = ['a4-header'];
  if (!profile.showHeader) classes.push('a4-slot-hidden');
  if (offsetMm <= -4) classes.push('a4-header-compact');
  const header = el('div', classes.join(' '));
  if (!profile.showHeader) header.setAttribute('aria-hidden', 'true');

  const leftWrap = el('div', 'a4-header-left');
  if (isSafeImageDataUrl(profile.logoDataUrl)) {
    const img = document.createElement('img');
    img.className = 'a4-logo-img';
    img.src = profile.logoDataUrl;
    img.alt = `${profile.labName || 'Lab'} Logo`;
    leftWrap.appendChild(img);
  }

  const left = el('div');
  left.appendChild(el('div', 'a4-lab-name', profile.labName || '\u00A0'));
  if (profile.authLine) left.appendChild(el('div', 'a4-auth-line', profile.authLine));
  if (profile.centreSubtitle) left.appendChild(el('div', 'a4-ribbon', profile.centreSubtitle));
  leftWrap.appendChild(left);

  const right = el('div', 'a4-contact');
  if (profile.address) right.appendChild(el('div', '', profile.address));
  if (profile.mobile) right.appendChild(el('div', '', profile.mobile));

  header.appendChild(leftWrap);
  header.appendChild(right);
  return header;
}

function buildFooterAndSign(profile, pageInfo = null) {
  const hi = Boolean(profile.reportInHindi);
  const wrap = el('div', 'a4-bottom-slots');

  const signRow = el('div', profile.showSignature ? 'a4-sign-row' : 'a4-sign-row a4-slot-hidden');
  if (!profile.showSignature) signRow.setAttribute('aria-hidden', 'true');

  const c1 = el('div');
  c1.appendChild(el('div', '', collectionNoteHi(profile.collectionNote, hi) || '\u00A0'));
  signRow.appendChild(c1);

  const c2 = el('div');
  c2.appendChild(el('div', '', technicianLabelHi(profile.technicianLabel, hi) || '\u00A0'));
  signRow.appendChild(c2);

  const c3 = el('div');
  if (isSafeImageDataUrl(profile.signatureDataUrl)) {
    const sigImg = document.createElement('img');
    sigImg.className = 'a4-sign-img';
    sigImg.src = profile.signatureDataUrl;
    sigImg.alt = 'Authorized Doctor Signature';
    c3.appendChild(sigImg);
  }
  c3.appendChild(el('div', 'a4-val-bold', profile.rightDoctorName || '\u00A0'));
  c3.appendChild(el('div', '', profile.rightDoctorQualification || '\u00A0'));
  c3.appendChild(el('div', '', profile.rightDoctorReg || '\u00A0'));
  signRow.appendChild(c3);

  wrap.appendChild(signRow);

  const footer = el('div', profile.showFooter ? 'a4-footer-bar' : 'a4-footer-bar a4-slot-hidden');
  if (!profile.showFooter) footer.setAttribute('aria-hidden', 'true');
  footer.appendChild(el('div', '', disclaimerHi(profile.disclaimer, hi) || '\u00A0'));
  const badge = el('div', 'a4-val-bold', `${profile.footerBadge || ''} • ${footerTaglineHi(profile.footerTagline, hi) || ''}`);
  badge.style.whiteSpace = 'nowrap';
  footer.appendChild(badge);
  wrap.appendChild(footer);

  if (pageInfo && pageInfo.totalPages > 1) {
    const label = pageInfo.isFinalPage
      ? (hi
          ? `पृष्ठ ${pageInfo.pageNum} / ${pageInfo.totalPages}`
          : `Page ${pageInfo.pageNum} of ${pageInfo.totalPages}`)
      : (hi
          ? `अगले पृष्ठ पर जारी...  •  पृष्ठ ${pageInfo.pageNum} / ${pageInfo.totalPages}`
          : `Continued on next page...  •  Page ${pageInfo.pageNum} of ${pageInfo.totalPages}`);
    wrap.appendChild(el('div', 'a4-page-meta', label));
  }

  return wrap;
}

function buildPatientBox(input, hi) {
  const pBox = el('div', 'a4-patient-box');
  const rawRef = (input.referredBy || '').trim();
  const refDisplay = !rawRef
    ? (hi ? 'स्वयं' : 'Self')
    : (hi && rawRef.toLowerCase() === 'self' ? 'स्वयं' : rawRef);
  const rows = [
    [hi ? 'मरीज का नाम :-' : 'Patient Name:-', (input.patientName || (hi ? 'मरीज' : 'UNNAMED PATIENT')).toUpperCase()],
    [hi ? 'मरीज कोड :-' : 'Patient Code :-', input.patientCode || '--'],
    [hi ? 'उम्र / लिंग :-' : 'Age / Sex :-', ageSexHi(input.age, input.sex, hi)],
    [hi ? 'नमूना प्राप्ति :-' : 'Received On :-', input.receivedOn || '--'],
    [hi ? 'रेफर डॉक्टर :-' : 'Referred by :-', refDisplay],
    [hi ? 'रिपोर्ट तिथि :-' : 'Reported On :-', input.reportedOn || '--']
  ];
  rows.forEach(([label, val]) => {
    const r = el('div', 'a4-patient-row');
    r.appendChild(el('span', '', label));
    r.appendChild(el('strong', '', val));
    pBox.appendChild(r);
  });
  return pBox;
}

function buildQrPayload(input, profile, panels, customCount) {
  const lab = (profile.labName || 'LAB').trim().slice(0, 20);
  const code = (input.patientCode || 'N/A').trim().slice(0, 20);
  const name = (input.patientName || 'PATIENT').trim().toUpperCase().slice(0, 24);
  const dt = (input.reportedOn || input.receivedOn || '').trim().slice(0, 12);
  const tags = panels.map(pid => findPanelById(pid, profile)?.shortTitle || pid);
  if (customCount > 0) tags.push(`+${customCount} Custom`);
  const summary = tags.join(',').slice(0, 24) || 'LAB';
  return `LAB:${lab}|ID:${code}|PT:${name}|DT:${dt}|${summary}`.slice(0, 102);
}

function estimateRowHeightMm(label, normal, hi) {
  const base = hi ? 5.45 : 5.35;
  const labelLines = Math.max(1, Math.ceil(String(label || '').length / (hi ? 32 : 34)));
  const normalLines = Math.max(1, Math.ceil(String(normal || '').length / (hi ? 26 : 30)));
  const extraLines = Math.max(labelLines, normalLines) - 1;
  return base + extraLines * 4.0;
}

function estimateRemarksHeightMm(remarks, hi) {
  if (!remarks) return 0;
  const lines = Math.max(1, Math.ceil(String(remarks).length / (hi ? 70 : 88)));
  return 6.5 + lines * 4.0;
}

function continuationHeading(baseHeading, hi) {
  const suffix = hi ? ' (क्रमशः)' : ' (Contd.)';
  return baseHeading.includes(suffix) ? baseHeading : `${baseHeading}${suffix}`;
}

function buildReportBlocks(input, panels, customTests, hi, profile = null) {
  const values = input.values || {};
  const rowEdits = getRowEdits(values);
  const allTests = getAllTests(profile);
  const blocks = [];
  const defaultCols = hi
    ? ['जांच का नाम', 'परिणाम', 'इकाई', 'सामान्य सीमा']
    : ['INVESTIGATION', 'RESULT', 'UNITS', 'NORMAL RANGE'];

  panels.forEach(panelId => {
    const panelMeta = findPanelById(panelId, profile);
    if (!panelMeta) return;
    const heading = panelHeadingHi(panelId, panelMeta.reportHeading, hi);

    if (panelId === 'CULTURE_SENSITIVITY') {
      const specimen = String(values[CS_SPECIMEN] || 'Urine (Mid-Stream)').trim();
      const result = String(values[CS_RESULT] || '').trim() || (isCultureGrowth(values) ? 'Significant Growth' : 'No Growth');
      const organism = String(values[CS_ORGANISM] || '').trim();
      const colony = String(values[CS_COLONY] || '').trim();
      const incubation = String(values[CS_INCUBATION] || '48 hours at 37°C (Aerobic)').trim();
      const method = String(values[CS_METHOD] || '').trim();
      const interpretation = String(values[CS_INTERPRETATION] || '').trim() ||
        (isCultureGrowth(values)
          ? 'Significant bacterial growth isolated. Antibiotic sensitivity pattern tabulated below.'
          : 'No significant bacterial growth isolated in the given specimen.');
      const antibiotics = selectedAntibiotics(values);
      const growth = isCultureGrowth(values);
      const remarksList = defaultCultureRemarks(specimen);

      const abRows = Math.ceil(antibiotics.length / 2);
      const interpLines = Math.max(1, Math.ceil(interpretation.length / 72));
      const summaryLines = 4 + (organism ? 1 : 0) + (colony ? 1 : 0) + (method ? 1 : 0) + (interpLines - 1);
      const abHeight = antibiotics.length > 0 ? (15 + abRows * 5.8 + 6) : 0;
      const estHeight = Math.min(172, HEADING_MM + 10 + summaryLines * 4.8 + 8 + abHeight + 24);

      blocks.push({
        type: 'culture_cs',
        panelId,
        heading,
        specimen,
        result,
        organism,
        colony,
        incubation,
        method,
        interpretation,
        antibiotics,
        growth,
        remarks: remarksList,
        heightMm: estHeight
      });
      return;
    }

    if (panelId === 'HISTOPATHOLOGY') {
      const studyType = String(values[HISTO_TYPE] || 'HISTOPATHOLOGY / CYTOLOGY REPORT').trim();
      const specimen = String(values[HISTO_SPECIMEN] || '').trim();
      const clinical = String(values[HISTO_CLINICAL] || '').trim();
      const gross = String(values[HISTO_GROSS] || '').trim();
      const microscopy = String(values[HISTO_MICROSCOPY] || '').trim();
      const impression = String(values[HISTO_IMPRESSION] || '').trim();
      const advice = String(values[HISTO_ADVICE] || '').trim();

      const countLines = txt => (txt ? txt.split(/\r?\n/).reduce((s, p) => s + Math.max(1, Math.ceil(p.length / 82)), 0) : 0);
      const secMm = txt => (txt ? 6.5 + countLines(txt) * 4.2 : 0);
      const estHeight = Math.min(
        172,
        HEADING_MM + 8 + secMm(specimen) + secMm(clinical) + secMm(gross) + secMm(microscopy) +
          (impression ? 11 + countLines(impression) * 4.5 : 0) + secMm(advice)
      );

      blocks.push({
        type: 'histo',
        panelId,
        heading,
        studyType,
        specimen,
        clinical,
        gross,
        microscopy,
        impression,
        advice,
        heightMm: estHeight
      });
      return;
    }

    if (panelId === 'WIDAL') {
      const overall = widalOverallResult(values);
      const rows = WIDAL_ANTIGENS.map(a => ({
        label: widalAntigenHi(a.id, a.label, hi),
        cells: widalCellsFor(values[a.id])
      }));
      const method = String(values[WIDAL_METHOD] || '').trim();
      const impression = String(values[WIDAL_IMPRESSION] || '').trim();
      blocks.push({
        type: 'widal',
        panelId,
        heading,
        overall,
        rows,
        heightMm: WIDAL_BLOCK_MM
      });
      if (method || impression) {
        const impLines = impression ? Math.max(1, Math.ceil(impression.length / 80)) : 0;
        blocks.push({
          type: 'impression',
          panelId,
          heading: null,
          methodTitle: hi ? 'विधि (Method):' : 'Method:',
          method,
          title: hi ? 'व्याख्या (Interpretation):' : 'Clinical Interpretation:',
          body: impression,
          heightMm: 7 + (method ? 4.4 : 0) + (impression ? impLines * 4.2 : 0)
        });
      }
      return;
    }

    const cultureTestId = ['urine_culture', 'pus_culture', 'blood_culture', 'throat_swab'].find(
      id => (values[id] || '').trim() && (panelId === 'URINE' || panelId === 'SPUTUM_CULTURE')
    );
    if (cultureTestId && (panelId === 'URINE' || panelId === 'SPUTUM_CULTURE')) {
      const val = values[cultureTestId].trim();
      const testDef = allTests.find(t => t.id === cultureTestId);
      const testLabel = testDef ? testDef.label : 'CULTURE & SENSITIVITY TEST';
      const isNoGrowth = val.toLowerCase().includes('no growth') || val.toLowerCase().includes('negative');
      const commentLines = isNoGrowth
        ? [
            'SPECIMEN          : Urine (Mid-Stream)',
            'CULTURE RESULT    : No Growth',
            'INCUBATION        : 48 hours at 37°C (Aerobic)',
            'INTERPRETATION    : No significant bacterial growth isolated in the given specimen.'
          ]
        : [
            'SPECIMEN          : Urine (Mid-Stream)',
            `CULTURE RESULT    : Growth of ${val}`,
            'INCUBATION        : 48 hours at 37°C (Aerobic)',
            'INTERPRETATION    : Significant bacterial growth isolated.'
          ];

      blocks.push({
        type: 'culture',
        panelId,
        heading: hi ? '**  बैक्टीरियोलॉजी रिपोर्ट  **' : '**  REPORT  ON  THE  BACTERIOLOGY  **',
        subheading: `REPORT ON CULTURE AND SENSITIVITY TEST OF ${testLabel.toUpperCase()}`,
        commentLines,
        remarks: [
          'There may be an alteration in the growth characteristic of an organism if the Patient is under a treatment with any antibiotic and if not withdrawn atleast 48 hours prior to this specimen. Hence the interpretation may be done accordingly.',
          'Sample containing over 10 colonies of organism/ml, only reported as significant growth.'
        ],
        heightMm: 76
      });
      return;
    }

    const isSemen = panelId === 'SEMEN';
    const semenImpression = isSemen ? String(values[SEMEN_IMPRESSION] || '').trim() : '';
    const tests = allTests.filter(
      t => t.panelId === panelId && !(isSemen && t.id === SEMEN_IMPRESSION) && (values[t.id] || '').trim()
    );
    if (tests.length === 0 && !semenImpression) return;

    if (tests.length > 0) {
      const entries = [];
      let pendingGroup = null;
      let lastAddedGroup = null;
      tests.forEach(def => {
        if (def.group && def.group !== lastAddedGroup) {
          pendingGroup = def.group;
        }
        const ov = rowEdits[def.id];
        if (ov?.hidden) return;
        if (pendingGroup && pendingGroup !== lastAddedGroup) {
          entries.push({
            type: 'group',
            title: groupHeadingHi(pendingGroup, hi),
            heightMm: GROUP_MM
          });
          lastAddedGroup = pendingGroup;
          pendingGroup = null;
        }
        const resolved = resolveTestDefinition(def, input.sex, input.age);
        const rawVal = ov?.value !== undefined ? ov.value : values[def.id];
        const ev = evaluateTest(def, rawVal, input.sex, input.age);
        const labelText = ov?.label !== undefined ? ov.label : testLabelHi(def.id, resolved.label, hi);
        const unitText = ov?.unit !== undefined ? ov.unit : (resolved.unit || '');
        const normalText = ov?.normal !== undefined ? ov.normal : normalRangeHi(resolved.normal || '', hi);
        const valueText = ov?.value !== undefined ? ov.value : resultTextHi(ev.display, hi);
        const isRed = ov?.flag === 'H' || ov?.flag === 'L' || ov?.flag === 'A'
          ? true
          : ov?.flag === 'N'
            ? false
            : Boolean(ev.red);
        entries.push({
          type: 'row',
          label: labelText,
          value: valueText,
          red: isRed,
          unit: unitText,
          normal: normalText,
          heightMm: estimateRowHeightMm(labelText, normalText, hi)
        });
      });

      if (entries.some(e => e.type === 'row')) {
        blocks.push({
          type: 'table',
          panelId,
          heading,
          columns: defaultCols,
          entries
        });
      }
    }

    if (semenImpression) {
      const impLines = Math.max(1, Math.ceil(semenImpression.length / 80));
      blocks.push({
        type: 'impression',
        panelId,
        heading: tests.length === 0 ? heading : null,
        title: hi ? 'चिकित्सकीय निष्कर्ष (CLINICAL IMPRESSION):' : 'CLINICAL IMPRESSION:',
        body: semenImpression,
        heightMm: (tests.length === 0 ? HEADING_MM : 0) + 10 + impLines * 4.4
      });
    }
  });

  if (customTests.length > 0) {
    const entries = customTests.map(ct => {
      const normalText = normalRangeHi(ct.normalRange || '', hi);
      return {
        type: 'row',
        label: ct.name,
        value: resultTextHi(ct.display, hi),
        red: Boolean(ct.red),
        unit: ct.unit || '',
        normal: normalText,
        heightMm: estimateRowHeightMm(ct.name, normalText, hi)
      };
    });
    blocks.push({
      type: 'table',
      panelId: 'CUSTOM',
      heading: customPanelHeadingHi(hi),
      columns: defaultCols,
      entries
    });
  }

  return blocks;
}

function isAtomicSegment(type) {
  return type === 'widal' || type === 'culture' || type === 'culture_cs' || type === 'histo' || type === 'impression';
}

function segmentHeightMm(seg) {
  if (isAtomicSegment(seg.type)) return seg.heightMm;
  return HEADING_MM + THEAD_MM + TABLE_GAP_MM + seg.entries.reduce((s, e) => s + e.heightMm, 0);
}

function pageUsedMm(page) {
  return page.segments.reduce((s, seg) => s + segmentHeightMm(seg), 0);
}

function paginateReportBlocks(blocks, tailHeightMm, budgetMm, hi) {
  if (blocks.length === 0) {
    return [{ segments: [] }];
  }

  const pages = [];
  const startPage = () => {
    const p = { segments: [] };
    pages.push(p);
    return p;
  };
  let page = startPage();

  blocks.forEach(block => {
    if (isAtomicSegment(block.type)) {
      if (page.segments.length > 0 && pageUsedMm(page) + block.heightMm > budgetMm) {
        page = startPage();
      }
      page.segments.push({ ...block });
      return;
    }

    const entries = block.entries;
    const overhead = HEADING_MM + THEAD_MM + TABLE_GAP_MM;
    const totalEntriesHeight = entries.reduce((s, e) => s + e.heightMm, 0);
    const fullPanelHeight = overhead + totalEntriesHeight;

    // Minimum height required to start this panel cleanly on the current page (heading + header + at least 2 rows or full panel)
    let minStartEntries = 0;
    let rowCount = 0;
    for (let i = 0; i < entries.length; i++) {
      minStartEntries += entries[i].heightMm;
      if (entries[i].type === 'row') rowCount++;
      if (rowCount >= 2) break;
    }
    const minStartHeight = overhead + minStartEntries;

    if (page.segments.length > 0) {
      const currentUsed = pageUsedMm(page);
      // Only keep tiny (1-2 row) panels intact on the next page; medium/large panels start immediately to fill remaining page space
      const keepWholeOnNextPage = fullPanelHeight <= 26 && currentUsed + fullPanelHeight > budgetMm;
      const cannotStartCleanly = currentUsed + minStartHeight > budgetMm;
      if (keepWholeOnNextPage || cannotStartCleanly) {
        page = startPage();
      }
    }

    let seg = {
      type: 'table',
      panelId: block.panelId,
      heading: block.heading,
      isContinuation: false,
      columns: block.columns,
      entries: []
    };

    for (let i = 0; i < entries.length; i++) {
      const entry = entries[i];
      const lookahead = (entry.type === 'group' && i + 1 < entries.length) ? entries[i + 1].heightMm : 0;
      const projected = pageUsedMm(page) + segmentHeightMm(seg) + entry.heightMm + lookahead;

      if (seg.entries.length > 0 && projected > budgetMm) {
        page.segments.push(seg);
        page = startPage();
        seg = {
          type: 'table',
          panelId: block.panelId,
          heading: continuationHeading(block.heading, hi),
          isContinuation: true,
          columns: block.columns,
          entries: []
        };
      }
      seg.entries.push(entry);
    }

    if (seg.entries.length > 0) {
      page.segments.push(seg);
    }
  });

  // Anti-orphan tail check: ensure Remarks + END OF REPORT + QR never appear alone on a blank page without test results
  const lastPage = pages[pages.length - 1];
  if (lastPage && pageUsedMm(lastPage) + tailHeightMm > budgetMm) {
    const nextPage = startPage();
    if (lastPage.segments.length >= 2) {
      const moved = lastPage.segments.pop();
      nextPage.segments.push(moved);
    } else if (lastPage.segments.length === 1 && lastPage.segments[0].type === 'table') {
      const onlySeg = lastPage.segments[0];
      const rowIndices = [];
      onlySeg.entries.forEach((e, idx) => {
        if (e.type === 'row') rowIndices.push(idx);
      });
      if (rowIndices.length >= 4) {
        let splitIdx = rowIndices[rowIndices.length - 2];
        // Also pull preceding group heading if it would become orphaned at the end of lastPage
        if (splitIdx > 0 && onlySeg.entries[splitIdx - 1].type === 'group') {
          splitIdx -= 1;
        }
        const movedEntries = onlySeg.entries.splice(splitIdx);
        nextPage.segments.push({
          type: 'table',
          panelId: onlySeg.panelId,
          heading: continuationHeading(onlySeg.heading, hi),
          isContinuation: true,
          columns: onlySeg.columns,
          entries: movedEntries
        });
      }
    }
  }

  return pages;
}

function renderSegmentNode(seg, hi) {
  const frag = document.createDocumentFragment();
  if (seg.heading) {
    frag.appendChild(el('div', 'a4-panel-heading', seg.heading));
  }

  if (seg.type === 'impression') {
    const box = el('div', 'a4-impression-box');
    if (seg.method) {
      const mLine = el('div', '');
      mLine.appendChild(el('strong', '', `${seg.methodTitle || 'Method:'} `));
      mLine.appendChild(document.createTextNode(seg.method));
      box.appendChild(mLine);
    }
    if (seg.body) {
      const iLine = el('div', '');
      if (seg.method) iLine.style.marginTop = '3px';
      iLine.appendChild(el('strong', '', `${seg.title} `));
      iLine.appendChild(document.createTextNode(seg.body));
      box.appendChild(iLine);
    }
    frag.appendChild(box);
    return frag;
  }

  if (seg.type === 'culture_cs') {
    const sub = el('div', 'a4-cs-subhead', `REPORT ON CULTURE AND SENSITIVITY TEST OF ${seg.specimen.toUpperCase()}`);
    frag.appendChild(sub);

    const summary = el('div', 'a4-cs-summary');
    const addKv = (k, v, isGrowthVal = false) => {
      if (!v) return;
      const row = el('div', 'a4-cs-kv');
      row.appendChild(el('div', 'a4-cs-kv-key', `${k} :`));
      row.appendChild(el('div', isGrowthVal ? 'a4-cs-kv-val growth' : 'a4-cs-kv-val', v));
      summary.appendChild(row);
    };

    if (!seg.growth && (!seg.antibiotics || seg.antibiotics.length === 0)) {
      addKv('SPECIMEN', seg.specimen);
      addKv('CULTURE RESULT', seg.result);
      addKv('INCUBATION', seg.incubation);
      addKv('INTERPRETATION', seg.interpretation);
    } else {
      addKv('SPECIMEN', seg.specimen);
      addKv('CULTURE RESULT', seg.result, seg.growth);
      addKv('ORGANISM ISOLATED', seg.organism, Boolean(seg.organism));
      addKv('COLONY / SMEAR', seg.colony);
      addKv('INCUBATION', seg.incubation);
      addKv('METHOD', seg.method);
      addKv('INTERPRETATION', seg.interpretation);
    }
    frag.appendChild(summary);

    if (seg.antibiotics && seg.antibiotics.length > 0) {
      frag.appendChild(
        el(
          'div',
          'a4-sir-section-title',
          hi ? 'एंटीबायोटिक सेंसिटिविटी तालिका (ANTIBIOTIC SENSITIVITY — S / I / R)' : 'ANTIBIOTIC SENSITIVITY PATTERN (ANTIBIOGRAM)'
        )
      );
      const tbl = el('table', 'a4-sir-grid');
      const head = el('tr');
      ['ANTIBIOTIC', 'SENSITIVITY', 'ANTIBIOTIC', 'SENSITIVITY'].forEach(h => {
        head.appendChild(el('th', '', h));
      });
      tbl.appendChild(head);

      const half = Math.ceil(seg.antibiotics.length / 2);
      const gradeLabel = g => (g === 'S' ? 'S - Sensitive' : g === 'I' ? 'I - Intermed.' : 'R - Resistant');
      for (let i = 0; i < half; i++) {
        const left = seg.antibiotics[i];
        const right = seg.antibiotics[i + half];
        const tr = el('tr');

        tr.appendChild(el('td', 'a4-val-bold', left.name));
        const tdL = el('td', '');
        tdL.appendChild(el('span', `a4-sir-pill ${left.grade.toLowerCase()}`, gradeLabel(left.grade)));
        tr.appendChild(tdL);

        if (right) {
          tr.appendChild(el('td', 'a4-val-bold', right.name));
          const tdR = el('td', '');
          tdR.appendChild(el('span', `a4-sir-pill ${right.grade.toLowerCase()}`, gradeLabel(right.grade)));
          tr.appendChild(tdR);
        } else {
          tr.appendChild(el('td', '', ''));
          tr.appendChild(el('td', '', ''));
        }
        tbl.appendChild(tr);
      }
      frag.appendChild(tbl);
      frag.appendChild(
        el('div', 'a4-sir-legend', 'Key:  S = Sensitive (Susceptible)   •   I = Intermediate   •   R = Resistant')
      );
    }

    if (seg.remarks && seg.remarks.length > 0) {
      const remBox = el('div', 'a4-cs-remarks');
      remBox.appendChild(el('div', 'a4-val-bold', 'REMARKS :-'));
      seg.remarks.forEach(r => {
        const p = el('div', '', `* ${r}`);
        p.style.marginTop = '3px';
        remBox.appendChild(p);
      });
      frag.appendChild(remBox);
    }
    return frag;
  }

  if (seg.type === 'histo') {
    const wrap = el('div', 'a4-histo-block');
    if (seg.studyType) {
      wrap.appendChild(el('div', 'a4-histo-subhead', seg.studyType));
    }
    const addSec = (title, body) => {
      if (!body) return;
      const sec = el('div', 'a4-histo-sec');
      sec.appendChild(el('div', 'a4-histo-sec-title', title));
      sec.appendChild(el('div', 'a4-histo-sec-body', body));
      wrap.appendChild(sec);
    };
    addSec('Specimen / Biopsy Site', seg.specimen);
    addSec('Clinical History', seg.clinical);
    addSec('Gross Examination', seg.gross);
    addSec('Microscopic Examination', seg.microscopy);

    if (seg.impression) {
      const imp = el('div', 'a4-histo-impression');
      imp.appendChild(el('div', 'a4-histo-impression-title', 'FINAL IMPRESSION / DIAGNOSIS'));
      imp.appendChild(el('div', 'a4-histo-impression-body', seg.impression));
      wrap.appendChild(imp);
    }
    addSec('Advice / Clinical Correlation', seg.advice);
    frag.appendChild(wrap);
    return frag;
  }

  if (seg.type === 'culture') {
    const wrap = el('div', '');
    wrap.style.cssText = 'margin-top:6px;';
    const sub = el('div', '', seg.subheading);
    sub.style.cssText = 'font-weight:700; font-size:12.5px; margin:4px 0 10px 0; text-align:center; color:var(--ink);';

    const commBox = el('div', '');
    commBox.style.cssText = 'border:1px solid var(--border); border-radius:8px; padding:10px 14px; background:#fff; margin-bottom:10px; font-size:12px;';
    commBox.appendChild(el('div', 'a4-val-bold', 'COMMENTS :-'));
    (seg.commentLines || [seg.comment]).forEach(line => {
      const commText = el('div', '', line);
      commText.style.cssText = 'margin-top:4px; font-weight:700; color:var(--ink); font-size:12.5px;';
      commBox.appendChild(commText);
    });

    const remBox = el('div', '');
    remBox.style.cssText = 'border:1px solid var(--border); border-radius:8px; padding:10px 14px; background:#fafafa; font-size:11.5px; color:var(--ink);';
    remBox.appendChild(el('div', 'a4-val-bold', 'REMARKS :-'));
    seg.remarks.forEach(r => {
      const p = el('div', '', `* ${r}`);
      p.style.cssText = 'margin-top:4px; line-height:1.45;';
      remBox.appendChild(p);
    });

    wrap.appendChild(sub);
    wrap.appendChild(commBox);
    wrap.appendChild(remBox);
    frag.appendChild(wrap);
    return frag;
  }

  if (seg.type === 'widal') {
    const wSummary = el('table', 'a4-table');
    const head = el('tr');
    head.appendChild(el('th', '', hi ? 'जांच का नाम' : 'INVESTIGATION'));
    head.appendChild(el('th', '', hi ? 'परिणाम' : 'RESULT'));
    wSummary.appendChild(head);
    const r = el('tr');
    r.appendChild(el('td', 'a4-val-bold', hi ? 'विडाल जांच (WIDAL)' : 'WIDAL TEST'));
    r.appendChild(el('td', seg.overall === 'POSITIVE' ? 'a4-val-red' : 'a4-val-bold', resultTextHi(seg.overall, hi)));
    wSummary.appendChild(r);
    frag.appendChild(wSummary);

    const mtx = el('table', 'a4-table');
    const mHead = el('tr');
    mHead.appendChild(el('th', '', hi ? 'एंटीजन (ANTIGEN)' : 'ANTIGEN'));
    WIDAL_DILUTIONS.forEach(d => {
      const th = el('th', '', d);
      th.style.textAlign = 'center';
      mHead.appendChild(th);
    });
    mtx.appendChild(mHead);

    seg.rows.forEach(row => {
      const tr = el('tr');
      tr.appendChild(el('td', '', row.label));
      row.cells.forEach(isPos => {
        const td = el('td', isPos ? 'a4-val-red' : '', isPos ? '(+)' : '(-)');
        td.style.textAlign = 'center';
        tr.appendChild(td);
      });
      mtx.appendChild(tr);
    });
    frag.appendChild(mtx);

    if (seg.method || seg.impression) {
      const noteBox = el('div', 'a4-impression-box');
      if (seg.method) {
        const mLine = el('div', '');
        mLine.appendChild(el('strong', '', hi ? 'विधि (Method): ' : 'Method: '));
        mLine.appendChild(document.createTextNode(seg.method));
        noteBox.appendChild(mLine);
      }
      if (seg.impression) {
        const iLine = el('div', '');
        if (seg.method) iLine.style.marginTop = '3px';
        iLine.appendChild(el('strong', '', hi ? 'व्याख्या (Interpretation): ' : 'Clinical Interpretation: '));
        iLine.appendChild(document.createTextNode(seg.impression));
        noteBox.appendChild(iLine);
      }
      frag.appendChild(noteBox);
    }
    return frag;
  }

  const table = el('table', 'a4-table');
  const trH = el('tr');
  seg.columns.forEach(h => trH.appendChild(el('th', '', h)));
  table.appendChild(trH);

  seg.entries.forEach(entry => {
    if (entry.type === 'group') {
      const gr = el('tr', 'a4-group-row');
      const td = el('td', '', entry.title);
      td.colSpan = 4;
      gr.appendChild(td);
      table.appendChild(gr);
    } else {
      const tr = el('tr');
      tr.appendChild(el('td', '', entry.label));
      tr.appendChild(el('td', entry.red ? 'a4-val-red' : 'a4-val-bold', entry.value));
      tr.appendChild(el('td', '', entry.unit));
      tr.appendChild(el('td', '', entry.normal));
      table.appendChild(tr);
    }
  });
  frag.appendChild(table);
  return frag;
}

export function buildPatientA4Sheet(input, profile) {
  const hi = Boolean(profile.reportInHindi);
  const stack = el('div', 'a4-pages-stack');

  const values = input.values || {};
  const panels = activePanelsFor(values, profile);
  const customTests = getCustomTests(values);
  const remarks = getRemarks(values);

  if (panels.length === 0 && customTests.length === 0) {
    const sheet = el('div', 'a4-sheet');
    applyHeaderSpacing(sheet, profile);
    const topSection = el('div', 'a4-top-section');
    topSection.appendChild(buildHeader(profile));
    topSection.appendChild(buildPatientBox(input, hi));
    const empty = el(
      'div',
      '',
      hi
        ? 'लाइव हिंदी A4 रिपोर्ट देखने के लिए बाईं ओर टेस्ट के मान दर्ज करें।'
        : 'Enter test values on the left to preview the A4 report live.'
    );
    empty.style.padding = '36px 12px';
    empty.style.textAlign = 'center';
    empty.style.color = '#777';
    topSection.appendChild(empty);
    sheet.appendChild(topSection);
    sheet.appendChild(buildFooterAndSign(profile, { pageNum: 1, totalPages: 1, isFinalPage: true }));
    stack.appendChild(sheet);
    return stack;
  }

  const headerOffsetMm = clampHeaderOffsetMm(profile?.headerOffsetMm);
  const budgetMm = Math.max(120, Math.min(206, 194 - headerOffsetMm));
  const tailHeightMm = END_QR_MM + estimateRemarksHeightMm(remarks, hi);
  const blocks = buildReportBlocks(input, panels, customTests, hi, profile);
  const pages = paginateReportBlocks(blocks, tailHeightMm, budgetMm, hi);
  const totalPages = pages.length;

  pages.forEach((pageData, idx) => {
    const isFinalPage = idx === totalPages - 1;
    const sheet = el('div', 'a4-sheet');
    applyHeaderSpacing(sheet, profile);
    const topSection = el('div', 'a4-top-section');

    // Always reserve exact header space on every page so pre-printed letterhead alignment stays fixed
    topSection.appendChild(buildHeader(profile));
    topSection.appendChild(buildPatientBox(input, hi));

    pageData.segments.forEach(seg => {
      topSection.appendChild(renderSegmentNode(seg, hi));
    });

    if (isFinalPage) {
      if (remarks) {
        const remBox = el('div', 'a4-remarks-box');
        remBox.appendChild(el('strong', '', hi ? 'टिप्पणी / सलाह: ' : 'Note / Remarks: '));
        remBox.appendChild(document.createTextNode(remarksTextHi(remarks, hi)));
        topSection.appendChild(remBox);
      }

      const endQrRow = el('div', 'a4-end-qr-row');
      const endCenter = el('div', 'a4-end-center');
      endCenter.appendChild(el('div', 'a4-end-line', hi ? '****  रिपोर्ट समाप्त  ****' : '****  END  OF  REPORT  ****'));
      if (profile.wishLine) {
        const wish = el('div', profile.showFooter ? 'a4-wish' : 'a4-wish a4-slot-hidden', profile.wishLine);
        if (!profile.showFooter) wish.setAttribute('aria-hidden', 'true');
        endCenter.appendChild(wish);
      }
      endQrRow.appendChild(endCenter);

      const qrWrap = el('div', 'a4-qr-wrap');
      qrWrap.appendChild(buildQrSvg(buildQrPayload(input, profile, panels, customTests.length), 56));
      qrWrap.appendChild(el('div', 'a4-qr-caption', hi ? 'सत्यापन स्कैन' : 'Scan to Verify'));
      endQrRow.appendChild(qrWrap);
      topSection.appendChild(endQrRow);
    }

    sheet.appendChild(topSection);
    sheet.appendChild(
      buildFooterAndSign(profile, {
        pageNum: idx + 1,
        totalPages,
        isFinalPage
      })
    );
    stack.appendChild(sheet);
  });

  return stack;
}

export function buildRegisterA4Sheet({ title, subtitle, reports, doctorSummaries, mode, profile }) {
  const stack = el('div', 'a4-pages-stack');
  const sourceList = mode === 'ALL_DOCTORS' ? doctorSummaries : reports;
  const rowsPerPage = 22;
  const chunks = [];
  if (sourceList.length === 0) {
    chunks.push([]);
  } else {
    for (let i = 0; i < sourceList.length; i += rowsPerPage) {
      chunks.push(sourceList.slice(i, i + rowsPerPage));
    }
  }

  chunks.forEach((chunk, pageIdx) => {
    const isFinalPage = pageIdx === chunks.length - 1;
    const sheet = el('div', 'a4-sheet');
    applyHeaderSpacing(sheet, profile);
    const topSection = el('div', 'a4-top-section');
    topSection.appendChild(buildHeader(profile));
    topSection.appendChild(el('div', 'a4-panel-heading', pageIdx > 0 ? `${title} (Contd.)` : title));
    const sub = el('div', '', subtitle);
    sub.style.textAlign = 'center';
    sub.style.fontSize = '11.5px';
    sub.style.color = '#444';
    sub.style.marginBottom = '10px';
    topSection.appendChild(sub);

    const table = el('table', 'a4-table');
    const startIndex = pageIdx * rowsPerPage;
    if (mode === 'ALL_DOCTORS') {
      const h = el('tr');
      ['S.No', 'Doctor Name', 'Total Patients', 'Latest Report Date'].forEach(c => h.appendChild(el('th', '', c)));
      table.appendChild(h);
      chunk.forEach((docSum, idx) => {
        const tr = el('tr');
        tr.appendChild(el('td', '', startIndex + idx + 1));
        tr.appendChild(el('td', 'a4-val-bold', docSum.doctorDisplayName));
        tr.appendChild(el('td', 'a4-val-bold', docSum.count));
        tr.appendChild(el('td', '', docSum.latestDate));
        table.appendChild(tr);
      });
    } else {
      const h = el('tr');
      ['S.No', 'Date', 'Patient Name', 'Age/Sex', 'Referred By', 'Tests'].forEach(c => h.appendChild(el('th', '', c)));
      table.appendChild(h);
      chunk.forEach((r, idx) => {
        const tr = el('tr');
        tr.appendChild(el('td', '', startIndex + idx + 1));
        tr.appendChild(el('td', '', r.reportedOn || r.reportDateIso || '--'));
        tr.appendChild(el('td', 'a4-val-bold', (r.patientName || '').toUpperCase()));
        tr.appendChild(el('td', '', `${r.age || '--'}Y/${r.sex || 'M'}`));
        tr.appendChild(el('td', '', displayDoctorName(r.referredBy)));
        const panelNames = (r.panels || []).map(pid => findPanelById(pid, profile)?.shortTitle || pid).join(', ');
        tr.appendChild(el('td', '', panelNames || 'Lab'));
        table.appendChild(tr);
      });
    }
    topSection.appendChild(table);
    if (isFinalPage) {
      topSection.appendChild(el('div', 'a4-end-line', `Total Records: ${sourceList.length}`));
    }

    sheet.appendChild(topSection);
    sheet.appendChild(
      buildFooterAndSign(profile, {
        pageNum: pageIdx + 1,
        totalPages: chunks.length,
        isFinalPage
      })
    );
    stack.appendChild(sheet);
  });

  return stack;
}

export function buildBillReceiptA4Sheet(input, profile) {
  const hi = Boolean(profile.reportInHindi);
  const stack = el('div', 'a4-pages-stack');
  const sheet = el('div', 'a4-sheet');
  applyHeaderSpacing(sheet, profile);
  const topSection = el('div', 'a4-top-section');
  topSection.appendChild(buildHeader(profile));

  topSection.appendChild(
    el('div', 'a4-panel-heading', hi ? '**  मरीज  नकद  रसीद  /  बिल  **' : '**  PATIENT  CASH  RECEIPT  /  BILL  **')
  );

  const values = input.values || {};
  const rates = resolvePanelRates(profile.panelRates, profile);
  const lineItems = buildBillLineItems(values, rates, undefined, profile?.testRates, profile);
  const billing = getBillingInfo(values);
  const billMeta = getBillMeta(values);
  const itemsSum = lineItems.reduce((sum, item) => sum + item.amount, 0);
  const grossTotal = billing.totalAmount > 0 ? billing.totalAmount : itemsSum;
  const discount = Math.min(billing.discount, grossTotal);
  const netPayable = Math.max(0, grossTotal - discount);
  const paid = billing.isConfigured ? billing.paidAmount : netPayable;
  const due = Math.max(0, netPayable - paid);
  const phone = getPatientPhone(values);
  const displayMode = paymentModeHi(billing.paymentMode || 'Cash', hi);
  const rawRef = (input.referredBy || '').trim();
  const refDisplay = !rawRef
    ? (hi ? 'स्वयं' : 'Self')
    : (hi && rawRef.toLowerCase() === 'self' ? 'स्वयं' : rawRef);

  const pBox = el('div', 'a4-patient-box');
  const rows = [
    [hi ? 'मरीज का नाम :-' : 'Patient Name:-', (input.patientName || (hi ? 'मरीज' : 'UNNAMED PATIENT')).toUpperCase()],
    [hi ? 'रसीद / कोड :-' : 'Receipt / Code:-', billMeta.receiptNo || input.patientCode || '--'],
    [hi ? 'उम्र / लिंग :-' : 'Age / Sex :-', ageSexHi(input.age, input.sex, hi)],
    [hi ? 'बिल दिनांक :-' : 'Bill Date :-', billMeta.billDate || input.reportedOn || input.receivedOn || '--'],
    [hi ? 'रेफर डॉक्टर :-' : 'Referred by :-', refDisplay],
    [hi ? 'भुगतान माध्यम :-' : 'Payment Mode :-', displayMode]
  ];
  if (phone) {
    rows.push([hi ? 'मोबाइल नं. :-' : 'Mobile No. :-', phone]);
  }
  rows.forEach(([label, val]) => {
    const r = el('div', 'a4-patient-row');
    r.appendChild(el('span', '', label));
    r.appendChild(el('strong', '', val));
    pBox.appendChild(r);
  });
  topSection.appendChild(pBox);

  const table = el('table', 'a4-table');
  const head = el('tr');
  (hi ? ['क्र.', 'जांच / पैकेज विवरण', 'राशि (₹)'] : ['S.No', 'INVESTIGATION / PACKAGE', 'AMOUNT (₹)']).forEach((h, idx) => {
    const th = el('th', '', h);
    if (idx === 2) th.style.textAlign = 'right';
    head.appendChild(th);
  });
  table.appendChild(head);

  lineItems.forEach((item, idx) => {
    const tr = el('tr');
    tr.appendChild(el('td', '', idx + 1));
    tr.appendChild(el('td', 'a4-val-bold', item.title));
    const amt = el('td', 'a4-val-bold', `₹ ${item.amount}`);
    amt.style.textAlign = 'right';
    tr.appendChild(amt);
    table.appendChild(tr);
  });
  if (billing.totalAmount > 0 && billing.totalAmount !== itemsSum) {
    const diff = billing.totalAmount - itemsSum;
    const tr = el('tr');
    tr.appendChild(el('td', '', lineItems.length + 1));
    tr.appendChild(
      el(
        'td',
        '',
        diff > 0
          ? (hi ? 'अतिरिक्त लैब / सैंपल शुल्क' : 'Additional Lab / Sample Charges')
          : (hi ? 'पैकेज / बिल समायोजन' : 'Package / Billing Adjustment')
      )
    );
    const amt = el('td', '', `${diff > 0 ? '+' : '-'}₹ ${Math.abs(diff)}`);
    amt.style.textAlign = 'right';
    tr.appendChild(amt);
    table.appendChild(tr);
  }
  topSection.appendChild(table);

  const totalsBox = el('div', 'a4-bill-totals');
  const addTotalRow = (label, value, highlightClass = '') => {
    const row = el('div', `a4-bill-total-row ${highlightClass}`);
    row.appendChild(el('span', '', label));
    row.appendChild(el('strong', '', value));
    totalsBox.appendChild(row);
  };
  addTotalRow(hi ? 'कुल राशि' : 'Gross Total', `₹ ${grossTotal}`);
  if (discount > 0) addTotalRow(hi ? 'छूट' : 'Discount', `- ₹ ${discount}`);
  addTotalRow(hi ? 'देय राशि' : 'Net Payable', `₹ ${netPayable}`, 'net');
  addTotalRow(hi ? `भुगतान (${displayMode})` : `Amount Paid (${displayMode})`, `₹ ${paid}`);
  addTotalRow(hi ? 'बकाया राशि' : 'Balance Due', `₹ ${due}`, due > 0 ? 'due' : 'paid');

  const stampRow = el('div', 'a4-bill-stamp-row');
  stampRow.appendChild(
    el(
      'div',
      due === 0 ? 'a4-bill-stamp' : 'a4-bill-stamp due',
      due === 0
        ? (hi ? 'पूर्ण भुगतान प्राप्त' : 'PAID IN FULL')
        : (hi ? `बकाया राशि: ₹ ${due}` : `BALANCE DUE: ₹ ${due}`)
    )
  );
  stampRow.appendChild(totalsBox);
  topSection.appendChild(stampRow);

  topSection.appendChild(
    el(
      'div',
      'a4-end-line',
      billMeta.note ||
        (hi
          ? 'हमारी लैब चुनने के लिए धन्यवाद। कृपया प्रिंटेड रिपोर्ट लेते समय यह रसीद साथ लाएं।'
          : 'Thank you for choosing our laboratory. Please bring this receipt when collecting printed reports.')
    )
  );

  sheet.appendChild(topSection);
  sheet.appendChild(buildFooterAndSign(profile, { pageNum: 1, totalPages: 1, isFinalPage: true }));
  stack.appendChild(sheet);
  return stack;
}

export function buildMonthlyDoctorReferralA4Sheet({ title, subtitle, doctorSummaries, profile }) {
  const stack = el('div', 'a4-pages-stack');
  const rowsPerPage = 20;
  const chunks = [];
  if (doctorSummaries.length === 0) {
    chunks.push([]);
  } else {
    for (let i = 0; i < doctorSummaries.length; i += rowsPerPage) {
      chunks.push(doctorSummaries.slice(i, i + rowsPerPage));
    }
  }

  let grandPatients = 0;
  let grandBilled = 0;
  let grandCollected = 0;
  let grandDue = 0;
  doctorSummaries.forEach(docSum => {
    grandPatients += docSum.count;
    grandBilled += docSum.totalBilled || 0;
    grandCollected += docSum.totalCollected || 0;
    grandDue += docSum.totalDue || 0;
  });

  chunks.forEach((chunk, pageIdx) => {
    const isFinalPage = pageIdx === chunks.length - 1;
    const sheet = el('div', 'a4-sheet');
    applyHeaderSpacing(sheet, profile);
    const topSection = el('div', 'a4-top-section');
    topSection.appendChild(buildHeader(profile));

    topSection.appendChild(el('div', 'a4-panel-heading', pageIdx > 0 ? `${title} (Contd.)` : title));
    const sub = el('div', '', subtitle);
    sub.style.textAlign = 'center';
    sub.style.fontSize = '11.5px';
    sub.style.color = '#444';
    sub.style.marginBottom = '10px';
    topSection.appendChild(sub);

    const table = el('table', 'a4-table');
    const h = el('tr');
    ['S.No', 'Referring Doctor', 'Patients', 'Billed (₹)', 'Collected (₹)', 'Due (₹)'].forEach((c, idx) => {
      const th = el('th', '', c);
      if (idx >= 2) th.style.textAlign = 'right';
      h.appendChild(th);
    });
    table.appendChild(h);

    const startIndex = pageIdx * rowsPerPage;
    chunk.forEach((docSum, idx) => {
      const tr = el('tr');
      tr.appendChild(el('td', '', startIndex + idx + 1));
      tr.appendChild(el('td', 'a4-val-bold', docSum.doctorDisplayName));
      const cCount = el('td', 'a4-val-bold', docSum.count);
      cCount.style.textAlign = 'right';
      const cBilled = el('td', '', `₹ ${docSum.totalBilled || 0}`);
      cBilled.style.textAlign = 'right';
      const cPaid = el('td', 'a4-val-bold', `₹ ${docSum.totalCollected || 0}`);
      cPaid.style.textAlign = 'right';
      const cDue = el('td', (docSum.totalDue || 0) > 0 ? 'a4-val-red' : '', `₹ ${docSum.totalDue || 0}`);
      cDue.style.textAlign = 'right';
      tr.appendChild(cCount);
      tr.appendChild(cBilled);
      tr.appendChild(cPaid);
      tr.appendChild(cDue);
      table.appendChild(tr);
    });

    if (isFinalPage) {
      const foot = el('tr', 'a4-group-row');
      foot.style.borderTop = '1.5px solid #444';
      foot.appendChild(el('td', '', ''));
      foot.appendChild(el('td', 'a4-val-bold', `GRAND TOTAL (${doctorSummaries.length} Doctors)`));
      const fPts = el('td', 'a4-val-bold', grandPatients); fPts.style.textAlign = 'right';
      const fBil = el('td', 'a4-val-bold', `₹ ${grandBilled}`); fBil.style.textAlign = 'right';
      const fCol = el('td', 'a4-val-bold', `₹ ${grandCollected}`); fCol.style.textAlign = 'right';
      const fDue = el('td', grandDue > 0 ? 'a4-val-red' : 'a4-val-bold', `₹ ${grandDue}`); fDue.style.textAlign = 'right';
      foot.appendChild(fPts);
      foot.appendChild(fBil);
      foot.appendChild(fCol);
      foot.appendChild(fDue);
      table.appendChild(foot);
    }

    topSection.appendChild(table);
    if (isFinalPage) {
      topSection.appendChild(
        el(
          'div',
          'a4-end-line',
          `Total Doctors: ${doctorSummaries.length}  •  Total Patients: ${grandPatients}  •  Collected: ₹ ${grandCollected}`
        )
      );
    }

    sheet.appendChild(topSection);
    sheet.appendChild(
      buildFooterAndSign(profile, {
        pageNum: pageIdx + 1,
        totalPages: chunks.length,
        isFinalPage
      })
    );
    stack.appendChild(sheet);
  });

  return stack;
}
