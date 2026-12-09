package com.zerocade.whodunit.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.zerocade.whodunit.engine.AvatarStyle
import com.zerocade.whodunit.engine.BedCell
import com.zerocade.whodunit.engine.BedDir
import com.zerocade.whodunit.engine.BedPart
import com.zerocade.whodunit.engine.FurnitureType
import com.zerocade.whodunit.ui.theme.WhodunitColors

/**
 * Draws the seamless floor texture for room index [roomIndex] matching whodunit.css (.fl0..fl5).
 */
@Composable
fun RoomFloorCanvas(
    roomIndex: Int,
    palette: List<Color> = WhodunitColors.RoomPalette,
    modifier: Modifier = Modifier
) {
    val safePalette = palette.ifEmpty { WhodunitColors.RoomPalette }
    val baseColor = safePalette[roomIndex.coerceIn(0, safePalette.lastIndex)]
    Canvas(modifier = modifier) {
        drawRect(color = baseColor)
        val w = size.width
        val h = size.height
        when (roomIndex % 6) {
            0 -> { // Wooden planks
                val plankH = h / 4f
                for (i in 0..3) {
                    if (i % 2 == 0) {
                        drawRect(Color.White.copy(alpha = 0.05f), Offset(0f, i * plankH), Size(w, plankH))
                    }
                    drawLine(Color.Black.copy(alpha = 0.30f), Offset(0f, i * plankH), Offset(w, i * plankH), strokeWidth = 1.5f)
                    val seamX = if (i % 2 == 0) w * 0.25f else w * 0.75f
                    drawLine(Color.Black.copy(alpha = 0.22f), Offset(seamX, i * plankH), Offset(seamX, (i + 1) * plankH), strokeWidth = 1.5f)
                }
            }
            1 -> { // Checkered tiles
                val hw = w / 2f
                val hh = h / 2f
                val tint = Color.White.copy(alpha = 0.14f)
                drawRect(tint, Offset(0f, 0f), Size(hw, hh))
                drawRect(tint, Offset(hw, hh), Size(hw, hh))
            }
            2 -> { // Patterned carpet
                val stepX = w / 3f
                val stepY = h / 3f
                for (r in 0..2) {
                    for (c in 0..2) {
                        drawCircle(Color(0xFFFFD696).copy(alpha = 0.28f), radius = w * 0.045f, center = Offset((c + 0.25f) * stepX, (r + 0.25f) * stepY))
                        drawCircle(Color.Black.copy(alpha = 0.18f), radius = w * 0.075f, center = Offset((c + 0.7f) * stepX, (r + 0.7f) * stepY))
                    }
                }
            }
            3 -> { // Stone flags
                val hw = w / 2f
                val hh = h / 2f
                drawLine(Color.Black.copy(alpha = 0.35f), Offset(0f, hh), Offset(w, hh), strokeWidth = 2f)
                drawLine(Color.Black.copy(alpha = 0.35f), Offset(hw, 0f), Offset(hw, h), strokeWidth = 2f)
                drawCircle(Color.White.copy(alpha = 0.08f), radius = w * 0.22f, center = Offset(hw * 0.6f, hh * 0.6f))
                drawCircle(Color.White.copy(alpha = 0.08f), radius = w * 0.22f, center = Offset(hw * 1.6f, hh * 1.6f))
            }
            4 -> { // Parquet diagonal weave
                val step = w * 0.25f
                for (i in -4..6) {
                    val x0 = i * step
                    drawLine(Color.Black.copy(alpha = 0.22f), Offset(x0, 0f), Offset(x0 + h, h), strokeWidth = 1.5f)
                    drawLine(Color.White.copy(alpha = 0.08f), Offset(x0 + h, 0f), Offset(x0, h), strokeWidth = 1.5f)
                }
            }
            5 -> { // Woven rug
                val step = h / 6f
                for (i in 0..5) {
                    drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, i * step), Offset(w, i * step), strokeWidth = 2f)
                    drawLine(Color.Black.copy(alpha = 0.14f), Offset(i * (w / 6f), 0f), Offset(i * (w / 6f), h), strokeWidth = 2f)
                }
            }
        }
    }
}

/**
 * Draws the vibrant color furniture icons matching ui.js.
 */
@Composable
fun FurnitureArt(
    type: FurnitureType,
    bedCell: BedCell? = null,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val outline = Color(0xFF2A1A10).copy(alpha = alpha)

        when (type) {
            FurnitureType.CHAIR -> {
                val p = 2f * u
                scale(scaleX = 1f, scaleY = 1f) {
                    // Backrest
                    drawRoundRect(
                        color = Color(0xFFA0602F).copy(alpha = alpha),
                        topLeft = Offset(7f * u, 3f * u),
                        size = Size(10f * u, 9f * u),
                        cornerRadius = CornerRadius(1.5f * u)
                    )
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(7f * u, 3f * u),
                        size = Size(10f * u, 9f * u),
                        cornerRadius = CornerRadius(1.5f * u),
                        style = Stroke(width = 1f * u)
                    )
                    // Highlight stripe
                    drawLine(Color(0xFFC98A52).copy(alpha = alpha), Offset(9f * u, 5.5f * u), Offset(15f * u, 5.5f * u), strokeWidth = 1.2f * u, cap = StrokeCap.Round)
                    // Legs
                    drawLine(Color(0xFF6E3E1C).copy(alpha = alpha), Offset(7.5f * u, 15f * u), Offset(7.5f * u, 21f * u), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
                    drawLine(Color(0xFF6E3E1C).copy(alpha = alpha), Offset(16.5f * u, 15f * u), Offset(16.5f * u, 21f * u), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
                    // Seat cushion
                    drawRoundRect(
                        color = Color(0xFFE05A4F).copy(alpha = alpha),
                        topLeft = Offset(5f * u, 11.5f * u),
                        size = Size(14f * u, 4f * u),
                        cornerRadius = CornerRadius(1.4f * u)
                    )
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(5f * u, 11.5f * u),
                        size = Size(14f * u, 4f * u),
                        cornerRadius = CornerRadius(1.4f * u),
                        style = Stroke(width = 1f * u)
                    )
                }
                val _unused = p
            }

            FurnitureType.TABLE -> {
                val legColor = Color(0xFF8A5523).copy(alpha = alpha)
                drawLine(legColor, Offset(5.5f * u, 11f * u), Offset(5.5f * u, 21f * u), strokeWidth = 2.4f * u, cap = StrokeCap.Round)
                drawLine(legColor, Offset(18.5f * u, 11f * u), Offset(18.5f * u, 21f * u), strokeWidth = 2.4f * u, cap = StrokeCap.Round)
                drawLine(legColor, Offset(5.5f * u, 16f * u), Offset(18.5f * u, 16f * u), strokeWidth = 1.5f * u)
                // Tabletop
                drawRect(Color(0xFFC98A45).copy(alpha = alpha), Offset(2.5f * u, 8f * u), Size(19f * u, 3.5f * u))
                drawRect(outline, Offset(2.5f * u, 8f * u), Size(19f * u, 3.5f * u), style = Stroke(width = 1f * u))
                drawLine(Color(0xFFE4AD6C).copy(alpha = alpha), Offset(4f * u, 9.6f * u), Offset(20f * u, 9.6f * u), strokeWidth = 1f * u, cap = StrokeCap.Round)
                // Cup & teapot lid
                drawRect(Color(0xFFF8FAFC).copy(alpha = alpha), Offset(10f * u, 5.5f * u), Size(4f * u, 2.5f * u))
                drawRect(outline, Offset(10f * u, 5.5f * u), Size(4f * u, 2.5f * u), style = Stroke(width = 0.8f * u))
                drawCircle(Color(0xFFEF4444).copy(alpha = alpha), radius = 1.4f * u, center = Offset(12f * u, 5.2f * u))
            }

            FurnitureType.PLANT -> {
                val leafStroke = Color(0xFF14301C).copy(alpha = alpha)
                // Left leaf
                val leftLeaf = Path().apply {
                    moveTo(12f * u, 14f * u)
                    cubicTo(8f * u, 13f * u, 5.3f * u, 10f * u, 5.8f * u, 5.3f * u)
                    cubicTo(9.4f * u, 5.8f * u, 12f * u, 8.9f * u, 12f * u, 14f * u)
                    close()
                }
                drawPath(leftLeaf, Color(0xFF22C55E).copy(alpha = alpha))
                drawPath(leftLeaf, leafStroke, style = Stroke(width = 1f * u, join = StrokeJoin.Round))

                // Right leaf
                val rightLeaf = Path().apply {
                    moveTo(12f * u, 14f * u)
                    cubicTo(16f * u, 13f * u, 18.7f * u, 10f * u, 18.2f * u, 5.3f * u)
                    cubicTo(14.6f * u, 5.8f * u, 12f * u, 8.9f * u, 12f * u, 14f * u)
                    close()
                }
                drawPath(rightLeaf, Color(0xFF16A34A).copy(alpha = alpha))
                drawPath(rightLeaf, leafStroke, style = Stroke(width = 1f * u, join = StrokeJoin.Round))

                // Center leaf
                val midLeaf = Path().apply {
                    moveTo(12f * u, 14f * u)
                    cubicTo(10.6f * u, 10.8f * u, 11.4f * u, 6.6f * u, 12f * u, 3.5f * u)
                    cubicTo(13.6f * u, 6.1f * u, 13.6f * u, 10.5f * u, 12f * u, 14f * u)
                    close()
                }
                drawPath(midLeaf, Color(0xFF4ADE80).copy(alpha = alpha))
                drawPath(midLeaf, leafStroke, style = Stroke(width = 1f * u, join = StrokeJoin.Round))

                // Terracotta pot
                val potStroke = Color(0xFF5A2A12).copy(alpha = alpha)
                val pot = Path().apply {
                    moveTo(7.3f * u, 15.2f * u)
                    lineTo(16.7f * u, 15.2f * u)
                    lineTo(15.3f * u, 21.5f * u)
                    lineTo(8.7f * u, 21.5f * u)
                    close()
                }
                drawPath(pot, Color(0xFFD9773B).copy(alpha = alpha))
                drawPath(pot, potStroke, style = Stroke(width = 1f * u, join = StrokeJoin.Round))
                drawRoundRect(Color(0xFFEC8C4C).copy(alpha = alpha), Offset(6.5f * u, 13f * u), Size(11f * u, 2.6f * u), CornerRadius(0.8f * u))
                drawRoundRect(potStroke, Offset(6.5f * u, 13f * u), Size(11f * u, 2.6f * u), CornerRadius(0.8f * u), style = Stroke(width = 1f * u))
            }

            FurnitureType.SHELF -> {
                drawRoundRect(Color(0xFF7A4A22).copy(alpha = alpha), Offset(4f * u, 2.5f * u), Size(16f * u, 19f * u), CornerRadius(1f * u))
                drawRoundRect(outline, Offset(4f * u, 2.5f * u), Size(16f * u, 19f * u), CornerRadius(1f * u), style = Stroke(width = 1f * u))
                drawRect(Color(0xFF3A2414).copy(alpha = alpha), Offset(5.5f * u, 4f * u), Size(13f * u, 6.6f * u))
                drawRect(Color(0xFF3A2414).copy(alpha = alpha), Offset(5.5f * u, 12.2f * u), Size(13f * u, 7.8f * u))

                // Top shelf books
                val topBooks = listOf(
                    Triple(6.2f, 5.0f, 5.6f) to Color(0xFFEF4444),
                    Triple(8.4f, 5.7f, 4.9f) to Color(0xFF3B82F6),
                    Triple(10.6f, 4.8f, 5.8f) to Color(0xFFF59E0B),
                    Triple(14.0f, 5.4f, 5.2f) to Color(0xFF22C55E)
                )
                topBooks.forEach { (dims, col) ->
                    drawRect(col.copy(alpha = alpha), Offset(dims.first * u, dims.second * u), Size(2f * u, dims.third * u))
                }
                // Bottom shelf books
                val botBooks = listOf(
                    Triple(6.4f, 13.6f, 6.4f) to Color(0xFFA855F7),
                    Triple(8.9f, 14.4f, 5.6f) to Color(0xFF14B8A6),
                    Triple(13.6f, 13.2f, 6.8f) to Color(0xFFEC4899),
                    Triple(16.2f, 14.6f, 5.4f) to Color(0xFFFACC15)
                )
                botBooks.forEach { (dims, col) ->
                    drawRect(col.copy(alpha = alpha), Offset(dims.first * u, dims.second * u), Size(2.1f * u, dims.third * u))
                }
            }

            FurnitureType.BED -> {
                val part = bedCell?.part ?: BedPart.HEAD
                val angle = if (bedCell?.dir == BedDir.V) 90f else 0f
                rotate(degrees = angle) {
                    val bedStroke = Color(0xFF1D2433).copy(alpha = alpha)
                    val wood = Color(0xFF8A5A2B).copy(alpha = alpha)
                    val sheet = Color(0xFFF1EDE4).copy(alpha = alpha)
                    val blanket = Color(0xFF3B82F6).copy(alpha = alpha)
                    if (part == BedPart.HEAD) {
                        drawRoundRect(wood, Offset(2f * u, 2.5f * u), Size(22f * u, 19f * u), CornerRadius(2f * u))
                        drawRoundRect(bedStroke, Offset(2f * u, 2.5f * u), Size(22f * u, 19f * u), CornerRadius(2f * u), style = Stroke(width = 1f * u))
                        drawRect(sheet, Offset(5.5f * u, 4.5f * u), Size(18.5f * u, 15f * u))
                        drawRoundRect(Color.White.copy(alpha = alpha), Offset(7f * u, 6f * u), Size(6.5f * u, 12f * u), CornerRadius(2f * u))
                        drawRoundRect(bedStroke, Offset(7f * u, 6f * u), Size(6.5f * u, 12f * u), CornerRadius(2f * u), style = Stroke(width = 0.8f * u))
                        drawRect(blanket, Offset(16f * u, 4.5f * u), Size(8f * u, 15f * u))
                        drawLine(Color(0xFFBFDBFE).copy(alpha = alpha), Offset(17.2f * u, 4.5f * u), Offset(17.2f * u, 19.5f * u), strokeWidth = 1.6f * u)
                    } else {
                        drawRoundRect(wood, Offset(0f, 2.5f * u), Size(22f * u, 19f * u), CornerRadius(2f * u))
                        drawRoundRect(bedStroke, Offset(0f, 2.5f * u), Size(22f * u, 19f * u), CornerRadius(2f * u), style = Stroke(width = 1f * u))
                        drawRect(blanket, Offset(0f, 4.5f * u), Size(20f * u, 15f * u))
                        drawLine(Color(0xFF60A5FA).copy(alpha = alpha), Offset(6f * u, 4.5f * u), Offset(6f * u, 19.5f * u), strokeWidth = 1.2f * u)
                        drawLine(Color(0xFF60A5FA).copy(alpha = alpha), Offset(13f * u, 4.5f * u), Offset(13f * u, 19.5f * u), strokeWidth = 1.2f * u)
                    }
                }
            }
        }
    }
}

/**
 * Draws the full 2-square horizontal bed preview for the Legend.
 */
@Composable
fun WideBedLegendArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = size.height / 24f
        val bedStroke = Color(0xFF1D2433)
        val wood = Color(0xFF8A5A2B)
        drawRoundRect(wood, Offset(2f * u, 2.5f * u), Size(44f * u, 19f * u), CornerRadius(2f * u))
        drawRoundRect(bedStroke, Offset(2f * u, 2.5f * u), Size(44f * u, 19f * u), CornerRadius(2f * u), style = Stroke(width = 1f * u))
        drawRect(Color(0xFFF1EDE4), Offset(5.5f * u, 4.5f * u), Size(14f * u, 15f * u))
        drawRoundRect(Color.White, Offset(7f * u, 6f * u), Size(6.5f * u, 12f * u), CornerRadius(2f * u))
        drawRoundRect(bedStroke, Offset(7f * u, 6f * u), Size(6.5f * u, 12f * u), CornerRadius(2f * u), style = Stroke(width = 0.8f * u))
        drawRect(Color(0xFF3B82F6), Offset(16f * u, 4.5f * u), Size(28f * u, 15f * u))
        drawLine(Color(0xFFBFDBFE), Offset(17.2f * u, 4.5f * u), Offset(17.2f * u, 19.5f * u), strokeWidth = 1.6f * u)
        drawLine(Color(0xFF60A5FA), Offset(30f * u, 4.5f * u), Offset(30f * u, 19.5f * u), strokeWidth = 1.2f * u)
        drawLine(Color(0xFF60A5FA), Offset(37f * u, 4.5f * u), Offset(37f * u, 19.5f * u), strokeWidth = 1.2f * u)
    }
}

/**
 * Draws the cartoon suspect avatar matching ui.js.
 */
@Composable
fun SuspectAvatar(
    style: AvatarStyle,
    ringColor: Color = Color.White,
    ringWidthDp: Float = 2f,
    dimmed: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(style.bgHex).copy(alpha = if (dimmed) 0.55f else 1f))
            .border(ringWidthDp.dp, ringColor, CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val u = size.minDimension / 40f
            val hairColor = Color(style.hairHex)
            val skinColor = Color(style.skinHex)
            val shirtColor = Color(style.shirtHex)
            val accentColor = Color(style.accentHex)

            // Back hair silhouettes
            when (style.hairStyle) {
                2 -> { // Long flowing hair
                    drawRoundRect(
                        color = hairColor,
                        topLeft = Offset(10.2f * u, 6.5f * u),
                        size = Size(19.6f * u, 24.5f * u),
                        cornerRadius = CornerRadius(9.5f * u)
                    )
                }
                8 -> { // Shoulder-length bob
                    drawRoundRect(
                        color = hairColor,
                        topLeft = Offset(10.6f * u, 7.2f * u),
                        size = Size(18.8f * u, 17.5f * u),
                        cornerRadius = CornerRadius(8.5f * u)
                    )
                }
                6 -> { // Twin space buns
                    drawCircle(hairColor, radius = 3.8f * u, center = Offset(12.2f * u, 9.2f * u))
                    drawCircle(hairColor, radius = 3.8f * u, center = Offset(27.8f * u, 9.2f * u))
                }
            }

            // Shoulders / shirt
            val shirt = Path().apply {
                moveTo(5f * u, 40f * u)
                cubicTo(5f * u, 32f * u, 11.5f * u, 27.5f * u, 20f * u, 27.5f * u)
                cubicTo(28.5f * u, 27.5f * u, 35f * u, 32f * u, 35f * u, 40f * u)
                close()
            }
            drawPath(shirt, shirtColor)

            // Outfit details (collar+tie, bowtie, scarf, lapels)
            when (style.outfitStyle) {
                1 -> { // White collar + colorful tie
                    val collarL = Path().apply {
                        moveTo(16.5f * u, 27.5f * u); lineTo(20f * u, 31f * u); lineTo(15f * u, 31.5f * u); close()
                    }
                    val collarR = Path().apply {
                        moveTo(23.5f * u, 27.5f * u); lineTo(20f * u, 31f * u); lineTo(25f * u, 31.5f * u); close()
                    }
                    drawPath(collarL, Color.White)
                    drawPath(collarR, Color.White)
                    val tie = Path().apply {
                        moveTo(19f * u, 30.5f * u); lineTo(21f * u, 30.5f * u); lineTo(21.6f * u, 38.5f * u); lineTo(20f * u, 40f * u); lineTo(18.4f * u, 38.5f * u); close()
                    }
                    drawPath(tie, accentColor)
                }
                2 -> { // Bowtie
                    val bowL = Path().apply {
                        moveTo(20f * u, 29.8f * u); lineTo(16f * u, 28f * u); lineTo(16f * u, 31.6f * u); close()
                    }
                    val bowR = Path().apply {
                        moveTo(20f * u, 29.8f * u); lineTo(24f * u, 28f * u); lineTo(24f * u, 31.6f * u); close()
                    }
                    drawPath(bowL, accentColor)
                    drawPath(bowR, accentColor)
                    drawCircle(accentColor, radius = 1.1f * u, center = Offset(20f * u, 29.8f * u))
                }
                3 -> { // Cozy scarf
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(14.5f * u, 26.8f * u),
                        size = Size(11f * u, 3.8f * u),
                        cornerRadius = CornerRadius(1.8f * u)
                    )
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(21.2f * u, 29f * u),
                        size = Size(3.6f * u, 9f * u),
                        cornerRadius = CornerRadius(1.4f * u)
                    )
                }
                4 -> { // Jacket lapels + inner shirt V
                    val inner = Path().apply {
                        moveTo(16.8f * u, 27.6f * u); lineTo(23.2f * u, 27.6f * u); lineTo(20f * u, 35.5f * u); close()
                    }
                    drawPath(inner, Color(0xFFF8FAFC))
                }
            }

            // Neck
            drawRect(skinColor, Offset(17f * u, 25f * u), Size(6f * u, 4.5f * u))

            // Face
            drawCircle(skinColor, radius = 8f * u, center = Offset(20f * u, 18f * u))

            // Face / Ear details
            when (style.detail) {
                1 -> { // Rosy cheeks
                    drawCircle(Color(0xFFF43F5E).copy(alpha = 0.28f), radius = 1.8f * u, center = Offset(15.2f * u, 20.6f * u))
                    drawCircle(Color(0xFFF43F5E).copy(alpha = 0.28f), radius = 1.8f * u, center = Offset(24.8f * u, 20.6f * u))
                }
                2 -> { // Freckles
                    val freckleCol = Color(0xFF7C3F23).copy(alpha = 0.45f)
                    listOf(14.8f to 20.2f, 16f to 20.8f, 24f to 20.8f, 25.2f to 20.2f).forEach { (fx, fy) ->
                        drawCircle(freckleCol, radius = 0.45f * u, center = Offset(fx * u, fy * u))
                    }
                }
                3 -> { // Gold earrings
                    drawCircle(Color(0xFFFACC15), radius = 1.0f * u, center = Offset(11.6f * u, 20.2f * u))
                    drawCircle(Color(0xFFFACC15), radius = 1.0f * u, center = Offset(28.4f * u, 20.2f * u))
                }
            }

            // Facial hair
            when (style.facialHair) {
                1 -> { // Full beard
                    val beard = Path().apply {
                        moveTo(12.6f * u, 19.5f * u)
                        cubicTo(13.4f * u, 25f * u, 16.6f * u, 27.5f * u, 20f * u, 27.5f * u)
                        cubicTo(23.4f * u, 27.5f * u, 26.6f * u, 25f * u, 27.4f * u, 19.5f * u)
                        cubicTo(25.8f * u, 21.6f * u, 23.1f * u, 22.3f * u, 20f * u, 22.3f * u)
                        cubicTo(16.9f * u, 22.3f * u, 14.2f * u, 21.6f * u, 12.6f * u, 19.5f * u)
                        close()
                    }
                    drawPath(beard, hairColor)
                }
                2 -> { // Handlebar / neat mustache
                    val stache = Path().apply {
                        moveTo(16.4f * u, 21.2f * u)
                        quadraticTo(18.2f * u, 19.8f * u, 20f * u, 20.9f * u)
                        quadraticTo(21.8f * u, 19.8f * u, 23.6f * u, 21.2f * u)
                        quadraticTo(21.8f * u, 22.0f * u, 20f * u, 21.5f * u)
                        quadraticTo(18.2f * u, 22.0f * u, 16.4f * u, 21.2f * u)
                        close()
                    }
                    drawPath(stache, hairColor)
                }
                3 -> { // Goatee
                    val goatee = Path().apply {
                        moveTo(18.2f * u, 23.8f * u)
                        lineTo(21.8f * u, 23.8f * u)
                        quadraticTo(21.2f * u, 26.8f * u, 20f * u, 27.0f * u)
                        quadraticTo(18.8f * u, 26.8f * u, 18.2f * u, 23.8f * u)
                        close()
                    }
                    drawPath(goatee, hairColor)
                }
            }

            // Front hair (unless bald = 10)
            when (style.hairStyle) {
                4 -> { // Curly puffs
                    listOf(13f to 13f, 15.5f to 10f, 20f to 8.8f, 24.5f to 10f, 27f to 13f).forEach { (cx, cy) ->
                        drawCircle(hairColor, radius = 3.3f * u, center = Offset(cx * u, cy * u))
                    }
                }
                7 -> { // Spiky hair
                    val spikes = Path().apply {
                        moveTo(12f * u, 16f * u)
                        lineTo(13.5f * u, 9.5f * u); lineTo(16.5f * u, 12f * u)
                        lineTo(20f * u, 7.5f * u); lineTo(23.5f * u, 12f * u)
                        lineTo(26.5f * u, 9.5f * u); lineTo(28f * u, 16f * u)
                        quadraticTo(24f * u, 12.5f * u, 20f * u, 13f * u)
                        quadraticTo(16f * u, 12.5f * u, 12f * u, 16f * u)
                        close()
                    }
                    drawPath(spikes, hairColor)
                }
                9 -> { // Pompadour / quiff
                    drawCircle(hairColor, radius = 4.2f * u, center = Offset(21.5f * u, 10.2f * u))
                    drawRoundRect(hairColor, Offset(13.2f * u, 9.2f * u), Size(13f * u, 4.5f * u), CornerRadius(2.2f * u))
                }
                10 -> { // Bald with subtle sheen
                    drawCircle(Color.White.copy(alpha = 0.25f), radius = 1.4f * u, center = Offset(17.5f * u, 12.2f * u))
                }
                11 -> { // Wavy curls + side part
                    listOf(12.8f to 14.5f, 15.2f to 11.2f, 19.2f to 10.2f, 23.6f to 10.6f, 27.1f to 13.8f).forEach { (cx, cy) ->
                        drawCircle(hairColor, radius = 2.9f * u, center = Offset(cx * u, cy * u))
                    }
                }
                else -> {
                    val frontHair = Path().apply {
                        when (style.hairStyle) {
                            1 -> {
                                moveTo(12f * u, 18f * u)
                                cubicTo(11.5f * u, 11.5f * u, 15f * u, 8f * u, 20f * u, 8f * u)
                                cubicTo(25.5f * u, 8f * u, 28.5f * u, 11.5f * u, 28f * u, 18f * u)
                                cubicTo(27f * u, 15f * u, 25f * u, 13f * u, 22f * u, 12.5f * u)
                                cubicTo(20f * u, 14.5f * u, 16f * u, 15.5f * u, 12f * u, 18f * u)
                            }
                            5 -> {
                                moveTo(12.5f * u, 15.5f * u)
                                cubicTo(13.5f * u, 11.5f * u, 16.5f * u, 9f * u, 20f * u, 9f * u)
                                cubicTo(23.5f * u, 9f * u, 26.5f * u, 11.5f * u, 27.5f * u, 15.5f * u)
                                cubicTo(25.5f * u, 14f * u, 23f * u, 13.3f * u, 20f * u, 13.3f * u)
                                cubicTo(17f * u, 13.3f * u, 14.5f * u, 14f * u, 12.5f * u, 15.5f * u)
                            }
                            else -> {
                                moveTo(12f * u, 17f * u)
                                cubicTo(12f * u, 11f * u, 15.5f * u, 8f * u, 20f * u, 8f * u)
                                cubicTo(24.5f * u, 8f * u, 28f * u, 11f * u, 28f * u, 17f * u)
                                cubicTo(26f * u, 14f * u, 23f * u, 12.5f * u, 20f * u, 12.5f * u)
                                cubicTo(17f * u, 12.5f * u, 14f * u, 14f * u, 12f * u, 17f * u)
                            }
                        }
                        close()
                    }
                    drawPath(frontHair, hairColor)
                    if (style.hairStyle == 3) {
                        drawCircle(hairColor, radius = 3.6f * u, center = Offset(20f * u, 7.5f * u))
                    }
                }
            }

            // Hats & Headwear
            when (style.hatStyle) {
                1 -> { // Detective Fedora
                    drawRoundRect(accentColor, Offset(13.5f * u, 6.2f * u), Size(13f * u, 6.2f * u), CornerRadius(2.2f * u))
                    drawRect(Color(0xFF1E1B24), Offset(13.5f * u, 10.2f * u), Size(13f * u, 1.4f * u))
                    drawRoundRect(accentColor, Offset(10f * u, 11.4f * u), Size(20f * u, 2.0f * u), CornerRadius(1f * u))
                }
                2 -> { // Beret
                    drawOval(accentColor, Offset(12.2f * u, 7.0f * u), Size(16f * u, 6.2f * u))
                    drawLine(accentColor, Offset(20f * u, 6.0f * u), Offset(20.6f * u, 7.4f * u), strokeWidth = 1.2f * u, cap = StrokeCap.Round)
                }
                3 -> { // Knit Beanie
                    drawArc(accentColor, 180f, 180f, true, Offset(12.2f * u, 7.4f * u), Size(15.6f * u, 10f * u))
                    drawRoundRect(accentColor, Offset(11.6f * u, 11.4f * u), Size(16.8f * u, 2.6f * u), CornerRadius(1.2f * u))
                    drawCircle(Color.White, radius = 1.8f * u, center = Offset(20f * u, 6.6f * u))
                }
                4 -> { // Headband
                    drawArc(accentColor, 195f, 150f, false, Offset(12.2f * u, 10.2f * u), Size(15.6f * u, 13f * u), style = Stroke(width = 1.8f * u, cap = StrokeCap.Round))
                }
            }

            // Eyes
            val eyeColor = Color(0xFF1B1B22)
            drawCircle(eyeColor, radius = 1.15f * u, center = Offset(17f * u, 18.6f * u))
            drawCircle(eyeColor, radius = 1.15f * u, center = Offset(23f * u, 18.6f * u))

            // Mouth / Expression
            val mouthColor = Color(0xFF6B2E22)
            when (style.expression) {
                1 -> { // Sly smirk
                    val smirk = Path().apply {
                        moveTo(18.0f * u, 22.4f * u)
                        quadraticTo(20.8f * u, 23.0f * u, 22.8f * u, 21.6f * u)
                    }
                    drawPath(smirk, mouthColor, style = Stroke(width = 1.1f * u, cap = StrokeCap.Round))
                }
                2 -> { // Surprised 'o'
                    drawCircle(mouthColor, radius = 1.1f * u, center = Offset(20f * u, 22.6f * u), style = Stroke(width = 1.0f * u))
                }
                3 -> { // Serious straight line
                    drawLine(mouthColor, Offset(18f * u, 22.4f * u), Offset(22f * u, 22.4f * u), strokeWidth = 1.1f * u, cap = StrokeCap.Round)
                }
                else -> { // Warm smile
                    val smile = Path().apply {
                        moveTo(17.6f * u, 22.2f * u)
                        quadraticTo(20f * u, 23.6f * u, 22.4f * u, 22.2f * u)
                    }
                    drawPath(smile, mouthColor, style = Stroke(width = 1.1f * u, cap = StrokeCap.Round))
                }
            }

            // Eyewear
            val frame = Color(0xFF111111)
            when (style.eyewear) {
                1 -> { // Round glasses
                    drawCircle(frame, radius = 2.5f * u, center = Offset(17f * u, 18.6f * u), style = Stroke(width = 0.9f * u))
                    drawCircle(frame, radius = 2.5f * u, center = Offset(23f * u, 18.6f * u), style = Stroke(width = 0.9f * u))
                    drawLine(frame, Offset(19.5f * u, 18.6f * u), Offset(20.5f * u, 18.6f * u), strokeWidth = 0.9f * u)
                }
                2 -> { // Square glasses
                    drawRoundRect(frame, Offset(14.5f * u, 16.5f * u), Size(4.8f * u, 4.0f * u), CornerRadius(0.7f * u), style = Stroke(width = 0.9f * u))
                    drawRoundRect(frame, Offset(20.7f * u, 16.5f * u), Size(4.8f * u, 4.0f * u), CornerRadius(0.7f * u), style = Stroke(width = 0.9f * u))
                    drawLine(frame, Offset(19.3f * u, 18.4f * u), Offset(20.7f * u, 18.4f * u), strokeWidth = 0.9f * u)
                }
                3 -> { // Sunglasses
                    drawRoundRect(frame, Offset(14.3f * u, 16.6f * u), Size(5.0f * u, 3.8f * u), CornerRadius(0.9f * u))
                    drawRoundRect(frame, Offset(20.7f * u, 16.6f * u), Size(5.0f * u, 3.8f * u), CornerRadius(0.9f * u))
                    drawLine(frame, Offset(19.3f * u, 18.2f * u), Offset(20.7f * u, 18.2f * u), strokeWidth = 1.1f * u)
                }
                4 -> { // Detective Monocle
                    val gold = Color(0xFFD97706)
                    drawCircle(gold, radius = 2.6f * u, center = Offset(23f * u, 18.6f * u), style = Stroke(width = 1.0f * u))
                    drawLine(gold, Offset(25.6f * u, 19.2f * u), Offset(26.8f * u, 25.5f * u), strokeWidth = 0.7f * u)
                }
            }
        }
    }
}

/**
 * Animated hand-drawn pencil cross ('×') that strokes diagonal 1 then diagonal 2
 * with a satisfying tactile bounce when placed, and cleanly erases when removed.
 */
@Composable
fun AnimatedPencilCross(
    marked: Boolean,
    tint: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val stroke1 = remember { Animatable(if (marked) 1f else 0f) }
    val stroke2 = remember { Animatable(if (marked) 1f else 0f) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(marked) {
        if (marked) {
            stroke1.snapTo(0f)
            stroke2.snapTo(0f)
            popScale.snapTo(0.85f)
            stroke1.animateTo(1f, tween(durationMillis = 120, easing = FastOutSlowInEasing))
            stroke2.animateTo(1f, tween(durationMillis = 120, easing = FastOutSlowInEasing))
            popScale.animateTo(1.18f, tween(durationMillis = 70))
            popScale.animateTo(1f, tween(durationMillis = 110))
        } else {
            stroke2.animateTo(0f, tween(durationMillis = 80))
            stroke1.animateTo(0f, tween(durationMillis = 80))
        }
    }

    if (stroke1.value > 0.01f || stroke2.value > 0.01f) {
        Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            val pad = size.minDimension * 0.25f
            val strokeW = (size.minDimension * 0.11f).coerceIn(3f, 7f)

            scale(popScale.value) {
                clipRect {
                    if (stroke1.value > 0.01f) {
                        val p1 = stroke1.value
                        val start1 = Offset(pad, pad)
                        val end1 = Offset(pad + (w - 2 * pad) * p1, pad + (h - 2 * pad) * p1)
                        drawLine(Color.Black.copy(alpha = 0.55f), start1 + Offset(1.5f, 2f), end1 + Offset(1.5f, 2f), strokeWidth = strokeW + 2f, cap = StrokeCap.Round)
                        drawLine(tint, start1, end1, strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                    if (stroke2.value > 0.01f) {
                        val p2 = stroke2.value
                        val start2 = Offset(w - pad, pad)
                        val end2 = Offset((w - pad) - (w - 2 * pad) * p2, pad + (h - 2 * pad) * p2)
                        drawLine(Color.Black.copy(alpha = 0.55f), start2 + Offset(1.5f, 2f), end2 + Offset(1.5f, 2f), strokeWidth = strokeW + 2f, cap = StrokeCap.Round)
                        drawLine(tint, start2, end2, strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                }
            }
        }
    }
}
