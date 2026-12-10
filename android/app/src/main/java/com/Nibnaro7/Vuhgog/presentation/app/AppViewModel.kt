package com.Nibnaro7.Vuhgog.presentation.app

import androidx.lifecycle.ViewModel
import com.Nibnaro7.Vuhgog.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val backStack = ArrayDeque<Screen>()

    private var session = 0

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current !is Screen.Splash) backStack.addLast(current)
        _screen.value = target
    }

    fun replace(target: Screen) {
        _screen.value = target
    }

    fun startGame(orchardIndex: Int) {
        session += 1
        navigate(Screen.Game(orchardIndex, session))
    }

    fun restartGame(orchardIndex: Int) {
        session += 1
        replace(Screen.Game(orchardIndex, session))
    }

    fun toMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun canGoBack(): Boolean = backStack.isNotEmpty()

    fun back() {
        if (backStack.isEmpty()) return
        _screen.value = backStack.removeLast()
    }
}
