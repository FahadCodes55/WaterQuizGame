package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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

private val DataNavy = Color(0xFF003366)
private val DataBlue = Color(0xFF0277BD)
private val DataCoral = Color(0xFFFF7043)
private val DataGold = Color(0xFFFFB300)

@Composable
fun TimetableVisual(
    visual: QuestionVisual.TimetableVisual,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFF90CAF9), RoundedCornerShape(10.dp))
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = visual.title,
            color = DataNavy,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFFE1F5FE))
                .padding(vertical = 2.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            visual.colHeaders.forEach { h ->
                Text(
                    text = h,
                    color = DataNavy,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }
        visual.rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                row.forEach { cell ->
                    Text(
                        text = cell,
                        color = DataNavy,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun LineGraphVisual(
    visual: QuestionVisual.LineGraphVisual,
    modifier: Modifier = Modifier
) {
    val pts = visual.points
    val step = visual.scaleStep.coerceAtLeast(1)
    val maxVal = (pts.maxOfOrNull { it.second } ?: (step * 4)).coerceAtLeast(step * 2)
    val yMax = (((maxVal + step - 1) / step) * step).coerceAtLeast(step * 4)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(90.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        val leftX = 24.dp.toPx()
        val rightX = size.width - 10.dp.toPx()
        val topY = 6.dp.toPx()
        val botY = size.height - 16.dp.toPx()
        val chartH = botY - topY
        val chartW = rightX - leftX

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = DataNavy.toArgb()
            textAlign = Paint.Align.RIGHT
            textSize = 9.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        val totalSteps = (yMax / step).coerceAtLeast(1)
        val every = if (totalSteps > 5) 2 else 1
        for (i in 0..totalSteps) {
            val v = i * step
            val y = botY - (v.toFloat() / yMax) * chartH
            drawLine(DataNavy.copy(alpha = 0.20f), Offset(leftX, y), Offset(rightX, y), 1.dp.toPx())
            if (i % every == 0 || i == totalSteps) {
                drawContext.canvas.nativeCanvas.drawText("$v", leftX - 4.dp.toPx(), y + 3.dp.toPx(), labelPaint)
            }
        }
        drawLine(DataNavy, Offset(leftX, topY), Offset(leftX, botY), 1.6.dp.toPx())
        drawLine(DataNavy, Offset(leftX, botY), Offset(rightX, botY), 1.6.dp.toPx())

        if (pts.isNotEmpty()) {
            val xLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = DataNavy.toArgb()
                textAlign = Paint.Align.CENTER
                textSize = 9.sp.toPx()
                typeface = Typeface.DEFAULT_BOLD
            }
            val n = pts.size
            val offsets = pts.mapIndexed { idx, (lbl, v) ->
                val x = if (n == 1) (leftX + rightX) / 2f else leftX + 8.dp.toPx() + (idx.toFloat() / (n - 1)) * (chartW - 16.dp.toPx())
                val y = botY - (v.toFloat() / yMax) * chartH
                drawContext.canvas.nativeCanvas.drawText(lbl, x, size.height - 3.dp.toPx(), xLabelPaint)
                Offset(x, y)
            }
            val linePath = Path().apply {
                offsets.forEachIndexed { idx, p ->
                    if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
            }
            drawPath(linePath, DataBlue, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            offsets.forEach { p ->
                drawCircle(DataCoral, 4.dp.toPx(), p)
                drawCircle(DataNavy, 4.dp.toPx(), p, style = Stroke(1.2.dp.toPx()))
            }
        }
    }
}

@Composable
fun DotPlotVisual(
    visual: QuestionVisual.DotPlotVisual,
    modifier: Modifier = Modifier
) {
    val items = visual.counts
    val maxDots = (items.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(86.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        val leftX = 18.dp.toPx()
        val rightX = size.width - 18.dp.toPx()
        val lineY = size.height - 16.dp.toPx()
        drawLine(DataNavy, Offset(leftX, lineY), Offset(rightX, lineY), 2.dp.toPx(), cap = StrokeCap.Round)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = DataNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 10.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        val n = items.size.coerceAtLeast(1)
        val dotR = ((lineY - 8.dp.toPx()) / (maxDots * 2.2f)).coerceIn(3.5.dp.toPx(), 6.5.dp.toPx())
        items.forEachIndexed { idx, (numVal, count) ->
            val x = if (n == 1) (leftX + rightX) / 2f else leftX + (idx.toFloat() / (n - 1)) * (rightX - leftX)
            drawLine(DataNavy, Offset(x, lineY - 3.dp.toPx()), Offset(x, lineY + 3.dp.toPx()), 1.5.dp.toPx())
            drawContext.canvas.nativeCanvas.drawText("$numVal", x, size.height - 2.dp.toPx(), paint)
            for (d in 0 until count) {
                val dy = lineY - dotR - 4.dp.toPx() - d * (dotR * 2.2f)
                drawCircle(DataBlue, dotR, Offset(x, dy))
                drawCircle(DataNavy, dotR, Offset(x, dy), style = Stroke(1.dp.toPx()))
            }
        }
    }
}

@Composable
fun PieChartVisual(
    visual: QuestionVisual.PieChartVisual,
    modifier: Modifier = Modifier
) {
    val total = visual.slices.sumOf { it.second }.coerceAtLeast(1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Canvas(modifier = Modifier.size(76.dp)) {
            val d = size.minDimension - 4.dp.toPx()
            val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
            var start = -90f
            visual.slices.forEach { (_, value, colorHex) ->
                val sweep = (value.toFloat() / total.toFloat()) * 360f
                drawArc(Color(colorHex), start, sweep, true, tl, Size(d, d))
                drawArc(DataNavy, start, sweep, true, tl, Size(d, d), style = Stroke(1.6.dp.toPx(), join = StrokeJoin.Round))
                start += sweep
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            visual.slices.forEach { (label, _, colorHex) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Canvas(modifier = Modifier.size(10.dp)) {
                        drawRect(Color(colorHex))
                        drawRect(DataNavy, style = Stroke(1.dp.toPx()))
                    }
                    Text(
                        text = label,
                        color = DataNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ProbabilityBagVisual(
    visual: QuestionVisual.ProbabilityBagVisual,
    modifier: Modifier = Modifier
) {
    val tokens = buildList {
        visual.items.forEach { (name, count, colorHex) ->
            repeat(count.coerceAtLeast(0)) { add(name to Color(colorHex)) }
        }
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFF90CAF9), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        ) {
            val count = tokens.size.coerceAtLeast(1)
            val cols = minOf(count, 6)
            val rows = ((count + cols - 1) / cols).coerceAtLeast(1)
            val r = minOf((size.width / cols) * 0.34f, (size.height / rows) * 0.36f).coerceIn(5.dp.toPx(), 9.dp.toPx())
            val gapX = r * 2.5f
            val gapY = r * 2.3f
            val startX = (size.width - (cols - 1) * gapX) / 2f
            val startY = (size.height - (rows - 1) * gapY) / 2f
            tokens.forEachIndexed { idx, (_, color) ->
                val c = idx % cols
                val row = idx / cols
                val center = Offset(startX + c * gapX, startY + row * gapY)
                drawCircle(color, r, center)
                drawCircle(DataNavy, r, center, style = Stroke(1.3.dp.toPx()))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            visual.items.forEach { (name, count, _) ->
                Text(
                    text = "$count $name",
                    color = DataNavy,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun SpinnerVisual(
    visual: QuestionVisual.SpinnerVisual,
    modifier: Modifier = Modifier
) {
    val total = visual.sectors.sumOf { it.second }.coerceAtLeast(1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFF90CAF9), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Canvas(modifier = Modifier.size(80.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.44f
            val tl = Offset(cx - r, cy - r)
            var start = -90f
            visual.sectors.forEach { (_, weight, colorHex) ->
                val sweep = (weight.toFloat() / total.toFloat()) * 360f
                drawArc(Color(colorHex), start, sweep, true, tl, Size(r * 2f, r * 2f))
                drawArc(DataNavy, start, sweep, true, tl, Size(r * 2f, r * 2f), style = Stroke(1.5.dp.toPx()))
                start += sweep
            }
            // Center pin + pointer arrow
            drawLine(DataNavy, Offset(cx, cy), Offset(cx + r * 0.56f, cy - r * 0.30f), 3.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(DataCoral, 4.dp.toPx(), Offset(cx, cy))
            drawCircle(DataNavy, 4.dp.toPx(), Offset(cx, cy), style = Stroke(1.2.dp.toPx()))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            visual.sectors.forEach { (lbl, weight, colorHex) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Canvas(modifier = Modifier.size(10.dp)) {
                        drawCircle(Color(colorHex))
                        drawCircle(DataNavy, style = Stroke(1.dp.toPx()))
                    }
                    Text(
                        text = "$lbl ($weight)",
                        color = DataNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FourQuadrantGridVisual(
    visual: QuestionVisual.FourQuadrantGridVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 160.dp, height = 108.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFF90CAF9), RoundedCornerShape(10.dp))
            .padding(4.dp)
    ) {
        val m = visual.maxCoord.coerceIn(3, 5)
        val cell = minOf(size.width, size.height) / (m * 2f + 1.4f)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val halfSpan = cell * m

        // Grid lines
        for (i in -m..m) {
            val gx = cx + i * cell
            val gy = cy - i * cell
            val isAxis = i == 0
            drawLine(
                color = if (isAxis) DataNavy else DataBlue.copy(alpha = 0.25f),
                start = Offset(gx, cy - halfSpan),
                end = Offset(gx, cy + halfSpan),
                strokeWidth = if (isAxis) 1.9.dp.toPx() else 0.9.dp.toPx()
            )
            drawLine(
                color = if (isAxis) DataNavy else DataBlue.copy(alpha = 0.25f),
                start = Offset(cx - halfSpan, gy),
                end = Offset(cx + halfSpan, gy),
                strokeWidth = if (isAxis) 1.9.dp.toPx() else 0.9.dp.toPx()
            )
        }

        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = DataNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 7.5.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        // Axis end labels so all 4 quadrants are unmistakable
        drawContext.canvas.nativeCanvas.drawText("-$m", cx - halfSpan, cy + 8.dp.toPx(), numPaint)
        drawContext.canvas.nativeCanvas.drawText("$m", cx + halfSpan, cy + 8.dp.toPx(), numPaint)
        drawContext.canvas.nativeCanvas.drawText("$m", cx - 6.dp.toPx(), cy - halfSpan + 3.dp.toPx(), numPaint)
        drawContext.canvas.nativeCanvas.drawText("-$m", cx - 7.dp.toPx(), cy + halfSpan + 3.dp.toPx(), numPaint)

        // Optional mirror line highlight
        when (visual.mirrorAxis) {
            "x" -> drawLine(
                color = DataCoral,
                start = Offset(cx - halfSpan - 4.dp.toPx(), cy),
                end = Offset(cx + halfSpan + 4.dp.toPx(), cy),
                strokeWidth = 2.4.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
            )
            "y" -> drawLine(
                color = DataCoral,
                start = Offset(cx, cy - halfSpan - 4.dp.toPx()),
                end = Offset(cx, cy + halfSpan + 4.dp.toPx()),
                strokeWidth = 2.4.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
            )
        }

        // Optional polygon
        if (visual.polygon.size >= 3) {
            val polyPath = Path().apply {
                visual.polygon.forEachIndexed { idx, (px, py) ->
                    val sx = cx + px * cell
                    val sy = cy - py * cell
                    if (idx == 0) moveTo(sx, sy) else lineTo(sx, sy)
                }
                close()
            }
            drawPath(polyPath, Color(0xFF29B6F6).copy(alpha = 0.45f))
            drawPath(polyPath, DataBlue, style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round))
        }

        // Rotation direction arc if specified
        visual.rotateCenter?.let { (rx, ry) ->
            val rcx = cx + rx * cell
            val rcy = cy - ry * cell
            drawCircle(DataGold, 3.6.dp.toPx(), Offset(rcx, rcy))
            val arcR = 11.dp.toPx()
            val sweep = if (visual.rotateDir == "ccw") -210f else 210f
            drawArc(
                color = DataGold,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(rcx - arcR, rcy - arcR),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Marked points
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = DataCoral.toArgb()
            textAlign = Paint.Align.LEFT
            textSize = 9.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        visual.points.forEach { (label, px, py) ->
            val sx = cx + px * cell
            val sy = cy - py * cell
            drawCircle(DataCoral, 4.dp.toPx(), Offset(sx, sy))
            drawCircle(DataNavy, 4.dp.toPx(), Offset(sx, sy), style = Stroke(1.2.dp.toPx()))
            if (label.isNotBlank()) {
                drawContext.canvas.nativeCanvas.drawText(label, sx + 5.dp.toPx(), sy - 4.dp.toPx(), lblPaint)
            }
        }
    }
}
