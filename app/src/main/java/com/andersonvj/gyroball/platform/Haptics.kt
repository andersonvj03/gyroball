package com.andersonvj.gyroball.platform

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class Haptics(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
    var enabled = true

    /** Short tick scaled by impact strength 0..1. */
    fun bump(strength: Float) = vibrate(8L + (strength * 14).toLong(), (60 + strength * 160).toInt())
    fun fall() = pattern(longArrayOf(0, 30, 40, 60), intArrayOf(0, 120, 0, 200))
    fun win() = pattern(longArrayOf(0, 25, 60, 25, 60, 45), intArrayOf(0, 140, 0, 180, 0, 255))

    private fun vibrate(ms: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!enabled || !v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(ms, amplitude.coerceIn(1, 255)))
        } else {
            @Suppress("DEPRECATION") v.vibrate(ms)
        }
    }

    private fun pattern(timings: LongArray, amplitudes: IntArray) {
        val v = vibrator ?: return
        if (!enabled || !v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION") v.vibrate(timings, -1)
        }
    }
}
