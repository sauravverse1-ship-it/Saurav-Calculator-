package com.example

import com.example.audio.SoundEffect
import com.example.audio.SoundManager
import com.example.data.SoundProfile
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundSynthesizerTest {

    @Test
    fun allSoundProfilesProduceValidRiffWavWithAudiblePcm() {
        SoundProfile.entries.forEach { profile ->
            SoundEffect.entries.forEach { effect ->
                val wav = SoundManager.buildWavBytes(profile, effect)
                assertTrue("Expected WAV > 44 bytes for $profile/$effect", wav.size > 44)
                assertEquals('R'.code.toByte(), wav[0])
                assertEquals('I'.code.toByte(), wav[1])
                assertEquals('F'.code.toByte(), wav[2])
                assertEquals('F'.code.toByte(), wav[3])
                assertEquals('W'.code.toByte(), wav[8])
                assertEquals('A'.code.toByte(), wav[9])
                assertEquals('V'.code.toByte(), wav[10])
                assertEquals('E'.code.toByte(), wav[11])

                val hasNonZeroPcm = (44 until wav.size).any { idx -> wav[idx] != 0.toByte() }
                assertTrue("Expected non-silent PCM samples for $profile/$effect", hasNonZeroPcm)
            }
        }
    }

    @Test
    fun differentSoundProfilesProduceDistinctWaveforms() {
        val anime = SoundManager.buildWavBytes(SoundProfile.ANIME_SFX, SoundEffect.DIGIT_TAP)
        val mech = SoundManager.buildWavBytes(SoundProfile.MECHANICAL, SoundEffect.DIGIT_TAP)
        val minimal = SoundManager.buildWavBytes(SoundProfile.MINIMAL, SoundEffect.DIGIT_TAP)
        val futuristic = SoundManager.buildWavBytes(SoundProfile.FUTURISTIC, SoundEffect.DIGIT_TAP)
        val soft = SoundManager.buildWavBytes(SoundProfile.SOFT, SoundEffect.DIGIT_TAP)

        assertTrue(!anime.contentEquals(mech))
        assertTrue(!anime.contentEquals(futuristic))
        assertTrue(!anime.contentEquals(minimal))
        assertTrue(!mech.contentEquals(minimal))
        assertTrue(!mech.contentEquals(futuristic))
        assertTrue(!minimal.contentEquals(soft))

        val animeEquals = SoundManager.buildWavBytes(SoundProfile.ANIME_SFX, SoundEffect.EQUALS)
        val futuristicEquals = SoundManager.buildWavBytes(SoundProfile.FUTURISTIC, SoundEffect.EQUALS)
        assertTrue(!animeEquals.contentEquals(futuristicEquals))

        // Deterministic synthesis for same inputs
        assertArrayEquals(mech, SoundManager.buildWavBytes(SoundProfile.MECHANICAL, SoundEffect.DIGIT_TAP))
        assertArrayEquals(animeEquals, SoundManager.buildWavBytes(SoundProfile.ANIME_SFX, SoundEffect.EQUALS))
    }
}
