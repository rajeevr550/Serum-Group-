import {
  ALL_TESTS,
  PANELS,
  WIDAL_ANTIGENS,
  WIDAL_DILUTIONS,
  activePanelsFor,
  buildBillLineItems,
  displayDoctorName,
  evaluateTest,
  getBillingInfo,
  getCustomTests,
  getPatientPhone,
  getRemarks,
  resolvePanelRates,
  resolveTestDefinition,
  widalCellsFor,
  widalOverallResult
} from './catalog.js?v=20261211i';
import { buildQrSvg } from './qr-code.js?v=20261211i';

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined && text !== null) node.textContent = String(text);
  return node;
}

function isSafeImageDataUrl(url) {
  return typeof url === 'string' && /^data:image\/(png|jpeg|jpg|webp);base64,/i.test(url);
}

function buildHeader(profile) {
  const header = el('div', profile.showHeader ? 'a4-header' : 'a4-header a4-slot-hidden');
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

function buildFooterAndSign(profile) {
  const wrap = el('div', 'a4-bottom-slots');

  const signRow = el('div', profile.showSignature ? 'a4-sign-row' : 'a4-sign-row a4-slot-hidden');
  if (!profile.showSignature) signRow.setAttribute('aria-hidden', 'true');

  const c1 = el('div');
  c1.appendChild(el('div', '', profile.collectionNote || '\u00A0'));
  signRow.appendChild(c1);

  const c2 = el('div');
  c2.appendChild(el('div', '', profile.technicianLabel || '\u00A0'));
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
  c3.appendChild(el('div', '', profile.rightRoleLabel || '\u00A0'));
  signRow.appendChild(c3);

  wrap.appendChild(signRow);

  const footer = el('div', profile.showFooter ? 'a4-footer-bar' : 'a4-footer-bar a4-slot-hidden');
  if (!profile.showFooter) footer.setAttribute('aria-hidden', 'true');
  footer.appendChild(el('div', '', profile.disclaimer || '\u00A0'));
  const badge = el('div', 'a4-val-bold', `${profile.footerBadge || ''} • ${profile.footerTagline || ''}`);
  badge.style.whiteSpace = 'nowrap';
  footer.appendChild(badge);
  wrap.appendChild(footer);

  return wrap;
}

function buildQrPayload(input, profile, panels, customCount) {
  const lab = (profile.labName || 'LAB').trim().slice(0, 20);
  const code = (input.patientCode || 'N/A').trim().slice(0, 20);
  const name = (input.patientName || 'PATIENT').trim().toUpperCase().slice(0, 24);
  const dt = (input.reportedOn || input.receivedOn || '').trim().slice(0, 12);
  const tags = panels.map(pid => PANELS.find(p => p.id === pid)?.shortTitle || pid);
  if (customCount > 0) tags.push(`+${customCount} Custom`);
  const summary = tags.join(',').slice(0, 24) || 'LAB';
  return `LAB:${lab}|ID:${code}|PT:${name}|DT:${dt}|${summary}`.slice(0, 102);
}

export function buildPatientA4Sheet(input, profile) {
  const sheet = el('div', 'a4-sheet');
  const topSection = el('div', 'a4-top-section');

  // Always reserve exact header space so hiding header keeps pre-printed letterhead alignment fixed
  topSection.appendChild(buildHeader(profile));

  // Patient Metadata Box
  const pBox = el('div', 'a4-patient-box');
  const rows = [
    ['Patient Name:-', (input.patientName || 'UNNAMED PATIENT').toUpperCase()],
    ['Patient Code :-', input.patientCode || '--'],
    ['Age / Sex :-', `${input.age || '--'} Years / ${input.sex || 'Male'}`],
    ['Received On :-', input.receivedOn || '--'],
    ['Referred by :-', input.referredBy || 'Self'],
    ['Reported On :-', input.reportedOn || '--']
  ];
  rows.forEach(([label, val]) => {
    const r = el('div', 'a4-patient-row');
    r.appendChild(el('span', '', label));
    r.appendChild(el('strong', '', val));
    pBox.appendChild(r);
  });
  topSection.appendChild(pBox);

  const values = input.values || {};
  const panels = activePanelsFor(values);
  const customTests = getCustomTests(values);
  const remarks = getRemarks(values);

  if (panels.length === 0 && customTests.length === 0) {
    const empty = el('div', '', 'Enter test values on the left to preview the A4 report live.');
    empty.style.padding = '36px 12px';
    empty.style.textAlign = 'center';
    empty.style.color = '#777';
    topSection.appendChild(empty);
  } else {
    panels.forEach(panelId => {
      const panelMeta = PANELS.find(p => p.id === panelId);
      if (!panelMeta) return;
      topSection.appendChild(el('div', 'a4-panel-heading', panelMeta.reportHeading));

      if (panelId === 'WIDAL') {
        const overall = widalOverallResult(values);
        const wSummary = el('table', 'a4-table');
        const head = el('tr');
        head.appendChild(el('th', '', 'INVESTIGATION'));
        head.appendChild(el('th', '', 'RESULT'));
        wSummary.appendChild(head);
        const r = el('tr');
        r.appendChild(el('td', 'a4-val-bold', 'WIDAL TEST'));
        r.appendChild(el('td', overall === 'POSITIVE' ? 'a4-val-red' : 'a4-val-bold', overall));
        wSummary.appendChild(r);
        topSection.appendChild(wSummary);

        const mtx = el('table', 'a4-table');
        const mHead = el('tr');
        mHead.appendChild(el('th', '', 'ANTIGEN'));
        WIDAL_DILUTIONS.forEach(d => {
          const th = el('th', '', d);
          th.style.textAlign = 'center';
          mHead.appendChild(th);
        });
        mtx.appendChild(mHead);

        WIDAL_ANTIGENS.forEach(a => {
          const tr = el('tr');
          tr.appendChild(el('td', '', a.label));
          const cells = widalCellsFor(values[a.id]);
          cells.forEach(isPos => {
            const td = el('td', isPos ? 'a4-val-red' : '', isPos ? '(+)' : '(-)');
            td.style.textAlign = 'center';
            tr.appendChild(td);
          });
          mtx.appendChild(tr);
        });
        topSection.appendChild(mtx);
      } else {
        const table = el('table', 'a4-table');
        const trH = el('tr');
        ['INVESTIGATION', 'RESULT', 'UNITS', 'NORMAL RANGE'].forEach(h => {
          trH.appendChild(el('th', '', h));
        });
        table.appendChild(trH);

        const tests = ALL_TESTS.filter(t => t.panelId === panelId && (values[t.id] || '').trim());
        let lastGroup = null;
        tests.forEach(def => {
          if (def.group && def.group !== lastGroup) {
            const gr = el('tr', 'a4-group-row');
            const td = el('td', '', def.group);
            td.colSpan = 4;
            gr.appendChild(td);
            table.appendChild(gr);
            lastGroup = def.group;
          }
          const resolved = resolveTestDefinition(def, input.sex, input.age);
          const ev = evaluateTest(def, values[def.id], input.sex, input.age);
          const tr = el('tr');
          tr.appendChild(el('td', '', resolved.label));
          tr.appendChild(el('td', ev.red ? 'a4-val-red' : 'a4-val-bold', ev.display));
          tr.appendChild(el('td', '', resolved.unit || ''));
          tr.appendChild(el('td', '', resolved.normal || ''));
          table.appendChild(tr);
        });
        topSection.appendChild(table);
      }
    });

    if (customTests.length > 0) {
      topSection.appendChild(el('div', 'a4-panel-heading', '**  ADDITIONAL  /  CUSTOM  INVESTIGATIONS'));
      const cTable = el('table', 'a4-table');
      const trH = el('tr');
      ['INVESTIGATION', 'RESULT', 'UNITS', 'NORMAL RANGE'].forEach(h => trH.appendChild(el('th', '', h)));
      cTable.appendChild(trH);
      customTests.forEach(ct => {
        const tr = el('tr');
        tr.appendChild(el('td', '', ct.name));
        tr.appendChild(el('td', ct.red ? 'a4-val-red' : 'a4-val-bold', ct.display));
        tr.appendChild(el('td', '', ct.unit || ''));
        tr.appendChild(el('td', '', ct.normalRange || ''));
        cTable.appendChild(tr);
      });
      topSection.appendChild(cTable);
    }

    if (remarks) {
      const remBox = el('div', 'a4-remarks-box');
      remBox.appendChild(el('strong', '', 'Note / Remarks: '));
      remBox.appendChild(document.createTextNode(remarks));
      topSection.appendChild(remBox);
    }

    const endQrRow = el('div', 'a4-end-qr-row');
    const endCenter = el('div', 'a4-end-center');
    endCenter.appendChild(el('div', 'a4-end-line', '****  END  OF  REPORT  ****'));
    if (profile.wishLine) {
      const wish = el('div', profile.showFooter ? 'a4-wish' : 'a4-wish a4-slot-hidden', profile.wishLine);
      if (!profile.showFooter) wish.setAttribute('aria-hidden', 'true');
      endCenter.appendChild(wish);
    }
    endQrRow.appendChild(endCenter);

    const qrWrap = el('div', 'a4-qr-wrap');
    qrWrap.appendChild(buildQrSvg(buildQrPayload(input, profile, panels, customTests.length), 56));
    qrWrap.appendChild(el('div', 'a4-qr-caption', 'Scan to Verify'));
    endQrRow.appendChild(qrWrap);
    topSection.appendChild(endQrRow);
  }

  sheet.appendChild(topSection);
  sheet.appendChild(buildFooterAndSign(profile));
  return sheet;
}

export function buildRegisterA4Sheet({ title, subtitle, reports, doctorSummaries, mode, profile }) {
  const sheet = el('div', 'a4-sheet');
  const topSection = el('div', 'a4-top-section');

  // Always reserve exact header space so pre-printed letterhead alignment stays fixed
  topSection.appendChild(buildHeader(profile));

  topSection.appendChild(el('div', 'a4-panel-heading', title));
  const sub = el('div', '', subtitle);
  sub.style.textAlign = 'center';
  sub.style.fontSize = '11.5px';
  sub.style.color = '#444';
  sub.style.marginBottom = '10px';
  topSection.appendChild(sub);

  const table = el('table', 'a4-table');
  if (mode === 'ALL_DOCTORS') {
    const h = el('tr');
    ['S.No', 'Doctor Name', 'Total Patients', 'Latest Report Date'].forEach(c => h.appendChild(el('th', '', c)));
    table.appendChild(h);
    doctorSummaries.forEach((docSum, idx) => {
      const tr = el('tr');
      tr.appendChild(el('td', '', idx + 1));
      tr.appendChild(el('td', 'a4-val-bold', docSum.doctorDisplayName));
      tr.appendChild(el('td', 'a4-val-bold', docSum.count));
      tr.appendChild(el('td', '', docSum.latestDate));
      table.appendChild(tr);
    });
  } else {
    const h = el('tr');
    ['S.No', 'Date', 'Patient Name', 'Age/Sex', 'Referred By', 'Tests'].forEach(c => h.appendChild(el('th', '', c)));
    table.appendChild(h);
    reports.forEach((r, idx) => {
      const tr = el('tr');
      tr.appendChild(el('td', '', idx + 1));
      tr.appendChild(el('td', '', r.reportedOn || r.reportDateIso || '--'));
      tr.appendChild(el('td', 'a4-val-bold', (r.patientName || '').toUpperCase()));
      tr.appendChild(el('td', '', `${r.age || '--'}Y/${r.sex || 'M'}`));
      tr.appendChild(el('td', '', displayDoctorName(r.referredBy)));
      const panelNames = (r.panels || []).map(pid => PANELS.find(p => p.id === pid)?.shortTitle || pid).join(', ');
      tr.appendChild(el('td', '', panelNames || 'Lab'));
      table.appendChild(tr);
    });
  }
  topSection.appendChild(table);
  topSection.appendChild(el('div', 'a4-end-line', `Total Records: ${mode === 'ALL_DOCTORS' ? doctorSummaries.length : reports.length}`));

  sheet.appendChild(topSection);
  sheet.appendChild(buildFooterAndSign(profile));
  return sheet;
}

export function buildBillReceiptA4Sheet(input, profile) {
  const sheet = el('div', 'a4-sheet');
  const topSection = el('div', 'a4-top-section');
  topSection.appendChild(buildHeader(profile));

  topSection.appendChild(el('div', 'a4-panel-heading', '**  PATIENT  CASH  RECEIPT  /  BILL  **'));

  const values = input.values || {};
  const rates = resolvePanelRates(profile.panelRates);
  const lineItems = buildBillLineItems(values, rates);
  const billing = getBillingInfo(values);
  const itemsSum = lineItems.reduce((sum, item) => sum + item.amount, 0);
  const grossTotal = billing.totalAmount > 0 ? billing.totalAmount : itemsSum;
  const discount = Math.min(billing.discount, grossTotal);
  const netPayable = Math.max(0, grossTotal - discount);
  const paid = billing.isConfigured ? billing.paidAmount : netPayable;
  const due = Math.max(0, netPayable - paid);
  const phone = getPatientPhone(values);

  const pBox = el('div', 'a4-patient-box');
  const rows = [
    ['Patient Name:-', (input.patientName || 'UNNAMED PATIENT').toUpperCase()],
    ['Receipt / Code:-', input.patientCode || '--'],
    ['Age / Sex :-', `${input.age || '--'} Years / ${input.sex || 'Male'}`],
    ['Bill Date :-', input.reportedOn || input.receivedOn || '--'],
    ['Referred by :-', input.referredBy || 'Self'],
    ['Payment Mode :-', billing.paymentMode || 'Cash']
  ];
  if (phone) {
    rows.push(['Mobile No. :-', phone]);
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
  ['S.No', 'INVESTIGATION / PACKAGE', 'AMOUNT (₹)'].forEach((h, idx) => {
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
    tr.appendChild(el('td', '', diff > 0 ? 'Additional Lab / Sample Charges' : 'Package / Billing Adjustment'));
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
  addTotalRow('Gross Total', `₹ ${grossTotal}`);
  if (discount > 0) addTotalRow('Discount', `- ₹ ${discount}`);
  addTotalRow('Net Payable', `₹ ${netPayable}`, 'net');
  addTotalRow(`Amount Paid (${billing.paymentMode || 'Cash'})`, `₹ ${paid}`);
  addTotalRow('Balance Due', `₹ ${due}`, due > 0 ? 'due' : 'paid');

  const stampRow = el('div', 'a4-bill-stamp-row');
  stampRow.appendChild(
    el('div', due === 0 ? 'a4-bill-stamp' : 'a4-bill-stamp due', due === 0 ? 'PAID IN FULL' : `BALANCE DUE: ₹ ${due}`)
  );
  stampRow.appendChild(totalsBox);
  topSection.appendChild(stampRow);

  topSection.appendChild(el('div', 'a4-end-line', 'Thank you for choosing our laboratory. Please bring this receipt when collecting printed reports.'));

  sheet.appendChild(topSection);
  sheet.appendChild(buildFooterAndSign(profile));
  return sheet;
}

export function buildMonthlyDoctorReferralA4Sheet({ title, subtitle, doctorSummaries, profile }) {
  const sheet = el('div', 'a4-sheet');
  const topSection = el('div', 'a4-top-section');
  topSection.appendChild(buildHeader(profile));

  topSection.appendChild(el('div', 'a4-panel-heading', title));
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

  let grandPatients = 0;
  let grandBilled = 0;
  let grandCollected = 0;
  let grandDue = 0;

  doctorSummaries.forEach((docSum, idx) => {
    grandPatients += docSum.count;
    grandBilled += docSum.totalBilled || 0;
    grandCollected += docSum.totalCollected || 0;
    grandDue += docSum.totalDue || 0;

    const tr = el('tr');
    tr.appendChild(el('td', '', idx + 1));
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

  topSection.appendChild(table);
  topSection.appendChild(el('div', 'a4-end-line', `Total Doctors: ${doctorSummaries.length}  •  Total Patients: ${grandPatients}  •  Collected: ₹ ${grandCollected}`));

  sheet.appendChild(topSection);
  sheet.appendChild(buildFooterAndSign(profile));
  return sheet;
}

