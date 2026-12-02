package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiverCharacterInfo
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun CharacterPreviewOverlay(
    character: DiverCharacterInfo,
    onDismiss: () -> Unit,
    onTapSound: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // 3D drag turn angle clamped between -35 and 35 degrees
    val dragRotationY = remember { Animatable(0f) }
    // Tap-to-jump-and-wave animation progress
    val jumpWaveAnim = remember { Animatable(0f) }
    val burstAnim = remember { Animatable(0f) }
    var tapCount by remember { mutableIntStateOf(0) }

    // Continuous gentle idle float & subtle sway
    val infiniteTransition = rememberInfiniteTransition(label = "preview_idle")
    val idlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "preview_idle_phase"
    )

    // Shared blink support for all characters in full-color preview
    val normalBitmap = rememberSafeDrawableImageBitmap(character.drawableRes)
        ?: ImageBitmap.imageResource(id = character.drawableRes)
    val blinkBitmap = rememberSafeDrawableImageBitmap(character.blinkDrawableRes)
    val isBlinking = rememberDiverBlinkState(
        character = character,
        enabled = true,
        hasBlinkBitmap = blinkBitmap != null
    )

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            launch {
                jumpWaveAnim.snapTo(0f)
                jumpWaveAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
                )
                jumpWaveAnim.snapTo(0f)
            }
            launch {
                burstAnim.snapTo(0f)
                burstAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 760, easing = LinearEasing)
                )
                burstAnim.snapTo(0f)
            }
        }
    }

    val idleFloatPx = sin(idlePhase * 2.0 * PI).toFloat() * with(density) { 6.dp.toPx() }
    val idleSwayDeg = sin(idlePhase * 2.0 * PI + 0.8).toFloat() * 2.5f

    val jumpT = jumpWaveAnim.value
    val jumpOffsetPx = -abs(sin(jumpT * PI)).toFloat() * with(density) { 26.dp.toPx() }
    val waveTiltDeg = sin(jumpT * PI * 3.0).toFloat() * (1f - jumpT * 0.4f) * 11f
    val popScale = 1f + sin(jumpT * PI).toFloat() * 0.10f

    val displayedBitmap = if (isBlinking && blinkBitmap != null) blinkBitmap else normalBitmap

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xA6001E3C))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
            .testTag("character_preview_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .shadow(16.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0xFFFAFDFF))
                .border(3.dp, Color(0xFF4FC3F7), RoundedCornerShape(30.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { /* absorb click inside card */ }
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with character name and 48dp Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = character.name,
                        color = Color(0xFF003366),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = if (character.unlockStars > 0) {
                            "Explorer Preview • ${character.unlockStars} Stars"
                        } else {
                            "Explorer Preview • Starter Buddy"
                        },
                        color = Color(0xFF0277BD),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE1F5FE))
                        .border(2.dp, Color(0xFF81D4FA), CircleShape)
                        .clickable {
                            onTapSound()
                            onDismiss()
                        }
                        .testTag("preview_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close character preview",
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive 3D-style stage (always shown in FULL COLOR even if locked)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC))
                        )
                    )
                    .border(2.dp, Color(0xFF81D4FA), RoundedCornerShape(24.dp))
                    .pointerInput(character.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    dragRotationY.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.55f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragRotationY.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.55f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val deltaDeg = dragAmount * 0.28f
                                val nextAngle = (dragRotationY.value + deltaDeg).coerceIn(-35f, 35f)
                                scope.launch {
                                    dragRotationY.snapTo(nextAngle)
                                }
                            }
                        )
                    }
                    .pointerInput(character.id) {
                        detectTapGestures(
                            onTap = {
                                onTapSound()
                                tapCount++
                            }
                        )
                    }
                    .testTag("preview_interactive_stage"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Character sprite in full color
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                cameraDistance = 12f * density.density
                                rotationY = dragRotationY.value
                                rotationZ = idleSwayDeg + waveTiltDeg
                                translationY = idleFloatPx + jumpOffsetPx
                                scaleX = popScale
                                scaleY = popScale
                            }
                    ) {
                        Image(
                            bitmap = displayedBitmap,
                            contentDescription = "${character.name} full-color preview",
                            alignment = Alignment.Center,
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("preview_character_image")
                        )
                    }

                    // Bubble burst on tap
                    val bT = burstAnim.value
                    if (bT > 0.001f) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val centerX = size.width * 0.5f
                            val helmetY = size.height * 0.24f
                            val rise = size.height * 0.38f
                            for (i in 0 until 7) {
                                val stagger = (i % 3) * 0.07f
                                val localT = ((bT - stagger) / (1f - stagger)).coerceIn(0f, 1f)
                                if (localT > 0f && localT < 1f) {
                                    val spread = (i - 3f) * 14.dp.toPx() * localT
                                    val cx = centerX + spread + sin(localT * PI * 3 + i).toFloat() * 4.dp.toPx()
                                    val cy = helmetY - localT * rise
                                    val r = (5f - (i % 3) * 0.8f).dp.toPx()
                                    val alpha = (1f - localT) * 0.9f
                                    drawCircle(
                                        color = Color(0xFF4DD0E1).copy(alpha = alpha * 0.55f),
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
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Friendly interaction hints
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFE1F5FE))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = null,
                        tint = Color(0xFF0277BD),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Drag to turn",
                        color = Color(0xFF003366),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.size(10.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFF8E1))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = Color(0xFFF57C00),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Tap to jump!",
                        color = Color(0xFF003366),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
