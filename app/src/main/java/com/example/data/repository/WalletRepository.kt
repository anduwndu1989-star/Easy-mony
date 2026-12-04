package com.example.data.repository

import com.example.data.local.TransactionEntity
import com.example.data.local.WalletDao
import com.example.data.local.WalletEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow

enum class WalletError {
  INSUFFICIENT_BALANCE,
  INVALID_AMOUNT,
  WALLET_NOT_FOUND,
}

class WalletException(val error: WalletError) : Exception(error.name)

class WalletRepository(private val walletDao: WalletDao) {

  val wallet: Flow<WalletEntity?> = walletDao.observeWallet()
  val transactions: Flow<List<TransactionEntity>> = walletDao.observeTransactions()

  suspend fun ensureSeeded() {
    if (walletDao.getWalletOnce() == null) {
      walletDao.upsertWallet(defaultWallet())
    }
    if (walletDao.countTransactions() == 0) {
      walletDao.insertTransaction(initialBankTransaction())
    }
  }

  suspend fun processPayment(
    serviceTitle: String,
    serviceKey: String,
    target: String,
    amountCents: Long,
  ): Result<Unit> {
    if (amountCents <= 0L) {
      return Result.failure(WalletException(WalletError.INVALID_AMOUNT))
    }
    val now = System.currentTimeMillis()
    val tx =
      TransactionEntity(
        title = "$serviceTitle ($target)",
        serviceKey = serviceKey,
        targetAccount = target,
        amountCents = amountCents,
        isCredit = false,
        displayTime = formatTodayTime(now),
        createdAtMillis = now,
      )
    val succeeded = walletDao.performDebitTransaction(amountCents, tx)
    return if (succeeded) {
      Result.success(Unit)
    } else {
      val current = walletDao.getWalletOnce()
      if (current == null) {
        Result.failure(WalletException(WalletError.WALLET_NOT_FOUND))
      } else {
        Result.failure(WalletException(WalletError.INSUFFICIENT_BALANCE))
      }
    }
  }

  suspend fun depositMoney(amountCents: Long, sourceDescription: String): Result<Unit> {
    if (amountCents <= 0L) {
      return Result.failure(WalletException(WalletError.INVALID_AMOUNT))
    }
    val now = System.currentTimeMillis()
    val tx =
      TransactionEntity(
        title = sourceDescription,
        serviceKey = SERVICE_DEPOSIT,
        targetAccount = sourceDescription,
        amountCents = amountCents,
        isCredit = true,
        displayTime = formatTodayTime(now),
        createdAtMillis = now,
      )
    val succeeded = walletDao.performCreditTransaction(amountCents, tx)
    return if (succeeded) {
      Result.success(Unit)
    } else {
      Result.failure(WalletException(WalletError.WALLET_NOT_FOUND))
    }
  }

  suspend fun resetDemoWallet() {
    walletDao.resetWallet(defaultWallet(), initialBankTransaction())
  }

  private fun defaultWallet(): WalletEntity =
    WalletEntity(
      id = 1,
      userName = "አበበ ከበደ",
      phoneNumber = "0911223344",
      balanceCents = INITIAL_BALANCE_CENTS,
    )

  private fun initialBankTransaction(): TransactionEntity =
    TransactionEntity(
      title = "ከባንክ የገባ ገንዘብ",
      serviceKey = SERVICE_INITIAL_BANK,
      targetAccount = "የባንክ ሂሳብ",
      amountCents = INITIAL_DEPOSIT_CENTS,
      isCredit = true,
      displayTime = "ዛሬ፣ 04:30",
      createdAtMillis = System.currentTimeMillis() - 3_600_000L,
    )

  private fun formatTodayTime(millis: Long): String {
    val timeFormatter = SimpleDateFormat("HH:mm", Locale.US)
    return "ዛሬ፣ ${timeFormatter.format(Date(millis))}"
  }

  companion object {
    const val INITIAL_BALANCE_CENTS = 1_500_000L // 15,000.00 ETB
    const val INITIAL_DEPOSIT_CENTS = 500_000L // 5,000.00 ETB
    const val DEFAULT_QUICK_DEPOSIT_CENTS = 200_000L // 2,000.00 ETB

    const val SERVICE_SEND_MONEY = "SEND_MONEY"
    const val SERVICE_AIRTIME = "AIRTIME"
    const val SERVICE_MERCHANT = "MERCHANT"
    const val SERVICE_BANK_TRANSFER = "BANK_TRANSFER"
    const val SERVICE_BILL_PAY = "BILL_PAY"
    const val SERVICE_DEPOSIT = "DEPOSIT"
    const val SERVICE_INITIAL_BANK = "INITIAL_BANK"
  }
}
