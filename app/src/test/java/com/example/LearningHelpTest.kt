package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.DiverAnimationState
import com.example.data.model.EnglishLevel
import com.example.data.model.LearningHelpFormatter
import com.example.data.model.MathLevel
import com.example.data.repository.GameProgressRepository
import com.example.ui.components.BubbleState
import com.example.ui.screens.GameScreen
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameScreenState
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.LEARNING_HELP_DURATION_MS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class LearningHelpTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    private fun advanceMainLooper(ms: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(ms, TimeUnit.MILLISECONDS)
    }

    @Test
    fun learningHelpDuration_isAbout1500msAndWithin2Seconds() {
        assertTrue(
            "Learning help duration should be about 1.5s and <= 2s, was $LEARNING_HELP_DURATION_MS",
            LEARNING_HELP_DURATION_MS in 1300L..1900L
        )
    }

    @Test
    fun learningHelpFormatter_producesOnlyShortFriendlyMessageWithoutAnswerReveal() {
        val rng = Random(2026)
        repeat(50) {
            val help = LearningHelpFormatter.createHelp(rng)
            assertTrue(LearningHelpFormatter.isFriendlyMessage(help.friendlyMessage))
            assertTrue(help.friendlyMessage in LearningHelpFormatter.friendlyMessages)
        }
    }

    @Test
    fun wrongAnswer_doesNotHighlightCorrectBubble_keepsFriendlyLineOnly_andContinuesInMathAndEnglish() {
        val context = appContext()
        GameProgressRepository(context).resetAllProgress()
        val viewModel = GameViewModel(context)

        // 1. Math mode wrong answer
        viewModel.startMathLevel(MathLevel.BEGINNER)
        viewModel.onQuestionBubbleAppeared()
        viewModel.onCharacterSettled()

        val mathQ1 = viewModel.uiState.value.currentQuestion!!
        val mathWrongIdx = (0..3).first { it != mathQ1.correctIndex }
        val timeBeforeWrong = viewModel.uiState.value.timerRemainingMs

        viewModel.onAnswerClicked(mathWrongIdx)

        val duringHelp = viewModel.uiState.value
        assertEquals(2, duringHelp.lives)
        assertEquals(1, duringHelp.mistakesThisRound)
        assertEquals(DiverAnimationState.WRONG_WOBBLE, duringHelp.diverAnimation)
        assertEquals(BubbleState.DISABLED, duringHelp.bubbleStates[mathQ1.correctIndex])
        assertEquals(BubbleState.WRONG_WOBBLE, duringHelp.bubbleStates[mathWrongIdx])
        assertNotNull(duringHelp.learningHelp)
        assertTrue(LearningHelpFormatter.isFriendlyMessage(duringHelp.learningHelp!!.friendlyMessage))
        assertNull(duringHelp.feedbackMessage)

        // Timer remains paused during the ~1.5s reaction
        advanceMainLooper(800L)
        assertEquals(timeBeforeWrong, viewModel.uiState.value.timerRemainingMs)
        assertEquals(BubbleState.DISABLED, viewModel.uiState.value.bubbleStates[mathQ1.correctIndex])

        // After ~1.55s reaction completes, continues cleanly to the next question
        advanceMainLooper(850L)
        val afterHelp = viewModel.uiState.value
        assertEquals(GameScreenState.Playing, afterHelp.screen)
        assertNull(afterHelp.learningHelp)
        assertFalse(afterHelp.isProcessingAnswer)
        assertEquals(DiverAnimationState.IDLE, afterHelp.diverAnimation)
        assertEquals(List(4) { BubbleState.DEFAULT }, afterHelp.bubbleStates)
        assertNotEquals(
            "Should advance to a new question after miss",
            "${mathQ1.prompt}|${mathQ1.visual}|${mathQ1.options[mathQ1.correctIndex]}",
            "${afterHelp.currentQuestion!!.prompt}|${afterHelp.currentQuestion!!.visual}|${afterHelp.currentQuestion!!.options[afterHelp.currentQuestion!!.correctIndex]}"
        )

        // 2. English mode wrong answer
        viewModel.returnToHome()
        viewModel.startEnglishLevel(EnglishLevel.BEGINNER)
        viewModel.onQuestionBubbleAppeared()
        viewModel.onCharacterSettled()

        val engQ1 = viewModel.uiState.value.currentQuestion!!
        val engWrongIdx = (0..3).first { it != engQ1.correctIndex }
        viewModel.onAnswerClicked(engWrongIdx)

        val duringEngHelp = viewModel.uiState.value
        assertEquals(2, duringEngHelp.lives)
        assertEquals(BubbleState.DISABLED, duringEngHelp.bubbleStates[engQ1.correctIndex])
        assertEquals(BubbleState.WRONG_WOBBLE, duringEngHelp.bubbleStates[engWrongIdx])
        assertNotNull(duringEngHelp.learningHelp)
        assertTrue(LearningHelpFormatter.isFriendlyMessage(duringEngHelp.learningHelp!!.friendlyMessage))

        advanceMainLooper(1700L)
        val afterEngHelp = viewModel.uiState.value
        assertEquals(GameScreenState.Playing, afterEngHelp.screen)
        assertNull(afterEngHelp.learningHelp)
        assertEquals(List(4) { BubbleState.DEFAULT }, afterEngHelp.bubbleStates)
    }

    @Test
    fun timerTimeout_losesOneLife_doesNotHighlightAnyBubble_andContinues() {
        val context = appContext()
        GameProgressRepository(context).resetAllProgress()
        val viewModel = GameViewModel(context)

        viewModel.startMathLevel(MathLevel.BEGINNER)
        viewModel.onQuestionBubbleAppeared()
        viewModel.onCharacterSettled()

        // Let the timer expire naturally (lives 3 -> 2)
        advanceMainLooper(viewModel.uiState.value.timerTotalMs + 200L)

        val duringTimeoutHelp = viewModel.uiState.value
        assertEquals(GameScreenState.Playing, duringTimeoutHelp.screen)
        assertEquals(2, duringTimeoutHelp.lives)
        assertEquals(1, duringTimeoutHelp.mistakesThisRound)
        assertEquals(DiverAnimationState.WRONG_WOBBLE, duringTimeoutHelp.diverAnimation)
        assertEquals(List(4) { BubbleState.DISABLED }, duringTimeoutHelp.bubbleStates)
        assertNotNull(duringTimeoutHelp.learningHelp)
        assertTrue(LearningHelpFormatter.isFriendlyMessage(duringTimeoutHelp.learningHelp!!.friendlyMessage))

        // Advance past ~1.55s reaction -> continues to next question with fresh timer ticking
        advanceMainLooper(1700L)
        val nextState = viewModel.uiState.value
        assertEquals(GameScreenState.Playing, nextState.screen)
        assertNull(nextState.learningHelp)
        assertEquals(2, nextState.lives)
        assertEquals(nextState.timerTotalMs, nextState.timerRemainingMs)

        viewModel.onQuestionBubbleAppeared()
        advanceMainLooper(400L)
        assertTrue(
            "Fresh timer must tick after continuing from timeout",
            viewModel.uiState.value.timerRemainingMs < viewModel.uiState.value.timerTotalMs
        )
    }

    @Test
    fun gameScreen_afterWrongAnswerOrTimeout_showsFriendlyLineOnlyAndNoBubbleHighlight() {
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
                        onToggleMute = {},
                        onExitClicked = {},
                        onBubbleAppeared = { viewModel.onQuestionBubbleAppeared() },
                        onCharacterSettled = { viewModel.onCharacterSettled() },
                        onRoundWinSwimUpCompleted = { viewModel.onRoundWinSwimUpCompleted() }
                    )
                }
            }
        }

        composeRule.runOnUiThread {
            viewModel.startEnglishLevel(EnglishLevel.BEGINNER)
            viewModel.onQuestionBubbleAppeared()
            viewModel.onCharacterSettled()
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()

        val q = viewModel.uiState.value.currentQuestion!!
        val wrongIdx = (0..3).first { it != q.correctIndex }

        composeRule.runOnUiThread {
            viewModel.onAnswerClicked(wrongIdx)
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()

        // No correct-answer highlight/glow and no extra hint/answer reveal line
        assertEquals(0, composeRule.onAllNodesWithTag("correct_answer_glow", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("teacher_learning_hint_text", useUnmergedTree = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("teacher_learning_help_text", useUnmergedTree = true).assertIsDisplayed()

        // Advance past wrong-answer pause -> next question appears, then let timer time out
        advanceMainLooper(1700L)
        composeRule.runOnUiThread {
            viewModel.onQuestionBubbleAppeared()
            viewModel.onCharacterSettled()
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(500L)
        composeRule.waitForIdle()

        var guard = 0
        while (viewModel.uiState.value.learningHelp == null && guard < 150) {
            advanceMainLooper(250L)
            guard++
        }
        val st = viewModel.uiState.value
        assertNotNull(
            "Expected learningHelp != null after ${guard * 250L}ms, screen=${st.screen}, lives=${st.lives}, remaining=${st.timerRemainingMs}, isProcessing=${st.isProcessingAnswer}, isAppearing=${st.isQuestionAppearing}",
            st.learningHelp
        )
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()

        assertEquals(0, composeRule.onAllNodesWithTag("correct_answer_glow", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("teacher_learning_hint_text", useUnmergedTree = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("teacher_learning_help_text", useUnmergedTree = true).assertIsDisplayed()
    }
}
