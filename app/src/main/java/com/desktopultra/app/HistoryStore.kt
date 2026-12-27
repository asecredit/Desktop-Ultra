package com.desktopultra.app

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val title: String,
    val url: String,
    val time: Long,
    val visits: Int
)

/**
 * Browsing history + visit counters, persisted as JSON in SharedPreferences.
 *
 * The same store powers the omnibox suggestions, the history screen and the
 * "top sites" speed dial of the new-tab page.
 */
object HistoryStore {

    const val MAX_ENTRIES = 800

    private val ctx: Context get() = UltraApp.appContext
    private val sp: SharedPreferences
        get() = ctx.getSharedPreferences("du_history", Context.MODE_PRIVATE)

    fun all(): List<HistoryEntry> {
        val raw = sp.getString(KEY, "[]") ?: "[]"
        val out = ArrayList<HistoryEntry>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out.add(
                    HistoryEntry(
                        title = o.optString("title", ""),
                        url = o.optString("url", ""),
                        time = o.optLong("time", 0L),
                        visits = o.optInt("visits", 1)
                    )
                )
            }
        } catch (t: Throwable) {
            // corrupt store: start fresh instead of crashing
        }
        return out
    }

    /** Records a visit. Internal pages and incognito tabs must not be recorded. */
    fun add(url: String?, title: String?) {
        if (url == null || url.isEmpty()) return
        if (Constants.isInternal(url)) return
        if (!Constants.isWeb(url)) return
        val cleanTitle = (title ?: "").ifBlank { url }

        val list = all().toMutableList()
        val existing = list.indexOfFirst { it.url == url }
        val visits = if (existing >= 0) {
            val old = list.removeAt(existing)
            old.visits + 1
        } else {
            1
        }
        list.add(0, HistoryEntry(cleanTitle, url, System.currentTimeMillis(), visits))
        while (list.size > MAX_ENTRIES) list.removeAt(list.size - 1)
        save(list)
    }

    /** Updates the title of an existing entry (called when a page finishes loading). */
    fun updateTitle(url: String?, title: String?) {
        if (url == null || title.isNullOrBlank()) return
        val list = all().toMutableList()
        val idx = list.indexOfFirst { it.url == url }
        if (idx < 0) return
        list[idx] = list[idx].copy(title = title)
        save(list)
    }

    fun remove(url: String) {
        save(all().filterNot { it.url == url })
    }

    fun clear() {
        sp.edit { remove(KEY) }
    }

    fun recent(limit: Int): List<HistoryEntry> = all().take(limit)

    /** History matches for the omnibox, newest first, de-duplicated by url. */
    fun search(query: String, limit: Int = 8): List<HistoryEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return all()
            .filter { it.url.lowercase().contains(q) || it.title.lowercase().contains(q) }
            .take(limit)
    }

    /** Most visited sites — the new-tab speed dial. */
    fun topSites(limit: Int = 8): List<HistoryEntry> {
        val list = all()
        val byHost = LinkedHashMap<String, HistoryEntry>()
        for (e in list) {
            val host = hostOf(e.url) ?: continue
            val prev = byHost[host]
            byHost[host] = if (prev == null) {
                e
            } else {
                prev.copy(visits = prev.visits + e.visits)
            }
        }
        return byHost.values.sortedByDescending { it.visits }.take(limit)
    }

    fun hostOf(url: String): String? = try {
        android.net.Uri.parse(url).host
    } catch (t: Throwable) {
        null
    }

    private fun save(list: List<HistoryEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject()
                    .put("title", e.title)
                    .put("url", e.url)
                    .put("time", e.time)
                    .put("visits", e.visits)
            )
        }
        sp.edit { putString(KEY, arr.toString()) }
    }

    private const val KEY = "history_json"
}
