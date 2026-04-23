package com.example.smartlockclient.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlockclient.data.LoginRequest
import com.example.smartlockclient.data.RegisterRequest
import com.example.smartlockclient.network.SmartLockApi
import com.example.smartlockclient.network.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val api: SmartLockApi,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = api.login(LoginRequest(email, pass))
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    tokenManager.saveToken(authResponse.jwtToken)
                    tokenManager.saveUserInfo(authResponse.email, authResponse.fullName)
                    _authState.value = AuthState.Success
                } else {
                    _authState.value = AuthState.Error("Invalid email or password")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Network error: ${e.message}")
            }
        }
    }


    fun register(email: String, pass: String, fullName: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = api.register(RegisterRequest(email, pass, fullName))
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    tokenManager.saveToken(authResponse.jwtToken)
                    tokenManager.saveUserInfo(authResponse.email, authResponse.fullName)
                    _authState.value = AuthState.Success
                } else {
                    _authState.value = AuthState.Error("Registration failed. Email might be already taken.")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Network error: ${e.message}")
            }
        }
    }


    fun resetState() {
        _authState.value = AuthState.Idle
    }
}