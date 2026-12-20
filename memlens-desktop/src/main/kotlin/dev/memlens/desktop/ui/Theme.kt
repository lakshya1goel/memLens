package dev.memlens.desktop.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object MemLensPalette {
    val Background = Color(0xFF0C0E14)
    val BackgroundElevated = Color(0xFF12151F)
    val Surface = Color(0xFF171B27)
    val SurfaceVariant = Color(0xFF1E2331)
    val Outline = Color(0xFF2A3042)
    val OnSurface = Color(0xFFEEF0F6)
    val OnSurfaceMuted = Color(0xFF9AA3B8)

    val Violet = Color(0xFF9A86FF)
    val Indigo = Color(0xFF6C8BFF)
    val Teal = Color(0xFF34D6BE)
    val Amber = Color(0xFFFFB454)
    val Rose = Color(0xFFFF6B8A)
    val Green = Color(0xFF4ADE80)

    val ScreenGradient = Brush.verticalGradient(
        listOf(Color(0xFF0C0E14), Color(0xFF10131C), Color(0xFF0C0E14))
    )
}

private val MemLensColorScheme = darkColorScheme(
    primary = MemLensPalette.Violet,
    onPrimary = Color(0xFF14121F),
    secondary = MemLensPalette.Indigo,
    tertiary = MemLensPalette.Teal,
    background = MemLensPalette.Background,
    onBackground = MemLensPalette.OnSurface,
    surface = MemLensPalette.Surface,
    onSurface = MemLensPalette.OnSurface,
    surfaceVariant = MemLensPalette.SurfaceVariant,
    onSurfaceVariant = MemLensPalette.OnSurfaceMuted,
    outline = MemLensPalette.Outline,
    outlineVariant = MemLensPalette.Outline
)

@Composable
fun MemLensTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MemLensColorScheme,
        content = content
    )
}
