package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TransactionType(val label: String) {
    LEVEL_REWARD("Level Reward"),
    DAILY_REWARD("Daily Reward"),
    DAILY_BONUS("Daily Bonus"),
    BB_DRAW("BB Draw Perk"),
    WITHDRAWAL("Withdrawal");

    companion object {
        fun fromRaw(raw: String?): TransactionType =
            entries.firstOrNull { it.name == raw } ?: LEVEL_REWARD
    }
}

enum class WithdrawalMethod(val label: String, val accountHint: String) {
    EASYPAISA("Easypaisa", "03XX-XXXXXXX"),
    JAZZCASH("JazzCash", "03XX-XXXXXXX"),
    BANK_TRANSFER("Bank Transfer", "PKXX XXXX XXXX XXXX");

    companion object {
        fun fromRaw(raw: String?): WithdrawalMethod =
            entries.firstOrNull { it.name == raw } ?: EASYPAISA
    }
}

enum class WithdrawalStatus(val label: String) {
    PENDING("Pending Review"),
    PROCESSING("Processing"),
    COMPLETED("Completed");

    companion object {
        fun fromRaw(raw: String?): WithdrawalStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val email: String = "",
    val walletBalancePkr: Long = 0L,
    val totalEarningsPkr: Long = 0L,
    val levelEarningsPkr: Long = 0L,
    val bonusEarningsPkr: Long = 0L,
    val totalWithdrawnPkr: Long = 0L,
    val completedLevels: List<Long> = emptyList(),
    val highestUnlockedLevel: Long = 1L,
    val dailyStreak: Long = 0L,
    val lastDailyRewardDate: String = "",
    val lastDailyBonusDate: String = "",
    val lastBbDrawDate: String = "",
    val bbDrawPoints: Long = 0L,
    val hintTokens: Long = 3L,
    val freezeTokens: Long = 2L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val completedLevelSet: Set<Int>
        get() = completedLevels.map { it.toInt() }.toSet()

    val completedCount: Int
        get() = completedLevelSet.size.coerceIn(0, 100)

    val remainingCount: Int
        get() = (100 - completedCount).coerceIn(0, 100)
}

@Keep
@IgnoreExtraProperties
data class RewardTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = TransactionType.LEVEL_REWARD.name,
    val title: String = "",
    val amountPkr: Long = 0L,
    val bbPointsDelta: Long = 0L,
    val levelNumber: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val transactionType: TransactionType
        get() = TransactionType.fromRaw(type)
}

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val method: String = WithdrawalMethod.EASYPAISA.name,
    val accountTitle: String = "",
    val accountNumber: String = "",
    val amountPkr: Long = 0L,
    val status: String = WithdrawalStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val withdrawalMethod: WithdrawalMethod
        get() = WithdrawalMethod.fromRaw(method)

    val withdrawalStatus: WithdrawalStatus
        get() = WithdrawalStatus.fromRaw(status)
}
