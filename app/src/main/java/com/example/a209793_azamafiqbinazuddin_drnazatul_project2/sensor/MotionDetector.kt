package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * MotionDetector wraps Android's SensorManager and exposes whether the phone
 * is currently FACE DOWN as a clean Kotlin Flow<Boolean>.
 *
 * How it works:
 *   The accelerometer reports gravity on three axes (x, y, z) in m/s^2.
 *   When the phone lies face-up on a table, z is around +9.8 (gravity pushing
 *   up against the BACK of the phone). When face-down, z is around -9.8.
 *   We treat z < FACE_DOWN_THRESHOLD as "face down."
 *
 * Why a Flow?
 *   The screen can simply collect this Flow to react in real time. When the
 *   screen leaves, awaitClose unregisters the listener so we don't leak
 *   the sensor (= save battery).
 */
class MotionDetector(private val context: Context) {

    companion object {
        // Negative because Z is negative when face-down.
        // -7 gives a small tolerance so a slightly-tilted phone still counts.
        private const val FACE_DOWN_THRESHOLD = -7.0f
    }

    /**
     * Returns a Flow that emits TRUE when the phone is face-down,
     * FALSE otherwise. New values are emitted whenever the orientation
     * changes (not on every tiny sensor tick).
     */
    fun faceDownFlow(): Flow<Boolean> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (accelerometer == null) {
            // Device has no accelerometer (very rare). Treat as never face-down.
            trySend(false)
            close()
            return@callbackFlow
        }

        // Track the last emitted value so we only emit on CHANGE (not 30x per second).
        var lastWasFaceDown: Boolean? = null

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // event.values is [x, y, z]; we only care about z.
                val z = event.values[2]
                val isFaceDown = z < FACE_DOWN_THRESHOLD

                // Only emit if the state actually flipped.
                if (lastWasFaceDown != isFaceDown) {
                    lastWasFaceDown = isFaceDown
                    trySend(isFaceDown)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Not needed for our use case.
            }
        }

        sensorManager.registerListener(
            listener,
            accelerometer,
            SensorManager.SENSOR_DELAY_UI
        )

        // Called when the screen collecting this Flow leaves.
        // Unregister so the sensor stops sending events (battery + leak hygiene).
        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}