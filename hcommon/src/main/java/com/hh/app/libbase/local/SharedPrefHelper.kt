package com.hh.app.libbase.local

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
open class SharedPrefHelper @Inject constructor(@param:ApplicationContext private val context: Context?) {
    private val prefs by lazy {
        context!!.getSharedPreferences("${context.packageName}_prefs", Context.MODE_PRIVATE)
    }

    fun putShareInt(key: String, value: Int) {
        prefs.edit { putInt(key, value) }
    }

    fun getInt(key: String): Int {
        return prefs.getInt(key, 0)
    }

    fun putShareLong(key: String, value: Long) {
        prefs.edit { putLong(key, value) }
    }

    fun getLong(key: String): Long {
        return prefs.getLong(key,0)
    }

    fun putShareFloat(key: String, value: Float) {
        prefs.edit { putFloat(key, value) }
    }

    fun getFloat(key: String): Float {
        return prefs.getFloat(key, 0f)
    }

    fun putShareString(key: String, value: String?) {
        prefs.edit { putString(key, value) }
    }

    fun getString(key: String): String? {
        return prefs.getString(key, "")
    }

    fun putShareBoolean(key: String, value: Boolean) {
        prefs.edit { putBoolean(key, value) }
    }

    fun getBoolean(key: String, defaults: Boolean): Boolean {
        return prefs.getBoolean(key, defaults)
    }

    fun removeKey(key: String) {
        prefs.edit { remove(key) }
    }

    fun clearAll() {
        prefs.edit { clear() }
    }

    fun putIsReadTutorial(token: Boolean) {
        putShareBoolean(IS_READ_TUTORIAL, token)
    }

    fun isReadTutorial(): Boolean {
        return getBoolean(IS_READ_TUTORIAL, false)
    }

    companion object {
        private const val IS_READ_TUTORIAL = "IS_READ_TUTORIAL"
        private const val UPDATE_FREQUENCY = "UPDATE_FREQUENCY"
    }
}