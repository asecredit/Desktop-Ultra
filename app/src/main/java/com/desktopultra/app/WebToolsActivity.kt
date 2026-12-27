package com.desktopultra.app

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
 * The built-in web-development library: every tool / resource link, grouped by
 * category, searchable, one tap to open (long-press to bookmark).
 */
class WebToolsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListBinding
    private lateinit var adapter: ArrayAdapter<String>
    private val rows = mutableListOf<DevTool?>()
    private var query = ""
    private var kind = CATALOG_WEB

    private val isAi: Boolean get() = kind == CATALOG_AI
    private val categories: List<Pair<String, List<DevTool>>>
        get() = if (isAi) AiTools.categories else DevTools.categories
    private fun catalogCount(): Int = if (isAi) AiTools.count() else DevTools.count()
    private fun catalogSeed() {
        if (isAi) AiTools.seedBookmarks() else DevTools.seedBookmarks()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        kind = intent?.getStringExtra(EXTRA_CATALOG) ?: CATALOG_WEB

        binding.listTitle.text = if (isAi) {
            "AI tools & agents (" + catalogCount() + ")"
        } else {
            "Web dev tools (" + catalogCount() + ")"
        }
        binding.listSearch.visibility = View.VISIBLE
        binding.listSearch.hint = if (isAi) {
            "Search AI tools, agents and models"
        } else {
            "Search tools and resources"
        }
        binding.listClear.visibility = View.VISIBLE
        binding.listClear.text = "Add every link to bookmarks"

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
            val tool = rows.getOrNull(position) ?: return@setOnItemClickListener
            setResult(android.app.Activity.RESULT_OK, Intent().putExtra("open_url", tool.url))
            finish()
        }

        binding.listView.setOnItemLongClickListener { _, _, position, _ ->
            val tool = rows.getOrNull(position) ?: return@setOnItemLongClickListener true
            BookmarkStore.add(Bookmark(tool.name, tool.url))
            Toast.makeText(this, "Bookmarked " + tool.name, Toast.LENGTH_SHORT).show()
            true
        }

        binding.listClear.setOnClickListener {
            catalogSeed()
            Toast.makeText(
                this,
                catalogCount().toString() + " links added to bookmarks",
                Toast.LENGTH_SHORT
            ).show()
        }

        refresh()
    }

    private fun refresh() {
        val q = query.trim().lowercase()
        rows.clear()
        adapter.clear()

        categories.forEach { entry ->
            val category = entry.first
            val tools = if (q.isEmpty()) {
                entry.second
            } else {
                entry.second.filter {
                    it.name.lowercase().contains(q) || it.url.lowercase().contains(q) ||
                            category.lowercase().contains(q)
                }
            }
            if (tools.isEmpty()) return@forEach

            rows.add(null)
            adapter.add("\u2014 " + category.uppercase() + " \u2014")
            tools.forEach { tool ->
                rows.add(tool)
                adapter.add(tool.name + "\n" + tool.url.replace("https://", "").replace("http://", ""))
            }
        }

        adapter.notifyDataSetChanged()
        binding.listEmpty.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
        binding.listEmpty.text = "No tool matches this search"
    }

    companion object {
        /** Intent extra: which library to show. */
        const val EXTRA_CATALOG = "catalog"
        const val CATALOG_WEB = "web"
        const val CATALOG_AI = "ai"
    }
}
