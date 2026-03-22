package com.example.bilgiarenasi.data.model

sealed class AuthResultState {
    data object Idle : AuthResultState()
    data object Loading : AuthResultState()
    data class Success(val message: String) : AuthResultState()
    data class Error(val message: String) : AuthResultState()
}