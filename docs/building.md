# Building, testing and CI

## Requirements

- JDK 21 (Gradle wrapper included; Gradle 9.9.4, AGP 9.4.1, Kotlin 2.4.21)
- Android SDK 37: platform `android-37.0`, build-tools `37.0.0`, platform-tools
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

## Repository validators

Run from the repository root:

```bash
python3 scripts/generate_capability_registry.py --check
python3 scripts/validate_package_identity.py
python3 scripts/validate_public_claims.py
python3 scripts/validate_android_audio_api_policy.py
python3 scripts/verify_otio_exports.py --self-test
python3 scripts/test_verify_otio_exports.py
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

## CI workflow

`.github/workflows/ci.yml` runs on pushes and pull requests:

1. Sets up JDK 21, Android SDK 37 and Python 3.
2. Runs the Python contract validators and Python script tests.
3. Runs `:app:testQaUnitTest` and builds `:app:assembleDebug` with dependency
   verification disabled, bounded Gradle workers and heap.
4. Uploads the debug APK and test reports as GitHub Actions artifacts.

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
