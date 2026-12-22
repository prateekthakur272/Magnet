# Magnet — UI Design Guidelines

> **Visual Reference:** Playful retro-analog / neo-brutalist zine aesthetic inspired by the Snapseed v4.0 welcome screen — warm matte paper canvas, crisp ink typography, flat color blocking, utilitarian monospace type, sharp corners, and expressive outlined sticker accents.

---

## 1. Core Design Principles

1. **Flat & Tactile, Zero Blur:** Avoid drop shadows, gradients, and glassmorphism. Build hierarchy using flat color blocks, crisp `1.dp`–`1.5.dp` dark ink strokes, and generous whitespace.
2. **Analog Print Feel:** Prefer warm off-white paper surfaces over sterile pure white, paired with near-black ink for effortless readability and high contrast.
3. **Utilitarian Monospace First:** Use monospace typography for headings, navigation, buttons, and transfer metrics (speeds, sizes, ETAs, percentages) so numbers align vertically and feel like a precise tool.
4. **Confident, Single-Color Accents:** Reserve loud saturated colors for specific jobs (green for primary actions, amber for highlights/active states, blue/lilac/orange only for decorative stickers or secondary status tags).
5. **Generous Left-Aligned Rhythm:** Favor clean left-aligned stacks, full-bleed horizontal divider bands, and a bottom-anchored primary action button in the thumb zone.

---

## 2. Color Palette & Semantic Tokens

### Core Surfaces & Ink

| Token Name | Hex | Role |
| :--- | :--- | :--- |
| `PaperCanvas` | `#F4F4EE` | Primary app background (warm matte off-white) |
| `PaperSurface` | `#EBEBE3` | Subtle recessed cards, input fields, inactive tracks |
| `PaperWhite` | `#FAFAF6` | Elevated list rows, cutout details |
| `InkPrimary` | `#141414` | Primary text, icons, button labels, borders, sticker outlines |
| `InkSecondary` | `#4A4A46` | Subtitles, timestamps, secondary metadata |
| `InkMuted` | `#7A7A73` | Hints, disabled text, subtle dividers |
| `InkRule` | `#D4D4C9` | Hairline horizontal separators (`1.dp`) |

### Brand & Action Colors

| Token Name | Hex | Role |
| :--- | :--- | :--- |
| `ActionGreen` | `#5DB86A` | Primary CTA fill (`GET STARTED →`, `DOWNLOAD`, `RESUME ALL`), completed state |
| `ActionGreenPressed` | `#4DA35A` | Pressed/focused state for primary CTA |
| `HighlightAmber` | `#F4C542` | Hero banner strips, active/featured badges, queued/paused callouts |
| `HighlightAmberDark` | `#E0B02E` | Pressed or border contrast variant for amber |

### Sticker & Semantic Accents (Use Sparingly)

| Token Name | Hex | Role |
| :--- | :--- | :--- |
| `StickerBlue` | `#3B82F6` | Info badges, active HTTP/download indicator, illustration accent |
| `StickerLilac` | `#C084FC` | Feed/RSS category tag, illustration accent |
| `StickerOrange` | `#F58B44` | Warning/error-adjacent state, speed-limit indicator, illustration accent |
| `AlertRed` | `#D94A4A` | Failed download, destructive actions (Delete / Clear) |

### Warm Dark Palette

| Token Name | Hex | Role |
| :--- | :--- | :--- |
| `DarkCanvas` | `#141412` | Primary dark background |
| `DarkSurface` | `#1E1E1B` | Recessed cards, input fields, inactive tracks |
| `DarkElevated` | `#262622` | Card surface |
| `DarkInkPrimary` | `#F4F4EE` | Primary text and borders |
| `DarkInkSecondary` | `#C7C7BE` | Secondary metadata |
| `DarkInkMuted` | `#8C8C82` | Hints, disabled text |
| `DarkInkRule` | `#383832` | Hairline separators |

### Contrast Rules
- Always use **`InkPrimary` (`#141414`)** text on `PaperCanvas`, `ActionGreen`, and `HighlightAmber` (not white text on green/amber, which lowers legibility and breaks the aesthetic).
- Maintain at least **4.5:1** contrast for body text and **3:1** for large display type and UI borders.

---

## 3. Typography

### Font Families
- **Brand Wordmark:** Expressive script/brush wordmark — use **only** for the `magnet` logo on splash/onboarding/top bar.
- **UI & Display:** Crisp monospace (`FontFamily.Monospace`, mapped as `MagnetMonoFamily`).
- **Tabular Numerals:** Apply `fontFeatureSettings = "tnum"` on numeric/metric/label styles so transfer speeds, percentages, and ETAs align cleanly.

### Type Scale

| Style Role | Compose Slot | Size / Line Height | Weight | Tracking | Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Hero Feature Stack | `displaySmall` | `26.sp` / `36.sp` | Normal | `1.sp` | ALL CAPS |
| Screen Title | `headlineSmall` | `20.sp` / `26.sp` | Bold | `0.6.sp` | ALL CAPS |
| Section Header | `titleMedium` | `14.sp` / `20.sp` | Bold | `0.8.sp` | ALL CAPS |
| Row / Item Title | `bodyLarge` | `15.sp` / `21.sp` | Medium | `0.15.sp` | Sentence |
| Body / URL / Details | `bodyMedium` | `13.sp` / `19.sp` | Normal | `0.15.sp` | Sentence |
| Button / CTA | `labelLarge` | `14.sp` / `16.sp` | Bold | `1.1.sp` | ALL CAPS |
| Metadata / Metrics | `labelMedium` | `12.sp` / `16.sp` | Normal | `0.25.sp` | Mixed (tabular) |
| Micro Badge (`NEW!`) | `labelSmall` | `11.sp` / `12.sp` | Bold | `0.55.sp` | ALL CAPS |

---

## 4. Shape, Borders & Elevation

- **Elevation:** `0.dp` everywhere. Do not use `shadowElevation` or `tonalElevation` on cards, buttons, bottom bars, dialogs, or sheets.
- **Corner Radii (`MagnetShapes`):**
  - `extraSmall` / `extraLarge`: `0.dp`
  - `small` / `medium`: `2.dp`
  - `large`: `4.dp`
- **Borders:**
  - Standard divider: `1.dp` `inkRule`
  - Focused / active / outlined button / dialog / sheet top: `1.5.dp` `inkPrimary`
  - Progress bars: Sharp `0.dp` rectangular track with solid fill and `1.dp` `inkPrimary` border

---

## 5. Layout, Spacing & Grid

- **Base Grid:** `4.dp` unit (`8.dp`, `12.dp`, `16.dp`, `24.dp`, `32.dp`).
- **Outer Horizontal Padding:** `24.dp` for hero/onboarding/forms; `16.dp` for dense lists (`Transfers`, `Feeds`).
- **Touch Targets:** Minimum `48.dp` for interactive icon buttons and toggles (`44.dp` minimum for compact buttons).
- **Full-Bleed Accent Bands:** Horizontal strips run edge-to-edge across the viewport width with zero horizontal padding.

---

## 6. Iconography & Stickers

- **Functional Icons:** Use sharp Material icons (`Icons.Sharp.*`) with monochrome `inkPrimary` tint.
- **Sticker Accents:** Bold-outlined flat blocks using `stickerBlue`, `stickerLilac`, `stickerOrange`, or `highlightAmber`, slightly rotated (`-6°` to `+6°`). Reserve strictly for onboarding, empty states, and feature banners.

---

## 7. Screen-by-Screen Application

| Screen | How to Apply the Style |
| :--- | :--- |
| **Onboarding / Welcome** | Script `magnet` wordmark + small monospace version subtitle, full-bleed amber strip, left-aligned ALL CAPS feature stack, bottom `GET STARTED →` green button. |
| **Transfers** | Header (`TRANSFERS` + count badge), compact amber summary strip when active, flat bordered download rows with tabular monospace speeds/ETAs and sharp progress bars. |
| **Add Download** | Bold ALL CAPS title, bordered URL/magnet input, rectangular chip selectors, bottom full-width green `ENQUEUE →` button. |
| **Download Detail** | Large tabular monospace percentage + speed hero, sharp segment visualization bar, key-value metadata table separated by `1.dp` hairlines. |
| **Feeds** | Compact monospace feed items with rectangular `NEW!` amber badges and crisp horizontal dividers. |
| **Browser / Search** | Flat bordered address bar on `PaperCanvas` with zero shadow and minimal chrome. |
| **Settings** | Grouped uppercase monospace section headers, flat toggle rows with `1.dp` ink rules, crisp high-contrast `MagnetToggle` switches. |

---

## 8. Theme Implementation

The design tokens are implemented in:
- `app/src/main/java/io/github/prateekthakur272/magnet/app/theme/Color.kt`
- `app/src/main/java/io/github/prateekthakur272/magnet/app/theme/Type.kt`
- `app/src/main/java/io/github/prateekthakur272/magnet/app/theme/Shape.kt`
- `app/src/main/java/io/github/prateekthakur272/magnet/app/theme/Theme.kt`

`dynamicColor` defaults to `false` in `MagnetTheme` so Android 12+ wallpaper theming does not override the brand palette. Access extended tokens anywhere in Compose via `MagnetThemeTokens.colors`.

---

## 9. Quick Do / Don't Checklist

- **Do:** Keep surfaces flat (`0.dp` shadow) with crisp ink borders and generous whitespace.
- **Do:** Use `InkPrimary` (`#141414`) text on both `ActionGreen` and `HighlightAmber`.
- **Do:** Use monospace tabular figures for download sizes, speeds, ETAs, and progress percentages.
- **Do:** Keep sticker accents restrained to onboarding, empty states, and banners.
- **Don't:** Use pill-shaped floating buttons, drop shadows, blur/glass effects, or gradients.
- **Don't:** Enable Material You dynamic colors over the brand palette by default.
- **Don't:** Crowd stickers or loud accent colors onto dense data rows in `Transfers`.
