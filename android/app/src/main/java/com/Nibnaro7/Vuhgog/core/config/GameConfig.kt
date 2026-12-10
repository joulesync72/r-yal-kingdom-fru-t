package com.Nibnaro7.Vuhgog.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val IDLE_BACKSTOP_MS = 26000L
    const val READING_SWEEP_MS = 650L
    const val ROUND_FLOURISH_MS = 900L
    const val SHAKE_MS = 320

    const val SMALL_COLS = 5
    const val SMALL_ROWS = 5
    const val ROYAL_COLS = 6
    const val ROYAL_ROWS = 6
    const val SMALL_CHARGES = 12
    const val ROYAL_CHARGES = 15
    const val MIN_CHARGES = 9

    const val VARIETY_COUNT = 5
    const val MAX_STRIKES = 3
    const val READING_COST = 1
    const val COLD_TRAIL_COST = 2
    const val CORRECT_MARK_REFUND = 2

    const val AROMA_BASE = 100f
    const val STRENGTH_NORMALISER = 60f
    const val ISOLATION_RADIUS = 2.5f
    const val ISOLATION_SHARE = 0.55f
    const val ISOLATION_STATIONS = 2
    const val SURVEY_STATIONS = 4
    const val STATION_SPACING = 3
    const val GENERATION_ATTEMPTS = 20

    const val WIND_SHIFT_EARLY = 3
    const val WIND_SHIFT_LATE = 2
    const val WIND_SHIFT_FROM_ORCHARD = 4

    const val STREAK_BONUS_FROM = 3
    const val STREAK_MULTIPLIER = 1.5f
    const val SURVEY_BONUS = 250
    const val NOTEBOOK_LIMIT = 12
}
