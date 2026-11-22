package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.data.puzzle.ChapterTheme
import com.example.data.puzzle.PuzzleCatalog
import com.example.data.puzzle.PuzzleCategory
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright

@Composable
fun LevelMapScreen(
    profile: UserProfile,
    onSelectLevel: (Int) -> Unit
) {
    var selectedChapter by remember { mutableStateOf<ChapterTheme?>(null) }
    var selectedCategory by remember { mutableStateOf<PuzzleCategory?>(null) }

    val completedSet = profile.completedLevelSet
    val highestUnlocked = profile.highestUnlockedLevel.toInt().coerceIn(1, 100)

    val filteredLevels = remember(selectedChapter, selectedCategory) {
        PuzzleCatalog.allLevels.filter { spec ->
            (selectedChapter == null || spec.levelNumber in selectedChapter!!.levelRange) &&
                (selectedCategory == null || spec.category == selectedCategory)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // Header & Progress Summary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "100-Level Roadmap",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${profile.completedCount} completed • ${profile.remainingCount} remaining",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Rs. ${profile.levelEarningsPkr} / 100 PKR",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { profile.completedCount / 100f },
                    color = EmeraldPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Chapter Filter Row
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedChapter == null,
                        onClick = { selectedChapter = null },
                        label = { Text("All 100") }
                    )
                    ChapterTheme.entries.forEach { chapter ->
                        FilterChip(
                            selected = selectedChapter == chapter,
                            onClick = {
                                selectedChapter = if (selectedChapter == chapter) null else chapter
                            },
                            label = { Text("${chapter.levelRange.first}–${chapter.levelRange.last}") }
                        )
                    }
                }

                // Category Filter Row
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Types") }
                    )
                    PuzzleCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                            },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 84.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (selectedChapter == null && selectedCategory == null) {
                    ChapterTheme.entries.forEach { chapter ->
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ChapterBanner(chapter = chapter)
                        }
                        val chapterLevels = PuzzleCatalog.allLevels.filter {
                            it.levelNumber in chapter.levelRange
                        }
                        items(chapterLevels, key = { it.levelNumber }) { spec ->
                            val isCompleted = spec.levelNumber in completedSet
                            val isUnlocked = spec.levelNumber <= highestUnlocked
                            LevelNodeCard(
                                levelNumber = spec.levelNumber,
                                categoryLabel = spec.category.label,
                                categoryColor = Color(spec.category.badgeColorHex),
                                isCompleted = isCompleted,
                                isUnlocked = isUnlocked,
                                isCurrent = !isCompleted && spec.levelNumber == highestUnlocked,
                                onClick = { if (isUnlocked) onSelectLevel(spec.levelNumber) }
                            )
                        }
                    }
                } else {
                    items(filteredLevels, key = { it.levelNumber }) { spec ->
                        val isCompleted = spec.levelNumber in completedSet
                        val isUnlocked = spec.levelNumber <= highestUnlocked
                        LevelNodeCard(
                            levelNumber = spec.levelNumber,
                            categoryLabel = spec.category.label,
                            categoryColor = Color(spec.category.badgeColorHex),
                            isCompleted = isCompleted,
                            isUnlocked = isUnlocked,
                            isCurrent = !isCompleted && spec.levelNumber == highestUnlocked,
                            onClick = { if (isUnlocked) onSelectLevel(spec.levelNumber) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterBanner(chapter: ChapterTheme) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = chapter.accentColor.copy(alpha = 0.14f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Chapter ${chapter.chapterIndex}: ${chapter.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = chapter.accentColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = chapter.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LevelNodeCard(
    levelNumber: Int,
    categoryLabel: String,
    categoryColor: Color,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        isCompleted -> MaterialTheme.colorScheme.primaryContainer
        isCurrent -> MaterialTheme.colorScheme.secondaryContainer
        isUnlocked -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }

    val borderMod = if (isCurrent) {
        Modifier.border(2.dp, EmeraldPrimary, RoundedCornerShape(16.dp))
    } else {
        Modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        tonalElevation = if (isUnlocked) 2.dp else 0.dp,
        modifier = Modifier
            .aspectRatio(0.92f)
            .then(borderMod)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("level_node_$levelNumber")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isUnlocked) categoryColor else Color.Gray.copy(alpha = 0.4f))
                )
                when {
                    isCompleted -> Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Completed",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    isCurrent -> Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Playable",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    !isUnlocked -> Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Text(
                text = levelNumber.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = if (isUnlocked) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                }
            )

            Text(
                text = if (isCompleted) "Rs.1 ✓" else categoryLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (isCompleted) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
