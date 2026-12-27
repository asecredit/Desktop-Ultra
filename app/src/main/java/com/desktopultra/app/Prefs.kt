package com.desktopultra.app

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import java.security.MessageDigest

/**
 * Thin wrapper over SharedPreferences for every app-wide setting.
 */
object Prefs {

    private val ctx: Context get() = UltraApp.appContext
    private val sp: SharedPreferences
        get() = ctx.getSharedPreferences("du_prefs", Context.MODE_PRIVATE)

    // ---------------------------------------------------------------------------------------
    // Browsing
    // ---------------------------------------------------------------------------------------

    /**
     * Desktop (web) mode — **locked ON**. The whole product promise is that every
     * site opens in its desktop version, so this can no longer be switched off;
     * the setter only exists so older call sites keep compiling.
     */
    var desktopMode: Boolean
        get() = true
        set(v) { sp.edit { putBoolean(KEY_DESKTOP, true) } }

    /** Index into [Constants.UA_PRESETS]. */
    var uaPreset: Int
        get() = sp.getInt(KEY_UA, 0)
        set(v) = sp.edit { putInt(KEY_UA, v) }

    /** A user typed user-agent; empty means "use the preset / desktop-mobile toggle". */
    var customUa: String
        get() = sp.getString(KEY_CUSTOM_UA, "") ?: ""
        set(v) = sp.edit { putString(KEY_CUSTOM_UA, v) }

    /** Index into [Constants.SEARCH_ENGINES]. */
    var searchEngine: Int
        get() = sp.getInt(KEY_SEARCH, 0)
        set(v) = sp.edit { putInt(KEY_SEARCH, v) }

    /** Enable / disable JavaScript (default ON — most sites need it). */
    var javascript: Boolean
        get() = sp.getBoolean(KEY_JS, true)
        set(v) = sp.edit { putBoolean(KEY_JS, v) }

    /** Accept cookies. */
    var cookies: Boolean
        get() = sp.getBoolean(KEY_COOKIES, true)
        set(v) = sp.edit { putBoolean(KEY_COOKIES, v) }

    /** Do not load images (data saver). */
    var blockImages: Boolean
        get() = sp.getBoolean(KEY_NO_IMAGES, false)
        set(v) = sp.edit { putBoolean(KEY_NO_IMAGES, v) }

    /** Built-in ad / tracker blocker. */
    var adBlock: Boolean
        get() = sp.getBoolean(KEY_ADBLOCK, true)
        set(v) = sp.edit { putBoolean(KEY_ADBLOCK, v) }

    /** Force dark on pages that do not support it (algorithmic darkening). */
    var forceDark: Boolean
        get() = sp.getBoolean(KEY_DARK, true)
        set(v) = sp.edit { putBoolean(KEY_DARK, v) }

    /** Page zoom in percent (100 = normal). */
    var textZoom: Int
        get() = sp.getInt(KEY_ZOOM, 100)
        set(v) = sp.edit { putInt(KEY_ZOOM, v) }

    /** Omnibox suggestions from history / bookmarks. */
    var suggestions: Boolean
        get() = sp.getBoolean(KEY_SUGGEST, true)
        set(v) = sp.edit { putBoolean(KEY_SUGGEST, v) }

    /** Re-open the tabs of the last session. */
    var restoreSession: Boolean
        get() = sp.getBoolean(KEY_RESTORE, true)
        set(v) = sp.edit { putBoolean(KEY_RESTORE, v) }

    /** Hide the status + navigation bars while browsing (immersive). */
    var immersive: Boolean
        get() = sp.getBoolean(KEY_IMMERSIVE, false)
        set(v) = sp.edit { putBoolean(KEY_IMMERSIVE, v) }

    /** Keep the screen awake while reading / debugging code. */
    var keepScreenOn: Boolean
        get() = sp.getBoolean(KEY_KEEP, false)
        set(v) = sp.edit { putBoolean(KEY_KEEP, v) }

    /** Accept self-signed / invalid TLS certificates (local dev servers only). */
    var allowInsecure: Boolean
        get() = sp.getBoolean(KEY_INSECURE, false)
        set(v) = sp.edit { putBoolean(KEY_INSECURE, v) }

    /** Start page for new tabs (a web URL, or [Constants.NEW_TAB_URL]). */
    var homeUrl: String
        get() = sp.getString(KEY_HOME, Constants.NEW_TAB_URL) ?: Constants.NEW_TAB_URL
        set(v) = sp.edit { putString(KEY_HOME, v) }

    /** Delay before the in-app bars auto-hide (ms). */
    var autoHideDelayMs: Long
        get() = sp.getLong(KEY_AUTOHIDE, 3500L)
        set(v) = sp.edit { putLong(KEY_AUTOHIDE, v) }

    // ---------------------------------------------------------------------------------------
    // App lock / onboarding
    // ---------------------------------------------------------------------------------------

    var lockEnabled: Boolean
        get() = sp.getBoolean(KEY_LOCK, false)
        set(v) = sp.edit { putBoolean(KEY_LOCK, v) }

    var permissionsAsked: Boolean
        get() = sp.getBoolean(KEY_PERMS_ASKED, false)
        set(v) = sp.edit { putBoolean(KEY_PERMS_ASKED, v) }

    var firstRunDone: Boolean
        get() = sp.getBoolean(KEY_FIRST_RUN, false)
        set(v) = sp.edit { putBoolean(KEY_FIRST_RUN, v) }

    /** Show a progress notification in the status bar while a page loads. */
    var loadingNotification: Boolean
        get() = sp.getBoolean(KEY_LOADING_NOTIF, true)
        set(v) = sp.edit { putBoolean(KEY_LOADING_NOTIF, v) }

    /** Version of the seeded web-dev library (see [DevTools.CATALOG_VERSION]). */
    var devToolsVersion: Int
        get() = sp.getInt(KEY_DEV_VERSION, 0)
        set(v) = sp.edit { putInt(KEY_DEV_VERSION, v) }

    /** Version of the seeded AI library (see [AiTools.CATALOG_VERSION]). */
    var aiToolsVersion: Int
        get() = sp.getInt(KEY_AI_VERSION, 0)
        set(v) = sp.edit { putInt(KEY_AI_VERSION, v) }

    /** True once the built-in AI bookmark library has been seeded. */
    var aiToolsSeeded: Boolean
        get() = sp.getBoolean(KEY_AI_SEEDED, false)
        set(v) = sp.edit { putBoolean(KEY_AI_SEEDED, v) }

    /** True once the built-in web-dev bookmark library has been seeded. */
    var devToolsSeeded: Boolean
        get() = sp.getBoolean(KEY_DEV_SEEDED, false)
        set(v) = sp.edit { putBoolean(KEY_DEV_SEEDED, v) }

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

    private const val KEY_DESKTOP = "desktop_mode"
    private const val KEY_UA = "ua_preset"
    private const val KEY_CUSTOM_UA = "custom_ua"
    private const val KEY_SEARCH = "search_engine"
    private const val KEY_JS = "javascript"
    private const val KEY_COOKIES = "cookies"
    private const val KEY_NO_IMAGES = "block_images"
    private const val KEY_ADBLOCK = "ad_block"
    private const val KEY_DARK = "force_dark"
    private const val KEY_ZOOM = "text_zoom"
    private const val KEY_SUGGEST = "suggestions"
    private const val KEY_RESTORE = "restore_session"
    private const val KEY_IMMERSIVE = "immersive"
    private const val KEY_KEEP = "keep_screen_on"
    private const val KEY_INSECURE = "allow_insecure"
    private const val KEY_HOME = "home_url"
    private const val KEY_AUTOHIDE = "auto_hide_delay"
    private const val KEY_LOCK = "lock_enabled"
    private const val KEY_PIN = "app_pin_hash"
    private const val KEY_PERMS_ASKED = "permissions_asked"
    private const val KEY_FIRST_RUN = "first_run_done"
    private const val KEY_DEV_SEEDED = "dev_tools_seeded"
    private const val KEY_AI_SEEDED = "ai_tools_seeded"
    private const val KEY_AI_VERSION = "ai_tools_version"
    private const val KEY_DEV_VERSION = "dev_tools_version"
    private const val KEY_LOADING_NOTIF = "loading_notification"
}
