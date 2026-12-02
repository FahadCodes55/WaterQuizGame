package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import kotlin.random.Random

internal object MathHardRound4DataProbRatioTransform {

    fun generate(topicId: String, tier: Int, random: Random): Question = when (topicId) {
        "r4_averages_range" -> averagesRange(tier, random)
        "r4_bar_chart" -> barChart(tier, random)
        "r4_line_graph" -> lineGraph(tier, random)
        "r4_dot_plot" -> dotPlot(tier, random)
        "r4_pie_chart" -> pieChart(tier, random)
        "r4_probability" -> probability(tier, random)
        "r4_ratio_proportion" -> ratioProportion(tier, random)
        "r4_coordinates_4q" -> coordinates4Q(tier, random)
        "r4_translation_reflection" -> translationReflection(tier, random)
        else -> rotation90(tier, random)
    }

    private fun averagesRange(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                // Mode or Range of 5 numbers
                val base = random.nextInt(3, 12)
                val modeVal = base + 2
                val list = listOf(base, modeVal, modeVal, base + 4, base + 7).shuffled(random)
                val range = list.max() - list.min()
                val sorted = list.sorted()
                val median = sorted[2]
                if (random.nextBoolean()) {
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "Find the MODE of: ${list.joinToString(", ")}",
                        correctVal = modeVal,
                        minVal = 1,
                        maxVal = 40,
                        preferredDistractors = listOf(range, base, base + 7),
                        hint = "Most common number = $modeVal",
                        clue = "Look for the value that appears most often.",
                        random = random
                    )
                } else {
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "Find the RANGE of: ${list.joinToString(", ")}",
                        correctVal = range,
                        minVal = 1,
                        maxVal = 40,
                        preferredDistractors = listOf(median, modeVal, list.max() + list.min()),
                        hint = "${list.max()} − ${list.min()} = $range",
                        clue = "Subtract the smallest number from the biggest number.",
                        random = random
                    )
                }
            }
            1 -> {
                // Median of 5 unsorted numbers (distinct from middle unsorted!)
                val nums = (4..24).shuffled(random).take(5)
                val sorted = nums.sorted()
                val median = sorted[2]
                // Ensure unsorted middle != median so trap is distinct
                val display = if (nums[2] == median) listOf(nums[0], nums[2], nums[1], nums[3], nums[4]) else nums
                val range = sorted.last() - sorted.first()
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Find the MEDIAN of: ${display.joinToString(", ")}",
                    correctVal = median,
                    minVal = 1,
                    maxVal = 40,
                    preferredDistractors = listOf(display[2], range, sorted[1], sorted[3]),
                    hint = "Order first → middle is $median",
                    clue = "Sort the numbers from smallest to largest, then pick the middle.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
            else -> {
                // Mean of 4 or 5 numbers constructed with exact integer mean
                val mean = random.nextInt(6, 16)
                val count = if (random.nextBoolean()) 4 else 5
                val offsets = if (count == 4) listOf(-4, -1, 1, 4) else listOf(-5, -2, 0, 3, 4)
                val nums = offsets.map { mean + it }.shuffled(random)
                val sorted = nums.sorted()
                val median = if (count == 5) sorted[2] else (sorted[1] + sorted[2]) / 2
                val range = sorted.last() - sorted.first()
                val sum = nums.sum()
                MathQuestionHelpers.buildNumericQuestion(
                    prompt = "Find the MEAN of: ${nums.joinToString(", ")}",
                    correctVal = mean,
                    minVal = 1,
                    maxVal = 60,
                    preferredDistractors = listOf(sum, range, median + 1, mean + 2, (mean - 2).coerceAtLeast(1)),
                    hint = "$sum ÷ $count = $mean",
                    clue = "Add all the numbers together, then share equally.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun barChart(tier: Int, random: Random): Question {
        val step = listOf(4, 5, 10).random(random)
        val icons = listOf("🐠", "🦀", "🐢", "🐙")
        val vals = (1..6).shuffled(random).take(4).map { it * step }
        val items = icons.zip(vals)
        return if (tier == 0) {
            val targetIdx = random.nextInt(4)
            val (emoji, v) = items[targetIdx]
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "How many $emoji are shown?",
                correctVal = v,
                minVal = 1,
                maxVal = step * 8,
                preferredDistractors = vals.filter { it != v } + listOf(v + step, (v - step).coerceAtLeast(1)),
                questionType = QuestionType.BAR_CHART,
                visual = QuestionVisual.BarChart(items, scaleStep = step),
                hint = "$emoji bar reaches $v",
                clue = "Read the top of the $emoji bar across to the number scale.",
                random = random
            )
        } else {
            val i1 = 0
            val i2 = random.nextInt(1, 4)
            val diff = kotlin.math.abs(vals[i1] - vals[i2])
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "Difference between ${icons[i1]} and ${icons[i2]}?",
                correctVal = diff,
                minVal = 1,
                maxVal = step * 8,
                preferredDistractors = listOf(vals[i1] + vals[i2], diff + step, (diff - step).coerceAtLeast(1)),
                questionType = QuestionType.BAR_CHART,
                visual = QuestionVisual.BarChart(items, scaleStep = step),
                hint = "${maxOf(vals[i1], vals[i2])} − ${minOf(vals[i1], vals[i2])} = $diff",
                clue = "Read both bars on the scale, then subtract small from big.",
                random = random
            )
        }
    }

    private fun lineGraph(tier: Int, random: Random): Question {
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri")
        val step = 5
        val vals = List(5) { random.nextInt(2, 9) * step }
        val pts = days.zip(vals)
        return if (tier == 0) {
            val idx = random.nextInt(5)
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "What was the value on ${days[idx]}?",
                correctVal = vals[idx],
                minVal = 1,
                maxVal = 60,
                preferredDistractors = listOf(vals[idx] + step, (vals[idx] - step).coerceAtLeast(1), vals[(idx + 1) % 5]),
                questionType = QuestionType.LINE_GRAPH,
                visual = QuestionVisual.LineGraphVisual(pts, scaleStep = step),
                hint = "${days[idx]} = ${vals[idx]}",
                clue = "Find ${days[idx]} on the bottom, then trace straight to the scale.",
                random = random
            )
        } else {
            val total = vals.sum()
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "Total across all 5 days?",
                correctVal = total,
                minVal = 20,
                maxVal = 300,
                preferredDistractors = listOf(total + step, (total - step).coerceAtLeast(10), total + 10),
                questionType = QuestionType.LINE_GRAPH,
                visual = QuestionVisual.LineGraphVisual(pts, scaleStep = step),
                hint = "${vals.joinToString(" + ")} = $total",
                clue = "Read all five day points on the scale and add them up.",
                random = random
            )
        }
    }

    private fun dotPlot(tier: Int, random: Random): Question {
        val startNum = random.nextInt(1, 5)
        val nums = (startNum..(startNum + 4)).toList()
        val counts = nums.map { n -> n to random.nextInt(1, 5) }
        val totalDots = counts.sumOf { it.second }
        return if (tier < 2) {
            val cutoff = nums[2]
            val atLeast = counts.filter { it.first >= cutoff }.sumOf { it.second }
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "How many dots are $cutoff or more?",
                correctVal = atLeast,
                minVal = 1,
                maxVal = 25,
                preferredDistractors = listOf(totalDots, totalDots - atLeast, atLeast + 1, (atLeast - 1).coerceAtLeast(1)),
                questionType = QuestionType.DOT_PLOT,
                visual = QuestionVisual.DotPlotVisual(counts),
                hint = "Count dots at $cutoff+ → $atLeast",
                clue = "Count every dot in columns from $cutoff up to the right.",
                random = random
            )
        } else {
            val sumValues = counts.sumOf { it.first * it.second }
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "Sum of all values shown on the dot plot?",
                correctVal = sumValues,
                minVal = 5,
                maxVal = 200,
                preferredDistractors = listOf(totalDots, sumValues + 2, (sumValues - 2).coerceAtLeast(2), nums.sum()),
                questionType = QuestionType.DOT_PLOT,
                visual = QuestionVisual.DotPlotVisual(counts),
                hint = "Add every dot's value = $sumValues",
                clue = "Multiply each number by its dot count, then add them all.",
                random = random
            )
        }
    }

    private fun pieChart(tier: Int, random: Random): Question {
        val presets = listOf(
            listOf(Triple("Red", 10, 0xFFFF7043L), Triple("Blue", 5, 0xFF29B6F6L), Triple("Gold", 5, 0xFFFFCA28L)),
            listOf(Triple("Red", 15, 0xFFFF7043L), Triple("Blue", 15, 0xFF29B6F6L), Triple("Gold", 10, 0xFFFFCA28L)),
            listOf(Triple("Red", 30, 0xFFFF7043L), Triple("Blue", 20, 0xFF29B6F6L), Triple("Gold", 10, 0xFFFFCA28L))
        )
        val slices = presets.random(random)
        val total = slices.sumOf { it.second }
        val target = slices.first()
        return if (tier == 0) {
            val pct = (target.second * 100) / total
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Total is $total. What % is ${target.first}?",
                correctOption = "$pct%",
                preferredDistractors = listOf("${(100 - pct).coerceAtLeast(10)}%", "${pct + 10}%", "${(pct - 10).coerceAtLeast(5)}%"),
                questionType = QuestionType.PIE_CHART,
                visual = QuestionVisual.PieChartVisual(slices),
                hint = "${target.second}/$total = $pct%",
                clue = "Put ${target.first}'s slice over $total and turn into hundredths.",
                random = random
            )
        } else {
            val frac = MathHardQuestions.formatFraction(target.second, total, allowMixed = false)
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Total is $total. Fraction for ${target.first}?",
                correctOption = frac,
                preferredDistractors = listOf(
                    MathHardQuestions.formatFraction(total - target.second, total, allowMixed = false),
                    "1/5",
                    "2/5",
                    "3/5"
                ),
                questionType = QuestionType.PIE_CHART,
                visual = QuestionVisual.PieChartVisual(slices),
                hint = "${target.second}/$total = $frac",
                clue = "Put ${target.first}'s slice over $total, then simplify.",
                random = random
            )
        }
    }

    private fun probability(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val cases = listOf(
                    Triple(listOf(Triple("Blue", 6, 0xFF29B6F6L), Triple("Red", 0, 0xFFFF7043L)), "Pick Red from this bag:", "Impossible"),
                    Triple(listOf(Triple("Blue", 6, 0xFF29B6F6L)), "Pick Blue from this bag:", "Certain"),
                    Triple(listOf(Triple("Blue", 3, 0xFF29B6F6L), Triple("Red", 3, 0xFFFF7043L)), "Pick Red from this bag:", "Even chance"),
                    Triple(listOf(Triple("Blue", 5, 0xFF29B6F6L), Triple("Red", 1, 0xFFFF7043L)), "Pick Red from this bag:", "Unlikely"),
                    Triple(listOf(Triple("Blue", 5, 0xFF29B6F6L), Triple("Red", 1, 0xFFFF7043L)), "Pick Blue from this bag:", "Likely")
                )
                val (bag, prompt, ans) = cases.random(random)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = prompt,
                    correctOption = ans,
                    preferredDistractors = listOf("Impossible", "Unlikely", "Even chance", "Likely", "Certain").filter { it != ans },
                    questionType = QuestionType.PROBABILITY_BAG,
                    visual = QuestionVisual.ProbabilityBagVisual(bag),
                    hint = ans,
                    clue = "Compare how many matching marbles are inside the bag.",
                    random = random
                )
            }
            1 -> {
                val red = random.nextInt(1, 5)
                val blue = random.nextInt(2, 6)
                val gold = random.nextInt(1, 4)
                val total = (red + blue + gold).coerceAtMost(12)
                val adjBlue = total - red - gold
                val bag = listOf(
                    Triple("Red", red, 0xFFFF7043L),
                    Triple("Blue", adjBlue, 0xFF29B6F6L),
                    Triple("Gold", gold, 0xFFFFCA28L)
                )
                val ans = MathHardQuestions.formatFraction(red, total, allowMixed = false)
                val altTotal = if (total >= 12) total - 1 else total + 1
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Probability of picking Red?",
                    correctOption = ans,
                    preferredDistractors = listOf(
                        MathHardQuestions.formatFraction(adjBlue, total, allowMixed = false),
                        MathHardQuestions.formatFraction(total - red, total, allowMixed = false),
                        "1/$altTotal"
                    ),
                    fallbackDistractors = listOf("1/11", "2/11", "5/12"),
                    questionType = QuestionType.PROBABILITY_BAG,
                    visual = QuestionVisual.ProbabilityBagVisual(bag),
                    hint = "$red out of $total = $ans",
                    clue = "Put Red marbles over the total marbles, then simplify.",
                    random = random
                )
            }
            else -> {
                // Spinner probability as simplified fraction (total weight <= 12)
                val sectors = listOf(
                    Triple("Blue", random.nextInt(2, 5), 0xFF29B6F6L),
                    Triple("Coral", random.nextInt(2, 4), 0xFFFF7043L),
                    Triple("Gold", random.nextInt(1, 4), 0xFFFFCA28L)
                )
                val total = sectors.sumOf { it.second }
                val target = sectors[0]
                val ans = MathHardQuestions.formatFraction(target.second, total, allowMixed = false)
                val altTotal = if (total >= 12) total - 1 else total + 1
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Probability spinner lands on ${target.first}?",
                    correctOption = ans,
                    preferredDistractors = listOf(
                        MathHardQuestions.formatFraction(total - target.second, total, allowMixed = false),
                        "${target.second}/$altTotal",
                        "1/$total"
                    ),
                    fallbackDistractors = listOf("1/12", "5/12", "7/12"),
                    questionType = QuestionType.SPINNER,
                    visual = QuestionVisual.SpinnerVisual(sectors),
                    hint = "${target.second}/$total = $ans",
                    clue = "Put ${target.first}'s wedges over total wedges, then simplify.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun ratioProportion(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val ratios = listOf(2 to 3, 1 to 4, 3 to 5, 2 to 5, 3 to 4)
                val (a, b) = ratios.random(random)
                val scale = random.nextInt(2, 5)
                val ca = a * scale
                val cb = b * scale
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Simplify the ratio $ca : $cb",
                    correctOption = "$a:$b",
                    preferredDistractors = listOf("$b:$a", "${a + 1}:$b", "$a:${b + 1}"),
                    hint = "Divide both by $scale",
                    clue = "Divide both $ca and $cb by the same common factor.",
                    random = random
                )
            }
            1 -> {
                // Direct proportion: N items cost C, cost of M items?
                val n = random.nextInt(3, 7)
                val unitCost = random.nextInt(2, 7)
                val totalN = n * unitCost
                val m = random.nextInt(n + 1, 10)
                val ans = m * unitCost
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "$n pens cost \$$totalN. How much do $m pens cost?",
                    correctOption = "\$$ans",
                    preferredDistractors = listOf("\$${ans + unitCost}", "\$${(ans - unitCost).coerceAtLeast(2)}", "\$${totalN + m}"),
                    hint = "1 pen = \$$unitCost → $m × \$$unitCost = \$$ans",
                    clue = "Find the price of one pen first, then multiply by $m.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
            else -> {
                // Share amount in ratio a:b
                val ratios = listOf(2 to 3, 1 to 4, 3 to 5, 2 to 5, 3 to 7)
                val (a, b) = ratios.random(random)
                val partVal = random.nextInt(4, 12)
                val total = (a + b) * partVal
                val askLarger = random.nextBoolean()
                val ans = (if (askLarger) maxOf(a, b) else minOf(a, b)) * partVal
                val other = (if (askLarger) minOf(a, b) else maxOf(a, b)) * partVal
                val whichWord = if (askLarger) "larger" else "smaller"
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Share \$$total in ratio $a:$b. Find $whichWord share:",
                    correctOption = "\$$ans",
                    preferredDistractors = listOf("\$$other", "\$$partVal", "\$${ans + partVal}"),
                    hint = "$a + $b = ${a + b} parts; 1 part = \$$partVal",
                    clue = "Add $a + $b for total parts, divide \$$total, then scale up.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun coordinates4Q(tier: Int, random: Random): Question {
        val coords = (-4..4).filter { it != 0 }
        val px = if (tier == 0) coords.filter { it < 0 }.random(random) else coords.random(random)
        var py = coords.filter { it < 0 || px < 0 }.random(random)
        if (kotlin.math.abs(px) == kotlin.math.abs(py)) {
            py = if (py > 0) (if (py == 4) -3 else -(py + 1)) else (if (py == -4) 3 else -py + 1)
        }
        val correct = "($px, $py)"
        return MathHardQuestions.buildSafeStringQuestion(
            prompt = "Find the coordinates of point P:",
            correctOption = correct,
            preferredDistractors = listOf("($py, $px)", "(${-px}, $py)", "($px, ${-py})"),
            questionType = QuestionType.FOUR_QUADRANT_GRID,
            visual = QuestionVisual.FourQuadrantGridVisual(maxCoord = 4, points = listOf(Triple("P", px, py))),
            hint = "(x across, y up/down) = $correct",
            clue = "Go across on x first from zero, then up or down on y.",
            random = random
        )
    }

    private fun translationReflection(tier: Int, random: Random): Question {
        return if (tier < 2 && random.nextBoolean()) {
            // Translation of point P(px, py)
            val px = random.nextInt(-3, 2)
            val py = random.nextInt(-2, 3)
            val dx = random.nextInt(1, 4)
            val dy = random.nextInt(1, 4)
            val rightDir = random.nextBoolean()
            val downDir = random.nextBoolean()
            val nx = if (rightDir) px + dx else px - dx
            val ny = if (downDir) py - dy else py + dy
            val hWord = if (rightDir) "right" else "left"
            val vWord = if (downDir) "down" else "up"
            val correct = "($nx, $ny)"
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Move P($px, $py) $dx $hWord, $dy $vWord. New point?",
                correctOption = correct,
                preferredDistractors = listOf("($ny, $nx)", "(${px - dx}, $ny)", "($nx, ${py + dy})", "(${nx + 1}, $ny)"),
                questionType = QuestionType.FOUR_QUADRANT_GRID,
                visual = QuestionVisual.FourQuadrantGridVisual(maxCoord = 4, points = listOf(Triple("P", px, py))),
                hint = "$correct",
                clue = "Shift x $hWord by $dx, then shift y $vWord by $dy.",
                extraTimerSeconds = 5,
                random = random
            )
        } else {
            // Reflection in x-axis or y-axis
            val px = (-4..4).filter { it != 0 }.random(random)
            var py = (-4..4).filter { it != 0 }.random(random)
            if (kotlin.math.abs(px) == kotlin.math.abs(py)) {
                py = if (py > 0) -((py % 3) + 1) else ((kotlin.math.abs(py) % 3) + 1)
            }
            val inX = random.nextBoolean()
            val rx = if (inX) px else -px
            val ry = if (inX) -py else py
            val axisName = if (inX) "x-axis" else "y-axis"
            val correct = "($rx, $ry)"
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Reflect P($px, $py) in the $axisName:",
                correctOption = correct,
                preferredDistractors = listOf("(${-rx}, ${-ry})", "($ry, $rx)", "($px, $py)", "(${-px}, ${-py})"),
                questionType = QuestionType.FOUR_QUADRANT_GRID,
                visual = QuestionVisual.FourQuadrantGridVisual(
                    maxCoord = 4,
                    points = listOf(Triple("P", px, py)),
                    mirrorAxis = if (inX) "x" else "y"
                ),
                hint = "Across $axisName → $correct",
                clue = if (inX) {
                    "Flipping across the x-axis changes the sign of y only."
                } else {
                    "Flipping across the y-axis changes the sign of x only."
                },
                extraTimerSeconds = 5,
                random = random
            )
        }
    }

    private fun rotation90(tier: Int, random: Random): Question {
        val candidates = (-3..3).filter { it != 0 }
        val px = candidates.random(random)
        var py = candidates.random(random)
        if (kotlin.math.abs(px) == kotlin.math.abs(py)) {
            py = if (py > 0) -((py % 2) + 1) else ((kotlin.math.abs(py) % 2) + 1)
        }
        val cw = if (tier == 0) true else random.nextBoolean()
        // Around origin (0,0): CW -> (y, -x), CCW -> (-y, x)
        val nx = if (cw) py else -py
        val ny = if (cw) -px else px
        val dirLabel = if (cw) "clockwise" else "anticlockwise"
        val correct = "($nx, $ny)"
        return MathHardQuestions.buildSafeStringQuestion(
            prompt = "Rotate P($px, $py) 90° $dirLabel around (0,0):",
            correctOption = correct,
            preferredDistractors = listOf("(${-nx}, ${-ny})", "($px, ${-py})", "(${-px}, $py)", "($py, $px)"),
            questionType = QuestionType.FOUR_QUADRANT_GRID,
            visual = QuestionVisual.FourQuadrantGridVisual(
                maxCoord = 4,
                points = listOf(Triple("P", px, py)),
                rotateCenter = 0 to 0,
                rotateDir = if (cw) "cw" else "ccw"
            ),
            hint = "90° $dirLabel → $correct",
            clue = "Picture turning the grid a quarter turn $dirLabel around (0,0).",
            extraTimerSeconds = 5,
            random = random
        )
    }
}
