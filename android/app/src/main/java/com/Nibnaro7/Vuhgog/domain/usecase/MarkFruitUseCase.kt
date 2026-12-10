package com.Nibnaro7.Vuhgog.domain.usecase

import com.Nibnaro7.Vuhgog.domain.model.FruitVariety
import com.Nibnaro7.Vuhgog.domain.model.Plot
import com.Nibnaro7.Vuhgog.domain.model.Tree

class MarkFruitUseCase {

    operator fun invoke(plot: Plot, variety: FruitVariety, trees: List<Tree>): Boolean =
        trees.any { it.plot == plot && it.variety == variety }
}
