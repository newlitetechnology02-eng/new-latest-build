package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val greenMobId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val coinBalance: Double = 0.0,
    val totalEarnedCoins: Double = 0.0,
    val tasksCompleted: Long = 0L,
    val withdrawalsCompleted: Long = 0L,
    val dailyStreakDay: Long = 0L,
    val lastCheckInDate: String = "",
    val dailyVideosWatched: Long = 0L,
    val lastVideoDate: String = "",
    val referralCode: String = "",
    val referredByCode: String = "",
    val referredFriendsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralBonus(
    @DocumentId val id: String = "",
    val referrerUid: String = "",
    val referredUid: String = "",
    val referredName: String = "",
    val multiplier: Double = 1.5,
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoinTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "VIDEO_WATCH",
    val title: String = "",
    val details: String = "",
    val amount: Double = 0.0,
    val multiplierApplied: Double = 1.0,
    val status: String = "COMPLETED",
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val serialNumber: Long = 0L,
    val userId: String = "",
    val greenMobId: String = "",
    val userEmail: String = "",
    val category: String = "",
    val provider: String = "",
    val tierLabel: String = "",
    val coinsCost: Long = 0L,
    val rupeeValue: Long = 0L,
    val recipientTarget: String = "",
    val secondaryTarget: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class WithdrawalCategory(val title: String, val code: String) {
    GIFT_CARD("Gift Cards", "GIFT_CARD"),
    UPI_TRANSFER("UPI / Bank", "UPI_TRANSFER"),
    MOBILE_RECHARGE("Mobile Recharge", "MOBILE_RECHARGE"),
    MLBB_DIAMONDS("MLBB Diamonds", "MLBB_DIAMONDS")
}

data class WithdrawalTier(
    val id: String,
    val label: String,
    val subtitle: String,
    val coinsCost: Long,
    val rupeeValue: Long
)

data class SpinSlice(
    val index: Int,
    val coins: Double,
    val label: String,
    val probabilityLabel: String,
    val weight: Int
)

object GreenMobEconomy {
    const val COINS_PER_RUPEE = 21.4
    const val COINS_PER_USD = 1862.0
    const val MAX_DAILY_VIDEOS = 50
    const val BASE_VIDEO_REWARD = 5.0
    const val GOAL_349_COINS = 7468.0
    const val STREAK_CYCLE_DAYS = 14

    private val secureRandom = SecureRandom()

    val spinSlices: List<SpinSlice> = listOf(
        SpinSlice(0, 2.0, "2 Coins", "50%", 500),
        SpinSlice(1, 2.25, "2.25 Coins", "25%", 250),
        SpinSlice(2, 2.5, "2.5 Coins", "17%", 170),
        SpinSlice(3, 4.5, "4.5 Coins", "5%", 50),
        SpinSlice(4, 5.0, "5 Coins", "2.5%", 25)
    )

    fun rollSpinSlice(): SpinSlice {
        val totalWeight = spinSlices.sumOf { it.weight }
        val roll = secureRandom.nextInt(totalWeight)
        var cumulative = 0
        for (slice in spinSlices) {
            cumulative += slice.weight
            if (roll < cumulative) return slice
        }
        return spinSlices.first()
    }

    fun coinsToInr(coins: Double): Double = coins / COINS_PER_RUPEE

    fun coinsToUsd(coins: Double): Double = coins / COINS_PER_USD

    fun formatCoins(coins: Double): String {
        val rounded = kotlin.math.round(coins * 100.0) / 100.0
        return if (rounded % 1.0 == 0.0) {
            String.format(Locale.US, "%.0f", rounded)
        } else if ((rounded * 10.0) % 1.0 == 0.0) {
            String.format(Locale.US, "%.1f", rounded)
        } else {
            String.format(Locale.US, "%.2f", rounded)
        }
    }

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /**
     * Daily login starts at 2.0 coins on Day 1, adds +0.5 each consecutive day,
     * and resets back to Day 1 (2.0 coins) after reaching Day 14 (8.5 coins).
     */
    fun nextStreakDayAndReward(currentStreakDay: Long): Pair<Int, Double> {
        val nextDay = if (currentStreakDay <= 0L || currentStreakDay >= STREAK_CYCLE_DAYS) {
            1
        } else {
            currentStreakDay.toInt() + 1
        }
        val reward = 2.0 + (nextDay - 1) * 0.5
        return nextDay to reward
    }

    fun streakRewardForDay(day: Int): Double = 2.0 + (day - 1) * 0.5

    /**
     * Each qualifying referred friend grants an independent 1-day 1.5x bonus.
     * 0 active friends -> 1.0x
     * 1 active friend  -> 1.5x
     * N active friends -> 1.0 + (0.5 * N)
     */
    fun computeMultiplier(activeBonusesCount: Int): Double {
        return if (activeBonusesCount <= 0) 1.0 else 1.0 + (0.5 * activeBonusesCount)
    }

    val giftCardTiers = listOf(
        WithdrawalTier("gc_100", "Rs 100 Gift Card", "Instant Digital Voucher", 2144L, 100L),
        WithdrawalTier("gc_250", "Rs 250 Gift Card", "Popular Choice", 5360L, 250L),
        WithdrawalTier("gc_500", "Rs 500 Gift Card", "Value Pack", 10720L, 500L),
        WithdrawalTier("gc_750", "Rs 750 Gift Card", "Pro Saver", 16080L, 750L),
        WithdrawalTier("gc_1000", "Rs 1,000 Gift Card", "Mega Voucher", 21440L, 1000L)
    )

    val upiTiers = listOf(
        WithdrawalTier("upi_100", "Rs 100 UPI / Bank", "Direct Transfer", 2144L, 100L),
        WithdrawalTier("upi_250", "Rs 250 UPI / Bank", "Fast Payout", 5360L, 250L),
        WithdrawalTier("upi_500", "Rs 500 UPI / Bank", "Standard Payout", 10720L, 500L),
        WithdrawalTier("upi_750", "Rs 750 UPI / Bank", "High Value", 16080L, 750L),
        WithdrawalTier("upi_1000", "Rs 1,000 UPI / Bank", "Max Tier Payout", 21440L, 1000L)
    )

    val mobileRechargeTiers = listOf(
        WithdrawalTier("mob_22", "Rs 22 (1GB Pack)", "1GB Data Booster", 471L, 22L),
        WithdrawalTier("mob_33", "Rs 33 (2GB Pack)", "2GB Data Booster", 707L, 33L),
        WithdrawalTier("mob_349", "Rs 349 (28 Days Unlimited 5G + 2GB/day)", "1-Month Target Pack", 7468L, 349L),
        WithdrawalTier("mob_399", "Rs 399 (4G + 5G Unlimited, 28 Days)", "Super Unlimited Pack", 8539L, 399L)
    )

    val mlbbTiers = listOf(
        WithdrawalTier("mlbb_weekly", "1x Weekly Pass", "Weekly Diamond Pass", 3645L, 170L),
        WithdrawalTier("mlbb_5", "5 Diamonds", "Starter Top-Up", 322L, 15L),
        WithdrawalTier("mlbb_11", "11 Diamonds", "Quick Top-Up", 494L, 23L),
        WithdrawalTier("mlbb_14", "14 Diamonds", "Bonus Top-Up", 536L, 25L)
    )
}
