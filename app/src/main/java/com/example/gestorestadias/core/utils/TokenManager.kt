package com.example.gestorestadias.core.utils

import android.content.Context
import android.content.SharedPreferences

object TokenManager {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences("mis_estadias_prefs", Context.MODE_PRIVATE)
        }
    }

    fun saveToken(token: String) {
        prefs?.edit()?.putString("jwt_token", token)?.apply()
    }

    fun getToken(): String? {
        return prefs?.getString("jwt_token", null)
    }

    fun clearToken() {
        prefs?.edit()?.remove("jwt_token")?.apply()
    }
}