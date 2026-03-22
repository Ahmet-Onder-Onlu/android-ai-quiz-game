package com.example.bilgiarenasi.utils

import com.example.bilgiarenasi.data.model.CategoryModel
import com.example.bilgiarenasi.data.model.QuestionModel
import com.example.bilgiarenasi.data.remote.FirebaseSource

object FirestoreSeeder {

    private val firestore = FirebaseSource.firestore

    fun seedCategories(
        onComplete: (String) -> Unit
    ) {
        val categories = listOf(
            CategoryModel(
                id = "math",
                title = "Matematik",
                description = "Temel matematik ve işlem soruları",
                iconName = "math",
                isActive = true
            ),
            CategoryModel(
                id = "science",
                title = "Fen Bilimleri",
                description = "Bilim ve doğa ile ilgili sorular",
                iconName = "science",
                isActive = true
            ),
            CategoryModel(
                id = "history",
                title = "Tarih",
                description = "Tarihten temel bilgiler",
                iconName = "history",
                isActive = true
            ),
            CategoryModel(
                id = "general",
                title = "Genel Kültür",
                description = "Karışık bilgi soruları",
                iconName = "general",
                isActive = true
            )
        )

        var completedCount = 0

        categories.forEach { category ->
            firestore.collection("categories")
                .document(category.id)
                .set(category)
                .addOnSuccessListener {
                    completedCount++
                    if (completedCount == categories.size) {
                        onComplete("Kategoriler eklendi.")
                    }
                }
                .addOnFailureListener { e ->
                    onComplete("Hata: ${e.localizedMessage}")
                }
        }
    }

    fun seedQuestions(
        onComplete: (String) -> Unit
    ) {
        val questions = listOf(
            QuestionModel(
                id = "q1",
                categoryId = "math",
                questionText = "5 + 7 kaçtır?",
                optionA = "10",
                optionB = "11",
                optionC = "12",
                optionD = "13",
                correctOption = "C",
                difficulty = "easy"
            ),
            QuestionModel(
                id = "q2",
                categoryId = "math",
                questionText = "9 x 3 kaçtır?",
                optionA = "27",
                optionB = "18",
                optionC = "21",
                optionD = "24",
                correctOption = "A",
                difficulty = "easy"
            ),
            QuestionModel(
                id = "q3",
                categoryId = "science",
                questionText = "Su kaç derecede kaynar?",
                optionA = "50",
                optionB = "100",
                optionC = "150",
                optionD = "0",
                correctOption = "B",
                difficulty = "easy"
            ),
            QuestionModel(
                id = "q4",
                categoryId = "history",
                questionText = "İstanbul'un fethi hangi yılda gerçekleşti?",
                optionA = "1453",
                optionB = "1923",
                optionC = "1071",
                optionD = "1299",
                correctOption = "A",
                difficulty = "easy"
            ),
            QuestionModel(
                id = "q5",
                categoryId = "general",
                questionText = "Türkiye'nin başkenti neresidir?",
                optionA = "İstanbul",
                optionB = "Ankara",
                optionC = "İzmir",
                optionD = "Bursa",
                correctOption = "B",
                difficulty = "easy"
            )
        )

        var completedCount = 0

        questions.forEach { question ->
            firestore.collection("questions")
                .document(question.id)
                .set(question)
                .addOnSuccessListener {
                    completedCount++
                    if (completedCount == questions.size) {
                        onComplete("Sorular eklendi.")
                    }
                }
                .addOnFailureListener { e ->
                    onComplete("Hata: ${e.localizedMessage}")
                }
        }
    }
}
