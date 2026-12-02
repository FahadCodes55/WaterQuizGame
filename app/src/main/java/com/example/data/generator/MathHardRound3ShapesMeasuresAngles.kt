package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import kotlin.random.Random

internal object MathHardRound3ShapesMeasuresAngles {

    fun generate(topicId: String, tier: Int, random: Random): Question = when (topicId) {
        "r3_quadrilateral" -> quadrilateral(tier, random)
        "r3_circle_parts" -> circleParts(tier, random)
        "r3_rotational_symmetry" -> rotationalSymmetry(tier, random)
        "r3_area_perimeter_rect_tri" -> areaPerimeterRectTri(tier, random)
        "r3_time_clock_timetable" -> timeClockTimetable(tier, random)
        "r3_3d_shape_net" -> shapeNet3D(tier, random)
        "r3_cuboid_volume" -> cuboidVolume(tier, random)
        "r3_capacity" -> capacity(tier, random)
        "r3_protractor_angle" -> protractorAndAngleTypes(tier, random)
        else -> missingAngle(tier, random)
    }

    private fun quadrilateral(tier: Int, random: Random): Question {
        val allKinds = listOf(
            "square" to "Square",
            "rectangle" to "Rectangle",
            "rhombus" to "Rhombus",
            "parallelogram" to "Parallelogram",
            "trapezium" to "Trapezium",
            "kite" to "Kite"
        )
        val pool = when (tier) {
            0 -> allKinds.take(3)
            1 -> allKinds.subList(2, 6)
            else -> allKinds
        }
        val (id, label) = pool.random(random)
        val quadClue = when (id) {
            "square" -> "Four equal sides and four right-angle corners."
            "rectangle" -> "Opposite sides match with four right-angle corners."
            "rhombus" -> "All four sides match like a slanted diamond."
            "parallelogram" -> "Two pairs of parallel slanted sides."
            "trapezium" -> "Has just one pair of parallel sides."
            else -> "Two pairs of touching sides match each other."
        }
        return MathHardQuestions.buildSafeStringQuestion(
            prompt = "Name this quadrilateral:",
            correctOption = label,
            preferredDistractors = allKinds.map { it.second }.filter { it != label }.shuffled(random),
            questionType = QuestionType.QUADRILATERAL,
            visual = QuestionVisual.QuadrilateralVisual(id),
            hint = label,
            clue = quadClue,
            random = random
        )
    }

    private fun circleParts(tier: Int, random: Random): Question {
        return if (tier == 0) {
            val parts = listOf(
                "radius" to "Radius",
                "diameter" to "Diameter",
                "circumference" to "Circumference"
            )
            val (partId, label) = parts.random(random)
            val partClue = when (partId) {
                "radius" -> "Goes from the center straight to the edge."
                "diameter" -> "Goes edge to edge passing through the center."
                else -> "Traces all the way around the outside edge."
            }
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Which part of the circle is orange?",
                correctOption = label,
                preferredDistractors = listOf("Radius", "Diameter", "Circumference", "Chord").filter { it != label },
                questionType = QuestionType.CIRCLE_PART,
                visual = QuestionVisual.CirclePartVisual(partId),
                hint = label,
                clue = partClue,
                random = random
            )
        } else {
            val r = random.nextInt(3, 19)
            val d = r * 2
            if (random.nextBoolean()) {
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Radius is $r cm. Find the diameter:",
                    correctOption = "$d cm",
                    preferredDistractors = listOf("$r cm", "${r + 2} cm", "${d + 2} cm", "${d + 4} cm"),
                    questionType = QuestionType.CIRCLE_PART,
                    visual = QuestionVisual.CirclePartVisual("diameter"),
                    hint = "2 × $r = $d cm",
                    clue = "Width all the way across is double the half-width $r cm.",
                    random = random
                )
            } else {
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Diameter is $d cm. Find the radius:",
                    correctOption = "$r cm",
                    preferredDistractors = listOf("$d cm", "${d * 2} cm", "${r + 2} cm", "${(r - 1).coerceAtLeast(1)} cm"),
                    questionType = QuestionType.CIRCLE_PART,
                    visual = QuestionVisual.CirclePartVisual("radius"),
                    hint = "$d ÷ 2 = $r cm",
                    clue = "Center-to-edge distance is half of $d cm.",
                    random = random
                )
            }
        }
    }

    private fun rotationalSymmetry(tier: Int, random: Random): Question {
        val shapes = when (tier) {
            0 -> listOf("square" to 4, "equilateral_triangle" to 3, "rectangle" to 2)
            1 -> listOf("regular_pentagon" to 5, "parallelogram" to 2, "kite" to 1, "pinwheel4" to 4)
            else -> listOf("regular_hexagon" to 6, "pinwheel4" to 4, "regular_pentagon" to 5, "kite" to 1)
        }
        val (shapeId, order) = shapes.random(random)
        return MathQuestionHelpers.buildNumericQuestion(
            prompt = "Order of rotational symmetry?",
            correctVal = order,
            minVal = 1,
            maxVal = 8,
            preferredDistractors = listOf(1, 2, 3, 4, 5, 6).filter { it != order }.shuffled(random),
            questionType = QuestionType.ROTATIONAL_SYMMETRY,
            visual = QuestionVisual.RotationalShapeVisual(shapeId),
            hint = "Matches itself $order time(s) in 1 full turn",
            clue = "Count how many times it looks identical during one full spin.",
            random = random
        )
    }

    private fun areaPerimeterRectTri(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val w = random.nextInt(5, 14)
                val h = random.nextInt(3, w)
                val askArea = random.nextBoolean()
                val area = w * h
                val perim = 2 * (w + h)
                if (askArea) {
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Find the AREA of the rectangle:",
                        correctOption = "$area cm²",
                        preferredDistractors = listOf("$perim cm²", "${w + h} cm²", "${area + w} cm²"),
                        questionType = QuestionType.PERIMETER_RECTANGLE,
                        visual = QuestionVisual.PerimeterRectangle(w, h, "cm"),
                        hint = "$w × $h = $area cm²",
                        clue = "Multiply width by height to cover the inside space.",
                        random = random
                    )
                } else {
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Find the PERIMETER of the rectangle:",
                        correctOption = "$perim cm",
                        preferredDistractors = listOf("$area cm", "${w + h} cm", "${perim + 2} cm"),
                        questionType = QuestionType.PERIMETER_RECTANGLE,
                        visual = QuestionVisual.PerimeterRectangle(w, h, "cm"),
                        hint = "2 × ($w + $h) = $perim cm",
                        clue = "Add all four outside edges around the shape.",
                        random = random
                    )
                }
            }
            1 -> {
                // Triangle perimeter (labelled 3 sides) OR easy triangle area
                if (random.nextBoolean()) {
                    val base = random.nextInt(5, 12)
                    val sA = random.nextInt(base / 2 + 2, 13)
                    val sB = random.nextInt(base / 2 + 2, 13)
                    val perim = base + sA + sB
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Find the PERIMETER of the triangle:",
                        correctOption = "$perim cm",
                        preferredDistractors = listOf("${base * sA} cm", "${perim + 2} cm", "${(perim - 2).coerceAtLeast(3)} cm"),
                        questionType = QuestionType.TRIANGLE_MEASURE,
                        visual = QuestionVisual.TriangleMeasureVisual(base, sA, sA, sB, "cm", showHeight = false),
                        hint = "$base + $sA + $sB = $perim cm",
                        clue = "Add the lengths of all three outer sides together.",
                        random = random
                    )
                } else {
                    val base = random.nextInt(2, 7) * 2
                    val height = random.nextInt(3, 9)
                    val area = (base * height) / 2
                    MathHardQuestions.buildSafeStringQuestion(
                        prompt = "Find the AREA of the triangle:",
                        correctOption = "$area cm²",
                        preferredDistractors = listOf("${base * height} cm²", "${base + height} cm²", "${area + 2} cm²"),
                        questionType = QuestionType.TRIANGLE_MEASURE,
                        visual = QuestionVisual.TriangleMeasureVisual(base, height, height + 1, height + 2, "cm", showHeight = true),
                        hint = "($base × $height) ÷ 2 = $area cm²",
                        clue = "Multiply base times height, then take half of that.",
                        extraTimerSeconds = 5,
                        random = random
                    )
                }
            }
            else -> {
                // Triangle area with larger numbers
                val base = random.nextInt(4, 10) * 2
                val height = random.nextInt(5, 13)
                val area = (base * height) / 2
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Find the AREA of the triangle:",
                    correctOption = "$area cm²",
                    preferredDistractors = listOf("${base * height} cm²", "${area + base} cm²", "${(area - height).coerceAtLeast(2)} cm²"),
                    questionType = QuestionType.TRIANGLE_MEASURE,
                    visual = QuestionVisual.TriangleMeasureVisual(base, height, height + 2, height + 3, "cm", showHeight = true),
                    hint = "($base × $height) ÷ 2 = $area cm²",
                    clue = "Multiply base times height, then divide by two.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun timeClockTimetable(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                // Drawn clock PM -> 24-hour time
                val hour = random.nextInt(1, 12)
                val minute = listOf(10, 15, 20, 30, 40, 45, 50).random(random)
                val minStr = minute.toString().padStart(2, '0')
                val h24 = hour + 12
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Afternoon clock! Write in 24-hour time:",
                    correctOption = "$h24:$minStr",
                    preferredDistractors = listOf(
                        "${hour.toString().padStart(2, '0')}:$minStr",
                        "${h24 - 1}:$minStr",
                        "${(h24 + 1).coerceAtMost(23)}:$minStr",
                        "${h24 - 2}:$minStr"
                    ),
                    questionType = QuestionType.CLOCK_FACE,
                    visual = QuestionVisual.ClockFace(hour = hour, minute = minute, showMinuteHand = true),
                    hint = "$hour:$minStr PM = $h24:$minStr",
                    clue = "For afternoon hours, add twelve to the hour hand.",
                    random = random
                )
            }
            1 -> {
                // Duration / elapsed time
                val startH = random.nextInt(8, 15)
                val startM = listOf(15, 25, 35, 45).random(random)
                val durMins = listOf(35, 45, 55, 75, 85, 95).random(random)
                val totalEnd = startH * 60 + startM + durMins
                val endH = totalEnd / 60
                val endM = totalEnd % 60
                val startStr = "${startH.toString().padStart(2, '0')}:${startM.toString().padStart(2, '0')}"
                val endStr = "${endH.toString().padStart(2, '0')}:${endM.toString().padStart(2, '0')}"
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "A dive starts at $startStr and ends at $endStr. Duration?",
                    correctOption = "$durMins min",
                    preferredDistractors = listOf("${durMins + 10} min", "${durMins - 10} min", "${durMins + 15} min"),
                    hint = "$startStr to $endStr = $durMins min",
                    clue = "Count minutes from $startStr to the next hour, then to $endStr.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
            else -> {
                // Timetable visual
                val baseH = random.nextInt(9, 13)
                val d1 = listOf(20, 25, 30).random(random)
                val d2 = listOf(25, 35, 40).random(random)
                val b1Start = baseH * 60 + 10
                val b1Mid = b1Start + d1
                val b1End = b1Mid + d2
                val b2Start = b1Start + 30
                val b2Mid = b2Start + d1 + 5
                val b2End = b2Mid + d2 - 5

                fun fmt(mins: Int): String = "${(mins / 60).toString().padStart(2, '0')}:${(mins % 60).toString().padStart(2, '0')}"
                val totalMin = b1End - b1Start
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "How long is Boat A from Pier to Cove?",
                    correctOption = "$totalMin min",
                    preferredDistractors = listOf("${totalMin + 10} min", "${totalMin - 10} min", "${d1 + 10} min"),
                    questionType = QuestionType.TIMETABLE,
                    visual = QuestionVisual.TimetableVisual(
                        title = "Reef Ferry Timetable",
                        colHeaders = listOf("Stop", "Boat A", "Boat B"),
                        rows = listOf(
                            listOf("Pier", fmt(b1Start), fmt(b2Start)),
                            listOf("Bay", fmt(b1Mid), fmt(b2Mid)),
                            listOf("Cove", fmt(b1End), fmt(b2End))
                        )
                    ),
                    hint = "${fmt(b1Start)} to ${fmt(b1End)} = $totalMin min",
                    clue = "Compare Boat A's Pier start time to its Cove arrival time.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun shapeNet3D(tier: Int, random: Random): Question {
        val shapes = listOf(
            "cube" to "Cube",
            "cuboid" to "Cuboid",
            "square_pyramid" to "Square pyramid",
            "triangular_prism" to "Triangular prism",
            "cylinder" to "Cylinder"
        )
        return if (tier < 2) {
            val (id, label) = shapes.random(random)
            val netClue = when (id) {
                "cube" -> "Six matching square faces fold into a box."
                "cuboid" -> "Rectangular faces fold into a long box."
                "square_pyramid" -> "A 4-equal-sided base with four triangle faces."
                "triangular_prism" -> "Two triangle ends joined by three rectangles."
                else -> "Two round ends wrapped by one curved rectangle."
            }
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Which 3D shape folds from this net?",
                correctOption = label,
                preferredDistractors = shapes.map { it.second }.filter { it != label }.shuffled(random),
                questionType = QuestionType.SHAPE_NET,
                visual = QuestionVisual.ShapeNetVisual(id),
                hint = label,
                clue = netClue,
                random = random
            )
        } else {
            val props = listOf(
                Triple("5 faces, 8 edges, 5 vertices:", "Square pyramid", listOf("Triangular prism", "Cube", "Cylinder")),
                Triple("5 faces, 9 edges, 6 vertices:", "Triangular prism", listOf("Square pyramid", "Cuboid", "Tetrahedron")),
                Triple("6 faces, 12 edges, 8 vertices (all equal):", "Cube", listOf("Square pyramid", "Triangular prism", "Cylinder")),
                Triple("4 faces, 6 edges, 4 vertices:", "Tetrahedron", listOf("Square pyramid", "Cube", "Triangular prism"))
            )
            val (prompt, correct, wrongs) = props.random(random)
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Which 3D shape has $prompt",
                correctOption = correct,
                preferredDistractors = wrongs,
                hint = correct,
                clue = "Picture the base shape and count its triangles or squares.",
                random = random
            )
        }
    }

    private fun cuboidVolume(tier: Int, random: Random): Question {
        return if (tier == 0) {
            val l = random.nextInt(3, 6)
            val w = random.nextInt(2, 4)
            val h = random.nextInt(2, 4)
            val vol = l * w * h
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Count the 1 cm³ cubes for volume:",
                correctOption = "$vol cm³",
                preferredDistractors = listOf("${l * w + h} cm³", "${vol + l} cm³", "${(vol - w).coerceAtLeast(2)} cm³"),
                questionType = QuestionType.CUBOID_VOLUME,
                visual = QuestionVisual.CuboidVolumeVisual(l, w, h, showUnitCubes = true, unit = "cm"),
                hint = "$l × $w × $h = $vol cm³",
                clue = "Multiply length by width by height, or count a layer and stack.",
                random = random
            )
        } else {
            val l = random.nextInt(4, 9)
            val w = random.nextInt(2, 5)
            val h = random.nextInt(2, 5)
            val vol = l * w * h
            val sumSides = l + w + h
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Find the volume of the cuboid:",
                correctOption = "$vol cm³",
                preferredDistractors = listOf("${sumSides * 2} cm³", "$sumSides cm³", "${l * w} cm³", "${vol + l} cm³"),
                questionType = QuestionType.CUBOID_VOLUME,
                visual = QuestionVisual.CuboidVolumeVisual(l, w, h, showUnitCubes = false, unit = "cm"),
                hint = "$l × $w × $h = $vol cm³",
                clue = "Volume equals length × width × height.",
                extraTimerSeconds = 5,
                random = random
            )
        }
    }

    private fun capacity(tier: Int, random: Random): Question {
        return when (tier) {
            0 -> {
                val litresTenths = random.nextInt(12, 65).let { if (it % 10 == 0) it + 5 else it }
                val ml = litresTenths * 100
                val lStr = MathHardQuestions.formatScaled(litresTenths, 1)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Convert $lStr l to ml:",
                    correctOption = "$ml ml",
                    preferredDistractors = listOf("${ml / 10} ml", "${ml * 10} ml", "${ml + 500} ml"),
                    hint = "$lStr × 1,000 = $ml ml",
                    clue = "One litre equals one thousand millilitres; multiply by 1000.",
                    random = random
                )
            }
            1 -> {
                val ml = random.nextInt(15, 78) * 100 + listOf(0, 50).random(random)
                val lStr = MathHardQuestions.formatScaled(ml, 3)
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "Convert $ml ml to litres (l):",
                    correctOption = "$lStr l",
                    preferredDistractors = listOf(
                        "${MathHardQuestions.formatScaled(ml, 2)} l",
                        "${MathHardQuestions.formatScaled(ml + 100, 3)} l",
                        "${MathHardQuestions.formatScaled((ml - 100).coerceAtLeast(100), 3)} l"
                    ),
                    hint = "$ml ÷ 1,000 = $lStr l",
                    clue = "Divide $ml by one thousand to change millilitres to litres.",
                    random = random
                )
            }
            else -> {
                val filled = random.nextInt(3, 18) * 50
                val left = 1000 - filled
                MathHardQuestions.buildSafeStringQuestion(
                    prompt = "A 1 l tank holds $filled ml. How much more to fill it?",
                    correctOption = "$left ml",
                    preferredDistractors = listOf("${left + 100} ml", "${(left - 100).coerceAtLeast(50)} ml", "${filled} ml"),
                    questionType = QuestionType.SCALE_DIAL,
                    visual = QuestionVisual.ScaleDial(value = filled, maxVal = 1000, majorStep = 200, unit = "ml"),
                    hint = "1,000 − $filled = $left ml",
                    clue = "A full tank holds 1000 ml; subtract $filled ml.",
                    extraTimerSeconds = 5,
                    random = random
                )
            }
        }
    }

    private fun protractorAndAngleTypes(tier: Int, random: Random): Question {
        return if (tier == 0 || random.nextBoolean()) {
            val deg = (2..16).map { it * 10 }.filter { it != 90 }.random(random)
            val startOnRight = if (tier == 0) true else random.nextBoolean()
            val oppositeScale = 180 - deg
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Measure this angle using the protractor:",
                correctOption = "$deg°",
                preferredDistractors = listOf("$oppositeScale°", "${deg + 10}°", "${(deg - 10).coerceAtLeast(10)}°"),
                questionType = QuestionType.PROTRACTOR_ANGLE,
                visual = QuestionVisual.ProtractorAngleVisual(degrees = deg, startOnRight = startOnRight),
                hint = "Read from 0° along baseline → $deg°",
                clue = "Follow the scale that starts at zero along the flat baseline.",
                random = random
            )
        } else {
            val types = listOf(
                Triple(random.nextInt(25, 75), "Acute", listOf("Right", "Obtuse", "Reflex")),
                Triple(90, "Right", listOf("Acute", "Obtuse", "Reflex")),
                Triple(random.nextInt(110, 160), "Obtuse", listOf("Acute", "Right", "Reflex")),
                Triple(random.nextInt(210, 305), "Reflex", listOf("Acute", "Right", "Obtuse"))
            )
            val (deg, label, wrongs) = types.random(random)
            val angleClue = when (label) {
                "Acute" -> "Smaller than a square corner."
                "Right" -> "Makes an exact square L-corner."
                "Obtuse" -> "Wider than a square corner, less than a flat line."
                else -> "Bends farther than a straight flat line."
            }
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "What type of angle is this?",
                correctOption = label,
                preferredDistractors = wrongs,
                questionType = QuestionType.ANGLE_VISUAL,
                visual = QuestionVisual.AngleVisual(deg),
                hint = label,
                clue = angleClue,
                random = random
            )
        }
    }

    private fun missingAngle(tier: Int, random: Random): Question {
        return if (tier < 2 && random.nextBoolean()) {
            val known = random.nextInt(35, 145)
            val missing = 180 - known
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Find the missing angle on this straight line:",
                correctOption = "$missing°",
                preferredDistractors = listOf("${360 - known}°", "${missing + 10}°", "${(missing - 10).coerceAtLeast(10)}°"),
                questionType = QuestionType.STRAIGHT_LINE_ANGLE,
                visual = QuestionVisual.StraightLineAngle(known),
                hint = "180° − $known° = $missing°",
                clue = "Angles on a straight line add up to 180 degrees.",
                random = random
            )
        } else {
            val a = random.nextInt(32, 76)
            val b = random.nextInt(32, 76)
            val c = 180 - a - b
            MathHardQuestions.buildSafeStringQuestion(
                prompt = "Find the missing angle in this triangle:",
                correctOption = "$c°",
                preferredDistractors = listOf("${a + b}°", "${c + 10}°", "${(c - 10).coerceAtLeast(10)}°", "${90 - minOf(a, b)}°"),
                questionType = QuestionType.TRIANGLE_ANGLE,
                visual = QuestionVisual.TriangleAngle(a, b),
                hint = "180° − $a° − $b° = $c°",
                clue = "All three corners in a triangle total 180 degrees.",
                random = random
            )
        }
    }
}
