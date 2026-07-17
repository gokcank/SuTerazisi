package com.gokcank.suterazisi

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.gokcank.suterazisi.ui.main.MainScreen
import com.gokcank.suterazisi.ui.settings.AboutScreen
import com.gokcank.suterazisi.ui.settings.SettingsScreen

import androidx.navigation3.runtime.NavKey
import com.gokcank.suterazisi.ui.onboarding.OnboardingScreen

@Composable
fun MainNavigation(
    startDestination: NavKey = Main,
    onOnboardingFinish: () -> Unit = {}
) {
    val backStack = rememberNavBackStack(startDestination)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Main> {
                MainScreen(onItemClick = { navKey -> backStack.add(navKey) })
            }
            entry<Settings> {
                SettingsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<About> {
                AboutScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<Onboarding> {
                OnboardingScreen(onFinish = { 
                    onOnboardingFinish()
                    backStack.clear()
                    backStack.add(Main)
                })
            }
        },
    )
}
