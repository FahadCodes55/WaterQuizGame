package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.EnglishLevel
import com.example.data.model.MathLevel
import com.example.data.model.Question
import com.example.data.repository.GameProgressRepository
import com.example.ui.components.BubbleState
import com.example.ui.screens.GameScreen
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameScreenState
import com.example.ui.viewmodel.GameUiState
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class HintFeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    private fun advanceMainLooper(ms: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(ms, TimeUnit.MILLISECONDS)
    }

    @Test
    fun hintButton_canBeOpenedAndReopenedRepeatedly_costsNothing_andClosesOnlyOnXOrQuestionChange() {
        val context = appContext()
        GameProgressRepository(context).resetAllProgress()
        val viewModel = GameViewModel(context)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            BubbleDiverQuizTheme {
                if (state.screen == GameScreenState.Playing) {
                    GameScreen(
                        state = state,
                        onAnswerClicked = { viewModel.onAnswerClicked(it) },
                        onToggleMute = { viewModel.toggleMute() },
                        onExitClicked = { viewModel.returnToHome() },
                        onBubbleAppeared = { viewModel.onQuestionBubbleAppeared() },
                        onCharacterSettled = { viewModel.onCharacterSettled() },
                        onRoundWinSwimUpCompleted = { viewModel.onRoundWinSwimUpCompleted() },
                        onHintClicked = { viewModel.onHintButtonClicked() },
                        onDismissHint = { viewModel.dismissHintPopup() }
                    )
                }
            }
        }

        composeRule.runOnUiThread {
            viewModel.startMathLevel(MathLevel.BEGINNER)
            viewModel.onQuestionBubbleAppeared()
            viewModel.onCharacterSettled()
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        val firstQ = viewModel.uiState.value.currentQuestion!!
        assertTrue(firstQ.clue.isNotBlank())
        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertIsEnabled()

        // First open
        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()

        val afterHintState = viewModel.uiState.value
        assertTrue(afterHintState.isHintPopupVisible)
        assertEquals(3, afterHintState.lives)
        assertEquals(0, afterHintState.totalStars)

        composeRule.onNodeWithTag("hint_popup_card", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("hint_popup_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals(firstQ.clue)
        // Never disabled or hidden after opening
        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).assertIsEnabled()

        // Close with X
        composeRule.onNodeWithTag("hint_popup_close_button", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()

        assertFalse(viewModel.uiState.value.isHintPopupVisible)
        assertEquals(0, composeRule.onAllNodesWithTag("hint_popup_card", useUnmergedTree = true).fetchSemanticsNodes().size)
        // Still clickable after closing
        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).assertIsEnabled()

        // Re-open on the SAME question multiple times
        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()

        assertTrue(viewModel.uiState.value.isHintPopupVisible)
        composeRule.onNodeWithTag("hint_popup_card", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("hint_popup_close_button", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()
        assertTrue(viewModel.uiState.value.isHintPopupVisible)

        // Answer correctly while popup is open -> closes popup and next question starts with popup closed
        composeRule.onNodeWithTag("bubble_option_${firstQ.correctIndex}", useUnmergedTree = true).performClick()
        assertFalse(viewModel.uiState.value.isHintPopupVisible)
        advanceMainLooper(1200L)
        composeRule.runOnUiThread {
            viewModel.onQuestionBubbleAppeared()
            viewModel.onCharacterSettled()
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()

        val nextState = viewModel.uiState.value
        assertEquals(1, nextState.currentStep)
        assertFalse(nextState.isHintPopupVisible)
        assertEquals(0, composeRule.onAllNodesWithTag("hint_popup_card", useUnmergedTree = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).assertIsEnabled()
    }

    @Test
    fun hintPopup_staysOpenPast10Seconds_doesNotChangeTimer_andClosesOnTimeout() {
        val context = appContext()
        GameProgressRepository(context).resetAllProgress()
        val viewModel = GameViewModel(context)

        // Part 1: Popup stays open well past 8s (e.g. 12s) while timer keeps ticking steadily
        viewModel.startMathLevel(MathLevel.BEGINNER)
        viewModel.onQuestionBubbleAppeared()
        viewModel.onCharacterSettled()

        val initialRemaining = viewModel.uiState.value.timerRemainingMs
        viewModel.onHintButtonClicked()
        assertTrue(viewModel.uiState.value.isHintPopupVisible)
        assertEquals(initialRemaining, viewModel.uiState.value.timerRemainingMs)

        advanceMainLooper(12000L)
        val at12s = viewModel.uiState.value
        assertTrue("Popup must stay open until X is tapped or question changes", at12s.isHintPopupVisible)
        assertEquals(3, at12s.lives)
        assertTrue(
            "Timer must continue running while hint is open (before=$initialRemaining, at12s=${at12s.timerRemainingMs})",
            at12s.timerRemainingMs <= initialRemaining - 11500L
        )

        // Close and reopen does not reset or alter timer
        val beforeClose = viewModel.uiState.value.timerRemainingMs
        viewModel.dismissHintPopup()
        assertEquals(beforeClose, viewModel.uiState.value.timerRemainingMs)
        viewModel.onHintButtonClicked()
        assertEquals(beforeClose, viewModel.uiState.value.timerRemainingMs)

        // Part 2: Timer expiry while hint popup is open closes popup and does NOT highlight any bubble
        viewModel.returnToHome()
        viewModel.startEnglishLevel(EnglishLevel.BEGINNER)
        viewModel.onQuestionBubbleAppeared()
        viewModel.onCharacterSettled()

        val totalMs = viewModel.uiState.value.timerTotalMs
        advanceMainLooper((totalMs - 3000L).coerceAtLeast(1000L))
        viewModel.onHintButtonClicked()
        assertTrue(viewModel.uiState.value.isHintPopupVisible)

        advanceMainLooper(3500L)
        val afterTimeout = viewModel.uiState.value
        assertFalse("Timer timeout must close open hint popup", afterTimeout.isHintPopupVisible)
        assertEquals(2, afterTimeout.lives)
        assertEquals(List(4) { BubbleState.DISABLED }, afterTimeout.bubbleStates)

        // Next question after timeout starts with popup closed
        advanceMainLooper(1700L)
        assertFalse(viewModel.uiState.value.isHintPopupVisible)
    }

    @Test
    fun hintPopup_ignoresOutsideTaps_andAllowsDirectAnswerTapWhichClosesPopup() {
        val context = appContext()
        GameProgressRepository(context).resetAllProgress()
        val viewModel = GameViewModel(context)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            BubbleDiverQuizTheme {
                if (state.screen == GameScreenState.Playing) {
                    GameScreen(
                        state = state,
                        onAnswerClicked = { viewModel.onAnswerClicked(it) },
                        onToggleMute = { viewModel.toggleMute() },
                        onExitClicked = { viewModel.returnToHome() },
                        onBubbleAppeared = { viewModel.onQuestionBubbleAppeared() },
                        onCharacterSettled = { viewModel.onCharacterSettled() },
                        onRoundWinSwimUpCompleted = { viewModel.onRoundWinSwimUpCompleted() },
                        onHintClicked = { viewModel.onHintButtonClicked() },
                        onDismissHint = { viewModel.dismissHintPopup() }
                    )
                }
            }
        }

        composeRule.runOnUiThread {
            viewModel.startMathLevel(MathLevel.BEGINNER)
            viewModel.onQuestionBubbleAppeared()
            viewModel.onCharacterSettled()
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        // Open hint, then tap outside (timer bar, lives row, question card) -> popup MUST stay open!
        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hint_popup_card", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("calm_timer_bar", useUnmergedTree = true).performTouchInput { click() }
        composeRule.onNodeWithTag("life_bubbles_row", useUnmergedTree = true).performTouchInput { click() }
        composeRule.onNodeWithTag("question_card", useUnmergedTree = true).performTouchInput { click() }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()

        assertTrue("Popup must NOT close on outside taps", viewModel.uiState.value.isHintPopupVisible)
        composeRule.onNodeWithTag("hint_popup_card", useUnmergedTree = true).assertIsDisplayed()

        // Tap WRONG answer bubble directly while popup is open -> answers on first tap, closes popup, NO highlight
        val q1 = viewModel.uiState.value.currentQuestion!!
        val wrongIdx = (0..3).first { it != q1.correctIndex }
        composeRule.onNodeWithTag("bubble_option_$wrongIdx", useUnmergedTree = true).performTouchInput { click() }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()

        val afterWrong = viewModel.uiState.value
        assertFalse("Answering must close hint popup", afterWrong.isHintPopupVisible)
        assertEquals(2, afterWrong.lives)
        assertEquals(BubbleState.WRONG_WOBBLE, afterWrong.bubbleStates[wrongIdx])
        assertEquals(BubbleState.DISABLED, afterWrong.bubbleStates[q1.correctIndex])
        assertEquals(0, composeRule.onAllNodesWithTag("correct_answer_glow", useUnmergedTree = true).fetchSemanticsNodes().size)

        // Advance to next question -> starts with no popup open
        advanceMainLooper(1700L)
        composeRule.runOnUiThread {
            viewModel.onQuestionBubbleAppeared()
            viewModel.onCharacterSettled()
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()
        assertFalse(viewModel.uiState.value.isHintPopupVisible)
        assertEquals(0, composeRule.onAllNodesWithTag("hint_popup_card", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun hintIcon_isPresentAndClickableOnAllQuestionsInAllMathAndEnglishLevels() {
        val context = appContext()
        val repo = GameProgressRepository(context)
        repo.unlockMathMedium()
        repo.unlockMathHard()
        repo.unlockEnglishMedium()
        repo.unlockEnglishHard()
        val viewModel = GameViewModel(context)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            BubbleDiverQuizTheme {
                if (state.screen == GameScreenState.Playing) {
                    GameScreen(
                        state = state,
                        onAnswerClicked = { viewModel.onAnswerClicked(it) },
                        onToggleMute = {},
                        onExitClicked = { viewModel.returnToHome() },
                        onBubbleAppeared = { viewModel.onQuestionBubbleAppeared() },
                        onCharacterSettled = { viewModel.onCharacterSettled() },
                        onRoundWinSwimUpCompleted = { viewModel.onRoundWinSwimUpCompleted() },
                        onHintClicked = { viewModel.onHintButtonClicked() },
                        onDismissHint = { viewModel.dismissHintPopup() }
                    )
                }
            }
        }

        fun verifyAll8QuestionsInCurrentStart(label: String) {
            for (qNum in 0 until 8) {
                composeRule.runOnUiThread {
                    viewModel.onQuestionBubbleAppeared()
                    viewModel.onCharacterSettled()
                }
                composeRule.mainClock.advanceTimeByFrame()
                composeRule.mainClock.advanceTimeBy(300L)
                composeRule.waitForIdle()

                composeRule.onNodeWithTag("hint_button", useUnmergedTree = true)
                    .assertIsDisplayed()
                    .assertIsEnabled()

                // Open and close twice on every question
                composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).performClick()
                composeRule.mainClock.advanceTimeByFrame()
                composeRule.mainClock.advanceTimeBy(250L)
                composeRule.waitForIdle()
                assertTrue("[$label Q$qNum] hint popup should open", viewModel.uiState.value.isHintPopupVisible)

                composeRule.onNodeWithTag("hint_popup_close_button", useUnmergedTree = true).performClick()
                composeRule.mainClock.advanceTimeByFrame()
                composeRule.mainClock.advanceTimeBy(200L)
                composeRule.waitForIdle()
                assertFalse("[$label Q$qNum] hint popup should close", viewModel.uiState.value.isHintPopupVisible)

                composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).performClick()
                composeRule.mainClock.advanceTimeByFrame()
                composeRule.mainClock.advanceTimeBy(250L)
                composeRule.waitForIdle()
                assertTrue("[$label Q$qNum] hint popup should reopen", viewModel.uiState.value.isHintPopupVisible)

                val q = viewModel.uiState.value.currentQuestion!!
                composeRule.onNodeWithTag("bubble_option_${q.correctIndex}", useUnmergedTree = true).performClick()
                advanceMainLooper(1000L)
            }
            composeRule.runOnUiThread {
                viewModel.onRoundWinSwimUpCompleted()
                viewModel.returnToHome()
            }
            composeRule.mainClock.advanceTimeByFrame()
        }

        for (mathLevel in MathLevel.entries) {
            composeRule.runOnUiThread { viewModel.startMathLevel(mathLevel) }
            verifyAll8QuestionsInCurrentStart("Math-$mathLevel")
        }
        for (englishLevel in EnglishLevel.entries) {
            composeRule.runOnUiThread { viewModel.startEnglishLevel(englishLevel) }
            verifyAll8QuestionsInCurrentStart("English-$englishLevel")
        }
    }

    @Test
    fun hintButtonAndPopup_doNotOverlapPromptTimerLivesOrAnswerBubbles() {
        val context = appContext()
        GameProgressRepository(context).resetAllProgress()
        val viewModel = GameViewModel(context)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            BubbleDiverQuizTheme {
                if (state.screen == GameScreenState.Playing) {
                    GameScreen(
                        state = state,
                        onAnswerClicked = { viewModel.onAnswerClicked(it) },
                        onToggleMute = { viewModel.toggleMute() },
                        onExitClicked = { viewModel.returnToHome() },
                        onBubbleAppeared = { viewModel.onQuestionBubbleAppeared() },
                        onCharacterSettled = { viewModel.onCharacterSettled() },
                        onRoundWinSwimUpCompleted = { viewModel.onRoundWinSwimUpCompleted() },
                        onHintClicked = { viewModel.onHintButtonClicked() },
                        onDismissHint = { viewModel.dismissHintPopup() }
                    )
                }
            }
        }

        composeRule.runOnUiThread {
            viewModel.startMathLevel(MathLevel.BEGINNER)
            viewModel.onQuestionBubbleAppeared()
            viewModel.onCharacterSettled()
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.waitForIdle()

        assertNonOverlappingHintLayout("Math")

        composeRule.runOnUiThread {
            viewModel.returnToHome()
            viewModel.startEnglishLevel(EnglishLevel.BEGINNER)
            viewModel.onQuestionBubbleAppeared()
            viewModel.onCharacterSettled()
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hint_button", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.waitForIdle()

        assertNonOverlappingHintLayout("English")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h568dp-mdpi")
    fun smallPhoneScreen_longHintScrollsInsideBoundedPopupAndNeverCoversAnswerBubbles() {
        val longClue = "Look carefully at every number in the pattern from left to right, count the difference between each pair, and check whether the rule adds or subtracts before picking your bubble."
        val sampleQuestion = Question(
            prompt = "Find the next number in the sequence: 14, 21, 28, 35, ?",
            options = listOf("40", "41", "42", "49"),
            correctIndex = 2,
            clue = longClue
        )
        var state = GameUiState(
            screen = GameScreenState.Playing,
            currentQuestion = sampleQuestion,
            isHintPopupVisible = true,
            lives = 3,
            timerTotalMs = 25000L,
            timerRemainingMs = 22000L
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                GameScreen(
                    state = state,
                    onAnswerClicked = {},
                    onToggleMute = {},
                    onExitClicked = {},
                    onBubbleAppeared = {},
                    onCharacterSettled = {},
                    onRoundWinSwimUpCompleted = {},
                    onHintClicked = {},
                    onDismissHint = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hint_popup_card", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("hint_popup_scroll", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("hint_popup_close_button", useUnmergedTree = true).assertIsDisplayed()
        assertNonOverlappingHintLayout("SmallPhone320x568")
    }

    private fun boundsOf(tag: String): Rect {
        val node: SemanticsNode = composeRule.onNodeWithTag(tag, useUnmergedTree = true)
            .fetchSemanticsNode("Missing node with tag $tag")
        return node.boundsInRoot
    }

    private fun assertNonOverlappingHintLayout(label: String) {
        val hintButton = boundsOf("hint_button")
        val hintPopup = boundsOf("hint_popup_card")
        val answerGrid = boundsOf("answer_bubbles_grid")
        val timerBar = boundsOf("calm_timer_bar")
        val timerChip = boundsOf("timer_countdown_chip")
        val livesRow = boundsOf("life_bubbles_row")
        val promptText = boundsOf("question_prompt_text")

        val protectedNodes = listOf(
            "answer_bubbles_grid" to answerGrid,
            "calm_timer_bar" to timerBar,
            "timer_countdown_chip" to timerChip,
            "life_bubbles_row" to livesRow,
            "question_prompt_text" to promptText
        )

        for ((name, rect) in protectedNodes) {
            assertFalse(
                "[$label] hint_button ($hintButton) must not overlap $name ($rect)",
                hintButton.overlaps(rect)
            )
            assertFalse(
                "[$label] hint_popup_card ($hintPopup) must not overlap $name ($rect)",
                hintPopup.overlaps(rect)
            )
        }

        // Verify popup sits strictly between the prompt/teacher area and answer bubbles
        assertTrue(
            "[$label] hint_popup_card bottom (${hintPopup.bottom}) must stay above answer_bubbles_grid top (${answerGrid.top})",
            hintPopup.bottom <= answerGrid.top + 1f
        )
    }
}
