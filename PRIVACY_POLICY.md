# MediTally Privacy Policy

**Developer:** Northfield Software LTD (Maani Singh)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Contact Email:** maanindersinghsidhu@gmail.com  
**Online Policy:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. Local-First Medical & Dental Billing Privacy
MediTally performs itemized bill arithmetic verification, duplicate CPT/CDT detection, NCCI-style unbundling checks, and on-device OCR extraction entirely offline on your Android device. Your claims, line items, and scanned portal PDFs remain in local Room storage by default.

## 2. Optional Cloud Sync, Billing & Firebase AI Logic (Pro)
- **Zero Forced Login:** You never need an account to audit hospital bills or EOBs.
- **Google Play Billing:** Subscription and lifetime purchases are processed directly by Google Play Billing Library; MediTally stores only local entitlement state without collecting payment card details.
- **Optional Google Sign-In:** If you opt in to Family Cloud Vault Sync, authentication uses Google Credential Manager scoped to your private tenant (`meditally-dfpmb`) and syncs only your claim records to your user-owned Firestore path (`/users/{uid}/...`).
- **Optional Gemini 2.5 Flash Analysis:** When you explicitly tap Analyze Bill in Pro mode, selected claim text or bill image data is transmitted via Firebase AI Logic (`gemini-2.5-flash`) solely to return your structured CPT summary and dispute letter draft.

## 3. Zero Third-Party Ad Trackers
MediTally contains zero advertising SDKs, zero third-party behavioral analytics, and never sells or shares personal health or billing information.

## 4. Data Export & Deletion
You may export your data anytime as CSV, JSON, or PDF, delete claims permanently from the Dispute Vault, or delete your Cloud Vault account and Firestore records directly inside Dispute Vault ("Delete Cloud Data"). You may also request cloud record deletion by emailing `maanindersinghsidhu@gmail.com`.
