package com.example.bilgiarenasi.data.repository

import android.util.Log
import com.example.bilgiarenasi.data.model.AiGeneratedQuestionModel
import com.example.bilgiarenasi.data.model.CategoryModel
import com.example.bilgiarenasi.data.model.QuestionModel
import com.example.bilgiarenasi.data.model.QuizResultModel
import com.example.bilgiarenasi.data.model.UserModel
import com.example.bilgiarenasi.data.remote.FirebaseSource
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query

class GameRepository {

    private val firestore = FirebaseSource.firestore
    private val auth = FirebaseSource.auth

    fun getCategories(
        onSuccess: (List<CategoryModel>) -> Unit,
        onError: (String) -> Unit
    ) {
        Log.d("GameRepository", "Kategoriler çekiliyor...")
        firestore.collection("categories")
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Log.d("GameRepository", "Koleksiyon boş veya bulunamadı.")
                    onSuccess(emptyList())
                } else {
                    val categories = result.documents.mapNotNull { doc ->
                        val category = doc.toObject(CategoryModel::class.java)
                        category?.copy(id = doc.id)
                    }
                    Log.d("GameRepository", "Başarıyla çekilen kategori sayısı: ${categories.size}")
                    onSuccess(categories)
                }
            }
            .addOnFailureListener { e ->
                Log.e("GameRepository", "Firestore hatası: ${e.message}")
                onError(e.localizedMessage ?: "Kategoriler alınamadı.")
            }
    }

    fun getQuestionsByCategory(
        categoryId: String,
        onSuccess: (List<QuestionModel>) -> Unit,
        onError: (String) -> Unit
    ) {
        firestore.collection("questions")
            .whereEqualTo("categoryId", categoryId)
            .get()
            .addOnSuccessListener { result ->
                val questions = result.documents.mapNotNull { doc ->
                    val question = doc.toObject(QuestionModel::class.java)
                    question?.copy(id = doc.id)
                }
                onSuccess(questions)
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Sorular alınamadı.")
            }
    }

    fun saveQuizResult(
        categoryId: String,
        categoryTitle: String,
        score: Int,
        correctCount: Int,
        wrongCount: Int,
        totalQuestion: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser
        if (user == null) {
            onError("Kullanıcı oturumu bulunamadı.")
            return
        }

        val userId = user.uid

        firestore.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                val userName = document.getString("fullName") ?: "Bilinmeyen Kullanıcı"

                val resultId = firestore.collection("results").document().id
                val quizResult = QuizResultModel(
                    id = resultId,
                    userId = userId,
                    userName = userName,
                    categoryId = categoryId,
                    categoryTitle = categoryTitle,
                    score = score,
                    correctCount = correctCount,
                    wrongCount = wrongCount,
                    totalQuestion = totalQuestion,
                    completedAt = System.currentTimeMillis()
                )

                firestore.collection("results").document(resultId).set(quizResult)
                    .addOnSuccessListener {
                        firestore.collection("users").document(userId)
                            .update(
                                "totalScore", FieldValue.increment(score.toLong()),
                                "solvedQuizCount", FieldValue.increment(1)
                            )
                            .addOnSuccessListener { onSuccess() }
                            .addOnFailureListener { e ->
                                Log.e("GameRepository", "User update error: ${e.message}")
                                onSuccess()
                            }
                    }
                    .addOnFailureListener { e ->
                        onError(e.localizedMessage ?: "Sonuç kaydedilemedi.")
                    }
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Kullanıcı bilgileri alınamadı.")
            }
    }

    fun getTopResults(
        limit: Long = 50,
        onSuccess: (List<QuizResultModel>) -> Unit,
        onError: (String) -> Unit
    ) {
        firestore.collection("users")
            .orderBy("totalScore", Query.Direction.DESCENDING)
            .limit(limit)
            .get()
            .addOnSuccessListener { result ->
                val results = result.documents.mapNotNull { doc ->
                    val user = doc.toObject(UserModel::class.java)
                    user?.let {
                        QuizResultModel(
                            userName = it.fullName,
                            score = it.totalScore
                        )
                    }
                }
                onSuccess(results)
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Genel sıralama alınamadı.")
            }
    }

    fun getTodayTopResults(
        limit: Long = 100,
        startOfDay: Long,
        endOfDay: Long,
        onSuccess: (List<QuizResultModel>) -> Unit,
        onError: (String) -> Unit
    ) {
        firestore.collection("results")
            .whereGreaterThanOrEqualTo("completedAt", startOfDay)
            .whereLessThanOrEqualTo("completedAt", endOfDay)
            .get()
            .addOnSuccessListener { result ->
                val results = result.documents.mapNotNull { it.toObject(QuizResultModel::class.java) }
                
                // Group by user, take max score for each user today, then sort by score
                val distinctResults = results.groupBy { it.userId }
                    .map { entry -> entry.value.maxBy { it.score } }
                    .sortedByDescending { it.score }
                    .take(20)

                onSuccess(distinctResults)
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Günlük sıralama alınamadı.")
            }
    }

    // --- AI Generated Question Functions (Per User Collection) ---

    fun saveAiGeneratedQuestions(
        userId: String,
        questions: List<AiGeneratedQuestionModel>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val batch = firestore.batch()
        questions.forEach { question ->
            val docRef = firestore.collection("users").document(userId)
                .collection("generated_questions").document()
            batch.set(docRef, question.copy(tempId = docRef.id))
        }
        batch.commit()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e.localizedMessage ?: "Sorular kaydedilemedi.") }
    }

    fun getAiGeneratedQuestions(
        userId: String,
        onSuccess: (List<AiGeneratedQuestionModel>) -> Unit,
        onError: (String) -> Unit
    ) {
        firestore.collection("users").document(userId)
            .collection("generated_questions")
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener { result ->
                val questions = result.documents.mapNotNull { it.toObject(AiGeneratedQuestionModel::class.java) }
                onSuccess(questions)
            }
            .addOnFailureListener { e -> onError(e.localizedMessage ?: "Geçici sorular alınamadı.") }
    }

    fun approveAiQuestion(
        userId: String,
        aiQuestion: AiGeneratedQuestionModel,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val question = QuestionModel(
            categoryId = aiQuestion.categoryId,
            questionText = aiQuestion.questionText,
            optionA = aiQuestion.optionA,
            optionB = aiQuestion.optionB,
            optionC = aiQuestion.optionC,
            optionD = aiQuestion.optionD,
            correctOption = aiQuestion.correctOption,
            difficulty = aiQuestion.difficulty
        )

        val batch = firestore.batch()
        
        // Add to main questions
        val mainDocRef = firestore.collection("questions").document()
        batch.set(mainDocRef, question.copy(id = mainDocRef.id))
        
        // Update status in user's temp collection
        val tempDocRef = firestore.collection("users").document(userId)
            .collection("generated_questions").document(aiQuestion.tempId)
        batch.update(tempDocRef, "status", "liked")

        batch.commit()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e.localizedMessage ?: "Soru onaylanamadı.") }
    }

    fun rejectAiQuestion(
        userId: String,
        tempId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        firestore.collection("users").document(userId)
            .collection("generated_questions").document(tempId)
            .update("status", "disliked")
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e.localizedMessage ?: "Soru reddedilemedi.") }
    }

    // --- Admin CRUD Functions ---

    fun getAllQuestions(
        onSuccess: (List<QuestionModel>) -> Unit,
        onError: (String) -> Unit
    ) {
        firestore.collection("questions")
            .get()
            .addOnSuccessListener { result ->
                val questions = result.documents.mapNotNull { doc ->
                    val question = doc.toObject(QuestionModel::class.java)
                    question?.copy(id = doc.id)
                }
                onSuccess(questions)
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Sorular alınamadı.")
            }
    }

    fun addQuestion(
        question: QuestionModel,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val docRef = if (question.id.isEmpty()) {
            firestore.collection("questions").document()
        } else {
            firestore.collection("questions").document(question.id)
        }

        val finalQuestion = question.copy(id = docRef.id)

        docRef.set(finalQuestion)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Soru eklenemedi.")
            }
    }

    fun updateQuestion(
        question: QuestionModel,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        firestore.collection("questions")
            .document(question.id)
            .set(question)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Soru güncellenemedi.")
            }
    }

    fun deleteQuestion(
        questionId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        firestore.collection("questions")
            .document(questionId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Soru silinemedi.")
            }
    }

    fun getCurrentUserRole(
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            onError("Kullanıcı bulunamadı.")
            return
        }

        firestore.collection("users")
            .document(currentUser.uid)
            .get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role") ?: "user"
                onSuccess(role)
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Rol bilgisi alınamadı.")
            }
    }
}