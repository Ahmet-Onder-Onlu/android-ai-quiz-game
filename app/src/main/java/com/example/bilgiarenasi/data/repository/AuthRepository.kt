package com.example.bilgiarenasi.data.repository

import com.example.bilgiarenasi.data.model.UserModel
import com.example.bilgiarenasi.data.remote.FirebaseSource
import com.google.firebase.auth.FirebaseUser

class AuthRepository {

    private val auth = FirebaseSource.auth
    private val firestore = FirebaseSource.firestore

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    fun logout() {
        auth.signOut()
    }

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Giriş işlemi başarısız.")
            }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid.orEmpty()

                val user = UserModel(
                    uid = uid,
                    fullName = fullName,
                    email = email,
                    username = email.substringBefore("@"),
                    totalScore = 0,
                    solvedQuizCount = 0,
                    role = "user",
                    createdAt = System.currentTimeMillis()
                )

                firestore.collection("users")
                    .document(uid)
                    .set(user)
                    .addOnSuccessListener {
                        onSuccess()
                    }
                    .addOnFailureListener { e ->
                        onError(e.localizedMessage ?: "Kullanıcı verisi kaydedilemedi.")
                    }
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Kayıt işlemi başarısız.")
            }
    }
}