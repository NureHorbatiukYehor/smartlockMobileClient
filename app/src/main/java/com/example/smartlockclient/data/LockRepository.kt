package com.example.smartlockclient.data

import com.example.smartlockclient.network.SmartLockApi

class LockRepository(private val api: SmartLockApi) {



    suspend fun getLocks(): Result<List<LockDto>> {
        return try {
            val response = api.getAllLocksByUserId()
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Ошибка загрузки замков"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createLock(name: String, serialNumber: String, timezone: String): Result<LockDto> {
        return try {
            val response = api.createLock(CreateLockRequest(name, serialNumber, timezone))
            if (response.isSuccessful && response.body() != null) Result.success(response.body()!!)
            else Result.failure(Exception("Ошибка создания замка"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteLock(lockId: String): Result<Boolean> {
        return try {
            val response = api.deleteLock(lockId)
            if (response.isSuccessful) Result.success(true)
            else Result.failure(Exception("Не удалось удалить замок"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun toggleLock(lockId: String, currentLockedState: Boolean): Result<LockDto> {
        return try {
            val response = if (currentLockedState) api.unlockLock(lockId) else api.lockLock(lockId)
            if (response.isSuccessful && response.body() != null) Result.success(response.body()!!)
            else Result.failure(Exception("Не удалось изменить статус замка"))
        } catch (e: Exception) { Result.failure(e) }
    }



    suspend fun renameLock(lockId: String, newName: String): Result<LockDto> {
        return try {
            val response = api.editLock(lockId, EditLockRequest(newName))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Ошибка изменения имени: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }



    suspend fun getLockRoles(lockId: String): Result<List<LockRoleDto>> {
        return try {
            val response = api.getLockRoles(lockId)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Ошибка загрузки пользователей"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addUserToLock(lockId: String, email: String, role: String): Result<LockRoleDto> {
        return try {
            val response = api.addUserToLock(lockId, EditLockRoleRequest(email, role))
            if (response.isSuccessful && response.body() != null) Result.success(response.body()!!)
            else Result.failure(Exception("Ошибка добавления пользователя"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun removeUserFromLock(lockId: String, email: String): Result<Boolean> {
        return try {
            val response = api.deleteUserFromLock(lockId, email)
            if (response.isSuccessful) Result.success(true)
            else Result.failure(Exception("Ошибка удаления пользователя"))
        } catch (e: Exception) { Result.failure(e) }
    }
}