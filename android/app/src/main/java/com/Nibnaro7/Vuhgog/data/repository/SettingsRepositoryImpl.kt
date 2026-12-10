package com.Nibnaro7.Vuhgog.data.repository

import com.Nibnaro7.Vuhgog.data.local.SurveyPreferences
import com.Nibnaro7.Vuhgog.domain.model.SurveySettings
import com.Nibnaro7.Vuhgog.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class SettingsRepositoryImpl(
    private val preferences: SurveyPreferences
) : SettingsRepository {

    private val state = MutableStateFlow(preferences.readSettings())

    override val settings: StateFlow<SurveySettings> = state.asStateFlow()

    override suspend fun update(transform: (SurveySettings) -> SurveySettings) {
        val updated = transform(state.value)
        state.value = updated
        withContext(Dispatchers.IO) { preferences.writeSettings(updated) }
    }
}
