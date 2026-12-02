package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.data.model.PearlWeekState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val pearlWeekDayLetters = listOf("M", "T", "W", "T", "F", "S", "S")
private val pearlWeekDayFullNames = listOf(
    "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
)

private fun decodePearlCardBitmap(
    context: Context,
    @DrawableRes resId: Int,
    sampleSize: Int = 2
): ImageBitmap? {
    if (resId == 0) return null
    return try {
        val options = BitmapFactory.Options().apply {
            inScaled = false
            inSampleSize = sampleSize.coerceAtLeast(1)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        BitmapFactory.decodeResource(context.resources, resId, options)?.asImageBitmap()
            ?: ContextCompat.getDrawable(context, resId)?.toBitmap()?.asImageBitmap()
    } catch (_: Throwable) {
        null
    }
}

@Composable
fun PearlWeekCard(
    state: PearlWeekState,
    isCompact: Boolean,
    popDayIndex: Int? = null,
    onPopAnimationFinished: () -> Unit = {},
    modifier: Modifier = Modifier,
    @DrawableRes emptyShellResId: Int = R.drawable.shell_empty,
    @DrawableRes pearlShellResId: Int = R.drawable.shell_pearl,
    @DrawableRes crownFishResId: Int = R.drawable.crown_fish
) {
    val context = LocalContext.current
    var emptyShellBitmap by remember(emptyShellResId) { mutableStateOf<ImageBitmap?>(null) }
    var pearlShellBitmap by remember(pearlShellResId) { mutableStateOf<ImageBitmap?>(null) }
    var crownFishBitmap by remember(crownFishResId) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(emptyShellResId, pearlShellResId, crownFishResId) {
        withContext(Dispatchers.IO) {
            val emptyBmp = decodePearlCardBitmap(context, emptyShellResId, sampleSize = 2)
            val pearlBmp = decodePearlCardBitmap(context, pearlShellResId, sampleSize = 2)
            val crownBmp = decodePearlCardBitmap(context, crownFishResId, sampleSize = 2)
            emptyShellBitmap = emptyBmp
            pearlShellBitmap = pearlBmp
            crownFishBitmap = crownBmp
        }
    }

    val cardShape = RoundedCornerShape(18.dp)
    val sharedTransition = rememberInfiniteTransition(label = "pearl_week_shared_anim")

    // Soft pulsing peach glow cycle for today's waiting shell (0f..1f)
    val todayPeachPulse by sharedTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "today_peach_pulse"
    )

    // Twinkling sparkle cycle for today's waiting sparkles and earned pearl highlights
    val sparkleCycle by sharedTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pearl_twinkle_cycle"
    )

    val borderBrush = if (state.isCompleteWeek) {
        Brush.horizontalGradient(
            listOf(Color(0xFFFFD54F), Color(0xFFFFF59D), Color(0xFFFFCA28))
        )
    } else {
        Brush.horizontalGradient(
            listOf(Color(0xFF80DEEA), Color(0xFFB3E5FC), Color(0xFFFFE0EC))
        )
    }

    Column(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = cardShape,
                ambientColor = Color(0xFF80DEEA),
                spotColor = if (state.isCompleteWeek) Color(0xFFFFD54F) else Color(0xFF4DD0E1)
            )
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xEAFFFFFF),
                        Color(0xE0EFF9FF),
                        Color(0xE0F6FBFF)
                    )
                )
            )
            .border(width = 1.8.dp, brush = borderBrush, shape = cardShape)
            .padding(
                horizontal = if (isCompact) 10.dp else 12.dp,
                vertical = if (isCompact) 3.dp else 4.dp
            )
            .testTag("pearl_week_card"),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 1.dp else 2.dp)
    ) {
        // Slim top header: "Pearl Week" on left + quiet "Days played: N" + "3/7" progress pill on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.pearl_week_title),
                color = Color(0xFF003366),
                fontSize = if (isCompact) 11.5.sp else 12.5.sp,
                lineHeight = if (isCompact) 14.sp else 15.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xCCF0F8FF))
                        .border(1.dp, Color(0xFFB3E5FC), RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "Days played: ${state.totalDaysPlayed}",
                        color = Color(0xFF026094),
                        fontSize = if (isCompact) 9.5.sp else 10.sp,
                        lineHeight = if (isCompact) 12.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.testTag("pearl_week_total_days")
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (state.isCompleteWeek) Color(0xFFFFF8E1) else Color(0xFFE0F7FA)
                        )
                        .border(
                            width = 1.dp,
                            color = if (state.isCompleteWeek) Color(0xFFFFCA28) else Color(0xFF4DD0E1),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 7.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "${state.pearlsThisWeek}/7",
                        color = if (state.isCompleteWeek) Color(0xFF795500) else Color(0xFF004D66),
                        fontSize = if (isCompact) 10.5.sp else 11.sp,
                        lineHeight = if (isCompact) 13.sp else 14.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        modifier = Modifier.testTag("pearl_week_count")
                    )
                }
            }
        }

        // 7 Mon-Sun shell slots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            pearlWeekDayLetters.forEachIndexed { index, letter ->
                val hasPearl = state.dayPearls.getOrElse(index) { false }
                val isToday = state.todayDayIndex == index
                val isSeventhSlot = index == 6

                PearlShellSlot(
                    dayIndex = index,
                    dayLetter = letter,
                    hasPearl = hasPearl,
                    isToday = isToday,
                    isSeventhSlot = isSeventhSlot,
                    isWeekComplete = state.isCompleteWeek,
                    isCompact = isCompact,
                    todayPeachPulse = todayPeachPulse,
                    sparkleCycle = sparkleCycle,
                    shouldAnimatePop = popDayIndex == index && hasPearl,
                    emptyShellBitmap = emptyShellBitmap,
                    pearlShellBitmap = pearlShellBitmap,
                    crownFishBitmap = crownFishBitmap,
                    onPopAnimationFinished = onPopAnimationFinished,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PearlShellSlot(
    dayIndex: Int,
    dayLetter: String,
    hasPearl: Boolean,
    isToday: Boolean,
    isSeventhSlot: Boolean,
    isWeekComplete: Boolean,
    isCompact: Boolean,
    todayPeachPulse: Float,
    sparkleCycle: Float,
    shouldAnimatePop: Boolean,
    emptyShellBitmap: ImageBitmap?,
    pearlShellBitmap: ImageBitmap?,
    crownFishBitmap: ImageBitmap?,
    onPopAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showTodayWaiting = isToday && !hasPearl
    val isFadedEmpty = !hasPearl && !isToday

    val pearlCrossFade = remember(dayIndex) { Animatable(if (hasPearl && !shouldAnimatePop) 1f else 0f) }
    val pearlPopScale = remember(dayIndex) { Animatable(1f) }
    val burstProgress = remember(dayIndex) { Animatable(0f) }

    LaunchedEffect(shouldAnimatePop, hasPearl) {
        if (shouldAnimatePop && hasPearl) {
            pearlCrossFade.snapTo(0f)
            pearlPopScale.snapTo(0.72f)
            burstProgress.snapTo(0.05f)
            val fadeJob = launch {
                pearlCrossFade.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                )
            }
            val scaleJob = launch {
                pearlPopScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            val burstJob = launch {
                burstProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
                )
                delay(100L)
                burstProgress.snapTo(0f)
            }
            fadeJob.join()
            scaleJob.join()
            burstJob.join()
            onPopAnimationFinished()
        } else {
            pearlCrossFade.snapTo(if (hasPearl) 1f else 0f)
            pearlPopScale.snapTo(1f)
            burstProgress.snapTo(0f)
        }
    }

    val fullDayName = pearlWeekDayFullNames.getOrElse(dayIndex) { dayLetter }
    val slotDesc = buildString {
        append(fullDayName)
        when {
            hasPearl -> append(" earned pearl shell")
            isToday -> append(" waiting shell today")
            else -> append(" empty shell")
        }
        if (isSeventhSlot) {
            append(if (isWeekComplete) " Pearl Crown Fish unlocked" else " Pearl Crown Fish locked")
        }
    }

    // Identical shell dimensions and centered bottom alignment across every slot
    val shellWidth = if (isCompact) 23.dp else 25.dp
    val shellHeight = if (isCompact) 27.dp else 29.dp
    val containerWidth = if (isCompact) 34.dp else 38.dp
    val containerHeight = if (isCompact) 28.dp else 30.dp

    Column(
        modifier = modifier
            .semantics { contentDescription = slotDesc }
            .testTag("pearl_slot_$dayIndex"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Box(
            modifier = Modifier.size(width = containerWidth, height = containerHeight),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Soft pulsing peach glow + 3 small twinkling sparkles behind today's waiting shell
            if (showTodayWaiting) {
                Canvas(
                    modifier = Modifier
                        .size(width = containerWidth, height = containerHeight)
                        .testTag("pearl_slot_today_glow")
                ) {
                    val glowCenter = Offset(size.width * 0.5f, size.height * 0.58f)
                    val glowRadius = size.minDimension * (0.56f + 0.10f * todayPeachPulse)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFB284).copy(alpha = 0.56f + 0.24f * todayPeachPulse),
                                Color(0xFFFFD1B3).copy(alpha = 0.34f + 0.16f * todayPeachPulse),
                                Color(0x00FFD1B3)
                            ),
                            center = glowCenter,
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = glowCenter
                    )

                    // Three small twinkling sparkles around today's empty shell
                    drawTodayWaitingSparkles(
                        sparkleCycle = sparkleCycle,
                        shellWidth = shellWidth.toPx(),
                        shellHeight = shellHeight.toPx()
                    )
                }
            }

            // Identical shell container for shell_empty.png & shell_pearl.png cross-fade + pop
            val shellAlpha = if (isFadedEmpty) 0.6f else 1f
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(width = shellWidth, height = shellHeight)
                    .graphicsLayer {
                        scaleX = pearlPopScale.value
                        scaleY = pearlPopScale.value
                    },
                contentAlignment = Alignment.Center
            ) {
                val showEmptyLayer = !hasPearl || pearlCrossFade.value < 0.99f
                val showPearlLayer = hasPearl && pearlCrossFade.value > 0.01f

                if (showEmptyLayer) {
                    val emptyLayerAlpha = if (hasPearl) {
                        (1f - pearlCrossFade.value).coerceIn(0f, 1f)
                    } else {
                        shellAlpha
                    }
                    if (emptyShellBitmap != null) {
                        Image(
                            bitmap = emptyShellBitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(emptyLayerAlpha)
                                .testTag("pearl_slot_empty_img_$dayIndex")
                        )
                    } else {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(emptyLayerAlpha)
                                .testTag("pearl_slot_empty_img_$dayIndex")
                        ) {
                            drawClamShellSlotFallback(
                                openAmount = if (showTodayWaiting) 0.35f + 0.45f * todayPeachPulse else 0f,
                                hasPearl = false,
                                isTodayWaiting = showTodayWaiting,
                                todayPulse = todayPeachPulse,
                                sparkleCycle = sparkleCycle,
                                dayIndex = dayIndex
                            )
                        }
                    }
                }

                if (showPearlLayer) {
                    val pearlLayerAlpha = pearlCrossFade.value.coerceIn(0f, 1f)
                    if (pearlShellBitmap != null) {
                        Image(
                            bitmap = pearlShellBitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(pearlLayerAlpha)
                                .testTag("pearl_orb_$dayIndex")
                        )
                    } else {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(pearlLayerAlpha)
                                .testTag("pearl_orb_$dayIndex")
                        ) {
                            drawClamShellSlotFallback(
                                openAmount = 1f,
                                hasPearl = true,
                                isTodayWaiting = false,
                                todayPulse = 0f,
                                sparkleCycle = sparkleCycle,
                                dayIndex = dayIndex
                            )
                        }
                    }
                }

                // Subtle periodic twinkle over earned pearl shell
                if (hasPearl && !shouldAnimatePop) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val phase = (sparkleCycle + dayIndex * 0.14f) % 1f
                        if (phase < 0.28f) {
                            val twinkleAlpha = sin((phase / 0.28f) * PI).toFloat().coerceIn(0f, 1f)
                            drawFourPointSparkle(
                                center = Offset(size.width * 0.66f, size.height * 0.38f),
                                arm = size.minDimension * (0.13f + 0.05f * twinkleAlpha),
                                primaryColor = Color.White.copy(alpha = 0.95f * twinkleAlpha),
                                secondaryColor = Color(0xFFFFD1E8).copy(alpha = 0.9f * twinkleAlpha)
                            )
                        }
                    }
                }
            }

            // Sparkle burst overlay on first round completion of the day
            if (burstProgress.value > 0f) {
                Canvas(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = containerWidth, height = containerHeight)
                        .testTag("pearl_pop_burst")
                ) {
                    val p = burstProgress.value
                    val ringAlpha = (1f - p) * 0.9f
                    val center = Offset(size.width * 0.5f, size.height * 0.55f)
                    val ringRadius = size.minDimension * (0.28f + p * 0.36f)
                    drawCircle(
                        color = Color(0xFFFFD54F).copy(alpha = ringAlpha),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                    for (s in 0 until 6) {
                        val angle = (s / 6.0) * 2.0 * PI
                        val dist = ringRadius * 1.08f
                        val sx = center.x + cos(angle).toFloat() * dist
                        val sy = center.y + sin(angle).toFloat() * dist
                        drawCircle(
                            color = if (s % 2 == 0) {
                                Color(0xFFFFF176).copy(alpha = ringAlpha)
                            } else {
                                Color(0xFFFFC1E3).copy(alpha = ringAlpha)
                            },
                            radius = 2.dp.toPx(),
                            center = Offset(sx, sy)
                        )
                    }
                }
            }

            // 7th slot: small crown_fish.png (dimmed + tiny lock until 7th pearl; full colour + celebration when earned)
            if (isSeventhSlot) {
                SeventhSlotCrownFishBadge(
                    crownFishBitmap = crownFishBitmap,
                    isUnlocked = isWeekComplete,
                    isCompact = isCompact,
                    sparkleCycle = sparkleCycle,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }

        Text(
            text = dayLetter,
            color = when {
                isToday -> Color(0xFF01579B)
                hasPearl -> Color(0xFF004D80)
                else -> Color(0xFF607D8B)
            },
            fontSize = if (isCompact) 9.sp else 9.5.sp,
            lineHeight = if (isCompact) 11.sp else 12.sp,
            fontWeight = if (isToday || hasPearl) FontWeight.Black else FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun SeventhSlotCrownFishBadge(
    crownFishBitmap: ImageBitmap?,
    isUnlocked: Boolean,
    isCompact: Boolean,
    sparkleCycle: Float,
    modifier: Modifier = Modifier
) {
    val badgeWidth = if (isCompact) 18.dp else 20.dp
    val badgeHeight = if (isCompact) 16.dp else 18.dp

    val dimmedFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
    }

    Box(
        modifier = modifier
            .size(width = badgeWidth + 4.dp, height = badgeHeight + 4.dp)
            .testTag("pearl_slot_7_crown"),
        contentAlignment = Alignment.Center
    ) {
        if (isUnlocked) {
            // Soft golden celebration glow & sparkles around the unlocked Crown Fish
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("pearl_slot_7_celebration")
            ) {
                val glowCenter = Offset(size.width * 0.5f, size.height * 0.5f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFFF176).copy(alpha = 0.72f),
                            Color(0x00FFF176)
                        ),
                        center = glowCenter,
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = glowCenter
                )
                val pulse = sin(sparkleCycle * 2f * PI).toFloat() * 0.5f + 0.5f
                drawFourPointSparkle(
                    center = Offset(size.width * 0.16f, size.height * 0.20f),
                    arm = 2.6.dp.toPx() * (0.7f + 0.3f * pulse),
                    primaryColor = Color(0xFFFFD54F),
                    secondaryColor = Color.White
                )
                drawFourPointSparkle(
                    center = Offset(size.width * 0.86f, size.height * 0.24f),
                    arm = 2.4.dp.toPx() * (1.0f - 0.3f * pulse),
                    primaryColor = Color.White,
                    secondaryColor = Color(0xFFFFB74D)
                )
            }
        }

        if (crownFishBitmap != null) {
            Image(
                bitmap = crownFishBitmap,
                contentDescription = if (isUnlocked) "Pearl Crown Fish unlocked" else "Pearl Crown Fish locked",
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.High,
                colorFilter = if (isUnlocked) null else dimmedFilter,
                modifier = Modifier
                    .size(width = badgeWidth, height = badgeHeight)
                    .alpha(if (isUnlocked) 1f else 0.52f)
            )
        } else {
            Canvas(
                modifier = Modifier
                    .size(width = badgeWidth, height = badgeHeight)
                    .alpha(if (isUnlocked) 1f else 0.52f)
            ) {
                drawMiniGoldenCrownFallback(
                    centerX = size.width * 0.5f,
                    baseY = size.height * 0.85f,
                    crownWidth = size.width * 0.82f,
                    crownHeight = size.height * 0.65f
                )
            }
        }

        if (!isUnlocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(Color(0xF5FFFFFF))
                    .border(0.8.dp, Color(0xFF90A4AE), CircleShape)
                    .testTag("pearl_slot_7_lock"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = Color(0xFF455A64),
                    modifier = Modifier.size(7.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawTodayWaitingSparkles(
    sparkleCycle: Float,
    shellWidth: Float,
    shellHeight: Float
) {
    val cx = size.width * 0.5f
    val bottomY = size.height
    val spots = listOf(
        Triple(cx - shellWidth * 0.52f, bottomY - shellHeight * 0.72f, 0.0f),
        Triple(cx + shellWidth * 0.50f, bottomY - shellHeight * 0.62f, 0.33f),
        Triple(cx - shellWidth * 0.08f, bottomY - shellHeight * 0.98f, 0.66f)
    )
    for ((sx, sy, offset) in spots) {
        val local = (sparkleCycle + offset) % 1f
        val intensity = (sin(local * 2f * PI).toFloat() * 0.5f + 0.5f).coerceIn(0.15f, 1f)
        drawFourPointSparkle(
            center = Offset(sx, sy),
            arm = 2.8.dp.toPx() * (0.6f + 0.45f * intensity),
            primaryColor = Color.White.copy(alpha = 0.92f * intensity),
            secondaryColor = Color(0xFFFFB284).copy(alpha = 0.92f * intensity)
        )
    }
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    arm: Float,
    primaryColor: Color,
    secondaryColor: Color
) {
    drawLine(
        color = primaryColor,
        start = Offset(center.x - arm, center.y),
        end = Offset(center.x + arm, center.y),
        strokeWidth = 1.3.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = secondaryColor,
        start = Offset(center.x, center.y - arm),
        end = Offset(center.x, center.y + arm),
        strokeWidth = 1.3.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawMiniGoldenCrownFallback(
    centerX: Float,
    baseY: Float,
    crownWidth: Float,
    crownHeight: Float
) {
    val left = centerX - crownWidth * 0.5f
    val right = centerX + crownWidth * 0.5f
    val top = baseY - crownHeight
    val crownPath = Path().apply {
        moveTo(left, baseY)
        lineTo(left - crownWidth * 0.08f, top + crownHeight * 0.22f)
        lineTo(centerX - crownWidth * 0.22f, baseY - crownHeight * 0.42f)
        lineTo(centerX, top)
        lineTo(centerX + crownWidth * 0.22f, baseY - crownHeight * 0.42f)
        lineTo(right + crownWidth * 0.08f, top + crownHeight * 0.22f)
        lineTo(right, baseY)
        close()
    }
    drawPath(
        path = crownPath,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFB300)))
    )
    drawPath(
        path = crownPath,
        color = Color(0xFF8D6E00).copy(alpha = 0.75f),
        style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawClamShellSlotFallback(
    openAmount: Float,
    hasPearl: Boolean,
    isTodayWaiting: Boolean,
    todayPulse: Float,
    sparkleCycle: Float,
    dayIndex: Int
) {
    val centerX = size.width * 0.5f
    val bottomY = size.height * 0.94f
    val radiusX = size.width * 0.46f
    val shellHeight = size.height * 0.74f

    val shellFillBase = when {
        hasPearl -> Color(0xFFFFE6EE)
        isTodayWaiting -> Color(0xFFFFF0E8)
        else -> Color(0xFFD7ECF7)
    }
    val shellStrokeColor = when {
        hasPearl -> Color(0xFFF48FB1)
        isTodayWaiting -> Color(0xFFFFAB91)
        else -> Color(0xFF78909C)
    }

    val lowerTopY = bottomY - shellHeight * 0.42f
    val lowerLeft = centerX - radiusX
    val lowerRight = centerX + radiusX

    val lidLift = shellHeight * 0.56f * openAmount
    val upperLidTopY = lowerTopY - shellHeight * 0.48f - lidLift * 0.45f

    if (openAmount > 0.05f) {
        val upperPath = Path().apply {
            moveTo(lowerLeft + radiusX * 0.08f, lowerTopY + shellHeight * 0.06f)
            quadraticTo(centerX - radiusX * 0.85f, upperLidTopY + shellHeight * 0.12f, centerX, upperLidTopY)
            quadraticTo(centerX + radiusX * 0.85f, upperLidTopY + shellHeight * 0.12f, lowerRight - radiusX * 0.08f, lowerTopY + shellHeight * 0.06f)
            quadraticTo(centerX, lowerTopY + shellHeight * 0.20f, lowerLeft + radiusX * 0.08f, lowerTopY + shellHeight * 0.06f)
            close()
        }
        drawPath(
            path = upperPath,
            brush = Brush.verticalGradient(listOf(shellFillBase, Color(0xFFFFF8FA)))
        )
        drawPath(
            path = upperPath,
            color = shellStrokeColor,
            style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round)
        )
        val socketCenter = Offset(centerX, lowerTopY + shellHeight * 0.04f)
        drawOval(
            color = if (isTodayWaiting) {
                Color(0xFFFFCCBC).copy(alpha = 0.55f + 0.25f * todayPulse)
            } else {
                Color(0xFFF8BBD0).copy(alpha = 0.48f)
            },
            topLeft = Offset(socketCenter.x - radiusX * 0.44f, socketCenter.y - shellHeight * 0.10f),
            size = Size(radiusX * 0.88f, shellHeight * 0.24f)
        )
    }

    if (hasPearl) {
        val pearlRadius = minOf(radiusX * 0.45f, shellHeight * 0.42f).coerceAtLeast(1f)
        val pearlCenter = Offset(centerX, lowerTopY - pearlRadius * 0.28f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFF7FA), Color(0xFFFFDAE7), Color(0xFFD7ECF6)),
                center = Offset(pearlCenter.x - pearlRadius * 0.28f, pearlCenter.y - pearlRadius * 0.30f),
                radius = pearlRadius * 1.45f
            ),
            radius = pearlRadius,
            center = pearlCenter
        )
        drawCircle(
            color = Color(0xFFF48FB1).copy(alpha = 0.55f),
            radius = pearlRadius,
            center = pearlCenter,
            style = Stroke(width = 0.9.dp.toPx())
        )
        val phase = (sparkleCycle + dayIndex * 0.14f) % 1f
        if (phase < 0.28f) {
            val twinkleAlpha = sin((phase / 0.28f) * PI).toFloat().coerceIn(0f, 1f)
            drawFourPointSparkle(
                center = Offset(pearlCenter.x + pearlRadius * 0.56f, pearlCenter.y - pearlRadius * 0.56f),
                arm = pearlRadius * 0.48f,
                primaryColor = Color.White.copy(alpha = twinkleAlpha),
                secondaryColor = Color(0xFFFFC1E3).copy(alpha = twinkleAlpha)
            )
        }
    }

    if (openAmount <= 0.05f) {
        val closedTopY = bottomY - shellHeight * 0.78f
        val closedPath = Path().apply {
            moveTo(lowerLeft, bottomY - shellHeight * 0.25f)
            quadraticTo(centerX - radiusX * 0.85f, closedTopY, centerX, closedTopY)
            quadraticTo(centerX + radiusX * 0.85f, closedTopY, lowerRight, bottomY - shellHeight * 0.25f)
            quadraticTo(centerX, bottomY + shellHeight * 0.06f, lowerLeft, bottomY - shellHeight * 0.25f)
            close()
        }
        drawPath(
            path = closedPath,
            brush = Brush.verticalGradient(listOf(Color(0xFFE3F2FD), Color(0xFFB0D4E8)))
        )
        drawPath(
            path = closedPath,
            color = shellStrokeColor,
            style = Stroke(width = 1.15.dp.toPx(), join = StrokeJoin.Round)
        )
    } else {
        val lowerPath = Path().apply {
            moveTo(lowerLeft, lowerTopY + shellHeight * 0.04f)
            quadraticTo(centerX, lowerTopY + shellHeight * 0.22f, lowerRight, lowerTopY + shellHeight * 0.04f)
            quadraticTo(centerX + radiusX * 0.6f, bottomY + shellHeight * 0.04f, centerX, bottomY)
            quadraticTo(centerX - radiusX * 0.6f, bottomY + shellHeight * 0.04f, lowerLeft, lowerTopY + shellHeight * 0.04f)
            close()
        }
        drawPath(
            path = lowerPath,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFBFD), shellFillBase))
        )
        drawPath(
            path = lowerPath,
            color = shellStrokeColor,
            style = Stroke(width = 1.15.dp.toPx(), join = StrokeJoin.Round)
        )
        drawArc(
            color = shellStrokeColor,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Rect(
                centerX - radiusX * 0.24f,
                bottomY - shellHeight * 0.12f,
                centerX + radiusX * 0.24f,
                bottomY + shellHeight * 0.06f
            ).topLeft,
            size = Size(radiusX * 0.48f, shellHeight * 0.18f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}
