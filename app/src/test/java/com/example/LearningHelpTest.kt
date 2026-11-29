package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.generator.EnglishQuestionBank
import com.example.data.generator.MathQuestionGenerator
import com.example.data.model.DiverAnimationState
import com.example.data.model.EnglishLevel
import com.example.data.model.GameMode
import com.example.data.model.LearningHelpFormatter
import com.example.data.model.MathLevel
import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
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
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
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
    fun learningHelpFormatter_producesMathHintsAndEnglishAnswersWithoutHarshMessages() {
        // Math equation example from spec: "6 + 7 = 13"
        val mathEq = Question(
            prompt = "6 + 7 = ?",
            options = listOf("12", "13", "14", "15"),
            correctIndex = 1
        )
        val mathHelp = LearningHelpFormatter.createHelp(mathEq, GameMode.MATH, Random(1))
        assertTrue(LearningHelpFormatter.isFriendlyMessage(mathHelp.friendlyMessage))
        assertEquals(1, mathHelp.correctOptionIndex)
        assertEquals("6 + 7 = 13", mathHelp.hintText)

        // Math shape identification without calculation has optional null hint
        val mathShape = Question(
            prompt = "What shape is this?",
            options = listOf("Circle", "Square", "Triangle", "Rectangle"),
            correctIndex = 0,
            questionType = QuestionType.DRAWN_SHAPE,
            visual = QuestionVisual.ShapeVisual("circle", is3D = false)
        )
        val shapeHelp = LearningHelpFormatter.createHelp(mathShape, GameMode.MATH, Random(2))
        assertTrue(LearningHelpFormatter.isFriendlyMessage(shapeHelp.friendlyMessage))
        assertEquals(0, shapeHelp.correctOptionIndex)
        assertNull(shapeHelp.hintText)

        // English fill-in-the-blank shows completed sentence
        val englishBlank = Question(
            prompt = "Ollie ___ swimming in the pool.",
            options = listOf("enjoy", "enjoys", "enjoying", "enjoyed"),
            correctIndex = 1,
            questionType = QuestionType.FILL_BLANK
        )
        val englishBlankHelp = LearningHelpFormatter.createHelp(englishBlank, GameMode.ENGLISH, Random(3))
        assertTrue(LearningHelpFormatter.isFriendlyMessage(englishBlankHelp.friendlyMessage))
        assertEquals(1, englishBlankHelp.correctOptionIndex)
        assertEquals("Ollie enjoys swimming in the pool.", englishBlankHelp.hintText)

        // English word question shows correct word
        val englishWord = Question(
            prompt = "What is this?",
            options = listOf("nurse", "baker", "farmer", "coach"),
            correctIndex = 0,
            questionType = QuestionType.PICTURE_SINGLE,
            visual = QuestionVisual.SingleEmoji("🧑‍⚕️")
        )
        val englishWordHelp = LearningHelpFormatter.createHelp(englishWord, GameMode.ENGLISH, Random(4))
        assertTrue(LearningHelpFormatter.isFriendlyMessage(englishWordHelp.friendlyMessage))
        assertEquals("nurse", englishWordHelp.hintText)

        // Stress check across ALL 15 Math rounds and ALL 15 English rounds
        val rng = Random(2026)
        for (level in MathLevel.entries) {
            for (round in 1..level.totalRounds) {
                MathQuestionGenerator.resetRoundHistory()
                for (qIdx in 0 until 8) {
                    val q = MathQuestionGenerator.generateQuestion(level, round, qIdx, rng)
                    val help = LearningHelpFormatter.createHelp(q, GameMode.MATH, rng)
                    assertEquals(q.correctIndex, help.correctOptionIndex)
                    assertTrue(LearningHelpFormatter.isFriendlyMessage(help.friendlyMessage))
                    assertTrue(help.friendlyMessage in LearningHelpFormatter.friendlyMessages)
                }
            }
        }

        for (level in EnglishLevel.entries) {
            for (round in 1..level.totalRounds) {
                EnglishQuestionBank.resetRoundHistory()
                for (qIdx in 0 until 8) {
                    val q = EnglishQuestionBank.generateQuestion(level, round, qIdx, rng)
                    val help = LearningHelpFormatter.createHelp(q, GameMode.ENGLISH, rng)
                    assertEquals(q.correctIndex, help.correctOptionIndex)
                    assertTrue(LearningHelpFormatter.isFriendlyMessage(help.friendlyMessage))
                    assertNotNull("English learning help must always show word or sentence", help.hintText)
                    assertTrue(help.hintText!!.isNotBlank())
                }
            }
        }
    }

    @Test
    fun wrongAnswer_highlightsCorrectBubble_pausesTimer_showsFriendlyHelp_andContinuesInMathAndEnglish() {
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
        assertEquals(BubbleState.CORRECT_GLOW, duringHelp.bubbleStates[mathQ1.correctIndex])
        assertEquals(BubbleState.WRONG_WOBBLE, duringHelp.bubbleStates[mathWrongIdx])
        assertNotNull(duringHelp.learningHelp)
        assertEquals(mathQ1.correctIndex, duringHelp.learningHelp!!.correctOptionIndex)
        assertTrue(LearningHelpFormatter.isFriendlyMessage(duringHelp.learningHelp!!.friendlyMessage))
        assertNull("No harsh red center banner should block the glowing bubble", duringHelp.feedbackMessage)

        // Timer remains paused during the ~1.5s help
        advanceMainLooper(800L)
        assertEquals(timeBeforeWrong, viewModel.uiState.value.timerRemainingMs)
        assertEquals(BubbleState.CORRECT_GLOW, viewModel.uiState.value.bubbleStates[mathQ1.correctIndex])

        // After ~1.55s help completes, continues cleanly to the next question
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
        assertEquals(BubbleState.CORRECT_GLOW, duringEngHelp.bubbleStates[engQ1.correctIndex])
        assertNotNull(duringEngHelp.learningHelp)
        assertFalse(duringEngHelp.learningHelp!!.hintText.isNullOrBlank())

        advanceMainLooper(1700L)
        val afterEngHelp = viewModel.uiState.value
        assertEquals(GameScreenState.Playing, afterEngHelp.screen)
        assertNull(afterEngHelp.learningHelp)
        assertEquals(List(4) { BubbleState.DEFAULT }, afterEngHelp.bubbleStates)
    }

    @Test
    fun timerTimeout_losesOneLife_highlightsCorrectBubble_andContinuesUntilLastLife() {
        val context = appContext()
        GameProgressRepository(context).resetAllProgress()
        val viewModel = GameViewModel(context)

        viewModel.startMathLevel(MathLevel.BEGINNER)
        viewModel.onQuestionBubbleAppeared()
        viewModel.onCharacterSettled()

        // Let the 25s timer expire naturally (lives 3 -> 2)
        val firstQ = viewModel.uiState.value.currentQuestion!!
        advanceMainLooper(viewModel.uiState.value.timerTotalMs + 200L)

        val duringTimeoutHelp = viewModel.uiState.value
        assertEquals(GameScreenState.Playing, duringTimeoutHelp.screen)
        assertEquals(2, duringTimeoutHelp.lives)
        assertEquals(1, duringTimeoutHelp.mistakesThisRound)
        assertEquals(DiverAnimationState.WRONG_WOBBLE, duringTimeoutHelp.diverAnimation)
        assertEquals(BubbleState.CORRECT_GLOW, duringTimeoutHelp.bubbleStates[firstQ.correctIndex])
        assertNotNull(duringTimeoutHelp.learningHelp)
        assertEquals(firstQ.correctIndex, duringTimeoutHelp.learningHelp!!.correctOptionIndex)

        // Advance past ~1.55s help -> continues to next question with fresh timer ticking
        advanceMainLooper(1700L)
        val nextState = viewModel.uiState.value
        assertEquals(GameScreenState.Playing, nextState.screen)
        assertNull(nextState.learningHelp)
        assertEquals(2, nextState.lives)
        assertEquals(nextState.timerTotalMs, nextState.timerRemainingMs)

        // Question bubble appears and fresh timer starts ticking again
        viewModel.onQuestionBubbleAppeared()
        advanceMainLooper(400L)
        assertTrue(
            "Fresh timer must tick after continuing from timeout",
            viewModel.uiState.value.timerRemainingMs < viewModel.uiState.value.timerTotalMs
        )
    }

    @Test
    fun gameScreen_rendersGlowOnCorrectBubbleAndFriendlySpeechBubbleHint() {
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

        // Verify soft glow and teacher friendly help + hint are visible on screen
        composeRule.onNodeWithTag("correct_answer_glow", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("teacher_learning_help_text", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("teacher_learning_hint_text", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextContains(viewModel.uiState.value.learningHelp!!.hintText!!, substring = true)

        // Advance main looper + compose clock past 1.55s help -> glow clears and next question appears
        advanceMainLooper(1700L)
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()

        assertEquals(0, composeRule.onAllNodesWithTag("correct_answer_glow", useUnmergedTree = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("question_prompt_text", useUnmergedTree = true).assertIsDisplayed()
    }
}
