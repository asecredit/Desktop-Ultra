package com.desktopultra.app

/**
 * Static configuration for Desktop Ultra.
 *
 * The user-agent strings are the heart of the "force desktop mode" feature.
 * WordPress decides whether to serve the cramped mobile wp-admin (and whether
 * wp_is_mobile() returns true) by sniffing the User-Agent for the words
 * "Android" and "Mobile". We therefore send a clean desktop Chrome UA that
 * contains neither, which makes wp-admin render the full desktop dashboard.
 */
object Constants {

    /** Internal pages. */
    const val NEW_TAB_URL = "desktopultra://newtab"
    const val BOOKMARKS_URL = "desktopultra://bookmarks"
    const val HISTORY_URL = "desktopultra://history"
    const val DOWNLOADS_URL = "desktopultra://downloads"
    const val SETTINGS_URL = "desktopultra://settings"
    const val WEBTOOLS_URL = "desktopultra://webtools"
    const val AI_TOOLS_URL = "desktopultra://aitools"
    const val AGENTLAB_URL = "desktopultra://agentlab"

    /** Desktop Chrome UA — no "Android" / "Mobile" tokens. */
    const val DESKTOP_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    /** Mobile Chrome UA — used only when the developer wants a responsive preview. */
    const val MOBILE_UA =
        "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

    /** User-agent presets offered in Settings. Index 0 is the default desktop Chrome. */
    val UA_PRESETS: List<Pair<String, String>> = listOf(
        "Desktop Chrome" to DESKTOP_UA,
        "Desktop Safari (macOS)" to
                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 " +
                "(KHTML, like Gecko) Version/17.0 Safari/605.1.15",
        "Desktop Edge" to
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 Edg/120.0.0.0",
        "Desktop Firefox" to
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:121.0) Gecko/20100101 Firefox/121.0",
        "Googlebot" to
                "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)",
        "Android Mobile" to MOBILE_UA,
        "iPad" to
                "Mozilla/5.0 (iPad; CPU OS 17_0 like Mac OS X) AppleWebKit/605.1.15 " +
                "(KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"
    )

    /** Search engines: "%s" is replaced by the URL-encoded query. */
    val SEARCH_ENGINES: List<Pair<String, String>> = listOf(
        "Google" to "https://www.google.com/search?q=%s",
        "DuckDuckGo" to "https://duckduckgo.com/?q=%s",
        "Bing" to "https://www.bing.com/search?q=%s",
        "Startpage" to "https://www.startpage.com/sp/search?query=%s",
        "Yandex" to "https://yandex.com/search/?text=%s"
    )

    /**
     * WordPress admin/editor shortcuts. These are appended to the *root* of the
     * site you are currently browsing, so the same drawer works for any client
     * site (example.com, client-wp.xyz, a local 10.0.2.2 dev server, ...).
     */
    val WP_SHORTCUTS: List<Pair<String, String>> = listOf(
        "Dashboard" to "/wp-admin/",
        "Login" to "/wp-login.php",
        "Plugins" to "/wp-admin/plugins.php",
        "Themes" to "/wp-admin/themes.php",
        "Theme Editor" to "/wp-admin/theme-editor.php",
        "Plugin Editor" to "/wp-admin/plugin-editor.php",
        "Media Library" to "/wp-admin/upload.php",
        "Pages" to "/wp-admin/edit.php?post_type=page",
        "Posts" to "/wp-admin/edit.php",
        "Comments" to "/wp-admin/edit-comments.php",
        "Customizer" to "/wp-admin/customize.php",
        "Users" to "/wp-admin/users.php",
        "Settings" to "/wp-admin/options-general.php",
        "Site Health" to "/wp-admin/site-health.php"
    )

    /**
     * Injected into every page so that console.log/info/warn/error and uncaught
     * errors are piped to the in-app Developer Console (via the AndroidConsole bridge).
     */
    const val CONSOLE_INJECT = """(function(){
  if (window.__duConsole) return;
  window.__duConsole = true;
  function send(args){
    try {
      var parts = [];
      for (var i=0;i<args.length;i++){
        var a = args[i];
        try { parts.push(typeof a === 'object' && a !== null ? JSON.stringify(a) : String(a)); }
        catch(e){ parts.push(String(a)); }
      }
      AndroidConsole.log(parts.join(' '));
    } catch(e){}
  }
  ['log','info','warn','error','debug'].forEach(function(level){
    var orig = console[level];
    console[level] = function(){ send(arguments); if(orig) try{orig.apply(console, arguments);}catch(e){} };
  });
  window.onerror = function(msg, src, line){ AndroidConsole.log('Uncaught: ' + msg + ' (' + src + ':' + line + ')'); return false; };
})();"""

    /** True for the built-in pages served by the app itself. */
    fun isInternal(url: String?): Boolean {
        if (url == null) return false
        return url.startsWith("desktopultra://")
    }

    /** True for a URL the WebView can load directly. */
    fun isWeb(url: String?): Boolean {
        if (url == null) return false
        return url.startsWith("http://") || url.startsWith("https://") || url.startsWith("file:")
    }
}
