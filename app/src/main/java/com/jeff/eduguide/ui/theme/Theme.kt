package com.jeff.eduguide.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val UniGuideLightColorScheme = lightColorScheme(
    primary = DeepGreen,
    onPrimary = PureWhite,
    primaryContainer = LightGreen,
    onPrimaryContainer = DeepGreen,
    secondary = MidGreen,
    onSecondary = PureWhite,
    secondaryContainer = LightGreen,
    onSecondaryContainer = DeepGreen,
    tertiary = PremiumGold,
    onTertiary = InkBlack,
    background = Creamy,
    onBackground = InkBlack,
    surface = PureWhite,
    onSurface = InkBlack,
    surfaceVariant = Creamy,
    onSurfaceVariant = SoftBlack,
    outline = CreamBorder,
    outlineVariant = CreamBorder,
    error = ErrorRed,
    onError = PureWhite
)

private val UniGuideDarkColorScheme = darkColorScheme(
    primary = MidGreen,
    onPrimary = PureWhite,
    secondary = LightGreen,
    onSecondary = InkBlack,
    background = androidx.compose.ui.graphics.Color(0xFF121212),
    onBackground = androidx.compose.ui.graphics.Color(0xFFFAFAFA),
    surface = androidx.compose.ui.graphics.Color(0xFF1E1E1E),
    onSurface = androidx.compose.ui.graphics.Color(0xFFFAFAFA),
    error = ErrorRed,
    onError = PureWhite
)

@Composable
fun EduGuideTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) UniGuideDarkColorScheme else UniGuideLightColorScheme,
        typography = UniGuideTypography,
        shapes = UniGuideShapes,
        content = content
    )
}