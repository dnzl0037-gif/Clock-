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

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

private val DarkColorScheme = darkColorScheme(
    primary = HorologyOrangeDark,
    onPrimary = Color(0xFF1A0902),
    primaryContainer = HorologyOrangeContainerDark,
    onPrimaryContainer = HorologyOnOrangeContainerDark,
    secondary = CreamInkSecondary,
    onSecondary = ObsidianBg,
    secondaryContainer = SlateSurfaceVariant,
    onSecondaryContainer = CreamInkPrimary,
    tertiary = FastestEmeraldDark,
    background = ObsidianBg,
    onBackground = CreamInkPrimary,
    surface = CharcoalSurface,
    onSurface = CreamInkPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = CreamInkSecondary,
    outline = SlateOutline,
    outlineVariant = Color(0xFF232631),
    error = SlowestCrimsonDark
)

private val LightColorScheme = lightColorScheme(
    primary = HorologyOrangeLight,
    onPrimary = Color.White,
    primaryContainer = HorologyOrangeContainerLight,
    onPrimaryContainer = HorologyOnOrangeContainerLight,
    secondary = InkSecondary,
    onSecondary = Color.White,
    secondaryContainer = StoneSurfaceVariant,
    onSecondaryContainer = InkPrimary,
    tertiary = FastestEmeraldLight,
    background = AlabasterBg,
    onBackground = InkPrimary,
    surface = IvorySurface,
    onSurface = InkPrimary,
    surfaceVariant = StoneSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = StoneOutline,
    outlineVariant = Color(0xFFE4E0D5),
    error = SlowestCrimsonLight
)

private val SimplyClockShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun SimplyClockTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SimplyClockTypography,
        shapes = SimplyClockShapes,
        content = content
    )
}
