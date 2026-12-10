package com.Nibnaro7.Vuhgog.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.Nibnaro7.Vuhgog.core.theme.Brass
import com.Nibnaro7.Vuhgog.core.theme.Sage
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.core.theme.Terracotta
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CompassRose(
    bearingDeg: Float,
    strength01: Float,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val sweep by animateFloatAsState(
        targetValue = bearingDeg,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
    )
    val arc by animateFloatAsState(
        targetValue = strength01,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
    )
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val middle = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Sage.copy(alpha = 0.14f), Sage.copy(alpha = 0f)),
                center = middle,
                radius = radius
            ),
            radius = radius,
            center = middle
        )
        drawCircle(
            color = Brass.copy(alpha = 0.85f),
            radius = radius - 2.dp.toPx(),
            center = middle,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = Brass.copy(alpha = 0.3f),
            radius = radius - 12.dp.toPx(),
            center = middle,
            style = Stroke(width = 1.dp.toPx())
        )
        drawTicks(middle, radius)
        if (arc > 0.02f) {
            val inset = 8.dp.toPx()
            drawArc(
                color = Sage.copy(alpha = 0.6f),
                startAngle = -90f,
                sweepAngle = arc * 300f,
                useCenter = false,
                topLeft = Offset(middle.x - radius + inset, middle.y - radius + inset),
                size = Size((radius - inset) * 2f, (radius - inset) * 2f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        if (active) {
            rotate(degrees = sweep, pivot = middle) {
                val head = Path().apply {
                    moveTo(middle.x, middle.y - radius + 18.dp.toPx())
                    lineTo(middle.x - 7.dp.toPx(), middle.y + 2.dp.toPx())
                    lineTo(middle.x + 7.dp.toPx(), middle.y + 2.dp.toPx())
                    close()
                }
                drawPath(path = head, color = Terracotta)
                val tail = Path().apply {
                    moveTo(middle.x, middle.y + radius - 24.dp.toPx())
                    lineTo(middle.x - 6.dp.toPx(), middle.y - 2.dp.toPx())
                    lineTo(middle.x + 6.dp.toPx(), middle.y - 2.dp.toPx())
                    close()
                }
                drawPath(path = tail, color = TextSecondary.copy(alpha = 0.7f))
            }
        }
        drawCircle(color = Brass, radius = 4.dp.toPx(), center = middle)
    }
}

private fun DrawScope.drawTicks(middle: Offset, radius: Float) {
    val outer = radius - 4.dp.toPx()
    for (index in 0 until 16) {
        val major = index % 4 == 0
        val angle = Math.toRadians(index * 22.5)
        val length = if (major) 10.dp.toPx() else 5.dp.toPx()
        val dx = sin(angle).toFloat()
        val dy = -cos(angle).toFloat()
        drawLine(
            color = Brass.copy(alpha = if (major) 0.9f else 0.4f),
            start = Offset(middle.x + dx * outer, middle.y + dy * outer),
            end = Offset(middle.x + dx * (outer - length), middle.y + dy * (outer - length)),
            strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
