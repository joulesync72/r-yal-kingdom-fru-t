package com.Nibnaro7.Vuhgog.presentation.game

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Nibnaro7.Vuhgog.R
import com.Nibnaro7.Vuhgog.core.config.GameConfig
import com.Nibnaro7.Vuhgog.core.theme.Brass
import com.Nibnaro7.Vuhgog.core.theme.Hairline
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBase
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBoard
import com.Nibnaro7.Vuhgog.core.theme.Sage
import com.Nibnaro7.Vuhgog.core.theme.Terracotta
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.core.ui.WindArrow

@Composable
fun SurveyStatStrip(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    val charges by animateIntAsState(targetValue = state.charges, animationSpec = tween(400))
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ParchmentBase.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, Hairline),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = stringResource(R.string.stat_wind),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WindArrow(
                            directionDeg = state.wind.directionIndex * 45f,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                R.string.wind_value,
                                directionText(state.wind.directionIndex),
                                state.wind.signedBend
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = Brass,
                            maxLines = 1
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.stat_charges),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = stringResource(R.string.charges_value, charges, state.maxCharges),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (state.charges <= 2) Terracotta else Sage,
                        maxLines = 1,
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                        }
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.stat_strikes),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    StrikePips(strikes = state.strikes)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Crossfade(targetState = state.entries.firstOrNull(), label = "lastEntry") { entry ->
                Text(
                    text = if (entry == null) {
                        stringResource(R.string.no_reading)
                    } else {
                        stringResource(
                            R.string.entry_line,
                            entry.plot.label,
                            bearingText(entry.bearingDeg, state.bearingDisplay),
                            strengthText(entry.strength)
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StrikePips(strikes: Int) {
    val description = stringResource(R.string.strikes_state, strikes)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .height(20.dp)
            .semantics { stateDescription = description }
    ) {
        for (index in 0 until GameConfig.MAX_STRIKES) {
            PipDot(filled = index < strikes)
        }
    }
}

@Composable
private fun PipDot(filled: Boolean) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(if (filled) Terracotta else ParchmentBoard)
    )
}
