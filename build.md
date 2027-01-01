Super CRTICAL: always make sure to adher to the user and this file is an bare minium and functions as guide not the truth agent is allowed to chmage this 
You are building **DoraEffectz**, a 100% original, MIT-licensed Android video editor in  using Kotlin, Jetpack Compose, Material 3, and Media3.

CRITICAL: Do NOT copy mention any other repository or author. This is code under Copyright (c) 2026 DoraEffectz. 
Task 1: Scaffold the multi-module Gradle project and base files.
Environment: Gradle 8.8 is preinstalled (`gradle`), Java 21, `ANDROID_HOME=/opt/android-sdk` with `android-35` and `build-tools` `35.0.0` installed.

Create these exact files:
1. `.gitignore`: standard Android/Gradle/IntelliJ gitignore (ignore `.gradle/`, `build/`, `local.properties`, `.idea/`, `*.iml`, `*.jks`, `*.keystore`, `.DS_Store`, `captures/`).
2. `LICENSE`: standard MIT License with `Copyright (c) 2026 DoraEffectz`.
3. `gradle.properties`: `org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8`, `android.useAndroidX=true`, `kotlin.code.style=official`, `android.nonTransitiveRClass=true`.
4. `settings.gradle.kts`:
   - `pluginManagement` with `google()`, `mavenCentral()`, `gradlePluginPortal()`
   - `dependencyResolutionManagement` with `FAIL_ON_PROJECT_REPOS`, `google()`, `mavenCentral()`
   - `rootProject.name = "DoraEffectz"`
   - Include `:app`, `:core:model`, `:core:engine`, `:plugins:builtin`
5. `gradle/libs.versions.toml`:
   - `agp = "8.7.2"`, `kotlin = "2.0.21"`, `coroutines = "1.9.0"`
   - `composeBom = "2024.12.01"`, `coreKtx = "1.15.0"`, `lifecycle = "2.8.7"`, `activityCompose = "1.9.3"`, `navigationCompose = "2.8.5"`
   - `media3 = "1.5.1"`, `junit = "4.13.2"`, `androidxJunit = "1.2.1"`, `espresso = "3.6.1"`
   - Libraries for core-ktx, lifecycle-runtime-ktx, lifecycle-viewmodel-compose, activity-compose, navigation-compose, compose-bom, compose-ui, compose-ui-graphics, compose-ui-tooling, compose-ui-tooling-preview, compose-material3, compose-material-icons-extended, coroutines-core, coroutines-android, media3-exoplayer, media3-ui, media3-transformer, media3-effect, media3-common, junit, androidx-junit, espresso-core.
   - Plugins: `android-application`, `android-library`, `kotlin-android`, `kotlin-jvm`, `kotlin-compose` (org.jetbrains.kotlin.plugin.compose).
6. `build.gradle.kts` (root): declare all 5 plugins with `apply false`.
7. `core/model/build.gradle.kts`: pure `kotlin-jvm` library with Java 17 toolchain and `junit` test dep.
8. `core/engine/build.gradle.kts`: pure `kotlin-jvm` library with Java 17 toolchain, `api(project(":core:model"))`, `coroutines-core`, `junit` test dep.
9. `plugins/builtin/build.gradle.kts`: pure `kotlin-jvm` library with Java 17 toolchain, `api(project(":core:model"))`, `api(project(":core:engine"))`, `junit` test dep.
10. `app/build.gradle.kts`: Android application with:
    - `namespace = "com.doraeffectz.editor"`, `applicationId = "com.doraeffectz.editor"`
    - `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`
    - `versionCode = 1`, `versionName = "0.1.0"`
    - `compileOptions` Java 17, `kotlinOptions { jvmTarget = "17" }`
    - `buildFeatures { compose = true }`
    - dependencies on `:core:model`, `:core:engine`, `:plugins:builtin`, Compose BOM + UI + Material3 + Icons Extended + Activity Compose + Lifecycle ViewModel Compose + Navigation Compose + Media3 (exoplayer, ui, transformer, effect, common) + Coroutines Android + test deps.
11. `app/src/main/AndroidManifest.xml`, `app/src/main/res/values/strings.xml` (`app_name` = `DoraEffectz`), `app/src/main/res/values/themes.xml` (`Theme.DoraEffectz` extending `android:Theme.Material.NoActionBar`), `app/proguard-rules.pro`.
12. `README.md`: clean, concise README introducing **DoraEffectz** (Android video editor, modular plugin architecture, Kotlin + Jetpack Compose + Media3, build instructions with `gradle assembleDebug`, MIT License).

Run `gradle wrapper --gradle-version 8.8` ONLY if convenient, otherwise skip downloading and leave clean Gradle 8.8 project files. Print a short summary when done.
task 2

Task 2: Implement `:core:model`, `:core:engine`, and `:plugins:builtin` with clean, idiomatic Kotlin and unit tests.

1. In `core/model/src/main/kotlin/com/doraeffectz/model/`:
   - `TimelineModels.kt`:
     - `data class TimeRange(val startMs: Long, val durationMs: Long)` with `endMs`, `contains(ms)`, `clamp`.
     - `enum class TrackType { VIDEO, OVERLAY, TEXT, AUDIO }`
     - `enum class EasingType { LINEAR, EASE_IN, EASE_OUT, EASE_IN_OUT }`
     - `enum class KeyframeProperty { OPACITY, SCALE, ROTATION, POSITION_X, POSITION_Y, VOLUME }`
     - `data class Keyframe(val timeMs: Long, val property: KeyframeProperty, val value: Float, val easing: EasingType = EasingType.LINEAR)`
     - `data class EffectInstance(val pluginId: String, val parameters: Map<String, Float> = emptyMap(), val enabled: Boolean = true)`
     - `data class TransitionSpec(val pluginId: String, val durationMs: Long = 500L)`
     - `data class ColorGrade(val brightness: Float = 0f, val contrast: Float = 1f, val saturation: Float = 1f, val temperature: Float = 0f, val vignette: Float = 0f)`
     - `data class AudioMixSettings(val volume: Float = 1f, val muted: Boolean = false, val fadeInMs: Long = 0L, val fadeOutMs: Long = 0L, val speed: Float = 1f)`
     - `data class Clip(val id: String, val label: String, val sourceUri: String, val trackType: TrackType, val timelineRange: TimeRange, val trimStartMs: Long = 0L, val trimEndMs: Long = 0L, val colorGrade: ColorGrade = ColorGrade(), val audio: AudioMixSettings = AudioMixSettings(), val effects: List<EffectInstance> = emptyList(), val transitionIn: TransitionSpec? = null, val keyframes: List<Keyframe> = emptyList(), val textContent: String? = null, val accentHex: Long = 0xFF7C5CFF)`
     - `data class Track(val id: String, val name: String, val type: TrackType, val clips: List<Clip> = emptyList(), val muted: Boolean = false, val locked: Boolean = false)`
     - `data class AspectRatioPreset(val label: String, val width: Int, val height: Int)`
     - `data class ExportPreset(val id: String, val label: String, val width: Int, val height: Int, val fps: Int, val bitrateMbps: Int)`
     - `data class Project(val id: String, val name: String, val tracks: List<Track> = emptyList(), val aspectRatio: AspectRatioPreset = AspectRatioPreset("9:16", 1080, 1920), val fps: Int = 30, val updatedAtMs: Long = 0L)` with computed `durationMs: Long`.

2. In `core/engine/src/main/kotlin/com/doraeffectz/engine/`:
   - `PluginContracts.kt`:
     - `enum class PluginCategory { VIDEO_EFFECT, TRANSITION, COLOR_FILTER, AUDIO_EFFECT }`
     - `data class PluginParameter(val key: String, val label: String, val min: Float, val max: Float, val defaultValue: Float)`
     - `interface DoraPlugin { val id: String; val name: String; val category: PluginCategory; val description: String; val parameters: List<PluginParameter> }`
     - `interface VideoEffectPlugin : DoraPlugin`
     - `interface TransitionPlugin : DoraPlugin { val defaultDurationMs: Long }`
     - `interface ColorFilterPlugin : DoraPlugin { fun presetGrade(intensity: Float): ColorGrade }`
     - `interface AudioEffectPlugin : DoraPlugin`
     - `class PluginRegistry` (thread-safe using `ConcurrentHashMap`, with `register(plugin)`, `get(id)`, `listByCategory(category)`, `all()`, `unregister(id)`).
   - `UndoRedoManager.kt`:
     - `class UndoRedoManager<T>(initialState: T, private val maxHistory: Int = 50)` with `current`, `canUndo`, `canRedo`, `push(newState)`, `undo()`, `redo()`, `reset(state)`.
   - `TimelineEngine.kt`:
     - Pure stateless helper object `TimelineEngine` with:
       - `splitClip(project: Project, clipId: String, splitTimeMs: Long, newClipId: String): Project`
       - `trimClip(project: Project, clipId: String, newStartMs: Long, newDurationMs: Long): Project`
       - `moveClip(project: Project, clipId: String, newStartMs: Long, snapPointsMs: List<Long> = emptyList(), snapThresholdMs: Long = 150L): Project`
       - `removeClip(project: Project, clipId: String): Project`
       - `addClip(project: Project, trackId: String, clip: Clip): Project`
       - `applyEffect(project: Project, clipId: String, effect: EffectInstance): Project`
       - `updateColorGrade(project: Project, clipId: String, grade: ColorGrade): Project`
       - `evaluateKeyframe(keyframes: List<Keyframe>, property: KeyframeProperty, timeMs: Long, defaultValue: Float): Float`
       - `collectSnapPoints(project: Project, excludeClipId: String? = null): List<Long>`
       - `sampleProject(): Project` (creates a rich demo DoraEffectz project with Video, Overlay, Text, and Audio tracks so the UI looks alive immediately!).

3. In `plugins/builtin/src/main/kotlin/com/doraeffectz/plugins/builtin/`:
   - `BuiltInPlugins.kt`: provides `fun registerAll(registry: PluginRegistry)` registering:
     - 4 VideoEffectPlugins: Blur, Vignette Glow, Glitch, Motion Zoom
     - 4 TransitionPlugins: Cross Dissolve, Slide Left, Zoom In, Dip to Black
     - 4 ColorFilterPlugins: Cinematic Teal, Warm Vintage, Noir Mono, Cyber Neon (each returning a real `ColorGrade`)
     - 3 AudioEffectPlugins: Voice Boost, Low Pass, Studio Reverb

4. Unit tests:
   - `core/engine/src/test/kotlin/com/doraeffectz/engine/TimelineEngineTest.kt` (tests split, move with snap, undo/redo, keyframe interpolation).
   - `plugins/builtin/src/test/kotlin/com/doraeffectz/plugins/builtin/BuiltInPluginsTest.kt` (tests registration and lookup by category).


Task 3: Build the `:app` layer under `app/src/main/java/com/doraeffectz/editor/`:
1. `DoraEffectzApp.kt`: `Application` subclass holding `val container: AppContainer by lazy { AppContainer() }`.
2. `di/AppContainer.kt`: holds `val pluginRegistry = PluginRegistry().also { BuiltInPlugins.registerAll(it) }` and `val exportPresets: List<ExportPreset>` (720p30, 1080p30, 1080p60, 4K30).
3. `ui/theme/Theme.kt`: sleek obsidian dark Material 3 theme (`DoraEffectzColors`, `DoraEffectzTheme`):
   - Background `#08080C`, Surface `#11111A`, SurfaceHigh `#181824`, SurfaceVariant `#202030`
   - Primary `#7C5CFF` (electric violet), Secondary `#00D4FF` (cyan), Destructive `#FF4D6D`, Outline `#2A2A3D`, TextPrimary `#F4F4F8`, TextSecondary `#8F90A6`.
4. `player/PreviewPlayerController.kt`: lightweight Media3 `ExoPlayer` wrapper (`loadUri(uri: String)`, `play()`, `pause()`, `seekTo(ms: Long)`, `release()`).
5. `ui/editor/EditorViewModel.kt`: `ViewModel` managing `StateFlow<EditorUiState>` (project, selectedClipId, playheadMs, isPlaying, activeToolTab, exportState, statusMessage) backed by `UndoRedoManager<Project>` and `TimelineEngine`. Include actions: `selectClip`, `seekTo`, `togglePlayback`, `splitAtPlayhead`, `deleteSelected`, `undo`, `redo`, `toggleTrackMute`, `toggleTrackLock`, `applyEffect`, `applyColorFilter`, `applyTransition`, `updateColorGrade`, `addMediaClip`, `setActiveTool`, `startExport`, `dismissExport`.
6. `ui/home/HomeScreen.kt`: sleek Bento studio dashboard:
   - Header: "DoraEffectz" wordmark + "STUDIO EDITOR" badge in cyan
   - Hero "New Project" gradient card (electric violet -> obsidian)
   - "Resume Studio Demo" card showing track count & formatted duration
   - Plugin Ecosystem strip showing live counts from `PluginRegistry` (Effects / Transitions / Filters / Audio)
7. `ui/editor/EditorScreen.kt`: pro multi-track Compose video editor:
   - Top bar: Back button, project name, Undo/Redo icon buttons (enabled from `canUndo`/`canRedo`), violet Export pill button
   - Preview area: shows clip label, active color-grade tint overlay, aspect-ratio badge, and live playhead timecode (and embeds Media3 `PlayerView` when the selected clip has a real `content://` or `file://` URI)
   - Transport strip: Play/Pause button, timecode `00:00.0 / 00:00.0`, Split, Delete, Add Media button (launches Android `ActivityResultContracts.OpenDocument` video picker)
   - Multi-track Timeline: time ruler + vertical cyan playhead + horizontal scrollable tracks (VIDEO, OVERLAY, TEXT, AUDIO) with rounded colored clip blocks, mute/lock buttons, tap-to-select clip
   - Bottom Tool Dock: Effects, Transitions, Filters, Color, Audio tabs opening a sleek inline inspector panel wired to `PluginRegistry` (apply effect/transition/filter plugins with one tap, or adjust Brightness/Contrast/Saturation sliders for Color!)
8. `ui/export/ExportSheet.kt`: `ModalBottomSheet` for choosing an `ExportPreset` and showing export status/progress.
9. `MainActivity.kt`: `ComponentActivity` with `enableEdgeToEdge()`, hosts `DoraEffectzTheme` and switches cleanly between `HomeScreen` and `EditorScreen`.
10. Update `app/src/main/AndroidManifest.xml` to register `android:name=".DoraEffectzApp"` and `.MainActivity` as `MAIN`/`LAUNCHER` exported activity.

Keep the code clean, modular, and free of syntax/import errors. Print a concise summary when done.
