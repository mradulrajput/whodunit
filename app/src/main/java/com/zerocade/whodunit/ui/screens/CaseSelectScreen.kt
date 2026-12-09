package com.zerocade.whodunit.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

@Composable
fun CaseSelectScreen(
    allCases: List<PuzzleCase>,
    progress: PlayerProgressState,
    onSelectCase: (Int) -> Unit,
    onBack: () -> Unit
) {
    var activeFilter by remember { mutableStateOf(CaseFilter.ALL) }

    val filtered = remember(allCases, progress, activeFilter) {
        when (activeFilter) {
            CaseFilter.ALL -> allCases
            CaseFilter.OPEN_NOW -> allCases.filter {
                progress.isUnlocked(it.id) && !progress.solvedCases.containsKey(it.id)
            }
            CaseFilter.SOLVED -> allCases.filter { progress.solvedCases.containsKey(it.id) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WhodunitColors.BgDark)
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
                    text = "${progress.totalSolvedCount}/500",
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

        // 5-per-row Case Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { puzzle ->
                val unlocked = progress.isUnlocked(puzzle.id)
                val solved = progress.solvedCases[puzzle.id]
                val inProg = progress.inProgress.containsKey(puzzle.id)

                CaseGridTile(
                    puzzle = puzzle,
                    unlocked = unlocked,
                    won = solved?.won,
                    inProgress = inProg,
                    onClick = { if (unlocked) onSelectCase(puzzle.id) }
                )
            }
        }
    }
}

@Composable
private fun CaseGridTile(
    puzzle: PuzzleCase,
    unlocked: Boolean,
    won: Boolean?,
    inProgress: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        won == true -> WhodunitColors.OkGreenSoft
        won == false -> WhodunitColors.AccentCoralSoft
        unlocked -> WhodunitColors.Surface
        else -> WhodunitColors.SurfaceElevated
    }
    val borderColor = when {
        won == true -> WhodunitColors.OkGreen
        won == false -> WhodunitColors.AccentCoral
        inProgress -> WhodunitColors.PrimaryPurple
        unlocked -> WhodunitColors.Line
        else -> Color.Transparent
    }
    val tierDot = when (puzzle.tier) {
        DifficultyTier.CASUAL -> WhodunitColors.OkGreen
        DifficultyTier.STANDARD -> WhodunitColors.PrimaryPurple
        DifficultyTier.TRICKY -> WhodunitColors.GoldHint
        DifficultyTier.MASTER -> WhodunitColors.AccentCoral
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (inProgress || won != null) 1.6.dp else 1.dp, borderColor),
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(enabled = unlocked, onClick = onClick)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!unlocked) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = WhodunitColors.Muted.copy(alpha = 0.55f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${puzzle.id}",
                        color = WhodunitColors.Muted.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Text(
                    text = "${puzzle.id}",
                    color = when (won) {
                        true -> WhodunitColors.OkGreen
                        false -> WhodunitColors.AccentCoral
                        null -> WhodunitColors.Ink
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // Status / difficulty dot in top-right corner
                when (won) {
                    true -> Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Solved",
                        tint = WhodunitColors.OkGreen,
                        modifier = Modifier.align(Alignment.TopEnd).size(12.dp)
                    )
                    false -> Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cold",
                        tint = WhodunitColors.AccentCoral,
                        modifier = Modifier.align(Alignment.TopEnd).size(12.dp)
                    )
                    null -> Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(tierDot)
                    )
                }
            }
        }
    }
}
