package com.desktopultra.app

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

data class SavedTab(val url: String, val title: String)

/**
 * Session restore: remembers the open tabs (never incognito ones) so that
 * closing the app does not throw away what you were working on.
 */
object TabStore {

    private val ctx: Context get() = UltraApp.appContext
    private val sp: SharedPreferences
        get() = ctx.getSharedPreferences("du_session", Context.MODE_PRIVATE)

    fun save(tabs: List<SavedTab>, activeIndex: Int) {
        val arr = JSONArray()
        tabs.forEach { t ->
            arr.put(JSONObject().put("url", t.url).put("title", t.title))
        }
        sp.edit {
            putString(KEY_TABS, arr.toString())
            putInt(KEY_ACTIVE, activeIndex)
        }
    }

    fun load(): Pair<List<SavedTab>, Int> {
        val raw = sp.getString(KEY_TABS, "[]") ?: "[]"
        val list = ArrayList<SavedTab>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val url = o.optString("url", "")
                if (url.isEmpty()) continue
                list.add(SavedTab(url, o.optString("title", "")))
            }
        } catch (t: Throwable) {
        }
        val active = sp.getInt(KEY_ACTIVE, 0)
        return list to active
    }

    fun clear() {
        sp.edit { remove(KEY_TABS); remove(KEY_ACTIVE) }
    }

    private const val KEY_TABS = "session_tabs"
    private const val KEY_ACTIVE = "session_active"
}
