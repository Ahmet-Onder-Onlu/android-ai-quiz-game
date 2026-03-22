package com.example.bilgiarenasi.data.model

data class QuestionModel(
    val id: String = "",
    val categoryId: String = "",
    val questionText: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctOption: String = "",
    val difficulty: String = "easy"
)