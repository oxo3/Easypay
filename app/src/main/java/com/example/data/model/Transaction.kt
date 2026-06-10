package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val payeeName: String,
    val payeeVpa: String,
    val amount: Double,
    val note: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String, // "DEBIT", "CREDIT"
    val status: String, // "SUCCESS", "PENDING", "FAILED"
    val txnRef: String
)
