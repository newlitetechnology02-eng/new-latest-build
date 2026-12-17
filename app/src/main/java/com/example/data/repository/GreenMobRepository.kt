package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.CoinTransaction
import com.example.data.model.GreenMobEconomy
import com.example.data.model.ReferralBonus
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawalCategory
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalTier
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToLong

class GreenMobRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun roundCoins(value: Double): Double =
        (value * 100.0).roundToLong() / 100.0

    private fun buildGreenMobId(uid: String): String {
        val clean = uid.filter { it.isLetterOrDigit() }.uppercase(Locale.US)
        val suffix = clean.take(8).padEnd(8, '0')
        return "GM-$suffix"
    }

    private fun buildReferralCode(uid: String): String {
        val clean = uid.filter { it.isLetterOrDigit() }.uppercase(Locale.US)
        val suffix = clean.take(6).padEnd(6, 'X')
        return "GM$suffix"
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val snapshot = userRef.get().await()
            val cleanName = (user.displayName ?: "GreenMob Earner")
                .trim()
                .ifBlank { "GreenMob Earner" }
                .take(80)
            val cleanEmail = (user.email ?: "").trim().take(160)
            val cleanPhoto = user.photoUrl?.toString()?.take(500)?.takeIf { it.isNotBlank() }
            val referralCode = buildReferralCode(uid)

            if (!snapshot.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "greenMobId" to buildGreenMobId(uid),
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "coinBalance" to 0.0,
                    "totalEarnedCoins" to 0.0,
                    "tasksCompleted" to 0L,
                    "withdrawalsCompleted" to 0L,
                    "dailyStreakDay" to 0L,
                    "lastCheckInDate" to "",
                    "dailyVideosWatched" to 0L,
                    "lastVideoDate" to "",
                    "referralCode" to referralCode,
                    "referredByCode" to "",
                    "referredFriendsCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanPhoto != null) {
                    payload["photoUrl"] = cleanPhoto
                }
                userRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanPhoto != null) {
                    updates["photoUrl"] = cleanPhoto
                }
                userRef.update(updates).await()
            }

            // Register lookup referral code doc if not present
            val codeRef = db.collection("referral_codes").document(referralCode)
            val codeSnap = codeRef.get().await()
            if (!codeSnap.exists()) {
                codeRef.set(
                    mapOf(
                        "code" to referralCode,
                        "ownerUid" to uid,
                        "ownerName" to cleanName,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTransactions(userId: String): Flow<List<CoinTransaction>> = flow {
        val path = "users/$userId/transactions"
        emitAll(
            db.collection("users").document(userId).collection("transactions")
                .snapshots()
                .map { querySnap ->
                    querySnap.toObjects(
                        CoinTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeReferralBonuses(userId: String): Flow<List<ReferralBonus>> = flow {
        val path = "users/$userId/referral_bonuses"
        emitAll(
            db.collection("users").document(userId).collection("referral_bonuses")
                .snapshots()
                .map { querySnap ->
                    querySnap.toObjects(
                        ReferralBonus::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeWithdrawals(userId: String): Flow<List<WithdrawalRequest>> = flow {
        val path = "withdrawal_requests"
        emitAll(
            db.collection("withdrawal_requests")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { querySnap ->
                    querySnap.toObjects(
                        WithdrawalRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.serialNumber }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun claimDailyLogin(profile: UserProfile, activeMultiplier: Double): Result<Double> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val today = GreenMobEconomy.todayDateKey()
        if (profile.lastCheckInDate == today) {
            return Result.failure(IllegalStateException("Today's daily streak reward is already claimed."))
        }
        val (nextDay, baseReward) = GreenMobEconomy.nextStreakDayAndReward(profile.dailyStreakDay)
        val earned = roundCoins(baseReward * activeMultiplier)
        val newBalance = roundCoins(profile.coinBalance + earned)
        val newTotal = roundCoins(profile.totalEarnedCoins + earned)
        val userRef = db.collection("users").document(uid)
        val txId = "TX-${UUID.randomUUID().toString().take(12)}"
        val txRef = userRef.collection("transactions").document(txId)

        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coinBalance" to newBalance,
                    "totalEarnedCoins" to newTotal,
                    "tasksCompleted" to profile.tasksCompleted + 1L,
                    "dailyStreakDay" to nextDay.toLong(),
                    "lastCheckInDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "DAILY_LOGIN",
                    "title" to "Day $nextDay Daily Login",
                    "details" to "Base ${GreenMobEconomy.formatCoins(baseReward)} x ${GreenMobEconomy.formatCoins(activeMultiplier)}x",
                    "amount" to earned,
                    "multiplierApplied" to activeMultiplier,
                    "status" to "COMPLETED",
                    "dateKey" to today,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(earned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordVideoWatched(profile: UserProfile, activeMultiplier: Double): Result<Double> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val today = GreenMobEconomy.todayDateKey()
        val watchedToday = if (profile.lastVideoDate == today) profile.dailyVideosWatched else 0L
        if (watchedToday >= GreenMobEconomy.MAX_DAILY_VIDEOS) {
            return Result.failure(IllegalStateException("Daily limit of 50 videos reached. Come back tomorrow!"))
        }
        val nextVideoCount = watchedToday + 1L
        val earned = roundCoins(GreenMobEconomy.BASE_VIDEO_REWARD * activeMultiplier)
        val newBalance = roundCoins(profile.coinBalance + earned)
        val newTotal = roundCoins(profile.totalEarnedCoins + earned)
        val userRef = db.collection("users").document(uid)
        val txId = "TX-${UUID.randomUUID().toString().take(12)}"
        val txRef = userRef.collection("transactions").document(txId)

        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coinBalance" to newBalance,
                    "totalEarnedCoins" to newTotal,
                    "tasksCompleted" to profile.tasksCompleted + 1L,
                    "dailyVideosWatched" to nextVideoCount,
                    "lastVideoDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "VIDEO_WATCH",
                    "title" to "Video Task #$nextVideoCount/50",
                    "details" to "AdMob Rewarded Video (${GreenMobEconomy.formatCoins(activeMultiplier)}x)",
                    "amount" to earned,
                    "multiplierApplied" to activeMultiplier,
                    "status" to "COMPLETED",
                    "dateKey" to today,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(earned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordSpinReward(
        profile: UserProfile,
        baseCoins: Double,
        activeMultiplier: Double
    ): Result<Double> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val today = GreenMobEconomy.todayDateKey()
        val earned = roundCoins(baseCoins * activeMultiplier)
        val newBalance = roundCoins(profile.coinBalance + earned)
        val newTotal = roundCoins(profile.totalEarnedCoins + earned)
        val userRef = db.collection("users").document(uid)
        val txId = "TX-${UUID.randomUUID().toString().take(12)}"
        val txRef = userRef.collection("transactions").document(txId)

        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coinBalance" to newBalance,
                    "totalEarnedCoins" to newTotal,
                    "tasksCompleted" to profile.tasksCompleted + 1L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "SPIN_WIN",
                    "title" to "Spin & Win Reward",
                    "details" to "Wheel ${GreenMobEconomy.formatCoins(baseCoins)} x ${GreenMobEconomy.formatCoins(activeMultiplier)}x",
                    "amount" to earned,
                    "multiplierApplied" to activeMultiplier,
                    "status" to "COMPLETED",
                    "dateKey" to today,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(earned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun applyFriendReferralCode(profile: UserProfile, rawCode: String): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (profile.referredByCode.isNotBlank()) {
            return Result.failure(IllegalStateException("Referral code already applied on this account."))
        }
        val code = rawCode.trim().uppercase(Locale.US)
        if (!code.matches(Regex("^[A-Z0-9_\\-]{6,16}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid 6–16 character referral code."))
        }
        if (code == profile.referralCode) {
            return Result.failure(IllegalArgumentException("You cannot use your own referral code."))
        }

        val codePath = "referral_codes/$code"
        return try {
            val codeSnap = db.collection("referral_codes").document(code).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalArgumentException("Referral code '$code' does not exist."))
            }
            val ownerUid = codeSnap.getString("ownerUid") ?: ""
            val ownerName = codeSnap.getString("ownerName") ?: "Friend"
            if (ownerUid.isBlank() || ownerUid == uid) {
                return Result.failure(IllegalArgumentException("Invalid referral owner."))
            }

            val bonusExpiry = Timestamp(Date(System.currentTimeMillis() + 24L * 60L * 60L * 1000L))
            val userRef = db.collection("users").document(uid)
            val bonusRef = db.collection("users").document(ownerUid)
                .collection("referral_bonuses").document(uid)

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "referredByCode" to code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                bonusRef,
                mapOf(
                    "referrerUid" to ownerUid,
                    "referredUid" to uid,
                    "referredName" to profile.displayName.ifBlank { "GreenMob Friend" }.take(80),
                    "multiplier" to 1.5,
                    "expiresAt" to bonusExpiry,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success("Linked to $ownerName! Their 1.5x 1-day bonus is now active.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, codePath)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        profile: UserProfile,
        category: WithdrawalCategory,
        provider: String,
        tier: WithdrawalTier,
        recipientTarget: String,
        secondaryTarget: String
    ): Result<Long> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanRecipient = recipientTarget.trim().take(160)
        val cleanSecondary = secondaryTarget.trim().take(80)
        if (cleanRecipient.length < 3) {
            return Result.failure(IllegalArgumentException("Please enter valid destination details."))
        }
        if (profile.coinBalance < tier.coinsCost.toDouble()) {
            return Result.failure(IllegalStateException("Insufficient GreenMob coins for ${tier.label}."))
        }

        val userRef = db.collection("users").document(uid)
        val counterRef = db.collection("counters").document("withdrawals")
        val txId = "TX-${UUID.randomUUID().toString().take(12)}"
        val txRef = userRef.collection("transactions").document(txId)
        val today = GreenMobEconomy.todayDateKey()

        return try {
            val assignedSerial = db.runTransaction { transaction ->
                val userSnap = transaction.get(userRef)
                val counterSnap = transaction.get(counterRef)

                val currentBalance = (userSnap.get("coinBalance") as? Number)?.toDouble() ?: 0.0
                val currentWithdrawals = (userSnap.get("withdrawalsCompleted") as? Number)?.toLong() ?: 0L
                if (currentBalance < tier.coinsCost.toDouble()) {
                    throw IllegalStateException("Insufficient GreenMob coin balance.")
                }

                val serial = if (counterSnap.exists()) {
                    (counterSnap.get("nextSerial") as? Number)?.toLong() ?: 1L
                } else {
                    1L
                }

                val requestId = "WD-${serial.toString().padStart(6, '0')}"
                val withdrawalRef = db.collection("withdrawal_requests").document(requestId)

                if (!counterSnap.exists()) {
                    transaction.set(
                        counterRef,
                        mapOf(
                            "nextSerial" to 2L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    transaction.update(
                        counterRef,
                        mapOf(
                            "nextSerial" to serial + 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val updatedBalance = roundCoins(currentBalance - tier.coinsCost.toDouble())
                transaction.update(
                    userRef,
                    mapOf(
                        "coinBalance" to updatedBalance,
                        "withdrawalsCompleted" to currentWithdrawals + 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                transaction.set(
                    withdrawalRef,
                    mapOf(
                        "serialNumber" to serial,
                        "userId" to uid,
                        "greenMobId" to profile.greenMobId,
                        "userEmail" to profile.email,
                        "category" to category.code,
                        "provider" to provider.take(40),
                        "tierLabel" to tier.label.take(100),
                        "coinsCost" to tier.coinsCost,
                        "rupeeValue" to tier.rupeeValue,
                        "recipientTarget" to cleanRecipient,
                        "secondaryTarget" to cleanSecondary,
                        "status" to "PENDING",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                transaction.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "WITHDRAWAL",
                        "title" to "$provider • ${tier.label}",
                        "details" to "Serial #$serial • $cleanRecipient",
                        "amount" to -tier.coinsCost.toDouble(),
                        "multiplierApplied" to 1.0,
                        "status" to "PENDING",
                        "dateKey" to today,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                serial
            }.await()

            Result.success(assignedSerial)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "withdrawal_requests")
            Result.failure(e)
        }
    }
}
