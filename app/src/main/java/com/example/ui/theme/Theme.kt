package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF003822),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = CyanSecondary,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = IndigoTertiary,
    onTertiary = Color(0xFF1E1B4B),
    tertiaryContainer = Color(0xFF312E81),
    onTertiaryContainer = Color(0xFFC7D2FE),
    background = CanvasDark,
    onBackground = TextHighEmphasis,
    surface = SurfaceDark,
    onSurface = TextHighEmphasis,
    surfaceVariant = SurfaceDarkVariant,
    onSurfaceVariant = TextMediumEmphasis,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceDarkVariant,
    surfaceContainerHighest = SurfaceDarkElevated,
    outline = BorderSubtle,
    outlineVariant = BorderMedium,
    error = CoralDanger,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF059669),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF065F46),
    secondary = Color(0xFF0891B2),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF155E75),
    tertiary = Color(0xFF6366F1),
    onTertiary = Color.White,
    background = CanvasLight,
    onBackground = TextLightHigh,
    surface = SurfaceLight,
    onSurface = TextLightHigh,
    surfaceVariant = SurfaceLightVariant,
    onSurfaceVariant = TextLightMedium,
    outline = BorderLight,
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun CodeQuestTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
