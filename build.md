# Building Doraeffectz

Doraeffectz is an Android video editor forked and reworked from the MIT-licensed
ClearCut project. It uses Kotlin, Jetpack Compose, Material 3, Media3 and Hilt,
with on-device ONNX Runtime/MediaPipe models and a source-pinned LGPL
FFmpegKitNext build for fallback processing.

This file documents how the actual repository is structured, built, tested and
validated. For user-facing overview and feature notes see `README.md`,
`docs/features.md`, `docs/architecture.md` and `docs/building.md`.

## Repository layout

```text
.
├── app/                              # Android application (:app)
│   ├── build.gradle.kts              # SDK 37, Hilt/KSP, Compose, QA/debug/release variants
│   ├── schemas/                      # Room schema history (com.doraeffectz.editor.engine.db)
│   ├── src/main/                     # Kotlin source, manifest, resources, fonts, baseline profile
│   ├── src/test/                     # JVM/Robolectric tests, fixtures, screenshots
│   ├── src/androidTest/              # Instrumented smoke and layout tests
│   ├── src/androidTestQa/            # API 37 QA gesture tests
│   └── src/qa/                       # QA instrumentation fixture media
├── baselineprofile/                  # Macrobenchmark/baseline-profile module
├── docs/                             # Public docs (features, architecture, build, export, etc.)
├── gradle/
│   ├── libs.versions.toml            # Version catalog
│   ├── verification-metadata.xml     # Inherited dependency verification metadata (retained)
│   └── wrapper/                      # Gradle 9.9.4 wrapper
├── scripts/                          # Python validators, registry generator, release/QA helpers
├── third_party/ffmpeg-kit-next/      # Pinned AAR, POM, native-lock.json and security patch
├── build.gradle.kts                  # Root Gradle build
├── settings.gradle.kts               # Repositories and :app/:baselineprofile inclusion
├── gradle.properties                 # JVM/worker settings and Android flags
├── LICENSE / NOTICE                  # MIT license and upstream ClearCut attribution
├── CHANGELOG.md                      # Doraeffectz release notes plus upstream history
└── README.md                         # Public overview, feature tables, build/CI links
```

## Toolchain

- JDK 21
- Gradle 9.9.4 (wrapper included; run `./gradlew`)
- Android Gradle Plugin 9.4.1, Kotlin 2.4.21, KSP, Hilt
- Compile/target SDK 37 (`android-37.0`), build-tools 37.0.0, min SDK 26
- Compose BOM 2026.08.00, Media3 1.11.1, Room 3.0.1, ONNX Runtime 1.28.0,
  MediaPipe 1.0.0, Lottie 6.7.1, DeepFilterNet 0.8.0, OKHttp 5.5.1
- Python 3.10+ for `scripts/` validators (see `scripts/requirements.txt`)

The app/package identity is `com.doraeffectz.editor`. The `streaming` variant
adds `.streaming`, and QA builds use the `.qa` suffix.

## SDK setup

Install JDK 21 and Android SDK 37:

```bash
export ANDROID_HOME=/path/to/android-sdk
export JAVA_HOME=/path/to/jdk-21
# or create gitignored local.properties with: sdk.dir=/path/to/android-sdk
```

Required SDK pieces: `platforms;android-37.0`, `build-tools;37.0.0` and
`platform-tools`.

### Dependency verification

`gradle/verification-metadata.xml` is kept in the repository, but it still pins
the inherited upstream dependency hashes. Builds in this project pass
`--dependency-verification=off` until that metadata is regenerated for the
Doraeffectz dependency graph. Do not delete the file. To regenerate it later:

```bash
./gradlew --write-verification-metadata sha256 :app:assembleDebug
```

## Build and test commands

```bash
# Debug APK -> app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleDebug --dependency-verification=off

# QA builds
./gradlew :app:assembleQa :app:assembleQaAndroidTest --dependency-verification=off

# JVM/contract tests used in CI
./gradlew :app:testQaUnitTest --dependency-verification=off

# Debug JVM tests (includes Robolectric/JVM visual lanes where applicable)
./gradlew :app:testDebugUnitTest --dependency-verification=off

# Instrumented QA tests (requires an API 37 emulator or device)
./gradlew :app:connectedQaAndroidTest --dependency-verification=off
```

On memory-constrained machines run Gradle serially with bounded heaps:

```bash
./gradlew :app:assembleDebug --dependency-verification=off --no-daemon --max-workers=1 \
  '-Dorg.gradle.jvmargs=-Xmx3072m -Dfile.encoding=UTF-8' \
  '-Dkotlin.daemon.jvmargs=-Xmx1536m'
```

### Release builds

Release signing requires a keystore supplied through gitignored
`keystore.properties` or the `DORAEFFECTZ_STORE_FILE`,
`DORAEFFECTZ_STORE_PASSWORD`, `DORAEFFECTZ_KEY_ALIAS` and
`DORAEFFECTZ_KEY_PASSWORD` environment variables. The release task runs
`:app:verifyReleaseSigningIdentity` and does not fall back to the debug key.
Before publishing a Doraeffectz release, generate a Doraeffectz key and record
its certificate SHA-256 in `app/release-signing-identity.json`.

```bash
./gradlew :app:assembleRelease --dependency-verification=off
```

## Smart headless QA

Use `scripts/smart_headless_qa.py` while iterating to run only the checks that
cover changed files, with a full-suite fallback for unmapped production code:

```bash
python3 scripts/smart_headless_qa.py --dry-run
python3 scripts/smart_headless_qa.py
python3 scripts/test_smart_headless_qa.py
```

## CI

Push/pull-request CI and APK builds are separate workflows:

- `.github/workflows/ci.yml` runs on every push and pull request. It sets up
  Temurin JDK 21, Android SDK 37 and Python 3.12, installs
  `scripts/requirements.txt`, runs the Python contract validators and script
  tests (including native supply-chain and dependency-freshness gates), then
  runs `:app:generateNativeSbom`, `:app:verifyResolvedAdvisoryFloors` and
  `:app:testQaUnitTest` with `--dependency-verification=off`, `--no-daemon`,
  `--max-workers=1` and bounded Gradle/Kotlin heaps. It uploads test reports
  only and does not build APKs.
- `.github/workflows/apk-build.yml` runs on manual `workflow_dispatch` and
  `v*` tags. It builds `:app:assembleDebug`, verifies 16 KB page alignment on
  the universal debug APK, and uploads ARMv7 and ARM64 as distinct artifacts:
  `doraeffectz-debug-armeabi-v7a` and `doraeffectz-debug-arm64-v8a`.

CI does not use an emulator and does not require release signing keys.
`scripts/validate_ci_policy.py` enforces this split.

## Repository validators

Run from the repository root:

```bash
python3 scripts/generate_capability_registry.py --check
python3 scripts/validate_package_identity.py
python3 scripts/validate_public_claims.py
python3 scripts/validate_android_audio_api_policy.py
python3 scripts/validate_ci_policy.py
python3 scripts/verify_otio_exports.py --self-test
python3 scripts/test_verify_otio_exports.py
python3 scripts/test_smart_headless_qa.py
python3 scripts/verify_native_supply_chain.py --self-test
python3 scripts/verify_native_supply_chain.py
python3 scripts/check_dependency_freshness.py
python3 scripts/write_ci_provenance.py --self-test
```

`generate_capability_registry.py` regenerates
`app/src/main/java/com/doraeffectz/editor/engine/CapabilityRegistryGenerated.kt`
and the capability/dependency tables in `README.md` from
`scripts/capability_registry.json`.

## Feature summary

Doraeffectz preserves the ClearCut editing engine and adds the Doraeffectz
studio identity:

- **Timeline:** video, overlay, audio, text and adjustment tracks; trim, split,
  slip, slide, roll, ripple delete, snapping, markers with previous/next jump,
  grouping, 50-level undo and autosave/version snapshots.
- **Effects and color:** 50 GPU effects in six groups, 37 transitions, 18 blend modes, chroma
  key, masks with feathering and motion tracking, freehand drawing overlay baked
  into export, lift/gamma/gain/offset wheels, RGB curves, HSL qualifier, LUT
  import, color matching with a reference-clip picker and scopes.
- **Speed and animation:** 0.1x–100x speed with ramp curves and presets,
  pitch-preserved audio, keyframes with 12 easing curves.
- **Audio:** mixer with pan/mute/solo/VU, 15 audio effects, voiceover, beat
  detection, auto-duck, EBU R128 loudness normalization and DeepFilterNet 3
  noise reduction with spectral-gate fallback.
- **Text and captions:** animated text/title templates, custom imported
  TTF/OTF fonts previewed live in the text editor, caption styles, on-device
  Auto Captions with Whisper tiny.en (multilingual path gated behind explicit
  download) and SRT/VTT/ASS export.
- **Export:** H.264 plus hardware-gated HEVC/AV1/VP9, 480p–4K, GIF, frame grabs,
  audio-only/stem exports, output read-back verification and background
  foreground-service export.
- **Projects and interchange:** templates, 30-day trash, proxies, Archive
  Transfer, and OTIO/FCPXML/EDL/edit-decision JSON export with guarded import
  preview.
- **AI:** MediaPipe background removal and smart reframe, scene detection, auto
  color, motion tracking, stabilization and LaMa object removal; planned
  dependency-gated tools are labelled in the capability table.
- **Studio refresh:** black and charcoal monochrome theme with white primary
  actions, flat semantic fills, custom line icons, Outfit typography, direct
  preview manipulation, new launcher icons, reworked home screen and localized
  en/es/zh-rCN copy.
- **Languages:** English, Spanish, Simplified Chinese.

## Competitor and reference feature review

Feature and UX decisions were compared against public open-source editors.
ClearCut is the only codebase whose source was copied; the other projects were
read as feature references and are not linked into this build.

- **LibreCuts (MIT):** trim; text, sticker, image, GIF and video overlays;
  masks; chroma key; keyframe animation; SRT imports and touch-positioned
  captions; audio tracks, ducking, fades, voiceover, mute and audio-only
  export; frame-grab snapshots; transitions; speed control; brightness,
  contrast, saturation and filters; canvas background; timeline snapping,
  duplication and freeze frame; non-destructive `.lcprj` projects; freehand
  drawing; custom TTF/OTF fonts; fullscreen preview; monochrome adaptive icon.
- **DoubleClips / OpenEditz (GPL-3.0):** multitrack editing; transitions;
  keyframes; JSON property import/export; reverse, speed, opacity, temperature,
  hue, saturation and brightness controls; sharable templates; generated
  FFmpeg commands; cross-platform timeline transfer; custom export CFR, width,
  height and frame rate; time-based and frame-based editing modes.
- **open-video-editor (GPL-3.0):** trim; grayscale; resolution selection; scale
  and rotate.
- **effectcraft-android (Apache-2.0 / MIT):** composition and layer compositor
  workflow; multi-layer timeline; project files; render queue and output
  routing; platform-font discovery; desktop-to-Android porting and packaging
  notes (including its documented no-audio and no-clipboard limits).

## Feature research references

The feature catalogue and UX were informed by reading public OSS projects;
ClearCut is the only codebase whose source was copied into this MIT project:

| Project | License | Role |
| --- | --- | --- |
| ClearCut | MIT | Base editing engine and feature set (attribution in `LICENSE`, `NOTICE`) |
| LibreCuts | MIT | UX/feature reference for overlays, captions, masking and audio |
| DoubleClips | GPL-3.0 | Workflow/feature reference only; no code copied |
| open-video-editor | GPL-3.0 | Feature/UX reference only; no code copied |
| effectcraft-android | Apache-2.0 / MIT | Effects-workflow and Android porting reference |
| Outfit | SIL OFL 1.1 | Bundled UI typeface (`docs/Outfit-OFL.txt`) |

## Licensing and notices

Doraeffectz is released under the MIT License. Upstream ClearCut copyright and
license notices are preserved in `LICENSE`, `NOTICE` and the in-app open-source
licenses screen. LGPL FFmpegKitNext resources, the DeepFilterNet notice and the
Outfit OFL notice are also bundled as described in `NOTICE` and
`third_party/ffmpeg-kit-next/native-lock.json`.
