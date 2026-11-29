package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiverAnimationState
import com.example.data.model.DiverCatalog
import com.example.data.model.DiverCharacterInfo
import com.example.ui.components.DiverCharacter

@Composable
fun LevelUpScreen(
    completedLevelName: String,
    completedLevelTotalRounds: Int,
    nextLevelName: String,
    isNextHard: Boolean,
    levelStars: Int,
    selectedCharacter: DiverCharacterInfo = DiverCatalog.OLLIE,
    onLetsGo: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackHome() }

    val badgeScale = remember { Animatable(0.55f) }
    val cardAlpha = remember { Animatable(0f) }

    LaunchedEffect(completedLevelName) {
        cardAlpha.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.55f,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val maxLevelStars = completedLevelTotalRounds * 3

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 22.dp)
            .padding(top = 14.dp, bottom = 26.dp)
            .testTag("level_up_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Solid white card (no transparent text readability issues)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = cardAlpha.value }
                .shadow(14.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White)
                .border(3.dp, Color(0xFFFFB300), RoundedCornerShape(30.dp))
                .padding(horizontal = 22.dp, vertical = 22.dp)
                .testTag("level_up_card"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Big Golden Crest Badge
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .graphicsLayer {
                        scaleX = badgeScale.value
                        scaleY = badgeScale.value
                    }
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFE082), Color(0xFFFFB300))
                        )
                    )
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Level Up Badge",
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(48.dp)
                )
            }

            Text(
                text = "Level Up!",
                color = Color(0xFF003366),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Amazing! You finished $completedLevelName!",
                color = Color(0xFF0277BD),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            // Stars earned in the completed level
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
                    text = "$completedLevelName Stars: $levelStars / $maxLevelStars",
                    color = Color(0xFF003366),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Next Level Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (!isNextHard) Color(0xFFFFF3E0) else Color(0xFFF3E5F5)
                    )
                    .border(
                        2.dp,
                        if (!isNextHard) Color(0xFFF57C00) else Color(0xFF8E24AA),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Next: $nextLevelName level",
                    color = if (!isNextHard) Color(0xFFE65100) else Color(0xFF6A1B9A),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onLetsGo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(8.dp, RoundedCornerShape(29.dp))
                    .testTag("level_up_lets_go_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFB300)
                ),
                shape = RoundedCornerShape(29.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Let's Go!",
                        color = Color(0xFF003366),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                        contentDescription = null,
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Floating diver cheering below card
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (maxHeight >= 80.dp) {
                val diverHeight = (maxHeight * 0.72f).coerceIn(84.dp, 155.dp)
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
