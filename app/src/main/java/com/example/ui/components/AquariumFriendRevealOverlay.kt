package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.data.model.AquariumRevealEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AquariumFriendRevealOverlay(
    event: AquariumRevealEvent,
    onSeeAquarium: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onDismiss()
    }

    val context = LocalContext.current
    var friendBitmap by remember(event.friend.drawableRes) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(event.friend.drawableRes) {
        val resId = event.friend.drawableRes
        friendBitmap = if (resId != null) {
            withContext(Dispatchers.IO) {
                decodeRevealFriendBitmap(context, resId)
            }
        } else {
            null
        }
    }

    val shellOpen = remember(event) { Animatable(0f) }
    val friendScale = remember(event) { Animatable(0.2f) }
    val friendSwimOffset = remember(event) { Animatable(36f) }
    val bubblesRise = remember(event) { Animatable(0f) }

    LaunchedEffect(event) {
        launch {
            shellOpen.animateTo(1f, animationSpec = tween(480, easing = FastOutSlowInEasing))
        }
        launch {
            friendScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            friendSwimOffset.animateTo(
                targetValue = -10f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            bubblesRise.animateTo(1f, animationSpec = tween(1400, easing = FastOutSlowInEasing))
        }
    }

    val cardShape = RoundedCornerShape(28.dp)
    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x99001E3C))
            .clickable(
                interactionSource = scrimInteraction,
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .testTag("friend_reveal_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .shadow(16.dp, cardShape, spotColor = Color(0xFF4DD0E1))
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFAFDFF), Color(0xFFEAF7FF), Color(0xFFF6FCFF))
                    )
                )
                .border(
                    width = 3.dp,
                    color = if (event.isPearlCrownCelebration) Color(0xFFFFD54F) else Color(0xFF4FC3F7),
                    shape = cardShape
                )
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            // Top-right close X button (48dp touch target)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss)
                    .testTag("reveal_top_close_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE1F5FE))
                        .border(1.5.dp, Color(0xFF81D4FA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.aquarium_close_button),
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Opening shell + emerging sea friend + rising bubbles
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.5f
                        val shellBaseY = size.height * 0.88f
                        val radiusX = size.width * 0.25f
                        val open = shellOpen.value

                        // Soft radial glow behind the emerging animal
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    if (event.isPearlCrownCelebration) Color(0xFFFFF3B0).copy(alpha = 0.72f)
                                    else Color(0xFFB2EBF2).copy(alpha = 0.65f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.height * 0.45f,
                            center = Offset(cx, size.height * 0.44f)
                        )

                        // Upper shell lid opening up behind friend
                        val lidTop = shellBaseY - 46.dp.toPx() - 28.dp.toPx() * open
                        val upperShell = Path().apply {
                            moveTo(cx - radiusX, shellBaseY - 14.dp.toPx())
                            quadraticTo(cx - radiusX * 0.8f, lidTop, cx, lidTop - 6.dp.toPx())
                            quadraticTo(cx + radiusX * 0.8f, lidTop, cx + radiusX, shellBaseY - 14.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = upperShell,
                            brush = Brush.verticalGradient(listOf(Color(0xFFFFE4EE), Color(0xFFFFF8FA)))
                        )
                        drawPath(
                            path = upperShell,
                            color = Color(0xFFF48FB1),
                            style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
                        )

                        // Lower clam cradle
                        val lowerShell = Path().apply {
                            moveTo(cx - radiusX, shellBaseY - 14.dp.toPx())
                            quadraticTo(cx, shellBaseY - 4.dp.toPx(), cx + radiusX, shellBaseY - 14.dp.toPx())
                            quadraticTo(cx + radiusX * 0.6f, shellBaseY + 10.dp.toPx(), cx, shellBaseY + 6.dp.toPx())
                            quadraticTo(cx - radiusX * 0.6f, shellBaseY + 10.dp.toPx(), cx - radiusX, shellBaseY - 14.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = lowerShell,
                            brush = Brush.verticalGradient(listOf(Color(0xFFFFF8FB), Color(0xFFFFD6E5)))
                        )
                        drawPath(
                            path = lowerShell,
                            color = Color(0xFFF48FB1),
                            style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
                        )

                        // Cheerful rising reveal bubbles
                        val bubbleOffsets = listOf(
                            Offset(-0.24f, 0.72f) to 7f,
                            Offset(0.25f, 0.68f) to 6f,
                            Offset(-0.15f, 0.48f) to 5f,
                            Offset(0.18f, 0.42f) to 8f,
                            Offset(-0.04f, 0.30f) to 4.5f
                        )
                        for ((rel, radDp) in bubbleOffsets) {
                            val rise = bubblesRise.value * 44.dp.toPx()
                            val bx = cx + size.width * rel.x
                            val by = size.height * rel.y - rise
                            val r = radDp.dp.toPx()
                            drawCircle(
                                color = Color(0xFFB2EBF2).copy(alpha = 0.45f),
                                radius = r,
                                center = Offset(bx, by)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = r,
                                center = Offset(bx, by),
                                style = Stroke(width = 1.4.dp.toPx())
                            )
                        }
                    }

                    // Friend bitmap or emoji swimming up from the shell
                    val friendModifier = Modifier
                        .size(116.dp)
                        .graphicsLayer {
                            scaleX = friendScale.value
                            scaleY = friendScale.value
                            translationY = friendSwimOffset.value.dp.toPx()
                        }
                        .testTag("reveal_friend_visual")

                    val bmp = friendBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = event.friend.name,
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.High,
                            modifier = friendModifier
                        )
                    } else {
                        Box(modifier = friendModifier, contentAlignment = Alignment.Center) {
                            Text(
                                text = event.friend.fallbackEmoji,
                                fontSize = 58.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                val headline = when {
                    event.isPearlCrownCelebration ->
                        "${stringResource(id = R.string.pearl_week_celebration_title)}\n${event.friend.name} joined your aquarium!"
                    event.showFullOnlyMessage ->
                        stringResource(id = R.string.aquarium_full_message)
                    else ->
                        "You found a new friend: ${event.friend.name}!"
                }

                Text(
                    text = headline,
                    color = Color(0xFF003366),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 25.sp,
                    modifier = Modifier.testTag(
                        when {
                            event.isPearlCrownCelebration -> "pearl_crown_celebration_text"
                            event.showFullOnlyMessage -> "aquarium_full_message"
                            else -> "reveal_headline_text"
                        }
                    )
                )

                if (event.isAquariumFull && !event.showFullOnlyMessage) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFFF8E1))
                            .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.aquarium_full_message),
                            color = Color(0xFF6D4C00),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("aquarium_full_message")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSeeAquarium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("reveal_see_aquarium_button"),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Water,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.aquarium_see_button),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reveal_close_button"),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF81D4FA)),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                    ) {
                        Text(
                            text = stringResource(id = R.string.aquarium_close_button),
                            color = Color(0xFF003366),
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun decodeRevealFriendBitmap(context: Context, @DrawableRes resId: Int): ImageBitmap? {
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
