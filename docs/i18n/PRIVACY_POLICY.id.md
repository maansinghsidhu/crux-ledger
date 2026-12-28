# Kebijakan Privasi — CruxLedger

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Kontak:** maanindersinghsidhu@gmail.com  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**URL Kanonik:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. Penyimpanan Lokal Offline-First
CruxLedger menyimpan centang pendakian, protokol hangboard, pengaturan, dan anotasi foto beta Anda secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Tidak ada akun yang diperlukan, dan tidak ada SDK iklan pihak ketiga atau pelacak perilaku yang disertakan.

## 2. Photo Picker Tanpa Izin Luas
Foto dinding yang dipilih untuk Kanvas Foto Beta menggunakan Photo Picker sistem Android (`PickVisualMedia`) tanpa meminta izin penyimpanan perangkat yang luas. Foto tetap lokal kecuali Anda secara eksplisit memicu analisis Pelatih Hold &amp; Urutan AI Pro.

## 3. Sinkronisasi Cloud Pro Opsional &amp; Pelatih AI
- **Login Google &amp; Sinkronisasi Cloud Firestore (Opsional):** Jika Anda memilih untuk login melalui Google Credential Manager, centang pendakian dan metadata markup beta Anda disimpan di bawah catatan pengguna terisolasi penyewa Anda (`/users/{uid}/...`) di Cloud Firestore (`fleet-03-maani` / `crux-ledger`). Anda dapat keluar kapan saja.
- **Pelatih Hold &amp; Urutan AI (Pro):** Ketika Anda mengetuk **Analisis Urutan**, foto aktif dan koordinat hold dikirim ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengembalikan rincian jenis hold dan coaching beta.

## 4. Langganan &amp; Pembayaran
Langganan dalam aplikasi dan pembukaan kunci seumur hidup diproses secara eksklusif oleh Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`). Northfield Software LTD tidak mengumpulkan atau menyimpan detail kartu pembayaran.