package com.hh.heritageapp.di

import com.hh.app.libbase.local.SharedPrefHelper
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenProvider @Inject constructor(
    private val prefs: SharedPrefHelper,
) {
    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
    }

    fun getToken(): String = prefs.getString(KEY_ACCESS_TOKEN) ?: ""

    fun saveToken(accessToken: String, refreshToken: String) {
        prefs.putShareString(KEY_ACCESS_TOKEN, accessToken)
        prefs.putShareString(KEY_REFRESH_TOKEN, refreshToken)
    }

    fun clearToken() {
        prefs.removeKey(KEY_ACCESS_TOKEN)
        prefs.removeKey(KEY_REFRESH_TOKEN)
    }

    fun isLoggedIn(): Boolean = getToken().isNotEmpty()
}
