package com.zerocade.whodunit.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerocade.whodunit.engine.AvatarStyle
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.ui.theme.WhodunitColors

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
    guess: List<Int>?,
    hintedPeople: Set<Int> = emptySet(),
    highlightedCell: Int = -1,
    roomPalette: List<Color> = WhodunitColors.RoomPalette,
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
            // Top column letters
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
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                // Left row numbers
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
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Box(modifier = Modifier.width(6.dp))

                // Grid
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
                                    val isHighlighted = cell == highlightedCell

                                    Box(
                                        modifier = Modifier
                                            .size(cellSize)
                                            .drawWithContent {
                                                drawContent()
                                                // Thin square grid outline
                                                drawRect(
                                                    color = Color.Black.copy(alpha = 0.48f),
                                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                                                )
                                                // Thick dark room walls
                                                val wallW = 3.2.dp.toPx()
                                                val wColor = WhodunitColors.Wall
                                                if (wallTop) drawLine(wColor, Offset(0f, 0f), Offset(size.width, 0f), wallW)
                                                if (wallLeft) drawLine(wColor, Offset(0f, 0f), Offset(0f, size.height), wallW)
                                                if (wallBottom) drawLine(wColor, Offset(0f, size.height), Offset(size.width, size.height), wallW)
                                                if (wallRight) drawLine(wColor, Offset(size.width, 0f), Offset(size.width, size.height), wallW)
                                                if (isHighlighted) {
                                                    drawRect(
                                                        color = WhodunitColors.GoldHint,
                                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.6.dp.toPx())
                                                    )
                                                }
                                            }
                                            .let { mod ->
                                                if (interactive) {
                                                    mod.clickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null
                                                    ) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onCellTap(cell)
                                                    }
                                                } else mod
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Room floor texture
                                        RoomFloorCanvas(
                                            roomIndex = rm,
                                            palette = roomPalette,
                                            modifier = Modifier.fillMaxSize()
                                        )

                                        // Furniture icon (dimmed slightly if someone stands on chair/bed)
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

                                        // Animated pencil cross
                                        if (!isFinished && occupant == null && furniture?.blocks != true) {
                                            AnimatedPencilCross(
                                                marked = isMarked,
                                                tint = Color.White,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }

                                        // Wrong-guess ghost initials when solved as cold case
                                        if (isFinished && guess != null) {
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

                                        // Suspect Avatar Piece
                                        if (occupant != null && occupant < avatars.size) {
                                            val isVictim = occupant == puzzle.victim
                                            val isMurderer = isFinished && occupant == puzzle.murderer
                                            val isClash = !isFinished && (occupant in clashes)
                                            val isSel = !isFinished && occupant == selectedPerson && !markMode
                                            val isWrongGuess = isFinished && guess != null && guess[occupant] != puzzle.solution[occupant]
                                            val isHinted = occupant in hintedPeople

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
                                                isSel -> WhodunitColors.SelPurple
                                                isHinted -> WhodunitColors.GoldHint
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
                                                            m.border(2.dp, WhodunitColors.AccentCoral, CircleShape).padding(2.dp)
                                                        } else m
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                SuspectAvatar(
                                                    style = avatars[occupant],
                                                    ringColor = ringColor,
                                                    ringWidthDp = if (isSel || isClash || isHinted) 2.8f else 2f,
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
            }
        }
    }
}
