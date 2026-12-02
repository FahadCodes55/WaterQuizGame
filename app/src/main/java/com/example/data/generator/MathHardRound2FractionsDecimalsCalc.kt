package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import kotlin.math.abs
import kotlin.random.Random

internal object MathHardRound2FractionsDecimalsCalc {

    fun generate(topicId: String, tier: Int, random: Random): Question = when (topicId) {
        "r2_fraction_shape_bar" -> fractionShapeBar(tier, random)
        "r2_compare_order_fdp" -> compareOrderFdp(tier, random)
        "r2_equivalent_fractions" -> equivalentFractions(tier, random)
        "r2_percentages_of_amounts" -> percentagesOfAmounts(tier, random)
        "r2_add_sub_decimals" -> addSubDecimals(tier, random)
        "r2_add_sub_fractions" -> addSubFractions(tier, random)
        "r2_multiply_whole" -> multiplyWhole(tier, random)
        "r2_divide_whole" -> divideWhole(tier, random)
        "r2_divisibility_tests" -> divisibilityTests(tier, random)
        "r2_mul_div_fractions_whole" -> mulDivFractionsWhole(tier, random)
        else -> mulDivDecimals(tier, random)
    }

    private fun fractionShapeBar(tier: Int, random: Random): Question {
        val isCircle = random.nextBoolean()
        return when (tier) {
            0 -> {
                val den = listOf(5, 6, 7, 8, 9, 10, 12).random(random)
                val validNums = (1 until den).filter { MathHardQuestions.gcd(it, den) == 1 }
                val num = validNums.random(random)
                val ans = "$num/$den"
                val altDen = if (den >= 12) den - 1 else den + 1
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "What fraction is shaded?",
                    correctOption = ans,
                    preferredDistractors = listOf("${den - num}/$den", "$num/$altDen", "${num + 1}/$den"),
                    fallbackDistractors = listOf("1/11", "3/11", "5/12"),
                    questionType = QuestionType.FRACTION_SHAPE,
                    visual = QuestionVisual.FractionShape(totalParts = den, shadedParts = num, isCircle = isCircle),
                    hint = "$num out of $den = $ans",
                    clue = "Count shaded slices for the top, total slices for the bottom.",
                    random = random
                )
            }
            1 -> {
                val cases = listOf(
                    Triple(4, 2, "1/2"), Triple(6, 4, "2/3"), Triple(8, 6, "3/4"),
                    Triple(10, 4, "2/5"), Triple(12, 9, "3/4"), Triple(12, 4, "1/3")
                )
                val (total, shaded, simplified) = cases.random(random)
                val unshadedSimp = MathHardQuestions.formatFraction(total - shaded, total, allowMixed = false)
                val altDen = if (total >= 12) total - 1 else total + 1
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "What simplified fraction is shaded?",
                    correctOption = simplified,
                    preferredDistractors = listOf(unshadedSimp, "$shaded/$altDen", "1/${total}"),
                    fallbackDistractors = listOf("1/5", "3/5", "5/6", "2/7"),
                    questionType = QuestionType.FRACTION_SHAPE,
                    visual = QuestionVisual.FractionShape(totalParts = total, shadedParts = shaded, isCircle = isCircle),
                    hint = "$shaded/$total simplifies to $simplified",
                    clue = "Write shaded over total, then divide both to simplify.",
                    random = random
                )
            }
            else -> {
                // Ask what simplified fraction is NOT shaded
                val cases = listOf(
                    Triple(8, 2, "3/4"), Triple(10, 4, "3/5"), Triple(12, 3, "3/4"),
                    Triple(12, 8, "1/3"), Triple(9, 3, "2/3"), Triple(10, 2, "4/5")
                )
                val (total, shaded, unshadedSimp) = cases.random(random)
                val shadedSimp = MathHardQuestions.formatFraction(shaded, total, allowMixed = false)
                val altDen = if (total >= 12) total - 1 else total + 1
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "What simplified fraction is NOT shaded?",
                    correctOption = unshadedSimp,
                    preferredDistractors = listOf(shadedSimp, "${total - shaded}/$altDen", "1/${total - 1}"),
                    fallbackDistractors = listOf("1/4", "2/5", "1/2", "5/6"),
                    questionType = QuestionType.FRACTION_SHAPE,
                    visual = QuestionVisual.FractionShape(totalParts = total, shadedParts = shaded, isCircle = isCircle),
                    hint = "${total - shaded}/$total = $unshadedSimp",
                    clue = "Count unshaded slices over total, then simplify.",
                    random = random
                )
            }
        }
    }

    private fun compareOrderFdp(tier: Int, random: Random): Question {
        val bank = listOf(
            "0.15" to 0.15, "1/5" to 0.20, "25%" to 0.25, "0.35" to 0.35,
            "2/5" to 0.40, "50%" to 0.50, "3/5" to 0.60, "0.65" to 0.65,
            "3/4" to 0.75, "80%" to 0.80, "0.85" to 0.85, "9/10" to 0.90
        )
        return if (tier < 2) {
            val chosen = bank.shuffled(random).take(4)
            val askLargest = random.nextBoolean()
            val best = if (askLargest) chosen.maxBy { it.second } else chosen.minBy { it.second }
            val opts = chosen.map { it.first }.shuffled(random)
            Question(
                prompt = if (askLargest) "Which is largest?" else "Which is smallest?",
                options = opts,
                correctIndex = opts.indexOf(best.first),
                hint = "Compare as % → ${best.first}",
                clue = if (askLargest) {
                    "Turn each choice into hundredths to spot the biggest."
                } else {
                    "Turn each choice into hundredths to spot the tiniest."
                }
            )
        } else {
            val chosen = bank.shuffled(random).take(3).sortedBy { it.second }
            val a = chosen[0].first
            val b = chosen[1].first
            val c = chosen[2].first
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Order smallest to largest:",
                correctOption = "$a, $b, $c",
                preferredDistractors = listOf("$c, $b, $a", "$b, $a, $c", "$a, $c, $b"),
                hint = "$a < $b < $c",
                clue = "Change fractions and percents to decimals, then compare.",
                extraTimerSeconds = 5,
                random = random
            )
        }
    }

    private fun equivalentFractions(tier: Int, random: Random): Question {
        val bases = listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4, 1 to 5, 2 to 5, 3 to 5, 1 to 6, 5 to 6)
        val valid = bases.mapNotNull { (n, d) ->
            val maxScale = 12 / d
            if (maxScale >= 2) Triple(n, d, maxScale) else null
        }
        val (n, d, maxScale) = valid.random(random)
        val scale = random.nextInt(2, maxScale + 1)
        val bigN = n * scale
        val bigD = d * scale
        return when (tier) {
            0 -> {
                val altBigD = if (bigD >= 12) bigD - 1 else bigD + 1
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Simplify $bigN/$bigD:",
                    correctOption = "$n/$d",
                    preferredDistractors = listOf("${n + 1}/$d", "$n/${d + 1}", "${bigN}/$altBigD"),
                    fallbackDistractors = listOf("1/7", "2/9", "5/11"),
                    hint = "Divide top & bottom by $scale",
                    clue = "Divide top and bottom of $bigN/$bigD by the same factor.",
                    random = random
                )
            }
            1 -> {
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "$n/$d = ?/$bigD",
                    correctVal = bigN,
                    minVal = 1,
                    maxVal = 12,
                    preferredDistractors = listOf(n + scale, bigN + 1, (bigN - 1).coerceAtLeast(1), n),
                    hint = "$n × $scale = $bigN",
                    clue = "See what times $d makes $bigD, then multiply $n by it.",
                    random = random
                )
            }
            else -> {
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Which fraction equals $n/$d?",
                    correctOption = "$bigN/$bigD",
                    preferredDistractors = listOf(
                        "${n + scale}/${d + scale}",
                        "${bigN + 1}/$bigD",
                        "$bigN/${(bigD + 1).coerceAtMost(12)}"
                    ),
                    fallbackDistractors = listOf("1/7", "2/9", "5/11"),
                    hint = "Multiply top & bottom by $scale",
                    clue = "Multiply top and bottom of $n/$d by the same whole number.",
                    random = random
                )
            }
        }
    }

    private fun percentagesOfAmounts(tier: Int, random: Random): Question {
        val pct = when (tier) {
            0 -> listOf(10, 50).random(random)
            1 -> listOf(20, 25).random(random)
            else -> listOf(25, 75).random(random)
        }
        val base = when (pct) {
            10 -> random.nextInt(3, 25) * 10
            20 -> random.nextInt(3, 20) * 5
            25, 75 -> random.nextInt(3, 20) * 4
            else -> random.nextInt(6, 45) * 2
        }
        val ans = (base * pct) / 100
        return MathQuestionHelpers.buildNumericQuestion(
            prompt = "Find $pct% of $base:",
            correctVal = ans,
            minVal = 1,
            maxVal = base,
            preferredDistractors = listOf(base / 2, base / 4, ans + 5, (ans - 5).coerceAtLeast(1), ans + 10),
            hint = "$pct% of $base = $ans",
            clue = "Find a tenth or half of $base first, then scale to $pct%.",
            extraTimerSeconds = if (tier >= 2) 5 else 0,
            random = random
        )
    }

    private fun addSubDecimals(tier: Int, random: Random): Question {
        val add = random.nextBoolean()
        return if (add) {
            val a = when (tier) {
                0 -> random.nextInt(12, 48) * 10 // 1 dp
                1 -> random.nextInt(145, 585)
                else -> random.nextInt(365, 895)
            }
            val b = when (tier) {
                0 -> random.nextInt(11, 35) * 10
                1 -> random.nextInt(115, 345)
                else -> random.nextInt(245, 485)
            }
            val sum = a + b
            val aStr = MathHardQuestions.formatScaled(a, 2)
            val bStr = MathHardQuestions.formatScaled(b, 2)
            val sumStr = MathHardQuestions.formatScaled(sum, 2)
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "$aStr + $bStr = ?",
                correctOption = sumStr,
                preferredDistractors = listOf(
                    MathHardQuestions.formatScaled((sum - 10).coerceAtLeast(10), 2),
                    MathHardQuestions.formatScaled(sum + 10, 2),
                    MathHardQuestions.formatScaled(sum - 100, 2),
                    MathHardQuestions.formatScaled(sum + 1, 2)
                ),
                hint = "$aStr + $bStr = $sumStr",
                clue = "Line up the decimal points of $aStr and $bStr, then add.",
                extraTimerSeconds = if (tier == 2) 5 else 0,
                random = random
            )
        } else {
            val a = when (tier) {
                0 -> random.nextInt(45, 95) * 10
                else -> random.nextInt(455, 965)
            }
            val b = when (tier) {
                0 -> random.nextInt(12, 34) * 10
                else -> random.nextInt(135, 345)
            }
            val diff = a - b
            val aStr = MathHardQuestions.formatScaled(a, 2)
            val bStr = MathHardQuestions.formatScaled(b, 2)
            val diffStr = MathHardQuestions.formatScaled(diff, 2)
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "$aStr - $bStr = ?",
                correctOption = diffStr,
                preferredDistractors = listOf(
                    MathHardQuestions.formatScaled(diff + 10, 2),
                    MathHardQuestions.formatScaled((diff - 10).coerceAtLeast(5), 2),
                    MathHardQuestions.formatScaled(diff + 100, 2),
                    MathHardQuestions.formatScaled(diff + 1, 2)
                ),
                hint = "$aStr − $bStr = $diffStr",
                clue = "Line up the decimal points of $aStr and $bStr, then subtract.",
                extraTimerSeconds = if (tier == 2) 5 else 0,
                random = random
            )
        }
    }

    private fun addSubFractions(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val den = listOf(5, 7, 8, 9, 10, 11, 12).random(random)
                val n1 = random.nextInt(1, den - 2)
                val n2 = random.nextInt(1, den - n1)
                val add = random.nextBoolean()
                val expr = if (add) "$n1/$den + $n2/$den = ?" else "${maxOf(n1, n2) + 1}/$den - ${minOf(n1, n2)}/$den = ?"
                val finalNum = if (add) n1 + n2 else (maxOf(n1, n2) + 1) - minOf(n1, n2)
                val correct = MathHardQuestions.formatFraction(finalNum, den)
                val altDen = if (den >= 12) den - 1 else den + 1
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = expr,
                    correctOption = correct,
                    preferredDistractors = listOf(
                        "$finalNum/${(den * 2).coerceAtMost(12)}",
                        "${finalNum + 1}/$den",
                        "${(finalNum - 1).coerceAtLeast(1)}/$den",
                        "$n1/$altDen"
                    ),
                    fallbackDistractors = listOf("1/11", "3/11", "7/12"),
                    hint = "$finalNum/$den = $correct",
                    clue = "Keep bottom number $den the same and combine the tops.",
                    random = random
                )
            }
            1 -> {
                // Related denominators <= 12
                val d1 = listOf(2, 3, 4, 5, 6).random(random)
                val mult = (12 / d1).coerceAtLeast(2)
                val m = random.nextInt(2, mult + 1)
                val d2 = d1 * m
                val n1 = random.nextInt(1, d1)
                val add = random.nextBoolean()
                val n2 = if (add) {
                    random.nextInt(1, d2)
                } else {
                    (1 until d2).filter { it != n1 * m }.random(random)
                }
                val combinedNum = if (add) n1 * m + n2 else abs(n1 * m - n2)
                val leftStr = "$n1/$d1"
                val rightStr = "$n2/$d2"
                val prompt = if (add) "$leftStr + $rightStr = ?" else {
                    if (n1 * m > n2) "$leftStr - $rightStr = ?" else "$rightStr - $leftStr = ?"
                }
                val correct = MathHardQuestions.formatFraction(combinedNum, d2)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = prompt,
                    correctOption = correct,
                    preferredDistractors = listOf(
                        "${n1 + n2}/$d2",
                        "${(combinedNum + 1).coerceAtMost(d2 + 4)}/$d2",
                        "${(combinedNum - 1).coerceAtLeast(1)}/$d2",
                        "1/$d2"
                    ),
                    fallbackDistractors = listOf("1/12", "5/12", "7/12", "11/12"),
                    hint = "Convert to /$d2 → $correct",
                    clue = "Rewrite both fractions so they share bottom number $d2.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
            else -> {
                // Mixed numbers addition / subtraction with related denominators <= 12
                val d1 = listOf(2, 3, 4, 5).random(random)
                val m = if (d1 * 2 <= 12) 2 else 1
                val d2 = d1 * m
                val w1 = random.nextInt(1, 3)
                val n1 = random.nextInt(1, d1)
                val n2 = random.nextInt(1, d2)
                val numTotal = (w1 * d1 + n1) * m + n2
                val correct = MathHardQuestions.formatFraction(numTotal, d2, allowMixed = true)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "$w1 $n1/$d1 + $n2/$d2 = ?",
                    correctOption = correct,
                    preferredDistractors = listOf(
                        "$w1 ${(n1 + n2).coerceAtMost(d2 - 1)}/$d2",
                        MathHardQuestions.formatFraction(numTotal + 1, d2, allowMixed = true),
                        MathHardQuestions.formatFraction((numTotal - 1).coerceAtLeast(1), d2, allowMixed = true)
                    ),
                    fallbackDistractors = listOf("1 1/12", "2 5/12", "3 1/8"),
                    hint = "Common denominator $d2 → $correct",
                    clue = "Match bottom numbers to $d2, add parts, then simplify.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun multiplyWhole(tier: Int, random: Random): Question {
        val (a, b) = when (tier) {
            0 -> random.nextInt(16, 49) to random.nextInt(3, 9)
            1 -> random.nextInt(114, 348) to random.nextInt(3, 9)
            else -> random.nextInt(18, 56) to random.nextInt(12, 28)
        }
        val prod = a * b
        return MathQuestionHelpers.buildNumericQuestion(
            prompt = "$a × $b = ?",
            correctVal = prod,
            minVal = 20,
            maxVal = 10_000,
            preferredDistractors = listOf(
                prod + 10,
                (prod - 10).coerceAtLeast(20),
                prod + b,
                if (b >= 10) a * (b / 10) + a * (b % 10) else prod + 100
            ),
            hint = "$a × $b = $prod",
            clue = "Split $a into place values, multiply each by $b, then add.",
            extraTimerSeconds = if (tier == 2) 5 else 0,
            random = random
        )
    }

    private fun divideWhole(tier: Int, random: Random): Question {
        return if (tier == 0) {
            val divisor = random.nextInt(4, 10)
            val q = random.nextInt(14, 48)
            val dividend = divisor * q
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "$dividend ÷ $divisor = ?",
                correctVal = q,
                minVal = 2,
                maxVal = 200,
                preferredDistractors = listOf(q + 1, q - 1, q + 2, q + 10),
                hint = "$divisor × $q = $dividend",
                clue = "Think: what times $divisor equals $dividend?",
                random = random
            )
        } else {
            val divisor = if (tier == 1) random.nextInt(4, 10) else random.nextInt(6, 13)
            val q = random.nextInt(12, 38)
            val rem = random.nextInt(1, divisor)
            val dividend = divisor * q + rem
            val altRem = ((rem % (divisor - 1)) + 1).let { if (it == rem) (rem % divisor) + 1 else it }
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "$dividend ÷ $divisor = ?",
                correctOption = "$q r $rem",
                preferredDistractors = listOf(
                    "$q r $altRem",
                    "${q + 1} r $rem",
                    "${(q - 1).coerceAtLeast(1)} r $rem"
                ),
                hint = "$divisor × $q + $rem = $dividend",
                clue = "Find how many $divisor fit in $dividend, plus what is left.",
                extraTimerSeconds = if (tier == 2) 5 else 0,
                random = random
            )
        }
    }

    private fun divisibilityTests(tier: Int, random: Random): Question {
        val divisors = when (tier) {
            0 -> listOf(2, 5, 10)
            1 -> listOf(3, 4, 9)
            else -> listOf(6, 9, 4)
        }
        val div = divisors.random(random)
        val good = div * random.nextInt(18, 95)
        val bads = LinkedHashSet<Int>()
        var offset = 1
        while (bads.size < 3) {
            val cand = good + offset
            if (cand % div != 0) bads.add(cand)
            offset += random.nextInt(1, 4)
        }
        val clueText = when (div) {
            2 -> "Numbers ending in an even digit divide cleanly by 2."
            5 -> "Numbers ending in zero or five divide cleanly by 5."
            10 -> "Check which number ends with a zero."
            3 -> "Add the digits: the sum must divide by 3."
            9 -> "Add the digits: the sum must divide by 9."
            4 -> "Check if the last two digits divide by 4."
            else -> "Must be even and have a digit sum divisible by 3."
        }
        return MathQuestionHelpers.buildNumericQuestion(
            prompt = "Which number divides cleanly by $div?",
            correctVal = good,
            minVal = 10,
            maxVal = 1500,
            preferredDistractors = bads.toList(),
            hint = "$good ÷ $div = ${good / div}",
            clue = clueText,
            random = random
        )
    }

    private fun mulDivFractionsWhole(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val den = listOf(5, 7, 8, 9, 10, 11).random(random)
                val num = random.nextInt(1, 3)
                val mult = random.nextInt(2, 4).let { if (num * it >= den) 2 else it }
                val resNum = num * mult
                val correct = MathHardQuestions.formatFraction(resNum, den)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "$num/$den × $mult = ?",
                    correctOption = correct,
                    preferredDistractors = listOf(
                        "$resNum/${(den * mult).coerceAtMost(12)}",
                        "${resNum + 1}/$den",
                        "${(resNum - 1).coerceAtLeast(1)}/$den"
                    ),
                    fallbackDistractors = listOf("1/12", "5/12", "7/12"),
                    hint = "($num × $mult)/$den = $correct",
                    clue = "Multiply only top number $num by $mult; keep $den.",
                    random = random
                )
            }
            1 -> {
                // Divide fraction by whole number where numerator divides cleanly
                val den = listOf(5, 7, 9, 11, 12).random(random)
                val divisor = random.nextInt(2, 4)
                val q = random.nextInt(1, 4).let { if (it * divisor >= den) 1 else it }
                val num = q * divisor
                val correct = MathHardQuestions.formatFraction(q, den)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "$num/$den ÷ $divisor = ?",
                    correctOption = correct,
                    preferredDistractors = listOf(
                        MathHardQuestions.formatFraction(num, (den * divisor).coerceAtMost(12)),
                        "${q + 1}/$den",
                        "${(q + 2).coerceAtMost(den - 1)}/$den"
                    ),
                    fallbackDistractors = listOf("1/11", "3/11", "7/12"),
                    hint = "$num ÷ $divisor = $q → $correct",
                    clue = "Divide the top number $num by $divisor; keep $den.",
                    random = random
                )
            }
            else -> {
                if (random.nextBoolean()) {
                    // Unit fraction divided by small whole keeping den <= 12
                    val den = listOf(2, 3, 4, 5).random(random)
                    val divisor = if (den * 3 <= 12) listOf(2, 3).random(random) else 2
                    val ansDen = den * divisor
                    val correct = "1/$ansDen"
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "1/$den ÷ $divisor = ?",
                        correctOption = correct,
                        preferredDistractors = listOf(
                            "$divisor/$den",
                            "1/${den + divisor}",
                            "1/${(ansDen - 1).coerceAtLeast(2)}"
                        ),
                        hint = "1/$den ÷ $divisor = 1/$ansDen",
                        clue = "Sharing 1/$den into $divisor equal bits multiplies the bottom.",
                        random = random
                    )
                } else {
                    // Mixed/improper result from fraction × whole
                    val den = listOf(3, 4, 5, 6).random(random)
                    val num = random.nextInt(2, den)
                    val mult = random.nextInt(2, 5)
                    val totalNum = num * mult
                    val correct = MathHardQuestions.formatFraction(totalNum, den, allowMixed = true)
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "$num/$den × $mult = ?",
                        correctOption = correct,
                        preferredDistractors = listOf(
                            MathHardQuestions.formatFraction(totalNum + 1, den, allowMixed = true),
                            MathHardQuestions.formatFraction((totalNum - 1).coerceAtLeast(1), den, allowMixed = true),
                            "1/$den"
                        ),
                        fallbackDistractors = listOf("2 1/5", "3 1/4", "1 1/6"),
                        hint = "$totalNum/$den = $correct",
                        clue = "Multiply $num by $mult over $den, then make a mixed number.",
                        random = random
                    )
                }
            }
        }
    }

    private fun mulDivDecimals(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val baseT = random.nextInt(12, 48).let { if (it % 10 == 0) it + 3 else it }
                val mult = random.nextInt(2, 9)
                val ansT = baseT * mult
                val baseStr = MathHardQuestions.formatScaled(baseT, 1)
                val ansStr = MathHardQuestions.formatScaled(ansT, 1)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "$baseStr × $mult = ?",
                    correctOption = ansStr,
                    preferredDistractors = listOf(
                        MathHardQuestions.formatScaled(ansT, 2),
                        MathHardQuestions.formatScaled(ansT + 10, 1),
                        MathHardQuestions.formatScaled((ansT - 10).coerceAtLeast(10), 1)
                    ),
                    hint = "$baseStr × $mult = $ansStr",
                    clue = "Multiply ignoring the dot, then put one decimal place back.",
                    random = random
                )
            }
            1 -> {
                val divisor = random.nextInt(3, 10)
                val qT = random.nextInt(4, 19).let { if (it % 10 == 0) it + 2 else it }
                val dividendT = qT * divisor
                val divStr = MathHardQuestions.formatScaled(dividendT, 1)
                val ansStr = MathHardQuestions.formatScaled(qT, 1)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "$divStr ÷ $divisor = ?",
                    correctOption = ansStr,
                    preferredDistractors = listOf(
                        "$qT",
                        MathHardQuestions.formatScaled(qT + 1, 1),
                        MathHardQuestions.formatScaled((qT - 1).coerceAtLeast(1), 1)
                    ),
                    hint = "$divStr ÷ $divisor = $ansStr",
                    clue = "Divide just like whole numbers, keeping the dot lined up.",
                    random = random
                )
            }
            else -> {
                if (random.nextBoolean()) {
                    val baseH = random.nextInt(125, 475).let { if (it % 10 == 0) it + 5 else it }
                    val mult = random.nextInt(2, 7)
                    val ansH = baseH * mult
                    val baseStr = MathHardQuestions.formatScaled(baseH, 2)
                    val ansStr = MathHardQuestions.formatScaled(ansH, 2)
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "$baseStr × $mult = ?",
                        correctOption = ansStr,
                        preferredDistractors = listOf(
                            MathHardQuestions.formatScaled(ansH, 1),
                            MathHardQuestions.formatScaled(ansH + 10, 2),
                            MathHardQuestions.formatScaled((ansH - 10).coerceAtLeast(10), 2)
                        ),
                        hint = "$baseStr × $mult = $ansStr",
                        clue = "Multiply without the dot, then keep two decimal places.",
                        extraTimerSeconds = 5,
                        random = random
                    )
                } else {
                    val baseT = random.nextInt(13, 89).let { if (it % 10 == 0) it + 4 else it }
                    val baseStr = MathHardQuestions.formatScaled(baseT, 1)
                    val ansStr = MathHardQuestions.formatScaled(baseT, 3)
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "$baseStr ÷ 100 = ?",
                        correctOption = ansStr,
                        preferredDistractors = listOf(
                            MathHardQuestions.formatScaled(baseT, 2),
                            "$baseT",
                            MathHardQuestions.formatScaled(baseT + 10, 3)
                        ),
                        hint = "$baseStr ÷ 100 = $ansStr",
                        clue = "Move the decimal point two places left when dividing by 100.",
                        random = random
                    )
                }
            }
        }
    }
}
