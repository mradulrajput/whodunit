package com.zerocade.whodunit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zerocade.whodunit.ui.theme.WhodunitColors

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = WhodunitColors.Surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, WhodunitColors.Line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Rules",
                    color = WhodunitColors.Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                RuleBullet(
                    "1. Rows & Columns",
                    "Every suspect stood in a different row and a different column. On square boards, every row and column has one person. On taller boards, some rows stay empty; on wider boards, some columns stay empty."
                )
                RuleBullet(
                    "2. Furniture",
                    "Tables, plants, and bookshelves block their square. Chairs and 2-square beds can be occupied."
                )
                RuleBullet(
                    "3. \"Beside\"",
                    "Beside means orthogonally touching (up, down, left, right — not diagonal) inside the same room. Walls block adjacency."
                )
                RuleBullet(
                    "4. Hints & Place a Person",
                    "You start with 5 Hints (which narrow clues or mark impossible squares) and 2 Place a Person charges (which place a suspect into their true square). Earn +1 Hint every 5 solved cases and +1 Place a Person every 10 solved cases!"
                )
                RuleBullet(
                    "5. Catch the Murderer",
                    "The victim (red border) was alone in a room with exactly one other person. That person is the murderer."
                )

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhodunitColors.PrimaryPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RuleBullet(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = title, color = WhodunitColors.PrimaryPurple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = body, color = WhodunitColors.Muted, fontSize = 13.sp, lineHeight = 18.sp)
    }
}
