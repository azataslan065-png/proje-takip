package tr.azat.projepanosu;

import android.app.Activity;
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
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

/**
 * Proje Panosu: Claude'daki canlı proje panosunu tam ekran açan kabuk.
 * - Sayfada yakınlaştırma kapalı; panonun kendi önizlemesi fotoğrafı büyütür.
 * - Claude girişi WebView çerezlerinde kalır (bir kez giriş).
 * - Video ve önizleme tam ekranı (onShowCustomView) desteklenir.
 * - Geri tuşu: tam ekrandan çık, sonra sayfada geri git, en son uygulamadan çık.
 * - Sol alttaki küçük düğme: Yenile / Chrome'da aç (giriş WebView'da olmazsa yedek yol).
 */
public class AnaEkran extends Activity {
    static final String PANO = "https://claude.ai/artifact/P6FksGq3Pzg6LoYvKQTvV6";
    WebView web;
    FrameLayout kok, tamEkranKap;
    View tamEkranGorunum;
    WebChromeClient.CustomViewCallback tamEkranGeri;
    TextView hata;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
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

        Button menu = new Button(this);
        menu.setText("⋮");
        menu.setTextSize(18);
        menu.setTextColor(Color.WHITE);
        menu.setAlpha(0.55f);
        menu.setBackgroundColor(Color.parseColor("#990f5a34"));
        menu.setContentDescription("Menü");
        int d = (int) (44 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams mp = new FrameLayout.LayoutParams(d, d, Gravity.BOTTOM | Gravity.START);
        mp.setMargins(d / 4, d / 4, d / 4, d / 2);
        kok.addView(menu, mp);
        menu.setOnClickListener(v -> {
            PopupMenu p = new PopupMenu(this, v);
            p.getMenu().add(0, 1, 0, "Yenile");
            p.getMenu().add(0, 2, 1, "Chrome'da aç");
            p.getMenu().add(0, 3, 2, "Panonun başına dön");
            p.setOnMenuItemClickListener(i -> {
                if (i.getItemId() == 1) web.reload();
                else if (i.getItemId() == 2) disariAc(web.getUrl() != null ? web.getUrl() : PANO);
                else web.loadUrl(PANO);
                return true;
            });
            p.show();
        });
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
            public void onPageFinished(WebView v, String url) { CookieManager.getInstance().flush(); }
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
