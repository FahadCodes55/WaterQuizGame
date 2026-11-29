package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuestionVisual
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ChartNavy = Color(0xFF003366)
private val ChartBlue = Color(0xFF0277BD)
private val ChartCoral = Color(0xFFFF7043)
private val ChartGold = Color(0xFFFFB300)
private val ChartTeal = Color(0xFF26A69A)

@Composable
fun PlaceValueChartVisual(
    visual: QuestionVisual.PlaceValueChart,
    modifier: Modifier = Modifier
) {
    val cols = listOf(
        Triple("Th", visual.thousands, Color(0xFFAB47BC)),
        Triple("H", visual.hundreds, Color(0xFF0288D1)),
        Triple("T", visual.tens, Color(0xFF26A69A)),
        Triple("U", visual.ones, Color(0xFFFF7043))
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFF90CAF9), RoundedCornerShape(10.dp)),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        cols.forEachIndexed { idx, (header, count, dotColor) ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 3.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(dotColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = header,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    val safeCount = count.coerceIn(0, 9)
                    val dotR = 4.2.dp.toPx()
                    val gapX = 11.dp.toPx()
                    val gapY = 10.dp.toPx()
                    val colsInCell = if (safeCount <= 3) safeCount.coerceAtLeast(1) else 3
                    val startX = (size.width - (colsInCell - 1) * gapX) / 2f
                    val startY = 8.dp.toPx()
                    for (i in 0 until safeCount) {
                        val r = i / 3
                        val c = i % 3
                        val cx = startX + c * gapX
                        val cy = startY + r * gapY
                        drawCircle(color = dotColor, radius = dotR, center = Offset(cx, cy))
                        drawCircle(
                            color = ChartNavy,
                            radius = dotR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            }
            if (idx < cols.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(78.dp)
                        .background(Color(0xFFB3E5FC))
                )
            }
        }
    }
}

@Composable
fun ScaleDialVisual(
    visual: QuestionVisual.ScaleDial,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 132.dp, height = 104.dp)
            .padding(2.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height * 0.54f
        val radius = minOf(size.width, size.height) * 0.44f

        drawCircle(color = Color.White, radius = radius, center = Offset(cx, cy))
        drawCircle(color = ChartNavy, radius = radius, center = Offset(cx, cy), style = Stroke(width = 2.8.dp.toPx()))

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ChartNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 9.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ChartBlue.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 11.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }

        val maxVal = visual.maxVal.coerceAtLeast(1)
        val step = visual.majorStep.coerceAtLeast(1)
        val totalMajor = (maxVal / step).coerceAtLeast(2)
        val sweepTotal = 270f
        val startAngleDeg = -225f // 0 at bottom-left, sweeping clockwise to bottom-right (45 deg)

        for (i in 0..totalMajor * 2) {
            val fraction = i.toFloat() / (totalMajor * 2f)
            val deg = startAngleDeg + fraction * sweepTotal
            val rad = deg * (PI / 180.0)
            val isMajor = i % 2 == 0
            val outer = radius - 3.dp.toPx()
            val inner = outer - if (isMajor) 7.dp.toPx() else 4.dp.toPx()
            drawLine(
                color = if (isMajor) ChartNavy else ChartBlue,
                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                strokeWidth = if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            if (isMajor && i < totalMajor * 2) {
                val valNum = (i / 2) * step
                val labelR = radius - 14.5.dp.toPx()
                val lx = cx + (labelR * cos(rad)).toFloat()
                val ly = cy + (labelR * sin(rad)).toFloat() + 3.dp.toPx()
                drawContext.canvas.nativeCanvas.drawText(valNum.toString(), lx, ly, labelPaint)
            }
        }

        // Unit label in bottom gap of dial
        drawContext.canvas.nativeCanvas.drawText(
            visual.unit,
            cx,
            cy + radius * 0.62f,
            unitPaint
        )

        // Needle pointing to exact mass value
        val valRatio = (visual.value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
        val needleDeg = startAngleDeg + valRatio * sweepTotal
        val needleRad = needleDeg * (PI / 180.0)
        val needleLen = radius * 0.72f
        drawLine(
            color = ChartCoral,
            start = Offset(cx, cy),
            end = Offset(cx + (needleLen * cos(needleRad)).toFloat(), cy + (needleLen * sin(needleRad)).toFloat()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = ChartNavy, radius = 4.dp.toPx(), center = Offset(cx, cy))
    }
}

@Composable
fun PictogramVisual(
    visual: QuestionVisual.Pictogram,
    modifier: Modifier = Modifier
) {
    val scale = visual.scalePerSymbol.coerceAtLeast(1)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Key banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFE1F5FE))
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Key: ",
                color = ChartNavy,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black
            )
            PictogramSymbolsCanvas(
                units = 1f,
                symbolType = visual.symbolType,
                modifier = Modifier.size(width = 16.dp, height = 14.dp)
            )
            Text(
                text = " = $scale",
                color = ChartNavy,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black
            )
        }

        for ((label, value) in visual.items) {
            val symbolCount = value.toFloat() / scale.toFloat()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    color = ChartNavy,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(80.dp),
                    maxLines = 1
                )
                PictogramSymbolsCanvas(
                    units = symbolCount,
                    symbolType = visual.symbolType,
                    modifier = Modifier
                        .weight(1f)
                        .height(17.dp)
                )
            }
        }
    }
}

@Composable
private fun PictogramSymbolsCanvas(
    units: Float,
    symbolType: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val diameter = (size.height - 2.dp.toPx()).coerceIn(9.dp.toPx(), 15.dp.toPx())
        val radius = diameter / 2f
        val gap = 3.5.dp.toPx()
        val cy = size.height / 2f

        val fullCount = units.toInt()
        val remainder = units - fullCount
        val fillColor = when (symbolType) {
            "coin" -> ChartGold
            "shell" -> ChartCoral
            else -> Color(0xFF4FC3F7)
        }

        var x = radius + 2.dp.toPx()
        for (i in 0 until fullCount) {
            if (x + radius > size.width) break
            drawCircle(color = fillColor, radius = radius, center = Offset(x, cy))
            drawCircle(
                color = ChartNavy,
                radius = radius,
                center = Offset(x, cy),
                style = Stroke(width = 1.2.dp.toPx())
            )
            x += diameter + gap
        }
        if (remainder >= 0.25f && x + radius <= size.width) {
            // Half symbol cleanly clipped vertically for odd values (scale = 2)
            val leftEdge = x - radius
            clipRect(left = leftEdge - 1f, top = cy - radius - 1f, right = x, bottom = cy + radius + 1f) {
                drawCircle(color = fillColor, radius = radius, center = Offset(x, cy))
                drawCircle(
                    color = ChartNavy,
                    radius = radius,
                    center = Offset(x, cy),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
            drawLine(
                color = ChartNavy,
                start = Offset(x, cy - radius),
                end = Offset(x, cy + radius),
                strokeWidth = 1.2.dp.toPx()
            )
        }
    }
}

@Composable
fun CarrollDiagramVisual(
    visual: QuestionVisual.CarrollDiagram,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFF90CAF9), RoundedCornerShape(10.dp))
            .padding(4.dp)
    ) {
        // Column headers row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(66.dp))
            Text(
                text = visual.colHeaders.first,
                color = ChartNavy,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            Text(
                text = visual.colHeaders.second,
                color = ChartNavy,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        val rowLabels = listOf(visual.rowHeaders.first, visual.rowHeaders.second)
        for (r in 0..1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 1.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rowLabels[r],
                    color = ChartNavy,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .width(66.dp)
                        .padding(end = 5.dp),
                    maxLines = 1
                )

                for (c in 0..1) {
                    val items = visual.cells.getOrNull(r)?.getOrNull(c).orEmpty()
                    val isHighlighted = (r == visual.highlightRow && c == visual.highlightCol)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isHighlighted) Color(0xFFFFF8E1) else Color(0xFFF3FAFF))
                            .border(
                                width = if (isHighlighted) 2.dp else 1.dp,
                                color = if (isHighlighted) ChartGold else Color(0xFFB3E5FC),
                                shape = RoundedCornerShape(6.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CarrollCellShapesCanvas(
                            shapes = items,
                            modifier = Modifier.fillMaxWidth().height(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CarrollCellShapesCanvas(
    shapes: List<Pair<String, String>>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count = shapes.size.coerceAtLeast(1)
        val slotW = size.width / count
        val r = minOf(slotW * 0.34f, size.height * 0.34f).coerceIn(4.dp.toPx(), 8.dp.toPx())
        val cy = size.height / 2f

        shapes.forEachIndexed { idx, (shapeId, colorName) ->
            val cx = slotW * idx + slotW / 2f
            val fill = when (colorName.lowercase()) {
                "gold" -> ChartGold
                "coral" -> ChartCoral
                else -> Color(0xFF29B6F6)
            }
            when (shapeId.lowercase()) {
                "square" -> {
                    val tl = Offset(cx - r, cy - r)
                    drawRect(color = fill, topLeft = tl, size = Size(r * 2f, r * 2f))
                    drawRect(color = ChartNavy, topLeft = tl, size = Size(r * 2f, r * 2f), style = Stroke(1.3.dp.toPx()))
                }
                "triangle" -> {
                    val path = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy + r)
                        lineTo(cx - r, cy + r)
                        close()
                    }
                    drawPath(path, color = fill)
                    drawPath(path, color = ChartNavy, style = Stroke(1.3.dp.toPx(), join = StrokeJoin.Round))
                }
                else -> {
                    drawCircle(color = fill, radius = r, center = Offset(cx, cy))
                    drawCircle(color = ChartNavy, radius = r, center = Offset(cx, cy), style = Stroke(1.3.dp.toPx()))
                }
            }
        }
    }
}

@Composable
fun AngleOrderVisual(
    visual: QuestionVisual.AngleOrder,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        visual.labeledAngles.forEach { (label, degrees) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Canvas(modifier = Modifier.size(width = 70.dp, height = 56.dp)) {
                    val deg = degrees.coerceIn(15, 165)
                    val vx = if (deg > 90) size.width * 0.56f else size.width * 0.28f
                    val vy = size.height * 0.80f
                    val rayLen = minOf(size.width * 0.44f, size.height * 0.65f)
                    val rad = deg * (PI / 180.0)
                    val end1 = Offset(vx + rayLen, vy)
                    val end2 = Offset(vx + (rayLen * cos(-rad)).toFloat(), vy + (rayLen * sin(-rad)).toFloat())
                    val arcR = 13.dp.toPx()

                    drawArc(
                        color = ChartGold.copy(alpha = 0.45f),
                        startAngle = 0f,
                        sweepAngle = -deg.toFloat(),
                        useCenter = true,
                        topLeft = Offset(vx - arcR, vy - arcR),
                        size = Size(arcR * 2f, arcR * 2f)
                    )
                    drawArc(
                        color = ChartCoral,
                        startAngle = 0f,
                        sweepAngle = -deg.toFloat(),
                        useCenter = false,
                        topLeft = Offset(vx - arcR, vy - arcR),
                        size = Size(arcR * 2f, arcR * 2f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawLine(ChartNavy, Offset(vx, vy), end1, strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(ChartNavy, Offset(vx, vy), end2, strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(color = ChartCoral, radius = 2.8.dp.toPx(), center = Offset(vx, vy))
                }
                Text(
                    text = label,
                    color = ChartNavy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun StraightLineAngleVisual(
    visual: QuestionVisual.StraightLineAngle,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp)
            .padding(horizontal = 8.dp)
    ) {
        val deg = visual.knownDeg.coerceIn(25, 155)
        val vx = size.width * 0.50f
        val vy = size.height * 0.78f
        val rayLen = minOf(size.width * 0.40f, size.height * 0.68f)

        // Horizontal straight line
        drawLine(ChartNavy, Offset(vx - rayLen, vy), Offset(vx + rayLen, vy), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)

        // Split ray at deg from right side
        val rad = deg * (PI / 180.0)
        val endRay = Offset(vx + (rayLen * cos(-rad)).toFloat(), vy + (rayLen * sin(-rad)).toFloat())

        val arcR = 22.dp.toPx()
        // Known right arc
        drawArc(
            color = ChartTeal.copy(alpha = 0.35f),
            startAngle = 0f,
            sweepAngle = -deg.toFloat(),
            useCenter = true,
            topLeft = Offset(vx - arcR, vy - arcR),
            size = Size(arcR * 2f, arcR * 2f)
        )
        // Unknown left arc
        drawArc(
            color = ChartCoral.copy(alpha = 0.35f),
            startAngle = -deg.toFloat(),
            sweepAngle = -(180 - deg).toFloat(),
            useCenter = true,
            topLeft = Offset(vx - arcR, vy - arcR),
            size = Size(arcR * 2f, arcR * 2f)
        )

        drawLine(ChartNavy, Offset(vx, vy), endRay, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color = ChartCoral, radius = 3.5.dp.toPx(), center = Offset(vx, vy))

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ChartNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 11.5.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        val knownMidRad = (deg / 2.0) * (PI / 180.0)
        val unkMidRad = (deg + (180 - deg) / 2.0) * (PI / 180.0)
        val lblR = 36.dp.toPx()

        drawContext.canvas.nativeCanvas.drawText(
            "${deg}°",
            vx + (lblR * cos(-knownMidRad)).toFloat(),
            vy + (lblR * sin(-knownMidRad)).toFloat(),
            labelPaint
        )
        labelPaint.color = ChartCoral.toArgb()
        drawContext.canvas.nativeCanvas.drawText(
            "?",
            vx + (lblR * cos(-unkMidRad)).toFloat(),
            vy + (lblR * sin(-unkMidRad)).toFloat(),
            labelPaint
        )
    }
}

@Composable
fun TriangleAngleVisual(
    visual: QuestionVisual.TriangleAngle,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(86.dp)
            .padding(horizontal = 8.dp)
    ) {
        val leftX = size.width * 0.20f
        val rightX = size.width * 0.80f
        val baseY = size.height * 0.82f
        val topX = size.width * 0.48f
        val topY = size.height * 0.16f

        val triPath = Path().apply {
            moveTo(topX, topY)
            lineTo(rightX, baseY)
            lineTo(leftX, baseY)
            close()
        }
        drawPath(triPath, color = Color(0xFFE1F5FE))
        drawPath(triPath, color = ChartNavy, style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round))

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ChartNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 11.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        drawContext.canvas.nativeCanvas.drawText("${visual.angleA}°", leftX + 24.dp.toPx(), baseY - 7.dp.toPx(), labelPaint)
        drawContext.canvas.nativeCanvas.drawText("${visual.angleB}°", rightX - 24.dp.toPx(), baseY - 7.dp.toPx(), labelPaint)
        labelPaint.color = ChartCoral.toArgb()
        drawContext.canvas.nativeCanvas.drawText("?", topX, topY + 23.dp.toPx(), labelPaint)
    }
}

@Composable
fun ClockTurnVisual(
    visual: QuestionVisual.ClockTurn,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(94.dp)
            .padding(2.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = (size.minDimension / 2f) - 3.dp.toPx()

        drawCircle(color = Color.White, radius = radius, center = Offset(cx, cy))
        drawCircle(color = ChartNavy, radius = radius, center = Offset(cx, cy), style = Stroke(width = 2.8.dp.toPx()))

        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ChartNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 9.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        for (h in 1..12) {
            val angle = ((h * 30f) - 90f) * (PI / 180.0)
            if (h % 3 == 0) {
                val numR = radius - 11.dp.toPx()
                drawContext.canvas.nativeCanvas.drawText(
                    h.toString(),
                    cx + (numR * cos(angle)).toFloat(),
                    cy + (numR * sin(angle)).toFloat() + 3.dp.toPx(),
                    numPaint
                )
            }
        }

        // Curved direction arc showing clockwise vs anticlockwise turn
        val startAngleDeg = (visual.startHour * 30f) - 90f
        val rawDeltaHours = if (visual.clockwise) {
            ((visual.endHour - visual.startHour + 12) % 12).let { if (it == 0) 12 else it }
        } else {
            -((visual.startHour - visual.endHour + 12) % 12).let { if (it == 0) 12 else it }
        }
        val sweepDeg = rawDeltaHours * 30f
        val arcR = radius * 0.45f

        drawArc(
            color = ChartGold,
            startAngle = startAngleDeg,
            sweepAngle = sweepDeg,
            useCenter = false,
            topLeft = Offset(cx - arcR, cy - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Start hand (dashed/lighter blue) & End hand (coral)
        val sRad = startAngleDeg * (PI / 180.0)
        val eRad = (startAngleDeg + sweepDeg) * (PI / 180.0)
        val handLen = radius * 0.62f

        drawLine(
            color = ChartBlue.copy(alpha = 0.55f),
            start = Offset(cx, cy),
            end = Offset(cx + (handLen * cos(sRad)).toFloat(), cy + (handLen * sin(sRad)).toFloat()),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = ChartCoral,
            start = Offset(cx, cy),
            end = Offset(cx + (handLen * cos(eRad)).toFloat(), cy + (handLen * sin(eRad)).toFloat()),
            strokeWidth = 3.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = ChartNavy, radius = 3.5.dp.toPx(), center = Offset(cx, cy))
    }
}

@Composable
fun GridPositionVisual(
    visual: QuestionVisual.GridPosition,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 148.dp, height = 104.dp)
            .padding(2.dp)
    ) {
        val cols = visual.cols.size.coerceIn(3, 6)
        val rows = visual.rows.coerceIn(3, 6)
        val padLeft = 18.dp.toPx()
        val padBottom = 16.dp.toPx()
        val gridW = size.width - padLeft - 6.dp.toPx()
        val gridH = size.height - padBottom - 4.dp.toPx()
        val cell = minOf(gridW / cols, gridH / rows)
        val totalW = cell * cols
        val totalH = cell * rows
        val startX = padLeft + (gridW - totalW) / 2f
        val startY = 3.dp.toPx()

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ChartNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 9.5.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }

        // Draw grid cells (rows 1..N from bottom up)
        for (r in 0 until rows) {
            val rowNum = rows - r // top screen row is row N, bottom row is row 1
            for (c in 0 until cols) {
                val x = startX + c * cell
                val y = startY + r * cell
                val isMarked = (c == visual.markerCol && rowNum == visual.markerRow)
                drawRect(
                    color = if (isMarked) Color(0xFFFFF8E1) else Color.White,
                    topLeft = Offset(x, y),
                    size = Size(cell, cell)
                )
                drawRect(
                    color = ChartBlue.copy(alpha = 0.55f),
                    topLeft = Offset(x, y),
                    size = Size(cell, cell),
                    style = Stroke(width = 1.1.dp.toPx())
                )
                if (isMarked) {
                    val cx = x + cell / 2f
                    val cy = y + cell / 2f
                    val dotR = cell * 0.30f
                    drawCircle(color = ChartCoral, radius = dotR, center = Offset(cx, cy))
                    drawCircle(color = Color.White, radius = dotR * 0.35f, center = Offset(cx - dotR * 0.25f, cy - dotR * 0.25f))
                }
            }
            // Row number label on left
            drawContext.canvas.nativeCanvas.drawText(
                rowNum.toString(),
                startX - 9.dp.toPx(),
                startY + r * cell + cell * 0.68f,
                labelPaint
            )
        }
        // Column letters across bottom
        for (c in 0 until cols) {
            drawContext.canvas.nativeCanvas.drawText(
                visual.cols[c],
                startX + c * cell + cell / 2f,
                startY + totalH + 12.dp.toPx(),
                labelPaint
            )
        }
    }
}

@Composable
fun CoordinateGridVisual(
    visual: QuestionVisual.CoordinateGrid,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 140.dp, height = 104.dp)
            .padding(2.dp)
    ) {
        val maxC = visual.maxCoord.coerceIn(4, 6)
        val padLeft = 18.dp.toPx()
        val padBottom = 16.dp.toPx()
        val padTop = 6.dp.toPx()
        val gridW = size.width - padLeft - 8.dp.toPx()
        val gridH = size.height - padBottom - padTop
        val cell = minOf(gridW / maxC, gridH / maxC)
        val total = cell * maxC
        val startX = padLeft + (gridW - total) / 2f
        val startY = padTop

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ChartNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 9.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }

        drawRect(Color.White, topLeft = Offset(startX, startY), size = Size(total, total))

        for (i in 0..maxC) {
            val gx = startX + i * cell
            val gy = startY + (maxC - i) * cell
            drawLine(
                color = if (i == 0) ChartNavy else ChartBlue.copy(alpha = 0.28f),
                start = Offset(gx, startY),
                end = Offset(gx, startY + total),
                strokeWidth = if (i == 0) 2.dp.toPx() else 1.dp.toPx()
            )
            drawLine(
                color = if (i == 0) ChartNavy else ChartBlue.copy(alpha = 0.28f),
                start = Offset(startX, gy),
                end = Offset(startX + total, gy),
                strokeWidth = if (i == 0) 2.dp.toPx() else 1.dp.toPx()
            )
            // X label
            drawContext.canvas.nativeCanvas.drawText(
                i.toString(),
                gx,
                startY + total + 11.dp.toPx(),
                labelPaint
            )
            // Y label (skip 0 to avoid collision)
            if (i > 0) {
                drawContext.canvas.nativeCanvas.drawText(
                    i.toString(),
                    startX - 9.dp.toPx(),
                    gy + 3.dp.toPx(),
                    labelPaint
                )
            }
        }

        val px = startX + visual.pointX.coerceIn(0, maxC) * cell
        val py = startY + (maxC - visual.pointY.coerceIn(0, maxC)) * cell
        drawCircle(color = ChartCoral, radius = 5.dp.toPx(), center = Offset(px, py))
        drawCircle(color = ChartNavy, radius = 5.dp.toPx(), center = Offset(px, py), style = Stroke(1.4.dp.toPx()))
        labelPaint.color = ChartCoral.toArgb()
        drawContext.canvas.nativeCanvas.drawText(
            visual.label,
            px + 8.dp.toPx(),
            py - 5.dp.toPx(),
            labelPaint
        )
    }
}

@Composable
fun CompoundLShapeVisual(
    visual: QuestionVisual.CompoundLShape,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(94.dp)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        val tw = visual.totalWidth.coerceAtLeast(4)
        val th = visual.totalHeight.coerceAtLeast(4)
        val cw = visual.cutWidth.coerceIn(1, tw - 2)
        val ch = visual.cutHeight.coerceIn(1, th - 2)

        val availW = size.width * 0.54f
        val availH = size.height * 0.64f
        val cell = minOf(availW / tw, availH / th)
        val shapeW = cell * tw
        val shapeH = cell * th
        val left = (size.width - shapeW) / 2f
        val top = (size.height - shapeH) / 2f + 4.dp.toPx()

        val lPath = Path().apply {
            moveTo(left, top)
            lineTo(left + (tw - cw) * cell, top)
            lineTo(left + (tw - cw) * cell, top + ch * cell)
            lineTo(left + shapeW, top + ch * cell)
            lineTo(left + shapeW, top + shapeH)
            lineTo(left, top + shapeH)
            close()
        }
        drawPath(lPath, color = Color(0xFFB3E5FC))

        // Draw internal unit grid squares inside L-shape
        for (r in 0 until th) {
            for (c in 0 until tw) {
                val insideCutout = r < ch && c >= (tw - cw)
                if (!insideCutout) {
                    drawRect(
                        color = ChartBlue.copy(alpha = 0.35f),
                        topLeft = Offset(left + c * cell, top + r * cell),
                        size = Size(cell, cell),
                        style = Stroke(width = 0.9.dp.toPx())
                    )
                }
            }
        }
        drawPath(lPath, color = ChartNavy, style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round))

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ChartNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 10.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        val u = visual.unit
        // Top width (tw - cw)
        drawContext.canvas.nativeCanvas.drawText("${tw - cw}$u", left + ((tw - cw) * cell) / 2f, top - 4.dp.toPx(), labelPaint)
        // Bottom full width (tw)
        drawContext.canvas.nativeCanvas.drawText("$tw$u", left + shapeW / 2f, top + shapeH + 11.dp.toPx(), labelPaint)
        // Left full height (th)
        labelPaint.textAlign = Paint.Align.RIGHT
        drawContext.canvas.nativeCanvas.drawText("$th$u", left - 5.dp.toPx(), top + shapeH / 2f + 3.dp.toPx(), labelPaint)
        // Right lower height (th - ch)
        labelPaint.textAlign = Paint.Align.LEFT
        drawContext.canvas.nativeCanvas.drawText(
            "${th - ch}$u",
            left + shapeW + 5.dp.toPx(),
            top + ch * cell + ((th - ch) * cell) / 2f + 3.dp.toPx(),
            labelPaint
        )
    }
}
