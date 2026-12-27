package com.desktopultra.app

import android.app.Application

/**
 * Application class. Holds the application context so that non-Activity classes
 * (Prefs, BookmarkStore, DownloadHelper) can reach SharedPreferences.
 */
class UltraApp : Application() {

    override fun onCreate() {
        super.onCreate()
        appContext = this
    }

    companion object {
        lateinit var appContext: UltraApp
            private set
    }
}
