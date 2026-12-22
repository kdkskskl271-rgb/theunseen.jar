# The Unseen 1.0.0

## JAR derleme (GitHub, ücretsiz)
1. github.com'da yeni bir depo açın.
2. "uploading an existing file" ile bu klasörün içindeki her şeyi sürükleyip yükleyin.
3. Add file > Create new file. Ad: .github/workflows/build.yml. İçine GITHUB_build.yml dosyasının içeriğini yapıştırıp kaydedin
   (.github klasörü zaten yüklendiyse bu adımı atlayın).
4. Actions > build > Run workflow. Bitince "unseen-jar" dosyasını indirip zip'ten çıkarın.
Hata olursa Actions'taki kırmızı hata satırlarını gönderin.
Bilgisayarda derlemek için: JDK 17 + Gradle 8.8, `gradle build`.

## Kurulum
Forge 1.20.1 (47.2.0+), JAR'ı .minecraft/mods içine koyun.

## Kullanım
Kamera: sağ tık. Kayıt: R (boş kaset ister). Kasetler: P veya kaseti sağ tık. Ayarlar: O.
Batarya: sağ tık, envanterdeki kamerayı doldurur.
Kamera tarifi: III / GRI / III (I demir külçe, G cam panel, R kızıltaş).
Not ve gizemli kayıtlar terk edilmiş barınaklarda bulunur (yalnızca yeni üretilen bölgeler).

## Test (henüz yapılmadı, kontrol listesi)
/unseen_test, /unseen_test figure, /unseen_test world 0..3 (bakan hayvan, kapı, işaret, hotbar takası)
