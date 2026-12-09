package com.zerocade.whodunit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object WhodunitColors {
    val BgDark = Color(0xFFF8F5EE) // Warm clean paper background
    val Surface = Color(0xFFFFFFFF) // Crisp card white
    val SurfaceElevated = Color(0xFFF0EBE0)
    val Ink = Color(0xFF1E1B24) // Crisp dark ink
    val Muted = Color(0xFF6B6575)
    val Line = Color(0xFFE2DACB)
    val Wall = Color(0xFF231F2B)

    val AccentCoral = Color(0xFFE54D42)
    val AccentCoralSoft = Color(0xFFFEECEB)
    val PrimaryPurple = Color(0xFF5B4BDB)
    val SelPurple = Color(0xFF6D28D9)
    val SelSoft = Color(0xFFEDE9FE)
    val OkGreen = Color(0xFF1F9D63)
    val OkGreenSoft = Color(0xFFE7F7EF)
    val GoldHint = Color(0xFFD97706)
    val GoldHintSoft = Color(0xFFFEF3C7)
    val PlaceBlue = Color(0xFF0284C7)
    val PlaceBlueSoft = Color(0xFFE0F2FE)

    val RoomPalette = listOf(
        Color(0xFFDD9254), // 0: wooden planks
        Color(0xFF5B9CE6), // 1: checkered tiles
        Color(0xFFE0637E), // 2: patterned carpet
        Color(0xFF94A0B2), // 3: stone flags
        Color(0xFFEAB354), // 4: parquet
        Color(0xFF54BA79)  // 5: rug
    )
}

private val LightScheme = lightColorScheme(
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
        colorScheme = LightScheme,
        content = content
    )
}
