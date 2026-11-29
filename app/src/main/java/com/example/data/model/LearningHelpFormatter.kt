package com.example.data.model

import kotlin.random.Random

data class LearningHelpState(
    val friendlyMessage: String,
    val hintText: String? = null,
    val correctOptionIndex: Int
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

    private val standaloneQuestionMarkRegex = Regex("""(?<!\w)\?(?!\w)""")
    private val tensOnesRegex = Regex("""^How many (tens|ones) in (\d+)\?$""")
    private val moreLessRegex = Regex("""^(\d+) (more|less) than (\d+)\?$""")
    private val valueInNumRegex = Regex("""^Value of (\d+) in ([\d.,]+)\?$""")
    private val expandedFormRegex = Regex("""^Expanded form of (\d+)\?$""")
    private val whichTurnsRegex = Regex("""^Which turns (\d+) into (\d+)\?$""")
    private val simplifyRegex = Regex("""^(?:Simplify|Which fraction equals) ([^:?]+)[:?]$""")
    private val findFractionPctRegex = Regex("""^Find ([\d/%]+) of ([\d,]+)\b.*$""")
    private val writeAsRegex = Regex("""^Write ([^:]+) as a [^:]+:$""")
    private val convertRegex = Regex("""^Convert ([\d.]+\s*[a-zA-Z]+) to ([a-zA-Z]+).*:$""")

    fun isFriendlyMessage(message: String): Boolean {
        val lower = message.lowercase()
        return message.isNotBlank() && harshWords.none { word -> Regex("""\b$word\b""").containsMatchIn(lower) }
    }

    fun createHelp(
        question: Question,
        mode: GameMode,
        random: Random = Random.Default
    ): LearningHelpState {
        val safeCorrectIndex = if (question.options.isNotEmpty()) {
            question.correctIndex.coerceIn(0, question.options.lastIndex)
        } else {
            0
        }
        val friendly = friendlyMessages[random.nextInt(friendlyMessages.size)]
        val hint = formatHint(question, mode)
        return LearningHelpState(
            friendlyMessage = friendly,
            hintText = hint,
            correctOptionIndex = safeCorrectIndex
        )
    }

    fun formatHint(question: Question, mode: GameMode): String? {
        val correctOption = question.options.getOrNull(question.correctIndex)?.trim().orEmpty()
        if (correctOption.isEmpty()) return null

        if (question.hint.isNotBlank()) {
            return question.hint.trim()
        }

        return when (mode) {
            GameMode.MATH -> formatMathHint(question, correctOption)
            GameMode.ENGLISH -> formatEnglishHint(question, correctOption)
        }
    }

    private fun formatMathHint(question: Question, correctOption: String): String? {
        when (val v = question.visual) {
            is QuestionVisual.VisualEquation -> {
                return "${v.leftCount} ${v.operator} ${v.rightCount} = $correctOption"
            }
            is QuestionVisual.BaseTenBlocks -> {
                return "${v.tens} tens + ${v.ones} ones = $correctOption"
            }
            is QuestionVisual.PlaceValueChart -> {
                val parts = buildList {
                    if (v.thousands > 0) add("${v.thousands * 1000}")
                    if (v.hundreds > 0) add("${v.hundreds * 100}")
                    if (v.tens > 0) add("${v.tens * 10}")
                    if (v.ones > 0) add("${v.ones}")
                }
                if (parts.isNotEmpty()) return "${parts.joinToString(" + ")} = $correctOption"
            }
            is QuestionVisual.DotArray -> {
                return if (correctOption.toIntOrNull() != null) {
                    "${v.rows} × ${v.cols} = $correctOption"
                } else {
                    "${v.rows} rows of ${v.cols}"
                }
            }
            is QuestionVisual.PerimeterRectangle -> {
                return if (question.prompt.contains("AREA", ignoreCase = true)) {
                    "${v.widthVal} × ${v.heightVal} = $correctOption"
                } else {
                    "${v.widthVal} + ${v.heightVal} + ${v.widthVal} + ${v.heightVal} = $correctOption"
                }
            }
            is QuestionVisual.CompoundLShape -> {
                return if (question.prompt.contains("AREA", ignoreCase = true)) {
                    "(${v.totalWidth} × ${v.totalHeight}) − (${v.cutWidth} × ${v.cutHeight}) = $correctOption"
                } else {
                    "2 × (${v.totalWidth} + ${v.totalHeight}) = $correctOption"
                }
            }
            is QuestionVisual.StraightLineAngle -> {
                val cleanAns = correctOption.removeSuffix("°")
                return "180° − ${v.knownDeg}° = ${cleanAns}°"
            }
            is QuestionVisual.TriangleAngle -> {
                val cleanAns = correctOption.removeSuffix("°")
                return "180° − ${v.angleA}° − ${v.angleB}° = ${cleanAns}°"
            }
            is QuestionVisual.FractionShape -> {
                return "${v.shadedParts} out of ${v.totalParts} = $correctOption"
            }
            is QuestionVisual.NumberLine -> {
                if (v.jumpFrom != null && v.jumpTo != null) {
                    return "From ${v.jumpFrom} to ${v.jumpTo} → $correctOption"
                }
            }
            else -> Unit
        }

        val prompt = question.prompt.trim()
        if ((prompt.contains("=") || prompt.contains(",")) && standaloneQuestionMarkRegex.containsMatchIn(prompt)) {
            return standaloneQuestionMarkRegex.replaceFirst(prompt, correctOption)
        }

        tensOnesRegex.matchEntire(prompt)?.let { match ->
            val num = match.groupValues[2].toIntOrNull()
            if (num != null) {
                return "$num = ${num / 10} tens + ${num % 10} ones"
            }
        }

        moreLessRegex.matchEntire(prompt)?.let { match ->
            val step = match.groupValues[1]
            val dir = match.groupValues[2]
            val base = match.groupValues[3]
            val op = if (dir == "more") "+" else "−"
            return "$base $op $step = $correctOption"
        }

        valueInNumRegex.matchEntire(prompt)?.let { match ->
            val digit = match.groupValues[1]
            val num = match.groupValues[2]
            return "$digit in $num = $correctOption"
        }

        expandedFormRegex.matchEntire(prompt)?.let { match ->
            val num = match.groupValues[1]
            return "$num = $correctOption"
        }

        whichTurnsRegex.matchEntire(prompt)?.let { match ->
            val start = match.groupValues[1]
            val end = match.groupValues[2]
            return "$start $correctOption = $end"
        }

        simplifyRegex.matchEntire(prompt)?.let { match ->
            val expr = match.groupValues[1].trim()
            return "$expr = $correctOption"
        }

        findFractionPctRegex.matchEntire(prompt)?.let { match ->
            val part = match.groupValues[1]
            val total = match.groupValues[2]
            return "$part of $total = $correctOption"
        }

        writeAsRegex.matchEntire(prompt)?.let { match ->
            val value = match.groupValues[1].trim()
            return "$value = $correctOption"
        }

        convertRegex.matchEntire(prompt)?.let { match ->
            val source = match.groupValues[1].trim()
            val targetUnit = match.groupValues[2].trim()
            val formattedTarget = if (correctOption.endsWith(targetUnit, ignoreCase = true)) {
                correctOption
            } else {
                "$correctOption $targetUnit"
            }
            return "$source = $formattedTarget"
        }

        return null
    }

    private fun formatEnglishHint(question: Question, correctOption: String): String {
        val prompt = question.prompt.trim()

        if (prompt.contains("___")) {
            val targetLine = prompt.lines()
                .firstOrNull { it.contains("___") }
                ?.trim()
                ?: prompt
            return targetLine.replace("___", correctOption)
        }

        if (prompt.startsWith("Missing letter:", ignoreCase = true)) {
            val masked = prompt.substringAfter(":").trim()
            if (masked.contains("_")) {
                return masked.replaceFirst("_", correctOption)
            }
        }

        if (prompt.contains("= ?")) {
            return prompt.replace("?", correctOption)
        }

        if (prompt.endsWith("→ ?")) {
            return prompt.replace("?", correctOption)
        }

        if (prompt.startsWith("Which picture is ", ignoreCase = true) &&
            !correctOption.any { it.isLetterOrDigit() }
        ) {
            val word = prompt.removePrefix("Which picture is ").removeSuffix("?").trim()
            if (word.isNotEmpty()) return "$word $correctOption"
        }

        return correctOption
    }
}
