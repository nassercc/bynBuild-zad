package com.zad.dhakireen.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Emerald = Color(0xFF0F7A5A)
val DeepGreen = Color(0xFF0B3D2E)
val SoftGold = Color(0xFFC9A24B)
val WarmIvory = Color(0xFFFBF6E9)
val NightBg = Color(0xFF0E1512)

private val Light = lightColorScheme(
    primary = Emerald, onPrimary = Color.White,
    secondary = SoftGold, onSecondary = DeepGreen,
    background = WarmIvory, onBackground = DeepGreen,
    surface = WarmIvory, onSurface = DeepGreen,
)
private val Dark = darkColorScheme(
    primary = Color(0xFF3FBF97), onPrimary = DeepGreen,
    secondary = SoftGold, onSecondary = NightBg,
    background = NightBg, onBackground = WarmIvory,
    surface = Color(0xFF16201C), onSurface = WarmIvory,
)

@Composable
fun ZadTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
