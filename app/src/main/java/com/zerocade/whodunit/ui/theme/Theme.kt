package com.zerocade.whodunit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object WhodunitColors {
    val BgDark = Color(0xFF0B0B10)
    val Surface = Color(0xFF16161C)
    val SurfaceElevated = Color(0xFF1F1F29)
    val Ink = Color(0xFFEEEEF0)
    val Muted = Color(0xFF9A9AA5)
    val Line = Color(0xFF2C2C36)
    val Wall = Color(0xFF17131F)

    val AccentCoral = Color(0xFFF26D66)
    val AccentCoralSoft = Color(0xFF33191B)
    val PrimaryPurple = Color(0xFFA855F7)
    val SelPurple = Color(0xFFC084FC)
    val SelSoft = Color(0xFF2A1D3B)
    val OkGreen = Color(0xFF6CC08C)
    val OkGreenSoft = Color(0xFF162C20)
    val GoldHint = Color(0xFFFBBF24)
    val GoldHintSoft = Color(0xFF332611)

    val RoomPalette = listOf(
        Color(0xFFA8693A), // 0: wooden planks
        Color(0xFF3F7CC4), // 1: checkered tiles
        Color(0xFFB8405C), // 2: patterned carpet
        Color(0xFF7F8796), // 3: stone flags
        Color(0xFFC99540), // 4: parquet
        Color(0xFF3F9D5E)  // 5: rug
    )
}

private val DarkScheme = darkColorScheme(
    primary = WhodunitColors.PrimaryPurple,
    onPrimary = Color.White,
    secondary = WhodunitColors.SelPurple,
    tertiary = WhodunitColors.AccentCoral,
    background = WhodunitColors.BgDark,
    onBackground = WhodunitColors.Ink,
    surface = WhodunitColors.Surface,
    onSurface = WhodunitColors.Ink,
    surfaceVariant = WhodunitColors.SurfaceElevated,
    onSurfaceVariant = WhodunitColors.Muted,
    outline = WhodunitColors.Line
)

@Composable
fun WhodunitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
