package com.desktopultra.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.desktopultra.app.databinding.ActivityListBinding

/**
 * **Agent Lab** — the practical side of "free AI agents":
 *
 *  · every open-source MCP server with the exact command to run it,
 *  · the JSON config for each free MCP client (Claude Desktop, Cline, Cursor,
 *    Windsurf, VS Code, Continue, n8n, Dify, OpenHands),
 *  · zero-cost stacks (Ollama, n8n self-host, Dify sandbox, AgentGPT …),
 *  · the documentation worth reading.
 *
 * Tap = open the page · long-press = copy the command / JSON to the clipboard,
 * so it can be pasted straight into the browser's own editor or a chat with the
 * agent.
 */
class AgentLabActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListBinding
    private lateinit var adapter: ArrayAdapter<String>
    private val rows = mutableListOf<LabEntry?>()
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.listTitle.text = "Agent Lab · MCP + free configs (" + AgentLab.count() + ")"
        binding.listSearch.visibility = View.VISIBLE
        binding.listSearch.hint = "Search MCP servers, configs, guides"
        binding.listClear.visibility = View.VISIBLE
        binding.listClear.text = "Copy MCP config JSON"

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
            val entry = rows.getOrNull(position) ?: return@setOnItemClickListener
            when {
                entry.url.isNotBlank() -> {
                    setResult(RESULT_OK, Intent().putExtra("open_url", entry.url))
                    finish()
                }
                entry.snippet.isNotBlank() -> copy(entry.snippet, entry.title)
                else -> Unit
            }
        }

        binding.listView.setOnItemLongClickListener { _, _, position, _ ->
            val entry = rows.getOrNull(position) ?: return@setOnItemLongClickListener true
            val text = if (entry.snippet.isNotBlank()) entry.snippet else entry.url
            if (text.isNotBlank()) copy(text, entry.title)
            true
        }

        binding.listClear.setOnClickListener {
            copy(AgentLab.CONFIG_SNIPPET, "MCP config")
        }

        refresh()
    }

    private fun copy(text: String, label: String) {
        try {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Desktop Ultra", text))
            Toast.makeText(this, "Copied: " + label, Toast.LENGTH_SHORT).show()
        } catch (t: Throwable) {
            Toast.makeText(this, "Copy failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refresh() {
        val q = query.trim().lowercase()
        rows.clear()
        adapter.clear()

        AgentLab.sections.forEach { section ->
            val matching = if (q.isEmpty()) {
                section.entries
            } else {
                section.entries.filter {
                    it.title.lowercase().contains(q) ||
                            it.subtitle.lowercase().contains(q) ||
                            section.title.lowercase().contains(q)
                }
            }
            if (matching.isEmpty()) return@forEach

            rows.add(null)
            adapter.add("\u2014 " + section.title.uppercase() + " \u2014")
            matching.forEach { entry ->
                rows.add(entry)
                adapter.add(entry.title + "\n" + entry.subtitle)
            }
        }

        adapter.notifyDataSetChanged()
        binding.listEmpty.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
        binding.listEmpty.text = "Nothing matches this search"
    }
}
