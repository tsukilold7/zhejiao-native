package com.zhejiao.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val C0 = Color(0xFF0A84FF)
val C1 = Color(0xFF34C759)
val C2 = Color(0xFFFF9500)
val C3 = Color(0xFFAF52DE)
val C4 = Color(0xFFFF2D55)
val C5 = Color(0xFF5856D6)
val C6 = Color(0xFF0D9488)
val Gem = Color(0xFFFF6B3D)
val Ink = Color(0xFF111827)

private val DarkColors = darkColorScheme(
    primary = C0,
    secondary = Gem,
    background = Color(0xFF0B1220),
    surface = Color(0xFF161C2C),
    surfaceVariant = Color(0xFF1F2937),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC)
)

private val LightColors = lightColorScheme(
    primary = C0,
    secondary = Gem,
    background = Color(0xFFF4F5F4),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEFF2F1),
    onBackground = Color(0xFF19211E),
    onSurface = Color(0xFF19211E)
)

@Composable
fun ZhejiaoTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
