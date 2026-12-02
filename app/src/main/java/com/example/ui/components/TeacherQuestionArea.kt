package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DiverAnimationState
import com.example.data.model.LearningHelpState
import com.example.data.model.Question
import com.example.ui.theme.ChildFriendlyFontFamily
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun TeacherQuestionArea(
    question: Question,
    questionKey: String,
    reactionState: DiverAnimationState,
    onBubbleAppeared: () -> Unit,
    modifier: Modifier = Modifier,
    learningHelp: LearningHelpState? = null,
    isHintInteractive: Boolean = true,
    onHintClicked: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TeacherCharacter(
            animationState = reactionState,
            height = 104.dp
        )

        QuestionSpeechBubble(
            question = question,
            questionKey = questionKey,
            onBubbleAppeared = onBubbleAppeared,
            learningHelp = learningHelp,
            modifier = Modifier.weight(1f)
        )

        HintBubbleButton(
            enabled = isHintInteractive && learningHelp == null && question.clue.isNotBlank(),
            onClick = onHintClicked
        )
    }
}

@Composable
fun HintBubbleButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePulse = enabled
    val infiniteTransition = rememberInfiniteTransition(label = "hint_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3200
                0f at 0
                0f at 2200
                1f at 2650 using FastOutSlowInEasing
                0f at 3150 using FastOutSlowInEasing
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "hint_pulse_progress"
    )

    val scale = if (activePulse) 1f + pulseProgress * 0.11f else 1f
    val haloAlpha = if (activePulse) 0.18f + pulseProgress * 0.52f else 0f
    val buttonAlpha = if (enabled) 1f else 0.72f
    val hintDesc = stringResource(R.string.hint_button_desc)

    Box(
        modifier = modifier
            .size(48.dp)
            .semantics { contentDescription = hintDesc }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = hintDesc,
                onClick = onClick
            )
            .testTag("hint_button"),
        contentAlignment = Alignment.Center
    ) {
        if (activePulse) {
            Canvas(modifier = Modifier.size(48.dp)) {
                drawCircle(
                    color = Color(0xFFFFE082).copy(alpha = haloAlpha),
                    radius = (size.minDimension / 2f) * (0.90f + pulseProgress * 0.12f)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(42.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    alpha = buttonAlpha
                }
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFFFF8E1),
                            Color(0xFFFFD54F)
                        ),
                        center = Offset(18f, 14f),
                        radius = 65f
                    )
                )
                .border(
                    width = 2.dp,
                    color = Color(0xFFFFB300),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = Color(0xFFE65100),
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
fun TeacherCharacter(
    animationState: DiverAnimationState,
    modifier: Modifier = Modifier,
    height: Dp = 110.dp
) {
    // teacher.png trimmed aspect ratio: 297 x 418
    val width = height * (297f / 418f)

    // Gentle continuous idle bob
    val infiniteTransition = rememberInfiniteTransition(label = "teacher_idle")
    val idlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "teacher_idle_phase"
    )

    val bounceAnim = remember { Animatable(0f) }
    val tiltAnim = remember { Animatable(0f) }

    LaunchedEffect(animationState) {
        when (animationState) {
            DiverAnimationState.HAPPY_BOUNCE -> {
                bounceAnim.snapTo(0f)
                bounceAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
                )
                bounceAnim.snapTo(0f)
            }
            DiverAnimationState.WRONG_WOBBLE -> {
                tiltAnim.snapTo(0f)
                tiltAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
                )
                tiltAnim.snapTo(0f)
            }
            else -> Unit
        }
    }

    val idleBobY = sin(idlePhase * Math.PI * 2).toFloat() * 4.5f
    val idleSwayAngle = sin(idlePhase * Math.PI * 2).toFloat() * 1.5f

    // Correct answer: nods forward toward the question with a happy double bounce
    val happyBounceY = -abs(sin(bounceAnim.value * Math.PI * 2)).toFloat() * 14f
    val happyNodAngle = sin(bounceAnim.value * Math.PI * 3).toFloat() * 9.5f
    val happyScale = 1f + sin(bounceAnim.value * Math.PI).toFloat() * 0.08f

    // Wrong answer: brief sympathetic head tilt
    val wrongTiltAngle = -sin(tiltAnim.value * Math.PI).toFloat() * 16f
    val wrongDipY = sin(tiltAnim.value * Math.PI).toFloat() * 4f

    Image(
        painter = painterResource(id = R.drawable.teacher),
        contentDescription = "Teacher Dolphin",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .width(width)
            .height(height)
            .graphicsLayer {
                translationY = idleBobY + happyBounceY + wrongDipY
                rotationZ = idleSwayAngle + happyNodAngle + wrongTiltAngle
                scaleX = happyScale
                scaleY = happyScale
                transformOrigin = TransformOrigin(0.5f, 0.72f)
            }
            .testTag("teacher_character")
    )
}

@Composable
fun QuestionSpeechBubble(
    question: Question,
    questionKey: String,
    onBubbleAppeared: () -> Unit,
    modifier: Modifier = Modifier,
    learningHelp: LearningHelpState? = null
) {
    val latestOnBubbleAppeared by rememberUpdatedState(onBubbleAppeared)

    val bubbleScale = remember { Animatable(1f) }
    val bubbleAlpha = remember { Animatable(1f) }
    val contentAlpha = remember { Animatable(1f) }

    val bubbleFillColor by animateColorAsState(
        targetValue = if (learningHelp != null) Color(0xFFFFFEF6) else Color(0xFAFFFFFF),
        animationSpec = tween(durationMillis = 180),
        label = "bubble_fill_color"
    )
    val bubbleBorderColor by animateColorAsState(
        targetValue = if (learningHelp != null) Color(0xFFFFCA28) else Color(0xFF7FD3F7),
        animationSpec = tween(durationMillis = 180),
        label = "bubble_border_color"
    )

    LaunchedEffect(questionKey) {
        bubbleScale.snapTo(0.65f)
        bubbleAlpha.snapTo(0f)
        contentAlpha.snapTo(0f)

        val alphaJob = launch {
            bubbleAlpha.animateTo(1f, animationSpec = tween(durationMillis = 140))
        }
        bubbleScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.56f,
                stiffness = Spring.StiffnessMedium
            )
        )
        alphaJob.join()

        contentAlpha.animateTo(1f, animationSpec = tween(durationMillis = 160))
        latestOnBubbleAppeared()
    }

    val formattedPrompt = formatSpeechQuestionPrompt(question.prompt)
    val promptFontSize = when {
        question.prompt.contains('\n') -> 14.5.sp
        formattedPrompt.length <= 18 -> 22.sp
        formattedPrompt.length <= 30 -> 19.sp
        formattedPrompt.length <= 46 -> 16.5.sp
        else -> 14.5.sp
    }

    Box(
        modifier = modifier
            .heightIn(min = 98.dp)
            .graphicsLayer {
                scaleX = bubbleScale.value
                scaleY = bubbleScale.value
                alpha = bubbleAlpha.value
                transformOrigin = TransformOrigin(0.05f, 0.5f)
            }
            .drawWithCache {
                val tailWidth = 14.dp.toPx()
                val cornerRadius = 22.dp.toPx()
                val strokeWidth = 2.5.dp.toPx()
                val bodyLeft = tailWidth
                val bodyRight = size.width - strokeWidth / 2f
                val bodyTop = strokeWidth / 2f
                val bodyBottom = size.height - strokeWidth / 2f
                val bodyHeight = (bodyBottom - bodyTop).coerceAtLeast(cornerRadius * 2f + 4f)
                val safeCorner = cornerRadius.coerceAtMost(bodyHeight / 2.2f)
                val tailHalfHeight = 10.dp.toPx().coerceAtMost((bodyHeight - safeCorner * 2f) / 2f)
                val tailMidY = (bodyTop + bodyHeight * 0.5f)
                    .coerceIn(bodyTop + safeCorner + tailHalfHeight, bodyBottom - safeCorner - tailHalfHeight)

                val bubblePath = Path().apply {
                    // Top edge left-to-right
                    moveTo(bodyLeft + safeCorner, bodyTop)
                    lineTo(bodyRight - safeCorner, bodyTop)
                    // Top-right corner
                    arcTo(
                        rect = Rect(
                            left = bodyRight - safeCorner * 2f,
                            top = bodyTop,
                            right = bodyRight,
                            bottom = bodyTop + safeCorner * 2f
                        ),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )
                    // Right edge
                    lineTo(bodyRight, bodyBottom - safeCorner)
                    // Bottom-right corner
                    arcTo(
                        rect = Rect(
                            left = bodyRight - safeCorner * 2f,
                            top = bodyBottom - safeCorner * 2f,
                            right = bodyRight,
                            bottom = bodyBottom
                        ),
                        startAngleDegrees = 0f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )
                    // Bottom edge
                    lineTo(bodyLeft + safeCorner, bodyBottom)
                    // Bottom-left corner
                    arcTo(
                        rect = Rect(
                            left = bodyLeft,
                            top = bodyBottom - safeCorner * 2f,
                            right = bodyLeft + safeCorner * 2f,
                            bottom = bodyBottom
                        ),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )
                    // Left edge up to bottom of tail
                    lineTo(bodyLeft, tailMidY + tailHalfHeight)
                    // Tail pointing left toward teacher dolphin's pointing flipper
                    quadraticTo(
                        x1 = bodyLeft * 0.35f,
                        y1 = tailMidY + tailHalfHeight * 0.65f,
                        x2 = 2.dp.toPx(),
                        y2 = tailMidY
                    )
                    quadraticTo(
                        x1 = bodyLeft * 0.35f,
                        y1 = tailMidY - tailHalfHeight * 0.55f,
                        x2 = bodyLeft,
                        y2 = tailMidY - tailHalfHeight
                    )
                    // Left edge up to top-left corner
                    lineTo(bodyLeft, bodyTop + safeCorner)
                    // Top-left corner
                    arcTo(
                        rect = Rect(
                            left = bodyLeft,
                            top = bodyTop,
                            right = bodyLeft + safeCorner * 2f,
                            bottom = bodyTop + safeCorner * 2f
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )
                    close()
                }

                onDrawBehind {
                    // Soft drop shadow behind bubble
                    translate(left = 0f, top = 4.dp.toPx()) {
                        drawPath(
                            path = bubblePath,
                            color = Color(0x28002B55)
                        )
                    }
                    // Crisp white / warm cream fill
                    drawPath(
                        path = bubblePath,
                        color = bubbleFillColor
                    )
                    // Soft rounded ocean-blue or warm golden border
                    drawPath(
                        path = bubblePath,
                        color = bubbleBorderColor,
                        style = Stroke(
                            width = strokeWidth,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
            .padding(start = 24.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
            .testTag("question_card"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = contentAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (learningHelp != null) {
                Text(
                    text = learningHelp.friendlyMessage,
                    color = Color(0xFF00796B),
                    fontFamily = ChildFriendlyFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_learning_help_text")
                )
            } else {
                if (question.visual != null) {
                    QuestionVisualArea(visual = question.visual)
                }

                Text(
                    text = formattedPrompt,
                    color = Color(0xFF003366),
                    fontFamily = ChildFriendlyFontFamily,
                    fontSize = promptFontSize,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = (promptFontSize.value * 1.25f).sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("question_prompt_text")
                )
            }
        }
    }
}

/**
 * Formats question prompts using non-breaking spaces (\u00A0) so a single word
 * or trailing symbol (such as '?' or '=') is never left alone on a line.
 */
internal fun formatSpeechQuestionPrompt(prompt: String): String {
    if (prompt.contains('\n')) {
        return prompt.split('\n')
            .map { line -> formatSingleSpeechLine(line) }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
    }
    return formatSingleSpeechLine(prompt)
}

private fun formatSingleSpeechLine(line: String): String {
    val trimmed = line.trim()
    val words = trimmed.split(" ").filter { it.isNotEmpty() }
    if (words.size <= 1) return trimmed
    if (words.size == 2) return "${words[0]}\u00A0${words[1]}"
    if (words.size == 3) {
        // Keep short 3-word prompts together so 1 word is never isolated on its own line
        return if (trimmed.length <= 22) {
            words.joinToString("\u00A0")
        } else {
            "${words[0]}\u00A0${words[1]} ${words[2]}"
        }
    }

    val lastWord = words.last()
    val keepTrailingCount = if (lastWord == "?" || lastWord == "=" || lastWord.length == 1) 3 else 2
    if (words.size <= keepTrailingCount + 1) {
        // Too few words to split safely without stranding 1 word: bind leading pair + trailing group
        val leading = "${words[0]}\u00A0${words[1]}"
        val rest = words.drop(2).joinToString("\u00A0")
        return if (rest.isEmpty()) leading else "$leading $rest"
    }

    val firstPair = "${words[0]}\u00A0${words[1]}"
    val middle = words.subList(2, words.size - keepTrailingCount).joinToString(" ")
    val trailingGroup = words.takeLast(keepTrailingCount).joinToString("\u00A0")

    return buildString {
        append(firstPair)
        if (middle.isNotEmpty()) {
            append(' ')
            append(middle)
        }
        append(' ')
        append(trailingGroup)
    }
}
