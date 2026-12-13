<p align="center">
  <img src="docs/logo.png" alt="Canlı Skor logosu" width="128">
</p>

<h1 align="center">Canlı Skor</h1>

<p align="center">
  <b>Futbol ve basketbol maçlarını canlı takip etmek için sade, hızlı ve reklamsız bir Android uygulaması.</b>
</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%208.0%2B-0d3b2e">
  <img alt="Dil" src="https://img.shields.io/badge/Kotlin-WebView-7f52ff">
  <img alt="Arayüz" src="https://img.shields.io/badge/aray%C3%BCz-T%C3%BCrk%C3%A7e-e5262f">
</p>

Süper Lig'den Şampiyonlar Ligi'ne, NBA'den NCAA'ya kadar maçlar tek ekranda. Skorlar kendiliğinden yenilenir, favori takımın gol attığında bildirim gelir. Hesap açmana ya da API anahtarı almana gerek yok. Uygulamayı kurman yeterli.

## Ekran görüntüleri

<p align="center">
  <img src="docs/ekran-futbol.png" alt="Futbol maç listesi" width="200">
  &nbsp;
  <img src="docs/ekran-mac-detayi.png" alt="Futbol maç detayı" width="200">
  &nbsp;
  <img src="docs/ekran-basketbol.png" alt="Basketbol maç listesi, karanlık mod" width="200">
  &nbsp;
  <img src="docs/ekran-basketbol-detay.png" alt="Basketbol maç detayı, karanlık mod" width="200">
</p>

<p align="center">
  <sub>Maç listesi · Maç olayları · Basketbol (karanlık mod) · Periyotlar ve öne çıkanlar<br>
  Ekran görüntüleri örnek verilerle hazırlanmıştır.</sub>
</p>

---

## Özellikler

- **Canlı skorlar.** Canlı maç varken skorlar 20 saniyede bir, yoksa 90 saniyede bir yenilenir. Skor değişince rakam kısa bir süre kırmızı yanıp söner.
- **Futbol ve basketbol.** İki spor ayrı sekmelerde.
- **Lig filtresi.** İstersen tüm ligleri birlikte, istersen tek bir ligi görürsün.
- **Tarih seçimi.** Dün, bugün ve yarın butonları var. Takvimden istediğin günü de seçebilirsin.
- **Sadece canlı maçlar.** "● Canlı" filtresi sadece o an oynanan maçları gösterir.
- **Maç detayı.** Bir maça dokununca detay sayfası açılır:
  - Futbolda goller (penaltı ve kendi kalesine gol işaretli), sarı ve kırmızı kartlar dakikalarıyla görünür.
  - Basketbolda çeyrek skorları ve sayı, ribaund, asistte öne çıkan oyuncular görünür.
  - Stadyum ve yayıncı bilgisi de burada.
- **Favori takımlar.** Maç detayından takımları yıldızla. Favorilerin maçları listede en üstte çıkar.
- **Gol bildirimi.** Favori takımın gol atınca telefon titrer ve bildirim gelir.
- **Karanlık mod.** Telefonun temasına göre açık ya da koyu görünür.
- **Türkçe arayüz.** Saatler yerel saatinle gösterilir.

## Desteklenen ligler

| Futbol | Basketbol |
|---|---|
| Trendyol Süper Lig | NBA |
| Trendyol 1. Lig | NCAA (erkekler) |
| UEFA Şampiyonlar Ligi | WNBA |
| UEFA Avrupa Ligi | |
| UEFA Konferans Ligi | |
| Premier Lig (İngiltere) | |
| La Liga (İspanya) | |
| Serie A (İtalya) | |
| Bundesliga (Almanya) | |
| Ligue 1 (Fransa) | |
| Eredivisie (Hollanda) | |
| Primeira Liga (Portekiz) | |

> EuroLeague ve Basketbol Süper Ligi veri kaynağında olmadığı için şimdilik listede yok.

---

## Kurulum

### APK'yı indir

1. Bu sayfanın sağındaki **Releases** bölümünü aç.
2. En son sürümdeki `CanliSkor.apk` dosyasını telefona indir.
3. Dosyayı aç. Android "bilinmeyen kaynaklardan yükleme" izni isterse ver.
4. İlk takımını favorilere eklediğinde uygulama bildirim izni ister. Gol bildirimi almak için izin ver.

**Gereksinim:** Android 8.0 (Oreo) ya da daha yenisi.

### Kendin derle

**GitHub Actions ile (bilgisayar gerekmez):**
`main` dalına yapılan her gönderimde `.github/workflows/apk.yml` çalışır, APK'yı derler ve yeni bir Release olarak yayınlar. Elle çalıştırmak istersen: **Actions → APK derle → Run workflow**.

**Android Studio ile:**
Klasörü Android Studio'da aç ve ▶ Run'a bas.

**Komut satırıyla:**

```bash
gradle assembleDebug
# Çıktı: app/build/outputs/apk/debug/app-debug.apk
```

Gerekenler: JDK 17, Android SDK (API 35) ve Gradle 8.9 ya da daha yenisi.

---

## Nasıl çalışır?

Uygulama, arayüzü HTML/JavaScript ile çizen hafif bir **WebView** kabuğu. Native Kotlin tarafı arayüzün yapamadığı üç işi üstleniyor:

| Görev | Nasıl yapılıyor |
|---|---|
| Uygulama dosyalarını sunmak | `WebViewAssetLoader`, `assets/` klasörünü güvenli bir `https://` adresinden sunar |
| Skor verisini çekmek | ESPN istekleri Kotlin tarafında yapılır. Böylece tarayıcının CORS kısıtlamalarına takılmaz |
| Bildirim göndermek | JavaScript köprüsü (`Native.notify`) gerçek bir Android bildirimi oluşturur |

Geri tuşu önce açık maç detayını kapatır, ikinci basışta uygulamadan çıkar.

### Proje yapısı

```
CanliSkor-Android/
├── .github/workflows/apk.yml        # Otomatik APK derleme ve yayınlama
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/index.html        # Arayüzün tamamı (HTML + CSS + JS)
│       ├── java/com/canliskor/app/
│       │   └── MainActivity.kt      # WebView, veri aktarımı, bildirimler
│       └── res/                     # İkonlar ve tema
├── docs/                          # Logo ve ekran görüntüleri
├── build.gradle.kts
└── settings.gradle.kts
```

### İzinler

| İzin | Ne için |
|---|---|
| `INTERNET` | Skorları çekmek |
| `POST_NOTIFICATIONS` | Gol bildirimleri (Android 13+) |
| `VIBRATE` | Gol anında titreşim |

Uygulama kişisel veri toplamaz. Favori takımların ve seçtiğin lig yalnızca telefonunda saklanır.

---

## Bilinen sınırlamalar

- Bildirimler sadece uygulama açıkken (ön planda ya da yeni arka plana alınmışken) gelir. Uygulama tamamen kapalıyken skor takibi yapılmaz.
- Veriler kaynaktan birkaç saniye gecikmeli gelebilir.
- Futbolda gol ve kart dışındaki olaylar (değişiklik, VAR vb.) gösterilmez.

## Yol haritası

- [ ] Uygulama kapalıyken de gol bildirimi (arka plan servisi)
- [ ] Puan durumu tabloları
- [ ] Ana ekran widget'ı
- [ ] EuroLeague ve Basketbol Süper Ligi desteği

---

## Veri kaynağı

Skorlar ESPN'in herkese açık skor akışından alınır. Bu proje ESPN ile bağlantılı değildir ve ESPN tarafından desteklenmez. Takım adları ve logoları sahiplerine aittir. Uygulama kişisel kullanım için geliştirilmiştir.
