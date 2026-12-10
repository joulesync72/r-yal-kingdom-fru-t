package com.Nibnaro7.Vuhgog.domain.model

enum class RoundOutcome { CATALOGUED, STRIKES, CHARGES, COLD }

data class CatalogueEntry(
    val variety: FruitVariety,
    val named: Boolean,
    val plotLabel: String
)

data class RoundResult(
    val outcome: RoundOutcome,
    val score: Int,
    val namedCount: Int,
    val readingsUsed: Int,
    val bestStreak: Int,
    val orchardIndex: Int,
    val nextOrchardIndex: Int,
    val attempt: Int,
    val catalogue: List<CatalogueEntry>
)
