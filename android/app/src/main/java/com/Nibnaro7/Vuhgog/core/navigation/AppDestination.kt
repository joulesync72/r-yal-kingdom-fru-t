package com.Nibnaro7.Vuhgog.core.navigation

import com.Nibnaro7.Vuhgog.domain.model.RoundResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val orchardIndex: Int, val attempt: Int) : Screen

    data class GameOver(val result: RoundResult) : Screen

    data object Rules : Screen

    data object Settings : Screen
}
