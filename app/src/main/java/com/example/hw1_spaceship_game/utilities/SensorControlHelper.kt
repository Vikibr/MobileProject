package com.example.hw1_spaceship_game.utilities

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.hw1_spaceship_game.game.GameSpeed

/**
 * Hardware accelerometer listener handling tilt controls in Sensor Mode.
 * - Roll (x-axis): Steering left/right across 5 lanes with hysteresis lock.
 * - Pitch (y-axis): Speed control (tilt forward = FAST, level = SLOW).
 */
class SensorControlHelper(
    context: Context,
    private val onMoveLeft: () -> Unit,
    private val onMoveRight: () -> Unit,
    private val onSpeedChange: (GameSpeed) -> Unit
) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isTiltLocked = false

    fun start(): Boolean {
        if (accelerometer == null || sensorManager == null) {
            SignalManager.getInstance().toast("No Accelerometer Sensor available on this device!")
            return false
        }
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        return true
    }

    fun stop() {
        try {
            sensorManager?.unregisterListener(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0] // Roll: positive = tilt left, negative = tilt right
        val y = event.values[1] // Pitch: positive = tilt forward, negative = tilt back

        // Roll steering with hysteresis lock to prevent vibration jitter
        if (!isTiltLocked) {
            if (x > 2.5f) {
                onMoveLeft()
                isTiltLocked = true
            } else if (x < -2.5f) {
                onMoveRight()
                isTiltLocked = true
            }
        } else {
            // Unlock when returning to neutral center zone
            if (x in -1.5f..1.5f) {
                isTiltLocked = false
            }
        }

        // Pitch acceleration
        if (y > 6.0f) {
            onSpeedChange(GameSpeed.FAST)
        } else if (y < 4.5f) {
            onSpeedChange(GameSpeed.SLOW)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
