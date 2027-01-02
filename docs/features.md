# Doraeffectz feature map

Doraeffectz is an effects-first Android video editor. This page records what
ships in the app and what makes up the Doraeffectz 1.0 studio experience.

## Shipped features

### Timeline and editing

- Multi-track timeline with video, overlay, audio, text and adjustment tracks.
- Trim, split, slip, slide, roll, ripple delete, duplicate and compound clips.
- Magnetic snapping, clip grouping, colored timeline markers with previous/next
  jump controls, loop playback, track lock/mute/solo/visibility and waveform
  thumbnails.
- Eleven canvas ratios (including 2:1, 2.35:1, 1.85:1 and tall phone canvas),
  ratio-label parsing, decoded-dimension snapping and encoder-safe even canvas
  sizing through `CanvasGeometry`.
- Second-level zoom from fit-to-timeline down to frame level, with real touch
  handles for trim, clip, keyframe and mask editing.
- Direct preview manipulation for clips, text overlays and image/video
  overlays: tap to select, drag to move, drag corner handles to resize and use
  the top handle to rotate.
- 50 levels of undo/redo through the command-based edit history and autosave
  with version snapshots plus a 30-day trash.

### Effects, transitions and color

- 50 GPU video effects across six groups — including Glow, Bokeh, Kaleidoscope, Halftone, Neon, Sketch, Duotone, Old Film, Scanline, Letterbox, Polaroid and Film Strip shaders — plus 37 GPU transitions, 18 blend modes and chroma key.
- FX browser with clip thumbnail previews, category counts, search, All/Favorites/Recent filters and an applied-effects strip for enable, adjust and remove.
- Rectangle, ellipse, freehand and gradient masks with feathering, mask
  keyframes and template-matching motion tracking.
- Color grading with lift/gamma/gain/offset wheels, RGB curves, an HSL
  qualifier, `.cube` and `.3dl` LUT import, color matching between clips with a
  reference-clip picker, and histogram, waveform and vectorscope scopes.
- Freehand drawing overlay with undo/clear whose strokes are scaled and baked
  into the exported video.
- Per-effect parameter panels, effect presets, effect chaining and safe-area /
  composition guides.

### Speed, motion and keyframes

- Speed from 0.1x to 100x with speed-ramp curves, presets and pitch-preserved
  audio.
- Keyframes for position, scale, rotation, opacity and volume with 12 easing
  curves (including Bezier and hold interpolation).
- Stabilization using built-in offline motion analysis with bounded translation
  search and shared preview/export transforms.

### Audio

- Multi-track audio mixer with pan, mute, solo and VU meters.
- 15 audio effects, including EQ, compressor, chorus, delay, reverb and pitch
  shift, plus custom DSP chain processing.
- Voiceover recording, TTS preview, beat detection, auto-duck and EBU R128
  loudness normalization.
- DeepFilterNet 3 noise reduction with a spectral-gate fallback.
- Procedural sound library with 12 synthesized music loops and 8 sound effects
  rendered entirely on device to WAV and added straight to the audio track.

### Text, captions and AI

- Animated text overlays, 10 animated title templates (Lottie/Media3), custom
  imported TTF/OTF fonts previewed live in the text editor, caption styles and
  SRT/VTT/ASS subtitle export.
- On-device Auto Captions with the bundled Whisper tiny.en model; the
  multilingual Whisper path is gated behind an explicit separate model download.
- MediaPipe Selfie Segmentation for background removal, BlazeFace smart
  reframe, frame-difference scene detection with auto-split, histogram-based
  auto color, motion tracking and LaMa-Dilated object removal (explicit model
  download).
- Planned and dependency-gated tools are labelled in the README capability table
  and `docs/models.md`; they do not appear as available until wired.
- Local editing-agent command bar (`speed`, `volume`, `fadein`, `fadeout`,
  `trim`, `marker`, `split`, `duplicate`, `delete`) parsed by `AgentCommandParser`
  and applied through the same undo-safe editor mutations as manual controls.

### Export and projects

- H.264 on every supported device, plus HEVC, AV1 and VP9 when the hardware
  encoder supports them.
- 480p to 4K, 9 platform presets, custom size/bitrate/frame rate, file-size
  targets, GIF, frame grabs, contact sheets, audio-only and stem exports.
- Export read-back verification, output history, batch export and background
  foreground-service export with progress notifications.
- Autosave, version snapshots, reusable templates, proxies for heavy footage
  and Archive Transfer for moving a project between devices.
- Timeline interchange: OTIO, FCPXML, CMX 3600 EDL and Doraeffectz
  edit-decision JSON export, plus guarded import preview and project creation
  with missing media kept offline for relinking.
- English, Spanish and Simplified Chinese UI through locale resources and
  Android 13+ per-app language settings.

## Doraeffectz 1.0 studio refresh

- **Brand identity:** Doraeffectz name, `com.doraeffectz.editor` package,
  launcher icon (adaptive, monochrome and legacy mipmaps), splash/window colors
  and update metadata.
- **Theme:** quiet black and charcoal studio surfaces with white primary
  actions, flat semantic fills and no gradients or glow effects. High-contrast
  mode preserves WCAG contrast, and the chrome uses a custom monochrome line-icon
  set instead of the Material icon font.
- **Accent palette:** eight studio accent presets plus a validated custom
  `#RRGGBB` accent, with automatic WCAG AA contrast adjustment across dark
  panels and a readable on-accent foreground.
- **Typography:** bundled regular, medium, semibold and bold studio faces
  wired through the Material 3 type scale.
- **Home screen:** branded Effects Studio header, refreshed hero copy, recent
  edits section and localized GPU effects / 4K export / AI tools chips.
- **Localization:** new home-screen copy and chips in `values`,
  `values-es` and `values-zh-rCN`.
- **Agent-friendly modules:** preview manipulation geometry/gestures/layer,
  color-match candidate filtering, marker navigation, custom-font preview and
  drawing export each keep pure logic in a focused file with headless tests.

## License

Doraeffectz is released under the MIT License. All code in this repository is
MIT licensed.
