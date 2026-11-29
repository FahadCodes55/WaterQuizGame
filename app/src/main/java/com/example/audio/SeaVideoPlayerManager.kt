package com.example.audio

import android.content.Context
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.OptIn
import androidx.annotation.RawRes
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

const val VIDEO_VOLUME: Float = 0f

fun computeVideoVolume(
    isMusicEnabled: Boolean = true,
    musicVolume: Float = 0.65f,
    baseVideoVolume: Float = VIDEO_VOLUME
): Float = 0f

interface SeaVideoPlayerListener {
    fun onRenderedFirstFrame()
    fun onPlayerError(message: String?)
}

interface SeaVideoPlayerHandle {
    fun setMediaUri(uri: Uri)
    fun prepare()
    fun play()
    fun pause()
    fun stopAndClear()
    fun setVolume(volume: Float)
    fun setRepeatMode(repeatMode: Int)
    fun setGameAudioAttributesNoFocus()
    fun addListener(listener: SeaVideoPlayerListener)
    fun removeListener(listener: SeaVideoPlayerListener)
    fun attachToPlayerView(playerView: PlayerView?)
    fun detachFromPlayerView(playerView: PlayerView?)
    fun release()
}

@OptIn(UnstableApi::class)
class ExoPlayerVideoHandle(
    context: Context
) : SeaVideoPlayerHandle {
    private val player: ExoPlayer = ExoPlayer.Builder(context.applicationContext).build().apply {
        volume = VIDEO_VOLUME
    }
    private val listenerMap = mutableMapOf<SeaVideoPlayerListener, Player.Listener>()
    private var attachedView: PlayerView? = null

    override fun setMediaUri(uri: Uri) {
        player.setMediaItem(MediaItem.fromUri(uri))
    }

    override fun prepare() {
        player.prepare()
    }

    override fun play() {
        player.volume = VIDEO_VOLUME
        player.playWhenReady = true
        player.play()
    }

    override fun pause() {
        player.playWhenReady = false
        player.pause()
    }

    override fun stopAndClear() {
        player.playWhenReady = false
        player.stop()
        player.clearMediaItems()
    }

    override fun setVolume(volume: Float) {
        player.volume = 0f
    }

    override fun setRepeatMode(repeatMode: Int) {
        player.repeatMode = repeatMode
    }

    override fun setGameAudioAttributesNoFocus() {
        val attributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_GAME)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        player.setAudioAttributes(attributes, /* handleAudioFocus = */ false)
    }

    override fun addListener(listener: SeaVideoPlayerListener) {
        if (listenerMap.containsKey(listener)) return
        val exoListener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                listener.onRenderedFirstFrame()
            }

            override fun onPlayerError(error: PlaybackException) {
                listener.onPlayerError(error.message)
            }
        }
        listenerMap[listener] = exoListener
        player.addListener(exoListener)
    }

    override fun removeListener(listener: SeaVideoPlayerListener) {
        listenerMap.remove(listener)?.let { player.removeListener(it) }
    }

    override fun attachToPlayerView(playerView: PlayerView?) {
        val view = playerView ?: return
        val previous = attachedView
        if (previous != null && previous !== view && previous.player === player) {
            previous.player = null
        }
        attachedView = view
        view.useController = false
        view.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        view.setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
        if (view.player !== player) {
            view.player = player
        }
    }

    override fun detachFromPlayerView(playerView: PlayerView?) {
        val view = playerView ?: return
        if (attachedView === view) {
            attachedView = null
        }
        if (view.player === player) {
            view.player = null
        }
    }

    override fun release() {
        attachedView?.let { view ->
            if (view.player === player) {
                view.player = null
            }
        }
        attachedView = null
        listenerMap.values.forEach { player.removeListener(it) }
        listenerMap.clear()
        player.release()
    }
}

class SeaVideoPlayerController(
    context: Context,
    @RawRes rawResId: Int = R.raw.sea_loop,
    @DrawableRes fallbackDrawableRes: Int = R.drawable.background,
    private val playerFactory: (Context) -> SeaVideoPlayerHandle = { ctx -> ExoPlayerVideoHandle(ctx) },
    private val rawAvailabilityChecker: (Context, Int) -> Boolean = { ctx, id -> isRawVideoReadable(ctx, id) }
) {
    private val appContext = context.applicationContext

    private val _currentVideoResId = MutableStateFlow(rawResId)
    val currentVideoResId: StateFlow<Int> = _currentVideoResId.asStateFlow()

    private val _currentFallbackResId = MutableStateFlow(fallbackDrawableRes)
    val currentFallbackResId: StateFlow<Int> = _currentFallbackResId.asStateFlow()

    val fallbackDrawableRes: Int
        get() = _currentFallbackResId.value

    private val _isFirstFrameRendered = MutableStateFlow(false)
    val isFirstFrameRendered: StateFlow<Boolean> = _isFirstFrameRendered.asStateFlow()

    private val _hasPlaybackError = MutableStateFlow(false)
    val hasPlaybackError: StateFlow<Boolean> = _hasPlaybackError.asStateFlow()

    private val _currentVideoVolume = MutableStateFlow(VIDEO_VOLUME)
    val currentVideoVolume: StateFlow<Float> = _currentVideoVolume.asStateFlow()

    private val _isPlayingRequested = MutableStateFlow(false)
    val isPlayingRequested: StateFlow<Boolean> = _isPlayingRequested.asStateFlow()

    private var playerHandle: SeaVideoPlayerHandle? = null
    private var isReleased = false
    private var isLifecycleActive = true
    private var isScreenVisible = true

    private val playerListener = object : SeaVideoPlayerListener {
        override fun onRenderedFirstFrame() {
            if (!isReleased && !_hasPlaybackError.value) {
                _isFirstFrameRendered.value = true
            }
        }

        override fun onPlayerError(message: String?) {
            _hasPlaybackError.value = true
            _isFirstFrameRendered.value = false
            _isPlayingRequested.value = false
        }
    }

    init {
        initializePlayerOnce()
    }

    private fun initializePlayerOnce() {
        val initialRawResId = _currentVideoResId.value
        if (isReleased || playerHandle != null) return
        if (!rawAvailabilityChecker(appContext, initialRawResId)) {
            _hasPlaybackError.value = true
            _isFirstFrameRendered.value = false
            return
        }

        loadVideoOnSharedPlayer(initialRawResId)
    }

    fun setVideoResource(
        @RawRes rawResId: Int,
        @DrawableRes fallbackResId: Int
    ) {
        if (isReleased) return
        _currentFallbackResId.value = fallbackResId
        if (rawResId == _currentVideoResId.value) return

        _currentVideoResId.value = rawResId
        _isFirstFrameRendered.value = false
        _hasPlaybackError.value = false
        _isPlayingRequested.value = false

        try {
            playerHandle?.stopAndClear()
        } catch (_: Exception) {
            // Safely ignore errors stopping previous media
        }

        if (!rawAvailabilityChecker(appContext, rawResId)) {
            _hasPlaybackError.value = true
            return
        }

        loadVideoOnSharedPlayer(rawResId)
    }

    private fun loadVideoOnSharedPlayer(@RawRes rawResId: Int) {
        try {
            val handle = playerHandle ?: playerFactory(appContext).also { created ->
                created.addListener(playerListener)
                playerHandle = created
            }
            handle.setRepeatMode(Player.REPEAT_MODE_ONE)
            handle.setGameAudioAttributesNoFocus()
            handle.setVolume(VIDEO_VOLUME)
            val uri = Uri.parse("android.resource://${appContext.packageName}/$rawResId")
            handle.setMediaUri(uri)
            handle.prepare()
            applySilentVideoVolume()
            updatePlaybackState()
        } catch (_: Exception) {
            _hasPlaybackError.value = true
            _isFirstFrameRendered.value = false
            _isPlayingRequested.value = false
        }
    }

    fun setLifecycleActive(active: Boolean) {
        if (isLifecycleActive == active) return
        isLifecycleActive = active
        updatePlaybackState()
    }

    fun setScreenVisible(visible: Boolean) {
        if (isScreenVisible == visible) return
        isScreenVisible = visible
        updatePlaybackState()
    }

    fun attachPlayerView(playerView: PlayerView?) {
        if (isReleased || _hasPlaybackError.value) return
        try {
            playerHandle?.attachToPlayerView(playerView)
        } catch (_: Exception) {
            _hasPlaybackError.value = true
            _isFirstFrameRendered.value = false
        }
    }

    fun detachPlayerView(playerView: PlayerView?) {
        try {
            playerHandle?.detachFromPlayerView(playerView)
        } catch (_: Exception) {
            // Safely ignore detach failures
        }
    }

    fun release() {
        if (isReleased) return
        isReleased = true
        _isPlayingRequested.value = false
        try {
            playerHandle?.let { handle ->
                handle.removeListener(playerListener)
                handle.stopAndClear()
                handle.release()
            }
        } catch (_: Exception) {
            // Safely ignore release errors
        } finally {
            playerHandle = null
        }
    }

    private fun applySilentVideoVolume() {
        _currentVideoVolume.value = VIDEO_VOLUME
        if (!isReleased) {
            try {
                playerHandle?.setVolume(0f)
            } catch (_: Exception) {
                // Safely ignore volume update errors
            }
        }
    }

    private fun updatePlaybackState() {
        if (isReleased || _hasPlaybackError.value) {
            _isPlayingRequested.value = false
            return
        }
        val shouldPlay = isLifecycleActive && isScreenVisible
        _isPlayingRequested.value = shouldPlay
        try {
            if (shouldPlay) {
                playerHandle?.play()
            } else {
                playerHandle?.pause()
            }
        } catch (_: Exception) {
            _hasPlaybackError.value = true
            _isFirstFrameRendered.value = false
            _isPlayingRequested.value = false
        }
    }

}

private fun isRawVideoReadable(context: Context, @RawRes resId: Int): Boolean {
    if (resId == 0) return false
    return try {
        val typeName = context.resources.getResourceTypeName(resId)
        if (typeName != "raw") return false
        context.resources.openRawResource(resId).use { stream ->
            stream.read() != -1
        }
    } catch (_: Exception) {
        false
    }
}
