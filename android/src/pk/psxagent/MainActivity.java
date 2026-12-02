package pk.psxagent;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/** Shows the PSX 3-Factor Agent web app. PSX requests are made natively, so browser CORS limits do not apply. */
public class MainActivity extends Activity {
    private static final String APP_HOST = "app.psx.local";
    private static final String PSX = "https://dps.psx.com.pk";
    private static final String NEWS = "https://news.google.com";
    private WebView web;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.parseColor("#0A1A33"));
        getWindow().setNavigationBarColor(Color.parseColor("#0A1A33"));
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0A1A33"));
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return handle(r.getUrl());
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                if (Uri.parse(url).getHost() != null && Uri.parse(url).getHost().equals(APP_HOST)) return false;
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                return true;
            }
        });
        if (b == null) web.loadUrl("https://" + APP_HOST + "/index.html");
        else web.restoreState(b);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("(function(){var s=document.getElementById('sheet');if(s&&s.style.display==='block'){s.style.display='none';return 'closed'}var p=document.getElementById('fp');if(p&&!p.hidden){p.hidden=true;return 'closed'}return 'none'})()",
            new ValueCallback<String>() {
                public void onReceiveValue(String v) {
                    if (v == null || !v.contains("closed")) finish();
                }
            });
    }

    private WebResourceResponse handle(Uri u) {
        if (!APP_HOST.equals(u.getHost())) return null;
        String path = u.getPath() == null ? "/" : u.getPath();
        try {
            if (path.equals("/") || path.equals("/index.html")) {
                return reply("text/html", "UTF-8", 200, "OK", getAssets().open("index.html"));
            }
            if (path.startsWith("/psx/") || path.startsWith("/news/rss/")) {
                String base = path.startsWith("/psx/") ? PSX : NEWS;
                String target = base + path.substring(path.indexOf('/', 1)) + (u.getEncodedQuery() != null ? "?" + u.getEncodedQuery() : "");
                HttpURLConnection c = (HttpURLConnection) new URL(target).openConnection();
                c.setConnectTimeout(10000);
                c.setReadTimeout(20000);
                c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) PSXAgent/1.0");
                c.setRequestProperty("Accept", "*/*");
                int code = c.getResponseCode();
                InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
                if (in == null) in = new ByteArrayInputStream(new byte[0]);
                String ct = c.getContentType() == null ? "text/plain" : c.getContentType();
                String mime = ct.split(";")[0].trim();
                return reply(mime, "UTF-8", code < 100 || code > 599 || (code >= 300 && code < 400) ? 502 : code, "PSX", in);
            }
        } catch (Exception e) {
            return reply("text/plain", "UTF-8", 502, "Bad Gateway", new ByteArrayInputStream(String.valueOf(e.getMessage()).getBytes()));
        }
        return reply("text/plain", "UTF-8", 404, "Not Found", new ByteArrayInputStream(new byte[0]));
    }

    private WebResourceResponse reply(String mime, String enc, int code, String reason, InputStream in) {
        Map<String, String> h = new HashMap<String, String>();
        h.put("Access-Control-Allow-Origin", "*");
        h.put("Cache-Control", "no-store");
        return new WebResourceResponse(mime, enc, code, reason, h, in);
    }
}
