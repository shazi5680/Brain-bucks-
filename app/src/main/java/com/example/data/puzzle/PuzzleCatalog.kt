package com.example.data.puzzle

object PuzzleCatalog {
    val allLevels: List<PuzzleSpec> by lazy {
        val combined = buildList {
            addAll(PuzzleCatalogPart1.picturePuzzles())
            addAll(PuzzleCatalogPart1.numberPuzzles())
            addAll(PuzzleCatalogPart1.matchingPuzzles())
            addAll(PuzzleCatalogPart2.memoryPuzzles())
            addAll(PuzzleCatalogPart2.logicPuzzles())
            addAll(PuzzleCatalogPart2.shapePuzzles())
        }.sortedBy { it.levelNumber }

        require(combined.size == 100) { "Expected 100 levels, found ${combined.size}" }
        combined
    }

    private val byLevelNumber: Map<Int, PuzzleSpec> by lazy {
        allLevels.associateBy { it.levelNumber }
    }

    fun getLevel(levelNumber: Int): PuzzleSpec {
        return byLevelNumber[levelNumber]
            ?: allLevels.first()
    }
}
