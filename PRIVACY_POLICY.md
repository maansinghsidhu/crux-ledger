# Privacy Policy — CruxLedger

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Contact:** maanindersinghsidhu@gmail.com  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Canonical URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. Offline-First Local Storage
CruxLedger stores your climb ticks, hangboard protocols, settings, and beta photo annotations locally on your device using Android Room and DataStore. No account is required, and no third-party ad SDKs or behavioral trackers are included.

## 2. Permissionless Photo Picker
Wall photos selected for Beta Photo Canvas use Android's system Photo Picker (`PickVisualMedia`) without requesting broad device storage permissions. Photos remain local unless you explicitly trigger Pro AI Hold & Sequence analysis.

## 3. Optional Pro Cloud Sync & AI Coach
- **Google Sign-In & Cloud Firestore Sync (Optional):** If you choose to sign in via Google Credential Manager, your climb ticks and beta markup metadata are stored under your tenant-isolated user record (`/users/{uid}/...`) in Cloud Firestore (`fleet-03-maani` / `crux-ledger`). You may sign out at any time.
- **AI Hold & Sequence Coach (Pro):** When you tap **Analyze Sequence**, the active photo and hold coordinates are sent to Firebase AI Logic (`gemini-2.5-flash`) solely to return hold-type breakdown and beta coaching.

## 4. Subscriptions & Payments
In-app subscriptions and lifetime unlocks are processed exclusively by Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`). Northfield Software LTD does not collect or store payment card details.
