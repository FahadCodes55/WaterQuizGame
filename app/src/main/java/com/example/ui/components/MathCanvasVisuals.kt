package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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

private val NavyInk = Color(0xFF003366)
private val OceanStroke = Color(0xFF0277BD)
private val CoralFill = Color(0xFFFF7043)
private val GoldFill = Color(0xFFFFB300)
private val TealFill = Color(0xFF26C6DA)

@Composable
fun BaseTenBlocksVisual(
    visual: QuestionVisual.BaseTenBlocks,
    modifier: Modifier = Modifier
) {
    val tens = visual.tens.coerceIn(0, 9)
    val ones = visual.ones.coerceIn(0, 9)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(82.dp)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        val rodWidth = (size.width / 16f).coerceIn(10.dp.toPx(), 16.dp.toPx())
        val rodGap = 4.dp.toPx()
        val rodHeight = (size.height - 6.dp.toPx()).coerceAtLeast(50.dp.toPx())
        val unitSize = (rodHeight / 10f).coerceIn(5.dp.toPx(), 9.dp.toPx())
        val unitGap = 2.5.dp.toPx()

        val onesColumns = if (ones > 5) 2 else if (ones > 0) 1 else 0
        val onesBlockWidth = if (onesColumns > 0) {
            onesColumns * unitSize + (onesColumns - 1) * unitGap
        } else 0f
        val tensBlockWidth = if (tens > 0) {
            tens * rodWidth + (tens - 1) * rodGap
        } else 0f
        val groupGap = if (tens > 0 && ones > 0) 14.dp.toPx() else 0f
        val totalWidth = tensBlockWidth + groupGap + onesBlockWidth
        val startX = ((size.width - totalWidth) / 2f).coerceAtLeast(2.dp.toPx())
        val topY = (size.height - rodHeight) / 2f

        // Draw tens rods (each divided into 10 segments)
        for (t in 0 until tens) {
            val rx = startX + t * (rodWidth + rodGap)
            drawRoundRect(
                color = Color(0xFF29B6F6),
                topLeft = Offset(rx, topY),
                size = Size(rodWidth, rodHeight),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawRoundRect(
                color = NavyInk,
                topLeft = Offset(rx, topY),
                size = Size(rodWidth, rodHeight),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                style = Stroke(width = 1.4.dp.toPx())
            )
            val segH = rodHeight / 10f
            for (s in 1 until 10) {
                val ly = topY + s * segH
                drawLine(
                    color = NavyInk.copy(alpha = 0.55f),
                    start = Offset(rx, ly),
                    end = Offset(rx + rodWidth, ly),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        // Draw ones unit cubes stacked bottom-up
        if (ones > 0) {
            val onesStartX = startX + tensBlockWidth + groupGap
            val bottomY = topY + rodHeight
            for (i in 0 until ones) {
                val col = i / 5
                val rowFromBottom = i % 5
                val ux = onesStartX + col * (unitSize + unitGap)
                val uy = bottomY - (rowFromBottom + 1) * unitSize - rowFromBottom * unitGap
                drawRoundRect(
                    color = Color(0xFFFF8A65),
                    topLeft = Offset(ux, uy),
                    size = Size(unitSize, unitSize),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                )
                drawRoundRect(
                    color = NavyInk,
                    topLeft = Offset(ux, uy),
                    size = Size(unitSize, unitSize),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun OrdinalRowVisual(
    visual: QuestionVisual.OrdinalRow,
    modifier: Modifier = Modifier
) {
    val emojis = visual.emojis
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        val count = emojis.size.coerceAtLeast(1)
        val spacing = 2.dp
        val tileSize = ((maxWidth - spacing * (count - 1)) / count).coerceIn(20.dp, 34.dp)
        val emojiFontSp = (tileSize.value * 0.62f).coerceIn(13f, 22f).sp

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "1st →",
                    color = OceanStroke,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                emojis.forEachIndexed { idx, emoji ->
                    Box(
                        modifier = Modifier
                            .size(tileSize)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .border(
                                width = if (idx == 0) 1.8.dp else 1.dp,
                                color = if (idx == 0) GoldFill else Color(0xFFB3E5FC),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emoji,
                            fontSize = emojiFontSp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NumberLineVisual(
    visual: QuestionVisual.NumberLine,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(78.dp)
            .padding(horizontal = 6.dp)
    ) {
        val min = visual.min
        val max = visual.max.coerceAtLeast(min + 1)
        val step = visual.step.coerceAtLeast(1)
        val padX = 16.dp.toPx()
        val lineY = size.height * 0.60f
        val lineStart = padX
        val lineEnd = size.width - padX
        val span = (max - min).toFloat()

        // Main horizontal axis line
        drawLine(
            color = NavyInk,
            start = Offset(lineStart, lineY),
            end = Offset(lineEnd, lineY),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NavyInk.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 10.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.White.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 12.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }

        // Ticks & labels
        var v = min
        var tickIdx = 0
        val totalTicks = ((max - min) / step) + 1
        while (v <= max) {
            val ratio = (v - min) / span
            val tx = lineStart + ratio * (lineEnd - lineStart)
            val isZeroOrEnds = v == 0 || v == min || v == max
            val tickHalf = if (isZeroOrEnds) 7.dp.toPx() else 5.dp.toPx()

            drawLine(
                color = NavyInk,
                start = Offset(tx, lineY - tickHalf),
                end = Offset(tx, lineY + tickHalf),
                strokeWidth = if (isZeroOrEnds) 2.2.dp.toPx() else 1.5.dp.toPx()
            )

            // If many ticks (> 9), label every second tick plus zero/ends so labels never collide
            val showLabel = totalTicks <= 11 || tickIdx % 2 == 0 || isZeroOrEnds
            if (showLabel) {
                drawContext.canvas.nativeCanvas.drawText(
                    v.toString(),
                    tx,
                    lineY + 18.dp.toPx(),
                    labelPaint
                )
            }
            v += step
            tickIdx++
        }

        // Optional subtraction/difference jump arc (e.g. counting back or difference 76 -> 81)
        val jFrom = visual.jumpFrom
        val jTo = visual.jumpTo
        if (jFrom != null && jTo != null && jFrom != jTo) {
            val fromX = lineStart + ((jFrom - min) / span).coerceIn(0f, 1f) * (lineEnd - lineStart)
            val toX = lineStart + ((jTo - min) / span).coerceIn(0f, 1f) * (lineEnd - lineStart)
            val arcLeft = minOf(fromX, toX)
            val arcRight = maxOf(fromX, toX)
            val arcH = 26.dp.toPx()
            val arcPath = Path().apply {
                moveTo(fromX, lineY)
                quadraticTo((arcLeft + arcRight) / 2f, lineY - arcH, toX, lineY)
            }
            drawPath(
                path = arcPath,
                color = CoralFill,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(color = OceanStroke, radius = 4.8.dp.toPx(), center = Offset(fromX, lineY))
            drawCircle(color = CoralFill, radius = 4.8.dp.toPx(), center = Offset(toX, lineY))
        } else {
            // Target dot + "?" pointer above the dot
            val targetRatio = ((visual.target - min) / span).coerceIn(0f, 1f)
            val targetX = lineStart + targetRatio * (lineEnd - lineStart)

            val badgeRadius = 11.dp.toPx()
            val badgeCenterY = lineY - 22.dp.toPx()

            drawLine(
                color = CoralFill,
                start = Offset(targetX, badgeCenterY + badgeRadius - 2.dp.toPx()),
                end = Offset(targetX, lineY),
                strokeWidth = 2.4.dp.toPx()
            )
            drawCircle(
                color = CoralFill,
                radius = 5.5.dp.toPx(),
                center = Offset(targetX, lineY)
            )
            drawCircle(
                color = Color.White,
                radius = 2.2.dp.toPx(),
                center = Offset(targetX, lineY)
            )
            drawCircle(
                color = CoralFill,
                radius = badgeRadius,
                center = Offset(targetX, badgeCenterY)
            )
            drawCircle(
                color = NavyInk,
                radius = badgeRadius,
                center = Offset(targetX, badgeCenterY),
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawContext.canvas.nativeCanvas.drawText(
                "?",
                targetX,
                badgeCenterY + 4.dp.toPx(),
                badgePaint
            )
        }
    }
}

@Composable
fun ShapeCanvasVisual(
    visual: QuestionVisual.ShapeVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 120.dp, height = 82.dp)
            .padding(4.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = (minOf(size.width, size.height) * 0.40f)
        val stroke = Stroke(width = 2.8.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)

        when (visual.shapeId.lowercase()) {
            "circle" -> {
                drawCircle(color = TealFill, radius = r, center = Offset(cx, cy))
                drawCircle(color = NavyInk, radius = r, center = Offset(cx, cy), style = stroke)
            }
            "square" -> {
                val side = r * 1.85f
                val tl = Offset(cx - side / 2f, cy - side / 2f)
                drawRect(color = CoralFill, topLeft = tl, size = Size(side, side))
                drawRect(color = NavyInk, topLeft = tl, size = Size(side, side), style = stroke)
            }
            "rectangle" -> {
                val w = r * 2.55f
                val h = r * 1.45f
                val tl = Offset(cx - w / 2f, cy - h / 2f)
                drawRect(color = Color(0xFF42A5F5), topLeft = tl, size = Size(w, h))
                drawRect(color = NavyInk, topLeft = tl, size = Size(w, h), style = stroke)
            }
            "triangle" -> {
                val path = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 1.05f, cy + r * 0.88f)
                    lineTo(cx - r * 1.05f, cy + r * 0.88f)
                    close()
                }
                drawPath(path, color = GoldFill)
                drawPath(path, color = NavyInk, style = stroke)
            }
            "pentagon" -> {
                val path = regularPolygonPath(cx, cy + 2.dp.toPx(), r * 1.05f, sides = 5)
                drawPath(path, color = Color(0xFFAB47BC))
                drawPath(path, color = NavyInk, style = stroke)
            }
            "hexagon" -> {
                val path = regularPolygonPath(cx, cy, r * 1.05f, sides = 6)
                drawPath(path, color = Color(0xFF66BB6A))
                drawPath(path, color = NavyInk, style = stroke)
            }
            "cube" -> {
                val s = r * 1.35f
                val dx = s * 0.42f
                val dy = s * 0.35f
                val frontLeft = cx - s * 0.62f
                val frontTop = cy - s * 0.30f

                // Top face
                val topFace = Path().apply {
                    moveTo(frontLeft, frontTop)
                    lineTo(frontLeft + dx, frontTop - dy)
                    lineTo(frontLeft + s + dx, frontTop - dy)
                    lineTo(frontLeft + s, frontTop)
                    close()
                }
                // Right face
                val rightFace = Path().apply {
                    moveTo(frontLeft + s, frontTop)
                    lineTo(frontLeft + s + dx, frontTop - dy)
                    lineTo(frontLeft + s + dx, frontTop + s - dy)
                    lineTo(frontLeft + s, frontTop + s)
                    close()
                }
                drawPath(topFace, color = Color(0xFF81D4FA))
                drawPath(rightFace, color = Color(0xFF0288D1))
                drawRect(color = Color(0xFF29B6F6), topLeft = Offset(frontLeft, frontTop), size = Size(s, s))

                drawPath(topFace, color = NavyInk, style = stroke)
                drawPath(rightFace, color = NavyInk, style = stroke)
                drawRect(color = NavyInk, topLeft = Offset(frontLeft, frontTop), size = Size(s, s), style = stroke)
            }
            "ball" -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF59D), Color(0xFFFF7043), Color(0xFFD84315)),
                        center = Offset(cx - r * 0.32f, cy - r * 0.32f),
                        radius = r * 1.45f
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )
                drawCircle(color = NavyInk, radius = r, center = Offset(cx, cy), style = stroke)
                // Curved highlight arc for 3D look
                drawArc(
                    color = Color.White.copy(alpha = 0.65f),
                    startAngle = 195f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.72f, cy - r * 0.72f),
                    size = Size(r * 1.44f, r * 1.44f),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            "can" -> {
                val w = r * 1.45f
                val h = r * 1.65f
                val ovalH = r * 0.48f
                val left = cx - w / 2f
                val top = cy - h / 2f

                // Bottom ellipse + side body
                drawOval(
                    color = Color(0xFF26A69A),
                    topLeft = Offset(left, top + h - ovalH),
                    size = Size(w, ovalH)
                )
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF4DB6AC), Color(0xFF80CBC4), Color(0xFF00897B)),
                        startX = left,
                        endX = left + w
                    ),
                    topLeft = Offset(left, top + ovalH / 2f),
                    size = Size(w, h - ovalH)
                )
                drawArc(
                    color = NavyInk,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(left, top + h - ovalH),
                    size = Size(w, ovalH),
                    style = stroke
                )
                drawLine(NavyInk, Offset(left, top + ovalH / 2f), Offset(left, top + h - ovalH / 2f), strokeWidth = 2.6.dp.toPx())
                drawLine(NavyInk, Offset(left + w, top + ovalH / 2f), Offset(left + w, top + h - ovalH / 2f), strokeWidth = 2.6.dp.toPx())

                // Top lid ellipse
                drawOval(color = Color(0xFFB2DFDB), topLeft = Offset(left, top), size = Size(w, ovalH))
                drawOval(color = NavyInk, topLeft = Offset(left, top), size = Size(w, ovalH), style = stroke)
            }
            else -> {
                val path = regularPolygonPath(cx, cy, r, sides = 4)
                drawPath(path, color = TealFill)
                drawPath(path, color = NavyInk, style = stroke)
            }
        }
    }
}

private fun regularPolygonPath(cx: Float, cy: Float, radius: Float, sides: Int): Path {
    return Path().apply {
        for (i in 0 until sides) {
            val angle = (-PI / 2.0) + (2.0 * PI * i / sides)
            val x = cx + (radius * cos(angle)).toFloat()
            val y = cy + (radius * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

@Composable
fun ClockFaceVisual(
    visual: QuestionVisual.ClockFace,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(92.dp)
            .padding(2.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = (size.minDimension / 2f) - 3.dp.toPx()

        // Outer rim & white face
        drawCircle(color = Color.White, radius = radius, center = Offset(cx, cy))
        drawCircle(color = NavyInk, radius = radius, center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))

        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NavyInk.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 9.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }

        for (h in 1..12) {
            val angle = ((h * 30f) - 90f) * (PI / 180.0)
            val tickOuter = radius - 3.dp.toPx()
            val tickInner = radius - 7.dp.toPx()
            drawLine(
                color = OceanStroke,
                start = Offset(cx + (tickInner * cos(angle)).toFloat(), cy + (tickInner * sin(angle)).toFloat()),
                end = Offset(cx + (tickOuter * cos(angle)).toFloat(), cy + (tickOuter * sin(angle)).toFloat()),
                strokeWidth = if (h % 3 == 0) 2.2.dp.toPx() else 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Draw 12, 3, 6, 9 numbers cleanly inside the ticks
            if (h % 3 == 0) {
                val numR = radius - 13.dp.toPx()
                val nx = cx + (numR * cos(angle)).toFloat()
                val ny = cy + (numR * sin(angle)).toFloat() + 3.2.dp.toPx()
                drawContext.canvas.nativeCanvas.drawText(h.toString(), nx, ny, numPaint)
            }
        }

        if (visual.showMinuteHand) {
            // Minute hand (longer, bright blue)
            val minAngle = ((visual.minute * 6f) - 90f) * (PI / 180.0)
            val minLen = radius * 0.72f
            drawLine(
                color = OceanStroke,
                start = Offset(cx, cy),
                end = Offset(cx + (minLen * cos(minAngle)).toFloat(), cy + (minLen * sin(minAngle)).toFloat()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Hour hand (shorter, thick navy, smoothly advances with minutes)
        val hourFloat = (visual.hour % 12) + (visual.minute / 60f)
        val hourAngle = ((hourFloat * 30f) - 90f) * (PI / 180.0)
        val hourLen = radius * 0.48f
        drawLine(
            color = NavyInk,
            start = Offset(cx, cy),
            end = Offset(cx + (hourLen * cos(hourAngle)).toFloat(), cy + (hourLen * sin(hourAngle)).toFloat()),
            strokeWidth = 4.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Center pin
        drawCircle(color = CoralFill, radius = 3.5.dp.toPx(), center = Offset(cx, cy))
    }
}

@Composable
fun TallyChartVisual(
    visual: QuestionVisual.TallyChart,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for ((label, count) in visual.items) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    color = NavyInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(86.dp),
                    maxLines = 1
                )

                TallyMarksCanvas(
                    count = count,
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                )
            }
        }
    }
}

@Composable
private fun TallyMarksCanvas(
    count: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val safeCount = count.coerceAtLeast(0)
        val markGap = 4.5.dp.toPx()
        val groupGap = 9.dp.toPx()
        val topY = 2.dp.toPx()
        val botY = size.height - 2.dp.toPx()
        val strokeW = 2.dp.toPx()

        var x = 4.dp.toPx()
        var remaining = safeCount
        while (remaining > 0) {
            val bundle = minOf(remaining, 5)
            val verticals = minOf(bundle, 4)
            val bundleStartX = x
            for (i in 0 until verticals) {
                drawLine(
                    color = NavyInk,
                    start = Offset(x, topY),
                    end = Offset(x, botY),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                x += markGap
            }
            if (bundle == 5) {
                // Diagonal slash across the 4 strokes
                val bundleEndX = x - markGap
                drawLine(
                    color = CoralFill,
                    start = Offset(bundleStartX - 2.dp.toPx(), botY - 1.dp.toPx()),
                    end = Offset(bundleEndX + 2.dp.toPx(), topY + 1.dp.toPx()),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            x += groupGap
            remaining -= bundle
        }
    }
}

@Composable
fun DotArrayVisual(
    visual: QuestionVisual.DotArray,
    modifier: Modifier = Modifier
) {
    val rows = visual.rows.coerceIn(1, 10)
    val cols = visual.cols.coerceIn(1, 10)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(86.dp)
            .padding(4.dp)
    ) {
        val cellW = size.width / cols
        val cellH = size.height / rows
        val cell = minOf(cellW, cellH)
        val dotRadius = (cell * 0.34f).coerceIn(2.8.dp.toPx(), 7.dp.toPx())
        val totalW = cols * cell
        val totalH = rows * cell
        val offsetX = (size.width - totalW) / 2f
        val offsetY = (size.height - totalH) / 2f

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = offsetX + c * cell + cell / 2f
                val cy = offsetY + r * cell + cell / 2f
                drawCircle(
                    color = OceanStroke,
                    radius = dotRadius,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = dotRadius * 0.30f,
                    center = Offset(cx - dotRadius * 0.28f, cy - dotRadius * 0.28f)
                )
            }
        }
    }
}

@Composable
fun FractionShapeVisual(
    visual: QuestionVisual.FractionShape,
    modifier: Modifier = Modifier
) {
    val total = visual.totalParts.coerceAtLeast(1)
    val shaded = visual.shadedParts.coerceIn(0, total)

    Canvas(
        modifier = modifier
            .size(width = if (visual.isCircle) 92.dp else 156.dp, height = 84.dp)
            .padding(4.dp)
    ) {
        val stroke = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round)
        if (visual.isCircle) {
            val diameter = minOf(size.width, size.height) - 4.dp.toPx()
            val radius = diameter / 2f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val topLeft = Offset(cx - radius, cy - radius)
            val sweep = 360f / total

            for (i in 0 until total) {
                val startAngle = -90f + i * sweep
                val fillColor = if (i < shaded) CoralFill else Color.White
                drawArc(
                    color = fillColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = Size(diameter, diameter)
                )
                drawArc(
                    color = NavyInk,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = stroke
                )
            }
        } else {
            val barW = size.width - 8.dp.toPx()
            val barH = 38.dp.toPx()
            val left = (size.width - barW) / 2f
            val top = (size.height - barH) / 2f
            val segW = barW / total

            for (i in 0 until total) {
                val sx = left + i * segW
                val fillColor = if (i < shaded) CoralFill else Color.White
                drawRect(
                    color = fillColor,
                    topLeft = Offset(sx, top),
                    size = Size(segW, barH)
                )
                drawRect(
                    color = NavyInk,
                    topLeft = Offset(sx, top),
                    size = Size(segW, barH),
                    style = stroke
                )
            }
        }
    }
}

@Composable
fun PerimeterRectangleVisual(
    visual: QuestionVisual.PerimeterRectangle,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp)
            .padding(4.dp)
    ) {
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NavyInk.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 12.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }

        val maxRectW = size.width * 0.54f
        val maxRectH = size.height * 0.56f
        val aspect = (visual.widthVal.toFloat() / visual.heightVal.coerceAtLeast(1).toFloat())
            .coerceIn(1.15f, 2.2f)
        val rectH = maxRectH
        val rectW = (rectH * aspect).coerceAtMost(maxRectW)

        val left = (size.width - rectW) / 2f - 10.dp.toPx()
        val top = (size.height - rectH) / 2f + 7.dp.toPx()

        drawRect(
            color = Color(0xFFB3E5FC),
            topLeft = Offset(left, top),
            size = Size(rectW, rectH)
        )
        drawRect(
            color = NavyInk,
            topLeft = Offset(left, top),
            size = Size(rectW, rectH),
            style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round)
        )

        // Top width label
        drawContext.canvas.nativeCanvas.drawText(
            "${visual.widthVal} ${visual.unit}",
            left + rectW / 2f,
            top - 5.dp.toPx(),
            labelPaint
        )

        // Right height label
        labelPaint.textAlign = Paint.Align.LEFT
        drawContext.canvas.nativeCanvas.drawText(
            "${visual.heightVal} ${visual.unit}",
            left + rectW + 7.dp.toPx(),
            top + rectH / 2f + 4.dp.toPx(),
            labelPaint
        )
    }
}

@Composable
fun BarChartVisual(
    visual: QuestionVisual.BarChart,
    modifier: Modifier = Modifier
) {
    val items = visual.items
    val step = visual.scaleStep.coerceAtLeast(1)
    val maxDataVal = (items.maxOfOrNull { it.second } ?: (step * 4)).coerceAtLeast(step * 2)
    val yAxisMax = (((maxDataVal + step - 1) / step) * step).coerceAtLeast(step * 4)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
        ) {
            val leftAxisX = 26.dp.toPx()
            val rightEdge = size.width - 8.dp.toPx()
            val topY = 6.dp.toPx()
            val botY = size.height - 4.dp.toPx()
            val chartH = botY - topY
            val chartW = rightEdge - leftAxisX

            val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NavyInk.toArgb()
                textAlign = Paint.Align.RIGHT
                textSize = 9.5.sp.toPx()
                typeface = Typeface.DEFAULT_BOLD
            }

            // Gridlines & axis labels at exact scaleStep intervals
            val totalSteps = (yAxisMax / step).coerceAtLeast(1)
            val labelEvery = if (totalSteps > 6) 2 else 1
            for (i in 0..totalSteps) {
                val v = i * step
                val y = botY - (v.toFloat() / yAxisMax) * chartH
                drawLine(
                    color = NavyInk.copy(alpha = 0.25f),
                    start = Offset(leftAxisX, y),
                    end = Offset(rightEdge, y),
                    strokeWidth = 1.1.dp.toPx()
                )
                if (i % labelEvery == 0 || i == totalSteps) {
                    drawContext.canvas.nativeCanvas.drawText(
                        v.toString(),
                        leftAxisX - 4.dp.toPx(),
                        y + 3.dp.toPx(),
                        axisPaint
                    )
                }
            }

            // Y and X axis strokes
            drawLine(NavyInk, Offset(leftAxisX, topY), Offset(leftAxisX, botY), strokeWidth = 1.6.dp.toPx())
            drawLine(NavyInk, Offset(leftAxisX, botY), Offset(rightEdge, botY), strokeWidth = 1.6.dp.toPx())

            // Bars
            val barColors = listOf(Color(0xFF0288D1), Color(0xFFFF7043), Color(0xFF26A69A), Color(0xFFAB47BC))
            val slotW = chartW / items.size.coerceAtLeast(1)
            val barW = (slotW * 0.56f).coerceIn(14.dp.toPx(), 28.dp.toPx())

            items.forEachIndexed { idx, (_, value) ->
                val barH = ((value.toFloat() / yAxisMax) * chartH).coerceAtLeast(2.dp.toPx())
                val bx = leftAxisX + idx * slotW + (slotW - barW) / 2f
                val by = botY - barH
                drawRoundRect(
                    color = barColors[idx % barColors.size],
                    topLeft = Offset(bx, by),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
                drawRoundRect(
                    color = NavyInk,
                    topLeft = Offset(bx, by),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        // Category labels below bars aligned identically
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            for ((label, _) in items) {
                Text(
                    text = label,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun AngleCanvasVisual(
    visual: QuestionVisual.AngleVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 148.dp, height = 88.dp)
            .padding(4.dp)
    ) {
        val deg = visual.degrees.coerceIn(10, 330)
        val isReflex = deg > 180
        val rayLen = if (isReflex) {
            minOf(size.width, size.height) * 0.42f
        } else {
            minOf(size.width * 0.48f, size.height * 0.72f)
        }
        val vx = when {
            isReflex -> size.width * 0.50f
            deg > 90 -> size.width * 0.56f
            else -> size.width * 0.34f
        }
        val vy = if (isReflex) size.height * 0.46f else size.height * 0.80f

        val rad = deg * (PI / 180.0)
        val end1 = Offset(vx + rayLen, vy)
        val end2 = Offset(
            vx + (rayLen * cos(-rad)).toFloat(),
            vy + (rayLen * sin(-rad)).toFloat()
        )

        if (deg == 90) {
            val sq = 16.dp.toPx()
            drawRect(
                color = GoldFill.copy(alpha = 0.45f),
                topLeft = Offset(vx, vy - sq),
                size = Size(sq, sq)
            )
            drawLine(CoralFill, Offset(vx, vy - sq), Offset(vx + sq, vy - sq), strokeWidth = 2.2.dp.toPx())
            drawLine(CoralFill, Offset(vx + sq, vy - sq), Offset(vx + sq, vy), strokeWidth = 2.2.dp.toPx())
        } else {
            val arcR = if (isReflex) 18.dp.toPx() else 22.dp.toPx()
            drawArc(
                color = GoldFill.copy(alpha = 0.42f),
                startAngle = 0f,
                sweepAngle = -deg.toFloat(),
                useCenter = true,
                topLeft = Offset(vx - arcR, vy - arcR),
                size = Size(arcR * 2f, arcR * 2f)
            )
            drawArc(
                color = CoralFill,
                startAngle = 0f,
                sweepAngle = -deg.toFloat(),
                useCenter = false,
                topLeft = Offset(vx - arcR, vy - arcR),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        drawLine(NavyInk, Offset(vx, vy), end1, strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(NavyInk, Offset(vx, vy), end2, strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color = CoralFill, radius = 4.dp.toPx(), center = Offset(vx, vy))
        drawCircle(color = NavyInk, radius = 4.dp.toPx(), center = Offset(vx, vy), style = Stroke(width = 1.5.dp.toPx()))
    }
}
