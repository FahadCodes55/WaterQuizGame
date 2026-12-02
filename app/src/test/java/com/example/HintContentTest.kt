package com.example

import com.example.data.generator.EnglishEasyQuestions
import com.example.data.generator.EnglishHardProgressionQuestions
import com.example.data.generator.EnglishHardQuestions
import com.example.data.generator.EnglishMediumProgressionQuestions
import com.example.data.generator.EnglishMediumQuestions
import com.example.data.generator.EnglishQuestionBank
import com.example.data.generator.MathHardQuestions
import com.example.data.generator.MathQuestionGenerator
import com.example.data.model.EnglishLevel
import com.example.data.model.MathLevel
import com.example.data.model.Question
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class HintContentTest {

    private fun extractTokens(text: String): Set<String> {
        val wordTokens = Regex("""[A-Za-z0-9]+(?:'[A-Za-z0-9]+)?""")
            .findAll(text.lowercase())
            .map { it.value }
            .toSet()
        val numericTokens = Regex("""-?\d+(?:\.\d+|/\d+)?%?""")
            .findAll(text.lowercase())
            .map { it.value }
            .toSet()
        return wordTokens + numericTokens
    }

    private val commonFunctionWords = setOf(
        "a", "an", "the", "is", "are", "am", "was", "were", "be",
        "in", "on", "at", "to", "of", "for", "with", "by", "from",
        "or", "and", "not", "no", "it", "my", "we", "he", "she", "they",
        "this", "that", "as", "if", "so", "do", "does", "did", "has", "have"
    )

    private fun collectClueViolations(sourceLabel: String, q: Question, out: MutableList<String>) {
        if (q.clue.isBlank()) {
            out.add("$sourceLabel missing clue for prompt '${q.prompt}'")
            return
        }
        if (q.clue.length > 100) {
            out.add("$sourceLabel clue too long (${q.clue.length} > 100): '${q.clue}' [prompt='${q.prompt}']")
        }

        val correct = q.options[q.correctIndex].trim()
        val promptLower = q.prompt.lowercase()
        val clueLower = q.clue.lowercase()
        val promptTokens = extractTokens(promptLower)
        val clueTokens = extractTokens(clueLower)
        val answerTokens = extractTokens(correct)

        val normalizedCorrect = correct.lowercase()
        val exactRegex = Regex("""(?<![a-z0-9])${Regex.escape(normalizedCorrect)}(?![a-z0-9])""")
        if (normalizedCorrect !in promptTokens && !exactRegex.containsMatchIn(promptLower)) {
            if (exactRegex.containsMatchIn(clueLower)) {
                out.add("$sourceLabel clue leaks exact answer '$correct': clue='${q.clue}' [prompt='${q.prompt}']")
            }
        }

        val singleWordAnswer = !correct.contains(' ')
        for (tok in answerTokens) {
            if (tok in promptTokens) continue
            val isNumeric = tok.any { it.isDigit() }
            if (singleWordAnswer || isNumeric || (tok.length >= 3 && tok !in commonFunctionWords)) {
                if (tok in clueTokens) {
                    out.add("$sourceLabel clue leaks answer token '$tok' from '$correct': clue='${q.clue}' [prompt='${q.prompt}']")
                }
            }
        }
    }

    @Test
    fun allMathQuestions_haveShortValidNonLeakingClues() {
        val random = Random(2026)
        val violations = mutableListOf<String>()

        for (level in MathLevel.entries) {
            for (round in 1..level.totalRounds) {
                MathQuestionGenerator.resetHistory()
                repeat(80) { attempt ->
                    val qIdx = attempt % 8
                    val q = MathQuestionGenerator.generateQuestion(
                        level = level,
                        roundInLevel = round,
                        questionIndexInRound = qIdx,
                        random = random
                    )
                    collectClueViolations("Math $level R$round Q$qIdx", q, violations)
                }
            }
        }

        for (round in 1..MathLevel.HARD.totalRounds) {
            for (topicId in MathHardQuestions.topicsForRound(round)) {
                for (tier in 0..2) {
                    repeat(15) { sample ->
                        val q = MathHardQuestions.generateForTopic(round, topicId, tier, random)
                        collectClueViolations("MathHard R$round $topicId T$tier #$sample", q, violations)
                    }
                }
            }
        }

        assertTrue(
            "Found ${violations.size} Math clue violations:\n${violations.distinct().take(40).joinToString("\n")}",
            violations.isEmpty()
        )
    }

    @Test
    fun allEnglishQuestions_haveShortValidNonLeakingClues() {
        val random = Random(2026)
        val violations = mutableListOf<String>()

        EnglishEasyQuestions.list.forEachIndexed { idx, q ->
            collectClueViolations("EnglishEasy #$idx", q, violations)
        }
        EnglishMediumQuestions.list.forEachIndexed { idx, q ->
            collectClueViolations("EnglishMediumStatic #$idx", q, violations)
        }
        EnglishHardQuestions.list.forEachIndexed { idx, q ->
            collectClueViolations("EnglishHardStatic #$idx", q, violations)
        }

        for (round in 1..EnglishLevel.MEDIUM.totalRounds) {
            EnglishMediumProgressionQuestions.candidatesFor(round).forEachIndexed { idx, (_, q) ->
                collectClueViolations("EnglishMedium R$round #$idx", q, violations)
            }
        }
        for (round in 1..EnglishLevel.HARD.totalRounds) {
            EnglishHardProgressionQuestions.candidatesFor(round).forEachIndexed { idx, (_, q) ->
                collectClueViolations("EnglishHard R$round #$idx", q, violations)
            }
        }

        for (round in 1..EnglishLevel.BEGINNER.totalRounds) {
            EnglishQuestionBank.resetHistory()
            repeat(120) { attempt ->
                val qIdx = attempt % 8
                val q = EnglishQuestionBank.generateQuestion(
                    level = EnglishLevel.BEGINNER,
                    roundInLevel = round,
                    questionIndexInRound = qIdx,
                    random = random
                )
                collectClueViolations("EnglishBeginner R$round Q$qIdx", q, violations)
            }
        }

        assertTrue(
            "Found ${violations.size} English clue violations:\n${violations.distinct().take(40).joinToString("\n")}",
            violations.isEmpty()
        )
    }
}
