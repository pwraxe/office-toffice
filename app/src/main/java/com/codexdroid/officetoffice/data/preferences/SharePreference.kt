package com.codexdroid.officetoffice.data.preferences

import android.content.Context
import android.content.SharedPreferences

object SharePreference {
    private const val PREF_NAME = "office_toffice_prefs"
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        }
    }

    fun saveString(key: String, value: String) {
        prefs?.edit()?.putString(key, value)?.apply()
    }

    fun getString(key: String): String? {
        return prefs?.getString(key, null)
    }
}
