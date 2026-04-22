package com.example.smartlockclient.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlockclient.data.LockDto
import com.example.smartlockclient.data.LockRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: LockRepository) : ViewModel() {
    private val _locks = MutableStateFlow<List<LockDto>>(emptyList())
    val locks: StateFlow<List<LockDto>> = _locks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()


    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog = _showAddDialog.asStateFlow()

    fun setShowAddDialog(show: Boolean) {
        _showAddDialog.value = show
    }

    fun fetchLocks() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getLocks().onSuccess { fetchedLocks ->
                _locks.value = fetchedLocks
            }
            _isLoading.value = false
        }
    }

    fun addLock(name: String, serialNumber: String, timezone: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.createLock(name, serialNumber, timezone).onSuccess { newLock ->

                _locks.value = _locks.value + newLock
                _showAddDialog.value = false
            }
            _isLoading.value = false
        }
    }

    fun deleteLock(lockId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deleteLock(lockId).onSuccess {

                _locks.value = _locks.value.filter { it.lockId != lockId }
            }.onFailure {

                fetchLocks()
            }
            _isLoading.value = false
        }
    }

    fun toggleLock(lockId: String, currentLockedState: Boolean) {
        viewModelScope.launch {
            repository.toggleLock(lockId, currentLockedState).onSuccess { updatedLock ->

                _locks.value = _locks.value.map {
                    if (it.lockId == updatedLock.lockId) updatedLock else it
                }
            }
        }
    }
}