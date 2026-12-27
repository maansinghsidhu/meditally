# MediTally Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build MediTally (`com.northfield.meditally`) end-to-end as a bespoke commercial Google Play Android app passing cloud CI Stage 1, Stage 2 (R8, 16KB, KVM Maestro E2E), release-gate, and signed Play Release AAB.

**Architecture:** Clean single-flavor Play-First Android app (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`) with a pure-Kotlin CPT/CDT/NCCI billing reconciliation engine, Room + DataStore offline storage, CameraX + Play Services ML Kit OCR, Jetpack Glance widget, Rich Notifications, Share-Sheet PDF/Image receiver, Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`), and optional tenant-scoped Firebase Auth + named Firestore sync.

**Tech Stack:** Kotlin 2.1.10, Jetpack Compose Material 3, Room 2.6.1, DataStore 1.1.3, WorkManager 2.10.0, Glance 1.1.1, CameraX 1.4.2, ML Kit Text Recognition 19.0.2, Play Billing 8.0.0, Firebase BoM 33.15.0, Credential Manager 1.5.0, Robolectric 4.14.1.

**Spec:** `docs/APP_SPEC.md` and `docs/DESIGN_IDENTITY.md`

## Global Constraints
- Zero starter templates or copied code from other apps; 100% bespoke `com.northfield.meditally`
- Zero local `./gradlew` / emulator / Chrome execution (`0%` Windows PC load); run all checks on GitHub Actions
- Wrap all `DataStore.edit` / `.data.first()` in `withContext(Dispatchers.IO)`
- Escape `=`, `+`, `-`, `@`, `\t`, `\r` in CSV cells; bound JSON/CSV import sizes
- Root `Modifier.semantics { testTagsAsResourceId = true }` + deterministic `testTag(...)` hooks
- 13-locale `strings.xml` + `fastlane/metadata/android/<locale>/` + `PRIVACY_POLICY.md` + `docs/i18n/`

## Review Focus
- Arithmetic precision using `Long` cents (no Double drift on `$0.01` rounding)
- Unprovisioned CI Stage 1 / offline fallback when `google-services.json` is absent
- Play Billing v8 pending purchase state never granting Pro prematurely
- CSV formula-injection neutralization without double-quoting mismatches
- 150% `fontScale` layout safety without clipped buttons or overflowing tabular numbers
