package com.example.mcfamily.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val McColorScheme = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = TextOnDark,
    primaryContainer = OrangeSoft,
    onPrimaryContainer = OrangePrimary,
    secondary = WellnessBlue,
    onSecondary = TextOnDark,
    tertiary = MemoryGradientEnd,
    onTertiary = TextOnDark,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = BackgroundLight,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = TextOnDark,
    outline = DividerColor
)

@Composable
fun McFamilyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = McColorScheme, typography = McTypography, content = content)
}
