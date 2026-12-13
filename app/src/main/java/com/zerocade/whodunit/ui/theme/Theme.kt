package com.zerocade.whodunit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object WhodunitColors {
    val BgDark = Color(0xFF1C1F2A)          // Semi-dark twilight slate background
    val Surface = Color(0xFF262A38)         // Elevated card surface
    val SurfaceElevated = Color(0xFF303546) // Secondary tile / pill surface
    val Ink = Color(0xFFF1F3F8)             // Soft crisp off-white text
    val Muted = Color(0xFFA3AAC0)           // Cool slate muted text
    val Line = Color(0xFF3B4154)            // Subtle card border
    val Wall = Color(0xFF12141C)            // Architectural room walls

    val AccentCoral = Color(0xFFF26B62)
    val AccentCoralSoft = Color(0xFF3B2226)
    val PrimaryPurple = Color(0xFF7C6BF2)
    val SelPurple = Color(0xFFA78BFA)
    val SelSoft = Color(0xFF2D284E)
    val OkGreen = Color(0xFF3ECF8E)
    val OkGreenSoft = Color(0xFF1D372E)
    val GoldHint = Color(0xFFFBBF24)
    val GoldHintSoft = Color(0xFF3A2E1A)
    val PlaceBlue = Color(0xFF38BDF8)
    val PlaceBlueSoft = Color(0xFF1B3244)

    val RoomPalette = listOf(
        Color(0xFFB9723F), // 0: wooden planks
        Color(0xFF4682CA), // 1: checkered tiles
        Color(0xFFC44C66), // 2: patterned carpet
        Color(0xFF7B8699), // 3: stone flags
        Color(0xFFCE983D), // 4: parquet
        Color(0xFF44A66A)  // 5: rug
    )
}

private val SemiDarkScheme = darkColorScheme(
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
        colorScheme = SemiDarkScheme,
        content = content
    )
}
