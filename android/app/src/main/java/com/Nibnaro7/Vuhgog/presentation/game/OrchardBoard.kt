package com.Nibnaro7.Vuhgog.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.Nibnaro7.Vuhgog.core.theme.Brass
import com.Nibnaro7.Vuhgog.core.theme.Hairline
import com.Nibnaro7.Vuhgog.core.theme.OakFrame
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBoard
import com.Nibnaro7.Vuhgog.core.theme.ParchmentSurface
import com.Nibnaro7.Vuhgog.core.theme.Sage
import com.Nibnaro7.Vuhgog.core.theme.Terracotta
import com.Nibnaro7.Vuhgog.core.theme.TextMuted
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.core.ui.varietyName
import com.Nibnaro7.Vuhgog.core.ui.varietySprite
import com.Nibnaro7.Vuhgog.domain.model.Plot
import kotlin.math.floor

private val BOARD_PAD = 8.dp
private val BOARD_BORDER = 2.dp
private val BOARD_MAX = 360.dp

@Composable
fun OrchardBoard(
    state: GameUiState,
    onSelect: (Plot) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val frame = BOARD_PAD + BOARD_BORDER
        val available = min(min(maxWidth, maxHeight), BOARD_MAX)
        val span = maxOf(state.cols, state.rows)
        val cell: Dp = floor(((available - frame * 2f) / span).value).dp
        val boardWidth = cell * state.cols + frame * 2f
        val boardHeight = cell * state.rows + frame * 2f
        Surface(
            modifier = Modifier
                .width(boardWidth)
                .height(boardHeight),
            shape = RoundedCornerShape(20.dp),
            color = ParchmentBoard,
            border = BorderStroke(BOARD_BORDER, OakFrame),
            shadowElevation = 12.dp
        ) {
            Box(modifier = Modifier.padding(BOARD_PAD)) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val pitch = 12.dp.toPx()
                    var start = -size.height
                    while (start < size.width) {
                        drawLine(
                            color = Hairline.copy(alpha = 0.35f),
                            start = Offset(start, 0f),
                            end = Offset(start + size.height, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                        start += pitch
                    }
                }
                Column {
                    for (row in 0 until state.rows) {
                        Row {
                            for (col in 0 until state.cols) {
                                val plot = Plot(col, row)
                                PlotCell(
                                    cell = state.cellAt(plot) ?: CellState(plot),
                                    size = cell,
                                    selected = state.selected == plot,
                                    standing = state.playerPlot == plot,
                                    showLabel = state.gridLabels,
                                    onClick = { onSelect(plot) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlotCell(
    cell: CellState,
    size: Dp,
    selected: Boolean,
    standing: Boolean,
    showLabel: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    val fill = when (cell.status) {
        CellStatus.UNVISITED -> ParchmentSurface
        CellStatus.READ -> ParchmentBoard
        CellStatus.COLD_READ -> ParchmentBoard
        CellStatus.NAMED -> Sage.copy(alpha = 0.16f)
        CellStatus.WRONG -> Terracotta.copy(alpha = 0.14f)
    }
    val outline = when {
        selected -> Brass
        cell.status == CellStatus.NAMED -> Sage
        cell.status == CellStatus.WRONG -> Terracotta
        cell.status == CellStatus.COLD_READ -> Terracotta.copy(alpha = 0.7f)
        else -> Hairline
    }
    val outlineWidth = if (selected || cell.status == CellStatus.NAMED ||
        cell.status == CellStatus.WRONG
    ) {
        2.dp
    } else {
        1.dp
    }
    Box(
        modifier = Modifier
            .size(size)
            .padding(2.dp)
            .clip(shape)
            .background(if (selected) Brass.copy(alpha = 0.12f) else fill)
            .border(outlineWidth, outline, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (cell.status == CellStatus.COLD_READ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    color = Terracotta,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(6.dp.toPx(), 5.dp.toPx())
                        )
                    ),
                    cornerRadius = CornerRadius(10.dp.toPx())
                )
            }
        }
        val bearing = cell.bearingDeg
        if (bearing != null && cell.status != CellStatus.NAMED) {
            Canvas(modifier = Modifier.size(size * 0.5f)) {
                rotate(degrees = bearing.toFloat()) {
                    val middle = Offset(this.size.width / 2f, this.size.height / 2f)
                    val reach = this.size.minDimension / 2f
                    drawLine(
                        color = TextSecondary.copy(alpha = 0.75f),
                        start = Offset(middle.x, middle.y + reach * 0.7f),
                        end = Offset(middle.x, middle.y - reach * 0.7f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    val head = Path().apply {
                        moveTo(middle.x, middle.y - reach)
                        lineTo(middle.x - 3.5.dp.toPx(), middle.y - reach + 6.dp.toPx())
                        lineTo(middle.x + 3.5.dp.toPx(), middle.y - reach + 6.dp.toPx())
                        close()
                    }
                    drawPath(path = head, color = TextSecondary.copy(alpha = 0.75f))
                }
            }
        }
        val revealed = cell.variety
        if (cell.status == CellStatus.NAMED && revealed != null) {
            val revealedName = stringResource(varietyName(revealed))
            Image(
                painter = painterResource(varietySprite(revealed)),
                contentDescription = null,
                modifier = Modifier
                    .size(size - 16.dp)
                    .semantics { contentDescription = revealedName },
                contentScale = ContentScale.Fit
            )
        }
        if (cell.status == CellStatus.WRONG) {
            Canvas(modifier = Modifier.size(size * 0.4f)) {
                drawLine(
                    color = Terracotta,
                    start = Offset(0f, 0f),
                    end = Offset(this.size.width, this.size.height),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Terracotta,
                    start = Offset(this.size.width, 0f),
                    end = Offset(0f, this.size.height),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        if (cell.status == CellStatus.READ || cell.status == CellStatus.COLD_READ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(
                        if (cell.status == CellStatus.COLD_READ) Terracotta else Sage
                    )
            )
        }
        if (standing) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Brass)
            )
        }
        if (showLabel) {
            Text(
                text = cell.plot.label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}
