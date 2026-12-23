# Releasing

## Versioning

Update `versionCode` and `versionName` in `app/build.gradle.kts` before cutting a release:

```kotlin
defaultConfig {
    versionCode = 1
    versionName = "1.0"
}
```

## Signing

Release builds should be signed with a dedicated keystore stored outside the repository (never commit `.jks` files or passwords to Git).

Pass signing credentials via environment variables or a git-ignored `local.properties` / CI secrets when building releases.

## Build release artifacts

```sh
./gradlew :app:assembleRelease    # Release APK
```

The APK is written to `app/build/outputs/apk/release/`.

The release workflow publishes the signed APK, the R8 mapping file (`mapping-<tag>.txt`) and `SHA256SUMS.txt`.
Keep the mapping file for each release: it is needed to read obfuscated crash stack traces.

## Release checklist

- [ ] Bump `versionCode` and `versionName`.
- [ ] Run `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`.
- [ ] Verify third-party notices in **Settings → About → Open source licenses**.
- [ ] Confirm `ComponentsCatalogActivity` is not present in the release build (`app/src/debug/` only).
- [ ] Test installing and launching the signed release APK on a physical device.
- [ ] Tag the commit (`git tag vX.Y.Z`) and publish the release notes and APK.
