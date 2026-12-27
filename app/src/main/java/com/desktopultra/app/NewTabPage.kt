package com.desktopultra.app

/**
 * The built-in "New Tab" page: an animated logo, a search box, speed dial of the
 * most visited sites, bookmarks, recent history and one-tap shortcuts to the
 * browser's own screens (including the web-dev tool library).
 *
 * It is a plain HTML string rendered inside the tab's WebView, so opening a new
 * tab is instant — no network, no extra Activity.
 */
object NewTabPage {

    fun build(
        openTabs: List<Pair<Int, String>> = emptyList(),
        activeId: Int = -1,
        logoDataUri: String = ""
    ): String {
        val engine = Constants.SEARCH_ENGINES.getOrElse(Prefs.searchEngine) {
            Constants.SEARCH_ENGINES[0]
        }
        val top = HistoryStore.topSites(8)
        val recent = HistoryStore.recent(6)
        val bookmarks = BookmarkStore.all().take(8)
        val blocked = AdBlocker.blockedCount()

        val sb = StringBuilder()
        sb.append("<!DOCTYPE html><html><head>")
        sb.append("<meta charset=\"utf-8\">")
        sb.append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
        sb.append("<title>New Tab</title><style>")
        sb.append(CSS)
        sb.append("</style></head><body>")

        // --- animated logo ---
        sb.append("<div class=\"kicker\">NO. 6 &middot; PRO MASTERMIND</div>")
        sb.append("<div class=\"mark\"><div class=\"halo\"></div>")
        if (logoDataUri.isNotEmpty()) {
            sb.append("<img class=\"markimg\" src=\"").append(logoDataUri).append("\" alt=\"\">")
        } else {
            sb.append("<div class=\"glyph\">DU</div>")
        }
        sb.append("</div>")
        sb.append("<div class=\"logo\">Desktop <span>Ultra</span></div>")

        // --- search ---
        sb.append("<form class=\"search\" onsubmit=\"return dq()\">")
        sb.append("<input id=\"q\" type=\"text\" autocomplete=\"off\" placeholder=\"Search ")
        sb.append(esc(engine.first))
        sb.append(" or type a URL\">")
        sb.append("<button type=\"submit\">&#9906;</button></form>")
        sb.append("<div class=\"hint\">").append(esc(engine.first))
        sb.append(" · ").append(if (Prefs.adBlock) "Ad-block ON" else "Ad-block OFF")
        if (blocked > 0) sb.append(" · ").append(blocked).append(" blocked")
        sb.append(" · ").append(Prefs.textZoom).append("% zoom</div>")

        // --- quick actions ---
        sb.append("<div class=\"row actions\">")
        sb.append(action("AI tools", Constants.AI_TOOLS_URL))
        sb.append(action("Agent Lab (MCP)", Constants.AGENTLAB_URL))
        sb.append(action("Web dev tools", Constants.WEBTOOLS_URL))
        sb.append(action("Bookmarks", Constants.BOOKMARKS_URL))
        sb.append(action("History", Constants.HISTORY_URL))
        sb.append(action("Downloads", Constants.DOWNLOADS_URL))
        sb.append(action("Settings", Constants.SETTINGS_URL))
        sb.append("</div>")

        // --- open tabs (switch straight from the new tab page) ---
        if (openTabs.isNotEmpty()) {
            sb.append("<div class=\"title\">Open tabs &middot; ").append(openTabs.size)
            sb.append("</div><div class=\"row grid\">")
            openTabs.forEachIndexed { i, entry ->
                val title = entry.second
                val safeTitle = esc(title.ifBlank { "New tab" })
                val current = entry.first == activeId
                val delay = i * 40
                sb.append("<div class=\"tab").append(if (current) " on" else "")
                sb.append("\" style=\"animation-delay:").append(delay).append("ms\" ")
                sb.append("onclick=\"switchTab(").append(entry.first).append(")\">")
                sb.append("<div class=\"badge\">").append(if (current) "\u2713" else "")
                sb.append("</div><div class=\"tname\">").append(safeTitle)
                sb.append("</div></div>")
            }
            sb.append("</div>")
        }

        // --- free AI video / free AI agent shortcuts ---
        sb.append("<div class=\"title\">Free AI video</div><div class=\"row grid\">")
        FREE_AI_VIDEO.forEachIndexed { i, entry ->
            sb.append(tile(entry.first, entry.second, i))
        }
        sb.append("</div>")

        sb.append("<div class=\"title\">Free AI agents</div><div class=\"row grid\">")
        FREE_AI_AGENTS.forEachIndexed { i, entry ->
            sb.append(tile(entry.first, entry.second, i))
        }
        sb.append("</div>")

        // --- GitHub repos worth starring ---
        sb.append("<div class=\"title\">GitHub repos</div><div class=\"row grid\">")
        GITHUB_REPOS.forEachIndexed { i, entry ->
            sb.append(tile(entry.first, entry.second, i))
        }
        sb.append("</div>")

        // --- speed dial ---
        if (top.isNotEmpty()) {
            sb.append("<div class=\"title\">Top sites</div><div class=\"row grid\">")
            top.forEachIndexed { i, entry -> sb.append(tile(entry.title, entry.url, i)) }
            sb.append("</div>")
        }

        // --- bookmarks ---
        if (bookmarks.isNotEmpty()) {
            sb.append("<div class=\"title\">Bookmarks · ").append(BookmarkStore.all().size)
            sb.append(" saved</div><div class=\"row grid\">")
            bookmarks.forEachIndexed { i, b -> sb.append(tile(b.title, b.url, i)) }
            sb.append("</div>")
        }

        // --- recent history ---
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

        sb.append("<div class=\"foot\">Desktop Ultra 3.0 &middot; Pro Mastermind &middot; SiDi Digital</div>")
        sb.append("<script>")
        sb.append("function dq(){var v=document.getElementById('q').value.trim();")
        sb.append("if(!v)return false;DU.query(v);return false;}")
        sb.append("function go(u){DU.open(u);}")
        sb.append("function switchTab(i){DU.switchTab(i);}")
        sb.append("</script></body></html>")
        return sb.toString()
    }

    private fun action(label: String, target: String): String =
        "<button class=\"action\" data-u=\"" + esc(target) + "\" " +
                "onclick=\"go(this.dataset.u)\">" + esc(label) + "</button>"

    private fun tile(title: String, url: String, index: Int): String {
        val host = HistoryStore.hostOf(url) ?: url
        val letter = host.take(1).uppercase()
        val delay = index * 45
        return "<div class=\"tile\" style=\"animation-delay:" + delay + "ms\" " +
                "data-u=\"" + esc(url) + "\" onclick=\"go(this.dataset.u)\">" +
                "<div class=\"badge\">" + esc(letter) + "</div>" +
                "<div class=\"tname\">" + esc(title.ifBlank { host }) + "</div>" +
                "<div class=\"thost\">" + esc(host) + "</div></div>"
    }

    /** Free AI video generators — every one of these has a real free tier. */
    private val FREE_AI_VIDEO = listOf(
        "Google Flow" to "https://labs.google/flow",
        "Dreamina" to "https://dreamina.capcut.com",
        "PixVerse" to "https://app.pixverse.ai",
        "Krea Video" to "https://www.krea.ai",
        "Kling AI" to "https://klingai.com",
        "Hailuo" to "https://hailuoai.video",
        "Pika" to "https://pika.art",
        "Runway" to "https://runwayml.com",
        "Wan 2.2" to "https://github.com/Wan-Video/Wan2.2",
        "LTX Studio" to "https://ltx.studio",
        "Vidu" to "https://www.vidu.com",
        "Clipchamp" to "https://clipchamp.com",
        "YouTube Create" to "https://www.youtube.com/create",
        "Google Vids" to "https://vids.google.com",
        "HeyGen" to "https://www.heygen.com",
        "Meta AI" to "https://www.meta.ai"
    )

    /** Repositories for learning, building and training. */
    private val GITHUB_REPOS = listOf(
        "freeCodeCamp" to "https://github.com/freeCodeCamp/freeCodeCamp",
        "Developer Roadmaps" to "https://github.com/kamranahmedse/developer-roadmap",
        "LLM course" to "https://github.com/mlabonne/llm-course",
        "LLMs from scratch" to "https://github.com/rasbt/LLMs-from-scratch",
        "Generative AI 4 all" to "https://github.com/microsoft/generative-ai-for-beginners",
        "nanoGPT" to "https://github.com/karpathy/nanoGPT",
        "MCP servers" to "https://github.com/modelcontextprotocol/servers",
        "Awesome MCP" to "https://github.com/punkpeye/awesome-mcp-servers",
        "System design" to "https://github.com/donnemartin/system-design-primer",
        "Create a repo" to "https://github.com/new",
        "Choose a license" to "https://choosealicense.com",
        "Actions starters" to "https://github.com/actions/starter-workflows"
    )

    /** Free AI agents / automation platforms. */
    private val FREE_AI_AGENTS = listOf(
        "Manus" to "https://manus.im",
        "Flowith" to "https://flowith.io",
        "AgentGPT" to "https://agentgpt.reworkd.ai",
        "GenSpark" to "https://www.genspark.ai",
        "Coze" to "https://www.coze.com",
        "Dify" to "https://dify.ai",
        "n8n" to "https://n8n.io",
        "Make" to "https://www.make.com",
        "Activepieces" to "https://www.activepieces.com",
        "Zapier Agents" to "https://zapier.com/agents",
        "CrewAI" to "https://www.crewai.com",
        "Langflow" to "https://www.langflow.org",
        "OpenHands" to "https://github.com/All-Hands-AI/OpenHands",
        "Deep Research" to "https://chatgpt.com",
        "Perplexity" to "https://www.perplexity.ai",
        "Botpress" to "https://botpress.com"
    )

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
body{margin:0;padding:26px 18px 92px;background:radial-gradient(120% 60% at 50% 0%,#141c2b 0%,#0d1117 55%);
 color:#e6edf3;font-family:-apple-system,Roboto,'Segoe UI',sans-serif}

/* --- animated logo --- */
.mark{width:96px;height:96px;margin:6px auto 14px;position:relative;display:flex;
 align-items:center;justify-content:center}
.halo{position:absolute;inset:0;border-radius:50%;
 background:conic-gradient(from 0deg,#4f8cff,#9b5cff,#38e1d0,#4f8cff);
 -webkit-mask:radial-gradient(farthest-side,transparent calc(100% - 3px),#000 0);
 mask:radial-gradient(farthest-side,transparent calc(100% - 3px),#000 0);
 animation:spin 7s linear infinite;opacity:.85}
.markimg{width:74px;height:74px;border-radius:20px;display:block;
 box-shadow:0 10px 30px rgba(79,140,255,.45);animation:beat 2.8s ease-in-out infinite}
.glyph{width:60px;height:60px;border-radius:18px;color:#fff;font-weight:800;font-size:21px;
 display:flex;align-items:center;justify-content:center;
 background:linear-gradient(145deg,#4f8cff,#9b5cff);
 box-shadow:0 8px 26px rgba(79,140,255,.45);animation:beat 2.8s ease-in-out infinite}
@keyframes spin{to{transform:rotate(360deg)}}
@keyframes beat{0%,100%{transform:scale(1)}50%{transform:scale(1.07)}}
@keyframes fadein{from{opacity:0;transform:translateY(10px)}to{opacity:1;transform:none}}

.kicker{max-width:640px;margin:4px auto 14px;text-align:center;color:#7f8ea6;font-size:10px;
 letter-spacing:3px;animation:fadein .8s ease both}
.logo{font-size:25px;font-weight:700;letter-spacing:.6px;text-align:center;margin:0 0 18px;
 animation:fadein .7s ease both}
.logo span{background:linear-gradient(90deg,#4f8cff,#9b5cff);-webkit-background-clip:text;
 background-clip:text;color:transparent}

.search{display:flex;max-width:600px;margin:0 auto;background:#161b22;border:1px solid #26303d;
 border-radius:999px;padding:6px 8px 6px 18px;align-items:center;animation:fadein .7s .1s ease both}
.search input{flex:1;background:transparent;border:0;outline:0;color:#e6edf3;font-size:15px;padding:10px 0}
.search button{background:linear-gradient(140deg,#4f8cff,#9b5cff);border:0;color:#fff;width:38px;
 height:38px;border-radius:999px;font-size:17px;cursor:pointer}
.hint{text-align:center;color:#8b949e;font-size:12px;margin:10px 0 22px}

.row{display:flex;gap:10px;max-width:640px;margin:0 auto 14px;flex-wrap:wrap;justify-content:center}
.action{flex:1 1 40%;min-width:120px;padding:12px 10px;border-radius:12px;border:1px solid #26303d;
 background:#161b22;color:#e6edf3;font-size:13px;cursor:pointer;
 transition:transform .15s ease,background .15s ease;animation:fadein .5s ease both}
.action:active{transform:scale(.97);background:#1f2733}

.title{max-width:640px;margin:22px auto 10px;color:#8b949e;font-size:12px;letter-spacing:1.4px;
 text-transform:uppercase}
.grid{justify-content:flex-start}
.tile{width:88px;padding:10px 6px;border-radius:14px;background:#161b22;border:1px solid #26303d;
 text-align:center;cursor:pointer;animation:fadein .55s ease both}
.tile:active{transform:scale(.96);background:#1f2733}
.badge{width:34px;height:34px;line-height:34px;margin:0 auto 8px;border-radius:12px;
 background:linear-gradient(140deg,#4f8cff,#9b5cff);color:#fff;font-weight:700;font-size:17px}
.tname{font-size:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.thost{font-size:10px;color:#8b949e;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}

.tab{width:88px;padding:10px 6px;border-radius:14px;background:#161b22;border:1px solid #26303d;
 text-align:center;cursor:pointer;animation:fadein .55s ease both}
.tab.on{border-color:#4f8cff;box-shadow:0 0 0 1px #4f8cff,0 8px 22px rgba(79,140,255,.35)}
.list{list-style:none;margin:0 auto;padding:0;max-width:640px;animation:fadein .7s .2s ease both}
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
    private val onQuery: (String) -> Unit,
    private val onSwitchTab: (Int) -> Unit = {}
) {
    @android.webkit.JavascriptInterface
    fun open(url: String?) {
        if (url.isNullOrBlank()) return
        if (Constants.isInternal(url) || Constants.isWeb(url)) onOpen(url)
    }

    @android.webkit.JavascriptInterface
    fun switchTab(id: Int) {
        onSwitchTab(id)
    }

    @android.webkit.JavascriptInterface
    fun query(text: String?) {
        if (text.isNullOrBlank()) return
        onQuery(text)
    }
}
