# CruxLedger (`crux-ledger`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #53 of 150 (Wave 2 · Position #23/30)
- **Package ID:** `com.northfield.cruxledger`
- **Google Play Title (`<= 30` chars):** `CruxLedger: Climb & Hangboard`
- **Cluster & Pillar:** `C2` — Endurance Sports, Precision Athletics, Climbing, Cycling & Dive Logs (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `crux-ledger-w5vd2`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `crux-ledger`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline climbing grade pyramid, hangboard timer & beta photo markup.
- **Competitor Gap Verified:** Crimpd draws complaints for locking custom exercises behind Crimpd+ subscriptions and rigid percentage templates; KAYA suffers offline crag crashes, invasive Pro popups, and guidebook data-ethics backlash; MyClimb shut down completely, stranding climbers without local-first grade logs.
- **Primary ASO Keyword:** `climbing grade pyramid`
- **Secondary ASO Keywords:** `hangboard repeater timer`, `bouldering beta markup`, `offline climb logbook`, `v scale font grade converter`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Spatial Pyramid & Photo-Markup Canvas**
- **Design Archetype:** Editorial Ink
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F4F1EA` · Dark Surface: `#141311`
  - Primary Accent: `#D97706` · Secondary Accent: `#3F6212`
- **Typography Pairing:** Fraunces + DM Sans (tabular numerals) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Pyramid Bar Canvas paired with a Pan/Zoom Vector Hold-Annotation Canvas supporting tap-to-place numbered hand/foot markers and directional beta splines
- **Native Android Superpower:** Foreground Service Audio Hangboard Timer with Lock-Screen Controls + Static App Shortcuts + Permissionless Android Photo Picker Beta Markup
- **Permissions Policy:** `android.permission.FOREGROUND_SERVICE`, `android.permission.POST_NOTIFICATIONS`

## 3. Core Pure-Kotlin Domain Engine
Maintains dual V-Scale (V0-V17), Font (4-9A), and YDS (5.6-5.15d) unified grade conversion tables, weighted Pyramid Density scoring (base-to-apex ratio verification), deterministic hangboard repeater state machine (hang/rest/set/long-rest with 7-3s, 10-5s, Max-Hang, and custom protocols), and non-destructive vector beta-line coordinates stored in Room (ClimbTickEntity, HangProtocolEntity, BetaMarkupEntity).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline bouldering & sport-climbing grade pyramid log (V-Scale, Font, YDS) with zero account wall or ads
- Chalk-hand-friendly hangboard repeater audio timer with customizable hang/rest/set intervals and screen-wake lock
- Beta photo markup tool using permissionless Android Photo Picker to draw numbered hand/foot hold callouts and sequence arrows
- Static App Shortcuts to jump straight into 'Start Hangboard Timer' or 'Log Send' plus CSV/JSON backup export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`cruxledger_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`cruxledger_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`cruxledger_pro_lifetime`): `$59.99`
- **Pro Features:**
- AI Hold & Sequence Coach via Firebase AI Logic (gemini-2.5-flash) analyzing route photos to suggest beta sequence notes and targeted grip training
- Multi-device climb log, beta-photo metadata & hangboard history backup via Firebase Auth and Cloud Firestore
- Exportable seasonal Training & Send Dossier PDF (grade pyramid breakdown, max-hang load progression, annotated beta sheets)
- Custom hangboard/no-hang edge-depth progression matrix, %BW added-weight tracker, and multi-season pyramid comparison
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Climbing Wall Hold & Crux Sequence Analyzer (gemini-2.5-flash): inspects an imported crag or gym boulder photo with user-marked start/finish holds to return structured JSON hold-type breakdown (crimp/sloper/pinch/jug), suggested V/Font grade pyramid slot, and recommended hangboard repeater focus.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`climb_ticks`, `hang_protocols`, `beta_markups`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-grade-pyramid-log-send.yaml`
- `.maestro/02-hangboard-repeater-timer.yaml`
- `.maestro/03-beta-photo-markup-pro.yaml`
