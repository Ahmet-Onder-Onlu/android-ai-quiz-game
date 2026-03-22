package com.example.bilgiarenasi.data.model

data class AiGeneratedQuestionModel(
    val tempId: String = "",
    val userId: String = "",
    val categoryId: String = "",
    val categoryTitle: String = "",
    val questionText: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctOption: String = "",
    val difficulty: String = "easy",
    val status: String = "pending", // pending, liked, disliked
    val createdAt: Long = System.currentTimeMillis()
)