SIRA: Claude (1 Ocak 2027, 12:00)

# DEVAM — Proje Takip (Proje Panosu APK)

## "limit" kuralı (AZAT, 2026-12-28)
AZAT tek başına "limit" / "Limit" / "LİMİT" yazarsa (yalnız bu kelime, cümle içinde değil): kredisi bitiyor demektir.
Ne yapılıyorsa hemen dur; mümkünse limiti canlı kontrol et; ayrıntılı ilerlemeyi bu dosyaya, bir `wip/` dalında yaz
(biten, yarım kalan, hataların nedeni, değişen dosyalar, geçen/kalan sınamalar, sıradaki adım, AZAT'ın kuralları).
Claude Duet ile normal Claude birbirinin yerine bu dosyadan devam eder. Kural her yeni depoya da eklenir.

## Kurallar
- Her güncelleme önce test sürümüne; köke ve Uygulama Merkezi'ne AZAT onayı olmadan hiçbir şekilde koyma.

## Durum (2026-12-30)
- Yapıldı: WebView kabuğu (AnaEkran.java), simge, GitHub Actions derlemesi, sabit test imza anahtarı (depo sırları bu bağlantıdan yazılamadı).
- Sıradaki: AZAT'ın telefonda ilk açılış ve giriş denemesi; Google girişi WebView'da olmazsa e-posta kodu. Derleme 2: sol alttaki menü kaldırıldı, Claude şeridi her zaman gizli; pano sayfası Kütüphane, denetim sohbeti düğmesi ve model ilerlemesi aldı.

## Durum (2027-01-01, "Limit" ile durdu)

### Parçalar
- Pano sayfası (claude.ai yapıtı): https://claude.ai/artifact/P6FksGq3Pzg6LoYvKQTvV6 · slug b2e4dcff-be91-48f7-a0b0-e7e047392151 · son sürüm 1798721992-28f4 (index.html + saha-ikon.ttf). Güncel kaynağı yapıttan okuyarak al.
- Veritabanı: kayit/<bolum>-<ts>, ilerleme/<bolum>, kutuphane/<bolum>-<ts>. Görevlerin yazma talimatı Claude Duet proje klasöründe: ilerleme-sayfasi/TALIMAT.md.
- Android kabuğu: bu depo, main. Test sürümü: releases/tag/test, dosya Proje-Panosu-Test.apk.

### Bitenler
- Pano: TV sekmesi oynatıcısının birebir kopyası; canlı akış (Canlı rozeti, saniyeli zaman, yeni kayıt bildirimi, aşağı çekip yenile); model vitrininde toplam ve grup ilerleme çubukları; panonun kendi sekmesi gizli (ilerleme/proje-panosu gizli:true); Kütüphane sekmesi ve projeye "Biten işler (N)" düğmesi; başlıkta "Denetim sohbeti" (ilerleme.sohbet, SAHA ve Yalıkent'e yazıldı).
- "Uygulama APK" düğmesi o projenin kendi uygulamasının APK'sına gider (ilerleme.apk.url). Yoksa soluk durur, dokununca "APK henüz yok" der. Panonun kendi APK'sı Kütüphane'de ayrı düğme.
- Derleme 2 (aa22149): sol alttaki ⋮ menü kaldırıldı, Claude şeridi hep gizli.
- Derleme 3 (f78b32a, Actions 52967986716 başarılı, 42,9 KB): .apk ya da GitHub sürüm bağlantısı uygulama içinde DownloadManager ile iner, bitince kurulum ekranı açılır (ApkDosyasi sağlayıcısı, REQUEST_INSTALL_PACKAGES, ilk seferde "bilinmeyen uygulamaları yükleme" izni). target=_blank bağlantıları onCreateWindow ile yakalanır. Telefonda henüz denenmedi.

### Değişen dosyalar
- app/src/main/java/tr/azat/projepanosu/AnaEkran.java, app/src/main/java/tr/azat/projepanosu/ApkDosyasi.java (yeni), app/src/main/AndroidManifest.xml, README.md
- Pano yapıtı: index.html

### Karar (AZAT, 1 Ocak 2027)
"Bunu hızlı test ve ilgili uygulamanın ilerlemesini detaylı görmek için tasarladık. Söz konusu kök sürüm buradan indirilemez; sadece test APK, kontrol için erişilebilir olacak."
- "Uygulama APK" düğmesi test APK'sını doğrudan indirir; Uygulama Merkezi'ni açmaz.
- Sayfa bunu zorlar (`testApk`, index.html): GitHub'da "apk", "kok", "latest" sürümü ya da Uygulama Merkezi adresi yazılırsa düğme kapalı kalır.
- SAHA bağlı: godot-deneme/SAHA-Godot.apk (sürüm 45). Yalıkent BAĞLI DEĞİL: dosya yalnız Duet proje klasöründe (11. test APK'sı), ayrıca telefonda açılışta kapanıyor. Açılan sürüm çıkınca GTA deposunda test sürümüne konup ilerleme/yalikent.apk {ad, boyut, url} yazılır ("apk" etiketi kullanılmaz, o kök).
- Kural (AZAT, 1 Ocak 2027): hangi sohbet, proje, depo olursa olsun (sonradan açılanlar dahil) foto, video ve açıklama anında panoya yazılır.
- Yazma talimatının TEK güncel hâli artık panonun içinde: yapıt b2e4dcff…, dosya TALIMAT.md (read_file ile okunur; kopyası bu dalda). Duet klasöründeki eski dosya geçersiz, oradan buna yönlendirilmeli.
- Video önizlemesi (sürüm 1798795086-03a5): Android'in gerilmiş boş video simgesi görünüyordu. Karoda artık kapak fotoğrafı var (medya.kapak; eski 21 video index.html KAPAK listesinde), kapak yoksa kare videodan çıkarılır. Bilgisayarda denendi, telefonda AZAT'ın bakması bekleniyor.
- Biten projeye yeni kayıt gelirse sekmesi geri gelir.

### Sıradaki adım
1. (BİTTİ) Karar sayfaya işlendi. Kalan: çalışan Yalıkent test APK'sını bağla.
2. (BİTTİ 1 Ocak 12:04) AZAT derleme 3'ü denedi: SAHA APK'sı uygulama içinde indi, kurulum ekranı açıldı.
3. Bu makinede öykünücü ya da tarayıcı yoktu; kare ve video AZAT'ın telefonundan gelir.

### Diğer kurallar
- Türkçe yaz. Bütün akışı uçtan uca kontrol et. Deneme karelerini ve ilgili videoyu sohbete dosya olarak gönder.
- Domuz görseli yok. AZAT'ın örnek olarak verdiği Puan Tablosu index.html'i hiçbir yere yüklenmez.

## 1 Ocak 2027 (12:45) — derleme 4
- AZAT: "Biz sadece proje takip uygulamasını geliştireceğiz." (bu işte Yalıkent APK bağlama işi yapılmayacak)
- main a638658, Actions derleme 4 başarılı: açılış yükleniyor göstergesi; bekleyen APK kurulumu uygulamaya dönünce açılır. Telefonda denenmedi.
- Sırada: AZAT numaralı öneri listesinden seçecek.

## 1 Ocak 2027 (12:50) — AZAT seçimi: 1-2-3-5-6-10-11 yapıldı
- Uygulama (main 89f3bb1, derleme 5 başarılı, telefonda denenmedi): indirme çubuğu, simge kısayolları (SAHA, Beklenenler, Kütüphane), eski APK temizliği.
- Pano (sürüm 1798796587-1469): karar düğmeleri (karar/ koleksiyonu), Beklenenler sekmesi, Yeni rozeti (apk.surum), süzgeç düzeltmesi. Tarayıcıda örnek veriyle denendi.
- Kararlar kendiliğinden iletilmez: her görev işe başlarken karar/ koleksiyonunu okur (TALIMAT.md madde 0).
- İşlenmemiş: saha 1, yalikent 2 karar (o projelerin görevleri işleyecek).

## 1 Ocak 2027 (14:00) — Beklenenler kaldırıldı, Kütüphane yenilendi
- Pano sürümü 1798800965-225f: Beklenenler sekmesi yok (Durum sekmesindeki maddeler ve düğmeler duruyor). Kütüphane: proje başına tek kart, dokununca biten işler; Kütüphane içindeki pano APK düğmesi kaldırıldı (yeni sürümde başlıkta çıkar).
- main 1b3e265, derleme 6 başarılı: Beklenenler kısayolu yok. Telefonda denenmedi.

## 1 Ocak 2027, 14:13 — derleme 7
- İstek: "Bildirim hariç hepsini uygula, ardından APK'yi ver" (1-9, 11-16 numaralı öneriler).
- Biten: pano sayfası (sürüm 1798801915-659f) ve TALIMAT.md güncellendi; uygulamaya dosya seçici; derleme arşivi test-<no>. main 475481e, Actions derlemesi 7 başarılı.
- 13 (yeni işareti) zaten vardı (sekmedeki "N yeni").
- Sınama: başsız tarayıcı, örnek veri, hepsi geçti. Telefonda denenmedi (fotoğraf seçici, pano kopyalama, indirme çubuğu, kısayollar).
- Sırada: AZAT'ın telefon denemesi. Köke geçiş onaysız yapılmaz.

## 1 Ocak 2027, 16:21 — okuma, Toprak/Ekin, görev (Toprak)
- Biten: pano sayfası 1798809619-cde7 + TALIMAT.md (isci, kime, alan alanları). APK değişmedi. Tarayıcı sınamaları geçti, telefonda denenmedi.
- Bekleyen karar: AZAT otomatik görev kontrolü (zamanlanmış görev) istiyor mu, ne sıklıkla. Onaysız kurulmadı.
