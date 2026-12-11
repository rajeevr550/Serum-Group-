// Pure-JS ISO/IEC 18004 QR Code encoder (Byte mode, ECC Level L, Versions 1..5)
// Matches Android QrCodeMatrix.kt with zero external dependencies and safe SVG DOM output.

const VERSIONS = [
  { version: 1, size: 21, dataCodewords: 19, ecCodewords: 7, alignments: [] },
  { version: 2, size: 25, dataCodewords: 34, ecCodewords: 10, alignments: [6, 18] },
  { version: 3, size: 29, dataCodewords: 55, ecCodewords: 15, alignments: [6, 22] },
  { version: 4, size: 33, dataCodewords: 80, ecCodewords: 20, alignments: [6, 26] },
  { version: 5, size: 37, dataCodewords: 108, ecCodewords: 26, alignments: [6, 30] }
];

const GF_EXP = new Uint8Array(512);
const GF_LOG = new Uint8Array(256);
(() => {
  let x = 1;
  for (let i = 0; i < 255; i++) {
    GF_EXP[i] = x;
    GF_LOG[x] = i;
    x <<= 1;
    if (x & 0x100) x ^= 0x11d;
  }
  for (let i = 255; i < 512; i++) {
    GF_EXP[i] = GF_EXP[i - 255];
  }
})();

function gfMul(a, b) {
  if (a === 0 || b === 0) return 0;
  return GF_EXP[GF_LOG[a] + GF_LOG[b]];
}

function rsGeneratorPoly(degree) {
  let poly = [1];
  for (let i = 0; i < degree; i++) {
    const next = new Array(poly.length + 1).fill(0);
    const root = GF_EXP[i];
    for (let j = 0; j < poly.length; j++) {
      next[j] ^= poly[j];
      next[j + 1] ^= gfMul(poly[j], root);
    }
    poly = next;
  }
  return poly;
}

function rsRemainder(data, ecLen) {
  const gen = rsGeneratorPoly(ecLen);
  const rem = new Array(ecLen).fill(0);
  for (let i = 0; i < data.length; i++) {
    const factor = (data[i] & 0xff) ^ rem[0];
    for (let j = 0; j < ecLen - 1; j++) rem[j] = rem[j + 1];
    rem[ecLen - 1] = 0;
    if (factor !== 0) {
      for (let j = 0; j < ecLen; j++) {
        rem[j] ^= gfMul(gen[j + 1], factor);
      }
    }
  }
  return rem;
}

function formatBitsForMask0LevelL() {
  // ECC Level L = 01, Mask 0 = 000 => 5-bit data = 01000 (8)
  const data = (0b01 << 3) | 0b000;
  let rem = data << 10;
  for (let i = 14; i >= 10; i--) {
    if ((rem >> i) & 1) rem ^= 0x537 << (i - 10);
  }
  return ((data << 10) | rem) ^ 0x5412;
}

export function encodeQrMatrix(text) {
  const encoder = new TextEncoder();
  const raw = encoder.encode(String(text || 'LAB REPORT'));
  let spec = VERSIONS.find(v => raw.length + 2 <= v.dataCodewords);
  let bytes = raw;
  if (!spec) {
    spec = VERSIONS[VERSIONS.length - 1];
    bytes = raw.slice(0, spec.dataCodewords - 2);
  }

  // Build bitstream: Byte mode (0100), 8-bit length, payload, terminator, pad bytes
  const bits = [];
  const pushBits = (val, count) => {
    for (let i = count - 1; i >= 0; i--) bits.push((val >> i) & 1);
  };
  pushBits(0b0100, 4);
  pushBits(bytes.length, 8);
  for (let i = 0; i < bytes.length; i++) pushBits(bytes[i], 8);
  const maxDataBits = spec.dataCodewords * 8;
  const term = Math.min(4, maxDataBits - bits.length);
  for (let i = 0; i < term; i++) bits.push(0);
  while (bits.length % 8 !== 0) bits.push(0);

  const data = [];
  for (let i = 0; i < bits.length; i += 8) {
    let b = 0;
    for (let j = 0; j < 8; j++) b = (b << 1) | bits[i + j];
    data.push(b);
  }
  let padToggle = true;
  while (data.length < spec.dataCodewords) {
    data.push(padToggle ? 0xec : 0x11);
    padToggle = !padToggle;
  }

  const ec = rsRemainder(data, spec.ecCodewords);
  const codewords = data.concat(ec);

  const size = spec.size;
  const modules = Array.from({ length: size }, () => new Uint8Array(size));
  const isFunc = Array.from({ length: size }, () => new Uint8Array(size));

  const setFunc = (r, c, dark) => {
    if (r >= 0 && r < size && c >= 0 && c < size) {
      modules[r][c] = dark ? 1 : 0;
      isFunc[r][c] = 1;
    }
  };

  const drawFinder = (r0, c0) => {
    for (let dr = -1; dr <= 7; dr++) {
      for (let dc = -1; dc <= 7; dc++) {
        const r = r0 + dr;
        const c = c0 + dc;
        if (r < 0 || r >= size || c < 0 || c >= size) continue;
        const inOuter = dr >= 0 && dr <= 6 && dc >= 0 && dc <= 6;
        const onBorder = dr === 0 || dr === 6 || dc === 0 || dc === 6;
        const inCenter = dr >= 2 && dr <= 4 && dc >= 2 && dc <= 4;
        setFunc(r, c, inOuter && (onBorder || inCenter));
      }
    }
  };

  drawFinder(0, 0);
  drawFinder(0, size - 7);
  drawFinder(size - 7, 0);

  // Timing patterns
  for (let i = 8; i < size - 8; i++) {
    setFunc(6, i, i % 2 === 0);
    setFunc(i, 6, i % 2 === 0);
  }

  // Alignment patterns (v2..v5)
  const align = spec.alignments;
  for (let i = 0; i < align.length; i++) {
    for (let j = 0; j < align.length; j++) {
      const cr = align[i];
      const cc = align[j];
      const overlapsFinder =
        (cr < 9 && cc < 9) ||
        (cr < 9 && cc > size - 10) ||
        (cr > size - 10 && cc < 9);
      if (overlapsFinder) continue;
      for (let dr = -2; dr <= 2; dr++) {
        for (let dc = -2; dc <= 2; dc++) {
          const dist = Math.max(Math.abs(dr), Math.abs(dc));
          setFunc(cr + dr, cc + dc, dist === 2 || dist === 0);
        }
      }
    }
  }

  // Reserve format info strips + dark module
  for (let i = 0; i <= 8; i++) {
    if (i !== 6) {
      setFunc(8, i, false);
      setFunc(i, 8, false);
    }
  }
  for (let i = size - 8; i < size; i++) {
    setFunc(8, i, false);
    setFunc(i, 8, false);
  }
  setFunc(size - 8, 8, true);

  // Place data + ECC bits in standard upward/downward zigzag with Mask 0 ((r + c) % 2 === 0)
  const totalBits = codewords.length * 8;
  let bitIdx = 0;
  let upward = true;
  for (let rightCol = size - 1; rightCol >= 1; rightCol -= 2) {
    if (rightCol === 6) rightCol--;
    for (let step = 0; step < size; step++) {
      const r = upward ? size - 1 - step : step;
      for (let dc = 0; dc <= 1; dc++) {
        const c = rightCol - dc;
        if (isFunc[r][c]) continue;
        let bit = 0;
        if (bitIdx < totalBits) {
          bit = (codewords[bitIdx >> 3] >> (7 - (bitIdx & 7))) & 1;
          bitIdx++;
        }
        const masked = ((r + c) % 2 === 0) ? (bit ^ 1) : bit;
        modules[r][c] = masked;
      }
    }
    upward = !upward;
  }

  // Write BCH(15,5) format bits for ECC L + Mask 0
  const fmt = formatBitsForMask0LevelL();
  const fmtBit = i => ((fmt >> i) & 1) === 1;
  for (let i = 0; i <= 5; i++) modules[8][i] = fmtBit(14 - i) ? 1 : 0;
  modules[8][7] = fmtBit(8) ? 1 : 0;
  modules[8][8] = fmtBit(7) ? 1 : 0;
  modules[7][8] = fmtBit(6) ? 1 : 0;
  for (let i = 0; i <= 5; i++) modules[5 - i][8] = fmtBit(5 - i) ? 1 : 0;

  for (let i = 0; i <= 6; i++) modules[size - 1 - i][8] = fmtBit(14 - i) ? 1 : 0;
  for (let i = 0; i <= 7; i++) modules[8][size - 8 + i] = fmtBit(7 - i) ? 1 : 0;

  return { size, modules };
}

export function buildQrSvg(text, sizePx = 58) {
  const { size, modules } = encodeQrMatrix(text);
  const quiet = 2;
  const total = size + quiet * 2;
  const ns = 'http://www.w3.org/2000/svg';

  const svg = document.createElementNS(ns, 'svg');
  svg.setAttribute('width', String(sizePx));
  svg.setAttribute('height', String(sizePx));
  svg.setAttribute('viewBox', `0 0 ${total} ${total}`);
  svg.setAttribute('shape-rendering', 'crispEdges');
  svg.setAttribute('role', 'img');
  svg.setAttribute('aria-label', 'Report Verification QR Code');

  const bg = document.createElementNS(ns, 'rect');
  bg.setAttribute('x', '0');
  bg.setAttribute('y', '0');
  bg.setAttribute('width', String(total));
  bg.setAttribute('height', String(total));
  bg.setAttribute('fill', '#ffffff');
  svg.appendChild(bg);

  let d = '';
  for (let r = 0; r < size; r++) {
    for (let c = 0; c < size; c++) {
      if (modules[r][c]) {
        d += `M${c + quiet},${r + quiet}h1v1h-1z`;
      }
    }
  }
  const path = document.createElementNS(ns, 'path');
  path.setAttribute('d', d);
  path.setAttribute('fill', '#111111');
  svg.appendChild(path);

  return svg;
}
