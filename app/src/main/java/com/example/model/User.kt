package com.example.model

data class User(
    val uid: String = "",
    val name: String = "",
    val mobileNumber: String = "",
    val walletBalance: Int = 0,
    val totalEarned: Int = 0,
    val referralCode: String = "",
    val referredBy: String? = null,
    val role: String = "user", // "user" or "admin"
    val isSuspended: Boolean = false,
    val todaySpins: Int = 0,
    val lastSpinDate: Long = 0L
)
