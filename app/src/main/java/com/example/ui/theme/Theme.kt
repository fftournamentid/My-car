package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RedRouteLightColorScheme = lightColorScheme(
    primary = PrimaryRed,
    onPrimary = PureWhite,
    primaryContainer = SoftRoseSurface,
    onPrimaryContainer = SecondaryRed,
    secondary = SecondaryRed,
    onSecondary = PureWhite,
    secondaryContainer = LightBlushBackground,
    onSecondaryContainer = MainText,
    tertiary = SuccessGreen,
    onTertiary = PureWhite,
    tertiaryContainer = SuccessGreenLight,
    onTertiaryContainer = SuccessGreen,
    background = LightBlushBackground,
    onBackground = MainText,
    surface = PureWhite,
    onSurface = MainText,
    surfaceVariant = SubtleSurfaceGray,
    onSurfaceVariant = SecondaryText,
    outline = BorderGray,
    outlineVariant = BorderGray,
    error = SecondaryRed,
    onError = PureWhite
)

val RedRouteShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RedRouteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RedRouteLightColorScheme,
        typography = RedRouteTypography,
        shapes = RedRouteShapes,
        content = content
    )
}
