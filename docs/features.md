# Doraeffectz feature map

Doraeffectz is an effects-first Android video editor built on the MIT-licensed
ClearCut editing engine. This page records what ships in the app, what was added
or restyled for the Doraeffectz 1.0 studio refresh, and the reference projects
used for feature and UX research.

## Shipped features

### Timeline and editing

- Multi-track timeline with video, overlay, audio, text and adjustment tracks.
- Trim, split, slip, slide, roll, ripple delete, duplicate and compound clips.
- Magnetic snapping, clip grouping, colored timeline markers, loop playback,
  track lock/mute/solo/visibility and waveform thumbnails.
- Second-level zoom from fit-to-timeline down to frame level, with real touch
  handles for trim, clip, keyframe and mask editing.
- 50 levels of undo/redo through the command-based edit history and autosave
  with version snapshots plus a 30-day trash.

### Effects, transitions and color

- 38 GPU video effects (built-in GLSL shaders and Media3 effects), 37 GPU
  transitions, 18 blend modes and chroma key.
- Rectangle, ellipse, freehand and gradient masks with feathering, mask
  keyframes and template-matching motion tracking.
- Color grading with lift/gamma/gain/offset wheels, RGB curves, an HSL
  qualifier, `.cube` and `.3dl` LUT import, color matching between clips, and
  histogram, waveform and vectorscope scopes.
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

### Text, captions and AI

- Animated text overlays, 10 animated title templates (Lottie/Media3), caption
  styles and SRT/VTT/ASS subtitle export.
- On-device Auto Captions with the bundled Whisper tiny.en model; the
  multilingual Whisper path is gated behind an explicit separate model download.
- MediaPipe Selfie Segmentation for background removal, BlazeFace smart
  reframe, frame-difference scene detection with auto-split, histogram-based
  auto color, motion tracking and LaMa-Dilated object removal (explicit model
  download).
- Planned and dependency-gated tools are labelled in the README capability table
  and `docs/models.md`; they do not appear as available until wired.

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
- **Theme:** deep ink and indigo surfaces with coral-pink primary actions,
  warm amber secondary highlights, aqua accents and violet glow details.
  Non-high-contrast modes add gradient screen backgrounds, hero cards and
  primary buttons while high-contrast mode preserves WCAG contrast.
- **Typography:** bundled Outfit regular, medium, semibold and bold faces
  wired through the Material 3 type scale.
- **Home screen:** branded Effects Studio header, refreshed hero copy, recent
  edits section and localized GPU effects / 4K export / AI tools chips.
- **Localization:** new home-screen copy and chips in `values`,
  `values-es` and `values-zh-rCN`.

## Reference projects and licensing

Doraeffectz is derived from ClearCut (MIT). Feature and UX research also
reviewed the following projects. Their licenses are recorded here so the
boundary is explicit:

| Project | License | Use in Doraeffectz |
| --- | --- | --- |
| [ClearCut](https://github.com/SysAdminDoc/ClearCut) | MIT | Foundation source: editing engine, timeline, effects, export pipeline and feature set, rebranded and restyled. Copyright notice preserved in `LICENSE`/`NOTICE`. |
| [LibreCuts](https://github.com/tharunbirla/LibreCuts) | MIT | UX and feature-parity reference for trim, overlays (text/stickers/images/GIFs/video), masks, chroma key, keyframes, SRT captions, audio ducking/fades/voiceover/audio export, snapshots, transitions, speed, filters, canvas background, snapping, freeze frame, project files, freehand drawing, custom fonts, fullscreen preview and monochrome icons. |
| [DoubleClips / OpenEditz](https://github.com/VanVatCorporation/DoubleClips) | GPL-3.0 | Feature and workflow reference for multitrack editing, transitions, keyframes, JSON property exchange, reverse/speed/opacity/temperature/hue/saturation/brightness controls, templates, generated FFmpeg commands, cross-platform timeline transfer, custom CFR/resolution/frame-rate export and time/frame editing modes. No GPL code copied. |
| [open-video-editor](https://github.com/devhyper/open-video-editor) | GPL-3.0 | Feature and UX reference for trim, grayscale, resolution, scale and rotate. No GPL code copied. |
| [effectcraft-android](https://github.com/kanaaka/effectcraft-android) | Apache-2.0 / MIT | Composition/layer compositor workflow, multi-layer timeline, project files, render queue/output routing, system-font discovery and Android porting notes. |
| [Outfit](https://github.com/Outfitio/Outfit-Fonts) | SIL OFL 1.1 | Bundled UI typeface; license text in `docs/Outfit-OFL.txt`. |

No GPL-licensed source was copied into Doraeffectz. The project stays under
the MIT License.
