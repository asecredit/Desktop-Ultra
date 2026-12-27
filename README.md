# 🖥️ Desktop Ultra 3.3 — No. 6 · Pro Mastermind

**Android-এর জন্য ডেস্কটপ-ক্লাস ব্রাউজার** — সাথে WordPress ডেভেলপমেন্টের সব টুল।
তৈরি করেছে **[SiDi Digital](https://sidi.digital)**।

[![Build APK](https://github.com/asecredit/Desktop-Ultra/actions/workflows/build.yml/badge.svg)](https://github.com/asecredit/Desktop-Ultra/actions/workflows/build.yml)

---

## 📥 APK ডাউনলোড (Install)

| কী | লিংক |
|---|------|
| **সরাসরি APK (সবসময় নতুন)** | **[⬇ DesktopUltra-latest.apk](https://github.com/asecredit/Desktop-Ultra/releases/download/apk-latest/DesktopUltra-latest.apk)** |
| ভার্সন-পিন করা (3.3.0) | [DesktopUltra-3.3.0.apk](https://github.com/asecredit/Desktop-Ultra/releases/download/apk-latest/DesktopUltra-3.3.0.apk) |
| রিলিজ পেজ (ভেরিফিকেশন সহ) | https://github.com/asecredit/Desktop-Ultra/releases/latest |

**ইনস্টল করার নিয়ম**

1. উপরের লিংক থেকে `DesktopUltra-latest.apk` ফোনে ডাউনলোড করুন।
2. ফাইলটি ওপেন করুন → “Install unknown apps” Allow করুন (ব্রাউজার/ফাইল ম্যানেজারের জন্য)।
3. Install → Open। প্রথম স্ক্রিনে **Grant all** চাপুন (ক্যামেরা, মাইক, ফটো/ফাইল, নোটিফিকেশন)।
   পরে drawer → **Permissions** থেকেও দেওয়া যাবে।
4. অ্যাপ খুললেই **New Tab** পেজ আসবে — উপরের অ্যাড্রেস বারে সাইটের ঠিকানা লিখুন বা সার্চ করুন।

> ⚠️ আগের **1.2.0** ভার্সন ইনস্টল করা থাকলে একবার আনইনস্টল করে নিন (সাইনিং কি বদলেছে)।
> **2.0.0 → 3.1.0** — সব একই কি-তে সাইন হয়, তাই সরাসরি ইনস্টল/আপডেট হবে।

---

## 🤖 3.3 — DU-Bot (ক্যারেক্টার + ইমোশন) · Agent Lab (MCP) · বুকমার্ক টুলস

### 🐣 DU-Bot — অ্যানিমেশন বদলে ক্যারেক্টার
পুরোনো লোগো + ঘোরানো রিং বাদ। এখন **DU-Bot** নামের ক্যারেক্টার (ক্যানভাসে আঁকা ভেক্টর, `MascotView`), যার **৬টি ইমোশন**:

| ইমোশন | কোথায় | কী করে |
|---|---|---|
| **SURPRISED** | স্প্ল্যাশ শুরু | চোখ বড় গোল, মুখ গোল — "উঠে বসা" |
| **HAPPY** | স্প্ল্যাশ ০.৫ সেকেন্ড পর, পেজ লোড সফল | চোখ বাঁকা হাসি-আর্ক, গাল লাল, ছোট লাফ |
| **IDLE** | সাধারণ অবস্থা | ধীরে দোলে, প্রতি ~৩ সেকেন্ডে চোখ পিটপিট করে |
| **LOADING** | ফুল-স্ক্রিন লোডিং | চোখ ডানে-বাঁয়ে স্ক্যান, মাথার চারপাশে ৩টি ডট ঘোরে |
| **THINKING** | রিজার্ভ (ভাবার ভঙ্গি) | এক চোখ চিমটি, মাথার পাশে থট-বাবল |
| **ERROR** | পেজ লোড ফেল | চোখে ✕, মুখ বাঁকা — সাথে "Page could not be loaded" |

সবই `ValueAnimator`-এ লাইভ আঁকা — কোনো PNG/GIF নয়, যেকোনো সাইজে ঝকঝকে।

### 🧪 Agent Lab — MCP সার্ভার অ্যাক্সেস + ফুল ফ্রি এজেন্ট কনফিগার
drawer → **Agent Lab · MCP & configs** (৪২টি এন্ট্রি, ৪টি সেকশন):
1. **MCP servers (ফ্রি, ওপেন সোর্স)** — filesystem, git, fetch, memory, sequential-thinking, sqlite, brave-search, puppeteer, github, notion, postgres + রেজিস্ট্রি (Smithery, awesome-mcp-servers)। প্রতিটির **এক্সাক্ট কমান্ড** (long-press = কপি)।
2. **ফ্রি এজেন্টে MCP কানেক্ট** — Claude Desktop, Cline (VS Code), Cursor, Windsurf, VS Code Copilot, Continue.dev, n8n, Dify, OpenHands, Ollama — প্রতিটির **কনফিগ পাথ + JSON** (tap = ডকস, long-press = কপি)।
3. **Zero-cost স্ট্যাক** — Ollama+Continue (অফলাইন), Cline+ফ্রি 키, n8n সেলফ-হোস্ট, Dify sandbox, Langflow, Flowise, AgentGPT, Manus, Groq/OpenRouter/Gemini ফ্রি কী।
4. **Guides** — MCP spec, quickstart, Anthropic ব্লগ, prompt guide, OpenAI function calling, LangChain MCP adapter।

### 📦 GitHub রিপো (ট্রেনিং + মেকিং)
- **Training repos (১৫)**: freeCodeCamp, Odin Project, CS50, Full Stack Open, Developer Roadmaps, llm-course, LLMs-from-scratch, generative-ai-for-beginners, nanoGPT, fast.ai, ML-for-beginners, Awesome-LLM …
- **Start & ship repos (১৮)**: new repo, choosealicense, gitignore, README template, conventional commits, Actions starters, Pages, WordPress plugin/theme/block boilerplates, Next.js/Vite/Tailwind, MCP servers।
- `CATALOG_VERSION` বাড়ানো হয়েছে — পুরোনো ইনস্টলে নতুন ক্যাটাগরি **অটো-বুকমার্ক** হবে। New Tab-এ আলাদা **GitHub repos** টাইল সেকশন।

### 🔖 বুকমার্ক সেটিংস
Settings-এ নতুন ৪টি অপশন: **sort A→Z**, **remove duplicates**, **export / share JSON**, **delete all** (confirmation সহ)। মোট লাইব্রেরি: ১২২ web-dev + ২২৮ AI + ৪২ Agent Lab।

---

## 🖥️ 3.2 — ডেস্কটপ-অনলি (মোবাইল সাইট ব্লক) + ফ্রি AI শর্টকাট

| কী | বিস্তারিত |
|---|---|
| **🔒 ডেস্কটপ মোড লক** | সেটিংসে আর OFF করা যায় না — `Desktop mode: LOCKED ON`. মোবাইল মোড কোডপথ বন্ধ |
| **🚫 মোবাইল সাইট ব্লক** | তিন স্তরে: (১) UA সবসময় ডেস্কটপ (মোবাইল UA প্রিসেট বাদ), (২) `m.` `mobile.` `wap.` `touch.` `*.mobi` হোস্ট স্বয়ংক্রিয়ভাবে ডেস্কটপে রিরাইট, (৩) লোডের পর `viewport` 1280px-এ ফোর্স করা হয় — জবাবদিহি: `DesktopOnly.kt` |
| **↩️ রিডাইরেক্ট ধরা** | কোনো সাইট মোবাইল ভার্সনে পাঠাতে চাইলে `shouldOverrideUrlLoading` সেটা আবার ডেস্কটপে ফিরিয়ে দেয় |
| **🎬 Free AI video শর্টকাট (১৬)** | Google Flow (৫০ ক্রেডিট/দিন), Dreamina (১২০/দিন), PixVerse (৬০+৩০/দিন), Krea, Kling, Hailuo, Pika, Runway, Wan 2.2 (ওপেন সোর্স), LTX Studio, Vidu, Clipchamp, YouTube Create, Google Vids, HeyGen, Meta AI |
| **🤖 Free AI agent শর্টকাট (১৬)** | Manus (৩০০ ক্রেডিট/দিন), Flowith, AgentGPT, GenSpark, Coze, Dify (২০০ ফ্রি), n8n (সেলফ-হোস্ট = আনলিমিটেড), Make (১০০০ অপস/মাস), Activepieces, Zapier Agents, CrewAI, Langflow, OpenHands, Deep Research, Perplexity, Botpress |
| **📚 লাইব্রেরি** | AI টুলস এখন ১৬ ক্যাটাগরি / ২২৮ লিংক (`CATALOG_VERSION` — পুরোনো ইনস্টলে নতুন ক্যাটাগরি অটো-সিড হয়) |

> টুলগুলোর ফ্রি-টিয়ার তথ্য ডিসেম্বর ২০২৬-এর পাবলিক প্রাইসিং পেজ থেকে যাচাই করা।

---

## 🎯 3.1 — "No. 6" পলিশ (ইউজারের চোখে দেখে ঠিক করা)

> রিলিজ **No. 6** হিসেবে — টপ-৫ ব্রাউজারের ঠিক পরের জায়গাটা টার্গেট। "১১ নম্বর" আইডেন্টিটি বাদ।

| কী | বিস্তারিত |
|---|---|
| **ছোট, গোল ট্যাব চিপ** | নিচের বার আগের চেয়ে চিকন — চিপ প্যাডিং 12/5dp, ফন্ট 11.5sp, ＋ বাটন ছোট; ট্যাপে **রাউন্ড রিপল** অ্যানিমেশন |
| **গোল লোগো** | লোগো এখন নিখুঁত বৃত্তে মাস্ক করা (`logo_round`) — স্প্ল্যাশ, লোডিং ওভারলে, ড্রয়ার ও New Tab পেজে একই রাউন্ড মার্ক |
| **অ্যাড্রেস পিলে আর `desktopultra://newtab` নেই** | ইন্টারনাল পেজে পিল খালি থাকে → হিন্ট "Search or type site address" দেখায় |
| **সব পারমিশন অটো-গ্রান্ট** | প্রথম ওপেনেই সিস্টেমের সব পারমিশন ডায়ালগ एकসাথে আসে (ক্যামেরা/মাইক/ফটো/অডিও/নোটিফিকেশন/স্টোরেজ); কিছু বাকি থাকলে পরে আবার জিজ্ঞেস করে |
| **নতুন আইকন সেট** | নিজের ভেক্টর: refresh, tabs, star (আউটলাইন→সোনালি ফিল), pill ripple |
| **সেফ এরিয়া** | New Tab পেজে নিচে 92px সেফ প্যাডিং — কনটেন্ট আর ট্যাব বারের নিচে চাপা পড়ে না |

---

## 🚀 3.0 — Pro Mastermind (2027 সংস্করণ)

> আগের সবচেয়ে বড় সমস্যা ছিল: টুলবার ও ট্যাব-বার ৩.৫ সেকেন্ড পর নিজে নিজে **অদৃশ্য** হয়ে যেত।
> ফলে অ্যাড্রেস বারে লেখা যেত না, "+" (নতুন ট্যাব) চাপা যেত না, ট্যাব সুইচও হতো না।
> 3.0-তে ব্রাউজার-ক্রোম **কখনোই নিজে থেকে লুকায় না** — এটাই ছিল আসল বাগ।

| কী | বিস্তারিত |
|---|---|
| **স্থায়ী ক্রোম** | অ্যাড্রেস পিল, কন্ট্রোল, নিচের ট্যাব-বার সবসময় দৃশ্যমান। Immersive শুধু সিস্টেম বার হাইড করে |
| **⚡ বটম ট্যাব বার** | Edge-স্টাইল থাম্ব-ফ্রেন্ডলি ক্যাপসুল; অ্যাক্টিভ ট্যাব নিয়ন গ্রেডিয়েন্টে, long-press = ট্যাব বন্ধ, শেষে বড় **＋** |
| **🆕 নতুন ট্যাব** | ড্রয়ার, ＋ চিপ, ট্যাব বাটন (সুইচার) — তিন জায়গা থেকেই কাজ করে; ওপেন ট্যাব লিস্ট New Tab পেজেও |
| **⌨️ লেখা যায়** | অ্যাড্রেস পিল ট্যাপ → omnibox স্ক্রিন (নিজস্ব Activity), আগে WebView-এর ফোকাস ছাড়িয়ে দেওয়া হয় যাতে কীবোর্ডের সব কী ইনপুট ফিল্ডে যায় |
| **🌌 Pro Mastermind UI** | ডিপ-স্পেস প্যালেট (#05070E), নিয়ন #5B8CFF→#A16BFF, গ্লাস পিল/কার্ড, রাউন্ডেড ২২dp ক্রোম, ড্রয়ারে লোগো + “PRO MASTERMIND · 2027” |
| **⏳ স্ক্রিনে লোডিং অ্যানিমেশন** | ধীর পেজে পুরো স্ক্রিনে ঘোরানো রিং + পালসিং লোগো + পেজের নাম + লাইভ % |
| **⚡ পারফরম্যান্স** | ২৮৫টি বুকমার্ক সিড এখন **এক ডিস্ক-রাইটে, ব্যাকগ্রাউন্ড থ্রেডে** — প্রথম স্ক্রিন আর জমে যায় না |
| **📥 ১ মিলিয়ন লক্ষ্য** | Play Store লঞ্চ চেকলিস্ট: [`docs/PLAY-STORE.md`](docs/PLAY-STORE.md) (এখনই আপলোড নয়, কমপ্লিট হলে) |

---

## 🆕 2.2-এ নতুন (আগের ধাপ) (কীবোর্ড ফিক্স + AI রিসোর্স সেন্টার)

| কী | বিস্তারিত |
|---|---|
| **⌨️ কীবোর্ড — এবার পাকাপাকি ফিক্স** | অ্যাড্রেস বারে ট্যাপ করলেই এখন **পুরো স্ক্রিনের omnibox** খোলে — আলাদা উইন্ডো, `stateAlwaysVisible` soft-input mode, তাই কীবোর্ড **নিশ্চিত** খোলে (টুলবারের ভেতরের EditText-এ ফোকাস হারানোর সমস্যা আর নেই) |
| **omnibox extras** | সাজেশন (history + bookmarks + search), `.com` `https://` `/wp-admin` `localhost:8080` চিপ, `AI tools` চিপ, Go বাটন |
| **🎨 নতুন লোগো** | হাতে-আঁকা নিয়ন "DU" মনোগ্রাম লোগো — স্প্ল্যাশে স্প্রিং-ইন + হার্টবিট + ঘূর্ণায়মান রিং + breathing halo, New Tab পেজেও একই লোগো |
| **🔔 loading notification** | ধীর পেজ লোড হলে status bar-এ silent ongoing notification + progressbar; পেজ রেডি হলেই চলে যায় (Settings → `Loading notification: ON/OFF`) |
| **🗂️ New Tab-এ tab switch** | New Tab পেজে **Open tabs** গ্রিড — এক ট্যাপে অন্য ট্যাবে যাওয়া যায় |
| **🤖 AI tools & agents (১৯৬টি লিংক, ১৪ ক্যাটাগরি)** | Chat assistants, Coding agents & IDE, Agent frameworks, Automation/no-code agents, Image, Video & avatars, Audio/voice/music, Writing & research, APIs & model hubs, Local models (offline), RAG/vector/memory, MCP & agent tooling, Prompts & learning, WordPress AI |
| **মোট লাইব্রেরি** | ২৮৫টি লিংক — ৮৯ web-dev + ১৯৬ AI (drawer → Web dev tools / AI tools & agents, সার্চ করা যায়, long-press = bookmark) |

---

## 🆕 2.1-এ নতুন (আগের ধাপ)

| কী | বিস্তারিত |
|---|---|
| **অ্যানিমেটেড লোগো** | লঞ্চে **অ্যানিমেটেড স্প্ল্যাশ**: নিয়ন মনিটরের ফ্রেম trim-path দিয়ে আঁকা হয়, WordPress আর্ক + কমলা ডট পালস করে, পেছনে ঘুরতে থাকে নেইয়ন হ্যালো |
| **loading animation** | পেজ লোড হওয়ার সময় অ্যাড্রেস বারের পাশে ছোট লোগো ঘোরে (প্রোগ্রেস বারের সাথে) |
| **home animation** | New Tab পেজে ঘূর্ণায়মান হ্যালো + পালসিং "DU" গ্লিফ, টাইলগুলো fade-in, gradient নিয়ন থিম |
| **drawer logo** | drawer হেডারে অ্যানিমেটেড লোগো (ড্রয়ার খুললে পালস করে) |
| **⌨️ কীবোর্ড ফিক্স** | অ্যাড্রেস বারে ট্যাপ করলেই কীবোর্ড খোলে। আগে ইনপুট দেওয়ার ৩.৫ সেকেন্ড পর immersive mode টুলবার হাইড করে ফেলত → EditText ফোকাস হারিয়ে কীবোর্ড বন্ধ হয়ে যেত। এখন ফোকাস থাকা অবস্থায় টুলবার/কীবোর্ড কখনো হাইড হয় না |
| **🌐 Web dev tools** | **৭০+ কিউরেটেড লিংক** ৯ ক্যাটাগরিতে (Documentation, WordPress, Frameworks, Playgrounds, Converters, Performance/SEO, Design, Hosting/DevOps, Learning) — drawer → **Web dev tools**, সার্চ করা যায়, long-press = বুকমার্ক |
| **bookmark seed** | প্রথম রানে ওই সব লিংক অটো বুকমার্ক হয়ে যায় → New Tab-এ দেখা যায় |

---

## ✨ ব্রাউজার ফিচার (2.0 + 2.1)

**নেভিগেশন**
- **New Tab পেজ** — টপ সাইট (ভিজিট কাউন্ট অনুযায়ী), বুকমার্ক, রিসেন্ট হিস্ট্রি, সার্চ বক্স
- **Omnibox** — লিখতে লিখতেই সাজেশন (হিস্ট্রি + বুকমার্ক + “Search Google for …”), URL/সার্চ অটো-ডিটেক্ট
- **আনলিমিটেড ট্যাব** — ট্যাব স্ট্রিপ, ট্যাব সুইচার, long-press = ট্যাব বন্ধ
- **Incognito ট্যাব** — হিস্ট্রি/সেশন সেভ হয় না
- **Session restore** — অ্যাপ বন্ধ করে খুললেও ট্যাব ফিরে আসে
- Pull-to-refresh, immersive full-screen, auto-hiding toolbar

**স্পিড ও প্রাইভেসি**
- **Ad / tracker blocker** (≈120 হোস্ট, ইন-মেমরি, শূন্য লেটেন্সি) + কাউন্টার
- **Image block** (ডেটা সেভার), **Force dark** (algorithmic darkening — যেসব সাইটে ডার্ক মোড নেই সেগুলোতেও)
- Page zoom (75–175%), ক্যাশে/কুকি কন্ট্রোল

**পেজ টুলস**
- **Reader mode** (টেক্সট এক্সট্রাক্ট করে পরিষ্কার পড়া)
- **Find in page** — ম্যাচ কাউন্ট, next / prev
- **Save page** (HTML → শেয়ার), **Print / PDF**, **Copy link**, **Share**
- **View page source** + **JavaScript console** (পেজের console.log ধরে)
- **লিংকে long-press** → new tab / incognito / copy / share / download

**সেটিংস (drawer → Settings)**
- সার্চ ইঞ্জিন (Google, DuckDuckGo, Bing, Startpage, Yandex)
- **User agent প্রিসেট** — Desktop Chrome / Safari / Edge / Firefox / Googlebot / Android / iPad + **Custom UA**
- Desktop/mobile টগল, JavaScript, Cookies, Ad-block, Image block, Force dark, Zoom,
  Suggestions, Session restore, Immersive, Keep screen on, Insecure TLS, Home page
- **Per-site override** — কোনো একটা সাইটকে স্থায়ীভাবে ডেস্কটপ বা মোবাইল মোডে রাখা (drawer → Site settings)
- ব্রাউজিং ডেটা ক্লিয়ার

**ইতিহাস / বুকমার্ক / ডাউনলোড**
- History: সার্চ, রিমুভ, সব ক্লিয়ার
- Bookmarks: সার্চ, rename, delete, স্টার দিয়ে এক ট্যাপে যোগ/বাদ
- Downloads ম্যানেজার: প্রোগ্রেস, open, share (ফাইল যায় `Downloads/DesktopUltra/`-এ)

## 🧰 WordPress টুলস (আগের মতোই, এখন drawer → **WordPress shortcuts**)

Dashboard · Login · Plugins · Themes · Theme Editor · Plugin Editor · Media Library ·
Pages · Posts · Comments · Customizer · Users · Settings · Site Health — এক ট্যাপে।

- **Media uploads সত্যিই কাজ করে** — gallery + **camera capture** (FileProvider), multi-file
- **WP REST API ক্লায়েন্ট** (Application Password দিয়ে posts/pages list, draft create, delete)
- **App Lock** — biometric + PIN (SHA-256 হ্যাশ)
- Local dev: `10.0.2.2` / `localhost` ডিটেক্ট, cleartext + self-signed TLS সাপোর্ট

---

## 🔐 পারমিশন

প্রথম রানে **Grant all** ডায়ালগ; drawer → **Permissions** থেকেও যেকোনো সময়।

| পারমিশন | কেন |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | সাইট, REST API, লোকাল সার্ভার |
| `CAMERA`, `RECORD_AUDIO` | ছবি/ভিডিও তুলে WordPress-এ আপলোড, সাইটের camera permission |
| `READ_MEDIA_IMAGES/VIDEO/AUDIO` (13+), `READ_EXTERNAL_STORAGE` (≤12) | গ্যালারি থেকে আপলোড |
| `WRITE_EXTERNAL_STORAGE` (≤9) | পুরনো অ্যান্ড্রয়েডে ডাউনলোড |
| `POST_NOTIFICATIONS` | ডাউনলোড নোটিফিকেশন |
| `MANAGE_EXTERNAL_STORAGE` (ঐচ্ছিক) | “All files access” — যেকোনো ফাইল অ্যাটাচ |
| `USE_BIOMETRIC`, `USE_FINGERPRINT` | App lock |
| `VIBRATE`, `WAKE_LOCK` | ফিডব্যাক, ডাউনলোড চলাকালে |

---

## 🛠️ নিজে বিল্ড

```bash
git clone https://github.com/asecredit/Desktop-Ultra.git
cd Desktop-Ultra
./gradlew :app:assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease      # keystore/release.p12 দিয়ে সাইন হয়
```

- Android Studio → *Open* → Gradle sync → ▶ Run
- minSdk 24 (Android 7.0) · target/compileSdk 34 · AGP 8.2.2 · Kotlin 1.9.22 · JDK 17
- CI: প্রতিটি push-এ debug + signed release APK, `aapt2`/`apksigner` ভেরিফিকেশন,
  এবং `apk-latest` রিলিজে অটো আপলোড (একই সাইনিং কি, তাই আপডেট ইনস্টল সহজ)

---

## 📂 প্রজেক্ট স্ট্রাকচার

```
DesktopUltra/
├── keystore/release.p12             # স্থায়ী রিলিজ সাইনিং কি
├── .github/workflows/build.yml      # বিল্ড + ভেরিফাই + রিলিজ
└── app/src/main/
    ├── AndroidManifest.xml          # পারমিশন, FileProvider, সব Activity
    ├── res/                         # layout, menu, drawable, values(+bn), xml
    └── java/com/desktopultra/app/
        ├── SplashActivity.kt        # অ্যানিমেটেড লোগো স্প্ল্যাশ
        ├── OmniboxActivity.kt       # কীবোর্ড-নিশ্চিত ঠিকানা/সার্চ স্ক্রিন
        ├── UrlResolver.kt           # ইনপুট → URL/সার্চ
        ├── AiTools.kt               # ১৯৬টি AI টুল/এজেন্ট লিংক
        ├── LoadingNotifier.kt       # status-bar loading notification
        ├── MainActivity.kt          # ব্রাউজার: ট্যাব, omnibox, সাজেশন, শর্টকাট, আপলোড
        ├── DevTools.kt              # ৭০+ ওয়েব-ডেভ লিংকের লাইব্রেরি
        ├── WebToolsActivity.kt      # Web dev tools স্ক্রিন
        ├── UltraWebView.kt          # UA প্রিসেট, force-dark, zoom, cookies
        ├── NewTabPage.kt            # New Tab পেজ + JS bridge
        ├── HistoryStore.kt          # হিস্ট্রি + ভিজিট কাউন্ট (টপ সাইট)
        ├── BookmarkStore.kt         # বুকমার্ক
        ├── TabStore.kt              # সেশন রিস্টোর
        ├── SiteStore.kt             # per-site ডেস্কটপ/মোবাইল
        ├── AdBlocker.kt             # হোস্ট-ব্লকলিস্ট
        ├── Prefs.kt                 # সব সেটিংস + PIN হ্যাশ
        ├── PermissionHelper.kt      # সব রানটাইম পারমিশন
        ├── HistoryActivity.kt · BookmarksActivity.kt · DownloadsActivity.kt · SettingsActivity.kt
        ├── SourceActivity.kt · RestActivity.kt · LockActivity.kt
        ├── DownloadHelper.kt · ConsoleBridge.kt · Constants.kt · UltraApp.kt
```

---

## ❓ সমস্যা হলে

| সমস্যা | সমাধান |
|---|---|
| APK ইনস্টল হচ্ছে না | আগের 1.x আনইনস্টল করুন, “Install unknown apps” allow করুন |
| সাইট মোবাইল লেআউটে আসছে | drawer → **Desktop / mobile mode** বা **Site settings** → Force desktop |
| সাইট ভেঙে দেখাচ্ছে (ব্লক) | drawer → **Ad / tracker blocker** বন্ধ করে রিলোড |
| ফাইল আপলোড কাজ করছে না | drawer → Permissions → Grant all |
| লোকাল সার্ভার খুলছে না | Settings → **Allow insecure TLS** + `http://10.0.2.2` (emulator) বা LAN IP |
| ডার্ক মোড সাইট নষ্ট করছে | Settings → Force dark OFF |
| কীবোর্ড আসছে না | অ্যাড্রেস পিলে ট্যাপ করুন → omnibox স্ক্রিনে কীবোর্ড খুলবে (3.0-এ ক্রোম আর লুকায় না) |
| অ্যাড্রেস বার/ট্যাব হারিয়ে যাচ্ছে | 3.0-তে আর হয় না; তাও হলে Settings → Immersive OFF করুন |
| বুকমার্কগুলো খালি | drawer → Web dev tools → “Add every link to bookmarks” |

---

## 👤 ডেভেলপার

**[SiDi Digital](https://sidi.digital)** — web & WordPress development studio.

## 📜 লাইসেন্স

MIT — ব্যবহার, পরিবর্তন ও ডিস্ট্রিবিউশন সম্পূর্ণ ফ্রি।

> `keystore/release.p12` পাবলিক রিপোতে রাখা হয়েছে যাতে যে কেউ নিজের জন্য বিল্ড করলেও
> একই সিগনেচার পায় এবং আপডেট ইনস্টল করা যায়। ব্যক্তিগত ব্যবহারের জন্য ঠিক আছে;
> Play Store-এ পাবলিশ করতে চাইলে নিজের প্রাইভেট কি ব্যবহার করুন।
