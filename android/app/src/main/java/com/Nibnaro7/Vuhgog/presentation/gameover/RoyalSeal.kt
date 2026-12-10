package com.Nibnaro7.Vuhgog.presentation.gameover

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.Nibnaro7.Vuhgog.core.theme.Brass
import com.Nibnaro7.Vuhgog.core.theme.BrassLight
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RoyalSeal(score: Int, modifier: Modifier = Modifier) {
    val shown by animateIntAsState(targetValue = score, animationSpec = tween(700))
    Box(
        modifier = modifier.size(112.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(112.dp)) {
            val radius = size.minDimension / 2f
            val middle = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = Brass.copy(alpha = 0.9f),
                radius = radius - 3.dp.toPx(),
                center = middle,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = BrassLight.copy(alpha = 0.6f),
                radius = radius - 11.dp.toPx(),
                center = middle,
                style = Stroke(width = 1.dp.toPx())
            )
            for (index in 0 until 8) {
                val angle = Math.toRadians(index * 45.0)
                val dx = sin(angle).toFloat()
                val dy = -cos(angle).toFloat()
                val outer = radius - 1.dp.toPx()
                drawLine(
                    color = Brass.copy(alpha = 0.7f),
                    start = Offset(middle.x + dx * outer, middle.y + dy * outer),
                    end = Offset(
                        middle.x + dx * (outer - 7.dp.toPx()),
                        middle.y + dy * (outer - 7.dp.toPx())
                    ),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        Text(
            text = shown.toString(),
            style = MaterialTheme.typography.displayMedium,
            color = Brass,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}
