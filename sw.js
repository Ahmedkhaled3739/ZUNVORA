const CACHE_NAME = 'zunvora-pwa-v21';
const STATIC_ASSETS = [
  '/',
  '/index.html',
  '/download-ios.html',
  '/download-apk.html',
  '/privacy.html',
  '/manifest.webmanifest',
  '/assets/icons/hero_moto_x3m.webp',
  '/assets/icons/apple-touch-icon.png',
  '/assets/icons/pwa-192x192.png',
  '/assets/icons/pwa-512x512.png'
];

self.addEventListener('install', event => {
  event.waitUntil(
    caches.open(CACHE_NAME).then(cache => cache.addAll(STATIC_ASSETS)).catch(() => undefined)
  );
  self.skipWaiting();
});

self.addEventListener('activate', event => {
  event.waitUntil(
    caches.keys().then(keys =>
      Promise.all(keys.filter(key => key !== CACHE_NAME).map(key => caches.delete(key)))
    )
  );
  self.clients.claim();
});

self.addEventListener('fetch', event => {
  const req = event.request;
  if (req.method !== 'GET') return;
  const url = new URL(req.url);
  if (url.origin !== self.location.origin) return;
  if (
    url.pathname.startsWith('/api/') ||
    url.pathname.startsWith('/APK_DOWNLOAD/') ||
    url.pathname === '/zunvora.apk' ||
    url.pathname.startsWith('/IOS_DOWNLOAD/') ||
    url.pathname.startsWith('/PROMO_VIDEO/') ||
    url.pathname === '/apk-auth.html' ||
    url.pathname === '/google9ebdb517060b08b4.html' ||
    url.pathname === '/e8b4c7a9f2d14e6b8a3c5d7e9f1a2b4c.txt' ||
    url.pathname === '/sitemap.xml' ||
    url.pathname === '/robots.txt'
  ) {
    return;
  }

  if (req.mode === 'navigate' || url.pathname.endsWith('.html')) {
    event.respondWith(
      fetch(req)
        .then(res => {
          if (res && res.ok) {
            const copy = res.clone();
            caches.open(CACHE_NAME).then(cache => cache.put(req, copy)).catch(() => undefined);
          }
          return res;
        })
        .catch(() => caches.match(req).then(cached => cached || caches.match('/index.html')))
    );
    return;
  }

  if (url.pathname.startsWith('/assets/catalog-') && url.pathname.endsWith('.json')) {
    event.respondWith(
      caches.open(CACHE_NAME).then(cache =>
        cache.match(req).then(cached => {
          const networkPromise = fetch(req).then(res => {
            if (res && res.ok) cache.put(req, res.clone()).catch(() => undefined);
            return res;
          });
          return cached || networkPromise;
        })
      )
    );
    return;
  }

  if (url.pathname.startsWith('/assets/icons/') || url.pathname.startsWith('/games/')) {
    event.respondWith(
      caches.match(req).then(cached => {
        if (cached) return cached;
        return fetch(req).then(res => {
          if (res && res.ok) {
            const copy = res.clone();
            caches.open(CACHE_NAME).then(cache => cache.put(req, copy)).catch(() => undefined);
          }
          return res;
        });
      })
    );
  }
});
