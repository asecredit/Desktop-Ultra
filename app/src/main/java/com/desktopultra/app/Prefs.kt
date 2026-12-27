package com.desktopultra.app

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Thin wrapper over SharedPreferences for app-wide settings.
 */
object Prefs {

    private val ctx: Context get() = UltraApp.appContext
    private val sp: SharedPreferences
        get() = ctx.getSharedPreferences("du_prefs", Context.MODE_PRIVATE)

    /** Force desktop user-agent (default ON — this is the whole point of the app). */
    var desktopMode: Boolean
        get() = sp.getBoolean(KEY_DESKTOP, true)
        set(v) = sp.edit { putBoolean(KEY_DESKTOP, v) }

    /** Hide the system status + navigation bars while browsing (immersive). */
    var immersive: Boolean
        get() = sp.getBoolean(KEY_IMMERSIVE, true)
        set(v) = sp.edit { putBoolean(KEY_IMMERSIVE, v) }

    /** Enable / disable JavaScript (default ON — wp-admin needs it). */
    var javascript: Boolean
        get() = sp.getBoolean(KEY_JS, true)
        set(v) = sp.edit { putBoolean(KEY_JS, v) }

    /** Gate the app behind biometric / PIN. */
    var lockEnabled: Boolean
        get() = sp.getBoolean(KEY_LOCK, false)
        set(v) = sp.edit { putBoolean(KEY_LOCK, v) }

    /** PIN used as a fallback when biometrics are unavailable. */
    var pin: String
        get() = sp.getString(KEY_PIN, "0000") ?: "0000"
        set(v) = sp.edit { putString(KEY_PIN, v) }

    /** Start page for new tabs. */
    var homeUrl: String
        get() = sp.getString(KEY_HOME, "https://wordpress.org/wp-admin/")
            ?: "https://wordpress.org/wp-admin/"
        set(v) = sp.edit { putString(KEY_HOME, v) }

    /** Delay before the in-app bars auto-hide (ms). */
    var autoHideDelayMs: Long
        get() = sp.getLong(KEY_AUTOHIDE, 3500L)
        set(v) = sp.edit { putLong(KEY_AUTOHIDE, v) }

    private const val KEY_DESKTOP = "desktop_mode"
    private const val KEY_IMMERSIVE = "immersive"
    private const val KEY_JS = "javascript"
    private const val KEY_LOCK = "lock_enabled"
    private const val KEY_PIN = "app_pin"
    private const val KEY_HOME = "home_url"
    private const val KEY_AUTOHIDE = "auto_hide_delay"
    private const val KEY_INSECURE = "allow_insecure"
    private const val KEY_KEEP = "keep_screen_on"
}
