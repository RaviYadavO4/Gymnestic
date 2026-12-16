package com.dev.gymnestic.data.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class StepSensorManager(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    fun observeSessionSteps(isTracking: Boolean): Flow<Int> = callbackFlow {
        if (!isTracking) {
            trySend(0)
            close()
            return@callbackFlow
        }

        if (stepSensor != null) {
            var initialSteps: Float? = null
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    val totalSinceBoot = event?.values?.firstOrNull() ?: return
                    if (initialSteps == null) {
                        initialSteps = totalSinceBoot
                    }
                    val sessionSteps = (totalSinceBoot - (initialSteps ?: totalSinceBoot)).toInt()
                    trySend(sessionSteps.coerceAtLeast(0))
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }

            sensorManager.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_UI)
            awaitClose {
                sensorManager.unregisterListener(listener)
            }
        } else {
            // Fallback for Android Emulator where hardware step sensor is unavailable
            val job = launch {
                var simulatedSteps = 0
                while (isActive) {
                    delay(1200L)
                    simulatedSteps += (2..4).random()
                    trySend(simulatedSteps)
                }
            }
            awaitClose { job.cancel() }
        }
    }
}
