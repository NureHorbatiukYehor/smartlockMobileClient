package com.example.smartlockclient.network

import android.content.Context
import android.content.SharedPreferences

class TokenManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("smartlock_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("jwt_token", token).apply()
    }

    fun saveUserInfo(email: String, fullName: String) {
        prefs.edit()
            .putString("user_email", email)
            .putString("user_fullname", fullName)
            .apply()
    }

    fun getToken(): String? {
        return prefs.getString("jwt_token", null)
    }

    fun getUserEmail(): String? {
        return prefs.getString("user_email", null)
    }

    fun getUserFullName(): String? {
        return prefs.getString("user_fullname", null)
    }

    fun clearToken() {
        prefs.edit().remove("jwt_token").apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}