package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GameMode
import com.example.ui.components.AnswerBubbleButton
import com.example.ui.components.BubbleState
import com.example.ui.components.DiverCharacter
import com.example.ui.components.GameHeader
import com.example.ui.components.TeacherQuestionArea
import com.example.ui.theme.ChildFriendlyFontFamily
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
    onHintClicked: () -> Unit = {},
    onDismissHint: () -> Unit = {},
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
                    learningHelp = state.learningHelp,
                    isHintInteractive = !state.isProcessingAnswer &&
                        !state.isCharacterSwimmingIn &&
                        !state.isRoundWinSwimmingUp,
                    onHintClicked = onHintClicked
                )
            }

            // 3. Middle space: non-overlapping Hint popup above + 4 Answer Bubbles (2x2 grid) below
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val middleHeight = maxHeight
                val gridSpacing = if (middleHeight < 270.dp) 10.dp else 14.dp
                val gridBubbleSize = if (middleHeight < 316.dp) {
                    ((middleHeight - 92.dp - gridSpacing) / 2f).coerceIn(68.dp, bubbleSize)
                } else {
                    bubbleSize
                }
                val gridHeight = gridBubbleSize * 2 + gridSpacing
                val slack = (middleHeight - gridHeight).coerceAtLeast(0.dp)
                val bottomGridPadding = if (middleHeight < 290.dp) {
                    (slack * 0.16f).coerceIn(4.dp, 20.dp)
                } else {
                    (slack * 0.24f).coerceAtLeast(6.dp)
                }
                val freeTopSpace = (slack - bottomGridPadding).coerceAtLeast(0.dp)
                val popupMaxHeight = freeTopSpace.coerceAtMost(148.dp)

                // Hint Popup Slot: strictly inside free space between teacher bubble and answer bubbles
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(freeTopSpace)
                        .clipToBounds()
                        .align(Alignment.TopCenter),
                    contentAlignment = Alignment.TopCenter
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.isHintPopupVisible && question.clue.isNotBlank(),
                        enter = fadeIn(tween(150)) + scaleIn(
                            initialScale = 0.22f,
                            animationSpec = spring(
                                dampingRatio = 0.60f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            transformOrigin = TransformOrigin(0.92f, 0f)
                        ),
                        exit = fadeOut(tween(140)) + scaleOut(
                            targetScale = 0.65f,
                            animationSpec = tween(140),
                            transformOrigin = TransformOrigin(0.92f, 0f)
                        )
                    ) {
                        HintPopupCard(
                            clue = question.clue,
                            maxHeight = popupMaxHeight,
                            onClose = onDismissHint
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = bottomGridPadding)
                        .testTag("answer_bubbles_grid"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(gridSpacing)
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
                                size = gridBubbleSize,
                                tag = "bubble_option_0"
                            )
                        }
                        if (question.options.size > 1) {
                            AnswerBubbleButton(
                                text = question.options[1],
                                bubbleState = state.bubbleStates.getOrElse(1) { BubbleState.DEFAULT },
                                onClick = { onAnswerClicked(1) },
                                size = gridBubbleSize,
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
                                size = gridBubbleSize,
                                tag = "bubble_option_2"
                            )
                        }
                        if (question.options.size > 3) {
                            AnswerBubbleButton(
                                text = question.options[3],
                                bubbleState = state.bubbleStates.getOrElse(3) { BubbleState.DEFAULT },
                                onClick = { onAnswerClicked(3) },
                                size = gridBubbleSize,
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

@Composable
private fun HintPopupCard(
    clue: String,
    maxHeight: Dp,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val floatTransition = rememberInfiniteTransition(label = "hint_popup_bubbles")
    val bubbleDrift by floatTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_bubble_drift"
    )
    val closeDesc = stringResource(R.string.hint_close_desc)
    val clueFontSize = if (clue.length > 72) 15.sp else 16.5.sp
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .heightIn(max = maxHeight)
            .padding(horizontal = 14.dp, vertical = 2.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // Tiny decorative bubbles framing the popup card
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            fun drawTinyBubble(center: Offset, radius: Float) {
                drawCircle(
                    color = Color(0xCCFFFFFF),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = Color(0xFF81D4FA),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 1.6f)
                )
                drawCircle(
                    color = Color.White,
                    radius = radius * 0.32f,
                    center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f)
                )
            }

            val drift = bubbleDrift.dp.toPx()
            drawTinyBubble(Offset(size.width - 14.dp.toPx(), 6.dp.toPx() + drift), 5.dp.toPx())
            drawTinyBubble(Offset(size.width - 28.dp.toPx(), 1.dp.toPx() - drift * 0.6f), 3.2.dp.toPx())
            drawTinyBubble(Offset(14.dp.toPx(), size.height - 6.dp.toPx() - drift), 4.5.dp.toPx())
            drawTinyBubble(Offset(26.dp.toPx(), size.height - 1.dp.toPx() + drift * 0.5f), 2.8.dp.toPx())
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = (maxHeight - 4.dp).coerceAtLeast(48.dp))
                .shadow(8.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFAFFFFFF),
                            Color(0xF0E6F7FF)
                        )
                    )
                )
                .border(2.dp, Color(0xFF7FD3F7), RoundedCornerShape(22.dp))
                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                .testTag("hint_popup_card"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF8E1))
                    .border(1.5.dp, Color(0xFFFFB300), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = stringResource(R.string.hint_popup_title),
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(vertical = 2.dp)
                    .testTag("hint_popup_scroll")
            ) {
                Text(
                    text = clue,
                    color = Color(0xFF003366),
                    fontFamily = ChildFriendlyFontFamily,
                    fontSize = clueFontSize,
                    fontWeight = FontWeight.Bold,
                    lineHeight = (clueFontSize.value * 1.28f).sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hint_popup_text")
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = closeDesc }
                    .clickable(
                        role = Role.Button,
                        onClickLabel = closeDesc,
                        onClick = onClose
                    )
                    .testTag("hint_popup_close_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE1F5FE))
                        .border(1.2.dp, Color(0xFF81D4FA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
