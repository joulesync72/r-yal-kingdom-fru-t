package com.Nibnaro7.Vuhgog.presentation.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Nibnaro7.Vuhgog.R
import com.Nibnaro7.Vuhgog.core.config.GameConfig
import com.Nibnaro7.Vuhgog.core.di.ServiceLocator
import com.Nibnaro7.Vuhgog.core.theme.Hairline
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBase
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBoard
import com.Nibnaro7.Vuhgog.core.theme.ParchmentSurface
import com.Nibnaro7.Vuhgog.core.theme.Terracotta
import com.Nibnaro7.Vuhgog.core.theme.TextPrimary
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.core.ui.ButtonGlyph
import com.Nibnaro7.Vuhgog.core.ui.CompassRose
import com.Nibnaro7.Vuhgog.core.ui.PrimaryButton
import com.Nibnaro7.Vuhgog.core.ui.ScreenBackground
import com.Nibnaro7.Vuhgog.core.ui.SecondaryButton
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety
import com.Nibnaro7.Vuhgog.domain.model.RoundResult
import com.Nibnaro7.Vuhgog.presentation.dialog.NotebookDialog
import com.Nibnaro7.Vuhgog.presentation.dialog.PauseDialog
import kotlin.math.abs

@Composable
fun GameScreen(
    orchardIndex: Int,
    attempt: Int,
    onFinished: (RoundResult) -> Unit,
    onMenu: () -> Unit,
    viewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(orchardIndex, attempt) {
        viewModel.prepare(orchardIndex, attempt)
    }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onFinished(event.result)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.pause() }
    }

    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.shakeKey) {
        if (state.shakeKey > 0) {
            shake.snapTo(0f)
            shake.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = GameConfig.SHAKE_MS
                    0f at 0
                    6f at 60
                    -6f at 120
                    4f at 180
                    -3f at 240
                    0f at GameConfig.SHAKE_MS
                }
            )
        }
    }

    ScreenBackground(
        overlay = listOf(
            ParchmentBase.copy(alpha = 0.90f),
            ParchmentSurface.copy(alpha = 0.95f),
            ParchmentBoard.copy(alpha = 0.98f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                state = state,
                onPause = { viewModel.openPause() },
                onNotebook = { viewModel.openNotebook() }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .graphicsLayer { translationX = shake.value * density },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                CompassRose(
                    bearingDeg = state.compassBearing,
                    strength01 = state.strength01,
                    active = state.hasReading,
                    modifier = Modifier.size(92.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OrchardBoard(
                    state = state,
                    onSelect = { plot -> viewModel.selectPlot(plot) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .graphicsLayer { alpha = if (state.finished) 0.45f else 1f }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            SurveyStatStrip(
                state = state,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            GameControls(
                state = state,
                onSurvey = { viewModel.survey() },
                onOpenTray = { viewModel.openTray() },
                onPick = { variety -> viewModel.mark(variety) },
                onCancel = { viewModel.closeTray() }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Terracotta.copy(alpha = abs(shake.value) / 6f * 0.18f))
        )
    }

    if (state.showPause) {
        PauseDialog(
            orchardIndex = state.orchardIndex,
            charges = state.charges,
            named = state.namedCount,
            onResume = { viewModel.closePause() },
            onMenu = onMenu
        )
    }
    if (state.showNotebook) {
        NotebookDialog(
            state = state,
            onClose = { viewModel.closeNotebook() }
        )
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onPause: () -> Unit,
    onNotebook: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        color = ParchmentBase.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, Hairline),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ParchmentSurface)
                    .border(1.dp, Hairline, CircleShape)
                    .clickable(onClick = onPause),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.icon_pause),
                    contentDescription = stringResource(R.string.cd_pause),
                    modifier = Modifier.size(24.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.orchard_label, state.orchardIndex),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = stringResource(R.string.fruits_left, state.namedCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
            SecondaryButton(
                text = stringResource(R.string.notebook),
                onClick = onNotebook,
                height = 48.dp,
                modifier = Modifier.width(140.dp)
            )
        }
    }
}

@Composable
private fun GameControls(
    state: GameUiState,
    onSurvey: () -> Unit,
    onOpenTray: () -> Unit,
    onPick: (FruitVariety) -> Unit,
    onCancel: () -> Unit
) {
    val selected = state.selected
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = ParchmentSurface.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, Hairline),
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = if (selected == null) {
                    stringResource(R.string.pick_plot)
                } else {
                    stringResource(R.string.selected_plot, selected.label)
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            AnimatedContent(
                targetState = state.marking,
                transitionSpec = { fadeIn().togetherWith(fadeOut()) },
                label = "controlMode"
            ) { marking ->
                if (marking) {
                    FruitTray(onPick = onPick, onCancel = onCancel)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrimaryButton(
                            text = stringResource(R.string.go),
                            onClick = onSurvey,
                            enabled = state.canSurvey,
                            glyph = ButtonGlyph.DIAMOND,
                            height = 60.dp,
                            disabledState = stringResource(R.string.disabled_state),
                            modifier = Modifier.weight(1.4f)
                        )
                        SecondaryButton(
                            text = stringResource(R.string.mark_fruit),
                            onClick = onOpenTray,
                            enabled = state.canMark,
                            glyph = ButtonGlyph.CHECK,
                            accent = true,
                            height = 60.dp,
                            disabledState = stringResource(R.string.disabled_state),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
