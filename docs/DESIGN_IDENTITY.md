# CruxLedger — Design Identity (`Editorial Ink`)

## 1. Brand Mood & Aesthetic Archetype
- **Archetype:** *Editorial Ink* — inspired by archival climbing guidebooks, topo field notebooks, and fine mechanical route ledgers.
- **Tactile Feeling:** Warm chalk-paper canvas (`#F4F1EA`) paired with dark granite ink (`#1C1A17`), hairline 1dp borders, burnt-amber hold highlights (`#D97706`), and moss-lichen secondary cues (`#3F6212`).
- **Dark Mode ("Night Session / Bivy"):** Deep charcoal basalt (`#141311`) with warm bone ink (`#F4F1EA`), amber gold (`#F59E0B`), and crisp lichen lime (`#84CC16`) for zero-glare gym or crag use.

## 2. Verified WCAG >= 4.5:1 Color Tokens
### Light Mode (`EditorialPaperLight`)
| Token | Hex | Contrast Verification |
|---|---|---|
| `background` / `surface` | `#F4F1EA` | Warm archival chalk paper |
| `surfaceContainer` | `#ECE7DC` | Subtle card layering without heavy shadows |
| `surfaceVariant` | `#E3DDD0` | Hairline dividers & secondary containers |
| `onSurface` / `onBackground` | `#1C1A17` | **14.9:1** on `#F4F1EA` |
| `onSurfaceVariant` | `#524C42` | **7.1:1** on `#F4F1EA` |
| `primary` | `#9A4D00` | **5.4:1** on `#F4F1EA`, **6.1:1** with `#FFFFFF` `onPrimary` |
| `primaryContainer` | `#D97706` | Signature Amber accent; paired with `#1C1204` `onPrimaryContainer` (**6.4:1**) |
| `secondary` | `#3F6212` | Signature Lichen accent; **6.6:1** on `#F4F1EA`, **7.4:1** with `#FFFFFF` `onSecondary` |
| `secondaryContainer` | `#DDEAC7` | Paired with `#1B2B06` `onSecondaryContainer` (**11.2:1**) |
| `error` | `#B3261E` | **5.3:1** on `#F4F1EA` |

### Dark Mode (`BasaltNightDark`)
| Token | Hex | Contrast Verification |
|---|---|---|
| `background` / `surface` | `#141311` | Deep basalt night surface |
| `surfaceContainer` | `#1D1B18` | Card & timer housing |
| `surfaceVariant` | `#2A2722` | Subtle elevated border & tier tracks |
| `onSurface` / `onBackground` | `#F4F1EA` | **15.4:1** on `#141311` |
| `onSurfaceVariant` | `#C6BEB0` | **9.5:1** on `#141311` |
| `primary` | `#F59E0B` | **8.3:1** on `#141311`, **8.8:1** with `#1C1204` `onPrimary` |
| `primaryContainer` | `#5C3300` | Paired with `#FFE4B8` `onPrimaryContainer` (**10.6:1**) |
| `secondary` | `#84CC16` | **9.6:1** on `#141311`, **8.9:1** with `#162403` `onSecondary` |
| `secondaryContainer` | `#293D0B` | Paired with `#DFF5BD` `onSecondaryContainer` (**11.8:1**) |
| `error` | `#F2B8B5` | **10.1:1** on `#141311` |

*Material You Dynamic Color is available as an opt-in toggle in Studio Settings (default `false` so the Editorial Ink brand identity remains unmistakable).*

## 3. Typography Pairing & Tabular Numerals
- **Display & Headings:** Serif editorial authority (`FontFamily.Serif` with tight letter spacing `-0.02em`, Fraunces-inspired scale) for screen titles, apex grade callouts, and dossier headers.
- **UI Body & Metrics:** Clean humanist sans (`FontFamily.SansSerif`, DM Sans-inspired proportions) with `fontFeatureSettings = "tnum"` enforced on **every** grade counter, pyramid density score, hangboard countdown timer, edge depth, %BW load, and Pro pricing badge.
- **Font Scaling:** Tested to `150%` (`fontScale = 1.5f`) without clipped text or overlapping buttons (`minHeight = 48.dp`, wrapping labels with `maxLines` + ellipsis only where tabular).

## 4. Signature Interactive Canvas & Motion
1. **Interactive Pyramid Bar Canvas (`PyramidCanvas.kt`)**:
   - Custom Compose `Canvas` plotting base-to-apex grade rungs with target foundation guidelines, density fill bars, and direct tap hit-testing (`pointerInput` + `HapticFeedbackType.TextHandleMove`) to filter the sends ledger by grade rung.
2. **Pan/Zoom Vector Hold-Annotation Canvas (`BetaPhotoCanvas.kt`)**:
   - Multi-touch pan & pinch-zoom (`detectTransformGestures`) plus tap-to-place numbered hand/foot/crux/finish hold markers (`0f..1f` normalized image coordinates) and smooth directional cubic Bézier beta splines connecting sequence steps.
3. **Chalk-Hand Hangboard Arc Timer (`HangTimerArcCanvas.kt`)**:
   - High-contrast radial arc + oversized `tnum` clock (`56.sp`), spring-animated phase badge, and synthesized PCM tone cues + `HapticFeedbackType.LongPress` on phase transitions.

## 5. Native Android Superpowers
1. **Foreground Service Audio Hangboard Timer (`HangboardTimerService`)**: Continues counting with lock-screen `VISIBILITY_PUBLIC` controls (Pause/Resume, Skip, Stop) and wake-lock safety while the screen sleeps at the hangboard.
2. **Static App Shortcuts (`shortcuts.xml`)**: Long-press launcher shortcuts for **"Start Hangboard Timer"** and **"Log Send"**.
3. **Permissionless Android Photo Picker (`PickVisualMedia`)**: Zero storage permissions needed to import crag or gym wall photos for vector beta markup.
4. **Jetpack Glance Home Screen Widget (`CruxPyramidWidget`)**: Displays Pyramid Density Score, Apex Grade, and Total Sends on the home screen.
