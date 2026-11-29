package com.example.data.generator

import com.example.data.model.Difficulty
import com.example.data.model.EnglishLevel
import com.example.data.model.Question
import kotlin.random.Random

object EnglishQuestionBank {
    private const val RECENT_HISTORY_LIMIT = 20

    private var lastSignature: String? = null
    private val usedIndices = mutableMapOf<Difficulty, MutableSet<Int>>()
    private val roundUsedSignatures = mutableSetOf<String>()
    private val recentHistory = ArrayDeque<String>(RECENT_HISTORY_LIMIT + 1)

    fun generateQuestion(
        level: EnglishLevel,
        roundInLevel: Int,
        questionIndexInRound: Int,
        random: Random = Random.Default
    ): Question {
        return when (level) {
            EnglishLevel.BEGINNER -> generateBeginnerQuestion(roundInLevel, questionIndexInRound, random)
            EnglishLevel.MEDIUM -> generateMediumQuestion(roundInLevel, questionIndexInRound, random)
            EnglishLevel.HARD -> generateSlicedPoolQuestion(
                pool = EnglishHardQuestions.list,
                roundInLevel = roundInLevel,
                totalRounds = EnglishLevel.HARD.totalRounds,
                random = random
            )
        }
    }

    private fun generateBeginnerQuestion(
        roundInLevel: Int,
        questionIndexInRound: Int,
        random: Random
    ): Question {
        val tier = EnglishBeginnerQuestions.tierForQuestionIndex(questionIndexInRound)
        val allCandidates = EnglishBeginnerQuestions.candidatesFor(roundInLevel, questionIndexInRound, random)
        return pickTieredQuestion(allCandidates, tier, random)
    }

    private fun generateMediumQuestion(
        roundInLevel: Int,
        questionIndexInRound: Int,
        random: Random
    ): Question {
        val tier = EnglishMediumProgressionQuestions.tierForQuestionIndex(questionIndexInRound)
        val allCandidates = EnglishMediumProgressionQuestions.candidatesFor(roundInLevel)
        return pickTieredQuestion(allCandidates, tier, random)
    }

    private fun pickTieredQuestion(
        allCandidates: List<Pair<Int, Question>>,
        tier: Int,
        random: Random
    ): Question {
        val tierCandidates = allCandidates.filter { it.first == tier }.map { it.second }
            .ifEmpty { allCandidates.map { it.second } }

        val freshTier = tierCandidates.filter { q ->
            val sig = signatureOf(q)
            sig !in roundUsedSignatures && sig !in recentHistory
        }
        val chosen = when {
            freshTier.isNotEmpty() -> freshTier[random.nextInt(freshTier.size)]
            else -> {
                val freshAll = allCandidates.map { it.second }.filter { q ->
                    val sig = signatureOf(q)
                    sig !in roundUsedSignatures && sig !in recentHistory
                }
                when {
                    freshAll.isNotEmpty() -> freshAll[random.nextInt(freshAll.size)]
                    else -> {
                        val notInRound = tierCandidates.filter { signatureOf(it) !in roundUsedSignatures }
                        if (notInRound.isNotEmpty()) notInRound[random.nextInt(notInRound.size)]
                        else tierCandidates[random.nextInt(tierCandidates.size)]
                    }
                }
            }
        }

        recordSignature(signatureOf(chosen))
        return shuffleOptions(chosen, random)
    }

    private fun generateSlicedPoolQuestion(
        pool: List<Question>,
        roundInLevel: Int,
        totalRounds: Int,
        random: Random
    ): Question {
        val safeRound = roundInLevel.coerceIn(1, totalRounds)
        val sliceSize = (pool.size / totalRounds).coerceAtLeast(8)
        val start = ((safeRound - 1) * sliceSize).coerceAtMost((pool.size - 8).coerceAtLeast(0))
        val end = if (safeRound == totalRounds) pool.size else (start + sliceSize).coerceAtMost(pool.size)
        val slice = pool.subList(start, end)

        val fresh = slice.filter { q ->
            val sig = signatureOf(q)
            sig !in roundUsedSignatures && sig !in recentHistory
        }
        val chosen = when {
            fresh.isNotEmpty() -> fresh[random.nextInt(fresh.size)]
            else -> {
                val notInRound = slice.filter {
                    val sig = signatureOf(it)
                    sig !in roundUsedSignatures && sig != lastSignature
                }
                when {
                    notInRound.isNotEmpty() -> notInRound[random.nextInt(notInRound.size)]
                    else -> {
                        val fallback = slice.filter { signatureOf(it) !in roundUsedSignatures }
                        if (fallback.isNotEmpty()) fallback[random.nextInt(fallback.size)]
                        else slice[random.nextInt(slice.size)]
                    }
                }
            }
        }

        recordSignature(signatureOf(chosen))
        return shuffleOptions(chosen, random)
    }

    fun getQuestion(difficulty: Difficulty): Question {
        val pool = when (difficulty) {
            Difficulty.EASY -> EnglishEasyQuestions.list
            Difficulty.MEDIUM -> EnglishMediumQuestions.list
            Difficulty.HARD -> EnglishHardQuestions.list
        }

        val used = usedIndices.getOrPut(difficulty) { mutableSetOf() }
        if (used.size >= pool.size) {
            used.clear()
        }

        val available = pool.indices.filter { it !in used }
        var chosenIndex = available.random()
        var chosenQuestion = pool[chosenIndex]

        // Never repeat the exact same question twice in a row
        if (signatureOf(chosenQuestion) == lastSignature && available.size > 1) {
            val altAvailable = available.filter { signatureOf(pool[it]) != lastSignature }
            if (altAvailable.isNotEmpty()) {
                chosenIndex = altAvailable.random()
                chosenQuestion = pool[chosenIndex]
            }
        }

        used.add(chosenIndex)
        lastSignature = signatureOf(chosenQuestion)

        return shuffleOptions(chosenQuestion, Random.Default)
    }

    private fun shuffleOptions(question: Question, random: Random): Question {
        val correctValue = question.options[question.correctIndex]
        val shuffledOptions = question.options.shuffled(random)
        val newCorrectIndex = shuffledOptions.indexOf(correctValue)
        return question.copy(
            options = shuffledOptions,
            correctIndex = newCorrectIndex
        )
    }

    private fun signatureOf(q: Question): String =
        "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"

    private fun recordSignature(sig: String) {
        lastSignature = sig
        roundUsedSignatures.add(sig)
        recentHistory.addLast(sig)
        while (recentHistory.size > RECENT_HISTORY_LIMIT) {
            recentHistory.removeFirst()
        }
    }

    fun resetRoundHistory() {
        roundUsedSignatures.clear()
    }

    fun resetHistory() {
        usedIndices.clear()
        roundUsedSignatures.clear()
        recentHistory.clear()
        lastSignature = null
    }
}
