# MediTally — Aplikasi Audit Tagihan Medis & EOB (`com.northfield.meditally`)

**MediTally** adalah aplikasi Android offline-first khusus yang dibangun oleh **Northfield Software LTD** untuk merekonsiliasi tagihan rumah sakit, klinik, dan gigi yang dirinci terhadap pernyataan Penjelasan Manfaat (EOB).

## Kemampuan Inti
- **Mesin Aritmatika & Rekonsiliasi EOB Offline:** Menggunakan matematika sen bilangan bulat persis (`Ditagih - Diskon Paket - Dibayar Paket == Tanggungan Anda`) untuk mendeteksi kelebihan biaya secara instan tanpa akses internet.
- **Detektor Duplikat CPT/CDT & Pemisahan NCCI:** Menandai kode prosedur duplikat yang sama pada tanggal yang sama, kelebihan unit kunjungan tunggal, pasangan terbundel gaya NCCI (`80053`/`80048`, `93000`/`93005`, `D0210`/`D0274`, dll.), dan anomali tagihan selisih No Surprises Act di luar jaringan.
- **Air Terjun EOB Kanvas Compose Interaktif:** Ketuk kolom dan usap untuk menandai item baris untuk melihat penghematan yang disengketakan beranimasi secara langsung.
- **Pemeriksa Pasangan Crosswalk CPT/HCPCS/CDT & NCCI Offline:** Cari 30+ kode rumah sakit, UGD, lab, pencitraan, dan gigi umum dalam bahasa sehari-hari.
- **Kekuatan Super Android Asli:** Lembar Berbagi / Pembaca PDF & Gambar Buka-Dengan (`PdfRenderer` + OCR ML Kit pada perangkat), Notifikasi Kaya dengan tindakan `Tandai Disengketakan` dan `Tunda 7h` untuk jendela penagihan 30 hari, dan widget layar beranda Jetpack Glance.
- **MediTally Pro (Google Play Billing v8):** Membuka ekstraksi tagihan & EOB multimodal Gemini 2.5 Flash melalui Firebase AI Logic, paket PDF sengketa penyedia bermerek, dan sinkronisasi khazanah cloud keluarga tenant-scoped opsional dengan Google Sign-In.

## Arsitektur & Pembangunan
- **ID Paket:** `com.northfield.meditally`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **Teknologi:** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).
