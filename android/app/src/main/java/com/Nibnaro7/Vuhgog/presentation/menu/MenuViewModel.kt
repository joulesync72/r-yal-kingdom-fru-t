package com.Nibnaro7.Vuhgog.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Nibnaro7.Vuhgog.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(
    progressRepository: ProgressRepository
) : ViewModel() {

    val uiState: StateFlow<MenuUiState> = progressRepository.progress
        .map { progress ->
            MenuUiState(
                bestScore = progress.bestScore,
                bestStreak = progress.bestStreak,
                orchardsCleared = progress.orchardsCleared,
                catalogued = progress.catalogued
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MenuUiState()
        )
}
