package com.example.data.puzzle

import androidx.compose.ui.graphics.Color

enum class PuzzleCategory(val label: String, val badgeColorHex: Long) {
    PICTURE("Picture", 0xFFEC4899),
    NUMBER("Number", 0xFF3B82F6),
    MATCHING("Matching", 0xFF10B981),
    MEMORY("Memory", 0xFF8B5CF6),
    LOGIC("Logic", 0xFFF59E0B),
    SHAPE("Shape", 0xFF06B6D4)
}

enum class ChapterTheme(
    val chapterIndex: Int,
    val title: String,
    val subtitle: String,
    val levelRange: IntRange,
    val accentColor: Color
) {
    MEADOW(1, "Emerald Meadow", "Levels 1–20 • Gentle Warm-Up", 1..20, Color(0xFF10B981)),
    VALLEY(2, "Indigo Valley", "Levels 21–40 • Steady Spark", 21..40, Color(0xFF6366F1)),
    SUMMIT(3, "Amber Summit", "Levels 41–60 • Clever Twists", 41..60, Color(0xFFF59E0B)),
    CITADEL(4, "Cobalt Citadel", "Levels 61–80 • Sharp Mind", 61..80, Color(0xFF0EA5E9)),
    CROWN(5, "Royal Crown", "Levels 81–100 • Grandmaster Fun", 81..100, Color(0xFFEC4899));

    companion object {
        fun forLevel(level: Int): ChapterTheme =
            entries.firstOrNull { level in it.levelRange } ?: MEADOW
    }
}

enum class ShapeKind {
    CIRCLE,
    TRIANGLE,
    SQUARE,
    DIAMOND,
    PENTAGON,
    HEXAGON,
    STAR,
    ARROW
}

data class ShapeSpec(
    val kind: ShapeKind,
    val color: Color,
    val rotationDeg: Float = 0f,
    val outlined: Boolean = false
)

sealed interface PuzzleSpec {
    val levelNumber: Int
    val category: PuzzleCategory
    val title: String
    val prompt: String
    val hintText: String

    data class PictureOddGrid(
        override val levelNumber: Int,
        override val title: String,
        override val prompt: String,
        override val hintText: String,
        val gridColumns: Int,
        val items: List<String>,
        val oddIndex: Int
    ) : PuzzleSpec {
        override val category = PuzzleCategory.PICTURE
    }

    data class PictureQuiz(
        override val levelNumber: Int,
        override val title: String,
        override val prompt: String,
        override val hintText: String,
        val visualRows: List<String>,
        val options: List<String>,
        val correctIndex: Int
    ) : PuzzleSpec {
        override val category = PuzzleCategory.PICTURE
    }

    data class NumberSequence(
        override val levelNumber: Int,
        override val title: String,
        override val prompt: String,
        override val hintText: String,
        val sequence: List<String>,
        val options: List<String>,
        val correctIndex: Int
    ) : PuzzleSpec {
        override val category = PuzzleCategory.NUMBER
    }

    data class NumberTargetSum(
        override val levelNumber: Int,
        override val title: String,
        override val prompt: String,
        override val hintText: String,
        val tiles: List<Int>,
        val targetSum: Int,
        val requiredCount: Int
    ) : PuzzleSpec {
        override val category = PuzzleCategory.NUMBER
    }

    data class MatchingPairs(
        override val levelNumber: Int,
        override val title: String,
        override val prompt: String,
        override val hintText: String,
        val pairs: List<Pair<String, String>>
    ) : PuzzleSpec {
        override val category = PuzzleCategory.MATCHING
    }

    data class MemoryGrid(
        override val levelNumber: Int,
        override val title: String,
        override val prompt: String,
        override val hintText: String,
        val gridSize: Int,
        val targetIndices: Set<Int>,
        val symbol: String,
        val previewMillis: Long = 2800L
    ) : PuzzleSpec {
        override val category = PuzzleCategory.MEMORY
    }

    data class LogicQuestion(
        override val levelNumber: Int,
        override val title: String,
        override val prompt: String,
        override val hintText: String,
        val clues: List<String>,
        val options: List<String>,
        val correctIndex: Int
    ) : PuzzleSpec {
        override val category = PuzzleCategory.LOGIC
    }

    data class ShapeSequence(
        override val levelNumber: Int,
        override val title: String,
        override val prompt: String,
        override val hintText: String,
        val promptShapes: List<ShapeSpec>,
        val optionShapes: List<ShapeSpec>,
        val correctIndex: Int
    ) : PuzzleSpec {
        override val category = PuzzleCategory.SHAPE
    }
}
