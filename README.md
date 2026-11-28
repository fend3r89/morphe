# MorpheBridge

Native Android application (`com.morphebridge.app`) built with **Kotlin**, **Jetpack Compose**, and **AndroidX AppFunctions 1.0.0** for **Android 16 (API 36)** / **HyperOS** (target device: POCO X7 Pro).

MorpheBridge acts as a lightweight local playback bridge between on-device AI assistants (via Android AppFunctions) and **Morphe** (`app.morphe.android.apps.youtube.music`).

## Architecture & Guarantees

- **Zero privileged dependencies**: Does **not** require root, Shizuku, `AccessibilityService`, `NotificationListenerService`, or a permanently running foreground service.
- **No package impersonation**: Never modifies or impersonates `com.google.android.apps.youtube.music`. All playback search URLs use explicit `Intent.ACTION_VIEW` intents scoped with `setPackage("app.morphe.android.apps.youtube.music")`.
- **Safe URL encoding**: `MorpheUrlBuilder` constructs `https://music.youtube.com/search?q=...` using strict UTF-8 percent encoding (`%20` for spaces).
- **AppFunctions (`androidx.appfunctions:appfunctions:1.0.0`)**:
  - `playSong(songTitle: String, artistName: String? = null)`
  - `pausePlayback()`
  - `resumePlayback()`
  - `skipNext()`
  - `skipPrevious()`
- **Media transport controls**: `MediaControlDispatcher` uses standard zero-permission `AudioManager.dispatchMediaKeyEvent(...)` (`KEYCODE_MEDIA_PAUSE`, `KEYCODE_MEDIA_PLAY`, `KEYCODE_MEDIA_NEXT`, `KEYCODE_MEDIA_PREVIOUS`). Because `dispatchMediaKeyEvent` routes to whichever app currently holds Android's active media session focus, delivery to Morphe is **not verified** until tested on actual hardware (POCO X7 Pro / HyperOS).

## Two-Phase Verification Workflow

### Phase 1: Verify Basic App & Play Button in Morphe
1. Open the project in Android Studio (AGP 9.1.0+, Android 16 / SDK 37 installed).
2. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
3. Build and install on your POCO X7 Pro (Android 16 / HyperOS) with USB debugging enabled:
   ```bash
   ./gradlew :app:installDebug
   ```
4. Open **MorpheBridge**:
   - Confirm **Connection Status** shows `Connected to Morphe` (or install Morphe first to verify missing-package handling).
   - Enter a song title (and optional artist), tap **Play in Morphe**, and verify Morphe opens the `https://music.youtube.com/search?q=...` query.
   - Note on HyperOS: If Morphe opens in a browser instead of Morphe, go to **Settings → Apps → Morphe → Open by default** and enable supported `music.youtube.com` links.

### Phase 2: Verify AndroidX AppFunctions Registration
1. Inspect the KSP-generated files after building:
   - `app/build/generated/ksp/debug/kotlin/com/morphebridge/app/appfunctions/MorpheAppFunctionService.kt`
   - `app/build/generated/ksp/debug/resources/morphe_app_function_service.xml`
2. Check the **AppFunctions Registration Status** card inside MorpheBridge on your POCO X7 Pro.
3. Verify OS-level AppFunction registration over ADB on Android 16+:
   ```bash
   adb shell dumpsys app_function
   ```
4. See [docs/CONNECTED_APPS_PREVIEW.md](docs/CONNECTED_APPS_PREVIEW.md) for Connected Apps developer preview requirements and testing boundaries.
5. See [docs/GOOGLE_PLAY_INTERNAL_TESTING.md](docs/GOOGLE_PLAY_INTERNAL_TESTING.md) for signed `.aab` builds and Google Play Internal Testing distribution.

## GitHub Synchronization

- `.gitignore` excludes `.gradle/`, `app/build/`, `local.properties`, `*.jks`, `*.keystore`, and `keystore.properties`.
- A GitHub Actions CI workflow is included at `.github/workflows/android-ci.yml` to run unit tests and assemble the debug APK on every push/PR.
