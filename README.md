# İstanbul Edebiyat Atlası — site dosyaları

Bu klasörde iki dosya var; site çalışmak için ikisine de ihtiyaç duyar:

- `index.html` — sitenin kendisi (harita, sayfalar, arama).
- `atlas-veri.json` — içerik tablosunun kopyası (eserler, mekânlar, bağlantılar).

Bilgisayarda `index.html`'e çift tıklayınca tarayıcı veri dosyasını okumaz; site internette (GitHub Pages) açıldığında çalışır.

## GitHub Pages'e koymak (ücretsiz)

1. github.com'da yeni bir depo aç (ör. `istanbul-edebiyat-atlasi`), herkese açık.
2. "Add file → Upload files" ile bu iki dosyayı yükle.
3. Settings → Pages → Source: "Deploy from a branch", Branch: `main`, klasör `/ (root)` → Save.
4. Birkaç dakika sonra site `https://KULLANICIADI.github.io/istanbul-edebiyat-atlasi/` adresinde açılır.

## Siteyi Google E-Tablosu'na bağlamak

Tablo bağlanınca tabloya eklediğin her satır birkaç dakika içinde sitede görünür; dosyaları yeniden yüklemen gerekmez.

1. E-Tablo'da Dosya → Paylaş → Web'de yayınla.
2. Soldaki listeden **Eserler** sekmesini, sağdakinden **Virgülle ayrılmış değerler (.csv)** seç → Yayınla. Çıkan bağlantıyı kopyala.
3. Aynısını **Mekânlar** ve **Bağlantılar** için yap.
4. `index.html`'i aç, en üstteki `AYAR` bölümünde üç bağlantıyı tırnakların arasına yapıştır:

```
tablo: {
  eserler: 'https://docs.google.com/spreadsheets/d/e/.../pub?gid=...&single=true&output=csv',
  mekanlar: '...',
  baglantilar: '...'
},
```

Dikkat: "Web'de yayınla" tablodaki her şeyi herkesin görebileceği hâle getirir.

Tablo okunamazsa site `atlas-veri.json`'daki kayıtlı kopyayı gösterir.

## Okur önerisi

Bir Google Form açıp bağlantısını `AYAR` içindeki `oneriFormu: ''` alanına yapıştırınca Hakkında sayfasında "Öneri formunu aç" düğmesi çıkar.

## Dosyaları yeniden üretmek

`python3 araclar/build_site.py` — `atlas-icerik-tablosu.xlsx`'ten `atlas-veri.json`'ı, `araclar/site_sablon.html`'den `index.html`'i üretir.

## Uygulama olarak kurulum (PWA)

- `manifest.webmanifest` ve `ikon/` — ana ekrana eklenince görünen ad ve simgeler.
- `sw.js` — çevrimdışı çalışma: site dosyaları ve tablo verisi cihazda saklanır; internet gelince yenilenir.
- Sitede **#indir** sayfası kurulum yollarını anlatır.

## Android uygulaması (APK)

`android/` klasörü siteyi tam ekran açan küçük bir Android kabuğudur (sesli okuma, paylaşım, konum, ekranı açık tutma köprüsüyle). `android/` ya da iş akışı değişince GitHub Actions (`.github/workflows/apk.yml`) APK'yı ücretsiz derler ve **Releases**'a koyar. Site şu bağlantıyı kullanır:
`https://github.com/izzetfiratorfa/istanbul-edebiyat-atlasi/releases/latest/download/istanbul-edebiyat-atlasi.apk`

İmza: depoda `KEYSTORE_B64` ve `KEYSTORE_PASS` gizli değişkenleri tanımlıysa o anahtar kullanılır; yoksa her derlemede yeni bir test anahtarı üretilir (bu durumda yeni sürüm, eskisinin üstüne kurulmaz; önce eskisi silinmeli).
