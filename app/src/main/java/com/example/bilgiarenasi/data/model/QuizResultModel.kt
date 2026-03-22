package com.example.bilgiarenasi.data.model

data class QuizResultModel(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val categoryId: String = "",
    val categoryTitle: String = "",
    val score: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val totalQuestion: Int = 0,
    val completedAt: Long = System.currentTimeMillis()
)