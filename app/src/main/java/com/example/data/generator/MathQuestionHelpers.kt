package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import kotlin.random.Random

internal data class SeaItem(val emoji: String, val singular: String, val plural: String)

internal object MathQuestionHelpers {
    val seaItems = listOf(
        SeaItem("🐚", "shell", "shells"),
        SeaItem("🫧", "bubble", "bubbles"),
        SeaItem("🐠", "fish", "fish"),
        SeaItem("🪙", "treasure coin", "treasure coins"),
        SeaItem("🤍", "pearl", "pearls"),
        SeaItem("⭐", "star", "stars"),
        SeaItem("🦀", "crab", "crabs"),
        SeaItem("🐢", "turtle", "turtles"),
        SeaItem("🐬", "dolphin", "dolphins"),
        SeaItem("🐙", "octopus", "octopuses")
    )

    val seaWordItems = seaItems.take(5)

    val childNames = listOf("Ollie", "Marina", "Kai")

    fun tierForQuestion(questionIndexInRound: Int): Int = when (questionIndexInRound) {
        in 0..2 -> 0
        in 3..5 -> 1
        else -> 2
    }

    fun tierForHardQuestion(questionIndexInRound: Int): Int = when (questionIndexInRound) {
        in 0..1 -> 0
        in 2..4 -> 1
        else -> 2
    }

    fun ordinalText(position: Int): String = when (position) {
        1 -> "1st"
        2 -> "2nd"
        3 -> "3rd"
        else -> "${position}th"
    }

    fun swappedDigits(value: Int): Int? {
        if (value !in 10..99) return null
        val tens = value / 10
        val ones = value % 10
        if (tens == ones || ones == 0) return null
        return ones * 10 + tens
    }

    fun buildNumericQuestion(
        prompt: String,
        correctVal: Int,
        minVal: Int = 0,
        maxVal: Int = 1_000_000,
        preferredDistractors: List<Int> = emptyList(),
        allowNegative: Boolean = false,
        questionType: QuestionType = QuestionType.TEXT_ONLY,
        visual: QuestionVisual? = null,
        hint: String = "",
        clue: String = "",
        extraTimerSeconds: Int = 0,
        random: Random = Random.Default
    ): Question {
        val safeMin = if (allowNegative) minVal else minVal.coerceAtLeast(0)
        val safeMax = maxOf(safeMin + 4, maxVal)
        val distractors = LinkedHashSet<Int>()

        for (candidate in preferredDistractors) {
            if (candidate != correctVal && candidate in safeMin..safeMax) {
                distractors.add(candidate)
            }
            if (distractors.size == 3) break
        }

        if (distractors.size < 3) {
            val offsets = if (correctVal >= 1000) {
                listOf(10, -10, 100, -100, 1000, -1000, 1, -1)
            } else if (correctVal >= 100) {
                listOf(1, -1, 10, -10, 100, -100, 2, -2, 5, -5)
            } else {
                listOf(1, -1, 2, -2, 10, -10, 3, -3, 5, -5, 4, -4)
            }
            for (offset in offsets.shuffled(random)) {
                val candidate = correctVal + offset
                if (candidate != correctVal && candidate in safeMin..safeMax) {
                    distractors.add(candidate)
                }
                if (distractors.size == 3) break
            }
        }

        var step = 1
        while (distractors.size < 3) {
            val up = correctVal + step
            if (up != correctVal && up >= safeMin) distractors.add(up)
            if (distractors.size < 3) {
                val down = correctVal - step
                if (down != correctVal && down >= safeMin) distractors.add(down)
            }
            step++
        }

        val options = (distractors.take(3) + correctVal).shuffled(random)
        return Question(
            prompt = prompt,
            options = options.map { it.toString() },
            correctIndex = options.indexOf(correctVal),
            hint = hint,
            clue = clue,
            questionType = questionType,
            visual = visual,
            extraTimerSeconds = extraTimerSeconds
        )
    }

    fun buildStringQuestion(
        prompt: String,
        correctOption: String,
        distractorPool: List<String>,
        questionType: QuestionType = QuestionType.TEXT_ONLY,
        visual: QuestionVisual? = null,
        hint: String = "",
        clue: String = "",
        extraTimerSeconds: Int = 0,
        random: Random = Random.Default
    ): Question {
        val uniqueDistractors = distractorPool
            .asSequence()
            .filter { it.isNotBlank() && it != correctOption }
            .distinct()
            .take(3)
            .toList()

        val options = (uniqueDistractors + correctOption).shuffled(random)
        return Question(
            prompt = prompt,
            options = options,
            correctIndex = options.indexOf(correctOption),
            hint = hint,
            clue = clue,
            questionType = questionType,
            visual = visual,
            extraTimerSeconds = extraTimerSeconds
        )
    }
}
