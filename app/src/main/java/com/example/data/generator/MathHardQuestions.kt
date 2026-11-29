package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random

internal object MathHardQuestions {

    fun generate(roundInLevel: Int, tier: Int, random: Random = Random.Default): Question {
        return when (roundInLevel.coerceIn(1, 4)) {
            1 -> generateRound1(tier, random)
            2 -> generateRound2(tier, random)
            3 -> generateRound3(tier, random)
            else -> generateRound4(tier, random)
        }
    }

    // Round 1: Numbers to 1,000,000 (place value, expanded, compare/order, round 10/100/1000), decimals to hundredths (+/-/x10/÷100), negatives & temperature
    private fun generateRound1(tier: Int, random: Random): Question {
        return when (random.nextInt(5)) {
            0 -> {
                // Big numbers to 1,000,000: place value, expanded form, or order 3 big numbers
                val digits = (1..9).shuffled(random).take(6)
                val num = digits[0] * 100_000 + digits[1] * 10_000 + digits[2] * 1000 + digits[3] * 100 + digits[4] * 10 + digits[5]
                when (random.nextInt(3)) {
                    0 -> {
                        val placeIdx = when (tier) {
                            0 -> random.nextInt(2, 5)
                            1 -> random.nextInt(1, 4)
                            else -> random.nextInt(0, 3)
                        }
                        val mults = listOf(100_000, 10_000, 1_000, 100, 10, 1)
                        val d = digits[placeIdx]
                        val ans = d * mults[placeIdx]
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Value of $d in ${formatWithCommas(num)}?",
                            correctVal = ans,
                            minVal = 1,
                            maxVal = 999_999,
                            preferredDistractors = listOf(
                                d * mults[(placeIdx + 1) % 6],
                                d * mults[(placeIdx + 5) % 6],
                                d
                            ),
                            random = random
                        )
                    }
                    1 -> {
                        // Expanded form (clean 4 non-zero terms)
                        val d1 = digits[0] * 100_000
                        val d2 = digits[1] * 10_000
                        val d3 = digits[2] * 1_000
                        val d4 = digits[3] * 100
                        val total = d1 + d2 + d3 + d4
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "$d1 + $d2 + $d3 + $d4 = ?",
                            correctVal = total,
                            minVal = 100_000,
                            maxVal = 999_999,
                            preferredDistractors = listOf(
                                total + 1000,
                                total - 1000,
                                digits[0] * 100_000 + digits[2] * 10_000 + digits[1] * 1_000 + d4
                            ),
                            random = random
                        )
                    }
                    else -> {
                        // Order three 5/6-digit numbers
                        val base = random.nextInt(120, 850) * 1000
                        val nums = listOf(
                            base + random.nextInt(10, 290),
                            base + random.nextInt(310, 590),
                            base + random.nextInt(610, 950)
                        )
                        val (a, b, c) = nums.sorted()
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Order smallest to largest:",
                            correctOption = "$a, $b, $c",
                            distractorPool = listOf("$c, $b, $a", "$b, $a, $c", "$a, $c, $b"),
                            random = random
                        )
                    }
                }
            }
            1 -> {
                // Round to nearest 10, 100, or 1000
                val unit = when (tier) {
                    0 -> listOf(10, 100).random(random)
                    1 -> 1000
                    else -> listOf(100, 1000).random(random)
                }
                val num = random.nextInt(12_340, 248_765)
                val rem = num % unit
                val rounded = if (rem >= unit / 2) num - rem + unit else num - rem
                val otherDir = if (rem >= unit / 2) num - rem else num - rem + unit
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Round ${formatWithCommas(num)} to nearest $unit:",
                    correctVal = rounded,
                    minVal = unit,
                    maxVal = 1_000_000,
                    preferredDistractors = listOf(otherDir, rounded + unit, (rounded - unit).coerceAtLeast(unit)),
                    random = random
                )
            }
            2 -> {
                // Decimals to hundredths: place value, ordering, or add/subtract
                when (random.nextInt(3)) {
                    0 -> {
                        val whole = random.nextInt(1, 9)
                        val tenths = random.nextInt(1, 9)
                        var hundredths = random.nextInt(1, 9)
                        if (hundredths == tenths) hundredths = (hundredths % 8) + 1
                        val askHundredths = tier > 0 && random.nextBoolean()
                        val digit = if (askHundredths) hundredths else tenths
                        val correct = if (askHundredths) "0.0$digit" else "0.$digit"
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Value of $digit in $whole.$tenths$hundredths?",
                            correctOption = correct,
                            distractorPool = listOf(
                                if (askHundredths) "0.$digit" else "0.0$digit",
                                "$digit",
                                "${digit}0",
                                "0.00$digit"
                            ),
                            random = random
                        )
                    }
                    1 -> {
                        val baseT = random.nextInt(1, 8)
                        val a = formatHundredths(baseT * 10 + 4)
                        val b = formatTenths(baseT)
                        val c = formatHundredths(baseT * 10 + 45)
                        // e.g. 0.30, 0.34, 0.75 (strictly ordered)
                        val sorted = listOf(b, a, c)
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Order decimals smallest first:",
                            correctOption = "${sorted[0]}, ${sorted[1]}, ${sorted[2]}",
                            distractorPool = listOf(
                                "${sorted[2]}, ${sorted[1]}, ${sorted[0]}",
                                "${sorted[1]}, ${sorted[0]}, ${sorted[2]}",
                                "${sorted[0]}, ${sorted[2]}, ${sorted[1]}"
                            ),
                            random = random
                        )
                    }
                    else -> {
                        // Add or subtract 1- or 2-decimal-place numbers
                        val a = random.nextInt(245, 785) // 2.45 .. 7.85
                        val b = random.nextInt(115, 225)
                        if (random.nextBoolean()) {
                            val sum = a + b
                            MathQuestionHelpers.buildStringQuestion(
                                prompt = "${formatHundredths(a)} + ${formatHundredths(b)} = ?",
                                correctOption = formatHundredths(sum),
                                distractorPool = listOf(
                                    formatHundredths(sum + 10),
                                    formatHundredths((sum - 10).coerceAtLeast(10)),
                                    formatHundredths(sum + 100),
                                    formatHundredths(sum + 1)
                                ),
                                random = random
                            )
                        } else {
                            val diff = a - b
                            MathQuestionHelpers.buildStringQuestion(
                                prompt = "${formatHundredths(a)} - ${formatHundredths(b)} = ?",
                                correctOption = formatHundredths(diff),
                                distractorPool = listOf(
                                    formatHundredths(diff + 10),
                                    formatHundredths((diff - 10).coerceAtLeast(5)),
                                    formatHundredths(diff + 100),
                                    formatHundredths(diff + 1)
                                ),
                                random = random
                            )
                        }
                    }
                }
            }
            3 -> {
                // Multiply or divide decimals & whole numbers by 10 and 100
                val factor = listOf(10, 100).random(random)
                if (random.nextBoolean()) {
                    val tenths = random.nextInt(12, 89)
                    val decimalStr = formatTenths(tenths)
                    val ans = if (factor == 10) tenths else tenths * 10
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$decimalStr × $factor = ?",
                        correctVal = ans,
                        minVal = 10,
                        maxVal = 10_000,
                        preferredDistractors = listOf(ans * 10, (ans / 10).coerceAtLeast(1), ans + 10),
                        random = random
                    )
                } else {
                    val base = random.nextInt(14, 96)
                    val correct = if (factor == 10) formatTenths(base) else formatHundredths(base)
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "$base ÷ $factor = ?",
                        correctOption = correct,
                        distractorPool = listOf(
                            if (factor == 10) formatHundredths(base) else formatTenths(base),
                            "${base * 10}",
                            formatHundredths(base + 10),
                            formatTenths(base + 1)
                        ),
                        random = random
                    )
                }
            }
            else -> {
                // Negative numbers on drawn number line & temperature changes
                if (random.nextBoolean()) {
                    val startTemp = random.nextInt(1, 7)
                    val drop = startTemp + random.nextInt(2, 7)
                    val endTemp = startTemp - drop
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Sea temp is ${startTemp}°C and drops ${drop}°C. Now?",
                        correctOption = "${endTemp}°C",
                        distractorPool = listOf(
                            "${-endTemp}°C",
                            "${endTemp - 1}°C",
                            "${endTemp + 2}°C",
                            "${startTemp + drop}°C"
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
                        random = random
                    )
                } else {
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
                        random = random
                    )
                }
            }
        }
    }

    // Round 2: Add/sub up to 6 digits, multiply 2/3-digit by 1/2-digit, divide with/without remainders, factors, multiples, primes to 30, squares, order of operations with brackets
    private fun generateRound2(tier: Int, random: Random): Question {
        return when (random.nextInt(6)) {
            0 -> {
                // Add & subtract up to 6 digits
                val (minN, maxN) = when (tier) {
                    0 -> 1200 to 6500
                    1 -> 12_000 to 65_000
                    else -> 120_000 to 480_000
                }
                val a = random.nextInt(minN, maxN)
                val b = random.nextInt(minN / 2, maxN / 2)
                if (random.nextBoolean()) {
                    val sum = a + b
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "${formatWithCommas(a)} + ${formatWithCommas(b)} = ?",
                        correctVal = sum,
                        minVal = minN,
                        maxVal = 999_999,
                        preferredDistractors = listOf(sum + 100, sum - 100, sum + 1000, sum - 10),
                        random = random
                    )
                } else {
                    val big = maxOf(a, b) + 1250
                    val small = minOf(a, b)
                    val diff = big - small
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "${formatWithCommas(big)} - ${formatWithCommas(small)} = ?",
                        correctVal = diff,
                        minVal = 100,
                        maxVal = 999_999,
                        preferredDistractors = listOf(diff + 100, (diff - 100).coerceAtLeast(10), diff + 1000, diff + 10),
                        random = random
                    )
                }
            }
            1 -> {
                // Multiply 2- or 3-digit by 1-digit or 2-digit
                val (a, b) = when (tier) {
                    0 -> random.nextInt(14, 48) to random.nextInt(3, 9)
                    1 -> random.nextInt(112, 345) to random.nextInt(3, 9)
                    else -> random.nextInt(14, 48) to random.nextInt(12, 29)
                }
                val product = a * b
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "$a × $b = ?",
                    correctVal = product,
                    minVal = 20,
                    maxVal = 10_000,
                    preferredDistractors = listOf(product + 10, (product - 10).coerceAtLeast(20), product + b, (product - b).coerceAtLeast(20)),
                    random = random
                )
            }
            2 -> {
                // Divide with and without remainders
                if (tier == 0 || random.nextBoolean()) {
                    val divisor = random.nextInt(3, 10)
                    val quotient = random.nextInt(12, 48)
                    val dividend = divisor * quotient
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$dividend ÷ $divisor = ?",
                        correctVal = quotient,
                        minVal = 2,
                        maxVal = 100,
                        preferredDistractors = listOf(quotient + 1, quotient - 1, quotient + 2, quotient + divisor),
                        random = random
                    )
                } else {
                    val divisor = random.nextInt(4, 10)
                    val quotient = random.nextInt(8, 25)
                    val remainder = random.nextInt(1, divisor)
                    val dividend = divisor * quotient + remainder
                    val altRem1 = (remainder % (divisor - 1)) + 1
                    val altRem = if (altRem1 == remainder) ((remainder % divisor) + 1).coerceAtMost(divisor - 1) else altRem1
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "$dividend ÷ $divisor = ?",
                        correctOption = "$quotient r $remainder",
                        distractorPool = listOf(
                            "$quotient r $altRem",
                            "${quotient + 1} r $remainder",
                            "${(quotient - 1).coerceAtLeast(1)} r $remainder",
                            "$quotient r ${remainder + 2}"
                        ),
                        random = random
                    )
                }
            }
            3 -> {
                // Factors, multiples, or prime numbers up to 30
                when (random.nextInt(3)) {
                    0 -> {
                        val primes = listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29)
                        val composites = listOf(4, 6, 8, 9, 10, 12, 14, 15, 16, 18, 20, 21, 22, 24, 25, 26, 27, 28, 30)
                        val correctPrime = primes.random(random)
                        val wrongComps = composites.shuffled(random).take(3)
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Which is a prime number?",
                            correctVal = correctPrime,
                            minVal = 2,
                            maxVal = 30,
                            preferredDistractors = wrongComps,
                            random = random
                        )
                    }
                    1 -> {
                        val base = random.nextInt(4, 12)
                        val mult = base * random.nextInt(3, 11)
                        val distractors = listOf(mult + 1, mult - 1, mult + 2, mult + base - 1)
                            .filter { it % base != 0 && it > 0 }
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Which is a multiple of $base?",
                            correctVal = mult,
                            minVal = 4,
                            maxVal = 140,
                            preferredDistractors = distractors,
                            random = random
                        )
                    }
                    else -> {
                        val composites = listOf(24, 28, 30, 32, 36, 40, 42, 48, 54, 60)
                        val n = composites.random(random)
                        val factors = (3 until n).filter { n % it == 0 }
                        val correct = factors.random(random)
                        val nonFactors = (3 until n).filter { n % it != 0 }.shuffled(random)
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Which is a factor of $n?",
                            correctVal = correct,
                            minVal = 2,
                            maxVal = n,
                            preferredDistractors = nonFactors.take(4),
                            random = random
                        )
                    }
                }
            }
            4 -> {
                // Square numbers
                val root = random.nextInt(3 + tier * 2, 13)
                val square = root * root
                val nonSquares = ((square - 7)..(square + 9))
                    .filter { v -> v > 4 && v != square && sqrt(v.toDouble()).let { s -> s != kotlin.math.floor(s) } }
                    .shuffled(random)
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Which is a square number?",
                    correctVal = square,
                    minVal = 4,
                    maxVal = 160,
                    preferredDistractors = nonSquares.take(4),
                    random = random
                )
            }
            else -> {
                // Order of operations (including brackets)
                val a = random.nextInt(2, 10)
                val b = random.nextInt(2, 9)
                val c = random.nextInt(2, 9)
                if (tier == 0 || random.nextBoolean()) {
                    val ans = a + b * c
                    val trap = (a + b) * c
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$a + $b × $c = ?",
                        correctVal = ans,
                        minVal = 4,
                        maxVal = 150,
                        preferredDistractors = listOf(trap, a + b + c, ans + 2, (ans - 2).coerceAtLeast(1)),
                        random = random
                    )
                } else {
                    val ans = (a + b) * c
                    val noBracketTrap = a + b * c
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "($a + $b) × $c = ?",
                        correctVal = ans,
                        minVal = 6,
                        maxVal = 200,
                        preferredDistractors = listOf(noBracketTrap, a * c + b, ans + c, (ans - c).coerceAtLeast(1)),
                        random = random
                    )
                }
            }
        }
    }

    // Round 3: Equivalent/simplify/compare fractions, +/- same & related denominators, mixed/improper, fraction of amount, F/D/P (1/2,1/4,3/4,1/5,1/10), % of amounts (10,25,50,75)
    private fun generateRound3(tier: Int, random: Random): Question {
        return when (random.nextInt(6)) {
            0 -> {
                // Equivalent or simplify fraction
                val bases = listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4, 1 to 5, 2 to 5, 3 to 5)
                val (n, d) = bases.random(random)
                val scale = random.nextInt(2, 5)
                val bigN = n * scale
                val bigD = d * scale
                if (random.nextBoolean()) {
                    // Simplify
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Simplify $bigN/$bigD:",
                        correctOption = "$n/$d",
                        distractorPool = listOf(
                            "${n + 1}/$d",
                            "$n/${d + 1}",
                            "${n + 1}/${d + 2}",
                            "${d}/$n"
                        ),
                        random = random
                    )
                } else {
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Which fraction equals $n/$d?",
                        correctOption = "$bigN/$bigD",
                        distractorPool = listOf(
                            "${bigN + 1}/$bigD",
                            "$bigN/${bigD + 1}",
                            "${(bigN - 1).coerceAtLeast(1)}/$bigD",
                            "${n + scale}/${d + scale}"
                        ),
                        random = random
                    )
                }
            }
            1 -> {
                // Compare fractions with different denominators
                val distinctPool = listOf(
                    "1/5" to 0.20,
                    "1/4" to 0.25,
                    "1/3" to 0.333,
                    "1/2" to 0.50,
                    "5/8" to 0.625,
                    "3/4" to 0.75,
                    "5/6" to 0.833
                )
                val chosen = distinctPool.shuffled(random).take(4)
                val askBiggest = random.nextBoolean()
                val target = if (askBiggest) chosen.maxBy { it.second } else chosen.minBy { it.second }
                val options = chosen.map { it.first }.shuffled(random)
                Question(
                    prompt = if (askBiggest) "Which fraction is biggest?" else "Which fraction is smallest?",
                    options = options,
                    correctIndex = options.indexOf(target.first)
                )
            }
            2 -> {
                // Add & subtract fractions (same or related denominators) yielding reduced numerator
                if (tier == 0) {
                    val den = listOf(5, 7, 9, 11).random(random)
                    val n1 = random.nextInt(1, den - 2)
                    val n2 = random.nextInt(1, den - n1)
                    val sum = n1 + n2
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "$n1/$den + $n2/$den = ?",
                        correctOption = "$sum/$den",
                        distractorPool = listOf(
                            "$sum/${den * 2}",
                            "${sum + 1}/$den",
                            "${(sum - 1).coerceAtLeast(1)}/$den",
                            "$n1/${den + n2}"
                        ),
                        random = random
                    )
                } else {
                    // Related denominators (e.g. 1/4 + 3/8 = 5/8, 3/4 - 1/8 = 5/8, 2/3 - 1/6 = 3/6? keep coprime result!)
                    val relatedCases = listOf(
                        Triple("1/4 + 3/8 = ?", "5/8", listOf("4/12", "4/8", "7/8", "3/8")),
                        Triple("1/4 + 5/8 = ?", "7/8", listOf("6/12", "6/8", "5/8", "3/8")),
                        Triple("3/4 - 1/8 = ?", "5/8", listOf("2/4", "4/8", "7/8", "1/8")),
                        Triple("2/3 + 1/6 = ?", "5/6", listOf("3/9", "3/6", "4/6", "1/6")),
                        Triple("1/2 + 1/5 = ?", "7/10", listOf("2/7", "3/10", "5/10", "9/10")),
                        Triple("3/5 + 1/10 = ?", "7/10", listOf("4/15", "4/10", "9/10", "3/10"))
                    )
                    val (prompt, correct, wrong) = relatedCases.random(random)
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = prompt,
                        correctOption = correct,
                        distractorPool = wrong,
                        random = random
                    )
                }
            }
            3 -> {
                // Mixed numbers <-> improper fractions
                val den = listOf(2, 3, 4, 5).random(random)
                val whole = random.nextInt(1, 5)
                val rem = random.nextInt(1, den)
                val improperNum = whole * den + rem
                if (random.nextBoolean()) {
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Write $improperNum/$den as a mixed number:",
                        correctOption = "$whole $rem/$den",
                        distractorPool = listOf(
                            "${whole + 1} $rem/$den",
                            "$whole ${(rem % (den - 1)) + 1}/${den + 1}",
                            "${whole - 1} $rem/$den".let { if (whole > 1) it else "$whole 1/${den + 2}" },
                            "$rem $whole/$den"
                        ),
                        random = random
                    )
                } else {
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Write $whole $rem/$den as an improper fraction:",
                        correctOption = "$improperNum/$den",
                        distractorPool = listOf(
                            "${whole + rem}/$den",
                            "${improperNum + 1}/$den",
                            "${improperNum + 2}/$den",
                            "${(improperNum - 1).coerceAtLeast(1)}/$den",
                            "${whole * den}/$den",
                            "$den/$improperNum"
                        ),
                        random = random
                    )
                }
            }
            4 -> {
                // Fraction of an amount (e.g. 3/4 of 48) OR Fraction/Decimal/Percentage equivalence (1/2,1/4,3/4,1/5,1/10)
                if (random.nextBoolean()) {
                    val item = MathQuestionHelpers.seaWordItems.random(random)
                    val den = listOf(3, 4, 5, 6).random(random)
                    val num = random.nextInt(1, den)
                    val unitPart = random.nextInt(4, 15)
                    val total = den * unitPart
                    val ans = num * unitPart
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "Find $num/$den of $total ${item.plural}:",
                        correctVal = ans,
                        minVal = 2,
                        maxVal = total,
                        preferredDistractors = listOf(unitPart, ans + unitPart, (ans - unitPart).coerceAtLeast(1), total / 2),
                        questionType = QuestionType.PICTURE_SINGLE,
                        visual = QuestionVisual.SingleEmoji(item.emoji),
                        random = random
                    )
                } else {
                    val table = listOf(
                        Triple("1/2", "0.5", "50%"),
                        Triple("1/4", "0.25", "25%"),
                        Triple("3/4", "0.75", "75%"),
                        Triple("1/5", "0.2", "20%"),
                        Triple("1/10", "0.1", "10%")
                    )
                    val (frac, dec, pct) = table.random(random)
                    when (random.nextInt(3)) {
                        0 -> MathQuestionHelpers.buildStringQuestion(
                            prompt = "Write $frac as a percentage:",
                            correctOption = pct,
                            distractorPool = table.map { it.third }.filter { it != pct },
                            random = random
                        )
                        1 -> MathQuestionHelpers.buildStringQuestion(
                            prompt = "Write $frac as a decimal:",
                            correctOption = dec,
                            distractorPool = table.map { it.second }.filter { it != dec },
                            random = random
                        )
                        else -> MathQuestionHelpers.buildStringQuestion(
                            prompt = "Write $pct as a fraction:",
                            correctOption = frac,
                            distractorPool = table.map { it.first }.filter { it != frac },
                            random = random
                        )
                    }
                }
            }
            else -> {
                // Percentages of amounts (10%, 25%, 50%, 75%)
                val item = MathQuestionHelpers.seaWordItems.random(random)
                val pct = when (tier) {
                    0 -> listOf(10, 50).random(random)
                    1 -> listOf(10, 25, 50).random(random)
                    else -> listOf(25, 50, 75).random(random)
                }
                val base = when (pct) {
                    10 -> random.nextInt(2, 22) * 10
                    25, 75 -> random.nextInt(3, 22) * 4
                    else -> random.nextInt(4, 45) * 2
                }
                val ans = (base * pct) / 100
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Find $pct% of $base ${item.plural}:",
                    correctVal = ans,
                    minVal = 1,
                    maxVal = base,
                    preferredDistractors = listOf(ans + 5, (ans - 5).coerceAtLeast(1), base / 4, base / 2, ans * 2),
                    questionType = QuestionType.PICTURE_SINGLE,
                    visual = QuestionVisual.SingleEmoji(item.emoji),
                    random = random
                )
            }
        }
    }

    // Round 4: Angles (acute/right/obtuse/reflex, straight line 180, triangle 180, estimate), perimeter/area of rectangle & L-shape, conversions, 12/24h & elapsed time, mean, bar/pictogram scale 5/10/20, coords & translation, 2-step problems
    private fun generateRound4(tier: Int, random: Random): Question {
        return when (random.nextInt(8)) {
            0 -> {
                // Angles: acute/right/obtuse/reflex, straight line (180), triangle (180), or estimate drawn angle
                when (random.nextInt(4)) {
                    0 -> {
                        val types = listOf(
                            Triple(random.nextInt(25, 70), "Acute", listOf("Right", "Obtuse", "Reflex")),
                            Triple(90, "Right", listOf("Acute", "Obtuse", "Reflex")),
                            Triple(random.nextInt(112, 155), "Obtuse", listOf("Acute", "Right", "Reflex")),
                            Triple(random.nextInt(215, 305), "Reflex", listOf("Acute", "Right", "Obtuse"))
                        )
                        val (deg, label, distractors) = types.random(random)
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "What type of angle?",
                            correctOption = label,
                            distractorPool = distractors,
                            questionType = QuestionType.ANGLE_VISUAL,
                            visual = QuestionVisual.AngleVisual(deg),
                            random = random
                        )
                    }
                    1 -> {
                        val known = random.nextInt(35, 145)
                        val unknown = 180 - known
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Find the missing angle on this straight line:",
                            correctVal = unknown,
                            minVal = 10,
                            maxVal = 175,
                            preferredDistractors = listOf(90 - known.coerceAtMost(80), 360 - known, unknown + 10, (unknown - 10).coerceAtLeast(10)),
                            questionType = QuestionType.STRAIGHT_LINE_ANGLE,
                            visual = QuestionVisual.StraightLineAngle(known),
                            random = random
                        )
                    }
                    2 -> {
                        val a = random.nextInt(35, 75)
                        val b = random.nextInt(35, 75)
                        val c = 180 - a - b
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Find the missing angle in this triangle:",
                            correctVal = c,
                            minVal = 15,
                            maxVal = 150,
                            preferredDistractors = listOf(a + b, 90 - minOf(a, b), c + 10, (c - 10).coerceAtLeast(10)),
                            questionType = QuestionType.TRIANGLE_ANGLE,
                            visual = QuestionVisual.TriangleAngle(a, b),
                            random = random
                        )
                    }
                    else -> {
                        // Estimate drawn angle (widely separated choices)
                        val candidates = listOf(30, 60, 120, 155)
                        val deg = candidates.random(random)
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Estimate this angle:",
                            correctOption = "$deg°",
                            distractorPool = candidates.filter { it != deg }.map { "$it°" },
                            questionType = QuestionType.ANGLE_VISUAL,
                            visual = QuestionVisual.AngleVisual(deg),
                            random = random
                        )
                    }
                }
            }
            1 -> {
                // Perimeter and area of rectangle OR compound L-shape drawn on grid
                if (tier > 0 && random.nextBoolean()) {
                    val tw = random.nextInt(5, 8)
                    val th = random.nextInt(4, 7)
                    val cw = random.nextInt(2, tw - 2)
                    val ch = random.nextInt(2, th - 1)
                    val area = tw * th - cw * ch
                    val perimeter = 2 * (tw + th)
                    val askArea = random.nextBoolean()
                    if (askArea) {
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Find the AREA of the L-shape (cm²):",
                            correctVal = area,
                            minVal = 6,
                            maxVal = 80,
                            preferredDistractors = listOf(tw * th, perimeter, area + cw, (area - ch).coerceAtLeast(4)),
                            questionType = QuestionType.COMPOUND_L_SHAPE,
                            visual = QuestionVisual.CompoundLShape(tw, th, cw, ch, "cm"),
                            random = random
                        )
                    } else {
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Find the PERIMETER of the L-shape (cm):",
                            correctVal = perimeter,
                            minVal = 8,
                            maxVal = 80,
                            preferredDistractors = listOf(area, tw + th, perimeter + 2, (perimeter - 2).coerceAtLeast(6)),
                            questionType = QuestionType.COMPOUND_L_SHAPE,
                            visual = QuestionVisual.CompoundLShape(tw, th, cw, ch, "cm"),
                            random = random
                        )
                    }
                } else {
                    val w = random.nextInt(5, 15)
                    val h = random.nextInt(3, w)
                    val area = w * h
                    val perimeter = 2 * (w + h)
                    if (random.nextBoolean()) {
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Find the AREA (cm²):",
                            correctVal = area,
                            minVal = 6,
                            maxVal = 240,
                            preferredDistractors = listOf(perimeter, w + h, area + w, (area - h).coerceAtLeast(4)),
                            questionType = QuestionType.PERIMETER_RECTANGLE,
                            visual = QuestionVisual.PerimeterRectangle(w, h, "cm"),
                            random = random
                        )
                    } else {
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Find the PERIMETER (cm):",
                            correctVal = perimeter,
                            minVal = 6,
                            maxVal = 120,
                            preferredDistractors = listOf(area, w + h, perimeter + 2, (perimeter - 2).coerceAtLeast(4)),
                            questionType = QuestionType.PERIMETER_RECTANGLE,
                            visual = QuestionVisual.PerimeterRectangle(w, h, "cm"),
                            random = random
                        )
                    }
                }
            }
            2 -> {
                // Unit conversions (m, cm, mm, kg, g, l, ml)
                when (random.nextInt(4)) {
                    0 -> {
                        val mTenths = random.nextInt(15, 85)
                        val cm = mTenths * 10
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Convert ${formatTenths(mTenths)} m to cm:",
                            correctVal = cm,
                            minVal = 10,
                            maxVal = 2000,
                            preferredDistractors = listOf(cm / 10, cm * 10, cm + 50),
                            random = random
                        )
                    }
                    1 -> {
                        val cm = random.nextInt(12, 85)
                        val mm = cm * 10
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Convert $cm cm to mm:",
                            correctVal = mm,
                            minVal = 20,
                            maxVal = 2000,
                            preferredDistractors = listOf(cm * 100, mm + 10, (mm - 10).coerceAtLeast(10)),
                            random = random
                        )
                    }
                    2 -> {
                        val kgTenths = random.nextInt(15, 75)
                        val g = kgTenths * 100
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Convert ${formatTenths(kgTenths)} kg to g:",
                            correctVal = g,
                            minVal = 100,
                            maxVal = 15_000,
                            preferredDistractors = listOf(g / 10, g + 1000, (g - 500).coerceAtLeast(100)),
                            random = random
                        )
                    }
                    else -> {
                        val ml = random.nextInt(15, 75) * 100
                        val lTenths = ml / 100
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Convert $ml ml to litres (l):",
                            correctOption = "${formatTenths(lTenths)} l",
                            distractorPool = listOf(
                                "${formatTenths(lTenths + 10)} l",
                                "${formatTenths((lTenths - 10).coerceAtLeast(5))} l",
                                "${ml / 10} l",
                                "${formatHundredths(lTenths)} l"
                            ),
                            random = random
                        )
                    }
                }
            }
            3 -> {
                // 12-hour & 24-hour time, and elapsed time
                if (random.nextBoolean()) {
                    val pmHour = random.nextInt(1, 12)
                    val minute = listOf(0, 15, 25, 30, 45).random(random)
                    val minStr = minute.toString().padStart(2, '0')
                    val h24 = pmHour + 12
                    if (random.nextBoolean()) {
                        val padded12 = pmHour.toString().padStart(2, '0')
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Write $pmHour:$minStr PM in 24-hour time:",
                            correctOption = "$h24:$minStr",
                            distractorPool = listOf(
                                "${h24 - 1}:$minStr",
                                "${h24 - 2}:$minStr",
                                "${(h24 + 1).coerceAtMost(23)}:$minStr",
                                "$padded12:$minStr"
                            ),
                            random = random
                        )
                    } else {
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "What 12-hour time is $h24:$minStr?",
                            correctOption = "$pmHour:$minStr PM",
                            distractorPool = listOf(
                                "${pmHour + 1}:$minStr PM",
                                "${if (pmHour > 1) pmHour - 1 else 12}:$minStr PM",
                                "${pmHour + 2}:$minStr PM",
                                "$pmHour:$minStr AM"
                            ),
                            random = random
                        )
                    }
                } else {
                    val startH = random.nextInt(1, 5)
                    val startM = listOf(15, 20, 30, 40).random(random)
                    val addH = random.nextInt(1, 3)
                    val addM = listOf(25, 35, 45).random(random)
                    val totalMins = addH * 60 + addM
                    val endTotalMins = startH * 60 + startM + totalMins
                    val endH = endTotalMins / 60
                    val endM = (endTotalMins % 60).toString().padStart(2, '0')
                    val startMStr = startM.toString().padStart(2, '0')
                    val ansH = totalMins / 60
                    val ansM = totalMins % 60
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "From $startH:$startMStr PM to $endH:$endM PM is:",
                        correctOption = "${ansH}h ${ansM}m",
                        distractorPool = listOf(
                            "${ansH + 1}h ${ansM}m",
                            "${ansH}h ${(ansM + 10) % 60}m",
                            "${(ansH - 1).coerceAtLeast(1)}h ${ansM}m",
                            "${ansH}h ${(ansM + 20) % 60}m"
                        ),
                        random = random
                    )
                }
            }
            4 -> {
                // Mean average of 3 to 5 numbers
                val count = if (tier == 0) 3 else random.nextInt(3, 6)
                val mean = random.nextInt(6, 18)
                val nums = MutableList(count) { mean }
                val d1 = random.nextInt(1, 4)
                val d2 = random.nextInt(1, 4)
                nums[0] = (nums[0] - d1).coerceAtLeast(1)
                nums[1] = nums[1] + d1
                if (count >= 4) {
                    nums[2] = (nums[2] - d2).coerceAtLeast(1)
                    nums[3] = nums[3] + d2
                }
                val exactMean = nums.sum() / count
                val listStr = nums.shuffled(random).joinToString(", ")
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Find the mean of $listStr:",
                    correctVal = exactMean,
                    minVal = 1,
                    maxVal = 50,
                    preferredDistractors = listOf(exactMean + 1, (exactMean - 1).coerceAtLeast(1), nums.sum(), nums.max()),
                    random = random
                )
            }
            5 -> {
                // Bar chart or Pictogram with scale 5, 10, or 20
                val scale = listOf(5, 10, 20).random(random)
                val picked = MathQuestionHelpers.seaItems.take(4)
                val multipliers = (1..6).shuffled(random).take(4)
                val values = multipliers.map { it * scale }
                val idx = random.nextInt(4)
                val correct = values[idx]
                if (random.nextBoolean()) {
                    val rows = picked.zip(values) { item, v -> item.emoji to v }
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "How many ${picked[idx].plural}?",
                        correctVal = correct,
                        minVal = scale,
                        maxVal = scale * 8,
                        preferredDistractors = listOf(correct + scale, (correct - scale).coerceAtLeast(1), multipliers[idx], correct + 5),
                        questionType = QuestionType.BAR_CHART,
                        visual = QuestionVisual.BarChart(rows, scaleStep = scale),
                        random = random
                    )
                } else {
                    val rows = picked.zip(values) { item, v -> "${item.emoji} ${item.plural}" to v }
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "How many ${picked[idx].plural}?",
                        correctVal = correct,
                        minVal = scale,
                        maxVal = scale * 8,
                        preferredDistractors = listOf(correct + scale, (correct - scale).coerceAtLeast(1), multipliers[idx], correct + 5),
                        questionType = QuestionType.PICTOGRAM,
                        visual = QuestionVisual.Pictogram(items = rows, scalePerSymbol = scale, symbolType = "coin"),
                        random = random
                    )
                }
            }
            6 -> {
                // Coordinates in first quadrant: read (x, y) or new point after translation
                val maxC = 6
                val x = random.nextInt(1, 5)
                val y = random.nextInt(1, 5)
                if (random.nextBoolean()) {
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "What are the coordinates of point P?",
                        correctOption = "($x, $y)",
                        distractorPool = listOf(
                            "($y, ${if (x == y) x + 1 else x})",
                            "(${x + 1}, $y)",
                            "($x, ${y + 1})",
                            "(${(x - 1).coerceAtLeast(0)}, $y)"
                        ),
                        questionType = QuestionType.COORDINATE_GRID,
                        visual = QuestionVisual.CoordinateGrid(maxCoord = maxC, pointX = x, pointY = y, label = "P"),
                        random = random
                    )
                } else {
                    val dx = random.nextInt(1, 3)
                    val dy = random.nextInt(1, 3)
                    val newX = x + dx
                    val newY = y + dy
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Move P $dx right and $dy up. New point?",
                        correctOption = "($newX, $newY)",
                        distractorPool = listOf(
                            "($newY, ${if (newX == newY) newX + 1 else newX})",
                            "(${x + dy}, ${y + dx})".let { if (it == "($newX, $newY)") "($newX, ${newY + 1})" else it },
                            "($x, $newY)",
                            "($newX, $y)"
                        ),
                        questionType = QuestionType.COORDINATE_GRID,
                        visual = QuestionVisual.CoordinateGrid(maxCoord = maxC, pointX = x, pointY = y, label = "P"),
                        random = random
                    )
                }
            }
            else -> {
                // Two-step word problems combining two operations (only needed numbers, < 25 words)
                val name = MathQuestionHelpers.childNames.random(random)
                val item = MathQuestionHelpers.seaWordItems.random(random)
                if (random.nextBoolean()) {
                    val bags = random.nextInt(3, 8)
                    val perBag = random.nextInt(6, 13)
                    val sharedFriends = listOf(2, 3, 4, 6).firstOrNull { (bags * perBag) % it == 0 } ?: 2
                    val each = (bags * perBag) / sharedFriends
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$name has $bags bags of $perBag ${item.plural}, shared with $sharedFriends friends. Each gets?",
                        correctVal = each,
                        minVal = 2,
                        maxVal = 60,
                        preferredDistractors = listOf(bags * perBag, each + 2, (each - 2).coerceAtLeast(1), perBag),
                        questionType = QuestionType.PICTURE_SINGLE,
                        visual = QuestionVisual.SingleEmoji(item.emoji),
                        random = random
                    )
                } else {
                    val boxes = random.nextInt(4, 9)
                    val perBox = random.nextInt(6, 12)
                    val gave = random.nextInt(5, 18)
                    val left = boxes * perBox - gave
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$name found $boxes chests with $perBox ${item.plural} each, then gave $gave away. Left?",
                        correctVal = left,
                        minVal = 4,
                        maxVal = 120,
                        preferredDistractors = listOf(boxes * perBox + gave, boxes * perBox, left + 10, (left - 10).coerceAtLeast(1)),
                        questionType = QuestionType.PICTURE_SINGLE,
                        visual = QuestionVisual.SingleEmoji(item.emoji),
                        random = random
                    )
                }
            }
        }
    }

    private fun formatWithCommas(number: Int): String {
        return String.format(Locale.US, "%,d", number)
    }

    private fun formatTenths(tenths: Int): String {
        val whole = tenths / 10
        val dec = abs(tenths % 10)
        return "$whole.$dec"
    }

    private fun formatHundredths(hundredths: Int): String {
        val whole = hundredths / 100
        val dec = abs(hundredths % 100).toString().padStart(2, '0')
        return "$whole.$dec"
    }
}
