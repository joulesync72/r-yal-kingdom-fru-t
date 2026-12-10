package com.Nibnaro7.Vuhgog.presentation.gameover

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Nibnaro7.Vuhgog.R
import com.Nibnaro7.Vuhgog.core.di.ServiceLocator
import com.Nibnaro7.Vuhgog.core.theme.Brass
import com.Nibnaro7.Vuhgog.core.theme.DarkGround
import com.Nibnaro7.Vuhgog.core.theme.DarkGroundAlt
import com.Nibnaro7.Vuhgog.core.theme.Hairline
import com.Nibnaro7.Vuhgog.core.theme.Sage
import com.Nibnaro7.Vuhgog.core.theme.Terracotta
import com.Nibnaro7.Vuhgog.core.theme.TextMuted
import com.Nibnaro7.Vuhgog.core.ui.ButtonGlyph
import com.Nibnaro7.Vuhgog.core.ui.PrimaryButton
import com.Nibnaro7.Vuhgog.core.ui.ScreenBackground
import com.Nibnaro7.Vuhgog.core.ui.SecondaryButton
import com.Nibnaro7.Vuhgog.core.ui.StatCard
import com.Nibnaro7.Vuhgog.domain.model.RoundOutcome
import com.Nibnaro7.Vuhgog.domain.model.RoundResult

@Composable
fun GameOverScreen(
    result: RoundResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
    viewModel: GameOverViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bannerRes = when (result.outcome) {
        RoundOutcome.CATALOGUED -> R.string.result_win
        RoundOutcome.STRIKES -> R.string.result_strikes
        RoundOutcome.CHARGES -> R.string.result_charges
        RoundOutcome.COLD -> R.string.result_cold
    }
    val bannerColor = when (result.outcome) {
        RoundOutcome.CATALOGUED -> Sage
        RoundOutcome.STRIKES -> Terracotta
        RoundOutcome.CHARGES -> Terracotta
        RoundOutcome.COLD -> TextMuted
    }

    ScreenBackground(
        overlay = listOf(
            DarkGround.copy(alpha = 0.95f),
            DarkGroundAlt.copy(alpha = 0.90f),
            DarkGround.copy(alpha = 0.95f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(bannerRes),
                    style = MaterialTheme.typography.displaySmall,
                    color = bannerColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.result_sub, result.namedCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Hairline,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(22.dp))
                RoyalSeal(score = result.score)
                Spacer(modifier = Modifier.height(22.dp))
                ResultStats(result = result, bestScore = state.bestScore)
                Spacer(modifier = Modifier.height(24.dp))
                CatalogueStrip(catalogue = result.catalogue)
            }
            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                glyph = ButtonGlyph.TRIANGLE,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(26.dp))
        }
    }
}

@Composable
private fun ResultStats(result: RoundResult, bestScore: Int) {
    val animatedScore by animateIntAsState(targetValue = result.score, animationSpec = tween(400))
    val cards = buildList {
        if (animatedScore > 0) add(Triple(R.string.stat_score, animatedScore, Brass))
        if (result.readingsUsed > 0) {
            add(Triple(R.string.stat_readings, result.readingsUsed, Sage))
        }
        if (result.bestStreak > 0) {
            add(Triple(R.string.stat_best_streak, result.bestStreak, Terracotta))
        }
        if (size < 2 && bestScore > 0) add(Triple(R.string.stat_best_score, bestScore, Brass))
    }
    if (cards.size < 2) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        cards.forEach { card ->
            StatCard(
                caption = stringResource(card.first),
                value = card.second.toString(),
                accent = card.third,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
