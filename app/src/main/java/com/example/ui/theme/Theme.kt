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
    primary = RailNavy,
    onPrimary = Color.White,
    primaryContainer = RailNavyContainer,
    onPrimaryContainer = RailNavyDark,
    secondary = SignalSaffron,
    onSecondary = Color.White,
    secondaryContainer = SignalSaffronContainer,
    onSecondaryContainer = OnSignalSaffronContainer,
    tertiary = SignalEmerald,
    onTertiary = Color.White,
    tertiaryContainer = SignalEmeraldContainer,
    onTertiaryContainer = OnSignalEmeraldContainer,
    background = StationIvory,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = OutlineSubtle,
    outlineVariant = Color(0xFFE5ECF3),
    error = AlertRose,
    onError = Color.White,
    errorContainer = AlertRoseContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF93C5FD),
    onPrimary = RailNavyDark,
    primaryContainer = Color(0xFF1D4368),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = SignalSaffronBright,
    onSecondary = Color(0xFF2B1002),
    secondaryContainer = Color(0xFF5A2508),
    onSecondaryContainer = Color(0xFFFFEDD5),
    tertiary = SignalEmeraldBright,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = NightCarriage,
    onBackground = NightInk,
    surface = NightCard,
    onSurface = NightInk,
    surfaceVariant = NightCardElevated,
    onSurfaceVariant = NightInkMuted,
    outline = NightOutline,
    outlineVariant = Color(0xFF1E3247),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TatkalTheme(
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
