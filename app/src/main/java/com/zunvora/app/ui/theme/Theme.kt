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
    primary = ZunCyanBright,
    onPrimary = Color(0xFF042235),
    primaryContainer = Color(0xFF0E3760),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = PokiYellow,
    onSecondary = PokiNavyInk,
    secondaryContainer = Color(0xFF3A2D06),
    onSecondaryContainer = Color(0xFFFEF08A),
    tertiary = PokiPlayGreen,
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
    primaryContainer = Color(0xFFD9F1FF),
    onPrimaryContainer = PokiNavyInk,
    secondary = PokiYellow,
    onSecondary = PokiNavyInk,
    secondaryContainer = Color(0xFFFFF4C2),
    onSecondaryContainer = PokiNavyInk,
    tertiary = PokiPlayGreen,
    onTertiary = Color.White,
    background = ZunBgLight,
    onBackground = PokiNavyInk,
    surface = ZunSurfaceLight,
    onSurface = ZunTextLight,
    surfaceVariant = ZunSurfaceVariantLight,
    onSurfaceVariant = ZunMutedLight,
    outline = ZunOutlineLight,
    error = ZunCoral,
    onError = Color.White
)

private val ZunvoraShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ZunvoraTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ZunvoraTypography,
        shapes = ZunvoraShapes,
        content = content
    )
}
