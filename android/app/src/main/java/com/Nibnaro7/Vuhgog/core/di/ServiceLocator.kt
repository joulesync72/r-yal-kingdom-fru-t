package com.Nibnaro7.Vuhgog.core.di

import android.content.Context
import com.Nibnaro7.Vuhgog.data.local.SurveyPreferences
import com.Nibnaro7.Vuhgog.data.repository.ProgressRepositoryImpl
import com.Nibnaro7.Vuhgog.data.repository.SettingsRepositoryImpl

object ServiceLocator {

    private var factory: AppViewModelFactory? = null

    val viewModelFactory: AppViewModelFactory
        get() = requireNotNull(factory)

    fun init(context: Context) {
        if (factory != null) return
        val preferences = SurveyPreferences(context.applicationContext)
        factory = AppViewModelFactory(
            progressRepository = ProgressRepositoryImpl(preferences),
            settingsRepository = SettingsRepositoryImpl(preferences)
        )
    }
}
