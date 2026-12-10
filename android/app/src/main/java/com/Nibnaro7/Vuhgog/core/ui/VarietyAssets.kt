package com.Nibnaro7.Vuhgog.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.Nibnaro7.Vuhgog.R
import com.Nibnaro7.Vuhgog.domain.model.FruitVariety

@DrawableRes
fun varietySprite(variety: FruitVariety): Int = when (variety) {
    FruitVariety.CROWN_APPLE -> R.drawable.sprite_1
    FruitVariety.AMBER_PEAR -> R.drawable.sprite_2
    FruitVariety.PLUM_ROYALE -> R.drawable.sprite_3
    FruitVariety.GREEN_FIG -> R.drawable.sprite_4
    FruitVariety.SUN_APRICOT -> R.drawable.sprite_5
}

@StringRes
fun varietyName(variety: FruitVariety): Int = when (variety) {
    FruitVariety.CROWN_APPLE -> R.string.variety_crown_apple
    FruitVariety.AMBER_PEAR -> R.string.variety_amber_pear
    FruitVariety.PLUM_ROYALE -> R.string.variety_plum_royale
    FruitVariety.GREEN_FIG -> R.string.variety_green_fig
    FruitVariety.SUN_APRICOT -> R.string.variety_sun_apricot
}
