package com.zunvora.app.ui

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object ZunvoraSoundEngine {
    @Volatile
    var soundEnabled: Boolean = true

    fun tap() = playTone(freqHz = 540.0, durationMs = 28, volume = 0.22)
    fun move() = playTone(freqHz = 420.0, durationMs = 24, volume = 0.18)
    fun score() = playTone(freqHz = 760.0, durationMs = 70, volume = 0.28)
    fun win() {
        if (!soundEnabled) return
        thread(isDaemon = true) {
            playToneBlocking(523.25, 70, 0.26)
            playToneBlocking(659.25, 70, 0.26)
            playToneBlocking(783.99, 120, 0.30)
        }
    }

    fun lose() {
        if (!soundEnabled) return
        thread(isDaemon = true) {
            playToneBlocking(340.0, 90, 0.25)
            playToneBlocking(240.0, 140, 0.28)
        }
    }

    fun note(freqHz: Double, durationMs: Int = 180) = playTone(freqHz, durationMs, 0.28)

    private fun playTone(freqHz: Double, durationMs: Int, volume: Double) {
        if (!soundEnabled) return
        thread(isDaemon = true) {
            playToneBlocking(freqHz, durationMs, volume)
        }
    }

    private fun playToneBlocking(freqHz: Double, durationMs: Int, volume: Double) {
        runCatching {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            if (count <= 0) return
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-5.0 * i / count)
                val v = sin(2.0 * PI * freqHz * t) * env * volume
                samples[i] = (v * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 15L)
            track.stop()
            track.release()
        }
    }
}

@Immutable
data class ZunvoraFeedbackController(
    val soundEnabled: Boolean,
    val vibrationEnabled: Boolean,
    private val haptics: HapticFeedback?
) {
    fun tap() {
        if (soundEnabled) ZunvoraSoundEngine.tap()
        if (vibrationEnabled) haptics?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun action() {
        if (soundEnabled) ZunvoraSoundEngine.move()
        if (vibrationEnabled) haptics?.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun score() {
        if (soundEnabled) ZunvoraSoundEngine.score()
        if (vibrationEnabled) haptics?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun win() {
        if (soundEnabled) ZunvoraSoundEngine.win()
        if (vibrationEnabled) haptics?.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun lose() {
        if (soundEnabled) ZunvoraSoundEngine.lose()
        if (vibrationEnabled) haptics?.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun tone(freqHz: Double) {
        if (soundEnabled) ZunvoraSoundEngine.note(freqHz, 190)
        if (vibrationEnabled) haptics?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
}

val LocalZunvoraFeedback = staticCompositionLocalOf {
    ZunvoraFeedbackController(soundEnabled = true, vibrationEnabled = true, haptics = null)
}

@Composable
fun rememberZunvoraFeedback(soundEnabled: Boolean, vibrationEnabled: Boolean): ZunvoraFeedbackController {
    val haptics = LocalHapticFeedback.current
    ZunvoraSoundEngine.soundEnabled = soundEnabled
    return ZunvoraFeedbackController(
        soundEnabled = soundEnabled,
        vibrationEnabled = vibrationEnabled,
        haptics = haptics
    )
}
