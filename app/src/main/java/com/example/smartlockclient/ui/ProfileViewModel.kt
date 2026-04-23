package com.example.smartlockclient.ui

import androidx.lifecycle.ViewModel
import com.example.smartlockclient.network.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProfileState(
    val email: String = "",
    val fullName: String = ""
)

class ProfileViewModel(private val tokenManager: TokenManager) : ViewModel() {

    private val _profileState = MutableStateFlow(ProfileState())
    val profileState = _profileState.asStateFlow()

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        val email = tokenManager.getUserEmail() ?: "Unknown"
        val fullName = tokenManager.getUserFullName() ?: "Unknown"
        _profileState.value = ProfileState(email = email, fullName = fullName)
    }

    fun logout() {
        tokenManager.clearAll()
    }
}
