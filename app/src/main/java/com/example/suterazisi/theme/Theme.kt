package com.example.suterazisi.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppCustomColors(
    val bubbleColor: Color,
    val bubbleGlow: Color,
    val bubbleRed: Color,
    val bubbleGlowRed: Color,
    val gridLine: Color,
    val crosshairLine: Color
)

val DarkCustomColors = AppCustomColors(
    bubbleColor = BubbleColorDark,
    bubbleGlow = BubbleGlowDark,
    bubbleRed = BubbleRedDark,
    bubbleGlowRed = BubbleGlowRedDark,
    gridLine = GridLineDark,
    crosshairLine = CrosshairLineDark
)

val LightCustomColors = AppCustomColors(
    bubbleColor = BubbleColorLight,
    bubbleGlow = BubbleGlowLight,
    bubbleRed = BubbleRedLight,
    bubbleGlowRed = BubbleGlowRedLight,
    gridLine = GridLineLight,
    crosshairLine = CrosshairLineLight
)

val LocalAppColors = staticCompositionLocalOf { DarkCustomColors }

private val DarkColorScheme = darkColorScheme(
    primary = LevelGreen,
    onPrimary = Color(0xFF003822),
    primaryContainer = LevelGreenDim,
    onPrimaryContainer = Color(0xFFB7F5DC),
    secondary = LevelBlue,
    onSecondary = Color(0xFF003850),
    secondaryContainer = LevelBlueDim,
    onSecondaryContainer = Color(0xFFCDE5FF),
    tertiary = LevelRed,
    onTertiary = Color(0xFF3A0018),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    error = LevelRed,
    onError = Color(0xFF690022),
)

private val LightColorScheme = lightColorScheme(
    primary = LevelGreenLight,
    onPrimary = Color.White,
    primaryContainer = LevelGreenDimLight,
    onPrimaryContainer = Color.White,
    secondary = LevelBlueLight,
    onSecondary = Color.White,
    secondaryContainer = LevelBlueDimLight,
    onSecondaryContainer = Color.White,
    tertiary = LevelRedLight,
    onTertiary = Color.White,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    error = LevelRedLight,
    onError = Color.White,
)

@Composable
fun SuTerazisiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val customColors = if (darkTheme) DarkCustomColors else LightCustomColors

    CompositionLocalProvider(LocalAppColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
