package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import kotlin.random.Random

internal object MathHardRound1NumberSequences {

    fun generate(topicId: String, tier: Int, random: Random): Question = when (topicId) {
        "r1_decimal_place_value" -> decimalPlaceValue(tier, random)
        "r1_rounding_decimals" -> roundingDecimals(tier, random)
        "r1_scale_10_100" -> scale10And100(tier, random)
        "r1_continue_sequence" -> continueSequence(tier, random)
        "r1_missing_sequence" -> missingSequence(tier, random)
        "r1_squares_cubes_primes" -> squaresCubesPrimes(tier, random)
        "r1_common_factors_multiples" -> commonFactorsMultiples(tier, random)
        "r1_negative_number_line" -> negativeNumberLine(tier, random)
        "r1_unknown_letter" -> unknownLetter(tier, random)
        else -> orderOfOperations(tier, random)
    }

    private fun decimalPlaceValue(tier: Int, random: Random): Question {
        val whole = random.nextInt(1, 9)
        val digits = (1..9).shuffled(random).take(3)
        val d1 = digits[0]
        val d2 = digits[1]
        val d3 = digits[2]
        return when (tier) {
            0 -> {
                val askHundredths = random.nextBoolean()
                val targetDigit = if (askHundredths) d2 else d1
                val correct = if (askHundredths) "0.0$targetDigit" else "0.$targetDigit"
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Value of $targetDigit in $whole.$d1$d2?",
                    correctOption = correct,
                    preferredDistractors = listOf(
                        if (askHundredths) "0.$targetDigit" else "0.0$targetDigit",
                        "0.00$targetDigit",
                        "$targetDigit"
                    ),
                    hint = "$whole.$d1$d2 → $correct",
                    clue = "First spot past the dot is tenths; second is hundredths.",
                    random = random
                )
            }
            1 -> {
                val askThousandths = random.nextBoolean()
                val targetDigit = if (askThousandths) d3 else d2
                val correct = if (askThousandths) "0.00$targetDigit" else "0.0$targetDigit"
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Value of $targetDigit in $whole.$d1$d2$d3?",
                    correctOption = correct,
                    preferredDistractors = listOf(
                        "0.$targetDigit",
                        if (askThousandths) "0.0$targetDigit" else "0.00$targetDigit",
                        "$targetDigit"
                    ),
                    hint = "$whole.$d1$d2$d3 → $correct",
                    clue = "Count right from the dot: tenths, hundredths, thousandths.",
                    random = random
                )
            }
            else -> {
                // Zero in tenths or hundredths place
                val zeroTenths = random.nextBoolean()
                val numStr = if (zeroTenths) "$whole.0$d2$d3" else "$whole.${d1}0$d3"
                val askThousandths = random.nextBoolean() || !zeroTenths
                val targetDigit = if (askThousandths) d3 else d2
                val correct = if (askThousandths) "0.00$targetDigit" else "0.0$targetDigit"
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Value of $targetDigit in $numStr?",
                    correctOption = correct,
                    preferredDistractors = listOf(
                        "0.$targetDigit",
                        if (askThousandths) "0.0$targetDigit" else "0.00$targetDigit",
                        "${targetDigit}0",
                        "$targetDigit"
                    ),
                    hint = "$numStr → $correct",
                    clue = "Count tenths, hundredths, thousandths after the point.",
                    random = random
                )
            }
        }
    }

    private fun roundingDecimals(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val whole = random.nextInt(2, 18)
                val tenths = (1..9).filter { it != 5 }.random(random)
                val hundredths = random.nextInt(1, 9)
                val rounded = if (tenths >= 5) whole + 1 else whole
                val wrongWay = if (tenths >= 5) whole else whole + 1
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Round $whole.$tenths$hundredths to nearest whole:",
                    correctOption = "$rounded",
                    preferredDistractors = listOf("$wrongWay", "$whole.$tenths", "${rounded + 1}"),
                    fallbackDistractors = listOf("${(rounded - 1).coerceAtLeast(1)}", "$whole.5"),
                    hint = "Look at tenths ($tenths) → $rounded",
                    clue = "Check the tenths digit: round up at five or more.",
                    random = random
                )
            }
            1 -> {
                // Nearest tenth
                val whole = random.nextInt(1, 9)
                val tenths = random.nextInt(1, 9)
                val hundredths = (1..9).filter { it != 5 }.random(random)
                val up = hundredths >= 5
                val roundedScaled = whole * 10 + tenths + if (up) 1 else 0
                val wrongScaled = whole * 10 + tenths + if (up) 0 else 1
                val correct = MathHardQuestions.formatScaled(roundedScaled, 1)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Round $whole.$tenths$hundredths to nearest tenth:",
                    correctOption = correct,
                    preferredDistractors = listOf(
                        MathHardQuestions.formatScaled(wrongScaled, 1),
                        "$whole",
                        "$whole.${tenths + 1}$hundredths"
                    ),
                    fallbackDistractors = listOf("${whole + 1}", "$whole.5"),
                    hint = "Hundredths is $hundredths → $correct",
                    clue = "Look at the hundredths digit to round up or stay.",
                    random = random
                )
            }
            else -> {
                // 3 dp to nearest hundredth
                val whole = random.nextInt(1, 9)
                val t = random.nextInt(1, 9)
                val h = random.nextInt(1, 9)
                val th = (1..9).filter { it != 5 }.random(random)
                val up = th >= 5
                val roundedScaled = whole * 100 + t * 10 + h + if (up) 1 else 0
                val wrongScaled = whole * 100 + t * 10 + h + if (up) 0 else 1
                val correct = MathHardQuestions.formatScaled(roundedScaled, 2)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Round $whole.$t$h$th to nearest hundredth:",
                    correctOption = correct,
                    preferredDistractors = listOf(
                        MathHardQuestions.formatScaled(wrongScaled, 2),
                        "$whole.$t",
                        "$whole.${t + 1}"
                    ),
                    fallbackDistractors = listOf("${whole + 1}", "$whole.$t$h"),
                    hint = "Thousandths is $th → $correct",
                    clue = "Check the thousandths digit to round up or keep.",
                    random = random
                )
            }
        }
    }

    private fun scale10And100(tier: Int, random: Random): Question {
        val bigger = random.nextBoolean()
        return when (tier) {
            0 -> {
                val baseTenths = random.nextInt(12, 95).let { if (it % 10 == 0) it + 3 else it }
                val baseStr = MathHardQuestions.formatScaled(baseTenths, 1)
                if (bigger) {
                    val ans = baseTenths
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Make $baseStr 10 times bigger:",
                        correctOption = "$ans",
                        preferredDistractors = listOf("${ans * 10}", "0.$ans", "${ans + 10}"),
                        hint = "$baseStr × 10 = $ans",
                        clue = "Shift the decimal point one place right to grow.",
                        random = random
                    )
                } else {
                    val whole = random.nextInt(12, 96)
                    val ansStr = MathHardQuestions.formatScaled(whole, 1)
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Make $whole 10 times smaller:",
                        correctOption = ansStr,
                        preferredDistractors = listOf(
                            MathHardQuestions.formatScaled(whole, 2),
                            "${whole * 10}",
                            MathHardQuestions.formatScaled(whole + 10, 1)
                        ),
                        hint = "$whole ÷ 10 = $ansStr",
                        clue = "Move the decimal point one place left to shrink.",
                        random = random
                    )
                }
            }
            1 -> {
                val baseHundredths = random.nextInt(125, 895).let { if (it % 10 == 0) it + 4 else it }
                val baseStr = MathHardQuestions.formatScaled(baseHundredths, 2)
                if (bigger) {
                    val ansStr = MathHardQuestions.formatScaled(baseHundredths, 1)
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Make $baseStr 10 times bigger:",
                        correctOption = ansStr,
                        preferredDistractors = listOf(
                            "$baseHundredths",
                            MathHardQuestions.formatScaled(baseHundredths, 3),
                            MathHardQuestions.formatScaled(baseHundredths + 10, 1)
                        ),
                        hint = "$baseStr × 10 = $ansStr",
                        clue = "Shift the decimal point one place to the right.",
                        random = random
                    )
                } else {
                    val whole = random.nextInt(14, 98).let { if (it % 10 == 0) it + 5 else it }
                    val ansStr = MathHardQuestions.formatScaled(whole, 2)
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Make $whole 100 times smaller:",
                        correctOption = ansStr,
                        preferredDistractors = listOf(
                            MathHardQuestions.formatScaled(whole, 1),
                            MathHardQuestions.formatScaled(whole, 3),
                            "${whole * 100}"
                        ),
                        hint = "$whole ÷ 100 = $ansStr",
                        clue = "Slide digits two places right past the decimal point.",
                        random = random
                    )
                }
            }
            else -> {
                if (bigger) {
                    val baseThousandths = random.nextInt(1245, 7895).let { if (it % 10 == 0) it + 3 else it }
                    val baseStr = MathHardQuestions.formatScaled(baseThousandths, 3)
                    val ansStr = MathHardQuestions.formatScaled(baseThousandths, 1)
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Make $baseStr 100 times bigger:",
                        correctOption = ansStr,
                        preferredDistractors = listOf(
                            MathHardQuestions.formatScaled(baseThousandths, 2),
                            "$baseThousandths",
                            MathHardQuestions.formatScaled(baseThousandths + 100, 1)
                        ),
                        hint = "$baseStr × 100 = $ansStr",
                        clue = "Move the decimal point two places to the right.",
                        random = random
                    )
                } else {
                    val baseTenths = random.nextInt(14, 96).let { if (it % 10 == 0) it + 7 else it }
                    val baseStr = MathHardQuestions.formatScaled(baseTenths, 1)
                    val ansStr = MathHardQuestions.formatScaled(baseTenths, 3)
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Make $baseStr 100 times smaller:",
                        correctOption = ansStr,
                        preferredDistractors = listOf(
                            MathHardQuestions.formatScaled(baseTenths, 2),
                            "$baseTenths",
                            MathHardQuestions.formatScaled(baseTenths + 10, 3)
                        ),
                        hint = "$baseStr ÷ 100 = $ansStr",
                        clue = "Shift the decimal point two places to the left.",
                        random = random
                    )
                }
            }
        }
    }

    private fun continueSequence(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val start = random.nextInt(3, 18)
                val step = random.nextInt(4, 9)
                val add = random.nextBoolean()
                val actualStart = if (add) start else start + step * 5
                val sign = if (add) 1 else -1
                val t4 = actualStart + 3 * sign * step
                val t3 = actualStart + 2 * sign * step
                val t5 = actualStart + 4 * sign * step
                val verb = if (add) "add $step" else "subtract $step"
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Start at $actualStart, $verb each time. 4th term?",
                    correctVal = t4,
                    minVal = 1,
                    maxVal = 200,
                    preferredDistractors = listOf(t3, t5, t4 + step, (t4 - 1).coerceAtLeast(1)),
                    hint = "$actualStart → $t4",
                    clue = if (add) {
                        "Jump forward by $step three times from $actualStart."
                    } else {
                        "Step back by $step three times from $actualStart."
                    },
                    random = random
                )
            }
            1 -> {
                // Decimal addition sequence
                val startTenths = random.nextInt(11, 29)
                val stepTenths = random.nextInt(3, 8)
                val t4 = startTenths + 3 * stepTenths
                val startStr = MathHardQuestions.formatScaled(startTenths, 1)
                val stepStr = MathHardQuestions.formatScaled(stepTenths, 1)
                val ansStr = MathHardQuestions.formatScaled(t4, 1)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Start at $startStr, add $stepStr each time. 4th term?",
                    correctOption = ansStr,
                    preferredDistractors = listOf(
                        MathHardQuestions.formatScaled(startTenths + 2 * stepTenths, 1),
                        MathHardQuestions.formatScaled(startTenths + 4 * stepTenths, 1),
                        MathHardQuestions.formatScaled(t4 + 1, 1)
                    ),
                    hint = "$startStr + 3 × $stepStr = $ansStr",
                    clue = "Add $stepStr three times from $startStr to reach the 4th term.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
            else -> {
                // Decimal subtraction or 2-dp step
                val stepH = listOf(25, 50, 75, 15, 35).random(random)
                val startH = stepH * 5 + random.nextInt(40, 180)
                val t4 = startH - 3 * stepH
                val startStr = MathHardQuestions.formatScaled(startH, 2)
                val stepStr = MathHardQuestions.formatScaled(stepH, 2)
                val ansStr = MathHardQuestions.formatScaled(t4, 2)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Start at $startStr, subtract $stepStr each time. 4th term?",
                    correctOption = ansStr,
                    preferredDistractors = listOf(
                        MathHardQuestions.formatScaled(startH - 2 * stepH, 2),
                        MathHardQuestions.formatScaled(startH - 4 * stepH, 2),
                        MathHardQuestions.formatScaled(t4 + 10, 2)
                    ),
                    hint = "$startStr − 3 × $stepStr = $ansStr",
                    clue = "Take away $stepStr three times from $startStr.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun missingSequence(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val start = random.nextInt(5, 25)
                val step = random.nextInt(4, 12)
                val seq = (0..4).map { start + it * step }
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "${seq[0]}, ${seq[1]}, ___, ${seq[3]}, ${seq[4]}",
                    correctVal = seq[2],
                    minVal = 1,
                    maxVal = 200,
                    preferredDistractors = listOf(seq[2] + 1, seq[2] - 1, seq[2] + step, seq[1] + 2),
                    hint = "Add $step → ${seq[2]}",
                    clue = "Find the jump from ${seq[0]} to ${seq[1]}, then add it to ${seq[1]}.",
                    random = random
                )
            }
            1 -> {
                val step = random.nextInt(6, 14)
                val start = step * 5 + random.nextInt(8, 25)
                val seq = (0..4).map { start - it * step }
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "${seq[0]}, ${seq[1]}, ___, ${seq[3]}, ${seq[4]}",
                    correctVal = seq[2],
                    minVal = 1,
                    maxVal = 200,
                    preferredDistractors = listOf(seq[2] + step, seq[2] - step, seq[2] + 2, (seq[2] - 2).coerceAtLeast(1)),
                    hint = "Subtract $step → ${seq[2]}",
                    clue = "See how much it drops from ${seq[0]} to ${seq[1]}, then drop again.",
                    random = random
                )
            }
            else -> {
                val startT = random.nextInt(12, 35)
                val stepT = random.nextInt(4, 9)
                val seq = (0..4).map { MathHardQuestions.formatScaled(startT + it * stepT, 1) }
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "${seq[0]}, ${seq[1]}, ___, ${seq[3]}, ${seq[4]}",
                    correctOption = seq[2],
                    preferredDistractors = listOf(
                        MathHardQuestions.formatScaled(startT + 2 * stepT + 1, 1),
                        MathHardQuestions.formatScaled(startT + 2 * stepT - 1, 1),
                        MathHardQuestions.formatScaled(startT + 2 * stepT + stepT, 1)
                    ),
                    hint = "Step +${MathHardQuestions.formatScaled(stepT, 1)} → ${seq[2]}",
                    clue = "Check the gap between ${seq[0]} and ${seq[1]} and step forward.",
                    random = random
                )
            }
        }
    }

    private fun squaresCubesPrimes(tier: Int, random: Random): Question {
        val primes = listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47)
        val squares = listOf(4, 9, 16, 25, 36, 49, 64, 81, 100, 121, 144)
        val cubes = listOf(8, 27, 64, 125)
        return when (tier) {
            0 -> {
                if (random.nextBoolean()) {
                    val p = primes.filter { it <= 31 }.random(random)
                    val nonPrimes = (4..32).filter { it !in primes }.shuffled(random)
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "Which is a prime number?",
                        correctVal = p,
                        minVal = 2,
                        maxVal = 40,
                        preferredDistractors = nonPrimes.take(4),
                        hint = "$p has only 2 factors",
                        clue = "A prime has just two factors: one and itself.",
                        random = random
                    )
                } else {
                    val n = random.nextInt(4, 12)
                    val sq = n * n
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "What is $n²?",
                        correctVal = sq,
                        minVal = 4,
                        maxVal = 200,
                        preferredDistractors = listOf(n * 2, sq + n, (sq - n).coerceAtLeast(2)),
                        hint = "$n × $n = $sq",
                        clue = "Squared means multiply $n by itself once.",
                        random = random
                    )
                }
            }
            1 -> {
                if (random.nextBoolean()) {
                    val c = cubes.random(random)
                    val nonCubes = listOf(9, 12, 16, 18, 25, 36, 49, 81, 100).shuffled(random)
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "Which is a cube number?",
                        correctVal = c,
                        minVal = 2,
                        maxVal = 150,
                        preferredDistractors = nonCubes.take(4),
                        hint = "Cube number = $c",
                        clue = "A cube number multiplies a whole number three times.",
                        random = random
                    )
                } else {
                    val n = random.nextInt(2, 6)
                    val cube = n * n * n
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "What is $n³?",
                        correctVal = cube,
                        minVal = 2,
                        maxVal = 200,
                        preferredDistractors = listOf(n * n, n * 3, cube + n),
                        hint = "$n × $n × $n = $cube",
                        clue = "Multiply $n × $n × $n to find the cube.",
                        random = random
                    )
                }
            }
            else -> {
                if (random.nextBoolean()) {
                    val a = random.nextInt(3, 8)
                    val b = random.nextInt(2, 5)
                    val ans = a * a + b * b * b
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$a² + $b³ = ?",
                        correctVal = ans,
                        minVal = 10,
                        maxVal = 200,
                        preferredDistractors = listOf(a * 2 + b * 3, a * a + b * b, ans + 4, (ans - 4).coerceAtLeast(5)),
                        hint = "${a * a} + ${b * b * b} = $ans",
                        clue = "Work out $a × $a first, then add $b × $b × $b.",
                        extraTimerSeconds = 5,
                        random = random
                    )
                } else {
                    val p = primes.filter { it in 29..47 }.random(random)
                    val nonPrimes = (28..50).filter { it !in primes }.shuffled(random)
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "Which prime is between 28 and 50?",
                        correctVal = p,
                        minVal = 28,
                        maxVal = 50,
                        preferredDistractors = nonPrimes.take(4),
                        hint = "$p has only 2 factors",
                        clue = "Test which number cannot divide evenly by two, three, five, or seven.",
                        random = random
                    )
                }
            }
        }
    }

    private fun commonFactorsMultiples(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                // Common factor of two numbers (only 1 valid option > 1)
                val pairs = listOf(
                    Triple(12, 18, 6),
                    Triple(15, 25, 5),
                    Triple(14, 21, 7),
                    Triple(16, 24, 8),
                    Triple(18, 27, 9),
                    Triple(10, 25, 5)
                )
                val (a, b, cf) = pairs.random(random)
                val wrongs = (3..12).filter { a % it != 0 || b % it != 0 }.shuffled(random)
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Common factor (> 1) of $a and $b?",
                    correctVal = cf,
                    minVal = 2,
                    maxVal = 20,
                    preferredDistractors = wrongs.take(4),
                    hint = "$cf divides $a and $b",
                    clue = "Find a whole number that divides cleanly into $a and $b.",
                    random = random
                )
            }
            1 -> {
                // Smallest common multiple (LCM) up to 50
                val pairs = listOf(
                    4 to 6, 6 to 8, 4 to 10, 6 to 9, 5 to 6, 3 to 8, 6 to 10, 8 to 12
                )
                val (a, b) = pairs.random(random)
                val ans = MathHardQuestions.lcm(a, b)
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Smallest common multiple of $a and $b?",
                    correctVal = ans,
                    minVal = 6,
                    maxVal = 80,
                    preferredDistractors = listOf(a * b, a + b, ans * 2, ans + a, (ans - 2).coerceAtLeast(2))
                        .filter { it != ans && (it % a != 0 || it % b != 0 || it > ans) },
                    hint = "First multiple of both = $ans",
                    clue = "List multiples of $a and $b to find their first match.",
                    random = random
                )
            }
            else -> {
                // Greatest common factor of two numbers up to 50
                val pairs = listOf(
                    Triple(24, 36, 12),
                    Triple(18, 30, 6),
                    Triple(32, 48, 16),
                    Triple(28, 42, 14),
                    Triple(27, 45, 9),
                    Triple(20, 45, 5)
                )
                val (a, b, gcf) = pairs.random(random)
                val lowerCommon = (2 until gcf).filter { a % it == 0 && b % it == 0 }
                val distractors = (lowerCommon + listOf(gcf * 2, gcf + 2, gcf + 1)).filter { it != gcf }
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Greatest common factor of $a and $b?",
                    correctVal = gcf,
                    minVal = 2,
                    maxVal = 50,
                    preferredDistractors = distractors,
                    hint = "Largest factor of both = $gcf",
                    clue = "Find the biggest number dividing both $a and $b evenly.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun negativeNumberLine(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val target = random.nextInt(-9, 0)
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Which number is marked?",
                    correctVal = target,
                    minVal = -10,
                    maxVal = 10,
                    allowNegative = true,
                    preferredDistractors = listOf(-target, target - 1, target + 1, target - 2),
                    questionType = QuestionType.NUMBER_LINE,
                    visual = QuestionVisual.NumberLine(min = -10, max = 10, step = 2, target = target),
                    hint = "Marked at $target",
                    clue = "Count steps to the left below zero on the line.",
                    random = random
                )
            }
            1 -> {
                val start = random.nextInt(-8, -1)
                val add = (-start) + random.nextInt(1, 6)
                val end = start + add
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "$start + $add = ?",
                    correctVal = end,
                    minVal = -10,
                    maxVal = 10,
                    allowNegative = true,
                    preferredDistractors = listOf(-end, end + 1, end - 1, start - add),
                    questionType = QuestionType.NUMBER_LINE,
                    visual = QuestionVisual.NumberLine(
                        min = -10,
                        max = 10,
                        step = 2,
                        target = end,
                        jumpFrom = start,
                        jumpTo = end
                    ),
                    hint = "$start + $add = $end",
                    clue = "Start at $start and hop $add steps right toward zero.",
                    random = random
                )
            }
            else -> {
                val startTemp = random.nextInt(-8, -1)
                val rise = (-startTemp) + random.nextInt(2, 7)
                val endTemp = startTemp + rise
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Sea temp is ${startTemp}°C and rises ${rise}°C. Now?",
                    correctOption = "${endTemp}°C",
                    preferredDistractors = listOf(
                        "${endTemp - 2}°C",
                        "${endTemp + 2}°C",
                        "${startTemp - rise}°C",
                        "${-endTemp}°C"
                    ),
                    questionType = QuestionType.NUMBER_LINE,
                    visual = QuestionVisual.NumberLine(
                        min = -10,
                        max = 10,
                        step = 2,
                        target = endTemp,
                        jumpFrom = startTemp,
                        jumpTo = endTemp
                    ),
                    hint = "$startTemp + $rise = $endTemp°C",
                    clue = "Begin at ${startTemp}°C and climb ${rise} degrees warmer.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun unknownLetter(tier: Int, random: Random): Question {
        val letters = listOf("n", "x", "a", "k")
        val letter = letters.random(random)
        return when (tier) {
            0 -> {
                val n = random.nextInt(4, 18)
                val b = random.nextInt(5, 16)
                val total = n + b
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "$letter + $b = $total. Find $letter:",
                    correctVal = n,
                    minVal = 1,
                    maxVal = 40,
                    preferredDistractors = listOf(total + b, n + 1, (n - 1).coerceAtLeast(1), b),
                    hint = "$total − $b = $n",
                    clue = "Subtract $b from $total to uncover $letter.",
                    random = random
                )
            }
            1 -> {
                val a = random.nextInt(3, 11)
                val n = random.nextInt(3, 12)
                val prod = a * n
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "$a × $letter = $prod. Find $letter:",
                    correctVal = n,
                    minVal = 1,
                    maxVal = 30,
                    preferredDistractors = listOf(prod - a, n + 1, (n - 1).coerceAtLeast(1), a),
                    hint = "$prod ÷ $a = $n",
                    clue = "Divide $prod by $a to find what $letter stands for.",
                    random = random
                )
            }
            else -> {
                val a = random.nextInt(2, 6)
                val n = random.nextInt(3, 11)
                val b = random.nextInt(3, 12)
                val rhs = a * n + b
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "$a$letter + $b = $rhs. Find $letter:",
                    correctVal = n,
                    minVal = 1,
                    maxVal = 30,
                    preferredDistractors = listOf((rhs + b) / a, n + 1, (n - 1).coerceAtLeast(1), rhs - b),
                    hint = "($rhs − $b) ÷ $a = $n",
                    clue = "First take $b from $rhs, then divide by $a.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun orderOfOperations(tier: Int, random: Random): Question {
        val a = random.nextInt(2, 8)
        val b = random.nextInt(3, 9)
        val c = random.nextInt(2, 7)
        return when (tier) {
            0 -> {
                val ans = a * (b + c)
                val noBracketsTrap = a * b + c
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "$a × ($b + $c) = ?",
                    correctVal = ans,
                    minVal = 4,
                    maxVal = 150,
                    preferredDistractors = listOf(noBracketsTrap, a + b + c, ans + a),
                    hint = "$a × ${b + c} = $ans",
                    clue = "Add inside the brackets first, then multiply by $a.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
            1 -> {
                val ans = (a + b) * c
                val trap = a + b * c
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "($a + $b) × $c = ?",
                    correctVal = ans,
                    minVal = 4,
                    maxVal = 150,
                    preferredDistractors = listOf(trap, a * c + b, ans + c),
                    hint = "${a + b} × $c = $ans",
                    clue = "Solve inside the brackets first, then multiply by $c.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
            else -> {
                val d = random.nextInt(2, 5)
                val inner = b + c
                val base = a * inner + random.nextInt(4, 15)
                val ans = base - d * inner
                val useAdd = ans < 1
                val prompt = if (useAdd) "$a + $d × ($b + $c) = ?" else "$base - $d × ($b + $c) = ?"
                val finalAns = if (useAdd) a + d * inner else ans
                val trap = if (useAdd) (a + d) * inner else (base - d) * inner
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = prompt,
                    correctVal = finalAns,
                    minVal = 1,
                    maxVal = 200,
                    preferredDistractors = listOf(trap.coerceAtLeast(1), finalAns + d, (finalAns - d).coerceAtLeast(1)),
                    hint = if (useAdd) "$a + ${d * inner} = $finalAns" else "$base − ${d * inner} = $finalAns",
                    clue = "Work out the brackets first, multiply by $d, then finish.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }
}
