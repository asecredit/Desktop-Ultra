package com.desktopultra.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.desktopultra.app.databinding.ActivityListBinding

/**
 * Browsing history: search, re-open, delete single entries, clear everything.
 */
class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListBinding
    private lateinit var adapter: ArrayAdapter<String>
    private val shown = mutableListOf<HistoryEntry>()
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.listTitle.text = "History"
        binding.listSearch.visibility = View.VISIBLE
        binding.listSearch.hint = "Search history"
        binding.listClear.visibility = View.VISIBLE
        binding.listClear.text = "Clear all history"

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        binding.listView.adapter = adapter

        binding.listSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString() ?: ""
                refresh()
            }
        })

        binding.listView.setOnItemClickListener { _, _, position, _ ->
            val entry = shown.getOrNull(position) ?: return@setOnItemClickListener
            openEntry(entry)
        }

        binding.listView.setOnItemLongClickListener { _, _, position, _ ->
            val entry = shown.getOrNull(position) ?: return@setOnItemLongClickListener true
            AlertDialog.Builder(this)
                .setTitle(entry.title.ifBlank { entry.url })
                .setItems(arrayOf("Open", "Copy link", "Remove from history")) { _, which ->
                    when (which) {
                        0 -> openEntry(entry)
                        1 -> {
                            val cm = getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            cm.setPrimaryClip(android.content.ClipData.newPlainText("url", entry.url))
                        }
                        2 -> {
                            HistoryStore.remove(entry.url)
                            refresh()
                        }
                    }
                }
                .show()
            true
        }

        binding.listClear.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear history?")
                .setMessage("Every visited page will be forgotten.")
                .setPositiveButton("Clear") { _, _ ->
                    HistoryStore.clear()
                    refresh()
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }

        refresh()
    }

    private fun openEntry(entry: HistoryEntry) {
        setResult(android.app.Activity.RESULT_OK, Intent().putExtra("open_url", entry.url))
        finish()
    }

    private fun refresh() {
        val all = HistoryStore.all()
        val q = query.trim().lowercase()
        shown.clear()
        shown.addAll(
            if (q.isEmpty()) all else all.filter {
                it.url.lowercase().contains(q) || it.title.lowercase().contains(q)
            }
        )
        adapter.clear()
        shown.forEach { e ->
            val when_ = android.text.format.DateFormat.format("dd MMM, HH:mm", e.time)
            adapter.add((e.title.ifBlank { e.url }) + "\n" + e.url + " · " + when_)
        }
        adapter.notifyDataSetChanged()
        binding.listEmpty.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
    }
}
