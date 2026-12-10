package com.Nibnaro7.Vuhgog.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.Nibnaro7.Vuhgog.core.theme.Brass

@Composable
fun WindArrow(
    directionDeg: Float,
    modifier: Modifier = Modifier,
    tint: Color = Brass
) {
    val rotation by animateFloatAsState(
        targetValue = directionDeg,
        animationSpec = tween(durationMillis = 500)
    )
    Canvas(modifier = modifier) {
        val middle = Offset(size.width / 2f, size.height / 2f)
        val reach = size.minDimension / 2f
        rotate(degrees = rotation, pivot = middle) {
            drawLine(
                color = tint,
                start = Offset(middle.x, middle.y + reach),
                end = Offset(middle.x, middle.y - reach + 3.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            val head = Path().apply {
                moveTo(middle.x, middle.y - reach)
                lineTo(middle.x - 4.dp.toPx(), middle.y - reach + 6.dp.toPx())
                lineTo(middle.x + 4.dp.toPx(), middle.y - reach + 6.dp.toPx())
                close()
            }
            drawPath(path = head, color = tint)
        }
    }
}
