package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import kotlin.random.Random

internal object MathBeginnerQuestions {

    fun generate(roundInLevel: Int, tier: Int, random: Random = Random.Default): Question {
        return when (roundInLevel.coerceIn(1, 6)) {
            1 -> generateRound1(tier, random)
            2 -> generateRound2(tier, random)
            3 -> generateRound3(tier, random)
            4 -> generateRound4(tier, random)
            5 -> generateRound5(tier, random)
            else -> generateRound6(tier, random)
        }
    }

    // Round 1: Count objects (emoji) up to 20. Which number is bigger or smaller (up to 20).
    private fun generateRound1(tier: Int, random: Random): Question {
        val maxVal = when (tier) {
            0 -> 10
            1 -> 15
            else -> 20
        }
        val minCount = when (tier) {
            0 -> 1
            1 -> 7
            else -> 11
        }
        return if (random.nextInt(10) < 6) {
            val item = MathQuestionHelpers.seaItems.random(random)
            val count = random.nextInt(minCount, maxVal + 1)
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "Count the ${item.plural}!",
                correctVal = count,
                minVal = 1,
                maxVal = 20,
                preferredDistractors = listOf(count - 1, count + 1, count + 2, count - 2),
                questionType = QuestionType.COUNTING_GRID,
                visual = QuestionVisual.CountingGrid(emoji = item.emoji, count = count),
                clue = "Tap and count each ${item.singular} one by one.",
                random = random
            )
        } else {
            val askBigger = random.nextBoolean()
            val poolMin = if (tier == 2) 10 else 1
            val candidates = (poolMin..maxVal).shuffled(random).take(4)
            val answer = if (askBigger) candidates.max() else candidates.min()
            val prompt = if (askBigger) "Which number is biggest?" else "Which number is smallest?"
            val clue = if (askBigger) {
                "Compare the numbers and pick the greatest."
            } else {
                "Compare the numbers and pick the least."
            }
            val options = candidates.shuffled(random)
            Question(
                prompt = prompt,
                options = options.map { it.toString() },
                correctIndex = options.indexOf(answer),
                clue = clue,
                questionType = QuestionType.TEXT_ONLY
            )
        }
    }

    // Round 2: Tens and ones: draw rods & cubes -> "What number?" (up to 99); "How many tens in 47?"
    private fun generateRound2(tier: Int, random: Random): Question {
        val (minNum, maxNum) = when (tier) {
            0 -> 11 to 39
            1 -> 21 to 69
            else -> 41 to 99
        }
        return if (random.nextInt(10) < 6) {
            val number = random.nextInt(minNum, maxNum + 1)
            val tens = number / 10
            val ones = number % 10
            val distractors = buildList {
                MathQuestionHelpers.swappedDigits(number)?.let { add(it) }
                add(number + 10)
                add(number - 10)
                add(number + 1)
                add(number - 1)
                add(tens + ones)
            }
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "What number?",
                correctVal = number,
                minVal = 10,
                maxVal = 99,
                preferredDistractors = distractors,
                questionType = QuestionType.BASE_TEN_BLOCKS,
                visual = QuestionVisual.BaseTenBlocks(tens = tens, ones = ones),
                clue = "Count the tall ten rods first, then the small cubes.",
                random = random
            )
        } else {
            var number = random.nextInt(minNum, maxNum + 1)
            if (number % 10 == number / 10) {
                number = (number / 10) * 10 + ((number % 10 + 3) % 10)
            }
            val tens = number / 10
            val ones = number % 10
            val askTens = random.nextBoolean()
            val prompt = if (askTens) "How many tens in $number?" else "How many ones in $number?"
            val clue = if (askTens) {
                "Look at the left digit in $number."
            } else {
                "Look at the right digit in $number."
            }
            val answer = if (askTens) tens else ones
            val distractors = if (askTens) {
                listOf(ones, tens * 10, tens + 1, tens - 1)
            } else {
                listOf(tens, tens * 10, ones + 1, ones - 1)
            }
            MathQuestionHelpers.buildNumericQuestion(
                prompt = prompt,
                correctVal = answer,
                minVal = 0,
                maxVal = 99,
                preferredDistractors = distractors,
                clue = clue,
                random = random
            )
        }
    }

    // Round 3: Compare up to 100, Order 3 numbers smallest to largest, Ordinal numbers (6 to 10 sea animals)
    private fun generateRound3(tier: Int, random: Random): Question {
        return when (random.nextInt(3)) {
            0 -> {
                val maxNum = when (tier) {
                    0 -> 50
                    1 -> 80
                    else -> 100
                }
                val base = if (tier == 2) random.nextInt(4, 9) * 10 else random.nextInt(10, maxNum - 12)
                val nums = if (tier == 2) {
                    (base..(base + 9).coerceAtMost(100)).shuffled(random).take(4)
                } else {
                    (12..maxNum).shuffled(random).take(4)
                }
                val askBigger = random.nextBoolean()
                val answer = if (askBigger) nums.max() else nums.min()
                val options = nums.shuffled(random)
                Question(
                    prompt = if (askBigger) "Which number is biggest?" else "Which number is smallest?",
                    options = options.map { it.toString() },
                    correctIndex = options.indexOf(answer),
                    clue = if (askBigger) {
                        "Check the tens digit first, then pick the greatest."
                    } else {
                        "Check the tens digit first, then pick the least."
                    }
                )
            }
            1 -> {
                val maxNum = when (tier) {
                    0 -> 45
                    1 -> 80
                    else -> 99
                }
                val picked = (11..maxNum).shuffled(random).take(3).sorted()
                val (a, b, c) = picked
                val correct = "$a, $b, $c"
                val wrong1 = "$c, $b, $a"
                val wrong2 = "$b, $a, $c"
                val wrong3 = "$a, $c, $b"
                MathQuestionHelpers.buildStringQuestion(
                    prompt = "Smallest to largest?",
                    correctOption = correct,
                    distractorPool = listOf(wrong1, wrong2, wrong3),
                    clue = "Compare the tens digit first, then the ones.",
                    random = random
                )
            }
            else -> {
                val rowSize = when (tier) {
                    0 -> random.nextInt(6, 8)
                    1 -> random.nextInt(7, 9)
                    else -> random.nextInt(9, 11)
                }
                val animals = MathQuestionHelpers.seaItems.shuffled(random).take(rowSize)
                val targetPos = when (tier) {
                    0 -> random.nextInt(1, 5)
                    1 -> random.nextInt(2, rowSize)
                    else -> random.nextInt(4, rowSize + 1)
                }
                val targetEmoji = animals[targetPos - 1].emoji
                val distractors = animals
                    .filterIndexed { idx, _ -> idx != targetPos - 1 }
                    .shuffled(random)
                    .take(3)
                    .map { it.emoji }
                MathQuestionHelpers.buildStringQuestion(
                    prompt = "Which is ${MathQuestionHelpers.ordinalText(targetPos)}?",
                    correctOption = targetEmoji,
                    distractorPool = distractors,
                    questionType = QuestionType.ORDINAL_ROW,
                    visual = QuestionVisual.OrdinalRow(animals.map { it.emoji }),
                    clue = "Count along the line from the left side.",
                    random = random
                )
            }
        }
    }

    // Round 4: Sequences (forward/backward 1s, 2s, 5s, 10s up to 100) & Number line (0 to 100, ticks every 10)
    private fun generateRound4(tier: Int, random: Random): Question {
        return if (random.nextInt(10) < 6) {
            val (step, forward) = when (tier) {
                0 -> listOf(1, 2, 10).random(random) to true
                1 -> listOf(2, 5, 10).random(random) to random.nextBoolean()
                else -> listOf(2, 5, 10).random(random) to false
            }
            val signedStep = if (forward) step else -step
            val seq = if (forward) {
                val start = if (step == 10 || step == 5) {
                    step * random.nextInt(1, 7)
                } else {
                    random.nextInt(2, 65)
                }
                listOf(start, start + step, start + step * 2, start + step * 3)
            } else {
                val end = if (step == 10 || step == 5) {
                    step * random.nextInt(2, 7)
                } else {
                    random.nextInt(12, 65)
                }
                listOf(end + step * 3, end + step * 2, end + step, end)
            }
            val missingIdx = if (tier == 0) 3 else random.nextInt(1, 4)
            val answer = seq[missingIdx]
            val promptSeq = seq.mapIndexed { idx, v -> if (idx == missingIdx) "?" else v.toString() }.joinToString(", ")
            val wrongDir = if (missingIdx > 0) seq[missingIdx - 1] - signedStep else seq[1] + step
            val distractors = listOf(
                answer + step,
                answer - step,
                answer + 1,
                answer - 1,
                wrongDir
            )
            MathQuestionHelpers.buildNumericQuestion(
                prompt = promptSeq,
                correctVal = answer,
                minVal = 0,
                maxVal = 100,
                preferredDistractors = distractors,
                clue = "See how much each number jumps from step to step.",
                random = random
            )
        } else {
            val target = when (tier) {
                0 -> random.nextInt(1, 10) * 10
                1 -> random.nextInt(1, 19) * 5
                else -> {
                    val base = random.nextInt(1, 9) * 10
                    base + listOf(2, 3, 7, 8).random(random)
                }
            }.coerceIn(5, 95)
            val distractors = buildList {
                add(target + 10)
                add(target - 10)
                add(target + 5)
                add(target - 5)
                add(target + 2)
                add(target - 2)
            }
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "Which number is it?",
                correctVal = target,
                minVal = 0,
                maxVal = 100,
                preferredDistractors = distractors,
                questionType = QuestionType.NUMBER_LINE,
                visual = QuestionVisual.NumberLine(min = 0, max = 100, step = 10, target = target),
                clue = "Count along the ten marks, then look between them.",
                random = random
            )
        }
    }

    // Round 5: Add & subtract to 20 with pictures, to 100 (34+20, 56-30, 25+7), number bonds to 10 & 20
    private fun generateRound5(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                if (random.nextBoolean()) {
                    // Picture add/sub up to 12
                    val item = MathQuestionHelpers.seaItems.random(random)
                    if (random.nextBoolean()) {
                        val sum = random.nextInt(4, 13)
                        val a = random.nextInt(2, sum - 1)
                        val b = sum - a
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "$a + $b = ?",
                            correctVal = sum,
                            minVal = 1,
                            maxVal = 20,
                            preferredDistractors = listOf(sum - 1, sum + 1, kotlin.math.abs(a - b)),
                            questionType = QuestionType.PICTURE_EQUATION,
                            visual = QuestionVisual.VisualEquation(item.emoji, a, "+", item.emoji, b),
                            clue = "Start at ${maxOf(a, b)} and count on ${minOf(a, b)} more.",
                            random = random
                        )
                    } else {
                        val a = random.nextInt(5, 13)
                        val b = random.nextInt(1, a - 1)
                        val diff = a - b
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "$a - $b = ?",
                            correctVal = diff,
                            minVal = 1,
                            maxVal = 20,
                            preferredDistractors = listOf(diff + 1, diff - 1, a + b),
                            questionType = QuestionType.PICTURE_EQUATION,
                            visual = QuestionVisual.VisualEquation(item.emoji, a, "-", item.emoji, b),
                            clue = "Start at $a and count back $b.",
                            random = random
                        )
                    }
                } else {
                    // Number bonds to 10
                    val a = random.nextInt(1, 10)
                    val missing = 10 - a
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$a + ? = 10",
                        correctVal = missing,
                        minVal = 1,
                        maxVal = 12,
                        preferredDistractors = listOf(missing + 1, missing - 1, 10 + a),
                        clue = "Count up from $a until you reach 10.",
                        random = random
                    )
                }
            }
            1 -> {
                when (random.nextInt(3)) {
                    0 -> {
                        // Picture add/sub up to 20
                        val item = MathQuestionHelpers.seaItems.random(random)
                        val a = random.nextInt(5, 11)
                        val b = random.nextInt(4, 11)
                        val sum = a + b
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "$a + $b = ?",
                            correctVal = sum,
                            minVal = 2,
                            maxVal = 25,
                            preferredDistractors = listOf(sum - 1, sum + 1, sum - 10),
                            questionType = QuestionType.PICTURE_EQUATION,
                            visual = QuestionVisual.VisualEquation(item.emoji, a, "+", item.emoji, b),
                            clue = "Start at ${maxOf(a, b)} and count on ${minOf(a, b)} more.",
                            random = random
                        )
                    }
                    1 -> {
                        // Number bonds to 20
                        val a = random.nextInt(4, 18)
                        val missing = 20 - a
                        MathQuestionHelpers.buildNumericQuestion(
                            prompt = "$a + ? = 20",
                            correctVal = missing,
                            minVal = 1,
                            maxVal = 20,
                            preferredDistractors = listOf(missing + 1, missing - 1, kotlin.math.abs(10 - a)),
                            clue = "Count up from $a until you reach 20.",
                            random = random
                        )
                    }
                    else -> {
                        // Add/sub multiples of 10 (e.g. 34 + 20, 56 - 30)
                        if (random.nextBoolean()) {
                            val a = random.nextInt(12, 68)
                            val tens = random.nextInt(1, 4) * 10
                            val ans = a + tens
                            MathQuestionHelpers.buildNumericQuestion(
                                prompt = "$a + $tens = ?",
                                correctVal = ans,
                                minVal = 10,
                                maxVal = 99,
                                preferredDistractors = listOf(ans - 10, ans + 10, a + (tens / 10)),
                                clue = "Add $tens to the tens part of $a.",
                                random = random
                            )
                        } else {
                            val a = random.nextInt(41, 98)
                            val tens = random.nextInt(1, (a / 10)) * 10
                            val ans = a - tens
                            MathQuestionHelpers.buildNumericQuestion(
                                prompt = "$a - $tens = ?",
                                correctVal = ans,
                                minVal = 1,
                                maxVal = 95,
                                preferredDistractors = listOf(ans + 10, ans - 10, a + tens),
                                clue = "Take $tens away from the tens part of $a.",
                                random = random
                            )
                        }
                    }
                }
            }
            else -> {
                // Regrouping 2-digit + 1-digit (e.g. 25 + 7) or subtraction (e.g. 42 - 6)
                if (random.nextBoolean()) {
                    val tens = random.nextInt(2, 8) * 10
                    val ones = random.nextInt(4, 9)
                    val a = tens + ones
                    val b = random.nextInt(10 - ones + 1, 10)
                    val ans = a + b
                    val forgotCarry = tens + ((ones + b) % 10)
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$a + $b = ?",
                        correctVal = ans,
                        minVal = 20,
                        maxVal = 99,
                        preferredDistractors = listOf(forgotCarry, ans + 1, ans - 1, ans - 10),
                        clue = "Start at $a and count on $b more.",
                        random = random
                    )
                } else {
                    val tens = random.nextInt(3, 9) * 10
                    val ones = random.nextInt(1, 6)
                    val a = tens + ones
                    val b = random.nextInt(ones + 1, 10)
                    val ans = a - b
                    val forgotBorrow = tens + (b - ones)
                    MathQuestionHelpers.buildNumericQuestion(
                        prompt = "$a - $b = ?",
                        correctVal = ans,
                        minVal = 10,
                        maxVal = 95,
                        preferredDistractors = listOf(forgotBorrow, ans + 1, ans - 1, ans + 10),
                        clue = "Start at $a and count back $b.",
                        random = random
                    )
                }
            }
        }
    }

    // Round 6: Mixed review of R1-R5 + 2D shapes, 3D shapes, o'clock/half-past clock, tally chart
    private fun generateRound6(tier: Int, random: Random): Question {
        val pick = random.nextInt(10)
        return when {
            pick < 3 -> generateShapeQuestion(tier, random)
            pick < 6 -> generateClockQuestion(tier, random)
            pick < 8 -> generateTallyQuestion(tier, random)
            else -> {
                // Mixed review from rounds 2 to 5
                val reviewRound = random.nextInt(2, 6)
                generate(reviewRound, tier, random)
            }
        }
    }

    private fun generateShapeQuestion(tier: Int, random: Random): Question {
        val shapes2D = listOf(
            "circle" to "Circle",
            "square" to "Square",
            "triangle" to "Triangle",
            "rectangle" to "Rectangle"
        )
        val shapes3D = listOf(
            "cube" to "Cube",
            "ball" to "Ball",
            "can" to "Can",
            "cone" to "Cone"
        )
        val use3D = tier >= 1 && random.nextBoolean()
        return if (!use3D) {
            val (id, name) = shapes2D.random(random)
            val clue = when (id) {
                "circle" -> "Look for the round shape with no corners."
                "square" -> "Count four equal sides and four equal right-angle corners."
                "triangle" -> "Count the sides: it has three straight sides."
                else -> "Count four sides with two long and two short."
            }
            val distractors = shapes2D.map { it.second }.filter { it != name }
            MathQuestionHelpers.buildStringQuestion(
                prompt = "What shape is this?",
                correctOption = name,
                distractorPool = distractors,
                questionType = QuestionType.DRAWN_SHAPE,
                visual = QuestionVisual.ShapeVisual(shapeId = id, is3D = false),
                clue = clue,
                random = random
            )
        } else {
            val active3D = shapes3D.take(3) // cube, ball, can
            val (id, name) = active3D.random(random)
            val clue = when (id) {
                "cube" -> "It looks like a dice with flat square faces."
                "ball" -> "It is round all over like a marble or globe."
                "can" -> "It has round flat ends and curved sides like a tin."
                else -> "It has a round base and meets at a point."
            }
            val distractors = listOf("Cube", "Ball", "Can", "Box", "Cone").filter { it != name }
            MathQuestionHelpers.buildStringQuestion(
                prompt = "What 3D shape?",
                correctOption = name,
                distractorPool = distractors,
                questionType = QuestionType.DRAWN_SHAPE,
                visual = QuestionVisual.ShapeVisual(shapeId = id, is3D = true),
                clue = clue,
                random = random
            )
        }
    }

    private fun generateClockQuestion(tier: Int, random: Random): Question {
        val hour = random.nextInt(1, 13)
        val minute = if (tier == 0) 0 else if (random.nextBoolean()) 0 else 30
        val minStr = if (minute == 0) "00" else "30"
        val correct = "$hour:$minStr"
        val prevHour = if (hour == 1) 12 else hour - 1
        val nextHour = if (hour == 12) 1 else hour + 1
        val flippedMin = if (minute == 0) "30" else "00"
        val distractors = listOf(
            "$prevHour:$minStr",
            "$nextHour:$minStr",
            "$hour:$flippedMin",
            "$nextHour:$flippedMin"
        )
        val clue = if (minute == 0) {
            "Short hand shows the hour; long hand points straight up."
        } else {
            "Short hand sits past the hour; long hand points down."
        }
        return MathQuestionHelpers.buildStringQuestion(
            prompt = "What time is it?",
            correctOption = correct,
            distractorPool = distractors,
            questionType = QuestionType.CLOCK_FACE,
            visual = QuestionVisual.ClockFace(hour = hour, minute = minute),
            clue = clue,
            random = random
        )
    }

    private fun generateTallyQuestion(tier: Int, random: Random): Question {
        val chosen = MathQuestionHelpers.seaItems.take(3)
        val maxVal = if (tier == 0) 6 else 12
        val minVal = if (tier == 0) 2 else 4
        val counts = (minVal..maxVal).shuffled(random).take(3)
        val rows = chosen.zip(counts) { item, cnt -> "${item.emoji} ${item.plural.replaceFirstChar { it.uppercase() }}" to cnt }

        return if (tier < 2) {
            val targetIdx = random.nextInt(3)
            val item = chosen[targetIdx]
            val count = counts[targetIdx]
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "How many ${item.plural}?",
                correctVal = count,
                minVal = 1,
                maxVal = maxVal + 4,
                preferredDistractors = listOf(count + 1, count - 1, count + 5, counts.first { it != count }),
                questionType = QuestionType.TALLY_CHART,
                visual = QuestionVisual.TallyChart(rows),
                clue = "Count each crossed bundle first, then extra marks.",
                random = random
            )
        } else {
            val aIdx = 0
            val bIdx = 1
            val total = counts[aIdx] + counts[bIdx]
            MathQuestionHelpers.buildNumericQuestion(
                prompt = "${chosen[aIdx].plural.replaceFirstChar { it.uppercase() }} + ${chosen[bIdx].plural}?",
                correctVal = total,
                minVal = 2,
                maxVal = 30,
                preferredDistractors = listOf(total + 1, total - 1, kotlin.math.abs(counts[aIdx] - counts[bIdx])),
                questionType = QuestionType.TALLY_CHART,
                visual = QuestionVisual.TallyChart(rows),
                clue = "Count both tally rows, then add them together.",
                random = random
            )
        }
    }
}
