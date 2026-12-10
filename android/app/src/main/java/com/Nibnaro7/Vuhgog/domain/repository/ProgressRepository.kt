package com.Nibnaro7.Vuhgog.domain.repository

import com.Nibnaro7.Vuhgog.domain.model.SurveyProgress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val progress: StateFlow<SurveyProgress>

    suspend fun update(transform: (SurveyProgress) -> SurveyProgress)
}
