# Contributing

## Before opening a pull request

Run local checks and make sure they pass:

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

## Design rules

- Follow [UI_GUIDELINES.md](UI_GUIDELINES.md) — flat `0.dp` elevation, warm `PaperCanvas` (`#F4F4EE`), `InkPrimary` (`#141414`) borders and text, monospace typography with tabular numerals (`tnum`), sharp `0.dp`–`4.dp` corners.
- Reuse primitives from `app/ui/components/` (see [COMPONENTS.md](COMPONENTS.md)) instead of raw Material pills, rounded FABs, or drop-shadow cards.
- Use `MagnetThemeTokens.colors` rather than hardcoded hex values.
- Use `Icons.Sharp.*` for functional UI icons.
- Nested screen `Scaffold`s inside `MagnetNavHost` must set `contentWindowInsets = WindowInsets(0, 0, 0, 0)`.

## Code conventions

- Keep `domain/` pure Kotlin (no Android or Compose imports).
- Use Hilt ViewModels and `collectAsStateWithLifecycle()` in screens.
- Add third-party dependency licenses to `OpenSourceLicensesScreen.kt` whenever adding a new library to `gradle/libs.versions.toml`.

## Adding a feature (checklist)

1. Domain: model, repository method, use case.
2. Data: Room entity/DAO/DataStore and mapper updates.
3. Presentation: ViewModel, screen using Magnet UI primitives, route in `MagnetRoute` / `MagnetNavHost`.
4. Add unit tests for domain rules.
5. Update `docs/features.md` (and `docs/screenshots/` if the UI changed).
