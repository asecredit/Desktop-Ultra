package com.desktopultra.app

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.AnimatedVectorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.Menu
import android.view.View
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.GravityCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.desktopultra.app.databinding.ActivityMainBinding
import java.io.ByteArrayInputStream
import java.io.File

/**
 * Desktop Ultra — a desktop-class browser for Android.
 *
 * Everything a browser needs lives in this Activity: unlimited tabs, an omnibox
 * with suggestions, a new-tab page, history, bookmarks, downloads, an ad/tracker
 * blocker, reader mode, find-in-page, per-site settings, session restore, file
 * uploads with camera capture, and the WordPress admin shortcuts that started
 * the whole project.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private data class Tab(
        val id: Int,
        val webView: UltraWebView,
        var title: String,
        var url: String,
        val incognito: Boolean
    )

    private data class Suggestion(val label: String, val url: String)

    private data class PendingDownload(val url: String, val ua: String, val cd: String, val mt: String)

    private val tabs = mutableListOf<Tab>()
    private var activeId = -1
    private var idCounter = 0
    private var uiVisible = true

    private val bookmarkUrls = mutableMapOf<Int, String>()
    private val BOOKMARK_BASE = 10000

    private var uploadCallback: ValueCallback<Array<Uri>>? = null
    private var cameraUri: Uri? = null
    private var pendingDownload: PendingDownload? = null

    private val suggestions = mutableListOf<Suggestion>()
    private lateinit var suggestionAdapter: ArrayAdapter<String>
    private var ignoreTextChanges = false

    private val hideRunnable = Runnable { setUiVisible(false) }

    // Full-screen loading animation (Pro Mastermind 3.0).
    private var overlayShown = false
    private val overlayRunnable = Runnable { showLoadingOverlay() }

    /** Rotates the small logo in the toolbar while a page is loading. */
    private val spinnerAnim: ObjectAnimator by lazy {
        ObjectAnimator.ofFloat(binding.loadingLogo, View.ROTATION, 0f, 360f).apply {
            duration = 900
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
    }

    private val REQ_FILE = 9001
    private val REQ_HISTORY = 9002
    private val REQ_BOOKMARKS = 9003
    private val REQ_DOWNLOADS = 9004
    private val REQ_SETTINGS = 9005
    private val REQ_WEBTOOLS = 9006
    private val REQ_OMNIBOX = 9007
    private val REQ_AGENT_LAB = 9008

    /** The chosen logo, embedded into the new-tab page as a data URI. */
    private val logoDataUri: String by lazy {
        try {
            val bytes = resources.openRawResource(R.raw.logo_small).readBytes()
            "data:image/png;base64," +
                    android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        } catch (t: Throwable) {
            ""
        }
    }
    private val REQ_PERM_DOWNLOAD = 1

    // -----------------------------------------------------------------------------------------
    // Lifecycle
    // -----------------------------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupSuggestions()
        setupDrawer()
        setupSwipeRefresh()
        setupFindBar()
        setupTouchToToggle()

        CookieManager.getInstance().setAcceptCookie(Prefs.cookies)

        // First run: seed both built-in libraries in the background — 285
        // bookmarks written on the main thread used to freeze the first frame,
        // which made "new tab" / "switch tab" / "type" feel broken.
        if (!Prefs.devToolsSeeded || !Prefs.aiToolsSeeded ||
            Prefs.aiToolsVersion < AiTools.CATALOG_VERSION ||
            Prefs.devToolsVersion < DevTools.CATALOG_VERSION
        ) {
            Thread {
                try {
                    if (!Prefs.devToolsSeeded ||
                        Prefs.devToolsVersion < DevTools.CATALOG_VERSION
                    ) {
                        DevTools.seedBookmarks()
                        Prefs.devToolsSeeded = true
                        Prefs.devToolsVersion = DevTools.CATALOG_VERSION
                    }
                    if (!Prefs.aiToolsSeeded ||
                        Prefs.aiToolsVersion < AiTools.CATALOG_VERSION
                    ) {
                        AiTools.seedBookmarks()
                        Prefs.aiToolsSeeded = true
                        Prefs.aiToolsVersion = AiTools.CATALOG_VERSION
                    }
                } catch (t: Throwable) {
                }
            }.apply { isDaemon = true }.start()
        }

        restoreSessionOrStart()

        applyScreenOn()
        setUiVisible(true)
        applyChromePadding()

        // "All permissions granted": fire the real system dialogs on the first
        // launch instead of a text dialog the user can dismiss.
        if (!Prefs.permissionsAsked) {
            Prefs.permissionsAsked = true
            try {
                PermissionHelper.requestAll(this)
            } catch (t: Throwable) {
                permissionsDialog()
            }
        } else if (PermissionHelper.missing(this).isNotEmpty()) {
            try {
                PermissionHelper.requestAll(this)
            } catch (t: Throwable) {
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && Prefs.immersive && !uiVisible) hideSystemUI()
    }

    override fun onPause() {
        super.onPause()
        saveSession()
    }

    override fun onDestroy() {
        handler.removeCallbacks(hideRunnable)
        tabs.forEach { it.webView.destroy() }
        super.onDestroy()
    }

    private fun restoreSessionOrStart() {
        if (Prefs.restoreSession) {
            val (saved, activeIndex) = TabStore.load()
            if (saved.isNotEmpty()) {
                saved.forEach { s -> newTab(s.url, activate = false, title = s.title) }
                val idx = activeIndex.coerceIn(0, tabs.size - 1)
                switchTab(tabs[idx].id)
                return
            }
        }
        newTab(Prefs.homeUrl)
    }

    private fun saveSession() {
        if (!Prefs.restoreSession) {
            TabStore.clear()
            return
        }
        val keep = tabs.filterNot { it.incognito }
        if (keep.isEmpty()) {
            TabStore.clear()
            return
        }
        val activeIdx = keep.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
        TabStore.save(keep.map { SavedTab(it.url.ifBlank { Constants.NEW_TAB_URL }, it.title) }, activeIdx)
    }

    // -----------------------------------------------------------------------------------------
    // Toolbar / omnibox
    // -----------------------------------------------------------------------------------------
    private fun setupToolbar() {
        binding.btnBack.setOnClickListener { activeWebView()?.goBack() }
        binding.btnForward.setOnClickListener { activeWebView()?.goForward() }
        binding.btnReload.setOnClickListener {
            val wv = activeWebView() ?: return@setOnClickListener
            if (wv.url == null) navigateActive(Constants.NEW_TAB_URL) else wv.reload()
        }
        binding.btnMenu.setOnClickListener { binding.drawer.openDrawer(GravityCompat.START) }
        binding.btnTabs.setOnClickListener { tabSwitcher() }
        binding.btnBookmark.setOnClickListener { toggleBookmark() }

        // The address bar is a tap target on purpose: the full-screen omnibox
        // window is the only place where the soft keyboard is guaranteed to open
        // on every phone (see OmniboxActivity).
        binding.urlEdit.setOnClickListener { openOmnibox() }
        binding.urlEdit.setOnLongClickListener {
            openOmnibox()
            true
        }
    }

    /** Opens the dedicated address / search screen (keyboard always comes up). */
    private fun openOmnibox() {
        setUiVisible(true)
        hideSuggestions()
        // A WebView that keeps focus also keeps the IME connection, and then the
        // keyboard pops up while every keystroke goes into the page instead of
        // the address field. Drop the focus before opening the omnibox window.
        try {
            currentFocus?.clearFocus()
            activeWebView()?.clearFocus()
        } catch (t: Throwable) {
        }
        val current = activeTab()?.let { displayUrl(it) } ?: ""
        val text = if (current == Constants.NEW_TAB_URL) "" else current
        startActivityForResult(OmniboxActivity.intentFor(this, text), REQ_OMNIBOX)
    }

    /** Tapping the address bar always brings the toolbar and the keyboard in. */
    private fun focusAddressBar() {
        setUiVisible(true)
        binding.urlEdit.requestFocus()
        val len = binding.urlEdit.text.length
        if (len > 0) binding.urlEdit.setSelection(0, len)
        showKeyboard()
    }

    private fun showKeyboard() {
        handler.postDelayed({
            try {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(binding.urlEdit, InputMethodManager.SHOW_IMPLICIT)
            } catch (t: Throwable) {
            }
        }, 80)
    }

    private fun hideKeyboard() {
        try {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(binding.urlEdit.windowToken, 0)
        } catch (t: Throwable) {
        }
    }

    /** Small rotating logo next to the address bar while a page loads. */
    private fun setLoading(loading: Boolean) {
        if (!this::binding.isInitialized) return
        try {
            if (loading) {
                LoadingNotifier.start(this, binding.urlEdit.text.toString())
            } else {
                LoadingNotifier.end(this)
            }
        } catch (t: Throwable) {
        }
        binding.loadingLogo.visibility = if (loading) View.VISIBLE else View.GONE
        try {
            if (loading) {
                if (!spinnerAnim.isStarted) spinnerAnim.start()
            } else {
                spinnerAnim.cancel()
                binding.loadingLogo.rotation = 0f
            }
        } catch (t: Throwable) {
        }
        // Big centred animation for slow loads only, so fast pages never flash.
        try {
            if (loading) {
                val onNewTab = activeTab()?.url == Constants.NEW_TAB_URL
                handler.removeCallbacks(overlayRunnable)
                if (!onNewTab) handler.postDelayed(overlayRunnable, 550)
            } else {
                handler.removeCallbacks(overlayRunnable)
                hideLoadingOverlay(true)
            }
        } catch (t: Throwable) {
        }
    }

    private fun showLoadingOverlay() {
        if (!this::binding.isInitialized || overlayShown || isFinishing) return
        overlayShown = true
        val tab = activeTab()
        val label = tab?.let { t ->
            if (t.title.isBlank()) (t.url ?: "").replace("https://", "").replace("http://", "")
            else t.title
        } ?: ""
        binding.loadingText.text = if (label.isBlank()) getString(R.string.loading_page) else label
        binding.loadingPercent.text = "0%"
        binding.loadingMascot.emotion = MascotView.Emotion.LOADING
        binding.loadingOverlay.visibility = View.VISIBLE
        binding.loadingOverlay.alpha = 0f
        binding.loadingOverlay.animate().alpha(1f).setDuration(220).start()
    }

    /** The mascot goes sad and explains the failure, then the overlay fades. */
    private fun showErrorOverlay(message: String) {
        if (!this::binding.isInitialized || isFinishing) return
        handler.removeCallbacks(overlayRunnable)
        overlayShown = true
        binding.loadingMascot.emotion = MascotView.Emotion.ERROR
        binding.loadingText.text = message
        binding.loadingPercent.text = getString(R.string.error_try_again)
        binding.loadingOverlay.alpha = 1f
        binding.loadingOverlay.visibility = View.VISIBLE
        handler.postDelayed({ hideLoadingOverlay(false) }, 2400)
    }

    private fun hideLoadingOverlay(happy: Boolean = false) {
        if (!this::binding.isInitialized || !overlayShown) return
        overlayShown = false
        if (happy) binding.loadingMascot.emotion = MascotView.Emotion.HAPPY
        binding.loadingOverlay.animate().alpha(0f).setDuration(180).withEndAction {
            if (!overlayShown) binding.loadingOverlay.visibility = View.GONE
        }.start()
    }


    private fun submitOmnibox(input: String) {
        val url = resolveInput(input)
        hideSuggestions()
        binding.urlEdit.clearFocus()
        navigateActive(url)
    }

    private fun resolveInput(input: String?): String = UrlResolver.resolve(input)

    private fun searchUrl(query: String): String = UrlResolver.search(query)

    private fun setAddressText(url: String?) {
        if (binding.urlEdit.hasFocus()) return
        ignoreTextChanges = true
        binding.urlEdit.setText(url ?: "")
        ignoreTextChanges = false
    }

    private fun setupSuggestions() {
        suggestionAdapter =
            ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        binding.suggestions.adapter = suggestionAdapter
        binding.suggestions.setOnItemClickListener { _, _, position, _ ->
            val item = suggestions.getOrNull(position) ?: return@setOnItemClickListener
            hideSuggestions()
            binding.urlEdit.clearFocus()
            navigateActive(item.url)
        }
        binding.urlEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (ignoreTextChanges) return
                updateSuggestions(s?.toString() ?: "")
            }
        })
    }

    private fun updateSuggestions(query: String) {
        val q = query.trim()
        if (!Prefs.suggestions || q.isEmpty() || !binding.urlEdit.hasFocus()) {
            hideSuggestions()
            return
        }
        suggestions.clear()

        if (q.contains(".") || q.startsWith("http")) {
            suggestions.add(Suggestion("Open  $q", resolveInput(q)))
        }
        val engine = Constants.SEARCH_ENGINES.getOrElse(Prefs.searchEngine) {
            Constants.SEARCH_ENGINES[0]
        }
        suggestions.add(Suggestion("Search ${engine.first} for \"$q\"", searchUrl(q)))

        HistoryStore.search(q, 5).forEach { h ->
            val label = (if (h.title.isBlank()) h.url else h.title) + "\n" + h.url
            suggestions.add(Suggestion(label, h.url))
        }
        BookmarkStore.all().filter { it.url.lowercase().contains(q.lowercase()) || it.title.lowercase().contains(q.lowercase()) }
            .take(3)
            .forEach { b -> suggestions.add(Suggestion("★ ${b.title}\n${b.url}", b.url)) }

        suggestionAdapter.clear()
        suggestions.forEach { suggestionAdapter.add(it.label) }
        suggestionAdapter.notifyDataSetChanged()
        binding.suggestions.visibility = View.VISIBLE
    }

    private fun hideSuggestions() {
        if (!this::suggestionAdapter.isInitialized) return
        binding.suggestions.visibility = View.GONE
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
        // Animated logo in the drawer header.
        try {
            val header = binding.navView.getHeaderView(0)
            val logo = header.findViewById<ImageView>(R.id.nav_logo)
            val animated = logo?.drawable
            if (animated is AnimatedVectorDrawable) animated.start()
        } catch (t: Throwable) {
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
            R.id.nav_new_tab -> newTab()
            R.id.nav_new_incognito -> newTab(Constants.NEW_TAB_URL, incognito = true)
            R.id.nav_tabs -> tabSwitcher()
            R.id.nav_bookmarks -> startForResult(BookmarksActivity::class.java, REQ_BOOKMARKS)
            R.id.nav_history -> startForResult(HistoryActivity::class.java, REQ_HISTORY)
            R.id.nav_downloads -> startForResult(DownloadsActivity::class.java, REQ_DOWNLOADS)
            R.id.nav_web_tools ->
                startForResult(WebToolsActivity::class.java, REQ_WEBTOOLS, WebToolsActivity.CATALOG_WEB)
            R.id.nav_ai_tools ->
                startForResult(WebToolsActivity::class.java, REQ_WEBTOOLS, WebToolsActivity.CATALOG_AI)
            R.id.nav_agent_lab -> startForResult(AgentLabActivity::class.java, REQ_AGENT_LAB)

            R.id.nav_find -> showFindBar()
            R.id.nav_reader -> readerMode()
            R.id.nav_save -> savePage()
            R.id.nav_print -> printPage()
            R.id.nav_share -> shareCurrent()
            R.id.nav_copy -> copyCurrent()
            R.id.nav_source -> viewSource()
            R.id.nav_console -> devConsole()

            R.id.nav_toggle_desktop -> toggleDesktop()
            R.id.nav_user_agent -> userAgentDialog()
            R.id.nav_dark -> toggleForceDark()
            R.id.nav_adblock -> toggleAdBlock()
            R.id.nav_zoom -> zoomDialog()
            R.id.nav_wp -> wpShortcutsDialog()
            R.id.nav_site_settings -> siteSettingsDialog()

            R.id.nav_settings -> startForResult(SettingsActivity::class.java, REQ_SETTINGS)
            R.id.nav_permissions -> permissionsDialog()
            R.id.nav_lock -> lockFlow()
            R.id.nav_set_home -> {
                val u = activeTab()?.url
                if (!u.isNullOrBlank()) {
                    Prefs.homeUrl = u
                    toast(getString(R.string.set_home))
                }
            }
            R.id.nav_about -> aboutDialog()

            else -> if (id >= BOOKMARK_BASE) bookmarkUrls[id]?.let { navigateActive(it) }
        }
    }

    private fun startForResult(cls: Class<*>, code: Int, catalog: String? = null) {
        val intent = Intent(this, cls)
        if (catalog != null) intent.putExtra(WebToolsActivity.EXTRA_CATALOG, catalog)
        startActivityForResult(intent, code)
    }

    // -----------------------------------------------------------------------------------------
    // Bookmarks
    // -----------------------------------------------------------------------------------------
    private fun toggleBookmark() {
        val tab = activeTab() ?: return
        val url = currentUrl(tab)
        if (!Constants.isWeb(url)) {
            toast("This page can not be bookmarked")
            return
        }
        val title = tab.title.ifBlank { url ?: "" }
        val added = BookmarkStore.toggle(title, url ?: "")
        toast(if (added) getString(R.string.bookmark_added) else getString(R.string.bookmark_removed))
        updateBookmarkStar()
    }

    private fun updateBookmarkStar() {
        val marked = BookmarkStore.exists(currentUrl(activeTab()))
        binding.btnBookmark.setImageResource(
            if (marked) R.drawable.ic_star_fill else R.drawable.ic_star_line
        )
    }

    private fun rebuildBookmarks() {
        val menu = binding.navView.menu
        val toRemove = (0 until menu.size())
            .map { menu.getItem(it) }
            .filter { it.itemId >= BOOKMARK_BASE }
        toRemove.forEach { menu.removeItem(it.itemId) }
        bookmarkUrls.clear()

        var id = BOOKMARK_BASE
        BookmarkStore.all().take(20).forEach { b ->
            menu.add(R.id.group_bookmarks, id, Menu.CATEGORY_SECONDARY, b.title.ifBlank { b.url })
            bookmarkUrls[id] = b.url
            id++
        }
    }

    // -----------------------------------------------------------------------------------------
    // Tabs
    // -----------------------------------------------------------------------------------------
    private fun newTab(
        url: String = Constants.NEW_TAB_URL,
        activate: Boolean = true,
        incognito: Boolean = false,
        title: String = ""
    ): Tab {
        val wv = UltraWebView(this)
        wv.incognito = incognito
        wv.configure(Prefs.desktopMode)
        wv.webViewClient = DUClient()
        wv.webChromeClient = DUChrome()
        wv.setDownloadListener(downloadListener)
        wv.addJavascriptInterface(ConsoleBridge, "AndroidConsole")
        wv.addJavascriptInterface(
            NewTabBridge(
                { target -> runOnUiThread { openFromPage(target) } },
                { query -> runOnUiThread { navigateActive(searchUrl(query)) } },
                { id -> runOnUiThread { switchTab(id); setUiVisible(true) } }
            ),
            "DU"
        )
        wv.setOnLongClickListener {
            val type = wv.hitTestResult.type
            if (type == WebView.HitTestResult.SRC_ANCHOR_TYPE ||
                type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE ||
                type == WebView.HitTestResult.IMAGE_TYPE
            ) {
                showLinkMenu(wv)
                true
            } else {
                false
            }
        }
        wv.layoutParams = android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT
        )
        binding.webviewContainer.addView(wv)
        wv.visibility = View.GONE

        val tab = Tab(idCounter++, wv, title, url, incognito)
        tabs.add(tab)
        navigate(tab, url)
        if (activate) switchTab(tab.id)
        updateTabStrip()
        return tab
    }

    /** Loads [url] inside [tab]; internal pages are rendered locally. */
    private fun navigate(tab: Tab, url: String?) {
        val raw = url ?: Constants.NEW_TAB_URL
        // Desktop-only: m.* / mobile.* hosts are upgraded before loading.
        val target = if (Constants.isInternal(raw)) raw else DesktopOnly.toDesktop(raw)
        tab.url = target
        if (Constants.isInternal(target)) {
            if (target == Constants.NEW_TAB_URL) {
                loadNewTabPage(tab)
            } else {
                handleInternal(target)
            }
            return
        }
        tab.webView.loadUrl(target)
    }

    private fun navigateActive(url: String?) {
        val tab = activeTab()
        if (tab == null) {
            newTab(url ?: Constants.NEW_TAB_URL)
        } else {
            navigate(tab, url)
        }
    }

    private fun loadNewTabPage(tab: Tab) {
        tab.title = "New tab"
        tab.url = Constants.NEW_TAB_URL
        val openTabs = tabs.filter { !it.incognito }
            .map { it.id to if (it.title.isBlank()) "New tab" else it.title }
        tab.webView.loadDataWithBaseURL(
            null,
            NewTabPage.build(openTabs, tab.id, logoDataUri),
            "text/html",
            "utf-8",
            null
        )
        if (tab.id == activeId) {
            setAddressText("")
            updateTabStrip()
        }
    }

    private fun openFromPage(target: String) {
        if (Constants.isInternal(target)) {
            when (target) {
                Constants.NEW_TAB_URL -> activeTab()?.let { loadNewTabPage(it) }
                else -> handleInternal(target)
            }
        } else {
            navigateActive(target)
        }
    }

    private fun handleInternal(target: String) {
        when (target) {
            Constants.BOOKMARKS_URL -> startForResult(BookmarksActivity::class.java, REQ_BOOKMARKS)
            Constants.HISTORY_URL -> startForResult(HistoryActivity::class.java, REQ_HISTORY)
            Constants.DOWNLOADS_URL -> startForResult(DownloadsActivity::class.java, REQ_DOWNLOADS)
            Constants.SETTINGS_URL -> startForResult(SettingsActivity::class.java, REQ_SETTINGS)
            Constants.WEBTOOLS_URL ->
                startForResult(WebToolsActivity::class.java, REQ_WEBTOOLS, WebToolsActivity.CATALOG_WEB)
            Constants.AI_TOOLS_URL ->
                startForResult(WebToolsActivity::class.java, REQ_WEBTOOLS, WebToolsActivity.CATALOG_AI)
            Constants.AGENTLAB_URL -> startForResult(AgentLabActivity::class.java, REQ_AGENT_LAB)
            Constants.NEW_TAB_URL -> activeTab()?.let { loadNewTabPage(it) }
        }
    }

    private fun switchTab(id: Int) {
        tabs.forEach { it.webView.visibility = if (it.id == id) View.VISIBLE else View.GONE }
        activeId = id
        val tab = activeTab()
        setAddressText(tab?.let { displayUrl(it) })
        updateBookmarkStar()
        updateTabStrip()
        scheduleHide()
    }

    private fun closeTab(id: Int) {
        val idx = tabs.indexOfFirst { it.id == id }
        if (idx < 0) return
        val tab = tabs[idx]
        val wasIncognito = tab.incognito
        tab.webView.destroy()
        binding.webviewContainer.removeView(tab.webView)
        tabs.removeAt(idx)

        if (tab.incognito && tabs.none { it.incognito }) {
            // Last incognito tab closed: flush what it left behind.
            try {
                CookieManager.getInstance().flush()
            } catch (t: Throwable) {
            }
        }

        if (tabs.isEmpty()) {
            newTab(Prefs.homeUrl)
            return
        }
        if (id == activeId) {
            val nextIdx = (idx - 1).coerceAtLeast(0)
            switchTab(tabs[nextIdx].id)
        } else {
            updateTabStrip()
        }
        if (wasIncognito) updateTabStrip()
    }

    private fun closeAllTabs() {
        tabs.toList().forEach { closeTab(it.id) }
    }

    private fun tabSwitcher() {
        if (tabs.isEmpty()) return
        val labels = tabs.map { t ->
            (if (t.incognito) "[private] " else "") + t.title.ifBlank { displayUrl(t) }
        }
        AlertDialog.Builder(this)
            .setTitle("Tabs (" + tabs.size + ")")
            .setItems(labels.toTypedArray()) { _, which ->
                tabs.getOrNull(which)?.let { switchTab(it.id) }
            }
            .setPositiveButton("New tab") { _, _ -> newTab() }
            .setNeutralButton("Close all") { _, _ -> closeAllTabs() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun updateTabStrip() {
        if (!this::binding.isInitialized) return
        binding.tabsContainer.removeAllViews()
        val d = resources.displayMetrics.density
        fun px(v: Int) = (v * d).toInt()

        tabs.forEach { tab ->
            val chip = android.widget.TextView(this)
            val title = tab.title.ifBlank { "New tab" }
            chip.text = (if (tab.incognito) "\u26A1 " else "") + title.take(22)
            chip.textSize = 11.5f
            chip.maxLines = 1
            chip.ellipsize = android.text.TextUtils.TruncateAt.END
            chip.gravity = Gravity.CENTER
            chip.setPadding(px(12), px(5), px(12), px(5))
            chip.includeFontPadding = false
            val active = tab.id == activeId
            chip.setTextColor(if (active) 0xFFFFFFFF.toInt() else 0xFFEAF0FF.toInt())
            chip.background = ripple(chipBackground(active, d))
            chip.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = px(5) }
            chip.setOnClickListener {
                switchTab(tab.id)
                setUiVisible(true)
            }
            chip.setOnLongClickListener {
                closeTab(tab.id)
                true
            }
            binding.tabsContainer.addView(chip)
        }

        val add = android.widget.TextView(this)
        add.text = "\uFF0B"
        add.textSize = 15f
        add.gravity = Gravity.CENTER
        add.includeFontPadding = false
        add.setPadding(px(13), px(3), px(13), px(4))
        add.setTextColor(0xFFFFFFFF.toInt())
        add.background = ripple(chipBackground(true, d))
        add.setOnClickListener {
            newTab()
            setUiVisible(true)
        }
        binding.tabsContainer.addView(add)

        binding.tabsContainer.post {
            binding.tabStrip.fullScroll(View.FOCUS_RIGHT)
        }
    }

    /** Round press feedback on top of any chip background. */
    private fun ripple(base: android.graphics.drawable.Drawable): android.graphics.drawable.Drawable =
        android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x40FFFFFF),
            base,
            null
        )

    private fun chipBackground(active: Boolean, d: Float): android.graphics.drawable.GradientDrawable {
        val drawable = android.graphics.drawable.GradientDrawable()
        drawable.cornerRadius = 999f * d
        if (active) {
            drawable.colors = intArrayOf(0xFF5B8CFF.toInt(), 0xFFA16BFF.toInt())
            drawable.orientation = android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT
        } else {
            drawable.setColor(0xFF1A2438.toInt())
            drawable.setStroke((1 * d).toInt(), 0x33FFFFFF)
        }
        return drawable
    }

    private fun activeTab(): Tab? = tabs.find { it.id == activeId }
    private fun activeWebView(): UltraWebView? = activeTab()?.webView

    /** The URL shown in the omnibox: internal pages get a readable label. */
    private fun displayUrl(tab: Tab): String {
        val current = tab.webView.url
        // Internal pages show an empty pill with the hint, never "desktopultra://…".
        if (Constants.isInternal(tab.url)) return ""
        if (current.isNullOrBlank() || current.startsWith("about:") || current.startsWith("data:")) {
            return Constants.NEW_TAB_URL
        }
        return current
    }

    private fun currentUrl(tab: Tab?): String? {
        val t = tab ?: return null
        val current = t.webView.url
        if (!current.isNullOrBlank() && Constants.isWeb(current)) return current
        return if (Constants.isWeb(t.url)) t.url else null
    }

    // -----------------------------------------------------------------------------------------
    // Swipe to refresh
    // -----------------------------------------------------------------------------------------
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            val wv = activeWebView()
            if (wv == null) {
                binding.swipeRefresh.isRefreshing = false
            } else {
                wv.reload()
            }
        }
        binding.swipeRefresh.setOnChildScrollUpCallback { _, _ ->
            val wv = activeWebView()
            wv != null && wv.scrollY > 0
        }
    }

    // -----------------------------------------------------------------------------------------
    // Find in page
    // -----------------------------------------------------------------------------------------
    private fun setupFindBar() {
        binding.findBar.visibility = View.GONE
        binding.findNext.setOnClickListener { activeWebView()?.findNext(true) }
        binding.findPrev.setOnClickListener { activeWebView()?.findNext(false) }
        binding.findClose.setOnClickListener { hideFindBar() }
        binding.findInput.setOnEditorActionListener { _, _, _ ->
            runFind()
            true
        }
    }

    private fun showFindBar() {
        setUiVisible(true)
        binding.findBar.visibility = View.VISIBLE
        binding.findInput.requestFocus()
        handler.removeCallbacks(hideRunnable)
    }

    private fun hideFindBar() {
        val wv = activeWebView()
        wv?.setFindListener(null)
        wv?.clearMatches()
        binding.findInput.setText("")
        binding.findStatus.text = ""
        binding.findBar.visibility = View.GONE
        binding.topBar.requestFocus()
        scheduleHide()
    }

    private fun runFind() {
        val wv = activeWebView() ?: return
        val query = binding.findInput.text.toString()
        if (query.isEmpty()) return
        wv.setFindListener { _, total, _ ->
            binding.findStatus.text = if (total > 0) "$total" else "0"
        }
        wv.findAllAsync(query)
    }

    // -----------------------------------------------------------------------------------------
    // Page actions
    // -----------------------------------------------------------------------------------------
    private fun readerMode() {
        val wv = activeWebView() ?: return
        if (Constants.isInternal(wv.url)) return
        wv.evaluateJavascript(READER_TEXT_JS) { result ->
            val text = unescapeJson(result)
            if (text.isBlank() || text == "null") {
                toast("Reader mode found no text on this page")
                return@evaluateJavascript
            }
            wv.loadDataWithBaseURL(null, readerHtml(text), "text/html", "utf-8", null)
            toast("Reader mode")
        }
    }

    private fun readerHtml(text: String): String {
        val paragraphs = text.split("\n\n")
            .map { NewTabPage.esc(it.trim()) }
            .filter { it.isNotEmpty() }
            .joinToString("") { "<p>$it</p>" }
        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\">" +
                "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">" +
                "<style>" + READER_CSS + "</style></head><body><article>" +
                paragraphs + "</article></body></html>"
    }

    private fun savePage() {
        val wv = activeWebView() ?: return
        wv.evaluateJavascript("(function(){return document.documentElement.outerHTML;})()") { html ->
            val content = unescapeJson(html)
            if (content.isBlank()) {
                toast("Nothing to save on this page")
                return@evaluateJavascript
            }
            try {
                val dir = File(getExternalFilesDir(null), "pages")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, "page-" + System.currentTimeMillis() + ".html")
                file.writeText(content)
                val uri = FileProvider.getUriForFile(this, packageName + ".fileprovider", file)
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/html"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(send, "Save / share page"))
            } catch (t: Throwable) {
                toast("Could not save this page")
            }
        }
    }

    private fun printPage() {
        val wv = activeWebView() ?: return
        try {
            val manager = getSystemService(Context.PRINT_SERVICE) as PrintManager
            val adapter = wv.createPrintDocumentAdapter("Desktop Ultra")
            manager.print("Desktop Ultra", adapter, PrintAttributes.Builder().build())
        } catch (t: Throwable) {
            toast("Printing is not available on this device")
        }
    }

    private fun shareCurrent() {
        val url = currentUrl(activeTab()) ?: return
        shareUrl(url)
    }

    private fun shareUrl(url: String) {
        val send = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, url)
        }
        startActivity(Intent.createChooser(send, getString(R.string.share_link)))
    }

    private fun copyCurrent() {
        val url = currentUrl(activeTab()) ?: return
        copy(url)
    }

    private fun copy(text: String) {
        try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Desktop Ultra", text))
            toast("Copied")
        } catch (t: Throwable) {
            toast("Could not copy")
        }
    }

    private fun viewSource() {
        val wv = activeWebView() ?: return
        wv.evaluateJavascript("(function(){return document.documentElement.outerHTML;})()") { html ->
            val intent = Intent(this, SourceActivity::class.java).apply {
                putExtra("source", html ?: "")
                putExtra("url", wv.url)
            }
            startActivity(intent)
        }
    }

    private fun showLinkMenu(wv: UltraWebView) {
        val url = wv.hitTestResult.extra ?: return
        val items = arrayOf(
            "Open in new tab",
            "Open in incognito tab",
            "Copy link",
            "Share link",
            "Download link"
        )
        AlertDialog.Builder(this)
            .setTitle(url)
            .setItems(items) { _, which ->
                when (which) {
                    0 -> newTab(url)
                    1 -> newTab(url, incognito = true)
                    2 -> copy(url)
                    3 -> shareUrl(url)
                    4 -> {
                        DownloadHelper.enqueue(url, Constants.DESKTOP_UA, "", "application/octet-stream")
                        toast("Downloading…")
                    }
                }
            }
            .show()
    }

    // -----------------------------------------------------------------------------------------
    // Browser tools
    // -----------------------------------------------------------------------------------------
    private fun toggleDesktop() {
        // Desktop mode is locked ON — every page is served as the web version.
        tabs.forEach { it.webView.setDesktopMode(true) }
        toast(getString(R.string.desktop_locked))
    }

    private fun toggleForceDark() {
        Prefs.forceDark = !Prefs.forceDark
        tabs.forEach { it.webView.applyForceDark(Prefs.forceDark) }
        toast("Force dark " + (if (Prefs.forceDark) "ON" else "OFF"))
        activeWebView()?.reload()
    }

    private fun toggleAdBlock() {
        Prefs.adBlock = !Prefs.adBlock
        AdBlocker.resetCount()
        toast("Ad blocker " + (if (Prefs.adBlock) "ON" else "OFF"))
        activeWebView()?.reload()
    }

    private fun userAgentDialog() {
        val labels = Constants.UA_PRESETS.map { it.first }.toMutableList()
        labels.add("Custom…")
        labels.add("Reset to default")
        AlertDialog.Builder(this)
            .setTitle("User agent")
            .setItems(labels.toTypedArray()) { _, which ->
                when {
                    which < Constants.UA_PRESETS.size -> {
                        Prefs.customUa = ""
                        Prefs.uaPreset = which
                        applyUaToAllTabs()
                    }
                    which == Constants.UA_PRESETS.size -> customUaDialog()
                    else -> {
                        Prefs.customUa = ""
                        Prefs.uaPreset = 0
                        applyUaToAllTabs()
                    }
                }
            }
            .show()
    }

    private fun customUaDialog() {
        val input = EditText(this).apply {
            setText(Prefs.customUa)
            hint = "Mozilla/5.0 (…)"
            setSingleLine(false)
        }
        AlertDialog.Builder(this)
            .setTitle("Custom user agent")
            .setView(input)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                Prefs.customUa = input.text.toString().trim()
                applyUaToAllTabs()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun applyUaToAllTabs() {
        tabs.forEach { tab ->
            tab.webView.applySettings()
            tab.webView.reload()
        }
        toast("User agent updated")
    }

    private fun zoomDialog() {
        val options = arrayOf("75%", "90%", "100%", "110%", "125%", "150%", "175%")
        val values = intArrayOf(75, 90, 100, 110, 125, 150, 175)
        AlertDialog.Builder(this)
            .setTitle("Page zoom")
            .setItems(options) { _, which ->
                Prefs.textZoom = values[which]
                tabs.forEach { it.webView.applySettings() }
            }
            .show()
    }

    private fun siteSettingsDialog() {
        val tab = activeTab() ?: return
        val url = currentUrl(tab) ?: return
        val host = HistoryStore.hostOf(url) ?: return
        val override = SiteStore.desktopFor(host)
        val current = when (override) {
            null -> "Follow global (" + (if (Prefs.desktopMode) "desktop" else "mobile") + ")"
            true -> "Desktop"
            false -> "Mobile"
        }
        val options = arrayOf(
            "Desktop mode: $current",
            "Force desktop for $host",
            "Force mobile for $host",
            "Follow global setting",
            "Clear site data"
        )
        AlertDialog.Builder(this)
            .setTitle(host)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> toast("Desktop mode: $current")
                    1 -> {
                        SiteStore.setDesktop(host, true)
                        tab.webView.applyDesktopFlag(true)
                        tab.webView.reload()
                    }
                    2 -> {
                        SiteStore.setDesktop(host, false)
                        tab.webView.applyDesktopFlag(false)
                        tab.webView.reload()
                    }
                    3 -> {
                        SiteStore.setDesktop(host, null)
                        tab.webView.applyDesktopFlag(Prefs.desktopMode)
                        tab.webView.reload()
                    }
                    4 -> clearSiteData(url)
                }
            }
            .show()
    }

    private fun clearSiteData(url: String) {
        try {
            WebStorage.getInstance().deleteOrigin(url)
        } catch (t: Throwable) {
        }
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        activeWebView()?.clearCache(true)
        activeWebView()?.clearHistory()
        toast("Site data cleared")
        activeWebView()?.reload()
    }

    private fun wpShortcutsDialog() {
        val tab = activeTab()
        val base = currentUrl(tab)
        val uri = try {
            Uri.parse(base ?: Prefs.homeUrl)
        } catch (t: Throwable) {
            Uri.parse("https://wordpress.org")
        }
        val root = (uri.scheme ?: "https") + "://" + (uri.host ?: "wordpress.org")
        val labels = Constants.WP_SHORTCUTS.map { it.first }
        AlertDialog.Builder(this)
            .setTitle("WordPress admin")
            .setItems(labels.toTypedArray()) { _, which ->
                val path = Constants.WP_SHORTCUTS[which].second
                newTab(root + path)
            }
            .show()
    }

    // -----------------------------------------------------------------------------------------
    // Immersive UI
    // -----------------------------------------------------------------------------------------
    private fun setupTouchToToggle() {
        binding.webviewContainer.setOnTouchListener { _, _ ->
            if (!uiVisible) setUiVisible(true) else scheduleHide()
            false
        }
    }

    /**
     * 3.0 behaviour: the browser chrome (address pill, controls, bottom tab bar)
     * NEVER hides itself. Hiding it was what made "type in the address bar",
     * "open a new tab" and "switch tab" look broken — the buttons were simply
     * gone 3.5 s after every touch. Immersive mode now only affects the system
     * status / navigation bars.
     */
    /**
     * Keeps the page out from under the always-visible chrome: the WebView
     * container gets the real toolbar height on top and the tab bar height at the
     * bottom, so no page control is ever covered by our own UI.
     */
    private fun applyChromePadding() {
        if (!this::binding.isInitialized) return
        binding.topBar.post {
            if (!this::binding.isInitialized) return@post
            val gap = (8 * resources.displayMetrics.density).toInt()
            binding.webviewContainer.setPadding(
                0,
                binding.topBar.height,
                0,
                binding.tabStrip.height + gap
            )
        }
    }

    private fun setUiVisible(visible: Boolean) {
        uiVisible = true
        if (!this::binding.isInitialized) return
        binding.topBar.visibility = View.VISIBLE
        binding.tabStrip.visibility = View.VISIBLE
        if (Prefs.immersive) {
            if (visible) showSystemUI() else hideSystemUI()
        }
    }

    /** Only system bars are ever auto-hidden — the browser chrome stays put. */
    private fun scheduleHide() {
        handler.removeCallbacks(hideRunnable)
        if (binding.findBar.visibility == View.VISIBLE) return
    }

    private fun hideSystemUI() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun showSystemUI() {
        WindowInsetsControllerCompat(window, window.decorView)
            .show(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
    }

    private fun applyScreenOn() {
        if (Prefs.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // -----------------------------------------------------------------------------------------
    // WebView clients
    // -----------------------------------------------------------------------------------------
    private inner class DUClient : WebViewClient() {

        override fun shouldInterceptRequest(
            view: WebView?,
            request: WebResourceRequest?
        ): WebResourceResponse? {
            if (Prefs.adBlock && AdBlocker.isBlocked(request?.url?.toString())) {
                return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
            }
            return super.shouldInterceptRequest(view, request)
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            binding.progressBar.visibility = View.VISIBLE
            binding.swipeRefresh.isRefreshing = true
            setLoading(true)
            if (view == activeWebView() && !url.isNullOrBlank()) setAddressText(url)
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            view?.evaluateJavascript(Constants.CONSOLE_INJECT, null)
            if (view != null && !url.isNullOrBlank() && !Constants.isInternal(url)) {
                view.evaluateJavascript(DesktopOnly.VIEWPORT_JS, null)
            }
            binding.progressBar.visibility = View.GONE
            binding.swipeRefresh.isRefreshing = false
            setLoading(false)

            val tab = tabs.find { it.webView == view } ?: return
            if (url.isNullOrBlank() || url.startsWith("about:") || url.startsWith("data:")) {
                tab.url = Constants.NEW_TAB_URL
                tab.title = "New tab"
            } else {
                tab.url = url
                val pageTitle = view?.title ?: url
                tab.title = pageTitle
                if (!tab.incognito) {
                    HistoryStore.add(url, pageTitle)
                    HistoryStore.updateTitle(url, pageTitle)
                }
            }
            if (view == activeWebView()) {
                setAddressText(displayUrl(tab))
                updateBookmarkStar()
            }
            applySiteMode(view, url)
            updateTabStrip()
        }

        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean {
            val uri = request?.url ?: return false
            val scheme = (uri.scheme ?: "").lowercase()
            if (scheme == "desktopultra") {
                handleInternal(uri.toString())
                return true
            }
            if (scheme == "http" || scheme == "https") {
                // A site tried to send us to its mobile twin — upgrade it back.
                val desktop = DesktopOnly.toDesktop(uri.toString())
                if (desktop != uri.toString()) {
                    val web = view ?: return false
                    web.loadUrl(desktop)
                    return true
                }
                return false
            }
            if (scheme == "about" || scheme == "data" || scheme == "javascript" ||
                scheme == "file"
            ) {
                return false
            }
            return openExternally(uri)
        }

        override fun onReceivedSslError(
            view: WebView?,
            handler: android.webkit.SslErrorHandler?,
            error: android.net.http.SslError?
        ) {
            if (Prefs.allowInsecure) {
                handler?.proceed()
            } else {
                handler?.cancel()
                toast("SSL error — enable “Allow insecure TLS” for local dev servers")
            }
        }

        override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: android.webkit.WebResourceError?
        ) {
            if (request?.isForMainFrame == true) {
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
                setLoading(false)
                showErrorOverlay(getString(R.string.load_failed))
            }
        }
    }

    private fun applySiteMode(view: WebView?, url: String?) {
        val wv = view as? UltraWebView ?: return
        val host = HistoryStore.hostOf(url ?: return) ?: return
        val override = SiteStore.desktopFor(host) ?: return
        if (wv.desktop == override) return
        wv.applyDesktopFlag(override)
        wv.reload()
    }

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

    private inner class DUChrome : WebChromeClient() {

        override fun onCreateWindow(
            view: WebView?,
            isDialog: Boolean,
            isUserGesture: Boolean,
            resultMsg: android.os.Message?
        ): Boolean {
            val created = newTab(Constants.NEW_TAB_URL, activate = true)
            val transport = resultMsg?.obj as? WebView.WebViewTransport
            transport?.webView = created.webView
            resultMsg?.sendToTarget()
            return true
        }

        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            if (view == activeWebView()) {
                binding.progressBar.progress = newProgress
                if (overlayShown) binding.loadingPercent.text = newProgress.toString() + "%"
                LoadingNotifier.progress(this@MainActivity, newProgress)
                if (newProgress >= 100) {
                    binding.progressBar.visibility = View.GONE
                    setLoading(false)
                }
            }
        }

        override fun onReceivedTitle(view: WebView?, title: String?) {
            val tab = tabs.find { it.webView == view } ?: return
            tab.title = title ?: ""
            if (view == activeWebView()) updateTabStrip()
        }

        override fun onPermissionRequest(request: PermissionRequest?) {
            if (request == null) return
            val resources = request.resources
            val needsCamera = resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
            val needsMic = resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
            val cameraOk = !needsCamera ||
                    PermissionHelper.isGranted(this@MainActivity, Manifest.permission.CAMERA)
            val micOk = !needsMic ||
                    PermissionHelper.isGranted(this@MainActivity, Manifest.permission.RECORD_AUDIO)
            if (cameraOk && micOk) {
                request.grant(resources)
            } else {
                PermissionHelper.requestAll(this@MainActivity)
                toast("Allow camera / microphone, then reload the page")
                request.deny()
            }
        }

        override fun onGeolocationPermissionsShowPrompt(
            origin: String?,
            callback: GeolocationPermissions.Callback?
        ) {
            callback?.invoke(origin, false, false)
        }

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
        val needsPermission = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingDownload = PendingDownload(url, ua, cd, mt)
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), REQ_PERM_DOWNLOAD)
        } else {
            startDownload(url, ua, cd, mt)
            toast("Downloading…")
        }
    }

    private fun startDownload(url: String, ua: String, cd: String, mt: String) {
        try {
            DownloadHelper.enqueue(url, ua, cd, mt)
        } catch (t: Throwable) {
            toast("Download failed")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PermissionHelper.REQ_ALL) {
            if (PermissionHelper.missing(this).isNotEmpty() && !isFinishing) {
                permissionsDialog()
            }
        }
        if (requestCode == REQ_PERM_DOWNLOAD &&
            grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
        ) {
            pendingDownload?.let { startDownload(it.url, it.ua, it.cd, it.mt) }
            pendingDownload = null
        }
    }

    // -----------------------------------------------------------------------------------------
    // Activity results (picker, internal screens)
    // -----------------------------------------------------------------------------------------
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            REQ_FILE -> {
                var results: Array<Uri>? = null
                if (resultCode == android.app.Activity.RESULT_OK) {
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
            }
            REQ_OMNIBOX -> {
                setUiVisible(true)
                val url = data?.getStringExtra(OmniboxActivity.RESULT_URL)
                if (resultCode == android.app.Activity.RESULT_OK && !url.isNullOrBlank()) {
                    navigateActive(url)
                }
            }
            REQ_HISTORY, REQ_BOOKMARKS, REQ_DOWNLOADS, REQ_WEBTOOLS, REQ_AGENT_LAB -> {
                val url = data?.getStringExtra("open_url")
                if (resultCode == android.app.Activity.RESULT_OK && !url.isNullOrBlank()) navigateActive(url)
            }
            REQ_SETTINGS -> {
                if (resultCode == android.app.Activity.RESULT_OK) applySettingsToTabs()
            }
            else -> super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun applySettingsToTabs() {
        tabs.forEach { it.webView.applySettings() }
        applyScreenOn()
        if (Prefs.immersive) hideSystemUI() else showSystemUI()
        activeWebView()?.reload()
    }

    // -----------------------------------------------------------------------------------------
    // Back navigation
    // -----------------------------------------------------------------------------------------
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (binding.suggestions.visibility == View.VISIBLE) {
            hideSuggestions()
            return
        }
        if (binding.findBar.visibility == View.VISIBLE) {
            hideFindBar()
            return
        }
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
    // Permissions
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
    // Developer console + local WP detection + about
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
            .setTitle("JavaScript console")
            .setView(view)
            .setPositiveButton("Run") { _, _ ->
                val code = input.text.toString().trim()
                if (code.isNotEmpty()) {
                    activeWebView()?.evaluateJavascript(code) { r ->
                        ConsoleBridge.log("→ " + (r ?: "null"))
                    }
                }
            }
            .setNeutralButton("Clear") { _, _ ->
                ConsoleBridge.clear()
                refresh()
            }
            .setNegativeButton(android.R.string.cancel) { _, _ -> handler.removeCallbacks(ticker) }
            .show()
    }

    private fun aboutDialog() {
        val msg = """
DESKTOP ULTRA 2.0 — desktop-class browser for Android, built for WordPress work.

BROWSER
• Unlimited tabs, tab switcher, incognito tabs, session restore
• Omnibox with suggestions from history and bookmarks
• Built-in new-tab page: top sites, bookmarks, recent history
• Ad / tracker blocker, image blocking, force dark, page zoom
• Reader mode, find in page, save page, print / PDF, copy, share
• Long-press a link: open in new tab / incognito, copy, share, download
• Per-site desktop/mobile override, UA presets (Chrome, Safari, Edge, Firefox, Googlebot)
• Pull to refresh, swipe-friendly immersive full-screen

WORDPRESS
• One tap to wp-admin, plugins, themes, editors, media, customizer, site health
• File uploads work — gallery, files and camera capture
• App lock (biometric / PIN)

${AdBlocker.blockedCount()} ad / tracker requests blocked in this session.
Long-press a tab chip to close it. Tap the page to show or hide the controls.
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

    private fun unescapeJson(raw: String?): String {
        if (raw == null) return ""
        var out = raw
        if (out.length >= 2 && out.startsWith("\"") && out.endsWith("\"")) {
            out = out.substring(1, out.length - 1)
        }
        return out
            .replace("\\\"", "\"")
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
            .replace("\\\\", "\\")
            .replace("\\u003C", "<")
            .replace("\\u003E", ">")
            .replace("\\u0026", "&")
    }

    // -----------------------------------------------------------------------------------------
    // Local dev server detection (still useful for WordPress development)
    // -----------------------------------------------------------------------------------------
    @Suppress("unused")
    private fun detectLocalWp() {
        val candidates = listOf("http://10.0.2.2", "http://localhost", "http://127.0.0.1")
        Thread {
            var found: String? = null
            for (c in candidates) {
                try {
                    val conn = java.net.URL("$c/wp-json/").openConnection() as java.net.HttpURLConnection
                    conn.requestMethod = "HEAD"
                    conn.connectTimeout = 800
                    conn.readTimeout = 800
                    val code = conn.responseCode
                    conn.disconnect()
                    if (code in 200..399) {
                        found = c
                        break
                    }
                } catch (t: Throwable) {
                }
            }
            val result = found
            runOnUiThread {
                if (result != null) newTab("$result/wp-admin/") else newTab("http://10.0.2.2/wp-admin/")
            }
        }.start()
    }

    companion object {
        /** Grabs the readable text of the page for reader mode. */
        private const val READER_TEXT_JS = """(function(){
  try {
    var d = document.cloneNode(true);
    var kill = ['script','style','nav','header','footer','aside','form','iframe','noscript','button'];
    for (var k=0;k<kill.length;k++){
      var els = d.getElementsByTagName(kill[k]);
      while (els.length) { els[0].parentNode.removeChild(els[0]); }
    }
    var best = null, bestLen = 0;
    var cands = d.querySelectorAll('article, main, div, section');
    for (var i=0;i<cands.length;i++){
      var t = cands[i].innerText ? cands[i].innerText : '';
      if (t.length > bestLen) { bestLen = t.length; best = cands[i]; }
    }
    var body = best || d.body || d.documentElement;
    var txt = (body.innerText || body.textContent || '');
    txt = txt.replace(/\n{3,}/g, '\n\n').replace(/[ \t]{2,}/g, ' ');
    return txt.substring(0, 200000);
  } catch (e) { return ''; }
})()"""

        private const val READER_CSS = """
body{margin:0;padding:22px 18px 48px;background:#0d1117;color:#dfe6ee;
 font:17px/1.65 Georgia,'Noto Serif',serif}
article{max-width:680px;margin:0 auto}
p{margin:0 0 1.05em}
"""
    }
}
