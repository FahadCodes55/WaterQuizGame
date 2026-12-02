package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.audio.SeaVideoPlayerController
import com.example.data.model.AquariumCatalog
import com.example.data.model.AquariumFriendInfo
import com.example.ui.components.LocalSeaVideoController
import com.example.ui.components.SeaVideoBackground
import com.example.ui.components.rememberZoneImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private const val SPIN_DURATION_MS = 680f
private const val FOOD_BUBBLE_LIFETIME_MS = 7500f
private const val TAP_BUBBLE_LIFETIME_MS = 1400f
private const val MAX_FOOD_BUBBLES = 15
private const val MAX_TAP_BUBBLES = 30
internal const val AQUARIUM_TAPPED_NAME_DURATION_MS = 2000L

internal class AquariumAnimalEntity(
    val friend: AquariumFriendInfo,
    val widthScreenFraction: Float,
    val heightToWidthRatio: Float,
    initialX: Float,
    initialY: Float,
    initialTargetX: Float,
    initialTargetY: Float,
    val baseSpeedPerSec: Float,
    initialBobPhase: Float
) {
    var xFraction by mutableFloatStateOf(initialX)
    var yFraction by mutableFloatStateOf(initialY)
    var bobOffsetY by mutableFloatStateOf(0f)
    var tiltDeg by mutableFloatStateOf(0f)
    var facingLeft by mutableStateOf(initialTargetX < initialX)
    var spinAngleDeg by mutableFloatStateOf(0f)
    var bounceScale by mutableFloatStateOf(1f)
    var tapSpinCount by mutableIntStateOf(0)

    var targetX: Float = initialTargetX
    var targetY: Float = initialTargetY
    var waypointHoldMs: Float = 4000f
    var bobPhase: Float = initialBobPhase
    var spinRemainingMs: Float = 0f
}

internal class AquariumFoodBubble(
    x: Float,
    y: Float,
    val radiusDp: Float,
    val swayPhase: Float
) {
    var xFraction: Float = x
    var yFraction: Float = y
    var ageMs: Float = 0f
}

internal class AquariumTapBubble(
    x: Float,
    y: Float,
    val radiusDp: Float,
    val speedPerSec: Float,
    val swayPhase: Float
) {
    var xFraction: Float = x
    var yFraction: Float = y
    var ageMs: Float = 0f
}

internal data class AmbientAquariumBubble(
    val relX: Float,
    val phaseOffset: Float,
    val radiusDp: Float
)

internal class AquariumSimulationState(
    unlockedFriends: List<AquariumFriendInfo>,
    private val random: Random = Random.Default
) {
    val animals: List<AquariumAnimalEntity> = unlockedFriends.mapIndexed { index, friend ->
        val (wFraction, aspect) = widthFractionAndAspectForFriend(friend.id)
        val col = index % 4
        val row = index / 4
        val startX = (0.18f + col * 0.21f + random.nextFloat() * 0.05f).coerceIn(0.14f, 0.86f)
        val startY = (0.22f + row * 0.21f + random.nextFloat() * 0.05f).coerceIn(0.16f, 0.80f)
        AquariumAnimalEntity(
            friend = friend,
            widthScreenFraction = wFraction,
            heightToWidthRatio = aspect,
            initialX = startX,
            initialY = startY,
            initialTargetX = randomTargetX(),
            initialTargetY = randomTargetY(),
            baseSpeedPerSec = 0.038f + random.nextFloat() * 0.030f,
            initialBobPhase = random.nextFloat() * (PI.toFloat() * 2f)
        )
    }

    val foodBubbles = mutableStateListOf<AquariumFoodBubble>()
    val tapBubbles = mutableStateListOf<AquariumTapBubble>()
    var ambientElapsedSec by mutableFloatStateOf(0f)
    var frameTick by mutableIntStateOf(0)
    var isAnimating by mutableStateOf(false)

    val ambientBubbles = listOf(
        AmbientAquariumBubble(0.14f, 0.15f, 4.5f),
        AmbientAquariumBubble(0.32f, 0.45f, 6.0f),
        AmbientAquariumBubble(0.52f, 0.72f, 4.0f),
        AmbientAquariumBubble(0.70f, 0.28f, 5.5f),
        AmbientAquariumBubble(0.86f, 0.62f, 5.0f),
        AmbientAquariumBubble(0.24f, 0.88f, 3.8f)
    )

    fun tapAnimal(friendId: String) {
        val animal = animals.firstOrNull { it.friend.id == friendId } ?: return
        animal.spinRemainingMs = SPIN_DURATION_MS
        animal.tapSpinCount += 1

        // Spawn a small cluster of cheerful bubbles around the tapped animal
        repeat(5) { idx ->
            if (tapBubbles.size >= MAX_TAP_BUBBLES) {
                tapBubbles.removeAt(0)
            }
            tapBubbles.add(
                AquariumTapBubble(
                    x = (animal.xFraction + (idx - 2) * 0.018f).coerceIn(0.08f, 0.92f),
                    y = (animal.yFraction - 0.015f - idx * 0.012f).coerceIn(0.08f, 0.90f),
                    radiusDp = 4.2f + (idx % 3) * 1.6f,
                    speedPerSec = 0.11f + (idx % 3) * 0.025f,
                    swayPhase = idx * 1.1f
                )
            )
        }
    }

    fun dropFoodBubbles() {
        val centerDropX = 0.25f + random.nextFloat() * 0.50f
        repeat(4) { i ->
            if (foodBubbles.size >= MAX_FOOD_BUBBLES) {
                foodBubbles.removeAt(0)
            }
            val spreadX = (centerDropX + (i - 1.5f) * 0.085f + (random.nextFloat() - 0.5f) * 0.04f)
                .coerceIn(0.14f, 0.86f)
            val startY = (0.08f + i * 0.022f).coerceIn(0.08f, 0.22f)
            foodBubbles.add(
                AquariumFoodBubble(
                    x = spreadX,
                    y = startY,
                    radiusDp = 6.2f + (i % 2) * 1.5f,
                    swayPhase = i * 1.4f + random.nextFloat() * 2f
                )
            )
        }
    }

    fun step(deltaMs: Long) {
        val dtSec = (deltaMs.coerceIn(0L, 50L)) / 1000f
        if (dtSec <= 0f) return

        ambientElapsedSec = (ambientElapsedSec + dtSec) % 600f

        // 1. Update falling food bubbles within tank water area
        var fIdx = foodBubbles.size - 1
        while (fIdx >= 0) {
            val food = foodBubbles[fIdx]
            food.ageMs += deltaMs
            food.yFraction = (food.yFraction + 0.052f * dtSec).coerceAtMost(0.84f)
            food.xFraction = (food.xFraction + sin(food.ageMs * 0.003f + food.swayPhase) * 0.012f * dtSec)
                .coerceIn(0.10f, 0.90f)
            if (food.ageMs >= FOOD_BUBBLE_LIFETIME_MS) {
                foodBubbles.removeAt(fIdx)
            }
            fIdx--
        }

        // 2. Update rising tap bubbles
        var bIdx = tapBubbles.size - 1
        while (bIdx >= 0) {
            val bubble = tapBubbles[bIdx]
            bubble.ageMs += deltaMs
            bubble.yFraction -= bubble.speedPerSec * dtSec
            bubble.xFraction = (bubble.xFraction + sin(bubble.ageMs * 0.006f + bubble.swayPhase) * 0.025f * dtSec)
                .coerceIn(0.05f, 0.95f)
            if (bubble.ageMs >= TAP_BUBBLE_LIFETIME_MS || bubble.yFraction < 0.04f) {
                tapBubbles.removeAt(bIdx)
            }
            bIdx--
        }

        // 3. Move unlocked animals along smooth random paths inside the water area
        for (animal in animals) {
            animal.bobPhase = (animal.bobPhase + dtSec * 1.9f) % (PI.toFloat() * 2f)
            animal.bobOffsetY = sin(animal.bobPhase) * 0.010f

            val nearestFood = findNearestFood(animal.xFraction, animal.yFraction)
            val destX: Float
            val destY: Float
            val speed: Float

            if (nearestFood != null) {
                destX = nearestFood.xFraction
                destY = nearestFood.yFraction
                speed = 0.145f
            } else {
                animal.waypointHoldMs -= deltaMs
                val distToTarget = hypot(
                    (animal.targetX - animal.xFraction).toDouble(),
                    (animal.targetY - animal.yFraction).toDouble()
                ).toFloat()
                if (distToTarget < 0.04f || animal.waypointHoldMs <= 0f) {
                    animal.targetX = randomTargetX()
                    animal.targetY = randomTargetY()
                    animal.waypointHoldMs = 3800f + random.nextFloat() * 3400f
                }
                destX = animal.targetX
                destY = animal.targetY
                speed = animal.baseSpeedPerSec
            }

            val dx = destX - animal.xFraction
            val dy = destY - animal.yFraction
            val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()

            if (dist > 0.002f) {
                val stepDist = minOf(dist, speed * dtSec)
                animal.xFraction = (animal.xFraction + (dx / dist) * stepDist).coerceIn(0.14f, 0.86f)
                animal.yFraction = (animal.yFraction + (dy / dist) * stepDist).coerceIn(0.14f, 0.84f)
                if (kotlin.math.abs(dx) > 0.006f) {
                    animal.facingLeft = dx < 0f
                }
                animal.tiltDeg = ((dy / dist) * 10f).coerceIn(-10f, 10f)
            } else {
                animal.tiltDeg *= 0.9f
            }

            if (nearestFood != null && dist < 0.068f) {
                foodBubbles.remove(nearestFood)
                repeat(2) { idx ->
                    if (tapBubbles.size >= MAX_TAP_BUBBLES) {
                        tapBubbles.removeAt(0)
                    }
                    tapBubbles.add(
                        AquariumTapBubble(
                            x = nearestFood.xFraction + (idx - 0.5f) * 0.02f,
                            y = nearestFood.yFraction,
                            radiusDp = 4.0f + idx * 1.4f,
                            speedPerSec = 0.10f,
                            swayPhase = idx.toFloat()
                        )
                    )
                }
            }

            if (animal.spinRemainingMs > 0f) {
                animal.spinRemainingMs = (animal.spinRemainingMs - deltaMs).coerceAtLeast(0f)
                val progress = 1f - (animal.spinRemainingMs / SPIN_DURATION_MS)
                val dir = if (animal.facingLeft) -1f else 1f
                animal.spinAngleDeg = 360f * progress * dir
                animal.bounceScale = 1f + 0.16f * sin(progress * PI).toFloat()
            } else {
                animal.spinAngleDeg = 0f
                animal.bounceScale = 1f
            }
        }

        frameTick++
    }

    private fun findNearestFood(x: Float, y: Float): AquariumFoodBubble? {
        var best: AquariumFoodBubble? = null
        var bestDistSq = Float.MAX_VALUE
        for (food in foodBubbles) {
            val dx = food.xFraction - x
            val dy = food.yFraction - y
            val distSq = dx * dx + dy * dy
            if (distSq < bestDistSq) {
                bestDistSq = distSq
                best = food
            }
        }
        return best
    }

    private fun randomTargetX(): Float = 0.15f + random.nextFloat() * 0.70f
    private fun randomTargetY(): Float = 0.18f + random.nextFloat() * 0.62f

    fun release() {
        isAnimating = false
        foodBubbles.clear()
        tapBubbles.clear()
        for (animal in animals) {
            animal.spinRemainingMs = 0f
            animal.spinAngleDeg = 0f
            animal.bounceScale = 1f
        }
    }
}

private fun widthFractionAndAspectForFriend(friendId: String): Pair<Float, Float> {
    // Kept strictly within 22%–28% of screen width for clear visibility
    return when (friendId) {
        "seahorse" -> 0.22f to 1.12f
        "angelfish" -> 0.26f to 0.78f
        "turtle" -> 0.25f to 1.02f
        "pink_fish" -> 0.26f to 0.78f
        "jellyfish" -> 0.22f to 1.16f
        "crab" -> 0.24f to 0.78f
        "starfish" -> 0.22f to 0.96f
        "octopus" -> 0.25f to 0.96f
        "baby_dolphin" -> 0.28f to 0.70f
        "sea_snail" -> 0.22f to 0.84f
        AquariumCatalog.TEACHER_DOLPHIN_ID -> 0.28f to 0.78f
        AquariumCatalog.PEARL_CROWN_FISH_ID -> 0.26f to 0.91f
        else -> 0.24f to 1.0f
    }
}

@Composable
private fun rememberAquariumBitmaps(activeResIds: List<Int>): Map<Int, ImageBitmap> {
    val context = LocalContext.current
    val distinctIds = remember(activeResIds) { activeResIds.filter { it != 0 }.distinct() }
    var bitmaps by remember { mutableStateOf<Map<Int, ImageBitmap>>(emptyMap()) }

    LaunchedEffect(distinctIds) {
        if (distinctIds.isEmpty()) {
            bitmaps = emptyMap()
            return@LaunchedEffect
        }
        val decoded = withContext(Dispatchers.IO) {
            buildMap {
                for (resId in distinctIds) {
                    decodeFriendBitmap(context, resId)?.let { put(resId, it) }
                }
            }
        }
        bitmaps = decoded
    }

    DisposableEffect(Unit) {
        onDispose {
            bitmaps = emptyMap()
        }
    }

    return bitmaps
}

private fun decodeFriendBitmap(context: Context, @DrawableRes resId: Int): ImageBitmap? {
    return try {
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

@Composable
fun MyAquariumScreen(
    unlockedFriendIds: Set<String>,
    hasTodayFriendArrived: Boolean = false,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier,
    videoController: SeaVideoPlayerController? = LocalSeaVideoController.current,
    releaseVideoOnDispose: Boolean = false,
    onAnimationActiveChanged: (Boolean) -> Unit = {}
) {
    BackHandler {
        onBackClicked()
    }

    val dailyCatalog = AquariumCatalog.dailyFriends
    val unlockedDailyAnimals = remember(unlockedFriendIds) {
        dailyCatalog.filter { it.id in unlockedFriendIds }
    }
    val unlockedAnimals = remember(unlockedFriendIds) {
        buildList {
            addAll(dailyCatalog.filter { it.id in unlockedFriendIds })
            if (AquariumCatalog.PEARL_CROWN_FISH_ID in unlockedFriendIds) {
                add(AquariumCatalog.pearlCrownFish)
            }
        }
    }

    val simState = remember(unlockedAnimals) {
        AquariumSimulationState(unlockedFriends = unlockedAnimals)
    }

    val unlockedResIds = remember(unlockedAnimals) {
        unlockedAnimals.mapNotNull { it.drawableRes }.distinct()
    }
    val animalBitmaps = rememberAquariumBitmaps(unlockedResIds)

    var tappedFriendName by remember { mutableStateOf<String?>(null) }
    var tapNameNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(tapNameNonce) {
        if (tapNameNonce > 0) {
            delay(AQUARIUM_TAPPED_NAME_DURATION_MS)
            tappedFriendName = null
        }
    }

    // Single lightweight animation frame loop for only visible unlocked animals + bubbles
    LaunchedEffect(simState) {
        simState.isAnimating = true
        onAnimationActiveChanged(true)
        var lastFrameMs = 0L
        while (true) {
            withFrameMillis { frameTimeMs ->
                val deltaMs = if (lastFrameMs == 0L) 16L else (frameTimeMs - lastFrameMs).coerceIn(0L, 50L)
                lastFrameMs = frameTimeMs
                simState.step(deltaMs)
            }
        }
    }

    DisposableEffect(simState, videoController, releaseVideoOnDispose) {
        onDispose {
            simState.release()
            onAnimationActiveChanged(false)
            if (releaseVideoOnDispose) {
                videoController?.release()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("my_aquarium_screen")
    ) {
        // Same muted sea video background (with fallback image) behind the aquarium
        if (videoController != null) {
            SeaVideoBackground(
                controller = videoController,
                fallbackResId = R.drawable.background,
                preloadNextResId = R.drawable.zone1,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val fallbackBitmap = rememberZoneImageBitmap(
                resId = R.drawable.background,
                preloadNextResId = R.drawable.zone1
            )
            if (fallbackBitmap != null) {
                Image(
                    bitmap = fallbackBitmap,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Back button, Title, Friends counter ("X of 12 friends")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(52.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xF5FFFFFF))
                        .border(2.5.dp, Color(0xFF81D4FA), CircleShape)
                        .clickable(onClick = onBackClicked)
                        .testTag("aquarium_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.back_to_home),
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .shadow(5.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0288D1), Color(0xFF01579B))
                            )
                        )
                        .border(2.dp, Color(0xFF80DEEA), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("aquarium_title")
                ) {
                    Text(
                        text = stringResource(id = R.string.aquarium_title),
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xF8FFFFFF))
                        .border(2.dp, Color(0xFF4DD0E1), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${unlockedDailyAnimals.size} of ${dailyCatalog.size} friends",
                        color = Color(0xFF003366),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        modifier = Modifier.testTag("aquarium_friends_counter")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Calm daily rule line + tick when today's friend has arrived
            Row(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xDEFFFFFF))
                    .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("aquarium_daily_status"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.aquarium_daily_rule),
                    color = Color(0xFF003366),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (hasTodayFriendArrived) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Today's friend arrived",
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier
                            .size(16.dp)
                            .testTag("aquarium_today_friend_tick")
                    )
                }
            }

            // Middle water tank: animated unlocked friends, food bubbles, and happy tap bubbles
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("aquarium_tank")
            ) {
                val density = LocalDensity.current
                val screenWidthDp = maxWidth.value.coerceAtLeast(300f)
                val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

                // Ambient, food, and happy tap bubbles rendered on a single lightweight Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val tick = simState.frameTick
                    val elapsed = simState.ambientElapsedSec + (tick * 0f)

                    for (ambient in simState.ambientBubbles) {
                        val cycle = ((elapsed / 9.5f) + ambient.phaseOffset) % 1f
                        val cx = size.width * ambient.relX +
                            sin(cycle * PI * 4 + ambient.phaseOffset * 8f).toFloat() * 8.dp.toPx()
                        val cy = size.height * (1f - cycle)
                        val r = ambient.radiusDp.dp.toPx()
                        val alpha = (sin(cycle * PI).toFloat() * 0.42f).coerceIn(0f, 0.45f)
                        drawCircle(
                            color = Color.White.copy(alpha = alpha * 0.45f),
                            radius = r,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }

                    for (food in simState.foodBubbles) {
                        val center = Offset(food.xFraction * size.width, food.yFraction * size.height)
                        val radius = food.radiusDp.dp.toPx()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFFF8E1), Color(0xFFFFCA28), Color(0xFFFF8F00))
                            ),
                            radius = radius,
                            center = center
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = radius * 0.34f,
                            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f)
                        )
                    }

                    for (bubble in simState.tapBubbles) {
                        val progress = (bubble.ageMs / TAP_BUBBLE_LIFETIME_MS).coerceIn(0f, 1f)
                        val alpha = (1f - progress) * 0.85f
                        val center = Offset(bubble.xFraction * size.width, bubble.yFraction * size.height)
                        val radius = bubble.radiusDp.dp.toPx()
                        drawCircle(
                            color = Color(0xFFB2EBF2).copy(alpha = alpha * 0.4f),
                            radius = radius,
                            center = center
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                    }
                }

                // Render ONLY unlocked sea animals sized at 22%–28% of screen width
                unlockedAnimals.forEachIndexed { idx, friend ->
                    val entity = simState.animals[idx]
                    val bitmap = friend.drawableRes?.let { animalBitmaps[it] }
                    val animalWidthDp = (screenWidthDp * entity.widthScreenFraction)
                        .coerceIn(screenWidthDp * 0.22f, screenWidthDp * 0.28f)
                    val animalHeightDp = animalWidthDp * entity.heightToWidthRatio
                    val wPx = with(density) { animalWidthDp.dp.toPx() }
                    val hPx = with(density) { animalHeightDp.dp.toPx() }

                    AquariumAnimalSprite(
                        friend = friend,
                        bitmap = bitmap,
                        widthDp = animalWidthDp.dp,
                        heightDp = animalHeightDp.dp,
                        facingLeft = entity.facingLeft,
                        onTap = {
                            simState.tapAnimal(friend.id)
                            tappedFriendName = friend.name
                            tapNameNonce++
                        },
                        modifier = Modifier
                            .graphicsLayer {
                                val minX = 0f
                                val maxX = (widthPx - wPx).coerceAtLeast(0f)
                                val minY = 0f
                                val maxY = (heightPx - hPx).coerceAtLeast(0f)
                                val tx = (entity.xFraction * widthPx - wPx / 2f).coerceIn(minX, maxX)
                                val ty = ((entity.yFraction + entity.bobOffsetY) * heightPx - hPx / 2f)
                                    .coerceIn(minY, maxY)
                                translationX = tx
                                translationY = ty
                                scaleX = entity.bounceScale
                                scaleY = entity.bounceScale
                                rotationZ = entity.tiltDeg + entity.spinAngleDeg
                                transformOrigin = TransformOrigin.Center
                            }
                            .testTag("aquarium_animal_${friend.id}")
                    )
                }

                // Tapped friend name pill shown for 2 seconds
                androidx.compose.animation.AnimatedVisibility(
                    visible = tappedFriendName != null,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.88f),
                    exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                ) {
                    tappedFriendName?.let { name ->
                        Box(
                            modifier = Modifier
                                .shadow(6.dp, RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xF8FFFFFF))
                                .border(2.dp, Color(0xFF4DD0E1), RoundedCornerShape(20.dp))
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .testTag("aquarium_tapped_name_pill")
                        ) {
                            Text(
                                text = name,
                                color = Color(0xFF003366),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (unlockedAnimals.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .widthIn(max = 320.dp)
                            .shadow(6.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xF0FFFFFF))
                            .border(2.dp, Color(0xFF81D4FA), RoundedCornerShape(24.dp))
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .testTag("aquarium_empty_state"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Water,
                                contentDescription = null,
                                tint = Color(0xFF0288D1),
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.aquarium_empty_message),
                                color = Color(0xFF003366),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom Food button (drops food bubbles that unlocked animals swim toward)
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(52.dp)
                    .shadow(8.dp, RoundedCornerShape(26.dp), spotColor = Color(0xFFFFB74D))
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFFA726), Color(0xFFFF7043))
                        )
                    )
                    .border(2.5.dp, Color.White, RoundedCornerShape(26.dp))
                    .clickable { simState.dropFoodBubbles() }
                    .padding(horizontal = 24.dp)
                    .testTag("aquarium_food_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BubbleChart,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = stringResource(id = R.string.aquarium_food_button),
                    color = Color.White,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AquariumAnimalSprite(
    friend: AquariumFriendInfo,
    bitmap: ImageBitmap?,
    widthDp: Dp,
    heightDp: Dp,
    facingLeft: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tapInteraction = remember { MutableInteractionSource() }
    val boxWidth = widthDp.coerceAtLeast(48.dp)
    val boxHeight = heightDp.coerceAtLeast(48.dp)
    val flipModifier = Modifier.graphicsLayer {
        scaleX = if (facingLeft) -1f else 1f
        transformOrigin = TransformOrigin.Center
    }

    Box(
        modifier = modifier
            .size(width = boxWidth, height = boxHeight)
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = friend.name }
            .clickable(
                interactionSource = tapInteraction,
                indication = null,
                onClick = onTap
            ),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = friend.name,
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.High,
                modifier = Modifier
                    .size(width = widthDp, height = heightDp)
                    .then(flipModifier)
            )
        } else {
            Text(
                text = friend.fallbackEmoji,
                fontSize = 48.sp,
                textAlign = TextAlign.Center,
                modifier = flipModifier
            )
        }
    }
}
