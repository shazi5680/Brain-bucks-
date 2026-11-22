package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.data.puzzle.ChapterTheme
import com.example.data.puzzle.PuzzleCatalog
import com.example.data.puzzle.PuzzleSpec
import com.example.ui.components.ShapeFigure
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.IndigoSecondary
import kotlinx.coroutines.delay

@Composable
fun PuzzlePlayScreen(
    levelNumber: Int,
    profile: UserProfile,
    onBack: () -> Unit,
    onLevelSolved: (Int, (Boolean) -> Unit) -> Unit,
    onConsumeHint: (() -> Unit) -> Unit,
    onConsumeFreeze: (() -> Unit) -> Unit,
    onOpenNextLevel: (Int) -> Unit,
    onAskCoachForPuzzle: (PuzzleSpec) -> Unit
) {
    BackHandler(onBack = onBack)

    val puzzle = remember(levelNumber) { PuzzleCatalog.getLevel(levelNumber) }
    val chapter = remember(levelNumber) { ChapterTheme.forLevel(levelNumber) }

    var attemptKey by remember(levelNumber) { mutableIntStateOf(0) }
    var secondsLeft by remember(levelNumber, attemptKey) { mutableIntStateOf(60) }
    var isFrozen by remember(levelNumber, attemptKey) { mutableStateOf(false) }
    var freezeSecondsRemaining by remember(levelNumber, attemptKey) { mutableIntStateOf(0) }
    var isSolved by remember(levelNumber, attemptKey) { mutableStateOf(false) }
    var isTimeUp by remember(levelNumber, attemptKey) { mutableStateOf(false) }
    var newlyEarnedPkr by remember(levelNumber, attemptKey) { mutableStateOf<Boolean?>(null) }
    var showHintBanner by remember(levelNumber, attemptKey) { mutableStateOf(false) }
    var wrongFeedback by remember(levelNumber, attemptKey) { mutableStateOf<String?>(null) }

    // 60-second countdown timer
    LaunchedEffect(levelNumber, attemptKey, isSolved, isTimeUp) {
        while (secondsLeft > 0 && !isSolved && !isTimeUp) {
            delay(1000L)
            if (isFrozen && freezeSecondsRemaining > 0) {
                freezeSecondsRemaining -= 1
                if (freezeSecondsRemaining == 0) {
                    isFrozen = false
                }
            } else if (!isSolved) {
                secondsLeft -= 1
                if (secondsLeft <= 0) {
                    isTimeUp = true
                }
            }
        }
    }

    val handleSolveSuccess = {
        if (!isSolved && !isTimeUp) {
            isSolved = true
            onLevelSolved(levelNumber) { newlyEarned ->
                newlyEarnedPkr = newlyEarned
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar: Back + Level Badge + 60s Timer Ring
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("puzzle_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to levels"
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Level $levelNumber • ${puzzle.category.label}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = chapter.accentColor
                    )
                }

                // 60s Countdown Indicator
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        isFrozen -> Color(0xFF06B6D4).copy(alpha = 0.2f)
                        secondsLeft <= 10 -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (isFrozen) Icons.Filled.AcUnit else Icons.Filled.Timer,
                            contentDescription = "Timer",
                            tint = when {
                                isFrozen -> Color(0xFF06B6D4)
                                secondsLeft <= 10 -> CoralError
                                else -> EmeraldDark
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFrozen) "${secondsLeft}s ❄️" else "${secondsLeft}s",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("puzzle_timer_text")
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { secondsLeft / 60f },
                color = if (secondsLeft <= 10) CoralError else EmeraldPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            // Puzzle Prompt Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = puzzle.title,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(puzzle.category.badgeColorHex).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "+Rs. 1 PKR",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(puzzle.category.badgeColorHex),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = puzzle.prompt,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = showHintBanner) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = GoldAccent
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = puzzle.hintText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            if (wrongFeedback != null) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = wrongFeedback ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Interactive Puzzle Board (per puzzle type)
            when (puzzle) {
                is PuzzleSpec.PictureOddGrid -> {
                    PictureOddGridBoard(
                        puzzle = puzzle,
                        enabled = !isSolved && !isTimeUp,
                        onCorrect = handleSolveSuccess,
                        onWrong = { wrongFeedback = "Not quite! Look a little closer at each tile." }
                    )
                }

                is PuzzleSpec.PictureQuiz -> {
                    PictureQuizBoard(
                        puzzle = puzzle,
                        enabled = !isSolved && !isTimeUp,
                        onCorrect = handleSolveSuccess,
                        onWrong = { wrongFeedback = "Try another answer — check each row's value!" }
                    )
                }

                is PuzzleSpec.NumberSequence -> {
                    NumberSequenceBoard(
                        puzzle = puzzle,
                        enabled = !isSolved && !isTimeUp,
                        onCorrect = handleSolveSuccess,
                        onWrong = { wrongFeedback = "Almost! Check the step between consecutive numbers." }
                    )
                }

                is PuzzleSpec.NumberTargetSum -> {
                    NumberTargetSumBoard(
                        puzzle = puzzle,
                        attemptKey = attemptKey,
                        enabled = !isSolved && !isTimeUp,
                        onCorrect = handleSolveSuccess,
                        onWrong = { wrongFeedback = it }
                    )
                }

                is PuzzleSpec.MatchingPairs -> {
                    MatchingPairsBoard(
                        puzzle = puzzle,
                        attemptKey = attemptKey,
                        enabled = !isSolved && !isTimeUp,
                        onAllMatched = handleSolveSuccess
                    )
                }

                is PuzzleSpec.MemoryGrid -> {
                    MemoryGridBoard(
                        puzzle = puzzle,
                        attemptKey = attemptKey,
                        enabled = !isSolved && !isTimeUp,
                        onAllFound = handleSolveSuccess,
                        onWrongTap = { wrongFeedback = "Oops! Try recalling the glowing positions." }
                    )
                }

                is PuzzleSpec.LogicQuestion -> {
                    LogicQuestionBoard(
                        puzzle = puzzle,
                        enabled = !isSolved && !isTimeUp,
                        onCorrect = handleSolveSuccess,
                        onWrong = { wrongFeedback = "Re-read the clues carefully — you've got this!" }
                    )
                }

                is PuzzleSpec.ShapeSequence -> {
                    ShapeSequenceBoard(
                        puzzle = puzzle,
                        enabled = !isSolved && !isTimeUp,
                        onCorrect = handleSolveSuccess,
                        onWrong = { wrongFeedback = "Check the shape, fill style, and rotation angle!" }
                    )
                }
            }

            // Boosters & AI Coach Strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        if (!showHintBanner) {
                            onConsumeHint { showHintBanner = true }
                        }
                    },
                    enabled = !showHintBanner && profile.hintTokens > 0 && !isSolved && !isTimeUp,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("use_hint_button")
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Hint (${profile.hintTokens})")
                }

                OutlinedButton(
                    onClick = {
                        onConsumeFreeze {
                            isFrozen = true
                            freezeSecondsRemaining += 15
                        }
                    },
                    enabled = profile.freezeTokens > 0 && !isSolved && !isTimeUp,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("use_freeze_button")
                ) {
                    Icon(Icons.Filled.AcUnit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Freeze (${profile.freezeTokens})")
                }
            }

            Button(
                onClick = { onAskCoachForPuzzle(puzzle) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = IndigoSecondary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("ask_coach_puzzle_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ask Gemini AI Coach About This Puzzle")
            }
        }
    }

    // Auto-Completion Reward Dialog
    if (isSolved) {
        AlertDialog(
            onDismissRequest = {},
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Solved",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text(
                    text = "Level $levelNumber Complete!",
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    when (newlyEarnedPkr) {
                        null -> {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Saving progress & crediting reward...")
                        }

                        true -> {
                            Text(
                                text = "+Rs. 1 PKR added to your wallet!",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text("Progress saved automatically. Time left: ${secondsLeft}s.")
                        }

                        false -> {
                            Text("Great replay! Level $levelNumber was already rewarded previously.")
                        }
                    }
                }
            },
            confirmButton = {
                if (levelNumber < 100) {
                    Button(
                        onClick = { onOpenNextLevel(levelNumber + 1) },
                        modifier = Modifier.testTag("next_level_button")
                    ) {
                        Text("Next: Level ${levelNumber + 1}")
                    }
                } else {
                    Button(onClick = onBack) {
                        Text("Back to Map")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onBack) {
                    Text("Level Map")
                }
            }
        )
    }

    // Time's Up Retry Dialog
    if (isTimeUp && !isSolved) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Time's Up!") },
            text = { Text("The 60-second timer ran out on Level $levelNumber. Ready for another quick try?") },
            confirmButton = {
                Button(onClick = { attemptKey += 1 }) {
                    Text("Retry Level")
                }
            },
            dismissButton = {
                TextButton(onClick = onBack) {
                    Text("Back to Map")
                }
            }
        )
    }
}

@Composable
private fun PictureOddGridBoard(
    puzzle: PuzzleSpec.PictureOddGrid,
    enabled: Boolean,
    onCorrect: () -> Unit,
    onWrong: () -> Unit
) {
    val rows = puzzle.items.chunked(puzzle.gridColumns)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEachIndexed { rIdx, rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEachIndexed { cIdx, emoji ->
                    val absoluteIdx = rIdx * puzzle.gridColumns + cIdx
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = enabled) {
                                if (absoluteIdx == puzzle.oddIndex) onCorrect() else onWrong()
                            }
                            .testTag("picture_cell_$absoluteIdx")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = emoji, fontSize = if (puzzle.gridColumns <= 3) 38.sp else 30.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PictureQuizBoard(
    puzzle: PuzzleSpec.PictureQuiz,
    enabled: Boolean,
    onCorrect: () -> Unit,
    onWrong: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                puzzle.visualRows.forEach { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        FourChoiceGrid(
            options = puzzle.options,
            correctIndex = puzzle.correctIndex,
            enabled = enabled,
            onCorrect = onCorrect,
            onWrong = onWrong
        )
    }
}

@Composable
private fun NumberSequenceBoard(
    puzzle: PuzzleSpec.NumberSequence,
    enabled: Boolean,
    onCorrect: () -> Unit,
    onWrong: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            puzzle.sequence.forEach { token ->
                val isUnknown = token == "?"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isUnknown) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .then(
                            if (isUnknown) {
                                Modifier.border(2.dp, EmeraldPrimary, RoundedCornerShape(14.dp))
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = token,
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (isUnknown) EmeraldDark else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        FourChoiceGrid(
            options = puzzle.options,
            correctIndex = puzzle.correctIndex,
            enabled = enabled,
            onCorrect = onCorrect,
            onWrong = onWrong
        )
    }
}

@Composable
private fun NumberTargetSumBoard(
    puzzle: PuzzleSpec.NumberTargetSum,
    attemptKey: Int,
    enabled: Boolean,
    onCorrect: () -> Unit,
    onWrong: (String) -> Unit
) {
    var selectedIndices by remember(puzzle.levelNumber, attemptKey) { mutableStateOf(setOf<Int>()) }
    val currentSum = selectedIndices.sumOf { puzzle.tiles[it] }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Target: ${puzzle.targetSum} (${puzzle.requiredCount} tiles)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Selected Sum: $currentSum",
                    style = MaterialTheme.typography.labelMedium,
                    color = IndigoSecondary
                )
            }
        }

        val rows = puzzle.tiles.withIndex().chunked(3)
        rows.forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEach { (idx, value) ->
                    val isSelected = idx in selectedIndices
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.dp, EmeraldPrimary, RoundedCornerShape(16.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = enabled) {
                                val next = if (isSelected) {
                                    selectedIndices - idx
                                } else {
                                    selectedIndices + idx
                                }
                                if (next.size == puzzle.requiredCount) {
                                    val sum = next.sumOf { puzzle.tiles[it] }
                                    if (sum == puzzle.targetSum) {
                                        selectedIndices = next
                                        onCorrect()
                                    } else {
                                        selectedIndices = emptySet()
                                        onWrong("Sum was $sum, not ${puzzle.targetSum}. Try a different combination!")
                                    }
                                } else {
                                    selectedIndices = next
                                }
                            }
                            .testTag("target_tile_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = value.toString(),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class MatchCard(
    val id: Int,
    val pairGroup: Int,
    val label: String
)

@Composable
private fun MatchingPairsBoard(
    puzzle: PuzzleSpec.MatchingPairs,
    attemptKey: Int,
    enabled: Boolean,
    onAllMatched: () -> Unit
) {
    val cards = remember(puzzle.levelNumber, attemptKey) {
        puzzle.pairs.flatMapIndexed { groupIdx, (left, right) ->
            listOf(
                MatchCard(groupIdx * 2, groupIdx, left),
                MatchCard(groupIdx * 2 + 1, groupIdx, right)
            )
        }.shuffled()
    }
    var matchedGroups by remember(puzzle.levelNumber, attemptKey) { mutableStateOf(setOf<Int>()) }
    var firstSelectedId by remember(puzzle.levelNumber, attemptKey) { mutableStateOf<Int?>(null) }
    var mismatchIds by remember(puzzle.levelNumber, attemptKey) { mutableStateOf<Pair<Int, Int>?>(null) }

    LaunchedEffect(mismatchIds) {
        if (mismatchIds != null) {
            delay(500L)
            mismatchIds = null
            firstSelectedId = null
        }
    }

    val columns = if (cards.size <= 6) 3 else 4
    val rows = cards.chunked(columns)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Matched ${matchedGroups.size} / ${puzzle.pairs.size} pairs",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        rows.forEach { rowCards ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowCards.forEach { card ->
                    val isMatched = card.pairGroup in matchedGroups
                    val isSelected = card.id == firstSelectedId ||
                        card.id == mismatchIds?.first ||
                        card.id == mismatchIds?.second
                    val isMismatched = card.id == mismatchIds?.first || card.id == mismatchIds?.second

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isMatched -> MaterialTheme.colorScheme.primaryContainer
                            isMismatched -> MaterialTheme.colorScheme.errorContainer
                            isSelected -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = if (isMatched) 0.dp else 3.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(78.dp)
                            .then(
                                if (isSelected || isMatched) {
                                    Modifier.border(
                                        2.dp,
                                        if (isMismatched) CoralError else EmeraldPrimary,
                                        RoundedCornerShape(16.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = enabled && !isMatched && mismatchIds == null) {
                                val firstId = firstSelectedId
                                if (firstId == null) {
                                    firstSelectedId = card.id
                                } else if (firstId == card.id) {
                                    firstSelectedId = null
                                } else {
                                    val firstCard = cards.first { it.id == firstId }
                                    if (firstCard.pairGroup == card.pairGroup) {
                                        val nextMatched = matchedGroups + card.pairGroup
                                        matchedGroups = nextMatched
                                        firstSelectedId = null
                                        if (nextMatched.size == puzzle.pairs.size) {
                                            onAllMatched()
                                        }
                                    } else {
                                        mismatchIds = firstId to card.id
                                    }
                                }
                            }
                            .testTag("match_card_${card.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                            Text(
                                text = card.label,
                                style = if (card.label.length <= 2) {
                                    MaterialTheme.typography.headlineMedium
                                } else {
                                    MaterialTheme.typography.labelLarge
                                },
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryGridBoard(
    puzzle: PuzzleSpec.MemoryGrid,
    attemptKey: Int,
    enabled: Boolean,
    onAllFound: () -> Unit,
    onWrongTap: () -> Unit
) {
    var isPreviewPhase by remember(puzzle.levelNumber, attemptKey) { mutableStateOf(true) }
    var foundTargets by remember(puzzle.levelNumber, attemptKey) { mutableStateOf(setOf<Int>()) }

    LaunchedEffect(puzzle.levelNumber, attemptKey) {
        isPreviewPhase = true
        foundTargets = emptySet()
        delay(puzzle.previewMillis)
        isPreviewPhase = false
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isPreviewPhase) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isPreviewPhase) {
                    "MEMORIZE! Highlighting ${puzzle.targetIndices.size} ${puzzle.symbol} tiles..."
                } else {
                    "TAP FROM MEMORY! Found ${foundTargets.size} / ${puzzle.targetIndices.size}"
                },
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp)
            )
        }

        for (r in 0 until puzzle.gridSize) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (c in 0 until puzzle.gridSize) {
                    val idx = r * puzzle.gridSize + c
                    val isTarget = idx in puzzle.targetIndices
                    val showSymbol = (isPreviewPhase && isTarget) || (idx in foundTargets)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (showSymbol) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .then(
                                if (showSymbol) {
                                    Modifier.border(2.dp, EmeraldPrimary, RoundedCornerShape(16.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = enabled && !isPreviewPhase && idx !in foundTargets) {
                                if (isTarget) {
                                    val next = foundTargets + idx
                                    foundTargets = next
                                    if (next.size == puzzle.targetIndices.size) {
                                        onAllFound()
                                    }
                                } else {
                                    onWrongTap()
                                }
                            }
                            .testTag("memory_cell_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (showSymbol) {
                                Text(text = puzzle.symbol, fontSize = 30.sp)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogicQuestionBoard(
    puzzle: PuzzleSpec.LogicQuestion,
    enabled: Boolean,
    onCorrect: () -> Unit,
    onWrong: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                puzzle.clues.forEachIndexed { idx, clue ->
                    Text(
                        text = "${idx + 1}. $clue",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        FourChoiceGrid(
            options = puzzle.options,
            correctIndex = puzzle.correctIndex,
            enabled = enabled,
            onCorrect = onCorrect,
            onWrong = onWrong
        )
    }
}

@Composable
private fun ShapeSequenceBoard(
    puzzle: PuzzleSpec.ShapeSequence,
    enabled: Boolean,
    onCorrect: () -> Unit,
    onWrong: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                puzzle.promptShapes.forEach { spec ->
                    ShapeFigure(spec = spec, modifier = Modifier.size(54.dp))
                }
                if (puzzle.promptShapes.size > 1) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("?", style = MaterialTheme.typography.headlineMedium, color = EmeraldDark)
                        }
                    }
                }
            }
        }

        val rows = puzzle.optionShapes.withIndex().chunked(2)
        rows.forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEach { (idx, shapeSpec) ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(100.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = enabled) {
                                if (idx == puzzle.correctIndex) onCorrect() else onWrong()
                            }
                            .testTag("shape_option_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ShapeFigure(spec = shapeSpec, modifier = Modifier.size(64.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FourChoiceGrid(
    options: List<String>,
    correctIndex: Int,
    enabled: Boolean,
    onCorrect: () -> Unit,
    onWrong: () -> Unit
) {
    val rows = options.withIndex().chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEach { (idx, label) ->
                    Button(
                        onClick = {
                            if (idx == correctIndex) onCorrect() else onWrong()
                        },
                        enabled = enabled,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .testTag("puzzle_option_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
