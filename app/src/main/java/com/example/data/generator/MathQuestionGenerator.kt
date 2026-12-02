package com.example.data.generator

import com.example.data.model.Difficulty
import com.example.data.model.MathLevel
import com.example.data.model.Question
import kotlin.random.Random

object MathQuestionGenerator {
    private const val MAX_HISTORY = 20
    private val recentHistory = ArrayDeque<String>(MAX_HISTORY)
    private val currentRoundSignatures = mutableSetOf<String>()
    private val hardTopicCountsInRound = mutableMapOf<String, Int>()
    private var lastHardTopicId: String? = null

    fun generateQuestion(
        level: MathLevel,
        roundInLevel: Int,
        questionIndexInRound: Int,
        random: Random = Random.Default
    ): Question {
        val clampedRound = roundInLevel.coerceIn(1, level.totalRounds)
        val clampedIdx = questionIndexInRound.coerceIn(0, 7)
        val tier = if (level == MathLevel.HARD) {
            MathQuestionHelpers.tierForHardQuestion(clampedIdx)
        } else {
            MathQuestionHelpers.tierForQuestion(clampedIdx)
        }

        if (level == MathLevel.HARD) {
            val allTopics = MathHardQuestions.topicsForRound(clampedRound)
            val eligibleTopics = allTopics.filter { (hardTopicCountsInRound[it] ?: 0) < 2 }
                .ifEmpty { allTopics }
            var fallbackPair: Pair<String, Question>? = null

            repeat(45) {
                val topic = eligibleTopics.random(random)
                val candidate = MathHardQuestions.generateForTopic(clampedRound, topic, tier, random)
                if (fallbackPair == null) fallbackPair = topic to candidate
                val sig = signatureOf(candidate)
                if (sig !in currentRoundSignatures && sig !in recentHistory) {
                    recordHardAcceptance(topic, sig)
                    return candidate
                }
            }

            repeat(20) {
                val topic = eligibleTopics.random(random)
                val candidate = MathHardQuestions.generateForTopic(clampedRound, topic, tier, random)
                val sig = signatureOf(candidate)
                if (sig !in currentRoundSignatures) {
                    recordHardAcceptance(topic, sig)
                    return candidate
                }
            }

            val (fallbackTopic, fallbackQ) = fallbackPair!!
            recordHardAcceptance(fallbackTopic, signatureOf(fallbackQ))
            return fallbackQ
        }

        var fallback: Question? = null
        repeat(45) {
            val candidate = when (level) {
                MathLevel.BEGINNER -> MathBeginnerQuestions.generate(clampedRound, tier, random)
                MathLevel.MEDIUM -> MathMediumQuestions.generate(clampedRound, tier, random)
                MathLevel.HARD -> error("Handled above")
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
                MathLevel.HARD -> error("Handled above")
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
        hardTopicCountsInRound.clear()
        lastHardTopicId = null
    }

    fun resetHistory() {
        currentRoundSignatures.clear()
        recentHistory.clear()
        hardTopicCountsInRound.clear()
        lastHardTopicId = null
    }

    internal fun getLastHardTopicId(): String? = lastHardTopicId

    internal fun getHardTopicCountsInRound(): Map<String, Int> = hardTopicCountsInRound.toMap()

    private fun recordHardAcceptance(topicId: String, signature: String) {
        hardTopicCountsInRound[topicId] = (hardTopicCountsInRound[topicId] ?: 0) + 1
        lastHardTopicId = topicId
        recordSignature(signature)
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
