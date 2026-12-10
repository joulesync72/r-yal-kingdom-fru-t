package com.Nibnaro7.Vuhgog.domain.model

data class SurveyProgress(
    val bestScore: Int = 0,
    val bestStreak: Int = 0,
    val orchardsCleared: Int = 0,
    val catalogued: Set<FruitVariety> = emptySet()
)
