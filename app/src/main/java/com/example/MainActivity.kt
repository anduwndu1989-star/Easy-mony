package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.EthioPayDatabase
import com.example.data.repository.WalletRepository
import com.example.ui.theme.EthioPayTheme
import com.example.ui.wallet.EthioPayScreen
import com.example.ui.wallet.WalletViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )

    val database = EthioPayDatabase.getInstance(applicationContext)
    val repository = WalletRepository(database.walletDao())

    setContent {
      EthioPayTheme {
        val walletViewModel: WalletViewModel =
          viewModel(factory = WalletViewModel.Factory(repository))
        EthioPayScreen(viewModel = walletViewModel)
      }
    }
  }
}
