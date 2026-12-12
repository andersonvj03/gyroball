package com.andersonvj.gyroball.platform

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.SystemClock
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Soft sound effects synthesised at start-up: no audio files in the APK. */
class SoundFx {
    var enabled = true

    private val tickPool = Array(3) { track(tickPcm()) }
    private var tickIndex = 0
    private var lastTickAt = 0L
    private val fallTrack = track(fallPcm())
    private val winTrack = track(winPcm())
    private val beepTrack = track(tone(660.0, 0.09, 0.35))
    private val goTrack = track(tone(990.0, 0.16, 0.4))

    /** Wall hit; [strength] 0..1. Throttled to one every [MIN_TICK_GAP_MS]. */
    fun bump(strength: Float) {
        val now = SystemClock.uptimeMillis()
        if (now - lastTickAt < MIN_TICK_GAP_MS) return
        lastTickAt = now
        val t = tickPool[tickIndex]
        tickIndex = (tickIndex + 1) % tickPool.size
        play(t, 0.15f + 0.85f * strength.coerceIn(0f, 1f))
    }

    fun fall() = play(fallTrack, 0.8f)
    fun win() = play(winTrack, 0.9f)
    fun countdown() = play(beepTrack, 0.7f)
    fun go() = play(goTrack, 0.8f)

    fun release() {
        (tickPool.toList() + listOf(fallTrack, winTrack, beepTrack, goTrack)).forEach { it?.release() }
    }

    private fun play(track: AudioTrack?, volume: Float) {
        if (!enabled || track == null) return
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
            track.reloadStaticData()
            track.setVolume(volume)
            track.play()
        } catch (_: IllegalStateException) {
            // Audio focus or device issues must never crash the game.
        }
    }

    private fun track(pcm: ShortArray): AudioTrack? = try {
        AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
            .also { it.write(pcm, 0, pcm.size) }
    } catch (_: Exception) {
        null
    }

    private companion object {
        const val RATE = 22050
        const val MIN_TICK_GAP_MS = 60L

        fun synth(seconds: Double, sample: (t: Double) -> Double): ShortArray {
            val n = (RATE * seconds).toInt()
            return ShortArray(n) { i ->
                val t = i.toDouble() / RATE
                // 4 ms fade-in/out avoids clicks.
                val edge = minOf(1.0, t / 0.004, (seconds - t) / 0.004)
                (sample(t).coerceIn(-1.0, 1.0) * edge * Short.MAX_VALUE * 0.9).toInt().toShort()
            }
        }

        fun tone(freq: Double, seconds: Double, gain: Double) = synth(seconds) { t ->
            gain * sin(2 * PI * freq * t) * exp(-t * 18)
        }

        /** Soft wooden "tok" of a steel ball hitting plastic. */
        fun tickPcm() = synth(0.05) { t ->
            val env = exp(-t * 110)
            env * (0.6 * sin(2 * PI * 1250 * t) + 0.3 * sin(2 * PI * 2610 * t) + 0.15 * sin(2 * PI * 430 * t))
        }

        /** Descending glide for falling into a hole. */
        fun fallPcm() = synth(0.42) { t ->
            // Integrated phase of f(t) = 90 + 520·e^(-4.2t).
            val phase = 2 * PI * (90 * t + 520 * (1 - exp(-t * 4.2)) / 4.2)
            0.45 * sin(phase) * exp(-t * 3.5)
        }

        /** Bell arpeggio C6-E6-G6-C7. */
        fun winPcm() = synth(1.3) { t ->
            val notes = doubleArrayOf(1046.5, 1318.5, 1568.0, 2093.0)
            var s = 0.0
            for ((i, f) in notes.withIndex()) {
                val start = i * 0.11
                if (t >= start) {
                    val lt = t - start
                    s += 0.22 * exp(-lt * 3.2) * (sin(2 * PI * f * lt) + 0.3 * sin(2 * PI * f * 2.01 * lt))
                }
            }
            s
        }
    }
}
