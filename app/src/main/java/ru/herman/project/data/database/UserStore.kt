package ru.herman.project.data.database

import android.content.Context

class UserStore(
    context: Context
) {

    private val shared = context.getSharedPreferences("user", Context.MODE_PRIVATE)

    fun getAccessToken(): String? {
        return shared.getString("access_token", null)
    }

    fun saveRefreshToken(token: String) {
        shared.edit().putString("refresh_token", token).apply()
    }

    fun saveAccessToken(token: String) {
        shared.edit().putString("access_token", token).apply()
    }
}