package com.example.suterazisi.ui.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class LevelTheme { MODERN, REAL }
enum class AppThemeMode { SYSTEM, LIGHT, DARK }
enum class AppLanguage { TR, EN }

data class SettingsUiState(
    val theme: LevelTheme = LevelTheme.MODERN,
    val toleranceDegrees: Float = 1.5f,
    val vibrationEnabled: Boolean = true,
    val appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.TR,
)

class SettingsViewModel(private val context: Context) : ViewModel() {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("su_terazisi_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(loadFromPrefs())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private fun loadFromPrefs(): SettingsUiState {
        val themeName = prefs.getString(KEY_THEME, LevelTheme.MODERN.name) ?: LevelTheme.MODERN.name
        val appThemeModeStr = prefs.getString(KEY_APP_THEME_MODE, AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
        val langStr = prefs.getString(KEY_APP_LANGUAGE, AppLanguage.TR.name) ?: AppLanguage.TR.name
        
        return SettingsUiState(
            theme = LevelTheme.valueOf(themeName),
            toleranceDegrees = prefs.getFloat(KEY_TOLERANCE, 1.5f),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
            appThemeMode = AppThemeMode.valueOf(appThemeModeStr),
            appLanguage = AppLanguage.valueOf(langStr),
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

    companion object {
        private const val KEY_THEME = "theme"
        private const val KEY_TOLERANCE = "tolerance"
        private const val KEY_VIBRATION = "vibration"
        private const val KEY_APP_THEME_MODE = "app_theme_mode"
        private const val KEY_APP_LANGUAGE = "app_language"
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(context) as T
    }
}
