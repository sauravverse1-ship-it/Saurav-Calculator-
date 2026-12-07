package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.CalculatorPreferences
import com.example.data.HapticIntensity

enum class HapticType {
    LIGHT,
    MEDIUM,
    CONFIRM,
    ERROR
}

class HapticEngine(context: Context) {
    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    @Volatile
    private var prefs: CalculatorPreferences = CalculatorPreferences()

    fun updatePreferences(newPrefs: CalculatorPreferences) {
        prefs = newPrefs
    }

    fun trigger(type: HapticType, intensityOverride: HapticIntensity? = null) {
        if (!prefs.hapticEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        val mult = (intensityOverride ?: prefs.hapticIntensity).amplitudeMultiplier

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                when (type) {
                    HapticType.LIGHT -> {
                        val amp = (72 * mult).toInt().coerceIn(20, 255)
                        vib.vibrate(VibrationEffect.createOneShot(10L, amp))
                    }
                    HapticType.MEDIUM -> {
                        val amp = (138 * mult).toInt().coerceIn(35, 255)
                        vib.vibrate(VibrationEffect.createOneShot(18L, amp))
                    }
                    HapticType.CONFIRM -> {
                        val amp1 = (175 * mult).toInt().coerceIn(45, 255)
                        val amp2 = (235 * mult).toInt().coerceIn(60, 255)
                        vib.vibrate(
                            VibrationEffect.createWaveform(
                                longArrayOf(0L, 16L, 28L, 26L),
                                intArrayOf(0, amp1, 0, amp2),
                                -1
                            )
                        )
                    }
                    HapticType.ERROR -> {
                        val amp = (210 * mult).toInt().coerceIn(55, 255)
                        vib.vibrate(
                            VibrationEffect.createWaveform(
                                longArrayOf(0L, 26L, 42L, 26L, 38L, 20L),
                                intArrayOf(0, amp, 0, amp, 0, (amp * 0.7f).toInt().coerceAtLeast(30)),
                                -1
                            )
                        )
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                when (type) {
                    HapticType.LIGHT -> vib.vibrate(10L)
                    HapticType.MEDIUM -> vib.vibrate(18L)
                    HapticType.CONFIRM -> vib.vibrate(longArrayOf(0L, 16L, 28L, 24L), -1)
                    HapticType.ERROR -> vib.vibrate(longArrayOf(0L, 25L, 40L, 25L), -1)
                }
            }
        }
    }
}
