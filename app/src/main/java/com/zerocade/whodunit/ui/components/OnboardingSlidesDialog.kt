package com.zerocade.whodunit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PersonPinCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zerocade.whodunit.engine.FurnitureType
import com.zerocade.whodunit.ui.theme.WhodunitColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class TutorialSlide(
    val badge: String,
    val title: String,
    val description: String,
    val tip: String
)

private val TUTORIAL_SLIDES = listOf(
    TutorialSlide(
        badge = "1 · THE GOAL",
        title = "One Suspect per Row & Column",
        description = "Tap a suspect chip, then tap a square on the floor plan to place them. Every person stands in their own row and column (on non-square boards, extra rows or columns stay empty).",
        tip = "The victim (red ring) was alone in a room with just one other person — that person is the murderer!"
    ),
    TutorialSlide(
        badge = "2 · ROOMS & FURNITURE",
        title = "Watch for Walls & Blocks",
        description = "Tables, plants, and bookshelves block their square. Chairs and 2-square beds can be occupied. \"Beside\" means touching up, down, left, or right in the same room.",
        tip = "Dark thick walls separate rooms — furniture on the other side of a wall doesn't count."
    ),
    TutorialSlide(
        badge = "3 · CROSS BUTTON",
        title = "Rule Out Squares with Cross ×",
        description = "Tap the Cross × button below the board to switch into Cross mode. Tap any empty square to draw a cross mark and eliminate impossible spots.",
        tip = "Tap a crossed square again to erase the ×, or tap Cross × again to return to placing suspects."
    ),
    TutorialSlide(
        badge = "4 · HINT & PLACE",
        title = "Use Hint & Place at the Top",
        description = "Stuck? Tap the gold Hint pill (💡) in the top bar to highlight a clue or rule out squares. Tap the blue Place pill (📍) to place a deduced suspect straight onto their true square.",
        tip = "You start with 5 Hints and 2 Place charges. Earn +1 Hint every 5 solved cases & +1 Place every 10!"
    ),
    TutorialSlide(
        badge = "5 · UNDO & CLEAR",
        title = "Fix Mistakes with Undo & Clear",
        description = "Tap Undo to step backward through your placements and cross marks one move at a time. Tap Clear to wipe the entire board and start fresh.",
        tip = "Cleared the board by accident? Tap Undo right after to restore everything!"
    ),
    TutorialSlide(
        badge = "6 · SUBMIT & VERDICT",
        title = "Lock In Your Solution",
        description = "Once every suspect is placed with no red row or column clashes, tap Submit twice to confirm your answer and see the full step-by-step Case Breakdown.",
        tip = "Always have up to 8 open cases unlocked at a time so you can jump between mysteries freely."
    )
)

@Composable
fun OnboardingSlidesDialog(
    onDismiss: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { TUTORIAL_SLIDES.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == TUTORIAL_SLIDES.lastIndex

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = WhodunitColors.Surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, WhodunitColors.Line),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top row: How to Play + Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "How to Play",
                        color = WhodunitColors.Ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Skip", color = WhodunitColors.Muted, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Pager slides
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val slide = TUTORIAL_SLIDES[page]
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Visual illustration card per slide
                        Surface(
                            color = WhodunitColors.BgDark,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, WhodunitColors.Line),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                SlideIllustration(page = page)
                            }
                        }

                        Surface(
                            color = WhodunitColors.SelSoft,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = slide.badge,
                                color = WhodunitColors.SelPurple,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = slide.title,
                            color = WhodunitColors.Ink,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = slide.description,
                            color = WhodunitColors.Ink.copy(alpha = 0.88f),
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            color = WhodunitColors.SurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = slide.tip,
                                color = WhodunitColors.Muted,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                // Page dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(TUTORIAL_SLIDES.size) { idx ->
                        val active = idx == pagerState.currentPage
                        val dotColor by animateColorAsState(
                            targetValue = if (active) WhodunitColors.PrimaryPurple else WhodunitColors.Line,
                            label = "dotCol"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(width = if (active) 20.dp else 8.dp, height = 8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                // Bottom navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (pagerState.currentPage > 0) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, WhodunitColors.Line),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Back", color = WhodunitColors.Ink, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Button(
                        onClick = {
                            if (isLast) {
                                onDismiss()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhodunitColors.PrimaryPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.4f).height(46.dp)
                    ) {
                        Text(
                            text = if (isLast) "Start Playing" else "Next",
                            fontWeight = FontWeight.Bold
                        )
                        if (!isLast) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideIllustration(page: Int) {
    when (page) {
        0 -> { // 3x3 grid with 1 per row & col + victim/murderer pair
            Canvas(modifier = Modifier.size(110.dp)) {
                val cell = size.width / 3f
                val rooms = listOf(
                    0, 0, 1,
                    0, 2, 1,
                    2, 2, 1
                )
                for (r in 0..2) {
                    for (c in 0..2) {
                        val rm = rooms[r * 3 + c]
                        drawRect(
                            color = WhodunitColors.RoomPalette[rm],
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell, cell)
                        )
                        drawRect(
                            color = WhodunitColors.Wall,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell, cell),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
                // Suspects at (0,0), (1,2), (2,1) -> 1 per row & col; (0,0) alone, (1,2) & (2,1)? Put victim + killer in room 1: (0,2) and (2,1)? Put at (0,2), (1,0), (2,1): room 1 holds (0,2) only; put (0,0) and (1,0)? No, diff col: (0,1) and (1,0) in room 0, (2,2) in room 1!
                val spots = listOf(Triple(0, 1, WhodunitColors.AccentCoral), Triple(1, 0, Color.White), Triple(2, 2, Color.White))
                spots.forEach { (r, c, ring) ->
                    val center = Offset((c + 0.5f) * cell, (r + 0.5f) * cell)
                    drawCircle(Color(0xFF60A5FA), radius = cell * 0.30f, center = center)
                    drawCircle(ring, radius = cell * 0.30f, center = center, style = Stroke(width = 2.5.dp.toPx()))
                }
            }
        }

        1 -> { // Furniture: table (blocks) vs chair (ok)
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(WhodunitColors.RoomPalette[0]),
                        contentAlignment = Alignment.Center
                    ) {
                        FurnitureArt(type = FurnitureType.TABLE, modifier = Modifier.size(42.dp))
                    }
                    Text("Table · Blocks", color = WhodunitColors.AccentCoral, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(WhodunitColors.RoomPalette[1]),
                        contentAlignment = Alignment.Center
                    ) {
                        FurnitureArt(type = FurnitureType.CHAIR, modifier = Modifier.size(42.dp))
                    }
                    Text("Chair · Standable", color = WhodunitColors.OkGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        2 -> { // Cross × button + animated cross preview
            var showAnim by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                while (true) {
                    showAnim = true
                    delay(1400)
                    showAnim = false
                    delay(450)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = WhodunitColors.PrimaryPurple,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Cross ×", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(WhodunitColors.RoomPalette[2]),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedPencilCross(marked = showAnim, tint = Color.White, modifier = Modifier.size(52.dp))
                }
            }
        }

        3 -> { // Hint & Place top pills
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        color = WhodunitColors.GoldHintSoft,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, WhodunitColors.GoldHint)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = WhodunitColors.GoldHint, modifier = Modifier.size(18.dp))
                            Text("Hint · 5", color = WhodunitColors.GoldHint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(
                        color = WhodunitColors.PlaceBlueSoft,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, WhodunitColors.PlaceBlue)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.PersonPinCircle, contentDescription = null, tint = WhodunitColors.PlaceBlue, modifier = Modifier.size(18.dp))
                            Text("Place · 2", color = WhodunitColors.PlaceBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = "Hint narrows clues · Place puts a suspect in their room",
                    color = WhodunitColors.Muted,
                    fontSize = 11.sp
                )
            }
        }

        4 -> { // Undo & Clear buttons
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = WhodunitColors.Surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WhodunitColors.Line)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, tint = WhodunitColors.Ink, modifier = Modifier.size(18.dp))
                        Text("Undo", color = WhodunitColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    color = WhodunitColors.Surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WhodunitColors.Line)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = WhodunitColors.AccentCoral, modifier = Modifier.size(18.dp))
                        Text("Clear", color = WhodunitColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        else -> { // Submit & Case Closed badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = WhodunitColors.PrimaryPurple,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(0.72f)
                ) {
                    Text(
                        text = "Submit (6/6)",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = WhodunitColors.OkGreen, modifier = Modifier.size(18.dp))
                    Text("Tap twice to lock in & solve!", color = WhodunitColors.OkGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
