package com.Nibnaro7.Vuhgog.presentation.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.core.ui.FruitChip
import com.Nibnaro7.Vuhgog.core.ui.SecondaryButton
import com.Nibnaro7.Vuhgog.core.ui.varietyName
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety

@Composable
fun FruitTray(
    onPick: (FruitVariety) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            FruitVariety.entries.forEach { variety ->
                Column(
                    modifier = Modifier.width(66.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FruitChip(
                        variety = variety,
                        size = 56.dp,
                        onClick = { onPick(variety) }
                    )
                    Spacer(modifier = Modifier.height(3.dp))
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
        Spacer(modifier = Modifier.height(10.dp))
        SecondaryButton(
            text = stringResource(R.string.cancel),
            onClick = onCancel,
            height = 48.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
