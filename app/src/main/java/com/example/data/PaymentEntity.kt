package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val amount: Double,
    val senderName: String,
    val sourceApp: String, // e.g. "Google Pay", "PhonePe", "Paytm", "Bank", "Test"
    val timestamp: Long = System.currentTimeMillis(),
    val currency: String = "₹",
    val isVerified: Boolean = true,
    val isTest: Boolean = false
)
