package com.example.bulu.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryColor = Color(0xFF7C3AED) // Deep Lavender
val SecondaryColor = Color(0xFF06B6D4) // Teal Cyan
val AccentColor = Color(0xFFEC4899) // Pink

val BackgroundDark = Color(0xFF0B0B14) // Deep Space Navy
val SurfaceDark = Color(0xFF161626) // Layered Navy
val TextPrimary = Color(0xFFF1F5F9) // Slate White
val TextSecondary = Color(0xFF94A3B8) // Slate Gray

val ColorCorrect = Color(0xFF10B981) // Emerald Green
val ColorIncorrect = Color(0xFFEF4444) // Bright Red
val ColorNeutral = Color(0xFF64748B) // Slate Neutral

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryColor,
    secondary = SecondaryColor,
    tertiary = AccentColor,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = Color(0xFF1E1E36),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryColor,
    secondary = SecondaryColor,
    tertiary = AccentColor,
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    outline = Color(0xFFE2E8F0)
)

@Composable
fun BuluTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(), // Standard typography, scalable later
        content = content
    )
}
