package com.zerocade.whodunit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PersonPinCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zerocade.whodunit.data.PlayerProgressState
import com.zerocade.whodunit.services.PlayGamesUiState
import com.zerocade.whodunit.services.RewardedAdState
import com.zerocade.whodunit.ui.theme.WhodunitColors

@Composable
fun SettingsDialog(
    progress: PlayerProgressState,
    playGamesState: PlayGamesUiState,
    hintAdState: RewardedAdState,
    placeAdState: RewardedAdState,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onPlayGamesAction: () -> Unit,
    onWatchAdHints: () -> Unit,
    onWatchAdPlace: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = WhodunitColors.Surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, WhodunitColors.Line),
            modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings",
                        color = WhodunitColors.Ink,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = WhodunitColors.Muted)
                    }
                }

                // Stats strip
                Surface(
                    color = WhodunitColors.BgDark,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WhodunitColors.Line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MiniStat("Solved", "${progress.totalSolvedCount}/500")
                        MiniStat("Streak", "${progress.streak}")
                        MiniStat("Best", "${progress.bestStreak}")
                    }
                }

                // Power-ups & Ads
                Surface(
                    color = WhodunitColors.BgDark,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WhodunitColors.Line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Detective Tools",
                            color = WhodunitColors.Ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = WhodunitColors.GoldHint, modifier = Modifier.size(18.dp))
                                Column {
                                    Text("Hints: ${progress.hintsRemaining}", color = WhodunitColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text("+1 free every 5 solved", color = WhodunitColors.Muted, fontSize = 11.sp)
                                }
                            }
                            Button(
                                onClick = onWatchAdHints,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WhodunitColors.GoldHintSoft,
                                    contentColor = WhodunitColors.GoldHint
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (hintAdState is RewardedAdState.Loading) "..." else "+2 Ad", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.PersonPinCircle, contentDescription = null, tint = WhodunitColors.PlaceBlue, modifier = Modifier.size(18.dp))
                                Column {
                                    Text("Place a Person: ${progress.placeRemaining}", color = WhodunitColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text("+1 free every 10 solved", color = WhodunitColors.Muted, fontSize = 11.sp)
                                }
                            }
                            Button(
                                onClick = onWatchAdPlace,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WhodunitColors.PlaceBlueSoft,
                                    contentColor = WhodunitColors.PlaceBlue
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (placeAdState is RewardedAdState.Loading) "..." else "+1 Long Ad", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Audio & Haptics toggles
                Surface(
                    color = WhodunitColors.BgDark,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WhodunitColors.Line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Background Music", color = WhodunitColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("Original noir mystery lounge loop", color = WhodunitColors.Muted, fontSize = 12.sp)
                            }
                            Switch(
                                checked = progress.musicEnabled,
                                onCheckedChange = onToggleMusic,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = WhodunitColors.PrimaryPurple
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Haptic Feedback", color = WhodunitColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("Subtle vibration on taps", color = WhodunitColors.Muted, fontSize = 12.sp)
                            }
                            Switch(
                                checked = progress.hapticsEnabled,
                                onCheckedChange = onToggleHaptics,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = WhodunitColors.PrimaryPurple
                                )
                            )
                        }
                    }
                }

                // Google Play Cloud Save
                Surface(
                    color = WhodunitColors.BgDark,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WhodunitColors.Line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (playGamesState.isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = if (playGamesState.isSignedIn) WhodunitColors.OkGreen else WhodunitColors.PrimaryPurple
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (playGamesState.isSignedIn) "Google Play · ${playGamesState.playerName}" else "Google Play Cloud Save",
                                    color = WhodunitColors.Ink,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = playGamesState.statusMessage,
                                    color = WhodunitColors.Muted,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onPlayGamesAction,
                            enabled = !playGamesState.isSyncing,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, WhodunitColors.Line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (playGamesState.isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                            } else {
                                Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp), tint = WhodunitColors.PrimaryPurple)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(
                                text = if (playGamesState.isSignedIn) "Sync Progress Now" else "Connect Google Play",
                                color = WhodunitColors.Ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = WhodunitColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = WhodunitColors.Muted, fontSize = 11.sp)
    }
}
