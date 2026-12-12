package com.andersonvj.gyroball.platform

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * Reads device tilt in g units (-1..1). Portrait only: x>0 = ball rolls right, y>0 = ball rolls down.
 * Prefers TYPE_GRAVITY (less noise) and falls back to TYPE_ACCELEROMETER.
 */
class TiltSensor(context: Context) : SensorEventListener {
    private val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensor: Sensor? = manager.getDefaultSensor(Sensor.TYPE_GRAVITY)
        ?: manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val available: Boolean get() = sensor != null

    /** Filtered raw tilt, before calibration. */
    @Volatile var rawX = 0f; private set
    @Volatile var rawY = 0f; private set
    private var primed = false

    fun start() {
        primed = false
        sensor?.let { manager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    fun stop() = manager.unregisterListener(this)

    override fun onSensorChanged(event: SensorEvent) {
        val x = -event.values[0] / SensorManager.GRAVITY_EARTH
        val y = event.values[1] / SensorManager.GRAVITY_EARTH
        if (!primed) {
            rawX = x; rawY = y; primed = true
        } else {
            rawX += (x - rawX) * SMOOTHING
            rawY += (y - rawY) * SMOOTHING
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private companion object {
        const val SMOOTHING = 0.3f
    }
}
