package com.Nibnaro7.Vuhgog.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Nibnaro7.Vuhgog.data.sample.FallbackOrchards
import com.Nibnaro7.Vuhgog.domain.repository.ProgressRepository
import com.Nibnaro7.Vuhgog.domain.repository.SettingsRepository
import com.Nibnaro7.Vuhgog.domain.usecase.GenerateOrchardUseCase
import com.Nibnaro7.Vuhgog.domain.usecase.MarkFruitUseCase
import com.Nibnaro7.Vuhgog.domain.usecase.ScoreRoundUseCase
import com.Nibnaro7.Vuhgog.domain.usecase.TakeReadingUseCase
import com.Nibnaro7.Vuhgog.presentation.app.AppViewModel
import com.Nibnaro7.Vuhgog.presentation.game.GameViewModel
import com.Nibnaro7.Vuhgog.presentation.gameover.GameOverViewModel
import com.Nibnaro7.Vuhgog.presentation.menu.MenuViewModel
import com.Nibnaro7.Vuhgog.presentation.settings.SettingsViewModel
import com.Nibnaro7.Vuhgog.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progressRepository)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(settingsRepository)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(progressRepository)
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                progressRepository = progressRepository,
                settingsRepository = settingsRepository,
                generateOrchard = GenerateOrchardUseCase(FallbackOrchards::forSize),
                takeReading = TakeReadingUseCase(),
                markFruit = MarkFruitUseCase(),
                scoreRound = ScoreRoundUseCase()
            )
            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
