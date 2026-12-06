package com.marcnunes.games.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple = Color(0xFF7C5CFF)
val Background = Color(0xFF0F1226)
val Surface = Color(0xFF1B1F3B)
val Accent = Color(0xFFFF5C8A)
val Mint = Color(0xFF37E2A9)

private val Colors = darkColorScheme(
    primary = Purple,
    secondary = Accent,
    background = Background,
    surface = Surface,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun GamesTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
