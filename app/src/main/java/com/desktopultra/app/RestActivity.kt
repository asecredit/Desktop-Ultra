package com.desktopultra.app

import android.app.AlertDialog
import android.os.Bundle
import android.util.Base64
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Minimal WordPress REST API client: list Posts/Pages, create a draft, and delete,
 * authenticated with an Application Password (Basic auth).
 */
class RestActivity : AppCompatActivity() {

    private lateinit var siteInput: EditText
    private lateinit var userInput: EditText
    private lateinit var passInput: EditText
    private lateinit var listView: ListView
    private val items = mutableListOf<Pair<Int, String>>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rest)

        siteInput = findViewById(R.id.rest_site)
        userInput = findViewById(R.id.rest_user)
        passInput = findViewById(R.id.rest_pass)
        listView = findViewById(R.id.rest_list)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        listView.adapter = adapter

        findViewById<Button>(R.id.rest_posts).setOnClickListener { load("posts") }
        findViewById<Button>(R.id.rest_pages).setOnClickListener { load("pages") }
        findViewById<Button>(R.id.rest_new).setOnClickListener { newPost() }

        listView.setOnItemLongClickListener { _, _, pos, _ ->
            val item = items[pos]
            AlertDialog.Builder(this)
                .setTitle("Delete post?")
                .setMessage(item.second)
                .setPositiveButton("Delete") { _, _ -> delete(item.first) }
                .setNegativeButton("Cancel", null)
                .show()
            true
        }
    }

    private fun auth(): String {
        val raw = "${userInput.text}:${passInput.text}"
        return "Basic " + Base64.encodeToString(raw.toByteArray(), Base64.NO_WRAP)
    }

    private fun base(): String {
        var s = siteInput.text.toString().trim().trimEnd('/')
        if (!s.startsWith("http")) s = "https://$s"
        return s
    }

    private fun load(type: String) {
        val url = "${base()}/wp-json/wp/v2/$type?per_page=20"
        Thread {
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.setRequestProperty("Authorization", auth())
                conn.connectTimeout = 15000
                val code = conn.responseCode
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                if (code in 200..299) {
                    val arr = JSONArray(text)
                    val list = mutableListOf<Pair<Int, String>>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val title = o.getJSONObject("title").optString("rendered", "(no title)")
                        list.add(Pair(o.getInt("id"), title))
                    }
                    runOnUiThread { show(list) }
                } else {
                    runOnUiThread { Toast.makeText(this, "HTTP $code", Toast.LENGTH_SHORT).show() }
                }
            } catch (e: Exception) {
                runOnUiThread { Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show() }
            }
        }.start()
    }

    private fun show(list: List<Pair<Int, String>>) {
        items.clear()
        items.addAll(list)
        adapter.clear()
        items.forEach { adapter.add(it.second) }
        adapter.notifyDataSetChanged()
    }

    private fun newPost() {
        val v = layoutInflater.inflate(R.layout.dialog_new_post, null)
        val t = v.findViewById<EditText>(R.id.np_title)
        val c = v.findViewById<EditText>(R.id.np_content)
        AlertDialog.Builder(this)
            .setTitle("New Post (draft)")
            .setView(v)
            .setPositiveButton("Create") { _, _ -> createPost(t.text.toString(), c.text.toString()) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun createPost(title: String, content: String) {
        val url = "${base()}/wp-json/wp/v2/posts"
        Thread {
            try {
                val body = JSONObject().put("title", title)
                    .put("content", content).put("status", "draft").toString()
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Authorization", auth())
                conn.setRequestProperty("Content-Type", "application/json")
                conn.outputStream.write(body.toByteArray())
                val code = conn.responseCode
                conn.disconnect()
                runOnUiThread {
                    Toast.makeText(this, "Created (HTTP $code)", Toast.LENGTH_SHORT).show()
                    load("posts")
                }
            } catch (e: Exception) {
                runOnUiThread { Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show() }
            }
        }.start()
    }

    private fun delete(id: Int) {
        val url = "${base()}/wp-json/wp/v2/posts/$id?force=true"
        Thread {
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.requestMethod = "DELETE"
                conn.setRequestProperty("Authorization", auth())
                val code = conn.responseCode
                conn.disconnect()
                runOnUiThread {
                    Toast.makeText(this, "Deleted (HTTP $code)", Toast.LENGTH_SHORT).show()
                    load("posts")
                }
            } catch (e: Exception) {
                runOnUiThread { Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show() }
            }
        }.start()
    }
}
