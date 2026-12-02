package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuestionVisual
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun SizeComparisonVisual(visual: QuestionVisual.SizeComparison) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        visual.items.forEach { item ->
            val iconSizeSp = (22f + item.scale.coerceIn(0.3f, 1.4f) * 24f).sp
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = item.emoji,
                    fontSize = iconSizeSp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = item.label,
                    color = Color(0xFF003366),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun DirectionMapVisual(visual: QuestionVisual.DirectionMap) {
    val cols = visual.cols.coerceIn(2, 4)
    val rows = visual.rows.coerceIn(2, 3)

    Box(
        modifier = Modifier
            .width(210.dp)
            .height(94.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF4FBFF))
            .border(1.5.dp, Color(0xFF64B5F6), RoundedCornerShape(12.dp))
            .padding(4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = size.width / cols
            val cellH = size.height / rows

            // Subtle street grid lines
            for (c in 1 until cols) {
                drawLine(
                    color = Color(0xFFBBDEFB),
                    start = Offset(c * cellW, 0f),
                    end = Offset(c * cellW, size.height),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
            for (r in 1 until rows) {
                drawLine(
                    color = Color(0xFFBBDEFB),
                    start = Offset(0f, r * cellH),
                    end = Offset(size.width, r * cellH),
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            // Draw path polyline + arrowhead if present
            if (visual.path.size >= 2) {
                val pathObj = Path()
                visual.path.forEachIndexed { idx, (c, r) ->
                    val cx = (c + 0.5f) * cellW
                    val cy = (r + 0.5f) * cellH
                    if (idx == 0) pathObj.moveTo(cx, cy) else pathObj.lineTo(cx, cy)
                }
                drawPath(
                    path = pathObj,
                    color = Color(0xFFFF8F00),
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                val (prevC, prevR) = visual.path[visual.path.size - 2]
                val (endC, endR) = visual.path.last()
                val ex = (endC + 0.5f) * cellW
                val ey = (endR + 0.5f) * cellH
                val dx = (endC - prevC).toFloat()
                val dy = (endR - prevR).toFloat()
                val len = kotlin.math.hypot(dx, dy).coerceAtLeast(0.01f)
                val ux = dx / len
                val uy = dy / len
                val headLen = 9.dp.toPx()
                val perpX = -uy
                val perpY = ux
                val tip = Offset(ex + ux * 4.dp.toPx(), ey + uy * 4.dp.toPx())
                val leftWing = Offset(tip.x - ux * headLen + perpX * headLen * 0.65f, tip.y - uy * headLen + perpY * headLen * 0.65f)
                val rightWing = Offset(tip.x - ux * headLen - perpX * headLen * 0.65f, tip.y - uy * headLen - perpY * headLen * 0.65f)
                drawLine(Color(0xFFFF8F00), tip, leftWing, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color(0xFFFF8F00), tip, rightWing, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
            } else if (visual.arrowDir != null) {
                val cx = (visual.startCol + 0.5f) * cellW
                val cy = (visual.startRow + 0.5f) * cellH
                val (ux, uy) = when (visual.arrowDir) {
                    "left" -> -1f to 0f
                    "right" -> 1f to 0f
                    "up" -> 0f to -1f
                    else -> 0f to 1f
                }
                val start = Offset(cx, cy)
                val end = Offset(cx + ux * cellW * 0.85f, cy + uy * cellH * 0.72f)
                drawLine(Color(0xFFFF8F00), start, end, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                val headLen = 8.dp.toPx()
                val px = -uy
                val py = ux
                drawLine(Color(0xFFFF8F00), end, Offset(end.x - ux * headLen + px * headLen * 0.65f, end.y - uy * headLen + py * headLen * 0.65f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color(0xFFFF8F00), end, Offset(end.x - ux * headLen - px * headLen * 0.65f, end.y - uy * headLen - py * headLen * 0.65f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
            }
        }

        // Landmarks in cells
        Column(modifier = Modifier.fillMaxSize()) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    for (c in 0 until cols) {
                        val lm = visual.landmarks.firstOrNull { it.col == c && it.row == r }
                        val isStart = c == visual.startCol && r == visual.startRow && lm == null
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .then(
                                    if (lm?.isTarget == true) {
                                        Modifier
                                            .padding(1.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .border(2.dp, Color(0xFFFFA000), RoundedCornerShape(6.dp))
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                lm != null -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = lm.emoji, fontSize = 18.sp)
                                        if (lm.label.isNotEmpty()) {
                                            Text(
                                                text = lm.label,
                                                color = Color(0xFF003366),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                lineHeight = 10.sp
                                            )
                                        }
                                    }
                                }
                                isStart -> Text(text = "🧭", fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun WeatherNatureIconVisual(visual: QuestionVisual.WeatherNatureIcon) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(76.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            when (visual.kind) {
                "sun" -> {
                    val r = w * 0.22f
                    drawCircle(Color(0xFFFFB300), radius = r, center = Offset(cx, cy))
                    for (i in 0 until 8) {
                        val angle = i * PI / 4.0
                        val r1 = w * 0.30f
                        val r2 = w * 0.42f
                        drawLine(
                            color = Color(0xFFFFA000),
                            start = Offset(cx + (cos(angle) * r1).toFloat(), cy + (sin(angle) * r1).toFloat()),
                            end = Offset(cx + (cos(angle) * r2).toFloat(), cy + (sin(angle) * r2).toFloat()),
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
                "storm" -> {
                    // Dark rain cloud + bright lightning bolt
                    drawCircle(Color(0xFF546E7A), radius = w * 0.16f, center = Offset(cx - w * 0.14f, cy - h * 0.08f))
                    drawCircle(Color(0xFF455A64), radius = w * 0.20f, center = Offset(cx, cy - h * 0.14f))
                    drawCircle(Color(0xFF546E7A), radius = w * 0.15f, center = Offset(cx + w * 0.15f, cy - h * 0.07f))
                    drawRect(
                        color = Color(0xFF546E7A),
                        topLeft = Offset(cx - w * 0.24f, cy - h * 0.08f),
                        size = Size(w * 0.48f, h * 0.17f)
                    )
                    val bolt = Path().apply {
                        moveTo(cx + w * 0.02f, cy + h * 0.08f)
                        lineTo(cx - w * 0.08f, cy + h * 0.24f)
                        lineTo(cx + w * 0.02f, cy + h * 0.24f)
                        lineTo(cx - w * 0.05f, cy + h * 0.41f)
                    }
                    drawPath(
                        path = bolt,
                        color = Color(0xFFFFCA28),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                "snow" -> {
                    val arm = w * 0.34f
                    val color = Color(0xFF29B6F6)
                    for (i in 0 until 3) {
                        val angle = i * PI / 3.0
                        val dx = (cos(angle) * arm).toFloat()
                        val dy = (sin(angle) * arm).toFloat()
                        drawLine(
                            color = color,
                            start = Offset(cx - dx, cy - dy),
                            end = Offset(cx + dx, cy + dy),
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    drawCircle(color = Color.White, radius = w * 0.07f, center = Offset(cx, cy))
                    drawCircle(color = color, radius = w * 0.07f, center = Offset(cx, cy), style = Stroke(2.dp.toPx()))
                }
                "wind" -> {
                    val color = Color(0xFF0288D1)
                    for ((idx, yOffset) in listOf(-0.18f, 0f, 0.18f).withIndex()) {
                        val y = cy + h * yOffset
                        val endX = cx + w * (0.28f - idx * 0.05f)
                        drawLine(
                            color = color,
                            start = Offset(cx - w * 0.34f, y),
                            end = Offset(endX, y),
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawArc(
                            color = color,
                            startAngle = -90f,
                            sweepAngle = 210f,
                            useCenter = false,
                            topLeft = Offset(endX - w * 0.07f, y - h * 0.12f),
                            size = Size(w * 0.14f, h * 0.12f),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                "flood" -> {
                    val waveColor = Color(0xFF0277BD)
                    for (rowIdx in 0..2) {
                        val baseY = cy - h * 0.14f + rowIdx * h * 0.17f
                        val wave = Path().apply {
                            moveTo(cx - w * 0.35f, baseY)
                            quadraticTo(cx - w * 0.18f, baseY - h * 0.08f, cx, baseY)
                            quadraticTo(cx + w * 0.18f, baseY + h * 0.08f, cx + w * 0.35f, baseY)
                        }
                        drawPath(wave, waveColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
                "recycle" -> {
                    val green = Color(0xFF2E7D32)
                    drawCircle(
                        color = green,
                        radius = w * 0.28f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4.5.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFA5D6A7),
                        radius = w * 0.14f,
                        center = Offset(cx, cy)
                    )
                }
                "volcano" -> {
                    val mountain = Path().apply {
                        moveTo(cx - w * 0.34f, cy + h * 0.34f)
                        lineTo(cx - w * 0.11f, cy - h * 0.08f)
                        lineTo(cx + w * 0.11f, cy - h * 0.08f)
                        lineTo(cx + w * 0.34f, cy + h * 0.34f)
                        close()
                    }
                    drawPath(mountain, Color(0xFF6D4C41))
                    val lavaFlow = Path().apply {
                        moveTo(cx - w * 0.07f, cy - h * 0.08f)
                        lineTo(cx + w * 0.07f, cy - h * 0.08f)
                        lineTo(cx + w * 0.04f, cy + h * 0.14f)
                        lineTo(cx - w * 0.02f, cy + h * 0.06f)
                        lineTo(cx - w * 0.08f, cy + h * 0.18f)
                        close()
                    }
                    drawPath(lavaFlow, Color(0xFFFF5722))
                    drawCircle(Color(0xFFFF7043), radius = w * 0.08f, center = Offset(cx, cy - h * 0.17f))
                    drawCircle(Color(0xFFFFCA28), radius = w * 0.055f, center = Offset(cx - w * 0.07f, cy - h * 0.27f))
                    drawCircle(Color(0xFFFFCA28), radius = w * 0.045f, center = Offset(cx + w * 0.08f, cy - h * 0.25f))
                }
                "lightning" -> {
                    val bolt = Path().apply {
                        moveTo(cx + w * 0.08f, cy - h * 0.36f)
                        lineTo(cx - w * 0.18f, cy + h * 0.03f)
                        lineTo(cx + w * 0.01f, cy + h * 0.03f)
                        lineTo(cx - w * 0.10f, cy + h * 0.37f)
                        lineTo(cx + w * 0.20f, cy - h * 0.05f)
                        lineTo(cx + w * 0.01f, cy - h * 0.05f)
                        close()
                    }
                    drawPath(bolt, Color(0xFFFFCA28))
                    drawPath(
                        path = bolt,
                        color = Color(0xFFEF6C00),
                        style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
                    )
                }
                "piano" -> {
                    val left = cx - w * 0.36f
                    val top = cy - h * 0.24f
                    val width = w * 0.72f
                    val height = h * 0.50f
                    drawRect(Color(0xFF263238), Offset(left - 2.dp.toPx(), top - 4.dp.toPx()), Size(width + 4.dp.toPx(), height + 6.dp.toPx()))
                    val keyW = width / 5f
                    for (k in 0 until 5) {
                        val kx = left + k * keyW
                        drawRect(Color.White, Offset(kx + 1.dp.toPx(), top), Size(keyW - 2.dp.toPx(), height))
                    }
                    for (k in listOf(0, 1, 3)) {
                        val bx = left + (k + 0.68f) * keyW
                        drawRect(Color(0xFF1C262B), Offset(bx, top), Size(keyW * 0.62f, height * 0.60f))
                    }
                }
                "guitar" -> {
                    // Acoustic guitar angled slightly
                    drawCircle(Color(0xFFD9822B), radius = w * 0.21f, center = Offset(cx - w * 0.08f, cy + h * 0.16f))
                    drawCircle(Color(0xFFD9822B), radius = w * 0.15f, center = Offset(cx + w * 0.02f, cy + h * 0.01f))
                    drawCircle(Color(0xFF4E342E), radius = w * 0.065f, center = Offset(cx - w * 0.01f, cy + h * 0.06f))
                    drawLine(
                        color = Color(0xFF5D4037),
                        start = Offset(cx + w * 0.05f, cy - h * 0.04f),
                        end = Offset(cx + w * 0.30f, cy - h * 0.34f),
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFFF8E1),
                        start = Offset(cx - w * 0.11f, cy + h * 0.18f),
                        end = Offset(cx + w * 0.29f, cy - h * 0.33f),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
                "penguin" -> {
                    // Feet
                    drawOval(Color(0xFFFF8F00), Offset(cx - w * 0.18f, cy + h * 0.28f), Size(w * 0.15f, h * 0.09f))
                    drawOval(Color(0xFFFF8F00), Offset(cx + w * 0.03f, cy + h * 0.28f), Size(w * 0.15f, h * 0.09f))
                    // Body + Head
                    drawOval(Color(0xFF263238), Offset(cx - w * 0.22f, cy - h * 0.12f), Size(w * 0.44f, h * 0.44f))
                    drawCircle(Color(0xFF263238), radius = w * 0.17f, center = Offset(cx, cy - h * 0.18f))
                    // White belly
                    drawOval(Color.White, Offset(cx - w * 0.14f, cy - h * 0.03f), Size(w * 0.28f, h * 0.31f))
                    // Eyes
                    drawCircle(Color.White, radius = w * 0.042f, center = Offset(cx - w * 0.06f, cy - h * 0.21f))
                    drawCircle(Color.White, radius = w * 0.042f, center = Offset(cx + w * 0.06f, cy - h * 0.21f))
                    drawCircle(Color.Black, radius = w * 0.022f, center = Offset(cx - w * 0.06f, cy - h * 0.21f))
                    drawCircle(Color.Black, radius = w * 0.022f, center = Offset(cx + w * 0.06f, cy - h * 0.21f))
                    // Orange beak
                    val beak = Path().apply {
                        moveTo(cx - w * 0.06f, cy - h * 0.15f)
                        lineTo(cx + w * 0.06f, cy - h * 0.15f)
                        lineTo(cx, cy - h * 0.07f)
                        close()
                    }
                    drawPath(beak, Color(0xFFFF9800))
                }
                "coin" -> {
                    val r = w * 0.31f
                    drawCircle(Color(0xFFFFCA28), radius = r, center = Offset(cx, cy))
                    drawCircle(Color(0xFFFFB300), radius = r * 0.78f, center = Offset(cx, cy), style = Stroke(3.dp.toPx()))
                    drawCircle(Color(0xFFE65100), radius = r, center = Offset(cx, cy), style = Stroke(2.5.dp.toPx()))
                    // Shine bar inside coin
                    drawLine(
                        color = Color(0xFFFFF8E1),
                        start = Offset(cx, cy - r * 0.42f),
                        end = Offset(cx, cy + r * 0.42f),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                else -> {
                    // Volcano / earth cone
                    val mountain = Path().apply {
                        moveTo(cx - w * 0.34f, cy + h * 0.30f)
                        lineTo(cx - w * 0.10f, cy - h * 0.14f)
                        lineTo(cx + w * 0.10f, cy - h * 0.14f)
                        lineTo(cx + w * 0.34f, cy + h * 0.30f)
                        close()
                    }
                    drawPath(mountain, Color(0xFF795548))
                    drawCircle(Color(0xFFFF5722), radius = w * 0.08f, center = Offset(cx, cy - h * 0.20f))
                    drawCircle(Color(0xFFFFB300), radius = w * 0.06f, center = Offset(cx - w * 0.08f, cy - h * 0.30f))
                }
            }
        }
        if (visual.label.isNotBlank()) {
            Text(
                text = visual.label,
                color = Color(0xFF01579B),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
