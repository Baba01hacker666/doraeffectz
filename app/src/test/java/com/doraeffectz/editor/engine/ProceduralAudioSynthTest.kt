package com.doraeffectz.editor.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProceduralAudioSynthTest {

    private fun intLe(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)

    private fun shortLe(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or ((bytes[offset + 1].toInt() and 0xFF) shl 8)

    @Test
    fun catalogExposesUniqueMusicAndSfxEntries() {
        val all = ProceduralSoundLibrary.all
        assertEquals(20, all.size)
        assertEquals(12, ProceduralSoundLibrary.ofKind(ProceduralSoundKind.MUSIC).size)
        assertEquals(8, ProceduralSoundLibrary.ofKind(ProceduralSoundKind.SFX).size)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertEquals(all.size, all.map { it.labelRes }.toSet().size)
        all.forEach { sound ->
            assertEquals(sound, ProceduralSoundLibrary.find(sound.id))
            assertTrue(sound.defaultDurationMs in ProceduralAudioSynth.MIN_DURATION_MS..ProceduralAudioSynth.MAX_DURATION_MS)
        }
        assertEquals(null, ProceduralSoundLibrary.find("missing"))
    }

    @Test
    fun wavHeaderMatchesPcmContract() {
        val wav = ProceduralAudioSynth.renderWav(ProceduralSound.SFX_DING, 500)
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
        assertEquals("fmt ", String(wav, 12, 4, Charsets.US_ASCII))
        assertEquals("data", String(wav, 36, 4, Charsets.US_ASCII))
        assertEquals(16, intLe(wav, 16))
        assertEquals(1, shortLe(wav, 20))
        assertEquals(ProceduralAudioSynth.CHANNELS, shortLe(wav, 22))
        assertEquals(ProceduralAudioSynth.SAMPLE_RATE, intLe(wav, 24))
        assertEquals(4, shortLe(wav, 32))
        assertEquals(16, shortLe(wav, 34))
        val dataBytes = intLe(wav, 40)
        assertEquals(44 + dataBytes, wav.size)
        assertEquals(500 * ProceduralAudioSynth.SAMPLE_RATE / 1000 * ProceduralAudioSynth.CHANNELS * 2, dataBytes)
        assertEquals(36 + dataBytes, intLe(wav, 4))
    }

    @Test
    fun everyCatalogSoundRendersAudibleDeterministicStereoPcm() {
        val fingerprints = mutableSetOf<Int>()
        ProceduralSoundLibrary.all.forEach { sound ->
            val first = ProceduralAudioSynth.renderWav(sound, durationMs = 400)
            val second = ProceduralAudioSynth.renderWav(sound, durationMs = 400)
            assertTrue("${sound.id} must be deterministic", first.contentEquals(second))
            assertTrue("${sound.id} must contain PCM data", first.size > 44)
            var maxSample = 0
            for (offset in 44 until first.size step 2) {
                maxSample = maxOf(maxSample, kotlin.math.abs(shortLe(first, offset)))
            }
            assertTrue("${sound.id} rendered silence", maxSample > 100)
            assertTrue("${sound.id} clipped", maxSample <= 32_767)
            fingerprints += first.contentHashCode()
        }
        assertTrue("All sounds should not collapse to identical audio", fingerprints.size >= 15)
    }

    @Test
    fun durationIsClampedToSafeBounds() {
        val shortest = ProceduralAudioSynth.renderWav(ProceduralSound.SFX_CLICK, durationMs = 1)
        val shortestData = intLe(shortest, 40)
        assertEquals(
            ProceduralAudioSynth.MIN_DURATION_MS * ProceduralAudioSynth.SAMPLE_RATE / 1000 * 4,
            shortestData,
        )
        val defaultLength = ProceduralAudioSynth.renderWav(ProceduralSound.LOFI)
        assertEquals(
            ProceduralSound.LOFI.defaultDurationMs * ProceduralAudioSynth.SAMPLE_RATE / 1000 * 4,
            intLe(defaultLength, 40),
        )
    }

    @Test
    fun differentMoodsProduceDistinctAudio() {
        val lofi = ProceduralAudioSynth.renderWav(ProceduralSound.LOFI, durationMs = 600)
        val edm = ProceduralAudioSynth.renderWav(ProceduralSound.EDM, durationMs = 600)
        assertFalse(lofi.contentEquals(edm))
        assertNotEquals(lofi.contentHashCode(), edm.contentHashCode())
    }
}
