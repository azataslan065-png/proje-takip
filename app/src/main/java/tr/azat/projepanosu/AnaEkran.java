package tr.azat.projepanosu;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * Proje Panosu: Claude'daki canlı proje panosunu tam ekran açan kabuk.
 * - Sayfada yakınlaştırma kapalı; panonun kendi önizlemesi fotoğrafı büyütür.
 * - Claude girişi WebView çerezlerinde kalır (bir kez giriş).
 * - Video ve önizleme tam ekranı (onShowCustomView) desteklenir.
 * - Geri tuşu: tam ekrandan çık, sonra sayfada geri git, en son uygulamadan çık.
 * - Ekranda uygulamaya ait düğme yok; yenilemek için panoyu aşağı çek.
 */
public class AnaEkran extends Activity {
    static final String PANO = "https://claude.ai/artifact/P6FksGq3Pzg6LoYvKQTvV6";
    WebView web;
    FrameLayout kok, tamEkranKap;
    View tamEkranGorunum;
    WebChromeClient.CustomViewCallback tamEkranGeri;
    TextView hata;
    SharedPreferences ayar;
    /* Claude'un üst şeridini gizler: pano sayfasındaki en büyük çerçeveyi (panonun kendisi) ekranın tamamına yayar.
       Yalnız /artifact/ adreslerinde çalışır; giriş sayfalarına dokunmaz. */
    static final String SERIT_GIZLE = "(function(){if(window.__panoTam)return;window.__panoTam=1;"
        + "function f(){if(!/^\\/artifact\\//.test(location.pathname))return;var en=null,ea=0;document.querySelectorAll('iframe').forEach(function(i){var r=i.getBoundingClientRect(),a=r.width*r.height;if(a>ea){ea=a;en=i}});"
        + "if(!en||ea<innerWidth*innerHeight*0.25)return;var s=en.style;if(s.getPropertyValue('position')==='fixed')return;"
        + "['position:fixed','top:0','left:0','right:0','bottom:0','width:100vw','height:100vh','max-width:none','max-height:none','z-index:2147483646','border:0','border-radius:0','transform:none'].forEach(function(k){var p=k.split(':');s.setProperty(p[0],p[1],'important')});"
        + "document.documentElement.style.background='#000';document.body.style.background='#000'}"
        + "f();setInterval(f,700)})();";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ayar = getSharedPreferences("pano", MODE_PRIVATE);
        kok = new FrameLayout(this);
        kok.setBackgroundColor(Color.BLACK);
        web = new WebView(this);
        kok.addView(web, new FrameLayout.LayoutParams(-1, -1));
        tamEkranKap = new FrameLayout(this);
        tamEkranKap.setBackgroundColor(Color.BLACK);
        tamEkranKap.setVisibility(View.GONE);
        kok.addView(tamEkranKap, new FrameLayout.LayoutParams(-1, -1));

        hata = new TextView(this);
        hata.setText("Bağlantı yok. Yenilemek için dokun.");
        hata.setTextColor(Color.WHITE);
        hata.setTextSize(17);
        hata.setGravity(Gravity.CENTER);
        hata.setBackgroundColor(Color.parseColor("#0c1210"));
        hata.setVisibility(View.GONE);
        hata.setOnClickListener(v -> { hata.setVisibility(View.GONE); web.reload(); });
        kok.addView(hata, new FrameLayout.LayoutParams(-1, -1));

        setContentView(kok);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setTextZoom(100);
        s.setSupportMultipleWindows(false);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                String h = u.getHost() == null ? "" : u.getHost();
                String sema = u.getScheme() == null ? "" : u.getScheme();
                if (!sema.equals("https")) { disariAc(u.toString()); return true; }
                // Claude ve girişi uygulamada kalır; GitHub (APK indirme) gibi diğer siteler tarayıcıda açılır.
                if (h.equals("claude.ai") || h.endsWith(".claude.ai") || h.endsWith("anthropic.com") || h.endsWith("claudeusercontent.com")
                        || h.equals("accounts.google.com") || h.endsWith(".google.com") || h.endsWith("gstatic.com")) return false;
                disariAc(u.toString());
                return true;
            }
            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) hata.setVisibility(View.VISIBLE);
            }
            @Override
            public void onPageFinished(WebView v, String url) {
                CookieManager.getInstance().flush();
                v.evaluateJavascript(SERIT_GIZLE, null);
            }
        });
        web.setDownloadListener((url, ua, cd, mime, len) -> disariAc(url));
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback cb) {
                if (tamEkranGorunum != null) { cb.onCustomViewHidden(); return; }
                tamEkranGorunum = view;
                tamEkranGeri = cb;
                tamEkranKap.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                tamEkranKap.setVisibility(View.VISIBLE);
                web.setVisibility(View.INVISIBLE);
                sistemCubuklari(false);
            }
            @Override
            public void onHideCustomView() { tamEkrandanCik(); }
        });

        if (b != null) web.restoreState(b); else web.loadUrl(PANO);
    }

    void tamEkrandanCik() {
        if (tamEkranGorunum == null) return;
        tamEkranKap.removeView(tamEkranGorunum);
        tamEkranKap.setVisibility(View.GONE);
        tamEkranGorunum = null;
        web.setVisibility(View.VISIBLE);
        sistemCubuklari(true);
        if (tamEkranGeri != null) { tamEkranGeri.onCustomViewHidden(); tamEkranGeri = null; }
    }

    void sistemCubuklari(boolean goster) {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c == null) return;
            if (goster) c.show(WindowInsets.Type.systemBars());
            else { c.hide(WindowInsets.Type.systemBars()); c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE); }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(goster ? 0
                    : View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    void disariAc(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ignored) { }
    }

    @Override
    public void onBackPressed() {
        if (tamEkranGorunum != null) { tamEkrandanCik(); return; }
        if (web.canGoBack()) { web.goBack(); return; }
        super.onBackPressed();
    }

    @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); web.saveState(o); }
    @Override protected void onPause() { super.onPause(); CookieManager.getInstance().flush(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
}
