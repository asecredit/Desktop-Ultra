# 🖥️ Desktop Ultra

![SiDi Digital](app/src/main/res/drawable/logo_brand.png)

**Developer:** [SiDi Digital](https://sidi.digital)

**Desktop Ultra** is an Android browser built for **WordPress development from a phone**.
It forces **desktop mode**, runs in **immersive full-screen** (no status / navigation bars),
and puts every WordPress admin screen one tap away.

> বাংলা সারাংশ: Desktop Ultra একটি Android অ্যাপ যা phone দিয়ে WordPress develop করার জন্য তৈরি।
> এটি ফোর্স ডেস্কটপ মোড চালায়, ফুল স্ক্রিন ইমারসিভ মোডে notification bar + navigation bar লুকায়,
> আর WordPress-এর সব admin screen (wp-admin, plugin/theme editor, media, customizer ইত্যাদি) এক টাচে ওপেন করে।

---

## 🔎 Research: problems of WordPress development on Android (and how this app fixes them)

Building / managing WordPress from a phone hits real, documented problems:

| # | Problem on Android | Source | How Desktop Ultra solves it |
|---|--------------------|--------|----------------------------|
| 1 | `wp-admin` shows the **cramped mobile dashboard**; sub-menus overlap on small screens (WP Trac #32747). Cause: WordPress sniffs the User-Agent for `"Android"` / `"Mobile"` via `wp_is_mobile()`. | [WP Trac #32747](https://core.trac.wordpress.org/ticket/32747), [wp_is_mobile()](https://developer.wordpress.org/reference/functions/wp_is_mobile/) | **Forces a clean desktop Chrome UA** (no `Android`/`Mobile`) → full desktop `wp-admin`, `wp_is_mobile() == false`. |
| 2 | The official WordPress app **can't run page builders** (Elementor/Divi), plugin/theme settings, **custom post types or custom fields**; it relies on XML-RPC which many hosts disable. | [Amber Hinds](https://amberhinds.com/2025/01/the-wordpress-android-app-is-a-failure/), [ThemesIonic](https://themesionic.com/wordpress-app) | Gives you the **real browser `wp-admin`** — every admin screen, builder and editor works. |
| 3 | Sites **cache the mobile decision in a cookie**, so even after switching UA the site stays mobile. | [codegenes.net](https://www.codegenes.net/blog/setting-webview-to-view-desktop-site-and-not-mobile-site/) | **“Reset Site”** button clears cache + cookies + local storage to break the stuck-mobile state. |
| 4 | No full-screen: the **status bar + navigation bar** waste screen space. | — | **Immersive mode** auto-hides system bars while browsing (tap to bring back). |
| 5 | Hard to work across several admin screens at once. | [24x7 WP Support](https://www.24x7wpsupport.com/blog/can-you-edit-a-wordpress-site-from-your-phone-2026/) | **Tabs + Bookmarks** for many client sites / admin pages. |
| 6 | No quick way to reach `/wp-admin`, plugin editor, media, customizer… | — | **WordPress shortcut drawer** — one tap to Dashboard, Login, Plugins, Themes, Editors, Media, Customizer, Site Health… |
| 7 | No source / inspect to debug a broken theme or block. | — | **“View Page Source”** via `evaluateJavascript`. |
| 8 | A lost phone = a logged-in site. | [Alston Godbolt](https://alstongodbolt.com/can-you-blog-from-your-phone/) | **App Lock** (biometric / PIN) gates the whole app. |

---

## ✨ Features

- **Force Desktop Mode** (default ON) — desktop Chrome user-agent, wide viewport, overview mode.
- **Immersive full-screen** — status + navigation bars hidden automatically; tap to reveal.
- **WordPress admin shortcuts** — Dashboard, Login, Plugins, Themes, Theme/Plugin Editors, Media, Pages, Posts, Comments, Customizer, Users, Settings, Site Health.
- **Multi-tab** browsing (long-press a tab chip to close it).
- **Bookmarks** (persisted in `SharedPreferences`).
- **Desktop ↔ Mobile toggle** — preview the responsive front-end when you need to.
- **Clear Cache** (keeps login) and **Reset Site** (fixes stuck-mobile caching).
- **View Page Source** for on-phone debugging.
- **Downloads** via the system `DownloadManager` (plugins, exports, media).
- **App Lock** with biometric + PIN fallback.
- **Share** the current URL.
- **Developer Console** — captures `console.log`/errors from any page and runs JavaScript on the fly (great for debugging themes/blocks from the phone).
- **Local WP auto-detect** — finds a dev server on the emulator loopback (`10.0.2.2`) / `localhost` and opens its `wp-admin`.
- **WordPress REST API client** — manage Posts & Pages: list, create a draft, and delete, authenticated with an Application Password.
- **Media / file uploads from the phone** — implements `onShowFileChooser`, so the WordPress media library, image inserts and any `<input type="file">` actually open the system picker (by default Android WebView silently drops file inputs).
- **Local dev TLS** — optional "Allow Insecure TLS" toggle so self-signed / local dev servers (`10.0.2.2`, LAN IPs) load instead of a blank SSL-error page.
- **Keep Screen On** — optional toggle so the screen doesn't lock while you read/debug code.
- **Find in Page** — quick in-page search.

---

## 📂 Project structure

```
DesktopUltra/
├── build.gradle                  # root (AGP + Kotlin plugins)
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/                  # layouts, menus, drawables, values, xml
        └── java/com/desktopultra/app/
            ├── UltraApp.kt        # Application context holder
            ├── Constants.kt       # desktop/mobile UA strings + WP shortcuts
            ├── Prefs.kt           # settings (desktop, immersive, lock, home…)
            ├── BookmarkStore.kt   # persisted bookmarks (JSON)
            ├── UltraWebView.kt     # WebView pre-configured for WP dev
            ├── DownloadHelper.kt   # system DownloadManager bridge
            ├── SourceActivity.kt   # view page source
            ├── LockActivity.kt     # biometric / PIN gate (launcher)
            └── MainActivity.kt     # browser, tabs, drawer, immersive UI
```

---

## 🛠️ Build & run (Android Studio)

1. Open **Android Studio** → *Open* → select the `DesktopUltra/` folder.
2. Let it sync Gradle (it downloads AGP 8.2.2, Kotlin 1.9.22, Material 1.12.0).
3. Connect a phone (USB debugging on) or start an emulator.
4. Click ▶ **Run** (or `Shift+F10`).
5. On first launch the app opens `https://wordpress.org/wp-admin/` in desktop mode.

Minimum SDK 24 (Android 7.0), target/compile SDK 34.

---

## 🚀 Publish to GitHub

The project is initialised as a git repo. To put it on GitHub named **Desktop Ultra**:

```bash
# from the DesktopUltra/ folder
git remote add origin https://github.com/<you>/desktop-ultra.git
git branch -M main
git push -u origin main
```

Or create the repo on GitHub and push. (If you paste a GitHub
Personal Access Token with `repo` scope, I can run the push for you.)

---

## 🧠 Why “force desktop mode” works

WordPress serves different `wp-admin` markup and sets `wp_is_mobile()` based on the
**User-Agent** string. Android WebViews/Chrome send a UA containing `Android` and usually
`Mobile`, which triggers the mobile admin. `UltraWebView` replaces that with:

```
Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36
(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36
```

Combined with `useWideViewPort(true)` + `loadWithOverviewMode(true)`, the desktop
dashboard fits the phone and all admin tools become available.

---

## 🤖 Build & Download (GitHub Actions)

This repo ships a GitHub Actions workflow (`.github/workflows/build.yml`) that builds a debug APK on every push to `main`.

1. Open the repo **Actions** tab → **Build APK**.
2. Click the latest run → **DesktopUltra-APK** artifact → download the zip.
3. Extract `app-debug.apk` and install it on your phone (allow “Install from unknown sources”).

## 👤 Developer

Built by **[SiDi Digital](https://sidi.digital)** — a web & WordPress development studio.

## 📜 License

MIT — free to use, modify and ship.
