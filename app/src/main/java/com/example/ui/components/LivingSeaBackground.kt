package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private const val FADE_DURATION_MS = 1400L
private const val MIN_SAFE_TOP_FRACTION = 0.445f

private class ActiveAnimalSlot(
    val slotIndex: Int,
    initialSpecies: SeaAnimalSpecies,
    var motionElapsedMs: Long,
    var motionDurationMs: Int,
    var movingLeft: Boolean,
    var isLeftSideColumn: Boolean,
    var depthVariant: Float,
    var ageMs: Long,
    var lifetimeMs: Long
) {
    var species by mutableStateOf(initialSpecies)
    var posXFraction by mutableFloatStateOf(0.5f)
    var posYFraction by mutableFloatStateOf(0.75f)
    var tiltDeg by mutableFloatStateOf(0f)
    var scaleXDir by mutableFloatStateOf(if (movingLeft) -1f else 1f)
    var alpha by mutableFloatStateOf(0f)
}

@Composable
fun LivingSeaBackground(
    modifier: Modifier = Modifier,
    @DrawableRes backgroundResId: Int = R.drawable.zone1,
    @DrawableRes preloadNextResId: Int = R.drawable.zone2,
    showBackgroundImage: Boolean = true,
    showFish: Boolean = true,
    keepMiddleClear: Boolean = false,
    content: @Composable () -> Unit
) {
    val zoneNumber = remember(backgroundResId) {
        SeaAnimalCatalog.zoneNumberForBackground(backgroundResId)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("living_sea_background")
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        // 1. Sharp full-screen static zone background when not backed by SeaVideoBackground
        if (showBackgroundImage) {
            val bgBitmap = rememberZoneImageBitmap(
                resId = backgroundResId,
                preloadNextResId = preloadNextResId
            )
            if (bgBitmap != null) {
                Image(
                    bitmap = bgBitmap,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High
                )
            }
        }

        val infiniteTransition = rememberInfiniteTransition(label = "sea_anim")

        // 2. Gentle rising bubbles behind gameplay
        val bubbleProgress by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bubbles_rise"
        )

        val bubbleOffsets = remember {
            listOf(
                Triple(0.12f, 0.4f, 10f),
                Triple(0.28f, 0.7f, 14f),
                Triple(0.48f, 0.2f, 8f),
                Triple(0.68f, 0.8f, 16f),
                Triple(0.85f, 0.5f, 12f),
                Triple(0.35f, 0.9f, 9f),
                Triple(0.78f, 0.3f, 15f)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for ((relX, phaseShift, radius) in bubbleOffsets) {
                val currentP = (bubbleProgress + phaseShift) % 1f
                val y = h * (1f - currentP)
                val wobbleX = sin(currentP * PI * 4 + phaseShift * 10).toFloat() * 14f
                val x = (relX * w) + wobbleX
                val alpha = (sin(currentP * PI).toFloat() * 0.45f).coerceIn(0f, 0.5f)

                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = Color.White.copy(alpha = (alpha * 1.6f).coerceAtMost(0.8f)),
                    radius = radius * 0.35f,
                    center = Offset(x - radius * 0.3f, y - radius * 0.3f)
                )
            }
        }

        // 3. Up to 3 dynamic sea animals chosen randomly (zone-biased) from the 10-animal set,
        // gradually fading out one as another fades in, with ONLY active animal bitmaps in memory.
        if (showFish) {
            val slots = remember(zoneNumber) {
                val initialSpecies = SeaAnimalCatalog.pickInitialSpecies(
                    zoneNumber = zoneNumber,
                    count = SeaAnimalCatalog.MAX_ACTIVE_ANIMALS
                )
                val staggeredAges = listOf(10_500L, 5_500L, 0L)
                initialSpecies.mapIndexed { index, sp ->
                    val lifetime = 16_000L + (index * 1_600L) + Random.nextLong(0L, 2_400L)
                    val speedJitter = (sp.baseDurationMs * Random.nextFloat() * 0.16f).toInt()
                    val duration = sp.baseDurationMs + speedJitter
                    val startMovingLeft = (index % 2 == 1)
                    ActiveAnimalSlot(
                        slotIndex = index,
                        initialSpecies = sp,
                        motionElapsedMs = Random.nextLong(0L, duration.toLong()),
                        motionDurationMs = duration,
                        movingLeft = startMovingLeft,
                        isLeftSideColumn = index % 2 == 0,
                        depthVariant = ((index % 3) / 2f),
                        ageMs = staggeredAges.getOrElse(index) { 0L }.coerceAtMost(lifetime - FADE_DURATION_MS - 1500L),
                        lifetimeMs = lifetime
                    )
                }
            }

            // Observe only the distinct drawable IDs currently active across the active slots
            val activeResIds = slots.map { it.species.drawableRes }
            val activeBitmaps = rememberActiveSeaAnimalBitmaps(activeResIds)

            LaunchedEffect(slots, keepMiddleClear, zoneNumber) {
                var lastFrameMs = 0L
                while (true) {
                    withFrameMillis { frameTimeMs ->
                        val deltaMs = if (lastFrameMs == 0L) {
                            16L
                        } else {
                            (frameTimeMs - lastFrameMs).coerceIn(0L, 64L)
                        }
                        lastFrameMs = frameTimeMs

                        for (slot in slots) {
                            slot.ageMs += deltaMs
                            if (slot.ageMs >= slot.lifetimeMs) {
                                // Swap cleanly while alpha == 0 for a gradual one-out, one-in rotation
                                val otherIds = slots
                                    .filter { it.slotIndex != slot.slotIndex }
                                    .map { it.species.id }
                                    .toSet()
                                val nextSpecies = SeaAnimalCatalog.pickReplacementSpecies(
                                    zoneNumber = zoneNumber,
                                    excludeIds = otherIds + slot.species.id
                                )
                                slot.species = nextSpecies
                                slot.ageMs = 0L
                                slot.lifetimeMs = 14_500L + Random.nextLong(0L, 6_500L)
                                slot.motionDurationMs = nextSpecies.baseDurationMs + Random.nextInt(0, 3500)
                                slot.motionElapsedMs = if (nextSpecies.behavior == SeaAnimalBehavior.BOTTOM_CRAWL) {
                                    Random.nextLong(0L, slot.motionDurationMs.toLong())
                                } else {
                                    0L
                                }
                                slot.movingLeft = Random.nextBoolean()
                                slot.isLeftSideColumn = Random.nextBoolean()
                                slot.depthVariant = Random.nextFloat()
                            }

                            updateSlotTransform(
                                slot = slot,
                                deltaMs = deltaMs,
                                keepMiddleClear = keepMiddleClear
                            )
                        }
                    }
                }
            }

            slots.forEach { slot ->
                val animalBitmap = activeBitmaps[slot.species.drawableRes]
                if (animalBitmap != null) {
                    val species = slot.species
                    val wPx = with(density) { species.widthDp.dp.toPx() }
                    val hPx = with(density) { species.heightDp.dp.toPx() }
                    Image(
                        bitmap = animalBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier
                            .size(width = species.widthDp.dp, height = species.heightDp.dp)
                            .graphicsLayer {
                                val minTopPx = MIN_SAFE_TOP_FRACTION * heightPx
                                val desiredTopPx = (slot.posYFraction * heightPx) - (hPx / 2f)
                                val clampedTopPx = desiredTopPx.coerceIn(
                                    minTopPx,
                                    (heightPx * 0.945f - hPx).coerceAtLeast(minTopPx)
                                )
                                translationX = (slot.posXFraction * widthPx) - (wPx / 2f)
                                translationY = clampedTopPx
                                rotationZ = slot.tiltDeg
                                scaleX = slot.scaleXDir
                                alpha = slot.alpha
                                transformOrigin = TransformOrigin.Center
                            }
                    )
                }
            }
        }

        // 4. Forefront gameplay content (timer, speech bubble, answer bubbles, diver, buttons) rendered on top
        content()
    }
}

private fun updateSlotTransform(
    slot: ActiveAnimalSlot,
    deltaMs: Long,
    keepMiddleClear: Boolean
) {
    val sp = slot.species

    // Gradual fade-in / fade-out envelope
    val fadeInProgress = (slot.ageMs.toFloat() / FADE_DURATION_MS).coerceIn(0f, 1f)
    val remainingMs = (slot.lifetimeMs - slot.ageMs).coerceAtLeast(0L)
    val fadeOutProgress = (remainingMs.toFloat() / FADE_DURATION_MS).coerceIn(0f, 1f)
    val lifecycleAlpha = minOf(fadeInProgress, fadeOutProgress)

    when (sp.behavior) {
        SeaAnimalBehavior.FLOAT_DRIFT -> {
            // Jellyfish & Octopus: drift slowly up and down with a gentle wobble in the side water lanes
            slot.motionElapsedMs = (slot.motionElapsedMs + deltaMs) % slot.motionDurationMs
            val phase = slot.motionElapsedMs.toFloat() / slot.motionDurationMs.toFloat()
            val verticalWave = sin(phase * PI * 2).toFloat()
            val wobbleWave = sin(phase * PI * 2 * sp.wobbleSpeed).toFloat()
            val wobbleVelocity = kotlin.math.cos(phase * PI * 2 * sp.wobbleSpeed).toFloat()

            val baseX = if (slot.isLeftSideColumn) 0.10f else 0.90f
            slot.posXFraction = (baseX + wobbleWave * 0.032f).coerceIn(0.05f, 0.95f)
            slot.posYFraction = 0.63f + (verticalWave * 0.13f) + ((slot.depthVariant - 0.5f) * 0.04f)
            slot.tiltDeg = wobbleWave * 5.5f
            slot.scaleXDir = if (wobbleVelocity < 0f) -1f else 1f
            slot.alpha = lifecycleAlpha * 0.90f
        }

        SeaAnimalBehavior.BOTTOM_CRAWL -> {
            // Crab, Starfish & Sea Snail: patrol slowly back and forth along the bottom sand
            val roundTripMs = slot.motionDurationMs * 2L
            slot.motionElapsedMs = (slot.motionElapsedMs + deltaMs) % roundTripMs
            val halfCycle = slot.motionDurationMs.toFloat()
            val goingRight = slot.motionElapsedMs < slot.motionDurationMs
            val t = if (goingRight) {
                slot.motionElapsedMs / halfCycle
            } else {
                1f - ((slot.motionElapsedMs - slot.motionDurationMs) / halfCycle)
            }

            slot.movingLeft = !goingRight
            slot.posXFraction = 0.08f + t * 0.84f
            val stepBob = abs(sin(t * PI * sp.wobbleSpeed * 3.0)).toFloat() * 0.006f
            val sandBaseY = 0.888f + slot.depthVariant * 0.025f
            slot.posYFraction = sandBaseY - stepBob
            slot.tiltDeg = sin(t * PI * sp.wobbleSpeed * 3.0).toFloat() * 3.2f
            slot.scaleXDir = if (slot.movingLeft) -1f else 1f
            slot.alpha = lifecycleAlpha * 0.94f
        }

        SeaAnimalBehavior.GLIDE_MID -> {
            // Baby Dolphin: glides smoothly across at medium depth, flipping horizontally when changing direction
            slot.motionElapsedMs += deltaMs
            if (slot.motionElapsedMs >= slot.motionDurationMs) {
                slot.motionElapsedMs %= slot.motionDurationMs
                slot.movingLeft = !slot.movingLeft
            }
            val t = slot.motionElapsedMs.toFloat() / slot.motionDurationMs.toFloat()
            val startX = if (slot.movingLeft) 1.18f else -0.18f
            val endX = if (slot.movingLeft) -0.18f else 1.18f
            val curX = startX + (endX - startX) * t

            // On GameScreen keepMiddleClear=true, glide gracefully along the clean mid lane just below speech bubble (0.485f..0.515f)
            val baseY = if (keepMiddleClear) {
                0.488f + slot.depthVariant * 0.022f
            } else {
                0.56f + slot.depthVariant * 0.08f
            }
            val arcY = sin(t * PI * sp.wobbleSpeed).toFloat() * 0.016f
            val slope = kotlin.math.cos(t * PI * sp.wobbleSpeed).toFloat()
            val tiltSign = if (slot.movingLeft) -1f else 1f

            slot.posXFraction = curX
            slot.posYFraction = baseY + arcY
            slot.tiltDeg = slope * 4.5f * tiltSign
            slot.scaleXDir = if (slot.movingLeft) -1f else 1f
            slot.alpha = lifecycleAlpha * 0.94f
        }

        SeaAnimalBehavior.SWIM_ACROSS -> {
            // Seahorse, Angelfish, Turtle, Pink Fish: swim across at varied speeds and depths
            slot.motionElapsedMs += deltaMs
            if (slot.motionElapsedMs >= slot.motionDurationMs) {
                slot.motionElapsedMs %= slot.motionDurationMs
                slot.movingLeft = !slot.movingLeft
                slot.depthVariant = (slot.depthVariant + 0.37f) % 1f
            }
            val t = slot.motionElapsedMs.toFloat() / slot.motionDurationMs.toFloat()
            val startX = if (slot.movingLeft) 1.22f else -0.22f
            val endX = if (slot.movingLeft) -0.22f else 1.22f
            val curX = startX + (endX - startX) * t

            // On GameScreen keepMiddleClear=true, pick either upper open-water band (above bubbles) or lower reef band (below bubbles)
            val baseY = if (keepMiddleClear) {
                if (slot.slotIndex % 2 == 0) {
                    0.485f + slot.depthVariant * 0.025f
                } else {
                    0.835f + slot.depthVariant * 0.022f
                }
            } else {
                0.48f + slot.depthVariant * 0.34f
            }
            val wobbleY = sin(t * PI * 2 * sp.wobbleSpeed).toFloat() * (sp.wobbleAmpDp / 760f)

            // Extra safety check: if keepMiddleClear and sprite passes behind center answer grid, softly fade out
            val inCenterAnswersX = curX in 0.21f..0.79f
            val inCenterAnswersY = baseY in 0.54f..0.81f
            val centerMask = if (keepMiddleClear && inCenterAnswersX && inCenterAnswersY) 0.15f else 1f

            slot.posXFraction = curX
            slot.posYFraction = (baseY + wobbleY).coerceAtLeast(MIN_SAFE_TOP_FRACTION + 0.03f)
            slot.tiltDeg = sin(t * PI * 2 * sp.wobbleSpeed).toFloat() * 2.5f
            slot.scaleXDir = if (slot.movingLeft) -1f else 1f
            slot.alpha = lifecycleAlpha * 0.92f * centerMask
        }
    }
}
