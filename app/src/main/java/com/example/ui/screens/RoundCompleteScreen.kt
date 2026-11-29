package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DiverAnimationState
import com.example.data.model.DiverCatalog
import com.example.data.model.DiverCharacterInfo
import com.example.data.model.RoundStats
import com.example.ui.components.DiverCharacter

@Composable
fun RoundCompleteScreen(
    stats: RoundStats,
    totalStars: Int,
    selectedCharacter: DiverCharacterInfo = DiverCatalog.OLLIE,
    showBackgroundImage: Boolean = true,
    onNextRound: () -> Unit,
    onHomeClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Star bounce animations
    val star1Scale = remember { Animatable(0f) }
    val star2Scale = remember { Animatable(0f) }
    val star3Scale = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (stats.starsEarned >= 1) {
            star1Scale.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        }
        if (stats.starsEarned >= 2) {
            star2Scale.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        }
        if (stats.starsEarned >= 3) {
            star3Scale.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("round_complete_screen")
    ) {
        if (showBackgroundImage) {
            val safePlaceBitmap = ImageBitmap.imageResource(id = R.drawable.safe_place)
            Image(
                bitmap = safePlaceBitmap,
                contentDescription = "Safe Place - Round Complete",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High
            )
        }

        // 2. Celebratory card and action buttons (kept safely below status bar & above gesture bar)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Celebration dialog: 100% solid white (not transparent), dark blue text, cyan border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(26.dp))
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFFFFFFFF)) // 100% solid white, no stars show through
                    .border(3.dp, Color(0xFF4FC3F7), RoundedCornerShape(26.dp))
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .testTag("round_stats_card"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Round ${stats.roundNumber} Complete!",
                        color = Color(0xFF003366),
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "You reached the Safe Reef!",
                        color = Color(0xFF0277BD),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    // 1 to 3 stars based on mistakes
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Star 1
                        val active1 = stats.starsEarned >= 1
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star 1",
                            tint = if (active1) Color(0xFFFFB300) else Color(0xFFCFD8DC),
                            modifier = Modifier
                                .size(46.dp)
                                .graphicsLayer {
                                    scaleX = if (active1) star1Scale.value else 0.8f
                                    scaleY = if (active1) star1Scale.value else 0.8f
                                }
                        )

                        // Star 2 (middle slightly larger)
                        val active2 = stats.starsEarned >= 2
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star 2",
                            tint = if (active2) Color(0xFFFFB300) else Color(0xFFCFD8DC),
                            modifier = Modifier
                                .size(58.dp)
                                .graphicsLayer {
                                    scaleX = if (active2) star2Scale.value else 0.8f
                                    scaleY = if (active2) star2Scale.value else 0.8f
                                }
                        )

                        // Star 3
                        val active3 = stats.starsEarned >= 3
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star 3",
                            tint = if (active3) Color(0xFFFFB300) else Color(0xFFCFD8DC),
                            modifier = Modifier
                                .size(46.dp)
                                .graphicsLayer {
                                    scaleX = if (active3) star3Scale.value else 0.8f
                                    scaleY = if (active3) star3Scale.value else 0.8f
                                }
                        )
                    }

                    Text(
                        text = when (stats.starsEarned) {
                            3 -> "Perfect swim! 0 mistakes"
                            2 -> "Great diving! ${stats.mistakes} mistake"
                            else -> "Nice effort! Safe and sound"
                        },
                        color = Color(0xFF004D80),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFE1F5FE))
                            .border(1.5.dp, Color(0xFFFFB300), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Total Stars: $totalStars",
                            color = Color(0xFF003366),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons: Next Round & Home Menu on solid-color backgrounds
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNextRound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(6.dp, RoundedCornerShape(28.dp))
                        .testTag("next_round_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFB300) // Solid bright gold
                    ),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Next Round",
                            color = Color(0xFF003366),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                            contentDescription = null,
                            tint = Color(0xFF003366),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Button(
                    onClick = onHomeClicked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .shadow(4.dp, RoundedCornerShape(26.dp))
                        .testTag("round_complete_home_button"),
                    border = androidx.compose.foundation.BorderStroke(2.5.dp, Color(0xFF0288D1)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFFFFF) // Solid white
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
                            tint = Color(0xFF003366)
                        )
                        Text(
                            text = "Home Menu",
                            color = Color(0xFF003366),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Living idle diver floating happily in the Safe Reef above the treasure chest
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                if (maxHeight >= 90.dp) {
                    val reefDiverHeight = (maxHeight * 0.56f).coerceIn(84.dp, 145.dp)
                    DiverCharacter(
                        step = 0,
                        totalSteps = 8,
                        animationState = DiverAnimationState.IDLE,
                        character = selectedCharacter,
                        characterHeight = reefDiverHeight,
                        maxClimbDistanceDp = 0.dp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}
