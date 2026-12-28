package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class KeyGuardColors(
    val critical: Color,
    val weak: Color,
    val fair: Color,
    val strong: Color,
    val fortified: Color,
    val borderSubtle: Color,
    val surfaceElevated: Color,
    val textMuted: Color,
    val isDark: Boolean
)

val LocalKeyGuardColors = staticCompositionLocalOf {
    KeyGuardColors(
        critical = StrengthCriticalDark,
        weak = StrengthWeakDark,
        fair = StrengthFairDark,
        strong = StrengthStrongDark,
        fortified = StrengthFortifiedDark,
        borderSubtle = ObsidianBorder,
        surfaceElevated = ObsidianSurfaceElevated,
        textMuted = ObsidianTextMuted,
        isDark = true
    )
}

private val KeyGuardDarkColorScheme = darkColorScheme(
    primary = TealShieldDark,
    onPrimary = Color(0xFF042622),
    primaryContainer = TealContainerDark,
    onPrimaryContainer = TealShieldDark,
    secondary = SteelBlueDark,
    onSecondary = Color(0xFF0A1D38),
    secondaryContainer = SteelContainerDark,
    onSecondaryContainer = SteelBlueDark,
    tertiary = StrengthStrongDark,
    onTertiary = Color(0xFF052B1E),
    background = ObsidianBg,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = ObsidianTextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder,
    error = StrengthCriticalDark,
    onError = Color(0xFF2D0608)
)

private val KeyGuardLightColorScheme = lightColorScheme(
    primary = TealShieldLight,
    onPrimary = Color.White,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = Color(0xFF043B37),
    secondary = SteelBlueLight,
    onSecondary = Color.White,
    secondaryContainer = SteelContainerLight,
    onSecondaryContainer = Color(0xFF0E2C6E),
    tertiary = StrengthStrongLight,
    onTertiary = Color.White,
    background = DaylightBg,
    onBackground = DaylightTextPrimary,
    surface = DaylightSurface,
    onSurface = DaylightTextPrimary,
    surfaceVariant = DaylightSurfaceElevated,
    onSurfaceVariant = DaylightTextSecondary,
    surfaceContainerLowest = DaylightSurface,
    surfaceContainerLow = DaylightBg,
    surfaceContainer = DaylightSurfaceElevated,
    surfaceContainerHigh = DaylightSurfaceHighest,
    outline = DaylightBorder,
    outlineVariant = DaylightBorder,
    error = StrengthCriticalLight,
    onError = Color.White
)

private val KeyGuardShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KeyGuardTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KeyGuardDarkColorScheme else KeyGuardLightColorScheme
    val extendedColors = if (darkTheme) {
        KeyGuardColors(
            critical = StrengthCriticalDark,
            weak = StrengthWeakDark,
            fair = StrengthFairDark,
            strong = StrengthStrongDark,
            fortified = StrengthFortifiedDark,
            borderSubtle = ObsidianBorder,
            surfaceElevated = ObsidianSurfaceElevated,
            textMuted = ObsidianTextMuted,
            isDark = true
        )
    } else {
        KeyGuardColors(
            critical = StrengthCriticalLight,
            weak = StrengthWeakLight,
            fair = StrengthFairLight,
            strong = StrengthStrongLight,
            fortified = StrengthFortifiedLight,
            borderSubtle = DaylightBorder,
            surfaceElevated = DaylightSurfaceElevated,
            textMuted = DaylightTextMuted,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalKeyGuardColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = KeyGuardShapes,
            content = content
        )
    }
}
