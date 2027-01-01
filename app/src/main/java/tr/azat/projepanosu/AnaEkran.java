package tr.azat.projepanosu;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.database.Cursor;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.widget.Toast;
import androidx.webkit.ScriptHandler;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import java.util.Collections;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;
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
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/**
 * Proje Panosu: Claude'daki canlı proje panosunu tam ekran açan kabuk.
 * - Sayfada yakınlaştırma kapalı; panonun kendi önizlemesi fotoğrafı büyütür.
 * - Claude girişi WebView çerezlerinde kalır (bir kez giriş).
 * - Video ve önizleme tam ekranı (onShowCustomView) desteklenir.
 * - Geri tuşu: tam ekrandan çık, sonra sayfada geri git, en son uygulamadan çık.
 * - Ekranda uygulamaya ait düğme yok; yenilemek için panoyu aşağı çek.
 * - APK bağlantıları (.apk dosyası ya da GitHub sürüm sayfası) uygulamanın içinde indirilir,
 *   iner inmez Android'in kurulum ekranı açılır. Sürüm sayfası verilirse içindeki .apk kendiliğinden bulunur.
 */
public class AnaEkran extends Activity {
    static final String PANO = "https://claude.ai/artifact/P6FksGq3Pzg6LoYvKQTvV6";
    WebView web;
    FrameLayout kok, tamEkranKap;
    View tamEkranGorunum;
    WebChromeClient.CustomViewCallback tamEkranGeri;
    TextView hata;
    LinearLayout yukleniyor;
    int yuklemeNo = 0;
    boolean sayfaBitti, ekranda;
    LinearLayout indirmeKutu;
    TextView indirmeYazi;
    ProgressBar indirmeCubuk;
    ScriptHandler hedefBetigi;
    SharedPreferences ayar;
    ValueCallback<Uri[]> dosyaBekleyen;
    static final int DOSYA_ISTEK = 7;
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
        hata.setOnClickListener(v -> { hata.setVisibility(View.GONE); yuklemeBasladi(); web.reload(); });
        kok.addView(hata, new FrameLayout.LayoutParams(-1, -1));

        /* Açılış göstergesi: pano çizilene kadar siyah ekran yerine bu görünür. */
        yukleniyor = new LinearLayout(this);
        yukleniyor.setOrientation(LinearLayout.VERTICAL);
        yukleniyor.setGravity(Gravity.CENTER);
        yukleniyor.setBackgroundColor(Color.parseColor("#0c1210"));
        yukleniyor.setClickable(true);
        yukleniyor.addView(new ProgressBar(this));
        TextView yazi = new TextView(this);
        yazi.setText("Pano yükleniyor…");
        yazi.setTextColor(Color.WHITE);
        yazi.setTextSize(16);
        yazi.setGravity(Gravity.CENTER);
        yazi.setPadding(0, 32, 0, 0);
        yukleniyor.addView(yazi, new LinearLayout.LayoutParams(-1, -2));
        kok.addView(yukleniyor, new FrameLayout.LayoutParams(-1, -1));

        /* İndirme çubuğu: ekranın altında, yalnız APK inerken görünür. */
        indirmeKutu = new LinearLayout(this);
        indirmeKutu.setOrientation(LinearLayout.VERTICAL);
        indirmeKutu.setBackgroundColor(Color.parseColor("#0f5a34"));
        int b1 = (int) (14 * getResources().getDisplayMetrics().density);
        indirmeKutu.setPadding(b1, b1, b1, b1);
        indirmeYazi = new TextView(this);
        indirmeYazi.setTextColor(Color.WHITE);
        indirmeYazi.setTextSize(15);
        indirmeKutu.addView(indirmeYazi);
        indirmeCubuk = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        indirmeCubuk.setMax(100);
        indirmeKutu.addView(indirmeCubuk, new LinearLayout.LayoutParams(-1, -2));
        indirmeKutu.setVisibility(View.GONE);
        kok.addView(indirmeKutu, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));

        setContentView(kok);
        if (ayar.getLong("indirme", -1) == -1) eskiApkleriSil(60L * 60 * 1000);
        IntentFilter f = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (android.os.Build.VERSION.SDK_INT >= 33) registerReceiver(indirmeBitti, f, Context.RECEIVER_EXPORTED);
        else registerReceiver(indirmeBitti, f);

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
        s.setSupportMultipleWindows(true); // target=_blank bağlantıları da yakalanır (APK düğmesi, denetim sohbeti)
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                // Panonun kendi çerçevesindeki iç gezinmeler (about:, blob: vb.) olduğu gibi kalır; yalnız APK bağlantısı yakalanır.
                if (!r.isForMainFrame() && !apkBaglantisi(r.getUrl())) return false;
                return !uygulamadaKalir(r.getUrl()) && yonlendir(r.getUrl());
            }
            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) { yuklemeBitti(); hata.setVisibility(View.VISIBLE); }
            }
            @Override
            public void onPageFinished(WebView v, String url) {
                CookieManager.getInstance().flush();
                v.evaluateJavascript(SERIT_GIZLE, null);
                sayfaBitti = true;
            }
        });
        web.setDownloadListener((url, ua, cd, mime, len) -> {
            boolean apk = "application/vnd.android.package-archive".equals(mime) || url.toLowerCase().contains(".apk")
                    || (cd != null && cd.toLowerCase().contains(".apk"));
            if (apk) apkIndir(url); else disariAc(url);
        });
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
            /* Panodaki "Fotoğraf ekle": telefonun dosya seçicisini açar. */
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> sonuc, FileChooserParams p) {
                if (dosyaBekleyen != null) dosyaBekleyen.onReceiveValue(null);
                dosyaBekleyen = sonuc;
                try { startActivityForResult(p.createIntent(), DOSYA_ISTEK); }
                catch (Exception e) { dosyaBekleyen = null; uyar("Dosya seçici açılamadı."); return false; }
                return true;
            }
            /* Yeni pencere isteyen bağlantı (target=_blank): adresi yakala, yeni pencere açma. */
            @Override
            public boolean onCreateWindow(WebView v, boolean dialog, boolean jest, Message sonuc) {
                WebView gecici = new WebView(AnaEkran.this);
                gecici.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView g, WebResourceRequest r) {
                        Uri u = r.getUrl();
                        if (uygulamadaKalir(u)) web.loadUrl(u.toString()); else yonlendir(u);
                        g.destroy();
                        return true;
                    }
                });
                ((WebView.WebViewTransport) sonuc.obj).setWebView(gecici);
                sonuc.sendToTarget();
                return true;
            }
        });

        yuklemeBasladi();
        if (b != null) web.restoreState(b); else { hedefAyarla(getIntent()); web.loadUrl(PANO); }
    }

    @Override
    protected void onActivityResult(int istek, int kod, Intent veri) {
        super.onActivityResult(istek, kod, veri);
        if (istek != DOSYA_ISTEK || dosyaBekleyen == null) return;
        dosyaBekleyen.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(kod, veri));
        dosyaBekleyen = null;
    }

    /* Simgedeki kısayollar: hedef sekme, sayfa betiklerinden önce panonun çerçevesine yazılır. */
    void hedefAyarla(Intent i) {
        String h = i == null ? null : i.getStringExtra("hedef");
        if (hedefBetigi != null) { hedefBetigi.remove(); hedefBetigi = null; }
        if (h != null && h.matches("[a-z0-9_-]{1,40}") && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT))
            hedefBetigi = WebViewCompat.addDocumentStartJavaScript(web,
                    "if(window!==window.top)window.__panoHedef='" + h + "';", Collections.singleton("*"));
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        if (i.getStringExtra("hedef") == null) return;
        hedefAyarla(i);
        yuklemeBasladi();
        web.loadUrl(PANO);
    }

    /* İndirme klasöründe verilen süreden eski APK'ları siler. */
    void eskiApkleriSil(long yas) {
        File klasor = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        File[] L = klasor == null ? null : klasor.listFiles();
        if (L == null) return;
        for (File f : L)
            if (f.getName().toLowerCase().endsWith(".apk") && System.currentTimeMillis() - f.lastModified() >= yas) f.delete();
    }

    /* Bekleyen indirmeyi yarım saniyede bir yoklar; bitince kurulum ekranına geçer. */
    final Runnable indirmeIzle = new Runnable() {
        @Override
        public void run() {
            ana.removeCallbacks(this);
            long id = ayar.getLong("indirme", -1);
            if (id == -1 || !ekranda) { indirmeKutu.setVisibility(View.GONE); return; }
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            try (Cursor k = dm.query(new DownloadManager.Query().setFilterById(id))) {
                if (k != null && k.moveToFirst()) {
                    int durum = k.getInt(k.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                    if (durum != DownloadManager.STATUS_SUCCESSFUL && durum != DownloadManager.STATUS_FAILED) {
                        long inen = k.getLong(k.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                        long top = k.getLong(k.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                        int yuzde = top > 0 ? (int) (inen * 100 / top) : 0;
                        indirmeCubuk.setIndeterminate(top <= 0);
                        indirmeCubuk.setProgress(yuzde);
                        indirmeYazi.setText(durum == DownloadManager.STATUS_PAUSED ? "İndirme bekliyor, bağlantı aranıyor…"
                                : "APK indiriliyor" + (top > 0 ? " %" + yuzde : "…"));
                        indirmeKutu.setVisibility(View.VISIBLE);
                        ana.postDelayed(this, 500);
                        return;
                    }
                }
            } catch (Exception ignored) { }
            indirmeKutu.setVisibility(View.GONE);
            bekleyeniKur();
        }
    };

    /* Göstergeyi açar; pano çerçevesi yerine oturunca (giriş gibi başka sayfalarda sayfa bitince), en geç 20 sn'de kapatır. */
    void yuklemeBasladi() {
        sayfaBitti = false;
        yukleniyor.setVisibility(View.VISIBLE);
        yuklemeyiYokla(++yuklemeNo, 0);
    }

    void yuklemeyiYokla(final int no, final int deneme) {
        ana.postDelayed(() -> {
            if (no != yuklemeNo) return;
            if (deneme >= 50) { yuklemeBitti(); return; }
            if (!sayfaBitti) { yuklemeyiYokla(no, deneme + 1); return; }
            web.evaluateJavascript(PANO_HAZIR, sonuc -> {
                if (no != yuklemeNo) return;
                // Çerçeve oturduktan sonra içeriğin çizilmesi için kısa bir pay.
                if ("true".equals(sonuc)) ana.postDelayed(() -> { if (no == yuklemeNo) yuklemeBitti(); }, 800);
                else yuklemeyiYokla(no, deneme + 1);
            });
        }, 400);
    }

    void yuklemeBitti() {
        yuklemeNo++;
        yukleniyor.setVisibility(View.GONE);
    }

    static final String PANO_HAZIR = "(function(){if(!/^\\/artifact\\//.test(location.pathname))return true;"
        + "return Array.prototype.some.call(document.querySelectorAll('iframe'),function(i){return i.style.position==='fixed'})})()";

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

    /* Claude ve girişi uygulamada kalır. */
    static boolean uygulamadaKalir(Uri u) {
        String h = u.getHost() == null ? "" : u.getHost();
        if (!"https".equals(u.getScheme()) || apkBaglantisi(u)) return false;
        return h.equals("claude.ai") || h.endsWith(".claude.ai") || h.endsWith("anthropic.com") || h.endsWith("claudeusercontent.com")
                || h.equals("accounts.google.com") || h.endsWith(".google.com") || h.endsWith("gstatic.com");
    }

    /* .apk dosyası ya da GitHub sürüm sayfası mı? */
    static boolean apkBaglantisi(Uri u) {
        String yol = u.getPath() == null ? "" : u.getPath().toLowerCase();
        if (yol.endsWith(".apk")) return true;
        return "github.com".equals(u.getHost()) && yol.matches("^/[^/]+/[^/]+/releases/(tag/[^/]+|latest|download/[^/]+/[^/]+)/?$");
    }

    /* Uygulamada kalmayan adres: APK ise içeride indir, değilse tarayıcıda aç. Her zaman true döner. */
    boolean yonlendir(Uri u) {
        if ("https".equals(u.getScheme()) && apkBaglantisi(u)) apkIndir(u.toString()); else disariAc(u.toString());
        return true;
    }

    static final String APK_TUR = "application/vnd.android.package-archive";
    final Handler ana = new Handler(Looper.getMainLooper());

    void uyar(String m) { ana.post(() -> Toast.makeText(this, m, Toast.LENGTH_LONG).show()); }

    /* Sürüm sayfasıysa GitHub'dan .apk dosyasının doğrudan adresini bulur, sonra indirir. */
    void apkIndir(String adres) {
        uyar("APK indiriliyor…");
        new Thread(() -> {
            try {
                String dogrudan = adres;
                Uri u = Uri.parse(adres);
                String yol = u.getPath() == null ? "" : u.getPath();
                if ("github.com".equals(u.getHost()) && (yol.contains("/releases/tag/") || yol.matches("^/[^/]+/[^/]+/releases/latest/?$"))) {
                    String[] p = yol.split("/");
                    String api = "https://api.github.com/repos/" + p[1] + "/" + p[2] + "/releases/"
                            + (yol.contains("/tag/") ? "tags/" + p[5] : "latest");
                    dogrudan = null;
                    HttpURLConnection c = (HttpURLConnection) new URL(api).openConnection();
                    c.setRequestProperty("Accept", "application/vnd.github+json");
                    c.setConnectTimeout(15000); c.setReadTimeout(15000);
                    if (c.getResponseCode() == 200) {
                        InputStream in = c.getInputStream();
                        java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
                        byte[] t = new byte[8192]; int n; while ((n = in.read(t)) > 0) o.write(t, 0, n);
                        JSONArray varliklar = new JSONObject(o.toString("UTF-8")).getJSONArray("assets");
                        for (int i = 0; i < varliklar.length(); i++) {
                            JSONObject v = varliklar.getJSONObject(i);
                            if (v.getString("name").toLowerCase().endsWith(".apk")) { dogrudan = v.getString("browser_download_url"); break; }
                        }
                    }
                    c.disconnect();
                    if (dogrudan == null) {
                        uyar("Bu sürümde APK bulunamadı ya da depo gizli. Sürüm sayfası tarayıcıda açılıyor.");
                        ana.post(() -> disariAc(adres));
                        return;
                    }
                }
                final String son = dogrudan;
                ana.post(() -> indirmeyiBaslat(son));
            } catch (Exception e) {
                uyar("APK indirilemedi: " + e.getMessage());
            }
        }).start();
    }

    void indirmeyiBaslat(String adres) {
        try {
            String ad = Uri.parse(adres).getLastPathSegment();
            if (ad == null || !ad.toLowerCase().endsWith(".apk")) ad = "indirilen.apk";
            File klasor = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            long onceki = ayar.getLong("indirme", -1);
            if (onceki != -1) dm.remove(onceki);
            eskiApkleriSil(0);
            File eski = new File(klasor, ad);
            if (eski.exists()) eski.delete();
            DownloadManager.Request q = new DownloadManager.Request(Uri.parse(adres))
                    .setTitle(ad)
                    .setDescription("Proje Panosu")
                    .setMimeType(APK_TUR)
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, ad);
            String cerez = CookieManager.getInstance().getCookie(adres);
            if (cerez != null) q.addRequestHeader("Cookie", cerez);
            // Bekleyen kurulum kalıcı yazılır: uygulama kapansa da sonraki açılışta kurulum ekranı gelir.
            ayar.edit().putLong("indirme", dm.enqueue(q)).putLong("indirmeZamani", System.currentTimeMillis())
                    .putBoolean("izinSoruldu", false).apply();
            indirmeIzle.run();
            uyar(ad + " iniyor. Bitince kurulum ekranı açılacak.");
        } catch (Exception e) {
            uyar("İndirme başlatılamadı: " + e.getMessage());
        }
    }

    final BroadcastReceiver indirmeBitti = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            long id = i.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            // Uygulama arka plandaysa Android kurulum ekranını açtırmaz; onResume'da açılır.
            if (id != -1 && id == ayar.getLong("indirme", -1) && ekranda) bekleyeniKur();
        }
    };

    /* Bekleyen indirme bittiyse Android'in kurulum ekranını açar; bilinmeyen uygulama izni yoksa önce (bir kez) izin ekranını açar. */
    void bekleyeniKur() {
        long id = ayar.getLong("indirme", -1);
        if (id == -1) return;
        // Bir günden eski indirme kendiliğinden kurulmaya kalkmasın.
        if (System.currentTimeMillis() - ayar.getLong("indirmeZamani", 0) > 24L * 60 * 60 * 1000) { bekleyeniSil(); return; }
        DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        try (Cursor k = dm.query(new DownloadManager.Query().setFilterById(id))) {
            if (k == null || !k.moveToFirst()) { bekleyeniSil(); return; } // indirme iptal edilmiş
            int durum = k.getInt(k.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
            if (durum == DownloadManager.STATUS_FAILED) { bekleyeniSil(); uyar("APK inemedi. Bağlantıyı kontrol edip yeniden dene."); return; }
            if (durum != DownloadManager.STATUS_SUCCESSFUL) return; // hâlâ iniyor
            String yer = k.getString(k.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI));
            File f = yer == null ? null : new File(Uri.parse(yer).getPath());
            if (f == null || !f.exists()) { bekleyeniSil(); return; }
            kur(f);
        } catch (Exception e) {
            bekleyeniSil();
            uyar("APK açılamadı: " + e.getMessage());
        }
    }

    void bekleyeniSil() { ayar.edit().remove("indirme").remove("indirmeZamani").remove("izinSoruldu").apply(); }

    void kur(File f) {
        if (android.os.Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            if (ayar.getBoolean("izinSoruldu", false)) return;
            ayar.edit().putBoolean("izinSoruldu", true).apply();
            uyar("Kurmak için Proje Panosu'na \"bilinmeyen uygulamaları yükleme\" izni ver, sonra geri dön.");
            try { startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()))); }
            catch (Exception e) { uyar("İzin ekranı açılamadı."); }
            return; // onResume'da izin verildiyse kurulum açılır
        }
        bekleyeniSil();
        Uri u = Uri.parse("content://" + getPackageName() + ".apk/" + Uri.encode(f.getName()));
        Intent k = new Intent(Intent.ACTION_VIEW).setDataAndType(u, APK_TUR)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try { startActivity(k); } catch (Exception e) { uyar("Kurulum ekranı açılamadı: " + e.getMessage()); }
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
    @Override protected void onPause() { ekranda = false; super.onPause(); CookieManager.getInstance().flush(); web.onPause(); }
    @Override protected void onResume() {
        super.onResume(); web.onResume();
        ekranda = true;
        indirmeIzle.run();
    }
    @Override protected void onDestroy() {
        yuklemeNo++; // bekleyen yoklamaları durdur
        ana.removeCallbacks(indirmeIzle);
        try { unregisterReceiver(indirmeBitti); } catch (Exception ignored) { }
        super.onDestroy();
    }
}
