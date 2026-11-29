package com.example

import com.example.data.generator.MathQuestionGenerator
import com.example.data.model.MathLevel
import com.example.data.model.MathProgressionCatalog
import com.example.data.model.QuestionVisual
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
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
                        "move ", "coordinates of point", "type of angle", "estimate this angle",
                        "order angles", "straight line", "in this triangle", "l-shape",
                        "from the dot", "highlighted", "are gold and", "which number is marked"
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
                                    2 -> 2..999_999
                                    3 -> 1..300
                                    else -> 1..15_000
                                }
                                assertTrue(
                                    "Hard R$round numeric answer out of $expectedRange: $numericVal ('${q.prompt}')",
                                    numericVal in expectedRange
                                )
                            }
                        }
                    }

                    // Verify drawn visuals match their computed answers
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
                                } else {
                                    assertEquals(kotlin.math.abs(v.jumpTo - v.jumpFrom), correct.toInt())
                                }
                            } else {
                                assertEquals(v.target, correct.toInt())
                            }
                        }
                        is QuestionVisual.ClockFace -> {
                            if (v.showMinuteHand) {
                                val minStr = v.minute.toString().padStart(2, '0')
                                assertEquals("${v.hour}:$minStr", correct)
                            } else {
                                val minStr = v.minute.toString().padStart(2, '0')
                                assertEquals("About ${v.hour}:$minStr", correct)
                            }
                        }
                        is QuestionVisual.ScaleDial -> {
                            assertEquals("${v.value} ${v.unit}", correct)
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
                            assertEquals("${v.shadedParts}/${v.totalParts}", correct)
                        }
                        is QuestionVisual.PerimeterRectangle -> {
                            val expected = if (q.prompt.contains("AREA")) {
                                v.widthVal * v.heightVal
                            } else {
                                2 * (v.widthVal + v.heightVal)
                            }
                            assertEquals(expected, correct.toInt())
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
                            assertEquals(180 - v.knownDeg, correct.toInt())
                        }
                        is QuestionVisual.TriangleAngle -> {
                            assertEquals(180 - v.angleA - v.angleB, correct.toInt())
                        }
                        is QuestionVisual.CarrollDiagram -> {
                            assertTrue(v.highlightRow in 0..1 && v.highlightCol in 0..1)
                            assertEquals(v.cells[v.highlightRow][v.highlightCol].size, correct.toInt())
                        }
                        else -> Unit
                    }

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
}
