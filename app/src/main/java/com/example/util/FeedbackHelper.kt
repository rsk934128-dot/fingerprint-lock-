package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.HapticPattern
import com.example.model.ScanSoundPreset

class FeedbackHelper(private val context: Context) {

    private val vibrator: Vibrator? = run {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun playTone(tone: Int, durationMs: Int, volume: Float = 0.55f) {
        val scaledVol = (volume.coerceIn(0.05f, 1.0f) * 100f).toInt().coerceIn(5, 100)
        runCatching {
            val tg = ToneGenerator(AudioManager.STREAM_SYSTEM, scaledVol)
            tg.startTone(tone, durationMs)
            Handler(Looper.getMainLooper()).postDelayed({
                runCatching { tg.release() }
            }, durationMs.toLong() + 120L)
        }
    }

    private fun pulseToneForPreset(preset: ScanSoundPreset): Pair<Int, Int> = when (preset) {
        ScanSoundPreset.SCIFI -> ToneGenerator.TONE_PROP_ACK to 48
        ScanSoundPreset.GLASS -> ToneGenerator.TONE_PROP_BEEP to 36
        ScanSoundPreset.PULSE -> ToneGenerator.TONE_SUP_PIP to 55
    }

    private fun successToneForPreset(preset: ScanSoundPreset): Pair<Int, Int> = when (preset) {
        ScanSoundPreset.SCIFI -> ToneGenerator.TONE_PROP_BEEP2 to 135
        ScanSoundPreset.GLASS -> ToneGenerator.TONE_PROP_ACK to 95
        ScanSoundPreset.PULSE -> ToneGenerator.TONE_CDMA_CONFIRM to 150
    }

    private fun vibrateOneShot(durationMs: Long, baseAmplitude: Int, strength: Float = 0.72f) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val amp = (baseAmplitude * strengthClamp(strength)).toInt().coerceIn(20, 255)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amp))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }

    fun cancelVibration() {
        runCatching { vibrator?.cancel() }
    }

    fun playHapticPattern(
        pattern: HapticPattern,
        strength: Float = 0.72f,
        customPulses: Int = 3,
        customDurationMs: Int = 40,
        customGapMs: Int = 70
    ) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val (timings, amplitudes) = buildPatternWaveform(
            pattern = pattern,
            strength = strength,
            customPulses = customPulses,
            customDurationMs = customDurationMs,
            customGapMs = customGapMs
        )
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(timings, -1)
            }
        }
    }

    fun onTapKey(vibration: Boolean, sound: Boolean, vibrationStrength: Float = 0.72f, soundVolume: Float = 0.55f) {
        if (vibration) vibrateOneShot(18L, 120, vibrationStrength)
        if (sound) playTone(ToneGenerator.TONE_PROP_BEEP, 28, soundVolume)
    }

    fun onComboTap(
        vibration: Boolean,
        sound: Boolean,
        vibrationStrength: Float = 0.72f,
        soundVolume: Float = 0.55f,
        preset: ScanSoundPreset = ScanSoundPreset.SCIFI
    ) {
        if (vibration) vibrateOneShot(22L, 175, vibrationStrength)
        if (sound) {
            val (t, d) = pulseToneForPreset(preset)
            playTone(t, d, soundVolume)
        }
    }

    fun onScanPulse(
        vibration: Boolean,
        sound: Boolean,
        vibrationStrength: Float = 0.72f,
        soundVolume: Float = 0.55f,
        preset: ScanSoundPreset = ScanSoundPreset.SCIFI,
        hapticPattern: HapticPattern = HapticPattern.ULTRASONIC,
        customPulses: Int = 3,
        customDurationMs: Int = 40,
        customGapMs: Int = 70
    ) {
        if (vibration) {
            playHapticPattern(hapticPattern, vibrationStrength, customPulses, customDurationMs, customGapMs)
        }
        if (sound) {
            val (t, d) = pulseToneForPreset(preset)
            playTone(t, d, soundVolume)
        }
    }

    fun onSimStageTick(
        vibration: Boolean,
        sound: Boolean,
        vibrationStrength: Float = 0.72f,
        soundVolume: Float = 0.55f,
        preset: ScanSoundPreset = ScanSoundPreset.SCIFI,
        stageIndex: Int = 1
    ) {
        if (vibration) {
            val dur = (16L + stageIndex * 6L).coerceAtMost(36L)
            val baseAmp = (115 + stageIndex * 32).coerceAtMost(230)
            vibrateOneShot(dur, baseAmp, vibrationStrength)
        }
        if (sound) {
            val tone = when (preset) {
                ScanSoundPreset.SCIFI -> ToneGenerator.TONE_PROP_BEEP
                ScanSoundPreset.GLASS -> ToneGenerator.TONE_SUP_PIP
                ScanSoundPreset.PULSE -> ToneGenerator.TONE_PROP_ACK
            }
            playTone(tone, 24 + stageIndex * 6, (soundVolume * 0.75f).coerceAtLeast(0.1f))
        }
    }

    fun onPreviewTune(
        vibration: Boolean,
        sound: Boolean,
        vibrationStrength: Float,
        soundVolume: Float,
        preset: ScanSoundPreset = ScanSoundPreset.SCIFI,
        hapticPattern: HapticPattern = HapticPattern.ULTRASONIC,
        customPulses: Int = 3,
        customDurationMs: Int = 40,
        customGapMs: Int = 70
    ) {
        if (vibration) {
            playHapticPattern(hapticPattern, vibrationStrength, customPulses, customDurationMs, customGapMs)
        }
        if (sound) {
            val (t, d) = successToneForPreset(preset)
            playTone(t, d, soundVolume)
        }
    }

    fun onScanSuccess(
        vibration: Boolean,
        sound: Boolean,
        vibrationStrength: Float = 0.72f,
        soundVolume: Float = 0.55f,
        preset: ScanSoundPreset = ScanSoundPreset.SCIFI
    ) {
        if (vibration) {
            val v = vibrator
            if (v?.hasVibrator() == true) {
                val a1 = (160 * strengthClamp(vibrationStrength)).toInt().coerceIn(25, 255)
                val a2 = (255 * strengthClamp(vibrationStrength)).toInt().coerceIn(40, 255)
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        v.vibrate(
                            VibrationEffect.createWaveform(
                                longArrayOf(0, 35, 45, 75),
                                intArrayOf(0, a1, 0, a2),
                                -1
                            )
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        v.vibrate(90L)
                    }
                }
            }
        }
        if (sound) {
            val (t, d) = successToneForPreset(preset)
            playTone(t, d, soundVolume)
        }
    }

    fun onScanError(vibration: Boolean, sound: Boolean, vibrationStrength: Float = 0.72f, soundVolume: Float = 0.55f) {
        if (vibration) {
            val v = vibrator
            if (v?.hasVibrator() == true) {
                val a = (240 * strengthClamp(vibrationStrength)).toInt().coerceIn(40, 255)
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        v.vibrate(
                            VibrationEffect.createWaveform(
                                longArrayOf(0, 65, 55, 65),
                                intArrayOf(0, a, 0, a),
                                -1
                            )
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        v.vibrate(180L)
                    }
                }
            }
        }
        if (sound) playTone(ToneGenerator.TONE_SUP_ERROR, 140, soundVolume)
    }

    companion object {
        private fun strengthClamp(value: Float): Float = value.coerceIn(0.2f, 1.0f)

        /**
         * Shared waveform definition for both real VibrationEffect playback and the UI visualizer.
         */
        fun buildPatternWaveform(
            pattern: HapticPattern,
            strength: Float = 0.72f,
            customPulses: Int = 3,
            customDurationMs: Int = 40,
            customGapMs: Int = 70
        ): Pair<LongArray, IntArray> {
            val s = strengthClamp(strength)
            fun amp(base: Int): Int = (base * s).toInt().coerceIn(20, 255)

            return when (pattern) {
                HapticPattern.ULTRASONIC -> {
                    longArrayOf(0, 18, 28, 18) to intArrayOf(0, amp(185), 0, amp(220))
                }
                HapticPattern.HEARTBEAT -> {
                    longArrayOf(0, 42, 68, 72) to intArrayOf(0, amp(155), 0, amp(250))
                }
                HapticPattern.RAMP_UP -> {
                    longArrayOf(0, 28, 30, 34, 30, 46) to intArrayOf(0, amp(85), 0, amp(165), 0, amp(255))
                }
                HapticPattern.RIPPLE -> {
                    longArrayOf(0, 32, 42, 26, 42, 18) to intArrayOf(0, amp(245), 0, amp(155), 0, amp(90))
                }
                HapticPattern.TACTILE_CLICK -> {
                    longArrayOf(0, 16) to intArrayOf(0, amp(255))
                }
                HapticPattern.CUSTOM_PULSE -> {
                    val pulses = customPulses.coerceIn(1, 4)
                    val dur = customDurationMs.coerceIn(20, 120).toLong()
                    val gap = customGapMs.coerceIn(30, 180).toLong()
                    val timings = mutableListOf(0L)
                    val amps = mutableListOf(0)
                    for (i in 0 until pulses) {
                        timings.add(dur)
                        amps.add(amp((180 + (i * 22)).coerceAtMost(255)))
                        if (i < pulses - 1) {
                            timings.add(gap)
                            amps.add(0)
                        }
                    }
                    timings.toLongArray() to amps.toIntArray()
                }
            }
        }

        /**
         * Returns normalized bar heights (0f..1f) representing the active haptic waveform for UI preview.
         */
        fun previewBarsForPattern(
            pattern: HapticPattern,
            strength: Float = 0.72f,
            customPulses: Int = 3,
            customDurationMs: Int = 40,
            customGapMs: Int = 70
        ): List<Float> {
            val (timings, amplitudes) = buildPatternWaveform(pattern, strength, customPulses, customDurationMs, customGapMs)
            val totalMs = timings.sum().coerceAtLeast(1L).toFloat()
            val barCount = 24
            return List(barCount) { idx ->
                val sampleTime = ((idx + 0.5f) / barCount.toFloat()) * totalMs
                var cursor = 0f
                var foundAmp = 0f
                for (i in timings.indices) {
                    val segEnd = cursor + timings[i].toFloat()
                    if (sampleTime <= segEnd) {
                        foundAmp = amplitudes[i] / 255f
                        break
                    }
                    cursor = segEnd
                }
                foundAmp.coerceIn(0f, 1f)
            }
        }
    }
}

