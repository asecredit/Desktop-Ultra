# 🖥️ Desktop Ultra

**Android-এর জন্য WordPress ডেভেলপমেন্ট ব্রাউজার** — ফোন থেকেই ফুল `wp-admin`, প্লাগিন/থিম এডিটর,
মিডিয়া আপলোড আর REST API। তৈরি করেছে **[SiDi Digital](https://sidi.digital)**।

[![Build APK](https://github.com/asecredit/Desktop-Ultra/actions/workflows/build.yml/badge.svg)](https://github.com/asecredit/Desktop-Ultra/actions/workflows/build.yml)

---

## 📥 APK ডাউনলোড (Install)

| কী | লিংক |
|---|------|
| **সরাসরি APK (সবসময় নতুন)** | **[⬇ DesktopUltra-latest.apk](https://github.com/asecredit/Desktop-Ultra/releases/download/apk-latest/DesktopUltra-latest.apk)** |
| ভার্সন-পিন করা APK | [DesktopUltra-1.2.0.apk](https://github.com/asecredit/Desktop-Ultra/releases/download/apk-latest/DesktopUltra-1.2.0.apk) |
| সব রিলিজ (সবসময় নতুন বিল্ড) | https://github.com/asecredit/Desktop-Ultra/releases/latest |
| সোর্স + বিল্ড লগ | https://github.com/asecredit/Desktop-Ultra |

**ইনস্টল করার নিয়ম**

1. উপরের লিংক থেকে `DesktopUltra-latest.apk` ফোনে ডাউনলোড করুন।
2. ফাইলটি ওপেন করুন → “Install unknown apps” / “Unknown sources” Allow করুন (ব্রাউজার বা ফাইল ম্যানেজারের জন্য)।
3. Install → Open। প্রথমবার অ্যাপ খুললে **“Grant all”** চাপুন — ক্যামেরা, মাইক, ফটো/ফাইল আর
   নোটিফিকেশনের পারমিশন দিয়ে দিন। (পরে drawer → **Permissions** থেকেও দেওয়া যাবে।)
4. অ্যাপ খুললেই `https://wordpress.org/wp-admin/` ডেস্কটপ মোডে লোড হবে — ঠিকানার ঘরে নিজের সাইটের
   URL বসিয়ে দিন, লগইন করুন, ব্যস।

> বিল্ডটি GitHub Actions-এ অটো-বিল্ড হয় এবং একটি স্থায়ী রিলিজ key দিয়ে সাইন করা হয়, তাই
> নতুন ভার্সন ইনস্টল করতে আগেরটা আনইনস্টল করতে হয় না।

---

## ✨ ফিচার

- **Force Desktop Mode** (ডিফল্ট ON) — পিওর ডেস্কটপ Chrome UA (`Android`/`Mobile` টোকেন নেই),
  তাই `wp_is_mobile()` false হয় এবং ফুল ডেস্কটপ `wp-admin` আসে।
- **Immersive full-screen** — status + navigation bar অটো-হাইড, ট্যাপ করলে ফিরে আসে।
- **WordPress shortcuts drawer** — Dashboard, Login, Plugins, Themes, Theme/Plugin Editor, Media,
  Pages, Posts, Comments, Customizer, Users, Settings, Site Health — এক ট্যাপে।
- **Multi-tab** (long-press = ট্যাব বন্ধ) + **Bookmarks** (persist)।
- **Media uploads that actually work** — `onShowFileChooser` + ক্যামেরা ক্যাপচার (FileProvider),
  একাধিক ফাইল সিলেক্ট, WordPress media modal, Elementor/Divi image insert।
- **Downloads** — সিস্টেম `DownloadManager` দিয়ে `Downloads/DesktopUltra/` ফোল্ডারে।
- **Local dev** — `10.0.2.2` / `localhost` / `127.0.0.1` অটো-ডিটেক্ট, cleartext + self-signed TLS
  সাপোর্ট (“Allow Insecure TLS” টগল)।
- **Developer Console** — পেজের `console.log`/error ক্যাপচার + যেকোনো JavaScript রান।
- **View Page Source** — ফোন থেকেই HTML/ব্লক ডিবাগ।
- **Find in Page** (match count সহ)।
- **WordPress REST API client** — Application Password দিয়ে Posts/Pages list, draft create, delete।
- **App Lock** — biometric + PIN (SHA-256 হ্যাশ করে রাখা)।
- **Reset Site** — cache + cookies + local storage ক্লিয়ার, মোবাইল মোডে আটকে যাওয়া সাইট ঠিক করে।
- **Full-screen dark UI**, বাংলা + English স্ট্রিং, adaptive launcher icon।

---

## 🔐 পারমিশন (সব একসাথে)

অ্যাপটি প্রথম রানে **“Grant all”** ডায়ালগ দেখায়; drawer → **Permissions** থেকেও যেকোনো সময় দেওয়া যায়।

| পারমিশন | কেন লাগে |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | সাইট লোড, REST API, লোকাল সার্ভার ডিটেক্ট |
| `CAMERA` | `<input type="file" capture>` — ফোন থেকেই ছবি তুলে আপলোড |
| `RECORD_AUDIO`, `MODIFY_AUDIO_SETTINGS` | মিডিয়া মডালে ভিডিও/অডিও রেকর্ড |
| `READ_MEDIA_IMAGES/VIDEO/AUDIO` (13+), `READ_EXTERNAL_STORAGE` (≤12) | গ্যালারি থেকে মিডিয়া লাইব্রেরি আপলোড |
| `WRITE_EXTERNAL_STORAGE` (≤9) | পুরনো অ্যান্ড্রয়েডে ডাউনলোড সেভ |
| `POST_NOTIFICATIONS` | ডাউনলোড প্রোগ্রেস/শেষ হওয়ার নোটিফিকেশন |
| `MANAGE_EXTERNAL_STORAGE` (ঐচ্ছিক, 11+) | “All files access” — যেকোনো ফাইল (SQL dump, plugin zip) অ্যাটাচ |
| `USE_BIOMETRIC`, `USE_FINGERPRINT` | App Lock |
| `VIBRATE`, `WAKE_LOCK` | ফিডব্যাক, ডাউনলোড চলাকালে স্ক্রিন জাগানো |

Play Store-এ পাবলিশ করলে `MANAGE_EXTERNAL_STORAGE` বাদ দিতে হবে (Play policy); ব্যক্তিগত/সাইডলোড
ইনস্টলের জন্য এটি সমস্যা নয়।

---

## 🛠️ নিজে বিল্ড করতে

```bash
git clone https://github.com/asecredit/Desktop-Ultra.git
cd Desktop-Ultra
./gradlew :app:assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease      # release (keystore/release.jks থাকলে সাইন হবে)
```

- **Android Studio**: *Open* → এই ফোল্ডার → Gradle sync → ▶ Run।
- minSdk 24 (Android 7.0), target/compileSdk 34, AGP 8.2.2, Kotlin 1.9.22, JDK 17।
- CI: প্রতিটি push-এ `.github/workflows/build.yml` debug + release APK বিল্ড করে,
  artifact আপলোড করে এবং `apk-latest` রিলিজে APK পাবলিশ করে।

---

## 📂 প্রজেক্ট স্ট্রাকচার

```
DesktopUltra/
├── build.gradle / settings.gradle / gradle.properties
├── gradle/wrapper/…                 # Gradle 8.5 wrapper
├── .github/workflows/build.yml      # APK বিল্ড + রিলিজ
└── app/
    ├── build.gradle                 # minSdk 24 / targetSdk 34 / signing
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml      # সব পারমিশন + FileProvider
        ├── res/                     # layout, menu, drawable, values, values-bn, xml
        └── java/com/desktopultra/app/
            ├── UltraApp.kt          # application context
            ├── Constants.kt         # desktop/mobile UA + WP shortcuts + console inject
            ├── Prefs.kt             # settings, PIN (SHA-256)
            ├── BookmarkStore.kt     # persisted bookmarks
            ├── PermissionHelper.kt  # সব রানটাইম পারমিশন এক জায়গায়
            ├── UltraWebView.kt      # pre-configured WebView
            ├── DownloadHelper.kt    # DownloadManager bridge
            ├── SourceActivity.kt    # view page source
            ├── LockActivity.kt      # biometric / PIN gate (launcher)
            ├── RestActivity.kt      # WP REST API client
            └── MainActivity.kt      # browser, tabs, drawer, uploads, immersive UI
```

---

## 🧠 কেন “force desktop mode” কাজ করে

WordPress তার `wp_is_mobile()` এবং `wp-admin` মার্কআপ **User-Agent** দেখে ঠিক করে। অ্যান্ড্রয়েড
WebView/Chrome-এর UA-তে `Android` আর `Mobile` থাকে, তাই মোবাইল ড্যাশবোর্ড আসে (WP Trac #32747)।
`UltraWebView` সেই UA বদলে দেয়:

```
Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36
(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36
```

সাথে `useWideViewPort` + `loadWithOverviewMode` — তাই ফুল ডেস্কটপ ড্যাশবোর্ড ফোনের স্ক্রিনে ফিট হয়
এবং Elementor/Divi, theme/plugin editor, custom fields সবই কাজ করে।

---

## ❓ সমস্যা হলে

| সমস্যা | সমাধান |
|---|---|
| APK ইনস্টল হচ্ছে না | আগের ভার্সন আনইনস্টল করুন, “Install unknown apps” allow করুন |
| ফাইল আপলোড কাজ করছে না | drawer → Permissions → Grant all |
| সাইট মোবাইল মোডে আটকে আছে | drawer → “Reset Site (fix stuck mobile)” |
| লোকাল সার্ভার খুলছে না | drawer → “Allow Insecure TLS (dev)” + `http://10.0.2.2` (emulator) / LAN IP |
| লগইন থাকছে না | cookies ক্লিয়ার করবেন না; “Clear Cache” শুধু ক্যাশে মোছে |

---

## 👤 ডেভেলপার

**[SiDi Digital](https://sidi.digital)** — web & WordPress development studio.

## 📜 লাইসেন্স

MIT — ব্যবহার, পরিবর্তন ও ডিস্ট্রিবিউশন সম্পূর্ণ ফ্রি।
