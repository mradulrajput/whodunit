package com.zerocade.whodunit.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ZerocadeSplashOverlay(
    onFinished: () -> Unit
) {
    val iconScale = remember { Animatable(0.72f) }
    val arcProgress = remember { Animatable(0f) }
    val stemProgress = remember { Animatable(0f) }
    val pulseProgress = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(0f) }
    val wordmarkOffset = remember { Animatable(18f) }
    val screenAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            iconScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            delay(80)
            arcProgress.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            stemProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            delay(460)
            pulseProgress.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            delay(360)
            launch { wordmarkAlpha.animateTo(1f, tween(360)) }
            launch { wordmarkOffset.animateTo(0f, tween(360, easing = FastOutSlowInEasing)) }
        }
        delay(1500)
        screenAlpha.animateTo(0f, tween(320))
        onFinished()
    }

    val zerocadeCyan = Color(0xFF2ED8FF)
    val zerocadeCard = Color(0xFF15171F)
    val zerocadeBg = Color(0xFF0A0B10)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = screenAlpha.value }
            .background(zerocadeBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle top-right purple glow matching Zerocade brand banner
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3B1E6E).copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(size.width * 0.78f, size.height * 0.24f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.78f, size.height * 0.24f),
                radius = size.width * 0.72f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .graphicsLayer {
                        scaleX = iconScale.value
                        scaleY = iconScale.value
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Expanding cyan power-on pulse ring
                    if (pulseProgress.value > 0f && pulseProgress.value < 1f) {
                        val radius = w * (0.48f + pulseProgress.value * 0.35f)
                        drawRoundRect(
                            color = zerocadeCyan.copy(alpha = (1f - pulseProgress.value) * 0.45f),
                            topLeft = Offset(w / 2f - radius, h / 2f - radius),
                            size = Size(radius * 2f, radius * 2f),
                            cornerRadius = CornerRadius(w * 0.28f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    // Rounded dark squircle card
                    drawRoundRect(
                        color = zerocadeCard,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = CornerRadius(w * 0.26f)
                    )

                    // Cyan power arc (gap at top from -128° to -52°)
                    val strokeW = w * 0.125f
                    val inset = w * 0.23f
                    val arcSize = Size(w - inset * 2f, h - inset * 2f)
                    val fullSweep = 284f
                    if (arcProgress.value > 0.01f) {
                        drawArc(
                            color = zerocadeCyan,
                            startAngle = -52f,
                            sweepAngle = fullSweep * arcProgress.value,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }

                    // Vertical cyan power stem dropping in from top
                    if (stemProgress.value > 0.01f) {
                        val stemStartY = h * 0.21f - (1f - stemProgress.value) * (h * 0.10f)
                        val stemEndY = h * 0.48f
                        drawLine(
                            color = zerocadeCyan.copy(alpha = stemProgress.value),
                            start = Offset(w / 2f, stemStartY),
                            end = Offset(w / 2f, stemStartY + (stemEndY - stemStartY) * stemProgress.value),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Zerocade",
                color = Color(0xFFF3F4F8),
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                modifier = Modifier.graphicsLayer {
                    alpha = wordmarkAlpha.value
                    translationY = wordmarkOffset.value
                }
            )
        }
    }
}
