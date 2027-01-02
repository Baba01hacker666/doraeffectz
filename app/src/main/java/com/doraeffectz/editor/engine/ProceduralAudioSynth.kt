package com.doraeffectz.editor.engine

import androidx.annotation.StringRes
import com.doraeffectz.editor.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Self-contained procedural sound library inspired by CanCut's royalty-free
 * music and SFX generator. Every track is synthesized from deterministic code
 * in this file, so the app ships no sampled audio and users can drop loops
 * straight onto the timeline.
 */
enum class ProceduralSoundKind { MUSIC, SFX }

enum class ProceduralSound(
    val id: String,
    val kind: ProceduralSoundKind,
    @StringRes val labelRes: Int,
    val defaultDurationMs: Int,
) {
    LOFI("music_lofi", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_lofi, 6_000),
    POP("music_pop", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_pop, 6_000),
    EDM("music_edm", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_edm, 6_000),
    CINEMATIC("music_cinematic", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_cinematic, 6_000),
    CALM("music_calm", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_calm, 6_000),
    HIP_HOP("music_hiphop", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_hiphop, 6_000),
    HAPPY("music_happy", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_happy, 6_000),
    RETRO("music_retro", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_retro, 6_000),
    SAD("music_sad", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_sad, 6_000),
    TENSE("music_tense", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_tense, 6_000),
    ACOUSTIC("music_acoustic", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_acoustic, 6_000),
    PARTY("music_party", ProceduralSoundKind.MUSIC, R.string.audio_sound_music_party, 6_000),
    SFX_POP("sfx_pop", ProceduralSoundKind.SFX, R.string.audio_sound_sfx_pop, 180),
    SFX_WHOOSH("sfx_whoosh", ProceduralSoundKind.SFX, R.string.audio_sound_sfx_whoosh, 620),
    SFX_CLICK("sfx_click", ProceduralSoundKind.SFX, R.string.audio_sound_sfx_click, 90),
    SFX_DING("sfx_ding", ProceduralSoundKind.SFX, R.string.audio_sound_sfx_ding, 1_100),
    SFX_RISER("sfx_riser", ProceduralSoundKind.SFX, R.string.audio_sound_sfx_riser, 1_400),
    SFX_BOOM("sfx_boom", ProceduralSoundKind.SFX, R.string.audio_sound_sfx_boom, 1_200),
    SFX_SWISH("sfx_swish", ProceduralSoundKind.SFX, R.string.audio_sound_sfx_swish, 480),
    SFX_GLITCH("sfx_glitch", ProceduralSoundKind.SFX, R.string.audio_sound_sfx_glitch, 420),
}

object ProceduralSoundLibrary {
    val all: List<ProceduralSound> = ProceduralSound.entries

    fun ofKind(kind: ProceduralSoundKind): List<ProceduralSound> =
        all.filter { it.kind == kind }

    fun find(id: String): ProceduralSound? = all.firstOrNull { it.id == id }
}

object ProceduralAudioSynth {
    const val SAMPLE_RATE = 44_100
    const val CHANNELS = 2
    const val MIN_DURATION_MS = 50
    const val MAX_DURATION_MS = 30_000
    private const val WAV_HEADER_BYTES = 44
    private const val TARGET_PEAK = 0.85f

    fun renderWav(sound: ProceduralSound, durationMs: Int = sound.defaultDurationMs): ByteArray {
        val safeDuration = durationMs.coerceIn(MIN_DURATION_MS, MAX_DURATION_MS)
        val frames = ((SAMPLE_RATE.toLong() * safeDuration) / 1000L).toInt().coerceAtLeast(1)
        val left = FloatArray(frames)
        val right = FloatArray(frames)
        if (sound.kind == ProceduralSoundKind.SFX) {
            renderSfx(sound, left, right)
        } else {
            renderMusic(sound, left, right)
        }
        finalize(left, right)
        return encodePcmWav(left, right)
    }

    // --- SFX ---

    private fun renderSfx(sound: ProceduralSound, left: FloatArray, right: FloatArray) {
        val n = left.size
        val frames = n
        val rng = Rng(0x1357_9BDF.toInt() xor (sound.ordinal + 1) * 7919)
        when (sound) {
            ProceduralSound.SFX_POP -> for (i in 0 until frames) {
                val t = i / SR
                val env = exp(-t * 26f) * (1f - exp(-t * 600f))
                val phase = TAU * (180f * t + (620f - 180f) * (1f - exp(-t * 24f)) / 24f)
                val v = (sin(phase) * 0.8f + rng.noise() * 0.2f * exp(-t * 90f)) * env
                left[i] += v
                right[i] += v
            }
            ProceduralSound.SFX_CLICK -> for (i in 0 until frames) {
                val t = i / SR
                val env = exp(-t * 180f)
                val v = (sin(TAU * 1_800f * t) * 0.5f + rng.noise() * 0.5f) * env
                left[i] += v
                right[i] += v
            }
            ProceduralSound.SFX_DING -> for (i in 0 until frames) {
                val t = i / SR
                val v = (sin(TAU * 880f * t) * exp(-t * 4.2f) +
                    sin(TAU * 1_320f * t) * 0.45f * exp(-t * 5.6f) +
                    sin(TAU * 2_640f * t) * 0.2f * exp(-t * 8.5f) +
                    sin(TAU * 3_960f * t) * 0.1f * exp(-t * 12f)) * 0.7f
                left[i] += v
                right[i] += v
            }
            ProceduralSound.SFX_WHOOSH -> {
                var lowL = 0f
                var lowR = 0f
                for (i in 0 until frames) {
                    val p = i.toFloat() / frames
                    val env = sin(PI.toFloat() * p).pow(2f)
                    lowL += (rng.noise() - lowL) * 0.08f
                    lowR += (rng.noise() - lowR) * 0.12f
                    left[i] += (rng.noise() - lowL) * env * 0.55f
                    right[i] += (rng.noise() - lowR) * env * 0.55f
                }
            }
            ProceduralSound.SFX_RISER -> {
                var phase = 0f
                for (i in 0 until frames) {
                    val p = i.toFloat() / frames
                    val freq = 180f * (1_200f / 180f).pow(p)
                    phase += TAU * freq / SR
                    val env = p * p
                    val v = (sin(phase) * 0.55f + rng.noise() * 0.25f * p) * env
                    left[i] += v
                    right[i] += v * 0.92f
                }
            }
            ProceduralSound.SFX_BOOM -> for (i in 0 until frames) {
                val t = i / SR
                val phase = TAU * (32f * t + (95f - 32f) * (1f - exp(-t * 6f)) / 6f)
                val env = exp(-t * 4.5f)
                val v = sin(phase) * env * 0.85f + rng.noise() * exp(-t * 35f) * 0.25f
                left[i] += v
                right[i] += v
            }
            ProceduralSound.SFX_SWISH -> {
                var lowL = 0f
                var lowR = 0f
                for (i in 0 until frames) {
                    val p = i.toFloat() / frames
                    val coef = 0.04f + 0.34f * sin(PI.toFloat() * p)
                    val env = sin(PI.toFloat() * p).pow(1.5f)
                    lowL += (rng.noise() - lowL) * coef
                    lowR += (rng.noise() - lowR) * coef
                    left[i] += lowL * env * 0.55f
                    right[i] += lowR * env * 0.55f
                }
            }
            ProceduralSound.SFX_GLITCH -> {
                val notes = floatArrayOf(220f, 440f, 880f, 330f, 660f, 1760f)
                for (i in 0 until frames) {
                    val step = i / (SAMPLE_RATE / 40)
                    val gate = ((step * 7 + 3) % 5) != 0
                    val t = i / SR
                    val freq = notes[(step * 3 + sound.ordinal) % notes.size]
                    val env = exp(-((i % (SAMPLE_RATE / 40)).toFloat() / (SAMPLE_RATE / 40)) * 6f)
                    val v = if (gate) (sin(TAU * freq * t) * 0.45f + rng.noise() * 0.25f) * env else 0f
                    left[i] += v
                    right[i] += v * 0.9f
                }
            }
            else -> Unit
        }
    }

    // --- Music ---

    private data class Mood(
        val bpm: Float,
        val rootMidi: Int,
        val minor: Boolean,
        val timbre: Int,
        val drums: Int,
    )

    private fun moodFor(sound: ProceduralSound): Mood = when (sound) {
        ProceduralSound.LOFI -> Mood(78f, 57, true, 0, 1)
        ProceduralSound.POP -> Mood(108f, 60, false, 1, 1)
        ProceduralSound.EDM -> Mood(126f, 57, true, 2, 2)
        ProceduralSound.CINEMATIC -> Mood(84f, 50, true, 3, 0)
        ProceduralSound.CALM -> Mood(66f, 55, false, 4, 0)
        ProceduralSound.HIP_HOP -> Mood(90f, 52, true, 0, 1)
        ProceduralSound.HAPPY -> Mood(122f, 62, false, 5, 2)
        ProceduralSound.RETRO -> Mood(132f, 57, true, 2, 2)
        ProceduralSound.SAD -> Mood(70f, 57, true, 4, 0)
        ProceduralSound.TENSE -> Mood(104f, 50, true, 3, 1)
        ProceduralSound.ACOUSTIC -> Mood(96f, 55, false, 1, 1)
        ProceduralSound.PARTY -> Mood(124f, 60, true, 2, 2)
        else -> Mood(90f, 57, false, 0, 0)
    }

    private fun renderMusic(sound: ProceduralSound, left: FloatArray, right: FloatArray) {
        val mood = moodFor(sound)
        val frames = left.size
        val beat = 60f / mood.bpm
        val bar = beat * 4f
        val rng = Rng(0x9E37_79B9.toInt() xor ((sound.ordinal + 1) * 7919))
        val progression = if (mood.minor) {
            arrayOf(intArrayOf(0, 8, 3, 10), intArrayOf(0, 5, 8, 7), intArrayOf(0, 10, 8, 10), intArrayOf(0, 3, 10, 5))
        } else {
            arrayOf(intArrayOf(0, 7, 9, 5), intArrayOf(0, 9, 5, 7), intArrayOf(0, 5, 9, 7), intArrayOf(9, 5, 0, 7))
        }
        val scale = if (mood.minor) intArrayOf(0, 3, 5, 7, 10) else intArrayOf(0, 2, 4, 7, 9)
        val swing = if (sound == ProceduralSound.LOFI || sound == ProceduralSound.HIP_HOP) 0.06f * beat else 0f
        val third = if (mood.minor) 3 else 4
        var barIndex = 0
        var barStart = 0f
        while (barStart < frames / SR) {
            val chordOffsets = progression[barIndex % progression.size]
            for (beatIdx in 0 until 4) {
                val chordRoot = mood.rootMidi + chordOffsets[beatIdx % chordOffsets.size]
                val chordStart = barStart + beatIdx * beat
                if (chordStart >= frames / SR) break
                // Pad chord on every beat (sustained for one beat).
                addNote(left, right, chordStart, beat * 1.02f, chordRoot, 0.09f, 0f, padTone(mood.timbre))
                addNote(left, right, chordStart, beat, chordRoot + third, 0.075f, -0.15f, padTone(mood.timbre))
                addNote(left, right, chordStart, beat, chordRoot + 7, 0.075f, 0.15f, padTone(mood.timbre))
                // Bass on beats 1 and 3.
                if (beatIdx % 2 == 0) {
                    addNote(left, right, chordStart, beat * 0.85f, chordRoot - 12, 0.22f, 0f, Tone.BASS)
                }
                // Arpeggio in eighths, deterministic pattern from chord + pentatonic scale.
                for (eighth in 0 until 2) {
                    val step = eighth + beatIdx * 2
                    val shouldPlay = !(mood.timbre == 4 && step % 2 == 1) && rng.next() > 0.12f
                    if (shouldPlay) {
                        val degree = scale[(step * 3 + barIndex) % scale.size]
                        val note = mood.rootMidi + 12 + degree + if (step % 4 == 3) 12 else 0
                        val at = chordStart + eighth * (beat / 2f) + if (eighth == 0) 0f else swing
                        addNote(left, right, at, beat * 0.42f, note, 0.16f, if (step % 2 == 0) -0.2f else 0.2f, pluckTone(mood.timbre))
                    }
                }
                // Drums.
                when (mood.drums) {
                    2 -> {
                        if (beatIdx % 2 == 0) addKick(left, right, chordStart, 0.55f)
                        if (beatIdx % 2 == 1) addHiss(left, right, chordStart, 0.09f, 900f, 8_500f, 0.22f, rng)
                        if (beatIdx % 2 == 1) addSnareTone(left, right, chordStart, 0.35f)
                    }
                    1 -> {
                        if (beatIdx == 0 || beatIdx == 2) addKick(left, right, chordStart, 0.42f)
                        if (beatIdx == 1 || beatIdx == 3) addHiss(left, right, chordStart, 0.06f, 700f, 6_500f, 0.16f, rng)
                    }
                    else -> {
                        if (beatIdx == 0) addKick(left, right, chordStart, 0.25f)
                        if (beatIdx == 2) addHiss(left, right, chordStart, 0.12f, 400f, 4_500f, 0.08f, rng)
                    }
                }
            }
            barStart += bar
            barIndex++
        }
    }

    private enum class Tone(val partials: Array<FloatArray>, val rise: Float, val fall: Float, val hold: Boolean) {
        PIANO(arrayOf(floatArrayOf(1f, 1f), floatArrayOf(2f, 0.42f), floatArrayOf(3f, 0.2f), floatArrayOf(4.01f, 0.12f)), 0.004f, 0.9f, false),
        PAD(arrayOf(floatArrayOf(1f, 0.7f), floatArrayOf(1.004f, 0.7f), floatArrayOf(2f, 0.25f), floatArrayOf(3f, 0.1f)), 0.12f, 0.5f, true),
        PLUCK(arrayOf(floatArrayOf(1f, 0.9f), floatArrayOf(2f, 0.5f), floatArrayOf(3f, 0.3f), floatArrayOf(4f, 0.2f)), 0.004f, 0.3f, false),
        BELL(arrayOf(floatArrayOf(1f, 0.8f), floatArrayOf(2.76f, 0.35f), floatArrayOf(5.4f, 0.16f)), 0.003f, 1.1f, false),
        SAW(arrayOf(floatArrayOf(1f, 0.5f), floatArrayOf(2f, 0.36f), floatArrayOf(3f, 0.24f), floatArrayOf(4f, 0.17f), floatArrayOf(5f, 0.13f)), 0.006f, 0.1f, false),
        SQUARE(arrayOf(floatArrayOf(1f, 0.7f), floatArrayOf(3f, 0.23f), floatArrayOf(5f, 0.14f)), 0.006f, 0.1f, false),
        BASS(arrayOf(floatArrayOf(1f, 0.95f), floatArrayOf(2f, 0.35f), floatArrayOf(3f, 0.15f)), 0.006f, 0.12f, true),
    }

    private fun padTone(timbre: Int): Tone = when (timbre) {
        0 -> Tone.PIANO
        1 -> Tone.PAD
        2 -> Tone.SAW
        3 -> Tone.PAD
        4 -> Tone.BELL
        else -> Tone.SQUARE
    }

    private fun pluckTone(timbre: Int): Tone = when (timbre) {
        0 -> Tone.PLUCK
        1 -> Tone.PIANO
        2 -> Tone.SAW
        3 -> Tone.BELL
        4 -> Tone.BELL
        else -> Tone.SQUARE
    }

    private fun addNote(
        left: FloatArray,
        right: FloatArray,
        atSeconds: Float,
        durationSeconds: Float,
        midi: Int,
        volume: Float,
        pan: Float,
        tone: Tone,
    ) {
        val frequency = 440.0 * 2.0.pow((midi - 69) / 12.0)
        val start = (atSeconds * SAMPLE_RATE).toInt()
        if (start < 0 || start >= left.size) return
        val length = ((if (tone.hold) durationSeconds + tone.fall else tone.fall * 2.6f)
            .coerceAtLeast(0.02f) * SAMPLE_RATE).toInt().coerceAtMost(left.size - start)
        val leftGain = (1f - pan).coerceIn(0f, 1f) * volume
        val rightGain = (1f + pan).coerceIn(0f, 1f) * volume
        tone.partials.forEachIndexed { partialIndex, partial ->
            val harmonic = partial[0]
            val amp = partial[1]
            val omega = TAU.toDouble() * frequency * harmonic / SAMPLE_RATE
            if (omega > 2.6) return@forEachIndexed
            val cs = cos(omega).toFloat()
            val sn = sin(omega).toFloat()
            var x = cos(partialIndex * 1.7f)
            var y = sin(partialIndex * 1.7f)
            val decaySpeed = if (tone.hold) 0f else (1f + 0.55f * partialIndex) / tone.fall
            for (k in 0 until length) {
                val index = start + k
                if (index >= left.size) break
                val t = k / SR
                var envelope = (t / tone.rise).coerceIn(0f, 1f)
                envelope *= if (tone.hold) {
                    1f - ((t - durationSeconds) / tone.fall).coerceIn(0f, 1f)
                } else {
                    exp(-t * decaySpeed)
                }
                val sample = y * amp * envelope
                left[index] += sample * leftGain
                right[index] += sample * rightGain
                val nx = x * cs - y * sn
                y = x * sn + y * cs
                x = nx
            }
        }
    }

    private fun addKick(left: FloatArray, right: FloatArray, atSeconds: Float, volume: Float) {
        val start = (atSeconds * SAMPLE_RATE).toInt()
        if (start < 0 || start >= left.size) return
        val length = (0.28f * SAMPLE_RATE).toInt().coerceAtMost(left.size - start)
        var phase = 0f
        for (k in 0 until length) {
            val t = k / SR
            phase += TAU * (45f + 130f * exp(-t * 32f)) / SAMPLE_RATE
            val v = (sin(phase) * exp(-t * 11f) + (1f - t * 300f).coerceAtLeast(0f) * 0.3f) * volume
            left[start + k] += v
            right[start + k] += v
        }
    }

    private fun addSnareTone(left: FloatArray, right: FloatArray, atSeconds: Float, volume: Float) {
        val start = (atSeconds * SAMPLE_RATE).toInt()
        if (start < 0 || start >= left.size) return
        val length = (0.12f * SAMPLE_RATE).toInt().coerceAtMost(left.size - start)
        for (k in 0 until length) {
            val t = k / SR
            val v = sin(TAU * 190f * t) * exp(-t * 28f) * volume
            left[start + k] += v
            right[start + k] += v
        }
    }

    private fun addHiss(
        left: FloatArray,
        right: FloatArray,
        atSeconds: Float,
        decaySeconds: Float,
        lowCut: Float,
        highCut: Float,
        volume: Float,
        rng: Rng,
    ) {
        val start = (atSeconds * SAMPLE_RATE).toInt()
        if (start < 0 || start >= left.size) return
        val length = (decaySeconds * 4f * SAMPLE_RATE).toInt().coerceAtMost(left.size - start)
        val alphaHigh = 1f - exp(-TAU * highCut / SAMPLE_RATE)
        val alphaLow = 1f - exp(-TAU * lowCut / SAMPLE_RATE)
        var low1 = 0f
        var low2 = 0f
        for (k in 0 until length) {
            val t = k / SR
            val white = rng.noise()
            low1 += (white - low1) * alphaHigh
            low2 += (low1 - low2) * alphaLow
            val v = (low1 - low2) * exp(-t / decaySeconds) * volume
            left[start + k] += v
            right[start + k] += v
        }
    }

    // --- Output ---

    private fun finalize(left: FloatArray, right: FloatArray) {
        val fadeFrames = (0.008f * SAMPLE_RATE).toInt().coerceAtMost(left.size / 4)
        var peak = 0f
        for (i in left.indices) {
            var l = left[i]
            var r = right[i]
            if (!l.isFinite()) l = 0f
            if (!r.isFinite()) r = 0f
            if (fadeFrames > 0) {
                val fade = if (i < fadeFrames) {
                    i.toFloat() / fadeFrames
                } else if (i >= left.size - fadeFrames) {
                    (left.size - 1 - i).toFloat() / fadeFrames
                } else {
                    1f
                }
                l *= fade
                r *= fade
            }
            // Gentle saturation keeps stacked notes from clipping harshly.
            l = softClip(l)
            r = softClip(r)
            left[i] = l
            right[i] = r
            peak = maxOf(peak, kotlin.math.abs(l), kotlin.math.abs(r))
        }
        if (peak > 1e-5f) {
            val gain = TARGET_PEAK / peak
            for (i in left.indices) {
                left[i] *= gain
                right[i] *= gain
            }
        }
    }

    private fun softClip(value: Float): Float {
        return if (value > 1f || value < -1f) {
            value.coerceIn(-3f, 3f).let { kotlin.math.tanh(it) }
        } else {
            value
        }
    }

    private fun encodePcmWav(left: FloatArray, right: FloatArray): ByteArray {
        val frames = left.size
        val dataBytes = frames * CHANNELS * 2
        val out = ByteArray(WAV_HEADER_BYTES + dataBytes)
        writeAscii(out, 0, "RIFF")
        writeIntLe(out, 4, 36 + dataBytes)
        writeAscii(out, 8, "WAVE")
        writeAscii(out, 12, "fmt ")
        writeIntLe(out, 16, 16)
        writeShortLe(out, 20, 1)
        writeShortLe(out, 22, CHANNELS)
        writeIntLe(out, 24, SAMPLE_RATE)
        writeIntLe(out, 28, SAMPLE_RATE * CHANNELS * 2)
        writeShortLe(out, 32, CHANNELS * 2)
        writeShortLe(out, 34, 16)
        writeAscii(out, 36, "data")
        writeIntLe(out, 40, dataBytes)
        var offset = WAV_HEADER_BYTES
        for (i in 0 until frames) {
            offset = writeSampleLe(out, offset, left[i])
            offset = writeSampleLe(out, offset, right[i])
        }
        return out
    }

    private fun writeSampleLe(out: ByteArray, offset: Int, value: Float): Int {
        val sample = (value.coerceIn(-1f, 1f) * 32_767f).roundToInt().coerceIn(-32_768, 32_767)
        out[offset] = (sample and 0xFF).toByte()
        out[offset + 1] = ((sample shr 8) and 0xFF).toByte()
        return offset + 2
    }

    private fun writeAscii(out: ByteArray, offset: Int, text: String) {
        text.forEachIndexed { index, char -> out[offset + index] = char.code.toByte() }
    }

    private fun writeIntLe(out: ByteArray, offset: Int, value: Int) {
        out[offset] = (value and 0xFF).toByte()
        out[offset + 1] = ((value shr 8) and 0xFF).toByte()
        out[offset + 2] = ((value shr 16) and 0xFF).toByte()
        out[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShortLe(out: ByteArray, offset: Int, value: Int) {
        out[offset] = (value and 0xFF).toByte()
        out[offset + 1] = ((value shr 8) and 0xFF).toByte()
    }

    private class Rng(seed: Int) {
        private var state: Int = if (seed == 0) 1 else seed

        fun next(): Float {
            state = state xor (state shl 13)
            state = state xor (state ushr 17)
            state = state xor (state shl 5)
            return (state.toLong() and 0x7FFF_FFFFL).toFloat() / 0x7FFF_FFFFL.toFloat()
        }

        fun noise(): Float = next() * 2f - 1f
    }

    private const val SR = SAMPLE_RATE.toFloat()
    private const val TAU = 2f * PI.toFloat()
}
