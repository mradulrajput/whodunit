package com.zerocade.whodunit.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerocade.whodunit.data.PlayerProgressState
import com.zerocade.whodunit.ui.theme.WhodunitColors

@Composable
fun HomeScreen(
    progress: PlayerProgressState,
    onStartSolving: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowRules: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WhodunitColors.BgDark)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Colorful Murdoku-inspired mini floor-plan emblem
            Surface(
                color = WhodunitColors.Surface,
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, WhodunitColors.Line),
                shadowElevation = 4.dp,
                modifier = Modifier.size(116.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                    val w = size.width
                    val h = size.height
                    val halfW = w / 2f
                    val halfH = h / 2f
                    // 4 colorful rooms
                    drawRoundRect(WhodunitColors.RoomPalette[0], Offset(0f, 0f), Size(halfW - 3f, halfH - 3f), CornerRadius(10f))
                    drawRoundRect(WhodunitColors.RoomPalette[1], Offset(halfW + 3f, 0f), Size(halfW - 3f, halfH - 3f), CornerRadius(10f))
                    drawRoundRect(WhodunitColors.RoomPalette[5], Offset(0f, halfH + 3f), Size(halfW - 3f, halfH - 3f), CornerRadius(10f))
                    drawRoundRect(WhodunitColors.RoomPalette[2], Offset(halfW + 3f, halfH + 3f), Size(halfW - 3f, halfH - 3f), CornerRadius(10f))
                    // Suspect dots
                    drawCircle(Color.White, radius = w * 0.13f, center = Offset(halfW * 0.5f, halfH * 0.5f))
                    drawCircle(WhodunitColors.Wall, radius = w * 0.13f, center = Offset(halfW * 0.5f, halfH * 0.5f), style = Stroke(width = 3f))
                    drawCircle(WhodunitColors.AccentCoral, radius = w * 0.13f, center = Offset(halfW * 1.5f, halfH * 1.5f))
                    drawCircle(Color.White, radius = w * 0.13f, center = Offset(halfW * 1.5f, halfH * 1.5f), style = Stroke(width = 3f))
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Whodunit",
                    color = WhodunitColors.Ink,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.8).sp
                )
                Text(
                    text = "Place every suspect. Solve the room clues.",
                    color = WhodunitColors.Muted,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(10.dp))

            // a. Start Solving
            Button(
                onClick = onStartSolving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhodunitColors.PrimaryPurple,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Start Solving",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // b. Settings
            OutlinedButton(
                onClick = onOpenSettings,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = WhodunitColors.Surface,
                    contentColor = WhodunitColors.Ink
                ),
                border = BorderStroke(1.5.dp, WhodunitColors.Line),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = WhodunitColors.PrimaryPurple, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Settings",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // c. Rules
            OutlinedButton(
                onClick = onShowRules,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = WhodunitColors.Surface,
                    contentColor = WhodunitColors.Ink
                ),
                border = BorderStroke(1.5.dp, WhodunitColors.Line),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = WhodunitColors.OkGreen, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Rules",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (progress.totalSolvedCount > 0) {
                Text(
                    text = "${progress.totalSolvedCount} / 500 cases solved",
                    color = WhodunitColors.Muted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
fun DifficultyBadge(label: String) {
    val (bg, fg) = when (label.lowercase()) {
        "casual" -> WhodunitColors.OkGreenSoft to WhodunitColors.OkGreen
        "standard" -> WhodunitColors.SelSoft to WhodunitColors.SelPurple
        "tricky" -> WhodunitColors.GoldHintSoft to WhodunitColors.GoldHint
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
