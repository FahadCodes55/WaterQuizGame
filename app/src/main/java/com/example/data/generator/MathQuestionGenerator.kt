package com.example.data.generator

import com.example.data.model.Difficulty
import com.example.data.model.MathLevel
import com.example.data.model.Question
import kotlin.random.Random

object MathQuestionGenerator {
    private const val MAX_HISTORY = 20
    private val recentHistory = ArrayDeque<String>(MAX_HISTORY)
    private val currentRoundSignatures = mutableSetOf<String>()

    fun generateQuestion(
        level: MathLevel,
        roundInLevel: Int,
        questionIndexInRound: Int,
        random: Random = Random.Default
    ): Question {
        val clampedRound = roundInLevel.coerceIn(1, level.totalRounds)
        val tier = MathQuestionHelpers.tierForQuestion(questionIndexInRound.coerceIn(0, 7))

        var fallback: Question? = null
        repeat(45) {
            val candidate = when (level) {
                MathLevel.BEGINNER -> MathBeginnerQuestions.generate(clampedRound, tier, random)
                MathLevel.MEDIUM -> MathMediumQuestions.generate(clampedRound, tier, random)
                MathLevel.HARD -> MathHardQuestions.generate(clampedRound, tier, random)
            }
            if (fallback == null) fallback = candidate
            val sig = signatureOf(candidate)
            if (sig !in currentRoundSignatures && sig !in recentHistory) {
                recordSignature(sig)
                return candidate
            }
        }

        // If 20-history had collisions on constrained visual pools, still enforce no repeat inside the current round
        repeat(15) {
            val candidate = when (level) {
                MathLevel.BEGINNER -> MathBeginnerQuestions.generate(clampedRound, tier, random)
                MathLevel.MEDIUM -> MathMediumQuestions.generate(clampedRound, tier, random)
                MathLevel.HARD -> MathHardQuestions.generate(clampedRound, tier, random)
            }
            val sig = signatureOf(candidate)
            if (sig !in currentRoundSignatures) {
                recordSignature(sig)
                return candidate
            }
        }

        val chosen = fallback!!
        recordSignature(signatureOf(chosen))
        return chosen
    }

    /**
     * Convenience overload mapping legacy Difficulty to MathLevel round 1..totalRounds.
     */
    fun generateQuestion(difficulty: Difficulty): Question {
        val level = when (difficulty) {
            Difficulty.EASY -> MathLevel.BEGINNER
            Difficulty.MEDIUM -> MathLevel.MEDIUM
            Difficulty.HARD -> MathLevel.HARD
        }
        val round = Random.nextInt(1, level.totalRounds + 1)
        val qIdx = Random.nextInt(0, 8)
        return generateQuestion(level, round, qIdx)
    }

    fun resetRoundHistory() {
        currentRoundSignatures.clear()
    }

    fun resetHistory() {
        currentRoundSignatures.clear()
        recentHistory.clear()
    }

    private fun signatureOf(q: Question): String {
        return "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
    }

    private fun recordSignature(signature: String) {
        currentRoundSignatures.add(signature)
        if (recentHistory.size >= MAX_HISTORY) {
            recentHistory.removeFirst()
        }
        recentHistory.addLast(signature)
    }
}
