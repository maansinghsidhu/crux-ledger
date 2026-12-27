# CruxLedger — Piramid Grade Pendakian, Timer Hangboard &amp; Kanvas Foto Beta

**CruxLedger** (`com.northfield.cruxledger`) adalah buku catatan latihan pendakian offline-first, timer repeater hangboard, dan studio markup foto beta vektor yang dibangun untuk boulderers dan pendaki sport.

## Kapasitas Inti
- **Piramid Grade Interaktif**: Catat send di seluruh tabel **V-Scale (V0–V17)**, **Font (4–9A)**, dan **YDS (5.6–5.15d)** terpadu dengan skor Kepadatan Piramid berbobot dan pelacakan keseimbangan dasar-ke-apex.
- **Timer Repeater Hangboard Foreground**: Hitung mundur busur ramah tangan-kapur dengan isyarat audio sintetis, kontrol media layar kunci, bangun layar, preset (`7-3s`, `10-5s`, `Max Hang`), dan protokol kustom.
- **Kanvas Foto Beta**: Impor foto dinding melalui Photo Picker Android tanpa izin, cubit-zoom, letakkan penanda hold Tangan/Kaki/Crux/Selesai bernomor dengan spline beta berarah, dan simpan lembar vektor non-destruktif secara lokal.
- **Cadangan Offline**: Ekspor CSV yang aman untuk formula dan cadangan/pemulihan JSON berbatas.
- **CruxLedger Pro (Opsional)**: Pelatih Urutan Hold &amp; Crux Gemini Vision (`gemini-2.5-flash`), login Google opsional &amp; sinkronisasi Cloud Firestore, ekspor PDF Pelatihan Musiman &amp; Dossier Send, dan matriks progres beban % BW Kedalaman-Edge.

## Membangun &amp; Memverifikasi
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```