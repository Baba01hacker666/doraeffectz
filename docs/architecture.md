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
│   ├── engine/                        # 235 Kotlin files with 76 injectable singletons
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
│   │   ├── DrawingExportPolicy.kt     # Drawing canvas -> output frame mapping
│   │   ├── ExportDrawingOverlay.kt    # Media3 bitmap overlay for freehand strokes
│   │   ├── KeyframeEngine.kt          # Keyframe interpolation
│   │   ├── ExportOutputVerifier.kt    # Post-export read-back checks
│   │   ├── db/                        # Room database and migration chain
│   │   ├── whisper/                   # ONNX Whisper speech-to-text
│   │   └── segmentation/              # MediaPipe selfie segmentation
│   ├── ui/
│   │   ├── editor/                    # EditorScreen, timeline, panels, view model
│   │   │   ├── PreviewPanel.kt        # Preview frame, surface, overlay orchestration
│   │   │   ├── PreviewManipulationGeometry.kt  # Shared bounds, boxes, hit testing, clamps
│   │   │   ├── PreviewManipulationGestures.kt  # Single/multi-pointer transform loop
│   │   │   ├── PreviewManipulationLayer.kt     # Selection chrome and pointer wiring
│   │   │   ├── PreviewOverlayRenderers.kt      # Image and text overlay drawing
│   │   │   ├── PreviewStateViews.kt            # Empty, loading and error states
│   │   │   ├── PreviewGuideOverlays.kt         # Safe-area and composition guides
│   │   │   ├── ColorMatchCandidates.kt         # Reference-clip candidate filtering
│   │   │   ├── ColorMatchPanel.kt              # Color-match reference picker UI
│   │   │   ├── MarkerNavigation.kt             # Previous/next marker selection
│   │   │   ├── TextFontPreview.kt              # Custom font family preview bridge
│   │   │   └── TransformOverlay.kt             # Clip transform box and handles
│   │   ├── export/                    # Export sheet, history section and batch export UI
│   │   ├── mediapicker/               # System-picker media import UI
│   │   ├── projects/                  # Projects/home dashboard
│   │   ├── settings/                  # Settings, model management, privacy, licenses
│   │   ├── icons/                     # Custom monochrome line-icon set (no Material icons)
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

- `DoraPalette` holds black and charcoal neutral layers with white primary
  actions and restrained semantic status colors. `DoraeffectzThemeDefaults` maps
  them into Material 3 color schemes, high-contrast schemes and semantic tokens;
  feature surfaces use semantic tokens rather than raw palette values.
- `Outfit` regular/medium/semibold/bold fonts are bundled and applied across the
  Material 3 typography scale.
- `Radius` stays within the 0/4/6/8/10/12dp scale, and `Spacing`, `Motion` and
  `Elevation` tokens provide shared geometry and animation defaults.
- `DoraeffectzScreenBackground`, `DoraeffectzHeroCard`,
  `DoraeffectzPrimaryButton` and the chrome components use flat semantic fills,
  never gradients, and keep high-contrast fallbacks.
- `ui/icons/Icons.kt` provides the hand-built monochrome line icons used across
  the app; `material-icons-extended` is intentionally not a dependency.

## Preview direct manipulation

Clip, text and image/video overlays are selectable, movable, resizable and
rotatable directly in the preview. `PreviewManipulationGeometry.kt` owns the
shared bounds and hit testing, `PreviewManipulationGestures.kt` owns the
pointer loop, and `PreviewManipulationLayer.kt` draws the selection chrome.
Gesture start state is captured once, live updates write to the view model, and
undo/save are bracketed on gesture begin and end so dragging stays smooth.
Clamps in the view model reference `PreviewManipulationBounds` rather than
duplicating literals.

## Modular feature boundaries

Small features keep pure logic separate from Compose wiring so they can be
tested and changed independently:

- **Color match:** `ColorMatchCandidates.kt` filters visible visual tracks into a
  bounded, ordered candidate list; `ColorMatchPanel.kt` renders the picker and
  calls the view model's existing color-match command.
- **Marker navigation:** `MarkerNavigation.kt` selects the previous/next marker
  with a same-position tolerance, shared by the view model jump commands and
  the marker panel buttons.
- **Font preview:** `TextFontPreview.kt` converts the stored font family and an
  injected `Typeface` resolver into a Compose `FontFamily`, so imported fonts
  render with their real glyphs in the editor.
- **Drawing export:** `DrawingPath` stores the drawing canvas size,
  `DrawingExportPolicy.kt` maps points and stroke width into output frames, and
  `ExportDrawingOverlay.kt` renders one alpha-correct bitmap overlay reused
  across exported frames. Stream-copy, mixed-render and resume fast paths are
  disabled when drawings exist.
- **Canvas geometry:** `CanvasGeometry.kt` owns ratio parsing, nearest-ratio
  snapping for decoded media dimensions and even-dimension canvas sizing for
  every `AspectRatio` entry.
- **Accent theming:** `AccentPalette.kt` defines the eight accent presets and
  `AccentPalettePolicy`, which adjusts custom colors for WCAG AA text contrast
  and updates the semantic colors and Material color scheme without changing the
  dark-only appearance modes.
- **Procedural audio:** `ProceduralAudioSynth.kt` deterministically synthesizes
  the 20-entry music/SFX catalog as stereo 16-bit PCM WAV bytes with no bundled
  sample assets; the audio panel writes the result to cache and inserts it as a
  managed audio clip.
- **Editing agent commands:** `AgentCommandParser.kt` turns a compact local
  command language into typed `AgentAction` values; `EditorViewModel` executes
  them through existing undo, trim, fade, speed and volume mutations, and
  `AgentCommandSheet` provides the command palette surface.

Each module has a focused JVM or Robolectric test, and
`scripts/smart_headless_qa.py` maps changed files to those tests and the
relevant validators.

## Testing and gates

JVM unit tests cover engines, state, policy contracts, localization parity,
capability/registry parity, release metadata and README claims. Python
validators check the capability registry, package identity, public claims, CI
policy, OTIO exports and release artifacts. See [building.md](building.md) for
commands and CI details.
