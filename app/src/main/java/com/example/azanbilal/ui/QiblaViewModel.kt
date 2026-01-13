package com.example.azanbilal.ui

import android.app.Application
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Qibla
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * البيانات الخاصة بحالة شاشة القبلة.
 */
data class QiblaUiState(
    val qiblaDirection: Float = 0f,
    val deviceHeading: Float = 0f,
    val rotationAngle: Float = 0f
)

class QiblaViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val sensorManager = application.getSystemService(Application.SENSOR_SERVICE) as SensorManager
    private val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private val _uiState = MutableStateFlow(QiblaUiState())
    val uiState: StateFlow<QiblaUiState> = _uiState.asStateFlow()

    private var qiblaAngle: Double = 0.0

    /**
     * حساب زاوية القبلة الثابتة بناءً على الإحداثيات.
     */
    fun updateCoordinates(coordinates: Coordinates) {
        qiblaAngle = Qibla(coordinates).direction
        updateRotation()
    }

    fun startListening() {
        rotationSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
            val rotationMatrix = FloatArray(9)
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)
            
            // تحويل الزاوية من راديان إلى درجات (0-360)
            val heading = Math.toDegrees(orientation[0].toDouble()).toFloat()
            val normalizedHeading = (heading + 360) % 360
            
            _uiState.update { it.copy(deviceHeading = normalizedHeading) }
            updateRotation()
        }
    }

    private fun updateRotation() {
        // حساب زاوية دوران السهم: اتجاه القبلة - اتجاه الجهاز
        val rotation = (qiblaAngle.toFloat() - _uiState.value.deviceHeading + 360) % 360
        _uiState.update { it.copy(qiblaDirection = qiblaAngle.toFloat(), rotationAngle = rotation) }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onCleared() {
        super.onCleared()
        stopListening()
    }
}
