package com.glassplayer.app.ui.settings

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.glassplayer.app.ui.components.bouncyClick
import com.glassplayer.app.ui.components.staggerIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.ui.Strings
import com.glassplayer.app.ui.components.Chip
import com.glassplayer.app.ui.components.ThemeSwitch
import com.glassplayer.app.ui.components.GlassIconButton
import com.glassplayer.app.ui.glass.liquidGlass

@Composable
fun SettingsScreen(
    language: AppLanguage,
    isDark: Boolean,
    accentHue: Float,
    optics: GlassOptics,
    onBack: () -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onDark: (Boolean) -> Unit,
    onAccent: (Float) -> Unit,
    onOptics: (GlassOptics) -> Unit,
    modifier: Modifier = Modifier
) {
    val hues = listOf(265f, 200f, 330f, 25f, 150f)
    val glassPresets = listOf(
        "Obsidian" to GlassOptics(2.40f, 40f, 1.00f, 1.00f, 0.11f, 1.50f, 1.24f, 0.00f, 0.00f, 0.02f, 0.24f, 0.45f, 0.35f, 275f, 10f),
        "iOS Bubble" to GlassOptics(1.72f, 32f, 0.72f, 0.92f, 0.08f, 1.15f, 1.32f, 0.04f, 0.36f, 0.42f, 0.30f, 0.70f, 0.35f, 300f, 38f),
        "Crystal" to GlassOptics(1.54f, 34f, 0.65f, 0.88f, 0.04f, 1.25f, 1.20f, 0.05f, 0.55f, 0.48f, 0.35f, 0.35f, 0.35f, 315f, 42f),
        "Hydro" to GlassOptics(1.33f, 42f, 0.55f, 1.00f, 0.02f, 1.40f, 1.36f, 0.06f, 0.48f, 0.38f, 0.35f, 0.85f, 0.35f, 295f, 45f),
        "Burgundy" to GlassOptics(1.92f, 36f, 0.85f, 0.95f, 0.14f, 1.30f, 1.22f, 0.42f, 0.28f, 0.32f, 0.40f, 0.50f, 0.35f, 285f, 24f),
        "Frosted" to GlassOptics(1.48f, 28f, 0.32f, 0.72f, 0.62f, 0.50f, 1.12f, 0.18f, 0.18f, 0.24f, 0.25f, 0.25f, 0.35f, 310f, 40f),
        "Daylight" to GlassOptics(1.65f, 32f, 0.68f, 0.90f, 0.10f, 0.95f, 1.28f, 0.10f, 0.44f, 0.38f, 0.30f, 0.55f, 0.35f, 305f, 44f),
        "Eco" to GlassOptics(1.50f, 24f, 0.00f, 0.85f, 0.00f, 0.60f, 1.18f, 0.04f, 0.16f, 0.20f, 0.20f, 0.30f, 0.35f, 285f, 28f)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onClick = onBack,
                optics = optics,
                isDark = isDark
            )
            Text(
                Strings.t(language, "settings"),
                color = LocalTx.current,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )
            Spacer(Modifier.size(46.dp))
        }

        Column(
            modifier = Modifier
                .staggerIn(1)
                .fillMaxWidth()
                .liquidGlass(optics, 28.dp, isDark)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dark / Light
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(Strings.t(language, "mode"), color = LocalDim.current, fontSize = 14.sp)
                ThemeSwitch(isDark = isDark, optics = optics, onToggle = onDark)
            }

            // Language
            Text(Strings.t(language, "lang"), color = LocalDim.current, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("فارسی", language == AppLanguage.FA, optics, isDark) {
                    onLanguage(AppLanguage.FA)
                }
                Chip("English", language == AppLanguage.EN, optics, isDark) {
                    onLanguage(AppLanguage.EN)
                }
            }

            // Accent
            Text(Strings.t(language, "theme"), color = LocalDim.current, fontSize = 14.sp)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                hues.forEach { h ->
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .size(44.dp)
                            .bouncyClick { onAccent(h) }
                            .liquidGlass(optics, 22.dp, isDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color.hsl(h % 360f, 0.9f, 0.55f))
                                .border(
                                    width = if (kotlin.math.abs(((accentHue - h + 540f) % 360f) - 180f) < 1f) 2.dp else 0.dp,
                                    color = LocalTx.current,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }

            // Reference material presets.
            Text(
                if (language == AppLanguage.EN) "Glass presets" else "پیش‌تنظیم‌های شیشه",
                color = LocalDim.current,
                fontSize = 14.sp
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                glassPresets.forEach { (name, preset) ->
                    Chip(
                        text = name,
                        selected = optics == preset,
                        optics = optics,
                        isDark = isDark
                    ) { onOptics(preset) }
                }
            }

            // Optics sliders
            OpticSlider(
                label = Strings.t(language, "ior"),
                value = optics.ior,
                range = 1.1f..2.4f,
                isDark = isDark
            ) { onOptics(optics.copy(ior = it)) }

            OpticSlider(
                label = Strings.t(language, "thk"),
                value = optics.thickness,
                range = 4f..40f,
                isDark = isDark
            ) { onOptics(optics.copy(thickness = it)) }

            OpticSlider(
                label = Strings.t(language, "dsp"),
                value = optics.dispersion,
                range = 0f..1.5f,
                isDark = isDark
            ) { onOptics(optics.copy(dispersion = it)) }

            // Advanced optical controls ported from the reference studio.
            OpticSlider(
                label = if (language == AppLanguage.EN) "Bevel" else "پخ لبه",
                value = optics.bevel,
                range = 0f..1f,
                isDark = isDark
            ) { onOptics(optics.copy(bevel = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Frost" else "ماتی شیشه",
                value = optics.frost,
                range = 0f..0.8f,
                isDark = isDark
            ) { onOptics(optics.copy(frost = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Caustics" else "بازتاب نوری",
                value = optics.caustic,
                range = 0f..2f,
                isDark = isDark
            ) { onOptics(optics.copy(caustic = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Lens zoom" else "بزرگ‌نمایی عدسی",
                value = optics.lensZoom,
                range = 1f..1.5f,
                isDark = isDark
            ) { onOptics(optics.copy(lensZoom = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Specular" else "درخشش سطح",
                value = optics.specular,
                range = 0f..1f,
                isDark = isDark
            ) { onOptics(optics.copy(specular = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Fresnel" else "فرزنل",
                value = optics.fresnel,
                range = 0f..1f,
                isDark = isDark
            ) { onOptics(optics.copy(fresnel = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Edge border" else "نور لبه",
                value = optics.edgeBorder,
                range = 0f..1f,
                isDark = isDark
            ) { onOptics(optics.copy(edgeBorder = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Liquid motion" else "حرکت مایع",
                value = optics.liquidMotion,
                range = 0f..1f,
                isDark = isDark
            ) { onOptics(optics.copy(liquidMotion = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Tint density" else "غلظت رنگ",
                value = optics.tintDensity,
                range = 0f..0.8f,
                isDark = isDark
            ) { onOptics(optics.copy(tintDensity = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Contour softness" else "نرمی انحنا",
                value = optics.radiusMode,
                range = 0f..1f,
                isDark = isDark
            ) { onOptics(optics.copy(radiusMode = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Light azimuth" else "زاویه افقی نور",
                value = optics.lightAzimuth,
                range = 0f..360f,
                isDark = isDark
            ) { onOptics(optics.copy(lightAzimuth = it)) }

            OpticSlider(
                label = if (language == AppLanguage.EN) "Light elevation" else "زاویه عمودی نور",
                value = optics.lightElevation,
                range = 0f..90f,
                isDark = isDark
            ) { onOptics(optics.copy(lightElevation = it)) }

            Text(
                Strings.t(language, "note"),
                color = LocalDim.current,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun OpticSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    isDark: Boolean,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = LocalDim.current, fontSize = 14.sp)
            Text(
                "%.2f".format(value),
                color = LocalTx.current,
                fontSize = 14.sp
            )
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = LocalTx.current,
                activeTrackColor = LocalTx.current,
                inactiveTrackColor = LocalRail.current
            )
        )
    }
}
