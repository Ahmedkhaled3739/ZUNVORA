package com.zunvora.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = ZunGold,
    onPrimary = ZunGoldDeep,
    primaryContainer = Color(0xFF3A2807),
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = ZunCyanBright,
    onSecondary = Color(0xFF042235),
    secondaryContainer = Color(0xFF0C3650),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = ZunViolet,
    onTertiary = Color.White,
    background = ZunBgDark,
    onBackground = ZunTextDark,
    surface = ZunSurfaceDark,
    onSurface = ZunTextDark,
    surfaceVariant = ZunSurfaceVariantDark,
    onSurfaceVariant = ZunMutedDark,
    outline = ZunOutlineDark,
    error = ZunCoral,
    onError = Color.White
)

private val LightColors = lightColorScheme(
    primary = ZunCyan,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF082F49),
    secondary = ZunGold,
    onSecondary = ZunGoldDeep,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = ZunViolet,
    onTertiary = Color.White,
    background = ZunBgLight,
    onBackground = ZunTextLight,
    surface = ZunSurfaceLight,
    onSurface = ZunTextLight,
    surfaceVariant = ZunSurfaceVariantLight,
    onSurfaceVariant = ZunMutedLight,
    outline = ZunOutlineLight,
    error = ZunCoral,
    onError = Color.White
)

private val ZunvoraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZunvoraTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ZunvoraTypography,
        shapes = ZunvoraShapes,
        content = content
    )
}
