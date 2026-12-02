package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiverCatalog
import com.example.data.model.DiverCharacterInfo
import com.example.data.model.ZoneInfo
import com.example.ui.components.LocalSeaVideoController
import com.example.ui.components.SeaVideoBackground
import com.example.ui.components.rememberZoneImageBitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun ZoneTravelScreen(
    fromZone: ZoneInfo,
    toZone: ZoneInfo,
    selectedCharacter: DiverCharacterInfo = DiverCatalog.OLLIE,
    onComplete: () -> Unit,
    onBackHome: () -> Unit,
    onTapSound: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val latestOnComplete by rememberUpdatedState(onComplete)
    var hasFinished by remember { mutableStateOf(false) }

    fun triggerCompleteOnce() {
        if (!hasFinished) {
            hasFinished = true
            latestOnComplete()
        }
    }

    BackHandler {
        if (!hasFinished) {
            hasFinished = true
            onBackHome()
        }
    }

    val bgCrossFade = remember { Animatable(0f) }
    val bubbleTime = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0.6f) }
    val cardAlpha = remember { Animatable(0f) }

    LaunchedEffect(fromZone.number, toZone.number) {
        launch {
            bgCrossFade.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1750, easing = FastOutSlowInEasing)
            )
        }
        launch {
            bubbleTime.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2500, easing = LinearEasing)
            )
        }
        launch {
            delay(450L)
            launch {
                cardAlpha.animateTo(1f, tween(durationMillis = 220))
            }
            cardScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.58f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }

        delay(2600L)
        triggerCompleteOnce()
    }

    // Load only previous and next sharp full-screen zone backgrounds
    val fromBitmap = rememberZoneImageBitmap(resId = fromZone.drawableRes, preloadNextResId = toZone.drawableRes)
    val toBitmap = rememberZoneImageBitmap(resId = toZone.drawableRes, preloadNextResId = fromZone.drawableRes)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (!hasFinished) {
                        onTapSound()
                    }
                    triggerCompleteOnce()
                }
            )
            .testTag("zone_travel_screen")
    ) {
        val density = LocalDensity.current
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }

        val videoController = LocalSeaVideoController.current

        // 1. Sharp cross-fading backgrounds (no blur, no dark overlay, FilterQuality.High)
        if (fromBitmap != null) {
            Image(
                bitmap = fromBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High
            )
        }
        if (videoController != null) {
            SeaVideoBackground(
                controller = videoController,
                fallbackResId = toZone.drawableRes,
                preloadNextResId = fromZone.drawableRes,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = bgCrossFade.value }
            )
        } else if (toBitmap != null) {
            Image(
                bitmap = toBitmap,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = bgCrossFade.value },
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High
            )
        }

        // 2. Gentle ambient rising bubbles during the zone transition
        val bTime = bubbleTime.value
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bubbleSpecs = listOf(
                Triple(0.16f, 0.04f, 5.5f),
                Triple(0.32f, 0.14f, 4.5f),
                Triple(0.48f, 0.08f, 6.0f),
                Triple(0.64f, 0.22f, 5.0f),
                Triple(0.80f, 0.10f, 6.5f),
                Triple(0.24f, 0.36f, 4.2f),
                Triple(0.56f, 0.30f, 5.2f),
                Triple(0.74f, 0.42f, 4.8f)
            )
            for ((idx, spec) in bubbleSpecs.withIndex()) {
                val (relX, phase, radiusDp) = spec
                val localT = ((bTime - phase) * 1.45f).coerceIn(0f, 1f)
                if (localT > 0f && localT < 1f) {
                    val cx = screenWidthPx * relX + sin(localT * Math.PI * 3 + idx).toFloat() * 10.dp.toPx()
                    val cy = screenHeightPx * (0.90f - localT * 0.72f)
                    val r = radiusDp.dp.toPx()
                    val alpha = (sin(localT * Math.PI).toFloat() * 0.8f).coerceIn(0f, 0.85f)

                    drawCircle(
                        color = Color(0xFFB2EBF2).copy(alpha = alpha * 0.45f),
                        radius = r,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }
            }
        }

        // 3. Zone arrival title card popping in near upper center
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 56.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cardScale.value
                        scaleY = cardScale.value
                        alpha = cardAlpha.value
                    }
                    .shadow(10.dp, RoundedCornerShape(26.dp))
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFAFFFFFF))
                    .border(3.dp, Color(0xFF4FC3F7), RoundedCornerShape(26.dp))
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .testTag("zone_travel_title_card"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Zone ${toZone.number}: ${toZone.name}",
                        color = Color(0xFF003366),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tap anywhere to continue",
                        color = Color(0xFF0277BD),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
