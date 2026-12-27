package com.desktopultra.app

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import com.desktopultra.app.UltraApp

/**
 * Sends a download (plugin zip, media file, export, etc.) to the system
 * DownloadManager so it lands in the Downloads folder.
 */
object DownloadHelper {

    fun enqueue(url: String, userAgent: String, contentDisposition: String, mimeType: String) {
        val ctx = UltraApp.appContext
        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
        val request = DownloadManager.Request(Uri.parse(url)).apply {
            setMimeType(mimeType)
            setTitle(fileName)
            setDescription("Downloading via Desktop Ultra")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                "DesktopUltra/$fileName"
            )
            addRequestHeader("User-Agent", userAgent)
            setAllowedOverMetered(true)
            setAllowedOverRoaming(true)
        }
        val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
    }
}
