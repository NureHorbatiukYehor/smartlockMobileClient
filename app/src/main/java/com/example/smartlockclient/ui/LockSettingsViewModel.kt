package com.example.smartlockclient.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlockclient.data.LockRepository
import com.example.smartlockclient.data.LockRoleDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LockSettingsViewModel(
    private val repository: LockRepository,
    private val lockId: String,
    initialName: String
) : ViewModel() {

    private val _lockName = MutableStateFlow(initialName)
    val lockName = _lockName.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()


    private val _roles = MutableStateFlow<List<LockRoleDto>>(emptyList())
    val roles = _roles.asStateFlow()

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
            }
            _isLoading.value = false
        }
    }

    fun addUser(email: String, role: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.addUserToLock(lockId, email, role).onSuccess {
                fetchRoles()
            }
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
}