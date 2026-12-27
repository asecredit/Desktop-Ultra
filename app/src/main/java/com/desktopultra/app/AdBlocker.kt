package com.desktopultra.app

import android.net.Uri
import java.util.concurrent.atomic.AtomicInteger

/**
 * Tiny, dependency-free ad / tracker blocker.
 *
 * A request is blocked when its host is (or is a sub-domain of) one of the known
 * advertising / analytics / tracker hosts below. Everything runs in memory, so
 * there is no network round-trip and no noticeable slowdown — the check is a
 * couple of string comparisons inside `shouldInterceptRequest`, which the WebView
 * already calls off the UI thread.
 */
object AdBlocker {

    private val blocked = AtomicInteger(0)

    /** Lower-cased host set; built lazily so declaration order can not bite. */
    private val hosts: Set<String> by lazy { SEED.map { it.lowercase() }.toHashSet() }

    /** Total number of requests blocked in this process. */
    fun blockedCount(): Int = blocked.get()

    fun resetCount() {
        blocked.set(0)
    }

    /** True when [url] should be silently dropped. */
    fun isBlocked(url: String?): Boolean {
        if (url == null || url.isEmpty()) return false
        if (!Prefs.adBlock) return false
        val host = try {
            Uri.parse(url).host?.lowercase()
        } catch (t: Throwable) {
            null
        } ?: return false

        if (host.isEmpty()) return false
        if (matches(host)) {
            blocked.incrementAndGet()
            return true
        }
        return false
    }

    private fun matches(host: String): Boolean {
        if (hosts.contains(host)) return true
        // Sub-domains: "ads.example-tracker.com" matches "example-tracker.com".
        var idx = host.indexOf('.')
        while (idx >= 0 && idx < host.length - 1) {
            val parent = host.substring(idx + 1)
            if (hosts.contains(parent)) return true
            idx = host.indexOf('.', idx + 1)
        }
        return false
    }

    /**
     * Conservative seed list: pure advertising, analytics and tracker hosts.
     * Nothing here is needed to render a page, so blocking can not break a site.
     */
    private val SEED = listOf(
        "doubleclick.net",
        "googleadservices.com",
        "googlesyndication.com",
        "googletagservices.com",
        "googletagmanager.com",
        "google-analytics.com",
        "analytics.google.com",
        "adservice.google.com",
        "ads.google.com",
        "partner.googleadservices.com",
        "2mdn.net",
        "adnxs.com",
        "adsrvr.org",
        "amazon-adsystem.com",
        "appnexus.com",
        "bidswitch.net",
        "casalemedia.com",
        "criteo.com",
        "criteo.net",
        "contextweb.com",
        "dotomi.com",
        "emxdgt.com",
        "exelator.com",
        "eyeota.net",
        "gemius.pl",
        "ibillboard.com",
        "improvedigital.com",
        "indexww.com",
        "innity.com",
        "lijit.com",
        "loopme.me",
        "media.net",
        "mediaplex.com",
        "moatads.com",
        "mookie1.com",
        "openx.net",
        "outbrain.com",
        "pubmatic.com",
        "quantserve.com",
        "quantcount.com",
        "rubiconproject.com",
        "sharethrough.com",
        "smaato.net",
        "smartadserver.com",
        "sovrn.com",
        "spotxchange.com",
        "taboola.com",
        "teads.tv",
        "tremorhub.com",
        "triplelift.com",
        "turn.com",
        "undertone.com",
        "yieldmo.com",
        "zemanta.com",
        "zedo.com",
        "adform.net",
        "adition.com",
        "adroll.com",
        "adsafeprotected.com",
        "adtech.de",
        "advertising.com",
        "agkn.com",
        "bluekai.com",
        "crwdcntrl.net",
        "demdex.net",
        "everesttech.net",
        "krxd.net",
        "mathtag.com",
        "ml314.com",
        "nexac.com",
        "omtrdc.net",
        "rlcdn.com",
        "scorecardresearch.com",
        "serving-sys.com",
        "simpli.fi",
        "tapad.com",
        "tidaltv.com",
        "tribalfusion.com",
        "hotjar.com",
        "mouseflow.com",
        "fullstory.com",
        "inspectlet.com",
        "smartlook.com",
        "clarity.ms",
        "mixpanel.com",
        "segment.io",
        "segment.com",
        "amplitude.com",
        "heap.io",
        "keen.io",
        "kissmetrics.com",
        "chartbeat.com",
        "parsely.com",
        "newrelic.com",
        "nr-data.net",
        "bugsnag.com",
        "sentry-cdn.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "propellerpops.com",
        "onclickads.net",
        "clickadu.com",
        "adcash.com",
        "hilltopads.net",
        "exoclick.com",
        "juicyads.com",
        "trafficjunky.net",
        "adsterra.com",
        "mgid.com",
        "revcontent.com",
        "zergnet.com"
    )
}
