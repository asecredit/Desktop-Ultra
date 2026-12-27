package com.desktopultra.app

/**
 * Desktop-only browsing policy.
 *
 * The user asked for one rule: **no mobile web**. Every page is served as the
 * desktop site, phones never get `m.` layouts, and known mobile hosts are
 * upgraded to their desktop twin before the request leaves the app.
 *
 * Three layers:
 *  1. the user agent is always a desktop one (see [UltraWebView.resolveUserAgent]),
 *  2. the URL is rewritten here (`m.youtube.com` → `www.youtube.com` …),
 *  3. [VIEWPORT_JS] is injected after load so pages that only *look* mobile
 *     because of their viewport meta get the 1280 px desktop canvas.
 */
object DesktopOnly {

    /** Width the injected viewport forces on responsive sites. */
    const val DESKTOP_VIEWPORT_WIDTH = 1280

    /** Hosts whose desktop twin is not simply the host without the "m." prefix. */
    private val HOST_MAP = mapOf(
        "m.facebook.com" to "www.facebook.com",
        "m.youtube.com" to "www.youtube.com",
        "m.wikipedia.org" to "en.wikipedia.org",
        "m.twitter.com" to "x.com",
        "mobile.twitter.com" to "x.com",
        "m.reddit.com" to "www.reddit.com",
        "m.amazon.com" to "www.amazon.com",
        "m.amazon.in" to "www.amazon.in",
        "m.flipkart.com" to "www.flipkart.com",
        "m.daraz.com.bd" to "www.daraz.com.bd",
        "m.prothomalo.com" to "www.prothomalo.com",
        "m.banglanews24.com" to "www.banglanews24.com",
        "m.timesofindia.com" to "timesofindia.indiatimes.com",
        "m.gsmarena.com" to "www.gsmarena.com",
        "m.imdb.com" to "www.imdb.com",
        "m.yelp.com" to "www.yelp.com",
        "m.tripadvisor.com" to "www.tripadvisor.com",
        "m.booking.com" to "www.booking.com",
        "m.aliexpress.com" to "www.aliexpress.com",
        "m.pinterest.com" to "www.pinterest.com",
        "m.linkedin.com" to "www.linkedin.com",
        "mobile.de" to "www.mobile.de"
    )

    /** Hosts that start with these prefixes are mobile-only variants. */
    private val MOBILE_PREFIXES = listOf("m.", "mobile.", "mob.", "wap.", "touch.", "phone.", "3g.")

    /** Query flags some sites use to force the mobile theme. */
    private val MOBILE_PARAMS = listOf("m=1", "mobile=1", "amp_mobile=1", "mobile=true", "m=true")

    /**
     * Returns the desktop equivalent of [url], or [url] itself when it already
     * is a desktop address.
     */
    fun toDesktop(url: String): String {
        if (url.isBlank()) return url
        val lower = url.lowercase()
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return url

        var out = url
        try {
            val schemeEnd = out.indexOf("://") + 3
            if (schemeEnd >= 3) {
                val hostEnd = run {
                    val slash = out.indexOf('/', schemeEnd)
                    val query = out.indexOf('?', schemeEnd)
                    val hash = out.indexOf('#', schemeEnd)
                    listOf(slash, query, hash).filter { it > 0 }.minOrNull() ?: out.length
                }
                val host = out.substring(schemeEnd, hostEnd)
                val mapped = mapHost(host)
                if (mapped != null) {
                    out = out.substring(0, schemeEnd) + mapped + out.substring(hostEnd)
                }
            }
        } catch (t: Throwable) {
            return url
        }

        // Drop mobile-only query flags while keeping everything else intact.
        MOBILE_PARAMS.forEach { flag ->
            out = out.replace("?$flag&", "?")
                .replace("&$flag&", "&")
                .replace("&$flag", "")
                .replace("?$flag", "")
        }
        return out
    }

    /** True when [url] was a mobile address that got upgraded. */
    fun wasMobile(url: String): Boolean = toDesktop(url) != url

    private fun mapHost(host: String): String? {
        if (host.isEmpty()) return null
        val lower = host.lowercase()
        HOST_MAP[lower]?.let { return it }
        MOBILE_PREFIXES.forEach { prefix ->
            if (lower.startsWith(prefix) && lower.length > prefix.length + 4) {
                return host.substring(prefix.length)
            }
        }
        if (lower.endsWith(".mobi") && lower.length > 9) {
            return host.dropLast(5) + ".com"
        }
        return null
    }

    /** Forces the 1280 px desktop canvas on pages that ship a mobile viewport. */
    val VIEWPORT_JS: String = """
        (function(){try{
          var w=$DESKTOP_VIEWPORT_WIDTH;
          var m=document.querySelector('meta[name="viewport"]');
          if(m){m.setAttribute('content','width='+w);}
          else{var e=document.createElement('meta');
            e.setAttribute('name','viewport');e.setAttribute('content','width='+w);
            (document.head||document.documentElement).appendChild(e);}
        }catch(e){}})();
    """.trimIndent()
}
