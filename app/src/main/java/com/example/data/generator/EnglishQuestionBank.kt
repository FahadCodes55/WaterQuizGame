package com.example.data.generator

import com.example.data.model.Difficulty
import com.example.data.model.EnglishLevel
import com.example.data.model.Question
import com.example.data.model.QuestionType
import kotlin.random.Random

object EnglishQuestionBank {
    private const val RECENT_HISTORY_LIMIT = 20

    private var lastSignature: String? = null
    private val usedIndices = mutableMapOf<Difficulty, MutableSet<Int>>()
    private val roundUsedSignatures = mutableSetOf<String>()
    private val roundTypeHistory = mutableListOf<QuestionType>()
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
            EnglishLevel.HARD -> generateHardQuestion(roundInLevel, questionIndexInRound, random)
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

    private fun generateHardQuestion(
        roundInLevel: Int,
        questionIndexInRound: Int,
        random: Random
    ): Question {
        val tier = EnglishHardProgressionQuestions.tierForQuestionIndex(questionIndexInRound)
        val allCandidates = EnglishHardProgressionQuestions.candidatesFor(roundInLevel)
        return pickHardTieredQuestion(allCandidates, tier, random)
    }

    private fun pickHardTieredQuestion(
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
        val basePool = when {
            freshTier.isNotEmpty() -> freshTier
            else -> {
                val notInRoundTier = tierCandidates.filter { signatureOf(it) !in roundUsedSignatures }
                if (notInRoundTier.isNotEmpty()) notInRoundTier else tierCandidates
            }
        }

        val noThreeInRow = basePool.filterNot { wouldCreateThreeInARow(it.questionType) }
            .ifEmpty { basePool }

        val distinctTypesUsed = roundTypeHistory.toSet()
        val remainingSlots = (8 - roundTypeHistory.size).coerceAtLeast(1)
        val neededNewTypes = (5 - distinctTypesUsed.size).coerceAtLeast(0)
        val finalPool = if (neededNewTypes > 0 && neededNewTypes >= remainingSlots) {
            val unseenTypePool = noThreeInRow.filter { it.questionType !in distinctTypesUsed }
            if (unseenTypePool.isNotEmpty()) unseenTypePool else noThreeInRow
        } else {
            noThreeInRow
        }

        val chosen = finalPool[random.nextInt(finalPool.size)]
        recordSignature(signatureOf(chosen), chosen.questionType)
        return shuffleOptions(chosen, random)
    }

    private fun wouldCreateThreeInARow(type: QuestionType): Boolean {
        val size = roundTypeHistory.size
        return size >= 2 &&
            roundTypeHistory[size - 1] == type &&
            roundTypeHistory[size - 2] == type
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

        recordSignature(signatureOf(chosen), chosen.questionType)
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

    private fun recordSignature(sig: String, type: QuestionType) {
        lastSignature = sig
        roundUsedSignatures.add(sig)
        roundTypeHistory.add(type)
        recentHistory.addLast(sig)
        while (recentHistory.size > RECENT_HISTORY_LIMIT) {
            recentHistory.removeFirst()
        }
    }

    fun resetRoundHistory() {
        roundUsedSignatures.clear()
        roundTypeHistory.clear()
    }

    fun resetHistory() {
        usedIndices.clear()
        roundUsedSignatures.clear()
        roundTypeHistory.clear()
        recentHistory.clear()
        lastSignature = null
    }
}
