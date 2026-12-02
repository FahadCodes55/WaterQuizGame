package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuestionVisual
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val GeoNavy = Color(0xFF003366)
private val GeoBlue = Color(0xFF0277BD)
private val GeoCoral = Color(0xFFFF7043)
private val GeoGold = Color(0xFFFFB300)
private val GeoTeal = Color(0xFF26A69A)

@Composable
fun QuadrilateralCanvasVisual(
    visual: QuestionVisual.QuadrilateralVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 148.dp, height = 88.dp)
            .padding(4.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val h = size.height * 0.72f
        val stroke = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)

        fun drawTick(p1: Offset, p2: Offset, count: Int) {
            val mx = (p1.x + p2.x) / 2f
            val my = (p1.y + p2.y) / 2f
            val dx = p2.x - p1.x
            val dy = p2.y - p1.y
            val len = hypot(dx, dy).coerceAtLeast(1f)
            val ux = dx / len
            val uy = dy / len
            val nx = -uy
            val ny = ux
            val tickHalf = 4.dp.toPx()
            val spacing = 3.5.dp.toPx()
            val startOff = -(count - 1) * spacing / 2f
            for (i in 0 until count) {
                val ox = mx + ux * (startOff + i * spacing)
                val oy = my + uy * (startOff + i * spacing)
                drawLine(
                    color = GeoCoral,
                    start = Offset(ox - nx * tickHalf, oy - ny * tickHalf),
                    end = Offset(ox + nx * tickHalf, oy + ny * tickHalf),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        fun drawRightCorner(corner: Offset, dirX: Float, dirY: Float) {
            val sq = 7.dp.toPx()
            drawLine(GeoCoral, Offset(corner.x + dirX * sq, corner.y), Offset(corner.x + dirX * sq, corner.y + dirY * sq), 1.6.dp.toPx())
            drawLine(GeoCoral, Offset(corner.x, corner.y + dirY * sq), Offset(corner.x + dirX * sq, corner.y + dirY * sq), 1.6.dp.toPx())
        }

        when (visual.kind.lowercase()) {
            "square" -> {
                val s = h * 0.92f
                val tl = Offset(cx - s / 2f, cy - s / 2f)
                val tr = Offset(cx + s / 2f, cy - s / 2f)
                val br = Offset(cx + s / 2f, cy + s / 2f)
                val bl = Offset(cx - s / 2f, cy + s / 2f)
                drawRect(Color(0xFFB3E5FC), tl, Size(s, s))
                drawRect(GeoNavy, tl, Size(s, s), style = stroke)
                drawRightCorner(tl, 1f, 1f)
                drawRightCorner(tr, -1f, 1f)
                drawRightCorner(br, -1f, -1f)
                drawRightCorner(bl, 1f, -1f)
                drawTick(tl, tr, 1); drawTick(tr, br, 1); drawTick(br, bl, 1); drawTick(bl, tl, 1)
            }
            "rectangle" -> {
                val rw = size.width * 0.72f
                val rh = h * 0.74f
                val tl = Offset(cx - rw / 2f, cy - rh / 2f)
                val tr = Offset(cx + rw / 2f, cy - rh / 2f)
                val br = Offset(cx + rw / 2f, cy + rh / 2f)
                val bl = Offset(cx - rw / 2f, cy + rh / 2f)
                drawRect(Color(0xFFB3E5FC), tl, Size(rw, rh))
                drawRect(GeoNavy, tl, Size(rw, rh), style = stroke)
                drawRightCorner(tl, 1f, 1f)
                drawRightCorner(tr, -1f, 1f)
                drawRightCorner(br, -1f, -1f)
                drawRightCorner(bl, 1f, -1f)
                drawTick(tl, tr, 2); drawTick(bl, br, 2); drawTick(tl, bl, 1); drawTick(tr, br, 1)
            }
            "rhombus" -> {
                val rx = size.width * 0.25f
                val ry = h * 0.48f
                val top = Offset(cx, cy - ry)
                val right = Offset(cx + rx, cy)
                val bottom = Offset(cx, cy + ry)
                val left = Offset(cx - rx, cy)
                val p = Path().apply { moveTo(top.x, top.y); lineTo(right.x, right.y); lineTo(bottom.x, bottom.y); lineTo(left.x, left.y); close() }
                drawPath(p, Color(0xFFFFE0B2))
                drawPath(p, GeoNavy, style = stroke)
                drawTick(top, right, 1); drawTick(right, bottom, 1); drawTick(bottom, left, 1); drawTick(left, top, 1)
            }
            "parallelogram" -> {
                val w = size.width * 0.56f
                val slant = size.width * 0.14f
                val rh = h * 0.72f
                val tl = Offset(cx - w / 2f + slant / 2f, cy - rh / 2f)
                val tr = Offset(cx + w / 2f + slant / 2f, cy - rh / 2f)
                val br = Offset(cx + w / 2f - slant / 2f, cy + rh / 2f)
                val bl = Offset(cx - w / 2f - slant / 2f, cy + rh / 2f)
                val p = Path().apply { moveTo(tl.x, tl.y); lineTo(tr.x, tr.y); lineTo(br.x, br.y); lineTo(bl.x, bl.y); close() }
                drawPath(p, Color(0xFFC8E6C9))
                drawPath(p, GeoNavy, style = stroke)
                drawTick(tl, tr, 2); drawTick(bl, br, 2); drawTick(tl, bl, 1); drawTick(tr, br, 1)
            }
            "trapezium" -> {
                val topW = size.width * 0.42f
                val botW = size.width * 0.76f
                val rh = h * 0.74f
                val tl = Offset(cx - topW / 2f, cy - rh / 2f)
                val tr = Offset(cx + topW / 2f, cy - rh / 2f)
                val br = Offset(cx + botW / 2f, cy + rh / 2f)
                val bl = Offset(cx - botW / 2f, cy + rh / 2f)
                val p = Path().apply { moveTo(tl.x, tl.y); lineTo(tr.x, tr.y); lineTo(br.x, br.y); lineTo(bl.x, bl.y); close() }
                drawPath(p, Color(0xFFE1BEE7))
                drawPath(p, GeoNavy, style = stroke)
                // Parallel chevron markers on top and bottom edges
                drawLine(GeoCoral, Offset(cx - 4.dp.toPx(), tl.y - 3.dp.toPx()), Offset(cx + 2.dp.toPx(), tl.y), 2.dp.toPx())
                drawLine(GeoCoral, Offset(cx - 4.dp.toPx(), tl.y + 3.dp.toPx()), Offset(cx + 2.dp.toPx(), tl.y), 2.dp.toPx())
                drawLine(GeoCoral, Offset(cx - 4.dp.toPx(), bl.y - 3.dp.toPx()), Offset(cx + 2.dp.toPx(), bl.y), 2.dp.toPx())
                drawLine(GeoCoral, Offset(cx - 4.dp.toPx(), bl.y + 3.dp.toPx()), Offset(cx + 2.dp.toPx(), bl.y), 2.dp.toPx())
            }
            else -> { // kite
                val rx = size.width * 0.24f
                val top = Offset(cx, cy - h * 0.46f)
                val midY = cy - h * 0.10f
                val right = Offset(cx + rx, midY)
                val left = Offset(cx - rx, midY)
                val bottom = Offset(cx, cy + h * 0.50f)
                val p = Path().apply { moveTo(top.x, top.y); lineTo(right.x, right.y); lineTo(bottom.x, bottom.y); lineTo(left.x, left.y); close() }
                drawPath(p, Color(0xFFFFCDD2))
                drawPath(p, GeoNavy, style = stroke)
                drawTick(top, right, 1); drawTick(top, left, 1)
                drawTick(right, bottom, 2); drawTick(left, bottom, 2)
            }
        }
    }
}

@Composable
fun CirclePartCanvasVisual(
    visual: QuestionVisual.CirclePartVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(92.dp)
            .padding(4.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.44f
        val part = visual.part.lowercase()

        drawCircle(color = Color.White, radius = r, center = Offset(cx, cy))
        drawCircle(
            color = if (part == "circumference") GeoCoral else GeoNavy,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = if (part == "circumference") 4.2.dp.toPx() else 2.2.dp.toPx())
        )

        if (part == "radius") {
            drawLine(GeoCoral, Offset(cx, cy), Offset(cx + r, cy), strokeWidth = 3.4.dp.toPx(), cap = StrokeCap.Round)
        } else if (part == "diameter") {
            drawLine(GeoCoral, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 3.4.dp.toPx(), cap = StrokeCap.Round)
        }

        drawCircle(color = GeoNavy, radius = 3.5.dp.toPx(), center = Offset(cx, cy))
    }
}

@Composable
fun RotationalShapeCanvasVisual(
    visual: QuestionVisual.RotationalShapeVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 118.dp, height = 88.dp)
            .padding(4.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(size.width, size.height) * 0.41f
        val stroke = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)

        fun poly(sides: Int, startDeg: Double = -90.0): Path = Path().apply {
            for (i in 0 until sides) {
                val a = (startDeg * PI / 180.0) + (2.0 * PI * i / sides)
                val x = cx + (r * cos(a)).toFloat()
                val y = cy + (r * sin(a)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        when (visual.shapeId.lowercase()) {
            "equilateral_triangle" -> {
                val p = poly(3)
                drawPath(p, GeoGold.copy(alpha = 0.78f))
                drawPath(p, GeoNavy, style = stroke)
            }
            "square" -> {
                val s = r * 1.65f
                drawRect(GeoTeal.copy(alpha = 0.75f), Offset(cx - s / 2f, cy - s / 2f), Size(s, s))
                drawRect(GeoNavy, Offset(cx - s / 2f, cy - s / 2f), Size(s, s), style = stroke)
            }
            "rectangle" -> {
                val rw = r * 2.15f
                val rh = r * 1.25f
                drawRect(Color(0xFF64B5F6), Offset(cx - rw / 2f, cy - rh / 2f), Size(rw, rh))
                drawRect(GeoNavy, Offset(cx - rw / 2f, cy - rh / 2f), Size(rw, rh), style = stroke)
            }
            "parallelogram" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.75f, cy - r * 0.55f)
                    lineTo(cx + r * 1.05f, cy - r * 0.55f)
                    lineTo(cx + r * 0.75f, cy + r * 0.55f)
                    lineTo(cx - r * 1.05f, cy + r * 0.55f)
                    close()
                }
                drawPath(p, Color(0xFFA5D6A7))
                drawPath(p, GeoNavy, style = stroke)
            }
            "regular_pentagon" -> {
                val p = poly(5)
                drawPath(p, Color(0xFFCE93D8))
                drawPath(p, GeoNavy, style = stroke)
            }
            "regular_hexagon" -> {
                val p = poly(6, 0.0)
                drawPath(p, Color(0xFF80CBC4))
                drawPath(p, GeoNavy, style = stroke)
            }
            "pinwheel4" -> {
                for (i in 0 until 4) {
                    val base = i * (PI / 2.0)
                    val tipX = cx + (r * cos(base)).toFloat()
                    val tipY = cy + (r * sin(base)).toFloat()
                    val midX = cx + (r * 0.65f * cos(base + 0.65)).toFloat()
                    val midY = cy + (r * 0.65f * sin(base + 0.65)).toFloat()
                    val blade = Path().apply {
                        moveTo(cx, cy)
                        lineTo(tipX, tipY)
                        lineTo(midX, midY)
                        close()
                    }
                    drawPath(blade, GeoCoral)
                    drawPath(blade, GeoNavy, style = stroke)
                }
            }
            else -> { // kite / arrow_pin (order 1)
                val p = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.65f, cy - r * 0.15f)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.65f, cy - r * 0.15f)
                    close()
                }
                drawPath(p, Color(0xFFFFAB91))
                drawPath(p, GeoNavy, style = stroke)
            }
        }
        drawCircle(color = GeoNavy, radius = 3.dp.toPx(), center = Offset(cx, cy))
    }
}

@Composable
fun TriangleMeasureCanvasVisual(
    visual: QuestionVisual.TriangleMeasureVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(90.dp)
            .padding(horizontal = 6.dp)
    ) {
        val leftX = size.width * 0.25f
        val rightX = size.width * 0.72f
        val baseY = size.height * 0.76f
        val topX = if (visual.showHeight) size.width * 0.45f else size.width * 0.49f
        val topY = size.height * 0.14f

        val triPath = Path().apply {
            moveTo(topX, topY)
            lineTo(rightX, baseY)
            lineTo(leftX, baseY)
            close()
        }
        drawPath(triPath, Color(0xFFE1F5FE))
        drawPath(triPath, GeoNavy, style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round))

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GeoNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 10.5.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }
        val u = visual.unit
        drawContext.canvas.nativeCanvas.drawText(
            "${visual.base} $u",
            (leftX + rightX) / 2f,
            baseY + 13.dp.toPx(),
            labelPaint
        )

        if (visual.showHeight) {
            drawLine(
                color = GeoCoral,
                start = Offset(topX, topY),
                end = Offset(topX, baseY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f), 0f)
            )
            val sq = 7.dp.toPx()
            drawLine(GeoCoral, Offset(topX, baseY - sq), Offset(topX + sq, baseY - sq), 1.5.dp.toPx())
            drawLine(GeoCoral, Offset(topX + sq, baseY - sq), Offset(topX + sq, baseY), 1.5.dp.toPx())
            labelPaint.color = GeoCoral.toArgb()
            labelPaint.textAlign = Paint.Align.LEFT
            drawContext.canvas.nativeCanvas.drawText(
                "${visual.height} $u",
                topX + 5.dp.toPx(),
                (topY + baseY) / 2f + 4.dp.toPx(),
                labelPaint
            )
        } else {
            labelPaint.textAlign = Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText(
                "${visual.sideA} $u",
                (leftX + topX) / 2f - 5.dp.toPx(),
                (topY + baseY) / 2f,
                labelPaint
            )
            labelPaint.textAlign = Paint.Align.LEFT
            drawContext.canvas.nativeCanvas.drawText(
                "${visual.sideB} $u",
                (rightX + topX) / 2f + 5.dp.toPx(),
                (topY + baseY) / 2f,
                labelPaint
            )
        }
    }
}

@Composable
fun ShapeNetCanvasVisual(
    visual: QuestionVisual.ShapeNetVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 148.dp, height = 92.dp)
            .padding(4.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val stroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)

        fun drawBoxCell(x: Float, y: Float, w: Float, h: Float, fill: Color) {
            drawRect(fill, Offset(x, y), Size(w, h))
            drawRect(GeoNavy, Offset(x, y), Size(w, h), style = stroke)
        }

        when (visual.shapeId.lowercase()) {
            "cube" -> {
                val s = 20.dp.toPx()
                val startX = cx - s * 2f
                val midY = cy - s / 2f
                for (c in 0 until 4) drawBoxCell(startX + c * s, midY, s, s, Color(0xFF81D4FA))
                drawBoxCell(startX + s, midY - s, s, s, Color(0xFFB3E5FC))
                drawBoxCell(startX + s, midY + s, s, s, Color(0xFFB3E5FC))
            }
            "cuboid" -> {
                val rw = 26.dp.toPx()
                val rh = 16.dp.toPx()
                val sq = 16.dp.toPx()
                val startX = cx - rw * 2f
                val midY = cy - rh / 2f
                for (c in 0 until 4) drawBoxCell(startX + c * rw, midY, rw, rh, Color(0xFFA5D6A7))
                drawBoxCell(startX + rw, midY - sq, rw, sq, Color(0xFFC8E6C9))
                drawBoxCell(startX + rw, midY + rh, rw, sq, Color(0xFFC8E6C9))
            }
            "square_pyramid" -> {
                val s = 24.dp.toPx()
                val tlX = cx - s / 2f
                val tlY = cy - s / 2f
                drawBoxCell(tlX, tlY, s, s, Color(0xFFFFE082))
                val tris = listOf(
                    Triple(Offset(tlX, tlY), Offset(tlX + s, tlY), Offset(cx, tlY - s * 0.9f)),
                    Triple(Offset(tlX + s, tlY), Offset(tlX + s, tlY + s), Offset(tlX + s + s * 0.9f, cy)),
                    Triple(Offset(tlX, tlY + s), Offset(tlX + s, tlY + s), Offset(cx, tlY + s + s * 0.9f)),
                    Triple(Offset(tlX, tlY), Offset(tlX, tlY + s), Offset(tlX - s * 0.9f, cy))
                )
                tris.forEach { (a, b, p) ->
                    val path = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(p.x, p.y); close() }
                    drawPath(path, Color(0xFFFFCA28))
                    drawPath(path, GeoNavy, style = stroke)
                }
            }
            "triangular_prism" -> {
                val rw = 22.dp.toPx()
                val rh = 28.dp.toPx()
                val startX = cx - rw * 1.5f
                val topY = cy - rh / 2f
                for (c in 0 until 3) drawBoxCell(startX + c * rw, topY, rw, rh, Color(0xFFFFAB91))
                val topTri = Path().apply {
                    moveTo(startX + rw, topY)
                    lineTo(startX + rw * 2f, topY)
                    lineTo(cx, topY - 18.dp.toPx())
                    close()
                }
                val botTri = Path().apply {
                    moveTo(startX + rw, topY + rh)
                    lineTo(startX + rw * 2f, topY + rh)
                    lineTo(cx, topY + rh + 18.dp.toPx())
                    close()
                }
                drawPath(topTri, Color(0xFFFFCCBC)); drawPath(topTri, GeoNavy, style = stroke)
                drawPath(botTri, Color(0xFFFFCCBC)); drawPath(botTri, GeoNavy, style = stroke)
            }
            else -> { // cylinder
                val rw = 48.dp.toPx()
                val rh = 24.dp.toPx()
                val cr = 13.dp.toPx()
                drawBoxCell(cx - rw / 2f, cy - rh / 2f, rw, rh, Color(0xFF80CBC4))
                drawCircle(Color(0xFFB2DFDB), cr, Offset(cx, cy - rh / 2f - cr))
                drawCircle(GeoNavy, cr, Offset(cx, cy - rh / 2f - cr), style = stroke)
                drawCircle(Color(0xFFB2DFDB), cr, Offset(cx, cy + rh / 2f + cr))
                drawCircle(GeoNavy, cr, Offset(cx, cy + rh / 2f + cr), style = stroke)
            }
        }
    }
}

@Composable
fun CuboidVolumeCanvasVisual(
    visual: QuestionVisual.CuboidVolumeVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(94.dp)
            .padding(horizontal = 6.dp)
    ) {
        val l = visual.length.coerceIn(2, 8)
        val w = visual.width.coerceIn(1, 5)
        val h = visual.height.coerceIn(1, 5)

        val unitPx = if (visual.showUnitCubes) {
            minOf((size.width * 0.42f) / l, (size.height * 0.56f) / h)
        } else {
            minOf((size.width * 0.36f) / l, (size.height * 0.46f) / h)
        }.coerceIn(9.dp.toPx(), 20.dp.toPx())

        val fw = l * unitPx
        val fh = h * unitPx
        val dx = w * unitPx * 0.46f
        val dy = w * unitPx * 0.34f

        val frontLeft = (size.width - (fw + dx)) / 2f
        val frontTop = (size.height - (fh + dy)) / 2f + dy * 0.7f

        val topFace = Path().apply {
            moveTo(frontLeft, frontTop)
            lineTo(frontLeft + dx, frontTop - dy)
            lineTo(frontLeft + fw + dx, frontTop - dy)
            lineTo(frontLeft + fw, frontTop)
            close()
        }
        val rightFace = Path().apply {
            moveTo(frontLeft + fw, frontTop)
            lineTo(frontLeft + fw + dx, frontTop - dy)
            lineTo(frontLeft + fw + dx, frontTop + fh - dy)
            lineTo(frontLeft + fw, frontTop + fh)
            close()
        }
        drawPath(topFace, Color(0xFF81D4FA))
        drawPath(rightFace, Color(0xFF0288D1))
        drawRect(Color(0xFF29B6F6), Offset(frontLeft, frontTop), Size(fw, fh))

        if (visual.showUnitCubes) {
            val gridStroke = 1.dp.toPx()
            val gridColor = GeoNavy.copy(alpha = 0.65f)
            // Front grid
            for (i in 1 until l) {
                val x = frontLeft + i * unitPx
                drawLine(gridColor, Offset(x, frontTop), Offset(x, frontTop + fh), gridStroke)
            }
            for (j in 1 until h) {
                val y = frontTop + j * unitPx
                drawLine(gridColor, Offset(frontLeft, y), Offset(frontLeft + fw, y), gridStroke)
            }
            // Top grid
            val stepDx = dx / w
            val stepDy = dy / w
            for (i in 1 until l) {
                val x = frontLeft + i * unitPx
                drawLine(gridColor, Offset(x, frontTop), Offset(x + dx, frontTop - dy), gridStroke)
            }
            for (k in 1 until w) {
                drawLine(
                    gridColor,
                    Offset(frontLeft + k * stepDx, frontTop - k * stepDy),
                    Offset(frontLeft + fw + k * stepDx, frontTop - k * stepDy),
                    gridStroke
                )
            }
            // Right grid
            for (j in 1 until h) {
                val y = frontTop + j * unitPx
                drawLine(gridColor, Offset(frontLeft + fw, y), Offset(frontLeft + fw + dx, y - dy), gridStroke)
            }
            for (k in 1 until w) {
                drawLine(
                    gridColor,
                    Offset(frontLeft + fw + k * stepDx, frontTop - k * stepDy),
                    Offset(frontLeft + fw + k * stepDx, frontTop + fh - k * stepDy),
                    gridStroke
                )
            }
        }

        val borderStroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
        drawPath(topFace, GeoNavy, style = borderStroke)
        drawPath(rightFace, GeoNavy, style = borderStroke)
        drawRect(GeoNavy, Offset(frontLeft, frontTop), Size(fw, fh), style = borderStroke)

        if (!visual.showUnitCubes) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = GeoNavy.toArgb()
                textAlign = Paint.Align.CENTER
                textSize = 10.sp.toPx()
                typeface = Typeface.DEFAULT_BOLD
            }
            val u = visual.unit
            drawContext.canvas.nativeCanvas.drawText("$l $u", frontLeft + fw / 2f, frontTop + fh + 11.dp.toPx(), paint)
            paint.textAlign = Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText("$h $u", frontLeft - 4.dp.toPx(), frontTop + fh / 2f + 3.dp.toPx(), paint)
            paint.textAlign = Paint.Align.LEFT
            drawContext.canvas.nativeCanvas.drawText(
                "$w $u",
                frontLeft + fw + dx * 0.6f + 4.dp.toPx(),
                frontTop + fh - dy * 0.4f + 8.dp.toPx(),
                paint
            )
        }
    }
}

@Composable
fun ProtractorAngleCanvasVisual(
    visual: QuestionVisual.ProtractorAngleVisual,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .padding(horizontal = 4.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height * 0.84f
        val r = minOf(size.width * 0.42f, size.height * 0.72f)

        // Semi-circle protractor body
        drawArc(
            color = Color(0xFFE1F5FE),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f)
        )
        drawArc(
            color = GeoBlue,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = 1.8.dp.toPx())
        )

        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GeoNavy.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 8.sp.toPx()
            typeface = Typeface.DEFAULT_BOLD
        }

        // Degree ticks every 10°
        for (d in 0..180 step 10) {
            val rad = d * (PI / 180.0)
            val isMajor = d % 30 == 0
            val inner = r - if (isMajor) 8.dp.toPx() else 4.dp.toPx()
            val tx1 = cx + (inner * cos(-rad)).toFloat()
            val ty1 = cy + (inner * sin(-rad)).toFloat()
            val tx2 = cx + (r * cos(-rad)).toFloat()
            val ty2 = cy + (r * sin(-rad)).toFloat()
            drawLine(GeoBlue, Offset(tx1, ty1), Offset(tx2, ty2), strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx())
            if (isMajor) {
                val lblR = r - 14.dp.toPx()
                val labelVal = if (visual.startOnRight) d else (180 - d)
                drawContext.canvas.nativeCanvas.drawText(
                    "$labelVal",
                    cx + (lblR * cos(-rad)).toFloat(),
                    cy + (lblR * sin(-rad)).toFloat() + 3.dp.toPx(),
                    tickPaint
                )
            }
        }

        val deg = visual.degrees.coerceIn(10, 170)
        val rayDeg = if (visual.startOnRight) deg else (180 - deg)
        val baseAngle = if (visual.startOnRight) 0.0 else PI
        val rayRad = rayDeg * (PI / 180.0)
        val rayLen = r * 1.06f

        drawLine(
            color = GeoNavy,
            start = Offset(cx, cy),
            end = Offset(cx + (rayLen * cos(baseAngle)).toFloat(), cy + (rayLen * sin(baseAngle)).toFloat()),
            strokeWidth = 2.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = GeoCoral,
            start = Offset(cx, cy),
            end = Offset(cx + (rayLen * cos(-rayRad)).toFloat(), cy + (rayLen * sin(-rayRad)).toFloat()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(GeoCoral, 3.6.dp.toPx(), Offset(cx, cy))
    }
}
