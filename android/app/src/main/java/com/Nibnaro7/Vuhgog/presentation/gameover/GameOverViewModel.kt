package com.Nibnaro7.Vuhgog.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Nibnaro7.Vuhgog.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GameOverUiState(
    val bestScore: Int = 0,
    val bestStreak: Int = 0,
    val orchardsCleared: Int = 0
)

class GameOverViewModel(
    progressRepository: ProgressRepository
) : ViewModel() {

    val uiState: StateFlow<GameOverUiState> = progressRepository.progress
        .map { progress ->
            GameOverUiState(
                bestScore = progress.bestScore,
                bestStreak = progress.bestStreak,
                orchardsCleared = progress.orchardsCleared
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GameOverUiState()
        )
}
