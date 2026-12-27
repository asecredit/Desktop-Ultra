package com.desktopultra.app

/**
 * Static configuration for Desktop Ultra.
 *
 * The two user-agent strings are the heart of the "force desktop mode" feature.
 * WordPress decides whether to serve the cramped mobile wp-admin (and whether
 * wp_is_mobile() returns true) by sniffing the User-Agent for the words
 * "Android" and "Mobile". We therefore send a clean desktop Chrome UA that
 * contains neither, which makes wp-admin render the full desktop dashboard.
 */
object Constants {

    /** Desktop Chrome UA — no "Android" / "Mobile" tokens. */
    const val DESKTOP_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    /** Mobile Chrome UA — used only when the developer wants a responsive preview. */
    const val MOBILE_UA =
        "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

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
}
