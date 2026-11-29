package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameMode
import com.example.data.model.ZoneCatalog
import com.example.ui.components.AnswerBubbleButton
import com.example.ui.components.BubbleState
import com.example.ui.components.DiverCharacter
import com.example.ui.components.GameHeader
import com.example.ui.components.TeacherQuestionArea
import com.example.ui.viewmodel.GameUiState
import kotlin.math.ceil

@Composable
fun GameScreen(
    state: GameUiState,
    onAnswerClicked: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onExitClicked: () -> Unit,
    onBubbleAppeared: () -> Unit = {},
    onCharacterSettled: () -> Unit = {},
    onRoundWinSwimUpCompleted: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val question = state.currentQuestion ?: return

    val timerProgress = if (state.timerTotalMs > 0) {
        state.timerRemainingMs.toFloat() / state.timerTotalMs.toFloat()
    } else 0f

    val secondsRemaining = ceil(state.timerRemainingMs / 1000.0).toInt().coerceAtLeast(0)
    val questionKey = "${state.roundSessionId}_${state.roundNumber}_${state.questionSequenceId}_${question.prompt}_${question.visual}"
    val selectedCharacter = com.example.data.model.DiverCatalog.byId(state.selectedCharacterId)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("game_screen_root")
    ) {
        val screenHeight = maxHeight
        val density = LocalDensity.current
        var topSectionHeightPx by remember { mutableIntStateOf(0) }

        val diverHeight = (screenHeight * 0.25f).coerceIn(150.dp, 200.dp)
        val bubbleSize = 110.dp
        val bottomPadding = 20.dp
        val clearanceBelowQuestion = 14.dp

        val measuredTopDp = if (topSectionHeightPx > 0) {
            with(density) { topSectionHeightPx.toDp() }
        } else {
            255.dp
        }

        // Stop diver's highest position cleanly below the teacher & speech bubble
        val maxClimbDistance = (screenHeight - measuredTopDp - bottomPadding - diverHeight - clearanceBelowQuestion)
            .coerceAtLeast(60.dp)

        // 1. Diver Character: Own layer above the video and below the UI controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomPadding),
            contentAlignment = Alignment.BottomCenter
        ) {
            DiverCharacter(
                step = state.currentStep,
                totalSteps = state.totalSteps,
                animationState = state.diverAnimation,
                swimSessionKey = state.roundSessionId,
                viewportHeightDp = screenHeight,
                character = selectedCharacter,
                characterHeight = diverHeight,
                maxClimbDistanceDp = maxClimbDistance,
                onSwimInSettled = onCharacterSettled,
                onSwimUpCompleted = onRoundWinSwimUpCompleted
            )
        }

        // 2. Foreground Gameplay Elements
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top section (header + teacher & speech bubble) measured dynamically
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged {
                        if (state.learningHelp == null) {
                            topSectionHeightPx = it.height
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val isMathMode = state.selectedMode == GameMode.MATH
                val activeLevelTotalRounds = if (isMathMode) {
                    state.activeMathLevel.totalRounds
                } else {
                    state.activeEnglishLevel.totalRounds
                }
                val activeLevelName = if (isMathMode) {
                    state.activeMathLevel.displayName
                } else {
                    state.activeEnglishLevel.displayName
                }
                GameHeader(
                    currentQuestionIndex = state.currentStep + 1,
                    totalQuestions = state.totalSteps,
                    roundNumber = state.roundNumber,
                    currentZoneNumber = state.activeRoundInLevel,
                    progressDotsTotal = activeLevelTotalRounds,
                    levelRoundLabel = "$activeLevelName • Round ${state.activeRoundInLevel}/$activeLevelTotalRounds",
                    lives = state.lives,
                    timerProgress = timerProgress,
                    secondsRemaining = secondsRemaining,
                    isMuted = state.isMuted,
                    onToggleMute = onToggleMute,
                    onExitClick = onExitClicked
                )

                Spacer(modifier = Modifier.height(8.dp))

                TeacherQuestionArea(
                    question = question,
                    questionKey = questionKey,
                    reactionState = state.diverAnimation,
                    onBubbleAppeared = onBubbleAppeared,
                    learningHelp = state.learningHelp
                )
            }

            // 3. 4 Answer Bubbles (~110dp wide) in a 2x2 grid placed cleanly in the middle
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.testTag("answer_bubbles_grid"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top row: options 0 and 1
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (question.options.isNotEmpty()) {
                            AnswerBubbleButton(
                                text = question.options[0],
                                bubbleState = state.bubbleStates.getOrElse(0) { BubbleState.DEFAULT },
                                onClick = { onAnswerClicked(0) },
                                size = bubbleSize,
                                tag = "bubble_option_0"
                            )
                        }
                        if (question.options.size > 1) {
                            AnswerBubbleButton(
                                text = question.options[1],
                                bubbleState = state.bubbleStates.getOrElse(1) { BubbleState.DEFAULT },
                                onClick = { onAnswerClicked(1) },
                                size = bubbleSize,
                                tag = "bubble_option_1"
                            )
                        }
                    }

                    // Bottom row: options 2 and 3
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (question.options.size > 2) {
                            AnswerBubbleButton(
                                text = question.options[2],
                                bubbleState = state.bubbleStates.getOrElse(2) { BubbleState.DEFAULT },
                                onClick = { onAnswerClicked(2) },
                                size = bubbleSize,
                                tag = "bubble_option_2"
                            )
                        }
                        if (question.options.size > 3) {
                            AnswerBubbleButton(
                                text = question.options[3],
                                bubbleState = state.bubbleStates.getOrElse(3) { BubbleState.DEFAULT },
                                onClick = { onAnswerClicked(3) },
                                size = bubbleSize,
                                tag = "bubble_option_3"
                            )
                        }
                    }
                }
            }
        }

        // Floating feedback message banner (e.g. "Great job!", "Try again!")
        AnimatedVisibility(
            visible = state.feedbackMessage != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            state.feedbackMessage?.let { msg ->
                val isSuccess = msg != "Try again!" && msg != "Time's up!"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (isSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F))
                        .border(2.5.dp, Color.White, RoundedCornerShape(24.dp))
                        .padding(horizontal = 28.dp, vertical = 14.dp)
                        .testTag("feedback_banner"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = msg,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}
