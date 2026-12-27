package com.desktopultra.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.provider.MediaStore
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
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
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

    /** Set when the user picks "Camera" in the upload chooser. */
    private var cameraUri: Uri? = null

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

        // wp-admin + plugin/theme screens load admin-ajax and iframes in a frame;
        // third-party cookies must be accepted or those panels silently fail.
        CookieManager.getInstance().setAcceptCookie(true)

        if (tabs.isEmpty()) newTab(Prefs.homeUrl)
        applyScreenOn()
        setUiVisible(true)

        if (!Prefs.permissionsAsked) {
            Prefs.permissionsAsked = true
            permissionsDialog()
        }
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
            R.id.nav_permissions -> permissionsDialog()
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
                setIcon(android.R.drawable.btn_star)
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
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)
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
            .setTitle(R.string.reset_site_title)
            .setMessage(R.string.confirm_clear_data)
            .setPositiveButton(R.string.yes) { _, _ ->
                activeWebView()?.apply {
                    clearCache(true)
                    clearFormData()
                    clearHistory()
                }
                CookieManager.getInstance().removeAllCookies(null)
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
        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, url)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_link)))
    }

    /** Opens non-web schemes (mailto:, tel:, intent:, market:) with the system. */
    private fun openExternally(uri: Uri): Boolean {
        return try {
            val raw = uri.toString()
            val intent = if (raw.startsWith("intent:")) {
                Intent.parseUri(raw, Intent.URI_INTENT_SCHEME)
            } else {
                Intent(Intent.ACTION_VIEW, uri)
            }
            startActivity(intent)
            true
        } catch (t: Throwable) {
            toast(getString(R.string.no_app_for_link))
            true
        }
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
                    Prefs.setPin(pin)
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
            val uri = request?.url ?: return false
            val scheme = (uri.scheme ?: "").lowercase()
            // Browsing stays inside our WebView — no jumps to external browsers.
            if (scheme == "http" || scheme == "https" || scheme == "about" ||
                scheme == "javascript" || scheme == "data" || scheme == "file"
            ) {
                return false
            }
            // mailto: / tel: / whatsapp: / intent: / market: … hand over to the OS.
            return openExternally(uri)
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
            val created = newTab("", activate = true)
            val transport = resultMsg?.obj as? WebView.WebViewTransport
            transport?.webView = created.webView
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

        // Make <input type="file"> work: open the system picker (gallery, files) plus
        // the camera, and return the URI. Without this, WordPress media uploads,
        // image inserts and plugin file pickers do nothing on Android.
        override fun onShowFileChooser(
            view: WebView?,
            filePathCallback: ValueCallback<Array<Uri>>,
            fileChooserParams: WebChromeClient.FileChooserParams?
        ): Boolean {
            uploadCallback?.onReceiveValue(null)
            uploadCallback = filePathCallback
            cameraUri = null

            val accept = fileChooserParams?.acceptTypes?.joinToString(",") ?: "*/*"

            val contentIntent = try {
                fileChooserParams?.createIntent()
            } catch (t: Throwable) {
                null
            } ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }

            val extraIntents = mutableListOf<Intent>()
            if (accept.contains("image", ignoreCase = true) || accept.contains("*/*")) {
                try {
                    val dir = File(cacheDir, "captures")
                    if (!dir.exists()) dir.mkdirs()
                    val photo = File(dir, "capture_" + System.currentTimeMillis() + ".jpg")
                    val uri = FileProvider.getUriForFile(
                        this@MainActivity,
                        packageName + ".fileprovider",
                        photo
                    )
                    cameraUri = uri
                    val cam = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                        putExtra(MediaStore.EXTRA_OUTPUT, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                    }
                    extraIntents.add(cam)
                } catch (t: Throwable) {
                    cameraUri = null
                }
            }

            val chooser = Intent.createChooser(contentIntent, getString(R.string.choose_file))
            if (extraIntents.isNotEmpty()) {
                chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, extraIntents.toTypedArray())
            }
            chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

            return try {
                startActivityForResult(chooser, REQ_FILE)
                true
            } catch (e: Exception) {
                uploadCallback = null
                cameraUri = null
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
        val wv = activeWebView() ?: return
        val input = EditText(this).apply { hint = getString(R.string.find_hint) }
        AlertDialog.Builder(this)
            .setTitle(R.string.find_in_page)
            .setView(input)
            .setPositiveButton(R.string.find) { _, _ ->
                val q = input.text.toString()
                if (q.isNotBlank()) {
                    wv.setFindListener { _, matches, _ ->
                        if (matches <= 0) {
                            toast(getString(R.string.no_matches))
                        } else {
                            toast(getString(R.string.matches_found, matches))
                        }
                    }
                    wv.findAllAsync(q)
                }
            }
            .setNeutralButton(R.string.find_clear) { _, _ -> wv.clearMatches() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQ_FILE) {
            var results: Array<Uri>? = null
            if (resultCode == RESULT_OK) {
                val clip = data?.clipData
                if (clip != null && clip.itemCount > 0) {
                    results = Array(clip.itemCount) { clip.getItemAt(it).uri }
                } else if (data?.data != null) {
                    results = arrayOf(data.data!!)
                } else if (cameraUri != null) {
                    results = arrayOf(cameraUri!!)
                }
            }
            uploadCallback?.onReceiveValue(results)
            uploadCallback = null
            cameraUri = null
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    // -----------------------------------------------------------------------------------------
    // Permissions — asked once on first launch, repeatable from the drawer
    // -----------------------------------------------------------------------------------------
    private fun permissionsDialog() {
        val missing = PermissionHelper.missing(this)
        val allFiles = !PermissionHelper.hasAllFilesAccess()
        val message = buildString {
            append(getString(R.string.permissions_body))
            append("\n\n")
            append(getString(R.string.permissions_missing, missing.size))
            append("\n")
            append(getString(R.string.permissions_all_files, if (allFiles) "OFF" else "ON"))
            if (missing.isNotEmpty()) {
                append("\n\n")
                append(missing.joinToString("\n") { "• " + it.substringAfterLast('.') })
            }
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.permissions_title)
            .setMessage(message)
            .setPositiveButton(R.string.grant_all) { _, _ -> PermissionHelper.requestAll(this) }
            .setNeutralButton(R.string.all_files_access) { _, _ ->
                PermissionHelper.openAllFilesSettings(this)
            }
            .setNegativeButton(R.string.later, null)
            .show()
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
