package com.Nibnaro7.Vuhgog.presentation.game

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.Nibnaro7.Vuhgog.R
import com.Nibnaro7.Vuhgog.domain.model.BearingDisplay
import com.Nibnaro7.Vuhgog.domain.model.ScentStrength

private val DIRECTION_LABELS = listOf(
    R.string.dir_n,
    R.string.dir_ne,
    R.string.dir_e,
    R.string.dir_se,
    R.string.dir_s,
    R.string.dir_sw,
    R.string.dir_w,
    R.string.dir_nw
)

fun compassIndex(bearingDeg: Int): Int {
    val normalised = ((bearingDeg % 360) + 360) % 360
    return ((normalised + 22) / 45) % 8
}

@Composable
fun bearingText(bearingDeg: Int, display: BearingDisplay): String =
    if (display == BearingDisplay.DEGREES) {
        stringResource(R.string.bearing_degrees, ((bearingDeg % 360) + 360) % 360)
    } else {
        stringResource(DIRECTION_LABELS[compassIndex(bearingDeg)])
    }

@Composable
fun directionText(directionIndex: Int): String =
    stringResource(DIRECTION_LABELS[((directionIndex % 8) + 8) % 8])

@Composable
fun strengthText(strength: ScentStrength): String = when (strength) {
    ScentStrength.WEAK -> stringResource(R.string.strength_weak)
    ScentStrength.CLEAR -> stringResource(R.string.strength_clear)
    ScentStrength.STRONG -> stringResource(R.string.strength_strong)
}
