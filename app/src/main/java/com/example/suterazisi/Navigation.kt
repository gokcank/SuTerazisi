package com.example.suterazisi

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.suterazisi.ui.main.MainScreen
import com.example.suterazisi.ui.settings.AboutScreen
import com.example.suterazisi.ui.settings.SettingsScreen

@Composable
fun MainNavigation() {
    val backStack = rememberNavBackStack(Main)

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
        },
    )
}
