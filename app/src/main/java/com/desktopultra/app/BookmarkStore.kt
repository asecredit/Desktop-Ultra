package com.desktopultra.app

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persistent list of bookmarks, stored as JSON in SharedPreferences.
 */
data class Bookmark(val title: String, val url: String)

object BookmarkStore {

    private val ctx: Context get() = UltraApp.appContext
    private val sp: SharedPreferences
        get() = ctx.getSharedPreferences("du_bookmarks", Context.MODE_PRIVATE)

    fun all(): List<Bookmark> {
        val json = sp.getString("list", "[]") ?: "[]"
        val arr = JSONArray(json)
        val out = mutableListOf<Bookmark>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(Bookmark(o.getString("title"), o.getString("url")))
        }
        return out
    }

    fun add(b: Bookmark) {
        val list = all().toMutableList()
        if (list.none { it.url == b.url }) list.add(b)
        save(list)
    }

    fun remove(url: String) {
        save(all().filter { it.url != url })
    }

    private fun save(list: List<Bookmark>) {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(JSONObject().put("title", b.title).put("url", b.url))
        }
        sp.edit { putString("list", arr.toString()) }
    }
}
