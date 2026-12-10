package com.Nibnaro7.Vuhgog.presentation.game

import com.Nibnaro7.Vuhgog.core.config.GameConfig
import com.Nibnaro7.Vuhgog.domain.model.BearingDisplay
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety
import com.Nibnaro7.Vuhgog.domain.model.Plot
import com.Nibnaro7.Vuhgog.domain.model.Reading
import com.Nibnaro7.Vuhgog.domain.model.RoundResult
import com.Nibnaro7.Vuhgog.domain.model.Wind

enum class CellStatus { UNVISITED, READ, COLD_READ, NAMED, WRONG }

data class CellState(
    val plot: Plot,
    val status: CellStatus = CellStatus.UNVISITED,
    val bearingDeg: Int? = null,
    val variety: FruitVariety? = null
)

data class GameUiState(
    val ready: Boolean = false,
    val orchardIndex: Int = 1,
    val cols: Int = GameConfig.SMALL_COLS,
    val rows: Int = GameConfig.SMALL_ROWS,
    val cells: List<CellState> = emptyList(),
    val playerPlot: Plot = Plot(2, 2),
    val selected: Plot? = null,
    val charges: Int = 0,
    val maxCharges: Int = 0,
    val strikes: Int = 0,
    val namedCount: Int = 0,
    val score: Int = 0,
    val streak: Int = 0,
    val wind: Wind = Wind(0, 0, 0),
    val readingsUntilShift: Int = GameConfig.WIND_SHIFT_EARLY,
    val readingsTaken: Int = 0,
    val entries: List<Reading> = emptyList(),
    val bearingDisplay: BearingDisplay = BearingDisplay.POINTS,
    val gridLabels: Boolean = true,
    val compassBearing: Float = 0f,
    val strength01: Float = 0f,
    val hasReading: Boolean = false,
    val busy: Boolean = false,
    val marking: Boolean = false,
    val showNotebook: Boolean = false,
    val showPause: Boolean = false,
    val shakeKey: Int = 0,
    val finished: Boolean = false
) {
    val canSurvey: Boolean
        get() = ready && !finished && !busy && !marking && selected != null && charges > 0

    val canMark: Boolean
        get() = ready && !finished && !busy && !marking && selected != null &&
            cellAt(selected)?.status != CellStatus.NAMED &&
            cellAt(selected)?.status != CellStatus.WRONG

    fun cellAt(plot: Plot?): CellState? =
        if (plot == null) null else cells.firstOrNull { it.plot == plot }
}

sealed interface GameEvent {
    data class Finished(val result: RoundResult) : GameEvent
}
