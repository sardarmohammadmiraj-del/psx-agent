// Cloudflare Worker: forwards the app's requests to dps.psx.com.pk and adds the CORS header browsers need.
// 1) Create a free Cloudflare Worker, 2) paste this code, 3) deploy, 4) in the app tap Proxy and paste the worker address
//    (for example https://psx-proxy.yourname.workers.dev, with no trailing slash).
export default {
  async fetch(req) {
    const u = new URL(req.url);
    const ok = /^\/(market-watch|timeseries\/(eod|int)\/[A-Za-z0-9._&-]+)$/;
    const cors = { 'Access-Control-Allow-Origin': '*', 'Access-Control-Allow-Methods': 'GET' };
    if (req.method === 'OPTIONS') return new Response(null, { headers: cors });
    if (!ok.test(u.pathname)) return new Response('Not allowed', { status: 404, headers: cors });
    const r = await fetch('https://dps.psx.com.pk' + u.pathname, { headers: { 'User-Agent': 'Mozilla/5.0' } });
    return new Response(r.body, { status: r.status, headers: { ...cors, 'Content-Type': r.headers.get('Content-Type') || 'text/plain', 'Cache-Control': 'no-store' } });
  }
};
