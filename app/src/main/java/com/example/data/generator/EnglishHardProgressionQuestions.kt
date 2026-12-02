package com.example.data.generator

import com.example.data.model.Question

/**
 * 4-Round question bank for English Hard (ages 10-11).
 *
 * Each round contains 44 original questions with a 3-tier difficulty ramp:
 * - Q1..2 (index 0..1) -> tier 0 (2 easy)
 * - Q3..5 (index 2..4) -> tier 1 (3 medium)
 * - Q6..8 (index 5..7) -> tier 2 (3 hard)
 */
object EnglishHardProgressionQuestions {

    fun tierForQuestionIndex(questionIndexInRound: Int): Int {
        return when (questionIndexInRound.coerceIn(0, 7)) {
            in 0..1 -> 0
            in 2..4 -> 1
            else -> 2
        }
    }

    fun candidatesFor(roundInLevel: Int): List<Pair<Int, Question>> {
        return when (roundInLevel.coerceIn(1, 4)) {
            1 -> EnglishHardRounds1To2.round1
            2 -> EnglishHardRounds1To2.round2
            3 -> EnglishHardRounds3To4.round3
            else -> EnglishHardRounds3To4.round4
        }
    }
}
