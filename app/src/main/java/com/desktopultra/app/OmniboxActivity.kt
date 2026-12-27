package com.desktopultra.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.desktopultra.app.databinding.ActivityOmniboxBinding

/**
 * Full-screen address / search entry.
 *
 * This screen exists because an EditText living inside the browser's auto-hiding
 * toolbar can lose the IME (focus is pulled around by the WebView, and immersive
 * mode collapses the bar) — the classic "the keyboard never opens" bug. A
 * dedicated, always-visible window with `stateAlwaysVisible` soft-input mode is
 * the reliable way to type on every phone: tapping the address bar opens this,
 * the keyboard is up before the animation even finishes.
 */
class OmniboxActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOmniboxBinding
    private lateinit var adapter: ArrayAdapter<String>
    private val rows = mutableListOf<String>()
    private val targets = mutableListOf<String>()
    private var prefilled = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOmniboxBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE or
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )

        prefilled = intent?.getStringExtra(EXTRA_TEXT) ?: ""
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, rows)
        binding.omniboxList.adapter = adapter

        binding.omniboxInput.setText(prefilled)
        val len = binding.omniboxInput.text.length
        if (len > 0) binding.omniboxInput.setSelection(0, len)

        binding.omniboxInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) = refresh()
        })

        binding.omniboxInput.setOnEditorActionListener { _, _, _ ->
            commit(binding.omniboxInput.text.toString())
            true
        }

        binding.omniboxList.setOnItemClickListener { _, _, position, _ ->
            val target = targets.getOrNull(position) ?: return@setOnItemClickListener
            finishWith(target)
        }

        binding.omniboxGo.setOnClickListener {
            commit(binding.omniboxInput.text.toString())
        }

        binding.chipCom.setOnClickListener { appendToInput(".com") }
        binding.chipHttps.setOnClickListener { appendToInput("https://") }
        binding.chipWpadmin.setOnClickListener { appendToInput("/wp-admin") }
        binding.chipLocalhost.setOnClickListener {
            binding.omniboxInput.setText("localhost:8080")
            binding.omniboxInput.setSelection(binding.omniboxInput.text.length)
            showKeyboard()
        }
        binding.chipAi.setOnClickListener { finishWith(Constants.AI_TOOLS_URL) }

        binding.omniboxInput.isFocusableInTouchMode = true
        binding.omniboxInput.isCursorVisible = true
        refresh()
        showKeyboard()
    }

    override fun onResume() {
        super.onResume()
        showKeyboard()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) showKeyboard()
    }

    /** Three-stage keyboard kick: focus, show, then re-show after the window settles. */
    private fun showKeyboard() {
        binding.omniboxInput.requestFocus()
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        binding.omniboxInput.post {
            imm?.showSoftInput(binding.omniboxInput, InputMethodManager.SHOW_IMPLICIT)
        }
        binding.omniboxInput.postDelayed({
            if (!binding.omniboxInput.hasFocus()) binding.omniboxInput.requestFocus()
            imm?.showSoftInput(binding.omniboxInput, InputMethodManager.SHOW_IMPLICIT)
        }, 180)
        binding.omniboxInput.postDelayed({
            if (imm?.isActive(binding.omniboxInput) != true) {
                binding.omniboxInput.requestFocus()
                imm?.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0)
            }
        }, 520)
    }

    private fun appendToInput(suffix: String) {
        val current = binding.omniboxInput.text.toString()
        binding.omniboxInput.setText(current + suffix)
        binding.omniboxInput.setSelection(binding.omniboxInput.text.length)
        showKeyboard()
    }

    private fun commit(input: String) {
        finishWith(UrlResolver.resolve(input))
    }

    private fun finishWith(url: String) {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(binding.omniboxInput.windowToken, 0)
        setResult(RESULT_OK, Intent().putExtra(RESULT_URL, url))
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun addRow(label: String, target: String) {
        rows.add(label)
        targets.add(target)
    }

    private fun refresh() {
        val q = binding.omniboxInput.text.toString().trim()
        rows.clear()
        targets.clear()
        adapter.notifyDataSetChanged()

        if (q.isEmpty()) {
            HistoryStore.recent(8).forEach {
                addRow(if (it.title.isBlank()) it.url else it.title, it.url)
            }
            BookmarkStore.all().take(5).forEach {
                addRow("★  " + it.title, it.url)
            }
        } else {
            val engine = UrlResolver.engine()
            val resolved = UrlResolver.resolve(q)
            val searchUrl = UrlResolver.search(q)
            if (UrlResolver.looksLikeAddress(q)) {
                addRow("Go to  " + resolved, resolved)
            }
            addRow("Search “" + q + "” with " + engine.first, searchUrl)

            HistoryStore.recent(200).forEach {
                if (rows.size < 10 &&
                    (it.url.contains(q, true) || it.title.contains(q, true))
                ) {
                    addRow(it.title.ifBlank { it.url }, it.url)
                }
            }
            BookmarkStore.all().forEach {
                if (rows.size < 14 &&
                    (it.url.contains(q, true) || it.title.contains(q, true))
                ) {
                    addRow("★  " + it.title, it.url)
                }
            }
        }

        adapter.notifyDataSetChanged()
        binding.omniboxList.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
        binding.omniboxInput.setSelection(binding.omniboxInput.text.length)
    }

    companion object {
        const val EXTRA_TEXT = "text"
        const val RESULT_URL = "open_url"

        fun intentFor(activity: android.app.Activity, text: String): Intent =
            Intent(activity, OmniboxActivity::class.java).putExtra(EXTRA_TEXT, text)
    }
}
