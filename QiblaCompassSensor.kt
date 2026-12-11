package com.example.service

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

data class CompassReading(
    val azimuthTrueNorth: Float = 0f,
    val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
    val hasSensor: Boolean = true,
    val isReceivingLiveData: Boolean = false
) {
    val needsCalibration: Boolean
        get() = hasSensor && (accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE || accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW)
}

class QiblaCompassSensor(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationVectorSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _reading = MutableStateFlow(
        CompassReading(
            hasSensor = (rotationVectorSensor != null || (accelerometer != null && magnetometer != null))
        )
    )
    val reading: StateFlow<CompassReading> = _reading.asStateFlow()

    private var latitude = 26.6476
    private var longitude = 74.0338

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasMagnetic = false
    private var smoothedAzimuth: Float? = null
    private var currentAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM

    fun updateCoordinates(lat: Double, lng: Double) {
        latitude = lat
        longitude = lng
    }

    fun start() {
        val hasRotation = rotationVectorSensor != null
        val hasAccelMag = accelerometer != null && magnetometer != null
        if (!hasRotation && !hasAccelMag) {
            _reading.value = CompassReading(hasSensor = false, isReceivingLiveData = false)
            return
        }

        if (rotationVectorSensor != null) {
            sensorManager.registerListener(this, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (accelerometer != null && magnetometer != null) {
            // Also register magnetometer to reliably receive accuracy callbacks if rotation vector doesn't report them
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI)
            if (rotationVectorSensor == null) {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
            }
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                val rotationMatrix = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(rotationMatrix, orientation)
                val magneticAzimuth = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                publishAzimuth(magneticAzimuth)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val alpha = 0.15f
                if (!hasGravity) {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                    hasGravity = true
                } else {
                    for (i in 0..2) gravity[i] += alpha * (event.values[i] - gravity[i])
                }
                if (hasGravity && hasMagnetic && rotationVectorSensor == null) {
                    computeFallbackOrientation()
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                val alpha = 0.15f
                if (!hasMagnetic) {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    hasMagnetic = true
                } else {
                    for (i in 0..2) geomagnetic[i] += alpha * (event.values[i] - geomagnetic[i])
                }
                if (hasGravity && hasMagnetic && rotationVectorSensor == null) {
                    computeFallbackOrientation()
                }
            }
        }
    }

    private fun computeFallbackOrientation() {
        val rMat = FloatArray(9)
        val iMat = FloatArray(9)
        if (SensorManager.getRotationMatrix(rMat, iMat, gravity, geomagnetic)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rMat, orientation)
            val magneticAzimuth = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
            publishAzimuth(magneticAzimuth)
        }
    }

    private fun publishAzimuth(magneticAzimuth: Float) {
        val declination = try {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        } catch (_: Exception) {
            0f
        }
        val trueAzimuth = ((magneticAzimuth + declination) % 360f + 360f) % 360f
        val prev = smoothedAzimuth
        val next = if (prev == null) {
            trueAzimuth
        } else {
            var delta = trueAzimuth - prev
            if (delta > 180f) delta -= 360f
            if (delta < -180f) delta += 360f
            if (abs(delta) < 0.25f) prev else ((prev + 0.22f * delta) % 360f + 360f) % 360f
        }
        smoothedAzimuth = next
        _reading.value = CompassReading(
            azimuthTrueNorth = next,
            accuracy = currentAccuracy,
            hasSensor = true,
            isReceivingLiveData = true
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
            currentAccuracy = accuracy
            _reading.value = _reading.value.copy(accuracy = accuracy)
        }
    }
}
