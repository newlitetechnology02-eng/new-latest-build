package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.AdMobBanner
import com.example.data.model.GreenMobEconomy
import com.example.ui.components.BalanceHeroCard
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrispMintWhite
import com.example.ui.theme.CyberTeal
import com.example.ui.theme.DarkEmeraldContainer
import com.example.ui.theme.ElectricMint
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurfaceContainer
import com.example.ui.theme.EmeraldSurfaceHigh
import com.example.ui.theme.MutedSage
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtlePine
import com.example.ui.viewmodel.DailyChartPoint
import com.example.ui.viewmodel.GreenMobDashboardData
import java.util.Locale
import kotlin.math.ceil

@Composable
fun HomeScreen(
    data: GreenMobDashboardData,
    isBusy: Boolean,
    onClaimDailyStreak: () -> Unit,
    onNavigateToVideos: () -> Unit,
    onNavigateToSpin: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Welcome back,",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage
                    )
                    Text(
                        text = data.profile.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CrispMintWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = EmeraldSurfaceContainer,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, EmeraldBorder)
                ) {
                    Text(
                        text = data.profile.greenMobId,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricMint,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            BalanceHeroCard(
                coins = data.profile.coinBalance,
                activeMultiplier = data.activeMultiplier
            )
        }

        // Quick Action Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = "Watch Videos",
                    subtitle = "${data.videosWatchedToday}/50 Today",
                    accent = NeonEmerald,
                    onClick = onNavigateToVideos,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_watch_videos_card")
                )
                QuickActionCard(
                    title = "Spin & Win",
                    subtitle = "Up to 5x Coins",
                    accent = CoinGold,
                    onClick = onNavigateToSpin,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_spin_win_card")
                )
            }
        }

        // 14-Day Daily Login Streak
        item {
            DailyLoginStreakCard(
                data = data,
                isBusy = isBusy,
                onClaim = onClaimDailyStreak
            )
        }

        // Earning Analytics Chart
        item {
            EarningAnalyticsChartCard(
                points = data.weeklyChart,
                totalEarned = data.profile.totalEarnedCoins,
                tasksCompleted = data.profile.tasksCompleted
            )
        }

        // 1-Month Rs 349 Motivation Graphical Representation
        item {
            Monthly349GoalCard(
                currentCoins = data.profile.coinBalance,
                videosToday = data.videosWatchedToday,
                activeMultiplier = data.activeMultiplier
            )
        }

        // AdMob Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = CarbonSurface,
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SPONSORED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSage
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AdMobBanner()
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (accent == NeonEmerald) Icons.Filled.PlayArrow else Icons.Filled.Stars,
                    contentDescription = title,
                    tint = accent
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispMintWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun DailyLoginStreakCard(
    data: GreenMobDashboardData,
    isBusy: Boolean,
    onClaim: () -> Unit
) {
    val currentDay = data.profile.dailyStreakDay.toInt()
    val effectiveReward = data.nextStreakBaseCoins * data.activeMultiplier

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = CoinGold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "14-Day Daily Login Streak",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispMintWhite
                        )
                        Text(
                            text = "Starts at 2 coins, +0.5/day • Resets after Day 14",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSage
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((1..14).toList()) { day ->
                    val reward = GreenMobEconomy.streakRewardForDay(day)
                    val isClaimed = day <= currentDay && !(currentDay == 14 && data.canClaimDailyCheckIn)
                    val isNext = day == data.nextStreakDay && data.canClaimDailyCheckIn

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = when {
                            isNext -> DarkEmeraldContainer
                            isClaimed -> EmeraldSurfaceHigh
                            else -> ObsidianBlack.copy(alpha = 0.7f)
                        },
                        border = BorderStroke(
                            width = if (isNext) 1.5.dp else 1.dp,
                            color = when {
                                isNext -> NeonEmerald
                                isClaimed -> CyberTeal
                                else -> SubtlePine
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .width(66.dp)
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Day $day",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isNext) ElectricMint else MutedSage
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "+${GreenMobEconomy.formatCoins(reward)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isClaimed) CyberTeal else CoinGold,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            if (isClaimed) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Claimed",
                                    tint = CyberTeal,
                                    modifier = Modifier.size(14.dp)
                                )
                            } else {
                                Text(
                                    text = if (isNext) "READY" else "LOCKED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isNext) NeonEmerald else SubtlePine
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onClaim,
                enabled = data.canClaimDailyCheckIn && !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("claim_daily_streak_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonEmerald,
                    contentColor = ObsidianBlack,
                    disabledContainerColor = EmeraldSurfaceHigh,
                    disabledContentColor = MutedSage
                )
            ) {
                Text(
                    text = if (data.canClaimDailyCheckIn) {
                        "Claim Day ${data.nextStreakDay} (+${GreenMobEconomy.formatCoins(effectiveReward)} Coins)"
                    } else {
                        "Today's Streak Claimed • Next: Day ${data.nextStreakDay}"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun EarningAnalyticsChartCard(
    points: List<DailyChartPoint>,
    totalEarned: Double,
    tasksCompleted: Long
) {
    val maxCoins = remember(points) {
        (points.maxOfOrNull { it.earnedCoins } ?: 10.0).coerceAtLeast(10.0)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoGraph,
                        contentDescription = null,
                        tint = ElectricMint
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "7-Day Earning Analytics",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispMintWhite
                        )
                        Text(
                            text = "Lifetime: ${GreenMobEconomy.formatCoins(totalEarned)} coins • $tasksCompleted tasks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSage
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (points.all { it.earnedCoins == 0.0 }) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ObsidianBlack.copy(alpha = 0.65f),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, SubtlePine)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No earnings recorded yet this week",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrispMintWhite
                        )
                        Text(
                            text = "Claim today's streak, spin the wheel, or watch videos to light up your chart!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSage
                        )
                    }
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .padding(horizontal = 4.dp)
                ) {
                    val count = points.size
                    val chartBottom = size.height - 8.dp.toPx()
                    val chartTop = 14.dp.toPx()
                    val chartHeight = (chartBottom - chartTop).coerceAtLeast(10f)
                    val slotW = size.width / count
                    val barW = (slotW * 0.46f).coerceAtMost(28.dp.toPx())

                    // Subtle grid lines
                    for (lineIdx in 0..2) {
                        val y = chartTop + chartHeight * (lineIdx / 2f)
                        drawLine(
                            color = EmeraldBorder.copy(alpha = 0.45f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val linePath = Path()
                    val centers = mutableListOf<Offset>()

                    points.forEachIndexed { index, pt ->
                        val ratio = (pt.earnedCoins / maxCoins).toFloat().coerceIn(0f, 1f)
                        val barH = (chartHeight * ratio).coerceAtLeast(4.dp.toPx())
                        val centerX = slotW * index + slotW / 2f
                        val topY = chartBottom - barH

                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(ElectricMint, NeonEmerald.copy(alpha = 0.25f))
                            ),
                            topLeft = Offset(centerX - barW / 2f, topY),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        centers.add(Offset(centerX, topY))
                    }

                    centers.forEachIndexed { idx, pt ->
                        if (idx == 0) linePath.moveTo(pt.x, pt.y) else linePath.lineTo(pt.x, pt.y)
                    }
                    drawPath(
                        path = linePath,
                        color = CoinGold,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                    centers.forEach { pt ->
                        drawCircle(color = CoinGold, radius = 3.5.dp.toPx(), center = pt)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    points.forEach { pt ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = pt.dayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSage
                            )
                            Text(
                                text = GreenMobEconomy.formatCoins(pt.earnedCoins),
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricMint
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Monthly349GoalCard(
    currentCoins: Double,
    videosToday: Long,
    activeMultiplier: Double
) {
    var selectedGoalIndex by remember { mutableIntStateOf(0) }
    val goalTitles = listOf("₹349 Recharge", "₹349 Gift Card", "₹349 UPI / Bank")
    val goalIcons = listOf(Icons.Filled.PhoneAndroid, Icons.Filled.CardGiftcard, Icons.Filled.AccountBalance)

    val progress = (currentCoins / GreenMobEconomy.GOAL_349_COINS).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(700),
        label = "goal_progress"
    )
    val remainingCoins = (GreenMobEconomy.GOAL_349_COINS - currentCoins).coerceAtLeast(0.0)
    val dailyVideoCapacityCoins = GreenMobEconomy.MAX_DAILY_VIDEOS * GreenMobEconomy.BASE_VIDEO_REWARD * activeMultiplier
    val estDaysRemaining = if (remainingCoins <= 0.0) 0 else ceil(remainingCoins / dailyVideoCapacityCoins).toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "1-Month ₹349 Reward Roadmap",
                style = MaterialTheme.typography.titleMedium,
                color = CrispMintWhite
            )
            Text(
                text = "Watch 50 videos daily (250+ coins/day) to unlock ₹349 in 30 days!",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSage
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                goalTitles.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedGoalIndex == idx,
                        onClick = { selectedGoalIndex = idx },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = goalIcons[idx],
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DarkEmeraldContainer,
                            selectedLabelColor = ElectricMint,
                            selectedLeadingIconColor = ElectricMint,
                            containerColor = ObsidianBlack,
                            labelColor = MutedSage
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedGoalIndex == idx,
                            borderColor = EmeraldBorder,
                            selectedBorderColor = NeonEmerald
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(86.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 9.dp.toPx()
                        drawArc(
                            color = ObsidianBlack,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(NeonEmerald, ElectricMint, CyberTeal, NeonEmerald)),
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricMint,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Target: ${goalTitles[selectedGoalIndex]}",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrispMintWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${GreenMobEconomy.formatCoins(currentCoins)} / 7,468 coins",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectricMint,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (estDaysRemaining == 0) {
                            "Goal unlocked! Ready to redeem ₹349 now."
                        } else {
                            "$estDaysRemaining days left at 50 videos/day • Today: $videosToday/50"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (videosToday / 50f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = CoinGold,
                        trackColor = ObsidianBlack
                    )
                }
            }
        }
    }
}
