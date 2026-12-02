package com.example

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SeaVideoPlayerController
import com.example.audio.SeaVideoPlayerHandle
import com.example.audio.SeaVideoPlayerListener
import com.example.audio.SoundManager
import com.example.audio.VIDEO_VOLUME
import com.example.audio.computeVideoVolume
import com.example.data.model.EnglishLevel
import com.example.data.model.EnglishProgressionCatalog
import com.example.data.model.MathLevel
import com.example.data.model.MathProgressionCatalog
import com.example.data.model.ZoneCatalog
import com.example.data.repository.GameProgressRepository
import com.example.ui.components.LocalSeaVideoController
import com.example.ui.components.SeaVideoBackground
import com.example.ui.screens.ZoneTravelScreen
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeVideoPlayerHandle : SeaVideoPlayerHandle {
    var prepared = false
    var repeatMode: Int? = null
    var audioAttributesConfigured = false
    var playCount = 0
    var pauseCount = 0
    var stopAndClearCount = 0
    var releaseCount = 0
    var attachCount = 0
    var detachCount = 0
    var lastUri: Uri? = null
    val uriHistory = mutableListOf<Uri>()
    val volumeHistory = mutableListOf<Float>()
    private val listeners = mutableListOf<SeaVideoPlayerListener>()

    override fun setMediaUri(uri: Uri) {
        lastUri = uri
        uriHistory.add(uri)
    }

    override fun prepare() {
        prepared = true
    }

    override fun play() {
        playCount++
    }

    override fun pause() {
        pauseCount++
    }

    override fun stopAndClear() {
        stopAndClearCount++
    }

    override fun setVolume(volume: Float) {
        volumeHistory.add(volume)
    }

    override fun setRepeatMode(repeatMode: Int) {
        this.repeatMode = repeatMode
    }

    override fun setGameAudioAttributesNoFocus() {
        audioAttributesConfigured = true
    }

    override fun addListener(listener: SeaVideoPlayerListener) {
        listeners.add(listener)
    }

    override fun removeListener(listener: SeaVideoPlayerListener) {
        listeners.remove(listener)
    }

    override fun attachToPlayerView(playerView: PlayerView?) {
        attachCount++
    }

    override fun detachFromPlayerView(playerView: PlayerView?) {
        detachCount++
    }

    override fun release() {
        releaseCount++
    }

    fun emitFirstFrameRendered() {
        listeners.toList().forEach { it.onRenderedFirstFrame() }
    }

    fun emitPlayerError(message: String = "Playback error") {
        listeners.toList().forEach { it.onPlayerError(message) }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SeaVideoPlayerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    @Test
    fun videoVolumeIsAlwaysZeroAndDefaultMusicVolumeIs065WithLouderSfx() {
        assertEquals(0f, VIDEO_VOLUME, 0.0001f)
        assertEquals(0f, computeVideoVolume(isMusicEnabled = false, musicVolume = 1.0f), 0.0001f)
        assertEquals(0f, computeVideoVolume(isMusicEnabled = true, musicVolume = 1.0f), 0.0001f)
        assertEquals(0f, computeVideoVolume(isMusicEnabled = true, musicVolume = 0.65f), 0.0001f)

        val context = appContext()
        val repo = GameProgressRepository(context)
        assertEquals(0.65f, repo.getMusicVolume(), 0.0001f)

        val soundManager = SoundManager(context)
        assertEquals(0.65f, soundManager.musicVolume, 0.0001f)
        assertTrue(
            "SFX gain (${SoundManager.SFX_TONE_GAIN}) must remain clearly louder than default music gain (${soundManager.effectiveMusicGain()})",
            SoundManager.SFX_TONE_GAIN > soundManager.effectiveMusicGain()
        )
        soundManager.musicVolume = 1.0f
        assertTrue(
            "SFX gain (${SoundManager.SFX_TONE_GAIN}) must remain louder than max music gain (${soundManager.effectiveMusicGain()})",
            SoundManager.SFX_TONE_GAIN > soundManager.effectiveMusicGain()
        )
        soundManager.release()
    }

    @Test
    fun sharedPlayerCreatedOnlyOnceAcrossScreensAndReleasedOnDispose() {
        val context = appContext()
        GameProgressRepository(context).setTutorialSeen(true)
        var createCount = 0
        lateinit var fakeHandle: FakeVideoPlayerHandle
        lateinit var controller: SeaVideoPlayerController
        var showApp by mutableStateOf(true)
        val viewModel = GameViewModel(context)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                if (showApp) {
                    BubbleDiverApp(
                        viewModel = viewModel,
                        videoControllerFactory = { ctx ->
                            SeaVideoPlayerController(
                                context = ctx,
                                rawResId = R.raw.sea_loop,
                                fallbackDrawableRes = R.drawable.background,
                                playerFactory = {
                                    createCount++
                                    FakeVideoPlayerHandle().also { fakeHandle = it }
                                },
                                rawAvailabilityChecker = { _, id -> id != 0 }
                            ).also { controller = it }
                        }
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(200L)
        assertEquals("Player must be created exactly once on startup", 1, createCount)
        assertEquals("Home screen must use sea_loop.mp4", R.raw.sea_loop, controller.currentVideoResId.value)
        assertEquals(R.drawable.background, controller.currentFallbackResId.value)
        assertEquals(Player.REPEAT_MODE_ONE, fakeHandle.repeatMode)
        assertTrue(fakeHandle.audioAttributesConfigured)
        assertTrue(fakeHandle.prepared)
        assertEquals(0f, fakeHandle.volumeHistory.last(), 0.0001f)
        assertEquals(0, fakeHandle.releaseCount)

        // Navigate Home -> Settings -> Home -> Level Select -> Playing (Zone 1)
        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        assertEquals(R.raw.sea_loop, controller.currentVideoResId.value)
        assertEquals(1, createCount)
        assertEquals(0, fakeHandle.releaseCount)

        composeRule.onNodeWithTag("settings_back_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)

        composeRule.onNodeWithTag("select_math_mode").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("math_level_beginner").performClick()
        composeRule.mainClock.advanceTimeBy(200L)

        assertEquals("Zone 1 round must switch video to zone1.mp4", R.raw.zone1, controller.currentVideoResId.value)
        assertEquals(R.drawable.zone1, controller.currentFallbackResId.value)
        assertEquals("Previous media must be stopped/cleared before loading zone1", 1, fakeHandle.stopAndClearCount)
        assertEquals("Shared player must still only be created once across screens", 1, createCount)
        assertEquals("Shared player must not be released while switching screens", 0, fakeHandle.releaseCount)

        // Dispose app and verify player is released
        showApp = false
        composeRule.mainClock.advanceTimeBy(200L)
        assertEquals("Shared player must be released on dispose", 1, fakeHandle.releaseCount)
    }

    @Test
    fun fallbackImageShowsWhenVideoMissingOrPlaybackFails() {
        val context = appContext()

        // Case 1: Missing/empty sea_loop stays on home fallback image and recovers on Zone 1
        var missingCreateCount = 0
        val missingController = SeaVideoPlayerController(
            context = context,
            rawResId = R.raw.sea_loop,
            fallbackDrawableRes = R.drawable.background,
            playerFactory = {
                missingCreateCount++
                FakeVideoPlayerHandle()
            },
            rawAvailabilityChecker = { _, id -> id == R.raw.zone1 }
        )
        assertEquals(0, missingCreateCount)
        assertTrue(missingController.hasPlaybackError.value)
        assertFalse(missingController.isFirstFrameRendered.value)
        assertEquals(R.drawable.background, missingController.currentFallbackResId.value)

        // Switching to Zone 1 recovers without crashing
        missingController.setVideoResource(R.raw.zone1, R.drawable.zone1)
        assertEquals(1, missingCreateCount)
        assertFalse(missingController.hasPlaybackError.value)
        assertEquals(R.raw.zone1, missingController.currentVideoResId.value)
        missingController.release()

        // Case 2: Valid sea_loop resource that fails during playback switches back to fallback image
        lateinit var failingHandle: FakeVideoPlayerHandle
        val failingController = SeaVideoPlayerController(
            context = context,
            rawResId = R.raw.sea_loop,
            fallbackDrawableRes = R.drawable.background,
            playerFactory = {
                FakeVideoPlayerHandle().also { failingHandle = it }
            },
            rawAvailabilityChecker = { _, id -> id != 0 }
        )

        composeRule.setContent {
            BubbleDiverQuizTheme {
                SeaVideoBackground(controller = failingController)
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("video_fallback_background").assertIsDisplayed()
        assertFalse(failingController.isFirstFrameRendered.value)

        // First frame renders -> video ready
        composeRule.runOnUiThread {
            failingHandle.emitFirstFrameRendered()
        }
        composeRule.waitForIdle()
        assertTrue(failingController.isFirstFrameRendered.value)
        assertEquals(1, composeRule.onAllNodesWithTag("sea_video_player_view").fetchSemanticsNodes().size)

        // Simulate playback failure -> hides PlayerView and keeps fallback image without crashing
        composeRule.runOnUiThread {
            failingHandle.emitPlayerError("Decoder failure")
        }
        composeRule.waitForIdle()
        assertTrue(failingController.hasPlaybackError.value)
        assertFalse(failingController.isFirstFrameRendered.value)
        composeRule.onNodeWithTag("video_fallback_background").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("sea_video_player_view").fetchSemanticsNodes().size)

        failingController.release()
    }

    @Test
    fun musicSwitchControlsOnlyMusicWhileVideoStaysSilentAndSfxSeparate() {
        val context = appContext()
        GameProgressRepository(context).setTutorialSeen(true)
        lateinit var fakeHandle: FakeVideoPlayerHandle
        lateinit var controller: SeaVideoPlayerController
        val viewModel = GameViewModel(context)

        assertEquals(0.65f, viewModel.uiState.value.musicVolume, 0.0001f)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                BubbleDiverApp(
                    viewModel = viewModel,
                    videoControllerFactory = { ctx ->
                        SeaVideoPlayerController(
                            context = ctx,
                            rawResId = R.raw.sea_loop,
                            fallbackDrawableRes = R.drawable.background,
                            playerFactory = {
                                FakeVideoPlayerHandle().also { fakeHandle = it }
                            },
                            rawAvailabilityChecker = { _, id -> id != 0 }
                        ).also { controller = it }
                    }
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(200L)
        assertEquals(0f, controller.currentVideoVolume.value, 0.0001f)
        assertEquals(0f, fakeHandle.volumeHistory.last(), 0.0001f)

        // Open Settings and toggle Music OFF/ON and SFX OFF independently
        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("settings_music_switch").performClick()
        composeRule.mainClock.advanceTimeBy(200L)

        assertFalse(viewModel.uiState.value.isMusicEnabled)
        assertTrue(viewModel.uiState.value.isSfxEnabled)
        assertEquals(0f, controller.currentVideoVolume.value, 0.0001f)

        composeRule.onNodeWithTag("settings_music_switch").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        assertTrue(viewModel.uiState.value.isMusicEnabled)
        assertEquals(0f, controller.currentVideoVolume.value, 0.0001f)

        composeRule.onNodeWithTag("settings_sfx_switch").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        assertTrue(viewModel.uiState.value.isMusicEnabled)
        assertFalse(viewModel.uiState.value.isSfxEnabled)
        assertEquals(0f, controller.currentVideoVolume.value, 0.0001f)

        // Lifecycle pause (screen off / background) pauses video and resume restarts it
        val pausesBefore = fakeHandle.pauseCount
        val playsBefore = fakeHandle.playCount
        controller.setLifecycleActive(false)
        assertEquals(pausesBefore + 1, fakeHandle.pauseCount)
        controller.setLifecycleActive(true)
        assertEquals(playsBefore + 1, fakeHandle.playCount)
    }

    @Test
    fun changingZonesThroughAllFiveZones_usesSingleSharedPlayerAndNeverCrashes() {
        val context = appContext()
        var createCount = 0
        lateinit var fakeHandle: FakeVideoPlayerHandle

        val controller = SeaVideoPlayerController(
            context = context,
            rawResId = R.raw.sea_loop,
            fallbackDrawableRes = R.drawable.background,
            playerFactory = {
                createCount++
                FakeVideoPlayerHandle().also { fakeHandle = it }
            },
            rawAvailabilityChecker = { _, id -> id != 0 }
        )

        assertEquals(1, createCount)
        assertEquals(R.raw.sea_loop, controller.currentVideoResId.value)
        assertEquals(R.drawable.background, controller.currentFallbackResId.value)
        fakeHandle.emitFirstFrameRendered()
        assertTrue(controller.isFirstFrameRendered.value)

        // Switching from Home (sea_loop.mp4) to Math Zone 1 (zone1.mp4) swaps media on the single shared player
        controller.setVideoResource(R.raw.zone1, R.drawable.zone1)
        assertEquals(1, createCount)
        assertEquals(1, fakeHandle.stopAndClearCount)
        assertEquals(R.raw.zone1, controller.currentVideoResId.value)
        assertEquals(R.drawable.zone1, controller.currentFallbackResId.value)
        assertFalse(controller.isFirstFrameRendered.value)
        fakeHandle.emitFirstFrameRendered()
        assertTrue(controller.isFirstFrameRendered.value)

        // Travel through Zone 2 -> 3 -> 4 -> 5 -> 1 on the single shared player
        val sequence = listOf(
            ZoneCatalog.zones[1], // Zone 2
            ZoneCatalog.zones[2], // Zone 3
            ZoneCatalog.zones[3], // Zone 4
            ZoneCatalog.zones[4], // Zone 5 (Treasure Cave)
            ZoneCatalog.zones[0]  // Zone 1 (Sunny Shallows)
        )

        var expectedStops = 1
        for (zone in sequence) {
            controller.setVideoResource(zone.videoRes, zone.drawableRes)
            expectedStops++
            assertEquals("Must never create a second player on zone ${zone.number}", 1, createCount)
            assertEquals(expectedStops, fakeHandle.stopAndClearCount)
            assertEquals(zone.videoRes, controller.currentVideoResId.value)
            assertEquals(zone.drawableRes, controller.currentFallbackResId.value)
            assertFalse("Static image shows until first frame of zone ${zone.number} renders", controller.isFirstFrameRendered.value)
            assertFalse(controller.hasPlaybackError.value)
            assertEquals(0f, fakeHandle.volumeHistory.last(), 0.0001f)
            assertEquals(Player.REPEAT_MODE_ONE, fakeHandle.repeatMode)
            assertTrue(fakeHandle.audioAttributesConfigured)
            assertTrue(fakeHandle.lastUri.toString().endsWith("/${zone.videoRes}"))

            fakeHandle.emitFirstFrameRendered()
            assertTrue(controller.isFirstFrameRendered.value)
        }

        // Missing video falls back safely without crashing and recovers when switching to a valid zone
        controller.setVideoResource(0, R.drawable.zone5)
        assertTrue(controller.hasPlaybackError.value)
        assertFalse(controller.isFirstFrameRendered.value)

        controller.setVideoResource(R.raw.zone5, R.drawable.zone5)
        assertFalse(controller.hasPlaybackError.value)
        assertEquals(1, createCount)

        controller.release()
        assertEquals(1, fakeHandle.releaseCount)
    }

    @Test
    fun mathAndEnglish_zoneTransitionsCrossFadeThroughAllFiveZonesWithoutCrash() {
        val context = appContext()
        var createCount = 0
        lateinit var fakeHandle: FakeVideoPlayerHandle

        val controller = SeaVideoPlayerController(
            context = context,
            rawResId = R.raw.zone1,
            fallbackDrawableRes = R.drawable.zone1,
            playerFactory = {
                createCount++
                FakeVideoPlayerHandle().also { fakeHandle = it }
            }
        )

        // Verify Math (6 + 5 + 4 = 15 rounds) & English (6 + 5 + 4 = 15 rounds) both start at Zone 1 and finish at Zone 5
        val mathZones = buildList {
            for (level in MathLevel.entries) {
                for (r in 1..level.totalRounds) {
                    add(ZoneCatalog.zoneForRound(MathProgressionCatalog.globalRoundFor(level, r)).number)
                }
            }
        }
        val englishZones = buildList {
            for (level in EnglishLevel.entries) {
                for (r in 1..level.totalRounds) {
                    add(ZoneCatalog.zoneForRound(EnglishProgressionCatalog.globalRoundFor(level, r)).number)
                }
            }
        }
        assertEquals(15, mathZones.size)
        assertEquals(15, englishZones.size)
        assertEquals(1, mathZones.first())
        assertEquals(5, mathZones.last())
        assertEquals(1, englishZones.first())
        assertEquals(5, englishZones.last())
        assertEquals(setOf(1, 2, 3, 4, 5), mathZones.toSet())
        assertEquals(setOf(1, 2, 3, 4, 5), englishZones.toSet())

        var fromZone by mutableStateOf(ZoneCatalog.zones[0])
        var toZone by mutableStateOf(ZoneCatalog.zones[1])
        var showTravel by mutableStateOf(true)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalSeaVideoController provides controller
                ) {
                    if (showTravel) {
                        androidx.compose.runtime.key(fromZone.number, toZone.number) {
                            ZoneTravelScreen(
                                fromZone = fromZone,
                                toZone = toZone,
                                onComplete = {},
                                onBackHome = {}
                            )
                        }
                    }
                }
            }
        }

        // Cross-fade through 1->2, 2->3, 3->4, 4->5 without crash
        for (i in 0 until 4) {
            fromZone = ZoneCatalog.zones[i]
            toZone = ZoneCatalog.zones[i + 1]
            controller.setVideoResource(toZone.videoRes, toZone.drawableRes)
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeBy(1800L)
            composeRule.onNodeWithTag("zone_travel_screen").assertIsDisplayed()
            composeRule.onNodeWithTag("video_fallback_background", useUnmergedTree = true).assertIsDisplayed()
            composeRule.runOnUiThread {
                fakeHandle.emitFirstFrameRendered()
            }
            composeRule.mainClock.advanceTimeBy(500L)
            assertEquals(1, createCount)
            assertEquals(toZone.videoRes, controller.currentVideoResId.value)
        }

        showTravel = false
        composeRule.mainClock.advanceTimeBy(100L)
        controller.release()
        assertEquals(1, fakeHandle.releaseCount)
    }

    @Test
    fun defaultAvailabilityCheck_handlesMissingOrEmptySeaLoopWithoutCrashingAndPlaysZone1() {
        val context = appContext()
        var createCount = 0
        lateinit var fakeHandle: FakeVideoPlayerHandle

        val controller = SeaVideoPlayerController(
            context = context,
            rawResId = R.raw.sea_loop,
            fallbackDrawableRes = R.drawable.background,
            playerFactory = {
                createCount++
                FakeVideoPlayerHandle().also { fakeHandle = it }
            }
        )

        // Regardless of whether sea_loop.mp4 is currently empty or populated, initialization never crashes
        assertEquals(R.raw.sea_loop, controller.currentVideoResId.value)
        assertEquals(R.drawable.background, controller.currentFallbackResId.value)

        // Switching to Zone 1 always plays zone1.mp4 cleanly
        controller.setVideoResource(R.raw.zone1, R.drawable.zone1)
        assertEquals(R.raw.zone1, controller.currentVideoResId.value)
        assertEquals(R.drawable.zone1, controller.currentFallbackResId.value)
        assertFalse(controller.hasPlaybackError.value)
        assertEquals(1, createCount)
        assertEquals(0f, fakeHandle.volumeHistory.last(), 0.0001f)
        assertEquals(Player.REPEAT_MODE_ONE, fakeHandle.repeatMode)
        assertTrue(fakeHandle.audioAttributesConfigured)

        controller.release()
        assertEquals(1, fakeHandle.releaseCount)
    }
}
