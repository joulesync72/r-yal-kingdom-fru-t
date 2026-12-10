package com.Nibnaro7.Vuhgog.domain.usecase

import com.Nibnaro7.Vuhgog.core.config.GameConfig
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety
import com.Nibnaro7.Vuhgog.domain.model.Plot
import com.Nibnaro7.Vuhgog.domain.model.Tree
import com.Nibnaro7.Vuhgog.domain.model.Wind
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.sqrt

data class ScentReading(
    val trueBearingDeg: Int,
    val displayedBearingDeg: Int,
    val strength01: Float
)

class TakeReadingUseCase {

    operator fun invoke(
        from: Plot,
        trees: List<Tree>,
        named: Set<FruitVariety>,
        wind: Wind
    ): ScentReading {
        var vx = 0f
        var vy = 0f
        trees.forEach { tree ->
            if (tree.variety in named) return@forEach
            val dx = (tree.plot.col - from.col).toFloat()
            val dy = (tree.plot.row - from.row).toFloat()
            val distance = sqrt(dx * dx + dy * dy)
            if (distance <= 0f) return@forEach
            val aroma = GameConfig.AROMA_BASE / (1f + distance * distance)
            vx += aroma * dx / distance
            vy += aroma * dy / distance
        }
        val magnitude = sqrt(vx * vx + vy * vy)
        val trueBearing = normalise(Math.toDegrees(atan2(vx.toDouble(), -vy.toDouble())).toFloat())
        val displayed = normalise(trueBearing + wind.bendDeg)
        return ScentReading(
            trueBearingDeg = trueBearing.toInt(),
            displayedBearingDeg = displayed.toInt(),
            strength01 = min(1f, magnitude / GameConfig.STRENGTH_NORMALISER)
        )
    }

    private fun normalise(degrees: Float): Float {
        var value = degrees % 360f
        if (value < 0f) value += 360f
        return value
    }
}
