package com.example

import com.example.data.generator.EnglishBeginnerQuestions
import com.example.data.generator.EnglishHardProgressionQuestions
import com.example.data.generator.EnglishMediumProgressionQuestions
import com.example.data.generator.EnglishQuestionBank
import com.example.data.model.EnglishLevel
import com.example.data.model.EnglishProgressionCatalog
import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EnglishProgressionTest {

    @Test
    fun beginnerAll6Rounds_generate250PlusValidQuestionsWithAtLeast30DistinctPerRound() {
        val random = Random(12345)
        for (round in 1..EnglishLevel.BEGINNER.totalRounds) {
            EnglishQuestionBank.resetHistory()
            val signatures = mutableSetOf<String>()

            for (i in 0 until 260) {
                val qIdx = i % 8
                val q = EnglishQuestionBank.generateQuestion(
                    level = EnglishLevel.BEGINNER,
                    roundInLevel = round,
                    questionIndexInRound = qIdx,
                    random = random
                )

                assertTrue("Prompt must not be blank (Beginner R$round)", q.prompt.isNotBlank())
                assertEquals("Must have 4 options (Beginner R$round: '${q.prompt}')", 4, q.options.size)
                assertTrue("correctIndex must be 0..3 (Beginner R$round)", q.correctIndex in 0..3)
                assertTrue("All options must be non-blank (Beginner R$round)", q.options.all { it.isNotBlank() })

                val correct = q.options[q.correctIndex]
                val wrongs = q.options.filterIndexed { idx, _ -> idx != q.correctIndex }
                assertFalse(
                    "Correct answer '$correct' must not repeat in wrong options (${q.options})",
                    correct in wrongs
                )
                assertEquals(
                    "All 4 options must be distinct in '${q.prompt}' -> ${q.options}",
                    4,
                    q.options.toSet().size
                )

                // Emoji / visual checks for visual question types
                when (q.questionType) {
                    QuestionType.PICTURE_SINGLE -> {
                        val v = q.visual as? QuestionVisual.SingleEmoji
                        assertNotNull("PICTURE_SINGLE must have SingleEmoji visual ('${q.prompt}')", v)
                        assertTrue("SingleEmoji must not be blank", v!!.emoji.isNotBlank())
                    }
                    QuestionType.COUNTING_GRID -> {
                        val v = q.visual as? QuestionVisual.CountingGrid
                        assertNotNull("COUNTING_GRID must have CountingGrid visual", v)
                        assertTrue("CountingGrid count must be 1..20", v!!.count in 1..20)
                    }
                    QuestionType.ORDINAL_ROW -> {
                        val v = q.visual as? QuestionVisual.OrdinalRow
                        assertNotNull("ORDINAL_ROW must have OrdinalRow visual", v)
                        assertTrue("OrdinalRow must have 10 emojis", v!!.emojis.size == 10)
                    }
                    QuestionType.COLOR_CIRCLE -> {
                        val v = q.visual as? QuestionVisual.ColorCircle
                        assertNotNull("COLOR_CIRCLE must have ColorCircle visual", v)
                        assertEquals(v!!.colorName, correct)
                    }
                    QuestionType.SPATIAL_RELATION -> {
                        val v = q.visual as? QuestionVisual.SpatialRelation
                        assertNotNull("SPATIAL_RELATION must have SpatialRelation visual", v)
                        assertTrue(v!!.subjectEmoji.isNotBlank() && v.anchorEmoji.isNotBlank())
                        assertEquals(v.relation, correct)
                    }
                    else -> Unit
                }

                // Validate a/an usage in correct answers for a/an questions
                if (q.prompt == "Pick the right one:") {
                    val parts = correct.split(" ")
                    assertEquals(2, parts.size)
                    val article = parts[0]
                    val noun = parts[1]
                    val startsWithVowelSound = noun.first().lowercaseChar() in listOf('a', 'e', 'i', 'o', 'u')
                    if (startsWithVowelSound) {
                        assertEquals("Expected 'an' before '$noun'", "an", article)
                    } else {
                        assertEquals("Expected 'a' before '$noun'", "a", article)
                    }
                }
                if (q.prompt == "Which needs 'an'?") {
                    assertTrue(
                        "Expected vowel-starting word for 'an', got '$correct'",
                        correct.first().lowercaseChar() in listOf('a', 'e', 'i', 'o', 'u')
                    )
                }
                if (q.prompt == "Which needs 'a'?") {
                    assertFalse(
                        "Expected consonant-starting word for 'a', got '$correct'",
                        correct.first().lowercaseChar() in listOf('a', 'e', 'i', 'o', 'u')
                    )
                }

                signatures.add("${q.prompt}|${q.visual}|$correct")
            }

            assertTrue(
                "Beginner R$round must have >= 30 distinct questions, got ${signatures.size}",
                signatures.size >= 30
            )
        }
    }

    @Test
    fun all15EnglishRounds_haveNoRepeatsInside8QuestionRound() {
        val random = Random(77)
        for (level in EnglishLevel.entries) {
            for (round in 1..level.totalRounds) {
                EnglishQuestionBank.resetHistory()
                val seen = mutableSetOf<String>()
                for (qIdx in 0 until 8) {
                    val q = EnglishQuestionBank.generateQuestion(level, round, qIdx, random)
                    assertEquals(4, q.options.size)
                    assertEquals(4, q.options.toSet().size)
                    assertTrue(q.correctIndex in 0..3)
                    val sig = "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
                    assertTrue("Duplicate in $level R$round Q$qIdx: $sig", seen.add(sig))
                }
            }
        }
    }

    @Test
    fun beginnerRound6_q6ToQ8_drawsMixedReviewFromRounds1To5() {
        val random = Random(55)
        val round6CorePrompts = EnglishBeginnerQuestions.candidatesFor(6, 0, random)
            .map { it.second.prompt }
            .toSet()

        // Ensure Q6..8 (indices 5..7) generates questions from Rounds 1..5 rather than Round 6's core-only topics
        for (qIdx in 5..7) {
            val reviewCandidates = EnglishBeginnerQuestions.candidatesFor(6, qIdx, random)
            assertTrue("R6 review Q${qIdx + 1} must have candidates", reviewCandidates.isNotEmpty())
            val hasNonCoreReview = reviewCandidates.any { it.second.prompt !in round6CorePrompts }
            assertTrue("R6 Q${qIdx + 1} must review Rounds 1-5", hasNonCoreReview)
        }
    }

    @Test
    fun englishProgressionCatalog_timersAndLevelsMatchSpec() {
        assertEquals(6, EnglishLevel.BEGINNER.totalRounds)
        assertEquals(5, EnglishLevel.MEDIUM.totalRounds)
        assertEquals(4, EnglishLevel.HARD.totalRounds)

        // Beginner timers: 30s in round 1 shortening to 25s in round 6
        assertEquals(30, EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.BEGINNER, 1))
        assertEquals(29, EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.BEGINNER, 2))
        assertEquals(28, EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.BEGINNER, 3))
        assertEquals(27, EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.BEGINNER, 4))
        assertEquals(26, EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.BEGINNER, 5))
        assertEquals(25, EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.BEGINNER, 6))

        val globals = buildList {
            for (lvl in EnglishLevel.entries) {
                for (r in 1..lvl.totalRounds) {
                    add(EnglishProgressionCatalog.globalRoundFor(lvl, r))
                }
            }
        }
        assertEquals((1..15).toList(), globals)

        assertEquals(EnglishLevel.MEDIUM, EnglishProgressionCatalog.nextLevelAfter(EnglishLevel.BEGINNER))
        assertEquals(EnglishLevel.HARD, EnglishProgressionCatalog.nextLevelAfter(EnglishLevel.MEDIUM))
        assertNull(EnglishProgressionCatalog.nextLevelAfter(EnglishLevel.HARD))
    }

    @Test
    fun mediumAll5Rounds_have40PlusQuestionsAndGenerate220RoundsValidly() {
        val random = Random(98765)
        for (round in 1..EnglishLevel.MEDIUM.totalRounds) {
            val bank = EnglishMediumProgressionQuestions.candidatesFor(round)
            assertTrue(
                "Medium R$round must have >= 40 questions in bank, got ${bank.size}",
                bank.size >= 40
            )
            val distinctBankTypes = bank.map { it.second.questionType }.toSet()
            assertTrue(
                "Medium R$round must mix >= 4 question types, got $distinctBankTypes",
                distinctBankTypes.size >= 4
            )

            // Verify every bank item individually
            for ((_, q) in bank) {
                assertTrue("Bank prompt must not be blank (Medium R$round)", q.prompt.isNotBlank())
                assertEquals("Must have 4 options (Medium R$round: '${q.prompt}')", 4, q.options.size)
                assertEquals(
                    "All 4 options must be distinct in '${q.prompt}' -> ${q.options}",
                    4,
                    q.options.toSet().size
                )
                assertTrue("All options must be non-blank (Medium R$round)", q.options.all { it.isNotBlank() })
                if (q.questionType == QuestionType.MINI_READING) {
                    val wordCount = q.prompt.trim().split(Regex("\\s+")).size
                    assertTrue(
                        "Mini reading must be <= 25 words (got $wordCount): '${q.prompt}'",
                        wordCount <= 25
                    )
                    assertTrue(
                        "Mini reading must separate passage and question with newline: '${q.prompt}'",
                        q.prompt.contains("\n")
                    )
                }
            }

            // Generate 220 complete 8-question rounds
            EnglishQuestionBank.resetHistory()
            val seenAcrossRounds = mutableSetOf<String>()
            for (rIdx in 0 until 220) {
                EnglishQuestionBank.resetRoundHistory()
                val seenInRound = mutableSetOf<String>()
                for (qIdx in 0 until 8) {
                    val q = EnglishQuestionBank.generateQuestion(
                        level = EnglishLevel.MEDIUM,
                        roundInLevel = round,
                        questionIndexInRound = qIdx,
                        random = random
                    )
                    assertTrue("Prompt non-blank", q.prompt.isNotBlank())
                    assertEquals(4, q.options.size)
                    assertEquals(4, q.options.toSet().size)
                    assertTrue(q.correctIndex in 0..3)
                    assertTrue(q.options.all { it.isNotBlank() })

                    when (q.questionType) {
                        QuestionType.PICTURE_SINGLE -> {
                            val v = q.visual as? QuestionVisual.SingleEmoji
                            assertNotNull("Medium PICTURE_SINGLE must have SingleEmoji", v)
                            assertTrue(v!!.emoji.isNotBlank())
                        }
                        QuestionType.WEATHER_NATURE_ICON -> {
                            val v = q.visual as? QuestionVisual.WeatherNatureIcon
                            assertNotNull("Medium WEATHER_NATURE_ICON must have WeatherNatureIcon", v)
                            assertTrue(v!!.kind.isNotBlank())
                        }
                        QuestionType.DIRECTION_MAP -> {
                            val v = q.visual as? QuestionVisual.DirectionMap
                            assertNotNull("Medium DIRECTION_MAP must have DirectionMap", v)
                            assertTrue(v!!.cols >= 2 && v.rows >= 2)
                        }
                        QuestionType.OPPOSITE_OR_COMPARE -> {
                            val sizeVis = q.visual as? QuestionVisual.SizeComparison
                            if (sizeVis != null) {
                                assertTrue(sizeVis.items.size >= 2)
                            }
                        }
                        else -> Unit
                    }

                    val sig = "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
                    assertTrue("No repeat inside Medium R$round round #$rIdx Q$qIdx: $sig", seenInRound.add(sig))
                    seenAcrossRounds.add(sig)
                }
            }
            assertTrue(
                "Medium R$round should exercise >= 40 distinct questions over 220 rounds (got ${seenAcrossRounds.size})",
                seenAcrossRounds.size >= 40
            )
        }
    }

    @Test
    fun mediumRounds_doNotRepeatWithin20QuestionSessionHistory() {
        val random = Random(4242)
        for (round in 1..EnglishLevel.MEDIUM.totalRounds) {
            EnglishQuestionBank.resetHistory()
            val window20 = mutableSetOf<String>()
            for (i in 0 until 20) {
                if (i % 8 == 0) {
                    EnglishQuestionBank.resetRoundHistory()
                }
                val q = EnglishQuestionBank.generateQuestion(
                    level = EnglishLevel.MEDIUM,
                    roundInLevel = round,
                    questionIndexInRound = i % 8,
                    random = random
                )
                val sig = "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
                assertTrue("Repeated within 20-question history in Medium R$round at step $i: $sig", window20.add(sig))
            }
            assertEquals(20, window20.size)
        }
    }

    @Test
    fun mediumTimers_areShorterThanBeginnerForWords_andPlus5ForReading() {
        val wordQ = Question("Ollie ___ swimming.", listOf("enjoys", "enjoy", "a", "b"), 0, questionType = QuestionType.FILL_BLANK)
        val readingQ = Question("A short story.\nWhat is it?", listOf("story", "song", "game", "map"), 0, questionType = QuestionType.MINI_READING)

        for (round in 1..EnglishLevel.MEDIUM.totalRounds) {
            val mediumBase = EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.MEDIUM, round)
            val beginnerBase = EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.BEGINNER, round)
            assertTrue("Medium base timer ($mediumBase) must be shorter than Beginner ($beginnerBase)", mediumBase < beginnerBase)

            assertEquals(mediumBase, EnglishProgressionCatalog.timerSecondsForQuestion(EnglishLevel.MEDIUM, round, wordQ))
            assertEquals(mediumBase + 5, EnglishProgressionCatalog.timerSecondsForQuestion(EnglishLevel.MEDIUM, round, readingQ))
        }

        // Beginner timers remain completely unchanged
        assertEquals(30, EnglishProgressionCatalog.timerSecondsForQuestion(EnglishLevel.BEGINNER, 1, wordQ))
        assertEquals(30, EnglishProgressionCatalog.timerSecondsForQuestion(EnglishLevel.BEGINNER, 1, readingQ))
    }

    @Test
    fun hardAll4Rounds_have40PlusQuestionsAndGenerate220RoundsWithRampTypeMixAndNoTripleRun() {
        val random = Random(202611)
        for (round in 1..EnglishLevel.HARD.totalRounds) {
            val bank = EnglishHardProgressionQuestions.candidatesFor(round)
            assertTrue(
                "Hard R$round must have >= 40 questions in bank, got ${bank.size}",
                bank.size >= 40
            )
            val tierBySig = bank.associate { (tier, q) ->
                "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}" to tier
            }
            val distinctBankTypes = bank.map { it.second.questionType }.toSet()
            assertTrue(
                "Hard R$round bank must mix >= 5 question types, got $distinctBankTypes",
                distinctBankTypes.size >= 5
            )

            // Validate every bank item individually
            for ((tier, q) in bank) {
                assertTrue("Tier must be 0..2", tier in 0..2)
                assertTrue("Hard R$round prompt must not be blank", q.prompt.isNotBlank())
                assertEquals("Must have 4 options (Hard R$round: '${q.prompt}')", 4, q.options.size)
                assertEquals(
                    "All 4 options must be distinct in '${q.prompt}' -> ${q.options}",
                    4,
                    q.options.toSet().size
                )
                assertTrue("All options must be non-blank (Hard R$round)", q.options.all { it.isNotBlank() })
                if (q.questionType == QuestionType.MINI_READING) {
                    val wordCount = q.prompt.trim().split(Regex("\\s+")).size
                    assertTrue(
                        "Hard mini reading must be <= 40 words (got $wordCount): '${q.prompt}'",
                        wordCount <= 40
                    )
                    assertTrue(
                        "Hard mini reading must separate passage and question with newline: '${q.prompt}'",
                        q.prompt.contains("\n")
                    )
                }
            }

            // Generate 220 complete 8-question rounds
            EnglishQuestionBank.resetHistory()
            val seenAcrossRounds = mutableSetOf<String>()
            for (rIdx in 0 until 220) {
                EnglishQuestionBank.resetRoundHistory()
                val seenInRound = mutableSetOf<String>()
                val roundTypes = mutableListOf<QuestionType>()

                for (qIdx in 0 until 8) {
                    val q = EnglishQuestionBank.generateQuestion(
                        level = EnglishLevel.HARD,
                        roundInLevel = round,
                        questionIndexInRound = qIdx,
                        random = random
                    )
                    assertTrue("Prompt non-blank", q.prompt.isNotBlank())
                    assertEquals(4, q.options.size)
                    assertEquals(4, q.options.toSet().size)
                    assertTrue(q.correctIndex in 0..3)
                    assertTrue(q.options.all { it.isNotBlank() })

                    when (q.questionType) {
                        QuestionType.PICTURE_SINGLE -> {
                            val v = q.visual as? QuestionVisual.SingleEmoji
                            assertNotNull("Hard PICTURE_SINGLE must have SingleEmoji", v)
                            assertTrue(v!!.emoji.isNotBlank())
                        }
                        QuestionType.WEATHER_NATURE_ICON -> {
                            val v = q.visual as? QuestionVisual.WeatherNatureIcon
                            assertNotNull("Hard WEATHER_NATURE_ICON must have WeatherNatureIcon", v)
                            assertTrue(v!!.kind.isNotBlank())
                        }
                        else -> Unit
                    }

                    val sig = "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
                    assertTrue("No repeat inside Hard R$round round #$rIdx Q$qIdx: $sig", seenInRound.add(sig))
                    seenAcrossRounds.add(sig)

                    val expectedTier = when (qIdx) {
                        in 0..1 -> 0
                        in 2..4 -> 1
                        else -> 2
                    }
                    assertEquals(
                        "Difficulty ramp broken at Hard R$round round #$rIdx Q$qIdx ('${q.prompt}')",
                        expectedTier,
                        tierBySig[sig]
                    )

                    roundTypes.add(q.questionType)
                    if (roundTypes.size >= 3) {
                        val n = roundTypes.size
                        assertFalse(
                            "More than 2 same QuestionType in a row at Hard R$round round #$rIdx: $roundTypes",
                            roundTypes[n - 1] == roundTypes[n - 2] && roundTypes[n - 1] == roundTypes[n - 3]
                        )
                    }
                }

                assertTrue(
                    "Hard R$round round #$rIdx must use >= 5 question types, got ${roundTypes.toSet()}",
                    roundTypes.toSet().size >= 5
                )
            }
            assertTrue(
                "Hard R$round should exercise >= 40 distinct questions over 220 rounds (got ${seenAcrossRounds.size})",
                seenAcrossRounds.size >= 40
            )
        }
    }

    @Test
    fun hardSameRoundStarted50TimesWithFreshSeeds_isNotIdentical() {
        for (round in 1..EnglishLevel.HARD.totalRounds) {
            val sets = mutableSetOf<List<String>>()
            for (attempt in 0 until 50) {
                EnglishQuestionBank.resetHistory()
                val attemptSignatures = (0 until 8).map { qIdx ->
                    val q = EnglishQuestionBank.generateQuestion(
                        level = EnglishLevel.HARD,
                        roundInLevel = round,
                        questionIndexInRound = qIdx,
                        random = Random.Default
                    )
                    "${q.prompt}|${q.options[q.correctIndex]}"
                }
                sets.add(attemptSignatures)
            }
            assertTrue(
                "Starting Hard R$round 50 times should produce varied question sets (got ${sets.size} distinct sets)",
                sets.size >= 20
            )
        }
    }

    @Test
    fun hardRounds_doNotRepeatWithin20QuestionSessionHistory() {
        val random = Random(7373)
        for (round in 1..EnglishLevel.HARD.totalRounds) {
            EnglishQuestionBank.resetHistory()
            val window20 = mutableSetOf<String>()
            for (i in 0 until 20) {
                if (i % 8 == 0) {
                    EnglishQuestionBank.resetRoundHistory()
                }
                val q = EnglishQuestionBank.generateQuestion(
                    level = EnglishLevel.HARD,
                    roundInLevel = round,
                    questionIndexInRound = i % 8,
                    random = random
                )
                val sig = "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
                assertTrue("Repeated within 20-question history in Hard R$round at step $i: $sig", window20.add(sig))
            }
            assertEquals(20, window20.size)
        }
    }

    @Test
    fun hardTimers_areShorterThanMediumForWords_andPlus8ForReading() {
        val wordQ = Question("If it rains, we ___ inside.", listOf("will stay", "stayed", "a", "b"), 0, questionType = QuestionType.FILL_BLANK)
        val readingQ = Question("Line one. Line two. Line three.\nWhy?", listOf("yes", "no", "a", "b"), 0, questionType = QuestionType.MINI_READING)

        val minMediumBase = (1..EnglishLevel.MEDIUM.totalRounds).minOf {
            EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.MEDIUM, it)
        }
        val maxMediumBase = (1..EnglishLevel.MEDIUM.totalRounds).maxOf {
            EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.MEDIUM, it)
        }

        for (round in 1..EnglishLevel.HARD.totalRounds) {
            val hardBase = EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.HARD, round)
            val mediumSameIndex = EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.MEDIUM, round)
            assertTrue(
                "Hard base timer ($hardBase) in R$round must be shorter than Medium R$round ($mediumSameIndex)",
                hardBase < mediumSameIndex
            )
            assertEquals(hardBase, EnglishProgressionCatalog.timerSecondsForQuestion(EnglishLevel.HARD, round, wordQ))
            assertEquals(hardBase + 8, EnglishProgressionCatalog.timerSecondsForQuestion(EnglishLevel.HARD, round, readingQ))
        }
        assertTrue(EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.HARD, 1) < maxMediumBase)
        assertTrue(EnglishProgressionCatalog.timerSecondsFor(EnglishLevel.HARD, EnglishLevel.HARD.totalRounds) < minMediumBase)
    }
}
