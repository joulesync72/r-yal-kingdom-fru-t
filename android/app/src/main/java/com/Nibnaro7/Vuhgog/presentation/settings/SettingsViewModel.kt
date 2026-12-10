package com.Nibnaro7.Vuhgog.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Nibnaro7.Vuhgog.domain.model.BearingDisplay
import com.Nibnaro7.Vuhgog.domain.model.OrchardSize
import com.Nibnaro7.Vuhgog.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = settingsRepository.settings
        .map { settings ->
            SettingsUiState(
                bearingDisplay = settings.bearingDisplay,
                gridLabels = settings.gridLabels,
                orchardSize = settings.orchardSize
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsUiState()
        )

    fun setBearingDisplay(display: BearingDisplay) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(bearingDisplay = display) }
        }
    }

    fun setGridLabels(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(gridLabels = enabled) }
        }
    }

    fun setOrchardSize(size: OrchardSize) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(orchardSize = size) }
        }
    }
}
