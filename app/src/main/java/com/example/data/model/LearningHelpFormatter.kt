package com.example.data.model

import kotlin.random.Random

data class LearningHelpState(
    val friendlyMessage: String
)

object LearningHelpFormatter {

    val friendlyMessages: List<String> = listOf(
        "Oops, nearly!",
        "Good try!",
        "Let's learn this one!",
        "Almost there!",
        "Nice try!"
    )

    private val harshWords = listOf(
        "wrong", "fail", "failed", "bad", "stupid", "terrible", "awful", "scary", "harsh", "never", "quit"
    )

    fun isFriendlyMessage(message: String): Boolean {
        val lower = message.lowercase()
        return message.isNotBlank() && harshWords.none { word -> Regex("""\b$word\b""").containsMatchIn(lower) }
    }

    fun createHelp(random: Random = Random.Default): LearningHelpState {
        val friendly = friendlyMessages[random.nextInt(friendlyMessages.size)]
        return LearningHelpState(friendlyMessage = friendly)
    }
}
