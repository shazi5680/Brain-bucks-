package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserProfile
import com.example.data.repository.BbDrawReward
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.HeroIndigoEnd
import com.example.ui.theme.HeroIndigoStart
import com.example.ui.theme.IndigoSecondary
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun HomeScreen(
    profile: UserProfile,
    todayKey: String,
    bbDrawPrizes: List<BbDrawReward>,
    isBusy: Boolean,
    onPlayNow: (Int) -> Unit,
    onOpenLevelMap: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenCoach: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onSpinBbDraw: (Int, (BbDrawReward) -> Unit) -> Unit,
    onSignOut: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val wheelRotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonDrawPrize by remember { mutableStateOf<BbDrawReward?>(null) }

    val dailyRewardClaimed = profile.lastDailyRewardDate == todayKey
    val dailyBonusClaimed = profile.lastDailyBonusDate == todayKey
    val bbDrawClaimed = profile.lastBbDrawDate == todayKey

    val nextLevel = remember(profile) {
        val completed = profile.completedLevelSet
        (1..profile.highestUnlockedLevel.toInt().coerceIn(1, 100))
            .firstOrNull { it !in completed }
            ?: profile.highestUnlockedLevel.toInt().coerceIn(1, 100)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Greeting Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BrainBucks Arena",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Hi, ${profile.displayName.substringBefore(" ")}",
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BoosterChip(
                            icon = Icons.Filled.Lightbulb,
                            count = profile.hintTokens.toInt(),
                            tint = GoldAccent
                        )
                        BoosterChip(
                            icon = Icons.Filled.AcUnit,
                            count = profile.freezeTokens.toInt(),
                            tint = Color(0xFF06B6D4)
                        )
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Sign out",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Hero Play Now Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = HeroIndigoStart),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(HeroIndigoStart, HeroIndigoEnd, Color(0xFF0F3D3E))
                                )
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_arcade),
                            contentDescription = "BrainBucks puzzle adventure banner",
                            contentScale = ContentScale.Crop,
                            alpha = 0.28f,
                            modifier = Modifier.matchParentSize()
                        )
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = EmeraldPrimary.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "LEVEL $nextLevel / 100 READY",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Text(
                                    text = "Rs. 1 PKR / Level",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldBright
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = if (profile.completedCount >= 100) {
                                    "All 100 Levels Mastered!"
                                } else {
                                    "Solve & Earn Instantly"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "60-second puzzles across Picture, Number, Matching, Memory, Logic & Shape challenges.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCBD5E1)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            LinearProgressIndicator(
                                progress = { profile.completedCount / 100f },
                                color = EmeraldPrimary,
                                trackColor = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${profile.completedCount} of 100 levels completed (${profile.completedCount}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { onPlayNow(nextLevel) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color(0xFF042218)
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("play_now_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Play Now • Lv $nextLevel",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    onClick = onOpenLevelMap,
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("open_map_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    ) {
                                        Text(
                                            text = "100 Map",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2x2 Gaming Dashboard Stats
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DashboardStatCard(
                            title = "Wallet Balance",
                            value = "Rs. ${profile.walletBalancePkr} PKR",
                            subtitle = "Tap to withdraw",
                            icon = Icons.Filled.AccountBalanceWallet,
                            accentColor = EmeraldDark,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_wallet_card"),
                            onClick = onOpenWallet
                        )
                        DashboardStatCard(
                            title = "Total Earnings",
                            value = "Rs. ${profile.totalEarningsPkr} PKR",
                            subtitle = "Levels + Daily",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            accentColor = IndigoSecondary,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenWallet
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DashboardStatCard(
                            title = "Completed Levels",
                            value = "${profile.completedCount}",
                            subtitle = "Rs. ${profile.levelEarningsPkr} PKR earned",
                            icon = Icons.Filled.CheckCircle,
                            accentColor = EmeraldPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenLevelMap
                        )
                        DashboardStatCard(
                            title = "Remaining Levels",
                            value = "${profile.remainingCount}",
                            subtitle = "Rs. ${profile.remainingCount} PKR left",
                            icon = Icons.Filled.HourglassTop,
                            accentColor = GoldAccent,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenLevelMap
                        )
                    }
                }
            }

            // Daily Rewards 7-Day Streak Card
            item {
                val streakDay = ((profile.dailyStreak % 7L).toInt()).let {
                    if (dailyRewardClaimed && it == 0 && profile.dailyStreak > 0) 7 else it
                }
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Daily Rewards",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = "Streak: ${profile.dailyStreak} days • Day 7 awards Rs. 5 PKR!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (day in 1..7) {
                                val rewardAmt = if (day == 7) 5 else 2
                                val done = day <= streakDay
                                val isTodayTarget = !dailyRewardClaimed && day == (streakDay % 7) + 1
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        done -> MaterialTheme.colorScheme.primaryContainer
                                        isTodayTarget -> MaterialTheme.colorScheme.tertiaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (isTodayTarget) {
                                                Modifier.border(
                                                    1.5.dp,
                                                    GoldAccent,
                                                    RoundedCornerShape(12.dp)
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                                    ) {
                                        Text(
                                            text = "D$day",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (done) "✓" else "+$rewardAmt",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (done) EmeraldDark else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onClaimDailyReward,
                            enabled = !dailyRewardClaimed && !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("claim_daily_reward_button")
                        ) {
                            Text(
                                text = if (dailyRewardClaimed) {
                                    "Today's Daily Reward Claimed"
                                } else {
                                    "Claim Daily Reward (+Rs. ${if ((streakDay % 7) + 1 == 7) 5 else 2} PKR)"
                                }
                            )
                        }
                    }
                }
            }

            // Daily Bonus Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(IndigoSecondary.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = null,
                                    tint = IndigoSecondary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Daily Bonus",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Instant +Rs. 3 PKR check-in gift",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onClaimDailyBonus,
                            enabled = !dailyBonusClaimed && !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("claim_daily_bonus_button")
                        ) {
                            Text(if (dailyBonusClaimed) "Claimed" else "Claim +3")
                        }
                    }
                }
            }

            // BB Draw Section (Free, Non-Cash Bonus Activity without paid entries or gambling)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = HeroIndigoEnd),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_bb_draw_prize),
                                    contentDescription = "BB Draw free bonus prize icon",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "BB Draw",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = EmeraldPrimary.copy(alpha = 0.24f)
                                        ) {
                                            Text(
                                                text = "FREE PERK",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Free non-cash bonus spin • No paid entries, no gambling",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Animated Prize Wheel Visual
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(116.dp)
                            ) {
                                val sliceColors = remember {
                                    listOf(
                                        Color(0xFF10B981),
                                        Color(0xFF6366F1),
                                        Color(0xFFF59E0B),
                                        Color(0xFFEC4899),
                                        Color(0xFF06B6D4),
                                        Color(0xFF8B5CF6)
                                    )
                                }
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val sweep = 360f / sliceColors.size
                                    rotate(wheelRotation.value) {
                                        sliceColors.forEachIndexed { idx, col ->
                                            drawArc(
                                                color = col,
                                                startAngle = idx * sweep,
                                                sweepAngle = sweep,
                                                useCenter = true,
                                                topLeft = Offset(6f, 6f),
                                                size = Size(size.width - 12f, size.height - 12f)
                                            )
                                        }
                                    }
                                    drawCircle(
                                        color = HeroIndigoStart,
                                        radius = size.minDimension * 0.16f
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.Stars,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "BrainPoints: ${profile.bbDrawPoints}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldBright
                                )
                                Text(
                                    text = "Win Hint Tokens, Time Freezes & BrainPoints once daily to boost puzzle runs.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFCBD5E1)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = {
                                        if (isSpinning || bbDrawClaimed || isBusy) return@Button
                                        isSpinning = true
                                        val chosenIdx = Random.nextInt(bbDrawPrizes.size)
                                        scope.launch {
                                            val target = wheelRotation.value + 1080f + (chosenIdx * 60f)
                                            wheelRotation.animateTo(
                                                targetValue = target,
                                                animationSpec = tween(
                                                    durationMillis = 1600,
                                                    easing = FastOutSlowInEasing
                                                )
                                            )
                                            isSpinning = false
                                            onSpinBbDraw(chosenIdx) { won ->
                                                wonDrawPrize = won
                                            }
                                        }
                                    },
                                    enabled = !bbDrawClaimed && !isSpinning && !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldBright,
                                        contentColor = Color(0xFF2B1700)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("bb_draw_spin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isSpinning -> "Spinning..."
                                            bbDrawClaimed -> "Spun Today"
                                            else -> "Spin Free BB Draw"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // AI Puzzle Coach Quick Launch Card
            item {
                Card(
                    onClick = onOpenCoach,
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_coach_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_coach_avatar),
                            contentDescription = "OwlBot AI Puzzle Coach",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AI Puzzle Coach",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = IndigoSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Stuck on a pattern? Chat with Gemini or enable High Thinking mode.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (wonDrawPrize != null) {
        val prize = wonDrawPrize!!
        AlertDialog(
            onDismissRequest = { wonDrawPrize = null },
            title = { Text("BB Draw Perk Unlocked!") },
            text = {
                Text(
                    "You won ${prize.label} from today's free non-cash BB Draw! " +
                        "Use hints and time freezes anytime during your 60-second puzzles."
                )
            },
            confirmButton = {
                TextButton(onClick = { wonDrawPrize = null }) {
                    Text("Awesome!")
                }
            }
        )
    }
}

@Composable
private fun BoosterChip(
    icon: ImageVector,
    count: Int,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun DashboardStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
