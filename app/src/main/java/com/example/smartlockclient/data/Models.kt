package com.example.smartlockclient.data

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val email: String, val password: String, val fullName: String)
data class AuthResponse(val id: String, val jwtToken: String, val email: String, val fullName: String)

data class LockDto(
    val lockId: String,
    val name: String,
    val status: String,
    val lastHeartBeatAt: String?,
    val locked: Boolean
)
data class CreateLockRequest(val name: String, val serialNumber: String, val timezone: String)

data class CreateKeyRequest(val validFrom: String, val validUntil: String)
data class AccessKeyDto(
    val accessKeyId: String,
    val lockId: String,
    val accessToken: String,
    val validFrom: String,
    val validUntil: String,
    val active: Boolean
)

data class EditLockRequest(val name: String)

data class EditLockRoleRequest(
    val email: String,
    val lockrole: String
)

data class LockRoleDto(
    val lockID: String,
    val userID: String,
    val lockRole: String,
    val email: String?
)