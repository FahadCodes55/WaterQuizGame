package com.example

import com.example.data.generator.EnglishEasyQuestions
import com.example.data.generator.EnglishHardQuestions
import com.example.data.generator.EnglishMediumQuestions
import com.example.data.generator.EnglishQuestionBank
import com.example.data.generator.MathQuestionGenerator
import com.example.data.model.Difficulty
import com.example.data.model.DiverCatalog
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import com.example.data.model.ZoneCatalog
import com.example.ui.components.formatSpeechQuestionPrompt
import com.example.ui.screens.ParentCheckGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLogicTest {

    @Test
    fun englishQuestions_haveAtLeast60PerDifficulty() {
        assertTrue(
            "Easy questions count must be >= 60, was ${EnglishEasyQuestions.list.size}",
            EnglishEasyQuestions.list.size >= 60
        )
        assertTrue(
            "Medium questions count must be >= 60, was ${EnglishMediumQuestions.list.size}",
            EnglishMediumQuestions.list.size >= 60
        )
        assertTrue(
            "Hard questions count must be >= 60, was ${EnglishHardQuestions.list.size}",
            EnglishHardQuestions.list.size >= 60
        )
    }

    @Test
    fun englishEasyQuestions_allHavePictures() {
        for (q in EnglishEasyQuestions.list) {
            assertEquals("Easy English question '${q.prompt}' must be PICTURE_SINGLE", QuestionType.PICTURE_SINGLE, q.questionType)
            assertTrue("Easy English question '${q.prompt}' must have SingleEmoji visual", q.visual is QuestionVisual.SingleEmoji)
        }
    }

    @Test
    fun englishQuestions_allHaveValidOptionsAndDistinctAnswers() {
        val allLists = listOf(
            EnglishEasyQuestions.list,
            EnglishMediumQuestions.list,
            EnglishHardQuestions.list
        )

        for (list in allLists) {
            for (q in list) {
                assertEquals("Question '${q.prompt}' must have 4 options", 4, q.options.size)
                assertTrue("Question '${q.prompt}' correctIndex must be 0..3", q.correctIndex in 0..3)
                val distinctOptions = q.options.toSet()
                assertEquals("Options in '${q.prompt}' must all be unique", 4, distinctOptions.size)
            }
        }
    }

    @Test
    fun mathQuestionGenerator_produces60PlusDistinctValidQuestionsPerDifficulty() {
        for (diff in Difficulty.entries) {
            MathQuestionGenerator.resetHistory()
            val signatures = mutableSetOf<String>()
            var lastSignature: String? = null

            for (i in 0 until 250) {
                val q = MathQuestionGenerator.generateQuestion(diff)
                assertEquals("Math question must have 4 options", 4, q.options.size)
                assertTrue("Math correctIndex must be in 0..3", q.correctIndex in 0..3)
                val uniqueOptions = q.options.toSet()
                assertEquals("Math options must all be unique for '${q.prompt}'", 4, uniqueOptions.size)

                val signature = "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
                if (lastSignature != null) {
                    assertNotEquals("Consecutive Math questions must not repeat ($diff)", lastSignature, signature)
                }
                lastSignature = signature
                signatures.add(signature)

                // Verify visual accuracy matches answer
                val correctOption = q.options[q.correctIndex]
                when (val v = q.visual) {
                    is QuestionVisual.CountingGrid -> {
                        assertTrue("Counting grid count must be 1..20", v.count in 1..20)
                        assertEquals("Counting grid count must match answer", v.count, correctOption.toInt())
                    }
                    is QuestionVisual.VisualEquation -> {
                        val expected = if (v.operator == "+") v.leftCount + v.rightCount else v.leftCount - v.rightCount
                        assertEquals("Visual equation '${q.prompt}' must match answer", expected, correctOption.toInt())
                    }
                    is QuestionVisual.ComparisonGroups -> {
                        assertEquals("Comparison must show 4 groups", 4, v.groups.size)
                        assertEquals("Comparison groups must have 4 distinct counts", 4, v.groups.map { it.count }.toSet().size)
                        val expectedEmoji = if (q.prompt.contains("MORE")) {
                            v.groups.maxBy { it.count }.emoji
                        } else {
                            v.groups.minBy { it.count }.emoji
                        }
                        assertEquals("Comparison answer emoji must match count extremum", expectedEmoji, correctOption)
                    }
                    is QuestionVisual.PatternSequence -> {
                        assertEquals("Pattern must show 5 items before ?", 5, v.items.size)
                        assertTrue("Pattern answer must be non-blank", correctOption.isNotBlank())
                    }
                    else -> Unit
                }
            }

            assertTrue(
                "Math $diff should generate at least 60 distinct questions, generated ${signatures.size}",
                signatures.size >= 60
            )
        }
    }

    @Test
    fun englishQuestionBank_shufflesAndAvoidsConsecutiveRepeats() {
        for (diff in Difficulty.entries) {
            EnglishQuestionBank.resetHistory()
            var lastSignature: String? = null
            for (i in 0 until 75) {
                val q = EnglishQuestionBank.getQuestion(diff)
                assertEquals(4, q.options.size)
                assertTrue(q.correctIndex in 0..3)
                val signature = "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
                if (lastSignature != null) {
                    assertNotEquals("Consecutive English questions must not repeat ($diff)", lastSignature, signature)
                }
                lastSignature = signature
            }
        }
    }

    @Test
    fun speechPromptFormatting_neverLeavesOrphanWordOnFirstOrLastBreak() {
        val formattedShort = formatSpeechQuestionPrompt("What is this?")
        assertFalse("Short 3-word prompt should have no breakable spaces", formattedShort.contains(' '))

        val formattedTwo = formatSpeechQuestionPrompt("Count stars!")
        assertFalse("2-word prompt should use non-breaking space", formattedTwo.contains(' '))

        val formattedLong = formatSpeechQuestionPrompt("The sea turtle swam gracefully through water.")
        val breakSegments = formattedLong.split(' ')
        assertFalse("First segment before break must bind at least 2 words", breakSegments.first().indexOf('\u00A0') == -1)
        assertFalse("Last segment after break must bind at least 2 words", breakSegments.last().indexOf('\u00A0') == -1)
    }

    @Test
    fun zoneCatalog_mapsRoundsToNamedZonesAndEscalatesDifficultyOnRepeat() {
        assertEquals(5, ZoneCatalog.zones.size)
        assertEquals("Sunny Shallows", ZoneCatalog.zoneForRound(1).name)
        assertEquals("Coral Garden", ZoneCatalog.zoneForRound(2).name)
        assertEquals("Kelp Forest", ZoneCatalog.zoneForRound(3).name)
        assertEquals("Sunken Ship", ZoneCatalog.zoneForRound(4).name)
        assertEquals("Treasure Cave", ZoneCatalog.zoneForRound(5).name)
        assertEquals("Sunny Shallows", ZoneCatalog.zoneForRound(6).name)
        assertEquals(1, ZoneCatalog.zoneNumberForRound(6))
        assertEquals("Treasure Cave", ZoneCatalog.zoneForRound(15).name)
        assertEquals(5, ZoneCatalog.zoneNumberForRound(15))

        assertEquals(R.raw.zone1, ZoneCatalog.zoneForRound(1).videoRes)
        assertEquals(R.raw.zone2, ZoneCatalog.zoneForRound(2).videoRes)
        assertEquals(R.raw.zone3, ZoneCatalog.zoneForRound(3).videoRes)
        assertEquals(R.raw.zone4, ZoneCatalog.zoneForRound(4).videoRes)
        assertEquals(R.raw.zone5, ZoneCatalog.zoneForRound(5).videoRes)

        assertEquals(Difficulty.EASY, ZoneCatalog.effectiveDifficulty(Difficulty.EASY, 1))
        assertEquals(Difficulty.EASY, ZoneCatalog.effectiveDifficulty(Difficulty.EASY, 5))
        assertEquals(Difficulty.MEDIUM, ZoneCatalog.effectiveDifficulty(Difficulty.EASY, 6))
        assertEquals(Difficulty.HARD, ZoneCatalog.effectiveDifficulty(Difficulty.MEDIUM, 6))
        assertEquals(Difficulty.HARD, ZoneCatalog.effectiveDifficulty(Difficulty.EASY, 11))
    }

    @Test
    fun diverCatalog_definesOllieMarinaKaiWithExpectedUnlockThresholds() {
        assertEquals(3, DiverCatalog.characters.size)
        assertEquals("Ollie", DiverCatalog.OLLIE.name)
        assertEquals(0, DiverCatalog.OLLIE.unlockStars)
        assertEquals("Marina", DiverCatalog.MARINA.name)
        assertEquals(10, DiverCatalog.MARINA.unlockStars)
        assertEquals("Kai", DiverCatalog.KAI.name)
        assertEquals(25, DiverCatalog.KAI.unlockStars)

        assertEquals(DiverCatalog.MARINA, DiverCatalog.byId("marina"))
        assertEquals(DiverCatalog.KAI, DiverCatalog.byId("kai"))
        assertEquals(DiverCatalog.OLLIE, DiverCatalog.byId("unknown_id"))
    }

    @Test
    fun parentCheckGenerator_producesValidPromptAnd4UniqueOptionsIncludingAnswer() {
        repeat(40) {
            val challenge = ParentCheckGenerator.generate()
            assertTrue(challenge.prompt.startsWith("Ask a grown-up:"))
            assertEquals(4, challenge.options.size)
            assertEquals(4, challenge.options.toSet().size)
            assertTrue(challenge.options.all { it > 0 })
            assertTrue(challenge.correctAnswer in challenge.options)
        }
    }
}
