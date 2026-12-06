const SURUM="siyaset-2c7f176862";
const DOSYALAR=["./","index.html","intro.mp4"];
const DIS=["upload.wikimedia.org","fonts.googleapis.com","fonts.gstatic.com"];
self.addEventListener("install",e=>e.waitUntil(caches.open(SURUM).then(c=>c.addAll(DOSYALAR)).then(()=>self.skipWaiting())));
self.addEventListener("activate",e=>e.waitUntil(caches.keys().then(L=>Promise.all(L.filter(k=>k.startsWith("siyaset-")&&k!==SURUM).map(k=>caches.delete(k)))).then(()=>self.clients.claim())));
const sakla=(istek,y)=>{ if(y.ok||y.type==="opaque"){ const k=y.clone(); caches.open(SURUM).then(c=>c.put(istek,k)); } return y; };
self.addEventListener("fetch",e=>{
  const r=e.request, u=new URL(r.url);
  if(r.method!=="GET"||(u.origin!==location.origin&&!DIS.includes(u.hostname))) return;
  if(u.pathname.endsWith(".mp3")) return; /* büyük müzik dosyası tarayıcıya bırakılır (aralıklı istekler) */
  /* Sayfa: önce internet (güncellemeler gelsin), yoksa önbellek. Diğerleri: önce önbellek. */
  if(r.mode==="navigate") e.respondWith(fetch(r).then(y=>sakla(r,y)).catch(()=>caches.match(r,{ignoreSearch:true}).then(y=>y||caches.match("index.html"))));
  else e.respondWith(caches.match(r).then(y=>y||fetch(r).then(z=>sakla(r,z))));
});
