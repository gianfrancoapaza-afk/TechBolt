package com.example.techbolt_tecsup.ui.theme

import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorPalette = lightColors(
    primary = Orange500,
    primaryVariant = Orange700,
    secondary = Pink300,
    background = Background,
    surface = SurfaceColor,
    onPrimary = Color.White,
    onBackground = PrimaryText,
    onSurface = PrimaryText,
    error = ErrorColor
)

@Composable
fun TechBoltTecsupTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = LightColorPalette,
        typography = TechTypography,
        shapes = TechShapes,
        content = content
    )
}
