package com.example.data.puzzle

internal object PuzzleCatalogPart1 {

    fun picturePuzzles(): List<PuzzleSpec> = listOf(
        // Level 1: Odd-One-Out 2x2
        PuzzleSpec.PictureOddGrid(
            levelNumber = 1,
            title = "Fruit Spotter",
            prompt = "Tap the 1 picture that does NOT match the others!",
            hintText = "Three of these are crisp red apples. Look for the golden fruit.",
            gridColumns = 2,
            items = listOf("🍎", "🍎", "🍌", "🍎"),
            oddIndex = 2
        ),
        // Level 7: Picture Rebus
        PuzzleSpec.PictureQuiz(
            levelNumber = 7,
            title = "Sunny Basket",
            prompt = "Solve the fruit equation!",
            hintText = "If two strawberries equal 8, each strawberry is worth 4.",
            visualRows = listOf("🍓 + 🍓 = 8", "🍓 + 🍊 = 11", "🍊 = ?"),
            options = listOf("5", "6", "7", "8"),
            correctIndex = 2
        ),
        // Level 13: Odd-One-Out 3x3
        PuzzleSpec.PictureOddGrid(
            levelNumber = 13,
            title = "Ocean Explorer",
            prompt = "Find the hidden sea creature that is different!",
            hintText = "Scan row by row for the cheerful octopus among the fish.",
            gridColumns = 3,
            items = listOf("🐠", "🐠", "🐠", "🐠", "🐙", "🐠", "🐠", "🐠", "🐠"),
            oddIndex = 4
        ),
        // Level 19: Picture Quiz
        PuzzleSpec.PictureQuiz(
            levelNumber = 19,
            title = "Starry Tally",
            prompt = "How many gold stars are in the sky below?",
            hintText = "Count only the ⭐ stars and skip the moons.",
            visualRows = listOf("⭐ 🌙 ⭐ ☁️ ⭐", "🌙 ⭐ ⭐ ☁️ ⭐", "⭐ ☁️ 🌙 ⭐ 🌙"),
            options = listOf("6", "7", "8", "9"),
            correctIndex = 1
        ),
        // Level 25: Odd-One-Out 3x3
        PuzzleSpec.PictureOddGrid(
            levelNumber = 25,
            title = "Space Cadet",
            prompt = "Spot the single alien visitor among the rockets!",
            hintText = "Look near the bottom-right corner.",
            gridColumns = 3,
            items = listOf("🚀", "🚀", "🚀", "🚀", "🚀", "🚀", "🚀", "👽", "🚀"),
            oddIndex = 7
        ),
        // Level 31: Picture Rebus
        PuzzleSpec.PictureQuiz(
            levelNumber = 31,
            title = "Pizza Party Math",
            prompt = "What number replaces the question mark?",
            hintText = "Pizza = 5, Burger = 4. Multiply or add carefully!",
            visualRows = listOf("🍕 + 🍕 = 10", "🍕 + 🍔 = 9", "🍔 + 🍟 = 7", "🍟 = ?"),
            options = listOf("2", "3", "4", "5"),
            correctIndex = 1
        ),
        // Level 37: Odd-One-Out 3x3
        PuzzleSpec.PictureOddGrid(
            levelNumber = 37,
            title = "Garden Bee",
            prompt = "Find the busy bee hiding in the sunflowers!",
            hintText = "Check the top-right cell.",
            gridColumns = 3,
            items = listOf("🌻", "🌻", "🐝", "🌻", "🌻", "🌻", "🌻", "🌻", "🌻"),
            oddIndex = 2
        ),
        // Level 43: Picture Quiz
        PuzzleSpec.PictureQuiz(
            levelNumber = 43,
            title = "Gem Vault Value",
            prompt = "Find the value of one Emerald Gem ❇️!",
            hintText = "Three diamonds = 18, so each diamond = 6.",
            visualRows = listOf("💎 + 💎 + 💎 = 18", "💎 + ❇️ = 15", "❇️ = ?"),
            options = listOf("7", "8", "9", "10"),
            correctIndex = 2
        ),
        // Level 49: Odd-One-Out 4x4
        PuzzleSpec.PictureOddGrid(
            levelNumber = 49,
            title = "Clockmaker's Grid",
            prompt = "Tap the single hourglass hiding among the clocks!",
            hintText = "Check the second row, fourth column.",
            gridColumns = 4,
            items = listOf(
                "⏰", "⏰", "⏰", "⏰",
                "⏰", "⏰", "⏰", "⏳",
                "⏰", "⏰", "⏰", "⏰",
                "⏰", "⏰", "⏰", "⏰"
            ),
            oddIndex = 7
        ),
        // Level 55: Picture Quiz
        PuzzleSpec.PictureQuiz(
            levelNumber = 55,
            title = "Sweet Bakery",
            prompt = "Calculate the final dessert total!",
            hintText = "Cupcake = 7, Donut = 3, Cookie = 2.",
            visualRows = listOf("🧁 + 🧁 = 14", "🧁 - 🍩 = 4", "🍩 + 🍪 = 5", "🧁 + 🍪 = ?"),
            options = listOf("8", "9", "10", "11"),
            correctIndex = 1
        ),
        // Level 61: Odd-One-Out 4x4
        PuzzleSpec.PictureOddGrid(
            levelNumber = 61,
            title = "Arctic Patrol",
            prompt = "One playful seal snuck into the penguin colony. Tap it!",
            hintText = "Check the third row, second column.",
            gridColumns = 4,
            items = listOf(
                "🐧", "🐧", "🐧", "🐧",
                "🐧", "🐧", "🐧", "🐧",
                "🐧", "🦭", "🐧", "🐧",
                "🐧", "🐧", "🐧", "🐧"
            ),
            oddIndex = 9
        ),
        // Level 67: Picture Quiz
        PuzzleSpec.PictureQuiz(
            levelNumber = 67,
            title = "Music Studio",
            prompt = "How many total instruments appear in the studio?",
            hintText = "Count every 🎸, 🎹, and 🥁, ignoring microphones 🎤.",
            visualRows = listOf("🎸 🎤 🎹 🥁", "🎤 🎸 🎤 🎹", "🥁 🎹 🎸 🎤"),
            options = listOf("7", "8", "9", "10"),
            correctIndex = 1
        ),
        // Level 73: Odd-One-Out 4x4
        PuzzleSpec.PictureOddGrid(
            levelNumber = 73,
            title = "Treasure Chest",
            prompt = "Find the shiny crown among the gold coins!",
            hintText = "Look at the very bottom-left corner.",
            gridColumns = 4,
            items = listOf(
                "🪙", "🪙", "🪙", "🪙",
                "🪙", "🪙", "🪙", "🪙",
                "🪙", "🪙", "🪙", "🪙",
                "👑", "🪙", "🪙", "🪙"
            ),
            oddIndex = 12
        ),
        // Level 79: Picture Rebus
        PuzzleSpec.PictureQuiz(
            levelNumber = 79,
            title = "Race Track Math",
            prompt = "What is the speed value of Rocket + Trophy?",
            hintText = "Car = 8, Rocket = 12, Trophy = 5.",
            visualRows = listOf("🏎️ + 🏎️ = 16", "🚀 - 🏎️ = 4", "🚀 + 🏆 = 17", "🏆 × 2 = ?"),
            options = listOf("8", "10", "12", "14"),
            correctIndex = 1
        ),
        // Level 85: Odd-One-Out 4x4
        PuzzleSpec.PictureOddGrid(
            levelNumber = 85,
            title = "Moonlit Forest",
            prompt = "Spot the single glowing lantern among the pine trees!",
            hintText = "Look at the third row, third column.",
            gridColumns = 4,
            items = listOf(
                "🌲", "🌲", "🌲", "🌲",
                "🌲", "🌲", "🌲", "🌲",
                "🌲", "🌲", "🏮", "🌲",
                "🌲", "🌲", "🌲", "🌲"
            ),
            oddIndex = 10
        ),
        // Level 91: Picture Rebus
        PuzzleSpec.PictureQuiz(
            levelNumber = 91,
            title = "Potion Lab",
            prompt = "Solve the alchemist's final flask puzzle!",
            hintText = "Blue = 9, Green = 6, Spark = 4.",
            visualRows = listOf("🧪 + 🧪 = 18", "🧪 + ⚗️ = 15", "⚗️ - ✨ = 2", "🧪 + ✨ = ?"),
            options = listOf("11", "12", "13", "14"),
            correctIndex = 2
        ),
        // Level 97: Odd-One-Out 4x4
        PuzzleSpec.PictureOddGrid(
            levelNumber = 97,
            title = "Royal Aviary",
            prompt = "One golden phoenix is hiding among the eagles!",
            hintText = "Scan row 2, column 3.",
            gridColumns = 4,
            items = listOf(
                "🦅", "🦅", "🦅", "🦅",
                "🦅", "🦅", "🦜", "🦅",
                "🦅", "🦅", "🦅", "🦅",
                "🦅", "🦅", "🦅", "🦅"
            ),
            oddIndex = 6
        )
    )

    fun numberPuzzles(): List<PuzzleSpec> = listOf(
        // Level 2
        PuzzleSpec.NumberSequence(
            levelNumber = 2,
            title = "Even Steps",
            prompt = "Which number completes the sequence?",
            hintText = "Add 2 to each number.",
            sequence = listOf("2", "4", "6", "8", "?"),
            options = listOf("9", "10", "11", "12"),
            correctIndex = 1
        ),
        // Level 8
        PuzzleSpec.NumberTargetSum(
            levelNumber = 8,
            title = "Lucky Ten",
            prompt = "Tap 2 numbers that add up to 10!",
            hintText = "Try pairing 3 with its complement to 10.",
            tiles = listOf(2, 3, 5, 7, 8, 9),
            targetSum = 10,
            requiredCount = 2
        ),
        // Level 14
        PuzzleSpec.NumberSequence(
            levelNumber = 14,
            title = "Fives Ladder",
            prompt = "Find the missing number in the pattern!",
            hintText = "Count forward by 5 each step.",
            sequence = listOf("5", "10", "15", "?", "25"),
            options = listOf("18", "20", "21", "22"),
            correctIndex = 1
        ),
        // Level 20
        PuzzleSpec.NumberTargetSum(
            levelNumber = 20,
            title = "Fifteen Pair",
            prompt = "Tap 2 numbers whose sum equals 15!",
            hintText = "Check 6 and 9.",
            tiles = listOf(4, 6, 8, 9, 10, 12),
            targetSum = 15,
            requiredCount = 2
        ),
        // Level 26
        PuzzleSpec.NumberSequence(
            levelNumber = 26,
            title = "Double Trouble",
            prompt = "What comes next when each number doubles?",
            hintText = "Multiply the previous number by 2.",
            sequence = listOf("3", "6", "12", "24", "?"),
            options = listOf("36", "42", "48", "50"),
            correctIndex = 2
        ),
        // Level 32
        PuzzleSpec.NumberTargetSum(
            levelNumber = 32,
            title = "Twenty Trio",
            prompt = "Tap 3 numbers that add up to 20!",
            hintText = "Start with 10, then pick two smaller numbers adding to 10.",
            tiles = listOf(3, 4, 6, 7, 10, 11),
            targetSum = 20,
            requiredCount = 3
        ),
        // Level 38
        PuzzleSpec.NumberSequence(
            levelNumber = 38,
            title = "Square Builders",
            prompt = "Complete the growing square pattern!",
            hintText = "1×1, 2×2, 3×3, 4×4, ...",
            sequence = listOf("1", "4", "9", "16", "?"),
            options = listOf("20", "24", "25", "30"),
            correctIndex = 2
        ),
        // Level 44
        PuzzleSpec.NumberTargetSum(
            levelNumber = 44,
            title = "Quarter Century",
            prompt = "Tap 2 numbers that sum to 25!",
            hintText = "11 + 14 works nicely!",
            tiles = listOf(8, 11, 13, 14, 16, 19),
            targetSum = 25,
            requiredCount = 2
        ),
        // Level 50
        PuzzleSpec.NumberSequence(
            levelNumber = 50,
            title = "Fibonacci Climb",
            prompt = "Each number is the sum of the two before it!",
            hintText = "Add 5 + 8.",
            sequence = listOf("2", "3", "5", "8", "?"),
            options = listOf("11", "12", "13", "14"),
            correctIndex = 2
        ),
        // Level 56
        PuzzleSpec.NumberTargetSum(
            levelNumber = 56,
            title = "Thirty Spark",
            prompt = "Tap 3 numbers that add up to 30!",
            hintText = "Try 15 + 9 + 6.",
            tiles = listOf(5, 6, 8, 9, 12, 15),
            targetSum = 30,
            requiredCount = 3
        ),
        // Level 62
        PuzzleSpec.NumberSequence(
            levelNumber = 62,
            title = "Growing Jumps",
            prompt = "Find the next number in this expanding sequence!",
            hintText = "The jumps are +2, +4, +6, +8...",
            sequence = listOf("1", "3", "7", "13", "?"),
            options = listOf("19", "20", "21", "23"),
            correctIndex = 2
        ),
        // Level 68
        PuzzleSpec.NumberTargetSum(
            levelNumber = 68,
            title = "Thirty-Six Lock",
            prompt = "Tap 3 numbers that add up to 36!",
            hintText = "Look for 18 + 11 + 7.",
            tiles = listOf(7, 9, 11, 13, 14, 18),
            targetSum = 36,
            requiredCount = 3
        ),
        // Level 74
        PuzzleSpec.NumberSequence(
            levelNumber = 74,
            title = "Reverse Countdown",
            prompt = "Subtracting steadily! What belongs in the blank?",
            hintText = "Subtract 7 at each step.",
            sequence = listOf("50", "43", "36", "?", "22"),
            options = listOf("27", "28", "29", "30"),
            correctIndex = 2
        ),
        // Level 80
        PuzzleSpec.NumberTargetSum(
            levelNumber = 80,
            title = "Forty-Five Vault",
            prompt = "Tap 3 numbers that add up to 45!",
            hintText = "Combine 21 + 16 + 8.",
            tiles = listOf(8, 12, 14, 16, 19, 21),
            targetSum = 45,
            requiredCount = 3
        ),
        // Level 86
        PuzzleSpec.NumberSequence(
            levelNumber = 86,
            title = "Alternating Pulse",
            prompt = "Look closely at the alternating +5, -2 rule!",
            hintText = "10 (+5) 15 (-2) 13 (+5) 18 (-2) ?",
            sequence = listOf("10", "15", "13", "18", "?"),
            options = listOf("15", "16", "20", "23"),
            correctIndex = 1
        ),
        // Level 92
        PuzzleSpec.NumberTargetSum(
            levelNumber = 92,
            title = "Fifty Grand",
            prompt = "Tap 3 numbers that sum to exactly 50!",
            hintText = "Try 24 + 17 + 9.",
            tiles = listOf(9, 13, 15, 17, 22, 24),
            targetSum = 50,
            requiredCount = 3
        ),
        // Level 98
        PuzzleSpec.NumberSequence(
            levelNumber = 98,
            title = "Double Plus One",
            prompt = "Each step doubles the previous number and adds 1!",
            hintText = "31 × 2 + 1 = ?",
            sequence = listOf("3", "7", "15", "31", "?"),
            options = listOf("61", "62", "63", "65"),
            correctIndex = 2
        )
    )

    fun matchingPuzzles(): List<PuzzleSpec> = listOf(
        PuzzleSpec.MatchingPairs(
            levelNumber = 3,
            title = "Fruit Basket Match",
            prompt = "Match all 3 fruit pairs!",
            hintText = "Tap two cards with the same fruit.",
            pairs = listOf("🍎" to "🍎", "🍌" to "🍌", "🍇" to "🍇")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 9,
            title = "Wild Pets Match",
            prompt = "Pair up the 3 cute animal friends!",
            hintText = "Remember where each animal appeared.",
            pairs = listOf("🐶" to "🐶", "🐱" to "🐱", "🐼" to "🐼")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 15,
            title = "Sky Weather Match",
            prompt = "Match all 3 weather symbols!",
            hintText = "Sun, Cloud, and Rainbow each have a twin.",
            pairs = listOf("☀️" to "☀️", "🌧️" to "🌧️", "🌈" to "🌈")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 21,
            title = "Number Word Match",
            prompt = "Match each digit to its word!",
            hintText = "Connect 1 with ONE, 2 with TWO, and 3 with THREE.",
            pairs = listOf("1" to "ONE", "2" to "TWO", "3" to "THREE")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 27,
            title = "Space Gear Match",
            prompt = "Match all 4 space exploration pairs!",
            hintText = "Look for rockets, moons, planets, and stars.",
            pairs = listOf("🚀" to "🚀", "🌙" to "🌙", "🪐" to "🪐", "⭐" to "⭐")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 33,
            title = "Quick Sums Match",
            prompt = "Match each mini sum to its answer!",
            hintText = "Solve each 2-number addition before flipping.",
            pairs = listOf("2+3" to "5", "4+4" to "8", "6+1" to "7", "5+4" to "9")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 39,
            title = "Sports Arena Match",
            prompt = "Pair all 4 sports trophies & balls!",
            hintText = "Tap carefully to clear all 8 cards.",
            pairs = listOf("⚽" to "⚽", "🏀" to "🏀", "🎾" to "🎾", "🏆" to "🏆")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 45,
            title = "Opposite Words Match",
            prompt = "Match each word to its opposite!",
            hintText = "HOT ↔ COLD, UP ↔ DOWN, DAY ↔ NIGHT, BIG ↔ TINY.",
            pairs = listOf("HOT" to "COLD", "UP" to "DOWN", "DAY" to "NIGHT", "BIG" to "TINY")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 51,
            title = "Ocean Reef Match",
            prompt = "Match all 4 ocean creatures!",
            hintText = "Whale, Dolphin, Turtle, and Crab.",
            pairs = listOf("🐳" to "🐳", "🐬" to "🐬", "🐢" to "🐢", "🦀" to "🦀")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 57,
            title = "Double Numbers Match",
            prompt = "Match each number to its double!",
            hintText = "Multiply each small number by 2.",
            pairs = listOf("6" to "12", "7" to "14", "9" to "18", "11" to "22")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 63,
            title = "Snack Bar Match",
            prompt = "Match all 4 tasty café treats!",
            hintText = "Coffee, Donut, Taco, and Ice Cream.",
            pairs = listOf("☕" to "☕", "🍩" to "🍩", "🌮" to "🌮", "🍦" to "🍦")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 69,
            title = "Animal Sounds Match",
            prompt = "Pair each animal with its sound!",
            hintText = "Dog → BARK, Cat → MEOW, Cow → MOO, Duck → QUACK.",
            pairs = listOf("🐶" to "BARK", "🐱" to "MEOW", "🐮" to "MOO", "🦆" to "QUACK")
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 75,
            title = "Jewel Box Match",
            prompt = "Match all 6 precious treasures!",
            hintText = "Keep track of corners first.",
            pairs = listOf(
                "💎" to "💎", "👑" to "👑", "🪙" to "🪙",
                "🔮" to "🔮", "🏺" to "🏺", "🗝️" to "🗝️"
            )
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 81,
            title = "Times Table Match",
            prompt = "Match all 6 multiplication pairs!",
            hintText = "Take a moment to compute each product.",
            pairs = listOf(
                "3×4" to "12", "5×5" to "25", "6×3" to "18",
                "7×2" to "14", "8×4" to "32", "9×3" to "27"
            )
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 87,
            title = "World Travel Match",
            prompt = "Match all 6 travel icons!",
            hintText = "Plane, Train, Ship, Compass, Map, Camera.",
            pairs = listOf(
                "✈️" to "✈️", "🚆" to "🚆", "🚢" to "🚢",
                "🧭" to "🧭", "🗺️" to "🗺️", "📷" to "📷"
            )
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 93,
            title = "Elemental Match",
            prompt = "Match all 6 nature elements!",
            hintText = "Fire, Water, Leaf, Lightning, Snowflake, Volcano.",
            pairs = listOf(
                "🔥" to "🔥", "💧" to "💧", "🍃" to "🍃",
                "⚡" to "⚡", "❄️" to "❄️", "🌋" to "🌋"
            )
        ),
        PuzzleSpec.MatchingPairs(
            levelNumber = 99,
            title = "Champion Capitals",
            prompt = "Match each country to its capital city!",
            hintText = "Pakistan→Islamabad, Japan→Tokyo, France→Paris, Egypt→Cairo, UK→London, Italy→Rome.",
            pairs = listOf(
                "Pakistan" to "Islamabad",
                "Japan" to "Tokyo",
                "France" to "Paris",
                "Egypt" to "Cairo",
                "UK" to "London",
                "Italy" to "Rome"
            )
        )
    )
}
