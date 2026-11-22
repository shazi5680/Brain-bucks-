package com.example.data.puzzle

import androidx.compose.ui.graphics.Color

internal object PuzzleCatalogPart2 {

    private val emerald = Color(0xFF10B981)
    private val indigo = Color(0xFF6366F1)
    private val amber = Color(0xFFF59E0B)
    private val rose = Color(0xFFF43F5E)
    private val cyan = Color(0xFF06B6D4)

    fun memoryPuzzles(): List<PuzzleSpec> = listOf(
        PuzzleSpec.MemoryGrid(4, "Twin Spark", "Memorize the 2 glowing stars, then tap their spots!", "Both stars are in the top row.", 3, setOf(0, 2), "⭐", 2800L),
        PuzzleSpec.MemoryGrid(10, "Diagonal Trio", "Remember the 3 glowing gems!", "Look along the diagonal from top-left to bottom-right.", 3, setOf(0, 4, 8), "💎", 2800L),
        PuzzleSpec.MemoryGrid(16, "Triangle Pulse", "Recall the 3 highlighted leaves!", "Top-center and two bottom corners.", 3, setOf(1, 6, 8), "🍀", 2800L),
        PuzzleSpec.MemoryGrid(22, "Corner Squad", "Memorize the 4 corner crowns!", "All four outer corners of the 3x3 grid.", 3, setOf(0, 2, 6, 8), "👑", 2800L),
        PuzzleSpec.MemoryGrid(28, "Plus Sign", "Remember the 4 rocket positions!", "Middle row left & right plus top & bottom center.", 3, setOf(1, 3, 5, 7), "🚀", 2800L),
        PuzzleSpec.MemoryGrid(34, "L-Shape Vault", "Recall the 4 glowing coins!", "Left column plus bottom-middle.", 3, setOf(0, 3, 6, 7), "🪙", 2800L),
        PuzzleSpec.MemoryGrid(40, "Center Diamond", "Memorize the 4 cells in the 4x4 grid!", "Watch the middle square of the 4x4 grid.", 4, setOf(5, 6, 9, 10), "🔮", 3000L),
        PuzzleSpec.MemoryGrid(46, "Checkered Path", "Remember where the 4 apples appear!", "Row 1 col 2, row 2 col 1, row 3 col 4, row 4 col 3.", 4, setOf(1, 4, 11, 14), "🍎", 3000L),
        PuzzleSpec.MemoryGrid(52, "Zigzag Bolt", "Recall the 5 lightning bolts!", "Follow the zig-zag across the 4x4 board.", 4, setOf(0, 5, 6, 11, 15), "⚡", 3000L),
        PuzzleSpec.MemoryGrid(58, "Ocean Cross", "Memorize the 5 glowing dolphins!", "Focus on the center plus one outer corner.", 4, setOf(2, 5, 6, 7, 10), "🐬", 3000L),
        PuzzleSpec.MemoryGrid(64, "Twin Wings", "Recall the 5 butterfly tiles!", "Two on the left, one center, two on the right.", 4, setOf(0, 4, 9, 7, 11), "🦋", 3000L),
        PuzzleSpec.MemoryGrid(70, "Solar Ring", "Memorize all 5 suns in the 4x4 grid!", "Top-left, top-right, center-left, bottom-center-right, bottom-right.", 4, setOf(0, 3, 5, 14, 15), "☀️", 3000L),
        PuzzleSpec.MemoryGrid(76, "Knight Leap", "Recall the 5 chess-style positions!", "Track them by row number: R1, R2, R3, R4.", 4, setOf(1, 7, 8, 10, 13), "♞", 3200L),
        PuzzleSpec.MemoryGrid(82, "Hexa Echo", "Memorize the 6 glowing shields!", "Group them into two pairs of 3.", 4, setOf(0, 1, 6, 9, 14, 15), "🛡️", 3200L),
        PuzzleSpec.MemoryGrid(88, "Starlight Matrix", "Recall all 6 comet tiles!", "Focus on the inner 4 plus 2 opposite edges.", 4, setOf(2, 4, 5, 10, 11, 13), "☄️", 3200L),
        PuzzleSpec.MemoryGrid(94, "Grand Memory", "Memorize the 6 royal keys!", "Divide the grid mentally into top half and bottom half.", 4, setOf(0, 2, 7, 8, 12, 15), "🗝️", 3400L)
    )

    fun logicPuzzles(): List<PuzzleSpec> = listOf(
        PuzzleSpec.LogicQuestion(
            5, "Height Order", "Who is the tallest?",
            "Put them in order from shortest to tallest.",
            listOf("Ali is taller than Bilal.", "Sara is taller than Ali."),
            listOf("Ali", "Bilal", "Sara", "All equal"), 2
        ),
        PuzzleSpec.LogicQuestion(
            11, "Calendar Hop", "What day will it be in 3 days?",
            "Count 3 days forward after Monday.",
            listOf("Today is Monday.", "Count forward 3 full days."),
            listOf("Wednesday", "Thursday", "Friday", "Saturday"), 1
        ),
        PuzzleSpec.LogicQuestion(
            17, "Odd Word Out", "Which word does NOT belong in the group?",
            "Three are colors; one is a shape.",
            listOf("Red", "Blue", "Circle", "Green"),
            listOf("Red", "Blue", "Circle", "Green"), 2
        ),
        PuzzleSpec.LogicQuestion(
            23, "Pocket Coins", "How many coins does Zain have left?",
            "Start with 12, give away 4, find 2.",
            listOf("Zain starts with 12 coins.", "He gives 4 to his sister.", "Then he finds 2 on his desk."),
            listOf("8", "9", "10", "11"), 2
        ),
        PuzzleSpec.LogicQuestion(
            29, "Compass Walk", "Which direction is Maya facing now?",
            "Turn 90° clockwise from North, then 90° clockwise again.",
            listOf("Maya faces North.", "She turns right once.", "Then she turns right one more time."),
            listOf("North", "East", "South", "West"), 2
        ),
        PuzzleSpec.LogicQuestion(
            35, "Race Finish", "Who finished in 2nd place?",
            "Compare first and last to place the middle runner.",
            listOf("Hamza finished ahead of Omar.", "Tariq finished ahead of Hamza."),
            listOf("Tariq", "Hamza", "Omar", "Tie"), 1
        ),
        PuzzleSpec.LogicQuestion(
            41, "Code Letter", "Which letter completes the pattern?",
            "Skip 1 letter each step: A, (B), C, (D), E...",
            listOf("Pattern: A → C → E → G → ?"),
            listOf("H", "I", "J", "K"), 1
        ),
        PuzzleSpec.LogicQuestion(
            47, "Sibling Ages", "Who is the youngest?",
            "Order from oldest to youngest.",
            listOf("Nadia is older than Sana.", "Sana is older than Hina."),
            listOf("Nadia", "Sana", "Hina", "Cannot tell"), 2
        ),
        PuzzleSpec.LogicQuestion(
            53, "Clock Hand", "What time will it be 45 minutes after 2:30 PM?",
            "30 minutes brings you to 3:00 PM; add 15 more.",
            listOf("Start time: 2:30 PM", "Add 45 minutes."),
            listOf("3:05 PM", "3:15 PM", "3:20 PM", "3:30 PM"), 1
        ),
        PuzzleSpec.LogicQuestion(
            59, "Box Color", "Which box holds the golden key?",
            "Eliminate Blue and Green using the two clues.",
            listOf("There are Red, Blue, and Green boxes.", "The key is NOT in the Blue box.", "The Red box is empty."),
            listOf("Red Box", "Blue Box", "Green Box", "None"), 2
        ),
        PuzzleSpec.LogicQuestion(
            65, "Train Stops", "How many stops remain until Lahore?",
            "Total 6 stops; passed 2 already.",
            listOf("A train makes 6 stops in total.", "It has already completed 2 stops.", "Lahore is the final stop."),
            listOf("3", "4", "5", "6"), 1
        ),
        PuzzleSpec.LogicQuestion(
            71, "Book Shelf", "Which book is in the middle?",
            "Place Math on the left and History on the right.",
            listOf("3 books sit on a shelf: Math, Science, History.", "Math is on the far left.", "Science is NOT on the far right."),
            listOf("Math", "Science", "History", "None"), 1
        ),
        PuzzleSpec.LogicQuestion(
            77, "Animal Legs", "How many legs do 2 ducks and 1 cat have altogether?",
            "A duck has 2 legs; a cat has 4 legs.",
            listOf("2 ducks × 2 legs each", "1 cat × 4 legs"),
            listOf("6", "8", "10", "12"), 1
        ),
        PuzzleSpec.LogicQuestion(
            83, "Mirror Word", "If CAT is coded as 3-1-20, what is BED?",
            "Use alphabet positions: A=1, B=2, C=3, D=4, E=5.",
            listOf("A=1, B=2, C=3, D=4, E=5", "T=20"),
            listOf("2-5-4", "2-4-5", "1-5-4", "2-5-3"), 0
        ),
        PuzzleSpec.LogicQuestion(
            89, "Fruit Basket", "Which statement MUST be true?",
            "Check the count of apples vs oranges.",
            listOf("A basket has 4 apples and 3 oranges.", "All fruits are fresh."),
            listOf("There are more oranges than apples", "There are 7 fruits total", "There are 8 fruits total", "No apples are fresh"), 1
        ),
        PuzzleSpec.LogicQuestion(
            95, "Vault PIN", "Which 3-digit PIN fits all three clues?",
            "Check each option against odd/even and sum = 10.",
            listOf("First digit is 4.", "Middle digit is half of the first.", "All 3 digits sum to 10."),
            listOf("424", "423", "415", "433"), 0
        ),
        PuzzleSpec.LogicQuestion(
            100, "Grandmaster Finale", "Who won the BrainBucks Cup?",
            "Combine all 3 ranking clues to find #1!",
            listOf("Amina scored higher than Zoya.", "Bilal scored lower than Zoya.", "Kiran scored higher than Amina."),
            listOf("Amina", "Zoya", "Bilal", "Kiran"), 3
        )
    )

    fun shapePuzzles(): List<PuzzleSpec> = listOf(
        PuzzleSpec.ShapeSequence(
            6, "Shape Match", "Tap the Emerald Triangle!",
            "Look for the 3-sided green polygon.",
            listOf(ShapeSpec(ShapeKind.TRIANGLE, emerald)),
            listOf(
                ShapeSpec(ShapeKind.CIRCLE, indigo),
                ShapeSpec(ShapeKind.TRIANGLE, emerald),
                ShapeSpec(ShapeKind.SQUARE, amber),
                ShapeSpec(ShapeKind.STAR, rose)
            ), 1
        ),
        PuzzleSpec.ShapeSequence(
            12, "Alternating Shapes", "Which shape continues the ABAB pattern?",
            "Circle, Square, Circle, Square, ...",
            listOf(
                ShapeSpec(ShapeKind.CIRCLE, cyan),
                ShapeSpec(ShapeKind.SQUARE, cyan),
                ShapeSpec(ShapeKind.CIRCLE, cyan),
                ShapeSpec(ShapeKind.SQUARE, cyan)
            ),
            listOf(
                ShapeSpec(ShapeKind.SQUARE, cyan),
                ShapeSpec(ShapeKind.CIRCLE, cyan),
                ShapeSpec(ShapeKind.TRIANGLE, cyan),
                ShapeSpec(ShapeKind.DIAMOND, cyan)
            ), 1
        ),
        PuzzleSpec.ShapeSequence(
            18, "Side Counter", "Which shape has the MOST sides (6 sides)?",
            "Count the corners on the Hexagon!",
            listOf(ShapeSpec(ShapeKind.HEXAGON, indigo, outlined = true)),
            listOf(
                ShapeSpec(ShapeKind.TRIANGLE, indigo),
                ShapeSpec(ShapeKind.SQUARE, indigo),
                ShapeSpec(ShapeKind.PENTAGON, indigo),
                ShapeSpec(ShapeKind.HEXAGON, indigo)
            ), 3
        ),
        PuzzleSpec.ShapeSequence(
            24, "Color Cycle", "What comes next: Emerald → Indigo → Amber → ?",
            "The star stays a star; follow the color loop!",
            listOf(
                ShapeSpec(ShapeKind.STAR, emerald),
                ShapeSpec(ShapeKind.STAR, indigo),
                ShapeSpec(ShapeKind.STAR, amber),
                ShapeSpec(ShapeKind.STAR, emerald)
            ),
            listOf(
                ShapeSpec(ShapeKind.STAR, amber),
                ShapeSpec(ShapeKind.STAR, indigo),
                ShapeSpec(ShapeKind.STAR, rose),
                ShapeSpec(ShapeKind.CIRCLE, indigo)
            ), 1
        ),
        PuzzleSpec.ShapeSequence(
            30, "Compass Arrow", "Which way should the next arrow point? (0° → 90° → 180° → ?)",
            "Rotate 90° clockwise one more time (pointing Left = 270°).",
            listOf(
                ShapeSpec(ShapeKind.ARROW, rose, 0f),
                ShapeSpec(ShapeKind.ARROW, rose, 90f),
                ShapeSpec(ShapeKind.ARROW, rose, 180f)
            ),
            listOf(
                ShapeSpec(ShapeKind.ARROW, rose, 0f),
                ShapeSpec(ShapeKind.ARROW, rose, 90f),
                ShapeSpec(ShapeKind.ARROW, rose, 270f),
                ShapeSpec(ShapeKind.ARROW, rose, 180f)
            ), 2
        ),
        PuzzleSpec.ShapeSequence(
            36, "Hollow vs Solid", "Follow the pattern: Filled, Outlined, Filled, ?",
            "Pick the outlined diamond.",
            listOf(
                ShapeSpec(ShapeKind.DIAMOND, cyan, outlined = false),
                ShapeSpec(ShapeKind.DIAMOND, cyan, outlined = true),
                ShapeSpec(ShapeKind.DIAMOND, cyan, outlined = false)
            ),
            listOf(
                ShapeSpec(ShapeKind.DIAMOND, cyan, outlined = false),
                ShapeSpec(ShapeKind.DIAMOND, cyan, outlined = true),
                ShapeSpec(ShapeKind.SQUARE, cyan, outlined = true),
                ShapeSpec(ShapeKind.CIRCLE, cyan, outlined = false)
            ), 1
        ),
        PuzzleSpec.ShapeSequence(
            42, "Growing Polygons", "3 sides → 4 sides → 5 sides → ?",
            "What polygon has 6 sides?",
            listOf(
                ShapeSpec(ShapeKind.TRIANGLE, amber),
                ShapeSpec(ShapeKind.SQUARE, amber),
                ShapeSpec(ShapeKind.PENTAGON, amber)
            ),
            listOf(
                ShapeSpec(ShapeKind.CIRCLE, amber),
                ShapeSpec(ShapeKind.HEXAGON, amber),
                ShapeSpec(ShapeKind.DIAMOND, amber),
                ShapeSpec(ShapeKind.TRIANGLE, amber)
            ), 1
        ),
        PuzzleSpec.ShapeSequence(
            48, "Diamond Turn", "Square (0°) → Diamond (45°) → Square (0°) → ?",
            "Alternates upright Square and 45° Diamond!",
            listOf(
                ShapeSpec(ShapeKind.SQUARE, emerald, 0f),
                ShapeSpec(ShapeKind.DIAMOND, emerald, 0f),
                ShapeSpec(ShapeKind.SQUARE, emerald, 0f)
            ),
            listOf(
                ShapeSpec(ShapeKind.SQUARE, emerald, 0f),
                ShapeSpec(ShapeKind.DIAMOND, emerald, 0f),
                ShapeSpec(ShapeKind.HEXAGON, emerald, 0f),
                ShapeSpec(ShapeKind.STAR, emerald, 0f)
            ), 1
        ),
        PuzzleSpec.ShapeSequence(
            54, "Dual Rule", "Both shape AND fill switch each step!",
            "Filled Circle → Outlined Square → Filled Circle → ?",
            listOf(
                ShapeSpec(ShapeKind.CIRCLE, indigo, outlined = false),
                ShapeSpec(ShapeKind.SQUARE, indigo, outlined = true),
                ShapeSpec(ShapeKind.CIRCLE, indigo, outlined = false)
            ),
            listOf(
                ShapeSpec(ShapeKind.SQUARE, indigo, outlined = false),
                ShapeSpec(ShapeKind.SQUARE, indigo, outlined = true),
                ShapeSpec(ShapeKind.CIRCLE, indigo, outlined = true),
                ShapeSpec(ShapeKind.TRIANGLE, indigo, outlined = true)
            ), 1
        ),
        PuzzleSpec.ShapeSequence(
            60, "Triple Trio", "Circle → Triangle → Star → Circle → Triangle → ?",
            "Complete the second set of three!",
            listOf(
                ShapeSpec(ShapeKind.CIRCLE, rose),
                ShapeSpec(ShapeKind.TRIANGLE, amber),
                ShapeSpec(ShapeKind.STAR, emerald),
                ShapeSpec(ShapeKind.CIRCLE, rose),
                ShapeSpec(ShapeKind.TRIANGLE, amber)
            ),
            listOf(
                ShapeSpec(ShapeKind.STAR, emerald),
                ShapeSpec(ShapeKind.STAR, rose),
                ShapeSpec(ShapeKind.CIRCLE, emerald),
                ShapeSpec(ShapeKind.PENTAGON, amber)
            ), 0
        ),
        PuzzleSpec.ShapeSequence(
            66, "Triangle Flip", "Up (0°) → Down (180°) → Up (0°) → ?",
            "Pick the upside-down outlined cyan triangle.",
            listOf(
                ShapeSpec(ShapeKind.TRIANGLE, cyan, 0f, outlined = true),
                ShapeSpec(ShapeKind.TRIANGLE, cyan, 180f, outlined = true),
                ShapeSpec(ShapeKind.TRIANGLE, cyan, 0f, outlined = true)
            ),
            listOf(
                ShapeSpec(ShapeKind.TRIANGLE, cyan, 0f, outlined = true),
                ShapeSpec(ShapeKind.TRIANGLE, cyan, 180f, outlined = false),
                ShapeSpec(ShapeKind.TRIANGLE, cyan, 180f, outlined = true),
                ShapeSpec(ShapeKind.DIAMOND, cyan, 180f, outlined = true)
            ), 2
        ),
        PuzzleSpec.ShapeSequence(
            72, "Shrinking Sides", "6 sides → 5 sides → 4 sides → ?",
            "3 sides = Triangle!",
            listOf(
                ShapeSpec(ShapeKind.HEXAGON, indigo),
                ShapeSpec(ShapeKind.PENTAGON, indigo),
                ShapeSpec(ShapeKind.SQUARE, indigo)
            ),
            listOf(
                ShapeSpec(ShapeKind.CIRCLE, indigo),
                ShapeSpec(ShapeKind.TRIANGLE, indigo),
                ShapeSpec(ShapeKind.DIAMOND, indigo),
                ShapeSpec(ShapeKind.STAR, indigo)
            ), 1
        ),
        PuzzleSpec.ShapeSequence(
            78, "Arrow Rebound", "Right (90°) → Left (270°) → Right (90°) → ?",
            "Alternates pointing Right and Left.",
            listOf(
                ShapeSpec(ShapeKind.ARROW, amber, 90f),
                ShapeSpec(ShapeKind.ARROW, amber, 270f),
                ShapeSpec(ShapeKind.ARROW, amber, 90f)
            ),
            listOf(
                ShapeSpec(ShapeKind.ARROW, amber, 0f),
                ShapeSpec(ShapeKind.ARROW, amber, 90f),
                ShapeSpec(ShapeKind.ARROW, amber, 180f),
                ShapeSpec(ShapeKind.ARROW, amber, 270f)
            ), 3
        ),
        PuzzleSpec.ShapeSequence(
            84, "Color + Outline Shift", "Gold Filled → Gold Outlined → Emerald Filled → ?",
            "Next is Emerald Outlined Pentagon!",
            listOf(
                ShapeSpec(ShapeKind.PENTAGON, amber, outlined = false),
                ShapeSpec(ShapeKind.PENTAGON, amber, outlined = true),
                ShapeSpec(ShapeKind.PENTAGON, emerald, outlined = false)
            ),
            listOf(
                ShapeSpec(ShapeKind.PENTAGON, emerald, outlined = false),
                ShapeSpec(ShapeKind.PENTAGON, emerald, outlined = true),
                ShapeSpec(ShapeKind.HEXAGON, emerald, outlined = true),
                ShapeSpec(ShapeKind.PENTAGON, cyan, outlined = true)
            ), 1
        ),
        PuzzleSpec.ShapeSequence(
            90, "Counter-Clockwise Arrow", "Up (0°) → Left (270°) → Down (180°) → ?",
            "Rotate 90° counter-clockwise again to point Right (90°).",
            listOf(
                ShapeSpec(ShapeKind.ARROW, emerald, 0f),
                ShapeSpec(ShapeKind.ARROW, emerald, 270f),
                ShapeSpec(ShapeKind.ARROW, emerald, 180f)
            ),
            listOf(
                ShapeSpec(ShapeKind.ARROW, emerald, 90f),
                ShapeSpec(ShapeKind.ARROW, emerald, 0f),
                ShapeSpec(ShapeKind.ARROW, emerald, 180f),
                ShapeSpec(ShapeKind.ARROW, emerald, 270f)
            ), 0
        ),
        PuzzleSpec.ShapeSequence(
            96, "Crown Matrix", "Follow BOTH shape (Pentagon→Hexagon→Star) AND fill (Filled→Outlined→Filled)!",
            "Wait: 4th step returns to Pentagon Outlined!",
            listOf(
                ShapeSpec(ShapeKind.PENTAGON, rose, outlined = false),
                ShapeSpec(ShapeKind.HEXAGON, rose, outlined = true),
                ShapeSpec(ShapeKind.STAR, rose, outlined = false)
            ),
            listOf(
                ShapeSpec(ShapeKind.PENTAGON, rose, outlined = true),
                ShapeSpec(ShapeKind.PENTAGON, rose, outlined = false),
                ShapeSpec(ShapeKind.HEXAGON, rose, outlined = false),
                ShapeSpec(ShapeKind.STAR, rose, outlined = true)
            ), 0
        )
    )
}
