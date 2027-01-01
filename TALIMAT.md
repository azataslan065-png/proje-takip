# Proje Panosu: yazma talimatı
AZAT'ın kuralı (1 Ocak 2027): Hangi sohbet, hangi proje, hangi depo olursa olsun (sonradan açılanlar dahil), geliştirilen projenin fotoğrafı, videosu ve açıklaması iş ilerledikçe ANINDA bu panoya yazılır. İş bitince topluca değil, her adım bitince.

Pano: https://claude.ai/artifact/P6FksGq3Pzg6LoYvKQTvV6 · slug `b2e4dcff-be91-48f7-a0b0-e7e047392151`
Araçlar: `upload_asset` (dosya yükler, `opaque_id` verir), `db_get`, `db_write`. Sayfayı yeniden yayınlamak GEREKMEZ; yazılan kayıt açık ekranda kendiliğinden görünür.

## Proje adı (bolum)
Küçük harf, rakam ve tire: `saha`, `yalikent`, `koy-hayati`, `model-uretme`… Yeni projede depo adını kullan. İlk kayıtla sekmesi kendiliğinden açılır. Görünen adı `ilerleme/<bolum>.ad` belirler.

## 0. İşe başlarken ve her adımdan sonra: AZAT'ın kararları (`karar` koleksiyonu)
`db_list` collection `karar`. `islendi:false` olan ve senin projene ait (`bolum`) her kaydı uygula. Bu belgeleri AZAT panodaki düğmelerle yazar.
- `tur:"kayit"`: bir kayda verilen karar (`hedef` = kayıt kimliği, `metin` = başlığı). `karar`: `onay` (devam et), `sorun` (düzelt; ayrıntı `not`ta), `not` (yalnız not; oku ve gereğini yap).
- `tur:"bekleyen"`: "Senden beklenenler" maddesi (`metin`). `karar`: `yaptim` (maddeyi `ilerleme/<bolum>.bekleyen` listesinden çıkar ve sıradaki adıma geç) ya da `not` (AZAT'ın cevabı; maddeyi ona göre düzenle).
- `tur:"is"`: AZAT'ın panodan verdiği YENİ İŞ (`metin`). O projede işe başlarken yap; başlayınca `islendi:true` yaz.
- `medya:[kimlik]` varsa AZAT fotoğraf eklemiştir: panodan okuyup bak (`read_asset`).
- İşledikten sonra aynı belgeye `merge` + `ifVersion` ile `{"islendi":true,"cevap":"Ne yaptığın, tek cümle"}` yaz. AZAT bunu düğmenin altında görür.
- Not, o kaydın ya da maddenin işiyle ilgili istektir. Kök sürüme geçiş, silme ya da para gibi geri alınamaz bir iş istiyorsa sohbette ayrıca onay al.

### Görevler ve kim çalışıyor (AZAT, 1 Ocak 2027)
Adlar: **Toprak** = Claude (`"toprak"`), **Ekin** = Claude Duet (`"ekin"`).
- `canli/<bolum>`, `ilerleme/<bolum>` ve `kayit` yazarken `isci` alanını kendi adınla HER SEFERİNDE yaz. `kim` alanı eskisi gibi `Claude` kalır.
- `karar` `tur:"is"` belgelerini işe başlarken ve HER ADIMDAN SONRA oku. `kime` boşsa ya da senin adınsa ve projen ise al: hemen `merge` ile `{"islendi":true,"alan":"<adın>","cevap":"Aldım: ne yapacağın"}` yaz, sonra yap. Başkasının adına yazılmışsa dokunma.
- Görevdeki iş kök/canlıya geçiş, silme ya da para istiyorsa sohbette ayrıca onay al.

## 0b. Beklet (`ayar/<bolum>`)
İşe başlamadan `db_get ayar/<bolum>`. `beklet:true` ise o projede çalışma; AZAT sohbette açıkça isterse çalış ve beklemede olduğunu söyle. `ust` ve `sabit` yalnız AZAT'ın görünüm ayarıdır, dokunma.

## 1. Her adımda: kayıt (`kayit/<bolum>-<ts>`, op `set`)
`ts` = o anki zaman, milisaniye.
{"bolum":"saha","kim":"Claude","etiket":"Sürüm 45","baslik":"Kısa başlık","metin":"Ne yapıldı, telefonda denendi mi. Paragraf arası boş satır.","ts":1798790000000,"tur":"yenilik",
 "medya":[{"id":"<foto>","tur":"foto","not":"Kısa açıklama"},
          {"id":"<video>","tur":"video","kapak":"<kapak foto id>","sure":8,"not":"Kısa açıklama"}]}
- `tur`: yenilik, duzeltme, hata, apk. `kim`: Claude, Gemini, Groq, Nöbetçi, AZAT.
- Fotoğraf koyunca ilgili videoyu da koy.
- Çalışma adımlarının içinde açıp baktığın ara ve deneme görüntüleri de (kare, levha, ekran görüntüsü, video) buraya gelir; hiçbiri yalnız adım akışında kalmaz. Baktığın anda yükle ve kayda koy (AZAT, 1 Ocak 2027). Şifre ya da kişisel bilgi görünen görüntü konmaz.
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

Yeni test APK'sı yazarken eskisini `apkGecmis` listesine taşı: `[{"surum":"6","boyut":"…","url":"…","ts":ts}]` (en çok 5; yalnız indirilebilir duran TEST APK'ları).

## 2b. Adımın içinde: canlı çubuk (`canli/<bolum>`)
Panonun üstündeki iki çubuk adım bitmeden de ilerlesin diye her küçük iş parçasında (derleme başladı, sınama geçti, kare çekildi…) yaz. Uzun komuttan hemen önce ve hemen sonra da yaz:
{"ad":"12. tanı APK'sı","adim":"APK derleniyor","biten":4,"toplam":7,"durum":"calisiyor|bekliyor|bitti","ts":<şimdi, ms>}
- `merge` + `ifVersion` (ilk yazışta `set`). `bekliyor` = AZAT'tan bir şey bekleniyor, `bitti` = çubuk `ilerleme`deki bilgiye döner.
- `durum:"calisiyor"` iken 30 dakika yeni `ts` gelmezse pano "Durmuş olabilir" der; uzun işte ara ara yaz, işi bırakınca `durum`u güncelle.
- `ts` `ilerleme/<bolum>.ts`ten eskiyse canlı satır gizlenir; ikisini birlikte yazınca canlınınkini aynı ya da yeni yap.

## 3. İş bitince: kütüphane (`kutuphane/<bolum>-<ts>`)
{"bolum","baslik","ozet","basla","bitis","adimlar":[…]}

## Kurallar
- Başka projenin kaydına ve durumuna dokunma.
- Yeni test APK'sında `apk.surum` alanını artır; düğmede "Yeni" rozeti böyle çıkar.
- `apk.url` yalnız TEST APK'sı. Kök sürüm buradan indirilemez (sayfa "apk", "kok", "latest" sürümlerini ve Uygulama Merkezi'ni kapatır).
- Denenmeyeni denenmiş gibi yazma. Şifre, anahtar ve kişisel bilgi yazma.
- Türkçe ve kısa. Domuz görseli yok. Panoya yazmak sohbete dosya göndermenin yerine geçmez.
