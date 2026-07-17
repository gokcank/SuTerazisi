package com.gokcank.suterazisi.ui.settings

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class LevelTheme { MODERN, REAL }
enum class AppThemeMode { SYSTEM, LIGHT, DARK }
enum class AppLanguage { TR, EN }
enum class AppAngleUnit { DEGREES, PERCENTAGE }
enum class AppOrientation { AUTO, PORTRAIT, LANDSCAPE }

data class SettingsUiState(
    val theme: LevelTheme = LevelTheme.MODERN,
    val toleranceDegrees: Float = 1.5f,
    val vibrationEnabled: Boolean = true,
    val appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.TR,
    val angleUnit: AppAngleUnit = AppAngleUnit.DEGREES,
    val soundEnabled: Boolean = true,
    val orientation: AppOrientation = AppOrientation.AUTO,
    val hasSeenOnboarding: Boolean = false,
    val calibrationOffsetX: Float = 0f,
    val calibrationOffsetY: Float = 0f,
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences =
        application.getSharedPreferences("su_terazisi_prefs", android.content.Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(loadFromPrefs())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private fun loadFromPrefs(): SettingsUiState {
        val themeName = prefs.getString(KEY_THEME, LevelTheme.MODERN.name) ?: LevelTheme.MODERN.name
        val appThemeModeStr = prefs.getString(KEY_APP_THEME_MODE, AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
        val langStr = prefs.getString(KEY_APP_LANGUAGE, AppLanguage.TR.name) ?: AppLanguage.TR.name
        val angleUnitStr = prefs.getString(KEY_ANGLE_UNIT, AppAngleUnit.DEGREES.name) ?: AppAngleUnit.DEGREES.name
        val orientationStr = prefs.getString(KEY_ORIENTATION, AppOrientation.AUTO.name) ?: AppOrientation.AUTO.name

        return SettingsUiState(
            theme = LevelTheme.valueOf(themeName),
            toleranceDegrees = prefs.getFloat(KEY_TOLERANCE, 1.5f),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
            appThemeMode = AppThemeMode.valueOf(appThemeModeStr),
            appLanguage = AppLanguage.valueOf(langStr),
            angleUnit = AppAngleUnit.valueOf(angleUnitStr),
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            orientation = AppOrientation.valueOf(orientationStr),
            hasSeenOnboarding = prefs.getBoolean(KEY_ONBOARDING, false),
            calibrationOffsetX = prefs.getFloat(KEY_CALIBRATION_X, 0f),
            calibrationOffsetY = prefs.getFloat(KEY_CALIBRATION_Y, 0f),
        )
    }

    fun setTheme(theme: LevelTheme) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
        _uiState.update { it.copy(theme = theme) }
    }

    fun setTolerance(degrees: Float) {
        val rounded = (degrees * 2).toInt() / 2f  // 0.5 adımlarla yuvarla
        prefs.edit().putFloat(KEY_TOLERANCE, rounded).apply()
        _uiState.update { it.copy(toleranceDegrees = rounded) }
    }

    fun setVibration(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATION, enabled).apply()
        _uiState.update { it.copy(vibrationEnabled = enabled) }
    }

    fun setAppThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_APP_THEME_MODE, mode.name).apply()
        _uiState.update { it.copy(appThemeMode = mode) }
    }

    fun setAppLanguage(lang: AppLanguage) {
        prefs.edit().putString(KEY_APP_LANGUAGE, lang.name).apply()
        _uiState.update { it.copy(appLanguage = lang) }
    }

    fun setAngleUnit(unit: AppAngleUnit) {
        prefs.edit().putString(KEY_ANGLE_UNIT, unit.name).apply()
        _uiState.update { it.copy(angleUnit = unit) }
    }

    fun setSound(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _uiState.update { it.copy(soundEnabled = enabled) }
    }

    fun setOrientation(orientation: AppOrientation) {
        prefs.edit().putString(KEY_ORIENTATION, orientation.name).apply()
        _uiState.update { it.copy(orientation = orientation) }
    }

    fun setHasSeenOnboarding() {
        prefs.edit().putBoolean(KEY_ONBOARDING, true).apply()
        _uiState.update { it.copy(hasSeenOnboarding = true) }
    }

    fun calibrate(offsetX: Float, offsetY: Float) {
        prefs.edit()
            .putFloat(KEY_CALIBRATION_X, offsetX)
            .putFloat(KEY_CALIBRATION_Y, offsetY)
            .apply()
        _uiState.update { it.copy(calibrationOffsetX = offsetX, calibrationOffsetY = offsetY) }
    }

    fun resetCalibration() {
        prefs.edit()
            .putFloat(KEY_CALIBRATION_X, 0f)
            .putFloat(KEY_CALIBRATION_Y, 0f)
            .apply()
        _uiState.update { it.copy(calibrationOffsetX = 0f, calibrationOffsetY = 0f) }
    }

    companion object {
        private const val KEY_THEME = "theme"
        private const val KEY_TOLERANCE = "tolerance"
        private const val KEY_VIBRATION = "vibration"
        private const val KEY_APP_THEME_MODE = "app_theme_mode"
        private const val KEY_APP_LANGUAGE = "app_language"
        private const val KEY_ANGLE_UNIT = "angle_unit"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_ORIENTATION = "app_orientation"
        private const val KEY_ONBOARDING = "has_seen_onboarding"
        private const val KEY_CALIBRATION_X = "calibration_offset_x"
        private const val KEY_CALIBRATION_Y = "calibration_offset_y"
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(application) as T
    }
}
