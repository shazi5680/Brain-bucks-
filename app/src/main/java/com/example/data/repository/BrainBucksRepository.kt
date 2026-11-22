package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.RewardTransaction
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BbDrawReward(
    val label: String,
    val bbPoints: Long,
    val hints: Long,
    val freezes: Long
)

class BrainBucksRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun todayDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeTransactions(userId: String): Flow<List<RewardTransaction>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val colRef = db.collection("users").document(userId).collection("transactions")
        emitAll(
            colRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RewardTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeWithdrawals(userId: String): Flow<List<WithdrawalRequest>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val colRef = db.collection("users").document(userId).collection("withdrawals")
        emitAll(
            colRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WithdrawalRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(displayName: String, email: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val snapshot = userRef.get().await()
            val safeName = displayName.trim().ifBlank { "BrainBucks Player" }.take(80)
            val safeEmail = email.trim().take(120)

            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "walletBalancePkr" to 0L,
                    "totalEarningsPkr" to 0L,
                    "levelEarningsPkr" to 0L,
                    "bonusEarningsPkr" to 0L,
                    "totalWithdrawnPkr" to 0L,
                    "completedLevels" to emptyList<Long>(),
                    "highestUnlockedLevel" to 1L,
                    "dailyStreak" to 0L,
                    "lastDailyRewardDate" to "",
                    "lastDailyBonusDate" to "",
                    "lastBbDrawDate" to "",
                    "bbDrawPoints" to 0L,
                    "hintTokens" to 3L,
                    "freezeTokens" to 2L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
            } else {
                val existingName = snapshot.getString("displayName").orEmpty()
                val existingEmail = snapshot.getString("email").orEmpty()
                if (existingName != safeName || existingEmail != safeEmail) {
                    userRef.update(
                        mapOf(
                            "displayName" to safeName,
                            "email" to safeEmail,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun completePuzzleLevel(levelNumber: Int): Result<Boolean> {
        var path = "users"
        return try {
            require(levelNumber in 1..100) { "Level must be between 1 and 100." }
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path

            val newlyEarned = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) {
                    throw IllegalStateException("Player profile is not initialized yet.")
                }

                val existingCompleted = (snap.get("completedLevels") as? List<*>)
                    ?.mapNotNull { (it as? Number)?.toLong() }
                    ?.distinct()
                    ?: emptyList()

                val alreadyCompleted = existingCompleted.contains(levelNumber.toLong())
                val updatedCompleted = if (alreadyCompleted) {
                    existingCompleted
                } else {
                    (existingCompleted + levelNumber.toLong()).sorted()
                }

                val oldHighest = (snap.get("highestUnlockedLevel") as? Number)?.toLong() ?: 1L
                val newHighest = maxOf(oldHighest, (levelNumber + 1L).coerceAtMost(100L))

                val oldLevelEarnings = (snap.get("levelEarningsPkr") as? Number)?.toLong() ?: 0L
                val newLevelEarnings = if (alreadyCompleted) {
                    oldLevelEarnings
                } else {
                    (oldLevelEarnings + 1L).coerceAtMost(100L)
                }
                val rewardDelta = newLevelEarnings - oldLevelEarnings

                val oldTotalEarnings = (snap.get("totalEarningsPkr") as? Number)?.toLong() ?: 0L
                val oldWalletBalance = (snap.get("walletBalancePkr") as? Number)?.toLong() ?: 0L

                if (!alreadyCompleted || newHighest != oldHighest) {
                    tx.update(
                        userRef,
                        mapOf(
                            "completedLevels" to updatedCompleted,
                            "highestUnlockedLevel" to newHighest,
                            "levelEarningsPkr" to newLevelEarnings,
                            "totalEarningsPkr" to (oldTotalEarnings + rewardDelta),
                            "walletBalancePkr" to (oldWalletBalance + rewardDelta),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (rewardDelta > 0L) {
                    val txDocRef = userRef.collection("transactions").document()
                    tx.set(
                        txDocRef,
                        mapOf(
                            "userId" to uid,
                            "type" to TransactionType.LEVEL_REWARD.name,
                            "title" to "Completed Level $levelNumber (+Rs. 1 PKR)",
                            "amountPkr" to rewardDelta,
                            "bbPointsDelta" to 0L,
                            "levelNumber" to levelNumber.toLong(),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                rewardDelta > 0L
            }.await()

            Result.success(newlyEarned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun consumeBooster(isHint: Boolean): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) throw IllegalStateException("Profile not found.")
                if (isHint) {
                    val hints = (snap.get("hintTokens") as? Number)?.toLong() ?: 0L
                    if (hints <= 0L) throw IllegalStateException("No hint tokens remaining.")
                    tx.update(
                        userRef,
                        mapOf(
                            "hintTokens" to (hints - 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val freezes = (snap.get("freezeTokens") as? Number)?.toLong() ?: 0L
                    if (freezes <= 0L) throw IllegalStateException("No freeze tokens remaining.")
                    tx.update(
                        userRef,
                        mapOf(
                            "freezeTokens" to (freezes - 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyReward(): Result<Long> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val today = todayDateKey()

            val rewardPkr = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) throw IllegalStateException("Profile not found.")
                val lastDate = snap.getString("lastDailyRewardDate").orEmpty()
                if (lastDate == today) {
                    throw IllegalStateException("Today's Daily Reward is already claimed.")
                }

                val currentStreak = (snap.get("dailyStreak") as? Number)?.toLong() ?: 0L
                val nextStreak = currentStreak + 1L
                val dayInCycle = ((nextStreak - 1L) % 7L).toInt() + 1
                val reward = if (dayInCycle == 7) 5L else 2L

                val oldBonus = (snap.get("bonusEarningsPkr") as? Number)?.toLong() ?: 0L
                val oldTotal = (snap.get("totalEarningsPkr") as? Number)?.toLong() ?: 0L
                val oldWallet = (snap.get("walletBalancePkr") as? Number)?.toLong() ?: 0L

                tx.update(
                    userRef,
                    mapOf(
                        "dailyStreak" to nextStreak,
                        "lastDailyRewardDate" to today,
                        "bonusEarningsPkr" to (oldBonus + reward),
                        "totalEarningsPkr" to (oldTotal + reward),
                        "walletBalancePkr" to (oldWallet + reward),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val txDocRef = userRef.collection("transactions").document()
                tx.set(
                    txDocRef,
                    mapOf(
                        "userId" to uid,
                        "type" to TransactionType.DAILY_REWARD.name,
                        "title" to "Day $dayInCycle Daily Reward (+Rs. $reward PKR)",
                        "amountPkr" to reward,
                        "bbPointsDelta" to 0L,
                        "levelNumber" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                reward
            }.await()

            Result.success(rewardPkr)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyBonus(): Result<Long> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val today = todayDateKey()

            val bonusAmount = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) throw IllegalStateException("Profile not found.")
                val lastDate = snap.getString("lastDailyBonusDate").orEmpty()
                if (lastDate == today) {
                    throw IllegalStateException("Today's Daily Bonus has already been claimed.")
                }

                val reward = 3L
                val oldBonus = (snap.get("bonusEarningsPkr") as? Number)?.toLong() ?: 0L
                val oldTotal = (snap.get("totalEarningsPkr") as? Number)?.toLong() ?: 0L
                val oldWallet = (snap.get("walletBalancePkr") as? Number)?.toLong() ?: 0L

                tx.update(
                    userRef,
                    mapOf(
                        "lastDailyBonusDate" to today,
                        "bonusEarningsPkr" to (oldBonus + reward),
                        "totalEarningsPkr" to (oldTotal + reward),
                        "walletBalancePkr" to (oldWallet + reward),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val txDocRef = userRef.collection("transactions").document()
                tx.set(
                    txDocRef,
                    mapOf(
                        "userId" to uid,
                        "type" to TransactionType.DAILY_BONUS.name,
                        "title" to "Daily Bonus Check-In (+Rs. $reward PKR)",
                        "amountPkr" to reward,
                        "bbPointsDelta" to 0L,
                        "levelNumber" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                reward
            }.await()

            Result.success(bonusAmount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimBbDrawPrize(prize: BbDrawReward): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val today = todayDateKey()

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) throw IllegalStateException("Profile not found.")
                val lastDate = snap.getString("lastBbDrawDate").orEmpty()
                if (lastDate == today) {
                    throw IllegalStateException("You already spun today's free BB Draw!")
                }

                val oldPoints = (snap.get("bbDrawPoints") as? Number)?.toLong() ?: 0L
                val oldHints = (snap.get("hintTokens") as? Number)?.toLong() ?: 0L
                val oldFreezes = (snap.get("freezeTokens") as? Number)?.toLong() ?: 0L

                tx.update(
                    userRef,
                    mapOf(
                        "lastBbDrawDate" to today,
                        "bbDrawPoints" to (oldPoints + prize.bbPoints),
                        "hintTokens" to (oldHints + prize.hints),
                        "freezeTokens" to (oldFreezes + prize.freezes),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val txDocRef = userRef.collection("transactions").document()
                tx.set(
                    txDocRef,
                    mapOf(
                        "userId" to uid,
                        "type" to TransactionType.BB_DRAW.name,
                        "title" to "Free BB Draw: ${prize.label}",
                        "amountPkr" to 0L,
                        "bbPointsDelta" to prize.bbPoints,
                        "levelNumber" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawal(
        method: WithdrawalMethod,
        accountTitle: String,
        accountNumber: String,
        amountPkr: Long
    ): Result<Unit> {
        var path = "users"
        return try {
            val cleanTitle = accountTitle.trim()
            val cleanNumber = accountNumber.trim()
            require(cleanTitle.length in 2..80) { "Account title must be 2 to 80 characters." }
            require(cleanNumber.length in 5..40) { "Account number must be 5 to 40 characters." }
            require(amountPkr >= 10L) { "Minimum withdrawal amount is Rs. 10 PKR." }

            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) throw IllegalStateException("Profile not found.")
                val currentBalance = (snap.get("walletBalancePkr") as? Number)?.toLong() ?: 0L
                val currentWithdrawn = (snap.get("totalWithdrawnPkr") as? Number)?.toLong() ?: 0L

                if (amountPkr > currentBalance) {
                    throw IllegalStateException("Insufficient wallet balance (Rs. $currentBalance PKR available).")
                }

                tx.update(
                    userRef,
                    mapOf(
                        "walletBalancePkr" to (currentBalance - amountPkr),
                        "totalWithdrawnPkr" to (currentWithdrawn + amountPkr),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val wdRef = userRef.collection("withdrawals").document()
                tx.set(
                    wdRef,
                    mapOf(
                        "userId" to uid,
                        "method" to method.name,
                        "accountTitle" to cleanTitle,
                        "accountNumber" to cleanNumber,
                        "amountPkr" to amountPkr,
                        "status" to WithdrawalStatus.PENDING.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val txRef = userRef.collection("transactions").document()
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to TransactionType.WITHDRAWAL.name,
                        "title" to "${method.label} Withdrawal (-Rs. $amountPkr PKR)",
                        "amountPkr" to -amountPkr,
                        "bbPointsDelta" to 0L,
                        "levelNumber" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
