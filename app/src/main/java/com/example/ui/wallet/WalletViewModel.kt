package com.example.ui.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.repository.WalletError
import com.example.data.repository.WalletException
import com.example.data.repository.WalletRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WalletViewModel(private val repository: WalletRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(WalletUiState())
  val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

  private val _events = MutableSharedFlow<WalletFeedbackEvent>()
  val events: SharedFlow<WalletFeedbackEvent> = _events.asSharedFlow()

  init {
    viewModelScope.launch { repository.ensureSeeded() }
    viewModelScope.launch {
      combine(repository.wallet, repository.transactions) { wallet, transactions ->
          wallet to transactions
        }
        .collect { (wallet, transactions) ->
          if (wallet != null) {
            _uiState.update { current ->
              current.copy(
                isLoading = false,
                userName = wallet.userName,
                phoneNumber = wallet.phoneNumber,
                balanceCents = wallet.balanceCents,
                allTransactions = transactions,
              )
            }
          }
        }
    }
  }

  fun toggleBalanceVisibility() {
    _uiState.update { it.copy(isBalanceHidden = !it.isBalanceHidden) }
  }

  fun selectFilter(filter: TransactionFilter) {
    _uiState.update { it.copy(filter = filter) }
  }

  fun onServiceClicked(service: WalletService) {
    val nextSheet =
      if (service.isDeposit) {
        ActiveSheet.Deposit()
      } else {
        ActiveSheet.Payment(service = service)
      }
    _uiState.update { it.copy(activeSheet = nextSheet) }
  }

  fun dismissSheet() {
    _uiState.update { it.copy(activeSheet = ActiveSheet.None) }
  }

  fun updatePaymentTarget(target: String) {
    _uiState.update { state ->
      val sheet = state.activeSheet as? ActiveSheet.Payment ?: return@update state
      state.copy(activeSheet = sheet.copy(targetInput = target, errorRes = null))
    }
  }

  fun updatePaymentAmount(amount: String) {
    _uiState.update { state ->
      val sheet = state.activeSheet as? ActiveSheet.Payment ?: return@update state
      state.copy(activeSheet = sheet.copy(amountInput = amount, errorRes = null))
    }
  }

  fun updatePaymentPin(pin: String) {
    val digitsOnly = pin.filter { it.isDigit() }.take(4)
    _uiState.update { state ->
      val sheet = state.activeSheet as? ActiveSheet.Payment ?: return@update state
      state.copy(activeSheet = sheet.copy(pinInput = digitsOnly, errorRes = null))
    }
  }

  fun submitPayment(serviceTitle: String) {
    val currentState = _uiState.value
    val sheet = currentState.activeSheet as? ActiveSheet.Payment ?: return
    val target = sheet.targetInput.trim()
    val amountCents = CurrencyFormatter.parseBirrToCents(sheet.amountInput)

    if (target.isEmpty() || amountCents == null) {
      _uiState.update {
        it.copy(activeSheet = sheet.copy(errorRes = R.string.error_invalid_input))
      }
      return
    }

    if (sheet.pinInput.length != 4) {
      _uiState.update {
        it.copy(activeSheet = sheet.copy(errorRes = R.string.error_invalid_pin))
      }
      return
    }

    if (amountCents > currentState.balanceCents) {
      _uiState.update {
        it.copy(activeSheet = sheet.copy(errorRes = R.string.error_insufficient_balance))
      }
      return
    }

    _uiState.update { it.copy(activeSheet = sheet.copy(isSubmitting = true, errorRes = null)) }

    viewModelScope.launch {
      val result =
        repository.processPayment(
          serviceTitle = serviceTitle,
          serviceKey = sheet.service.key,
          target = target,
          amountCents = amountCents,
        )
      result.fold(
        onSuccess = {
          _uiState.update { it.copy(activeSheet = ActiveSheet.None) }
          _events.emit(
            WalletFeedbackEvent.PaymentSuccess(CurrencyFormatter.formatAmount(amountCents))
          )
        },
        onFailure = { throwable ->
          val errRes =
            if ((throwable as? WalletException)?.error == WalletError.INSUFFICIENT_BALANCE) {
              R.string.error_insufficient_balance
            } else {
              R.string.error_invalid_input
            }
          _uiState.update { state ->
            val currentSheet = state.activeSheet as? ActiveSheet.Payment ?: return@update state
            state.copy(activeSheet = currentSheet.copy(isSubmitting = false, errorRes = errRes))
          }
        },
      )
    }
  }

  fun updateDepositAmount(amount: String) {
    _uiState.update { state ->
      val sheet = state.activeSheet as? ActiveSheet.Deposit ?: return@update state
      state.copy(activeSheet = sheet.copy(amountInput = amount, errorRes = null))
    }
  }

  fun updateDepositSource(source: String) {
    _uiState.update { state ->
      val sheet = state.activeSheet as? ActiveSheet.Deposit ?: return@update state
      state.copy(activeSheet = sheet.copy(sourceInput = source, errorRes = null))
    }
  }

  fun submitDeposit(defaultSource: String) {
    val sheet = _uiState.value.activeSheet as? ActiveSheet.Deposit ?: return
    val amountCents = CurrencyFormatter.parseBirrToCents(sheet.amountInput)
    val source = sheet.sourceInput.trim().ifEmpty { defaultSource }

    if (amountCents == null) {
      _uiState.update {
        it.copy(activeSheet = sheet.copy(errorRes = R.string.error_invalid_input))
      }
      return
    }

    _uiState.update { it.copy(activeSheet = sheet.copy(isSubmitting = true, errorRes = null)) }

    viewModelScope.launch {
      val result = repository.depositMoney(amountCents = amountCents, sourceDescription = source)
      result.fold(
        onSuccess = {
          _uiState.update { it.copy(activeSheet = ActiveSheet.None) }
          _events.emit(
            WalletFeedbackEvent.DepositSuccess(CurrencyFormatter.formatAmount(amountCents))
          )
        },
        onFailure = {
          _uiState.update { state ->
            val currentSheet = state.activeSheet as? ActiveSheet.Deposit ?: return@update state
            state.copy(
              activeSheet =
                currentSheet.copy(isSubmitting = false, errorRes = R.string.error_invalid_input)
            )
          }
        },
      )
    }
  }

  fun openReceipt(transaction: TransactionEntity) {
    _uiState.update { it.copy(selectedReceipt = transaction) }
  }

  fun closeReceipt() {
    _uiState.update { it.copy(selectedReceipt = null) }
  }

  fun resetDemoWallet() {
    viewModelScope.launch {
      repository.resetDemoWallet()
      _events.emit(WalletFeedbackEvent.WalletReset)
    }
  }

  class Factory(private val repository: WalletRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return WalletViewModel(repository) as T
    }
  }
}
