package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ads.AdMobBanner
import com.example.ads.AdMobManager
import com.example.auth.findActivity
import com.example.data.model.GreenMobEconomy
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
import com.example.ui.viewmodel.GreenMobDashboardData
import kotlinx.coroutines.delay

@Composable
fun WatchVideosScreen(
    data: GreenMobDashboardData,
    isBusy: Boolean,
    adMobManager: AdMobManager,
    onVideoCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val watched = data.videosWatchedToday.toInt()
    val maxVideos = GreenMobEconomy.MAX_DAILY_VIDEOS
    val remaining = (maxVideos - watched).coerceAtLeast(0)
    val rewardPerVideo = GreenMobEconomy.BASE_VIDEO_REWARD * data.activeMultiplier

    var showRewardedAdFallback by remember { mutableStateOf(false) }
    var adSecondsLeft by remember { mutableIntStateOf(5) }

    LaunchedEffect(showRewardedAdFallback) {
        if (showRewardedAdFallback) {
            adSecondsLeft = 5
            while (adSecondsLeft > 0) {
                delay(1000L)
                adSecondsLeft -= 1
            }
            showRewardedAdFallback = false
            onVideoCompleted()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Watch Rewarded Videos",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispMintWhite
                )
                Text(
                    text = "50 videos daily limit • Earn ${GreenMobEconomy.formatCoins(rewardPerVideo)} coins per video",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElectricMint
                )
            }
        }

        // Daily Video Quota Ring Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(144.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val frac = (watched / maxVideos.toFloat()).coerceIn(0f, 1f)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 12.dp.toPx()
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
                                sweepAngle = 360f * frac,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$watched / $maxVideos",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CrispMintWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "TODAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricMint
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (remaining > 0) {
                            "$remaining videos remaining today • Potential: +${GreenMobEconomy.formatCoins(remaining * rewardPerVideo)} coins"
                        } else {
                            "Daily 50/50 video goal completed! Resets tomorrow."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSage,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (remaining <= 0 || isBusy) return@Button
                            val showed = adMobManager.showRewardedAd(
                                activity = activity,
                                onRewardEarned = { onVideoCompleted() },
                                onAdDismissed = {}
                            )
                            if (!showed) {
                                showRewardedAdFallback = true
                            }
                        },
                        enabled = remaining > 0 && !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("watch_video_ad_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonEmerald,
                            contentColor = ObsidianBlack,
                            disabledContainerColor = EmeraldSurfaceHigh,
                            disabledContentColor = MutedSage
                        )
                    ) {
                        Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (remaining > 0) {
                                "Watch AdMob Video (+${GreenMobEconomy.formatCoins(rewardPerVideo)} Coins)"
                            } else {
                                "50/50 Daily Limit Reached"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Daily Milestones
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Daily 50-Video Checkpoints",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispMintWhite
                    )
                    listOf(
                        10 to "Warmup • 50+ Base Coins",
                        25 to "Halfway • 125+ Base Coins",
                        50 to "Full Daily Pace • On Track for ₹349 in 30 Days!"
                    ).forEach { (target, desc) ->
                        val reached = watched >= target
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .background(ObsidianBlack.copy(alpha = 0.6f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (reached) DarkEmeraldContainer else EmeraldSurfaceHigh),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (reached) Icons.Filled.CheckCircle else Icons.Filled.OndemandVideo,
                                        contentDescription = null,
                                        tint = if (reached) NeonEmerald else MutedSage,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "$target / 50 Videos",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrispMintWhite
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSage
                                    )
                                }
                            }
                            Text(
                                text = if (reached) "DONE" else "${(watched.coerceAtMost(target) * 100 / target)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (reached) NeonEmerald else CoinGold
                            )
                        }
                    }
                }
            }
        }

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
                        text = "ADMOB VIDEO PARTNER BANNER",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSage
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AdMobBanner()
                }
            }
        }
    }

    if (showRewardedAdFallback) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = ObsidianBlack,
            icon = {
                Icon(
                    imageVector = Icons.Filled.OndemandVideo,
                    contentDescription = null,
                    tint = NeonEmerald,
                    modifier = Modifier.size(38.dp)
                )
            },
            title = {
                Text(
                    text = "AdMob Rewarded Ad Playing",
                    color = CrispMintWhite
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Reward (+${GreenMobEconomy.formatCoins(rewardPerVideo)} coins) unlocks in ${adSecondsLeft}s...",
                        color = MutedSage,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { (5 - adSecondsLeft) / 5f },
                        modifier = Modifier.fillMaxWidth(),
                        color = NeonEmerald,
                        trackColor = EmeraldSurfaceContainer
                    )
                }
            },
            confirmButton = {}
        )
    }
}
