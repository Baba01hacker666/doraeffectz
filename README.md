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
