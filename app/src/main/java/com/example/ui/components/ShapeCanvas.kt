package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.puzzle.ShapeKind
import com.example.data.puzzle.ShapeSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ShapeFigure(
    spec: ShapeSpec,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val minDim = min(size.width, size.height)
        val radius = minDim * 0.36f
        val center = Offset(size.width / 2f, size.height / 2f)
        val strokeWidth = minDim * 0.09f
        val style = if (spec.outlined) {
            Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        } else {
            Fill
        }

        rotate(degrees = spec.rotationDeg, pivot = center) {
            when (spec.kind) {
                ShapeKind.CIRCLE -> {
                    drawCircle(
                        color = spec.color,
                        radius = radius,
                        center = center,
                        style = style
                    )
                }

                ShapeKind.SQUARE -> {
                    val side = radius * 1.7f
                    drawRoundRect(
                        color = spec.color,
                        topLeft = Offset(center.x - side / 2f, center.y - side / 2f),
                        size = Size(side, side),
                        cornerRadius = CornerRadius(minDim * 0.08f, minDim * 0.08f),
                        style = style
                    )
                }

                ShapeKind.DIAMOND -> {
                    val path = Path().apply {
                        moveTo(center.x, center.y - radius * 1.1f)
                        lineTo(center.x + radius * 0.9f, center.y)
                        lineTo(center.x, center.y + radius * 1.1f)
                        lineTo(center.x - radius * 0.9f, center.y)
                        close()
                    }
                    drawPath(path = path, color = spec.color, style = style)
                }

                ShapeKind.TRIANGLE -> {
                    drawPath(
                        path = regularPolygonPath(center, radius * 1.08f, 3, startAngleDeg = -90f),
                        color = spec.color,
                        style = style
                    )
                }

                ShapeKind.PENTAGON -> {
                    drawPath(
                        path = regularPolygonPath(center, radius * 1.05f, 5, startAngleDeg = -90f),
                        color = spec.color,
                        style = style
                    )
                }

                ShapeKind.HEXAGON -> {
                    drawPath(
                        path = regularPolygonPath(center, radius * 1.05f, 6, startAngleDeg = -90f),
                        color = spec.color,
                        style = style
                    )
                }

                ShapeKind.STAR -> {
                    drawPath(
                        path = starPath(center, outerRadius = radius * 1.12f, innerRadius = radius * 0.48f),
                        color = spec.color,
                        style = style
                    )
                }

                ShapeKind.ARROW -> {
                    val w = radius * 0.42f
                    val headW = radius * 0.92f
                    val path = Path().apply {
                        moveTo(center.x, center.y - radius * 1.05f)
                        lineTo(center.x + headW, center.y - radius * 0.05f)
                        lineTo(center.x + w, center.y - radius * 0.05f)
                        lineTo(center.x + w, center.y + radius * 1.0f)
                        lineTo(center.x - w, center.y + radius * 1.0f)
                        lineTo(center.x - w, center.y - radius * 0.05f)
                        lineTo(center.x - headW, center.y - radius * 0.05f)
                        close()
                    }
                    drawPath(path = path, color = spec.color, style = style)
                }
            }
        }
    }
}

private fun regularPolygonPath(
    center: Offset,
    radius: Float,
    sides: Int,
    startAngleDeg: Float
): Path {
    val path = Path()
    for (i in 0 until sides) {
        val angleRad = (startAngleDeg + (360f / sides) * i) * (PI / 180.0)
        val x = center.x + (radius * cos(angleRad)).toFloat()
        val y = center.y + (radius * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun starPath(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    points: Int = 5
): Path {
    val path = Path()
    val totalVertices = points * 2
    for (i in 0 until totalVertices) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angleRad = (-90f + (360f / totalVertices) * i) * (PI / 180.0)
        val x = center.x + (r * cos(angleRad)).toFloat()
        val y = center.y + (r * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
