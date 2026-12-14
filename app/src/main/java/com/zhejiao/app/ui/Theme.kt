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

data class Skin(val id: String, val name: String, val color: Color)

val SKINS = listOf(
    Skin("blue", "海盐蓝", Color(0xFF0A84FF)),
    Skin("green", "翡翠绿", Color(0xFF10B981)),
    Skin("orange", "琥珀橘", Color(0xFFF97316)),
    Skin("pink", "珊瑚粉", Color(0xFFEC4899)),
    Skin("purple", "暮光紫", Color(0xFF8B5CF6))
)

fun skinColor(id: String): Color = SKINS.firstOrNull { it.id == id }?.color ?: C0

private fun darkColors(primary: Color) = darkColorScheme(
    primary = primary,
    secondary = Gem,
    background = Color(0xFF0B1220),
    surface = Color(0xFF161C2C),
    surfaceVariant = Color(0xFF1F2937),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC)
)

private fun lightColors(primary: Color) = lightColorScheme(
    primary = primary,
    secondary = Gem,
    background = Color(0xFFF4F5F4),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEFF2F1),
    onBackground = Color(0xFF19211E),
    onSurface = Color(0xFF19211E)
)

@Composable
fun ZhejiaoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    primary: Color = C0,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkColors(primary) else lightColors(primary),
        content = content
    )
}
