<p align="center">
  <img src="icon.png" alt="Doraeffectz" width="128" />
</p>

<h1 align="center">Doraeffectz</h1>

[![Version](https://img.shields.io/badge/version-1.0.0-111111)](https://github.com/Baba01hacker666/doraeffectz/releases)
[![License](https://img.shields.io/badge/license-MIT-555555)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Android-333333)

Doraeffectz is an effects-first video editor for Android phones and tablets. It pairs a multi-track timeline with keyframes, color grading, GPU effects and transitions, an audio mixer and on-device AI tools, and exports up to 4K. It is free and open source under the MIT license, with no account to create and no ads or analytics. Your projects stay on your device.

The Doraeffectz 1.0 studio release centers on a quiet monochrome editor: black and charcoal surfaces, white primary actions, flat fills, custom line icons and a clean studio typeface. Clips, text and image/video overlays can be selected, moved, resized and rotated directly in the preview. See [docs/features.md](docs/features.md) for the full feature map, [docs/architecture.md](docs/architecture.md) for how the pieces fit together, and [docs/building.md](docs/building.md) for build and CI instructions.


- **Open source.** All of Doraeffectz is MIT licensed.

## Install and builds

GitHub Releases is the only place Doraeffectz is published. Push and pull-request CI runs repository validators and the JVM test suite only; debug APK builds run separately on demand or release tags, producing distinct ARMv7 and ARM64 artifacts. See [docs/building.md](docs/building.md) for complete local build, test and CI instructions.

Doraeffectz needs Android 8.0 (API 26) or newer and a GPU with OpenGL ES 3.0. Builds are split by ABI, with a universal APK for devices whose ABI is unknown:

| APK | For |
| --- | --- |
| `-arm64-v8a.apk` | Most modern phones and tablets |
| `-armeabi-v7a.apk` | Older 32-bit ARM phones |
| `-x86_64.apk` | x86_64 Chromebooks and emulators |
| `-x86.apk` | 32-bit x86 emulators |
| `-universal.apk` | Any supported device |

The package ID is `com.doraeffectz.editor`. Debug, QA and streaming variants use an application-ID suffix so they can sit side by side with a release build. A local debug build is produced with `./gradlew :app:assembleDebug --dependency-verification=off`; the APK lands in `app/build/outputs/apk/debug/`.

### Verify the download

Every release artifact has a `.sha256` checksum beside it. On macOS or Linux, compare `shasum -a 256 Doraeffectz-<version>-<abi>.apk` with the first value in the matching `.sha256` file. On Windows PowerShell:

```powershell
(Get-FileHash .\Doraeffectz-<version>-arm64-v8a.apk).Hash -eq (Get-Content .\Doraeffectz-<version>-arm64-v8a.apk.sha256).Split()[0]
```

With Android SDK build tools installed, `apksigner verify --print-certs <apk>` prints the signing-certificate SHA-256 digest.

## Features

| Area | What you get |
| --- | --- |
| Timeline | Video, audio, overlay, text and adjustment tracks. Trim, split, slip, slide and roll, ripple delete, clip grouping, magnetic snapping, colored markers with previous/next jump and 50 levels of undo |
| Speed and motion | Speed from 0.1x to 100x with ramp curves and 14 presets. Keyframes for position, scale, rotation, opacity and volume with 12 easing curves |
| Effects and transitions | 37 GPU transitions, 50 video effects in six groups, 18 blend modes and chroma key. Rectangle, ellipse, freehand and gradient masks with feathering and motion tracking; freehand drawing overlay with undo/clear and export baking |
| Preview editing | Select clips, text overlays and image/video overlays directly in the preview; drag to move, corner handles to resize and the top handle to rotate |
| Color | Lift, gamma, gain and offset wheels, RGB curves, an HSL qualifier, `.cube` and `.3dl` LUT import, color matching between clips with a reference-clip picker, plus a histogram, waveform and vectorscope |
| Audio | A mixer with pan, mute, solo and VU meters, 15 audio effects, voiceover recording, beat detection, auto-duck, EBU R128 loudness normalization, noise reduction and 20 procedural music/SFX sounds |
| Text and captions | Animated text, 10 animated title templates, custom imported TTF/OTF fonts previewed live in the text editor, caption styles, Auto Captions with the on-device Whisper tiny.en model (multilingual path gated behind a separate download), plus SRT, VTT and ASS subtitle export |
| Export | H.264 on every device, with HEVC, AV1 and VP9 when the phone has a hardware encoder for them. 480p to 4K, 9 platform presets, file-size targets, GIF, frame grabs, audio-only and stem exports. Every finished file is read back and checked against the settings you picked |
| Timeline interchange | Export to OpenTimelineIO, FCPXML, CMX 3600 EDL or Doraeffectz's edit-decision JSON. Incoming interchange files go through a guarded import preview before a new project is created, with missing clips left offline to relink |
| Projects | Autosave, version snapshots, templates, a 30-day trash, proxies for heavy footage, and Archive Transfer for moving a project to another device |
| Languages | English, Spanish and Simplified Chinese, through Android 13+ per-app language settings |


## Docs

- [Feature map](docs/features.md): shipped features and the Doraeffectz 1.0 studio refresh
- [Architecture](docs/architecture.md): module layout, editor and export flows, persistence and on-device AI boundaries
- [Building and CI](docs/building.md): local SDK setup, debug/QA/release builds, unit tests, validators and GitHub Actions CI
- [Export](docs/export.md): presets, codecs, containers, stream-safe files and the check every export gets
- [Effects and color](docs/effects-and-color.md): every effect, transition, blend mode, mask and grading tool
- [Timeline interchange](docs/interchange.md): what OTIO, FCPXML, EDL and edit-decision JSON keep and drop
- [Privacy policy](docs/privacy-policy.md): what Doraeffectz stores and the few things that leave your phone
- [AI models](docs/models.md): every model, where it comes from and what it needs
- [Translating Doraeffectz](docs/translations.md): how to add or fix a language

## Current release


See [CHANGELOG.md](CHANGELOG.md) for the complete release notes.

## Privacy and permissions

Doraeffectz doesn't have accounts, ads or analytics. Projects, media and edits stay in the app's private storage. The app only goes online for these, and each one starts with you:

- Downloading an AI model you picked.
- The update check, once you turn it on in Settings > Updates. It asks GitHub for the latest release and nothing else.
- MediaPipe's anonymous performance metrics, if you opt in under Settings > Privacy. Your frames never leave the phone.

The [privacy policy](docs/privacy-policy.md) has the details.

| Permission | Purpose |
|------------|---------|
| `RECORD_AUDIO` | Voiceover recording |
| `FOREGROUND_SERVICE` | Background export processing |
| `FOREGROUND_SERVICE_MEDIA_PROCESSING` | The export service's type on Android 15 and later |
| `FOREGROUND_SERVICE_DATA_SYNC` | The export service's type on Android 10 to 14, which don't have the media processing type |
| `POST_NOTIFICATIONS` | Export progress notifications |
| `INTERNET` | Model downloads, the opt-in update check and future opt-in provider APIs |
| `ACCESS_NETWORK_STATE` | Respect Wi-Fi-only model download settings |
| `VIBRATE` | Haptic feedback |

Doraeffectz opens media through the system Photo Picker (`ActivityResultContracts.PickVisualMedia`) and `ACTION_OPEN_DOCUMENT` only. It asks for none of the broad `READ_MEDIA_VIDEO`, `READ_MEDIA_IMAGES`, `READ_MEDIA_AUDIO`, `READ_EXTERNAL_STORAGE` or `WRITE_EXTERNAL_STORAGE` permissions, so per-file grants survive a background kill and Android 14's Selected Photos compatibility mode never kicks in.

Normal debug and release APKs leave out the dormant Nearby and local-network permissions. Only the side-by-side `streaming` preview build declares them, its backend isn't available yet, and normal builds can't request that access.

## Supported devices

- **Min SDK:** 26 (Android 8.0 Oreo)
- **Target SDK:** 37 (Android 17)
- **Required:** OpenGL ES 3.0
- **HEVC, AV1 and VP9 export:** offered only when the phone reports a hardware encoder for that codec

## Known limitations

## Build from source

### Requirements

- Android Studio Quail 4+ (optional; the Gradle wrapper builds from the command line)
- AGP 9.4.1, Gradle 9.9.4 (wrapper included), JDK 21
- Android SDK 37 (`platforms;android-37.0`, `build-tools;37.0.0`, `platform-tools`)
- Python 3.10+ for repository validators

Pass `--dependency-verification=off` to every Gradle command below until `gradle/verification-metadata.xml` is regenerated for this dependency graph.

```bash
# Debug build
./gradlew :app:assembleDebug --dependency-verification=off

# Isolated QA timeline instrumentation (application ID: com.doraeffectz.editor.qa)
./gradlew :app:assembleQa :app:assembleQaAndroidTest --dependency-verification=off
# JVM test gate for the QA-targeted test graph
./gradlew :app:testQaUnitTest --dependency-verification=off

# Targeted headless QA: maps changed files to the relevant tests and validators
python3 scripts/smart_headless_qa.py --dry-run
python3 scripts/smart_headless_qa.py

# Headless JVM visual and accessibility verification (record or compare committed goldens)
./gradlew :app:recordJvmVisualVerification --dependency-verification=off
./gradlew :app:verifyJvmVisualVerification --dependency-verification=off
./gradlew :app:compareJvmVisualVerification --dependency-verification=off
# Validate OTIO exports with the official OpenTimelineIO adapter.
python -m pip install -r scripts/requirements.txt
python scripts/verify_otio_exports.py --self-test
python scripts/verify_otio_exports.py app/build/exports
# Run instrumentation only on a dedicated QA device or emulator
./gradlew :app:connectedQaAndroidTest --dependency-verification=off

# Release APKs (requires keystore.properties or env vars)
./gradlew :app:assembleRelease --dependency-verification=off

# Managed-device startup/editor performance gate
./gradlew :baselineprofile:pixel6Api37BenchmarkReleaseAndroidTest :baselineprofile:collectNonMinifiedReleaseBaselineProfile --dependency-verification=off
# Regenerate the shipped profile and refresh the measured metrics baseline
python scripts/generate_baseline_profile.py
```

The regeneration script runs the non-minified profile collector and the benchmark variant on the managed API 37 Pixel 6, then atomically updates `app/src/main/baseline-prof.txt` and `scripts/baseline_profile_metrics.json`. The metrics file records the device fingerprint and the startup and frame percentiles the benchmark produced. Rerun the script after a deliberate startup or editor-flow change and review both files together. When an API 37 AVD is already booted, pass its serial to skip provisioning a managed device: `python scripts/generate_baseline_profile.py --connected-serial emulator-5554`.

The JVM visual lane drives the production dashboard, editor, export sheet and settings flow under Robolectric in dark and high-contrast dark modes. It keeps its reference images in `app/src/test/screenshots/` and runs the strict Compose accessibility validator on each captured screen. Use the record task only when an intentional UI change should update those references. The verify task is the normal CI gate.



The committed snapshot has a 30-day review horizon. Check it without network access with `python scripts\check_dependency_freshness.py`. The report lists stale evidence apart from intentionally held or pre-release candidates, and it exits non-zero once the horizon is past.

### Release signing

Release builds require a signing key supplied through `keystore.properties` at the repository root (gitignored) or the `DORAEFFECTZ_STORE_FILE`, `DORAEFFECTZ_STORE_PASSWORD`, `DORAEFFECTZ_KEY_ALIAS` and `DORAEFFECTZ_KEY_PASSWORD` environment variables. The release lane never falls back to the debug key: `:app:verifyReleaseSigningIdentity` fails when no keystore resolves or when the resolved certificate does not match the digest pinned in `app/release-signing-identity.json`.

Doraeffectz is a new product identity, so its release key must be generated and pinned for Doraeffectz before the first public release. Record the certificate SHA-256 and metadata in `app/release-signing-identity.json` and never commit the keystore or passwords. Changing the package identity or signing key later would strand existing installs; treat a future change as a new install with an explicit export/import path.

### Release verification

Local release builds write a `.sha256` checksum and a `.signing-cert-sha256` certificate-fingerprint sidecar next to every APK. After building `debug`, `release` and the QA `androidTest` APK, write or refresh the sidecars, then run the single local release gate:

```powershell
python scripts\write_release_checksums.py --root app\build\outputs\apk
python scripts\write_apk_signing_fingerprints.py --root app\build\outputs\apk
python scripts\verify_release_artifacts.py
```

`verify_release_artifacts.py` checks Gradle and APK version metadata, checksum sidecars, APK signing fingerprints, 16 KB native-library alignment and the APK size budget. The fingerprint sidecar holds the signing-certificate SHA-256 digest that Android build-tools `apksigner` reports.

### APK size budget

Local release verification checks debug, release and androidTest APK sizes against `scripts/apk_size_baseline.json`, allowing 2 MB of growth per output. After an intentional dependency or asset-size change, refresh the baseline from a verified build:

```powershell
python scripts\check_apk_size.py --update-baseline
python scripts\check_apk_size.py
```

### Package identity and upgrade policy

Doraeffectz is the public product name. The Android application ID and source namespace are `com.doraeffectz.editor`. The machine-readable contract lives in `scripts/package_identity.json` and is validated by `scripts/validate_package_identity.py`.

Provider authorities are `${applicationId}.androidx-startup` and `${applicationId}.fileprovider`, and project archives use the `.doraeffectz` and `.doraeffectz-template` extensions with their registered document MIME associations. Launcher shortcuts use the same `${applicationId}` placeholder, so New Project and Open Recent resolve correctly for release, debug, QA and streaming packages.

If a future ownership or distribution decision requires a different application ID, it must ship as a new install with an explicit export/import path. It must not pretend to be an upgrade. Current installs stay on `com.doraeffectz.editor`, and projects stay portable through Archive Transfer.

