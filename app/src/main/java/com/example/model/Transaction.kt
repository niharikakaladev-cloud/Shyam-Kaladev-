package com.example.model

data class Transaction(
    val id: String = "",
    val userId: String = "",
    val amount: Int = 0,
    val type: String = "", // "reward", "withdrawal", "referral"
    val source: String = "", // "spin", "quiz", "task", "withdrawal_upi"
    val status: String = "completed", // "completed", "pending", "rejected"
    val timestamp: Long = System.currentTimeMillis(),
    val upiId: String? = null // only for withdrawals
)
