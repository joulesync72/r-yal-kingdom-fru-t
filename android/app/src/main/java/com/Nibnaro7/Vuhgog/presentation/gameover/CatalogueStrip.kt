package com.Nibnaro7.Vuhgog.presentation.gameover

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Nibnaro7.Vuhgog.core.theme.Sage
import com.Nibnaro7.Vuhgog.core.theme.TextMuted
import com.Nibnaro7.Vuhgog.core.ui.FruitChip
import com.Nibnaro7.Vuhgog.domain.model.CatalogueEntry

@Composable
fun CatalogueStrip(
    catalogue: List<CatalogueEntry>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        catalogue.forEach { entry ->
            Column(
                modifier = Modifier.width(62.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FruitChip(
                    variety = entry.variety,
                    size = 50.dp,
                    dimmed = !entry.named
                )
                Spacer(modifier = Modifier.height(5.dp))
                if (entry.named) {
                    Canvas(modifier = Modifier.size(width = 18.dp, height = 10.dp)) {
                        drawLine(
                            color = Sage,
                            start = Offset(0f, size.height * 0.5f),
                            end = Offset(size.width * 0.38f, size.height),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Sage,
                            start = Offset(size.width * 0.38f, size.height),
                            end = Offset(size.width, 0f),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                } else {
                    Text(
                        text = entry.plotLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
