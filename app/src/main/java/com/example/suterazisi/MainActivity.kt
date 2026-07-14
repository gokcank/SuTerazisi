package com.example.suterazisi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.suterazisi.theme.SuTerazisiTheme
import com.example.suterazisi.ui.settings.AppLanguage
import com.example.suterazisi.ui.settings.AppThemeMode
import com.example.suterazisi.ui.settings.SettingsViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()
    setContent {
      val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(this))
      val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

      // Handle Theme
      val isDark = when (settingsState.appThemeMode) {
          AppThemeMode.SYSTEM -> isSystemInDarkTheme()
          AppThemeMode.DARK -> true
          AppThemeMode.LIGHT -> false
      }

      // Handle Language Override
      val localeStr = if (settingsState.appLanguage == AppLanguage.EN) "en" else "tr"
      val locale = Locale(localeStr)
      Locale.setDefault(locale)
      val configuration = LocalConfiguration.current
      configuration.setLocale(locale)
      configuration.setLayoutDirection(locale)

      CompositionLocalProvider(LocalConfiguration provides configuration) {
          SuTerazisiTheme(darkTheme = isDark) {
              Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                  MainNavigation()
              }
          }
      }
    }
  }
}
