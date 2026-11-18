# Su Terazisi

Offline, privacy-first Android spirit level (Kotlin, Jetpack Compose, Material 3, Navigation 3, accelerometer).

## Build & test
- Debug: `./gradlew assembleDebug`.
- Instrumented test (needs an emulator/device): `./gradlew connectedAndroidTest` (`app/src/androidTest/.../MainScreenTest.kt`).
- No unit tests and no CI yet.

## Layout
- Package `com.gokcank.suterazisi`, MVVM.
- `ui/main/RealLevelCanvas.kt` (2D bullseye) and `HorizontalLevelCanvas.kt` (1D landscape bar); sensor logic in
  `MainScreenViewModel.kt`.
- `ui/onboarding/`, `ui/settings/` (settings, About + bug report with recent logcat lines).
- Strings: `res/values/` (Turkish) and `res/values-en/`.

## Project rules
- Core measuring must work fully offline; never require network, location or other extra permissions for it.
- Stay focused on levelling: no unrelated extra tools (flashlight, compass…).
- If ads are added: one bottom banner that hides silently when offline; no interstitials.
- `PRIVACY_POLICY.md` must match what the app really does (currently it mentions ads the app does not have).
- Settings and calibration offsets live in SharedPreferences.

## Status (as of 2026-11-07)
- Project status: **archived** (set 2026-11-18; source of truth: the brain page).
- v1.0.0 (versionCode 1), last change 2026-07-25. Not on Play; name/logo not final. No release signing config, no ads yet.

## Open items
- AdMob decision, release signing, final name/logo, unit tests/CI.

## More context
Background, decisions and history are in the second brain: `/home/gokcank/ikinci-beyin/projects/su-terazisi.md` (read on demand).
