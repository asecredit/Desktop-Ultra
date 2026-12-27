package com.desktopultra.app

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature

/**
 * WebView pre-configured for desktop-class browsing:
 *  - desktop / mobile / custom user-agent
 *  - wide viewport + overview mode so desktop layouts fit the phone
 *  - JavaScript, DOM storage, multiple windows (pop-ups, OAuth), zoom, text zoom
 *  - algorithmic dark mode for pages that do not support it
 *  - image blocking (data saver) and cookie policy
 */
class UltraWebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : WebView(context, attrs, defStyle) {

    var desktop = true
        private set

    var incognito = false

    @SuppressLint("SetJavaScriptEnabled")
    fun configure(desktopMode: Boolean) {
        // Locked: Desktop Ultra is a desktop-only browser (see DesktopOnly).
        desktop = true
        isVerticalScrollBarEnabled = true
        overScrollMode = View.OVER_SCROLL_NEVER
        setBackgroundColor(0xFF0D1117.toInt())
        applySettings()
    }

    /** Re-applies every user setting; call after the settings screen changes something. */
    @SuppressLint("SetJavaScriptEnabled")
    fun applySettings() {
        with(settings) {
            javaScriptEnabled = Prefs.javascript
            domStorageEnabled = true
            databaseEnabled = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
            loadWithOverviewMode = desktop
            useWideViewPort = desktop
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
            loadsImagesAutomatically = !Prefs.blockImages
            blockNetworkImage = Prefs.blockImages
            textZoom = Prefs.textZoom
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = false
            allowContentAccess = false
            userAgentString = resolveUserAgent(desktop)
        }

        try {
            CookieManager.getInstance().setAcceptCookie(Prefs.cookies)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, Prefs.cookies)
        } catch (t: Throwable) {
        }

        applyForceDark(Prefs.forceDark)
    }

    /** Algorithmic dark mode (AndroidX WebKit) with a platform fallback. */
    fun applyForceDark(enabled: Boolean) {
        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, enabled)
            }
        } catch (t: Throwable) {
        }
    }

    /** Desktop-only browser: the flag can not be flipped off. */
    fun applyDesktopFlag(desktopMode: Boolean) {
        desktop = true
        settings.userAgentString = resolveUserAgent(desktopMode)
        settings.useWideViewPort = desktopMode
        settings.loadWithOverviewMode = desktopMode
    }

    /** Re-applies the desktop agent and reloads (mobile mode no longer exists). */
    fun setDesktopMode(desktopMode: Boolean) {
        desktop = true
        settings.userAgentString = resolveUserAgent(desktopMode)
        settings.useWideViewPort = desktopMode
        settings.loadWithOverviewMode = desktopMode
        reload()
    }

    /**
     * UA resolution order: custom UA (if it is a desktop agent) → chosen preset
     * (if it is a desktop agent) → the built-in desktop Chrome UA.
     *
     * Mobile user agents are never returned: mobile sites are blocked by design.
     */
    fun resolveUserAgent(desktopMode: Boolean): String {
        val custom = Prefs.customUa
        if (custom.isNotBlank() && !looksMobile(custom)) return custom
        val preset = Constants.UA_PRESETS.getOrNull(Prefs.uaPreset)?.second
        if (preset != null && !looksMobile(preset)) return preset
        return Constants.DESKTOP_UA
    }

    private fun looksMobile(ua: String): Boolean {
        val lower = ua.lowercase()
        return lower.contains("mobile") || lower.contains("iphone") ||
                (lower.contains("android") && !lower.contains("windows"))
    }
}
