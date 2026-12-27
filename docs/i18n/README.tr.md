# MediTally — Tıbbi Fatura ve EOB Denetim Uygulaması (`com.northfield.meditally`)

**MediTally**, ayrıntılı hastane, klinik ve diş hekimi faturalarını Fayda Açıklamaları (EOB) beyanlarıyla mutabık hale getirmek için **Northfield Software LTD** tarafından geliştirilmiş özel, çevrimdışı öncelikli bir Android uygulamasıdır.

## Temel Özellikler
- **Çevrimdışı EOB Aritmetik ve Mutabakat Motoru:** İnternet erişimi olmadan aşırı ücretleri anında yakalamak için tam kuruş matematiği (`Faturalanan - Plan İndirimi - Planın Ödediği == Sizin Ödeyeceğiniz`) kullanır.
- **Yinelenen CPT/CDT ve NCCI Ayrıştırma Dedektörü:** Aynı tarihteki kesin yinelenen prosedür kodlarını, tekil seans birim aşırımlarını, NCCI tarzı paketlenmiş çiftleri (`80053`/`80048`, `93000`/`93005`, `D0210`/`D0274` vb.) ve Sürprizlere Son Yasası ağ dışı bakiye faturası anomalilerini işaretler.
- **İnteraktif Compose Canvas EOB Şelalesi:** İtiraz edilen tasarrufların canlı olarak animasyonla görünmesi için sütunlara dokunun ve kalemleri kaydırarak işaretleyin.
- **Çevrimdışı CPT/HCPCS/CDT Kod Eşleme ve NCCI Çift Denetleyicisi:** 30\'dan fazla yaygın hastane, acil servis, laboratuvar, görüntüleme ve diş hekimliği kodunu sade bir dille arayın.
- **Yerel Android Süper Güçleri:** Paylaş / Birlikte Aç PDF ve Resim alıcısı (`PdfRenderer` + cihaz içi ML Kit OCR), 30 günlük faturalandırma süreleri için `İtiraz Edildi Olarak İşaretle` ve `7 Gün Ertele` eylemlerine sahip Zengin Bildirimler ve Jetpack Glance ana ekran bileşeni.
- **MediTally Pro (Google Play Billing v8):** Firebase AI Logic aracılığıyla Gemini 2.5 Flash çok modlu fatura ve EOB çıkarımının, markalı sağlayıcı itiraz PDF paketlerinin ve isteğe bağlı Google ile Oturum Açma + kiracı kapsamlı Cloud Firestore aile kasası senkronizasyonunun kilidini açar.

## Mimari ve Derleme
- **Paket Kimliği:** `com.northfield.meditally`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **Teknoloji Yığını:** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).
