package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import kotlin.math.abs
import kotlin.random.Random

internal object MathMediumQuestions {

    fun generate(roundInLevel: Int, tier: Int, random: Random = Random.Default): Question {
        return when (roundInLevel.coerceIn(1, 5)) {
            1 -> generateRound1(tier, random)
            2 -> generateRound2(tier, random)
            3 -> generateRound3(tier, random)
            4 -> generateRound4(tier, random)
            else -> generateRound5(tier, random)
        }
    }

    // Round 1: Numbers to 9999 (Th H T U chart, words & figures, expanded form, digit value, 10/100/1000 more/less, 4 digits, order, 3-clue riddle)
    private fun generateRound1(tier: Int, random: Random): Question {
        val topic = when (tier) {
            0 -> random.nextInt(4) // 0: chart, 1: expanded/words, 2: digit value / more-less, 3: 4 digits / compare
            1 -> random.nextInt(5)
            else -> random.nextInt(5)
        }
        return when (topic) {
            0 -> {
                // Read a Th H T U place value chart
                val maxBeads = if (tier == 0) 6 else 9
                val th = random.nextInt(1, maxBeads + 1)
                val h = if (tier == 0) random.nextInt(1, maxBeads + 1) else random.nextInt(0, maxBeads + 1)
                val t = random.nextInt(0, maxBeads + 1)
                val u = random.nextInt(0, maxBeads + 1)
                val num = th * 1000 + h * 100 + t * 10 + u
                val distractors = listOf(
                    h * 1000 + th * 100 + t * 10 + u,
                    th * 1000 + h * 100 + u * 10 + t,
                    num + 100,
                    (num - 100).coerceAtLeast(100),
                    num + 10
                )
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "What number is shown?",
                    correctVal = num,
                    minVal = 1000,
                    maxVal = 9999,
                    preferredDistractors = distractors,
                    questionType = QuestionType.PLACE_VALUE_CHART,
                    visual = QuestionVisual.PlaceValueChart(th, h, t, u),
                    clue = "Count beads in each column: Th, H, T, then U.",
                    random = random
                )
            }
            1 -> {
                // Words / Figures / Expanded form
                val th = random.nextInt(1, 10)
                val h = random.nextInt(1, 10)
                val t = random.nextInt(1, 10)
                val u = if (tier == 0) 0 else random.nextInt(1, 10)
                val num = th * 1000 + h * 100 + t * 10 + u

                when (random.nextInt(3)) {
                    0 -> {
                        // Expanded form -> standard number
                        val parts = buildList {
                            add("${th * 1000}")
                            if (h > 0) add("${h * 100}")
                            if (t > 0) add("${t * 10}")
                            if (u > 0) add("$u")
                        }.joinToString(" + ")
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "$parts = ?",
                            correctVal = num,
                            minVal = 1000,
                            maxVal = 9999,
                            preferredDistractors = listOf(
                                th * 1000 + h * 100 + u * 10 + t,
                                th * 1000 + t * 100 + h * 10 + u,
                                num + 100,
                                (num - 10).coerceAtLeast(1000)
                            ),
                            clue = "Put thousands, hundreds, tens, and ones together.",
                            random = random
                        )
                    }
                    1 -> {
                        // Number -> Expanded form
                        val correct = if (u == 0) {
                            "${th * 1000}+${h * 100}+${t * 10}"
                        } else {
                            "${th * 1000}+${h * 100}+${t * 10}+$u"
                        }
                        val w1 = "${th * 100}+${h * 10}+${t * 10}+$u"
                        val w2 = "${th * 1000}+${h * 10}+${t * 10}+$u"
                        val w3 = "${th * 1000}+${h * 100}+${t}+$u"
                        val w4 = "${th * 1000}+${t * 100}+${h * 10}+$u"
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Expanded form of $num?",
                            correctOption = correct,
                            distractorPool = listOf(w1, w2, w3, w4),
                            clue = "Split $num into thousands, hundreds, tens, and ones.",
                            random = random
                        )
                    }
                    else -> {
                        // Words -> Figures
                        val wordText = numberToShortWords(th, h, t, u)
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "Write in figures: $wordText",
                            correctVal = num,
                            minVal = 1000,
                            maxVal = 9999,
                            preferredDistractors = listOf(
                                th * 1000 + u * 100 + t * 10 + h,
                                th * 100 + h * 10 + t,
                                th * 1000 + h * 10 + u,
                                num + 100
                            ),
                            clue = "Match each word part to its place value digit.",
                            random = random
                        )
                    }
                }
            }
            2 -> {
                // Digit value or 10 / 100 / 1000 more or less
                if (random.nextBoolean()) {
                    val digits = (1..9).shuffled(random).take(4)
                    val num = digits[0] * 1000 + digits[1] * 100 + digits[2] * 10 + digits[3]
                    val placeIdx = if (tier == 0) random.nextInt(0, 3) else random.nextInt(0, 4)
                    val multipliers = listOf(1000, 100, 10, 1)
                    val d = digits[placeIdx]
                    val value = d * multipliers[placeIdx]
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "Value of $d in $num?",
                        correctVal = value,
                        minVal = 1,
                        maxVal = 9999,
                        preferredDistractors = listOf(d, d * 10, d * 100, d * 1000),
                        clue = "Check which place column digit $d sits in.",
                        random = random
                    )
                } else {
                    val step = listOf(10, 100, 1000).random(random)
                    val base = random.nextInt(1200, 8800)
                    val isMore = random.nextBoolean()
                    val ans = if (isMore) base + step else base - step
                    val word = if (isMore) "more than" else "less than"
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$step $word $base?",
                        correctVal = ans,
                        minVal = 100,
                        maxVal = 9999,
                        preferredDistractors = listOf(
                            if (isMore) (base - step).coerceAtLeast(100) else base + step,
                            ans + 10,
                            (ans - 10).coerceAtLeast(100),
                            ans + 100
                        ),
                        clue = if (isMore) {
                            "Add $step to the matching place digit in $base."
                        } else {
                            "Take $step away from the matching place in $base."
                        },
                        random = random
                    )
                }
            }
            3 -> {
                // Largest/smallest from 4 digits OR compare/order three 4-digit numbers
                if (random.nextBoolean()) {
                    val digits = (1..9).shuffled(random).take(4)
                    val askLargest = random.nextBoolean()
                    val sorted = digits.sorted()
                    val smallest = sorted[0] * 1000 + sorted[1] * 100 + sorted[2] * 10 + sorted[3]
                    val largest = sorted[3] * 1000 + sorted[2] * 100 + sorted[1] * 10 + sorted[0]
                    val ans = if (askLargest) largest else smallest
                    val swapMidLargest = sorted[3] * 1000 + sorted[1] * 100 + sorted[2] * 10 + sorted[0]
                    val swapEndLargest = sorted[3] * 1000 + sorted[2] * 100 + sorted[0] * 10 + sorted[1]
                    val swapMidSmallest = sorted[0] * 1000 + sorted[2] * 100 + sorted[1] * 10 + sorted[3]
                    val swapEndSmallest = sorted[1] * 1000 + sorted[0] * 100 + sorted[2] * 10 + sorted[3]
                    val label = if (askLargest) "Largest" else "Smallest"
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$label number using ${digits.joinToString(", ")}?",
                        correctVal = ans,
                        minVal = 1000,
                        maxVal = 9999,
                        preferredDistractors = listOf(
                            if (askLargest) smallest else largest,
                            swapMidLargest,
                            swapEndLargest,
                            swapMidSmallest,
                            swapEndSmallest
                        ),
                        clue = if (askLargest) {
                            "Put the biggest digit first and work down."
                        } else {
                            "Put the tiniest digit first and build upwards."
                        },
                        random = random
                    )
                } else {
                    val prefix = if (tier == 2) random.nextInt(2, 9) * 1000 else 1000
                    val span = if (tier == 2) 950 else 8500
                    val nums = (prefix..(prefix + span).coerceAtMost(9999)).shuffled(random).take(3).sorted()
                    val (a, b, c) = nums
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Order smallest to largest:",
                        correctOption = "$a, $b, $c",
                        distractorPool = listOf("$c, $b, $a", "$b, $a, $c", "$a, $c, $b"),
                        clue = "Compare the thousands digit first, then hundreds.",
                        random = random
                    )
                }
            }
            else -> {
                // 3-clue number riddle with 4 candidate answers (only 1 fits all clues)
                val bandStart = listOf(1500, 2500, 3500, 4500, 5500, 6500, 7500).random(random)
                val bandEnd = bandStart + 500
                val tensDigit = random.nextInt(1, 9)
                val unitsDigit = listOf(0, 2, 4, 5, 6, 8).random(random)
                val hundredsInRange = (bandStart / 100) + random.nextInt(1, 4)
                val target = hundredsInRange * 100 + tensDigit * 10 + unitsDigit

                // Build 3 distractors that each fail a distinct clue
                val failLow = (bandStart - random.nextInt(2, 5) * 100) + tensDigit * 10 + unitsDigit
                val failHigh = (bandEnd + random.nextInt(2, 5) * 100) + tensDigit * 10 + unitsDigit
                val wrongUnits = (unitsDigit + 3) % 10
                val failUnits = hundredsInRange * 100 + tensDigit * 10 + wrongUnits

                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Between $bandStart and $bandEnd, tens $tensDigit, units $unitsDigit?",
                    correctVal = target,
                    minVal = 1000,
                    maxVal = 9999,
                    preferredDistractors = listOf(failLow, failHigh, failUnits),
                    clue = "Check every clue one by one to rule out wrong picks.",
                    random = random
                )
            }
        }
    }

    // Round 2: x/÷ by 10 & 100, add 2/3-digit & pairs to 10/20, subtract on drawn number line, missing number, sea word problems
    private fun generateRound2(tier: Int, random: Random): Question {
        val topic = when (tier) {
            0 -> random.nextInt(4)
            else -> random.nextInt(5)
        }
        return when (topic) {
            0 -> {
                // Multiply and divide by 10 and 100 (direct, missing number, operation choice)
                when (random.nextInt(3)) {
                    0 -> {
                        val mult = if (tier == 0) 10 else listOf(10, 100).random(random)
                        val n = if (mult == 100) random.nextInt(12, 95) else random.nextInt(14, 480)
                        if (random.nextBoolean()) {
                            val ans = n * mult
                            MathQuestionHelpers.buildNumericQuestion(
                                prompt = "$n × $mult = ?",
                                correctVal = ans,
                                minVal = 10,
                                maxVal = 100_000,
                                preferredDistractors = listOf(n * (if (mult == 10) 100 else 10), n + mult, ans + 10),
                                clue = "Shift the digits of $n left for × $mult.",
                                random = random
                            )
                        } else {
                            val dividend = n * mult
                            MathQuestionHelpers.buildNumericQuestion(
                                prompt = "$dividend ÷ $mult = ?",
                                correctVal = n,
                                minVal = 1,
                                maxVal = 5000,
                                preferredDistractors = listOf(dividend / (if (mult == 10) 100 else 10).coerceAtLeast(1), n * 10, n + 10),
                                clue = "Shift the digits of $dividend right for ÷ $mult.",
                                random = random
                            )
                        }
                    }
                    1 -> {
                        // Missing number version: ? ÷ 10 = 54 or ? × 100 = 4200
                        val mult = listOf(10, 100).random(random)
                        val quotient = random.nextInt(12, 89)
                        val total = quotient * mult
                        if (random.nextBoolean()) {
                            MathQuestionHelpers.buildNumericQuestion(
                                prompt = "? ÷ $mult = $quotient",
                                correctVal = total,
                                minVal = 10,
                                maxVal = 20_000,
                                preferredDistractors = listOf(quotient * (if (mult == 10) 100 else 10), quotient + mult, total + mult),
                                clue = "Use the opposite: multiply $quotient by $mult.",
                                random = random
                            )
                        } else {
                            MathQuestionHelpers.buildStringQuestion(
                                prompt = "$quotient × ? = $total",
                                correctOption = "$mult",
                                distractorPool = listOf(if (mult == 10) "100" else "10", "1000", "1", "20"),
                                clue = "Count how many places the digits of $quotient moved.",
                                random = random
                            )
                        }
                    }
                    else -> {
                        // Which operation turns 35 into 3500?
                        val base = random.nextInt(12, 95)
                        val isTimes = random.nextBoolean()
                        val factor = listOf(10, 100).random(random)
                        val start = if (isTimes) base else base * factor
                        val end = if (isTimes) base * factor else base
                        val correct = if (isTimes) "× $factor" else "÷ $factor"
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Which turns $start into $end?",
                            correctOption = correct,
                            distractorPool = listOf("× 10", "× 100", "÷ 10", "÷ 100"),
                            clue = "Check if it got bigger or smaller, and by how many places.",
                            random = random
                        )
                    }
                }
            }
            1 -> {
                // Add 3 or 4 small numbers using pairs to 10/20, OR 2/3-digit addition
                if (tier == 0 || random.nextBoolean()) {
                    if (random.nextBoolean()) {
                        // 3 numbers with a pair to 10 or 20
                        val pairTarget = if (tier == 0) 10 else 20
                        val p1 = random.nextInt(2, pairTarget - 1)
                        val p2 = pairTarget - p1
                        val extra = random.nextInt(3, 18)
                        val parts = listOf(p1, extra, p2).shuffled(random)
                        val sum = parts.sum()
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "${parts[0]} + ${parts[1]} + ${parts[2]} = ?",
                            correctVal = sum,
                            minVal = 6,
                            maxVal = 80,
                            preferredDistractors = listOf(sum + 10, (sum - 10).coerceAtLeast(1), sum + 1, sum - 1),
                            clue = "Spot two numbers that make a tidy ten first.",
                            random = random
                        )
                    } else {
                        // 4 small numbers forming two pairs to 10
                        val a1 = random.nextInt(2, 9)
                        val a2 = 10 - a1
                        val b1 = random.nextInt(2, 9)
                        val b2 = 10 - b1
                        val parts = listOf(a1, b1, a2, b2).shuffled(random)
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "${parts[0]} + ${parts[1]} + ${parts[2]} + ${parts[3]} = ?",
                            correctVal = 20,
                            minVal = 8,
                            maxVal = 40,
                            preferredDistractors = listOf(18, 22, 19, 21, 30),
                            clue = "Pair up numbers that add to ten first.",
                            random = random
                        )
                    }
                } else {
                    // 2-digit or 3-digit addition with regrouping
                    val a = if (tier == 1) random.nextInt(135, 485) else random.nextInt(265, 680)
                    val b = random.nextInt(126, 315)
                    val sum = a + b
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$a + $b = ?",
                        correctVal = sum,
                        minVal = 50,
                        maxVal = 1000,
                        preferredDistractors = listOf(sum - 10, sum + 10, sum - 100, sum + 1),
                        clue = "Add ones first, then tens, then hundreds.",
                        random = random
                    )
                }
            }
            2 -> {
                // Subtract by counting back or finding the difference on a drawn number line
                val startBase = random.nextInt(3, 9) * 10
                val low = startBase + random.nextInt(2, 9)
                val diff = random.nextInt(4, 14)
                val high = low + diff
                val lineMin = ((low - 4) / 5) * 5
                val lineMax = (((high + 4) + 4) / 5) * 5
                val step = if (lineMax - lineMin <= 20) 2 else 5

                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Use the number line: $high - $low = ?",
                    correctVal = diff,
                    minVal = 1,
                    maxVal = 30,
                    preferredDistractors = listOf(diff + 1, (diff - 1).coerceAtLeast(1), diff + 2, diff + 10),
                    questionType = QuestionType.NUMBER_LINE,
                    visual = QuestionVisual.NumberLine(
                        min = lineMin,
                        max = lineMax,
                        step = step,
                        target = high,
                        jumpFrom = low,
                        jumpTo = high
                    ),
                    clue = "Count the jumps from $low up to $high.",
                    random = random
                )
            }
            3 -> {
                // Missing number problems (e.g. 45 + ? = 82)
                val a = random.nextInt(18, 68)
                val missing = random.nextInt(14, 59)
                val target = a + missing
                val prompt = if (random.nextBoolean()) "$a + ? = $target" else "? - $missing = $a"
                val ans = if (prompt.startsWith("?")) target else missing
                val clue = if (prompt.startsWith("?")) {
                    "Add $a and $missing together to find the start."
                } else {
                    "Find the gap between $a and $target."
                }
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = prompt,
                    correctVal = ans,
                    minVal = 1,
                    maxVal = 200,
                    preferredDistractors = listOf(ans + 10, (ans - 10).coerceAtLeast(1), ans + 1, abs(target - missing)),
                    clue = clue,
                    random = random
                )
            }
            else -> {
                // Short sea word problem (< 25 words)
                val name = MathQuestionHelpers.childNames.random(random)
                val item = MathQuestionHelpers.seaWordItems.random(random)
                val maxPool = if (tier == 0) 90 else 450
                if (random.nextBoolean()) {
                    val a = random.nextInt(24, maxPool / 2)
                    val b = random.nextInt(18, maxPool / 2)
                    val total = a + b
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$name found $a ${item.plural} and $b more. Total?",
                        correctVal = total,
                        minVal = 10,
                        maxVal = 1000,
                        preferredDistractors = listOf(total - 10, total + 10, abs(a - b), total + 1),
                        questionType = QuestionType.PICTURE_SINGLE,
                        visual = QuestionVisual.SingleEmoji(item.emoji),
                        clue = "Put $a and $b together by adding.",
                        random = random
                    )
                } else {
                    val start = random.nextInt(45, maxPool)
                    val gave = random.nextInt(16, start - 9)
                    val left = start - gave
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$name had $start ${item.plural} and gave away $gave. Left?",
                        correctVal = left,
                        minVal = 1,
                        maxVal = 900,
                        preferredDistractors = listOf(left + 10, (left - 10).coerceAtLeast(1), start + gave, left + 1),
                        questionType = QuestionType.PICTURE_SINGLE,
                        visual = QuestionVisual.SingleEmoji(item.emoji),
                        clue = "Subtract $gave from $start to see what stays.",
                        random = random
                    )
                }
            }
        }
    }

    // Round 3: Multiplication & division facts (2,3,4,5,10 early; 6,7,8,9 later), inverse division, dot arrays, expressions, word problems
    private fun generateRound3(tier: Int, random: Random): Question {
        val factorPool = when (tier) {
            0 -> listOf(2, 3, 4, 5, 10)
            1 -> listOf(6, 7, 8, 9)
            else -> listOf(6, 7, 8, 9)
        }
        val table = factorPool.random(random)
        val other = random.nextInt(2, 11)

        return when (random.nextInt(4)) {
            0 -> {
                // Times table or inverse division fact
                val product = table * other
                if (random.nextBoolean()) {
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$table × $other = ?",
                        correctVal = product,
                        minVal = 4,
                        maxVal = 120,
                        preferredDistractors = listOf(product + table, (product - table).coerceAtLeast(2), table + other, product + 1),
                        clue = "Count $table equal groups of $other.",
                        random = random
                    )
                } else {
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$table × $other = $product, so $product ÷ $table = ?",
                        correctVal = other,
                        minVal = 1,
                        maxVal = 20,
                        preferredDistractors = listOf(other + 1, (other - 1).coerceAtLeast(1), table, other + 2),
                        clue = "Use the matching times fact in reverse.",
                        random = random
                    )
                }
            }
            1 -> {
                // Drawn dot array: count total
                val rows = table.coerceIn(2, 9)
                val cols = other.coerceIn(2, 9)
                val total = rows * cols
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "How many dots in this array?",
                    correctVal = total,
                    minVal = 4,
                    maxVal = 100,
                    preferredDistractors = listOf(total + cols, (total - cols).coerceAtLeast(2), rows + cols, total + 1),
                    questionType = QuestionType.DOT_ARRAY,
                    visual = QuestionVisual.DotArray(rows = rows, cols = cols),
                    clue = "Multiply the rows by the dots in each row.",
                    random = random
                )
            }
            2 -> {
                // Which expression gives the total of a drawn dot array?
                val rows = table.coerceIn(2, 7)
                val cols = other.coerceIn(2, 8).let { if (it == rows) it + 1 else it }
                val total = rows * cols
                val correctExpr = if (random.nextBoolean()) "$rows × $cols" else "$cols × $rows"
                val wrongCandidates = listOf(
                    "$rows + $cols",
                    "$rows × ${rows}",
                    "$cols + $cols",
                    "${rows + 1} × $cols",
                    "$rows + $rows + $rows"
                ).filter { evalSimpleExpr(it) != total }
                MathQuestionHelpers.buildStringQuestion(
                    prompt = "Which gives the total dots?",
                    correctOption = correctExpr,
                    distractorPool = wrongCandidates,
                    questionType = QuestionType.DOT_ARRAY,
                    visual = QuestionVisual.DotArray(rows = rows, cols = cols),
                    clue = "Multiply the rows by the columns to find all dots.",
                    random = random
                )
            }
            else -> {
                // Sea-themed multiplication or sharing word problem
                val name = MathQuestionHelpers.childNames.random(random)
                val item = MathQuestionHelpers.seaWordItems.random(random)
                val product = table * other
                if (random.nextBoolean()) {
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$name has $table bags with $other ${item.plural} each. Total?",
                        correctVal = product,
                        minVal = 4,
                        maxVal = 120,
                        preferredDistractors = listOf(product + table, (product - table).coerceAtLeast(2), table + other, product + 2),
                        questionType = QuestionType.PICTURE_SINGLE,
                        visual = QuestionVisual.SingleEmoji(item.emoji),
                        clue = "Multiply $table bags by $other in each bag.",
                        random = random
                    )
                } else {
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$name puts $product ${item.plural} equally into $table bags. Each bag?",
                        correctVal = other,
                        minVal = 2,
                        maxVal = 20,
                        preferredDistractors = listOf(other + 1, (other - 1).coerceAtLeast(1), table, other + 2),
                        questionType = QuestionType.PICTURE_SINGLE,
                        visual = QuestionVisual.SingleEmoji(item.emoji),
                        clue = "Share $product evenly across the $table bags.",
                        random = random
                    )
                }
            }
        }
    }

    // Round 4: Measure (length mm/cm/m, mass scale dial/order/add, clock to 5 mins, hour-hand estimate, am/pm)
    private fun generateRound4(tier: Int, random: Random): Question {
        return when (random.nextInt(5)) {
            0 -> {
                // Length units & conversions (mm, cm, m)
                if (tier == 0 && random.nextBoolean()) {
                    val items = listOf(
                        Triple("Length of a tiny pearl?", "mm", listOf("cm", "m", "kg")),
                        Triple("Length of a seashell?", "cm", listOf("mm", "m", "g")),
                        Triple("Length of a whale?", "m", listOf("mm", "cm", "kg")),
                        Triple("Thickness of a coin?", "mm", listOf("cm", "m", "l"))
                    )
                    val (prompt, ans, dist) = items.random(random)
                    val clue = when (ans) {
                        "mm" -> "Think of the tiniest mark on a ruler."
                        "cm" -> "Use the everyday ruler unit for small objects."
                        else -> "Pick the big length unit used for huge animals."
                    }
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Best unit: $prompt",
                        correctOption = ans,
                        distractorPool = dist,
                        clue = clue,
                        random = random
                    )
                } else {
                    when (random.nextInt(4)) {
                        0 -> {
                            val m = random.nextInt(2, 68)
                            val cm = m * 100
                            MathQuestionHelpers.buildNumericQuestion(
                                prompt = "$m m = ? cm",
                                correctVal = cm,
                                minVal = 100,
                                maxVal = 10_000,
                                preferredDistractors = listOf(m * 10, m * 1000, cm + 100),
                                clue = "Each metre equals one hundred centimetres.",
                                random = random
                            )
                        }
                        1 -> {
                            val m = random.nextInt(12, 55)
                            val cm = m * 100
                            MathQuestionHelpers.buildNumericQuestion(
                                prompt = "$cm cm = ? m",
                                correctVal = m,
                                minVal = 1,
                                maxVal = 100,
                                preferredDistractors = listOf(m * 10, (cm / 1000).coerceAtLeast(1), m + 10),
                                clue = "Every hundred centimetres makes one metre.",
                                random = random
                            )
                        }
                        2 -> {
                            val cm = random.nextInt(3, 25)
                            val mm = cm * 10
                            MathQuestionHelpers.buildNumericQuestion(
                                prompt = "$cm cm = ? mm",
                                correctVal = mm,
                                minVal = 10,
                                maxVal = 500,
                                preferredDistractors = listOf(cm * 100, mm + 10, (mm - 10).coerceAtLeast(10)),
                                clue = "Each centimetre has ten tiny millimetres.",
                                random = random
                            )
                        }
                        else -> {
                            val m = random.nextInt(1, 9)
                            val mm = m * 1000
                            MathQuestionHelpers.buildNumericQuestion(
                                prompt = "$m m = ? mm",
                                correctVal = mm,
                                minVal = 100,
                                maxVal = 12_000,
                                preferredDistractors = listOf(m * 100, m * 10, mm + 1000),
                                clue = "Each metre holds one thousand millimetres.",
                                random = random
                            )
                        }
                    }
                }
            }
            1 -> {
                // Mass: drawn scale dial (in g or kg)
                if (random.nextBoolean()) {
                    val valueG = listOf(150, 200, 250, 350, 400, 550, 650, 750, 850, 900).random(random)
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "What mass is shown?",
                        correctOption = "$valueG g",
                        distractorPool = listOf(
                            "${valueG + 50} g",
                            "${(valueG - 50).coerceAtLeast(50)} g",
                            "${valueG + 100} g",
                            "${(valueG - 100).coerceAtLeast(50)} g"
                        ),
                        questionType = QuestionType.SCALE_DIAL,
                        visual = QuestionVisual.ScaleDial(value = valueG, maxVal = 1000, majorStep = 100, unit = "g"),
                        clue = "Check the big marks first, then halfway ticks.",
                        random = random
                    )
                } else {
                    val valueKg = random.nextInt(1, 9)
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "What mass is shown?",
                        correctOption = "$valueKg kg",
                        distractorPool = listOf(
                            "${valueKg + 1} kg",
                            "${(valueKg - 1).coerceAtLeast(0)} kg",
                            "${valueKg + 2} kg",
                            "${valueKg * 100} g"
                        ),
                        questionType = QuestionType.SCALE_DIAL,
                        visual = QuestionVisual.ScaleDial(value = valueKg, maxVal = 10, majorStep = 1, unit = "kg"),
                        clue = "Follow the pointer around the dial carefully.",
                        random = random
                    )
                }
            }
            2 -> {
                // Order masses lightest to heaviest OR add masses (e.g. 225g + 100g + 150g)
                if (random.nextBoolean()) {
                    val light = random.nextInt(2, 8) * 100 + 50
                    val kgVal = listOf(1, 2).random(random)
                    val heavy = kgVal * 1000 + random.nextInt(2, 6) * 100
                    val lStr = "${light}g"
                    val mStr = "${kgVal}kg"
                    val hStr = "${heavy}g"
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Order lightest to heaviest:",
                        correctOption = "$lStr, $mStr, $hStr",
                        distractorPool = listOf(
                            "$hStr, $mStr, $lStr",
                            "$mStr, $lStr, $hStr",
                            "$lStr, $hStr, $mStr"
                        ),
                        clue = "Change kilograms into grams first to compare.",
                        random = random
                    )
                } else {
                    val m1 = listOf(125, 175, 225, 250).random(random)
                    val m2 = listOf(100, 150, 200).random(random)
                    val m3 = listOf(50, 125, 150, 175).random(random)
                    val total = m1 + m2 + m3
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "$m1 g + $m2 g + $m3 g = ?",
                        correctOption = "$total g",
                        distractorPool = listOf(
                            "${total + 50} g",
                            "${(total - 50).coerceAtLeast(50)} g",
                            "${total + 100} g",
                            "${total + 25} g"
                        ),
                        clue = "Add two easy masses first, then add the last one.",
                        random = random
                    )
                }
            }
            3 -> {
                // Clock to 5 minutes OR estimate from hour hand only
                val hour = random.nextInt(1, 13)
                if (tier > 0 && random.nextBoolean()) {
                    // Hour-hand-only estimate (around half past vs o'clock)
                    val isHalf = random.nextBoolean()
                    val minute = if (isHalf) 30 else 0
                    val correct = if (isHalf) "About $hour:30" else "About $hour:00"
                    val hNext = if (hour == 12) 1 else hour + 1
                    val hPrev = if (hour == 1) 12 else hour - 1
                    val hOpposite = ((hour + 5) % 12) + 1
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Estimate the time:",
                        correctOption = correct,
                        distractorPool = listOf(
                            if (isHalf) "About $hNext:00" else "About $hour:30",
                            "About $hPrev:30",
                            "About $hOpposite:00",
                            "About $hOpposite:30"
                        ),
                        questionType = QuestionType.CLOCK_FACE,
                        visual = QuestionVisual.ClockFace(hour = hour, minute = minute, showMinuteHand = false),
                        clue = "See where the short hour hand sits around the clock.",
                        random = random
                    )
                } else {
                    val minute = random.nextInt(1, 12) * 5
                    val minStr = minute.toString().padStart(2, '0')
                    val nextHour = if (hour == 12) 1 else hour + 1
                    val wrongMin1 = ((minute + 5) % 60).toString().padStart(2, '0')
                    val wrongMin2 = ((minute + 55) % 60).toString().padStart(2, '0')
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "What time is shown?",
                        correctOption = "$hour:$minStr",
                        distractorPool = listOf("$hour:$wrongMin1", "$nextHour:$minStr", "$hour:$wrongMin2"),
                        questionType = QuestionType.CLOCK_FACE,
                        visual = QuestionVisual.ClockFace(hour = hour, minute = minute, showMinuteHand = true),
                        clue = "Read the short hand, then count fives for minutes.",
                        random = random
                    )
                }
            }
            else -> {
                // am and pm word problems
                val name = MathQuestionHelpers.childNames.random(random)
                val startAm = random.nextInt(7, 12)
                val endPm = random.nextInt(1, 6)
                val hoursBetween = (12 - startAm) + endPm
                if (random.nextBoolean()) {
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "Swim club runs from $startAm am to $endPm pm. How many hours?",
                        correctVal = hoursBetween,
                        minVal = 1,
                        maxVal = 14,
                        preferredDistractors = listOf(hoursBetween + 1, (hoursBetween - 1).coerceAtLeast(1), abs(startAm - endPm), hoursBetween + 2),
                        clue = "Count from $startAm am up to noon, then add $endPm.",
                        random = random
                    )
                } else {
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "$name starts diving at $startAm am for $hoursBetween hours. End time?",
                        correctOption = "$endPm pm",
                        distractorPool = listOf(
                            "${endPm + 1} pm",
                            "${(endPm - 1).coerceAtLeast(1)} pm",
                            "$endPm am",
                            "${endPm + 2} pm"
                        ),
                        clue = "Count $hoursBetween hours forward past noon.",
                        random = random
                    )
                }
            }
        }
    }

    // Round 5: Tally chart, bar chart, pictogram (symbol = 2, half symbols), Carroll diagram, angles & turns, grid position
    private fun generateRound5(tier: Int, random: Random): Question {
        return when (random.nextInt(6)) {
            0 -> {
                // Tally chart (count tally marks)
                val picked = MathQuestionHelpers.seaItems.take(4)
                val counts = (3..14).shuffled(random).take(4)
                val rows = picked.zip(counts) { item, c -> "${item.emoji} ${item.plural}" to c }
                val idx = random.nextInt(4)
                val correct = counts[idx]
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "How many ${picked[idx].plural}?",
                    correctVal = correct,
                    minVal = 1,
                    maxVal = 20,
                    preferredDistractors = listOf(correct + 1, (correct - 1).coerceAtLeast(1), correct + 5, (correct - 2).coerceAtLeast(1)),
                    questionType = QuestionType.TALLY_CHART,
                    visual = QuestionVisual.TallyChart(rows),
                    clue = "Count each crossed bundle first, then extra marks.",
                    random = random
                )
            }
            1 -> {
                // Bar chart (value, most/least popular, more/fewer)
                val picked = MathQuestionHelpers.seaItems.take(4)
                val counts = (2..12).shuffled(random).take(4)
                val rows = picked.zip(counts) { item, c -> item.emoji to c }
                if (tier == 0) {
                    val askMost = random.nextBoolean()
                    val bestIdx = if (askMost) counts.indices.maxBy { counts[it] } else counts.indices.minBy { counts[it] }
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = if (askMost) "Which is most popular?" else "Which is least popular?",
                        correctOption = picked[bestIdx].plural,
                        distractorPool = picked.filterIndexed { i, _ -> i != bestIdx }.map { it.plural },
                        questionType = QuestionType.BAR_CHART,
                        visual = QuestionVisual.BarChart(rows, scaleStep = 2),
                        clue = "Compare the bar heights against the number scale.",
                        random = random
                    )
                } else {
                    val maxIdx = counts.indices.maxBy { counts[it] }
                    val minIdx = counts.indices.minBy { counts[it] }
                    val diff = counts[maxIdx] - counts[minIdx]
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "How many more ${picked[maxIdx].plural} than ${picked[minIdx].plural}?",
                        correctVal = diff,
                        minVal = 1,
                        maxVal = 16,
                        preferredDistractors = listOf(diff + 1, (diff - 1).coerceAtLeast(1), counts[maxIdx] + counts[minIdx], counts[maxIdx]),
                        questionType = QuestionType.BAR_CHART,
                        visual = QuestionVisual.BarChart(rows, scaleStep = 2),
                        clue = "Read both bar heights on the scale, then subtract.",
                        random = random
                    )
                }
            }
            2 -> {
                // Pictogram where 1 symbol = 2, with half symbols for odd numbers
                val picked = MathQuestionHelpers.seaItems.take(4)
                val oddValues = listOf(3, 5, 7, 9, 11).shuffled(random)
                val evenValues = listOf(4, 6, 8, 10).shuffled(random)
                val counts = listOf(oddValues[0], evenValues[0], oddValues[1], evenValues[1]).shuffled(random)
                val rows = picked.zip(counts) { item, c -> "${item.emoji} ${item.plural}" to c }
                val idx = counts.indexOfFirst { it % 2 == 1 }.coerceAtLeast(0)
                val ans = counts[idx]
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "How many ${picked[idx].plural}?",
                    correctVal = ans,
                    minVal = 1,
                    maxVal = 16,
                    preferredDistractors = listOf(ans + 1, (ans - 1).coerceAtLeast(1), ans / 2 + 1, ans * 2),
                    questionType = QuestionType.PICTOGRAM,
                    visual = QuestionVisual.Pictogram(items = rows, scalePerSymbol = 2, symbolType = "pearl"),
                    clue = "Each whole pearl equals two; half equals one.",
                    random = random
                )
            }
            3 -> {
                // Carroll diagram: 2 rules, ask how many belong in target box
                val c00Count = random.nextInt(1, 5)
                val c01Count = random.nextInt(1, 5)
                val c10Count = random.nextInt(1, 5)
                val c11Count = random.nextInt(1, 5)

                val cells = listOf(
                    listOf(
                        List(c00Count) { "square" to "gold" },
                        List(c01Count) { "circle" to "gold" }
                    ),
                    listOf(
                        List(c10Count) { "square" to "blue" },
                        List(c11Count) { "triangle" to "blue" }
                    )
                )
                val targetRow = random.nextInt(2)
                val targetCol = random.nextInt(2)
                val targetCount = cells[targetRow][targetCol].size
                val colorRule = if (targetRow == 0) "gold" else "not gold"
                val sideRule = if (targetCol == 0) "4 sides" else "not 4 sides"

                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "How many shapes are $colorRule and $sideRule?",
                    correctVal = targetCount,
                    minVal = 1,
                    maxVal = 8,
                    preferredDistractors = listOf(
                        c00Count + c01Count,
                        c00Count + c10Count,
                        targetCount + 1,
                        (targetCount - 1).coerceAtLeast(1)
                    ),
                    questionType = QuestionType.CARROLL_DIAGRAM,
                    visual = QuestionVisual.CarrollDiagram(
                        colHeaders = "4 sides" to "Not 4 sides",
                        rowHeaders = "Gold" to "Not gold",
                        cells = cells,
                        highlightRow = targetRow,
                        highlightCol = targetCol
                    ),
                    clue = "Match both labels: the row rule and column rule.",
                    random = random
                )
            }
            4 -> {
                // Angles (right/smaller/bigger, order 3 drawn angles) or Clock turns
                when (random.nextInt(3)) {
                    0 -> {
                        val kind = random.nextInt(3)
                        val (deg, correct) = when (kind) {
                            0 -> random.nextInt(30, 70) to "Smaller than right"
                            1 -> 90 to "Right angle"
                            else -> random.nextInt(115, 155) to "Bigger than right"
                        }
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Compare this angle to a right angle:",
                            correctOption = correct,
                            distractorPool = listOf("Right angle", "Smaller than right", "Bigger than right", "Straight line"),
                            questionType = QuestionType.ANGLE_VISUAL,
                            visual = QuestionVisual.AngleVisual(deg),
                            clue = "Compare the opening to a square corner.",
                            random = random
                        )
                    }
                    1 -> {
                        val small = random.nextInt(25, 48)
                        val mid = random.nextInt(70, 95)
                        val big = random.nextInt(120, 155)
                        val pairs = listOf("A" to small, "B" to mid, "C" to big)
                        val shuffledAngles = listOf(small, mid, big).shuffled(random)
                        val assigned = listOf("A", "B", "C").zip(shuffledAngles)
                        val sortedLabels = assigned.sortedBy { it.second }.joinToString(", ") { it.first }
                        val allPerms = listOf(
                            "A, B, C", "A, C, B", "B, A, C", "B, C, A", "C, A, B", "C, B, A"
                        )
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "Order angles smallest to largest:",
                            correctOption = sortedLabels,
                            distractorPool = allPerms.filter { it != sortedLabels },
                            questionType = QuestionType.ANGLE_ORDER,
                            visual = QuestionVisual.AngleOrder(assigned),
                            clue = "Compare how wide each pair of lines opens.",
                            random = random
                        )
                    }
                    else -> {
                        // Clockwise or anticlockwise turn on clock face
                        val startHour = listOf(12, 3, 6, 9).random(random)
                        val turns = listOf(
                            Triple(3, "Quarter turn", listOf("Half turn", "Three-quarter turn", "Full turn")),
                            Triple(6, "Half turn", listOf("Quarter turn", "Three-quarter turn", "Full turn")),
                            Triple(9, "Three-quarter turn", listOf("Quarter turn", "Half turn", "Full turn"))
                        )
                        val (delta, turnName, distractors) = turns.random(random)
                        val clockwise = random.nextBoolean()
                        val endHour = if (clockwise) {
                            ((startHour - 1 + delta) % 12) + 1
                        } else {
                            ((startHour - 1 - delta + 12) % 12) + 1
                        }
                        val dirWord = if (clockwise) "clockwise" else "anticlockwise"
                        MathQuestionHelpers.buildStringQuestion(
                            prompt = "From $startHour to $endHour $dirWord is a:",
                            correctOption = turnName,
                            distractorPool = distractors,
                            questionType = QuestionType.CLOCK_TURN,
                            visual = QuestionVisual.ClockTurn(startHour = startHour, endHour = endHour, clockwise = clockwise),
                            clue = "Picture how much of the clock face the hand swept.",
                            random = random
                        )
                    }
                }
            }
            else -> {
                // Position on a grid (C, 3) & new square after moving up/down/left/right
                val cols = listOf("A", "B", "C", "D", "E")
                val rows = 5
                val colIdx = random.nextInt(0, cols.size)
                val rowNum = random.nextInt(1, rows + 1)

                if (tier == 0 || random.nextBoolean()) {
                    val correct = "(${cols[colIdx]}, $rowNum)"
                    val altCol = (colIdx + 1) % cols.size
                    val altRow = (rowNum % rows) + 1
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Which square has the dot?",
                        correctOption = correct,
                        distractorPool = listOf(
                            "(${cols[altCol]}, $rowNum)",
                            "(${cols[colIdx]}, $altRow)",
                            "(${cols[(rowNum - 1).coerceIn(0, cols.lastIndex)]}, ${colIdx + 1})",
                            "(${cols[altCol]}, $altRow)"
                        ),
                        questionType = QuestionType.GRID_POSITION,
                        visual = QuestionVisual.GridPosition(cols = cols, rows = rows, markerCol = colIdx, markerRow = rowNum),
                        clue = "Go across to the letter first, then up to the row.",
                        random = random
                    )
                } else {
                    // Move from marked square
                    val moveSteps = random.nextInt(1, 3)
                    val moveHorizontal = random.nextBoolean()
                    val (dirText, targetCol, targetRow) = if (moveHorizontal) {
                        if (colIdx >= 2) {
                            Triple("$moveSteps left", colIdx - moveSteps, rowNum)
                        } else {
                            Triple("$moveSteps right", colIdx + moveSteps, rowNum)
                        }
                    } else {
                        if (rowNum <= 3) {
                            Triple("$moveSteps up", colIdx, rowNum + moveSteps)
                        } else {
                            Triple("$moveSteps down", colIdx, rowNum - moveSteps)
                        }
                    }
                    val correct = "(${cols[targetCol]}, $targetRow)"
                    MathQuestionHelpers.buildStringQuestion(
                        prompt = "Move $moveSteps ${dirText.substringAfter(' ')} from the dot:",
                        correctOption = correct,
                        distractorPool = listOf(
                            "(${cols[colIdx]}, $rowNum)",
                            "(${cols[(targetCol + 1) % cols.size]}, $targetRow)",
                            "(${cols[targetCol]}, ${(targetRow % rows) + 1})",
                            "(${cols[(targetCol + 2) % cols.size]}, $rowNum)"
                        ),
                        questionType = QuestionType.GRID_POSITION,
                        visual = QuestionVisual.GridPosition(cols = cols, rows = rows, markerCol = colIdx, markerRow = rowNum),
                        clue = "Start at the dot and step along the squares.",
                        random = random
                    )
                }
            }
        }
    }

    private fun numberToShortWords(th: Int, h: Int, t: Int, u: Int): String {
        val onesWords = arrayOf("", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine")
        val tensWords = arrayOf("", "ten", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety")
        val teensWords = arrayOf("ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen")

        val sb = StringBuilder()
        sb.append(onesWords[th]).append(" thousand")
        if (h > 0) sb.append(", ").append(onesWords[h]).append(" hundred")
        val rem = t * 10 + u
        if (rem > 0) {
            sb.append(" ")
            when {
                rem < 10 -> sb.append(onesWords[u])
                rem in 10..19 -> sb.append(teensWords[rem - 10])
                u == 0 -> sb.append(tensWords[t])
                else -> sb.append(tensWords[t]).append("-").append(onesWords[u])
            }
        }
        return sb.toString().replaceFirstChar { it.uppercaseChar() }
    }

    private fun evalSimpleExpr(expr: String): Int {
        val parts = expr.split(" ")
        if (parts.size == 3) {
            val a = parts[0].toIntOrNull() ?: return -1
            val b = parts[2].toIntOrNull() ?: return -1
            return when (parts[1]) {
                "×" -> a * b
                "+" -> a + b
                else -> -1
            }
        }
        if (parts.size == 5 && parts[1] == "+" && parts[3] == "+") {
            return (parts[0].toIntOrNull() ?: 0) + (parts[2].toIntOrNull() ?: 0) + (parts[4].toIntOrNull() ?: 0)
        }
        return -1
    }
}
