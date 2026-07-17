package com.gokcank.suterazisi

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
import com.gokcank.suterazisi.theme.SuTerazisiTheme
import com.gokcank.suterazisi.ui.settings.AppLanguage
import com.gokcank.suterazisi.ui.settings.AppThemeMode
import com.gokcank.suterazisi.ui.settings.AppOrientation
import com.gokcank.suterazisi.ui.settings.SettingsViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()
    setContent {
      val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(application))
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
      
      // Handle Orientation
      requestedOrientation = when (settingsState.orientation) {
          AppOrientation.PORTRAIT -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
          AppOrientation.LANDSCAPE -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
          AppOrientation.AUTO -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
      }
      
      val context = androidx.compose.ui.platform.LocalContext.current
      val configuration = android.content.res.Configuration(context.resources.configuration)
      configuration.setLocale(locale)
      configuration.setLayoutDirection(locale)
      val updatedContext = context.createConfigurationContext(configuration)

      val startDest = if (settingsState.hasSeenOnboarding) Main else Onboarding

      CompositionLocalProvider(
          LocalConfiguration provides configuration,
          androidx.compose.ui.platform.LocalContext provides updatedContext
      ) {
          SuTerazisiTheme(darkTheme = isDark) {
              Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                  MainNavigation(
                      startDestination = startDest,
                      onOnboardingFinish = { settingsViewModel.setHasSeenOnboarding() }
                  )
              }
          }
      }
    }
  }
}
