package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GreenMobEconomy
import com.example.ui.theme.AirtelRed
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.AmazonOrange
import com.example.ui.theme.BsnlBlue
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrispMintWhite
import com.example.ui.theme.CyberTeal
import com.example.ui.theme.ElectricMint
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurfaceContainer
import com.example.ui.theme.FlipkartBlue
import com.example.ui.theme.JioBlue
import com.example.ui.theme.MutedSage
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.UpiGreen
import com.example.ui.theme.UpiOrange
import com.example.ui.theme.ViRed
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SparkParticle(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phase: Float,
    val speed: Float
)

@Composable
fun SparklingSlashBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "slash_sparkles")
    val slashProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slash_progress"
    )
    val twinkle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "twinkle"
    )

    val particles = remember {
        val rng = Random(42)
        List(36) {
            SparkParticle(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusDp = 1.5f + rng.nextFloat() * 3.5f,
                phase = rng.nextFloat() * 6.28f,
                speed = 0.6f + rng.nextFloat() * 1.4f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep obsidian to dark forest radial gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF030705),
                    Color(0xFF07160D),
                    Color(0xFF030805)
                )
            )
        )

        // Diagonal animated emerald light slashes
        val slashCount = 5
        for (i in 0 until slashCount) {
            val offsetPhase = (slashProgress + i * 0.22f) % 1.25f - 0.15f
            val startX = w * offsetPhase - h * 0.25f
            val endX = startX + h * 0.55f
            val alpha = (1f - kotlin.math.abs(offsetPhase - 0.5f) * 1.5f).coerceIn(0.05f, 0.38f)

            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        NeonEmerald.copy(alpha = alpha),
                        ElectricMint.copy(alpha = alpha * 1.3f),
                        Color.Transparent
                    ),
                    start = Offset(startX, 0f),
                    end = Offset(endX, h)
                ),
                start = Offset(startX, 0f),
                end = Offset(endX, h),
                strokeWidth = (18f + (i % 3) * 14f) * density,
                cap = StrokeCap.Round
            )
        }

        // Sharp bright accent slash streaks
        val fastShift = (slashProgress * 1.6f) % 1.4f - 0.2f
        val sx = w * fastShift
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, ElectricMint.copy(alpha = 0.55f), Color.Transparent),
                start = Offset(sx - 120f, 0f),
                end = Offset(sx + 260f, h)
            ),
            start = Offset(sx - 120f, 0f),
            end = Offset(sx + 260f, h),
            strokeWidth = 3f * density,
            cap = StrokeCap.Round
        )

        // Sparkling emerald & mint stars
        particles.forEach { p ->
            val pulse = 0.25f + 0.75f * ((sin(twinkle * p.speed + p.phase) + 1f) * 0.5f)
            val cx = p.xFrac * w
            val cy = p.yFrac * h
            val r = p.radiusDp * density

            drawCircle(
                color = NeonEmerald.copy(alpha = pulse * 0.25f),
                radius = r * 2.6f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = if (p.radiusDp > 3.5f) CrispMintWhite.copy(alpha = pulse) else ElectricMint.copy(alpha = pulse),
                radius = r,
                center = Offset(cx, cy)
            )
            if (p.radiusDp > 3.2f) {
                val cross = r * 2.4f
                drawLine(
                    color = CrispMintWhite.copy(alpha = pulse * 0.8f),
                    start = Offset(cx - cross, cy),
                    end = Offset(cx + cross, cy),
                    strokeWidth = 1.2f * density
                )
                drawLine(
                    color = CrispMintWhite.copy(alpha = pulse * 0.8f),
                    start = Offset(cx, cy - cross),
                    end = Offset(cx, cy + cross),
                    strokeWidth = 1.2f * density
                )
            }
        }
    }
}

@Composable
fun BalanceHeroCard(
    coins: Double,
    activeMultiplier: Double,
    modifier: Modifier = Modifier
) {
    val inrValue = GreenMobEconomy.coinsToInr(coins)
    val usdValue = GreenMobEconomy.coinsToUsd(coins)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, EmeraldBorder),
        colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_reward_hero_1797403270986),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.32f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBlack.copy(alpha = 0.88f),
                                ObsidianBlack.copy(alpha = 0.58f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GREENMOB WALLET",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricMint
                    )
                    if (activeMultiplier > 1.0) {
                        Surface(
                            color = NeonEmerald.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, NeonEmerald)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Active Bonus",
                                    tint = CoinGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${GreenMobEconomy.formatCoins(activeMultiplier)}x BOOST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = GreenMobEconomy.formatCoins(coins),
                        style = MaterialTheme.typography.displayLarge,
                        color = CrispMintWhite
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "COINS",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonEmerald,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        color = ObsidianBlack.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, EmeraldBorder)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = "Approx. INR (₹)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSage
                            )
                            Text(
                                text = String.format(Locale.US, "₹ %.2f", inrValue),
                                style = MaterialTheme.typography.titleLarge,
                                color = ElectricMint,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "1 ₹ = 21.4 coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSage
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        color = ObsidianBlack.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, EmeraldBorder)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = "Approx. USD ($)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSage
                            )
                            Text(
                                text = String.format(Locale.US, "$ %.2f", usdValue),
                                style = MaterialTheme.typography.titleLarge,
                                color = CyberTeal,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "1 $ = 1,862 coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSage
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PartnerLogoBadge(
    provider: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val key = provider.trim().uppercase(Locale.US)
    val (bgColor, accentColor, monogram) = when {
        key.contains("AMAZON") -> Triple(Color(0xFF1F262E), AmazonOrange, "a")
        key.contains("FLIPKART") -> Triple(FlipkartBlue, CoinGold, "Fk")
        key.contains("UPI") -> Triple(Color(0xFF12241A), UpiGreen, "UPI")
        key.contains("AIRTEL") -> Triple(AirtelRed, Color.White, "air")
        key.contains("JIO") -> Triple(JioBlue, Color.White, "Jio")
        key.contains("VI") -> Triple(ViRed, CoinGold, "Vi!")
        key.contains("BSNL") -> Triple(BsnlBlue, CoinGold, "BSNL")
        else -> Triple(Color(0xFF0E2A33), CyberTeal, "ML")
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.5.dp, accentColor.copy(alpha = 0.8f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (key.contains("AMAZON")) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "a",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Canvas(modifier = Modifier.width(20.dp).height(4.dp)) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        quadraticTo(this@Canvas.size.width / 2f, this@Canvas.size.height * 1.4f, this@Canvas.size.width, 0f)
                    }
                    drawPath(path, color = AmazonOrange)
                }
            }
        } else if (key.contains("UPI")) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "UPI",
                    color = CrispMintWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(Modifier.size(8.dp, 3.dp).background(UpiOrange, RoundedCornerShape(2.dp)))
                    Box(Modifier.size(8.dp, 3.dp).background(UpiGreen, RoundedCornerShape(2.dp)))
                }
            }
        } else {
            Text(
                text = monogram,
                color = accentColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (monogram.length > 3) 10.sp else 14.sp
            )
        }
    }
}

@Composable
fun NoInternetGateScreen(
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Mini top notification pill
            Surface(
                color = AlertRedContainer,
                border = BorderStroke(1.dp, AlertRed),
                shape = RoundedCornerShape(999.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.WifiOff,
                        contentDescription = null,
                        tint = AlertRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SYSTEM ALERT: NO INTERNET CONNECTION",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispMintWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(AlertRedContainer)
                    .border(2.dp, AlertRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.WifiOff,
                    contentDescription = "Offline",
                    tint = AlertRed,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.no_internet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = CrispMintWhite,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.no_internet_message),
                style = MaterialTheme.typography.bodyLarge,
                color = MutedSage,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("retry_connection_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonEmerald,
                    contentColor = ObsidianBlack
                )
            ) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.retry_connection),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_network_settings_button"),
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Icon(imageVector = Icons.Filled.Settings, contentDescription = null, tint = ElectricMint)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.open_network_settings),
                    style = MaterialTheme.typography.titleSmall,
                    color = ElectricMint
                )
            }
        }
    }
}
