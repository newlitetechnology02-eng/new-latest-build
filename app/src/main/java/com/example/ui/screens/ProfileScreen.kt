package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GreenMobEconomy
import com.example.data.model.ReferralBonus
import com.example.ui.theme.AlertRed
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
import com.example.ui.viewmodel.GreenMobDashboardData
import java.util.Locale

@Composable
fun ProfileScreen(
    data: GreenMobDashboardData,
    isBusy: Boolean,
    onApplyReferralCode: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var friendCodeInput by remember { mutableStateOf("") }
    val profile = data.profile

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Identity & Anti-Hacking Unique ID Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(DarkEmeraldContainer)
                                .border(2.dp, NeonEmerald, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.displayName.firstOrNull()?.uppercase() ?: "G",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ElectricMint
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = CrispMintWhite
                            )
                            Text(
                                text = profile.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSage
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ObsidianBlack,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, EmeraldBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Anti-Hacking ID",
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "UNIQUE ANTI-HACK USER ID",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSage
                                    )
                                    Text(
                                        text = profile.greenMobId,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ElectricMint,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    copyToClipboard(context, "GreenMob ID", profile.greenMobId)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy User ID",
                                    tint = CrispMintWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatBox("Tasks", "${profile.tasksCompleted}", Modifier.weight(1f))
                        ProfileStatBox("Withdrawals", "${profile.withdrawalsCompleted}", Modifier.weight(1f))
                        ProfileStatBox("Coins", GreenMobEconomy.formatCoins(profile.coinBalance), Modifier.weight(1f))
                    }
                }
            }
        }

        // Friend Referral Codes & 1.5x 1-Day Proportional Bonuses
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.GroupAdd,
                                contentDescription = null,
                                tint = ElectricMint
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Refer Friends • 1.5x Bonus (1 Day)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrispMintWhite
                                )
                                Text(
                                    text = "Each friend adds an independent 1-day 1.5x boost!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSage
                                )
                            }
                        }
                    }

                    // Active multiplier summary
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = DarkEmeraldContainer,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, NeonEmerald)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = CoinGold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "${data.activeReferralBonuses.size} Active Friend Passes",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrispMintWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Scales proportionally per referred friend",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSage
                                    )
                                }
                            }
                            Text(
                                text = "${GreenMobEconomy.formatCoins(data.activeMultiplier)}x",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NeonEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Share own code
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ObsidianBlack,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, EmeraldBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "YOUR REFERRAL CODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSage
                                )
                                Text(
                                    text = profile.referralCode,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CoinGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        copyToClipboard(context, "Referral Code", profile.referralCode)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "Copy Referral Code",
                                        tint = ElectricMint
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val shareText = "Join GreenMob and earn coins for UPI, Gift Cards, Recharge & MLBB! Use my referral code: ${profile.referralCode}"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share GreenMob Referral Code"))
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Share,
                                        contentDescription = "Share Referral Code",
                                        tint = NeonEmerald
                                    )
                                }
                            }
                        }
                    }

                    // Apply friend's referral code
                    if (profile.referredByCode.isBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = friendCodeInput,
                                onValueChange = { friendCodeInput = it.uppercase(Locale.US).take(16) },
                                label = { Text("Enter Friend's Code") },
                                placeholder = { Text("GMXXXXXX", color = SubtlePine) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("apply_referral_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonEmerald,
                                    unfocusedBorderColor = EmeraldBorder,
                                    focusedLabelColor = ElectricMint,
                                    unfocusedLabelColor = MutedSage,
                                    focusedTextColor = CrispMintWhite,
                                    unfocusedTextColor = CrispMintWhite
                                )
                            )
                            Button(
                                onClick = {
                                    if (friendCodeInput.isNotBlank()) {
                                        onApplyReferralCode(friendCodeInput)
                                    }
                                },
                                enabled = friendCodeInput.length >= 6 && !isBusy,
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("apply_referral_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonEmerald,
                                    contentColor = ObsidianBlack
                                )
                            ) {
                                Text("Apply", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text(
                            text = "Linked to friend code: ${profile.referredByCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTeal
                        )
                    }
                }
            }
        }

        if (data.activeReferralBonuses.isNotEmpty()) {
            items(data.activeReferralBonuses, key = { it.id }) { bonus ->
                ActiveReferralBonusCard(bonus)
            }
        }

        // 5-Star Play Store Review Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
                border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(5) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "5 Star",
                                tint = CoinGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Love GreenMob? Rate Us 5 Stars!",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispMintWhite
                    )
                    Text(
                        text = "Your 5-star review on Google Play helps us keep rewards fast and reliable.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { openPlayStoreReview(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rate_play_store_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoinGold,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.rate_five_stars),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // About Us Section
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
                        text = "About Us",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispMintWhite
                    )

                    AboutContactRow(
                        icon = Icons.Filled.Email,
                        label = "Email Support",
                        value = stringResource(R.string.about_email),
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:newlitetechnology09@gmail.com"))
                            runCatching { context.startActivity(intent) }
                        }
                    )
                    AboutContactRow(
                        icon = Icons.Filled.Phone,
                        label = "Contact Number",
                        value = stringResource(R.string.about_phone),
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:8259962550"))
                            runCatching { context.startActivity(intent) }
                        }
                    )
                    AboutContactRow(
                        icon = Icons.Filled.PhotoCamera,
                        label = "Instagram",
                        value = stringResource(R.string.about_instagram),
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/newlitetechnology09"))
                            runCatching { context.startActivity(intent) }
                        }
                    )
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.7f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = AlertRed
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out",
                    style = MaterialTheme.typography.titleSmall,
                    color = AlertRed
                )
            }
        }
    }
}

@Composable
private fun ProfileStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = ObsidianBlack,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = ElectricMint, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedSage)
        }
    }
}

@Composable
private fun ActiveReferralBonusCard(bonus: ReferralBonus) {
    val millisLeft = ((bonus.expiresAt?.toDate()?.time ?: 0L) - System.currentTimeMillis()).coerceAtLeast(0L)
    val hoursLeft = millisLeft / (1000 * 60 * 60)
    val minsLeft = (millisLeft / (1000 * 60)) % 60

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkEmeraldContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, NeonEmerald)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Friend Pass: ${bonus.referredName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispMintWhite
                )
                Text(
                    text = "Expires in ${hoursLeft}h ${minsLeft}m (1-day pass)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSage
                )
            }
            Surface(
                color = NeonEmerald,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "1.5x ACTIVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = ObsidianBlack,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun AboutContactRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = ObsidianBlack,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = ElectricMint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedSage)
                Text(text = value, style = MaterialTheme.typography.titleSmall, color = CrispMintWhite)
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied: $text", Toast.LENGTH_SHORT).show()
}

private fun openPlayStoreReview(context: Context) {
    val packageName = context.packageName
    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val webIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(marketIntent)
    } catch (_: Exception) {
        runCatching { context.startActivity(webIntent) }
    }
}
