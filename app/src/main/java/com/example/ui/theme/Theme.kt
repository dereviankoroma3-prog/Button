package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CherryPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF410004),
    secondary = AmberAccent,
    onSecondary = InkDark,
    secondaryContainer = Color(0xFFFFEEC2),
    onSecondaryContainer = Color(0xFF2D1C00),
    tertiary = EmeraldVictory,
    onTertiary = Color.White,
    background = WarmCream,
    onBackground = InkDark,
    surface = WarmCreamElevated,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFF3E9DE),
    onSurfaceVariant = InkMuted,
    outline = WarmBorder,
    outlineVariant = Color(0xFFE0D5C8)
)

private val DarkColorScheme = darkColorScheme(
    primary = CherryGlow,
    onPrimary = Color(0xFF4A060B),
    primaryContainer = CherryDark,
    onPrimaryContainer = Color(0xFFFFDAD9),
    secondary = GoldLegend,
    onSecondary = InkDark,
    secondaryContainer = Color(0xFF4B3800),
    onSecondaryContainer = Color(0xFFFFE082),
    tertiary = EmeraldVictory,
    onTertiary = Color(0xFF002116),
    background = DarkStudioBg,
    onBackground = DarkStudioInk,
    surface = DarkStudioSurface,
    onSurface = DarkStudioInk,
    surfaceVariant = Color(0xFF332C27),
    onSurfaceVariant = DarkStudioMuted,
    outline = Color(0xFF5E5249),
    outlineVariant = Color(0xFF3B332D)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun DontClickTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
