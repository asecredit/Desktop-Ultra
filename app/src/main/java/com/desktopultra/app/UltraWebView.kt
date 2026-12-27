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
        desktop = desktopMode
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

    /** Applies desktop/mobile without reloading (used for per-site overrides). */
    fun applyDesktopFlag(desktopMode: Boolean) {
        desktop = desktopMode
        settings.userAgentString = resolveUserAgent(desktopMode)
        settings.useWideViewPort = desktopMode
        settings.loadWithOverviewMode = desktopMode
    }

    /** Switch desktop/mobile on the fly and reload with the new agent. */
    fun setDesktopMode(desktopMode: Boolean) {
        desktop = desktopMode
        settings.userAgentString = resolveUserAgent(desktopMode)
        settings.useWideViewPort = desktopMode
        settings.loadWithOverviewMode = desktopMode
        reload()
    }

    /**
     * UA resolution order: explicit custom UA → chosen preset (desktop) → mobile UA.
     */
    fun resolveUserAgent(desktopMode: Boolean): String {
        val custom = Prefs.customUa
        if (custom.isNotBlank()) return custom
        if (!desktopMode) return Constants.MOBILE_UA
        val preset = Constants.UA_PRESETS.getOrNull(Prefs.uaPreset)
        return preset?.second ?: Constants.DESKTOP_UA
    }
}
