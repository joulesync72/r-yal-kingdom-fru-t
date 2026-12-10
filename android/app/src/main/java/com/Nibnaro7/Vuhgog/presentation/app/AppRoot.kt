package com.Nibnaro7.Vuhgog.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Nibnaro7.Vuhgog.core.di.ServiceLocator
import com.Nibnaro7.Vuhgog.core.navigation.Screen
import com.Nibnaro7.Vuhgog.core.theme.DarkGround
import com.Nibnaro7.Vuhgog.presentation.game.GameScreen
import com.Nibnaro7.Vuhgog.presentation.gameover.GameOverScreen
import com.Nibnaro7.Vuhgog.presentation.menu.MenuScreen
import com.Nibnaro7.Vuhgog.presentation.rules.RulesPanel
import com.Nibnaro7.Vuhgog.presentation.settings.SettingsPanel
import com.Nibnaro7.Vuhgog.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val navigator: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val screen by navigator.screen.collectAsStateWithLifecycle()

    BackHandler(enabled = screen !is Screen.Menu && screen !is Screen.Splash) {
        if (navigator.canGoBack()) navigator.back() else navigator.toMenu()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkGround)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(320)) + slideInVertically { height -> height / 12 })
                    .togetherWith(fadeOut(tween(240)))
            },
            label = "orchardScreens"
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { navigator.replace(Screen.Menu) }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { navigator.startGame(orchardIndex = 1) },
                    onRules = { navigator.navigate(Screen.Rules) },
                    onSettings = { navigator.navigate(Screen.Settings) }
                )

                is Screen.Rules -> RulesPanel(onMenu = { navigator.toMenu() })

                is Screen.Settings -> SettingsPanel(onMenu = { navigator.toMenu() })

                is Screen.Game -> GameScreen(
                    orchardIndex = current.orchardIndex,
                    attempt = current.attempt,
                    onFinished = { result -> navigator.replace(Screen.GameOver(result)) },
                    onMenu = { navigator.toMenu() }
                )

                is Screen.GameOver -> GameOverScreen(
                    result = current.result,
                    onPlayAgain = {
                        navigator.restartGame(current.result.nextOrchardIndex)
                    },
                    onMenu = { navigator.toMenu() }
                )
            }
        }
    }
}
