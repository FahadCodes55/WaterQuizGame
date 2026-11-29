package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DiverAnimationState
import com.example.data.model.DiverCatalog
import com.example.data.model.DiverCharacterInfo
import com.example.data.model.GameMode
import com.example.data.model.MathLevel
import com.example.ui.components.DiverCharacter
import kotlin.math.PI
import kotlin.math.sin

private data class ConfettiSpec(
    val xFraction: Float,
    val phaseOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val isBubble: Boolean
)

@Composable
fun MathChampionScreen(
    mode: GameMode = GameMode.MATH,
    hardStars: Int,
    totalStars: Int,
    hardTotalRounds: Int = MathLevel.HARD.totalRounds,
    selectedCharacter: DiverCharacterInfo = DiverCatalog.OLLIE,
    showBackgroundImage: Boolean = true,
    onPlayAgainHard: () -> Unit,
    onHomeClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onHomeClicked() }
    val subjectLabel = mode.displayName

    val infiniteTransition = rememberInfiniteTransition(label = "champion_celebration")
    val animClock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "champion_clock"
    )

    val trophyScale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        trophyScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.52f,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val particles = remember {
        val colors = listOf(
            Color(0xFFFFB300),
            Color(0xFFFF7043),
            Color(0xFF26C6DA),
            Color(0xFF66BB6A),
            Color(0xFFAB47BC),
            Color(0xFF42A5F5)
        )
        List(28) { idx ->
            ConfettiSpec(
                xFraction = ((idx * 37 + 13) % 94 + 3) / 100f,
                phaseOffset = (idx * 0.17f) % 1f,
                speed = 0.75f + (idx % 4) * 0.22f,
                sizeDp = 7f + (idx % 4) * 2.5f,
                color = colors[idx % colors.size],
                isBubble = idx % 3 == 0
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("math_champion_screen")
    ) {
        if (showBackgroundImage) {
            val safePlaceBitmap = ImageBitmap.imageResource(id = R.drawable.safe_place)
            Image(
                bitmap = safePlaceBitmap,
                contentDescription = "Math Champion Celebration",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High
            )
        }

        // Lightweight confetti & rising ocean bubbles canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            for ((idx, p) in particles.withIndex()) {
                val t = ((animClock * p.speed + p.phaseOffset) % 1f)
                val xBase = p.xFraction * size.width
                val sway = sin(t * 2f * PI + idx).toFloat() * 18.dp.toPx()
                val px = xBase + sway

                if (p.isBubble) {
                    val py = size.height * (1f - t)
                    val radius = (p.sizeDp * 0.65f).dp.toPx()
                    drawCircle(
                        color = Color(0xFFB2EBF2).copy(alpha = 0.45f),
                        radius = radius,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = radius,
                        center = Offset(px, py),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                } else {
                    val py = size.height * t
                    val rectSize = p.sizeDp.dp.toPx()
                    rotate(degrees = t * 360f + idx * 25f, pivot = Offset(px, py)) {
                        drawRect(
                            color = p.color,
                            topLeft = Offset(px - rectSize / 2f, py - rectSize * 0.35f),
                            size = Size(rectSize, rectSize * 0.7f)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp)
                .padding(top = 12.dp, bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(2.dp))

            // Solid celebratory Champion card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(14.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White)
                    .border(3.5.dp, Color(0xFFFFB300), RoundedCornerShape(30.dp))
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .testTag("math_champion_card"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .graphicsLayer {
                            scaleX = trophyScale.value
                            scaleY = trophyScale.value
                        }
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFFFE082), Color(0xFFFFA000))
                            )
                        )
                        .border(3.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "$subjectLabel Champion Trophy",
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(48.dp)
                    )
                }

                Text(
                    text = "$subjectLabel Champion!",
                    color = Color(0xFF003366),
                    fontSize = 31.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "You beat all 15 $subjectLabel rounds!",
                    color = Color(0xFF0277BD),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFFFF8E1))
                        .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Hard: $hardStars/${hardTotalRounds * 3}  •  Total: $totalStars",
                        color = Color(0xFF003366),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onPlayAgainHard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(6.dp, RoundedCornerShape(27.dp))
                        .testTag("champion_play_again_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8E24AA)
                    ),
                    shape = RoundedCornerShape(27.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Play Again",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Button(
                    onClick = onHomeClicked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(4.dp, RoundedCornerShape(26.dp))
                        .testTag("champion_home_button"),
                    border = BorderStroke(2.5.dp, Color(0xFF0288D1)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = Color(0xFF003366),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Home",
                            color = Color(0xFF003366),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Happy floating diver below card
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (maxHeight >= 76.dp) {
                    val diverHeight = (maxHeight * 0.72f).coerceIn(80.dp, 145.dp)
                    DiverCharacter(
                        step = 0,
                        totalSteps = 8,
                        animationState = DiverAnimationState.IDLE,
                        character = selectedCharacter,
                        characterHeight = diverHeight,
                        maxClimbDistanceDp = 0.dp
                    )
                }
            }
        }
    }
}
