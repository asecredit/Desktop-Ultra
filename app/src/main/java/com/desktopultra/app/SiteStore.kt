package com.desktopultra.app

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONObject

/**
 * Per-site overrides. Today it remembers "force desktop" per host, so a client
 * site can stay in desktop mode while a mobile-only site stays mobile.
 */
object SiteStore {

    private val sp: SharedPreferences
        get() = UltraApp.appContext.getSharedPreferences("du_sites", Context.MODE_PRIVATE)

    private fun map(): JSONObject {
        val raw = sp.getString(KEY, "{}") ?: "{}"
        return try {
            JSONObject(raw)
        } catch (t: Throwable) {
            JSONObject()
        }
    }

    /** null = follow the global setting. */
    fun desktopFor(host: String?): Boolean? {
        if (host.isNullOrEmpty()) return null
        val o = map()
        if (!o.has(host)) return null
        return o.optBoolean(host, true)
    }

    fun setDesktop(host: String?, desktop: Boolean?) {
        if (host.isNullOrEmpty()) return
        val o = map()
        try {
            if (desktop == null) o.remove(host) else o.put(host, desktop)
        } catch (t: Throwable) {
            return
        }
        sp.edit { putString(KEY, o.toString()) }
    }

    private const val KEY = "desktop_map"
}
