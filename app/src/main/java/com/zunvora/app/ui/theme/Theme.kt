package com.zunvora.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val XoDarkColorScheme =
  darkColorScheme(
    primary = XoGold,
    onPrimary = XoGoldText,
    secondary = XoSecondaryBtn,
    onSecondary = XoText,
    tertiary = XoBlue,
    background = XoBg,
    onBackground = XoText,
    surface = XoCard,
    onSurface = XoText,
    surfaceVariant = XoPanel,
    onSurfaceVariant = XoMuted,
    outline = XoBorder,
  )

@Composable
fun XOOnlineTheme(content: @Composable () -> Unit) {
  MaterialTheme(colorScheme = XoDarkColorScheme, typography = Typography, content = content)
}
