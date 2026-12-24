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

private val AutoLinkDarkScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = ElectricBlueOnContainer,
    secondary = MirrorAmber,
    onSecondary = Color.White,
    secondaryContainer = MirrorAmberContainer,
    onSecondaryContainer = MirrorAmberOnContainer,
    tertiary = ActiveEmerald,
    onTertiary = Color(0xFF042216),
    tertiaryContainer = ActiveEmeraldContainer,
    onTertiaryContainer = Color(0xFFB7F8DB),
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = CarbonSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = CarbonSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = HairlineBorder,
    outlineVariant = Color(0xFF1D283A),
    error = AlertCoral,
    onError = Color.White,
    errorContainer = AlertCoralContainer,
    onErrorContainer = Color(0xFFFFD5D6),
)

private val AutoLinkLightScheme = lightColorScheme(
    primary = ElectricBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E8FF),
    onPrimaryContainer = Color(0xFF082D66),
    secondary = MirrorAmberDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE5D2),
    onSecondaryContainer = Color(0xFF4A1D03),
    tertiary = Color(0xFF0E9F68),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCCF5E4),
    onTertiaryContainer = Color(0xFF043822),
    background = DayBg,
    onBackground = DayTextPrimary,
    surface = DaySurface,
    onSurface = DayTextPrimary,
    surfaceVariant = DaySurfaceVariant,
    onSurfaceVariant = DayTextSecondary,
    outline = DayBorder,
    outlineVariant = Color(0xFFDCE4F0),
    error = Color(0xFFD9383E),
    onError = Color.White,
    errorContainer = Color(0xFFFFE2E3),
    onErrorContainer = Color(0xFF5A0A0D),
)

val AutoLinkShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun AutoLink5Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AutoLinkDarkScheme else AutoLinkLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AutoLinkTypography,
        shapes = AutoLinkShapes,
        content = content,
    )
}
