package com.Nibnaro7.Vuhgog.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Nibnaro7.Vuhgog.core.theme.Brass
import com.Nibnaro7.Vuhgog.core.theme.Hairline
import com.Nibnaro7.Vuhgog.core.theme.ParchmentSurface
import com.Nibnaro7.Vuhgog.core.theme.TextSecondary
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety

@Composable
fun FruitChip(
    variety: FruitVariety,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    dimmed: Boolean = false,
    showLetter: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val description = stringResource(varietyName(variety))
    val shape = RoundedCornerShape(14.dp)
    val base = modifier
        .size(size)
        .clip(shape)
        .background(ParchmentSurface.copy(alpha = 0.92f))
        .border(1.dp, if (dimmed) Hairline else Brass.copy(alpha = 0.5f), shape)
        .semantics { contentDescription = description }
    val interactive = if (onClick != null) base.clickable(onClick = onClick) else base
    Box(
        modifier = interactive,
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(varietySprite(variety)),
            contentDescription = null,
            modifier = Modifier
                .size(size * 0.72f)
                .alpha(if (dimmed) 0.35f else 1f),
            contentScale = ContentScale.Fit
        )
        if (showLetter) {
            Text(
                text = variety.letter,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}
