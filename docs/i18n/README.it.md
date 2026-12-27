# MediTally — Applicativo di Audit Fatture Mediche ed EOB (`com.northfield.meditally`)

**MediTally** è un'applicazione Android offline di alta qualità sviluppata da **Northfield Software LTD** per riconciliare fatture dettagliate di ospedali, cliniche e dentisti con le dichiarazioni di Spiegazione dei Benefici (EOB).

## Funzionalità Principali
- **Motore di Riconciliazione e Aritmetica EOB Offline:** Utilizza calcoli matematici esatti in centesimi interi (`Fatturato - Sconto del Piano - Pagato dal Piano == Quota a Carico del Paziente`) per rilevare sovraccarichi all'istante senza accesso a internet.
- **Rilevatore di CPT/CDT Duplicati e Disaggregazione NCCI:** Segnala codici di procedura duplicati esatti nella stessa data, eccessi di unità per singolo incontro, coppie raggruppate in stile NCCI (`80053`/`80048`, `93000`/`93005`, `D0210`/`D0274`, ecc.) e anomalie di fatturazione di conguaglio fuori rete della legge No Surprises Act.
- **Cascata EOB Interattiva su Canvas Compose:** Tocca le colonne e scorri per contrassegnare le righe per vedere i risparmi contestati animarsi in tempo reale.
- **Incrocio CPT/HCPCS/CDT Offline e Verificatore di Coppie NCCI:** Cerca oltre 30 codici comuni di ospedali, pronto soccorso, laboratori, diagnostica per immagini e dentistici in linguaggio semplice.
- **Superpoteri Nativi Android:** Ricevitore di PDF e immagini Condividi / Apri con (`PdfRenderer` + OCR locale ML Kit), notifiche avanzate con azioni `Segna come Contestato` e `Posticipa 7g` per i termini di fatturazione di 30 giorni, e un widget schermata iniziale Jetpack Glance.
- **MediTally Pro (Google Play Billing v8):** Sblocca l'estrazione multimodale di fatture ed EOB tramite Gemini 2.5 Flash con Firebase AI Logic, pacchetti PDF di contestazione brandizzati per i fornitori e accesso Google opzionale + sincronizzazione caveau familiare in Cloud Firestore con ambito tenant.

## Architettura e Build
- **ID Pacchetto:** `com.northfield.meditally`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **Stack Tecnologico:** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).
