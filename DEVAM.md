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

### Bekleyen karar (AZAT'ta)
"Uygulama APK" düğmesi her projede o uygulamanın Uygulama Merkezi sayfasını mı açsın, yoksa test APK'sı GitHub'a mı konsun?
- AZAT'ın 4 Aralık kuralı: test APK'ları GitHub'da yayınlanmaz, uygulamalara yalnız Uygulama Merkezi bağlantısıyla erişilir.
- AZAT Yalıkent için "Koy" demişti, ama soru bu kural hatırlanmadan sorulmuştu; yükleme yapılmadı. Duet oturumunda GitHub sürümü açmak da engelli (403).
- Öneri: Uygulama Merkezi sayfasını açsın. Yalıkent 6. test APK'sı yalnız Duet proje klasöründe (yalikent/adim4/Yalikent-Godot-Test-6.apk, 368 MB).
- Not: SAHA'nın sürüm 44 test APK'sı saha deposunda herkese açık sürümde (godot-deneme); onu SAHA görevi koydu.

### Sıradaki adım
1. AZAT'ın cevabına göre: Uygulama Merkezi seçilirse ilerleme belgesine mağaza bağlantısı alanı ekle, düğmeyi ona bağla, TALIMAT.md'yi güncelle, her projenin bağlantısını yaz.
2. AZAT telefonda derleme 3'ü dener: düğmeye dokun, iniyor mu, kurulum ekranı açılıyor mu.
3. Bu makinede öykünücü ya da tarayıcı yoktu; kare ve video AZAT'ın telefonundan gelir.

### Diğer kurallar
- Türkçe yaz. Bütün akışı uçtan uca kontrol et. Deneme karelerini ve ilgili videoyu sohbete dosya olarak gönder.
- Domuz görseli yok. AZAT'ın örnek olarak verdiği Puan Tablosu index.html'i hiçbir yere yüklenmez.
