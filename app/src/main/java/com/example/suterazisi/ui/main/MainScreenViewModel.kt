package com.example.suterazisi.ui.main

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Su terazisi uygulamasının UI state'i.
 *
 * @param tiltX  X eksenindeki eğim (-1..1, sol-sağ)
 * @param tiltY  Y eksenindeki eğim (-1..1, yukarı-aşağı)
 * @param angleX X eksenindeki açı (derece, -90..90)
 * @param angleY Y eksenindeki açı (derece, -90..90)
 * @param isLevel Cihaz yatay düzlemde mi?
 * @param hasSensor İvme ölçer sensörü mevcut mu?
 */
data class LevelUiState(
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val angleX: Float = 0f,
    val angleY: Float = 0f,
    val isLevel: Boolean = false,
    val hasSensor: Boolean = true,
)

class LevelViewModel(private val context: Context) : ViewModel(), SensorEventListener {

    private val _uiState = MutableStateFlow(LevelUiState())
    val uiState: StateFlow<LevelUiState> = _uiState.asStateFlow()

    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    // Low-pass filtre için önceki değerler
    private var filteredX = 0f
    private var filteredY = 0f
    private var filteredZ = 9.81f

    private val alpha = 0.15f  // Low-pass filtre katsayısı

    init {
        if (accelerometer == null) {
            viewModelScope.launch {
                _uiState.update { it.copy(hasSensor = false) }
            }
        }
    }

    fun startListening() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        // Low-pass filtre ile gürültüyü azalt
        filteredX = alpha * event.values[0] + (1 - alpha) * filteredX
        filteredY = alpha * event.values[1] + (1 - alpha) * filteredY
        filteredZ = alpha * event.values[2] + (1 - alpha) * filteredZ

        val g = sqrt(filteredX * filteredX + filteredY * filteredY + filteredZ * filteredZ)

        // Normalize et (maksimum ±1 arasında)
        val normX = (filteredX / g).coerceIn(-1f, 1f)
        val normY = (filteredY / g).coerceIn(-1f, 1f)

        // Açıları hesapla (derece cinsinden)
        val angleX = Math.toDegrees(atan2(filteredX.toDouble(), filteredZ.toDouble())).toFloat()
        val angleY = Math.toDegrees(atan2(filteredY.toDouble(), filteredZ.toDouble())).toFloat()

        // 1.5 derece toleransla düzgün sayma
        val isLevel = abs(angleX) < 1.5f && abs(angleY) < 1.5f

        _uiState.update {
            it.copy(
                tiltX = normX,
                tiltY = normY,
                angleX = angleX,
                angleY = angleY,
                isLevel = isLevel,
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onCleared() {
        super.onCleared()
        stopListening()
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LevelViewModel(context) as T
    }
}
