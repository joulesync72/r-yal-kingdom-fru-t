package com.Nibnaro7.Vuhgog.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val OrchardColorScheme = lightColorScheme(
    primary = Brass,
    onPrimary = TextPrimary,
    primaryContainer = BrassLight,
    onPrimaryContainer = TextPrimary,
    secondary = Sage,
    onSecondary = TextOnDark,
    secondaryContainer = ParchmentBoard,
    onSecondaryContainer = TextPrimary,
    tertiary = Terracotta,
    onTertiary = TextOnDark,
    background = ParchmentBase,
    onBackground = TextPrimary,
    surface = ParchmentSurface,
    onSurface = TextPrimary,
    surfaceVariant = ParchmentBoard,
    onSurfaceVariant = TextSecondary,
    outline = Hairline,
    outlineVariant = OakFrame,
    error = Terracotta,
    onError = TextOnDark,
    scrim = DarkGround
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OrchardColorScheme,
        typography = AppTypography,
        content = content
    )
}
