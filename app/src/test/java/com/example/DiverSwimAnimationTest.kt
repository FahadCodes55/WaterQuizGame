package com.example

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.media3.ui.PlayerView
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SeaVideoPlayerController
import com.example.audio.SeaVideoPlayerHandle
import com.example.audio.SeaVideoPlayerListener
import com.example.data.model.DiverAnimationState
import com.example.data.model.DiverCatalog
import com.example.data.model.EnglishLevel
import com.example.data.model.MathLevel
import com.example.data.model.ZoneCatalog
import com.example.data.repository.GameProgressRepository
import com.example.ui.components.DiverCharacter
import com.example.ui.components.SWIM_IN_DURATION_MS
import com.example.ui.components.SWIM_IN_SETTLE_MS
import com.example.ui.components.SWIM_UP_DURATION_MS
import com.example.ui.screens.ZoneTravelScreen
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
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

private class SwimTestFakeVideoHandle : SeaVideoPlayerHandle {
    var playCount = 0
    var pauseCount = 0
    var releaseCount = 0
    private val listeners = mutableListOf<SeaVideoPlayerListener>()

    override fun setMediaUri(uri: Uri) = Unit
    override fun prepare() = Unit
    override fun play() { playCount++ }
    override fun pause() { pauseCount++ }
    override fun stopAndClear() = Unit
    override fun setVolume(volume: Float) = Unit
    override fun setRepeatMode(repeatMode: Int) = Unit
    override fun setGameAudioAttributesNoFocus() = Unit
    override fun addListener(listener: SeaVideoPlayerListener) { listeners.add(listener) }
    override fun removeListener(listener: SeaVideoPlayerListener) { listeners.remove(listener) }
    override fun attachToPlayerView(playerView: PlayerView?) = Unit
    override fun detachFromPlayerView(playerView: PlayerView?) = Unit
    override fun release() { releaseCount++ }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DiverSwimAnimationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    private fun advanceMainLooper(ms: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(ms, TimeUnit.MILLISECONDS)
    }

    @Test
    fun diverCharacter_swimInAndSwimUpStartAndEndCleanlyForAllThreeCharacters() {
        composeRule.mainClock.autoAdvance = false

        var activeCharacter by mutableStateOf(DiverCatalog.characters.first())
        var sessionKey by mutableStateOf(1L)
        var animState by mutableStateOf(DiverAnimationState.SWIM_IN)
        var step by mutableStateOf(0)
        var swimInSettledCount = 0
        var swimUpCompletedCount = 0

        composeRule.setContent {
            BubbleDiverQuizTheme {
                androidx.compose.runtime.key(activeCharacter.id, sessionKey) {
                    DiverCharacter(
                        step = step,
                        totalSteps = 8,
                        animationState = animState,
                        swimSessionKey = sessionKey,
                        character = activeCharacter,
                        onSwimInSettled = { swimInSettledCount++ },
                        onSwimUpCompleted = { swimUpCompletedCount++ }
                    )
                }
            }
        }

        for ((index, character) in DiverCatalog.characters.withIndex()) {
            swimInSettledCount = 0
            swimUpCompletedCount = 0
            activeCharacter = character
            sessionKey = (index + 1).toLong()
            step = 0
            animState = DiverAnimationState.SWIM_IN
            composeRule.mainClock.advanceTimeByFrame()

            // During 1.4s swim-in, character has not settled yet
            composeRule.mainClock.advanceTimeBy(1000L)
            assertEquals("${character.name} should still be swimming in at 1000ms", 0, swimInSettledCount)

            // After 1.4s swim-in + 260ms settle float, onSwimInSettled fires cleanly
            composeRule.mainClock.advanceTimeBy((SWIM_IN_DURATION_MS + SWIM_IN_SETTLE_MS - 1000L) + 120L)
            assertEquals("${character.name} should settle after swim-in", 1, swimInSettledCount)

            // Transition to idle and then step 8 win swim-up
            animState = DiverAnimationState.IDLE
            step = 8
            composeRule.mainClock.advanceTimeBy(100L)

            animState = DiverAnimationState.SWIM_UP
            composeRule.mainClock.advanceTimeBy(1000L)
            assertEquals("${character.name} should still be swimming up at 1000ms", 0, swimUpCompletedCount)

            // After ~1.6s ease-in-out swim-up, onSwimUpCompleted fires cleanly
            composeRule.mainClock.advanceTimeBy((SWIM_UP_DURATION_MS - 1000L) + 120L)
            assertEquals("${character.name} should complete swim-up", 1, swimUpCompletedCount)
            assertEquals(1, composeRule.onAllNodesWithTag("diver_character_image").fetchSemanticsNodes().size)
        }
    }

    @Test
    fun mathAndEnglish_everyRound_startsSwimInLocksTimerUntilSettledAndSwimsUpBeforeResult() {
        val context = appContext()
        val repo = GameProgressRepository(context)
        repo.resetAllProgress()

        val viewModel = GameViewModel(context)

        fun playAndVerifyRound(expectedRoundInLevel: Int) {
            val startState = viewModel.uiState.value
            assertEquals(GameScreenState.Playing, startState.screen)
            assertEquals(expectedRoundInLevel, startState.activeRoundInLevel)
            assertEquals(DiverAnimationState.SWIM_IN, startState.diverAnimation)
            assertTrue("Character must be swimming in at round start", startState.isCharacterSwimmingIn)
            assertFalse(startState.isRoundWinSwimmingUp)

            // Question bubble finishes appearing early, but timer MUST NOT tick while character swims in
            viewModel.onQuestionBubbleAppeared()
            advanceMainLooper(1000L)
            val duringSwimState = viewModel.uiState.value
            assertEquals(
                "Timer must NEVER tick during swim-in (round $expectedRoundInLevel)",
                duringSwimState.timerTotalMs,
                duringSwimState.timerRemainingMs
            )
            // Tapping an answer during swim-in is ignored safely
            val firstCorrect = duringSwimState.currentQuestion!!.correctIndex
            viewModel.onAnswerClicked(firstCorrect)
            assertEquals(0, viewModel.uiState.value.currentStep)

            // Character settles -> idle, timer begins counting down
            viewModel.onCharacterSettled()
            val settledState = viewModel.uiState.value
            assertFalse(settledState.isCharacterSwimmingIn)
            assertEquals(DiverAnimationState.IDLE, settledState.diverAnimation)

            advanceMainLooper(350L)
            assertTrue(
                "Timer must start counting down after character settles (round $expectedRoundInLevel)",
                viewModel.uiState.value.timerRemainingMs < viewModel.uiState.value.timerTotalMs
            )

            // Answer steps 1..7 (one-step climb per correct answer)
            for (expectedStep in 1..7) {
                val q = viewModel.uiState.value.currentQuestion!!
                viewModel.onAnswerClicked(q.correctIndex)
                assertEquals(expectedStep, viewModel.uiState.value.currentStep)
                assertEquals(DiverAnimationState.HAPPY_BOUNCE, viewModel.uiState.value.diverAnimation)
                advanceMainLooper(700L)
                assertEquals(GameScreenState.Playing, viewModel.uiState.value.screen)
                assertEquals(DiverAnimationState.IDLE, viewModel.uiState.value.diverAnimation)
                viewModel.onQuestionBubbleAppeared()
            }

            // Answer step 8 -> triggers swim-up BEFORE RoundComplete
            val lastQ = viewModel.uiState.value.currentQuestion!!
            viewModel.onAnswerClicked(lastQ.correctIndex)
            assertEquals(8, viewModel.uiState.value.currentStep)
            advanceMainLooper(700L)

            val swimmingUpState = viewModel.uiState.value
            assertEquals(GameScreenState.Playing, swimmingUpState.screen)
            assertEquals(DiverAnimationState.SWIM_UP, swimmingUpState.diverAnimation)
            assertTrue(swimmingUpState.isRoundWinSwimmingUp)

            // Finish swim-up -> RoundComplete appears
            viewModel.onRoundWinSwimUpCompleted()
            advanceMainLooper(100L)
            val completedState = viewModel.uiState.value
            assertTrue(completedState.screen is GameScreenState.RoundComplete)
            assertFalse(completedState.isRoundWinSwimmingUp)
            assertEquals(DiverAnimationState.IDLE, completedState.diverAnimation)
        }

        // Verify ALL 15 Math rounds (Beginner 6, Medium 5, Hard 4)
        viewModel.startMathLevel(MathLevel.BEGINNER)
        for (level in MathLevel.entries) {
            for (r in 1..level.totalRounds) {
                playAndVerifyRound(r)
                viewModel.nextRound()
                when (val s = viewModel.uiState.value.screen) {
                    is GameScreenState.ZoneTravel -> {
                        viewModel.completeZoneTravel(s.nextRoundNumber, s.nextMathLevel, s.nextEnglishLevel)
                    }
                    is GameScreenState.LevelUp -> {
                        viewModel.proceedFromLevelUp(s)
                        val z = viewModel.uiState.value.screen as GameScreenState.ZoneTravel
                        viewModel.completeZoneTravel(z.nextRoundNumber, z.nextMathLevel, z.nextEnglishLevel)
                    }
                    is GameScreenState.MathChampion -> Unit
                    else -> throw AssertionError("Unexpected screen state $s after Math round $r of $level")
                }
            }
        }
        assertTrue(viewModel.uiState.value.screen is GameScreenState.MathChampion)

        // Verify ALL 15 English rounds (Beginner 6, Medium 5, Hard 4)
        viewModel.returnToHome()
        viewModel.startEnglishLevel(EnglishLevel.BEGINNER)
        for (level in EnglishLevel.entries) {
            for (r in 1..level.totalRounds) {
                playAndVerifyRound(r)
                viewModel.nextRound()
                when (val s = viewModel.uiState.value.screen) {
                    is GameScreenState.ZoneTravel -> {
                        viewModel.completeZoneTravel(s.nextRoundNumber, s.nextMathLevel, s.nextEnglishLevel)
                    }
                    is GameScreenState.LevelUp -> {
                        viewModel.proceedFromLevelUp(s)
                        val z = viewModel.uiState.value.screen as GameScreenState.ZoneTravel
                        viewModel.completeZoneTravel(z.nextRoundNumber, z.nextMathLevel, z.nextEnglishLevel)
                    }
                    is GameScreenState.MathChampion -> Unit
                    else -> throw AssertionError("Unexpected screen state $s after English round $r of $level")
                }
            }
        }
        assertTrue(viewModel.uiState.value.screen is GameScreenState.MathChampion)
        viewModel.returnToHome()
    }

    @Test
    fun lostRound_keepsFallDownAndNeverTriggersSwimUp() {
        val context = appContext()
        GameProgressRepository(context).resetAllProgress()
        val viewModel = GameViewModel(context)

        viewModel.startMathLevel(MathLevel.BEGINNER)
        viewModel.onQuestionBubbleAppeared()
        viewModel.onCharacterSettled()

        repeat(3) {
            val q = viewModel.uiState.value.currentQuestion!!
            val wrongIdx = (0..3).first { it != q.correctIndex }
            viewModel.onAnswerClicked(wrongIdx)
            assertEquals(DiverAnimationState.WRONG_WOBBLE, viewModel.uiState.value.diverAnimation)
            advanceMainLooper(1700L)
        }

        val endState = viewModel.uiState.value
        assertEquals(GameScreenState.GameOver, endState.screen)
        assertEquals(DiverAnimationState.FALL_DOWN, endState.diverAnimation)
        assertFalse(endState.isRoundWinSwimmingUp)
        assertFalse(endState.isCharacterSwimmingIn)
    }

    @Test
    fun leavingAppOrGoingBackDuringSwimInOrSwimUp_neverCrashesAndKeepsVideoPlayerClean() {
        val context = appContext()
        GameProgressRepository(context).resetAllProgress()
        val viewModel = GameViewModel(context)
        var createCount = 0
        lateinit var fakeHandle: SwimTestFakeVideoHandle
        lateinit var controller: SeaVideoPlayerController
        var showApp by mutableStateOf(true)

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
                                    SwimTestFakeVideoHandle().also { fakeHandle = it }
                                },
                                rawAvailabilityChecker = { _, id -> id != 0 }
                            ).also { controller = it }
                        }
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(200L)

        // 1. Start Math Beginner Round 1 -> SWIM_IN active
        composeRule.runOnUiThread {
            viewModel.startMathLevel(MathLevel.BEGINNER)
        }
        composeRule.mainClock.advanceTimeBy(600L)
        assertTrue(viewModel.uiState.value.isCharacterSwimmingIn)
        assertEquals(DiverAnimationState.SWIM_IN, viewModel.uiState.value.diverAnimation)
        assertEquals(viewModel.uiState.value.timerTotalMs, viewModel.uiState.value.timerRemainingMs)

        // Simulate leaving the app during SWIM_IN
        composeRule.runOnUiThread {
            viewModel.onAppBackground()
            controller.setLifecycleActive(false)
        }
        composeRule.mainClock.advanceTimeBy(400L)
        assertEquals(1, fakeHandle.pauseCount)
        assertEquals(viewModel.uiState.value.timerTotalMs, viewModel.uiState.value.timerRemainingMs)

        composeRule.runOnUiThread {
            viewModel.onAppForeground()
            controller.setLifecycleActive(true)
        }
        composeRule.mainClock.advanceTimeBy(1200L)
        assertFalse("Swim-in should finish cleanly after foreground resume", viewModel.uiState.value.isCharacterSwimmingIn)
        assertEquals(1, createCount)
        assertEquals(0, fakeHandle.releaseCount)

        // 2. Simulate going back mid-SWIM_IN on a new round
        composeRule.runOnUiThread {
            viewModel.returnToHome()
            viewModel.startEnglishLevel(EnglishLevel.BEGINNER)
        }
        composeRule.mainClock.advanceTimeBy(500L)
        assertTrue(viewModel.uiState.value.isCharacterSwimmingIn)

        composeRule.runOnUiThread {
            viewModel.returnToHome()
        }
        composeRule.mainClock.advanceTimeBy(1500L)
        assertEquals(GameScreenState.Home, viewModel.uiState.value.screen)
        assertFalse(viewModel.uiState.value.isCharacterSwimmingIn)
        assertEquals(DiverAnimationState.IDLE, viewModel.uiState.value.diverAnimation)

        // 3. Simulate going back mid-SWIM_UP after winning 8th question
        composeRule.runOnUiThread {
            viewModel.startMathLevel(MathLevel.BEGINNER)
            viewModel.onQuestionBubbleAppeared()
            viewModel.onCharacterSettled()
        }
        for (i in 1..8) {
            composeRule.runOnUiThread {
                val q = viewModel.uiState.value.currentQuestion!!
                viewModel.onAnswerClicked(q.correctIndex)
            }
            advanceMainLooper(700L)
            if (i < 8) {
                composeRule.runOnUiThread {
                    viewModel.onQuestionBubbleAppeared()
                }
            }
        }
        assertTrue(viewModel.uiState.value.isRoundWinSwimmingUp)
        assertEquals(DiverAnimationState.SWIM_UP, viewModel.uiState.value.diverAnimation)

        // Back out mid-SWIM_UP -> must cancel cleanly and stay on Home without jumping to RoundComplete
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.runOnUiThread {
            viewModel.returnToHome()
        }
        composeRule.mainClock.advanceTimeBy(2000L)
        advanceMainLooper(2000L)
        assertEquals(GameScreenState.Home, viewModel.uiState.value.screen)
        assertFalse(viewModel.uiState.value.isRoundWinSwimmingUp)
        assertEquals(DiverAnimationState.IDLE, viewModel.uiState.value.diverAnimation)

        // Dispose cleanly
        showApp = false
        composeRule.mainClock.advanceTimeBy(200L)
        assertEquals(1, fakeHandle.releaseCount)
    }

    @Test
    fun zoneTravelScreen_removesHorizontalDiverArcAndShowsZoneCard() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                ZoneTravelScreen(
                    fromZone = ZoneCatalog.zones[0],
                    toZone = ZoneCatalog.zones[1],
                    onComplete = {},
                    onBackHome = {}
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.onNodeWithTag("zone_travel_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("zone_travel_title_card", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(
            "ZoneTravelScreen must not render the old left-to-right diver arc",
            0,
            composeRule.onAllNodesWithTag("diver_character_box", useUnmergedTree = true).fetchSemanticsNodes().size
        )
    }
}
