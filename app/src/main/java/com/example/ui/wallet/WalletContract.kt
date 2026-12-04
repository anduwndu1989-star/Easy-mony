package com.example.ui.wallet

import androidx.annotation.StringRes
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.repository.WalletRepository
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class WalletService(
  val key: String,
  val testTag: String,
  @param:StringRes val shortLabelRes: Int,
  @param:StringRes val modalTitleRes: Int,
  @param:StringRes val targetLabelRes: Int,
  @param:StringRes val targetPlaceholderRes: Int,
  val isDeposit: Boolean = false,
) {
  SEND_MONEY(
    key = WalletRepository.SERVICE_SEND_MONEY,
    testTag = "service_send_money",
    shortLabelRes = R.string.service_send_money_short,
    modalTitleRes = R.string.service_send_money_title,
    targetLabelRes = R.string.service_send_money_target_label,
    targetPlaceholderRes = R.string.service_send_money_placeholder,
  ),
  AIRTIME(
    key = WalletRepository.SERVICE_AIRTIME,
    testTag = "service_airtime",
    shortLabelRes = R.string.service_airtime_short,
    modalTitleRes = R.string.service_airtime_title,
    targetLabelRes = R.string.service_airtime_target_label,
    targetPlaceholderRes = R.string.service_airtime_placeholder,
  ),
  MERCHANT(
    key = WalletRepository.SERVICE_MERCHANT,
    testTag = "service_merchant",
    shortLabelRes = R.string.service_merchant_short,
    modalTitleRes = R.string.service_merchant_title,
    targetLabelRes = R.string.service_merchant_target_label,
    targetPlaceholderRes = R.string.service_merchant_placeholder,
  ),
  BANK_TRANSFER(
    key = WalletRepository.SERVICE_BANK_TRANSFER,
    testTag = "service_bank",
    shortLabelRes = R.string.service_bank_short,
    modalTitleRes = R.string.service_bank_title,
    targetLabelRes = R.string.service_bank_target_label,
    targetPlaceholderRes = R.string.service_bank_placeholder,
  ),
  BILL_PAY(
    key = WalletRepository.SERVICE_BILL_PAY,
    testTag = "service_bill",
    shortLabelRes = R.string.service_bill_short,
    modalTitleRes = R.string.service_bill_title,
    targetLabelRes = R.string.service_bill_target_label,
    targetPlaceholderRes = R.string.service_bill_placeholder,
  ),
  DEPOSIT(
    key = WalletRepository.SERVICE_DEPOSIT,
    testTag = "service_deposit",
    shortLabelRes = R.string.service_deposit_short,
    modalTitleRes = R.string.service_deposit_title,
    targetLabelRes = R.string.service_deposit_source_label,
    targetPlaceholderRes = R.string.service_deposit_default_source,
    isDeposit = true,
  ),
}

enum class TransactionFilter(@param:StringRes val labelRes: Int, val testTag: String) {
  ALL(R.string.filter_all, "filter_all_chip"),
  CREDIT(R.string.filter_credit, "filter_credit_chip"),
  DEBIT(R.string.filter_debit, "filter_debit_chip"),
}

sealed interface ActiveSheet {
  data object None : ActiveSheet

  data class Payment(
    val service: WalletService,
    val targetInput: String = "",
    val amountInput: String = "",
    val pinInput: String = "",
    @param:StringRes val errorRes: Int? = null,
    val isSubmitting: Boolean = false,
  ) : ActiveSheet

  data class Deposit(
    val amountInput: String = "2000",
    val sourceInput: String = "በኤጀንት የገባ ገንዘብ",
    @param:StringRes val errorRes: Int? = null,
    val isSubmitting: Boolean = false,
  ) : ActiveSheet
}

data class WalletUiState(
  val isLoading: Boolean = true,
  val userName: String = "አበበ ከበደ",
  val phoneNumber: String = "0911223344",
  val balanceCents: Long = WalletRepository.INITIAL_BALANCE_CENTS,
  val isBalanceHidden: Boolean = false,
  val filter: TransactionFilter = TransactionFilter.ALL,
  val allTransactions: List<TransactionEntity> = emptyList(),
  val activeSheet: ActiveSheet = ActiveSheet.None,
  val selectedReceipt: TransactionEntity? = null,
) {
  val filteredTransactions: List<TransactionEntity>
    get() =
      when (filter) {
        TransactionFilter.ALL -> allTransactions
        TransactionFilter.CREDIT -> allTransactions.filter { it.isCredit }
        TransactionFilter.DEBIT -> allTransactions.filter { !it.isCredit }
      }
}

sealed interface WalletFeedbackEvent {
  data class PaymentSuccess(val formattedAmount: String) : WalletFeedbackEvent

  data class DepositSuccess(val formattedAmount: String) : WalletFeedbackEvent

  data object WalletReset : WalletFeedbackEvent
}

object CurrencyFormatter {
  private val formatter =
    DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))

  fun formatAmount(cents: Long): String {
    val birr = cents / 100.0
    return formatter.format(birr)
  }

  fun parseBirrToCents(input: String): Long? {
    val cleaned = input.trim().replace(",", "")
    if (cleaned.isEmpty()) return null
    val value = cleaned.toDoubleOrNull() ?: return null
    if (value <= 0.0 || value.isNaN() || value.isInfinite()) return null
    val cents = Math.round(value * 100.0)
    return if (cents > 0L) cents else null
  }
}
