# Canlı Skor – Android

APK'yı GitHub senin yerine derler. Bilgisayar ya da Android Studio gerekmez.

1. github.com'da yeni ve boş bir depo oluştur (ör. `canli-skor`).
2. Bu klasörün içindekileri depoya yükle ("Add file > Upload files"). Gizli `.github` klasörü de gitmeli:
   bilgisayarda klasörü sürükleyip bırakmak en kolayı. Telefondan yüklüyorsan `.github/workflows/apk.yml`
   dosyasını "Add file > Create new file" ile aynı yolu yazarak ekle.
3. Yükleme bitince "Actions" sekmesinde derleme kendiliğinden başlar (~4-6 dk).
4. Bitince deponun sağındaki "Releases" bölümünde `CanliSkor.apk` çıkar. Telefondan indir ve aç.
   Android "bilinmeyen kaynak" izni isterse ver.

Android Studio ile: klasörü aç, Run'a bas.

Not: Uygulama açıkken skorları canlı yeniler ve favori takımın gol atınca bildirim gönderir.
Uygulama kapalıyken bildirim gelmez.
