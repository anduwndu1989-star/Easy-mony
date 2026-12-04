package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EthioPayDatabase
import com.example.data.repository.WalletError
import com.example.data.repository.WalletException
import com.example.data.repository.WalletRepository
import com.example.ui.wallet.CurrencyFormatter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var database: EthioPayDatabase
  private lateinit var repository: WalletRepository

  @Before
  fun setup() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, EthioPayDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    repository = WalletRepository(database.walletDao())
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun `app name matches EthioPay`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("EthioPay", appName)
  }

  @Test
  fun `wallet seeds initial 15000 ETB balance and bank deposit transaction`() = runTest {
    repository.ensureSeeded()
    val wallet = repository.wallet.first()
    val transactions = repository.transactions.first()

    assertEquals(1_500_000L, wallet?.balanceCents)
    assertEquals("አበበ ከበደ", wallet?.userName)
    assertEquals(1, transactions.size)
    assertTrue(transactions.first().isCredit)
  }

  @Test
  fun `payment deducts balance and records debit transaction`() = runTest {
    repository.ensureSeeded()
    val result =
      repository.processPayment(
        serviceTitle = "ገንዘብ መላኪያ",
        serviceKey = WalletRepository.SERVICE_SEND_MONEY,
        target = "0912345678",
        amountCents = 250_000L,
      )

    assertTrue(result.isSuccess)
    val wallet = repository.wallet.first()
    val transactions = repository.transactions.first()

    assertEquals(1_250_000L, wallet?.balanceCents)
    assertEquals(2, transactions.size)
    assertEquals("ገንዘብ መላኪያ (0912345678)", transactions.first().title)
    assertEquals(false, transactions.first().isCredit)
  }

  @Test
  fun `payment exceeding balance fails with insufficient balance`() = runTest {
    repository.ensureSeeded()
    val result =
      repository.processPayment(
        serviceTitle = "ወደ ባንክ ማስተላለፊያ",
        serviceKey = WalletRepository.SERVICE_BANK_TRANSFER,
        target = "100023456789",
        amountCents = 2_000_000L,
      )

    assertTrue(result.isFailure)
    val error = (result.exceptionOrNull() as? WalletException)?.error
    assertEquals(WalletError.INSUFFICIENT_BALANCE, error)
    assertEquals(1_500_000L, repository.wallet.first()?.balanceCents)
  }

  @Test
  fun `deposit increases balance and records credit transaction`() = runTest {
    repository.ensureSeeded()
    val result = repository.depositMoney(200_000L, "በኤጀንት የገባ ገንዘብ")

    assertTrue(result.isSuccess)
    assertEquals(1_700_000L, repository.wallet.first()?.balanceCents)
    assertEquals(2, repository.transactions.first().size)
    assertEquals("17,000.00", CurrencyFormatter.formatAmount(1_700_000L))
  }
}
