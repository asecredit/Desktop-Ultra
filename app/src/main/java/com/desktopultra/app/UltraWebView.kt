package com.desktopultra.app

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.webkit.WebSettings
import android.webkit.WebView

/**
 * WebView pre-configured for WordPress development:
 *  - Desktop or mobile user-agent (no "Android"/"Mobile" in desktop mode)
 *  - Wide viewport + overview mode so the desktop layout fits the phone
 *  - JavaScript, DOM storage, multiple windows (pop-ups / OAuth), zoom
 */
class UltraWebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : WebView(context, attrs, defStyle) {

    var desktop = true
        private set

    @SuppressLint("SetJavaScriptEnabled")
    fun configure(desktopMode: Boolean, javascript: Boolean) {
        desktop = desktopMode
        with(settings) {
            javaScriptEnabled = javascript
            domStorageEnabled = true
            databaseEnabled = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
            loadWithOverviewMode = desktopMode
            useWideViewPort = desktopMode
            builtInZoomControls = true
            displayZoomControls = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
            allowFileAccess = false
            allowContentAccess = false
            mediaPlaybackRequiresUserGesture = false
            userAgentString = if (desktopMode) Constants.DESKTOP_UA else Constants.MOBILE_UA
        }
    }

    /** Switch desktop/mobile on the fly and reload with the new agent. */
    fun setDesktopMode(desktopMode: Boolean) {
        desktop = desktopMode
        settings.userAgentString = if (desktopMode) Constants.DESKTOP_UA else Constants.MOBILE_UA
        settings.useWideViewPort = desktopMode
        settings.loadWithOverviewMode = desktopMode
        reload()
    }
}
