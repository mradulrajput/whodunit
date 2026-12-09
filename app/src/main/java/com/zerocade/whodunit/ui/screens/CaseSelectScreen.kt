package com.zerocade.whodunit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerocade.whodunit.data.PlayerProgressState
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.ui.theme.WhodunitColors

enum class CaseFilter(val label: String) {
    OPEN_NOW("Open Choices"),
    ALL("All 500"),
    SOLVED("Solved"),
    ONE_PER_LINE("1/Row & Col"),
    EMPTY_ROWS("Empty Rows")
}

@Composable
fun CaseSelectScreen(
    allCases: List<PuzzleCase>,
    progress: PlayerProgressState,
    onSelectCase: (Int) -> Unit,
    onBack: () -> Unit
) {
    var activeFilter by remember { mutableStateOf(CaseFilter.OPEN_NOW) }

    val filtered = remember(allCases, progress, activeFilter) {
        when (activeFilter) {
            CaseFilter.OPEN_NOW -> allCases.filter {
                progress.isUnlocked(it.id) && !progress.solvedCases.containsKey(it.id)
            }
            CaseFilter.ALL -> allCases
            CaseFilter.SOLVED -> allCases.filter { progress.solvedCases.containsKey(it.id) }
            CaseFilter.ONE_PER_LINE -> allCases.filter { it.rows == it.cols }
            CaseFilter.EMPTY_ROWS -> allCases.filter { it.rows > it.cols }
        }
    }

    val openUnsolvedCount = (1..progress.unlockedCount).count { !progress.solvedCases.containsKey(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WhodunitColors.BgDark)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = WhodunitColors.Ink)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Case Dossiers",
                    color = WhodunitColors.Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${progress.totalSolvedCount}/500 solved · $openUnsolvedCount open choices unlocked",
                    color = WhodunitColors.Muted,
                    fontSize = 12.sp
                )
            }
        }

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CaseFilter.entries.forEach { f ->
                val selected = f == activeFilter
                FilterChip(
                    selected = selected,
                    onClick = { activeFilter = f },
                    label = { Text(f.label, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WhodunitColors.SelSoft,
                        selectedLabelColor = WhodunitColors.SelPurple,
                        containerColor = WhodunitColors.Surface,
                        labelColor = WhodunitColors.Muted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = WhodunitColors.Line,
                        selectedBorderColor = WhodunitColors.SelPurple
                    )
                )
            }
        }

        // Info note
        if (activeFilter == CaseFilter.OPEN_NOW) {
            Surface(
                color = WhodunitColors.SelSoft.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Pick any unlocked case below — solving a case unlocks the next one so you always have up to ${PlayerProgressState.ROLLING_UNLOCK_BUFFER} cases to choose from.",
                    color = Color(0xFFE9D5FF),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No cases match this filter yet.",
                    color = WhodunitColors.Muted,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { puzzle ->
                    val unlocked = progress.isUnlocked(puzzle.id)
                    val solved = progress.solvedCases[puzzle.id]
                    val inProg = progress.inProgress.containsKey(puzzle.id)

                    CaseRowCard(
                        puzzle = puzzle,
                        unlocked = unlocked,
                        won = solved?.won,
                        inProgress = inProg,
                        onClick = { if (unlocked) onSelectCase(puzzle.id) }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun CaseRowCard(
    puzzle: PuzzleCase,
    unlocked: Boolean,
    won: Boolean?,
    inProgress: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        won == true -> WhodunitColors.OkGreen.copy(alpha = 0.5f)
        won == false -> WhodunitColors.AccentCoral.copy(alpha = 0.5f)
        inProgress -> WhodunitColors.SelPurple.copy(alpha = 0.7f)
        unlocked -> WhodunitColors.Line
        else -> WhodunitColors.Line.copy(alpha = 0.5f)
    }

    Surface(
        color = WhodunitColors.Surface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (unlocked) 1f else 0.5f)
            .clickable(enabled = unlocked, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Status icon / Case number badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            won == true -> WhodunitColors.OkGreenSoft
                            won == false -> WhodunitColors.AccentCoralSoft
                            unlocked -> WhodunitColors.SelSoft
                            else -> WhodunitColors.SurfaceElevated
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    won == true -> Icon(Icons.Rounded.CheckCircle, contentDescription = "Solved", tint = WhodunitColors.OkGreen)
                    won == false -> Icon(Icons.Rounded.Close, contentDescription = "Cold", tint = WhodunitColors.AccentCoral)
                    !unlocked -> Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = WhodunitColors.Muted, modifier = Modifier.size(18.dp))
                    else -> Text(
                        text = "#${puzzle.id}",
                        color = WhodunitColors.SelPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Case #${puzzle.id}",
                        color = WhodunitColors.Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (inProgress) {
                        Text(
                            text = "• IN PROGRESS",
                            color = WhodunitColors.SelPurple,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = puzzle.venue,
                    color = WhodunitColors.Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DifficultyBadge(puzzle.tier.label)
                    Surface(
                        color = WhodunitColors.SurfaceElevated,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "${puzzle.cols}×${puzzle.rows} · ${puzzle.shapeTag}",
                            color = WhodunitColors.Muted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (unlocked && won == null) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = WhodunitColors.SelPurple
                )
            }
        }
    }
}
