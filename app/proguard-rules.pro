# Desktop Ultra ProGuard rules
-keepattributes *Annotation*
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
# Keep WebView callbacks
-keepclassmembers class * extends android.webkit.WebViewClient { *; }
-keepclassmembers class * extends android.webkit.WebChromeClient { *; }
# Keep data classes used with SharedPreferences/JSON
-keep class com.desktopultra.app.Bookmark { *; }
