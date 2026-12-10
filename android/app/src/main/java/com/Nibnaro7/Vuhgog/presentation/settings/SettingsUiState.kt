package com.Nibnaro7.Vuhgog.presentation.settings

import com.Nibnaro7.Vuhgog.domain.model.BearingDisplay
import com.Nibnaro7.Vuhgog.domain.model.OrchardSize

data class SettingsUiState(
    val bearingDisplay: BearingDisplay = BearingDisplay.POINTS,
    val gridLabels: Boolean = true,
    val orchardSize: OrchardSize = OrchardSize.SMALL
)
