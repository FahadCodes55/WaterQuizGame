package com.example

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.media3.ui.PlayerView
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SeaVideoPlayerController
import com.example.audio.SeaVideoPlayerHandle
import com.example.audio.SeaVideoPlayerListener
import com.example.data.repository.GameProgressRepository
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameScreenState
import com.example.ui.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class TutorialFakeVideoHandle : SeaVideoPlayerHandle {
    override fun setMediaUri(uri: Uri) = Unit
    override fun prepare() = Unit
    override fun play() = Unit
    override fun pause() = Unit
    override fun stopAndClear() = Unit
    override fun setVolume(volume: Float) = Unit
    override fun setRepeatMode(repeatMode: Int) = Unit
    override fun setGameAudioAttributesNoFocus() = Unit
    override fun addListener(listener: SeaVideoPlayerListener) = Unit
    override fun removeListener(listener: SeaVideoPlayerListener) = Unit
    override fun attachToPlayerView(playerView: PlayerView?) = Unit
    override fun detachFromPlayerView(playerView: PlayerView?) = Unit
    override fun release() = Unit
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TutorialTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    private fun clearTutorialFlag(context: Context) {
        context.getSharedPreferences("coral_climb_prefs", Context.MODE_PRIVATE)
            .edit()
            .remove("key_tutorial_seen")
            .apply()
    }

    private fun fakeVideoController(context: Context): SeaVideoPlayerController {
        return SeaVideoPlayerController(
            context = context,
            rawResId = R.raw.sea_loop,
            fallbackDrawableRes = R.drawable.background,
            playerFactory = { TutorialFakeVideoHandle() },
            rawAvailabilityChecker = { _, id -> id != 0 }
        )
    }

    @Test
    fun freshInstall_showsThreeStepTutorialOnceAndNotOnNextLaunch() {
        val context = appContext()
        clearTutorialFlag(context)
        val repo = GameProgressRepository(context)
        assertFalse(repo.isTutorialSeen())

        val firstLaunchViewModel = GameViewModel(context)
        assertEquals(GameScreenState.Tutorial(fromSettings = false), firstLaunchViewModel.uiState.value.screen)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                BubbleDiverApp(
                    viewModel = firstLaunchViewModel,
                    videoControllerFactory = { fakeVideoController(it) }
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(200L)

        // Screen 1: "Tap the right bubble!" with answer bubbles and animated hand-pointer
        composeRule.onNodeWithTag("tutorial_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_skip_button").assertIsDisplayed()
        composeRule.onNodeWithText("Tap the right bubble!").assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_bubbles_visual", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_hand_pointer", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_next_button").assertIsDisplayed()

        // Tap Next -> Screen 2: "Watch the timer!"
        composeRule.onNodeWithTag("tutorial_next_button").performClick()
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.onNodeWithText("Watch the timer!").assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_timer_visual", useUnmergedTree = true).assertIsDisplayed()

        // Tap Next -> Screen 3: "Keep your bubbles!"
        composeRule.onNodeWithTag("tutorial_next_button").performClick()
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.onNodeWithText("Keep your bubbles!").assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_lives_visual", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_lets_dive_button").assertIsDisplayed()

        // Tap Let's dive! -> marks tutorial seen and enters Home
        composeRule.onNodeWithTag("tutorial_lets_dive_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        assertTrue(repo.isTutorialSeen())
        assertEquals(GameScreenState.Home, firstLaunchViewModel.uiState.value.screen)
        composeRule.onNodeWithTag("home_title_badge").assertIsDisplayed()

        // Simulate next launch -> tutorial does NOT appear again
        val secondLaunchViewModel = GameViewModel(context)
        assertEquals(GameScreenState.Home, secondLaunchViewModel.uiState.value.screen)
    }

    @Test
    fun freshInstall_skipTutorialMarksSeenAndDoesNotShowOnNextLaunch() {
        val context = appContext()
        clearTutorialFlag(context)
        val repo = GameProgressRepository(context)
        assertFalse(repo.isTutorialSeen())

        val firstLaunchViewModel = GameViewModel(context)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                BubbleDiverApp(
                    viewModel = firstLaunchViewModel,
                    videoControllerFactory = { fakeVideoController(it) }
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("tutorial_skip_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)

        assertTrue(repo.isTutorialSeen())
        assertEquals(GameScreenState.Home, firstLaunchViewModel.uiState.value.screen)

        // Next launch goes straight to Home
        val nextLaunchViewModel = GameViewModel(context)
        assertEquals(GameScreenState.Home, nextLaunchViewModel.uiState.value.screen)
    }

    @Test
    fun settingsHowToPlayRow_replaysTutorialAndReturnsToSettings() {
        val context = appContext()
        GameProgressRepository(context).setTutorialSeen(true)

        val viewModel = GameViewModel(context)
        assertEquals(GameScreenState.Home, viewModel.uiState.value.screen)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                BubbleDiverApp(
                    viewModel = viewModel,
                    videoControllerFactory = { fakeVideoController(it) }
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(200L)

        // Open Settings -> tap "How to play"
        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("settings_how_to_play_row").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(200L)

        assertEquals(GameScreenState.Tutorial(fromSettings = true), viewModel.uiState.value.screen)
        composeRule.onNodeWithTag("tutorial_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Tap the right bubble!").assertIsDisplayed()

        // Skip returns cleanly to Settings
        composeRule.onNodeWithTag("tutorial_skip_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        assertEquals(GameScreenState.Settings, viewModel.uiState.value.screen)
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
    }
}
