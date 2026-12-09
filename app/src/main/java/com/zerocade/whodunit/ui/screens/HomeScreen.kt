package com.zerocade.whodunit.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerocade.whodunit.data.PlayerProgressState
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.services.PlayGamesUiState
import com.zerocade.whodunit.services.RewardedAdState
import com.zerocade.whodunit.ui.theme.WhodunitColors

@Composable
fun HomeScreen(
    progress: PlayerProgressState,
    recommendedCase: PuzzleCase?,
    playGamesState: PlayGamesUiState,
    adState: RewardedAdState,
    onContinueCase: () -> Unit,
    onBrowseCases: () -> Unit,
    onShowHowToPlay: () -> Unit,
    onPlayGamesAction: () -> Unit,
    onWatchAdForHints: () -> Unit
) {
    val openUnsolvedCount = (1..progress.unlockedCount).count { !progress.solvedCases.containsKey(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WhodunitColors.BgDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF1E122B),
                            WhodunitColors.Surface,
                            Color(0xFF231217)
                        )
                    )
                )
                .border(1.dp, WhodunitColors.Line, RoundedCornerShape(20.dp))
                .padding(22.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = WhodunitColors.PrimaryPurple.copy(alpha = 0.16f),
                    radius = size.width * 0.45f,
                    center = Offset(size.width * 0.9f, size.height * 0.1f)
                )
                drawCircle(
                    color = WhodunitColors.AccentCoral.copy(alpha = 0.12f),
                    radius = size.width * 0.3f,
                    center = Offset(size.width * 0.1f, size.height * 0.95f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = WhodunitColors.PrimaryPurple.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(999.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.PrimaryPurple.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "500 MYSTERY CASES",
                            color = Color(0xFFE9D5FF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = WhodunitColors.AccentCoral.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "NO DAILY WAIT",
                            color = WhodunitColors.AccentCoral,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "Whodunit",
                    color = WhodunitColors.Ink,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Cross-reference every alibi, place each suspect on the floor plan, and unmask who was alone with the victim.",
                    color = WhodunitColors.Muted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        // Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile(
                label = "Solved",
                value = "${progress.totalSolvedCount}/500",
                icon = Icons.Rounded.AutoAwesome,
                tint = WhodunitColors.OkGreen,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Streak",
                value = "${progress.streak}",
                icon = Icons.Rounded.LocalFireDepartment,
                tint = WhodunitColors.AccentCoral,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Hints",
                value = "${progress.hintsRemaining}",
                icon = Icons.Rounded.Lightbulb,
                tint = WhodunitColors.GoldHint,
                modifier = Modifier.weight(1f)
            )
        }

        // Recommended / Continue Case Card
        if (recommendedCase != null) {
            Surface(
                color = WhodunitColors.Surface,
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.Line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (progress.inProgress.containsKey(recommendedCase.id)) "RESUME INVESTIGATION" else "NEXT OPEN CASE",
                            color = WhodunitColors.SelPurple,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        DifficultyBadge(recommendedCase.tier.label)
                    }

                    Text(
                        text = "Case #${recommendedCase.id} · ${recommendedCase.venue}",
                        color = WhodunitColors.Ink,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${recommendedCase.cols}×${recommendedCase.rows} floor plan · ${recommendedCase.layoutRuleLabel}",
                        color = WhodunitColors.Muted,
                        fontSize = 13.sp
                    )

                    Button(
                        onClick = onContinueCase,
                        colors = ButtonDefaults.buttonColors(containerColor = WhodunitColors.PrimaryPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (progress.inProgress.containsKey(recommendedCase.id)) {
                                "Continue Case #${recommendedCase.id}"
                            } else {
                                "Investigate Case #${recommendedCase.id}"
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Case Browser & How to Play
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBrowseCases,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.SelPurple.copy(alpha = 0.6f)),
                modifier = Modifier
                    .weight(1.4f)
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.GridView, contentDescription = null, tint = WhodunitColors.SelPurple, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Cases ($openUnsolvedCount Open)",
                    color = WhodunitColors.Ink,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onShowHowToPlay,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.Line),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = WhodunitColors.Muted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Rules",
                    color = WhodunitColors.Ink,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Hints & Rewarded Ad Card
        Surface(
            color = WhodunitColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.Line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(WhodunitColors.GoldHintSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = WhodunitColors.GoldHint)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Detective Hints (${progress.hintsRemaining} left)",
                        color = WhodunitColors.Ink,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Stuck on an alibi? Use a hint or watch a short ad for +2 hints.",
                        color = WhodunitColors.Muted,
                        fontSize = 12.sp
                    )
                }
                Button(
                    onClick = onWatchAdForHints,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhodunitColors.GoldHintSoft,
                        contentColor = WhodunitColors.GoldHint
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (adState is RewardedAdState.Loading) "..." else "+2",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Google Play Games Cloud Sync Card
        Surface(
            color = WhodunitColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.Line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (playGamesState.isSignedIn) WhodunitColors.OkGreenSoft else WhodunitColors.SelSoft
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playGamesState.isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = if (playGamesState.isSignedIn) WhodunitColors.OkGreen else WhodunitColors.SelPurple
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (playGamesState.isSignedIn) {
                                "Google Play · ${playGamesState.playerName ?: "Connected"}"
                            } else {
                                "Google Play Cloud Save"
                            },
                            color = WhodunitColors.Ink,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = playGamesState.statusMessage,
                            color = WhodunitColors.Muted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }

                OutlinedButton(
                    onClick = onPlayGamesAction,
                    enabled = !playGamesState.isSyncing,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.Line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (playGamesState.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = WhodunitColors.SelPurple
                        )
                        Spacer(Modifier.width(8.dp))
                    } else {
                        Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp), tint = WhodunitColors.SelPurple)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = if (playGamesState.isSignedIn) "Sync Progress to Google Play" else "Sign in & Save to Google Play",
                        color = WhodunitColors.Ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WhodunitColors.Surface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.Line),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Text(
                text = value,
                color = WhodunitColors.Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label.uppercase(),
                color = WhodunitColors.Muted,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp
            )
        }
    }
}

@Composable
fun DifficultyBadge(label: String) {
    val (bg, fg) = when (label.lowercase()) {
        "casual" -> Color(0xFF162C20) to WhodunitColors.OkGreen
        "standard" -> Color(0xFF231F36) to WhodunitColors.SelPurple
        "tricky" -> Color(0xFF332611) to WhodunitColors.GoldHint
        else -> WhodunitColors.AccentCoralSoft to WhodunitColors.AccentCoral
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}
