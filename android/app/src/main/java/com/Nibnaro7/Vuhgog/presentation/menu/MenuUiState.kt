package com.Nibnaro7.Vuhgog.presentation.menu

import com.Nibnaro7.Vuhgog.domain.model.FruitVariety

data class MenuUiState(
    val bestScore: Int = 0,
    val bestStreak: Int = 0,
    val orchardsCleared: Int = 0,
    val catalogued: Set<FruitVariety> = emptySet()
)
