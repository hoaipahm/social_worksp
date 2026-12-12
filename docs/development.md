# Development Guide

> Development is paused. These commands document the saved prototype and do not authorize device permissions, account login, or message delivery.

## Toolchain

| Tool | Pinned / required version |
| :--- | :--- |
| Java | JDK 17 |
| Python | 3.12+ |
| Android Gradle Plugin | 9.5.3 |
| Kotlin | 2.5.0 |
| Compose BOM | 2026.12.00 |
| Gradle | 9.6.0, wrapper checksum pinned |
| Android SDK | Compile 37.2, target 37, minimum 26 |
| Build Tools | 36.0.0 |

Other dependencies are pinned in `gradle/libs.versions.toml`. No dependency upgrades are part of the pause publication.

## Windows setup

```powershell
python scripts/inspect-toolchain.py
python scripts/bootstrap-android.py
# Review and accept Android SDK licenses using the official SDK Manager.
.\.tools\android-sdk\cmdline-tools\19.0\bin\sdkmanager.bat --sdk_root="$PWD\.tools\android-sdk" --licenses
python scripts/fetch-fonts.py
python scripts/check-project.py
.\scripts\build.ps1
```

The bootstrap uses isolated project tooling and verifies downloaded archives. It does not change global Java/Gradle installations. Existing SDK users should set `sdk.dir` in ignored `local.properties` or configure Android SDK environment variables, then use the Gradle wrapper directly. AGP 9 uses built-in Kotlin for Android modules with a separate Compose plugin.

## Build and validate

```powershell
.\scripts\build.ps1 -Tasks ':core:model:test', ':app:testDemoSafeDebugUnitTest'
.\scripts\build.ps1 -Tasks ':app:assembleDemoSafeDebug', ':app:assembleLiveSafeDebug'
.\scripts\build.ps1 -Tasks ':app:assembleDemoSafeBenchmark'
.\scripts\build.ps1 -Tasks ':app:lintDemoSafeDebug', ':app:lintLiveSafeDebug'
.\scripts\build.ps1 -Tasks ':spikes:m0:testDebugUnitTest', ':spikes:m0:assembleDebug', ':spikes:m0:lintDebug'
python scripts/check-project.py
python scripts/check-m0-lab.py
python scripts/check-live-apk.py app/build/outputs/apk/liveSafe/debug/app-live-safe-debug.apk
```

On Linux/macOS, invoke the equivalent tasks with `./gradlew`. The checked-in fonts allow a clean checkout to build without rerunning the font downloader. No APK installs automatically.

| Artifact | Relative path |
| :--- | :--- |
| Demo debug | `app/build/outputs/apk/demoSafe/debug/app-demo-safe-debug.apk` |
| Live debug | `app/build/outputs/apk/liveSafe/debug/app-live-safe-debug.apk` |
| Demo R8 benchmark | `app/build/outputs/apk/demoSafe/benchmark/app-demo-safe-benchmark.apk` |
| M0 Lab | `spikes/m0/build/outputs/apk/debug/m0-debug.apk` |

Benchmark is profileable, optimized, and signed with a local debug key; it is not a production release. The `full` edition reserves future optional tier-C integration and currently adds no such connector. The live inbox remains empty.

## Generated demo files

The four small JPG/WAV/MP4/PDF files in `app/src/demo/assets/attachments` are generated synthetic fixtures. They are copied into demo-private storage; live does not package them. To regenerate, use `scripts/generate-demo-attachments.py` with Pillow, reportlab, and imageio-ffmpeg in a separate tooling environment. Those packages are not Android runtime dependencies.

The demo conversation provides real export/share actions for existing files. Android 10+ uses `Download/HopNhat`; Android 8–9 uses the system Save As picker. An illustrative 62% upload has no file action. Block/mute/delete remain local prototype behavior.

## Native TDLib experiment

Pinned source: `scripts/tdlib/sources.json`. Build recipe: `scripts/tdlib/Dockerfile`. The Dockerfile expects a checkout of the pinned official TDLib commit as its build context.

```powershell
# After checking out and verifying the pinned TDLib source:
docker build --file scripts/tdlib/Dockerfile --output type=local,dest=.tools/tdlib-android PATH_TO_PINNED_TDLIB_SOURCE
python scripts/check-tdlib-artifact.py
.\scripts\build.ps1 -Tasks ':spikes:m0:assembleDebug'
python scripts/check-tdlib-artifact.py --apk spikes/m0/build/outputs/apk/debug/m0-debug.apk
```

The output must contain `jniLibs/arm64-v8a/libtdjsonjava.so` plus TDLib/OpenSSL license files. It is an experiment for the primary arm64 phone, not a universal native release. At pause, the build had reached linking but had not exported a verified artifact. Do not infer native availability from a successful Java/Kotlin-only lab build.

## Device verification

Run device experiments only after explicit user action. No build step grants notification access, changes battery policy, logs into accounts, or sends a message. Follow the [lab runbook](spikes/m0-lab-runbook.md).

```powershell
.\scripts\measure-performance.ps1 -Serial DEVICE_SERIAL -Action ColdStart
.\scripts\measure-performance.ps1 -Serial DEVICE_SERIAL -Action Frames
.\scripts\measure-performance.ps1 -Serial DEVICE_SERIAL -Action Memory
python scripts/collect-m0-report.py DEVICE_SERIAL
```

ColdStart stops/reopens only Hop Nhat and preserves its data. Raw measurements and device screenshots remain under ignored `docs/evidence/local/`. Do not put real device serials into shared instructions.

`AttachmentFilesTest.sharesEachFixtureUsingReadOnlyContentUris` is skipped on Windows because Android FileProvider uses Unix path separators. Verify the actual chooser on a device; never choose a recipient automatically. API 26 Robolectric tests do not certify a real Android 8/9 picker.

## Continuous integration

[Android checks](../.github/workflows/android.yml) defines source checks, model/UI/lab tests, builds, lint, a live APK scan, and artifact upload. Workflow configuration is not evidence of a successful hosted run. Record the actual run status when available.
