package com.ecoponto.mobile.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors: ColorScheme = lightColorScheme(
    primary = EcoGreen,
    secondary = EcoGreenLight,
    background = EcoBackground,
    surface = EcoSurface,
    onPrimary = EcoSurface,
    onSecondary = EcoText,
    onBackground = EcoText,
    onSurface = EcoText,
    onSurfaceVariant = EcoMutedText,
    outline = EcoBorder,
    tertiary = EcoAccent
)

@Composable
fun EcopontoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
