package com.example.bilgiarenasi.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bilgiarenasi.data.model.AuthResultState
import com.example.bilgiarenasi.data.repository.AuthRepository

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _authState = MutableLiveData<AuthResultState>(AuthResultState.Idle)
    val authState: LiveData<AuthResultState> = _authState

    fun login(email: String, password: String) {
        _authState.value = AuthResultState.Loading

        repository.login(
            email = email,
            password = password,
            onSuccess = {
                _authState.value = AuthResultState.Success("Giriş başarılı.")
            },
            onError = { error ->
                _authState.value = AuthResultState.Error(error)
            }
        )
    }

    fun register(fullName: String, email: String, password: String) {
        _authState.value = AuthResultState.Loading

        repository.register(
            fullName = fullName,
            email = email,
            password = password,
            onSuccess = {
                _authState.value = AuthResultState.Success("Kayıt başarılı.")
            },
            onError = { error ->
                _authState.value = AuthResultState.Error(error)
            }
        )
    }

    fun resetState() {
        _authState.value = AuthResultState.Idle
    }
}