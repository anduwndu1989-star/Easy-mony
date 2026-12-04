package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet_account")
data class WalletEntity(
  @PrimaryKey val id: Int = 1,
  val userName: String,
  val phoneNumber: String,
  val balanceCents: Long,
)
