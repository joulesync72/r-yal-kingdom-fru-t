package com.Nibnaro7.Vuhgog.presentation.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Nibnaro7.Vuhgog.R
import com.Nibnaro7.Vuhgog.core.di.ServiceLocator
import com.Nibnaro7.Vuhgog.core.theme.Brass
import com.Nibnaro7.Vuhgog.core.theme.DarkGround
import com.Nibnaro7.Vuhgog.core.theme.Hairline
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBase
import com.Nibnaro7.Vuhgog.core.theme.Sage
import com.Nibnaro7.Vuhgog.core.theme.Terracotta
import com.Nibnaro7.Vuhgog.core.theme.TextPrimary
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.core.ui.ButtonGlyph
import com.Nibnaro7.Vuhgog.core.ui.FruitChip
import com.Nibnaro7.Vuhgog.core.ui.PrimaryButton
import com.Nibnaro7.Vuhgog.core.ui.ScreenBackground
import com.Nibnaro7.Vuhgog.core.ui.SecondaryButton
import com.Nibnaro7.Vuhgog.core.ui.StatCard
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety

@Composable
fun MenuScreen(
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit,
    viewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MenuContent(
        state = state,
        onPlay = onPlay,
        onRules = onRules,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    ScreenBackground(
        overlay = listOf(
            Color.Transparent,
            DarkGround.copy(alpha = 0.20f),
            ParchmentBase.copy(alpha = 0.80f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    modifier = Modifier.size(104.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(14.dp))
                Spacer(
                    modifier = Modifier
                        .width(56.dp)
                        .height(1.dp)
                        .background(Brass)
                )
            }
            val sheetState = remember { MutableTransitionState(false) }
            sheetState.targetState = true
            AnimatedVisibility(
                visibleState = sheetState,
                enter = slideInVertically(
                    initialOffsetY = { height -> height / 4 },
                    animationSpec = tween(360, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(300))
            ) {
                MenuSheet(
                    state = state,
                    onPlay = onPlay,
                    onRules = onRules,
                    onSettings = onSettings
                )
            }
        }
    }
}

@Composable
private fun MenuSheet(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = ParchmentBase.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, Hairline),
        shadowElevation = 18.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Brass.copy(alpha = 0.5f))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.menu_tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(18.dp))
                HarvestRow(catalogued = state.catalogued)
                StatStrip(state = state)
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.menu_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrimaryButton(
                    text = stringResource(R.string.play),
                    onClick = onPlay,
                    glyph = ButtonGlyph.TRIANGLE,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.rules),
                        onClick = onRules,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.settings),
                        onClick = onSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HarvestRow(catalogued: Set<FruitVariety>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
    ) {
        FruitVariety.entries.forEach { variety ->
            FruitChip(
                variety = variety,
                size = 48.dp,
                dimmed = variety !in catalogued
            )
        }
    }
}

@Composable
private fun StatStrip(state: MenuUiState) {
    val cards = buildList {
        if (state.bestScore > 0) add(Triple(R.string.stat_best_score, state.bestScore, Brass))
        if (state.orchardsCleared > 0) {
            add(Triple(R.string.stat_orchards, state.orchardsCleared, Sage))
        }
        if (state.bestStreak > 0) add(Triple(R.string.stat_best_streak, state.bestStreak, Terracotta))
    }
    if (cards.size < 2) return
    Spacer(modifier = Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        cards.forEach { card ->
            val animated by animateIntAsState(
                targetValue = card.second,
                animationSpec = tween(420)
            )
            StatCard(
                caption = stringResource(card.first),
                value = animated.toString(),
                accent = card.third,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
