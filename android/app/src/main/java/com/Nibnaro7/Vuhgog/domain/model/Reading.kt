package com.Nibnaro7.Vuhgog.domain.model

enum class ScentStrength { WEAK, CLEAR, STRONG }

data class Reading(
    val plot: Plot,
    val bearingDeg: Int,
    val strength01: Float,
    val windStamp: Int,
    val coldTrail: Boolean
) {
    val strength: ScentStrength
        get() = when {
            strength01 >= 0.66f -> ScentStrength.STRONG
            strength01 >= 0.33f -> ScentStrength.CLEAR
            else -> ScentStrength.WEAK
        }
}
