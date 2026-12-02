package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TransitLightColorScheme = lightColorScheme(
    primary = RailCobalt,
    onPrimary = Color.White,
    primaryContainer = RailCobaltContainer,
    onPrimaryContainer = RailCobaltDark,
    secondary = SignalSaffron,
    onSecondary = Color.White,
    secondaryContainer = SignalSaffronContainer,
    onSecondaryContainer = Color(0xFF5C2800),
    tertiary = SignalEmerald,
    onTertiary = Color.White,
    tertiaryContainer = SignalEmeraldContainer,
    onTertiaryContainer = Color(0xFF003832),
    background = SurfaceCanvasLight,
    onBackground = InkPrimaryLight,
    surface = SurfaceCardLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = OutlineLight,
    outlineVariant = Color(0xFFE2E8F0)
)

private val TransitDarkColorScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = Color(0xFF002454),
    primaryContainer = Color(0xFF183668),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = NightSecondary,
    onSecondary = Color(0xFF422100),
    secondaryContainer = Color(0xFF523106),
    onSecondaryContainer = Color(0xFFFFDFB5),
    tertiary = NightTertiary,
    onTertiary = Color(0xFF003731),
    tertiaryContainer = Color(0xFF0B463F),
    onTertiaryContainer = Color(0xFFB2F0E8),
    background = NightCanvas,
    onBackground = NightOnSurface,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = NightOnSurfaceVariant,
    outline = NightOutline,
    outlineVariant = Color(0xFF1E2D4A)
)

private val TransitOledColorScheme = darkColorScheme(
    primary = OledPrimary,
    onPrimary = OledBlack,
    primaryContainer = Color(0xFF052E16),
    onPrimaryContainer = OledPrimary,
    secondary = OledSecondary,
    onSecondary = OledBlack,
    secondaryContainer = Color(0xFF332200),
    onSecondaryContainer = OledSecondary,
    tertiary = OledTertiary,
    onTertiary = OledBlack,
    tertiaryContainer = Color(0xFF05263B),
    onTertiaryContainer = OledTertiary,
    background = OledBlack,
    onBackground = OledText,
    surface = OledCard,
    onSurface = OledText,
    surfaceVariant = Color(0xFF10141A),
    onSurfaceVariant = OledTextMuted,
    outline = OledBorder,
    outlineVariant = Color(0xFF161C24)
)

@Composable
fun IndianTravelTheme(
    darkTheme: Boolean = false,
    oledMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        oledMode -> TransitOledColorScheme
        darkTheme -> TransitDarkColorScheme
        else -> TransitLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
