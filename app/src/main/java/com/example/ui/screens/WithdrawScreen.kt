package com.example.ui.screens

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CoinTransaction
import com.example.data.model.GreenMobEconomy
import com.example.data.model.WithdrawalCategory
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalTier
import com.example.ui.components.PartnerLogoBadge
import com.example.ui.theme.AlertRed
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrispMintWhite
import com.example.ui.theme.CyberTeal
import com.example.ui.theme.DarkEmeraldContainer
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ElectricMint
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurfaceContainer
import com.example.ui.theme.EmeraldSurfaceHigh
import com.example.ui.theme.MutedSage
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtlePine
import com.example.ui.viewmodel.GreenMobDashboardData
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun WithdrawScreen(
    data: GreenMobDashboardData,
    isBusy: Boolean,
    onSubmitWithdrawal: (
        category: WithdrawalCategory,
        provider: String,
        tier: WithdrawalTier,
        recipientTarget: String,
        secondaryTarget: String,
        onDone: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Redeem, 1 = History
    var selectedCategory by remember { mutableStateOf(WithdrawalCategory.GIFT_CARD) }

    // Gift Card state
    var selectedGiftBrand by remember { mutableStateOf("Amazon") }
    var giftEmail by remember { mutableStateOf(data.profile.email) }
    var selectedGiftTier by remember { mutableStateOf(GreenMobEconomy.giftCardTiers.first()) }

    // UPI state
    var upiId by remember { mutableStateOf("") }
    var upiPhone by remember { mutableStateOf("") }
    var selectedUpiTier by remember { mutableStateOf(GreenMobEconomy.upiTiers.first()) }

    // Mobile Recharge state
    var selectedOperator by remember { mutableStateOf("Airtel") }
    var rechargePhone by remember { mutableStateOf("") }
    var selectedRechargeTier by remember { mutableStateOf(GreenMobEconomy.mobileRechargeTiers[2]) }

    // MLBB state
    var mlbbGameId by remember { mutableStateOf("") }
    var mlbbServerId by remember { mutableStateOf("") }
    var selectedMlbbTier by remember { mutableStateOf(GreenMobEconomy.mlbbTiers[1]) }

    var formError by remember { mutableStateOf<String?>(null) }
    var historyFilter by remember { mutableIntStateOf(0) } // 0=All, 1=Tasks, 2=Withdrawals

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Server-Synced Balance & Counters
        item {
            Column {
                Text(
                    text = "Withdraw & History",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispMintWhite
                )
                Text(
                    text = "Balance: ${GreenMobEconomy.formatCoins(data.profile.coinBalance)} coins (≈ ₹${String.format(Locale.US, "%.2f", GreenMobEconomy.coinsToInr(data.profile.coinBalance))})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElectricMint
                )
            }
        }

        // Summary Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatMiniTile(
                    label = "Tasks Done",
                    value = "${data.profile.tasksCompleted}",
                    modifier = Modifier.weight(1f)
                )
                StatMiniTile(
                    label = "Withdrawals",
                    value = "${data.profile.withdrawalsCompleted}",
                    modifier = Modifier.weight(1f)
                )
                StatMiniTile(
                    label = "Server Coins",
                    value = GreenMobEconomy.formatCoins(data.profile.coinBalance),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Redeem vs Full History Toggle
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(EmeraldSurfaceContainer)
                    .border(1.dp, EmeraldBorder, MaterialTheme.shapes.medium)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "Redeem Options" to Icons.Filled.CardGiftcard,
                    "Full History" to Icons.Filled.History
                ).forEachIndexed { idx, (label, icon) ->
                    val selected = activeTab == idx
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.small)
                            .clickable { activeTab = idx }
                            .testTag(if (idx == 0) "withdraw_tab_redeem" else "withdraw_tab_history"),
                        color = if (selected) NeonEmerald else ObsidianBlack.copy(alpha = 0.01f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) ObsidianBlack else MutedSage,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) ObsidianBlack else CrispMintWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            // 4 Dedicated Withdrawal Subsections Selector
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WithdrawalCategory.entries) { cat ->
                        val selected = selectedCategory == cat
                        val icon = when (cat) {
                            WithdrawalCategory.GIFT_CARD -> Icons.Filled.CardGiftcard
                            WithdrawalCategory.UPI_TRANSFER -> Icons.Filled.AccountBalance
                            WithdrawalCategory.MOBILE_RECHARGE -> Icons.Filled.PhoneAndroid
                            WithdrawalCategory.MLBB_DIAMONDS -> Icons.Filled.Diamond
                        }
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedCategory = cat
                                formError = null
                            },
                            label = { Text(cat.title) },
                            leadingIcon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkEmeraldContainer,
                                selectedLabelColor = ElectricMint,
                                selectedLeadingIconColor = ElectricMint,
                                containerColor = EmeraldSurfaceContainer,
                                labelColor = MutedSage
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = EmeraldBorder,
                                selectedBorderColor = NeonEmerald
                            )
                        )
                    }
                }
            }

            // Subsection Content
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
                    border = BorderStroke(1.dp, EmeraldBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (selectedCategory) {
                            WithdrawalCategory.GIFT_CARD -> {
                                Text(
                                    text = "A. Gift Cards (Amazon & Flipkart)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrispMintWhite
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf("Amazon", "Flipkart").forEach { brand ->
                                        val isPicked = selectedGiftBrand == brand
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { selectedGiftBrand = brand },
                                            shape = MaterialTheme.shapes.medium,
                                            color = if (isPicked) DarkEmeraldContainer else ObsidianBlack,
                                            border = BorderStroke(1.5.dp, if (isPicked) NeonEmerald else EmeraldBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                PartnerLogoBadge(provider = brand, size = 38.dp)
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = brand,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = CrispMintWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                GreenMobTextField(
                                    value = giftEmail,
                                    onValueChange = { giftEmail = it; formError = null },
                                    label = "Delivery Email Address (for Gift Card Code)",
                                    placeholder = "you@example.com",
                                    keyboardType = KeyboardType.Email,
                                    testTag = "gift_card_email_input"
                                )

                                TierGridSelector(
                                    tiers = GreenMobEconomy.giftCardTiers,
                                    selectedTier = selectedGiftTier,
                                    userCoins = data.profile.coinBalance,
                                    onSelect = { selectedGiftTier = it }
                                )

                                SubmitWithdrawalButton(
                                    tier = selectedGiftTier,
                                    userCoins = data.profile.coinBalance,
                                    isBusy = isBusy,
                                    formError = formError,
                                    onClick = {
                                        val cleanEmail = giftEmail.trim()
                                        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                                            formError = "Enter a valid email address for the gift card code."
                                        } else {
                                            formError = null
                                            onSubmitWithdrawal(
                                                WithdrawalCategory.GIFT_CARD,
                                                selectedGiftBrand,
                                                selectedGiftTier,
                                                cleanEmail,
                                                ""
                                            ) { activeTab = 1 }
                                        }
                                    }
                                )
                            }

                            WithdrawalCategory.UPI_TRANSFER -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PartnerLogoBadge(provider = "UPI", size = 44.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "B. UPI / Bank Transfer",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CrispMintWhite
                                        )
                                        Text(
                                            text = "Enter your verified UPI ID & mobile number",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedSage
                                        )
                                    }
                                }

                                GreenMobTextField(
                                    value = upiId,
                                    onValueChange = { upiId = it; formError = null },
                                    label = "UPI ID",
                                    placeholder = "yourname@okaxis",
                                    testTag = "upi_id_input"
                                )

                                GreenMobTextField(
                                    value = upiPhone,
                                    onValueChange = { upiPhone = it.filter { ch -> ch.isDigit() }.take(10); formError = null },
                                    label = "Linked Phone Number",
                                    placeholder = "10-digit mobile number",
                                    keyboardType = KeyboardType.Phone,
                                    testTag = "upi_phone_input"
                                )

                                TierGridSelector(
                                    tiers = GreenMobEconomy.upiTiers,
                                    selectedTier = selectedUpiTier,
                                    userCoins = data.profile.coinBalance,
                                    onSelect = { selectedUpiTier = it }
                                )

                                SubmitWithdrawalButton(
                                    tier = selectedUpiTier,
                                    userCoins = data.profile.coinBalance,
                                    isBusy = isBusy,
                                    formError = formError,
                                    onClick = {
                                        val cleanUpi = upiId.trim()
                                        val cleanPhone = upiPhone.trim()
                                        if (!cleanUpi.contains("@") || cleanUpi.length < 5) {
                                            formError = "Enter a valid UPI ID (e.g., name@upi)."
                                        } else if (cleanPhone.length != 10) {
                                            formError = "Enter a valid 10-digit phone number."
                                        } else {
                                            formError = null
                                            onSubmitWithdrawal(
                                                WithdrawalCategory.UPI_TRANSFER,
                                                "UPI",
                                                selectedUpiTier,
                                                cleanUpi,
                                                cleanPhone
                                            ) {
                                                upiId = ""
                                                upiPhone = ""
                                                activeTab = 1
                                            }
                                        }
                                    }
                                )
                            }

                            WithdrawalCategory.MOBILE_RECHARGE -> {
                                Text(
                                    text = "C. Mobile Recharge (Airtel, Jio, Vi, BSNL)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrispMintWhite
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Airtel", "Jio", "Vi", "BSNL").forEach { op ->
                                        val picked = selectedOperator == op
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { selectedOperator = op },
                                            shape = MaterialTheme.shapes.medium,
                                            color = if (picked) DarkEmeraldContainer else ObsidianBlack,
                                            border = BorderStroke(1.5.dp, if (picked) NeonEmerald else EmeraldBorder)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                PartnerLogoBadge(provider = op, size = 36.dp)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = op,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = CrispMintWhite
                                                )
                                            }
                                        }
                                    }
                                }

                                GreenMobTextField(
                                    value = rechargePhone,
                                    onValueChange = { rechargePhone = it.filter { ch -> ch.isDigit() }.take(10); formError = null },
                                    label = "$selectedOperator Mobile Number",
                                    placeholder = "10-digit prepaid number",
                                    keyboardType = KeyboardType.Phone,
                                    testTag = "recharge_phone_input"
                                )

                                TierGridSelector(
                                    tiers = GreenMobEconomy.mobileRechargeTiers,
                                    selectedTier = selectedRechargeTier,
                                    userCoins = data.profile.coinBalance,
                                    onSelect = { selectedRechargeTier = it }
                                )

                                SubmitWithdrawalButton(
                                    tier = selectedRechargeTier,
                                    userCoins = data.profile.coinBalance,
                                    isBusy = isBusy,
                                    formError = formError,
                                    onClick = {
                                        val cleanPhone = rechargePhone.trim()
                                        if (cleanPhone.length != 10) {
                                            formError = "Enter a valid 10-digit mobile number."
                                        } else {
                                            formError = null
                                            onSubmitWithdrawal(
                                                WithdrawalCategory.MOBILE_RECHARGE,
                                                selectedOperator,
                                                selectedRechargeTier,
                                                cleanPhone,
                                                ""
                                            ) {
                                                rechargePhone = ""
                                                activeTab = 1
                                            }
                                        }
                                    }
                                )
                            }

                            WithdrawalCategory.MLBB_DIAMONDS -> {
                                Text(
                                    text = "D. Mobile Legends: Bang Bang (MLBB) Diamonds",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrispMintWhite
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(148.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .border(1.dp, DiamondCyan.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_mlbb_diamonds_1797403271743),
                                        contentDescription = "MLBB Diamond Recharge Artwork",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        color = ObsidianBlack.copy(alpha = 0.78f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = "MLBB Official Diamond & Weekly Pass Top-Up",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DiamondCyan,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    GreenMobTextField(
                                        value = mlbbGameId,
                                        onValueChange = { mlbbGameId = it.filter { ch -> ch.isDigit() }.take(15); formError = null },
                                        label = "Game ID",
                                        placeholder = "e.g. 123456789",
                                        keyboardType = KeyboardType.Number,
                                        testTag = "mlbb_game_id_input",
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    GreenMobTextField(
                                        value = mlbbServerId,
                                        onValueChange = { mlbbServerId = it.filter { ch -> ch.isDigit() }.take(6); formError = null },
                                        label = "Server ID",
                                        placeholder = "e.g. 2045",
                                        keyboardType = KeyboardType.Number,
                                        testTag = "mlbb_server_id_input",
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                TierGridSelector(
                                    tiers = GreenMobEconomy.mlbbTiers,
                                    selectedTier = selectedMlbbTier,
                                    userCoins = data.profile.coinBalance,
                                    onSelect = { selectedMlbbTier = it }
                                )

                                SubmitWithdrawalButton(
                                    tier = selectedMlbbTier,
                                    userCoins = data.profile.coinBalance,
                                    isBusy = isBusy,
                                    formError = formError,
                                    onClick = {
                                        if (mlbbGameId.length < 4) {
                                            formError = "Enter your valid MLBB Game ID."
                                        } else if (mlbbServerId.length < 3) {
                                            formError = "Enter your MLBB Server / Zone ID."
                                        } else {
                                            formError = null
                                            onSubmitWithdrawal(
                                                WithdrawalCategory.MLBB_DIAMONDS,
                                                "MLBB",
                                                selectedMlbbTier,
                                                mlbbGameId.trim(),
                                                mlbbServerId.trim()
                                            ) {
                                                mlbbGameId = ""
                                                mlbbServerId = ""
                                                activeTab = 1
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Full History Section
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All Activity", "Task Coins", "Withdrawals").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = historyFilter == idx,
                            onClick = { historyFilter = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkEmeraldContainer,
                                selectedLabelColor = ElectricMint,
                                containerColor = EmeraldSurfaceContainer,
                                labelColor = MutedSage
                            )
                        )
                    }
                }
            }

            if (historyFilter == 2 || historyFilter == 0) {
                if (data.withdrawals.isNotEmpty()) {
                    item {
                        Text(
                            text = "Serial Withdrawal Queue",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispMintWhite
                        )
                    }
                    items(data.withdrawals, key = { "wd_${it.id}" }) { req ->
                        WithdrawalHistoryCard(req)
                    }
                }
            }

            if (historyFilter == 1 || historyFilter == 0) {
                if (data.transactions.isNotEmpty()) {
                    item {
                        Text(
                            text = "Task & Coin Ledger",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispMintWhite
                        )
                    }
                    items(data.transactions, key = { "tx_${it.id}" }) { tx ->
                        TransactionHistoryCard(tx)
                    }
                }
            }

            if (data.withdrawals.isEmpty() && data.transactions.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = EmeraldSurfaceContainer,
                        border = BorderStroke(1.dp, EmeraldBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = MutedSage,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No transactions yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispMintWhite
                            )
                            Text(
                                text = "Complete tasks, spin the wheel, or submit a withdrawal to see your serial history here.",
                                style = MaterialTheme.typography.bodySmall,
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
private fun StatMiniTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = EmeraldSurfaceContainer,
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = ElectricMint, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedSage)
        }
    }
}

@Composable
private fun GreenMobTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    testTag: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = SubtlePine) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonEmerald,
            unfocusedBorderColor = EmeraldBorder,
            focusedLabelColor = ElectricMint,
            unfocusedLabelColor = MutedSage,
            focusedTextColor = CrispMintWhite,
            unfocusedTextColor = CrispMintWhite,
            cursorColor = NeonEmerald
        ),
        shape = MaterialTheme.shapes.medium
    )
}

@Composable
private fun TierGridSelector(
    tiers: List<WithdrawalTier>,
    selectedTier: WithdrawalTier,
    userCoins: Double,
    onSelect: (WithdrawalTier) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Select Package Tier",
            style = MaterialTheme.typography.labelLarge,
            color = CrispMintWhite
        )
        tiers.forEach { tier ->
            val picked = selectedTier.id == tier.id
            val affordable = userCoins >= tier.coinsCost
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(tier) }
                    .testTag("tier_${tier.id}"),
                shape = MaterialTheme.shapes.medium,
                color = if (picked) DarkEmeraldContainer else ObsidianBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.5.dp, if (picked) NeonEmerald else EmeraldBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tier.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = CrispMintWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tier.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSage
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${tier.coinsCost} coins",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (affordable) ElectricMint else CoinGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (affordable) "AVAILABLE" else "NEED MORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (affordable) NeonEmerald else MutedSage
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubmitWithdrawalButton(
    tier: WithdrawalTier,
    userCoins: Double,
    isBusy: Boolean,
    formError: String?,
    onClick: () -> Unit
) {
    val canAfford = userCoins >= tier.coinsCost
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (formError != null) {
            Text(
                text = formError,
                style = MaterialTheme.typography.bodySmall,
                color = AlertRed
            )
        }
        Button(
            onClick = onClick,
            enabled = canAfford && !isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_withdrawal_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonEmerald,
                contentColor = ObsidianBlack,
                disabledContainerColor = EmeraldSurfaceHigh,
                disabledContentColor = MutedSage
            )
        ) {
            Text(
                text = if (canAfford) {
                    "Submit Request (${tier.coinsCost} Coins)"
                } else {
                    "Need ${GreenMobEconomy.formatCoins((tier.coinsCost - userCoins).coerceAtLeast(0.0))} More Coins"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WithdrawalHistoryCard(req: WithdrawalRequest) {
    val statusColor = when (req.status.uppercase(Locale.US)) {
        "COMPLETED" -> NeonEmerald
        "PROCESSING" -> CyberTeal
        else -> CoinGold
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            PartnerLogoBadge(provider = req.provider, size = 40.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "#${req.serialNumber} • ${req.provider} • ${req.tierLabel}",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispMintWhite,
                    fontWeight = FontWeight.Bold
                )
                val targetLine = if (req.secondaryTarget.isNotBlank()) {
                    "${req.recipientTarget} (${req.secondaryTarget})"
                } else {
                    req.recipientTarget
                }
                Text(
                    text = "$targetLine • ${formatTimestamp(req.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSage
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "-${req.coinsCost}c",
                    style = MaterialTheme.typography.titleSmall,
                    color = AlertRed,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = statusColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = req.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionHistoryCard(tx: CoinTransaction) {
    val isPositive = tx.amount >= 0.0
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = EmeraldSurfaceContainer),
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = if (isPositive) NeonEmerald else CoinGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = tx.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = CrispMintWhite
                    )
                    Text(
                        text = "${tx.details} • ${formatTimestamp(tx.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage
                    )
                }
            }
            Text(
                text = if (isPositive) "+${GreenMobEconomy.formatCoins(tx.amount)}c" else "${GreenMobEconomy.formatCoins(tx.amount)}c",
                style = MaterialTheme.typography.titleSmall,
                color = if (isPositive) ElectricMint else AlertRed,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(ts.toDate())
}
