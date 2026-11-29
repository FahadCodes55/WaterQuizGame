package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.example.data.model.DiverAnimationState
import com.example.data.model.DiverCatalog
import com.example.data.model.DiverCharacterInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val SwimUpEaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
private val SwimInEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

internal const val SWIM_UP_DURATION_MS = 1600
internal const val SWIM_IN_DURATION_MS = 1400
internal const val SWIM_IN_SETTLE_MS = 260
internal const val SWIM_WAVE_AMPLITUDE_DP = 20f
internal const val SWIM_TILT_MAX_DEG = 8f
internal const val SWIM_UP_TARGET_SCALE = 0.9f
internal const val SWIM_WAVE_CYCLES = 2.0

internal const val BLINK_MIN_INTERVAL_MS = 2500L
internal const val BLINK_MAX_INTERVAL_MS = 5000L
internal const val BLINK_DURATION_MS = 120L
internal const val DOUBLE_BLINK_GAP_MS = 110L
internal const val DOUBLE_BLINK_CHANCE = 0.25f

internal suspend fun runBlinkLoop(
    enabled: Boolean,
    hasBlinkImage: Boolean,
    random: Random = Random.Default,
    delayFn: suspend (Long) -> Unit = { delay(it) },
    onBlinkStateChanged: (Boolean) -> Unit
) {
    if (!enabled || !hasBlinkImage) {
        onBlinkStateChanged(false)
        return
    }
    onBlinkStateChanged(false)
    while (true) {
        val waitMs = random.nextLong(BLINK_MIN_INTERVAL_MS, BLINK_MAX_INTERVAL_MS + 1L)
        delayFn(waitMs)
        onBlinkStateChanged(true)
        delayFn(BLINK_DURATION_MS)
        onBlinkStateChanged(false)
        if (random.nextFloat() < DOUBLE_BLINK_CHANCE) {
            delayFn(DOUBLE_BLINK_GAP_MS)
            onBlinkStateChanged(true)
            delayFn(BLINK_DURATION_MS)
            onBlinkStateChanged(false)
        }
    }
}

@Composable
internal fun rememberSafeDrawableImageBitmap(@DrawableRes resId: Int?): ImageBitmap? {
    val context = LocalContext.current
    return remember(resId, context) {
        if (resId == null || resId == 0) {
            null
        } else {
            try {
                val options = BitmapFactory.Options().apply {
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeResource(context.resources, resId, options)?.asImageBitmap()
                    ?: ContextCompat.getDrawable(context, resId)?.toBitmap()?.asImageBitmap()
            } catch (_: Throwable) {
                null
            }
        }
    }
}

@Composable
internal fun rememberDiverBlinkState(
    character: DiverCharacterInfo,
    enabled: Boolean,
    hasBlinkBitmap: Boolean
): Boolean {
    var isBlinking by remember(character.id) { mutableStateOf(false) }
    LaunchedEffect(character.id, character.blinkDrawableRes, enabled, hasBlinkBitmap) {
        runBlinkLoop(
            enabled = enabled,
            hasBlinkImage = character.blinkDrawableRes != null && hasBlinkBitmap,
            onBlinkStateChanged = { blinking -> isBlinking = blinking }
        )
    }
    return isBlinking
}

private data class SwimUpBubbleSpec(
    val spawnProgress: Float,
    val offsetXDp: Float,
    val driftXDp: Float,
    val radiusDp: Float,
    val riseDistanceDp: Float,
    val wobblePhase: Float
)

private fun generateSwimUpBubbles(): List<SwimUpBubbleSpec> {
    val count = 8 // 6-10 bubbles behind the swimming character
    return List(count) { idx ->
        val baseSpawn = (idx.toFloat() / count.toFloat()) * 0.50f
        SwimUpBubbleSpec(
            spawnProgress = (baseSpawn + Random.nextFloat() * 0.05f).coerceIn(0f, 0.55f),
            offsetXDp = Random.nextFloat() * 36f - 18f,
            driftXDp = Random.nextFloat() * 28f - 14f,
            radiusDp = 3.4f + Random.nextFloat() * 4.0f,
            riseDistanceDp = 75f + Random.nextFloat() * 65f,
            wobblePhase = Random.nextFloat() * (2f * PI.toFloat())
        )
    }
}

@Composable
fun DiverCharacter(
    step: Int, // 0 to 8 correct answers
    totalSteps: Int = 8,
    animationState: DiverAnimationState,
    modifier: Modifier = Modifier,
    character: DiverCharacterInfo = DiverCatalog.OLLIE,
    isLockedSilhouette: Boolean = false,
    celebrateTrigger: Int = 0,
    swimSessionKey: Long = 0L,
    viewportHeightDp: Dp = 840.dp,
    characterHeight: Dp = 230.dp,
    maxClimbDistanceDp: Dp = 460.dp,
    imageTestTag: String = "diver_character_image",
    onSwimInSettled: () -> Unit = {},
    onSwimUpCompleted: () -> Unit = {}
) {
    // All character sprites share ~677 x 369 canvas proportions
    val characterWidth = characterHeight * (677f / 369f)
    val density = LocalDensity.current
    val latestOnSwimInSettled by rememberUpdatedState(onSwimInSettled)
    val latestOnSwimUpCompleted by rememberUpdatedState(onSwimUpCompleted)

    // 1. Multi-speed organic idle animations (read inside graphicsLayer to avoid recomposition)
    val infiniteTransition = rememberInfiniteTransition(label = "diver_living_idle")
    val floatPhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "diver_float_phase"
    )
    val swayPhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "diver_sway_phase"
    )
    val breathPhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "diver_breath_phase"
    )

    // Smooth climb ascent along the reef (1 step per correct answer)
    val targetClimbRatio = (step.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
    val animatedClimbState = animateFloatAsState(
        targetValue = targetClimbRatio,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "diver_climb"
    )

    // 2. Shared blink state (2.5-5s interval, ~120ms closed-eye, occasional double blink)
    val normalBitmap = rememberSafeDrawableImageBitmap(character.drawableRes)
        ?: ImageBitmap.imageResource(id = character.drawableRes)
    val blinkBitmap = rememberSafeDrawableImageBitmap(character.blinkDrawableRes)
    val isBlinking = rememberDiverBlinkState(
        character = character,
        enabled = !isLockedSilhouette,
        hasBlinkBitmap = blinkBitmap != null
    )

    // 3. Ambient helmet bubbles: every few seconds release 2 or 3 small rising bubbles
    val ambientBubbleAnim = remember { Animatable(0f) }
    var ambientBubbleCount by remember { mutableIntStateOf(2) }
    var ambientVariation by remember { mutableIntStateOf(0) }

    LaunchedEffect(isLockedSilhouette) {
        if (!isLockedSilhouette) {
            delay(Random.nextLong(900L, 1700L))
            while (true) {
                ambientBubbleCount = Random.nextInt(2, 4) // 2 or 3 bubbles
                ambientVariation = (ambientVariation + 1) % 3
                ambientBubbleAnim.snapTo(0f)
                ambientBubbleAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1350, easing = LinearEasing)
                )
                ambientBubbleAnim.snapTo(0f)
                delay(Random.nextLong(2200L, 3800L))
            }
        } else {
            ambientBubbleAnim.snapTo(0f)
        }
    }

    // 4. Interactive & Round-to-Round Swim Animations
    val bounceAnim = remember { Animatable(0f) }
    val burstAnim = remember { Animatable(0f) }
    val shakeAnim = remember { Animatable(0f) }
    val sparkleAnim = remember { Animatable(0f) }

    // Round-win swim-up state
    val swimUpProgress = remember(swimSessionKey) { Animatable(0f) }
    var swimUpStartOffsetPx by remember(swimSessionKey) { mutableFloatStateOf(0f) }
    var swimUpBubbles by remember(swimSessionKey) { mutableStateOf<List<SwimUpBubbleSpec>>(emptyList()) }

    // Round-start swim-in state (starts at 0f when SWIM_IN so frame 0 begins off-bottom cleanly)
    val swimInProgress = remember(swimSessionKey) {
        Animatable(if (animationState == DiverAnimationState.SWIM_IN) 0f else 1f)
    }
    val settleFloatProgress = remember(swimSessionKey) { Animatable(0f) }
    val idleBlend = remember(swimSessionKey) {
        Animatable(if (animationState == DiverAnimationState.SWIM_IN) 0f else 1f)
    }

    val maxClimbPx = with(density) { maxClimbDistanceDp.toPx() }
    val swimUpExitTopPx = -with(density) { (viewportHeightDp + characterHeight + 160.dp).toPx() }
    val swimInEntryBottomPx = with(density) { (characterHeight + 140.dp).toPx() }

    LaunchedEffect(animationState, swimSessionKey) {
        when (animationState) {
            DiverAnimationState.SWIM_UP -> {
                bounceAnim.snapTo(0f)
                shakeAnim.snapTo(0f)
                idleBlend.snapTo(0f)
                swimUpStartOffsetPx = -(animatedClimbState.value * maxClimbPx)
                swimUpBubbles = generateSwimUpBubbles()
                swimUpProgress.snapTo(0f)
                swimUpProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = SWIM_UP_DURATION_MS, easing = LinearEasing)
                )
                latestOnSwimUpCompleted()
            }

            DiverAnimationState.SWIM_IN -> {
                bounceAnim.snapTo(0f)
                shakeAnim.snapTo(0f)
                swimUpProgress.snapTo(0f)
                swimUpBubbles = emptyList()
                idleBlend.snapTo(0f)
                settleFloatProgress.snapTo(0f)
                swimInProgress.snapTo(0f)
                swimInProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = SWIM_IN_DURATION_MS, easing = LinearEasing)
                )
                // Settle with a small buoyant float and blend smoothly into normal idle
                launch {
                    idleBlend.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = SWIM_IN_SETTLE_MS, easing = FastOutSlowInEasing)
                    )
                }
                settleFloatProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = SWIM_IN_SETTLE_MS, easing = FastOutSlowInEasing)
                )
                settleFloatProgress.snapTo(0f)
                idleBlend.snapTo(1f)
                latestOnSwimInSettled()
            }

            DiverAnimationState.HAPPY_BOUNCE -> {
                idleBlend.snapTo(1f)
                launch {
                    bounceAnim.snapTo(0f)
                    bounceAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                    )
                    bounceAnim.snapTo(0f)
                }
                launch {
                    burstAnim.snapTo(0f)
                    burstAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 750, easing = LinearEasing)
                    )
                    burstAnim.snapTo(0f)
                }
            }

            DiverAnimationState.WRONG_WOBBLE -> {
                idleBlend.snapTo(1f)
                shakeAnim.snapTo(0f)
                shakeAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 420, easing = LinearEasing)
                )
                shakeAnim.snapTo(0f)
            }

            DiverAnimationState.IDLE,
            DiverAnimationState.FALL_DOWN -> {
                idleBlend.snapTo(1f)
                swimUpBubbles = emptyList()
            }
        }
    }

    LaunchedEffect(celebrateTrigger) {
        if (celebrateTrigger > 0) {
            launch {
                bounceAnim.snapTo(0f)
                bounceAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
                )
                bounceAnim.snapTo(0f)
            }
            launch {
                burstAnim.snapTo(0f)
                burstAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 800, easing = LinearEasing)
                )
                burstAnim.snapTo(0f)
            }
            launch {
                sparkleAnim.snapTo(0f)
                sparkleAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
                )
                sparkleAnim.snapTo(0f)
            }
        }
    }

    val floatAmplitudePx = with(density) { 6.dp.toPx() }
    val bounceAmplitudePx = with(density) { 14.dp.toPx() }
    val shakeAmplitudePx = with(density) { 11.dp.toPx() }
    val sWaveAmplitudePx = with(density) { SWIM_WAVE_AMPLITUDE_DP.dp.toPx() }
    val settleAmplitudePx = with(density) { 5.dp.toPx() }

    val displayedBitmap = if (isBlinking && blinkBitmap != null && !isLockedSilhouette) {
        blinkBitmap
    } else {
        normalBitmap
    }
    val silhouetteFilter = remember(isLockedSilhouette) {
        if (isLockedSilhouette) ColorFilter.tint(Color.Black) else null
    }

    Box(
        modifier = modifier.testTag("diver_character_box"),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Swim-up trailing bubbles drawn behind the character in non-translating baseline space
        if (animationState == DiverAnimationState.SWIM_UP && swimUpBubbles.isNotEmpty()) {
            Canvas(
                modifier = Modifier
                    .width(characterWidth)
                    .height(characterHeight)
            ) {
                val p = swimUpProgress.value
                val centerX = size.width * 0.5f
                val diverTrailBaseY = size.height * 0.72f
                for (spec in swimUpBubbles) {
                    if (p >= spec.spawnProgress) {
                        val lifeSpan = (1f - spec.spawnProgress).coerceAtLeast(0.25f)
                        val localT = ((p - spec.spawnProgress) / lifeSpan).coerceIn(0f, 1f)
                        if (localT > 0f && localT < 1f) {
                            val spawnEased = SwimUpEaseInOut.transform(spec.spawnProgress)
                            val spawnDiverY = swimUpStartOffsetPx + (swimUpExitTopPx - swimUpStartOffsetPx) * spawnEased
                            val spawnWaveX = sin(spec.spawnProgress * 2.0 * PI * SWIM_WAVE_CYCLES).toFloat() * sWaveAmplitudePx
                            val flutterX = sin(localT * PI * 2.5 + spec.wobblePhase).toFloat() * 4.dp.toPx()

                            val cx = centerX + spawnWaveX + spec.offsetXDp.dp.toPx() + spec.driftXDp.dp.toPx() * localT + flutterX
                            val cy = diverTrailBaseY + spawnDiverY - spec.riseDistanceDp.dp.toPx() * localT
                            val r = spec.radiusDp.dp.toPx() * (0.9f + localT * 0.25f)
                            val alpha = (sin(localT * PI).toFloat() * (1f - localT * 0.45f) * 0.92f).coerceIn(0f, 1f)

                            drawCircle(
                                color = Color(0xFFB2EBF2).copy(alpha = alpha * 0.58f),
                                radius = r,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = alpha),
                                radius = r,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.3.dp.toPx())
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = alpha),
                                radius = r * 0.28f,
                                center = Offset(cx - r * 0.3f, cy - r * 0.3f)
                            )
                        }
                    }
                }
            }
        }

        // Container translates cleanly via graphicsLayer without recomposing video or UI
        Box(
            modifier = Modifier
                .width(characterWidth)
                .height(characterHeight)
                .graphicsLayer {
                    val isSwimUp = animationState == DiverAnimationState.SWIM_UP
                    val isSwimIn = animationState == DiverAnimationState.SWIM_IN

                    val idleMix = idleBlend.value
                    val idleFloatPx = sin(floatPhaseState.value * Math.PI * 2).toFloat() * floatAmplitudePx * idleMix
                    val happyOffsetPx = -abs(sin(bounceAnim.value * Math.PI * 2)).toFloat() * bounceAmplitudePx
                    val shakeDecay = 1f - shakeAnim.value
                    val wrongShakePx = sin(shakeAnim.value * Math.PI * 6).toFloat() * shakeDecay * shakeAmplitudePx
                    val climbOffsetPx = -(animatedClimbState.value * maxClimbPx)

                    when {
                        isSwimUp -> {
                            val p = swimUpProgress.value
                            val easedP = SwimUpEaseInOut.transform(p)
                            val wavePhase = p * 2.0 * PI * SWIM_WAVE_CYCLES
                            translationY = swimUpStartOffsetPx + (swimUpExitTopPx - swimUpStartOffsetPx) * easedP
                            translationX = sin(wavePhase).toFloat() * sWaveAmplitudePx
                        }
                        isSwimIn -> {
                            val p = swimInProgress.value
                            val easedP = SwimInEaseOut.transform(p)
                            val settleT = settleFloatProgress.value
                            val settleOffsetPx = -sin(settleT * Math.PI * 1.5).toFloat() * settleAmplitudePx * (1f - settleT)
                            val wavePhase = easedP * 2.0 * PI * SWIM_WAVE_CYCLES
                            val waveFade = (1f - settleT)
                            translationY = swimInEntryBottomPx * (1f - easedP) + settleOffsetPx + idleFloatPx
                            translationX = sin(wavePhase).toFloat() * sWaveAmplitudePx * waveFade
                        }
                        else -> {
                            translationY = climbOffsetPx + idleFloatPx + happyOffsetPx
                            translationX = wrongShakePx
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Diver sprite drawn crisp with FilterQuality.High and no blur or alpha fade
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val isSwimUp = animationState == DiverAnimationState.SWIM_UP
                        val isSwimIn = animationState == DiverAnimationState.SWIM_IN

                        val idleMix = idleBlend.value
                        val idleSwayDeg = sin(swayPhaseState.value * Math.PI * 2).toFloat() * 3.0f * idleMix
                        val idleBreathScale = 1f + sin(breathPhaseState.value * Math.PI * 2).toFloat() * 0.03f * idleMix
                        val happyTiltDeg = sin(bounceAnim.value * Math.PI * 2).toFloat() * 8f
                        val happyScale = 1f + sin(bounceAnim.value * Math.PI).toFloat() * 0.08f
                        val shakeDecay = 1f - shakeAnim.value
                        val wrongTiltDeg = sin(shakeAnim.value * Math.PI * 6).toFloat() * shakeDecay * 4f

                        transformOrigin = TransformOrigin.Center

                        when {
                            isSwimUp -> {
                                val p = swimUpProgress.value
                                val easedP = SwimUpEaseInOut.transform(p)
                                val wavePhase = p * 2.0 * PI * SWIM_WAVE_CYCLES
                                val tiltEnvelope = (p / 0.12f).coerceIn(0f, 1f) * ((1f - p) / 0.12f).coerceIn(0f, 1f)
                                rotationZ = cos(wavePhase).toFloat() * SWIM_TILT_MAX_DEG * tiltEnvelope
                                val scaleDown = 1f - (1f - SWIM_UP_TARGET_SCALE) * easedP
                                scaleX = scaleDown
                                scaleY = scaleDown
                            }
                            isSwimIn -> {
                                val p = swimInProgress.value
                                val easedP = SwimInEaseOut.transform(p)
                                val wavePhase = easedP * 2.0 * PI * SWIM_WAVE_CYCLES
                                val tiltEnvelope = (p / 0.12f).coerceIn(0f, 1f) * ((1f - easedP) / 0.18f).coerceIn(0f, 1f)
                                rotationZ = cos(wavePhase).toFloat() * SWIM_TILT_MAX_DEG * tiltEnvelope + idleSwayDeg
                                scaleX = idleBreathScale
                                scaleY = idleBreathScale
                            }
                            else -> {
                                rotationZ = idleSwayDeg + happyTiltDeg + wrongTiltDeg
                                val combinedScale = idleBreathScale * happyScale
                                scaleX = combinedScale
                                scaleY = combinedScale
                            }
                        }
                    }
            ) {
                Image(
                    bitmap = displayedBitmap,
                    contentDescription = "${character.name} Diver",
                    alignment = Alignment.Center,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.High,
                    colorFilter = silhouetteFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(imageTestTag)
                )
            }

            // Lightweight Canvas for ambient helmet bubbles, correct-answer bursts, and unlock sparkles
            val ambientT = ambientBubbleAnim.value
            val burstT = burstAnim.value
            val sparkleT = sparkleAnim.value
            if (ambientT > 0.001f || burstT > 0.001f || sparkleT > 0.001f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val helmetX = size.width * 0.50f
                    val helmetY = size.height * 0.16f
                    val riseMax = size.height * 0.42f

                    // Ambient 2 or 3 small bubbles rising from helmet
                    if (ambientT > 0.001f) {
                        val variationShift = (ambientVariation - 1) * 3.dp.toPx()
                        for (i in 0 until ambientBubbleCount) {
                            val stagger = i * 0.14f
                            val localT = ((ambientT - stagger) / (1f - stagger)).coerceIn(0f, 1f)
                            if (localT > 0f && localT < 1f) {
                                val baseXOffset = when (i) {
                                    0 -> -6.dp.toPx()
                                    1 -> 7.dp.toPx()
                                    else -> 0.dp.toPx()
                                } + variationShift
                                val driftX = sin(localT * Math.PI * 2.5 + i).toFloat() * 4.dp.toPx()
                                val cy = helmetY - localT * riseMax
                                val cx = helmetX + baseXOffset + driftX
                                val r = (3.6f - i * 0.45f).dp.toPx() * (0.85f + localT * 0.35f)
                                val alpha = (1f - localT) * 0.85f

                                drawCircle(
                                    color = Color(0xFFB2EBF2).copy(alpha = alpha * 0.55f),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = alpha),
                                    radius = r,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 1.2.dp.toPx())
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = alpha),
                                    radius = r * 0.28f,
                                    center = Offset(cx - r * 0.32f, cy - r * 0.32f)
                                )
                            }
                        }
                    }

                    // Celebratory bubble burst
                    if (burstT > 0.001f) {
                        val burstRiseMax = size.height * 0.55f
                        for (i in 0 until 6) {
                            val stagger = (i % 3) * 0.08f
                            val localT = ((burstT - stagger) / (1f - stagger)).coerceIn(0f, 1f)
                            if (localT > 0f && localT < 1f) {
                                val spreadAngle = (i - 2.5f) * 9.dp.toPx()
                                val cx = helmetX + spreadAngle * localT + sin(localT * Math.PI * 3 + i).toFloat() * 3.dp.toPx()
                                val cy = helmetY - localT * burstRiseMax
                                val r = (4.8f - (i % 3) * 0.7f).dp.toPx() * (0.9f + localT * 0.3f)
                                val alpha = (1f - localT) * 0.92f

                                drawCircle(
                                    color = Color(0xFF80DEEA).copy(alpha = alpha * 0.65f),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = alpha),
                                    radius = r,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 1.4.dp.toPx())
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = alpha),
                                    radius = r * 0.28f,
                                    center = Offset(cx - r * 0.3f, cy - r * 0.3f)
                                )
                            }
                        }
                    }

                    // Unlock celebration gold & white diamond sparkles
                    if (sparkleT > 0.001f) {
                        val cxCenter = size.width * 0.5f
                        val cyCenter = size.height * 0.45f
                        val maxRadius = size.height * 0.48f
                        val sparkAlpha = sin(sparkleT * PI).toFloat().coerceIn(0f, 1f)
                        for (i in 0 until 8) {
                            val angle = (i * (2.0 * PI / 8.0)) + sparkleT * 0.7
                            val dist = maxRadius * (0.35f + sparkleT * 0.65f)
                            val sx = cxCenter + (cos(angle) * dist).toFloat()
                            val sy = cyCenter + (sin(angle) * dist).toFloat()
                            val arm = (7f + (i % 2) * 3f).dp.toPx() * (0.6f + 0.4f * sparkAlpha)
                            val starPath = Path().apply {
                                moveTo(sx, sy - arm)
                                lineTo(sx + arm * 0.28f, sy - arm * 0.28f)
                                lineTo(sx + arm, sy)
                                lineTo(sx + arm * 0.28f, sy + arm * 0.28f)
                                lineTo(sx, sy + arm)
                                lineTo(sx - arm * 0.28f, sy + arm * 0.28f)
                                lineTo(sx - arm, sy)
                                lineTo(sx - arm * 0.28f, sy - arm * 0.28f)
                                close()
                            }
                            drawPath(
                                path = starPath,
                                color = if (i % 2 == 0) Color(0xFFFFD54F).copy(alpha = sparkAlpha) else Color.White.copy(alpha = sparkAlpha)
                            )
                        }
                    }
                }
            }
        }
    }
}
