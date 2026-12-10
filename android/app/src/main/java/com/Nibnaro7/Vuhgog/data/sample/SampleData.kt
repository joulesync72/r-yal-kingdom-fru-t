package com.Nibnaro7.Vuhgog.data.sample

import com.Nibnaro7.Vuhgog.domain.model.FruitVariety
import com.Nibnaro7.Vuhgog.domain.model.Plot

object FallbackOrchards {

    private val SMALL_GROVE = listOf(
        Plot(1, 1),
        Plot(3, 0),
        Plot(0, 3),
        Plot(4, 3),
        Plot(2, 4)
    )

    private val ROYAL_GROVE = listOf(
        Plot(1, 1),
        Plot(4, 0),
        Plot(0, 4),
        Plot(5, 3),
        Plot(3, 5)
    )

    fun forSize(cols: Int, rows: Int): List<Plot> =
        if (cols >= 6 && rows >= 6) ROYAL_GROVE else SMALL_GROVE
}

object SampleData {

    val royalVarieties: List<FruitVariety> = FruitVariety.entries.toList()

    val compassPoints: List<Int> = listOf(0, 45, 90, 135, 180, 225, 270, 315)
}
