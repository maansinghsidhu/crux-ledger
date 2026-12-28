# CruxLedger — Climbing Grade Pyramid, Hangboard Timer & Beta Photo Canvas

**CruxLedger** (`com.northfield.cruxledger`) is an offline-first climbing training logbook, hangboard repeater timer, and vector beta photo markup studio engineered for boulderers and sport climbers.

## Core Capabilities
- **Interactive Grade Pyramid**: Log sends across unified **V-Scale (V0–V17)**, **Font (4–9A)**, and **YDS (5.6–5.15d)** grade tables with weighted Pyramid Density scoring and base-to-apex balance tracking.
- **Foreground Hangboard Repeater Timer**: Chalk-hand-friendly arc countdown with synthesized audio cues, lock-screen media controls, screen wake-lock, presets (`7-3s`, `10-5s`, `Max Hang`), and custom protocols.
- **Beta Photo Canvas**: Import wall photos via permissionless Android Photo Picker, pinch-zoom, place numbered Hand/Foot/Crux/Finish hold markers with directional beta splines, and save non-destructive vector sheets locally.
- **Offline Backups**: Formula-safe CSV export and bounded JSON backup/restore.
- **CruxLedger Pro (Optional)**: Gemini Vision Hold & Crux Sequence Coach (`gemini-2.5-flash`), optional multi-device Firebase Auth & Cloud Firestore sync, Seasonal Training & Send Dossier PDF export, and Edge-Depth % BW load progression matrix.

## Build & Verify
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
