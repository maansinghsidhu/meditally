# MediTally — Medizinische Rechnungs- und EOB-Prüfapp (`com.northfield.meditally`)

**MediTally** ist eine maßgeschneiderte, Offline-First Android-Anwendung, entwickelt von **Northfield Software LTD** zum Abgleich von detaillierten Krankenhaus-, Klinik- und Zahnarztrechnungen mit Leistungsabrechnungserklärungen (EOB).

## Hauptfunktionen
- **Offline EOB-Arithmetik- & Abgleichs-Engine:** Verwendet exakte ganzzahlige Cent-Berechnungen (`Abgerechnet - Tarifnachlass - Kassenleistung == Ihr Eigenanteil`), um Überhöhungen sofort ohne Internetzugang zu erkennen.
- **Duplizierter CPT/CDT- & NCCI-Entbündelungs-Detektor:** Markiert exakte doppelte Prozedurcodes am selben Datum, Einheitenüberschreitungen bei einzelnem Termin, NCCI-konforme gebündelte Paare (`80053`/`80048`, `93000`/`93005`, `D0210`/`D0274` usw.) und Nicht-Netzwerk-Restrechnungsanomalien nach dem No Surprises Act.
- **Interaktiver Compose Canvas EOB-Wasserfall:** Tippen Sie auf Spalten und wischen Sie, um strittige Positionen zu markieren und strittige Einsparungen live animiert zu verfolgen.
- **Offline CPT/HCPCS/CDT-Crosswalk & NCCI-Paarprüfer:** Durchsuchen Sie über 30 gängige Krankenhaus-, Notfall-, Labor-, Bildgebungs- und Zahnarztcodes in einfacher Sprache.
- **Nnative Android-Superkräfte:** Share-Sheet / Open-With PDF- & Bilder-Empfänger (`PdfRenderer` + On-Device ML Kit OCR), erweiterte Benachrichtigungen mit den Aktionen `Als bestritten markieren` und `7d pausieren` für 30-Tage-Abrechnungsfristen sowie ein Jetpack Glance Startbildschirm-Widget.
- **MediTally Pro (Google Play Billing v8):** Schaltet multimodale Gemini 2.5 Flash Rechnungs- & EOB-Extraktion über Firebase AI Logic, gebrandete PDF-Widerspruchspakete für Leistungserbringer und optionale Google-Anmeldung + mandantenbezogene Cloud Firestore Familiendatensynchronisierung frei.

## Architektur & Build
- **Paket-ID:** `com.northfield.meditally`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **Tech-Stack:** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).
