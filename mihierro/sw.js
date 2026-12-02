/* Mi Hierro: guarda la app en el móvil para que abra sin conexión. */
var C="mihierro-2e11c002",A=["./", "index.html", "manifest.webmanifest", "icon-180.png", "icon-192.png", "icon-512.png", "fonts/barlow-latin-400-normal.woff2", "fonts/barlow-latin-500-normal.woff2", "fonts/barlow-latin-600-normal.woff2", "fonts/barlow-condensed-latin-600-normal.woff2", "fonts/barlow-condensed-latin-700-normal.woff2"];
self.addEventListener("install",function(e){e.waitUntil(caches.open(C).then(function(c){return c.addAll(A)}).then(function(){return self.skipWaiting()}))});
self.addEventListener("activate",function(e){e.waitUntil(caches.keys().then(function(ks){return Promise.all(ks.filter(function(k){return k.indexOf("mihierro-")===0&&k!==C}).map(function(k){return caches.delete(k)}))}).then(function(){return self.clients.claim()}))});
self.addEventListener("fetch",function(e){
  var r=e.request,u=new URL(r.url);if(r.method!=="GET"||u.origin!==location.origin||u.pathname.indexOf(new URL("./",location.href).pathname)!==0)return;
  if(r.mode==="navigate"){
    e.respondWith(fetch(r).then(function(x){var y=x.clone();caches.open(C).then(function(c){c.put("index.html",y)});return x}).catch(function(){return caches.open(C).then(function(c){return c.match("index.html")})}));
    return;
  }
  e.respondWith(caches.open(C).then(function(c){return c.match(r)}).then(function(m){return m||fetch(r)}));
});
