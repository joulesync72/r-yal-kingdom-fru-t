package com.Nibnaro7.Vuhgog.data.repository

import com.Nibnaro7.Vuhgog.data.local.SurveyPreferences
import com.Nibnaro7.Vuhgog.domain.model.SurveyProgress
import com.Nibnaro7.Vuhgog.domain.repository.ProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class ProgressRepositoryImpl(
    private val preferences: SurveyPreferences
) : ProgressRepository {

    private val state = MutableStateFlow(preferences.readProgress())

    override val progress: StateFlow<SurveyProgress> = state.asStateFlow()

    override suspend fun update(transform: (SurveyProgress) -> SurveyProgress) {
        val updated = transform(state.value)
        state.value = updated
        withContext(Dispatchers.IO) { preferences.writeProgress(updated) }
    }
}
