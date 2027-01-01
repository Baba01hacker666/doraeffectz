# Building, testing and CI

## Requirements

- JDK 21 (Gradle wrapper included; Gradle 9.9.4, AGP 9.4.1, Kotlin 2.4.21)
- Android SDK 37: platform `android-37.0`, build-tools `37.0.0`, platform-tools
- Android NDK `27.3.13750724` only when rebuilding the vendored FFmpegKitNext AAR
- Python 3.10+ for repository validators (optional `opentimelineio==0.18.1`
  from `scripts/requirements.txt` for the OTIO verification gate)
- Enough disk and RAM for Gradle/Kotlin: about 6 GB free disk and 4 GB RAM
  recommended for a clean build

Set `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) to the SDK location or create a
gitignored `local.properties` with `sdk.dir=/path/to/android-sdk`.

### Dependency verification note

The repository keeps its inherited `gradle/verification-metadata.xml`. Until the
metadata has been regenerated for the Doraeffectz dependency pins, pass
`--dependency-verification=off` to Gradle commands locally and in CI. Do not
delete the metadata file; regenerate it with
`./gradlew --write-verification-metadata sha256 <task>` when the pins stabilize.

### Rebuilding the vendored FFmpegKitNext AAR

Normal app builds consume `third_party/ffmpeg-kit-next/ffmpeg-kit-next-9.1.0.aar`
after checking its size and SHA-256 against `third_party/ffmpeg-kit-next/native-lock.json`;
they do not compile FFmpeg. To rebuild the AAR, check out
`arthenica/ffmpeg-kit-next` at `6eb6061ca3b4c7b1d20402709f58a65679b0925a` and
run `scripts/build_ffmpeg_kit_next.ps1 -SourceDirectory <checkout>` from Windows
with WSL and Nix available. The script applies
`third_party/ffmpeg-kit-next/doraeffectz-security.patch` and runs
`./nix-android.sh -p android-r27d --enable-lib-android-media-codec --enable-lib-android-zlib --jobs=8`;
optional libass, libjxl and OpenH264 are deliberately not built. Copy the
generated `ffmpeg-kit-next-9.1.0.aar` and `.pom` from
`prebuilt/bundle-android-aar-24-maven/com/arthenica/ffmpeg-kit-next/9.1.0/`
into `third_party/ffmpeg-kit-next/`, update their sizes/checksums and the
review dates in `native-lock.json` and `app/build.gradle.kts`, regenerate the
capability registry, then run the validators below.

## Common commands

```bash
# Debug APK -> app/build/outputs/apk/debug/
./gradlew :app:assembleDebug --dependency-verification=off

# QA variant and instrumentation APK
./gradlew :app:assembleQa :app:assembleQaAndroidTest --dependency-verification=off

# JVM/contract test suite
./gradlew :app:testQaUnitTest --dependency-verification=off

# Full debug JVM tests
./gradlew :app:testDebugUnitTest --dependency-verification=off
```

For low-memory machines, bound the daemons explicitly:

```bash
./gradlew :app:assembleDebug --dependency-verification=off --no-daemon --max-workers=1 \
  '-Dorg.gradle.jvmargs=-Xmx3072m -Dfile.encoding=UTF-8' \
  '-Dkotlin.daemon.jvmargs=-Xmx1536m'
```

Instrumented QA tests require a dedicated API 37 device or emulator:

```bash
./gradlew :app:connectedQaAndroidTest --dependency-verification=off
python3 scripts/run_api37_qa.py   # managed-device baseline
```

## Smart headless QA

`scripts/smart_headless_qa.py` maps changed files (against `origin/main` plus
working-tree changes) to the checks that cover them:

- Production files try their sibling `*Test`, `*PolicyTest` and `*ContractTest`
  classes first, then explicit concern rules such as preview manipulation,
  color/grading/drawing, text/fonts, markers/timeline, export and persistence.
- Changes to resources, docs or workflows select localization, README-claim and
  CI-policy checks instead of the whole suite.
- If a production file has no sibling or rule match, the script falls back to
  the complete `:app:testQaUnitTest` suite so unmapped code is never skipped.

```bash
python3 scripts/smart_headless_qa.py --dry-run   # show selected checks
python3 scripts/smart_headless_qa.py             # run validators + Gradle tests
python3 scripts/smart_headless_qa.py --skip-tests # validators only
python3 scripts/test_smart_headless_qa.py        # selector self-tests
```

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

After changing `scripts/capability_registry.json`, regenerate the checked-in
Kotlin and README tables with:

```bash
python3 scripts/generate_capability_registry.py
```

To run the OpenTimelineIO gate, install the pinned adapter:

```bash
python3 -m pip install -r scripts/requirements.txt
python3 scripts/verify_otio_exports.py --self-test
```

## CI workflows

CI is intentionally split so ordinary pushes do not build the app:

- `.github/workflows/ci.yml` runs on pushes and pull requests. It sets up JDK
  21, Android SDK 37 and Python 3, runs the Python contract validators and
  script tests (including `validate_ci_policy.py`, the native FFmpegKitNext
  supply-chain/advisory gate, dependency freshness and CI provenance), then
  runs `:app:generateNativeSbom`, `:app:verifyResolvedAdvisoryFloors` and
  `:app:testQaUnitTest` with dependency verification disabled, bounded Gradle
  workers and heap. It uploads test reports only.
- `.github/workflows/apk-build.yml` runs on manual `workflow_dispatch` and on
  `v*` tags. It builds `:app:assembleDebug`, verifies 16 KB page alignment on
  the universal debug APK, and uploads ARMv7 and ARM64 as separate artifacts:
  `doraeffectz-debug-armeabi-v7a` (`app-armeabi-v7a-debug.apk`) and
  `doraeffectz-debug-arm64-v8a` (`app-arm64-v8a-debug.apk`).

CI never deletes `gradle/verification-metadata.xml` and never needs a release
signing key. Release signing is documented in `README.md`; a release workflow
must supply the keystore via the `DORAEFFECTZ_*` environment variables or a
gitignored `keystore.properties`.

## Manual QA pointers

- Audio focus: start external music, play timeline preview (external audio
  should pause/duck), unplug headphones (preview should pause), start voiceover
  while preview is playing (preview pauses, focus releases after recording).
- Android 17 audio hardening: enable `adb shell cmd audio set-hardening throw`,
  exercise TTS preview, voiceover and export, then background playback and
  confirm it pauses.
- Toast/report behavior and test fixtures come from `app/src/test`,
  `app/src/androidTest` and `app/src/androidTestQa`.
