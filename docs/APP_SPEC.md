# MediTally (`meditally`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #12 of 150 (Wave 1 · Position #12/30)
- **Package ID:** `com.northfield.meditally`
- **Google Play Title (`<= 30` chars):** `MediTally: Med Bill & EOB`
- **Cluster & Pillar:** `B1` — Contracts, Bills, Estimates, Policies & Fine-Print Multimodal AI Decoders (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `meditally-dfpmb`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `meditally`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Audit hospital bills against EOBs and catch duplicate charges offline.
- **Competitor Gap Verified:** Play Store medical billing and EOB apps suffer heavy backlash for broken insurance portal MFA logins, mismatched insurer API balances, and aggressive paywalls blocking basic itemized bill verification or dispute letters while exposing sensitive health-billing records to third-party trackers.
- **Primary ASO Keyword:** `medical bill error checker`
- **Secondary ASO Keywords:** `eob cpt code explainer`, `hospital bill duplicate finder`, `dental bill audit app`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Ledger-First Line-Item Audit & EOB Crosswalk Deck**
- **Design Archetype:** Swiss Utility (Clinical Ledger Grid with Crisp Teal & Alert Coral Accents)
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F4F9F9` · Dark Surface: `#0D1518`
  - Primary Accent: `#0F766E` · Secondary Accent: `#C2410C`
- **Typography Pairing:** IBM Plex Sans (UI) + IBM Plex Mono (Tabular Billing & CPT Codes) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Compose Canvas EOB Waterfall Chart with swipe-to-flag line items that animate discrepancy deltas in real time
- **Native Android Superpower:** Android Share Sheet / Open-With Intent Receiver for portal PDF bills + Rich Notification action reminders for 30-day billing dispute follow-up windows
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline CPT/HCPCS & CDT billing reconciliation engine: ingests CameraX/Photo-Picker bill images via on-device OCR or manual line-item entry, validates arithmetic (Billed - Contractual Adjustment - Plan Paid == Patient Responsibility), flags exact duplicate CPT codes on same service date, unbundled code pairs via local NCCI-style rule tables, and out-of-network balance-bill anomalies with zero external network calls.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline itemized bill vs. EOB arithmetic verifier & duplicate CPT code detector with zero login wall and zero ads
- Built-in offline CPT/CDT common-code plain-English lookup dictionary for instant charge decoding
- Single-claim interactive Bill Waterfall visualization showing billed, allowed, insurer-paid, and owed amounts
- Basic CSV/text discrepancy log export for calling hospital billing departments

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`meditally_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`meditally_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`meditally_pro_lifetime`): `$59.99`
- **Pro Features:**
- Multimodal Gemini 2.5 Flash bill & EOB cross-matcher returning structured JSON CPT plain-English summaries, upcoding alerts, and tailored dispute letters
- Private multi-device family claim vault synced via Firebase Auth (Google Sign-In + Identity Platform Tenant) and named Cloud Firestore DB
- Branded Provider Dispute & Itemized Audit PDF Packet combining flagged line items and EOB reconciliation math
- Annual deductible/OOP-max progress tracker across multiple family members and multi-claim audit history analytics
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Firebase AI Logic (gemini-2.5-flash) itemized hospital/dental bill + EOB side-by-side photo/PDF extractor producing structured JSON of CPT/CDT plain-English explanations, duplicate/upcoding anomalies, and No Surprises Act dispute-letter drafts.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`medical_claims`, `bill_line_items`, `dispute_packets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-eob-reconciliation-check.yaml`
- `.maestro/02-duplicate-cpt-flag-and-lookup.yaml`
- `.maestro/03-pro-ai-bill-extract-and-dispute-pdf.yaml`
