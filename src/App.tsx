/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useMemo, useState } from 'react';
import {
  CheckCircle2,
  Code2,
  ExternalLink,
  FileCode2,
  FolderGit2,
  Layers,
  Music,
  Play,
  ShieldAlert,
  Smartphone,
  Terminal,
} from 'lucide-react';

const TARGET_PACKAGE = 'app.morphe.android.apps.youtube.music';
const BASE_SEARCH_URL = 'https://music.youtube.com/search';

function buildSearchUrl(songTitle: string, artistName: string): string | null {
  const cleanTitle = songTitle.trim();
  if (!cleanTitle) return null;
  const cleanArtist = artistName.trim();
  const query = cleanArtist ? `${cleanTitle} ${cleanArtist}` : cleanTitle;
  const encoded = encodeURIComponent(query).replace(/[!'()*]/g, (c) =>
    `%${c.charCodeAt(0).toString(16).toUpperCase()}`
  );
  return `${BASE_SEARCH_URL}?q=${encoded}`;
}

const APP_FUNCTIONS = [
  {
    name: 'playSong(songTitle, artistName?)',
    description:
      'Constructs a safe UTF-8 YouTube Music search URL and launches an explicit ACTION_VIEW intent scoped to app.morphe.android.apps.youtube.music.',
    throws: 'AppFunctionInvalidArgumentException | AppFunctionElementNotFoundException',
  },
  {
    name: 'pausePlayback()',
    description:
      'Dispatches KEYCODE_MEDIA_PAUSE via AudioManager.dispatchMediaKeyEvent to the active system media session (unverified until tested on device).',
    throws: 'AppFunctionAppUnknownException',
  },
  {
    name: 'resumePlayback()',
    description:
      'Dispatches KEYCODE_MEDIA_PLAY via AudioManager.dispatchMediaKeyEvent to the active system media session.',
    throws: 'AppFunctionAppUnknownException',
  },
  {
    name: 'skipNext()',
    description:
      'Dispatches KEYCODE_MEDIA_NEXT via AudioManager.dispatchMediaKeyEvent to the active system media session.',
    throws: 'AppFunctionAppUnknownException',
  },
  {
    name: 'skipPrevious()',
    description:
      'Dispatches KEYCODE_MEDIA_PREVIOUS via AudioManager.dispatchMediaKeyEvent to the active system media session.',
    throws: 'AppFunctionAppUnknownException',
  },
];

const PROJECT_FILES = [
  { path: 'settings.gradle.kts', role: 'Root Gradle project configuration (MorpheBridge)' },
  { path: 'gradle/libs.versions.toml', role: 'AGP 9.1.0, Kotlin 2.2.10, KSP, Compose BOM, AppFunctions 1.0.0' },
  { path: 'app/build.gradle.kts', role: 'App module config, compileSdk 37, targetSdk 36, R8, Robolectric tests' },
  { path: 'app/src/main/AndroidManifest.xml', role: '<queries> for Morphe + MorpheAppFunctionService declaration' },
  { path: 'app/src/main/res/xml/app_metadata.xml', role: 'AppFunctions global metadata and agent instructions' },
  { path: 'app/src/main/java/com/morphebridge/app/playback/MorpheUrlBuilder.kt', role: 'Safe UTF-8 YouTube Music search URL construction' },
  { path: 'app/src/main/java/com/morphebridge/app/playback/MorpheIntentFactory.kt', role: 'Explicit ACTION_VIEW intent builder targeting Morphe' },
  { path: 'app/src/main/java/com/morphebridge/app/playback/MorphePackageChecker.kt', role: 'Graceful Morphe installation and intent handler verification' },
  { path: 'app/src/main/java/com/morphebridge/app/playback/MediaControlDispatcher.kt', role: 'Zero-permission AudioManager media key dispatch' },
  { path: 'app/src/main/java/com/morphebridge/app/appfunctions/BaseMorpheAppFunctionService.kt', role: 'KSP @AppFunctionServiceEntryPoint exposing 5 @AppFunctionDeclaration tools' },
  { path: 'app/src/main/java/com/morphebridge/app/ui/MorpheBridgeScreen.kt', role: 'Jetpack Compose Material 3 UI (status, inputs, play, log, AppFunctions)' },
  { path: 'app/src/test/java/com/morphebridge/app/playback/MorpheUrlBuilderTest.kt', role: 'JVM unit tests for URL encoding and validation' },
  { path: 'app/src/test/java/com/morphebridge/app/playback/MorpheIntentFactoryTest.kt', role: 'Robolectric unit tests for explicit Morphe Intent generation' },
  { path: 'docs/CONNECTED_APPS_PREVIEW.md', role: 'Connected Apps developer preview registration requirements' },
  { path: 'docs/GOOGLE_PLAY_INTERNAL_TESTING.md', role: 'Signed AAB build and Google Play Internal Testing guide' },
];

export default function App() {
  const [songTitle, setSongTitle] = useState('Midnight City');
  const [artistName, setArtistName] = useState('M83');
  const [activeTab, setActiveTab] = useState<'overview' | 'files' | 'publish'>('overview');

  const generatedUrl = useMemo(
    () => buildSearchUrl(songTitle, artistName),
    [songTitle, artistName]
  );

  return (
    <div className="min-h-screen bg-[#0B0E14] text-[#E6EDF3] antialiased">
      <header className="border-b border-[#1F2937] bg-[#0D1119]/90 backdrop-blur">
        <div className="mx-auto flex max-w-5xl flex-wrap items-center justify-between gap-4 px-6 py-4">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#FF3B5C]/15 text-[#FF3B5C] ring-1 ring-[#FF3B5C]/30">
              <Music className="h-5 w-5" />
            </div>
            <div>
              <h1 className="text-lg font-semibold tracking-tight">MorpheBridge</h1>
              <p className="text-xs text-[#9BA8BD]">
                Native Android App (<span className="font-mono text-[#7DD3FC]">com.morphebridge.app</span>) · Kotlin + Jetpack Compose + AppFunctions 1.0.0
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2 text-xs">
            <span className="inline-flex items-center gap-1.5 rounded-md border border-[#2B364B] bg-[#121722] px-2.5 py-1 font-mono text-[#9BA8BD]">
              <Smartphone className="h-3.5 w-3.5 text-[#7DD3FC]" />
              POCO X7 Pro · Android 16 (API 36) · HyperOS
            </span>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-5xl space-y-6 px-6 py-6">
        <div className="rounded-xl border border-amber-500/30 bg-amber-500/10 p-4 text-sm text-amber-100">
          <div className="flex items-start gap-3">
            <ShieldAlert className="mt-0.5 h-5 w-5 shrink-0 text-amber-400" />
            <div className="space-y-1">
              <p className="font-medium text-amber-300">
                Native Android Gradle Project Ready for Android Studio / GitHub Sync
              </p>
              <p className="text-xs leading-relaxed text-amber-100/85">
                All Android source files, Gradle build scripts, AndroidX AppFunctions KSP declarations, Compose UI, and unit tests are generated in the workspace root (<span className="font-mono">app/</span>, <span className="font-mono">gradle/</span>, <span className="font-mono">docs/</span>). This browser container does not include a JDK or Android SDK, so run <span className="font-mono">./gradlew :app:testDebugUnitTest</span> and <span className="font-mono">./gradlew :app:installDebug</span> in Android Studio or your local machine to verify compilation and test on your POCO X7 Pro.
              </p>
            </div>
          </div>
        </div>

        <nav className="flex gap-2 border-b border-[#1F2937] pb-3">
          {[
            { id: 'overview', label: 'Architecture & URL Tester', icon: Layers },
            { id: 'files', label: 'Generated Android Files', icon: FolderGit2 },
            { id: 'publish', label: 'Verification & Play Internal Testing', icon: Terminal },
          ].map(({ id, label, icon: Icon }) => {
            const active = activeTab === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => setActiveTab(id as typeof activeTab)}
                className={`inline-flex items-center gap-2 rounded-lg px-3.5 py-2 text-xs font-medium transition ${
                  active
                    ? 'bg-[#FF3B5C] text-white'
                    : 'bg-[#121722] text-[#9BA8BD] hover:bg-[#1A2232] hover:text-white'
                }`}
              >
                <Icon className="h-3.5 w-3.5" />
                {label}
              </button>
            );
          })}
        </nav>

        {activeTab === 'overview' && (
          <div className="grid gap-6 lg:grid-cols-2">
            <section className="rounded-xl border border-[#2B364B] bg-[#121722] p-5 space-y-4">
              <div className="flex items-center justify-between">
                <h2 className="text-sm font-semibold uppercase tracking-wider text-[#9BA8BD]">
                  Search URL & Explicit Intent Preview
                </h2>
                <span className="font-mono text-[11px] text-[#34D399]">MorpheUrlBuilder</span>
              </div>

              <div className="space-y-3">
                <div>
                  <label className="mb-1 block text-xs text-[#9BA8BD]">Song title *</label>
                  <input
                    value={songTitle}
                    onChange={(e) => setSongTitle(e.target.value)}
                    placeholder="e.g. Midnight City"
                    className="w-full rounded-lg border border-[#2B364B] bg-[#0B0E14] px-3 py-2 text-sm text-white outline-none focus:border-[#FF3B5C]"
                  />
                </div>
                <div>
                  <label className="mb-1 block text-xs text-[#9BA8BD]">Artist name (optional)</label>
                  <input
                    value={artistName}
                    onChange={(e) => setArtistName(e.target.value)}
                    placeholder="e.g. M83"
                    className="w-full rounded-lg border border-[#2B364B] bg-[#0B0E14] px-3 py-2 text-sm text-white outline-none focus:border-[#FF3B5C]"
                  />
                </div>
              </div>

              <div className="space-y-2 rounded-lg border border-[#2B364B] bg-[#0B0E14] p-3 font-mono text-xs">
                <div className="text-[#9BA8BD]">Intent Action: <span className="text-white">android.intent.action.VIEW</span></div>
                <div className="text-[#9BA8BD]">Target Package: <span className="text-[#7DD3FC]">{TARGET_PACKAGE}</span></div>
                <div className="text-[#9BA8BD] break-all">
                  Constructed URI:{' '}
                  <span className="text-[#34D399]">
                    {generatedUrl ?? 'Invalid: songTitle must not be blank'}
                  </span>
                </div>
              </div>

              {generatedUrl && (
                <a
                  href={generatedUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-2 rounded-lg bg-[#1A2232] px-3 py-2 text-xs font-medium text-[#7DD3FC] hover:bg-[#232D42]"
                >
                  <Play className="h-3.5 w-3.5" />
                  Inspect URL in Browser Tab
                  <ExternalLink className="h-3 w-3" />
                </a>
              )}
            </section>

            <section className="rounded-xl border border-[#2B364B] bg-[#121722] p-5 space-y-4">
              <div className="flex items-center justify-between">
                <h2 className="text-sm font-semibold uppercase tracking-wider text-[#9BA8BD]">
                  AndroidX AppFunctions Contract
                </h2>
                <span className="font-mono text-[11px] text-[#7DD3FC]">androidx.appfunctions:1.0.0</span>
              </div>

              <div className="space-y-2.5">
                {APP_FUNCTIONS.map((fn) => (
                  <div
                    key={fn.name}
                    className="rounded-lg border border-[#2B364B] bg-[#0B0E14] p-3 space-y-1"
                  >
                    <div className="flex items-center gap-2 font-mono text-xs font-semibold text-[#7DD3FC]">
                      <Code2 className="h-3.5 w-3.5 text-[#FF3B5C]" />
                      {fn.name}
                    </div>
                    <p className="text-xs text-[#9BA8BD] leading-relaxed">{fn.description}</p>
                    <p className="font-mono text-[10px] text-[#6B7280]">Throws: {fn.throws}</p>
                  </div>
                ))}
              </div>
            </section>
          </div>
        )}

        {activeTab === 'files' && (
          <section className="rounded-xl border border-[#2B364B] bg-[#121722] p-5 space-y-3">
            <h2 className="text-sm font-semibold uppercase tracking-wider text-[#9BA8BD]">
              Complete Android Project Inventory ({PROJECT_FILES.length} core files)
            </h2>
            <div className="divide-y divide-[#1F2937]">
              {PROJECT_FILES.map((item) => (
                <div key={item.path} className="flex flex-col gap-1 py-2.5 sm:flex-row sm:items-center sm:justify-between">
                  <div className="flex items-center gap-2 font-mono text-xs text-[#7DD3FC]">
                    <FileCode2 className="h-3.5 w-3.5 shrink-0 text-[#FF3B5C]" />
                    {item.path}
                  </div>
                  <span className="text-xs text-[#9BA8BD]">{item.role}</span>
                </div>
              ))}
            </div>
          </section>
        )}

        {activeTab === 'publish' && (
          <div className="grid gap-6 md:grid-cols-2">
            <section className="rounded-xl border border-[#2B364B] bg-[#121722] p-5 space-y-3">
              <h2 className="text-sm font-semibold uppercase tracking-wider text-[#9BA8BD]">
                Two-Phase Device Verification
              </h2>
              <ul className="space-y-2.5 text-xs text-[#D1D5DB] leading-relaxed">
                <li className="flex items-start gap-2">
                  <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-[#34D399]" />
                  <span>
                    <strong>Phase 1 (Playback Bridge):</strong> Run <span className="font-mono text-[#7DD3FC]">./gradlew :app:testDebugUnitTest</span> then <span className="font-mono text-[#7DD3FC]">./gradlew :app:installDebug</span> on POCO X7 Pro. Verify Connection Status detects <span className="font-mono">{TARGET_PACKAGE}</span> and Play launches the search URL in Morphe.
                  </span>
                </li>
                <li className="flex items-start gap-2">
                  <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-[#34D399]" />
                  <span>
                    <strong>Phase 2 (AppFunctions Registry):</strong> Check <span className="font-mono text-[#7DD3FC]">adb shell dumpsys app_function</span> and inspect KSP-generated <span className="font-mono">morphe_app_function_service.xml</span>. Connected Apps Developer Console linking is required before testing Gemini invocation.
                  </span>
                </li>
              </ul>
            </section>

            <section className="rounded-xl border border-[#2B364B] bg-[#121722] p-5 space-y-3">
              <h2 className="text-sm font-semibold uppercase tracking-wider text-[#9BA8BD]">
                Play Internal Testing (.aab)
              </h2>
              <pre className="overflow-x-auto rounded-lg border border-[#2B364B] bg-[#0B0E14] p-3 font-mono text-[11px] text-[#D1D5DB]">
{`# 1. Create upload keystore (never commit)
keytool -genkeypair -v -keystore morphebridge-upload.jks \\
  -alias morphebridge-upload -keyalg RSA -keysize 2048 -validity 10000

# 2. Copy keystore.properties.example -> keystore.properties
# 3. Build signed Android App Bundle
./gradlew :app:testDebugUnitTest
./gradlew :app:bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab`}
              </pre>
              <p className="text-xs text-[#9BA8BD]">
                Full step-by-step instructions are in <span className="font-mono text-[#7DD3FC]">docs/GOOGLE_PLAY_INTERNAL_TESTING.md</span> and <span className="font-mono text-[#7DD3FC]">docs/CONNECTED_APPS_PREVIEW.md</span>.
              </p>
            </section>
          </div>
        )}
      </main>
    </div>
  );
}
