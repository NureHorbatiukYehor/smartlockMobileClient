package com.example.smartlockclient.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlockclient.data.LockRepository
import com.example.smartlockclient.data.LockRoleDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.example.smartlockclient.network.TokenManager

class LockSettingsViewModel(
    private val repository: LockRepository,
    private val tokenManager: TokenManager,
    private val lockId: String,
    initialName: String
) : ViewModel() {

    private val _lockName = MutableStateFlow(initialName)
    val lockName = _lockName.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()


    private val _roles = MutableStateFlow<List<LockRoleDto>>(emptyList())
    val roles = _roles.asStateFlow()

    private val _currentUserRole = MutableStateFlow("GUEST")
    val currentUserRole = _currentUserRole.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    init {
        fetchRoles()
    }

    fun saveNewName(newName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.renameLock(lockId, newName).onSuccess { updatedLock ->
                _lockName.value = updatedLock.name
            }
            _isLoading.value = false
        }
    }

    fun fetchRoles() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getLockRoles(lockId).onSuccess { fetchedRoles ->
                _roles.value = fetchedRoles
                val myEmail = tokenManager.getUserEmail()
                val myRole = fetchedRoles.find { it.email == myEmail }?.lockRole ?: "GUEST"
                _currentUserRole.value = myRole
            }
            _isLoading.value = false
        }
    }

    fun addUser(email: String, role: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.addUserToLock(lockId, email, role)
                .onSuccess { fetchRoles() }
                .onFailure { _errorMessage.value = "Error: user with this email not found." }
            _isLoading.value = false
        }
    }

    fun removeUser(email: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.removeUserFromLock(lockId, email).onSuccess {
                fetchRoles()
            }
            _isLoading.value = false
        }
    }

    fun deleteLock(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deleteLock(lockId).onSuccess {
                onSuccess()
            }
            _isLoading.value = false
        }
    }
}