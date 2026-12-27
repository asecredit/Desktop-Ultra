package com.desktopultra.app

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import java.security.MessageDigest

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

    /** Star page for new tabs. */
    var homeUrl: String
        get() = sp.getString(KEY_HOME, DEFAULT_HOME) ?: DEFAULT_HOME
        set(v) = sp.edit { putString(KEY_HOME, v) }

    /** Delay before the in-app bars auto-hide (ms). */
    var autoHideDelayMs: Long
        get() = sp.getLong(KEY_AUTOHIDE, 3500L)
        set(v) = sp.edit { putLong(KEY_AUTOHIDE, v) }

    /** Accept self-signed / invalid TLS certificates (local dev servers only). */
    var allowInsecure: Boolean
        get() = sp.getBoolean(KEY_INSECURE, false)
        set(v) = sp.edit { putBoolean(KEY_INSECURE, v) }

    /** Keep the screen awake while reading / debugging code. */
    var keepScreenOn: Boolean
        get() = sp.getBoolean(KEY_KEEP, false)
        set(v) = sp.edit { putBoolean(KEY_KEEP, v) }

    /** True once we have shown the "grant all permissions" onboarding dialog. */
    var permissionsAsked: Boolean
        get() = sp.getBoolean(KEY_PERMS_ASKED, false)
        set(v) = sp.edit { putBoolean(KEY_PERMS_ASKED, v) }

    /** True once the video/console overlay hint has been dismissed. */
    var firstRunDone: Boolean
        get() = sp.getBoolean(KEY_FIRST_RUN, false)
        set(v) = sp.edit { putBoolean(KEY_FIRST_RUN, v) }

    // ---------------------------------------------------------------------------------------
    // App lock PIN — stored as a SHA-256 hash, never in plain text.
    // ---------------------------------------------------------------------------------------

    private fun hash(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((SALT + value).toByteArray(Charsets.UTF_8))
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) sb.append(String.format("%02x", b))
        return sb.toString()
    }

    fun setPin(pin: String) {
        sp.edit { putString(KEY_PIN, hash(pin)) }
    }

    fun hasPin(): Boolean = !(sp.getString(KEY_PIN, "") ?: "").isEmpty()

    fun checkPin(pin: String): Boolean {
        val stored = sp.getString(KEY_PIN, "") ?: ""
        if (stored.isEmpty()) return pin == DEFAULT_PIN
        return stored == hash(pin)
    }

    private const val SALT = "desktop-ultra::"
    private const val DEFAULT_PIN = "0000"
    private const val DEFAULT_HOME = "https://wordpress.org/wp-admin/"

    private const val KEY_DESKTOP = "desktop_mode"
    private const val KEY_IMMERSIVE = "immersive"
    private const val KEY_JS = "javascript"
    private const val KEY_LOCK = "lock_enabled"
    private const val KEY_PIN = "app_pin_hash"
    private const val KEY_HOME = "home_url"
    private const val KEY_AUTOHIDE = "auto_hide_delay"
    private const val KEY_INSECURE = "allow_insecure"
    private const val KEY_KEEP = "keep_screen_on"
    private const val KEY_PERMS_ASKED = "permissions_asked"
    private const val KEY_FIRST_RUN = "first_run_done"
}
