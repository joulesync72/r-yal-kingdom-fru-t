package com.Nibnaro7.Vuhgog.domain.usecase

import com.Nibnaro7.Vuhgog.core.config.GameConfig

class ScoreRoundUseCase {

    fun markScore(chargesRemaining: Int, streak: Int): Int {
        val base = 100 + 10 * chargesRemaining
        val multiplier =
            if (streak >= GameConfig.STREAK_BONUS_FROM) GameConfig.STREAK_MULTIPLIER else 1f
        return (base * multiplier).toInt()
    }

    fun surveyBonus(): Int = GameConfig.SURVEY_BONUS

    fun startingCharges(baseCharges: Int, orchardIndex: Int): Int =
        maxOf(GameConfig.MIN_CHARGES, baseCharges - (orchardIndex - 1))

    fun windShiftInterval(orchardIndex: Int): Int =
        if (orchardIndex >= GameConfig.WIND_SHIFT_FROM_ORCHARD) {
            GameConfig.WIND_SHIFT_LATE
        } else {
            GameConfig.WIND_SHIFT_EARLY
        }
}
