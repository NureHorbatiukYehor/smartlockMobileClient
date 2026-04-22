package com.example.smartlockclient.network

import com.example.smartlockclient.data.AccessKeyDto
import com.example.smartlockclient.data.AuthResponse
import com.example.smartlockclient.data.CreateKeyRequest
import com.example.smartlockclient.data.CreateLockRequest
import com.example.smartlockclient.data.EditLockRequest
import com.example.smartlockclient.data.EditLockRoleRequest
import com.example.smartlockclient.data.LockDto
import com.example.smartlockclient.data.LockRoleDto
import com.example.smartlockclient.data.LoginRequest
import com.example.smartlockclient.data.RegisterRequest
import retrofit2.Response
import retrofit2.http.*

interface SmartLockApi {

    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("/api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>


    @GET("/api/locks")
    suspend fun getAllLocks(): Response<List<LockDto>>

    @POST("/api/locks")
    suspend fun createLock(@Body request: CreateLockRequest): Response<LockDto>

    @PUT("/api/locks/{lockId}/unlock")
    suspend fun unlockLock(@Path("lockId") lockId: String): Response<LockDto>

    @PUT("/api/locks/{lockId}/lock")
    suspend fun lockLock(@Path("lockId") lockId: String): Response<LockDto>

    @DELETE("/api/locks/{lockId}")
    suspend fun deleteLock(@Path("lockId") lockId: String): Response<LockDto>


    @POST("/api/access-key/lock/{lockId}")
    suspend fun createAccessKey(
        @Path("lockId") lockId: String,
        @Body request: CreateKeyRequest
    ): Response<AccessKeyDto>


    @PUT("/api/locks/{lockId}")
    suspend fun editLock(@Path("lockId") lockId: String, @Body request: EditLockRequest): Response<LockDto>

    @GET("/api/locks/{lockId}/roles")
    suspend fun getLockRoles(@Path("lockId") lockId: String): Response<List<LockRoleDto>>

    @POST("/api/locks/{lockId}/roles")
    suspend fun addUserToLock(@Path("lockId") lockId: String, @Body request: EditLockRoleRequest): Response<LockRoleDto>

    @PUT("/api/locks/{lockId}/roles")
    suspend fun editUserLockRole(@Path("lockId") lockId: String, @Body request: EditLockRoleRequest): Response<LockRoleDto>

    @DELETE("/api/locks/{lockId}/roles/{email}")
    suspend fun deleteUserFromLock(
        @Path("lockId") lockId: String,
        @Path("email") email: String
    ): Response<Unit>

    @GET("/api/locks")
    suspend fun getAllLocksByUserId(): Response<List<LockDto>>
}