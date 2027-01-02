# Changelog

## 1.0.0 — Doraeffectz

Doraeffectz 1.0 is the first release of the effects-first Android video editor. All code is MIT licensed.

### Studio and interface

- New Doraeffectz brand identity: app name, launcher icons, window and splash colors, package `com.doraeffectz.editor`, documentation and update metadata.
- Redesigned monochrome studio theme with black and charcoal surfaces, white primary actions, flat semantic fills, custom line icons and bundled studio typography.
- Reworked home screen with the Effects Studio header, refreshed hero copy, recent edits and localized GPU effects, 4K export and AI tools chips.
- Direct preview manipulation for clips, text overlays and image/video overlays: select, drag to move, resize from corner handles and rotate from the top handle.
- Color-match reference picker, marker navigation, custom-font preview and modular preview/editor components.
- Eight accent presets plus a validated custom `#RRGGBB` accent with automatic WCAG AA contrast correction across dark panels.
- English, Spanish and Simplified Chinese strings with matching keys and placeholders.

### Effects and color

- 50 GPU video effects across six groups (Color, Filters, Blur, Distortion, Stylize and Keying), including 12 new film and stylize looks: Glow, Bokeh, Kaleidoscope, Halftone, Neon, Sketch, Duotone, Old Film, Scanline, Letterbox, Polaroid and Film Strip.
- Upgraded FX browser with live clip thumbnails, category counts, search, All/Favorites/Recent scopes, persistent favorites, recent-look history and an applied-effects strip for enable, adjust and remove.
- CPU preview renderer covering all 48 addable effect types with alpha preservation.
- 37 GPU transitions, 18 blend modes, chroma key, rectangle/ellipse/freehand/gradient masks with feathering and motion tracking, freehand drawing overlay and color grading with wheels, curves, HSL qualifier, LUT import and scopes.

### Timeline, motion and audio

- Multi-track timeline with video, audio, overlay, text and adjustment tracks; trim, split, slip, slide, roll, ripple delete, grouping, snapping, markers, loop playback, waveform thumbnails and 50 levels of undo.
- Eleven canvas ratios with ratio parsing, decoded-dimension snapping and encoder-safe even sizing.
- Speed from 0.1x to 100x with ramp curves and presets, pitch-preserved audio, and keyframes for position, scale, rotation, opacity and volume with 12 easing curves.
- Audio mixer with pan, mute, solo and VU meters, 15 audio effects, voiceover, beat detection, auto-duck, EBU R128 loudness normalization and on-device noise reduction.
- Procedural sound library with 12 synthesized music loops and 8 sound effects rendered on device to WAV and added directly to the audio track.
- Local editing-agent command bar for speed, volume, fades, trim, markers, split, duplicate and delete through undo-safe editor mutations.

### Export, projects and AI

- H.264 export on every device plus hardware-gated HEVC, AV1 and VP9, 480p to 4K, platform presets, file-size targets, GIF, stills, audio-only and stem exports, with post-export read-back verification.
- Background export service, performance-hint integration, SDK-safe scheduling hints and graphics capability checks.
- Autosave, version snapshots, templates, 30-day trash, proxies and Archive Transfer for moving projects between devices.
- Timeline interchange export for OpenTimelineIO, FCPXML, CMX 3600 EDL and edit-decision JSON, with guarded import preview and offline relinking.
- On-device AI tools: Auto Captions with Whisper, background removal, smart reframe, scene detection, auto color, motion tracking, stabilization and LaMa-Dilated object removal; planned dependency-gated tools stay labelled in the capability table.
- Capability registry and public documentation regenerated from the runtime gates; split CI runs validators and JVM tests on pushes and pull requests and builds debug APKs on demand or release tags.
