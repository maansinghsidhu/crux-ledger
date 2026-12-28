# Gizlilik Politikası — CruxLedger

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh)  
**İletişim:** maanindersinghsidhu@gmail.com  
**Adres:** 89 Queens Head Road, Birmingham, UK  
**Kanonik URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. Çevrimdışı Öncelikli Yerel Depolama
CruxLedger tırmanış tiklerinizi, hangboard protokollerinizi, ayarlarınızı ve beta fotoğraf açıklamalarınızı Android Room ve DataStore kullanarak doğrudan cihazınızda yerel olarak depolar. Hiçbir hesap gerekmez ve üçüncü taraf reklam SDK'ları veya davranışsal takipçiler dahil edilmez.

## 2. İzinsiz Fotoğraf Seçicisi
Beta Fotoğraf Tuvali için seçilen duvar fotoğrafları, geniş cihaz depolama izinleri istemeden Android'in sistem Fotoğraf Seçicisi (`PickVisualMedia`) özelliğini kullanır. Pro Yapay Zeka Tutamak &amp; Sekans analizini açıkça tetiklemediğiniz sürece fotoğraflar yerel kalır.

## 3. İsteğe Bağlı Pro Bulut Senkronizasyonu &amp; Yapay Zeka Koçu
- **Google ile Giriş Yap &amp; Cloud Firestore Senkronizasyonu (İsteğe Bağlı):** Google Credential Manager aracılığıyla giriş yapmayı seçerseniz, tırmanış tikleriniz ve beta işaretleme meta verileriniz Cloud Firestore (`fleet-03-maani` / `crux-ledger`) içindeki kiracı yalıtımlı kullanıcı kaydınız altında (`/users/{uid}/...`) saklanır. İstediğiniz zaman çıkış yapabilirsiniz.
- **Yapay Zeka Tutamak &amp; Sekans Koçu (Pro):** **Sekansı Analiz Et** seçeneğine dokunduğunuzda, aktif fotoğraf ve tutamak koordinatları, yalnızca tutamak türü dökümünü ve beta koçluğunu döndürmek için Firebase AI Logic'e (`gemini-2.5-flash`) gönderilir.

## 4. Abonelikler ve Ödemeler
Uygulama içi abonelikler ve ömür boyu kilit açma işlemleri yalnızca Google Play Faturalandırma (`com.android.billingclient:billing-ktx:8.0.0`) aracılığıyla gerçekleştirilir. Northfield Software LTD ödeme kartı detaylarını toplamaz veya depolamaz.
