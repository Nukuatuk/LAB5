package com.example.lab5.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF1E5DA8),
    onPrimary = Color.White,
    secondary = Color(0xFF526070),
    tertiary = Color(0xFFB05A00),
    surface = Color(0xFFFDFBFF),
    surfaceVariant = Color(0xFFE7EAF2)
)

@Composable
fun FlightSearchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
