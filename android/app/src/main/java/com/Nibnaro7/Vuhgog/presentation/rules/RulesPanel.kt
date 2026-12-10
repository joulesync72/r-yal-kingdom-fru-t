package com.Nibnaro7.Vuhgog.presentation.rules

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Nibnaro7.Vuhgog.R
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBase
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBoard
import com.Nibnaro7.Vuhgog.core.theme.TextPrimary
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.core.ui.FruitChip
import com.Nibnaro7.Vuhgog.core.ui.ParchmentCard
import com.Nibnaro7.Vuhgog.core.ui.ScreenBackground
import com.Nibnaro7.Vuhgog.core.ui.ScreenHeader
import com.Nibnaro7.Vuhgog.core.ui.varietyName
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety

private val RULE_CARDS = listOf(
    R.string.rule_walk_title to R.string.rule_walk_body,
    R.string.rule_wind_title to R.string.rule_wind_body,
    R.string.rule_blend_title to R.string.rule_blend_body,
    R.string.rule_retrace_title to R.string.rule_retrace_body
)

@Composable
fun RulesPanel(onMenu: () -> Unit) {
    ScreenBackground(
        overlay = listOf(
            ParchmentBase.copy(alpha = 0.90f),
            ParchmentBoard.copy(alpha = 0.96f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.rules_title),
                onBack = onMenu
            )
            Spacer(modifier = Modifier.height(16.dp))
            RULE_CARDS.forEach { card ->
                ParchmentCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(card.first),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(card.second),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 3
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.legend_title),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                FruitVariety.entries.forEach { variety ->
                    Column(
                        modifier = Modifier.width(66.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FruitChip(variety = variety, size = 44.dp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(varietyName(variety)),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}
