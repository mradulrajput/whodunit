package com.zerocade.whodunit.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zerocade.whodunit.engine.AvatarStyle
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.ui.theme.VenueThemeResolver
import com.zerocade.whodunit.ui.theme.WhodunitColors

@Composable
fun ExplanationWalkthroughDialog(
    puzzle: PuzzleCase,
    avatars: List<AvatarStyle>,
    onDismiss: () -> Unit
) {
    val steps = puzzle.steps
    val venueTheme = remember(puzzle.id, puzzle.venue) { VenueThemeResolver.resolve(puzzle) }
    var stepIndex by remember { mutableIntStateOf(0) }
    val current = steps.getOrNull(stepIndex)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = WhodunitColors.BgDark,
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.Line),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Case Breakdown",
                            color = WhodunitColors.Ink,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Step ${stepIndex + 1} of ${steps.size} · Visual Deduction",
                            color = WhodunitColors.Muted,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = WhodunitColors.Muted)
                    }
                }

                // Step pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    steps.forEachIndexed { idx, _ ->
                        val active = idx == stepIndex
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active -> WhodunitColors.PrimaryPurple
                                        idx < stepIndex -> WhodunitColors.SelSoft
                                        else -> WhodunitColors.Surface
                                    }
                                )
                                .clickable { stepIndex = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                color = if (active) Color.White else WhodunitColors.Muted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (current != null) {
                    // Live synced mini-board showing placements up to this step & ruled-out cells!
                    val snapPos = current.posSnapshot.map { if (it < 0) null else it }
                    val marksSet = current.ruledOutCells.toSet()

                    Surface(
                        color = WhodunitColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.Line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(12.dp)) {
                            FloorPlanBoard(
                                puzzle = puzzle,
                                avatars = avatars,
                                pos = snapPos,
                                marks = marksSet,
                                selectedPerson = current.focusPerson,
                                markMode = false,
                                clashes = emptySet(),
                                isFinished = false,
                                guess = null,
                                highlightedCell = current.placedCell,
                                roomPalette = venueTheme.roomPalette,
                                maxBoardWidthDp = 290.dp,
                                interactive = false
                            )
                        }
                    }

                    // Step narrative card
                    AnimatedContent(
                        targetState = current,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "stepNarrative"
                    ) { step ->
                        Surface(
                            color = WhodunitColors.SurfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.SelPurple.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = WhodunitColors.SelSoft,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = step.title.uppercase(),
                                            color = WhodunitColors.SelPurple,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (step.ruledOutCells.isNotEmpty()) {
                                        Text(
                                            text = "${step.ruledOutCells.size} ruled out (×)",
                                            color = WhodunitColors.Muted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Text(
                                    text = step.text,
                                    color = WhodunitColors.Ink,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }

                // Prev / Next controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (stepIndex > 0) stepIndex-- },
                        enabled = stepIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Previous")
                    }

                    Button(
                        onClick = {
                            if (stepIndex < steps.lastIndex) stepIndex++ else onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WhodunitColors.PrimaryPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (stepIndex < steps.lastIndex) "Next Step" else "Done")
                        if (stepIndex < steps.lastIndex) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
