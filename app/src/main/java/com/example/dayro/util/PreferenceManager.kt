package com.example.dayro.util

import android.content.Context
import android.content.SharedPreferences

object PreferenceManager {
    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    fun saveSession(context: Context, userId: Int, isAdmin: Boolean, name: String, email: String) {
        getPrefs(context).edit().apply {
            putInt(Constants.KEY_USER_ID, userId)
            putBoolean(Constants.KEY_IS_ADMIN, isAdmin)
            putString(Constants.KEY_USER_NAME, name)
            putString(Constants.KEY_USER_EMAIL, email)
            apply()
        }
    }

    fun getUserId(context: Context): Int = getPrefs(context).getInt(Constants.KEY_USER_ID, -1)
    fun isAdmin(context: Context): Boolean = getPrefs(context).getBoolean(Constants.KEY_IS_ADMIN, false)
    fun isLoggedIn(context: Context): Boolean = getUserId(context) != -1
    fun getUserName(context: Context): String? = getPrefs(context).getString(Constants.KEY_USER_NAME, "")
    fun getUserEmail(context: Context): String? = getPrefs(context).getString(Constants.KEY_USER_EMAIL, "")

    fun clearSession(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}
