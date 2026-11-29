package com.example.ui.components

import android.view.LayoutInflater
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.audio.SeaVideoPlayerController

val LocalSeaVideoController = staticCompositionLocalOf<SeaVideoPlayerController?> { null }

/**
 * Displays the static fallback image first and while the video loads,
 * then fades in the looping Media3 PlayerView once its first frame renders.
 * Never applies any blur, dark overlay, or tint over the video or fallback image.
 */
@Composable
fun SeaVideoBackground(
    controller: SeaVideoPlayerController,
    @DrawableRes fallbackResId: Int = controller.fallbackDrawableRes,
    @DrawableRes preloadNextResId: Int = fallbackResId,
    modifier: Modifier = Modifier
) {
    val isFirstFrameRendered by controller.isFirstFrameRendered.collectAsStateWithLifecycle()
    val hasPlaybackError by controller.hasPlaybackError.collectAsStateWithLifecycle()
    val currentVideoResId by controller.currentVideoResId.collectAsStateWithLifecycle()
    val activeFallbackResId by controller.currentFallbackResId.collectAsStateWithLifecycle()
    val effectiveFallbackResId = if (fallbackResId != 0) fallbackResId else activeFallbackResId

    val videoAlpha = remember {
        Animatable(if (isFirstFrameRendered && !hasPlaybackError) 1f else 0f)
    }

    LaunchedEffect(currentVideoResId, isFirstFrameRendered, hasPlaybackError) {
        if (isFirstFrameRendered && !hasPlaybackError) {
            videoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 450)
            )
        } else {
            videoAlpha.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("sea_video_background")
    ) {
        val fallbackBitmap = rememberZoneImageBitmap(
            resId = effectiveFallbackResId,
            preloadNextResId = preloadNextResId
        )
        if (fallbackBitmap != null) {
            Image(
                bitmap = fallbackBitmap,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("video_fallback_background"),
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High
            )
        }

        if (!hasPlaybackError) {
            AndroidView(
                factory = { ctx ->
                    val view = LayoutInflater.from(ctx)
                        .inflate(R.layout.sea_video_player_view, null, false) as PlayerView
                    controller.attachPlayerView(view)
                    view
                },
                update = { view ->
                    controller.attachPlayerView(view)
                },
                onRelease = { view ->
                    controller.detachPlayerView(view)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = videoAlpha.value }
                    .testTag("sea_video_player_view")
            )
        }
    }
}
