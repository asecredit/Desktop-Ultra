package com.desktopultra.app

import android.net.Uri

/**
 * Single source of truth for turning whatever the user typed into a URL:
 * bare domains become https, internal `desktopultra://` pages stay as they are,
 * everything else becomes a search on the selected engine.
 */
object UrlResolver {

    fun engine(): Pair<String, String> =
        Constants.SEARCH_ENGINES.getOrElse(Prefs.searchEngine) { Constants.SEARCH_ENGINES[0] }

    fun search(query: String): String = engine().second.replace("%s", Uri.encode(query))

    /** True when the text clearly is an address, not a search phrase. */
    fun looksLikeAddress(text: String): Boolean {
        val lower = text.lowercase()
        if (lower.startsWith("http://") || lower.startsWith("https://") ||
            lower.startsWith("file:") || lower.startsWith("about:") ||
            lower.startsWith("data:")
        ) {
            return true
        }
        if (text.contains(" ")) return false
        return text.contains(".") ||
                lower == "localhost" ||
                lower.startsWith("localhost:") ||
                lower.startsWith("10.") ||
                lower.startsWith("127.") ||
                lower.startsWith("192.168.") ||
                text.contains("://")
    }

    fun resolve(input: String?): String {
        val text = (input ?: "").trim()
        if (text.isEmpty()) return Constants.NEW_TAB_URL
        if (Constants.isInternal(text)) return text
        val lower = text.lowercase()
        if (lower.startsWith("http://") || lower.startsWith("https://") ||
            lower.startsWith("file:") || lower.startsWith("about:")
        ) {
            return text
        }
        if (looksLikeAddress(text)) return if (text.contains("://")) text else "https://$text"
        return search(text)
    }
}
