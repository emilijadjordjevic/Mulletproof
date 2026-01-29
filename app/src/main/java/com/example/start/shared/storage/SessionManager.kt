package com.example.start.shared.storage

import android.content.Context
import androidx.core.content.edit

class SessionManager(context: Context) {

    private val prefs =
        context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit { putString("jwt_token", token) }
    }

    fun getToken(): String? {
        return prefs.getString("jwt_token", null)
    }

    fun saveUserId(userId: String) {
        prefs.edit { putString("user_id", userId) }
    }

    fun getUserId(): String? {
        return prefs.getString("user_id", null)
    }

    fun saveEmail(email: String) {
        prefs.edit { putString("user_email", email) }
    }

    fun getEmail(): String? {
        return prefs.getString("user_email", null)
    }

//    fun clear() {
//        prefs.edit { clear() }
//    }

    fun saveFcmToken(token: String) {
        prefs.edit { putString("fcm_token", token) }
    }

    fun getFcmToken(): String? {
        return prefs.getString("fcm_token", null)
    }

    fun clearIncompleteSession() {
        prefs.edit {
            remove("jwt_token")
            remove("user_id")
//            remove("user_email")

            putBoolean("registration_finished", false)
        }
    }
    fun logout() {
        prefs.edit { clear() }
    }

    fun setRegistrationFinished(isFinished: Boolean) {
        prefs.edit().putBoolean("registration_finished", isFinished).commit()
    }

    fun isRegistrationFinished(): Boolean {
        return prefs.getBoolean("registration_finished", false)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit { putBoolean("notifications_enabled", enabled) }
    }

    fun isNotificationsEnabled(): Boolean {
        return prefs.getBoolean("notifications_enabled", true)
    }
}
