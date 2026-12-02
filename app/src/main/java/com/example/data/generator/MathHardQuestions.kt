package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import kotlin.math.abs
import kotlin.random.Random

internal object MathHardQuestions {

    val round1Topics = listOf(
        "r1_decimal_place_value",
        "r1_rounding_decimals",
        "r1_scale_10_100",
        "r1_continue_sequence",
        "r1_missing_sequence",
        "r1_squares_cubes_primes",
        "r1_common_factors_multiples",
        "r1_negative_number_line",
        "r1_unknown_letter",
        "r1_order_of_operations"
    )

    val round2Topics = listOf(
        "r2_fraction_shape_bar",
        "r2_compare_order_fdp",
        "r2_equivalent_fractions",
        "r2_percentages_of_amounts",
        "r2_add_sub_decimals",
        "r2_add_sub_fractions",
        "r2_multiply_whole",
        "r2_divide_whole",
        "r2_divisibility_tests",
        "r2_mul_div_fractions_whole",
        "r2_mul_div_decimals"
    )

    val round3Topics = listOf(
        "r3_quadrilateral",
        "r3_circle_parts",
        "r3_rotational_symmetry",
        "r3_area_perimeter_rect_tri",
        "r3_time_clock_timetable",
        "r3_3d_shape_net",
        "r3_cuboid_volume",
        "r3_capacity",
        "r3_protractor_angle",
        "r3_missing_angle"
    )

    val round4Topics = listOf(
        "r4_averages_range",
        "r4_bar_chart",
        "r4_line_graph",
        "r4_dot_plot",
        "r4_pie_chart",
        "r4_probability",
        "r4_ratio_proportion",
        "r4_coordinates_4q",
        "r4_translation_reflection",
        "r4_rotation_90"
    )

    fun topicsForRound(roundInLevel: Int): List<String> = when (roundInLevel.coerceIn(1, 4)) {
        1 -> round1Topics
        2 -> round2Topics
        3 -> round3Topics
        else -> round4Topics
    }

    fun generate(roundInLevel: Int, tier: Int, random: Random = Random.Default): Question {
        val topics = topicsForRound(roundInLevel)
        val topic = topics.random(random)
        return generateForTopic(roundInLevel, topic, tier, random)
    }

    fun generateForTopic(
        roundInLevel: Int,
        topicId: String,
        tier: Int,
        random: Random = Random.Default
    ): Question {
        return when (roundInLevel.coerceIn(1, 4)) {
            1 -> MathHardRound1NumberSequences.generate(topicId, tier, random)
            2 -> MathHardRound2FractionsDecimalsCalc.generate(topicId, tier, random)
            3 -> MathHardRound3ShapesMeasuresAngles.generate(topicId, tier, random)
            else -> MathHardRound4DataProbRatioTransform.generate(topicId, tier, random)
        }
    }

    fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x.coerceAtLeast(1)
    }

    fun lcm(a: Int, b: Int): Int = (abs(a) / gcd(a, b)) * abs(b)

    /** Formats an integer representing thousandths (or scaled by 10^decimals) cleanly, trimming trailing zeros. */
    fun formatScaled(value: Int, decimals: Int): String {
        if (decimals <= 0) return value.toString()
        val factor = when (decimals) {
            1 -> 10
            2 -> 100
            else -> 1000
        }
        val sign = if (value < 0) "-" else ""
        val absVal = abs(value)
        val whole = absVal / factor
        val frac = (absVal % factor).toString().padStart(decimals, '0').trimEnd('0')
        return if (frac.isEmpty()) "$sign$whole" else "$sign$whole.$frac"
    }

    fun formatFraction(num: Int, den: Int, allowMixed: Boolean = true): String {
        val g = gcd(num, den)
        val n = num / g
        val d = den / g
        if (d == 1) return n.toString()
        if (allowMixed && n > d) {
            val whole = n / d
            val rem = n % d
            return "$whole $rem/$d"
        }
        return "$n/$d"
    }

    fun formatWithCommas(n: Int): String {
        val sign = if (n < 0) "-" else ""
        val s = abs(n).toString()
        if (s.length <= 3) return "$sign$s"
        val sb = StringBuilder()
        for (i in s.indices) {
            sb.append(s[i])
            val rem = s.length - 1 - i
            if (rem > 0 && rem % 3 == 0) sb.append(',')
        }
        return "$sign$sb"
    }

    /** Guarantees exactly 4 unique non-blank options. */
    fun buildSafeStringQuestion(
        prompt: String,
        correctOption: String,
        preferredDistractors: List<String>,
        fallbackDistractors: List<String> = emptyList(),
        questionType: QuestionType = QuestionType.TEXT_ONLY,
        visual: QuestionVisual? = null,
        hint: String = "",
        clue: String = "",
        extraTimerSeconds: Int = 0,
        random: Random = Random.Default
    ): Question {
        val unique = LinkedHashSet<String>()
        for (cand in preferredDistractors + fallbackDistractors) {
            val trimmed = cand.trim()
            if (trimmed.isNotEmpty() && trimmed != correctOption) {
                unique.add(trimmed)
            }
            if (unique.size == 3) break
        }
        var extra = 1
        while (unique.size < 3) {
            val cand = "$extra"
            if (cand != correctOption) unique.add(cand)
            extra++
        }
        val options = (unique.take(3) + correctOption).shuffled(random)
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
