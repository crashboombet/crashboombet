package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val firstName: String,
    val lastName: String,
    val fullName: String,
    val phone: String,
    val nationalId: String,
    val email: String,
    val birthDate: String,
    val isBankVerified: Boolean = false,
    val accountVerificationStatus: String = "PENDING",
    val verifiedCardNumber: String = "",
    val verifiedCardOwner: String = "",
    val withdrawableBalanceToman: Long = 0L,
    val demoBalanceToman: Long = 1_000_000L,
    val activeWalletBucket: String = "DEMO",
    val hasSeenWelcomePopup: Boolean = false,
    val registeredAt: Long = System.currentTimeMillis()
) {
    val totalBalanceToman: Long get() = withdrawableBalanceToman + demoBalanceToman

    fun balanceFor(bucket: String): Long =
        if (bucket == "WITHDRAWABLE") withdrawableBalanceToman else demoBalanceToman
}

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amountToman: Long,
    val status: String,
    val walletBucket: String = "DEMO",
    val title: String,
    val referenceCode: String = "",
    val receiptUri: String = "",
    val cardHolderName: String = "",
    val senderCardLast4: String = "",
    val balanceAfterToman: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "crash_rounds")
data class CrashRoundEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roundLabel: String,
    val crashMultiplier: Double,
    val betAmountToman: Long,
    val cashoutMultiplier: Double?,
    val payoutToman: Long,
    val didWin: Boolean,
    val walletBucket: String = "DEMO",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "football_predictions")
data class FootballPredictionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: String,
    val matchTitle: String,
    val league: String,
    val matchOutcomeLabel: String,
    val stakeToman: Long,
    val estimatedOdds: Double,
    val potentialPayoutToman: Long,
    val firstHalfGoals: Int,
    val secondHalfGoals: Int,
    val totalGoals: Int,
    val yellowCards: Int,
    val totalCorners: Int,
    val penalty: Boolean,
    val walletBucket: String = "DEMO",
    val status: String,
    val createdAt: Long = System.currentTimeMillis()
)
