# Publishing MorpheBridge (AAB) to Google Play Internal Testing

Follow these steps to build a signed **Android App Bundle (`.aab`)** and distribute it to your POCO X7 Pro via Google Play Internal Testing.

> **Important Play Policy Note**: MorpheBridge does **not** package, modify, or impersonate Google's `com.google.android.apps.youtube.music`. However, because MorpheBridge explicitly targets `app.morphe.android.apps.youtube.music` (a third-party patched client not distributed on Google Play), keep distribution restricted to **Internal Testing** and review Google Play policy carefully before submitting to public production tracks.

## 1. Generate an Upload Keystore (One-Time)

Run `keytool` locally (never commit `.jks` or `keystore.properties` to Git):

```bash
keytool -genkeypair -v \
  -keystore morphebridge-upload.jks \
  -alias morphebridge-upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

Copy `keystore.properties.example` to `keystore.properties` at the repository root and fill in your credentials:

```properties
storeFile=../morphebridge-upload.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=morphebridge-upload
keyPassword=YOUR_KEY_PASSWORD
```

## 2. Build and Test the Release App Bundle

Run unit tests first, then build the signed `.aab`:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:bundleRelease
```

The generated bundle will be located at:
`app/build/outputs/bundle/release/app-release.aab`

Verify the bundle contains the KSP-generated AppFunctions schema (`morphe_app_function_service.xml`) and R8 mapping if needed.

## 3. Set Up Google Play Console

1. Open **Google Play Console** and click **Create app**:
   - App name: `MorpheBridge`
   - Default language: English
   - App or game: App
   - Free or paid: Free
2. Complete the initial Store Setup / App Content declarations (Privacy Policy, App Access, Ads declaration, Target Audience, Data Safety — MorpheBridge collects no personal data and makes no network requests itself).
3. Enroll in **Play App Signing** (recommended/required for `.aab` uploads).

## 4. Upload to Internal Testing

1. In Play Console, navigate to **Testing → Internal testing**.
2. Click **Create new release**.
3. Upload `app/build/outputs/bundle/release/app-release.aab`.
4. Add release notes (e.g., `1.0.0 - Initial MorpheBridge + AppFunctions build for Android 16`) and click **Next → Save → Roll out to Internal testing**.
5. Under the **Testers** tab:
   - Create an email list containing your test Google account(s).
   - Copy the **Opt-in URL** (`https://play.google.com/apps/internaltest/...`).

## 5. Install on POCO X7 Pro (Android 16 / HyperOS)

1. Open the Opt-in URL on your POCO X7 Pro using the enrolled Google account and accept the internal test invitation.
2. Tap **Download it on Google Play** to install MorpheBridge.
3. Verify Play-installed `MorpheBridge` detects Morphe (`app.morphe.android.apps.youtube.music`) and passes Phase 1 + Phase 2 checks.
