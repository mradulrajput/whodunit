package com.zerocade.whodunit.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PersonPinCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zerocade.whodunit.data.SolvedRecord
import com.zerocade.whodunit.engine.ClueEval
import com.zerocade.whodunit.engine.FurnitureType
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.engine.WhodunitEngine
import com.zerocade.whodunit.services.RewardedAdState
import com.zerocade.whodunit.ui.GamePlayUiState
import com.zerocade.whodunit.ui.components.FloorPlanBoard
import com.zerocade.whodunit.ui.components.FurnitureArt
import com.zerocade.whodunit.ui.components.SuspectAvatar
import com.zerocade.whodunit.ui.components.WideBedLegendArt
import com.zerocade.whodunit.ui.theme.VenueBackdrop
import com.zerocade.whodunit.ui.theme.VenueTheme
import com.zerocade.whodunit.ui.theme.VenueThemeResolver
import com.zerocade.whodunit.ui.theme.WhodunitColors
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    state: GamePlayUiState,
    hintAdState: RewardedAdState,
    placeAdState: RewardedAdState,
    onBack: () -> Unit,
    onOpenCases: () -> Unit,
    onShowHowToPlay: () -> Unit,
    onSelectPerson: (Int) -> Unit,
    onTapCell: (Int) -> Unit,
    onToggleMarkMode: () -> Unit,
    onUndo: () -> Unit,
    onClearBoard: () -> Unit,
    onSubmit: () -> Unit,
    onUseHint: () -> Unit,
    onUsePlacePerson: () -> Unit,
    onDismissNotice: () -> Unit,
    onOpenExplanation: () -> Unit,
    onRetryCase: () -> Unit,
    onNextCase: () -> Unit,
    onCompleteTransition: () -> Unit,
    onDismissOutOfHints: () -> Unit,
    onDismissOutOfPlace: () -> Unit,
    onWatchAdForHints: () -> Unit,
    onWatchAdForPlace: () -> Unit
) {
    val puzzle = state.activeCase ?: return
    val solvedRecord: SolvedRecord? = state.progress.solvedCases[puzzle.id]
    val isFinished = solvedRecord != null
    val clashes = remember(state.pos, puzzle.id) {
        if (isFinished) emptySet() else WhodunitEngine.clashes(state.pos, puzzle.cols)
    }
    val placedCount = state.pos.count { it != null }
    val venueTheme = remember(puzzle.id, puzzle.venue) { VenueThemeResolver.resolve(puzzle) }

    VenueBackdrop(puzzle = puzzle, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isTabletWide = maxWidth >= 720.dp
            val boardMaxWidth = if (isTabletWide) {
                (maxHeight - 280.dp).coerceIn(340.dp, 480.dp)
            } else {
                460.dp
            }

            if (isTabletWide) {
                // Two-Pane Tablet / Landscape Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1140.dp)
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CaseTopHeader(
                        puzzle = puzzle,
                        venueTheme = venueTheme,
                        hintsRemaining = state.progress.hintsRemaining,
                        placeRemaining = state.progress.placeRemaining,
                        placedCount = placedCount,
                        isFinished = isFinished,
                        onBack = onBack,
                        onUseHint = onUseHint,
                        onUsePlacePerson = onUsePlacePerson,
                        onShowHowToPlay = onShowHowToPlay
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Left Pane: Picker + Board + Actions
                        Column(
                            modifier = Modifier
                                .weight(1.08f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (!isFinished) {
                                SuspectPickerCard(
                                    puzzle = puzzle,
                                    state = state,
                                    onSelectPerson = onSelectPerson
                                )
                            }
                            NoticeBanner(
                                activeNotice = state.activeNotice,
                                onDismissNotice = onDismissNotice
                            )
                            BoardPanelCard(
                                puzzle = puzzle,
                                state = state,
                                venueTheme = venueTheme,
                                clashes = clashes,
                                isFinished = isFinished,
                                solvedRecord = solvedRecord,
                                placedCount = placedCount,
                                maxBoardWidthDp = boardMaxWidth,
                                onTapCell = onTapCell,
                                onUndo = onUndo,
                                onToggleMarkMode = onToggleMarkMode,
                                onClearBoard = onClearBoard,
                                onSubmit = onSubmit
                            )
                        }

                        // Right Pane: Verdict + Statements
                        Column(
                            modifier = Modifier
                                .weight(0.92f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AnimatedVisibility(
                                visible = isFinished,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                if (solvedRecord != null) {
                                    VerdictCard(
                                        puzzle = puzzle,
                                        solved = solvedRecord,
                                        milestoneReward = state.lastMilestoneReward,
                                        onOpenExplanation = onOpenExplanation,
                                        onRetryCase = onRetryCase,
                                        onNextCase = onNextCase,
                                        onOpenCases = onOpenCases
                                    )
                                }
                            }
                            StatementsSection(
                                puzzle = puzzle,
                                state = state,
                                isFinished = isFinished,
                                solvedRecord = solvedRecord,
                                onSelectPerson = onSelectPerson
                            )
                        }
                    }
                }
            } else {
                // Single-Column Phone / Narrow Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CaseTopHeader(
                        puzzle = puzzle,
                        venueTheme = venueTheme,
                        hintsRemaining = state.progress.hintsRemaining,
                        placeRemaining = state.progress.placeRemaining,
                        placedCount = placedCount,
                        isFinished = isFinished,
                        onBack = onBack,
                        onUseHint = onUseHint,
                        onUsePlacePerson = onUsePlacePerson,
                        onShowHowToPlay = onShowHowToPlay
                    )

                    AnimatedVisibility(
                        visible = isFinished,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        if (solvedRecord != null) {
                            VerdictCard(
                                puzzle = puzzle,
                                solved = solvedRecord,
                                milestoneReward = state.lastMilestoneReward,
                                onOpenExplanation = onOpenExplanation,
                                onRetryCase = onRetryCase,
                                onNextCase = onNextCase,
                                onOpenCases = onOpenCases
                            )
                        }
                    }

                    if (!isFinished) {
                        SuspectPickerCard(
                            puzzle = puzzle,
                            state = state,
                            onSelectPerson = onSelectPerson
                        )
                    }

                    NoticeBanner(
                        activeNotice = state.activeNotice,
                        onDismissNotice = onDismissNotice
                    )

                    BoardPanelCard(
                        puzzle = puzzle,
                        state = state,
                        venueTheme = venueTheme,
                        clashes = clashes,
                        isFinished = isFinished,
                        solvedRecord = solvedRecord,
                        placedCount = placedCount,
                        maxBoardWidthDp = boardMaxWidth,
                        onTapCell = onTapCell,
                        onUndo = onUndo,
                        onToggleMarkMode = onToggleMarkMode,
                        onClearBoard = onClearBoard,
                        onSubmit = onSubmit
                    )

                    StatementsSection(
                        puzzle = puzzle,
                        state = state,
                        isFinished = isFinished,
                        solvedRecord = solvedRecord,
                        onSelectPerson = onSelectPerson
                    )

                    Spacer(Modifier.height(16.dp))
                }
            }

            if (state.showOutOfHintsDialog) {
                AdRefillDialog(
                    title = "Out of Hints",
                    body = "You've used all your hints. Watch a short video ad to unlock +2 more hints!",
                    buttonText = if (hintAdState is RewardedAdState.Loading) "Loading Ad..." else "Watch Ad (+2 Hints)",
                    accentBg = WhodunitColors.GoldHintSoft,
                    accentColor = WhodunitColors.GoldHint,
                    icon = Icons.Rounded.Lightbulb,
                    onWatchAd = onWatchAdForHints,
                    onDismiss = onDismissOutOfHints
                )
            }

            if (state.showOutOfPlaceDialog) {
                AdRefillDialog(
                    title = "Out of \"Place a Person\"",
                    body = "You've used all your Place a Person charges. Watch a longer video ad to earn +1 Place a Person!",
                    buttonText = if (placeAdState is RewardedAdState.Loading) "Loading Ad..." else "Watch Longer Ad (+1 Place)",
                    accentBg = WhodunitColors.PlaceBlueSoft,
                    accentColor = WhodunitColors.PlaceBlue,
                    icon = Icons.Rounded.PersonPinCircle,
                    onWatchAd = onWatchAdForPlace,
                    onDismiss = onDismissOutOfPlace
                )
            }

            if (state.caseTransitionBanner != null) {
                CaseTransitionOverlay(
                    nextCase = state.caseTransitionBanner,
                    onComplete = onCompleteTransition
                )
            }
        }
    }
}

@Composable
private fun CaseTopHeader(
    puzzle: PuzzleCase,
    venueTheme: VenueTheme,
    hintsRemaining: Int,
    placeRemaining: Int,
    placedCount: Int,
    isFinished: Boolean,
    onBack: () -> Unit,
    onUseHint: () -> Unit,
    onUsePlacePerson: () -> Unit,
    onShowHowToPlay: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = WhodunitColors.Ink)
            }

            Text(
                text = "Case #${puzzle.id}",
                color = venueTheme.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            DifficultyBadge(puzzle.tier.label)

            Spacer(Modifier.weight(1f))

            Surface(
                color = WhodunitColors.GoldHintSoft,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, WhodunitColors.GoldHint.copy(alpha = 0.45f)),
                modifier = Modifier.clickable(enabled = !isFinished) { onUseHint() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = "Hints", tint = WhodunitColors.GoldHint, modifier = Modifier.size(14.dp))
                    Text(
                        text = "$hintsRemaining",
                        color = WhodunitColors.GoldHint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                color = WhodunitColors.PlaceBlueSoft,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, WhodunitColors.PlaceBlue.copy(alpha = 0.45f)),
                modifier = Modifier.clickable(enabled = !isFinished) { onUsePlacePerson() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.PersonPinCircle, contentDescription = "Place a person", tint = WhodunitColors.PlaceBlue, modifier = Modifier.size(14.dp))
                    Text(
                        text = "$placeRemaining",
                        color = WhodunitColors.PlaceBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            IconButton(onClick = onShowHowToPlay, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "Rules", tint = WhodunitColors.Muted)
            }
        }

        val titleSize = when {
            puzzle.venue.length > 34 -> 15.sp
            puzzle.venue.length > 28 -> 16.sp
            else -> 18.sp
        }
        Text(
            text = puzzle.venue,
            color = WhodunitColors.Ink,
            fontSize = titleSize,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${puzzle.cols}×${puzzle.rows} · ${puzzle.layoutRuleLabel}",
                color = WhodunitColors.Muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${if (isFinished) puzzle.peopleCount else placedCount}/${puzzle.peopleCount}",
                color = WhodunitColors.Ink,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SuspectPickerCard(
    puzzle: PuzzleCase,
    state: GamePlayUiState,
    onSelectPerson: (Int) -> Unit
) {
    Surface(
        color = WhodunitColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, WhodunitColors.Line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                puzzle.people.forEachIndexed { idx, name ->
                    val isPlaced = state.pos.getOrNull(idx) != null
                    val isSel = idx == state.selectedPerson && !state.markMode
                    val isVictim = idx == puzzle.victim

                    Surface(
                        color = if (isSel) WhodunitColors.SelSoft else WhodunitColors.BgDark,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(
                            width = if (isSel) 1.6.dp else 1.dp,
                            color = when {
                                isSel -> WhodunitColors.PrimaryPurple
                                isVictim -> WhodunitColors.AccentCoral.copy(alpha = 0.7f)
                                else -> WhodunitColors.Line
                            }
                        ),
                        modifier = Modifier.clickable { onSelectPerson(idx) }
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (idx < state.avatars.size) {
                                SuspectAvatar(
                                    style = state.avatars[idx],
                                    ringColor = if (isVictim) WhodunitColors.AccentCoral else if (isPlaced) WhodunitColors.OkGreen else WhodunitColors.Line,
                                    ringWidthDp = 1.6f,
                                    dimmed = !isPlaced,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = name,
                                color = if (isSel) WhodunitColors.SelPurple else WhodunitColors.Ink,
                                fontSize = 13.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (state.markMode) {
                Text(
                    text = "Cross mode: tap squares to cross them out.",
                    color = WhodunitColors.SelPurple,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                val p = state.selectedPerson.coerceIn(0, puzzle.people.lastIndex)
                val who = puzzle.people[p]
                val myClues = puzzle.clues.filter { it.person == p }
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = WhodunitColors.Ink, fontWeight = FontWeight.Bold)) {
                            append("$who${if (p == puzzle.victim) " (victim)" else ""}: ")
                        }
                        withStyle(SpanStyle(color = WhodunitColors.Muted)) {
                            append(myClues.joinToString(" ") { "$who ${WhodunitEngine.clueText(it, puzzle)}" })
                        }
                    },
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun NoticeBanner(
    activeNotice: String?,
    onDismissNotice: () -> Unit
) {
    AnimatedVisibility(visible = activeNotice != null) {
        activeNotice?.let { msg ->
            Surface(
                color = WhodunitColors.GoldHintSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WhodunitColors.GoldHint.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = WhodunitColors.GoldHint, modifier = Modifier.size(16.dp))
                    Text(
                        text = msg,
                        color = WhodunitColors.Ink,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissNotice, modifier = Modifier.size(22.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = WhodunitColors.GoldHint, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BoardPanelCard(
    puzzle: PuzzleCase,
    state: GamePlayUiState,
    venueTheme: VenueTheme,
    clashes: Set<Int>,
    isFinished: Boolean,
    solvedRecord: SolvedRecord?,
    placedCount: Int,
    maxBoardWidthDp: Dp,
    onTapCell: (Int) -> Unit,
    onUndo: () -> Unit,
    onToggleMarkMode: () -> Unit,
    onClearBoard: () -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        color = WhodunitColors.Surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, WhodunitColors.Line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FloorPlanBoard(
                puzzle = puzzle,
                avatars = state.avatars,
                pos = state.pos,
                marks = state.marks,
                selectedPerson = state.selectedPerson,
                markMode = state.markMode,
                clashes = clashes,
                isFinished = isFinished,
                revealSolution = solvedRecord?.won == true,
                guess = solvedRecord?.guess,
                hintedPeople = state.hintedPeople,
                highlightedCells = state.highlightedCells,
                roomPalette = venueTheme.roomPalette,
                hapticsEnabled = state.progress.hapticsEnabled,
                maxBoardWidthDp = maxBoardWidthDp,
                interactive = !isFinished,
                onCellTap = onTapCell
            )

            val presentTypes = remember(puzzle.id) { puzzle.obj.filterNotNull().distinct() }
            if (presentTypes.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    presentTypes.forEach { fType ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (fType == FurnitureType.BED) {
                                WideBedLegendArt(modifier = Modifier.size(width = 34.dp, height = 17.dp))
                            } else {
                                FurnitureArt(type = fType, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = if (fType.blocks) "${fType.label.lowercase()} (blocks)" else fType.label.lowercase(),
                                color = WhodunitColors.Muted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            if (!isFinished) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ToolToggleButton(
                        label = "Undo",
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        active = false,
                        enabled = state.canUndo,
                        onClick = onUndo,
                        modifier = Modifier.weight(1f)
                    )
                    ToolToggleButton(
                        label = "Cross ×",
                        icon = Icons.Rounded.Edit,
                        active = state.markMode,
                        enabled = true,
                        onClick = onToggleMarkMode,
                        modifier = Modifier.weight(1.1f)
                    )
                    ToolToggleButton(
                        label = "Clear",
                        icon = Icons.Rounded.DeleteSweep,
                        active = false,
                        enabled = true,
                        onClick = onClearBoard,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onSubmit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.armedSubmit) WhodunitColors.AccentCoral else WhodunitColors.PrimaryPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (state.armedSubmit) {
                            "Tap again to lock in"
                        } else {
                            "Submit ($placedCount/${puzzle.peopleCount})"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (state.statusMessage.isNotEmpty()) {
                    Text(
                        text = state.statusMessage,
                        color = WhodunitColors.AccentCoral,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun StatementsSection(
    puzzle: PuzzleCase,
    state: GamePlayUiState,
    isFinished: Boolean,
    solvedRecord: SolvedRecord?,
    onSelectPerson: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Statements",
            color = WhodunitColors.Ink,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold
        )

        puzzle.people.forEachIndexed { pIdx, name ->
            val myClues = puzzle.clues.filter { it.person == pIdx }
            val isWon = solvedRecord?.won == true
            val isVictim = pIdx == puzzle.victim
            val isMurderer = isWon && pIdx == puzzle.murderer
            val isSel = !isFinished && pIdx == state.selectedPerson && !state.markMode
            val placedCell = state.pos.getOrNull(pIdx)
            val wrongGuess = isWon && solvedRecord?.guess?.getOrNull(pIdx) != puzzle.solution[pIdx]

            val whereLabel = when {
                isWon -> "${WhodunitEngine.squareLabel(puzzle.solution[pIdx], puzzle.cols)} ✓"
                placedCell != null -> WhodunitEngine.squareLabel(placedCell, puzzle.cols)
                else -> "—"
            }

            Surface(
                color = WhodunitColors.Surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = if (isSel) 1.6.dp else 1.dp,
                    color = when {
                        isSel -> WhodunitColors.PrimaryPurple
                        isVictim -> WhodunitColors.AccentCoral.copy(alpha = 0.7f)
                        else -> WhodunitColors.Line
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isFinished) { onSelectPerson(pIdx) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    if (pIdx < state.avatars.size) {
                        SuspectAvatar(
                            style = state.avatars[pIdx],
                            ringColor = if (isVictim) WhodunitColors.AccentCoral else if (placedCell != null) WhodunitColors.OkGreen else WhodunitColors.Line,
                            ringWidthDp = 1.8f,
                            dimmed = placedCell == null && !isFinished,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = buildString {
                                    append(name)
                                    if (isVictim) append(" · victim")
                                    else if (isMurderer) append(" · murderer")
                                },
                                color = if (isVictim || isMurderer) WhodunitColors.AccentCoral else WhodunitColors.Ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = whereLabel,
                                color = if (wrongGuess) WhodunitColors.AccentCoral else WhodunitColors.Muted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        myClues.forEach { cl ->
                            val eval = if (isWon) ClueEval.TRUE else WhodunitEngine.clueState(cl, state.pos, puzzle)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = when (eval) {
                                        ClueEval.TRUE -> "✓"
                                        ClueEval.FALSE -> "✕"
                                        ClueEval.UNKNOWN -> "·"
                                    },
                                    color = when (eval) {
                                        ClueEval.TRUE -> WhodunitColors.OkGreen
                                        ClueEval.FALSE -> WhodunitColors.AccentCoral
                                        ClueEval.UNKNOWN -> WhodunitColors.Muted
                                    },
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "$name ${WhodunitEngine.clueText(cl, puzzle)}",
                                    color = WhodunitColors.Ink,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdRefillDialog(
    title: String,
    body: String,
    buttonText: String,
    accentBg: Color,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onWatchAd: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = WhodunitColors.Surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, WhodunitColors.Line),
            modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(accentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
                }

                Text(
                    text = title,
                    color = WhodunitColors.Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = body,
                    color = WhodunitColors.Muted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Button(
                    onClick = onWatchAd,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color(0xFF12141C)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(text = buttonText, fontWeight = FontWeight.Bold)
                }

                TextButton(onClick = onDismiss) {
                    Text("Maybe Later", color = WhodunitColors.Muted)
                }
            }
        }
    }
}

@Composable
private fun VerdictCard(
    puzzle: PuzzleCase,
    solved: SolvedRecord,
    milestoneReward: String?,
    onOpenExplanation: () -> Unit,
    onRetryCase: () -> Unit,
    onNextCase: () -> Unit,
    onOpenCases: () -> Unit
) {
    val murderer = puzzle.people[puzzle.murderer]
    val victim = puzzle.people[puzzle.victim]
    val roomName = puzzle.roomNames[puzzle.room[puzzle.solution[puzzle.victim]]]

    val cardBg = if (solved.won) WhodunitColors.OkGreenSoft else WhodunitColors.AccentCoralSoft
    val borderColor = if (solved.won) WhodunitColors.OkGreen else WhodunitColors.AccentCoral

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (solved.won) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    tint = borderColor
                )
                Text(
                    text = if (solved.won) "Case Closed!" else "The Case Went Cold",
                    color = borderColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Text(
                text = if (solved.won) {
                    "Sharp work! $murderer was alone with $victim in the $roomName."
                } else {
                    "Not every clue matched your placements. Check the statements below or retry the case."
                },
                color = WhodunitColors.Ink,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            if (solved.won && milestoneReward != null) {
                Surface(
                    color = WhodunitColors.GoldHintSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, WhodunitColors.GoldHint)
                ) {
                    Text(
                        text = milestoneReward,
                        color = WhodunitColors.GoldHint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (solved.won) {
                Button(
                    onClick = onNextCase,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhodunitColors.PrimaryPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("Next Case", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenExplanation,
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = WhodunitColors.Surface),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = WhodunitColors.Ink, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Explanation", color = WhodunitColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = onOpenCases,
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = WhodunitColors.Surface),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WhodunitColors.Line),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.GridView, contentDescription = null, tint = WhodunitColors.Ink, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cases", color = WhodunitColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                Button(
                    onClick = onRetryCase,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhodunitColors.PrimaryPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Retry Case", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenCases,
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = WhodunitColors.Surface),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WhodunitColors.Line),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.GridView, contentDescription = null, tint = WhodunitColors.Ink, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cases", color = WhodunitColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = onNextCase,
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = WhodunitColors.Surface),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WhodunitColors.Line),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Next Case", color = WhodunitColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = WhodunitColors.Ink, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolToggleButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (active) WhodunitColors.PrimaryPurple else WhodunitColors.BgDark
    val border = if (active) WhodunitColors.PrimaryPurple else WhodunitColors.Line
    val fg = when {
        active -> Color.White
        enabled -> WhodunitColors.Ink
        else -> WhodunitColors.Muted.copy(alpha = 0.45f)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, border),
        modifier = modifier
            .height(40.dp)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(3.dp))
            Text(
                text = label,
                color = fg,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CaseTransitionOverlay(
    nextCase: PuzzleCase,
    onComplete: () -> Unit
) {
    val nextTheme = remember(nextCase.id, nextCase.venue) { VenueThemeResolver.resolve(nextCase) }
    val scaleAnim = remember { Animatable(0.88f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(nextCase.id) {
        alphaAnim.animateTo(1f, tween(200))
        scaleAnim.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        delay(500)
        alphaAnim.animateTo(0f, tween(160))
        onComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(nextTheme.bgTop.copy(alpha = 0.96f * alphaAnim.value)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = WhodunitColors.Surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, nextTheme.accent),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 440.dp)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    alpha = alphaAnim.value
                }
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "NEXT CASE FILE",
                    color = nextTheme.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
                Text(
                    text = "Case #${nextCase.id}",
                    color = WhodunitColors.Ink,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = nextCase.venue,
                    color = WhodunitColors.Muted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DifficultyBadge(nextCase.tier.label)
                    Surface(
                        color = WhodunitColors.SurfaceElevated,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "${nextCase.cols}×${nextCase.rows} · ${nextCase.shapeTag}",
                            color = WhodunitColors.Muted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    color = nextTheme.accent,
                    trackColor = WhodunitColors.Line,
                    modifier = Modifier.fillMaxWidth(0.6f).clip(CircleShape)
                )
            }
        }
    }
}
