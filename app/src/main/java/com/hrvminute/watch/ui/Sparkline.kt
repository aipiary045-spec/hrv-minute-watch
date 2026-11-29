package com.hrvminute.watch.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.MaterialTheme

/**
 * Minimal RMSSD trend line. [values] are ordered oldest to newest.
 */
@Composable
fun RmssdSparkline(values: List<Float>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colors.primary
    val dotColor = MaterialTheme.colors.primary
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas

        val min = values.min()
        val max = values.max()
        val span = (max - min).takeIf { it > 0.5f } ?: 1f
        val stroke = 2.dp.toPx()
        val verticalPadding = 4.dp.toPx()
        val usableHeight = (size.height - verticalPadding * 2).coerceAtLeast(1f)
        val stepX = size.width / (values.size - 1)

        val points = values.mapIndexed { index, value ->
            val x = index * stepX
            val y = verticalPadding + (1f - ((value - min) / span)) * usableHeight
            Offset(x, y)
        }

        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        points.forEach { point ->
            drawCircle(color = dotColor, radius = 2.5.dp.toPx(), center = point)
        }
    }
}
