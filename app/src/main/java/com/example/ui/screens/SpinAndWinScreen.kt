package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayCircle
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ads.AdMobManager
import com.example.auth.findActivity
import com.example.data.model.GreenMobEconomy
import com.example.data.model.SpinSlice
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
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpinAndWinScreen(
    data: GreenMobDashboardData,
    adMobManager: AdMobManager,
    onSpinReward: (SpinSlice) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()

    val slices = GreenMobEconomy.spinSlices
    val sliceSweep = 360f / slices.size
    val wheelRotation = remember { Animatable(0f) }
    var currentBaseAngle by remember { mutableFloatStateOf(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonSlice by remember { mutableStateOf<SpinSlice?>(null) }
    var showAdFallbackDialog by remember { mutableStateOf(false) }
    var adCountdown by remember { mutableIntStateOf(3) }

    val sliceColors = remember {
        listOf(
            Color(0xFF0B3D24), // 2.0 (50%)
            Color(0xFF105B35), // 2.25 (25%)
            Color(0xFF0A4A42), // 2.5 (17%)
            Color(0xFF197A42), // 4.5 (5%)
            Color(0xFF8C6D1F)  // 5.0 (2.5% Gold)
        )
    }

    LaunchedEffect(showAdFallbackDialog) {
        if (showAdFallbackDialog) {
            adCountdown = 3
            while (adCountdown > 0) {
                delay(1000L)
                adCountdown -= 1
            }
            showAdFallbackDialog = false
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Spin & Win Jackpot",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispMintWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Multiplier: ${GreenMobEconomy.formatCoins(data.activeMultiplier)}x • Balance: ${GreenMobEconomy.formatCoins(data.profile.coinBalance)} coins",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElectricMint
                )
            }
        }

        // Graphical Wheel
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 18.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val diameter = size.minDimension
                        val radius = diameter / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Outer neon glow ring
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(NeonEmerald.copy(alpha = 0.35f), Color.Transparent),
                                center = center,
                                radius = radius
                            ),
                            radius = radius,
                            center = center
                        )

                        val wheelRadius = radius - 10.dp.toPx()
                        val topLeft = Offset(center.x - wheelRadius, center.y - wheelRadius)
                        val wheelSize = Size(wheelRadius * 2f, wheelRadius * 2f)

                        rotate(degrees = wheelRotation.value, pivot = center) {
                            slices.forEachIndexed { idx, slice ->
                                val startAngle = -90f - sliceSweep / 2f + idx * sliceSweep
                                drawArc(
                                    color = sliceColors[idx],
                                    startAngle = startAngle,
                                    sweepAngle = sliceSweep,
                                    useCenter = true,
                                    topLeft = topLeft,
                                    size = wheelSize
                                )
                                drawArc(
                                    color = NeonEmerald.copy(alpha = 0.65f),
                                    startAngle = startAngle,
                                    sweepAngle = sliceSweep,
                                    useCenter = true,
                                    topLeft = topLeft,
                                    size = wheelSize,
                                    style = Stroke(width = 2.dp.toPx())
                                )

                                // Label inside wedge
                                val midAngleRad = Math.toRadians((startAngle + sliceSweep / 2f).toDouble())
                                val textR = wheelRadius * 0.62f
                                val tx = center.x + (textR * cos(midAngleRad)).toFloat()
                                val ty = center.y + (textR * sin(midAngleRad)).toFloat()

                                drawContext.canvas.nativeCanvas.apply {
                                    val paint = Paint().apply {
                                        color = android.graphics.Color.WHITE
                                        textSize = 15.dp.toPx()
                                        textAlign = Paint.Align.CENTER
                                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                                        isAntiAlias = true
                                    }
                                    drawText(
                                        "${GreenMobEconomy.formatCoins(slice.coins)}c",
                                        tx,
                                        ty + 5.dp.toPx(),
                                        paint
                                    )
                                }
                            }
                        }

                        // Outer metallic rim + bulb dots
                        drawCircle(
                            color = ElectricMint,
                            radius = wheelRadius,
                            center = center,
                            style = Stroke(width = 5.dp.toPx())
                        )
                        for (dot in 0 until 15) {
                            val angleRad = Math.toRadians((dot * 24.0))
                            val dx = center.x + (wheelRadius * cos(angleRad)).toFloat()
                            val dy = center.y + (wheelRadius * sin(angleRad)).toFloat()
                            drawCircle(
                                color = if (dot % 2 == 0) CoinGold else CrispMintWhite,
                                radius = 3.dp.toPx(),
                                center = Offset(dx, dy)
                            )
                        }
                    }

                    // Center Hub
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(ObsidianBlack)
                            .border(3.dp, CoinGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = "Spin Hub",
                            tint = NeonEmerald,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                // Top Pointer Triangle
                Canvas(modifier = Modifier.size(32.dp)) {
                    val path = Path().apply {
                        moveTo(size.width / 2f, size.height)
                        lineTo(0f, 0f)
                        lineTo(size.width, 0f)
                        close()
                    }
                    drawPath(path, color = CoinGold)
                }
            }
        }

        item {
            Button(
                onClick = {
                    if (isSpinning) return@Button
                    isSpinning = true
                    val selected = GreenMobEconomy.rollSpinSlice()
                    // Slice index i is centered at -90 + i * sliceSweep when rotation=0.
                    // Rotating clockwise by targetAngle moves slice i to top (-90):
                    // (i * sliceSweep + rot) mod 360 == 0 -> rot mod 360 == (360 - i * sliceSweep) mod 360
                    val targetMod = (360f - selected.index * sliceSweep) % 360f
                    val currentMod = ((currentBaseAngle % 360f) + 360f) % 360f
                    val deltaMod = ((targetMod - currentMod) + 360f) % 360f
                    val targetAngle = currentBaseAngle + (360f * 5f) + deltaMod

                    scope.launch {
                        wheelRotation.animateTo(
                            targetValue = targetAngle,
                            animationSpec = tween(durationMillis = 3200, easing = FastOutSlowInEasing)
                        )
                        currentBaseAngle = targetAngle
                        isSpinning = false
                        wonSlice = selected
                        onSpinReward(selected)
                    }
                },
                enabled = !isSpinning,
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("spin_wheel_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonEmerald,
                    contentColor = ObsidianBlack,
                    disabledContainerColor = EmeraldSurfaceHigh,
                    disabledContentColor = MutedSage
                )
            ) {
                Text(
                    text = if (isSpinning) "SPINNING..." else "SPIN NOW & WIN COINS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Exact Probability Rules Table
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Spin Odds & Ad Sequence Rules",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispMintWhite
                    )
                    Text(
                        text = "Every spin follows weighted odds and displays an AdMob ad right after reward collection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    slices.forEach { slice ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .background(ObsidianBlack.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = slice.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (slice.coins >= 4.5) CoinGold else ElectricMint,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = DarkEmeraldContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "${slice.probabilityLabel} Chance",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispMintWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Reward popup -> triggers mandatory AdMob ad immediately after reward!
    if (wonSlice != null) {
        val slice = wonSlice!!
        val finalCoins = slice.coins * data.activeMultiplier
        AlertDialog(
            onDismissRequest = {},
            containerColor = EmeraldSurfaceContainer,
            titleContentColor = CrispMintWhite,
            textContentColor = MutedSage,
            icon = {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = CoinGold,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = "You Won +${GreenMobEconomy.formatCoins(finalCoins)} Coins!",
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Base prize: ${slice.label} (${slice.probabilityLabel} chance) x ${GreenMobEconomy.formatCoins(data.activeMultiplier)}x bonus. Tap below to view the sponsor ad and finish this spin.",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        wonSlice = null
                        val showedRealAd = adMobManager.showInterstitialAd(activity) {}
                        if (!showedRealAd) {
                            showAdFallbackDialog = true
                        }
                    },
                    modifier = Modifier.testTag("spin_claim_and_show_ad_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonEmerald,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text("Claim & Watch Ad", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAdFallbackDialog) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = ObsidianBlack,
            icon = {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = null,
                    tint = ElectricMint,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "AdMob Sponsor Break",
                    color = CrispMintWhite
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Serving AdMob interstitial slot... (${adCountdown}s)",
                        color = MutedSage,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { (3 - adCountdown) / 3f },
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
