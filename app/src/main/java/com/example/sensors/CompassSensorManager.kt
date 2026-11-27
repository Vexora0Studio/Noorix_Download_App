package com.example.sensors

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

enum class CompassAccuracy {
    HIGH,
    MEDIUM,
    LOW,
    UNAVAILABLE
}

data class CompassState(
    val isSensorAvailable: Boolean = true,
    val azimuthDegrees: Float = 0f,
    val accuracy: CompassAccuracy = CompassAccuracy.MEDIUM
)

class CompassSensorManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val hasCompassHardware =
        rotationSensor != null || (accelerometer != null && magnetometer != null)

    private val _state = MutableStateFlow(
        CompassState(
            isSensorAvailable = hasCompassHardware,
            accuracy = if (hasCompassHardware) CompassAccuracy.MEDIUM else CompassAccuracy.UNAVAILABLE
        )
    )
    val state: StateFlow<CompassState> = _state.asStateFlow()

    private var declinationDegrees: Float = 0f
    private var smoothedAzimuth: Float = 0f
    private var hasInitialReading = false

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasGeomagnetic = false

    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    fun updateLocation(latitude: Double, longitude: Double) {
        try {
            val field = GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            )
            declinationDegrees = field.declination
        } catch (_: Exception) {
            declinationDegrees = 0f
        }
    }

    fun start() {
        if (!hasCompassHardware) {
            _state.value = CompassState(
                isSensorAvailable = false,
                azimuthDegrees = 0f,
                accuracy = CompassAccuracy.UNAVAILABLE
            )
            return
        }
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelerometer?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            }
            magnetometer?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            }
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        var rawAzimuthDeg: Float? = null

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                rawAzimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
            }

            Sensor.TYPE_ACCELEROMETER -> {
                val alpha = 0.8f
                for (i in 0..2) {
                    gravity[i] = alpha * gravity[i] + (1 - alpha) * event.values[i]
                }
                hasGravity = true
            }

            Sensor.TYPE_MAGNETIC_FIELD -> {
                val alpha = 0.8f
                for (i in 0..2) {
                    geomagnetic[i] = alpha * geomagnetic[i] + (1 - alpha) * event.values[i]
                }
                hasGeomagnetic = true
            }
        }

        if (rawAzimuthDeg == null && hasGravity && hasGeomagnetic) {
            val success = SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
            if (success) {
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                rawAzimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
            }
        }

        rawAzimuthDeg?.let { deg ->
            val trueNorth = ((deg + declinationDegrees) % 360f + 360f) % 360f
            smoothedAzimuth = if (!hasInitialReading) {
                hasInitialReading = true
                trueNorth
            } else {
                smoothAngle(smoothedAzimuth, trueNorth, 0.18f)
            }
            _state.value = _state.value.copy(
                isSensorAvailable = true,
                azimuthDegrees = smoothedAzimuth.roundToInt().toFloat()
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        val mapped = when (accuracy) {
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> CompassAccuracy.HIGH
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> CompassAccuracy.MEDIUM
            else -> CompassAccuracy.LOW
        }
        _state.value = _state.value.copy(accuracy = mapped)
    }

    private fun smoothAngle(current: Float, target: Float, factor: Float): Float {
        var delta = (target - current + 540f) % 360f - 180f
        if (delta < -180f) delta += 360f
        return ((current + delta * factor) % 360f + 360f) % 360f
    }
}
