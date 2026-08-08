package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FantaBlue
import com.example.ui.theme.FantaOrange
import com.example.ui.theme.FantaOrangeDark
import com.example.ui.theme.FantaYellow
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

enum class MascotState {
    IDLE,
    TYPING,
    CALCULATING,
    DRINKING,
    SATISFIED
}

@Composable
fun FantaBotMascot(
    mascotState: MascotState,
    fantaCountToday: Int,
    onOfferFanta: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mascot_idle")

    // Subtle floating breathing effect
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating"
    )

    // Antenna pulse glow
    val antennaPulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "antenna_pulse"
    )

    // Drinking Can Motion Animations
    val canTranslationX = remember { Animatable(120f) }
    val canTranslationY = remember { Animatable(-100f) }
    val canRotation = remember { Animatable(0f) }
    val liquidLevel = remember { Animatable(1f) }

    // Speech bubble visibility
    val isDrinking = mascotState == MascotState.DRINKING || mascotState == MascotState.SATISFIED

    LaunchedEffect(mascotState) {
        if (mascotState == MascotState.DRINKING) {
            // Animate can towards mouth
            canTranslationX.animateTo(25f, animationSpec = tween(600, easing = FastOutSlowInEasing))
            canTranslationY.animateTo(20f, animationSpec = tween(600, easing = FastOutSlowInEasing))
            // Tilt can to drink
            canRotation.animateTo(-50f, animationSpec = tween(500, easing = FastOutSlowInEasing))

            // Liquid level decreases as he gulps
            liquidLevel.animateTo(0.1f, animationSpec = tween(1400, easing = LinearEasing))
        } else if (mascotState == MascotState.SATISFIED) {
            // Return can back to side
            canRotation.animateTo(0f, animationSpec = tween(400))
            canTranslationX.animateTo(120f, animationSpec = tween(500))
            canTranslationY.animateTo(-100f, animationSpec = tween(500))
            liquidLevel.snapTo(1f)
        } else {
            canTranslationX.snapTo(120f)
            canTranslationY.snapTo(-100f)
            canRotation.snapTo(0f)
            liquidLevel.snapTo(1f)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("fanta_bot_mascot")
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF181824)
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(FantaOrange.copy(alpha = 0.6f), FantaYellow.copy(alpha = 0.4f), FantaBlue.copy(alpha = 0.3f))
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Speech Bubble / Banner during Drinking or Satisfied State
            AnimatedVisibility(
                visible = isDrinking,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(FantaOrange, FantaOrangeDark)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (mascotState == MascotState.DRINKING) "🥤 Fanta İçiliyor... Lıkır lıkır!" else "Ahhh! 😋 Fanta Ferahlığı!",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                contentAlignment = Alignment.Center
            ) {

                // Robot Mascot Body & Head
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.offset { IntOffset(0, floatOffset.roundToInt()) }
                ) {
                    // Antenna
                    Canvas(modifier = Modifier.size(20.dp, 16.dp)) {
                        drawLine(
                            color = Color.LightGray,
                            start = Offset(size.width / 2, size.height),
                            end = Offset(size.width / 2, 6.dp.toPx()),
                            strokeWidth = 3.dp.toPx()
                        )
                        drawCircle(
                            color = FantaOrange.copy(alpha = antennaPulse),
                            radius = 6.dp.toPx(),
                            center = Offset(size.width / 2, 4.dp.toPx())
                        )
                    }

                    // Robot Head Frame
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(90.dp)
                            .shadow(6.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF282838), Color(0xFF1B1B26))
                                )
                            )
                            .border(
                                width = 2.dp,
                                brush = Brush.verticalGradient(
                                    listOf(FantaOrange.copy(alpha = 0.8f), Color(0xFF323246))
                                ),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Digital Screen Face
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0E121A))
                                .border(1.dp, Color(0xFF1E2838), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            FantaBotFaceCanvas(mascotState = mascotState)
                        }
                    }
                }

                // Floating Fanta Can Animation Overlay
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                canTranslationX.value.dp.roundToPx(),
                                canTranslationY.value.dp.roundToPx()
                            )
                        }
                        .rotate(canRotation.value)
                        .size(54.dp, 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_fanta_can_1786215666296),
                            contentDescription = "Fanta Kutu",
                            modifier = Modifier
                                .fillMaxSize()
                                .shadow(8.dp, CircleShape)
                        )

                        // Draining liquid animation overlay effect
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val drainHeight = size.height * (1f - liquidLevel.value)
                            if (drainHeight > 0f) {
                                drawRect(
                                    color = Color.Black.copy(alpha = 0.45f),
                                    topLeft = Offset(0f, 0f),
                                    size = Size(size.width, drainHeight)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Stats and Offer Fanta Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Counter Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF242436))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🥤 Bugün İçilen: $fantaCountToday",
                        color = FantaYellow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }

                // Interactive Fanta Offer Button
                Button(
                    onClick = onOfferFanta,
                    enabled = mascotState != MascotState.DRINKING,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FantaOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("offer_fanta_button")
                ) {
                    Text(
                        text = "Fanta Ismarla 🥤",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Custom Canvas drawing digital robot facial expressions:
 * IDLE (smiling eyes), TYPING (blinking/moving pupils), DRINKING (blissful closed eyes & sipping mouth).
 */
@Composable
fun FantaBotFaceCanvas(mascotState: MascotState) {
    val infiniteTransition = rememberInfiniteTransition(label = "eye_blink")
    val blinkScaleY by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val eyeY = h * 0.42f
        val leftEyeX = w * 0.32f
        val rightEyeX = w * 0.68f
        val eyeRadius = 14.dp.toPx()

        when (mascotState) {
            MascotState.DRINKING -> {
                // Blissful happy closed arc eyes ^ ^
                val leftPath = Path().apply {
                    moveTo(leftEyeX - eyeRadius, eyeY)
                    cubicTo(leftEyeX - eyeRadius, eyeY - eyeRadius * 1.2f, leftEyeX + eyeRadius, eyeY - eyeRadius * 1.2f, leftEyeX + eyeRadius, eyeY)
                }
                val rightPath = Path().apply {
                    moveTo(rightEyeX - eyeRadius, eyeY)
                    cubicTo(rightEyeX - eyeRadius, eyeY - eyeRadius * 1.2f, rightEyeX + eyeRadius, eyeY - eyeRadius * 1.2f, rightEyeX + eyeRadius, eyeY)
                }
                drawPath(leftPath, FantaYellow, style = Stroke(width = 4.dp.toPx()))
                drawPath(rightPath, FantaYellow, style = Stroke(width = 4.dp.toPx()))

                // Sipping open mouth 'O' with straw liquid indicator
                drawCircle(
                    color = FantaOrange,
                    radius = 10.dp.toPx(),
                    center = Offset(w * 0.5f, h * 0.72f)
                )
                // Cute blush cheeks
                drawCircle(Color(0xFFFF5252).copy(alpha = 0.6f), radius = 8.dp.toPx(), center = Offset(w * 0.18f, h * 0.65f))
                drawCircle(Color(0xFFFF5252).copy(alpha = 0.6f), radius = 8.dp.toPx(), center = Offset(w * 0.82f, h * 0.65f))
            }

            MascotState.SATISFIED -> {
                // Big glowing starry eyes and super wide happy smile!
                drawCircle(FantaYellow, radius = eyeRadius, center = Offset(leftEyeX, eyeY))
                drawCircle(Color.White, radius = eyeRadius * 0.4f, center = Offset(leftEyeX - 2.dp.toPx(), eyeY - 2.dp.toPx()))

                drawCircle(FantaYellow, radius = eyeRadius, center = Offset(rightEyeX, eyeY))
                drawCircle(Color.White, radius = eyeRadius * 0.4f, center = Offset(rightEyeX - 2.dp.toPx(), eyeY - 2.dp.toPx()))

                // Wide smile arc
                val smilePath = Path().apply {
                    moveTo(w * 0.35f, h * 0.62f)
                    quadraticTo(w * 0.5f, h * 0.88f, w * 0.65f, h * 0.62f)
                }
                drawPath(smilePath, FantaOrange, style = Stroke(width = 5.dp.toPx()))
            }

            MascotState.TYPING, MascotState.CALCULATING -> {
                // Focused, calculating eyes
                val effectiveBlink = if (mascotState == MascotState.TYPING) blinkScaleY else 1.0f
                drawOval(
                    color = FantaBlue,
                    topLeft = Offset(leftEyeX - eyeRadius, eyeY - eyeRadius * effectiveBlink),
                    size = Size(eyeRadius * 2, eyeRadius * 2 * effectiveBlink)
                )
                drawOval(
                    color = FantaBlue,
                    topLeft = Offset(rightEyeX - eyeRadius, eyeY - eyeRadius * effectiveBlink),
                    size = Size(eyeRadius * 2, eyeRadius * 2 * effectiveBlink)
                )

                // Cute straight calculating mouth
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.42f, h * 0.72f),
                    end = Offset(w * 0.58f, h * 0.72f),
                    strokeWidth = 3.dp.toPx()
                )
            }

            else -> { // IDLE
                // Regular glowing cyan eyes with natural blinking
                drawOval(
                    color = Color(0xFF00E5FF),
                    topLeft = Offset(leftEyeX - eyeRadius, eyeY - eyeRadius * blinkScaleY),
                    size = Size(eyeRadius * 2, eyeRadius * 2 * blinkScaleY)
                )
                drawCircle(Color.White, radius = eyeRadius * 0.35f, center = Offset(leftEyeX - 3.dp.toPx(), eyeY - 3.dp.toPx()))

                drawOval(
                    color = Color(0xFF00E5FF),
                    topLeft = Offset(rightEyeX - eyeRadius, eyeY - eyeRadius * blinkScaleY),
                    size = Size(eyeRadius * 2, eyeRadius * 2 * blinkScaleY)
                )
                drawCircle(Color.White, radius = eyeRadius * 0.35f, center = Offset(rightEyeX - 3.dp.toPx(), eyeY - 3.dp.toPx()))

                // Friendly smile
                val smilePath = Path().apply {
                    moveTo(w * 0.40f, h * 0.68f)
                    quadraticTo(w * 0.50f, h * 0.82f, w * 0.60f, h * 0.68f)
                }
                drawPath(smilePath, Color.White, style = Stroke(width = 3.5.dp.toPx()))
            }
        }
    }
}
