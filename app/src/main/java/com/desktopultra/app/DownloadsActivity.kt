package com.desktopultra.app

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.desktopultra.app.databinding.ActivityListBinding

/**
 * Downloads manager: everything the system DownloadManager knows about, with
 * open / share shortcuts. Completed files live in Downloads/DesktopUltra/.
 */
class DownloadsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListBinding
    private lateinit var adapter: ArrayAdapter<String>
    private val ids = mutableListOf<Long>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.listTitle.text = "Downloads"
        binding.listSearch.visibility = View.GONE
        binding.listClear.visibility = View.VISIBLE
        binding.listClear.text = "Refresh"

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        binding.listView.adapter = adapter

        binding.listClear.setOnClickListener { load() }

        binding.listView.setOnItemClickListener { _, _, position, _ ->
            val id = ids.getOrNull(position) ?: return@setOnItemClickListener
            open(id)
        }

        binding.listView.setOnItemLongClickListener { _, _, position, _ ->
            val id = ids.getOrNull(position) ?: return@setOnItemLongClickListener true
            share(id)
            true
        }

        load()
    }

    private fun load() {
        ids.clear()
        adapter.clear()
        val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        try {
            val cursor = dm.query(DownloadManager.Query())
            if (cursor != null) {
                val idCol = cursor.getColumnIndex(DownloadManager.COLUMN_ID)
                val titleCol = cursor.getColumnIndex(DownloadManager.COLUMN_TITLE)
                val statusCol = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val doneCol = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalCol = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                while (cursor.moveToNext()) {
                    val id = if (idCol >= 0) cursor.getLong(idCol) else continue
                    val title = if (titleCol >= 0) cursor.getString(titleCol) ?: "file" else "file"
                    val status = if (statusCol >= 0) cursor.getInt(statusCol) else 0
                    val done = if (doneCol >= 0) cursor.getLong(doneCol) else 0L
                    val total = if (totalCol >= 0) cursor.getLong(totalCol) else 0L
                    val state = when (status) {
                        DownloadManager.STATUS_SUCCESSFUL -> "done"
                        DownloadManager.STATUS_RUNNING -> {
                            val pct = if (total > 0) (done * 100 / total) else 0
                            "downloading $pct%"
                        }
                        DownloadManager.STATUS_PAUSED -> "paused"
                        DownloadManager.STATUS_FAILED -> "failed"
                        else -> "pending"
                    }
                    ids.add(id)
                    adapter.add(title + "\n" + state + " · " + humanSize(done) +
                            (if (total > 0) " / " + humanSize(total) else ""))
                }
                cursor.close()
            }
        } catch (t: Throwable) {
            Toast.makeText(this, "Could not read downloads", Toast.LENGTH_SHORT).show()
        }
        adapter.notifyDataSetChanged()
        binding.listEmpty.visibility = if (ids.isEmpty()) View.VISIBLE else View.GONE
        binding.listEmpty.text = "No downloads yet — download a plugin zip or an export from wp-admin"
    }

    private fun humanSize(bytes: Long): String {
        if (bytes <= 0) return "-"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format("%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format("%.1f MB", mb)
        return String.format("%.2f GB", mb / 1024.0)
    }

    private fun open(id: Long) {
        val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val uri = dm.getUriForDownloadedFile(id)
        if (uri == null) {
            Toast.makeText(this, "This download is not finished yet", Toast.LENGTH_SHORT).show()
            return
        }
        val mime = dm.getMimeTypeForDownloadedFile(id) ?: "*/*"
        try {
            startActivity(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            })
        } catch (t: Throwable) {
            Toast.makeText(this, "No app can open this file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun share(id: Long) {
        val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val uri = dm.getUriForDownloadedFile(id)
        if (uri == null) {
            Toast.makeText(this, "Not finished yet", Toast.LENGTH_SHORT).show()
            return
        }
        val mime = dm.getMimeTypeForDownloadedFile(id) ?: "*/*"
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(Intent.createChooser(send, "Share file"))
        } catch (t: Throwable) {
            Toast.makeText(this, "Could not share this file", Toast.LENGTH_SHORT).show()
        }
    }
}
