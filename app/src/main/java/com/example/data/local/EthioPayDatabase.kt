package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [WalletEntity::class, TransactionEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class EthioPayDatabase : RoomDatabase() {
  abstract fun walletDao(): WalletDao

  companion object {
    @Volatile private var INSTANCE: EthioPayDatabase? = null

    fun getInstance(context: Context): EthioPayDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                EthioPayDatabase::class.java,
                "ethiopay_wallet.db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
