package com.example.data.generator

import com.example.data.model.Question

/**
 * 5-Round question bank for English Medium (ages 8-10).
 *
 * Each round contains >= 45 distinct questions with a 3-tier difficulty ramp:
 * - Q1..3 (index 0..2) -> tier 0 (easier: picture/icon/odd-one-out)
 * - Q4..6 (index 3..5) -> tier 1 (medium: fill-blank/comparisons/directions/opposites)
 * - Q7..8 (index 6..7) -> tier 2 (harder: mini reading/correct sentence)
 */
object EnglishMediumProgressionQuestions {

    fun tierForQuestionIndex(questionIndexInRound: Int): Int {
        return when (questionIndexInRound.coerceIn(0, 7)) {
            in 0..2 -> 0
            in 3..5 -> 1
            else -> 2
        }
    }

    fun candidatesFor(roundInLevel: Int): List<Pair<Int, Question>> {
        return when (roundInLevel.coerceIn(1, 5)) {
            1 -> EnglishMediumRounds1To3.round1
            2 -> EnglishMediumRounds1To3.round2
            3 -> EnglishMediumRounds1To3.round3
            4 -> EnglishMediumRounds4To5.round4
            else -> EnglishMediumRounds4To5.round5
        }
    }
}
