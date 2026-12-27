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
        val out = ArrayList<Bookmark>()
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out.add(Bookmark(o.optString("title", ""), o.optString("url", "")))
            }
        } catch (t: Throwable) {
        }
        return out
    }

    fun exists(url: String?): Boolean {
        if (url.isNullOrEmpty()) return false
        return all().any { it.url == url }
    }

    fun add(b: Bookmark) {
        val list = all().toMutableList()
        if (list.none { it.url == b.url }) list.add(0, b)
        save(list)
    }

    /** Adds many bookmarks with a single disk write (used by the tool libraries). */
    fun addAll(items: List<Bookmark>) {
        if (items.isEmpty()) return
        val list = all().toMutableList()
        val known = list.mapTo(HashSet()) { it.url }
        items.forEach { item ->
            if (item.url.isNotBlank() && known.add(item.url)) list.add(item)
        }
        save(list)
    }

    /** Alphabetical order, keeps titles and urls together. */
    fun sortAlphabetically(): Int {
        val list = all()
        val sorted = list.sortedBy { (it.title.ifBlank { it.url }).lowercase() }
        save(sorted)
        return sorted.size
    }

    /** Removes repeated URLs (keeps the first occurrence). */
    fun dedupe(): Int {
        val seen = HashSet<String>()
        val clean = all().filter { it.url.isNotBlank() && seen.add(it.url) }
        save(clean)
        return clean.size
    }

    /** Wipes the whole bookmark list. */
    fun clear() {
        save(emptyList())
    }

    /** JSON snapshot — used by the export / share action. */
    fun exportJson(): String {
        val arr = org.json.JSONArray()
        all().forEach { bookmark ->
            val o = JSONObject()
            o.put("title", bookmark.title)
            o.put("url", bookmark.url)
            arr.put(o)
        }
        return arr.toString(2)
    }

    fun rename(url: String, title: String) {
        val list = all().toMutableList()
        val idx = list.indexOfFirst { it.url == url }
        if (idx < 0) return
        list[idx] = Bookmark(title, url)
        save(list)
    }

    fun remove(url: String) {
        save(all().filter { it.url != url })
    }

    fun toggle(title: String, url: String): Boolean {
        return if (exists(url)) {
            remove(url)
            false
        } else {
            add(Bookmark(title, url))
            true
        }
    }

    private fun save(list: List<Bookmark>) {
        val arr = JSONArray()
        list.forEach { b -> arr.put(JSONObject().put("title", b.title).put("url", b.url)) }
        sp.edit { putString("list", arr.toString()) }
    }
}
