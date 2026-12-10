package com.Nibnaro7.Vuhgog.domain.model

enum class BearingDisplay { POINTS, DEGREES }

enum class OrchardSize { SMALL, ROYAL }

data class SurveySettings(
    val bearingDisplay: BearingDisplay = BearingDisplay.POINTS,
    val gridLabels: Boolean = true,
    val orchardSize: OrchardSize = OrchardSize.SMALL
)
