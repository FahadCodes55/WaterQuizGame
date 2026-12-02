package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ComparisonGroup
import com.example.data.model.QuestionVisual
import kotlin.math.ceil

@Composable
fun QuestionVisualArea(
    visual: QuestionVisual,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFEAF7FF))
            .border(1.5.dp, Color(0xFF90CAF9), RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("question_visual_area"),
        contentAlignment = Alignment.Center
    ) {
        when (visual) {
            is QuestionVisual.SingleEmoji -> SingleEmojiVisual(visual)
            is QuestionVisual.CountingGrid -> CountingGridVisual(visual)
            is QuestionVisual.VisualEquation -> EquationVisual(visual)
            is QuestionVisual.ComparisonGroups -> ComparisonGroupsVisual(visual.groups)
            is QuestionVisual.PatternSequence -> PatternSequenceVisual(visual.items)
            is QuestionVisual.BaseTenBlocks -> BaseTenBlocksVisual(visual)
            is QuestionVisual.OrdinalRow -> OrdinalRowVisual(visual)
            is QuestionVisual.NumberLine -> NumberLineVisual(visual)
            is QuestionVisual.ShapeVisual -> ShapeCanvasVisual(visual)
            is QuestionVisual.ClockFace -> ClockFaceVisual(visual)
            is QuestionVisual.TallyChart -> TallyChartVisual(visual)
            is QuestionVisual.DotArray -> DotArrayVisual(visual)
            is QuestionVisual.FractionShape -> FractionShapeVisual(visual)
            is QuestionVisual.PerimeterRectangle -> PerimeterRectangleVisual(visual)
            is QuestionVisual.BarChart -> BarChartVisual(visual)
            is QuestionVisual.AngleVisual -> AngleCanvasVisual(visual)
            is QuestionVisual.PlaceValueChart -> PlaceValueChartVisual(visual)
            is QuestionVisual.ScaleDial -> ScaleDialVisual(visual)
            is QuestionVisual.Pictogram -> PictogramVisual(visual)
            is QuestionVisual.CarrollDiagram -> CarrollDiagramVisual(visual)
            is QuestionVisual.AngleOrder -> AngleOrderVisual(visual)
            is QuestionVisual.StraightLineAngle -> StraightLineAngleVisual(visual)
            is QuestionVisual.TriangleAngle -> TriangleAngleVisual(visual)
            is QuestionVisual.ClockTurn -> ClockTurnVisual(visual)
            is QuestionVisual.GridPosition -> GridPositionVisual(visual)
            is QuestionVisual.CoordinateGrid -> CoordinateGridVisual(visual)
            is QuestionVisual.CompoundLShape -> CompoundLShapeVisual(visual)
            is QuestionVisual.ColorCircle -> ColorCircleVisual(visual)
            is QuestionVisual.SpatialRelation -> SpatialRelationVisual(visual)
            is QuestionVisual.SizeComparison -> SizeComparisonVisual(visual)
            is QuestionVisual.DirectionMap -> DirectionMapVisual(visual)
            is QuestionVisual.WeatherNatureIcon -> WeatherNatureIconVisual(visual)
            is QuestionVisual.QuadrilateralVisual -> QuadrilateralCanvasVisual(visual)
            is QuestionVisual.CirclePartVisual -> CirclePartCanvasVisual(visual)
            is QuestionVisual.RotationalShapeVisual -> RotationalShapeCanvasVisual(visual)
            is QuestionVisual.TriangleMeasureVisual -> TriangleMeasureCanvasVisual(visual)
            is QuestionVisual.TimetableVisual -> TimetableVisual(visual)
            is QuestionVisual.ShapeNetVisual -> ShapeNetCanvasVisual(visual)
            is QuestionVisual.CuboidVolumeVisual -> CuboidVolumeCanvasVisual(visual)
            is QuestionVisual.ProtractorAngleVisual -> ProtractorAngleCanvasVisual(visual)
            is QuestionVisual.LineGraphVisual -> LineGraphVisual(visual)
            is QuestionVisual.DotPlotVisual -> DotPlotVisual(visual)
            is QuestionVisual.PieChartVisual -> PieChartVisual(visual)
            is QuestionVisual.ProbabilityBagVisual -> ProbabilityBagVisual(visual)
            is QuestionVisual.SpinnerVisual -> SpinnerVisual(visual)
            is QuestionVisual.FourQuadrantGridVisual -> FourQuadrantGridVisual(visual)
        }
    }
}

@Composable
private fun SingleEmojiVisual(visual: QuestionVisual.SingleEmoji) {
    Column(
        modifier = Modifier.defaultMinSize(minWidth = 84.dp, minHeight = 84.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.defaultMinSize(minWidth = 84.dp, minHeight = 84.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = visual.emoji,
                fontSize = 62.sp,
                textAlign = TextAlign.Center
            )
        }
        if (visual.caption.isNotBlank()) {
            Text(
                text = visual.caption,
                color = Color(0xFF01579B),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ColorCircleVisual(visual: QuestionVisual.ColorCircle) {
    Box(
        modifier = Modifier.size(84.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(68.dp)) {
            val radius = size.minDimension / 2f - 2.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = Color(visual.colorHex),
                radius = radius,
                center = center
            )
            drawCircle(
                color = Color(0xFF003366),
                radius = radius,
                center = center,
                style = Stroke(width = 2.6.dp.toPx())
            )
            // Soft gloss highlight so dark colours (black/brown) also look bright & friendly
            drawCircle(
                color = Color.White.copy(alpha = 0.28f),
                radius = radius * 0.22f,
                center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f)
            )
        }
    }
}

@Composable
private fun SpatialRelationVisual(visual: QuestionVisual.SpatialRelation) {
    Box(
        modifier = Modifier
            .width(196.dp)
            .height(92.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val groundY = size.height - 6.dp.toPx()
            drawLine(
                color = Color(0xFF81D4FA),
                start = Offset(10.dp.toPx(), groundY),
                end = Offset(size.width - 10.dp.toPx(), groundY),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )

            when (visual.relation) {
                "under" -> {
                    // Draw a sturdy shelf/table bar across the middle with two legs
                    val barY = size.height * 0.44f
                    val barLeft = size.width * 0.26f
                    val barRight = size.width * 0.74f
                    drawLine(
                        color = Color(0xFF8D6E63),
                        start = Offset(barLeft, barY),
                        end = Offset(barRight, barY),
                        strokeWidth = 4.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF8D6E63),
                        start = Offset(barLeft + 6.dp.toPx(), barY),
                        end = Offset(barLeft + 6.dp.toPx(), groundY),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF8D6E63),
                        start = Offset(barRight - 6.dp.toPx(), barY),
                        end = Offset(barRight - 6.dp.toPx(), groundY),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                "above" -> {
                    // Dashed vertical gap cue between high-floating subject and anchor
                    drawLine(
                        color = Color(0xFF0288D1).copy(alpha = 0.45f),
                        start = Offset(size.width / 2f, size.height * 0.38f),
                        end = Offset(size.width / 2f, size.height * 0.62f),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        when (visual.relation) {
            "on" -> {
                Text(
                    text = visual.anchorEmoji,
                    fontSize = 38.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                )
                Text(
                    text = visual.subjectEmoji,
                    fontSize = 32.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 40.dp)
                )
            }
            "above" -> {
                Text(
                    text = visual.subjectEmoji,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 1.dp)
                )
                Text(
                    text = visual.anchorEmoji,
                    fontSize = 32.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                )
            }
            "under" -> {
                Text(
                    text = visual.anchorEmoji,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 1.dp)
                )
                Text(
                    text = visual.subjectEmoji,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                )
            }
            else -> { // "near"
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(text = visual.subjectEmoji, fontSize = 34.sp)
                    Text(text = visual.anchorEmoji, fontSize = 38.sp)
                }
            }
        }
    }
}

@Composable
private fun CountingGridVisual(visual: QuestionVisual.CountingGrid) {
    val count = visual.count.coerceAtLeast(1)
    val perRow = when {
        count <= 5 -> count
        count <= 10 -> ceil(count / 2.0).toInt().coerceAtMost(5)
        else -> 5
    }
    val rows = buildList {
        var remaining = count
        while (remaining > 0) {
            val take = minOf(remaining, perRow)
            add(take)
            remaining -= take
        }
    }
    val emojiSize = when {
        count <= 5 -> 28.sp
        count <= 10 -> 23.sp
        count <= 15 -> 20.sp
        else -> 17.sp
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (rowCount in rows) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(rowCount) {
                    Text(
                        text = visual.emoji,
                        fontSize = emojiSize
                    )
                }
            }
        }
    }
}

@Composable
private fun EquationVisual(visual: QuestionVisual.VisualEquation) {
    val maxSide = maxOf(visual.leftCount, visual.rightCount)
    val emojiSizeSp = when {
        maxSide <= 4 -> 21f
        maxSide <= 9 -> 16f
        else -> 13f
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Left group
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(12.dp))
                .padding(horizontal = 4.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            EmojiCluster(
                emoji = visual.leftEmoji,
                count = visual.leftCount,
                fontSizeSp = emojiSizeSp
            )
        }

        // Operator badge
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    if (visual.operator == "+") Color(0xFF0288D1) else Color(0xFFEF6C00)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = visual.operator,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
        }

        // Right group
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (visual.operator == "-") Color(0xFFFFF8E1) else Color.White
                )
                .border(
                    1.5.dp,
                    if (visual.operator == "-") Color(0xFFFFCC80) else Color(0xFFB3E5FC),
                    RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 4.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            EmojiCluster(
                emoji = visual.rightEmoji,
                count = visual.rightCount,
                fontSizeSp = emojiSizeSp
            )
        }
    }
}

@Composable
private fun EmojiCluster(
    emoji: String,
    count: Int,
    fontSizeSp: Float
) {
    val perRow = when {
        count <= 2 -> count.coerceAtLeast(1)
        count <= 4 -> 2
        count <= 9 -> 3
        else -> 4
    }
    val rowSizes = buildList {
        var remaining = count
        while (remaining > 0) {
            val take = minOf(remaining, perRow)
            add(take)
            remaining -= take
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        for (rowCount in rowSizes) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(rowCount) {
                    Text(
                        text = emoji,
                        fontSize = fontSizeSp.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ComparisonGroupsVisual(groups: List<ComparisonGroup>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (group in groups) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(12.dp))
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val emojiSize = if (group.count <= 4) 16.sp else 12.5.sp
                val perRow = if (group.count <= 4) 2 else 3
                val rows = buildList {
                    var rem = group.count
                    while (rem > 0) {
                        val take = minOf(rem, perRow)
                        add(take)
                        rem -= take
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    for (r in rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(1.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(r) {
                                Text(text = group.emoji, fontSize = emojiSize)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternSequenceVisual(items: List<String>) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val totalTiles = items.size + 1
        val spacing = 3.dp
        val tileSize = ((maxWidth - spacing * (totalTiles - 1)) / totalTiles).coerceIn(26.dp, 36.dp)
        val emojiFontSp = (tileSize.value * 0.58f).sp

        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (item in items) {
                Box(
                    modifier = Modifier
                        .size(tileSize)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item,
                        fontSize = emojiFontSp
                    )
                }
            }
            // Mystery next item tile
            Box(
                modifier = Modifier
                    .size(tileSize)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFF8E1))
                    .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "?",
                    color = Color(0xFFE65100),
                    fontSize = emojiFontSp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
