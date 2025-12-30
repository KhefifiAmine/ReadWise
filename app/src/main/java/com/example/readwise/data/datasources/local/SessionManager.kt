package com.example.readwise.data.datasources.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "ReadWisePrefs",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_BIO = "user_bio"
        private const val KEY_USER_PHOTO_URL = "user_photo_url"
    }

    fun saveUserPhotoUrl(url: String?) {
        prefs.edit().putString(KEY_USER_PHOTO_URL, url).apply()
    }

    fun getUserPhotoUrl(): String? {
        return prefs.getString(KEY_USER_PHOTO_URL, null)
    }

    fun saveUserBio(bio: String) {
        prefs.edit().putString(KEY_USER_BIO, bio).apply()
    }

    fun getUserBio(): String? {
        return prefs.getString(KEY_USER_BIO, null)
    }

    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getAuthToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    fun saveUserId(userId: String) {
        prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): String? {
        return prefs.getString(KEY_USER_ID, null)
    }

    fun saveUserInfo(name: String, email: String) {
        prefs.edit()
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_EMAIL, email)
            .apply()
    }

    fun getUserName(): String? {
        return prefs.getString(KEY_USER_NAME, null)
    }

    fun getUserEmail(): String? {
        return prefs.getString(KEY_USER_EMAIL, null)
    }

    fun saveUserName(name: String) {
        prefs.edit().putString(KEY_USER_NAME, name).apply()
    }

    fun isLoggedIn(): Boolean {
        return getAuthToken() != null && getUserId() != null
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}