const CACHE_NAME = 'cbc-lab-shell-v20261215c';
const APP_SHELL_URLS = [
  './',
  './index.html',
  './styles.css?v=20261215c',
  './app.js?v=20261215c',
  './catalog.js?v=20261215c',
  './clinical-templates.js?v=20261215c',
  './labtrack-bridge.js?v=20261215c',
  './hindi-report.js?v=20261215c',
  './render-a4.js?v=20261215c',
  './qr-code.js?v=20261215c',
  './firebase-sync.js?v=20261215c',
  './manifest.webmanifest',
  './icons/icon-192.png',
  './icons/icon-512.png'
];

self.addEventListener('install', event => {
  event.waitUntil(
    caches.open(CACHE_NAME).then(async cache => {
      await Promise.all(
        APP_SHELL_URLS.map(url =>
          cache.add(url).catch(() => null)
        )
      );
    }).then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', event => {
  event.waitUntil(
    caches.keys()
      .then(keys => Promise.all(keys.filter(k => k !== CACHE_NAME).map(k => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', event => {
  const req = event.request;
  if (req.method !== 'GET') return;

  let url;
  try {
    url = new URL(req.url);
  } catch {
    return;
  }

  // Only cache same-origin app shell assets; never intercept Firebase, Firestore, Google Auth, MediRx, or LabTrack Pro
  if (url.origin !== self.location.origin) return;
  if (url.protocol !== 'http:' && url.protocol !== 'https:') return;
  const lowerPath = url.pathname.toLowerCase();
  if (lowerPath.includes('/labtrack-pro') || lowerPath.includes('/medirx')) return;

  event.respondWith(
    fetch(req)
      .then(res => {
        if (res && res.ok && res.type === 'basic') {
          const clone = res.clone();
          caches.open(CACHE_NAME).then(cache => cache.put(req, clone)).catch(() => {});
        }
        return res;
      })
      .catch(async () => {
        const cached = await caches.match(req);
        if (cached) return cached;
        if (req.mode === 'navigate') {
          return (await caches.match('./index.html')) || (await caches.match('./'));
        }
        return new Response('Offline', { status: 503, statusText: 'Offline' });
      })
  );
});
