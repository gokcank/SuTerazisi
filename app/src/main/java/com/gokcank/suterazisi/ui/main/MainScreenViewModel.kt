package com.gokcank.suterazisi.ui.main

import android.app.Application
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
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
 * @param angleX X eksenindeki açı (derece, -90..90) — kalibrasyon offset'i uygulanmış
 * @param angleY Y eksenindeki açı (derece, -90..90) — kalibrasyon offset'i uygulanmış
 * @param isLevel Cihaz yatay düzlemde mi?
 * @param hasSensor İvme ölçer sensörü mevcut mu?
 * @param isHeld Ekran donduruldu mu?
 */
data class LevelUiState(
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val angleX: Float = 0f,
    val angleY: Float = 0f,
    val hasSensor: Boolean = true,
    val isHeld: Boolean = false,
)

class LevelViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val _uiState = MutableStateFlow(LevelUiState())
    val uiState: StateFlow<LevelUiState> = _uiState.asStateFlow()

    private val sensorManager: SensorManager =
        application.getSystemService(android.content.Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    // Low-pass filtre için önceki değerler
    private var filteredX = 0f
    private var filteredY = 0f
    private var filteredZ = 9.81f

    private val alpha = 0.15f  // Low-pass filtre katsayısı

    // Kalibrasyon offset'leri (SettingsViewModel tarafından güncellenir)
    var calibrationOffsetX: Float = 0f
    var calibrationOffsetY: Float = 0f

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

    /** Mevcut okumayı dondurur. */
    fun holdReading() {
        _uiState.update { it.copy(isHeld = true) }
    }

    /** Dondurulmuş okumayı serbest bırakır. */
    fun releaseHold() {
        _uiState.update { it.copy(isHeld = false) }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        // Ekran dondurulduysa sensör güncellemelerini yoksay
        if (_uiState.value.isHeld) return

        // Low-pass filtre ile gürültüyü azalt
        filteredX = alpha * event.values[0] + (1 - alpha) * filteredX
        filteredY = alpha * event.values[1] + (1 - alpha) * filteredY
        filteredZ = alpha * event.values[2] + (1 - alpha) * filteredZ

        val g = sqrt(filteredX * filteredX + filteredY * filteredY + filteredZ * filteredZ)

        // Normalize et (maksimum ±1 arasında)
        val normX = (filteredX / g).coerceIn(-1f, 1f)
        val normY = (filteredY / g).coerceIn(-1f, 1f)

        // Açıları hesapla (derece cinsinden) ve kalibrasyon offset'lerini uygula
        val rawAngleX = Math.toDegrees(atan2(filteredX.toDouble(), filteredZ.toDouble())).toFloat()
        val rawAngleY = Math.toDegrees(atan2(filteredY.toDouble(), filteredZ.toDouble())).toFloat()
        val angleX = rawAngleX - calibrationOffsetX
        val angleY = rawAngleY - calibrationOffsetY

        _uiState.update {
            it.copy(
                tiltX = normX,
                tiltY = normY,
                angleX = angleX,
                angleY = angleY,
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onCleared() {
        super.onCleared()
        stopListening()
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
            LevelViewModel(application) as T
    }
}
