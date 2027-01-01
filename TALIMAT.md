# Proje Panosu: yazma talimatı
AZAT'ın kuralı (1 Ocak 2027): Hangi sohbet, hangi proje, hangi depo olursa olsun (sonradan açılanlar dahil), geliştirilen projenin fotoğrafı, videosu ve açıklaması iş ilerledikçe ANINDA bu panoya yazılır. İş bitince topluca değil, her adım bitince.

Pano: https://claude.ai/artifact/P6FksGq3Pzg6LoYvKQTvV6 · slug `b2e4dcff-be91-48f7-a0b0-e7e047392151`
Araçlar: `upload_asset` (dosya yükler, `opaque_id` verir), `db_get`, `db_write`. Sayfayı yeniden yayınlamak GEREKMEZ; yazılan kayıt açık ekranda kendiliğinden görünür.

## Proje adı (bolum)
Küçük harf, rakam ve tire: `saha`, `yalikent`, `koy-hayati`, `model-uretme`… Yeni projede depo adını kullan. İlk kayıtla sekmesi kendiliğinden açılır. Görünen adı `ilerleme/<bolum>.ad` belirler.

## 1. Her adımda: kayıt (`kayit/<bolum>-<ts>`, op `set`)
`ts` = o anki zaman, milisaniye.
{"bolum":"saha","kim":"Claude","etiket":"Sürüm 45","baslik":"Kısa başlık","metin":"Ne yapıldı, telefonda denendi mi. Paragraf arası boş satır.","ts":1798790000000,"tur":"yenilik",
 "medya":[{"id":"<foto>","tur":"foto","not":"Kısa açıklama"},
          {"id":"<video>","tur":"video","kapak":"<kapak foto id>","sure":8,"not":"Kısa açıklama"}]}
- `tur`: yenilik, duzeltme, hata, apk. `kim`: Claude, Gemini, Groq, Nöbetçi, AZAT.
- Fotoğraf koyunca ilgili videoyu da koy.
- Videonun `kapak`ı: `ffmpeg -ss <ortası> -i v.mp4 -frames:v 1 -vf scale=800:-2 kapak.jpg`, upload_asset ile yükle. `sure` saniye. (Yazılmazsa sayfa kareyi kendisi çıkarmayı dener.)
- Önce ve sonra: {"tur":"once-sonra","once":"<id>","sonra":"<id>","not":"…"}.
- Video mp4 (H.264, yuv420p), tercihen 5 MB altı.

## 2. İş başlarken ve her adımda: durum (`ilerleme/<bolum>`)
Önce `db_get` ile sürümünü al, sonra `merge` + `ifVersion`. Yeni projede `set`.
{"ad":"Görünen ad","baslik":"Şu anki iş","ts":<şimdi>,
 "adimlar":[{"ad":"…","durum":"bitti|suruyor|bekliyor","basla":ts,"bitis":ts}],
 "guncel":{"ad":"Şu anki adım","parcalar":[{"ad":"…","durum":"bitti|suruyor|bekliyor"}]},
 "bilgi":[{"ad":"Test dalı","deger":"…"}],"bekleyen":["AZAT'tan beklenen"],
 "apk":{"ad":"Sürüm N test APK","boyut":"97 MB","url":"https://…"},
 "sinama":[{"gecen":153,"toplam":153,"ts":ts}],"sohbet":{"ad":"Denetim sohbeti","url":"https://…"},
 "modeller":[{"ad":"…","grup":"…","tur":"model|hareket","durum":"oyunda|bekliyor"}]}
Bütün adımlar "bitti" olunca proje sekmelerden Kütüphane'ye geçer; yeni kayıt ya da yeni adım onu geri getirir.

## 3. İş bitince: kütüphane (`kutuphane/<bolum>-<ts>`)
{"bolum","baslik","ozet","basla","bitis","adimlar":[…]}

## Kurallar
- Başka projenin kaydına ve durumuna dokunma.
- `apk.url` yalnız TEST APK'sı. Kök sürüm buradan indirilemez (sayfa "apk", "kok", "latest" sürümlerini ve Uygulama Merkezi'ni kapatır).
- Denenmeyeni denenmiş gibi yazma. Şifre, anahtar ve kişisel bilgi yazma.
- Türkçe ve kısa. Domuz görseli yok. Panoya yazmak sohbete dosya göndermenin yerine geçmez.
