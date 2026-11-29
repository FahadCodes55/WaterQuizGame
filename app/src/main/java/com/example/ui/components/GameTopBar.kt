package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CalmTimerBar(
    progress: Float, // 1f down to 0f
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(200),
        label = "timer_bar"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xD9FFFFFF))
            .border(1.5.dp, Color(0xFF81D4FA), RoundedCornerShape(8.dp))
            .testTag("calm_timer_bar")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .height(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF26C6DA), // Bright cyan
                            Color(0xFF00ACC1),
                            Color(0xFF0288D1)
                        )
                    )
                )
        )
    }
}

@Composable
fun LifeBubbles(
    lives: Int, // 0 to 3
    maxLives: Int = 3,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.testTag("life_bubbles_row"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxLives) {
            val isAlive = i <= lives
            val bubbleSize by animateDpAsState(
                targetValue = if (isAlive) 32.dp else 20.dp,
                animationSpec = tween(260),
                label = "life_bubble_size_$i"
            )
            val bubbleAlpha by animateFloatAsState(
                targetValue = if (isAlive) 1f else 0.48f,
                animationSpec = tween(260),
                label = "life_bubble_alpha_$i"
            )

            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(bubbleSize)
                        .testTag(if (isAlive) "life_bubble_full_$i" else "life_bubble_lost_$i")
                ) {
                    val r = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    if (isAlive) {
                        // Bright glossy ocean bubble fill
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFE0F7FA),
                                    Color(0xFF4FC3F7),
                                    Color(0xFF0288D1)
                                ),
                                center = Offset(
                                    center.x - r * 0.28f,
                                    center.y - r * 0.28f
                                ),
                                radius = r * 1.35f
                            ),
                            radius = r,
                            center = center
                        )
                        // Crisp bright rim
                        drawCircle(
                            color = Color(0xFF01579B),
                            radius = r - 1.2f,
                            center = center,
                            style = Stroke(width = 2.4f)
                        )
                        // Glossy specular shine dot in top-left
                        drawCircle(
                            color = Color.White.copy(alpha = 0.92f),
                            radius = r * 0.24f,
                            center = Offset(
                                center.x - r * 0.34f,
                                center.y - r * 0.34f
                            )
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.65f),
                            radius = r * 0.11f,
                            center = Offset(
                                center.x - r * 0.14f,
                                center.y - r * 0.54f
                            )
                        )
                    } else {
                        // Small gray faded bubble
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFECEFF1).copy(alpha = bubbleAlpha),
                                    Color(0xFFB0BEC5).copy(alpha = bubbleAlpha),
                                    Color(0xFF90A4AE).copy(alpha = bubbleAlpha)
                                ),
                                center = center,
                                radius = r * 1.2f
                            ),
                            radius = r,
                            center = center
                        )
                        drawCircle(
                            color = Color(0xFF78909C).copy(alpha = bubbleAlpha),
                            radius = r - 0.8f,
                            center = center,
                            style = Stroke(width = 1.6f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.35f),
                            radius = r * 0.18f,
                            center = Offset(
                                center.x - r * 0.32f,
                                center.y - r * 0.32f
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ZoneProgressPath(
    currentZoneNumber: Int, // 1 to 6
    totalZones: Int = 6,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(3.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xF5FFFFFF))
            .border(1.5.dp, Color(0xFF81D4FA), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 5.dp)
            .testTag("zone_progress_path"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (zone in 1..totalZones) {
            val isCompleted = zone < currentZoneNumber
            val isCurrent = zone == currentZoneNumber
            val dotSize = if (isCurrent) 16.dp else 10.dp

            Box(
                modifier = Modifier
                    .size(if (isCurrent) 20.dp else 12.dp)
                    .testTag(
                        when {
                            isCompleted -> "zone_dot_completed_$zone"
                            isCurrent -> "zone_dot_current_$zone"
                            else -> "zone_dot_empty_$zone"
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCurrent) {
                    // Highlight halo around current zone dot
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0x55FFB300))
                    )
                }
                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> Color(0xFFFFB300)
                                isCompleted -> Color(0xFF00ACC1)
                                else -> Color(0xFFE1F5FE)
                            }
                        )
                        .border(
                            width = if (isCurrent) 2.dp else 1.5.dp,
                            color = when {
                                isCurrent -> Color(0xFF003366)
                                isCompleted -> Color(0xFF0277BD)
                                else -> Color(0xFF81D4FA)
                            },
                            shape = CircleShape
                        )
                )
            }

            if (zone < totalZones) {
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .height(3.dp)
                        .background(
                            if (zone < currentZoneNumber) Color(0xFF00ACC1) else Color(0xFFB3E5FC)
                        )
                )
            }
        }
    }
}

@Composable
fun GameHeader(
    currentQuestionIndex: Int, // 1 to 8
    totalQuestions: Int,
    roundNumber: Int,
    currentZoneNumber: Int = 1,
    progressDotsTotal: Int = 6,
    levelRoundLabel: String? = null,
    lives: Int,
    timerProgress: Float,
    secondsRemaining: Int,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // 1. Top control row: Exit button, Round badge, Mute toggle (friendly white panels with dark blue text)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Exit button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onExitClick)
                    .testTag("exit_game_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xF8FFFFFF))
                        .border(2.dp, Color(0xFF81D4FA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit to Menu",
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Round & Progress Chip
            Box(
                modifier = Modifier
                    .shadow(4.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xF8FFFFFF))
                    .border(2.5.dp, Color(0xFFFFB300), RoundedCornerShape(22.dp))
                    .padding(horizontal = 16.dp, vertical = if (levelRoundLabel != null) 5.dp else 7.dp)
                    .testTag("round_progress_chip")
            ) {
                if (levelRoundLabel != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = levelRoundLabel,
                            color = Color(0xFF003366),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                        Text(
                            text = "Question $currentQuestionIndex of $totalQuestions",
                            color = Color(0xFF0277BD),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = "Round $roundNumber • $currentQuestionIndex/$totalQuestions",
                        color = Color(0xFF003366),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Mute toggle button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onToggleMute)
                    .testTag("mute_toggle_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xF8FFFFFF))
                        .border(2.dp, Color(0xFF81D4FA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isMuted) "Unmute" else "Mute",
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // 2. Progress dots (6/5/4 dots for Math level rounds, 6 dots for English zones)
        ZoneProgressPath(
            currentZoneNumber = currentZoneNumber,
            totalZones = progressDotsTotal
        )

        // 3. Clearly show the 3 life bubbles under the top bar in a friendly white/light-blue rounded pill
        Row(
            modifier = Modifier
                .shadow(4.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xF8FFFFFF))
                .border(2.dp, Color(0xFF81D4FA), RoundedCornerShape(22.dp))
                .padding(horizontal = 16.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Lives",
                color = Color(0xFF003366),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )
            LifeBubbles(lives = lives)
        }

        // 3. Timer row: Clock countdown chip (white panel with dark blue text) and calm timer bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Small clock icon and seconds remaining chip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .shadow(4.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xF8FFFFFF))
                    .border(2.dp, if (secondsRemaining <= 5) Color(0xFFFF5252) else Color(0xFF81D4FA), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("timer_countdown_chip")
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Timer",
                    tint = if (secondsRemaining <= 5) Color(0xFFD32F2F) else Color(0xFF0288D1),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${secondsRemaining}s",
                    color = if (secondsRemaining <= 5) Color(0xFFD32F2F) else Color(0xFF003366),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Smooth timer bar
            CalmTimerBar(
                progress = timerProgress,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
