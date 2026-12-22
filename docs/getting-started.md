# Getting started

## Requirements

- Android Studio (latest stable) or command line with **JDK 17** (or newer)
- Android SDK platform **37** (compile and target); `minSdk` is **24** (Android 7.0)
- A connected Android device or emulator

## Build and run

```sh
./gradlew :app:installDebug        # install on a connected device or emulator
./gradlew :app:assembleDebug       # APK in app/build/outputs/apk/debug/
```

No external API keys or `google-services.json` are required to build or run Magnet.

## Checks

```sh
./gradlew :app:compileDebugKotlin
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

## Component catalog (debug builds only)

`ComponentsCatalogActivity` (in `app/src/debug/`) renders all 18 reusable design-system components interactively, with a live Light/Dark theme toggle, dialog, sheet, toggles, chips, segmented control, text field, banner, and empty block.

```sh
adb shell am start -n io.github.prateekthakur272.magnet/.ComponentsCatalogActivity
```

It is excluded from release builds.

## Updating screenshots

1. Install a debug build on a device in portrait mode.
2. Launch `MainActivity` or `ComponentsCatalogActivity`.
3. Capture with:

```sh
adb exec-out screencap -p > docs/screenshots/<name>.png
```
