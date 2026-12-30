package com.zerocade.whodunit.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerocade.whodunit.engine.AvatarStyle
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.ui.theme.WhodunitColors
import kotlin.math.roundToInt

private const val COL_LETTERS = "ABCDEFGH"

@Composable
fun FloorPlanBoard(
    puzzle: PuzzleCase,
    avatars: List<AvatarStyle>,
    pos: List<Int?>,
    marks: Set<Int>,
    selectedPerson: Int,
    markMode: Boolean,
    clashes: Set<Int>,
    isFinished: Boolean,
    revealSolution: Boolean = isFinished,
    guess: List<Int>?,
    hintedPeople: Set<Int> = emptySet(),
    highlightedCells: Set<Int> = emptySet(),
    roomPalette: List<Color> = WhodunitColors.RoomPalette,
    hapticsEnabled: Boolean = true,
    maxBoardWidthDp: Dp = 460.dp,
    interactive: Boolean = true,
    onCellTap: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val labelMargin = 18.dp
        val availWidth = (maxWidth - labelMargin - 6.dp).coerceAtMost(maxBoardWidthDp)
        val cellSize = availWidth / puzzle.cols

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.padding(start = labelMargin + 6.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                for (c in 0 until puzzle.cols) {
                    Box(
                        modifier = Modifier.width(cellSize),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = COL_LETTERS[c].toString(),
                            color = WhodunitColors.Muted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Column {
                    for (r in 0 until puzzle.rows) {
                        Box(
                            modifier = Modifier
                                .width(labelMargin)
                                .height(cellSize),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (r + 1).toString(),
                                color = WhodunitColors.Muted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Box(modifier = Modifier.width(6.dp))

                val roomAnchors = remember(puzzle.id) { computeRoomLabelAnchors(puzzle) }
                val density = LocalDensity.current
                val cellPx = with(density) { cellSize.toPx() }
                val padXPx = with(density) { 4.dp.toPx() }.roundToInt()
                val padYPx = with(density) { 2.dp.toPx() }.roundToInt()
                val gridWidthPx = (cellPx * puzzle.cols).roundToInt()
                val gridHeightPx = (cellPx * puzzle.rows).roundToInt()
                val labelFontSize = if (maxBoardWidthDp < 320.dp) 7.5.sp else 9.sp

                Box {
                    Column {
                        for (r in 0 until puzzle.rows) {
                            Row {
                                for (c in 0 until puzzle.cols) {
                                    val cell = r * puzzle.cols + c
                                    val rm = puzzle.room[cell]
                                    if (rm < 0) {
                                        Box(modifier = Modifier.size(cellSize))
                                    } else {
                                        val wallTop = r == 0 || puzzle.room[cell - puzzle.cols] != rm
                                        val wallLeft = c == 0 || puzzle.room[cell - 1] != rm
                                        val wallBottom = r == puzzle.rows - 1 || puzzle.room[cell + puzzle.cols] != rm
                                        val wallRight = c == puzzle.cols - 1 || puzzle.room[cell + 1] != rm

                                        val occupant = pos.indexOf(cell).let { if (it >= 0) it else null }
                                        val furniture = puzzle.obj[cell]
                                        val isMarked = !isFinished && occupant == null && furniture?.blocks != true && (cell in marks)
                                        val isHighlighted = cell in highlightedCells

                                        Box(
                                            modifier = Modifier
                                                .size(cellSize)
                                                .drawWithContent {
                                                    drawContent()
                                                    drawRect(
                                                        color = Color.Black.copy(alpha = 0.25f),
                                                        style = Stroke(width = 1.dp.toPx())
                                                    )
                                                    val wallW = 3.2.dp.toPx()
                                                    val wColor = WhodunitColors.Wall
                                                    if (wallTop) drawLine(wColor, Offset(0f, 0f), Offset(size.width, 0f), wallW)
                                                    if (wallLeft) drawLine(wColor, Offset(0f, 0f), Offset(0f, size.height), wallW)
                                                    if (wallBottom) drawLine(wColor, Offset(0f, size.height), Offset(size.width, size.height), wallW)
                                                    if (wallRight) drawLine(wColor, Offset(size.width, 0f), Offset(size.width, size.height), wallW)
                                                    if (isHighlighted) {
                                                        drawRect(
                                                            color = WhodunitColors.GoldHint,
                                                            style = Stroke(width = 3.dp.toPx())
                                                        )
                                                    }
                                                }
                                                .let { mod ->
                                                    if (interactive) {
                                                        mod.clickable(
                                                            interactionSource = remember { MutableInteractionSource() },
                                                            indication = null
                                                        ) {
                                                            if (hapticsEnabled) {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            }
                                                            onCellTap(cell)
                                                        }
                                                    } else mod
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            RoomFloorCanvas(
                                                roomIndex = rm,
                                                palette = roomPalette,
                                                modifier = Modifier.fillMaxSize()
                                            )

                                            if (furniture != null) {
                                                val isBed = furniture.key == "bed"
                                                FurnitureArt(
                                                    type = furniture,
                                                    bedCell = if (isBed) puzzle.bed[cell] else null,
                                                    alpha = if (occupant != null) 0.35f else 1f,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(if (isBed) 0.dp else 3.dp)
                                                )
                                            }

                                            if (!isFinished && occupant == null && furniture?.blocks != true) {
                                                AnimatedPencilCross(
                                                    marked = isMarked,
                                                    tint = Color.White,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }

                                            if (revealSolution && guess != null) {
                                                val ghosts = guess.mapIndexedNotNull { pIdx, gCell ->
                                                    if (gCell == cell && gCell != puzzle.solution[pIdx]) {
                                                        puzzle.people[pIdx].first().toString()
                                                    } else null
                                                }
                                                if (ghosts.isNotEmpty()) {
                                                    Text(
                                                        text = ghosts.joinToString(""),
                                                        color = WhodunitColors.AccentCoral,
                                                        fontSize = 11.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.Bold,
                                                        textDecoration = TextDecoration.LineThrough,
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(2.dp)
                                                    )
                                                }
                                            }

                                            if (occupant != null && occupant < avatars.size) {
                                                val isVictim = occupant == puzzle.victim
                                                val isMurderer = revealSolution && occupant == puzzle.murderer
                                                val isClash = !isFinished && (occupant in clashes)
                                                val isSel = !isFinished && occupant == selectedPerson && !markMode
                                                val isWrongGuess = revealSolution && guess != null && guess[occupant] != puzzle.solution[occupant]
                                                val isPlacedPowerup = occupant in hintedPeople

                                                val popScale by animateFloatAsState(
                                                    targetValue = 1f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    ),
                                                    label = "piecePop"
                                                )

                                                val ringColor = when {
                                                    isClash -> WhodunitColors.AccentCoral
                                                    isWrongGuess -> WhodunitColors.AccentCoral
                                                    isSel -> WhodunitColors.PrimaryPurple
                                                    isPlacedPowerup -> WhodunitColors.PlaceBlue
                                                    isVictim -> WhodunitColors.AccentCoral
                                                    else -> Color.White
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize(0.78f)
                                                        .graphicsLayer {
                                                            scaleX = popScale
                                                            scaleY = popScale
                                                        }
                                                        .let { m ->
                                                            if (isMurderer) {
                                                                m.border(2.2.dp, WhodunitColors.AccentCoral, CircleShape).padding(2.dp)
                                                            } else m
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    SuspectAvatar(
                                                        style = avatars[occupant],
                                                        ringColor = ringColor,
                                                        ringWidthDp = if (isSel || isClash || isPlacedPowerup) 2.8f else 2f,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Subtle architectural micro-labels tucked cleanly inside each room's top edge
                    Layout(
                        content = {
                            roomAnchors.forEach { anchor ->
                                Text(
                                    text = anchor.name.uppercase(),
                                    style = TextStyle(
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = labelFontSize,
                                        lineHeight = labelFontSize * 1.1f,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.35.sp,
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = 0.45f),
                                            offset = Offset(0f, 1f),
                                            blurRadius = 2.5f
                                        )
                                    ),
                                    maxLines = if (anchor.spanCols == 1) 2 else 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    ) { measurables, _ ->
                        val placeables = measurables.mapIndexed { idx, measurable ->
                            val anchor = roomAnchors[idx]
                            val maxSpanPx = ((anchor.spanCols * cellPx) - padXPx * 2).roundToInt().coerceAtLeast(16)
                            measurable.measure(Constraints(maxWidth = maxSpanPx, maxHeight = cellPx.roundToInt()))
                        }
                        layout(gridWidthPx, gridHeightPx) {
                            placeables.forEachIndexed { idx, placeable ->
                                val anchor = roomAnchors[idx]
                                val x = (anchor.startCol * cellPx).roundToInt() + padXPx
                                val y = (anchor.row * cellPx).roundToInt() + padYPx
                                placeable.placeRelative(x = x, y = y)
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class RoomLabelAnchor(
    val name: String,
    val row: Int,
    val startCol: Int,
    val spanCols: Int
)

private fun computeRoomLabelAnchors(puzzle: PuzzleCase): List<RoomLabelAnchor> {
    val rows = puzzle.rows
    val cols = puzzle.cols
    val result = ArrayList<RoomLabelAnchor>(puzzle.roomNames.size)

    for (rm in puzzle.roomNames.indices) {
        data class Segment(
            val r: Int,
            val cStart: Int,
            val cEnd: Int,
            val hasTopWall: Boolean,
            val emptyCount: Int
        ) {
            val length: Int get() = cEnd - cStart + 1
        }

        val segments = ArrayList<Segment>()
        for (r in 0 until rows) {
            var c = 0
            while (c < cols) {
                val cell = r * cols + c
                if (puzzle.room[cell] == rm) {
                    val start = c
                    var empty = 0
                    var topWallAll = true
                    while (c < cols && puzzle.room[r * cols + c] == rm) {
                        val cur = r * cols + c
                        if (puzzle.obj[cur] == null) empty++
                        if (r > 0 && puzzle.room[(r - 1) * cols + c] == rm) topWallAll = false
                        c++
                    }
                    segments.add(
                        Segment(
                            r = r,
                            cStart = start,
                            cEnd = c - 1,
                            hasTopWall = topWallAll,
                            emptyCount = empty
                        )
                    )
                } else {
                    c++
                }
            }
        }

        // Prefer wide top-edge segments with empty floor so text sits subtly without colliding with furniture/pieces
        val best = segments
            .sortedWith(
                compareByDescending<Segment> { it.length >= 2 }
                    .thenByDescending { it.hasTopWall }
                    .thenByDescending { it.emptyCount > 0 }
                    .thenByDescending { it.length }
                    .thenBy { it.r }
            )
            .firstOrNull()

        if (best != null) {
            result.add(
                RoomLabelAnchor(
                    name = puzzle.roomNames[rm],
                    row = best.r,
                    startCol = best.cStart,
                    spanCols = best.length
                )
            )
        }
    }
    return result
}
