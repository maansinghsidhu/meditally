# MediTally [ZH-CN]

# MediTally — Medical Bill & EOB Audit App (`com.northfield.meditally`)

**MediTally** is a bespoke, offline-first Android application built by **Northfield Software LTD** for reconciling itemized hospital, clinic, and dental bills against Explanation of Benefits (EOB) statements.

## Core Capabilities
- **Offline EOB Arithmetic & Reconciliation Engine:** Uses exact integer-cent math (`Billed - Contractual Adjustment - Plan Paid == Patient Responsibility`) to catch overcharges instantly without internet access.
- **Duplicate CPT/CDT & NCCI Unbundling Detector:** Flags exact duplicate procedure codes on the same date, single-encounter unit overages, NCCI-style bundled pairs (`80053`/`80048`, `93000`/`93005`, `D0210`/`D0274`, etc.), and out-of-network No Surprises Act balance-bill anomalies.
- **Interactive Compose Canvas EOB Waterfall:** Tap columns and swipe-to-flag line items to watch disputed savings animate live.
- **Offline CPT/HCPCS/CDT Crosswalk & NCCI Pair Checker:** Search 30+ common hospital, ER, lab, imaging, and dental codes in plain English.
- **Native Android Superpowers:** Share-Sheet / Open-With PDF & Image receiver (`PdfRenderer` + on-device ML Kit OCR), Rich Notifications with `Mark Disputed` and `Snooze 7d` actions for 30-day billing windows, and a Jetpack Glance home-screen widget.
- **MediTally Pro (Google Play Billing v8):** Unlocks multimodal Gemini 2.5 Flash bill & EOB extraction via Firebase AI Logic, branded Provider Dispute PDF packets, and optional Google Sign-In + tenant-scoped Cloud Firestore family vault sync.

## Architecture & Build
- **Package ID:** `com.northfield.meditally`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **Tech Stack:** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).
