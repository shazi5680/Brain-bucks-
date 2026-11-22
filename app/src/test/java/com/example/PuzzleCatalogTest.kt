package com.example

import com.example.data.puzzle.PuzzleCatalog
import com.example.data.puzzle.PuzzleCategory
import com.example.data.puzzle.PuzzleSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleCatalogTest {

    @Test
    fun `catalog contains exactly 100 unique puzzle levels covering all 6 categories`() {
        val levels = PuzzleCatalog.allLevels
        assertEquals(100, levels.size)
        assertEquals((1..100).toList(), levels.map { it.levelNumber })

        val uniqueTitles = levels.map { it.title }.toSet()
        assertEquals(100, uniqueTitles.size)

        PuzzleCategory.entries.forEach { category ->
            val count = levels.count { it.category == category }
            assertTrue("Category $category should have >= 15 levels, got $count", count >= 15)
        }
    }

    @Test
    fun `every puzzle spec has valid indices and non-empty clues`() {
        PuzzleCatalog.allLevels.forEach { spec ->
            assertTrue(spec.prompt.isNotBlank())
            assertTrue(spec.hintText.isNotBlank())
            when (spec) {
                is PuzzleSpec.PictureOddGrid -> {
                    assertEquals(spec.gridColumns * spec.gridColumns, spec.items.size)
                    assertTrue(spec.oddIndex in spec.items.indices)
                }
                is PuzzleSpec.PictureQuiz -> {
                    assertTrue(spec.correctIndex in spec.options.indices)
                }
                is PuzzleSpec.NumberSequence -> {
                    assertTrue(spec.correctIndex in spec.options.indices)
                }
                is PuzzleSpec.NumberTargetSum -> {
                    assertTrue(spec.tiles.size >= spec.requiredCount)
                }
                is PuzzleSpec.MatchingPairs -> {
                    assertTrue(spec.pairs.size in 3..6)
                }
                is PuzzleSpec.MemoryGrid -> {
                    assertTrue(spec.targetIndices.all { it in 0 until (spec.gridSize * spec.gridSize) })
                }
                is PuzzleSpec.LogicQuestion -> {
                    assertTrue(spec.clues.isNotEmpty())
                    assertTrue(spec.correctIndex in spec.options.indices)
                }
                is PuzzleSpec.ShapeSequence -> {
                    assertTrue(spec.promptShapes.isNotEmpty())
                    assertTrue(spec.correctIndex in spec.optionShapes.indices)
                }
            }
        }
    }
}
