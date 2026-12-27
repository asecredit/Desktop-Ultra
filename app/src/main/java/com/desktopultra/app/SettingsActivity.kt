package com.desktopultra.app

import android.content.Intent
import android.os.Bundle
import android.webkit.CookieManager
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.desktopultra.app.databinding.ActivitySettingsBinding

/**
 * Every browser setting in one list. Each row either toggles a boolean or opens
 * a small dialog; the result is reported back to MainActivity, which re-applies
 * the settings to the open tabs.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var adapter: ArrayAdapter<String>
    private val rows = mutableListOf<String>()
    private val actions = mutableListOf<() -> Unit>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, rows)
        binding.settingsList.adapter = adapter
        binding.settingsList.setOnItemClickListener { _, _, position, _ ->
            actions.getOrNull(position)?.invoke()
        }

        setResult(android.app.Activity.RESULT_OK)
        build()
    }

    private fun build() {
        rows.clear()
        actions.clear()

        val engine = Constants.SEARCH_ENGINES.getOrElse(Prefs.searchEngine) {
            Constants.SEARCH_ENGINES[0]
        }
        val uaName = if (Prefs.customUa.isNotBlank()) {
            "Custom"
        } else {
            Constants.UA_PRESETS.getOrElse(Prefs.uaPreset) { Constants.UA_PRESETS[0] }.first
        }

        add("Search engine: " + engine.first) { searchEngineDialog() }
        add("User agent: " + uaName) { userAgentDialog() }
        add(getString(R.string.desktop_row)) {
            Prefs.desktopMode = true
            android.widget.Toast
                .makeText(this, R.string.desktop_locked, android.widget.Toast.LENGTH_LONG)
                .show()
        }
        add("JavaScript: " + onOff(Prefs.javascript)) {
            Prefs.javascript = !Prefs.javascript
            build()
        }
        add("Cookies: " + onOff(Prefs.cookies)) {
            Prefs.cookies = !Prefs.cookies
            build()
        }
        add("Ad / tracker blocker: " + onOff(Prefs.adBlock)) {
            Prefs.adBlock = !Prefs.adBlock
            build()
        }
        add("Block images (data saver): " + onOff(Prefs.blockImages)) {
            Prefs.blockImages = !Prefs.blockImages
            build()
        }
        add("Force dark mode: " + onOff(Prefs.forceDark)) {
            Prefs.forceDark = !Prefs.forceDark
            build()
        }
        add("Page zoom: " + Prefs.textZoom + "%") { zoomDialog() }
        add("Omnibox suggestions: " + onOff(Prefs.suggestions)) {
            Prefs.suggestions = !Prefs.suggestions
            build()
        }
        add("Restore tabs on start: " + onOff(Prefs.restoreSession)) {
            Prefs.restoreSession = !Prefs.restoreSession
            build()
        }
        add("Immersive full screen: " + onOff(Prefs.immersive)) {
            Prefs.immersive = !Prefs.immersive
            build()
        }
        add("Keep screen on: " + onOff(Prefs.keepScreenOn)) {
            Prefs.keepScreenOn = !Prefs.keepScreenOn
            build()
        }
        add("Allow insecure TLS (dev): " + onOff(Prefs.allowInsecure)) {
            Prefs.allowInsecure = !Prefs.allowInsecure
            build()
        }
        add("Loading notification: " + onOff(Prefs.loadingNotification)) {
            Prefs.loadingNotification = !Prefs.loadingNotification
            if (!Prefs.loadingNotification) LoadingNotifier.end(this)
            build()
        }
        add("Home page: " + Prefs.homeUrl) { homeDialog() }
        add("Bookmarks: " + BookmarkStore.all().size + " saved · sort A→Z") {
            val n = BookmarkStore.sortAlphabetically()
            android.widget.Toast
                .makeText(this, n.toString() + " bookmarks sorted", android.widget.Toast.LENGTH_SHORT)
                .show()
            build()
        }
        add("Bookmarks: remove duplicates") {
            val n = BookmarkStore.dedupe()
            android.widget.Toast
                .makeText(this, n.toString() + " unique bookmarks kept", android.widget.Toast.LENGTH_SHORT)
                .show()
            build()
        }
        add("Bookmarks: export / share JSON") {
            try {
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "Desktop Ultra bookmarks")
                    putExtra(android.content.Intent.EXTRA_TEXT, BookmarkStore.exportJson())
                }
                startActivity(android.content.Intent.createChooser(intent, "Export bookmarks"))
            } catch (t: Throwable) {
                android.widget.Toast
                    .makeText(this, "Export failed", android.widget.Toast.LENGTH_SHORT)
                    .show()
            }
        }
        add("Bookmarks: delete all") {
            android.app.AlertDialog.Builder(this)
                .setTitle("Delete all bookmarks?")
                .setMessage(BookmarkStore.all().size.toString() + " bookmarks will be removed.")
                .setPositiveButton("Delete") { _, _ ->
                    BookmarkStore.clear()
                    android.widget.Toast
                        .makeText(this, "Bookmarks cleared", android.widget.Toast.LENGTH_SHORT)
                        .show()
                    build()
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
        add("Clear browsing data") { clearDataDialog() }
        add("Permissions") { permissionsDialog() }
        add("About Desktop Ultra") { aboutDialog() }

        adapter.notifyDataSetChanged()
    }

    private fun add(label: String, action: () -> Unit) {
        rows.add(label)
        actions.add(action)
    }

    private fun onOff(value: Boolean): String = if (value) "ON" else "OFF"

    private fun searchEngineDialog() {
        val names = Constants.SEARCH_ENGINES.map { it.first }
        AlertDialog.Builder(this)
            .setTitle("Search engine")
            .setItems(names.toTypedArray()) { _, which ->
                Prefs.searchEngine = which
                build()
            }
            .show()
    }

    private fun userAgentDialog() {
        val labels = Constants.UA_PRESETS.map { it.first }.toMutableList()
        labels.add("Custom…")
        AlertDialog.Builder(this)
            .setTitle("User agent")
            .setItems(labels.toTypedArray()) { _, which ->
                if (which < Constants.UA_PRESETS.size) {
                    Prefs.customUa = ""
                    Prefs.uaPreset = which
                    build()
                } else {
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
                            build()
                        }
                        .setNegativeButton(android.R.string.cancel, null)
                        .show()
                }
            }
            .show()
    }

    private fun zoomDialog() {
        val labels = arrayOf("75%", "90%", "100%", "110%", "125%", "150%", "175%")
        val values = intArrayOf(75, 90, 100, 110, 125, 150, 175)
        AlertDialog.Builder(this)
            .setTitle("Page zoom")
            .setItems(labels) { _, which ->
                Prefs.textZoom = values[which]
                build()
            }
            .show()
    }

    private fun homeDialog() {
        val input = EditText(this).apply {
            setText(Prefs.homeUrl)
            hint = Constants.NEW_TAB_URL
        }
        AlertDialog.Builder(this)
            .setTitle("Home page")
            .setMessage("Use " + Constants.NEW_TAB_URL + " for the built-in new-tab page.")
            .setView(input)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val value = input.text.toString().trim()
                Prefs.homeUrl = if (value.isEmpty()) Constants.NEW_TAB_URL else value
                build()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun clearDataDialog() {
        AlertDialog.Builder(this)
            .setTitle("Clear browsing data?")
            .setMessage("History, cookies, cache and bookmarks of open sessions are removed. You will be logged out of every site.")
            .setPositiveButton("Clear") { _, _ ->
                HistoryStore.clear()
                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()
                TabStore.clear()
                Toast.makeText(this, "Browsing data cleared", Toast.LENGTH_SHORT).show()
                build()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun permissionsDialog() {
        val missing = PermissionHelper.missing(this)
        val allFiles = PermissionHelper.hasAllFilesAccess()
        AlertDialog.Builder(this)
            .setTitle("Permissions")
            .setMessage(
                missing.size.toString() + " runtime permission(s) missing.\n" +
                        "All files access: " + (if (allFiles) "ON" else "OFF")
            )
            .setPositiveButton("Grant all") { _, _ -> PermissionHelper.requestAll(this) }
            .setNeutralButton("All files") { _, _ ->
                PermissionHelper.openAllFilesSettings(this)
            }
            .setNegativeButton("App settings") { _, _ ->
                PermissionHelper.openAppSettings(this)
            }
            .show()
    }

    private fun aboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Desktop Ultra")
            .setMessage(
                "Version 2.0.0\n\n" +
                        "A desktop-class browser for Android with the WordPress tools " +
                        "built in. Made by SiDi Digital."
            )
            .setPositiveButton("Website") { _, _ ->
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://sidi.digital")))
            }
            .setNegativeButton(android.R.string.ok, null)
            .show()
    }
}
