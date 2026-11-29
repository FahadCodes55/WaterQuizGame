package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.sin

enum class BubbleState {
    DEFAULT,
    CORRECT_POPPING,
    CORRECT_GLOW,
    WRONG_WOBBLE,
    DISABLED
}

@Composable
fun AnswerBubbleButton(
    text: String,
    bubbleState: BubbleState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 110.dp, // ~110dp wide for easy tapping by small hands
    tag: String = "answer_bubble"
) {
    val popScale = remember { Animatable(1f) }
    val popAlpha = remember { Animatable(1f) }
    val shakeAnim = remember { Animatable(0f) }
    val glowPulse = remember { Animatable(0f) }

    LaunchedEffect(bubbleState) {
        when (bubbleState) {
            BubbleState.CORRECT_POPPING -> {
                glowPulse.snapTo(0f)
                popScale.animateTo(1.35f, tween(260, easing = FastOutSlowInEasing))
                popAlpha.animateTo(0f, tween(160, easing = LinearEasing))
            }
            BubbleState.CORRECT_GLOW -> {
                popScale.snapTo(1f)
                popAlpha.snapTo(1f)
                shakeAnim.snapTo(0f)
                popScale.animateTo(1.08f, tween(220, easing = FastOutSlowInEasing))
                glowPulse.snapTo(0f)
                glowPulse.animateTo(
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )
            }
            BubbleState.WRONG_WOBBLE -> {
                glowPulse.snapTo(0f)
                shakeAnim.snapTo(0f)
                shakeAnim.animateTo(1f, tween(400, easing = LinearEasing))
                shakeAnim.snapTo(0f)
            }
            BubbleState.DEFAULT, BubbleState.DISABLED -> {
                popScale.snapTo(1f)
                popAlpha.snapTo(1f)
                shakeAnim.snapTo(0f)
                glowPulse.snapTo(0f)
            }
        }
    }

    val shakeX = sin(shakeAnim.value * Math.PI * 4).toFloat() * 10f

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
                alpha = popAlpha.value
                translationX = shakeX
            }
            .semantics {
                if (bubbleState == BubbleState.CORRECT_GLOW) {
                    stateDescription = "Correct answer highlighted"
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = bubbleState == BubbleState.DEFAULT,
                onClick = onClick
            )
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        if (bubbleState == BubbleState.CORRECT_GLOW) {
            val pulse = glowPulse.value
            Canvas(
                modifier = Modifier
                    .size(size + 26.dp)
                    .testTag("correct_answer_glow")
            ) {
                val r = this.size.minDimension / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val glowAlpha = 0.70f + 0.25f * pulse
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFF176).copy(alpha = glowAlpha),
                            Color(0xFF69F0AE).copy(alpha = glowAlpha * 0.65f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = r
                    ),
                    radius = r,
                    center = center
                )
                drawCircle(
                    color = Color(0xFFFFD54F).copy(alpha = 0.9f),
                    radius = (size.toPx() / 2f) + 2.dp.toPx(),
                    center = center,
                    style = Stroke(width = 3.5.dp.toPx())
                )
            }
        }

        // 1. Bubble Image as the background shape
        Image(
            painter = painterResource(id = R.drawable.bubble),
            contentDescription = "Answer Bubble",
            modifier = Modifier.size(size)
        )

        // 2. Large, highly readable centered answer text (larger for pure-emoji answers)
        val isEmojiOnly = text.isNotBlank() && !text.any { it.isLetterOrDigit() }
        val fontSize = when {
            isEmojiOnly -> 44.sp
            text.length <= 4 -> 26.sp
            text.length <= 8 -> 20.sp
            text.length <= 13 -> 16.sp
            text.length <= 19 -> 13.5.sp
            else -> 11.5.sp
        }

        Text(
            text = text,
            color = Color(0xFF002855),
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            lineHeight = when {
                isEmojiOnly -> 48.sp
                fontSize >= 20.sp -> 24.sp
                fontSize >= 15.sp -> 18.sp
                else -> 14.sp
            },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
