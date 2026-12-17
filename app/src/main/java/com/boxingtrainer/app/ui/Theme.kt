package com.boxingtrainer.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RoundRed = Color(0xFFE53935)
val RestGreen = Color(0xFF43A047)
val ReadyAmber = Color(0xFFFFB300)

private val Scheme = darkColorScheme(
    primary = RoundRed,
    onPrimary = Color.White,
    secondary = ReadyAmber,
    background = Color(0xFF0E0E10),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF1A1A1E),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF26262B),
    onSurfaceVariant = Color(0xFFB8B8C0)
)

@Composable
fun BoxingTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
