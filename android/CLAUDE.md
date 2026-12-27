# Zen Android

## Shipping a release

Releases are automatic (`.github/workflows/android-release.yml`, on `android-app` only).

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Write `RELEASE_NOTES.md` in English: a few bullets, like the previous releases.
3. Update `README.md` if a feature changed, commit and push to `android-app` (never force).

The workflow sees that `vX.Y.Z` does not exist yet. It runs the tests, builds and signs the APK from the
repository secrets, checks that the certificate SHA-256 is
`3831d47b98033c02a16bacef73d9f6b5461b5a49510d94fdda015f7c2d1db3ab`, then publishes the release with
`zen-android-X.Y.Z-arm64.apk`. A push that keeps an already released version only runs the tests.
Obtainium shows the tag as the version (`android-v` was dropped after 0.7.21).
Old GitHub Releases stay: they cost nothing and allow a rollback.

Secrets: `KEYSTORE_BASE64` (the `.jks` in base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

### Manual fallback

Use this only when the workflow cannot run.

1. Check that `keystore.properties` exists: without it, Gradle quietly signs with the debug key.
2. With `JAVA_HOME=/opt/homebrew/opt/openjdk@17`, run `./gradlew :app:testDebugUnitTest :app:assembleRelease`.
3. Check the certificate with `apksigner verify --print-certs` (same SHA-256 as above).
4. Delete the old APKs in `~/Documents/Projects/zen/release/`, then copy the new one there as `zen-android-X.Y.Z-arm64.apk`.
5. `gh release create vX.Y.Z <apk> --repo ericmatte/zen-browser-android --target <sha> --title "Zen Android X.Y.Z" --notes-file RELEASE_NOTES.md`.

## GeckoView upgrades

A Stop hook (`scripts/check-geckoview.sh`) blocks the end of a turn when the app has unreleased changes
and Mozilla has a newer stable GeckoView. When it fires: bump the version in `app/build.gradle.kts`,
run the tests, check the app on the emulator (a new engine can change behaviour), then ship a release.
