# Proje Takip — Proje Panosu uygulaması

Claude'daki canlı **Proje Panosu**nu (https://claude.ai/artifact/P6FksGq3Pzg6LoYvKQTvV6) tam ekran açan Android kabuğu.
Panodaki veriler canlıdır; uygulama yalnız sayfayı açar, güncellemek için yeni APK gerekmez.

- Panodaki "Uygulama APK" ya da bir projenin APK düğmesi dosyayı uygulamanın içinde indirir; iner inmez kurulum ekranı açılır (ilk seferde "bilinmeyen uygulamaları yükleme" izni istenir). GitHub sürüm sayfası verilirse içindeki .apk kendiliğinden bulunur; gizli depolarda bu olmaz.
- İlk açılışta Claude hesabına bir kez giriş yapılır, giriş hatırlanır. Google girişi WebView'da engellenirse e-posta koduyla giriş yapılır. Uygulamada ek düğme yok; Claude'un üst şeridi gizlenir, yenilemek için pano aşağı çekilir.
- Açılışta pano çizilene kadar "Pano yükleniyor…" göstergesi görünür.
- İndirme sürerken uygulama kapanır ya da arka plana geçerse kurulum ekranı uygulamaya dönünce açılır (24 saat içinde).
- APK inerken altta yüzdeli indirme çubuğu görünür; eski indirilen APK'lar kendiliğinden silinir.
- Simgeye uzun basınca SAHA ve Kütüphane kısayolları çıkar.
- Sayfada yakınlaştırma kapalı; geri tuşu sayfada geri gider; video ve önizleme tam ekran açılır.
- APK: GitHub Actions (`.github/workflows/apk.yml`) derler, `test` sürümüne yükler. Kök/Uygulama Merkezi'ne yüklemek AZAT'ın onayına bağlıdır.
- Test APK'sı depodaki sabit test anahtarıyla (`app/test-imza.keystore`, şifre `android`) imzalanır, böylece yeni sürümler eskisinin üstüne kurulur. Kök sürüm için ayrı, gizli bir anahtar gerekir.

## 1 Ocak 2027 eklenenler
- Panodan yeni iş verme (fotoğraflı), proje beklet/devam, başa sabitleme, devir metni kopyalama
- Tüm projelerde arama, kayıt sabitleme, karar geçmişi, "durmuş olabilir" uyarısı
- Kütüphanede haftalık özet, biten işin görselleri, test APK düğmesi; yazı boyutu
- Uygulama: panodaki "Fotoğraf ekle" dosya seçiciyi açar; her derleme `test-<no>` adıyla da saklanır

