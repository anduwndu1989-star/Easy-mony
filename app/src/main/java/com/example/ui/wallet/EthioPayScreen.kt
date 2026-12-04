package com.example.ui.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.wallet.components.DepositBottomSheet
import com.example.ui.wallet.components.EmptyTransactionsCard
import com.example.ui.wallet.components.PaymentBottomSheet
import com.example.ui.wallet.components.ServicesGrid
import com.example.ui.wallet.components.TransactionItemCard
import com.example.ui.wallet.components.TransactionReceiptDialog
import com.example.ui.wallet.components.TransactionsHeader
import com.example.ui.wallet.components.WalletHeader

@Composable
fun EthioPayScreen(
  viewModel: WalletViewModel,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      val message =
        when (event) {
          is WalletFeedbackEvent.PaymentSuccess ->
            context.getString(R.string.success_payment_format, event.formattedAmount)
          is WalletFeedbackEvent.DepositSuccess ->
            context.getString(R.string.success_deposit_format, event.formattedAmount)
          WalletFeedbackEvent.WalletReset -> context.getString(R.string.wallet_reset_success)
        }
      snackbarHostState.showSnackbar(message)
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding)
    ) {
      val isWideLayout = maxWidth >= 840.dp

      if (isWideLayout) {
        ExpandedTwoPaneWallet(
          uiState = uiState,
          onToggleBalanceVisibility = viewModel::toggleBalanceVisibility,
          onResetWallet = viewModel::resetDemoWallet,
          onServiceClick = viewModel::onServiceClicked,
          onSelectFilter = viewModel::selectFilter,
          onTransactionClick = viewModel::openReceipt,
        )
      } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
          CompactWalletLayout(
            uiState = uiState,
            onToggleBalanceVisibility = viewModel::toggleBalanceVisibility,
            onResetWallet = viewModel::resetDemoWallet,
            onServiceClick = viewModel::onServiceClicked,
            onSelectFilter = viewModel::selectFilter,
            onTransactionClick = viewModel::openReceipt,
            modifier = Modifier.widthIn(max = 600.dp),
          )
        }
      }
    }
  }

  when (val activeSheet = uiState.activeSheet) {
    ActiveSheet.None -> Unit
    is ActiveSheet.Payment -> {
      PaymentBottomSheet(
        sheet = activeSheet,
        onTargetChange = viewModel::updatePaymentTarget,
        onAmountChange = viewModel::updatePaymentAmount,
        onPinChange = viewModel::updatePaymentPin,
        onConfirm = viewModel::submitPayment,
        onDismiss = viewModel::dismissSheet,
      )
    }
    is ActiveSheet.Deposit -> {
      DepositBottomSheet(
        sheet = activeSheet,
        onAmountChange = viewModel::updateDepositAmount,
        onSourceChange = viewModel::updateDepositSource,
        onConfirm = viewModel::submitDeposit,
        onDismiss = viewModel::dismissSheet,
      )
    }
  }

  uiState.selectedReceipt?.let { receipt ->
    TransactionReceiptDialog(
      transaction = receipt,
      onDismiss = viewModel::closeReceipt,
    )
  }
}

@Composable
private fun CompactWalletLayout(
  uiState: WalletUiState,
  onToggleBalanceVisibility: () -> Unit,
  onResetWallet: () -> Unit,
  onServiceClick: (WalletService) -> Unit,
  onSelectFilter: (TransactionFilter) -> Unit,
  onTransactionClick: (com.example.data.local.TransactionEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val transactions = uiState.filteredTransactions

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item(key = "header_and_services") {
      Column(modifier = Modifier.fillMaxWidth()) {
        WalletHeader(
          userName = uiState.userName,
          phoneNumber = uiState.phoneNumber,
          balanceCents = uiState.balanceCents,
          isBalanceHidden = uiState.isBalanceHidden,
          onToggleBalanceVisibility = onToggleBalanceVisibility,
          onResetWallet = onResetWallet,
          applyStatusBarPadding = true,
          bottomExtraPadding = true,
        )
        ServicesGrid(
          onServiceClick = onServiceClick,
          modifier = Modifier.offset(y = (-22).dp),
        )
      }
    }

    item(key = "transactions_header") {
      TransactionsHeader(
        selectedFilter = uiState.filter,
        onSelectFilter = onSelectFilter,
      )
    }

    if (transactions.isEmpty() && !uiState.isLoading) {
      item(key = "empty_transactions") {
        EmptyTransactionsCard()
      }
    } else {
      items(
        items = transactions,
        key = { it.id },
      ) { tx ->
        TransactionItemCard(
          transaction = tx,
          onClick = { onTransactionClick(tx) },
        )
      }
    }

    item(key = "bottom_nav_spacer") {
      Spacer(modifier = Modifier.navigationBarsPadding().height(8.dp))
    }
  }
}

@Composable
private fun ExpandedTwoPaneWallet(
  uiState: WalletUiState,
  onToggleBalanceVisibility: () -> Unit,
  onResetWallet: () -> Unit,
  onServiceClick: (WalletService) -> Unit,
  onSelectFilter: (TransactionFilter) -> Unit,
  onTransactionClick: (com.example.data.local.TransactionEntity) -> Unit,
) {
  val transactions = uiState.filteredTransactions

  Row(
    modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Column(
      modifier =
        Modifier.weight(0.48f)
          .fillMaxHeight()
          .verticalScroll(rememberScrollState())
          .padding(start = 16.dp, top = 16.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      WalletHeader(
        userName = uiState.userName,
        phoneNumber = uiState.phoneNumber,
        balanceCents = uiState.balanceCents,
        isBalanceHidden = uiState.isBalanceHidden,
        onToggleBalanceVisibility = onToggleBalanceVisibility,
        onResetWallet = onResetWallet,
        applyStatusBarPadding = false,
        bottomExtraPadding = false,
      )
      ServicesGrid(onServiceClick = onServiceClick)
    }

    LazyColumn(
      modifier = Modifier.weight(0.52f).fillMaxHeight(),
      contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item(key = "transactions_header_wide") {
        TransactionsHeader(
          selectedFilter = uiState.filter,
          onSelectFilter = onSelectFilter,
        )
      }

      if (transactions.isEmpty() && !uiState.isLoading) {
        item(key = "empty_transactions_wide") {
          EmptyTransactionsCard()
        }
      } else {
        items(
          items = transactions,
          key = { it.id },
        ) { tx ->
          TransactionItemCard(
            transaction = tx,
            onClick = { onTransactionClick(tx) },
          )
        }
      }
    }
  }
}
