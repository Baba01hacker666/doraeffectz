package com.doraeffectz.editor.ui.editor

import android.content.Context
import android.net.Uri
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.AppLog
import com.doraeffectz.editor.engine.ProceduralAudioSynth
import com.doraeffectz.editor.engine.ProceduralSound
import com.doraeffectz.editor.engine.VideoEngine
import com.doraeffectz.editor.model.TrackType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Renders procedural music/SFX to cache WAV files and inserts them on the
 * audio track through the same clip path as voiceover and TTS.
 */
class ProceduralSoundDelegate(
    private val context: Context,
    private val scope: CoroutineScope,
    private val videoEngine: VideoEngine,
    private val pauseIfPlaying: () -> Unit,
    private val showToast: (String) -> Unit,
    private val saveUndoState: (String) -> Unit,
    private val addClipToTrack: (Uri, Long, TrackType) -> Unit
) {
    fun generateAndAdd(sound: ProceduralSound) {
        pauseIfPlaying()
        scope.launch {
            val generated = withContext(Dispatchers.IO) {
                runCatching {
                    val directory = File(context.cacheDir, "procedural_audio").apply { mkdirs() }
                    val file = File(directory, "${sound.id}_${sound.defaultDurationMs}ms.wav")
                    file.writeBytes(ProceduralAudioSynth.renderWav(sound))
                    file
                }.onFailure { error ->
                    AppLog.e("EditorViewModel", "Procedural audio render failed for ${sound.id}", error)
                }.getOrNull()
            }
            if (generated == null) {
                showToast(context.getString(R.string.audio_sound_generation_failed_toast))
                return@launch
            }
            val uri = Uri.fromFile(generated)
            val durationMs = runCatching { videoEngine.getVideoDuration(uri) }
                .getOrNull()
                ?.takeIf { it > 0L }
                ?: sound.defaultDurationMs.toLong()
            saveUndoState("Add generated sound")
            addClipToTrack(uri, durationMs, TrackType.AUDIO)
            showToast(context.getString(R.string.audio_sound_generated_added_toast))
        }
    }
}

fun EditorViewModel.generateProceduralSoundAndAdd(sound: ProceduralSound) =
    soundDelegate.generateAndAdd(sound)
