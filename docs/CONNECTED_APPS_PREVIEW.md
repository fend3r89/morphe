# Connected Apps Developer Preview & AppFunctions Guide

MorpheBridge implements Jetpack **AndroidX AppFunctions `1.0.0`** (`androidx.appfunctions:appfunctions:1.0.0` + `androidx.appfunctions:appfunctions-compiler:1.0.0` via KSP) targeting Android 16 (API 36+).

> **Verification Boundary**: Local manifest registration and KSP schema generation do **not** mean Google Gemini can invoke MorpheBridge automatically in production. End-to-end assistant invocation requires Connected Apps Developer Preview onboarding and on-device testing.

## What MorpheBridge Exposes

Defined in `com.morphebridge.app.appfunctions.BaseMorpheAppFunctionService`:

| Function | Parameters | Behavior |
|---|---|---|
| `playSong` | `songTitle: String`, `artistName: String? = null` | Encodes `https://music.youtube.com/search?q=...` and launches an explicit `ACTION_VIEW` intent to `app.morphe.android.apps.youtube.music`. |
| `pausePlayback` | none | Dispatches `KEYCODE_MEDIA_PAUSE` via `AudioManager.dispatchMediaKeyEvent`. |
| `resumePlayback` | none | Dispatches `KEYCODE_MEDIA_PLAY` via `AudioManager.dispatchMediaKeyEvent`. |
| `skipNext` | none | Dispatches `KEYCODE_MEDIA_NEXT` via `AudioManager.dispatchMediaKeyEvent`. |
| `skipPrevious` | none | Dispatches `KEYCODE_MEDIA_PREVIOUS` via `AudioManager.dispatchMediaKeyEvent`. |

All declarations use `@AppFunctionDeclaration(isDescribedByKDoc = true)` and `@AppFunctionSerializable(isDescribedByKDoc = true)` so KSP extracts KDoc parameter and return descriptions into `morphe_app_function_service.xml`.

## Manifest & System Security Model

In `app/src/main/AndroidManifest.xml`:
- `MorpheAppFunctionService` requires `android.permission.BIND_APP_FUNCTION_SERVICE` (a privileged system permission so arbitrary third-party apps cannot bind or invoke your functions).
- `<property android:name="android.app.appfunctions.schema" android:value="app_functions_schema.xsd" />`
- `<property android:name="android.app.appfunctions.v2" android:value="morphe_app_function_service.xml" />`
- `<property android:name="android.app.appfunctions.app_metadata" android:resource="@xml/app_metadata" />`

## Connected Apps Developer Preview Requirements

1. **Developer Preview Access**: Request access to Google's **Connected Apps Platform** developer preview via the official Google for Developers portal.
2. **Play Console App Identity**: Your package (`com.morphebridge.app`) must be registered in Google Play Console (e.g., on the Internal Testing track) with matching signing certificates.
3. **Google Connected Console Setup**:
   - Link `com.morphebridge.app` from Google Play to your Connected Console configuration.
   - Configure app card metadata, brand identity, and safety/execution hints matching `res/xml/app_metadata.xml`.
   - Upload the signed `.aab` bundle containing the KSP-generated AppFunctions XML schema.
4. **On-Device Preview Testing**:
   - Use a test account enrolled in both Play Internal Testing and the Connected Apps developer preview on your Android 16 device (POCO X7 Pro).
   - Enable Developer Mode in the Connected Console / Gemini preview settings to inspect live tool discovery and schema invocation before any broader rollout.

## HyperOS / POCO X7 Pro Notes

- HyperOS battery optimization can restrict background app starts if the user has aggressive restrictions enabled. Verify whether HyperOS prompts or blocks `startActivity` from a bound system service (`MorpheAppFunctionService`) during on-device testing, and check **App info → Other permissions → Display pop-up windows while running in the background** if `playSong` fails when MorpheBridge is not in the foreground.
