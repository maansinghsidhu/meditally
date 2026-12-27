# MediTally — Design Identity (`com.northfield.meditally`)

## 1. Brand Mood & Design Archetype
- **Archetype:** **Swiss Utility** — Clinical Ledger Grid with Crisp Teal & Alert Coral Accents.
- **Editorial Tone:** Precise, calm, advocate-first financial clarity. Zero fear-mongering, zero noisy marketing gradients, zero forced sign-in walls. Every number lines up vertically like a hospital audit worksheet.

## 2. Color System (`ui/theme/Color.kt`)
All foreground/background pairs are verified for `>= 4.5:1` WCAG AA contrast:

### Light Mode (Clinical Ledger Paper)
- `Background` / `Surface`: `#F4F9F9`
- `SurfaceContainerLowest`: `#FFFFFF` · `SurfaceContainerLow`: `#EAF2F2` · `SurfaceContainer`: `#E1ECEC` · `SurfaceContainerHigh`: `#D6E4E4`
- `OnSurface`: `#0F1B1D` (16.5:1) · `OnSurfaceVariant`: `#384D50` (8.3:1)
- `Primary` (Audit Teal): `#0F766E` · `OnPrimary`: `#FFFFFF` (5.4:1)
- `PrimaryContainer`: `#CCFBF1` · `OnPrimaryContainer`: `#0B4F4A` (8.9:1)
- `Secondary` (Dispute Coral): `#C2410C` · `OnSecondary`: `#FFFFFF` (5.18:1)
- `SecondaryContainer`: `#FFEDD5` · `OnSecondaryContainer`: `#7C2D12` (8.7:1)
- `Tertiary` (EOB Cobalt): `#1D4ED8` · `OnTertiary`: `#FFFFFF` (6.7:1)
- `Error`: `#B91C1C` · `OnError`: `#FFFFFF` (6.47:1)
- `Outline`: `#647A7D` · `OutlineVariant`: `#C4D5D6`

### Dark Mode (Night-Shift Audit Slate)
- `Background` / `Surface`: `#0D1518`
- `SurfaceContainerLowest`: `#080E10` · `SurfaceContainerLow`: `#142024` · `SurfaceContainer`: `#1A282D` · `SurfaceContainerHigh`: `#223238`
- `OnSurface`: `#E8F1F2` (15.8:1) · `OnSurfaceVariant`: `#A8C0C3` (9.2:1)
- `Primary`: `#2DD4BF` · `OnPrimary`: `#042F2E` (10.7:1)
- `PrimaryContainer`: `#115E59` · `OnPrimaryContainer`: `#CCFBF1` (7.1:1)
- `Secondary`: `#FB923C` · `OnSecondary`: `#3B1202` (7.7:1)
- `SecondaryContainer`: `#7C2D12` · `OnSecondaryContainer`: `#FFEDD5` (8.3:1)
- `Tertiary`: `#60A5FA` · `OnTertiary`: `#0A2259` (6.4:1)
- `Error`: `#FCA5A5` · `OnError`: `#450A0A` (9.3:1)
- `Outline`: `#526B6E` · `OutlineVariant`: `#2A3E42`

- **Dynamic Color:** Material You (`dynamicColor`) is supported as an **optional toggle** in the Vault/Settings sheet, defaulting to `false` so the Swiss Utility clinical teal/coral identity remains unmistakable on launch.

## 3. Typography & Tabular Numerals (`ui/theme/Type.kt`)
- **UI Typography:** Clean grotesk sans (`FontFamily.SansSerif`) with tight letter-spacing on headlines (`-0.02em`) and crisp clinical hierarchy (`displaySmall` for hero balance metrics, `titleMedium` for section grids, `labelLarge` for CPT badges).
- **Tabular Billing & Code Numerals:** `FontFamily.Monospace` with `fontFeatureSettings = "tnum"` on every dollar figure, CPT/HCPCS/CDT code, service date, and reconciliation delta so decimal points align cleanly across `100%`–`150%` `fontScale`.

## 4. Navigation Architecture: Ledger-First Line-Item Audit & EOB Crosswalk Deck
- **Audit Deck:** Active claim switcher rail, Interactive Compose `Canvas` EOB Waterfall Chart, swipe-to-flag line-item ledger with offline audit badges (`MATH`, `DUPLICATE`, `NCCI`, `OON`), CameraX/Photo-Picker OCR bill scanner, and Pro AI Cross-Match & Dispute Letter trigger.
- **Crosswalk:** Offline CPT/HCPCS & CDT Plain-English Dictionary, NCCI unbundling pair checker, and family deductible/OOP-max progress tracker.
- **Dispute Vault:** Claims history, 30-day follow-up reminder scheduler, Share-Sheet PDF/Image inbox, CSV/JSON/PDF packet export, Play Billing v8 Pro upgrade, and optional Google/Firebase multi-tenant cloud sync.

## 5. Signature Compose `Canvas` & Haptics
- **Interactive EOB Waterfall Chart (`EobWaterfallCanvas`):** Draws proportional stepped columns (`Billed` -> `-Discount` -> `Allowed` -> `-Plan Paid` -> `Expected Owes` vs `Provider Demands`) plus an animated Coral Discrepancy Delta bridge (`animateFloatAsState` spring) that updates live with `HapticFeedbackType.TextHandleMove` whenever the user swipes or toggles a disputed line item.

## 6. Native Android Superpowers
1. **Android Share Sheet / Open-With Intent Receiver (`ACTION_SEND`, `ACTION_VIEW`):** Accepts hospital portal PDFs (`PdfRenderer`) and bill images directly from browser/portal apps and runs on-device OCR extraction into draft audit rows.
2. **Rich Notification Action Reminders:** Schedules 30-day dispute follow-up reminders with inline `Mark Disputed` and `Snooze 7 Days` notification actions (`BroadcastReceiver` + Room persistence).
3. **Jetpack Glance Home Screen Widget (`MediTallyGlanceWidget`):** Shows active claim balance, flagged savings total, and next 30-day dispute deadline with deep-link launch into the Audit Deck.
