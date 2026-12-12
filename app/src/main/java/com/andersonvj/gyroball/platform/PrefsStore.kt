package com.andersonvj.gyroball.platform

import android.content.SharedPreferences
import com.andersonvj.gyroball.core.progress.KeyValueStore

/** [KeyValueStore] backed by Android SharedPreferences. */
class PrefsStore(private val prefs: SharedPreferences) : KeyValueStore {
    override fun getInt(key: String, default: Int) = prefs.getInt(key, default)
    override fun getLong(key: String, default: Long) = prefs.getLong(key, default)
    override fun getFloat(key: String, default: Float) = prefs.getFloat(key, default)
    override fun getBoolean(key: String, default: Boolean) = prefs.getBoolean(key, default)

    override fun edit(block: KeyValueStore.Editor.() -> Unit) {
        val editor = prefs.edit()
        object : KeyValueStore.Editor {
            override fun putInt(key: String, value: Int) { editor.putInt(key, value) }
            override fun putLong(key: String, value: Long) { editor.putLong(key, value) }
            override fun putFloat(key: String, value: Float) { editor.putFloat(key, value) }
            override fun putBoolean(key: String, value: Boolean) { editor.putBoolean(key, value) }
            override fun clear() { editor.clear() }
        }.block()
        editor.apply()
    }
}
