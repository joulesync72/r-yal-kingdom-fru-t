package com.Nibnaro7.Vuhgog.domain.usecase

import com.Nibnaro7.Vuhgog.core.config.GameConfig
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety
import com.Nibnaro7.Vuhgog.domain.model.Orchard
import com.Nibnaro7.Vuhgog.domain.model.Plot
import com.Nibnaro7.Vuhgog.domain.model.Tree
import com.Nibnaro7.Vuhgog.domain.model.chebyshev
import com.Nibnaro7.Vuhgog.domain.model.euclidean
import kotlin.math.sqrt
import kotlin.random.Random

class GenerateOrchardUseCase(private val fallbackPlots: (Int, Int) -> List<Plot>) {

    operator fun invoke(cols: Int, rows: Int, orchardIndex: Int, attempt: Int): Orchard {
        val seed = orchardIndex.toLong() * 7919L xor (attempt.toLong() * 104729L)
        val random = Random(seed)
        val start = Plot(cols / 2, rows / 2)
        repeat(GameConfig.GENERATION_ATTEMPTS) {
            val plots = scatter(random, cols, rows, start)
            if (plots != null && isSolvable(plots, cols, rows, start)) {
                return Orchard(cols, rows, assign(plots, random), start, seed, true)
            }
        }
        val fallback = fallbackPlots(cols, rows)
        return Orchard(cols, rows, assign(fallback, random), start, seed, false)
    }

    private fun assign(plots: List<Plot>, random: Random): List<Tree> {
        val varieties = FruitVariety.entries.toList().shuffled(random)
        return plots.mapIndexed { index, plot -> Tree(varieties[index], plot) }
    }

    private fun scatter(random: Random, cols: Int, rows: Int, start: Plot): List<Plot>? {
        val candidates = buildList {
            for (col in 0 until cols) {
                for (row in 0 until rows) {
                    val plot = Plot(col, row)
                    if (plot != start) add(plot)
                }
            }
        }.shuffled(random)
        val chosen = mutableListOf<Plot>()
        candidates.forEach { plot ->
            if (chosen.size < GameConfig.VARIETY_COUNT &&
                chosen.all { chebyshev(it, plot) >= 2 }
            ) {
                chosen.add(plot)
            }
        }
        return if (chosen.size == GameConfig.VARIETY_COUNT) chosen else null
    }

    private fun isSolvable(plots: List<Plot>, cols: Int, rows: Int, start: Plot): Boolean {
        if (start in plots) return false
        val free = buildList {
            for (col in 0 until cols) {
                for (row in 0 until rows) {
                    val plot = Plot(col, row)
                    if (plot !in plots) add(plot)
                }
            }
        }
        val isolated = plots.all { tree -> isolationStations(tree, plots, free) >= GameConfig.ISOLATION_STATIONS }
        if (!isolated) return false
        return surveyStations(free) >= GameConfig.SURVEY_STATIONS
    }

    private fun isolationStations(tree: Plot, plots: List<Plot>, free: List<Plot>): Int =
        free.count { station ->
            val distance = euclidean(station, tree)
            if (distance <= 0f || distance > GameConfig.ISOLATION_RADIUS) {
                false
            } else {
                val magnitude = blendedMagnitude(station, plots)
                val share = GameConfig.AROMA_BASE / (1f + distance * distance)
                magnitude > 0f && share / magnitude >= GameConfig.ISOLATION_SHARE
            }
        }

    private fun blendedMagnitude(from: Plot, plots: List<Plot>): Float {
        var vx = 0f
        var vy = 0f
        plots.forEach { plot ->
            val dx = (plot.col - from.col).toFloat()
            val dy = (plot.row - from.row).toFloat()
            val distance = sqrt(dx * dx + dy * dy)
            if (distance > 0f) {
                val aroma = GameConfig.AROMA_BASE / (1f + distance * distance)
                vx += aroma * dx / distance
                vy += aroma * dy / distance
            }
        }
        return sqrt(vx * vx + vy * vy)
    }

    private fun surveyStations(free: List<Plot>): Int {
        val spread = mutableListOf<Plot>()
        free.forEach { plot ->
            if (spread.all { chebyshev(it, plot) >= GameConfig.STATION_SPACING }) spread.add(plot)
        }
        return spread.size
    }
}
