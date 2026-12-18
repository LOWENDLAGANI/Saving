# Saving

Saving is a private, offline Android savings tracker. Set a goal, add money when you save, and see how close you are.

- [PLAN.md](PLAN.md) — the product, UI, data, and delivery plan.
- [app](app) — the Android app (Kotlin, Jetpack Compose, Material 3, Navigation 3, Room).

## Build

Requirements: JDK 17 and Android SDK 37.

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Run the unit tests:

```bash
./gradlew testDebugUnitTest
```

## GitHub Actions

The workflow in `.github/workflows/android.yml` runs on every push to `main` and on pull requests. It runs the unit tests, builds the debug APK, and uploads it as the `saving-debug-apk` artifact.

## Privacy

The app has no account, no ads, and no internet permission. Data stays on the phone, with optional Android Auto Backup.
