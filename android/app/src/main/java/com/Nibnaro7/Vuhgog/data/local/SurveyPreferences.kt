package com.Nibnaro7.Vuhgog.data.local

import android.content.Context
import android.content.SharedPreferences
import com.Nibnaro7.Vuhgog.domain.model.BearingDisplay
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety
import com.Nibnaro7.Vuhgog.domain.model.OrchardSize
import com.Nibnaro7.Vuhgog.domain.model.SurveyProgress
import com.Nibnaro7.Vuhgog.domain.model.SurveySettings

class SurveyPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun readProgress(): SurveyProgress = SurveyProgress(
        bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
        bestStreak = prefs.getInt(KEY_BEST_STREAK, 0),
        orchardsCleared = prefs.getInt(KEY_ORCHARDS, 0),
        catalogued = decodeVarieties(prefs.getString(KEY_CATALOGUED, null))
    )

    fun writeProgress(progress: SurveyProgress) {
        prefs.edit()
            .putInt(KEY_BEST_SCORE, progress.bestScore)
            .putInt(KEY_BEST_STREAK, progress.bestStreak)
            .putInt(KEY_ORCHARDS, progress.orchardsCleared)
            .putString(KEY_CATALOGUED, progress.catalogued.joinToString(SEPARATOR) { it.name })
            .apply()
    }

    fun readSettings(): SurveySettings = SurveySettings(
        bearingDisplay = if (prefs.getBoolean(KEY_DEGREES, false)) {
            BearingDisplay.DEGREES
        } else {
            BearingDisplay.POINTS
        },
        gridLabels = prefs.getBoolean(KEY_GRID_LABELS, true),
        orchardSize = if (prefs.getBoolean(KEY_ROYAL_SIZE, false)) {
            OrchardSize.ROYAL
        } else {
            OrchardSize.SMALL
        }
    )

    fun writeSettings(settings: SurveySettings) {
        prefs.edit()
            .putBoolean(KEY_DEGREES, settings.bearingDisplay == BearingDisplay.DEGREES)
            .putBoolean(KEY_GRID_LABELS, settings.gridLabels)
            .putBoolean(KEY_ROYAL_SIZE, settings.orchardSize == OrchardSize.ROYAL)
            .apply()
    }

    private fun decodeVarieties(raw: String?): Set<FruitVariety> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(SEPARATOR).mapNotNull { token ->
            FruitVariety.entries.firstOrNull { it.name == token }
        }.toSet()
    }

    private companion object {
        const val STORE = "royal_orchard_survey"
        const val SEPARATOR = ","
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_ORCHARDS = "orchards_cleared"
        const val KEY_CATALOGUED = "catalogued"
        const val KEY_DEGREES = "bearing_degrees"
        const val KEY_GRID_LABELS = "grid_labels"
        const val KEY_ROYAL_SIZE = "royal_size"
    }
}
