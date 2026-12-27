package com.desktopultra.app

import android.webkit.JavascriptInterface
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Receives console.* output and uncaught errors from the loaded page (injected
 * by Constants.CONSOLE_INJECT) and stores them so the Developer Console can show them.
 * Exposed to JS as the `AndroidConsole` object.
 */
object ConsoleBridge {
    private val _logs = CopyOnWriteArrayList<String>()
    val logs: List<String> get() = ArrayList(_logs)

    @JavascriptInterface
    fun log(message: String) {
        _logs.add(message)
        while (_logs.size > 500) _logs.removeAt(0)
    }

    fun clear() = _logs.clear()
}
