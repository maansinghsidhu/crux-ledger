# CruxLedger — Tırmanış Derecesi Piramidi, Hangboard Zamanlayıcısı &amp; Beta Fotoğraf Tuvali

**CruxLedger** (`com.northfield.cruxledger`), bouldercılar ve spor tırmanışçılar için geliştirilmiş çevrimdışı öncelikli bir tırmanış antrenman günlük defteri, hangboard tekrar zamanlayıcısı ve vektör beta fotoğraf işaretleme stüdyosudur.

## Temel Yetenekler
- **İnteraktif Derece Piramidi**: Ağırlıklı Piramit Yoğunluğu puanlaması ve taban-tepe denge takibi ile birleşik **V-Ölçeği (V0–V17)**, **Font (4–9A)** ve **YDS (5.6–5.15d)** derece tablolarında çıkışları kaydedin.
- **Ön Plan Hangboard Tekrar Zamanlayıcısı**: Sentezlenmiş ses uyarıları, kilit ekranı medya kontrolleri, ekran uyanık tutma kilidi, ön ayarlar (`7-3s`, `10-5s`, `Maks Asılı`) ve özel protokollerle tebeşirli eller için uygun yaylı geri sayım.
- **Beta Fotoğraf Tuvali**: Android'in izinsiz Fotoğraf Seçicisi aracılığıyla duvar fotoğrafları içe aktarın, sıkıştırarak yakınlaştırın, yönlü beta çizgileriyle numaralandırılmış El/Ayak/Kritik Nokta/Bitiş tutamak işaretleri yerleştirin ve tahrip edici olmayan vektör sayfalarını yerel olarak kaydedin.
- **Çevrimdışı Yedeklemeler**: Formül güvenli CSV dışa aktarımı ve sınırlı JSON yedekleme/geri yükleme.
- **CruxLedger Pro (İsteğe Bağlı)**: Gemini Vision Tutamak &amp; Kritik Nokta Sekans Koçu (`gemini-2.5-flash`), isteğe bağlı çoklu cihaz Firebase Auth &amp; Cloud Firestore senkronizasyonu, Sezonluk Antrenman &amp; Çıkış Dosyası PDF dışa aktarımı ve Çıta Derinliği % VKA yük ilerleme matrisi.

## Oluşturma &amp; Doğrulama
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
