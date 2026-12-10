package com.Nibnaro7.Vuhgog.domain.repository

import com.Nibnaro7.Vuhgog.domain.model.SurveySettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<SurveySettings>

    suspend fun update(transform: (SurveySettings) -> SurveySettings)
}
