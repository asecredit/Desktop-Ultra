package com.desktopultra.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

/**
 * Live "page is loading" progress in the status bar.
 *
 * The rotating logo in the toolbar is nice, but the phone is often in another app
 * while a heavy page loads. This mirrors that animation into the notification
 * shade: a silent, ongoing notification with a progress bar that disappears the
 * moment the page is ready. Tapping it brings the browser back.
 *
 * Only shown for loads that take longer than [DELAY_MS], so quick pages do not
 * flicker into the shade.
 */
object LoadingNotifier {

    private const val CHANNEL_ID = "du_loading"
    private const val CHANNEL_NAME = "Page loading"
    private const val NOTIFICATION_ID = 4211
    private const val DELAY_MS = 900L

    private val handler = Handler(Looper.getMainLooper())
    private var showing = false
    private var page = ""

    /** Called when a page starts loading. */
    fun start(context: Context, pageLabel: String) {
        val app = context.applicationContext
        if (!Prefs.loadingNotification) {
            end(app)
            return
        }
        page = pageLabel
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ show(app, page, 0) }, DELAY_MS)
    }

    /** Called from onProgressChanged — only touches the shade if it is up. */
    fun progress(context: Context, percent: Int) {
        if (!showing) return
        show(context.applicationContext, page, percent)
    }

    /** Called when the page finished or failed. */
    fun end(context: Context) {
        val app = context.applicationContext
        handler.removeCallbacksAndMessages(null)
        if (!showing) return
        showing = false
        runCatching {
            (app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .cancel(NOTIFICATION_ID)
        }
    }

    private fun allowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun show(context: Context, label: String, percent: Int) {
        if (!Prefs.loadingNotification) return
        if (!allowed(context)) return
        try {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "Progress of the page being loaded"
                        setShowBadge(false)
                        enableVibration(false)
                    }
                    manager.createNotificationChannel(channel)
                }
            }

            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val text = if (label.isBlank()) "Loading…" else label
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_logo)
                .setContentTitle("Desktop Ultra · loading")
                .setContentText(text)
                .setContentIntent(open)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setShowWhen(false)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, percent.coerceIn(0, 100), percent <= 0)

            manager.notify(NOTIFICATION_ID, builder.build())
            showing = true
        } catch (t: Throwable) {
            showing = false
        }
    }

    /** Small helper so callers do not need the permission types. */
    fun isEnabled(): Boolean = Prefs.loadingNotification
}
