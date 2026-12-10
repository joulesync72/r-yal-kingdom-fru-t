package com.Nibnaro7.Vuhgog.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Nibnaro7.Vuhgog.R
import com.Nibnaro7.Vuhgog.core.di.ServiceLocator
import com.Nibnaro7.Vuhgog.core.theme.Hairline
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBase
import com.Nibnaro7.Vuhgog.core.theme.ParchmentSurface
import com.Nibnaro7.Vuhgog.core.theme.Sage
import com.Nibnaro7.Vuhgog.core.theme.TextPrimary
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.core.ui.ParchmentCard
import com.Nibnaro7.Vuhgog.core.ui.ScreenBackground
import com.Nibnaro7.Vuhgog.core.ui.ScreenHeader
import com.Nibnaro7.Vuhgog.core.ui.SecondaryButton
import com.Nibnaro7.Vuhgog.domain.model.BearingDisplay
import com.Nibnaro7.Vuhgog.domain.model.OrchardSize

@Composable
fun SettingsPanel(
    onMenu: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ScreenBackground(
        overlay = listOf(
            ParchmentBase.copy(alpha = 0.90f),
            ParchmentSurface.copy(alpha = 0.96f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                onBack = onMenu
            )
            Spacer(modifier = Modifier.height(20.dp))

            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
                OptionLabel(
                    title = stringResource(R.string.opt_bearing),
                    hint = stringResource(R.string.opt_bearing_hint)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SegmentChip(
                        label = stringResource(R.string.opt_points),
                        selected = state.bearingDisplay == BearingDisplay.POINTS,
                        onClick = { viewModel.setBearingDisplay(BearingDisplay.POINTS) },
                        modifier = Modifier.weight(1f)
                    )
                    SegmentChip(
                        label = stringResource(R.string.opt_degrees),
                        selected = state.bearingDisplay == BearingDisplay.DEGREES,
                        onClick = { viewModel.setBearingDisplay(BearingDisplay.DEGREES) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        OptionLabel(
                            title = stringResource(R.string.opt_grid),
                            hint = stringResource(R.string.opt_grid_hint)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    val gridState = stringResource(
                        if (state.gridLabels) R.string.state_on else R.string.state_off
                    )
                    Switch(
                        checked = state.gridLabels,
                        onCheckedChange = { checked -> viewModel.setGridLabels(checked) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ParchmentBase,
                            checkedTrackColor = Sage,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = Hairline
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .semantics { stateDescription = gridState }
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
                OptionLabel(
                    title = stringResource(R.string.opt_size),
                    hint = stringResource(R.string.opt_size_hint)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SegmentChip(
                        label = stringResource(R.string.opt_small),
                        selected = state.orchardSize == OrchardSize.SMALL,
                        onClick = { viewModel.setOrchardSize(OrchardSize.SMALL) },
                        modifier = Modifier.weight(1f)
                    )
                    SegmentChip(
                        label = stringResource(R.string.opt_royal),
                        selected = state.orchardSize == OrchardSize.ROYAL,
                        onClick = { viewModel.setOrchardSize(OrchardSize.ROYAL) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.settings_note),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun OptionLabel(title: String, hint: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = TextPrimary,
        maxLines = 1
    )
    Spacer(modifier = Modifier.height(3.dp))
    Text(
        text = hint,
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
        maxLines = 2
    )
}

@Composable
private fun SegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectionState = stringResource(
        if (selected) R.string.state_on else R.string.state_off
    )
    SecondaryButton(
        text = label,
        onClick = onClick,
        accent = selected,
        height = 48.dp,
        modifier = modifier.semantics { stateDescription = selectionState }
    )
}
