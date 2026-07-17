package com.gokcank.suterazisi.ui.main

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.gokcank.suterazisi.About
import com.gokcank.suterazisi.R
import com.gokcank.suterazisi.Settings
import com.gokcank.suterazisi.theme.LocalAppColors
import com.gokcank.suterazisi.ui.settings.LevelTheme
import com.gokcank.suterazisi.ui.settings.SettingsViewModel
import kotlin.math.abs

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val levelViewModel: LevelViewModel = viewModel(factory = LevelViewModel.Factory(application))
    val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(application))

    val levelState by levelViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    // Kalibrasyonu viewmodel'e aktar
    LaunchedEffect(settingsState.calibrationOffsetX, settingsState.calibrationOffsetY) {
        levelViewModel.calibrationOffsetX = settingsState.calibrationOffsetX
        levelViewModel.calibrationOffsetY = settingsState.calibrationOffsetY
    }

    // Keep Screen On
    DisposableEffect(context) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    DisposableEffect(Unit) {
        levelViewModel.startListening()
        onDispose { levelViewModel.stopListening() }
    }

    // Titreşim ve Ses geri bildirimi
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }
    var wasLevel by remember { mutableStateOf(false) }
    val isLevelNow = levelState.isLevelWithTolerance(settingsState.toleranceDegrees)

    val toneGen = remember { android.media.ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION, 30) }
    DisposableEffect(Unit) {
        onDispose { toneGen.release() }
    }

    LaunchedEffect(isLevelNow) {
        if (isLevelNow && !wasLevel) {
            if (settingsState.vibrationEnabled) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(50)
                }
            }
            if (settingsState.soundEnabled) {
                toneGen.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 50)
            }
        }
        wasLevel = isLevelNow
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (!levelState.hasSensor) {
            NoSensorScreen()
        } else {
            LevelScreen(
                state = levelState,
                theme = settingsState.theme,
                toleranceDegrees = settingsState.toleranceDegrees,
                settingsState = settingsState,
                onSettingsClick = { onItemClick(Settings) },
                onAboutClick = { onItemClick(About) },
                onHoldToggle = {
                    if (levelState.isHeld) levelViewModel.releaseHold() else levelViewModel.holdReading()
                }
            )
        }
    }
}

@Composable
fun LevelScreen(
    state: LevelUiState,
    theme: LevelTheme,
    toleranceDegrees: Float,
    settingsState: com.gokcank.suterazisi.ui.settings.SettingsUiState,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onHoldToggle: () -> Unit,
) {
    val isLevel = state.isLevelWithTolerance(toleranceDegrees)

    val customColors = LocalAppColors.current
    val bubbleColor by animateColorAsState(
        targetValue = if (isLevel) customColors.bubbleColor else customColors.bubbleRed,
        animationSpec = tween(300), label = "bubbleColor",
    )
    val bubbleGlow by animateColorAsState(
        targetValue = if (isLevel) customColors.bubbleGlow else customColors.bubbleGlowRed,
        animationSpec = tween(300), label = "bubbleGlow",
    )
    val accentColor by animateColorAsState(
        targetValue = if (isLevel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        animationSpec = tween(300), label = "accentColor",
    )

    val animX by animateFloatAsState(
        targetValue = state.tiltX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "bubbleX",
    )
    val animY by animateFloatAsState(
        targetValue = state.tiltY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "bubbleY",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.04f), Color.Transparent),
                        radius = 900f,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // ── Başlık + İkonlar ────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
            ) {
                IconButton(onClick = onAboutClick) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Hakkında",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(id = R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isLevel) stringResource(id = R.string.level_perfect) else stringResource(id = R.string.level_tilted),
                        style = MaterialTheme.typography.titleLarge,
                        color = accentColor,
                    )
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = "Ayarlar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // ── Ana terazi görünümü ────────────────────────────────
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
            ) {
                val configuration = androidx.compose.ui.platform.LocalConfiguration.current
                val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
                
                if (isLandscape) {
                    HorizontalLevelCanvas(
                        angle = state.angleY,
                        isLevel = isLevel
                    )
                } else {
                    when (theme) {
                        LevelTheme.MODERN -> BubbleLevelCanvas(
                            tiltX = animX,
                            tiltY = animY,
                            isLevel = isLevel,
                            bubbleColor = bubbleColor,
                            bubbleGlow = bubbleGlow,
                            accentColor = accentColor,
                            gridLineColor = customColors.gridLine,
                            crosshairColor = customColors.crosshairLine,
                            surfaceDarkColor = MaterialTheme.colorScheme.surface,
                            surfaceVariantDarkColor = MaterialTheme.colorScheme.surfaceVariant,
                            size = 300.dp,
                        )
                        LevelTheme.REAL -> RealLevelCanvas(
                            tiltX = animX,
                            isLevel = isLevel,
                            width = 340.dp,
                            height = 200.dp,
                        )
                    }
                }
            }

            // ── Hold/Freeze Butonu ────────────────────────────
            Button(
                onClick = onHoldToggle,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isHeld) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (state.isHeld) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimaryContainer
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = if (state.isHeld) stringResource(R.string.hold_active).uppercase() else stringResource(R.string.hold_btn).uppercase(),
                    style = MaterialTheme.typography.labelMedium
                )
            }

            // ── Açı bilgileri paneli ───────────────────────────────
            AngleInfoPanel(
                angleX = state.angleX,
                angleY = state.angleY,
                isLevel = isLevel,
                accentColor = accentColor,
                settingsState = settingsState,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun NoSensorScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(id = R.string.no_sensor_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(id = R.string.no_sensor_desc),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ── Yardımcı extension ─────────────────────────────────────────

fun LevelUiState.isLevelWithTolerance(tolerance: Float): Boolean =
    abs(angleX) < tolerance && abs(angleY) < tolerance

// ── Canvas bileşenleri ─────────────────────────────────────────

@Composable
fun BubbleLevelCanvas(
    tiltX: Float,
    tiltY: Float,
    isLevel: Boolean,
    bubbleColor: Color,
    bubbleGlow: Color,
    accentColor: Color,
    gridLineColor: Color,
    crosshairColor: Color,
    surfaceDarkColor: Color,
    surfaceVariantDarkColor: Color,
    size: Dp,
) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        Canvas(modifier = Modifier.size(size).blur(20.dp)) {
            val canvasSize = this.size
            val centerX = canvasSize.width / 2f
            val centerY = canvasSize.height / 2f
            val radius = minOf(centerX, centerY) * 0.9f
            drawCircle(color = accentColor.copy(alpha = 0.15f), radius = radius, center = Offset(centerX, centerY))
        }

        Canvas(modifier = Modifier.size(size)) {
            val canvasSize = this.size
            val centerX = canvasSize.width / 2f
            val centerY = canvasSize.height / 2f
            val outerRadius = minOf(centerX, centerY) * 0.95f
            val innerRadius = outerRadius * 0.7f
            val bubbleRadius = outerRadius * 0.12f
            val maxOffset = innerRadius - bubbleRadius

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(surfaceVariantDarkColor, surfaceDarkColor),
                    center = Offset(centerX, centerY),
                    radius = outerRadius,
                ),
                radius = outerRadius,
                center = Offset(centerX, centerY),
            )

            drawLevelGrid(centerX, centerY, outerRadius, gridLineColor)
            drawCrosshair(centerX, centerY, innerRadius * 0.3f, crosshairColor)

            drawCircle(color = accentColor.copy(alpha = 0.15f), radius = outerRadius * 0.08f, center = Offset(centerX, centerY))
            drawCircle(color = accentColor.copy(alpha = 0.6f), radius = outerRadius * 0.08f, center = Offset(centerX, centerY), style = Stroke(width = 1.5f))
            drawCircle(color = gridLineColor, radius = innerRadius, center = Offset(centerX, centerY), style = Stroke(width = 1.5f))

            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(accentColor.copy(alpha = 0.8f), accentColor.copy(alpha = 0.3f), accentColor.copy(alpha = 0.8f)),
                    center = Offset(centerX, centerY),
                ),
                radius = outerRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2.5f),
            )

            drawDegreeMarks(centerX, centerY, outerRadius, accentColor)

            val bubbleX = centerX + tiltX * maxOffset
            val bubbleY = centerY + tiltY * maxOffset

            drawCircle(color = bubbleGlow, radius = bubbleRadius * 2.2f, center = Offset(bubbleX, bubbleY))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(bubbleColor.copy(alpha = 0.95f), bubbleColor.copy(alpha = 0.6f)),
                    center = Offset(bubbleX - bubbleRadius * 0.3f, bubbleY - bubbleRadius * 0.3f),
                    radius = bubbleRadius,
                ),
                radius = bubbleRadius,
                center = Offset(bubbleX, bubbleY),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.5f),
                radius = bubbleRadius * 0.35f,
                center = Offset(bubbleX - bubbleRadius * 0.25f, bubbleY - bubbleRadius * 0.25f),
            )
        }
    }
}

private fun DrawScope.drawLevelGrid(cx: Float, cy: Float, radius: Float, gridLineColor: Color) {
    drawLine(color = gridLineColor, start = Offset(cx - radius, cy), end = Offset(cx + radius, cy), strokeWidth = 1f)
    drawLine(color = gridLineColor, start = Offset(cx, cy - radius), end = Offset(cx, cy + radius), strokeWidth = 1f)
    val d = radius * 0.707f
    drawLine(color = gridLineColor.copy(alpha = 0.4f), start = Offset(cx - d, cy - d), end = Offset(cx + d, cy + d), strokeWidth = 0.8f)
    drawLine(color = gridLineColor.copy(alpha = 0.4f), start = Offset(cx + d, cy - d), end = Offset(cx - d, cy + d), strokeWidth = 0.8f)
}

private fun DrawScope.drawCrosshair(cx: Float, cy: Float, length: Float, crosshairColor: Color) {
    val halfLen = length / 2f
    val gap = 8f
    drawLine(color = crosshairColor, start = Offset(cx - halfLen, cy), end = Offset(cx - gap, cy), strokeWidth = 1.5f, cap = StrokeCap.Round)
    drawLine(color = crosshairColor, start = Offset(cx + gap, cy), end = Offset(cx + halfLen, cy), strokeWidth = 1.5f, cap = StrokeCap.Round)
    drawLine(color = crosshairColor, start = Offset(cx, cy - halfLen), end = Offset(cx, cy - gap), strokeWidth = 1.5f, cap = StrokeCap.Round)
    drawLine(color = crosshairColor, start = Offset(cx, cy + gap), end = Offset(cx, cy + halfLen), strokeWidth = 1.5f, cap = StrokeCap.Round)
}

private fun DrawScope.drawDegreeMarks(cx: Float, cy: Float, radius: Float, color: Color) {
    val outerMark = radius
    val innerMajor = radius - 18f
    val innerMinor = radius - 10f
    for (i in 0 until 72) {
        val angleDeg = i * 5.0
        val angleRad = Math.toRadians(angleDeg)
        val cosA = kotlin.math.cos(angleRad).toFloat()
        val sinA = kotlin.math.sin(angleRad).toFloat()
        val isMajor = i % 9 == 0
        val innerR = if (isMajor) innerMajor else innerMinor
        drawLine(
            color = if (isMajor) color.copy(alpha = 0.7f) else color.copy(alpha = 0.25f),
            start = Offset(cx + innerR * cosA, cy + innerR * sinA),
            end = Offset(cx + outerMark * cosA, cy + outerMark * sinA),
            strokeWidth = if (isMajor) 2f else 1f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun AngleInfoPanel(
    angleX: Float,
    angleY: Float,
    isLevel: Boolean,
    accentColor: Color,
    settingsState: com.gokcank.suterazisi.ui.settings.SettingsUiState,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AngleDisplay(
            label = stringResource(id = R.string.x_axis), 
            angle = angleX, 
            unit = settingsState.angleUnit,
            tolerance = settingsState.toleranceDegrees,
            accentColor = accentColor
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (isLevel) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.error.copy(alpha = 0.12f)),
        ) {
            Canvas(modifier = Modifier.size(28.dp)) {
                val s = this.size
                val cx = s.width / 2f
                val cy = s.height / 2f
                val r = cx * 0.85f
                drawCircle(color = accentColor, radius = r, center = Offset(cx, cy), style = Stroke(width = 3f))
                if (isLevel) {
                    val path = Path().apply {
                        moveTo(cx - r * 0.5f, cy)
                        lineTo(cx - r * 0.1f, cy + r * 0.4f)
                        lineTo(cx + r * 0.5f, cy - r * 0.35f)
                    }
                    drawPath(path, color = accentColor, style = Stroke(width = 3f, cap = StrokeCap.Round))
                } else {
                    val off = r * 0.4f
                    drawLine(accentColor, Offset(cx - off, cy - off), Offset(cx + off, cy + plusOff(off)), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(accentColor, Offset(cx + off, cy - off), Offset(cx - off, cy + plusOff(off)), strokeWidth = 3f, cap = StrokeCap.Round)
                }
            }
        }

        AngleDisplay(
            label = stringResource(id = R.string.y_axis), 
            angle = angleY, 
            unit = settingsState.angleUnit,
            tolerance = settingsState.toleranceDegrees,
            accentColor = accentColor
        )
    }
}

private fun plusOff(v: Float) = v

@Composable
fun AngleDisplay(
    label: String,
    angle: Float,
    unit: com.gokcank.suterazisi.ui.settings.AppAngleUnit,
    tolerance: Float,
    accentColor: Color,
) {
    val displayAngle = if (unit == com.gokcank.suterazisi.ui.settings.AppAngleUnit.PERCENTAGE) {
        val percentage = kotlin.math.tan(Math.toRadians(angle.toDouble())) * 100
        "${if (percentage >= 0) "+" else ""}${"%.1f%%".format(percentage)}"
    } else {
        "${if (angle >= 0) "+" else ""}${"%.1f°".format(angle)}"
    }
    val fill by animateFloatAsState(
        targetValue = (abs(angle) / 45f).coerceIn(0f, 1f),
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "angleFill",
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = displayAngle,
            style = MaterialTheme.typography.headlineLarge,
            color = if (abs(angle) < tolerance) accentColor else MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(80.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fill)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.horizontalGradient(colors = listOf(accentColor, if (abs(angle) > 15f) MaterialTheme.colorScheme.error else accentColor))),
            )
        }
    }
}
