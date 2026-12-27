package com.desktopultra.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.desktopultra.app.databinding.ActivitySourceBinding

/**
 * Displays the raw HTML of the current page (returned by evaluateJavascript as a
 * JSON-escaped string, which we unescape here). Useful when debugging a theme or
 * a broken block / shortcode from the phone.
 */
class SourceActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySourceBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySourceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val url = intent.getStringExtra("url") ?: ""
        val raw = intent.getStringExtra("source") ?: ""

        binding.sourceUrl.text = url
        binding.sourceText.text = unescape(raw)
    }

    /** evaluateJavascript returns a JSON string; strip the wrapping quotes and unescape. */
    private fun unescape(s: String): String {
        var out = s
        if (out.length >= 2 && out.startsWith("\"") && out.endsWith("\"")) {
            out = out.substring(1, out.length - 1)
        }
        return out
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
            .replace("\\n", "\n")
            .replace("\\t", "\t")
            .replace("\\r", "\r")
    }
}
