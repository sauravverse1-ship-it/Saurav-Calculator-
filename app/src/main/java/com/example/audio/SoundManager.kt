package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.data.CalculatorPreferences
import com.example.data.SoundProfile
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundCategory {
    DIGITS,
    OPERATORS,
    UI,
    ALERTS
}

enum class SoundEffect(val category: SoundCategory) {
    DIGIT_TAP(SoundCategory.DIGITS),
    OPERATOR(SoundCategory.OPERATORS),
    EQUALS(SoundCategory.OPERATORS),
    CALC_COMPLETE(SoundCategory.OPERATORS),
    CLEAR_DELETE(SoundCategory.OPERATORS),
    ERROR(SoundCategory.ALERTS),
    TOGGLE_SWITCH(SoundCategory.UI),
    MODAL_OPEN(SoundCategory.UI),
    MODAL_CLOSE(SoundCategory.UI),
    NAVIGATION(SoundCategory.UI),
    COPY_CONFIRM(SoundCategory.ALERTS),
    THEME_SWITCH(SoundCategory.UI),
    HISTORY_TAP(SoundCategory.UI),
    MEMORY_ACTION(SoundCategory.OPERATORS)
}

/**
 * High-performance, low-latency SoundManager powered by Android's SoundPool API.
 *
 * Synthesizes studio-grade 16-bit 44.1 kHz PCM WAV assets per SoundProfile
 * (Futuristic, Mechanical, Soft, Minimal) into app cache storage, preloads them
 * into SoundPool on a background executor, and supports real-time pitch shifting
 * and anti-overlap throttling without blocking the UI thread or autoplaying on launch.
 */
class SoundManager(context: Context) {

    companion object {
        private const val SAMPLE_RATE = 44100
        private const val MAX_STREAMS = 8
        private const val MIN_GAP_MS = 22L
        private const val CACHE_DIR_NAME = "aether_soundpool_v4"

        internal fun buildWavBytes(profile: SoundProfile, effect: SoundEffect): ByteArray =
            encodeWavBytes(synthesize(profile, effect))

        private fun encodeWavBytes(pcm: ShortArray): ByteArray {
            val dataSize = pcm.size * 2
            val byteRate = SAMPLE_RATE * 2
            val out = ByteArrayOutputStream(44 + dataSize)

            fun writeString(s: String) {
                s.forEach { out.write(it.code) }
            }
            fun writeIntLE(v: Int) {
                out.write(v and 0xFF)
                out.write((v shr 8) and 0xFF)
                out.write((v shr 16) and 0xFF)
                out.write((v shr 24) and 0xFF)
            }
            fun writeShortLE(v: Int) {
                out.write(v and 0xFF)
                out.write((v shr 8) and 0xFF)
            }

            // Standard RIFF/WAVE PCM 16-bit mono header
            writeString("RIFF")
            writeIntLE(36 + dataSize)
            writeString("WAVE")
            writeString("fmt ")
            writeIntLE(16)            // PCM chunk size
            writeShortLE(1)           // PCM format = 1
            writeShortLE(1)           // Mono channels = 1
            writeIntLE(SAMPLE_RATE)   // Sample rate
            writeIntLE(byteRate)      // Byte rate
            writeShortLE(2)           // Block align
            writeShortLE(16)          // Bits per sample
            writeString("data")
            writeIntLE(dataSize)

            for (sample in pcm) {
                val s = sample.toInt()
                out.write(s and 0xFF)
                out.write((s shr 8) and 0xFF)
            }
            return out.toByteArray()
        }

        // --- DSP WAVEFORM SYNTHESIS (Normalized for clear, crisp SoundPool playback) ---

        private fun synthesize(profile: SoundProfile, effect: SoundEffect): ShortArray {
            return when (effect) {
                SoundEffect.DIGIT_TAP -> when (profile) {
                    SoundProfile.ANIME_SFX -> synthChime(
                        durationMs = 74,
                        freqs = doubleArrayOf(920.0, 1840.0, 2760.0),
                        amps = doubleArrayOf(0.56, 0.30, 0.14),
                        decay = 36.0,
                        clickNoise = 0.22
                    )
                    SoundProfile.FUTURISTIC -> synthChime(
                        durationMs = 80,
                        freqs = doubleArrayOf(680.0, 1360.0, 2040.0),
                        amps = doubleArrayOf(0.58, 0.28, 0.10),
                        decay = 30.0,
                        clickNoise = 0.14
                    )
                    SoundProfile.MECHANICAL -> synthMechanicalClick(
                        durationMs = 56,
                        clickFreq = 2650.0,
                        thockFreq = 215.0,
                        snap = 0.85
                    )
                    SoundProfile.SOFT -> synthChime(
                        durationMs = 92,
                        freqs = doubleArrayOf(440.0, 880.0),
                        amps = doubleArrayOf(0.72, 0.18),
                        decay = 24.0,
                        clickNoise = 0.0
                    )
                    SoundProfile.MINIMAL -> synthChime(
                        durationMs = 36,
                        freqs = doubleArrayOf(1120.0, 2240.0),
                        amps = doubleArrayOf(0.68, 0.18),
                        decay = 72.0,
                        clickNoise = 0.18
                    )
                }

                SoundEffect.OPERATOR -> when (profile) {
                    SoundProfile.ANIME_SFX -> synthSweep(
                        durationMs = 96,
                        startFreq = 1480.0,
                        endFreq = 620.0,
                        decay = 28.0,
                        gain = 0.82,
                        noiseAmt = 0.28
                    )
                    SoundProfile.FUTURISTIC -> synthChime(
                        durationMs = 105,
                        freqs = doubleArrayOf(523.25, 783.99, 1567.98),
                        amps = doubleArrayOf(0.46, 0.36, 0.15),
                        decay = 24.0,
                        clickNoise = 0.08
                    )
                    SoundProfile.MECHANICAL -> synthMechanicalClick(
                        durationMs = 68,
                        clickFreq = 2150.0,
                        thockFreq = 165.0,
                        snap = 0.92
                    )
                    SoundProfile.SOFT -> synthChime(
                        durationMs = 115,
                        freqs = doubleArrayOf(349.23, 523.25),
                        amps = doubleArrayOf(0.60, 0.30),
                        decay = 20.0,
                        clickNoise = 0.0
                    )
                    SoundProfile.MINIMAL -> synthChime(
                        durationMs = 44,
                        freqs = doubleArrayOf(860.0, 1290.0),
                        amps = doubleArrayOf(0.60, 0.25),
                        decay = 58.0,
                        clickNoise = 0.14
                    )
                }

                SoundEffect.EQUALS -> when (profile) {
                    SoundProfile.ANIME_SFX -> synthAnimeUltimateImpact()
                    SoundProfile.FUTURISTIC -> synthChordArpeggio(
                        durationMs = 260,
                        notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50),
                        staggerMs = 24,
                        decay = 13.0,
                        gain = 0.88
                    )
                    SoundProfile.MECHANICAL -> synthLayeredEqualsMechanical()
                    SoundProfile.SOFT -> synthChordArpeggio(
                        durationMs = 260,
                        notes = doubleArrayOf(392.00, 493.88, 587.33, 783.99),
                        staggerMs = 28,
                        decay = 12.0,
                        gain = 0.85
                    )
                    SoundProfile.MINIMAL -> synthChordArpeggio(
                        durationMs = 125,
                        notes = doubleArrayOf(700.0, 1050.0),
                        staggerMs = 18,
                        decay = 28.0,
                        gain = 0.78
                    )
                }

                SoundEffect.CALC_COMPLETE -> synthChordArpeggio(
                    durationMs = 190,
                    notes = doubleArrayOf(1046.5, 1318.5),
                    staggerMs = 28,
                    decay = 16.0,
                    gain = 0.68
                )

                SoundEffect.CLEAR_DELETE -> when (profile) {
                    SoundProfile.ANIME_SFX -> synthSweep(115, 2200.0, 320.0, 26.0, 0.84, noiseAmt = 0.36)
                    SoundProfile.MECHANICAL -> synthSweep(72, 1650.0, 300.0, 36.0, 0.78, noiseAmt = 0.30)
                    SoundProfile.MINIMAL -> synthSweep(44, 960.0, 420.0, 56.0, 0.72, noiseAmt = 0.10)
                    else -> synthSweep(100, 680.0, 240.0, 24.0, 0.76, noiseAmt = 0.08)
                }

                SoundEffect.ERROR -> synthDoublePulse(
                    durationMs = 210,
                    freq1 = 210.0,
                    freq2 = 168.0,
                    gapMs = 82
                )

                SoundEffect.TOGGLE_SWITCH -> when (profile) {
                    SoundProfile.ANIME_SFX -> synthSweep(62, 740.0, 1480.0, 40.0, 0.78, noiseAmt = 0.14)
                    SoundProfile.MECHANICAL -> synthMechanicalClick(48, 2900.0, 260.0, 0.78)
                    SoundProfile.MINIMAL -> synthChime(32, doubleArrayOf(1320.0), doubleArrayOf(0.68), 75.0, 0.12)
                    else -> synthSweep(56, 540.0, 1020.0, 44.0, 0.72, noiseAmt = 0.10)
                }

                SoundEffect.MODAL_OPEN -> synthSweep(145, 320.0, 760.0, 16.0, 0.68, noiseAmt = 0.03)

                SoundEffect.MODAL_CLOSE -> synthSweep(120, 660.0, 260.0, 20.0, 0.66, noiseAmt = 0.03)

                SoundEffect.NAVIGATION -> when (profile) {
                    SoundProfile.ANIME_SFX -> synthChime(
                        durationMs = 58,
                        freqs = doubleArrayOf(1046.5, 1567.98),
                        amps = doubleArrayOf(0.58, 0.28),
                        decay = 46.0,
                        clickNoise = 0.14
                    )
                    SoundProfile.MECHANICAL -> synthMechanicalClick(42, 2400.0, 220.0, 0.75)
                    SoundProfile.MINIMAL -> synthChime(32, doubleArrayOf(980.0), doubleArrayOf(0.65), 70.0, 0.10)
                    else -> synthChime(
                        durationMs = 54,
                        freqs = doubleArrayOf(880.0, 1320.0),
                        amps = doubleArrayOf(0.55, 0.25),
                        decay = 52.0,
                        clickNoise = 0.08
                    )
                }

                SoundEffect.COPY_CONFIRM -> synthChordArpeggio(
                    durationMs = 185,
                    notes = doubleArrayOf(880.0, 1318.51),
                    staggerMs = 44,
                    decay = 20.0,
                    gain = 0.82
                )

                SoundEffect.THEME_SWITCH -> synthChordArpeggio(
                    durationMs = 270,
                    notes = doubleArrayOf(440.0, 554.37, 659.25, 880.0),
                    staggerMs = 34,
                    decay = 13.0,
                    gain = 0.82
                )

                SoundEffect.HISTORY_TAP -> synthChime(
                    durationMs = 86,
                    freqs = doubleArrayOf(587.33, 1174.66),
                    amps = doubleArrayOf(0.62, 0.26),
                    decay = 28.0,
                    clickNoise = 0.06
                )

                SoundEffect.MEMORY_ACTION -> synthChordArpeggio(
                    durationMs = 145,
                    notes = doubleArrayOf(740.0, 1108.73),
                    staggerMs = 26,
                    decay = 24.0,
                    gain = 0.78
                )
            }
        }

        private fun synthChime(
            durationMs: Int,
            freqs: DoubleArray,
            amps: DoubleArray,
            decay: Double,
            clickNoise: Double
        ): ShortArray {
            val count = (SAMPLE_RATE * durationMs) / 1000
            val out = ShortArray(count)
            val rng = Random(42)
            val attackSamples = (SAMPLE_RATE * 0.002).toInt().coerceAtLeast(1)

            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val env = attack * exp(-decay * t)
                var sample = 0.0
                for (k in freqs.indices) {
                    sample += sin(2.0 * PI * freqs[k] * t) * amps[k]
                }
                if (clickNoise > 0.0 && t < 0.006) {
                    sample += (rng.nextDouble() * 2.0 - 1.0) * clickNoise * exp(-400.0 * t)
                }
                val fadeOut = if (i > count - 120) (count - i) / 120.0 else 1.0
                val clamped = (sample * env * fadeOut).coerceIn(-0.95, 0.95)
                out[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
            }
            return out
        }

        private fun synthMechanicalClick(
            durationMs: Int,
            clickFreq: Double,
            thockFreq: Double,
            snap: Double
        ): ShortArray {
            val count = (SAMPLE_RATE * durationMs) / 1000
            val out = ShortArray(count)
            val rng = Random(1337)
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val transientClick = sin(2.0 * PI * clickFreq * t) * exp(-310.0 * t) * snap * 0.75
                val noiseBurst = (rng.nextDouble() * 2.0 - 1.0) * exp(-460.0 * t) * (snap * 0.52)
                val thock = sin(2.0 * PI * thockFreq * t * (1.0 - t * 6.0).coerceAtLeast(0.4)) * exp(-68.0 * t) * 0.78
                val fadeOut = if (i > count - 80) (count - i) / 80.0 else 1.0
                val s = (transientClick + noiseBurst + thock) * fadeOut
                out[i] = (s.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
            }
            return out
        }

        private fun synthLayeredEqualsMechanical(): ShortArray {
            val count = (SAMPLE_RATE * 155) / 1000
            val out = ShortArray(count)
            val rng = Random(99)
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val click = sin(2.0 * PI * 2400.0 * t) * exp(-260.0 * t) * 0.65 +
                    (rng.nextDouble() * 2.0 - 1.0) * exp(-420.0 * t) * 0.30
                val bassThock = sin(2.0 * PI * 145.0 * t) * exp(-36.0 * t) * 0.72
                val chime = (sin(2.0 * PI * 523.25 * t) * 0.30 + sin(2.0 * PI * 783.99 * t) * 0.22) * exp(-18.0 * t)
                val fadeOut = if (i > count - 120) (count - i) / 120.0 else 1.0
                val s = (click + bassThock + chime) * fadeOut
                out[i] = (s.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
            }
            return out
        }

        /** Layered anime ultimate impact: kinetic sub-bass drop + katana steel transient + crystalline RPG chord */
        private fun synthAnimeUltimateImpact(): ShortArray {
            val count = (SAMPLE_RATE * 290) / 1000
            val out = ShortArray(count)
            val rng = Random(2025)
            var subPhase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val subFreq = 165.0 * exp(-12.0 * t) + 52.0
                subPhase += 2.0 * PI * subFreq / SAMPLE_RATE
                val subSlam = sin(subPhase) * exp(-14.0 * t) * 0.56
                val bladeSlash = (sin(2.0 * PI * 2950.0 * t) * 0.28 +
                    (rng.nextDouble() * 2.0 - 1.0) * 0.36) * exp(-95.0 * t)
                val shimmer = (sin(2.0 * PI * 587.33 * t) * 0.24 +
                    sin(2.0 * PI * 880.0 * t) * 0.22 +
                    sin(2.0 * PI * 1174.66 * t) * 0.18 +
                    sin(2.0 * PI * 1760.0 * t) * 0.12) * exp(-10.5 * t)
                val fadeOut = if (i > count - 180) (count - i) / 180.0 else 1.0
                val s = ((subSlam + bladeSlash + shimmer) * fadeOut).coerceIn(-0.95, 0.95)
                out[i] = (s * Short.MAX_VALUE).toInt().toShort()
            }
            return out
        }

        private fun synthChordArpeggio(
            durationMs: Int,
            notes: DoubleArray,
            staggerMs: Int,
            decay: Double,
            gain: Double
        ): ShortArray {
            val count = (SAMPLE_RATE * durationMs) / 1000
            val out = ShortArray(count)
            val norm = 1.0 / notes.size.coerceAtLeast(1)

            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                var sum = 0.0
                for (n in notes.indices) {
                    val startT = (n * staggerMs) / 1000.0
                    if (t >= startT) {
                        val lt = t - startT
                        val attack = (lt / 0.003).coerceIn(0.0, 1.0)
                        val env = attack * exp(-decay * lt)
                        sum += (sin(2.0 * PI * notes[n] * lt) * 0.8 +
                            sin(2.0 * PI * notes[n] * 2.0 * lt) * 0.2) * env * norm
                    }
                }
                val fadeOut = if (i > count - 160) (count - i) / 160.0 else 1.0
                val s = (sum * gain * fadeOut).coerceIn(-0.95, 0.95)
                out[i] = (s * Short.MAX_VALUE).toInt().toShort()
            }
            return out
        }

        private fun synthSweep(
            durationMs: Int,
            startFreq: Double,
            endFreq: Double,
            decay: Double,
            gain: Double,
            noiseAmt: Double
        ): ShortArray {
            val count = (SAMPLE_RATE * durationMs) / 1000
            val out = ShortArray(count)
            val rng = Random(77)
            var phase = 0.0
            for (i in 0 until count) {
                val progress = i.toDouble() / count.coerceAtLeast(1)
                val t = i.toDouble() / SAMPLE_RATE
                val freq = startFreq + (endFreq - startFreq) * progress
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val window = 0.5 * (1.0 - cos(2.0 * PI * progress))
                val env = exp(-decay * t * 0.45) * (0.40 + 0.60 * window)
                val noise = if (noiseAmt > 0.0) (rng.nextDouble() * 2.0 - 1.0) * noiseAmt * exp(-60.0 * t) else 0.0
                val s = ((sin(phase) * 0.85 + sin(phase * 2.0) * 0.15) * env * gain + noise)
                    .coerceIn(-0.95, 0.95)
                out[i] = (s * Short.MAX_VALUE).toInt().toShort()
            }
            return out
        }

        private fun synthDoublePulse(
            durationMs: Int,
            freq1: Double,
            freq2: Double,
            gapMs: Int
        ): ShortArray {
            val count = (SAMPLE_RATE * durationMs) / 1000
            val out = ShortArray(count)
            val secondStart = gapMs / 1000.0
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val p1 = if (t < secondStart) {
                    (sin(2.0 * PI * freq1 * t) + 0.35 * sin(2.0 * PI * freq1 * 1.45 * t)) * exp(-30.0 * t) * 0.72
                } else 0.0
                val p2 = if (t >= secondStart) {
                    val lt = t - secondStart
                    (sin(2.0 * PI * freq2 * lt) + 0.35 * sin(2.0 * PI * freq2 * 1.42 * lt)) * exp(-25.0 * lt) * 0.78
                } else 0.0
                val fadeOut = if (i > count - 120) (count - i) / 120.0 else 1.0
                val s = ((p1 + p2) * fadeOut).coerceIn(-0.95, 0.95)
                out[i] = (s * Short.MAX_VALUE).toInt().toShort()
            }
            return out
        }
    }

    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
    private val preloadExecutor = Executors.newSingleThreadExecutor()
    private val playbackExecutor = Executors.newSingleThreadExecutor()

    private val soundPool: SoundPool? = runCatching {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        SoundPool.Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(attrs)
            .build()
    }.getOrNull()

    private val sampleIdByKey = ConcurrentHashMap<String, Int>()
    private val loadedSampleIds = ConcurrentHashMap<Int, Boolean>()
    private val pendingPlayBySampleId = ConcurrentHashMap<Int, Pair<Float, Float>>()
    private val lastPlayedMs = ConcurrentHashMap<SoundEffect, AtomicLong>()
    private val preloadedProfiles = ConcurrentHashMap<SoundProfile, Boolean>()
    private val released = AtomicBoolean(false)

    @Volatile
    private var currentPrefs: CalculatorPreferences = CalculatorPreferences()

    init {
        soundPool?.setOnLoadCompleteListener { pool, sampleId, status ->
            if (status == 0 && !released.get()) {
                loadedSampleIds[sampleId] = true
                val pending = pendingPlayBySampleId.remove(sampleId)
                if (pending != null) {
                    val (vol, rate) = pending
                    runCatching { pool.play(sampleId, vol, vol, 1, 0, rate) }
                }
            }
        }
        // Preload default anime profile immediately, then warm remaining profiles in background
        preloadProfileAsync(SoundProfile.ANIME_SFX)
        SoundProfile.entries.filter { it != SoundProfile.ANIME_SFX }.forEach { profile ->
            preloadProfileAsync(profile)
        }
    }

    fun updatePreferences(prefs: CalculatorPreferences) {
        val prevProfile = currentPrefs.soundProfile
        currentPrefs = prefs
        if (prefs.soundProfile != prevProfile) {
            preloadProfileAsync(prefs.soundProfile)
        }
    }

    fun preloadProfileAsync(profile: SoundProfile) {
        if (released.get() || preloadedProfiles.putIfAbsent(profile, true) != null) return
        preloadExecutor.execute {
            if (released.get()) return@execute
            SoundEffect.entries.forEach { effect ->
                if (released.get()) return@execute
                ensureSoundId(profile, effect)
            }
        }
    }

    fun play(effect: SoundEffect, pitchVariant: Int = 0, profileOverride: SoundProfile? = null) {
        if (released.get()) return
        val prefs = currentPrefs
        if (!prefs.soundEnabled || prefs.soundVolume <= 0.01f) return

        val categoryEnabled = when (effect.category) {
            SoundCategory.DIGITS -> prefs.soundDigits
            SoundCategory.OPERATORS -> prefs.soundOperators
            SoundCategory.UI -> prefs.soundUi
            SoundCategory.ALERTS -> prefs.soundAlerts
        }
        if (!categoryEnabled) return

        val now = System.currentTimeMillis()
        val last = lastPlayedMs.getOrPut(effect) { AtomicLong(0L) }
        val prev = last.get()
        if (now - prev < MIN_GAP_MS && effect != SoundEffect.CALC_COMPLETE) return
        last.set(now)

        val profile = profileOverride ?: prefs.soundProfile
        val volume = prefs.soundVolume.coerceIn(0f, 1f)
        val rate = computePlaybackRate(effect, pitchVariant)
        val key = soundKey(profile, effect)
        val existingId = sampleIdByKey[key]
        val pool = soundPool ?: return

        if (existingId != null) {
            playOrQueueLoaded(pool, existingId, volume, rate)
        } else {
            playbackExecutor.execute {
                if (released.get()) return@execute
                val id = ensureSoundId(profile, effect) ?: return@execute
                playOrQueueLoaded(pool, id, volume, rate)
            }
        }
    }

    private fun playOrQueueLoaded(pool: SoundPool, sampleId: Int, volume: Float, rate: Float) {
        if (loadedSampleIds[sampleId] == true) {
            runCatching { pool.play(sampleId, volume, volume, 1, 0, rate) }
        } else {
            pendingPlayBySampleId[sampleId] = volume to rate
            // Re-check to eliminate race if onLoadCompleteListener fired right before map insertion
            if (loadedSampleIds[sampleId] == true) {
                pendingPlayBySampleId.remove(sampleId)?.let { (v, r) ->
                    runCatching { pool.play(sampleId, v, v, 1, 0, r) }
                }
            }
        }
    }

    fun release() {
        if (released.compareAndSet(false, true)) {
            pendingPlayBySampleId.clear()
            loadedSampleIds.clear()
            sampleIdByKey.clear()
            runCatching { soundPool?.release() }
            playbackExecutor.shutdownNow()
            preloadExecutor.shutdownNow()
        }
    }

    private fun soundKey(profile: SoundProfile, effect: SoundEffect): String =
        "${profile.name}_${effect.name}"

    private fun computePlaybackRate(effect: SoundEffect, pitchVariant: Int): Float {
        if (effect != SoundEffect.DIGIT_TAP) return 1.0f
        val steps = floatArrayOf(0.92f, 0.96f, 1.00f, 1.04f, 1.08f, 1.12f, 1.16f, 1.20f, 1.25f, 1.30f)
        return steps[pitchVariant.coerceIn(0, steps.lastIndex)]
    }

    private fun ensureSoundId(profile: SoundProfile, effect: SoundEffect): Int? {
        val pool = soundPool ?: return null
        val key = soundKey(profile, effect)
        sampleIdByKey[key]?.let { return it }

        val wavFile = File(cacheDir, "${key.lowercase()}.wav")
        if (!wavFile.exists() || wavFile.length() <= 44L) {
            val pcm = synthesize(profile, effect)
            writeWavFile(wavFile, pcm)
        }

        // Double-check after synthesis in case another executor already loaded this key
        sampleIdByKey[key]?.let { return it }
        val loadedId = runCatching { pool.load(wavFile.absolutePath, 1) }.getOrNull() ?: return null
        if (loadedId <= 0) return null
        val previous = sampleIdByKey.putIfAbsent(key, loadedId)
        return previous ?: loadedId
    }

    internal fun buildWavBytesForTest(profile: SoundProfile, effect: SoundEffect): ByteArray =
        buildWavBytes(profile, effect)

    private fun writeWavFile(target: File, pcm: ShortArray) {
        val bytes = encodeWavBytes(pcm)
        val tmp = File(target.parentFile, "${target.name}.tmp")
        runCatching {
            FileOutputStream(tmp).use { fos ->
                fos.write(bytes)
                fos.flush()
            }
            if (!tmp.renameTo(target)) {
                FileOutputStream(target).use { fos ->
                    fos.write(bytes)
                    fos.flush()
                }
                tmp.delete()
            }
        }
    }

}
