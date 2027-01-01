/* İstanbul Edebiyat Atlası — çevrimdışı çalışma (service worker).
   Sürüm build_site.py tarafından yazılır. */
const SURUM = '05ef294f55';
const KABUK = 'atlas-kabuk-' + SURUM;   // site dosyaları
const VERI = 'atlas-veri-v1';           // tablo CSV'leri, yazı tipleri, pafta
const ONCE = ['./', 'index.html', 'atlas-veri.json', 'manifest.webmanifest', 'ikon/ikon-192.png', 'ikon/ikon-512.png', 'ikon/maskable-512.png', 'ikon/apple-touch-icon.png'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(KABUK).then(c => c.addAll(ONCE.map(u => new Request(u, {cache: 'reload'})))).then(() => self.skipWaiting()));
});
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(ks => Promise.all(ks.filter(k => k.startsWith('atlas-kabuk-') && k !== KABUK).map(k => caches.delete(k)))).then(() => self.clients.claim()));
});

const zamanAsimi = (p, ms) => Promise.race([p, new Promise((_, r) => setTimeout(() => r(new Error('zaman')), ms))]);
async function agOnce(req, ad, ms, yedek){
  const c = await caches.open(ad);
  try {
    const r = await zamanAsimi(fetch(req), ms);
    if (r && (r.ok || r.type === 'opaque')) c.put(yedek || req, r.clone()).catch(() => {});
    return r;
  } catch (err) {
    const m = await c.match(yedek || req, {ignoreSearch: true}) || await caches.match(yedek || req, {ignoreSearch: true});
    if (m) return m;
    throw err;
  }
}
async function onbellekOnce(req, ad){
  const c = await caches.open(ad); const m = await c.match(req);
  if (m) return m;
  const r = await fetch(req); if (r && (r.ok || r.type === 'opaque')) c.put(req, r.clone()).catch(() => {});
  return r;
}
async function bayatKalsin(req, ad){
  const c = await caches.open(ad); const m = await c.match(req);
  const ag = fetch(req).then(r => { if (r && (r.ok || r.type === 'opaque')) c.put(req, r.clone()).catch(() => {}); return r; }).catch(() => null);
  return m || (await ag) || Response.error();
}

self.addEventListener('fetch', e => {
  const req = e.request; if (req.method !== 'GET') return;
  const u = new URL(req.url);
  if (u.origin === location.origin){
    if (req.mode === 'navigate') { e.respondWith(agOnce(req, KABUK, 4500, new Request('./'))); return; }
    if (u.pathname.endsWith('/atlas-veri.json')) { e.respondWith(agOnce(new Request(u.origin + u.pathname), KABUK, 6000)); return; }
    if (u.pathname.endsWith('/sw.js')) return;
    e.respondWith(agOnce(req, KABUK, 6000)); return;
  }
  if (u.hostname === 'docs.google.com' && u.pathname.includes('/pub')) { e.respondWith(agOnce(new Request(req.url), VERI, 8000)); return; }
  if (u.hostname === 'fonts.googleapis.com' || u.hostname === 'fonts.gstatic.com') { e.respondWith(bayatKalsin(req, VERI)); return; }
  if (u.hostname === 'upload.wikimedia.org') { e.respondWith(onbellekOnce(req, VERI)); return; }
});
