package com.Nibnaro7.Vuhgog.presentation.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Nibnaro7.Vuhgog.R
import com.Nibnaro7.Vuhgog.core.theme.Brass
import com.Nibnaro7.Vuhgog.core.theme.Hairline
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBase
import com.Nibnaro7.Vuhgog.core.theme.ParchmentSurface
import com.Nibnaro7.Vuhgog.core.theme.Terracotta
import com.Nibnaro7.Vuhgog.core.theme.TextPrimary
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.core.ui.SecondaryButton
import com.Nibnaro7.Vuhgog.core.ui.WindArrow
import com.Nibnaro7.Vuhgog.domain.model.Reading
import com.Nibnaro7.Vuhgog.presentation.game.GameUiState
import com.Nibnaro7.Vuhgog.presentation.game.bearingText
import com.Nibnaro7.Vuhgog.presentation.game.directionText
import com.Nibnaro7.Vuhgog.presentation.game.strengthText

@Composable
fun NotebookDialog(
    state: GameUiState,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        shape = RoundedCornerShape(20.dp),
        containerColor = ParchmentBase,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.notebook_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                WindHeader(state = state)
                Spacer(modifier = Modifier.height(12.dp))
                if (state.entries.isEmpty()) {
                    Text(
                        text = stringResource(R.string.notebook_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        state.entries.forEach { entry ->
                            NotebookRow(
                                entry = entry,
                                state = state,
                                stale = entry.windStamp != state.wind.stamp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            SecondaryButton(
                text = stringResource(R.string.close),
                onClick = onClose,
                accent = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

@Composable
private fun WindHeader(state: GameUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentSurface, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = stringResource(R.string.notebook_wind),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            WindArrow(
                directionDeg = state.wind.directionIndex * 45f,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(
                    R.string.wind_value,
                    directionText(state.wind.directionIndex),
                    state.wind.signedBend
                ),
                style = MaterialTheme.typography.titleSmall,
                color = Brass
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.notebook_shift, state.readingsUntilShift),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun NotebookRow(entry: Reading, state: GameUiState, stale: Boolean) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (stale) 0.5f else 1f)
                .padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WindArrow(
                directionDeg = entry.bearingDeg.toFloat(),
                modifier = Modifier.size(16.dp),
                tint = if (entry.coldTrail) Terracotta else TextSecondary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(
                    R.string.entry_line,
                    entry.plot.label,
                    bearingText(entry.bearingDeg, state.bearingDisplay),
                    strengthText(entry.strength)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                maxLines = 1
            )
            if (stale) {
                Text(
                    text = stringResource(R.string.stale_wind),
                    style = MaterialTheme.typography.labelSmall,
                    color = Terracotta,
                    maxLines = 1
                )
            }
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Hairline)
        )
    }
}
