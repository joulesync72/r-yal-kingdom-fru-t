package com.Nibnaro7.Vuhgog.domain.model

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

data class Plot(val col: Int, val row: Int) {
    val label: String
        get() = "${'A' + col}${row + 1}"
}

fun chebyshev(a: Plot, b: Plot): Int = max(abs(a.col - b.col), abs(a.row - b.row))

fun euclidean(a: Plot, b: Plot): Float {
    val dx = (a.col - b.col).toFloat()
    val dy = (a.row - b.row).toFloat()
    return sqrt(dx * dx + dy * dy)
}
