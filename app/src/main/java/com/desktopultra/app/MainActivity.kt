package com.desktopultra.app

import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.Menu
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.desktopultra.app.databinding.ActivityMainBinding
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar

/**
 * Desktop Ultra — a WordPress-development browser for Android that:
 *   1. Forces a desktop user-agent (so wp-admin shows the FULL desktop dashboard,
 *      not the cramped mobile one, and wp_is_mobile() returns false).
 *   2. Runs in immersive full-screen, hiding the status + navigation bars.
 *   3. Provides WordPress admin shortcuts, tabs, bookmarks, source view and a
 *      lock screen — the tools a developer actually needs from a phone.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    /** One browser tab = one persistent WebView. */
    private data class Tab(
        val id: Int,
        val webView: UltraWebView,
        var title: String,
        var url: String
    )

    private val tabs = mutableListOf<Tab>()
    private var activeId = -1
    private var idCounter = 0
    private var uiVisible = true
    private val bookmarkUrls = mutableMapOf<Int, String>()
    private val BOOKMARK_BASE = 10000

    /** Pending callback for the file-chooser (media / image uploads). */
    private var uploadCallback: ValueCallback<Array<Uri>>? = null
    private val REQ_FILE = 9001

    private var pendingDownload: PendingDownload? = null
    private data class PendingDownload(
        val url: String, val ua: String, val cd: String, val mt: String
    )

    private val hideRunnable = Runnable { setUiVisible(false) }

    // -----------------------------------------------------------------------------------------
    // Lifecycle
    // -----------------------------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupDrawer()
        setupTouchToToggle()

        if (tabs.isEmpty()) newTab(Prefs.homeUrl)
        applyScreenOn()
        setUiVisible(true)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && Prefs.immersive && !uiVisible) hideSystemUI()
    }

    override fun onDestroy() {
        tabs.forEach { it.webView.destroy() }
        super.onDestroy()
    }

    // -----------------------------------------------------------------------------------------
    // Toolbar / address bar
    // -----------------------------------------------------------------------------------------
    private fun setupToolbar() {
        binding.btnBack.setOnClickListener { activeWebView()?.goBack() }
        binding.btnForward.setOnClickListener { activeWebView()?.goForward() }
        binding.btnReload.setOnClickListener { activeWebView()?.reload() }
        binding.btnMenu.setOnClickListener { binding.drawer.openDrawer(GravityCompat.START) }
        binding.btnBookmark.setOnClickListener { addCurrentBookmark() }
        binding.btnShare.setOnClickListener { shareCurrent() }

        binding.urlEdit.setOnEditorActionListener { _, _, _ ->
            val text = binding.urlEdit.text.toString().trim()
            if (text.isNotEmpty()) activeWebView()?.loadUrl(normalizeUrl(text))
            true
        }
    }

    private fun normalizeUrl(input: String): String {
        return if (input.contains("://")) input else "https://$input"
    }

    // -----------------------------------------------------------------------------------------
    // Navigation drawer
    // -----------------------------------------------------------------------------------------
    private fun setupDrawer() {
        binding.navView.setNavigationItemSelectedListener { item ->
            handleNavItem(item.itemId)
            if (item.itemId < BOOKMARK_BASE) binding.drawer.closeDrawers()
            true
        }
        binding.drawer.addDrawerListener(object : androidx.drawerlayout.widget.DrawerLayout.DrawerListener {
            override fun onDrawerOpened(drawerView: View) = rebuildBookmarks()
            override fun onDrawerClosed(drawerView: View) {}
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {}
            override fun onDrawerStateChanged(newState: Int) {}
        })
    }

    private fun handleNavItem(id: Int) {
        when (id) {
            R.id.nav_dashboard -> wp("/wp-admin/")
            R.id.nav_login -> wp("/wp-login.php")
            R.id.nav_plugins -> wp("/wp-admin/plugins.php")
            R.id.nav_themes -> wp("/wp-admin/themes.php")
            R.id.nav_theme_editor -> wp("/wp-admin/theme-editor.php")
            R.id.nav_plugin_editor -> wp("/wp-admin/plugin-editor.php")
            R.id.nav_media -> wp("/wp-admin/upload.php")
            R.id.nav_pages -> wp("/wp-admin/edit.php?post_type=page")
            R.id.nav_posts -> wp("/wp-admin/edit.php")
            R.id.nav_comments -> wp("/wp-admin/edit-comments.php")
            R.id.nav_customizer -> wp("/wp-admin/customize.php")
            R.id.nav_users -> wp("/wp-admin/users.php")
            R.id.nav_options -> wp("/wp-admin/options-general.php")
            R.id.nav_site_health -> wp("/wp-admin/site-health.php")

            R.id.nav_new_tab -> newTab(Prefs.homeUrl)
            R.id.nav_toggle_desktop -> toggleDesktop()
            R.id.nav_clear_cache -> clearCache()
            R.id.nav_clear_data -> confirmClearData()
            R.id.nav_view_source -> viewSource()
            R.id.nav_home -> activeWebView()?.loadUrl(Prefs.homeUrl)
            R.id.nav_dev_console -> devConsole()
            R.id.nav_local_dev -> detectLocalWp()
            R.id.nav_rest -> startActivity(android.content.Intent(this, RestActivity::class.java))
            R.id.nav_find -> findInPage()
            R.id.nav_ssl -> {
                Prefs.allowInsecure = !Prefs.allowInsecure
                activeWebView()?.reload()
                toast(
                    if (Prefs.allowInsecure) "Insecure TLS allowed (dev only)"
                    else "Insecure TLS blocked"
                )
            }
            R.id.nav_keep -> {
                Prefs.keepScreenOn = !Prefs.keepScreenOn
                applyScreenOn()
                toast(if (Prefs.keepScreenOn) "Screen stays on" else "Screen timeout enabled")
            }

            R.id.nav_lock -> lockFlow()
            R.id.nav_set_home -> {
                val u = activeWebView()?.url
                if (!u.isNullOrBlank()) {
                    Prefs.homeUrl = u
                    toast(getString(R.string.set_home))
                }
            }
            R.id.nav_about -> aboutDialog()
            else -> {
                if (id >= BOOKMARK_BASE) {
                    bookmarkUrls[id]?.let { newTab(it) }
                }
            }
        }
    }

    /** Open a WordPress admin path on the site you are currently browsing. */
    private fun wp(path: String) {
        val base = activeWebView()?.url?.takeIf { it.isNotBlank() } ?: Prefs.homeUrl
        val uri = Uri.parse(base)
        val root = "${uri.scheme ?: "https"}://${uri.host ?: "wordpress.org"}"
        newTab(root + path)
    }

    // -----------------------------------------------------------------------------------------
    // Bookmarks
    // -----------------------------------------------------------------------------------------
    private fun addCurrentBookmark() {
        val wv = activeWebView() ?: return
        val url = wv.url ?: return
        val title = wv.title?.takeIf { it.isNotBlank() } ?: url
        BookmarkStore.add(Bookmark(title, url))
        toast(getString(R.string.bookmark_added))
    }

    private fun rebuildBookmarks() {
        val menu = binding.navView.menu
        // remove previous bookmark items
        val toRemove = (0 until menu.size())
            .map { menu.getItem(it) }
            .filter { it.itemId >= BOOKMARK_BASE }
        toRemove.forEach { menu.removeItem(it.itemId) }
        bookmarkUrls.clear()

        val bookmarks = BookmarkStore.all()
        var id = BOOKMARK_BASE
        for (b in bookmarks) {
            menu.add(R.id.group_bookmarks, id, Menu.CATEGORY_SECONDARY, b.title).apply {
                setIcon(android.R.drawable.ic_menu_star)
            }
            bookmarkUrls[id] = b.url
            id++
        }
    }

    // -----------------------------------------------------------------------------------------
    // Tabs
    // -----------------------------------------------------------------------------------------
    @SuppressLint("SetJavaScriptEnabled")
    private fun newTab(url: String, activate: Boolean = true): Tab {
        val wv = UltraWebView(this)
        wv.configure(Prefs.desktopMode, Prefs.javascript)
        wv.webViewClient = DUClient()
        wv.webChromeClient = DUChrome()
        wv.setDownloadListener(downloadListener)
        wv.addJavascriptInterface(ConsoleBridge, "AndroidConsole")
        wv.layoutParams = android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT
        )
        binding.webviewContainer.addView(wv)
        wv.visibility = View.GONE

        val tab = Tab(idCounter++, wv, "New Tab", url)
        tabs.add(tab)
        if (url.isNotBlank()) wv.loadUrl(url)
        if (activate) switchTab(tab.id)
        updateTabStrip()
        return tab
    }

    private fun switchTab(id: Int) {
        tabs.forEach { it.webView.visibility = if (it.id == id) View.VISIBLE else View.GONE }
        activeId = id
        val t = activeTab()
        binding.urlEdit.setText(t?.url ?: "")
        updateTabStrip()
        scheduleHide()
    }

    private fun closeTab(id: Int) {
        val idx = tabs.indexOfFirst { it.id == id }
        if (idx < 0) return
        val t = tabs[idx]
        t.webView.destroy()
        binding.webviewContainer.removeView(t.webView)
        tabs.removeAt(idx)

        if (tabs.isEmpty()) {
            newTab(Prefs.homeUrl)
            return
        }
        if (id == activeId) {
            val newIdx = (idx - 1).coerceAtLeast(0)
            switchTab(tabs[newIdx].id)
        } else {
            updateTabStrip()
        }
    }

    private fun updateTabStrip() {
        binding.tabsContainer.removeAllViews()
        for (tab in tabs) {
            val chip = Chip(this).apply {
                text = (tab.title.ifBlank { "Tab" }).let {
                    if (it.length > 18) it.take(18) + "…" else it
                }
                isCheckable = true
                isChecked = tab.id == activeId
                setOnClickListener { switchTab(tab.id) }
                setOnLongClickListener { closeTab(tab.id); true }
            }
            binding.tabsContainer.addView(chip)
        }
        val add = Chip(this).apply {
            text = "+"
            setOnClickListener { newTab(Prefs.homeUrl) }
        }
        binding.tabsContainer.addView(add)
    }

    private fun activeTab(): Tab? = tabs.find { it.id == activeId }
    private fun activeWebView(): UltraWebView? = activeTab()?.webView

    // -----------------------------------------------------------------------------------------
    // Desktop / mobile toggle + cache controls
    // -----------------------------------------------------------------------------------------
    private fun toggleDesktop() {
        Prefs.desktopMode = !Prefs.desktopMode
        activeWebView()?.setDesktopMode(Prefs.desktopMode)
        toast(
            if (Prefs.desktopMode) getString(R.string.desktop_on)
            else getString(R.string.desktop_off)
        )
    }

    private fun clearCache() {
        activeWebView()?.clearCache(true)
        toast(getString(R.string.cache_cleared))
    }

    private fun confirmClearData() {
        AlertDialog.Builder(this)
            .setTitle(R.string.nav_clear_data)
            .setMessage(R.string.confirm_clear_data)
            .setPositiveButton(R.string.yes) { _, _ ->
                activeWebView()?.apply {
                    clearCache(true)
                    clearFormData()
                    clearHistory()
                }
                CookieManager.getInstance().removeAll()
                CookieManager.getInstance().flush()
                activeWebView()?.reload()
                toast(getString(R.string.cache_cleared))
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun viewSource() {
        val wv = activeWebView() ?: return
        wv.evaluateJavascript(
            "(function(){return document.documentElement.outerHTML;})()"
        ) { html ->
            val intent = android.content.Intent(this, SourceActivity::class.java).apply {
                putExtra("source", html ?: "")
                putExtra("url", wv.url)
            }
            startActivity(intent)
        }
    }

    private fun shareCurrent() {
        val url = activeWebView()?.url ?: return
        val intent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, url)
        }
        startActivity(android.content.Intent.createChooser(intent, "Share link"))
    }

    // -----------------------------------------------------------------------------------------
    // App lock
    // -----------------------------------------------------------------------------------------
    private fun lockFlow() {
        val input = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(android.text.InputFilter.LengthFilter(12))
            hint = getString(R.string.set_pin)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.lock_enabled)
            .setMessage(R.string.set_pin)
            .setView(input)
            .setPositiveButton(R.string.yes) { _, _ ->
                val pin = input.text.toString()
                if (pin.length >= 4) {
                    Prefs.pin = pin
                    Prefs.lockEnabled = true
                    toast(getString(R.string.lock_enabled))
                } else {
                    toast("PIN must be at least 4 digits")
                }
            }
            .setNegativeButton(R.string.no) { _, _ ->
                Prefs.lockEnabled = false
                toast(getString(R.string.lock_disabled))
            }
            .show()
    }

    // -----------------------------------------------------------------------------------------
    // Immersive UI (hide status + navigation bars)
    // -----------------------------------------------------------------------------------------
    private fun setupTouchToToggle() {
        binding.webviewContainer.setOnTouchListener { _, _ ->
            if (!uiVisible) setUiVisible(true) else scheduleHide()
            false
        }
    }

    private fun setUiVisible(visible: Boolean) {
        uiVisible = visible
        binding.topBar.visibility = if (visible) View.VISIBLE else View.GONE
        binding.tabStrip.visibility = if (visible) View.VISIBLE else View.GONE
        if (Prefs.immersive) {
            if (visible) showSystemUI() else hideSystemUI()
        }
        if (visible) scheduleHide()
    }

    private fun scheduleHide() {
        handler.removeCallbacks(hideRunnable)
        if (Prefs.immersive) handler.postDelayed(hideRunnable, Prefs.autoHideDelayMs)
    }

    private fun hideSystemUI() {
        val c = WindowInsetsControllerCompat(window, window.decorView)
        c.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
        c.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun showSystemUI() {
        WindowInsetsControllerCompat(window, window.decorView)
            .show(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
    }

    // -----------------------------------------------------------------------------------------
    // WebView clients
    // -----------------------------------------------------------------------------------------
    private inner class DUClient : WebViewClient() {
        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            if (view == activeWebView()) binding.urlEdit.setText(url)
            binding.progressBar.visibility = View.VISIBLE
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            view?.evaluateJavascript(Constants.CONSOLE_INJECT, null)
            binding.progressBar.visibility = View.GONE
            val tab = tabs.find { it.webView == view }
            tab?.title = view?.title ?: ""
            tab?.url = url ?: ""
            if (view == activeWebView()) binding.urlEdit.setText(url)
            updateTabStrip()
        }

        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean {
            // Load everything inside our WebView (no external browser jumps).
            return false
        }

        override fun onReceivedSslError(
            view: WebView?,
            handler: android.webkit.SslErrorHandler?,
            error: android.net.http.SslError?
        ) {
            // Default WebView cancels on any SSL error. For local/dev servers with
            // self-signed certs we let the user opt in to proceed (off by default).
            if (Prefs.allowInsecure) handler?.proceed() else handler?.cancel()
        }
    }

    private inner class DUChrome : WebChromeClient() {
        override fun onCreateWindow(
            view: WebView?,
            isDialog: Boolean,
            isUserGesture: Boolean,
            resultMsg: android.os.Message?
        ): Boolean {
            val newTab = newTab("", activate = true)
            val transport = resultMsg?.obj as? WebView.WebViewTransport
            transport?.webView = newTab.webView
            resultMsg?.sendToTarget()
            return true
        }

        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            if (view == activeWebView()) {
                binding.progressBar.progress = newProgress
                if (newProgress >= 100) binding.progressBar.visibility = View.GONE
            }
        }

        override fun onReceivedTitle(view: WebView?, title: String?) {
            tabs.find { it.webView == view }?.let { it.title = title ?: "" }
        }

        // Make <input type="file"> work: open the system picker and return the URI.
        // Without this, WordPress media uploads / image inserts do nothing on Android.
        override fun onShowFileChooser(
            view: WebView?,
            filePathCallback: ValueCallback<Array<Uri>>,
            fileChooserParams: WebChromeClient.FileChooserParams?
        ): Boolean {
            uploadCallback?.onReceiveValue(null)
            uploadCallback = filePathCallback
            val intent = fileChooserParams?.createIntent()
            if (intent == null) {
                uploadCallback = null
                return false
            }
            return try {
                startActivityForResult(intent, REQ_FILE)
                true
            } catch (e: Exception) {
                uploadCallback = null
                false
            }
        }
    }

    private val downloadListener = DownloadListener { url, ua, cd, mt, _ ->
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            pendingDownload = PendingDownload(url, ua, cd, mt)
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
        } else {
            DownloadHelper.enqueue(url, ua, cd, mt)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.firstOrNull() ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            pendingDownload?.let { DownloadHelper.enqueue(it.url, it.ua, it.cd, it.mt) }
            pendingDownload = null
        }
    }

    // -----------------------------------------------------------------------------------------
    // Back navigation
    // -----------------------------------------------------------------------------------------
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (binding.drawer.isDrawerOpen(GravityCompat.START)) {
            binding.drawer.closeDrawers()
            return
        }
        val wv = activeWebView()
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
            return
        }
        if (tabs.size > 1) {
            closeTab(activeId)
            return
        }
        super.onBackPressed()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            onBackPressed()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    // -----------------------------------------------------------------------------------------
    // About / Help
    // -----------------------------------------------------------------------------------------
    private fun aboutDialog() {
        val msg = """
🌟 DESKTOP ULTRA — WordPress development browser for Android

PROBLEMS developers hit when building WordPress from a phone (researched):
1. wp-admin shows the cramped MOBILE dashboard; sub-menus overlap on small screens (WP Trac #32747). Cause: WordPress sniffs the UA for "Android"/"Mobile" via wp_is_mobile().
2. The official WordPress app can't run page builders (Elementor/Divi), plugin/theme settings, custom post types or custom fields — it relies on XML-RPC which many hosts disable.
3. Sites CACHE the mobile decision in a cookie, so even after you switch UA the site stays mobile.
4. No full-screen: the status bar + navigation bar eat precious screen space.
5. Hard to work across several admin screens at once.
6. No quick way to jump to /wp-admin, plugin editor, media, customizer, etc.
7. No source view / inspect to debug a broken theme or block.
8. A lost phone = a logged-in site.

HOW DESKTOP ULTRA SOLVES EACH:
• Force Desktop mode — sends a clean desktop Chrome UA (no "Android"/"Mobile"), so wp-admin renders the FULL desktop dashboard and wp_is_mobile() is false.
• Immersive full-screen — status + navigation bars auto-hide while browsing (tap to bring them back).
• "Reset Site" — clears cache + cookies + local storage to break a site stuck in mobile mode.
• Real browser wp-admin — page builders, plugin/theme editors and every admin screen work.
• Tabs + Bookmarks — manage many client sites / admin screens.
• WordPress shortcuts — one tap to Dashboard, Login, Plugins, Themes, Editors, Media, Customizer, Site Health...
• View Page Source — debug HTML/blocks from the phone.
• App Lock — biometric / PIN gating so a lost phone can't open your sites.
• Desktop/Mobile toggle — preview the responsive front-end when you need to.

Long-press a tab chip to close it. Tap the screen to show/hide the controls.
""".trimIndent()

        val view = layoutInflater.inflate(R.layout.about_dialog, null)
        view.findViewById<TextView>(R.id.about_text).text = msg
        AlertDialog.Builder(this)
            .setTitle(R.string.about_title)
            .setView(view)
            .setPositiveButton(R.string.visit_site) { _, _ ->
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://sidi.digital")))
            }
            .setNegativeButton(android.R.string.ok, null)
            .show()
    }

    private fun toast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }

    private fun applyScreenOn() {
        if (Prefs.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun findInPage() {
        val input = EditText(this).apply { hint = "Search on page" }
        AlertDialog.Builder(this)
            .setTitle("Find in page")
            .setView(input)
            .setPositiveButton("Find") { _, _ ->
                val q = input.text.toString()
                if (q.isNotBlank()) activeWebView()?.showFindDialog(q, true)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        if (requestCode == REQ_FILE) {
            val results = if (resultCode == RESULT_OK && data != null) {
                val uri = data.data
                if (uri != null) arrayOf(uri) else null
            } else null
            uploadCallback?.onReceiveValue(results)
            uploadCallback = null
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    // -----------------------------------------------------------------------------------------
    // Developer Console (captures console.* + runs JS)
    // -----------------------------------------------------------------------------------------
    private fun devConsole() {
        val view = layoutInflater.inflate(R.layout.dialog_dev_console, null)
        val logView = view.findViewById<TextView>(R.id.dev_logs)
        val input = view.findViewById<EditText>(R.id.dev_input)
        val refresh = { logView.text = ConsoleBridge.logs.joinToString("\n") }
        refresh()

        val ticker = object : Runnable {
            override fun run() {
                refresh()
                handler.postDelayed(this, 1000)
            }
        }
        handler.postDelayed(ticker, 1000)

        AlertDialog.Builder(this)
            .setTitle("Developer Console")
            .setView(view)
            .setPositiveButton("Run JS") { _, _ ->
                val code = input.text.toString().trim()
                if (code.isNotEmpty()) {
                    activeWebView()?.evaluateJavascript(code) { r ->
                        ConsoleBridge.log("→ " + (r ?: "null"))
                    }
                }
            }
            .setNeutralButton("Clear") { _, _ -> ConsoleBridge.clear(); refresh() }
            .setNegativeButton(android.R.string.cancel) { _, _ -> handler.removeCallbacks(ticker) }
            .show()
    }

    // -----------------------------------------------------------------------------------------
    // Local WP server auto-detect (emulator loopback 10.0.2.2 / localhost)
    // -----------------------------------------------------------------------------------------
    private fun detectLocalWp() {
        val candidates = listOf("http://10.0.2.2", "http://localhost", "http://127.0.0.1")
        Thread {
            var found: String? = null
            for (c in candidates) {
                try {
                    val conn = URL("$c/wp-json/").openConnection() as HttpURLConnection
                    conn.requestMethod = "HEAD"
                    conn.connectTimeout = 800
                    conn.readTimeout = 800
                    val code = conn.responseCode
                    conn.disconnect()
                    if (code in 200..399) {
                        found = c
                        break
                    }
                } catch (_: Exception) {
                }
            }
            val result = found
            runOnUiThread {
                if (result != null) {
                    newTab("$result/wp-admin/")
                } else {
                    newTab("http://10.0.2.2/wp-admin/")
                    toast("No local server auto-detected — opened 10.0.2.2 (emulator)")
                }
            }
        }.start()
    }
}
