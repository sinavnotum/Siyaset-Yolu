package io.github.sinavnotum.siyasetyolu;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Oyunu uygulama içinde gösterir. İnternet varsa sitedeki güncel sürüm alınır ve saklanır;
 * yoksa saklanan sürüm, o da yoksa uygulamaya gömülü kopya açılır.
 * Adres hep aynı olduğu için kayıtlı oyun korunur.
 */
public class MainActivity extends Activity {
    private static final String ADRES = "https://sinavnotum.github.io/Siyaset-Yolu/";
    private WebView web;

    @Override
    protected void onCreate(Bundle durum) {
        super.onCreate(durum);
        web = new WebView(this);
        WebSettings a = web.getSettings();
        a.setJavaScriptEnabled(true);
        a.setDomStorageEnabled(true);
        a.setMediaPlaybackRequiresUserGesture(false);
        a.setUseWideViewPort(true);
        a.setLoadWithOverviewMode(true);
        a.setAllowFileAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                if (r.isForMainFrame() && u.startsWith(ADRES)) return sayfa();
                return null;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (r.getUrl().toString().startsWith(ADRES)) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl()));
                } catch (Exception ignored) {
                }
                return true;
            }
        });
        setContentView(web);
        web.loadUrl(ADRES);
    }

    private WebResourceResponse sayfa() {
        File sakli = new File(getFilesDir(), "oyun.html");
        String html = null;
        try {
            HttpURLConnection b = (HttpURLConnection) new URL(ADRES + "index.html").openConnection();
            b.setConnectTimeout(3000);
            b.setReadTimeout(5000);
            b.setUseCaches(false);
            if (b.getResponseCode() == 200) {
                String gelen = oku(b.getInputStream());
                if (gelen.contains("siyasetYolu_v1") && gelen.trim().endsWith("</html>")) {
                    html = gelen;
                    try (FileOutputStream c = new FileOutputStream(sakli)) {
                        c.write(gelen.getBytes(StandardCharsets.UTF_8));
                    }
                }
            }
            b.disconnect();
        } catch (IOException ignored) {
        }
        if (html == null) {
            try {
                long kurulum = getPackageManager().getPackageInfo(getPackageName(), 0).lastUpdateTime;
                boolean yeni = sakli.exists() && sakli.lastModified() > kurulum;
                html = oku(yeni ? new FileInputStream(sakli) : getAssets().open("index.html"));
            } catch (Exception e) {
                html = "<h1>Oyun açılamadı</h1>";
            }
        }
        // Uygulamada çevrimdışı kopyayı uygulama tuttuğu için servis çalışanı kapatılır.
        html = html.replace("\"serviceWorker\" in navigator", "false");
        return new WebResourceResponse("text/html", "utf-8",
                new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
    }

    private static String oku(InputStream g) throws IOException {
        try (InputStream giris = g; ByteArrayOutputStream c = new ByteArrayOutputStream()) {
            byte[] t = new byte[16384];
            int n;
            while ((n = giris.read(t)) > 0) c.write(t, 0, n);
            return new String(c.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        moveTaskToBack(true);
    }
}
