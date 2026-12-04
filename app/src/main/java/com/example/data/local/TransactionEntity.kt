package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val serviceKey: String,
  val targetAccount: String,
  val amountCents: Long,
  val isCredit: Boolean,
  val displayTime: String,
  val createdAtMillis: Long,
)
