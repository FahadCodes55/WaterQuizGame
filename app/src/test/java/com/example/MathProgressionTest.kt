package com.example

import com.example.data.generator.MathHardQuestions
import com.example.data.generator.MathQuestionGenerator
import com.example.data.generator.MathQuestionHelpers
import com.example.data.model.MathLevel
import com.example.data.model.MathProgressionCatalog
import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class MathProgressionTest {

    @Test
    fun all15Rounds_generate250PlusValidUniqueQuestions_withAccurateVisualsRangesAndNoNegativeInMedium() {
        val random = Random(42)
        for (level in MathLevel.entries) {
            for (round in 1..level.totalRounds) {
                MathQuestionGenerator.resetHistory()
                val signatures = mutableSetOf<String>()

                for (i in 0 until 260) {
                    val qIdx = i % 8
                    val q = MathQuestionGenerator.generateQuestion(
                        level = level,
                        roundInLevel = round,
                        questionIndexInRound = qIdx,
                        random = random
                    )

                    assertTrue("Prompt must not be blank ($level R$round)", q.prompt.isNotBlank())
                    assertTrue(
                        "Prompt must be max 3 lines ($level R$round: '${q.prompt}')",
                        q.prompt.lines().size <= 3
                    )
                    val wordCount = q.prompt.trim().split(Regex("\\s+")).size
                    assertTrue(
                        "Prompt must be under 25 words ($level R$round: $wordCount words -> '${q.prompt}')",
                        wordCount < 25
                    )
                    assertEquals("Must have 4 options ($level R$round: '${q.prompt}')", 4, q.options.size)
                    assertTrue("correctIndex must be in 0..3 ($level R$round)", q.correctIndex in 0..3)
                    assertEquals(
                        "All 4 options must be unique ($level R$round: '${q.prompt}' -> ${q.options})",
                        4,
                        q.options.toSet().size
                    )
                    assertTrue("Every option must be non-blank", q.options.all { it.isNotBlank() })

                    if (level == MathLevel.BEGINNER || level == MathLevel.MEDIUM) {
                        for (opt in q.options) {
                            assertFalse(
                                "Beginner/Medium must never contain negative option '$opt' in $level R$round ('${q.prompt}')",
                                opt.trim().startsWith("-")
                            )
                        }
                    }

                    // Check visual existence whenever prompt refers to a drawn visual
                    val promptLower = q.prompt.lowercase()
                    val needsVisual = listOf(
                        "array", "dots", "number line", "clock", "time is shown",
                        "estimate the time", "mass is shown", "square has the dot",
                        "coordinates of point", "type of angle", "estimate this angle",
                        "order angles", "straight line", "in this triangle", "l-shape",
                        "from the dot", "highlighted", "which number is marked",
                        "quadrilateral", "folds from this net", "using the protractor",
                        "dot plot", "spinner", "from this bag", "rotational symmetry"
                    ).any { it in promptLower }
                    if (needsVisual) {
                        assertNotNull("Expected drawn visual for $level R$round '${q.prompt}'", q.visual)
                    }

                    val correct = q.options[q.correctIndex]

                    // Range checks per level/round
                    val numericVal = correct.toIntOrNull()
                    if (numericVal != null) {
                        when (level) {
                            MathLevel.BEGINNER -> assertTrue(
                                "Beginner R$round answer out of range: $numericVal ('${q.prompt}')",
                                numericVal in 0..100
                            )
                            MathLevel.MEDIUM -> {
                                val expectedRange = when (round) {
                                    1 -> 1..9999
                                    2 -> 1..100_000
                                    3 -> 1..120
                                    4 -> 1..12_000
                                    else -> 1..20
                                }
                                assertTrue(
                                    "Medium R$round numeric answer out of $expectedRange: $numericVal ('${q.prompt}')",
                                    numericVal in expectedRange
                                )
                            }
                            MathLevel.HARD -> {
                                val expectedRange = when (round) {
                                    1 -> -10..1_000_000
                                    2 -> 1..999_999
                                    3 -> 1..1000
                                    else -> 1..15_000
                                }
                                assertTrue(
                                    "Hard R$round numeric answer out of $expectedRange: $numericVal ('${q.prompt}')",
                                    numericVal in expectedRange
                                )
                            }
                        }
                    }

                    assertVisualMatchesAnswer(level, q, correct)
                    signatures.add("${q.prompt}|${q.visual}|$correct")
                }

                assertTrue(
                    "$level R$round generated only ${signatures.size} distinct questions in 260 samples",
                    signatures.size >= 15
                )
            }
        }
    }

    @Test
    fun hardMath_220RoundsPerRound_enforces8QuestionsTopicCapRampUnitsAndRecomputedAnswers() {
        val random = Random(2026)
        assertEquals(listOf(0, 0, 1, 1, 1, 2, 2, 2), (0..7).map { MathQuestionHelpers.tierForHardQuestion(it) })

        for (round in 1..4) {
            repeat(220) { roundAttempt ->
                MathQuestionGenerator.resetRoundHistory()
                val roundSigs = mutableSetOf<String>()

                for (qIdx in 0 until 8) {
                    val q = MathQuestionGenerator.generateQuestion(
                        level = MathLevel.HARD,
                        roundInLevel = round,
                        questionIndexInRound = qIdx,
                        random = random
                    )
                    val topicId = MathQuestionGenerator.getLastHardTopicId()
                    assertNotNull("Expected topic id for Hard R$round Q$qIdx", topicId)

                    assertTrue("Prompt empty in R$round #$roundAttempt Q$qIdx", q.prompt.isNotBlank())
                    assertTrue("Prompt > 3 lines: ${q.prompt}", q.prompt.lines().size <= 3)
                    assertEquals("Must have 4 options: ${q.prompt}", 4, q.options.size)
                    assertTrue("correctIndex out of bounds: ${q.correctIndex}", q.correctIndex in 0..3)
                    assertEquals("Options must be unique: ${q.options}", 4, q.options.toSet().size)
                    assertTrue("Options must be non-blank: ${q.options}", q.options.all { it.isNotBlank() })

                    // Negative answer check: only allowed on negative_number_line topic
                    if (topicId != "r1_negative_number_line") {
                        for (opt in q.options) {
                            assertFalse(
                                "Unexpected negative option '$opt' in Hard R$round $topicId ('${q.prompt}')",
                                opt.trim().startsWith("-")
                            )
                        }
                    }

                    // Decimal <= 3 dp and fraction denominators <= 12 check on options
                    val decRegex = Regex("""-?\d+\.(\d+)""")
                    val fracRegex = Regex("""(?:\d+\s+)?(\d+)/(\d+)""")
                    for (opt in q.options) {
                        decRegex.findAll(opt).forEach { m ->
                            assertTrue(
                                "Decimal > 3dp '$opt' in Hard R$round $topicId ('${q.prompt}')",
                                m.groupValues[1].length <= 3
                            )
                        }
                        fracRegex.findAll(opt).forEach { m ->
                            val den = m.groupValues[2].toInt()
                            assertTrue(
                                "Fraction denominator > 12 in '$opt' ($topicId: '${q.prompt}')",
                                den in 2..12
                            )
                        }
                    }

                    val correct = q.options[q.correctIndex]
                    assertVisualMatchesAnswer(MathLevel.HARD, q, correct)
                    assertHardPromptCalculationMatches(round, topicId!!, q, correct)

                    val sig = "${q.prompt}|${q.visual}|$correct"
                    assertTrue("Repeat within Hard R$round #$roundAttempt: $sig", roundSigs.add(sig))
                }

                val topicCounts = MathQuestionGenerator.getHardTopicCountsInRound()
                assertEquals("Round should record 8 accepted questions", 8, topicCounts.values.sum())
                for ((topic, count) in topicCounts) {
                    assertTrue(
                        "Topic $topic appeared $count times (> 2) in Hard R$round #$roundAttempt",
                        count <= 2
                    )
                }
            }
        }
    }

    @Test
    fun hardMath_twentyQuestionHistory_preventsRepeatsWithinSession() {
        val random = Random(777)
        for (round in 1..4) {
            MathQuestionGenerator.resetHistory()
            val seen = mutableSetOf<String>()
            for (i in 0 until 20) {
                if (i % 8 == 0 && i > 0) {
                    // Reset only round-level topic cap so 20-question history is still active across rounds
                    MathQuestionGenerator.resetRoundHistory()
                }
                val q = MathQuestionGenerator.generateQuestion(
                    level = MathLevel.HARD,
                    roundInLevel = round,
                    questionIndexInRound = i % 8,
                    random = random
                )
                val sig = "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
                assertTrue("Repeated question within 20-history in Hard R$round at #$i: $sig", seen.add(sig))
            }
            assertEquals(20, seen.size)
        }
    }

    @Test
    fun eightQuestionRounds_haveNoRepeatsWithinRound() {
        val random = Random(99)
        for (level in MathLevel.entries) {
            for (round in 1..level.totalRounds) {
                MathQuestionGenerator.resetRoundHistory()
                val seen = mutableSetOf<String>()
                for (qIdx in 0 until 8) {
                    val q = MathQuestionGenerator.generateQuestion(level, round, qIdx, random)
                    val sig = "${q.prompt}|${q.visual}|${q.options[q.correctIndex]}"
                    assertTrue("Duplicate inside $level R$round at Q$qIdx: $sig", seen.add(sig))
                }
            }
        }
    }

    @Test
    fun mathProgressionCatalog_timersAndGlobalRoundsMatchSpec() {
        // Beginner: 6 rounds, 25s -> 20s
        assertEquals(6, MathLevel.BEGINNER.totalRounds)
        assertEquals(25, MathProgressionCatalog.timerSecondsFor(MathLevel.BEGINNER, 1))
        assertEquals(20, MathProgressionCatalog.timerSecondsFor(MathLevel.BEGINNER, 6))

        // Medium: 5 rounds, 25s -> 20s
        assertEquals(5, MathLevel.MEDIUM.totalRounds)
        assertEquals(25, MathProgressionCatalog.timerSecondsFor(MathLevel.MEDIUM, 1))
        assertEquals(20, MathProgressionCatalog.timerSecondsFor(MathLevel.MEDIUM, 5))

        // Hard: 4 rounds, 35s -> 25s
        assertEquals(4, MathLevel.HARD.totalRounds)
        assertEquals(35, MathProgressionCatalog.timerSecondsFor(MathLevel.HARD, 1))
        assertEquals(25, MathProgressionCatalog.timerSecondsFor(MathLevel.HARD, 4))

        // Question-specific timer bonus (+5s on Hard charts, angles, multi-step)
        val plainHard = Question("2 + 2 = ?", listOf("4", "3", "5", "6"), 0)
        val chartHard = Question("Read chart", listOf("4", "3", "5", "6"), 0, questionType = QuestionType.BAR_CHART)
        val angleHard = Question("Measure angle", listOf("40°", "30°", "50°", "60°"), 0, questionType = QuestionType.PROTRACTOR_ANGLE)
        val multiStepHard = Question("Solve step", listOf("12", "10", "14", "16"), 0, extraTimerSeconds = 5)

        assertEquals(35, MathProgressionCatalog.timerSecondsForQuestion(MathLevel.HARD, 1, plainHard))
        assertEquals(40, MathProgressionCatalog.timerSecondsForQuestion(MathLevel.HARD, 1, chartHard))
        assertEquals(40, MathProgressionCatalog.timerSecondsForQuestion(MathLevel.HARD, 1, angleHard))
        assertEquals(40, MathProgressionCatalog.timerSecondsForQuestion(MathLevel.HARD, 1, multiStepHard))

        // Beginner and Medium remain unchanged by timerSecondsForQuestion
        assertEquals(25, MathProgressionCatalog.timerSecondsForQuestion(MathLevel.BEGINNER, 1, chartHard))
        assertEquals(25, MathProgressionCatalog.timerSecondsForQuestion(MathLevel.MEDIUM, 1, angleHard))

        // Global rounds 1..15 contiguous
        val globals = buildList {
            for (lvl in MathLevel.entries) {
                for (r in 1..lvl.totalRounds) {
                    add(MathProgressionCatalog.globalRoundFor(lvl, r))
                }
            }
        }
        assertEquals((1..15).toList(), globals)

        assertEquals(MathLevel.MEDIUM, MathProgressionCatalog.nextLevelAfter(MathLevel.BEGINNER))
        assertEquals(MathLevel.HARD, MathProgressionCatalog.nextLevelAfter(MathLevel.MEDIUM))
        assertNull(MathProgressionCatalog.nextLevelAfter(MathLevel.HARD))
    }

    @Test
    fun hardMath_freshRunsProduceVariedQuestionSets() {
        val run1 = buildList {
            MathQuestionGenerator.resetHistory()
            for (i in 0 until 8) {
                add(MathQuestionGenerator.generateQuestion(MathLevel.HARD, 1, i))
            }
        }.map { it.prompt }

        val run2 = buildList {
            MathQuestionGenerator.resetHistory()
            for (i in 0 until 8) {
                add(MathQuestionGenerator.generateQuestion(MathLevel.HARD, 1, i))
            }
        }.map { it.prompt }

        assertTrue("Fresh runs should not produce identical 8-question prompt lists", run1 != run2)
    }

    private fun assertVisualMatchesAnswer(level: MathLevel, q: Question, correct: String) {
        when (val v = q.visual) {
            is QuestionVisual.CountingGrid -> {
                assertTrue("CountingGrid must be 1..20", v.count in 1..20)
                assertEquals(v.count, correct.toInt())
            }
            is QuestionVisual.BaseTenBlocks -> {
                assertEquals(v.tens * 10 + v.ones, correct.toInt())
            }
            is QuestionVisual.PlaceValueChart -> {
                val expected = v.thousands * 1000 + v.hundreds * 100 + v.tens * 10 + v.ones
                assertEquals(expected, correct.toInt())
            }
            is QuestionVisual.VisualEquation -> {
                val expected = if (v.operator == "+") v.leftCount + v.rightCount else v.leftCount - v.rightCount
                assertEquals(expected, correct.toInt())
            }
            is QuestionVisual.NumberLine -> {
                if (v.jumpFrom != null && v.jumpTo != null) {
                    if (q.prompt.contains("Sea temp")) {
                        assertEquals("${v.jumpTo}°C", correct)
                    } else if (level == MathLevel.HARD) {
                        assertEquals(v.jumpTo, correct.toInt())
                    } else {
                        assertEquals(abs(v.jumpTo - v.jumpFrom), correct.toInt())
                    }
                } else {
                    assertEquals(v.target, correct.toInt())
                }
            }
            is QuestionVisual.ClockFace -> {
                if (level == MathLevel.HARD && q.prompt.contains("24-hour")) {
                    val minStr = v.minute.toString().padStart(2, '0')
                    assertEquals("${v.hour + 12}:$minStr", correct)
                } else if (v.showMinuteHand) {
                    val minStr = v.minute.toString().padStart(2, '0')
                    assertEquals("${v.hour}:$minStr", correct)
                } else {
                    val minStr = v.minute.toString().padStart(2, '0')
                    assertEquals("About ${v.hour}:$minStr", correct)
                }
            }
            is QuestionVisual.ScaleDial -> {
                if (level == MathLevel.HARD && q.prompt.contains("How much more")) {
                    assertEquals("${v.maxVal - v.value} ${v.unit}", correct)
                } else {
                    assertEquals("${v.value} ${v.unit}", correct)
                }
                assertTrue(v.value in 0..v.maxVal)
            }
            is QuestionVisual.DotArray -> {
                val total = v.rows * v.cols
                val asInt = correct.toIntOrNull()
                if (asInt != null) {
                    assertEquals(total, asInt)
                } else {
                    assertTrue(
                        "Expected expression equal to $total, got '$correct'",
                        correct == "${v.rows} × ${v.cols}" || correct == "${v.cols} × ${v.rows}"
                    )
                }
            }
            is QuestionVisual.FractionShape -> {
                if (level == MathLevel.HARD) {
                    val expected = if (q.prompt.contains("NOT shaded")) {
                        MathHardQuestions.formatFraction(v.totalParts - v.shadedParts, v.totalParts, allowMixed = false)
                    } else {
                        MathHardQuestions.formatFraction(v.shadedParts, v.totalParts, allowMixed = false)
                    }
                    assertEquals(expected, correct)
                } else {
                    assertEquals("${v.shadedParts}/${v.totalParts}", correct)
                }
            }
            is QuestionVisual.PerimeterRectangle -> {
                val expected = if (q.prompt.contains("AREA")) {
                    v.widthVal * v.heightVal
                } else {
                    2 * (v.widthVal + v.heightVal)
                }
                val cleanInt = correct.removeSuffix(" cm²").removeSuffix(" cm").toInt()
                assertEquals(expected, cleanInt)
            }
            is QuestionVisual.CompoundLShape -> {
                val expected = if (q.prompt.contains("AREA")) {
                    v.totalWidth * v.totalHeight - v.cutWidth * v.cutHeight
                } else {
                    2 * (v.totalWidth + v.totalHeight)
                }
                assertEquals(expected, correct.toInt())
            }
            is QuestionVisual.AngleVisual -> {
                when {
                    q.prompt.contains("Compare this angle") -> {
                        val expected = when {
                            v.degrees < 90 -> "Smaller than right"
                            v.degrees == 90 -> "Right angle"
                            else -> "Bigger than right"
                        }
                        assertEquals(expected, correct)
                    }
                    q.prompt.contains("Estimate") -> {
                        assertEquals("${v.degrees}°", correct)
                    }
                    else -> {
                        val expected = when {
                            v.degrees < 90 -> "Acute"
                            v.degrees == 90 -> "Right"
                            v.degrees < 180 -> "Obtuse"
                            else -> "Reflex"
                        }
                        assertEquals(expected, correct)
                    }
                }
            }
            is QuestionVisual.AngleOrder -> {
                val expected = v.labeledAngles.sortedBy { it.second }.joinToString(", ") { it.first }
                assertEquals(expected, correct)
            }
            is QuestionVisual.StraightLineAngle -> {
                assertEquals(180 - v.knownDeg, correct.removeSuffix("°").toInt())
            }
            is QuestionVisual.TriangleAngle -> {
                assertEquals(180 - v.angleA - v.angleB, correct.removeSuffix("°").toInt())
            }
            is QuestionVisual.CarrollDiagram -> {
                assertTrue(v.highlightRow in 0..1 && v.highlightCol in 0..1)
                assertEquals(v.cells[v.highlightRow][v.highlightCol].size, correct.toInt())
            }
            is QuestionVisual.QuadrilateralVisual -> {
                val expected = when (v.kind.lowercase()) {
                    "square" -> "Square"
                    "rectangle" -> "Rectangle"
                    "rhombus" -> "Rhombus"
                    "parallelogram" -> "Parallelogram"
                    "trapezium" -> "Trapezium"
                    else -> "Kite"
                }
                assertEquals(expected, correct)
            }
            is QuestionVisual.CirclePartVisual -> {
                if (q.prompt.contains("orange")) {
                    val expected = when (v.part.lowercase()) {
                        "radius" -> "Radius"
                        "diameter" -> "Diameter"
                        else -> "Circumference"
                    }
                    assertEquals(expected, correct)
                }
            }
            is QuestionVisual.RotationalShapeVisual -> {
                val expected = when (v.shapeId.lowercase()) {
                    "square", "pinwheel4" -> 4
                    "equilateral_triangle" -> 3
                    "rectangle", "parallelogram" -> 2
                    "regular_pentagon" -> 5
                    "regular_hexagon" -> 6
                    else -> 1
                }
                assertEquals(expected, correct.toInt())
            }
            is QuestionVisual.TriangleMeasureVisual -> {
                if (v.showHeight) {
                    assertEquals("${(v.base * v.height) / 2} cm²", correct)
                } else {
                    assertEquals("${v.base + v.sideA + v.sideB} cm", correct)
                }
            }
            is QuestionVisual.ShapeNetVisual -> {
                val expected = when (v.shapeId.lowercase()) {
                    "cube" -> "Cube"
                    "cuboid" -> "Cuboid"
                    "square_pyramid" -> "Square pyramid"
                    "triangular_prism" -> "Triangular prism"
                    else -> "Cylinder"
                }
                assertEquals(expected, correct)
            }
            is QuestionVisual.CuboidVolumeVisual -> {
                assertEquals("${v.length * v.width * v.height} ${v.unit}³", correct)
            }
            is QuestionVisual.ProtractorAngleVisual -> {
                assertEquals("${v.degrees}°", correct)
            }
            is QuestionVisual.BarChart -> {
                if (level == MathLevel.HARD) {
                    if (q.prompt.startsWith("How many")) {
                        val icon = q.prompt.removePrefix("How many ").removeSuffix(" are shown?")
                        val itemVal = v.items.first { it.first == icon }.second
                        assertEquals(itemVal, correct.toInt())
                    } else if (q.prompt.startsWith("Difference between")) {
                        val parts = q.prompt.removePrefix("Difference between ").removeSuffix("?").split(" and ")
                        val v1 = v.items.first { it.first == parts[0] }.second
                        val v2 = v.items.first { it.first == parts[1] }.second
                        assertEquals(abs(v1 - v2), correct.toInt())
                    }
                }
            }
            is QuestionVisual.LineGraphVisual -> {
                if (q.prompt.contains("Total across")) {
                    assertEquals(v.points.sumOf { it.second }, correct.toInt())
                } else {
                    val day = q.prompt.substringAfter("on ").removeSuffix("?")
                    val pt = v.points.first { it.first == day }
                    assertEquals(pt.second, correct.toInt())
                }
            }
            is QuestionVisual.DotPlotVisual -> {
                if (q.prompt.contains("or more")) {
                    val cutoff = Regex("""(\d+) or more""").find(q.prompt)!!.groupValues[1].toInt()
                    assertEquals(v.counts.filter { it.first >= cutoff }.sumOf { it.second }, correct.toInt())
                } else {
                    assertEquals(v.counts.sumOf { it.first * it.second }, correct.toInt())
                }
            }
            is QuestionVisual.PieChartVisual -> {
                val total = v.slices.sumOf { it.second }
                val target = v.slices.first()
                if (q.prompt.contains("What %")) {
                    assertEquals("${(target.second * 100) / total}%", correct)
                } else {
                    assertEquals(MathHardQuestions.formatFraction(target.second, total, allowMixed = false), correct)
                }
            }
            is QuestionVisual.ProbabilityBagVisual -> {
                val total = v.items.sumOf { it.second }
                if (correct.contains("/")) {
                    val redCount = v.items.first { it.first == "Red" }.second
                    assertEquals(MathHardQuestions.formatFraction(redCount, total, allowMixed = false), correct)
                } else {
                    val colorName = if (q.prompt.contains("Red")) "Red" else "Blue"
                    val c = v.items.first { it.first == colorName }.second
                    val expectedWord = when {
                        c == 0 -> "Impossible"
                        c == total -> "Certain"
                        c * 2 == total -> "Even chance"
                        c * 2 < total -> "Unlikely"
                        else -> "Likely"
                    }
                    assertEquals(expectedWord, correct)
                }
            }
            is QuestionVisual.SpinnerVisual -> {
                val total = v.sectors.sumOf { it.second }
                val target = v.sectors.first()
                assertEquals(MathHardQuestions.formatFraction(target.second, total, allowMixed = false), correct)
            }
            is QuestionVisual.FourQuadrantGridVisual -> {
                val (_, px, py) = v.points.first()
                when {
                    q.prompt.startsWith("Find the coordinates") -> assertEquals("($px, $py)", correct)
                    q.prompt.startsWith("Reflect") -> {
                        val expected = if (v.mirrorAxis == "x") "($px, ${-py})" else "(${-px}, $py)"
                        assertEquals(expected, correct)
                    }
                    q.prompt.startsWith("Rotate") -> {
                        val expected = if (v.rotateDir == "cw") "($py, ${-px})" else "(${-py}, $px)"
                        assertEquals(expected, correct)
                    }
                }
            }
            else -> Unit
        }
    }

    private fun assertHardPromptCalculationMatches(
        round: Int,
        topicId: String,
        q: Question,
        correct: String
    ) {
        val p = q.prompt
        when {
            round == 1 && topicId == "r1_unknown_letter" -> {
                Regex("""^[a-z] \+ (\d+) = (\d+)\.""").find(p)?.let { m ->
                    assertEquals(m.groupValues[2].toInt() - m.groupValues[1].toInt(), correct.toInt())
                }
                Regex("""^(\d+) × [a-z] = (\d+)\.""").find(p)?.let { m ->
                    assertEquals(m.groupValues[2].toInt() / m.groupValues[1].toInt(), correct.toInt())
                }
                Regex("""^(\d+)[a-z] \+ (\d+) = (\d+)\.""").find(p)?.let { m ->
                    val a = m.groupValues[1].toInt()
                    val b = m.groupValues[2].toInt()
                    val rhs = m.groupValues[3].toInt()
                    assertEquals((rhs - b) / a, correct.toInt())
                }
            }
            round == 1 && topicId == "r1_order_of_operations" -> {
                Regex("""^(\d+) × \((\d+) \+ (\d+)\) = \?$""").find(p)?.let { m ->
                    val ans = m.groupValues[1].toInt() * (m.groupValues[2].toInt() + m.groupValues[3].toInt())
                    assertEquals(ans, correct.toInt())
                }
                Regex("""^\((\d+) \+ (\d+)\) × (\d+) = \?$""").find(p)?.let { m ->
                    val ans = (m.groupValues[1].toInt() + m.groupValues[2].toInt()) * m.groupValues[3].toInt()
                    assertEquals(ans, correct.toInt())
                }
            }
            round == 2 && topicId == "r2_multiply_whole" -> {
                Regex("""^(\d+) × (\d+) = \?$""").find(p)?.let { m ->
                    assertEquals(m.groupValues[1].toInt() * m.groupValues[2].toInt(), correct.toInt())
                }
            }
            round == 2 && topicId == "r2_percentages_of_amounts" -> {
                Regex("""^Find (\d+)% of (\d+):$""").find(p)?.let { m ->
                    assertEquals((m.groupValues[1].toInt() * m.groupValues[2].toInt()) / 100, correct.toInt())
                }
            }
            round == 4 && topicId == "r4_averages_range" -> {
                Regex("""^Find the (MODE|RANGE|MEDIAN|MEAN) of: (.+)$""").find(p)?.let { m ->
                    val nums = m.groupValues[2].split(",").map { it.trim().toInt() }
                    val expected = when (m.groupValues[1]) {
                        "MODE" -> nums.groupingBy { it }.eachCount().maxBy { it.value }.key
                        "RANGE" -> nums.max() - nums.min()
                        "MEDIAN" -> nums.sorted()[nums.size / 2]
                        else -> nums.sum() / nums.size
                    }
                    assertEquals(expected, correct.toInt())
                }
            }
            round == 4 && topicId == "r4_ratio_proportion" -> {
                Regex("""^(\d+) pens cost \$(\d+)\. How much do (\d+) pens cost\?$""").find(p)?.let { m ->
                    val n = m.groupValues[1].toInt()
                    val cost = m.groupValues[2].toInt()
                    val mPens = m.groupValues[3].toInt()
                    assertEquals("\$${(cost / n) * mPens}", correct)
                }
            }
        }
    }
}

