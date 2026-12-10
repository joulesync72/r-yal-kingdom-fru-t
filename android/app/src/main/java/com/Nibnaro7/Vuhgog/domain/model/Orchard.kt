package com.Nibnaro7.Vuhgog.domain.model

data class Tree(val variety: FruitVariety, val plot: Plot)

data class Orchard(
    val cols: Int,
    val rows: Int,
    val trees: List<Tree>,
    val start: Plot,
    val seed: Long,
    val generated: Boolean
) {
    fun plotOf(variety: FruitVariety): Plot? = trees.firstOrNull { it.variety == variety }?.plot

    fun treeAt(plot: Plot): Tree? = trees.firstOrNull { it.plot == plot }
}
