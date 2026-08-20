package com.example.model

data class AppTask(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val rewardPoints: Int = 0,
    val link: String = "",
    val requiredDurationSeconds: Int = 0
)
