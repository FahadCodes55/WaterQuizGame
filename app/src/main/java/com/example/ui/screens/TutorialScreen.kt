package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DiverAnimationState
import com.example.ui.components.CalmTimerBar
import com.example.ui.components.LifeBubbles
import com.example.ui.components.TeacherCharacter
import com.example.ui.theme.ChildFriendlyFontFamily
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun TutorialScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pageCount = 3
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val scope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 16.dp)
            .testTag("tutorial_screen")
    ) {
        val teacherHeight = (maxHeight * 0.14f).coerceIn(64.dp, 104.dp)
        val isCompactHeight = maxHeight < 560.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top row: page indicator dots + Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xE8FFFFFF))
                        .border(2.dp, Color(0xFF81D4FA), RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("tutorial_page_dots")
                ) {
                    repeat(pageCount) { index ->
                        val isCurrent = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(10.dp)
                                .width(if (isCurrent) 24.dp else 10.dp)
                                .clip(CircleShape)
                                .background(if (isCurrent) Color(0xFF0288D1) else Color(0xFFB3E5FC))
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .shadow(4.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xF5FFFFFF))
                        .border(2.dp, Color(0xFF81D4FA), RoundedCornerShape(24.dp))
                        .clickable(onClick = onFinish)
                        .padding(horizontal = 20.dp)
                        .testTag("tutorial_skip_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Skip",
                        color = Color(0xFF003366),
                        fontFamily = ChildFriendlyFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 10.dp))

            // Teacher fish smiling above the card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                TeacherCharacter(
                    animationState = DiverAnimationState.IDLE,
                    height = teacherHeight
                )
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 6.dp))

            // Pager of 3 bright friendly cards
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .weight(1f)
                    .testTag("tutorial_pager")
            ) { page ->
                when (page) {
                    0 -> TutorialCard(
                        title = "Tap the right bubble!",
                        subtitle = "Pick the answer bubble that matches the question!",
                        isCompact = isCompactHeight,
                        cardTag = "tutorial_page_1"
                    ) {
                        AnswerBubblesDemoVisual()
                    }
                    1 -> TutorialCard(
                        title = "Watch the timer!",
                        subtitle = "Answer before the blue bar runs out!",
                        isCompact = isCompactHeight,
                        cardTag = "tutorial_page_2"
                    ) {
                        TimerBarDemoVisual()
                    }
                    else -> TutorialCard(
                        title = "Keep your bubbles!",
                        subtitle = "You get 3 life bubbles each round. Stay careful!",
                        isCompact = isCompactHeight,
                        cardTag = "tutorial_page_3"
                    ) {
                        LifeBubblesDemoVisual()
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 14.dp))

        // Bottom CTA: Next on pages 1-2, Let's dive! on page 3
        AnimatedContent(
            targetState = pagerState.currentPage < pageCount - 1,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
            label = "tutorial_bottom_button",
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) { hasNext ->
            if (hasNext) {
                Button(
                    onClick = {
                        val nextPage = (pagerState.currentPage + 1).coerceAtMost(pageCount - 1)
                        scope.launch {
                            pagerState.animateScrollToPage(nextPage)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(8.dp, RoundedCornerShape(29.dp))
                        .testTag("tutorial_next_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0288D1)
                    ),
                    shape = RoundedCornerShape(29.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Next",
                            color = Color.White,
                            fontFamily = ChildFriendlyFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            } else {
                Button(
                    onClick = onFinish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(8.dp, RoundedCornerShape(29.dp))
                        .testTag("tutorial_lets_dive_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFB300)
                    ),
                    shape = RoundedCornerShape(29.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Waves,
                            contentDescription = null,
                            tint = Color(0xFF003366),
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = "Let's dive!",
                            color = Color(0xFF003366),
                            fontFamily = ChildFriendlyFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun TutorialCard(
    title: String,
    subtitle: String,
    isCompact: Boolean,
    cardTag: String,
    visualContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .shadow(12.dp, RoundedCornerShape(30.dp))
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0xFAFFFFFF))
            .border(3.dp, Color(0xFF4FC3F7), RoundedCornerShape(30.dp))
            .padding(horizontal = 18.dp, vertical = if (isCompact) 12.dp else 18.dp)
            .testTag(cardTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 8.dp)
        ) {
            Text(
                text = title,
                color = Color(0xFF003366),
                fontFamily = ChildFriendlyFontFamily,
                fontSize = if (isCompact) 23.sp else 27.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                lineHeight = if (isCompact) 27.sp else 32.sp
            )

            Text(
                text = subtitle,
                color = Color(0xFF0277BD),
                fontFamily = ChildFriendlyFontFamily,
                fontSize = if (isCompact) 14.5.sp else 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = if (isCompact) 19.sp else 23.sp
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = if (isCompact) 6.dp else 12.dp),
            contentAlignment = Alignment.Center
        ) {
            visualContent()
        }
    }
}

@Composable
private fun AnswerBubblesDemoVisual() {
    val infiniteTransition = rememberInfiniteTransition(label = "tutorial_hand_tap")
    val tapPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hand_tap_phase"
    )

    // Smooth press-and-release pulse on the right bubble ("7")
    val pressWave = sin(tapPhase * Math.PI).toFloat().coerceIn(0f, 1f)
    val handOffsetX = (1f - pressWave) * 18f
    val handOffsetY = (1f - pressWave) * 20f
    val handScale = 1f - pressWave * 0.12f
    val bubbleScale = 1f + pressWave * 0.08f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC))
                )
            )
            .border(2.dp, Color(0xFF81D4FA), RoundedCornerShape(24.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("tutorial_bubbles_visual"),
        contentAlignment = Alignment.Center
    ) {
        val showTwoRows = maxHeight >= 210.dp
        val bubbleSize = if (showTwoRows) {
            (maxHeight * 0.30f).coerceIn(66.dp, 92.dp)
        } else {
            (maxHeight * 0.48f).coerceIn(58.dp, 84.dp)
        }
        val pointerSize = if (showTwoRows) 44.dp else 36.dp

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (showTwoRows) 8.dp else 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(2.dp, Color(0xFF4FC3F7), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "3 + 4 = ?",
                    color = Color(0xFF003366),
                    fontFamily = ChildFriendlyFontFamily,
                    fontSize = if (showTwoRows) 20.sp else 17.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DemoBubble(label = "5", size = bubbleSize, isHighlighted = false)

                Box(contentAlignment = Alignment.Center) {
                    // Ripple ring expanding when hand taps
                    Canvas(modifier = Modifier.size(bubbleSize + 14.dp)) {
                        val ringRadius = (bubbleSize.toPx() * 0.44f + tapPhase * 12.dp.toPx())
                        val ringAlpha = (1f - tapPhase).coerceIn(0f, 0.85f)
                        drawCircle(
                            color = Color(0xFFFFB300).copy(alpha = ringAlpha),
                            radius = ringRadius,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    DemoBubble(
                        label = "7",
                        size = bubbleSize,
                        isHighlighted = true,
                        modifier = Modifier.graphicsLayer {
                            scaleX = bubbleScale
                            scaleY = bubbleScale
                        }
                    )

                    // Animated hand-pointer hovering over the right bubble
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset {
                                IntOffset(
                                    x = (6.dp.toPx() + handOffsetX).roundToInt(),
                                    y = (6.dp.toPx() + handOffsetY).roundToInt()
                                )
                            }
                            .graphicsLayer {
                                scaleX = handScale
                                scaleY = handScale
                            }
                            .size(pointerSize)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFFFFD54F))
                            .border(2.dp, Color.White, CircleShape)
                            .testTag("tutorial_hand_pointer"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = "Tap pointer",
                            tint = Color(0xFF003366),
                            modifier = Modifier.size(pointerSize * 0.62f)
                        )
                    }
                }

                if (!showTwoRows) {
                    DemoBubble(label = "9", size = bubbleSize, isHighlighted = false)
                }
            }

            if (showTwoRows) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DemoBubble(label = "4", size = bubbleSize * 0.94f, isHighlighted = false)
                    DemoBubble(label = "9", size = bubbleSize * 0.94f, isHighlighted = false)
                }
            }
        }
    }
}

@Composable
private fun DemoBubble(
    label: String,
    size: Dp,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (isHighlighted) {
            Canvas(modifier = Modifier.size(size + 10.dp)) {
                drawCircle(
                    color = Color(0x6669F0AE),
                    radius = this.size.minDimension / 2f
                )
            }
        }
        Image(
            painter = painterResource(id = R.drawable.bubble),
            contentDescription = "Answer bubble $label",
            modifier = Modifier.size(size)
        )
        Text(
            text = label,
            color = Color(0xFF002855),
            fontFamily = ChildFriendlyFontFamily,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun TimerBarDemoVisual() {
    val infiniteTransition = rememberInfiniteTransition(label = "tutorial_timer_demo")
    val timerPhase by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "timer_demo_progress"
    )
    val demoSeconds = (timerPhase * 25f).roundToInt().coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC))
                )
            )
            .border(2.dp, Color(0xFF81D4FA), RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .testTag("tutorial_timer_visual"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .shadow(4.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(2.5.dp, Color(0xFF4FC3F7), RoundedCornerShape(20.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = "Timer",
                tint = Color(0xFF0288D1),
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "${demoSeconds}s",
                color = Color(0xFF003366),
                fontFamily = ChildFriendlyFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .border(2.dp, Color(0xFF81D4FA), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CalmTimerBar(
                progress = timerPhase,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Time left for each question",
                color = Color(0xFF0277BD),
                fontFamily = ChildFriendlyFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LifeBubblesDemoVisual() {
    val infiniteTransition = rememberInfiniteTransition(label = "tutorial_lives_demo")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lives_pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC))
                )
            )
            .border(2.dp, Color(0xFF81D4FA), RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .testTag("tutorial_lives_visual"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
                .shadow(6.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White)
                .border(2.5.dp, Color(0xFF4FC3F7), RoundedCornerShape(26.dp))
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Lives",
                color = Color(0xFF003366),
                fontFamily = ChildFriendlyFontFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            LifeBubbles(lives = 3)
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFE8F5E9))
                .border(2.dp, Color(0xFF66BB6A), RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Wrong answers pop 1 bubble!",
                color = Color(0xFF1B5E20),
                fontFamily = ChildFriendlyFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}
