package com.zerocade.whodunit.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, WhodunitColors.Line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "How to Play Whodunit",
                    color = WhodunitColors.Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                RuleBullet(
                    "1. One per Row & Column",
                    "Every suspect stood in a different row and a different column. On square boards, every row and column holds someone. On taller boards, some rows stay empty; on wider boards, some columns stay empty."
                )
                RuleBullet(
                    "2. Furniture & Floor Plans",
                    "Tables, plants, and bookshelves block their square. Chairs and 2-square beds can be occupied. Some buildings have corners cut away."
                )
                RuleBullet(
                    "3. \"Beside\" Means Same Room",
                    "Beside means orthogonally touching (up, down, left, right — never diagonal) inside the same room. A dark wall between squares breaks adjacency."
                )
                RuleBullet(
                    "4. Pencil Marks & Hints",
                    "Switch to Pencil × mode to cross out impossible squares with animated marks. Tap Hint to deduce and place a suspect using logic."
                )
                RuleBullet(
                    "5. Catch the Murderer",
                    "The victim (red border) was alone in a room with exactly one other person. That person is the murderer!"
                )

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = WhodunitColors.PrimaryPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Got it", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun RuleBullet(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(text = title, color = WhodunitColors.SelPurple, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(text = body, color = WhodunitColors.Muted, fontSize = 13.sp, lineHeight = 18.sp)
    }
}
