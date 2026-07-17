package com.gokcank.suterazisi.ui.settings

import android.app.Application
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gokcank.suterazisi.R
import com.gokcank.suterazisi.theme.LocalAppColors
import com.gokcank.suterazisi.ui.main.BubbleLevelCanvas
import com.gokcank.suterazisi.ui.main.LevelViewModel
import com.gokcank.suterazisi.ui.main.RealLevelCanvas

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(application))
    // Mevcut açıları alabilmek için LevelViewModel'e de ihtiyacımız var
    val levelViewModel: LevelViewModel = viewModel(factory = LevelViewModel.Factory(application))

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val levelState by levelViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        // ── Başlık çubuğu ─────────────────────────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(id = R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.settings_title).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // ── Tema (Görünüm) Seçimi ────────────────────────────────────────────
        SettingsSection(title = stringResource(id = R.string.level_appearance).uppercase()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                ThemeCard(
                    label = stringResource(id = R.string.theme_modern),
                    selected = state.theme == LevelTheme.MODERN,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setTheme(LevelTheme.MODERN) },
                ) {
                    BubbleLevelCanvas(
                        tiltX = 0.15f,
                        tiltY = 0.05f,
                        isLevel = false,
                        bubbleColor = LocalAppColors.current.bubbleColor,
                        bubbleGlow = LocalAppColors.current.bubbleGlow,
                        accentColor = MaterialTheme.colorScheme.primary,
                        gridLineColor = LocalAppColors.current.gridLine,
                        crosshairColor = LocalAppColors.current.crosshairLine,
                        surfaceDarkColor = MaterialTheme.colorScheme.surface,
                        surfaceVariantDarkColor = MaterialTheme.colorScheme.surfaceVariant,
                        size = 100.dp,
                    )
                }
                ThemeCard(
                    label = stringResource(id = R.string.theme_real),
                    selected = state.theme == LevelTheme.REAL,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setTheme(LevelTheme.REAL) },
                ) {
                    RealLevelCanvas(
                        tiltX = 0.15f,
                        isLevel = false,
                        width = 160.dp,
                        height = 90.dp,
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        
        // ── Uygulama Teması (Light/Dark/System) ────────────────────────────────────────────
        SettingsSection(title = stringResource(id = R.string.app_theme).uppercase()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                val themeOptions = listOf(
                    AppThemeMode.SYSTEM to stringResource(id = R.string.theme_system),
                    AppThemeMode.LIGHT to stringResource(id = R.string.theme_light),
                    AppThemeMode.DARK to stringResource(id = R.string.theme_dark)
                )
                
                themeOptions.forEach { (mode, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setAppThemeMode(mode) }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = state.appThemeMode == mode,
                            onClick = { viewModel.setAppThemeMode(mode) },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
        
        Spacer(Modifier.height(8.dp))
        
        // ── Dil (Language) ────────────────────────────────────────────
        SettingsSection(title = stringResource(id = R.string.language).uppercase()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                val langOptions = listOf(
                    AppLanguage.TR to stringResource(id = R.string.lang_tr),
                    AppLanguage.EN to stringResource(id = R.string.lang_en)
                )
                
                langOptions.forEach { (lang, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setAppLanguage(lang) }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = state.appLanguage == lang,
                            onClick = { viewModel.setAppLanguage(lang) },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Tolerans ───────────────────────────────────────────────
        SettingsSection(title = stringResource(id = R.string.level_tolerance).uppercase()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(id = R.string.degrees_format, state.toleranceDegrees),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Slider(
                    value = state.toleranceDegrees,
                    onValueChange = { viewModel.setTolerance(it) },
                    valueRange = 0.5f..5.0f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Kalibrasyon ────────────────────────────────────────────
        SettingsSection(title = stringResource(id = R.string.calibration_section).uppercase()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = stringResource(id = R.string.calibrate_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { 
                            // O anki ham açı değerlerini offset olarak kaydet
                            // Not: raw açıyı alabilmek için mevcut angle'a eski offset'i ekliyoruz
                            val rawX = levelState.angleX + state.calibrationOffsetX
                            val rawY = levelState.angleY + state.calibrationOffsetY
                            viewModel.calibrate(rawX, rawY) 
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(text = stringResource(id = R.string.calibrate_btn), style = MaterialTheme.typography.labelMedium)
                    }

                    if (state.calibrationOffsetX != 0f || state.calibrationOffsetY != 0f) {
                        Button(
                            onClick = { viewModel.resetCalibration() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        ) {
                            Text(text = stringResource(id = R.string.calibrate_reset), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Titreşim ───────────────────────────────────────────────
        SettingsSection(title = stringResource(id = R.string.feedback_section).uppercase()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.vibration_feedback),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(id = R.string.vibration_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.vibrationEnabled,
                    onCheckedChange = { viewModel.setVibration(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                )
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 12.dp),
        )
        content()
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ThemeCard(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    preview: @Composable () -> Unit,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(250),
        label = "themeCardBorder",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(250),
        label = "themeCardBg",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) borderColor else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 8.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            preview()
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))),
                        ),
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
