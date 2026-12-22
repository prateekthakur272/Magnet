# Architecture

Magnet follows a layered Android architecture using Kotlin, Jetpack Compose, Hilt, Room, DataStore, and Coroutines/Flow.

## Package layout

Root package: `io.github.prateekthakur272.magnet`

| Package | Responsibility |
|---|---|
| `app/navigation/` | Type-safe routes (`MagnetRoute`), top-level tabs (`TopLevelDestination`), `MagnetNavHost`, and flat `MagnetBottomBar` |
| `app/theme/` | Paper-and-ink palette (`Color.kt`), monospace typography (`Type.kt`), sharp shapes (`Shape.kt`), and `MagnetTheme` / `MagnetThemeTokens` |
| `app/ui/components/` | Reusable design-system primitives (`MagnetButtons`, `MagnetSurfaces`, `MagnetControls`, `MagnetRows`, `MagnetTextField`, `MagnetFeedback`, `MagnetOverlays`) |
| `presentation/` | Feature screens & Hilt ViewModels (`transfers`, `add`, `detail`, `search`, `feeds`, `browser`, `settings`) |
| `domain/model/` | Pure Kotlin models (`DownloadItem`, `DownloadStatus`, `DownloadKind`, `PauseReason`, `AppSettings`, `FeedModels`, `BrowserModels`) |
| `domain/repository/` | Repository interfaces (`DownloadRepository`, `FeedRepository`, `BrowserRepository`, `SettingsRepository`) |
| `domain/usecase/` | Focused use cases (`ObserveDownloadsUseCase`, `EnqueueDownloadUseCase`, `PauseDownloadUseCase`, `ResumeDownloadUseCase`, `PauseAllDownloadsUseCase`, `ResumeAllDownloadsUseCase`, `RemoveDownloadUseCase`, etc.) |
| `data/local/db/` | Room database (`MagnetDatabase`), entities, DAOs, and type converters |
| `data/local/prefs/` | DataStore preferences (`SettingsPreferencesDataSource`) |
| `data/mapper/` | Entity-to-domain mappers |
| `data/repository/` | Concrete Room and DataStore repository implementations |
| `engine/http/` | HTTP download engine (`HttpDownloadEngine`) |
| `engine/governance/` | Device/network/power/storage rule evaluator (`TransferGovernance`) |
| `engine/browser/` | Media sniffer (`MediaSniffer`) and ad blocker (`AdBlocker`) |
| `engine/feeds/` | RSS feed fetcher (`FeedFetcher`) |
| `engine/share/` | Incoming share/clipboard link parser (`ShareLinkParser`) |
| `engine/util/` | Formatting helpers (`FormatUtils`) |
| `service/` | Foreground service (`DownloadService`), coordinator (`DownloadCoordinator`), and notifications (`DownloadNotificationHelper`) |
| `di/` | Hilt modules (`CoroutineModule`, `NetworkModule`, `RepositoryModule`, `DataStoreModule`, `DatabaseModule`) |

## State & inset conventions

- Screens collect immutable state with `collectAsStateWithLifecycle()`.
- `MagnetNavHost` owns the outer `Scaffold` and `MagnetBottomBar`, scoping its `contentWindowInsets` to `statusBars` (top + horizontal).
- Nested screen `Scaffold`s set `contentWindowInsets = WindowInsets(0, 0, 0, 0)` so system-bar padding is never doubled above the bottom bar border.

See [FLOWS.md](FLOWS.md) for the UI navigation graph and download state machine.
