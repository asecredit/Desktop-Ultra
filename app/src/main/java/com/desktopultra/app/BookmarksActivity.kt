package com.desktopultra.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.desktopultra.app.databinding.ActivityListBinding

/**
 * Bookmarks: open, rename, delete and search.
 */
class BookmarksActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListBinding
    private lateinit var adapter: ArrayAdapter<String>
    private val shown = mutableListOf<Bookmark>()
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.listTitle.text = "Bookmarks"
        binding.listSearch.visibility = View.VISIBLE
        binding.listSearch.hint = "Search bookmarks"
        binding.listClear.visibility = View.GONE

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
            val bookmark = shown.getOrNull(position) ?: return@setOnItemClickListener
            setResult(android.app.Activity.RESULT_OK, Intent().putExtra("open_url", bookmark.url))
            finish()
        }

        binding.listView.setOnItemLongClickListener { _, _, position, _ ->
            val bookmark = shown.getOrNull(position) ?: return@setOnItemLongClickListener true
            AlertDialog.Builder(this)
                .setTitle(bookmark.title.ifBlank { bookmark.url })
                .setItems(arrayOf("Open", "Rename", "Delete")) { _, which ->
                    when (which) {
                        0 -> {
                            setResult(android.app.Activity.RESULT_OK, Intent().putExtra("open_url", bookmark.url))
                            finish()
                        }
                        1 -> renameDialog(bookmark)
                        2 -> {
                            BookmarkStore.remove(bookmark.url)
                            refresh()
                        }
                    }
                }
                .show()
            true
        }

        refresh()
    }

    private fun renameDialog(bookmark: Bookmark) {
        val input = EditText(this).apply { setText(bookmark.title) }
        AlertDialog.Builder(this)
            .setTitle("Rename bookmark")
            .setView(input)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                BookmarkStore.rename(bookmark.url, input.text.toString().trim())
                refresh()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun refresh() {
        val all = BookmarkStore.all()
        val q = query.trim().lowercase()
        shown.clear()
        shown.addAll(
            if (q.isEmpty()) all else all.filter {
                it.url.lowercase().contains(q) || it.title.lowercase().contains(q)
            }
        )
        adapter.clear()
        shown.forEach { adapter.add("★ " + it.title.ifBlank { it.url } + "\n" + it.url) }
        adapter.notifyDataSetChanged()
        binding.listEmpty.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
        binding.listEmpty.text = "No bookmarks yet — tap the star in the toolbar"
    }
}
