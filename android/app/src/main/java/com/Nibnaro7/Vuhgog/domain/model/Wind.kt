package com.Nibnaro7.Vuhgog.domain.model

data class Wind(
    val directionIndex: Int,
    val bendDeg: Int,
    val stamp: Int
) {
    val signedBend: String
        get() = if (bendDeg > 0) "+$bendDeg" else "$bendDeg"
}

val WIND_BENDS = listOf(-40, -25, -15, 15, 25, 40)
