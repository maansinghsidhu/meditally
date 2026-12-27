# Kebijakan Privasi MediTally

**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** maanindersinghsidhu@gmail.com  
**Kebijakan Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. Privasi Penagihan Medis & Gigi Utamanya Lokal
MediTally melakukan verifikasi aritmatika tagihan terperinci, deteksi duplikat CPT/CDT, pemeriksaan pemisahan gaya NCCI, dan ekstraksi OCR pada perangkat sepenuhnya secara offline di perangkat Android Anda. Klaim, item baris, dan PDF portal yang dipindai tetap berada di penyimpanan Room lokal secara default.

## 2. Sinkronisasi Cloud Opsional, Penagihan & Firebase AI Logic (Pro)
- **Tanpa Login Paksa:** Anda tidak pernah membutuhkan akun untuk mengaudit tagihan rumah sakit atau EOB.
- **Google Play Billing:** Langganan dan pembelian seumur hidup diproses langsung oleh Pustaka Penagihan Google Play; MediTally hanya menyimpan status hak lokal tanpa mengumpulkan detail kartu pembayaran.
- **Google Sign-In Opsional:** Jika Anda memilih Sinkronisasi Khazanah Cloud Keluarga, autentikasi menggunakan Google Credential Manager yang dicakupkan ke tenant pribadi Anda (`meditally-dfpmb`) dan hanya menyinkronkan catatan klaim Anda ke jalur Firestore milik pengguna (`/users/{uid}/...`).
- **Analisis Gemini 2.5 Flash Opsional:** Saat Anda secara eksplisit mengetuk Analisis Tagihan dalam mode Pro, teks klaim atau data gambar tagihan yang dipilih dikirimkan melalui Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengembalikan ringkasan CPT terstruktur dan draf surat sengketa Anda.

## 3. Nol Pelacak Iklan Pihak Ketiga
MediTally tidak berisi SDK iklan, analitik perilaku pihak ketiga, dan tidak pernah menjual atau membagikan informasi kesehatan atau penagihan pribadi.

## 4. Ekspor & Penghapusan Data
Anda dapat mengekspor data kapan saja sebagai CSV, JSON, atau PDF, menghapus klaim secara permanen dari Khazanah Sengketa, atau menghapus akun Khazanah Cloud dan catatan Firestore Anda secara langsung di dalam Khazanah Sengketa ("Hapus Data Cloud"). Anda juga dapat meminta penghapusan catatan cloud dengan mengirim email ke `maanindersinghsidhu@gmail.com`.
