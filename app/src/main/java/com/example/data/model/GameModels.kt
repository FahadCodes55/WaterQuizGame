package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.example.R
import kotlin.math.roundToInt

enum class GameMode(val displayName: String, val ageRange: String) {
    MATH("Math", "Numbers"),
    ENGLISH("English", "Words")
}

enum class Difficulty(val displayName: String, val subtitle: String, val baseSeconds: Int) {
    EASY("Easy", "Ages 6-7", 25),
    MEDIUM("Medium", "Ages 8-9", 22),
    HARD("Hard", "Ages 10-11", 18)
}

enum class MathLevel(
    val displayName: String,
    val totalRounds: Int,
    val startSeconds: Int,
    val endSeconds: Int,
    val globalRoundOffset: Int
) {
    BEGINNER("Beginner", totalRounds = 6, startSeconds = 25, endSeconds = 20, globalRoundOffset = 0),
    MEDIUM("Medium", totalRounds = 5, startSeconds = 25, endSeconds = 20, globalRoundOffset = 6),
    HARD("Hard", totalRounds = 4, startSeconds = 35, endSeconds = 25, globalRoundOffset = 11)
}

object MathProgressionCatalog {
    fun timerSecondsFor(level: MathLevel, roundInLevel: Int): Int {
        val clampedRound = roundInLevel.coerceIn(1, level.totalRounds)
        if (level.totalRounds <= 1) return level.startSeconds
        val progress = (clampedRound - 1).toFloat() / (level.totalRounds - 1).toFloat()
        return (level.startSeconds - progress * (level.startSeconds - level.endSeconds)).roundToInt()
    }

    fun timerSecondsForQuestion(
        level: MathLevel,
        roundInLevel: Int,
        question: Question
    ): Int {
        val baseSeconds = timerSecondsFor(level, roundInLevel)
        if (level != MathLevel.HARD) return baseSeconds
        val isChartOrAngle = question.questionType in HARD_BONUS_TIME_TYPES
        return if (question.extraTimerSeconds > 0 || isChartOrAngle) {
            baseSeconds + 5
        } else {
            baseSeconds
        }
    }

    private val HARD_BONUS_TIME_TYPES = setOf(
        QuestionType.BAR_CHART,
        QuestionType.PICTOGRAM,
        QuestionType.LINE_GRAPH,
        QuestionType.DOT_PLOT,
        QuestionType.PIE_CHART,
        QuestionType.ANGLE_VISUAL,
        QuestionType.ANGLE_ORDER,
        QuestionType.STRAIGHT_LINE_ANGLE,
        QuestionType.TRIANGLE_ANGLE,
        QuestionType.PROTRACTOR_ANGLE
    )

    fun globalRoundFor(level: MathLevel, roundInLevel: Int): Int {
        val clampedRound = roundInLevel.coerceIn(1, level.totalRounds)
        return level.globalRoundOffset + clampedRound
    }

    fun nextLevelAfter(level: MathLevel): MathLevel? = when (level) {
        MathLevel.BEGINNER -> MathLevel.MEDIUM
        MathLevel.MEDIUM -> MathLevel.HARD
        MathLevel.HARD -> null
    }
}

enum class EnglishLevel(
    val displayName: String,
    val totalRounds: Int,
    val startSeconds: Int,
    val endSeconds: Int,
    val globalRoundOffset: Int
) {
    BEGINNER("Beginner", totalRounds = 6, startSeconds = 30, endSeconds = 25, globalRoundOffset = 0),
    MEDIUM("Medium", totalRounds = 5, startSeconds = 25, endSeconds = 20, globalRoundOffset = 6),
    HARD("Hard", totalRounds = 4, startSeconds = 22, endSeconds = 16, globalRoundOffset = 11)
}

object EnglishProgressionCatalog {
    fun timerSecondsFor(level: EnglishLevel, roundInLevel: Int): Int {
        val clampedRound = roundInLevel.coerceIn(1, level.totalRounds)
        if (level.totalRounds <= 1) return level.startSeconds
        val progress = (clampedRound - 1).toFloat() / (level.totalRounds - 1).toFloat()
        return (level.startSeconds - progress * (level.startSeconds - level.endSeconds)).roundToInt()
    }

    fun timerSecondsForQuestion(
        level: EnglishLevel,
        roundInLevel: Int,
        question: Question
    ): Int {
        val baseSeconds = timerSecondsFor(level, roundInLevel)
        if (question.questionType == QuestionType.MINI_READING) {
            return when (level) {
                EnglishLevel.BEGINNER -> baseSeconds
                EnglishLevel.MEDIUM -> baseSeconds + 5
                EnglishLevel.HARD -> baseSeconds + 8
            }
        }
        return baseSeconds
    }

    fun globalRoundFor(level: EnglishLevel, roundInLevel: Int): Int {
        val clampedRound = roundInLevel.coerceIn(1, level.totalRounds)
        return level.globalRoundOffset + clampedRound
    }

    fun nextLevelAfter(level: EnglishLevel): EnglishLevel? = when (level) {
        EnglishLevel.BEGINNER -> EnglishLevel.MEDIUM
        EnglishLevel.MEDIUM -> EnglishLevel.HARD
        EnglishLevel.HARD -> null
    }
}

data class DiverCharacterInfo(
    val id: String,
    val name: String,
    @param:DrawableRes val drawableRes: Int,
    @param:DrawableRes val blinkDrawableRes: Int? = null,
    val unlockStars: Int = 0
)

object DiverCatalog {
    val OLLIE = DiverCharacterInfo(
        id = "ollie",
        name = "Ollie",
        drawableRes = R.drawable.character_ollie,
        blinkDrawableRes = R.drawable.character_blink,
        unlockStars = 0
    )

    val MARINA = DiverCharacterInfo(
        id = "marina",
        name = "Marina",
        drawableRes = R.drawable.character_marina,
        blinkDrawableRes = R.drawable.character_marina_blink,
        unlockStars = 10
    )

    val KAI = DiverCharacterInfo(
        id = "kai",
        name = "Kai",
        drawableRes = R.drawable.character_kai,
        blinkDrawableRes = R.drawable.character_kai_blink,
        unlockStars = 25
    )

    val characters: List<DiverCharacterInfo> = listOf(OLLIE, MARINA, KAI)

    fun byId(id: String): DiverCharacterInfo {
        return characters.firstOrNull { it.id == id } ?: OLLIE
    }
}

data class ZoneInfo(
    val number: Int,
    val name: String,
    @param:DrawableRes val drawableRes: Int,
    @param:RawRes val videoRes: Int = R.raw.zone1
)

object ZoneCatalog {
    val zones: List<ZoneInfo> = listOf(
        ZoneInfo(1, "Sunny Shallows", R.drawable.zone1, R.raw.zone1),
        ZoneInfo(2, "Coral Garden", R.drawable.zone2, R.raw.zone2),
        ZoneInfo(3, "Kelp Forest", R.drawable.zone3, R.raw.zone3),
        ZoneInfo(4, "Sunken Ship", R.drawable.zone4, R.raw.zone4),
        ZoneInfo(5, "Treasure Cave", R.drawable.zone5, R.raw.zone5)
    )

    fun zoneNumberForRound(roundNumber: Int): Int {
        val safeRound = roundNumber.coerceAtLeast(1)
        return ((safeRound - 1) % zones.size) + 1
    }

    fun zoneForRound(roundNumber: Int): ZoneInfo {
        val index = zoneNumberForRound(roundNumber) - 1
        return zones[index]
    }

    fun nextZoneForRound(roundNumber: Int): ZoneInfo {
        return zoneForRound(roundNumber.coerceAtLeast(1) + 1)
    }

    /**
     * When repeating from Zone 1 after Round 6 in English mode, escalate question difficulty
     * so returning loops stay challenging.
     */
    fun effectiveDifficulty(selectedDifficulty: Difficulty, roundNumber: Int): Difficulty {
        val loopIndex = (roundNumber.coerceAtLeast(1) - 1) / zones.size
        return when (loopIndex) {
            0 -> selectedDifficulty
            1 -> when (selectedDifficulty) {
                Difficulty.EASY -> Difficulty.MEDIUM
                Difficulty.MEDIUM -> Difficulty.HARD
                Difficulty.HARD -> Difficulty.HARD
            }
            else -> Difficulty.HARD
        }
    }
}

enum class QuestionType {
    TEXT_ONLY,
    PICTURE_SINGLE,
    COUNTING_GRID,
    PICTURE_EQUATION,
    COMPARISON_GROUPS,
    PATTERN,
    BASE_TEN_BLOCKS,
    ORDINAL_ROW,
    NUMBER_LINE,
    DRAWN_SHAPE,
    CLOCK_FACE,
    TALLY_CHART,
    DOT_ARRAY,
    FRACTION_SHAPE,
    PERIMETER_RECTANGLE,
    BAR_CHART,
    ANGLE_VISUAL,
    PLACE_VALUE_CHART,
    SCALE_DIAL,
    PICTOGRAM,
    CARROLL_DIAGRAM,
    ANGLE_ORDER,
    STRAIGHT_LINE_ANGLE,
    TRIANGLE_ANGLE,
    CLOCK_TURN,
    GRID_POSITION,
    COORDINATE_GRID,
    COMPOUND_L_SHAPE,
    COLOR_CIRCLE,
    SPATIAL_RELATION,
    FILL_BLANK,
    ODD_ONE_OUT,
    OPPOSITE_OR_COMPARE,
    MINI_READING,
    DIRECTION_MAP,
    WEATHER_NATURE_ICON,
    CORRECT_SENTENCE,
    WORD_DEFINITION,
    WORD_BUILDING,
    TRANSFORMATION,
    QUADRILATERAL,
    CIRCLE_PART,
    ROTATIONAL_SYMMETRY,
    TRIANGLE_MEASURE,
    TIMETABLE,
    SHAPE_NET,
    CUBOID_VOLUME,
    PROTRACTOR_ANGLE,
    LINE_GRAPH,
    DOT_PLOT,
    PIE_CHART,
    PROBABILITY_BAG,
    SPINNER,
    FOUR_QUADRANT_GRID
}

data class ComparisonGroup(
    val emoji: String,
    val label: String,
    val count: Int
)

data class SizeComparisonItem(
    val label: String,
    val emoji: String,
    val scale: Float
)

data class MapLandmark(
    val col: Int,
    val row: Int,
    val emoji: String,
    val label: String,
    val isTarget: Boolean = false
)

sealed interface QuestionVisual {
    data class SingleEmoji(val emoji: String, val caption: String = "") : QuestionVisual
    data class CountingGrid(val emoji: String, val count: Int) : QuestionVisual
    data class VisualEquation(
        val leftEmoji: String,
        val leftCount: Int,
        val operator: String,
        val rightEmoji: String,
        val rightCount: Int
    ) : QuestionVisual
    data class ComparisonGroups(
        val groups: List<ComparisonGroup>
    ) : QuestionVisual
    data class PatternSequence(val items: List<String>) : QuestionVisual
    data class BaseTenBlocks(val tens: Int, val ones: Int) : QuestionVisual
    data class OrdinalRow(val emojis: List<String>) : QuestionVisual
    data class NumberLine(
        val min: Int,
        val max: Int,
        val step: Int,
        val target: Int,
        val jumpFrom: Int? = null,
        val jumpTo: Int? = null
    ) : QuestionVisual
    data class ShapeVisual(val shapeId: String, val is3D: Boolean = false) : QuestionVisual
    data class ClockFace(
        val hour: Int,
        val minute: Int,
        val showMinuteHand: Boolean = true
    ) : QuestionVisual
    data class TallyChart(val items: List<Pair<String, Int>>) : QuestionVisual
    data class DotArray(val rows: Int, val cols: Int) : QuestionVisual
    data class FractionShape(
        val totalParts: Int,
        val shadedParts: Int,
        val isCircle: Boolean = true
    ) : QuestionVisual
    data class PerimeterRectangle(
        val widthVal: Int,
        val heightVal: Int,
        val unit: String = "cm"
    ) : QuestionVisual
    data class BarChart(
        val items: List<Pair<String, Int>>,
        val scaleStep: Int = 2
    ) : QuestionVisual
    data class AngleVisual(val degrees: Int) : QuestionVisual
    data class PlaceValueChart(
        val thousands: Int,
        val hundreds: Int,
        val tens: Int,
        val ones: Int
    ) : QuestionVisual
    data class ScaleDial(
        val value: Int,
        val maxVal: Int,
        val majorStep: Int,
        val unit: String
    ) : QuestionVisual
    data class Pictogram(
        val items: List<Pair<String, Int>>,
        val scalePerSymbol: Int = 2,
        val symbolType: String = "pearl"
    ) : QuestionVisual
    data class CarrollDiagram(
        val colHeaders: Pair<String, String>,
        val rowHeaders: Pair<String, String>,
        val cells: List<List<List<Pair<String, String>>>>,
        val highlightRow: Int = -1,
        val highlightCol: Int = -1
    ) : QuestionVisual
    data class AngleOrder(val labeledAngles: List<Pair<String, Int>>) : QuestionVisual
    data class StraightLineAngle(val knownDeg: Int) : QuestionVisual
    data class TriangleAngle(val angleA: Int, val angleB: Int) : QuestionVisual
    data class ClockTurn(val startHour: Int, val endHour: Int, val clockwise: Boolean) : QuestionVisual
    data class GridPosition(
        val cols: List<String>,
        val rows: Int,
        val markerCol: Int,
        val markerRow: Int
    ) : QuestionVisual
    data class CoordinateGrid(
        val maxCoord: Int,
        val pointX: Int,
        val pointY: Int,
        val label: String = "P"
    ) : QuestionVisual
    data class CompoundLShape(
        val totalWidth: Int,
        val totalHeight: Int,
        val cutWidth: Int,
        val cutHeight: Int,
        val unit: String = "cm"
    ) : QuestionVisual
    data class ColorCircle(
        val colorName: String,
        val colorHex: Long
    ) : QuestionVisual
    data class SpatialRelation(
        val subjectEmoji: String,
        val anchorEmoji: String,
        val relation: String
    ) : QuestionVisual
    data class SizeComparison(
        val items: List<SizeComparisonItem>,
        val highlightIndex: Int = -1
    ) : QuestionVisual
    data class DirectionMap(
        val cols: Int,
        val rows: Int,
        val landmarks: List<MapLandmark>,
        val startCol: Int,
        val startRow: Int,
        val path: List<Pair<Int, Int>> = emptyList(),
        val arrowDir: String? = null
    ) : QuestionVisual
    data class WeatherNatureIcon(
        val kind: String,
        val label: String = ""
    ) : QuestionVisual
    data class QuadrilateralVisual(val kind: String) : QuestionVisual
    data class CirclePartVisual(val part: String) : QuestionVisual
    data class RotationalShapeVisual(val shapeId: String) : QuestionVisual
    data class TriangleMeasureVisual(
        val base: Int,
        val height: Int,
        val sideA: Int,
        val sideB: Int,
        val unit: String = "cm",
        val showHeight: Boolean = true
    ) : QuestionVisual
    data class TimetableVisual(
        val title: String,
        val colHeaders: List<String>,
        val rows: List<List<String>>
    ) : QuestionVisual
    data class ShapeNetVisual(val shapeId: String) : QuestionVisual
    data class CuboidVolumeVisual(
        val length: Int,
        val width: Int,
        val height: Int,
        val showUnitCubes: Boolean,
        val unit: String = "cm"
    ) : QuestionVisual
    data class ProtractorAngleVisual(
        val degrees: Int,
        val startOnRight: Boolean = true
    ) : QuestionVisual
    data class LineGraphVisual(
        val points: List<Pair<String, Int>>,
        val scaleStep: Int = 5
    ) : QuestionVisual
    data class DotPlotVisual(
        val counts: List<Pair<Int, Int>>,
        val xLabel: String = ""
    ) : QuestionVisual
    data class PieChartVisual(
        val slices: List<Triple<String, Int, Long>>
    ) : QuestionVisual
    data class ProbabilityBagVisual(
        val items: List<Triple<String, Int, Long>>
    ) : QuestionVisual
    data class SpinnerVisual(
        val sectors: List<Triple<String, Int, Long>>
    ) : QuestionVisual
    data class FourQuadrantGridVisual(
        val maxCoord: Int = 4,
        val points: List<Triple<String, Int, Int>>,
        val polygon: List<Pair<Int, Int>> = emptyList(),
        val mirrorAxis: String? = null,
        val rotateCenter: Pair<Int, Int>? = null,
        val rotateDir: String? = null
    ) : QuestionVisual
}

data class Question(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val hint: String = "",
    val clue: String = "",
    val questionType: QuestionType = QuestionType.TEXT_ONLY,
    val visual: QuestionVisual? = null,
    val spokenText: String? = null,
    val extraTimerSeconds: Int = 0
)

enum class DiverAnimationState {
    IDLE,
    SWIM_UP,
    SWIM_IN,
    HAPPY_BOUNCE,
    WRONG_WOBBLE,
    FALL_DOWN
}

data class RoundStats(
    val roundNumber: Int,
    val totalQuestions: Int = 8,
    val correctCount: Int,
    val mistakes: Int,
    val starsEarned: Int
)
