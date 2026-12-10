package com.Nibnaro7.Vuhgog.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

enum class ButtonGlyph { TRIANGLE, DIAMOND, CHECK }

@Composable
fun GlyphMark(
    glyph: ButtonGlyph,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        when (glyph) {
            ButtonGlyph.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(width * 0.22f, height * 0.12f)
                    lineTo(width * 0.86f, height * 0.5f)
                    lineTo(width * 0.22f, height * 0.88f)
                    close()
                }
                drawPath(path = path, color = tint)
            }

            ButtonGlyph.DIAMOND -> {
                val path = Path().apply {
                    moveTo(width * 0.5f, 0f)
                    lineTo(width * 0.78f, height * 0.5f)
                    lineTo(width * 0.5f, height)
                    lineTo(width * 0.22f, height * 0.5f)
                    close()
                }
                drawPath(path = path, color = tint)
                drawCircle(
                    color = tint,
                    radius = width * 0.46f,
                    center = Offset(width * 0.5f, height * 0.5f),
                    style = Stroke(width = width * 0.08f)
                )
            }

            ButtonGlyph.CHECK -> {
                drawLine(
                    color = tint,
                    start = Offset(width * 0.14f, height * 0.52f),
                    end = Offset(width * 0.42f, height * 0.82f),
                    strokeWidth = width * 0.12f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(width * 0.42f, height * 0.82f),
                    end = Offset(width * 0.86f, height * 0.18f),
                    strokeWidth = width * 0.12f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
