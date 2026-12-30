package com.zerocade.whodunit.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerocade.whodunit.data.PlayerProgressState
import com.zerocade.whodunit.engine.DifficultyTier
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.ui.theme.WhodunitColors

enum class CaseFilter(val label: String) {
    ALL("All Cases"),
    OPEN_NOW("Open"),
    SOLVED("Solved")
}

@Immutable
private data class CaseTileUi(
    val id: Int,
    val unlocked: Boolean,
    val won: Boolean?,
    val inProgress: Boolean,
    val tier: DifficultyTier
)

@Composable
fun CaseSelectScreen(
    allCases: List<PuzzleCase>,
    progress: PlayerProgressState,
    onSelectCase: (Int) -> Unit,
    onBack: () -> Unit
) {
    var activeFilter by remember { mutableStateOf(CaseFilter.ALL) }
    val gridState = rememberLazyGridState()

    val tiles = remember(allCases, progress.solvedCases, progress.inProgress, progress.unlockedCount, activeFilter) {
        val list = ArrayList<CaseTileUi>(allCases.size)
        for (puzzle in allCases) {
            val unlocked = progress.isUnlocked(puzzle.id)
            val solved = progress.solvedCases[puzzle.id]
            val include = when (activeFilter) {
                CaseFilter.ALL -> true
                CaseFilter.OPEN_NOW -> unlocked && solved?.won != true
                CaseFilter.SOLVED -> solved?.won == true
            }
            if (include) {
                list.add(
                    CaseTileUi(
                        id = puzzle.id,
                        unlocked = unlocked,
                        won = solved?.won,
                        inProgress = progress.inProgress.containsKey(puzzle.id),
                        tier = puzzle.tier
                    )
                )
            }
        }
        list
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WhodunitColors.BgDark),
        contentAlignment = Alignment.TopCenter
    ) {
        val columnCount = when {
            maxWidth >= 840.dp -> 10
            maxWidth >= 600.dp -> 8
            else -> 5
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
        ) {
        // Clean Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = WhodunitColors.Ink)
                }
                Text(
                    text = "Cases",
                    color = WhodunitColors.Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                color = WhodunitColors.Surface,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, WhodunitColors.Line)
            ) {
                Text(
                    text = "${progress.totalWonCount}/500",
                    color = WhodunitColors.PrimaryPurple,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        // Minimal Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CaseFilter.entries.forEach { f ->
                val selected = f == activeFilter
                FilterChip(
                    selected = selected,
                    onClick = { activeFilter = f },
                    label = { Text(f.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WhodunitColors.PrimaryPurple,
                        selectedLabelColor = Color.White,
                        containerColor = WhodunitColors.Surface,
                        labelColor = WhodunitColors.Muted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = WhodunitColors.Line,
                        selectedBorderColor = WhodunitColors.PrimaryPurple
                    )
                )
            }
        }

        // High-FPS adaptive Case Grid (5 per row on phone, 8–10 per row on tablets)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            state = gridState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = tiles,
                key = { it.id },
                contentType = { "case_tile" }
            ) { tile ->
                CaseGridTile(
                    tile = tile,
                    onClick = { onSelectCase(tile.id) }
                )
            }
        }
        }
    }
}

@Composable
private fun CaseGridTile(
    tile: CaseTileUi,
    onClick: () -> Unit
) {
    val bgColor = when {
        tile.won == true -> WhodunitColors.OkGreenSoft
        tile.won == false -> WhodunitColors.AccentCoralSoft
        tile.unlocked -> WhodunitColors.Surface
        else -> WhodunitColors.SurfaceElevated
    }
    val borderColor = when {
        tile.won == true -> WhodunitColors.OkGreen
        tile.won == false -> WhodunitColors.AccentCoral
        tile.inProgress -> WhodunitColors.PrimaryPurple
        tile.unlocked -> WhodunitColors.Line
        else -> Color.Transparent
    }
    val tierDot = when (tile.tier) {
        DifficultyTier.CASUAL -> WhodunitColors.OkGreen
        DifficultyTier.STANDARD -> WhodunitColors.PrimaryPurple
        DifficultyTier.TRICKY -> WhodunitColors.GoldHint
        DifficultyTier.MASTER -> WhodunitColors.AccentCoral
    }

    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .drawBehind {
                val radius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                drawRoundRect(color = bgColor, cornerRadius = radius)
                if (borderColor != Color.Transparent) {
                    val strokeW = if (tile.inProgress || tile.won != null) 1.6.dp.toPx() else 1.dp.toPx()
                    drawRoundRect(
                        color = borderColor,
                        cornerRadius = radius,
                        style = Stroke(width = strokeW)
                    )
                }

                // Draw minimal top-right status glyph directly in Canvas for 60fps+ scroll
                val pad = 8.dp.toPx()
                when {
                    !tile.unlocked -> {
                        // Tiny crisp padlock icon in top-right
                        val lx = size.width - pad - 4.dp.toPx()
                        val ly = pad
                        val lockCol = Color(0xFF7B8298)
                        drawArc(
                            color = lockCol,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(lx - 2.2.dp.toPx(), ly - 3.dp.toPx()),
                            size = Size(4.4.dp.toPx(), 4.5.dp.toPx()),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                        drawRoundRect(
                            color = lockCol,
                            topLeft = Offset(lx - 3.2.dp.toPx(), ly - 0.5.dp.toPx()),
                            size = Size(6.4.dp.toPx(), 4.6.dp.toPx()),
                            cornerRadius = CornerRadius(1.2.dp.toPx())
                        )
                    }
                    tile.won == true -> {
                        val cx = size.width - pad - 2.dp.toPx()
                        val cy = pad + 1.dp.toPx()
                        drawLine(WhodunitColors.OkGreen, Offset(cx - 3.dp.toPx(), cy), Offset(cx - 0.5.dp.toPx(), cy + 2.5.dp.toPx()), 1.8.dp.toPx(), StrokeCap.Round)
                        drawLine(WhodunitColors.OkGreen, Offset(cx - 0.5.dp.toPx(), cy + 2.5.dp.toPx()), Offset(cx + 3.5.dp.toPx(), cy - 2.dp.toPx()), 1.8.dp.toPx(), StrokeCap.Round)
                    }
                    tile.won == false -> {
                        val cx = size.width - pad - 1.dp.toPx()
                        val cy = pad + 1.dp.toPx()
                        val r = 2.6.dp.toPx()
                        drawLine(WhodunitColors.AccentCoral, Offset(cx - r, cy - r), Offset(cx + r, cy + r), 1.7.dp.toPx(), StrokeCap.Round)
                        drawLine(WhodunitColors.AccentCoral, Offset(cx + r, cy - r), Offset(cx - r, cy + r), 1.7.dp.toPx(), StrokeCap.Round)
                    }
                    else -> {
                        drawCircle(
                            color = tierDot,
                            radius = 3.dp.toPx(),
                            center = Offset(size.width - pad, pad)
                        )
                    }
                }
            }
            .let { mod ->
                if (tile.unlocked) {
                    mod.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick
                    )
                } else mod
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${tile.id}",
            color = when {
                !tile.unlocked -> WhodunitColors.Muted.copy(alpha = 0.55f)
                tile.won == true -> WhodunitColors.OkGreen
                tile.won == false -> WhodunitColors.AccentCoral
                else -> WhodunitColors.Ink
            },
            fontSize = if (tile.unlocked) 16.sp else 14.sp,
            fontWeight = if (tile.unlocked) FontWeight.ExtraBold else FontWeight.SemiBold
        )
    }
}
