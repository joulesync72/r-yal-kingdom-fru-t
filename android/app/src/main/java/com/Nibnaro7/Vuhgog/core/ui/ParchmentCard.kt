package com.Nibnaro7.Vuhgog.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Nibnaro7.Vuhgog.core.theme.Hairline
import com.Nibnaro7.Vuhgog.core.theme.ParchmentBase

@Composable
fun ParchmentCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    corner: Dp = 16.dp,
    elevation: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        color = ParchmentBase.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, Hairline),
        shadowElevation = elevation
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}
