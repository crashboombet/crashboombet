package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    fun observeUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    suspend fun getUserOnce(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET demoBalanceToman = :demoBalance, withdrawableBalanceToman = :withdrawableBalance WHERE id = 1")
    suspend fun updateBalances(demoBalance: Long, withdrawableBalance: Long)

    @Query("UPDATE users SET activeWalletBucket = :bucket WHERE id = 1")
    suspend fun updateActiveBucket(bucket: String)

    @Query("UPDATE users SET hasSeenWelcomePopup = 1 WHERE id = 1")
    suspend fun markWelcomePopupSeen()

    @Query("UPDATE users SET accountVerificationStatus = :status, isBankVerified = :isBankVerified WHERE id = 1")
    suspend fun updateAccountApprovalStatus(status: String, isBankVerified: Boolean)

    @Query("DELETE FROM users")
    suspend fun clearUsers()
}

@Dao
interface WalletTransactionDao {
    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
    fun observeAllTransactions(): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WalletTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tx: WalletTransactionEntity): Long

    @Query("UPDATE wallet_transactions SET status = :status, balanceAfterToman = :balanceAfter WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, balanceAfter: Long)

    @Query("DELETE FROM wallet_transactions")
    suspend fun clearAll()
}

@Dao
interface CrashRoundDao {
    @Query("SELECT * FROM crash_rounds ORDER BY createdAt DESC LIMIT 30")
    fun observeRecentRounds(): Flow<List<CrashRoundEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(round: CrashRoundEntity): Long

    @Query("DELETE FROM crash_rounds")
    suspend fun clearAll()
}

@Dao
interface FootballPredictionDao {
    @Query("SELECT * FROM football_predictions ORDER BY createdAt DESC")
    fun observeAllPredictions(): Flow<List<FootballPredictionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(prediction: FootballPredictionEntity): Long

    @Query("DELETE FROM football_predictions")
    suspend fun clearAll()
}
