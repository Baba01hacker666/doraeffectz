# Doraeffectz architecture

Doraeffectz is a single-activity Android app written in Kotlin with Jetpack
Compose, Material 3, Hilt and Media3. It keeps the ClearCut editing engine
under a redesigned product identity and studio UI.

## Module and source layout

```text
app/
├── src/main/java/com/doraeffectz/editor/
│   ├── MainActivity.kt                # Compose navigation, permission and intent handling
│   ├── DoraeffectzApp.kt              # Application class, notification channels, Hilt entry point
│   ├── ai/AiFeatures.kt               # Scene detection and high-level AI helpers
│   ├── model/                         # Project, clip, track, effect, keyframe and export models
│   ├── engine/                        # 233 Kotlin files with 76 injectable singletons
│   │   ├── VideoEngine.kt             # Media3 playback and composition planning
│   │   ├── TimelineExchangeEngine.kt  # OTIO/FCPXML/EDL/edit-decision JSON interchange
│   │   ├── TimelineImportEngine.kt    # Guarded preview-first import and project creation
│   │   ├── ExportService.kt           # Foreground export service and notifications
│   │   ├── CompositionBuilder.kt      # Media3 composition assembly
│   │   ├── EffectBuilder.kt           # GLSL/Media3 effect construction
│   │   ├── ShaderEffect.kt            # GPU shader pipeline
│   │   ├── AudioEngine.kt             # Waveform extraction and PCM processing
│   │   ├── AudioEffectsEngine.kt      # DSP effect chain
│   │   ├── NoiseReductionEngine.kt    # DeepFilterNet 3 + spectral-gate fallback
│   │   ├── BeatDetectionEngine.kt     # Spectral flux onset/BPM analysis
│   │   ├── LoudnessEngine.kt          # EBU R128 measurement/normalization
│   │   ├── InpaintingEngine.kt        # LaMa object removal
│   │   ├── StabilizationEngine.kt     # Offline motion stabilization
│   │   ├── SmartReframeEngine.kt      # BlazeFace subject-tracking reframe
│   │   ├── KeyframeEngine.kt          # Keyframe interpolation
│   │   ├── ExportOutputVerifier.kt    # Post-export read-back checks
│   │   ├── db/                        # Room database and migration chain
│   │   ├── whisper/                   # ONNX Whisper speech-to-text
│   │   └── segmentation/              # MediaPipe selfie segmentation
│   ├── ui/
│   │   ├── editor/                    # EditorScreen, timeline, panels, view model
│   │   ├── export/                    # Export sheet and batch export UI
│   │   ├── mediapicker/               # System-picker media import UI
│   │   ├── projects/                  # Projects/home dashboard
│   │   ├── settings/                  # Settings, model management, privacy, licenses
│   │   └── theme/                     # Material 3 scheme, tokens, Outfit type, chrome components
│   └── res/                           # Strings (en/es/zh-rCN), icons, XML colors and font files
├── schemas/                           # Committed Room schema history
├── src/test/                          # JVM/Robolectric tests and interchange fixtures
├── src/androidTest/                   # Instrumented smoke/layout tests
├── src/androidTestQa/                 # API 37 managed-device QA gestures
└── src/qa/                            # QA test assets

baselineprofile/                       # Macrobenchmark module and baseline profile generation
gradle/                                # Version catalog, wrapper, verification metadata
scripts/                               # Python validators, release tools and QA runners
third_party/ffmpeg-kit-next/           # Pinned LGPL FFmpegKitNext AAR, lock and patch
docs/                                  # Public feature, architecture, build, export and policy docs
```

## Runtime flow

1. **Startup:** `DoraeffectzApp` installs the Hilt graph. `MainActivity` hosts
   Compose navigation between the Projects dashboard, Editor, Export sheet and
   Settings. Debug builds install log-only StrictMode policies; release builds
   do not.
2. **Projects:** `ProjectListViewModel` reads Room (`ProjectDatabase`) plus
   autosave files, schedules autosave/version snapshots and routes incoming
   media/documents through `IncomingDocumentIntentParser` and
   `IncomingDocumentImportRouter`.
3. **Editing:** `EditorViewModel` owns the timeline state and command-based
   undo/redo stack. Edits are pure model transforms, then autosave writes JSON
   with format versioning. Preview playback and effects use Media3/ExoPlayer and
   GLSL shader effects; `KeyframeEngine` evaluates animated properties.
4. **Export:** `ExportService` runs a foreground service, builds a Media3
   composition (`CompositionBuilder`/`EffectBuilder`), applies audio/color/text
   overlays and writes output files. `ExportOutputVerifier` reads the finished
   file back to compare codec, resolution, duration and tracks with the request.
   LGPL FFmpeg paths handle jobs Media3 Transformer does not cover.
5. **AI:** Models are explicit user downloads managed by
   `ModelDownloadManager`, with pinned checksums recorded in `docs/models.md`.
   Inference runs on-device (ONNX Runtime, MediaPipe, DeepFilterNet) and is
   reflected in `AiToolRequirements` and `CapabilityRegistry`; unavailable tools
   report a dependency-missing state rather than silently faking results.
6. **Interchange:** `TimelineExchangeEngine` exports and parses OTIO, FCPXML,
   CMX 3600 EDL and Doraeffectz edit-decision JSON. `TimelineImportEngine`
   produces a non-mutating preview with fidelity and missing-media reports;
   nothing is saved until the user confirms import.

## Persistence and data boundaries

- Projects, media metadata and edits live in app-private storage (Room and
  autosave JSON). Temp/export intermediates use app cache directories.
- The app is local-first: accounts, ads and analytics are absent. Network access
  is limited to explicit model downloads, the opt-in GitHub update check and
  opt-in MediaPipe performance metrics.
- Project archives use `.doraeffectz` and `.doraeffectz-template` with
  registered MIME types and are moved via Archive Transfer.

## Design system

- `DoraPalette` holds the ink/indigo neutral layers and coral-pink, amber, aqua
  and violet accents. `DoraeffectzThemeDefaults` maps them into Material 3
  color schemes, high-contrast schemes and semantic tokens; feature surfaces use
  semantic tokens rather than raw palette values.
- `Outfit` regular/medium/semibold/bold fonts are bundled and applied across the
  Material 3 typography scale.
- `Radius` stays within the 0/4/6/8/10/12dp scale, and `Spacing`, `Motion` and
  `Elevation` tokens provide shared geometry and animation defaults.
- `DoraeffectzScreenBackground`, `DoraeffectzHeroCard`,
  `DoraeffectzPrimaryButton` and the chrome components provide gradient and
  high-contrast fallbacks.

## Testing and gates

JVM unit tests cover engines, state, policy contracts, localization parity,
capability/registry parity, release metadata and README claims. Python
validators check the capability registry, package identity, public claims,
OTIO exports and release artifacts. See [building.md](building.md) for commands
and CI details.
