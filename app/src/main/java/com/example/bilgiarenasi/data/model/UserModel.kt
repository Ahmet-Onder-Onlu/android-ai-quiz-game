package com.example.bilgiarenasi.data.model

data class UserModel(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val username: String = "",
    val totalScore: Int = 0,
    val solvedQuizCount: Int = 0,
    val role: String = "user",
    val createdAt: Long = System.currentTimeMillis()
)