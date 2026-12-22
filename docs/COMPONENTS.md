# Magnet — Reusable UI Components

All components live under `app/src/main/java/io/github/prateekthakur272/magnet/app/ui/components/` and consume `MagnetThemeTokens.colors`, `MaterialTheme.typography`, and sharp `0.dp`–`4.dp` shapes.

See [UI_GUIDELINES.md](UI_GUIDELINES.md) for the full design language.

## Component Inventory

| File | Components | Notes |
| :--- | :--- | :--- |
| `MagnetButtons.kt` | `MagnetButton`, `MagnetIconButton`, `MagnetButtonPair` | Variants: `Primary`, `Secondary`, `Ghost`, `Danger`; sizes: `Regular` (`52.dp`), `Compact` (`44.dp`); press scale `0.97f`; optional trailing arrow and loading spinner |
| `MagnetSurfaces.kt` | `MagnetCard`, `MagnetSectionHeader`, `MagnetBadge`, `MagnetAccentStrip` | Flat `0.dp` elevation surfaces, uppercase section headers, rectangular status badges (`Amber`, `Green`, `Blue`, `Lilac`, `Orange`, `Red`, `Neutral`), full-bleed perforated amber film-strip band |
| `MagnetControls.kt` | `MagnetToggle`, `MagnetChip`, `MagnetSegmentedControl` | High-contrast rectangular switch, filter chips, 2–5 option bordered segmented rail |
| `MagnetRows.kt` | `MagnetListRow`, `MagnetSelectionRow` | Settings/menu rows with `1.dp` rules and multi-select rows with independent trailing action slots |
| `MagnetTextField.kt` | `MagnetTextField` | Sharp bordered monospace input with uppercase label, helper/error text, leading icon, and clear button |
| `MagnetFeedback.kt` | `MagnetBanner`, `MagnetEmptyBlock`, `MagnetProgressBar` | Tone-aware inline banner (`Info`, `Success`, `Warning`, `Error`), empty state with rotated sticker-style icon badge, sharp rectangular progress bar (`Active`, `Paused`, `Complete`, `Error`) |
| `MagnetOverlays.kt` | `MagnetDialog`, `MagnetSheet` | Flat `1.5.dp` ink-bordered confirmation dialog and `RectangleShape` modal bottom sheet |

## Testing on a Connected Device

A **debug-only** showcase activity (`ComponentsCatalogActivity`) is available in `app/src/debug/`. It is excluded from release builds.

```bash
./gradlew :app:installDebug
adb shell am start -n io.github.prateekthakur272.magnet/.ComponentsCatalogActivity
```
