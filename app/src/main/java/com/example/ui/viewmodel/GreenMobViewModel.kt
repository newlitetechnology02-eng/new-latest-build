package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CoinTransaction
import com.example.data.model.GreenMobEconomy
import com.example.data.model.ReferralBonus
import com.example.data.model.SpinSlice
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawalCategory
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalTier
import com.example.data.repository.GreenMobRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DailyChartPoint(
    val dayLabel: String,
    val dateKey: String,
    val earnedCoins: Double
)

data class GreenMobDashboardData(
    val profile: UserProfile,
    val transactions: List<CoinTransaction>,
    val withdrawals: List<WithdrawalRequest>,
    val activeReferralBonuses: List<ReferralBonus>,
    val activeMultiplier: Double,
    val videosWatchedToday: Long,
    val canClaimDailyCheckIn: Boolean,
    val nextStreakDay: Int,
    val nextStreakBaseCoins: Double,
    val weeklyChart: List<DailyChartPoint>
)

class GreenMobViewModel(
    private val repository: GreenMobRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    private val _profileSyncError = MutableStateFlow<String?>(null)

    init {
        syncUserProfile()
    }

    fun syncUserProfile() {
        viewModelScope.launch {
            _profileSyncError.value = null
            val user = Firebase.auth.currentUser
            if (user != null && user.uid == currentUserId) {
                repository.ensureUserProfile(user).onFailure { err ->
                    _profileSyncError.value = err.localizedMessage ?: "Failed to sync user profile"
                    _actionError.value = _profileSyncError.value
                }
            }
        }
    }

    val dashboardState: StateFlow<UiState<GreenMobDashboardData>> = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeTransactions(currentUserId),
        repository.observeWithdrawals(currentUserId),
        repository.observeReferralBonuses(currentUserId),
        _profileSyncError
    ) { profile, transactions, withdrawals, referralBonuses, syncError ->
        if (profile == null) {
            return@combine if (syncError != null) {
                UiState.Error(syncError)
            } else {
                UiState.Loading
            }
        }

        val nowMillis = System.currentTimeMillis()
        val activeBonuses = referralBonuses.filter { bonus ->
            (bonus.expiresAt?.toDate()?.time ?: 0L) > nowMillis
        }
        val multiplier = GreenMobEconomy.computeMultiplier(activeBonuses.size)
        val todayKey = GreenMobEconomy.todayDateKey()
        val videosToday = if (profile.lastVideoDate == todayKey) {
            profile.dailyVideosWatched.coerceIn(0L, GreenMobEconomy.MAX_DAILY_VIDEOS.toLong())
        } else {
            0L
        }
        val canClaimDaily = profile.lastCheckInDate != todayKey
        val (nextDay, nextBase) = GreenMobEconomy.nextStreakDayAndReward(profile.dailyStreakDay)

        val weeklyChart = buildLast7DaysChart(transactions)

        UiState.Success(
            GreenMobDashboardData(
                profile = profile,
                transactions = transactions,
                withdrawals = withdrawals,
                activeReferralBonuses = activeBonuses,
                activeMultiplier = multiplier,
                videosWatchedToday = videosToday,
                canClaimDailyCheckIn = canClaimDaily,
                nextStreakDay = nextDay,
                nextStreakBaseCoins = nextBase,
                weeklyChart = weeklyChart
            )
        )
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing GreenMob dashboard", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to sync GreenMob data"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    fun clearMessages() {
        _actionMessage.value = null
        _actionError.value = null
    }

    fun claimDailyCheckIn(data: GreenMobDashboardData) {
        if (_isActionBusy.value) return
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.claimDailyLogin(data.profile, data.activeMultiplier)
                .onSuccess { earned ->
                    _actionMessage.value =
                        "Day ${data.nextStreakDay} streak claimed: +${GreenMobEconomy.formatCoins(earned)} coins!"
                }
                .onFailure { err ->
                    _actionError.value = err.localizedMessage ?: "Could not claim daily reward"
                }
            _isActionBusy.value = false
        }
    }

    fun recordVideoReward(data: GreenMobDashboardData) {
        if (_isActionBusy.value) return
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.recordVideoWatched(data.profile, data.activeMultiplier)
                .onSuccess { earned ->
                    _actionMessage.value =
                        "Video reward credited: +${GreenMobEconomy.formatCoins(earned)} coins!"
                }
                .onFailure { err ->
                    _actionError.value = err.localizedMessage ?: "Could not credit video reward"
                }
            _isActionBusy.value = false
        }
    }

    fun recordSpinReward(data: GreenMobDashboardData, slice: SpinSlice) {
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.recordSpinReward(data.profile, slice.coins, data.activeMultiplier)
                .onSuccess { earned ->
                    _actionMessage.value =
                        "Spin won +${GreenMobEconomy.formatCoins(earned)} coins!"
                }
                .onFailure { err ->
                    _actionError.value = err.localizedMessage ?: "Could not credit spin reward"
                }
            _isActionBusy.value = false
        }
    }

    fun applyReferralCode(data: GreenMobDashboardData, code: String) {
        if (_isActionBusy.value) return
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.applyFriendReferralCode(data.profile, code)
                .onSuccess { msg -> _actionMessage.value = msg }
                .onFailure { err ->
                    _actionError.value = err.localizedMessage ?: "Failed to apply referral code"
                }
            _isActionBusy.value = false
        }
    }

    fun submitWithdrawal(
        data: GreenMobDashboardData,
        category: WithdrawalCategory,
        provider: String,
        tier: WithdrawalTier,
        recipientTarget: String,
        secondaryTarget: String,
        onSubmitted: (Long) -> Unit
    ) {
        if (_isActionBusy.value) return
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.submitWithdrawalRequest(
                profile = data.profile,
                category = category,
                provider = provider,
                tier = tier,
                recipientTarget = recipientTarget,
                secondaryTarget = secondaryTarget
            )
                .onSuccess { serial ->
                    _actionMessage.value = "Withdrawal #$serial queued in serial order!"
                    onSubmitted(serial)
                }
                .onFailure { err ->
                    _actionError.value = err.localizedMessage ?: "Withdrawal submission failed"
                }
            _isActionBusy.value = false
        }
    }

    private fun buildLast7DaysChart(transactions: List<CoinTransaction>): List<DailyChartPoint> {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("EEE", Locale.US)
        val totalsByDate = transactions
            .filter { it.amount > 0.0 && it.dateKey.isNotBlank() }
            .groupBy { it.dateKey }
            .mapValues { (_, list) -> list.sumOf { it.amount } }

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        val points = mutableListOf<DailyChartPoint>()
        repeat(7) {
            val date = cal.time
            val key = keyFmt.format(date)
            val label = labelFmt.format(date)
            points.add(
                DailyChartPoint(
                    dayLabel = label,
                    dateKey = key,
                    earnedCoins = totalsByDate[key] ?: 0.0
                )
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return points
    }

    private companion object {
        const val TAG = "GreenMobVM"
    }
}
