package com.palmterminal.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AccentCyan = Color(0xFF22D3EE)
val AccentBlue = Color(0xFF38BDF8)
val SuccessGreen = Color(0xFF34D399)
val BgTop = Color(0xFF0F172A)
val BgBottom = Color(0xFF1E293B)
val CardWhite = Color(0xFFFFFFFF)

private val TerminalColorScheme = darkColorScheme(
    primary = AccentCyan,
    secondary = AccentBlue,
    background = BgTop,
    surface = BgBottom,
    onPrimary = Color(0xFF04212B),
    onBackground = Color(0xFFE2E8F0),
    onSurface = Color(0xFFE2E8F0),
)

@Composable
fun PalmTerminalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TerminalColorScheme,
        typography = PalmTerminalTypography,
        content = content
    )
}
