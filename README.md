# Magnet

A native Android download manager built with Kotlin, Jetpack Compose and Material 3.
Supports direct HTTP/HTTPS downloads, magnet links, RSS feeds, multi-provider search, and a built-in browser with media sniffing and ad blocking — all wrapped in a crisp, flat paper-and-ink UI.

<p align="center">
  <img src="docs/screenshots/transfers.png" width="230" alt="Transfers screen">
  <img src="docs/screenshots/transfers-dark.png" width="230" alt="Transfers dark mode">
  <img src="docs/screenshots/detail.png" width="230" alt="Download detail">
</p>

## Screenshots

All screenshots use sample data from the debug-only preview activity (`ScreenshotPreviewActivity`).

| Transfers | Transfers (dark) | Details |
|---|---|---|
| <img src="docs/screenshots/transfers.png" width="240"> | <img src="docs/screenshots/transfers-dark.png" width="240"> | <img src="docs/screenshots/detail.png" width="240"> |

| Add Download | Search | Feeds |
|---|---|---|
| <img src="docs/screenshots/add.png" width="240"> | <img src="docs/screenshots/search.png" width="240"> | <img src="docs/screenshots/feeds.png" width="240"> |

| Settings | Open Source Licenses | Components Catalog |
|---|---|---|
| <img src="docs/screenshots/settings.png" width="240"> | <img src="docs/screenshots/licenses.png" width="240"> | <img src="docs/screenshots/components.png" width="240"> |

## Features

- **Transfers**: queue management with live status strip, filter chips (`ALL`, `ACTIVE`, `PAUSED`, `DONE`, `ERRORS`), pause/resume all, copied-link detection banner, governance hold banners, and tabular monospace metrics.
- **Add Download**: paste HTTP/HTTPS, magnet, or video links with optional custom title, download kind switcher, and video quality picker.
- **Download Detail**: hero progress card, metadata rows, open/share/export actions for completed files, and safe removal confirmation.
- **Search**: search across configured providers with quick download actions and source badges.
- **Feeds**: subscribe to RSS feeds, background sync every 6 hours, per-feed toggles, and one-tap download for feed items.
- **Browser**: built-in WebView with ad blocking (plus blocked-request badge), bookmarks, browsing history, and automatic media sniffing.
- **Settings**: device status & download stats, Wi-Fi/charging/schedule governance rules, concurrency slider, default video quality, JSON backup & restore, and **Open source licenses**.

## Getting started

Requirements: Android Studio (latest stable) with **JDK 17+**, and Android SDK **37** (`minSdk` 24).

```sh
./gradlew :app:installDebug
```

More detail in [docs/getting-started.md](docs/getting-started.md).

## Documentation

| Doc | Contents |
|---|---|
| [User guide](docs/user-guide.md) | Everyday guide to downloading, feeds, browser, settings, and troubleshooting |
| [Getting started](docs/getting-started.md) | Requirements, building, checks, debug component catalog |
| [Architecture](docs/architecture.md) | Layers, package layout, data & download flow |
| [Features](docs/features.md) | What each tab and secondary screen does |
| [UI Guidelines](docs/UI_GUIDELINES.md) | Design language, color tokens, typography, shapes, spacing |
| [Components](docs/COMPONENTS.md) | Reusable Jetpack Compose design-system inventory |
| [Flows](docs/FLOWS.md) | UI navigation & download lifecycle |
| [Releasing](docs/releasing.md) | Versioning, signing, building a release APK |
| [Contributing](docs/contributing.md) | Conventions, checks to run, how to add a feature |

## Tech stack

Kotlin · Jetpack Compose (Material 3) · Hilt + KSP · Coroutines / Flow · Navigation Compose · Room · DataStore · OkHttp · WorkManager · `libtorrent4j` · `youtubedl-android`.

## License

No license file has been added to the repository yet. Add one (for example MIT or GPL-3.0) before accepting outside contributions or redistributing. Third-party libraries are listed in the app under **Settings → About → Open source licenses**.
