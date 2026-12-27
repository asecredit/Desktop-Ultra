package com.desktopultra.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * One place that knows every permission Desktop Ultra wants, so the app can run
 * with "all permissions granted":
 *
 *  - Camera + microphone  → `<input type="file" capture>`, MediaRecorder in the
 *    WordPress media modal, in-page voice notes for plugins.
 *  - Photos / video / audio (API 33+) or storage (API ≤ 32) → media library
 *    uploads straight from the phone gallery.
 *  - Notifications (API 33+) → DownloadManager progress + finished downloads.
 *  - All files access (API 30+, optional) → browse / attach arbitrary files
 *    (SQL dumps, plugin zips) that the system picker hides.
 */
object PermissionHelper {

    const val REQ_ALL = 4242

    /** Every runtime permission that must be granted by the user. */
    fun runtimePermissions(): List<String> {
        val list = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list += Manifest.permission.POST_NOTIFICATIONS
            list += Manifest.permission.READ_MEDIA_IMAGES
            list += Manifest.permission.READ_MEDIA_VIDEO
            list += Manifest.permission.READ_MEDIA_AUDIO
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                list += Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            }
        } else {
            list += Manifest.permission.READ_EXTERNAL_STORAGE
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                list += Manifest.permission.WRITE_EXTERNAL_STORAGE
            }
        }

        list += Manifest.permission.CAMERA
        list += Manifest.permission.RECORD_AUDIO
        return list
    }

    fun isGranted(ctx: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(ctx, permission) == PackageManager.PERMISSION_GRANTED

    /** Permissions from [runtimePermissions] that are still missing. */
    fun missing(ctx: Context): List<String> = runtimePermissions().filterNot { isGranted(ctx, it) }

    fun hasAllRuntime(): Boolean = missing(UltraApp.appContext).isEmpty()

    /** Asks for everything that is still missing in a single system dialog batch. */
    fun requestAll(activity: AppCompatActivity) {
        val missing = missing(activity)
        if (missing.isEmpty()) return
        ActivityCompat.requestPermissions(activity, missing.toTypedArray(), REQ_ALL)
    }

    fun hasAllFilesAccess(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                Environment.isExternalStorageManager()
            } catch (t: Throwable) {
                false
            }
        } else {
            true
        }

    /** Opens the "All files access" special-permission screen for this app. */
    fun openAllFilesSettings(activity: AppCompatActivity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        val direct = Intent(
            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
            Uri.parse("package:" + activity.packageName)
        )
        try {
            activity.startActivity(direct)
        } catch (t: Throwable) {
            try {
                activity.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            } catch (ignored: Throwable) {
            }
        }
    }

    /** Opens the system app-details screen (the place where a denied permission is re-enabled). */
    fun openAppSettings(activity: AppCompatActivity) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:" + activity.packageName)
        )
        try {
            activity.startActivity(intent)
        } catch (ignored: Throwable) {
        }
    }
}
