package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
  @Query("SELECT * FROM wallet_account WHERE id = 1")
  fun observeWallet(): Flow<WalletEntity?>

  @Query("SELECT * FROM wallet_account WHERE id = 1")
  suspend fun getWalletOnce(): WalletEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertWallet(wallet: WalletEntity)

  @Query("UPDATE wallet_account SET balanceCents = :newBalanceCents WHERE id = 1")
  suspend fun updateBalanceCents(newBalanceCents: Long)

  @Query("SELECT * FROM transactions ORDER BY createdAtMillis DESC, id DESC")
  fun observeTransactions(): Flow<List<TransactionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(transaction: TransactionEntity)

  @Query("SELECT COUNT(*) FROM transactions")
  suspend fun countTransactions(): Int

  @Query("DELETE FROM transactions")
  suspend fun deleteAllTransactions()

  @Transaction
  suspend fun performDebitTransaction(
    amountCents: Long,
    transaction: TransactionEntity,
  ): Boolean {
    val wallet = getWalletOnce() ?: return false
    if (wallet.balanceCents < amountCents) {
      return false
    }
    updateBalanceCents(wallet.balanceCents - amountCents)
    insertTransaction(transaction)
    return true
  }

  @Transaction
  suspend fun performCreditTransaction(
    amountCents: Long,
    transaction: TransactionEntity,
  ): Boolean {
    val wallet = getWalletOnce() ?: return false
    updateBalanceCents(wallet.balanceCents + amountCents)
    insertTransaction(transaction)
    return true
  }

  @Transaction
  suspend fun resetWallet(defaultWallet: WalletEntity, initialTransaction: TransactionEntity) {
    upsertWallet(defaultWallet)
    deleteAllTransactions()
    insertTransaction(initialTransaction)
  }
}
