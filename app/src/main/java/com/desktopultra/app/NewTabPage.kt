package com.desktopultra.app

/**
 * The built-in "New Tab" page: search box, speed dial of the most visited sites,
 * recent history and one-tap shortcuts to the browser's own screens.
 *
 * It is a plain HTML string rendered inside the tab's WebView, so opening a new
 * tab is instant — no network, no extra Activity.
 */
object NewTabPage {

    fun build(): String {
        val engine = Constants.SEARCH_ENGINES.getOrElse(Prefs.searchEngine) {
            Constants.SEARCH_ENGINES[0]
        }
        val top = HistoryStore.topSites(8)
        val recent = HistoryStore.recent(6)
        val bookmarks = BookmarkStore.all().take(6)
        val blocked = AdBlocker.blockedCount()

        val sb = StringBuilder()
        sb.append("<!DOCTYPE html><html><head>")
        sb.append("<meta charset=\"utf-8\">")
        sb.append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
        sb.append("<title>New Tab</title><style>")
        sb.append(CSS)
        sb.append("</style></head><body>")

        // search
        sb.append("<div class=\"logo\">Desktop <span>Ultra</span></div>")
        sb.append("<form class=\"search\" onsubmit=\"return dq()\">")
        sb.append("<input id=\"q\" type=\"text\" autocomplete=\"off\" placeholder=\"Search ")
        sb.append(esc(engine.first))
        sb.append(" or type a URL\">")
        sb.append("<button type=\"submit\">&#9906;</button></form>")
        sb.append("<div class=\"hint\">").append(esc(engine.first))
        sb.append(" · ").append(if (Prefs.adBlock) "Ad-block ON" else "Ad-block OFF")
        if (blocked > 0) sb.append(" · ").append(blocked).append(" requests blocked")
        sb.append("</div>")

        // quick actions
        sb.append("<div class=\"row actions\">")
        sb.append(action("Bookmarks", Constants.BOOKMARKS_URL))
        sb.append(action("History", Constants.HISTORY_URL))
        sb.append(action("Downloads", Constants.DOWNLOADS_URL))
        sb.append(action("Settings", Constants.SETTINGS_URL))
        sb.append("</div>")

        // speed dial
        if (top.isNotEmpty()) {
            sb.append("<div class=\"title\">Top sites</div><div class=\"row grid\">")
            top.forEach { sb.append(tile(it.title, it.url, true)) }
            sb.append("</div>")
        }

        // bookmarks row
        if (bookmarks.isNotEmpty()) {
            sb.append("<div class=\"title\">Bookmarks</div><div class=\"row grid\">")
            bookmarks.forEach { sb.append(tile(it.title, it.url, false)) }
            sb.append("</div>")
        }

        // recent history
        if (recent.isNotEmpty()) {
            sb.append("<div class=\"title\">Recent</div><ul class=\"list\">")
            recent.forEach {
                sb.append("<li><a href=\"").append(esc(it.url)).append("\">")
                sb.append("<b>").append(esc(it.title.ifBlank { it.url })).append("</b>")
                sb.append("<i>").append(esc(HistoryStore.hostOf(it.url) ?: it.url)).append("</i>")
                sb.append("</a></li>")
            }
            sb.append("</ul>")
        }

        sb.append("<div class=\"foot\">Desktop Ultra · built by SiDi Digital</div>")
        sb.append("<script>")
        sb.append("function dq(){var v=document.getElementById('q').value.trim();")
        sb.append("if(!v)return false;DU.query(v);return false;}")
        sb.append("function go(u){DU.open(u);}")
        sb.append("</script></body></html>")
        return sb.toString()
    }

    private fun action(label: String, target: String): String =
        "<button class=\"action\" onclick=\"go('" + esc(target) + "')\">" + esc(label) + "</button>"

    private fun tile(title: String, url: String, big: Boolean): String {
        val host = HistoryStore.hostOf(url) ?: url
        val letter = host.take(1).uppercase()
        val cls = if (big) "tile" else "tile small"
        return "<div class=\"$cls\" onclick=\"go('" + esc(url) + "')\">" +
                "<div class=\"badge\">" + esc(letter) + "</div>" +
                "<div class=\"tname\">" + esc(title.ifBlank { host }) + "</div>" +
                "<div class=\"thost\">" + esc(host) + "</div></div>"
    }

    fun esc(s: String?): String {
        if (s == null) return ""
        return s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }

    private const val CSS = """
:root{color-scheme:dark}
*{box-sizing:border-box}
body{margin:0;padding:28px 18px 40px;background:#0d1117;color:#e6edf3;
 font-family:-apple-system,Roboto,'Segoe UI',sans-serif}
.logo{font-size:26px;font-weight:700;letter-spacing:.5px;text-align:center;margin:6px 0 18px}
.logo span{color:#4f8cff}
.search{display:flex;max-width:640px;margin:0 auto;background:#161b22;border:1px solid #26303d;
 border-radius:999px;padding:6px 8px 6px 18px;align-items:center}
.search input{flex:1;background:transparent;border:0;outline:0;color:#e6edf3;font-size:15px;padding:10px 0}
.search button{background:#4f8cff;border:0;color:#fff;width:38px;height:38px;border-radius:999px;
 font-size:17px;cursor:pointer}
.hint{text-align:center;color:#8b949e;font-size:12px;margin:10px 0 22px}
.row{display:flex;gap:10px;max-width:640px;margin:0 auto 14px;flex-wrap:wrap;justify-content:center}
.action{flex:1 1 40%;min-width:120px;padding:12px 10px;border-radius:12px;border:1px solid #26303d;
 background:#161b22;color:#e6edf3;font-size:13px;cursor:pointer}
.action:active{background:#1f2733}
.title{max-width:640px;margin:22px auto 10px;color:#8b949e;font-size:12px;letter-spacing:1.4px;
 text-transform:uppercase}
.grid{justify-content:flex-start}
.tile{width:96px;padding:12px 8px;border-radius:14px;background:#161b22;border:1px solid #26303d;
 text-align:center;cursor:pointer}
.tile.small{width:104px}
.tile:active{background:#1f2733}
.badge{width:38px;height:38px;line-height:38px;margin:0 auto 8px;border-radius:12px;
 background:linear-gradient(140deg,#4f8cff,#9b5cff);color:#fff;font-weight:700;font-size:17px}
.tname{font-size:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.thost{font-size:10px;color:#8b949e;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.list{list-style:none;margin:0 auto;padding:0;max-width:640px}
.list li{border-bottom:1px solid #1d2430}
.list a{display:block;padding:11px 4px;text-decoration:none;color:#e6edf3}
.list b{display:block;font-size:14px;font-weight:500;white-space:nowrap;overflow:hidden;
 text-overflow:ellipsis}
.list i{font-style:normal;font-size:11px;color:#8b949e}
.foot{text-align:center;color:#3d4759;font-size:11px;margin-top:28px}
"""
}

/**
 * JavaScript bridge for the new-tab page. Exposed to the page as `DU`.
 */
class NewTabBridge(
    private val onOpen: (String) -> Unit,
    private val onQuery: (String) -> Unit
) {
    @android.webkit.JavascriptInterface
    fun open(url: String?) {
        if (url.isNullOrBlank()) return
        if (Constants.isInternal(url) || Constants.isWeb(url)) onOpen(url)
    }

    @android.webkit.JavascriptInterface
    fun query(text: String?) {
        if (text.isNullOrBlank()) return
        onQuery(text)
    }
}
