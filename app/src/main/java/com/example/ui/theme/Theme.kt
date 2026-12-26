package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BlazeDropColorScheme = darkColorScheme(
    primary = BlazeOrange,
    onPrimary = BgObsidian,
    primaryContainer = BlazeOrangeDark,
    onPrimaryContainer = TextPrimary,
    secondary = DiamondCyan,
    onSecondary = BgObsidian,
    secondaryContainer = DiamondCyanDim,
    onSecondaryContainer = DiamondCyan,
    tertiary = VictoryGold,
    onTertiary = BgObsidian,
    background = BgObsidian,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle,
    error = ZoneCrimson,
    onError = TextPrimary
)

private val BlazeDropShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun BlazeDropTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BlazeDropColorScheme,
        typography = BlazeDropTypography,
        shapes = BlazeDropShapes,
        content = content
    )
}
