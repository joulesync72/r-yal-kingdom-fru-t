package com.Nibnaro7.Vuhgog.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Nibnaro7.Vuhgog.core.config.GameConfig
import com.Nibnaro7.Vuhgog.domain.model.CatalogueEntry
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety
import com.Nibnaro7.Vuhgog.domain.model.Orchard
import com.Nibnaro7.Vuhgog.domain.model.OrchardSize
import com.Nibnaro7.Vuhgog.domain.model.Plot
import com.Nibnaro7.Vuhgog.domain.model.Reading
import com.Nibnaro7.Vuhgog.domain.model.RoundOutcome
import com.Nibnaro7.Vuhgog.domain.model.RoundResult
import com.Nibnaro7.Vuhgog.domain.model.WIND_BENDS
import com.Nibnaro7.Vuhgog.domain.model.Wind
import com.Nibnaro7.Vuhgog.domain.model.chebyshev
import com.Nibnaro7.Vuhgog.domain.repository.ProgressRepository
import com.Nibnaro7.Vuhgog.domain.repository.SettingsRepository
import com.Nibnaro7.Vuhgog.domain.usecase.GenerateOrchardUseCase
import com.Nibnaro7.Vuhgog.domain.usecase.MarkFruitUseCase
import com.Nibnaro7.Vuhgog.domain.usecase.ScoreRoundUseCase
import com.Nibnaro7.Vuhgog.domain.usecase.TakeReadingUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateOrchard: GenerateOrchardUseCase,
    private val takeReading: TakeReadingUseCase,
    private val markFruit: MarkFruitUseCase,
    private val scoreRound: ScoreRoundUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = eventChannel.receiveAsFlow()

    private var orchard: Orchard? = null
    private var random: Random = Random(0)
    private var shiftInterval: Int = GameConfig.WIND_SHIFT_EARLY
    private var roundKey: String = ""
    private var attempt: Int = 1
    private var bestStreakInRound: Int = 0
    private var idleJob: Job? = null
    private var sweepJob: Job? = null
    private var endJob: Job? = null

    fun prepare(orchardIndex: Int, roundAttempt: Int) {
        val key = "$orchardIndex-$roundAttempt"
        if (roundKey == key && _uiState.value.ready) {
            val state = _uiState.value
            if (!state.finished && state.readingsTaken == 0) armIdleBackstop()
            return
        }
        roundKey = key
        attempt = roundAttempt
        startRound(orchardIndex, roundAttempt)
    }

    fun pause() {
        idleJob?.cancel()
    }

    fun selectPlot(plot: Plot) {
        val state = _uiState.value
        if (!state.ready || state.finished || state.busy || state.marking) return
        _uiState.update { it.copy(selected = if (it.selected == plot) null else plot) }
    }

    fun survey() {
        val state = _uiState.value
        val target = state.selected
        val grove = orchard
        if (!state.canSurvey || target == null || grove == null) return

        val cold = state.cells.any { cell ->
            (cell.status == CellStatus.READ || cell.status == CellStatus.COLD_READ) &&
                chebyshev(cell.plot, target) <= 1
        }
        val cost = if (cold) GameConfig.COLD_TRAIL_COST else GameConfig.READING_COST
        val named = state.cells.filter { it.status == CellStatus.NAMED }
            .mapNotNull { it.variety }
            .toSet()
        val reading = takeReading(target, grove.trees, named, state.wind)
        val entry = Reading(
            plot = target,
            bearingDeg = reading.displayedBearingDeg,
            strength01 = reading.strength01,
            windStamp = state.wind.stamp,
            coldTrail = cold
        )
        val nextCells = state.cells.map { cell ->
            if (cell.plot == target && cell.status != CellStatus.NAMED &&
                cell.status != CellStatus.WRONG
            ) {
                cell.copy(
                    status = if (cold) CellStatus.COLD_READ else CellStatus.READ,
                    bearingDeg = reading.displayedBearingDeg
                )
            } else {
                cell
            }
        }
        var wind = state.wind
        var untilShift = state.readingsUntilShift - 1
        if (untilShift <= 0) {
            wind = rollWind(state.wind.stamp + 1)
            untilShift = shiftInterval
        }

        idleJob?.cancel()
        _uiState.update {
            it.copy(
                cells = nextCells,
                playerPlot = target,
                charges = (it.charges - cost).coerceAtLeast(0),
                strikes = if (cold) it.strikes + 1 else it.strikes,
                streak = if (cold) 0 else it.streak,
                entries = (listOf(entry) + it.entries).take(GameConfig.NOTEBOOK_LIMIT),
                readingsTaken = it.readingsTaken + 1,
                wind = wind,
                readingsUntilShift = untilShift,
                compassBearing = shortestSweep(it.compassBearing, reading.displayedBearingDeg.toFloat()),
                strength01 = reading.strength01,
                hasReading = true,
                busy = true,
                shakeKey = if (cold) it.shakeKey + 1 else it.shakeKey
            )
        }
        sweepJob?.cancel()
        sweepJob = viewModelScope.launch {
            delay(GameConfig.READING_SWEEP_MS)
            _uiState.update { it.copy(busy = false) }
            evaluateRound()
        }
    }

    fun openTray() {
        val state = _uiState.value
        if (!state.canMark) return
        _uiState.update { it.copy(marking = true) }
    }

    fun closeTray() {
        _uiState.update { it.copy(marking = false) }
    }

    fun mark(variety: FruitVariety) {
        val state = _uiState.value
        val target = state.selected
        val grove = orchard
        if (!state.ready || state.finished || target == null || grove == null) return
        if (state.cells.firstOrNull { it.plot == target }?.status == CellStatus.NAMED) return

        val correct = markFruit(target, variety, grove.trees)
        if (correct) {
            val charges = state.charges + GameConfig.CORRECT_MARK_REFUND
            val streak = state.streak + 1
            bestStreakInRound = maxOf(bestStreakInRound, streak)
            _uiState.update {
                it.copy(
                    cells = it.cells.map { cell ->
                        if (cell.plot == target) {
                            cell.copy(status = CellStatus.NAMED, variety = variety)
                        } else {
                            cell
                        }
                    },
                    charges = charges,
                    streak = streak,
                    namedCount = it.namedCount + 1,
                    score = it.score + scoreRound.markScore(charges, streak),
                    marking = false,
                    selected = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    cells = it.cells.map { cell ->
                        if (cell.plot == target) cell.copy(status = CellStatus.WRONG) else cell
                    },
                    strikes = it.strikes + 1,
                    streak = 0,
                    marking = false,
                    selected = null,
                    shakeKey = it.shakeKey + 1
                )
            }
        }
        idleJob?.cancel()
        evaluateRound()
    }

    fun openNotebook() {
        _uiState.update { it.copy(showNotebook = true) }
    }

    fun closeNotebook() {
        _uiState.update { it.copy(showNotebook = false) }
    }

    fun openPause() {
        _uiState.update { it.copy(showPause = true) }
    }

    fun closePause() {
        _uiState.update { it.copy(showPause = false) }
    }

    private fun startRound(orchardIndex: Int, roundAttempt: Int) {
        idleJob?.cancel()
        sweepJob?.cancel()
        endJob?.cancel()
        while (eventChannel.tryReceive().isSuccess) {
            continue
        }
        bestStreakInRound = 0
        val settings = settingsRepository.settings.value
        val royal = settings.orchardSize == OrchardSize.ROYAL
        val cols = if (royal) GameConfig.ROYAL_COLS else GameConfig.SMALL_COLS
        val rows = if (royal) GameConfig.ROYAL_ROWS else GameConfig.SMALL_ROWS
        val baseCharges = if (royal) GameConfig.ROYAL_CHARGES else GameConfig.SMALL_CHARGES
        val charges = scoreRound.startingCharges(baseCharges, orchardIndex)
        shiftInterval = scoreRound.windShiftInterval(orchardIndex)

        val grove = generateOrchard(cols, rows, orchardIndex, roundAttempt)
        orchard = grove
        random = Random(grove.seed)

        val cells = buildList {
            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    add(CellState(Plot(col, row)))
                }
            }
        }
        _uiState.value = GameUiState(
            ready = true,
            orchardIndex = orchardIndex,
            cols = cols,
            rows = rows,
            cells = cells,
            playerPlot = grove.start,
            charges = charges,
            maxCharges = charges,
            wind = rollWind(1),
            readingsUntilShift = shiftInterval,
            bearingDisplay = settings.bearingDisplay,
            gridLabels = settings.gridLabels
        )
        armIdleBackstop()
    }

    private fun armIdleBackstop() {
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            delay(GameConfig.IDLE_BACKSTOP_MS)
            if (_uiState.value.readingsTaken == 0) finishRound(RoundOutcome.COLD)
        }
    }

    private fun rollWind(stamp: Int): Wind = Wind(
        directionIndex = random.nextInt(8),
        bendDeg = WIND_BENDS[random.nextInt(WIND_BENDS.size)],
        stamp = stamp
    )

    private fun shortestSweep(current: Float, target: Float): Float {
        var delta = (target - (current % 360f)) % 360f
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        return current + delta
    }

    private fun evaluateRound() {
        val state = _uiState.value
        if (state.finished) return
        when {
            state.namedCount >= GameConfig.VARIETY_COUNT -> finishRound(RoundOutcome.CATALOGUED)
            state.strikes >= GameConfig.MAX_STRIKES -> finishRound(RoundOutcome.STRIKES)
            state.charges <= 0 -> finishRound(RoundOutcome.CHARGES)
        }
    }

    private fun finishRound(outcome: RoundOutcome) {
        if (_uiState.value.finished) return
        idleJob?.cancel()
        _uiState.update { it.copy(finished = true, marking = false, busy = false) }
        endJob = viewModelScope.launch {
            delay(GameConfig.ROUND_FLOURISH_MS)
            val result = buildResult(outcome)
            progressRepository.update { stored ->
                stored.copy(
                    bestScore = maxOf(stored.bestScore, result.score),
                    bestStreak = maxOf(stored.bestStreak, result.bestStreak),
                    orchardsCleared = stored.orchardsCleared +
                        if (outcome == RoundOutcome.CATALOGUED) 1 else 0,
                    catalogued = stored.catalogued + result.catalogue
                        .filter { it.named }
                        .map { it.variety }
                )
            }
            eventChannel.send(GameEvent.Finished(result))
        }
    }

    private fun buildResult(outcome: RoundOutcome): RoundResult {
        val state = _uiState.value
        val grove = orchard
        val namedVarieties = state.cells.filter { it.status == CellStatus.NAMED }
            .mapNotNull { it.variety }
            .toSet()
        val catalogue = FruitVariety.entries.map { variety ->
            CatalogueEntry(
                variety = variety,
                named = variety in namedVarieties,
                plotLabel = grove?.plotOf(variety)?.label.orEmpty()
            )
        }
        val bonus = if (outcome == RoundOutcome.CATALOGUED) scoreRound.surveyBonus() else 0
        return RoundResult(
            outcome = outcome,
            score = state.score + bonus,
            namedCount = namedVarieties.size,
            readingsUsed = state.readingsTaken,
            bestStreak = bestStreakInRound,
            orchardIndex = state.orchardIndex,
            nextOrchardIndex = if (outcome == RoundOutcome.CATALOGUED) {
                state.orchardIndex + 1
            } else {
                state.orchardIndex
            },
            attempt = attempt,
            catalogue = catalogue
        )
    }
}
