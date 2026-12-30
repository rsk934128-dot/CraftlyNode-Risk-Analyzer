<div align="center">

  <img src="app/src/main/res/drawable/ic_nodeaudit_fg_1798646843259.jpg" alt="NodeAudit Logo" width="96" style="border-radius: 20px;" />

  # নোডঅডিট (NodeAudit)

  **১০০% অফলাইন P2P এআই ঝুঁকি যাচাই, ডিসিশন অডিট ও বিদ্যুৎ খরচ বিশ্লেষণ স্যুট**

  [![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024--37)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
  [![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
  [![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
  [![Offline First](https://img.shields.io/badge/Mode-100%25%20Offline-0EA5E9?style=for-the-badge&logo=shield&logoColor=white)](#প্রাইভেসি-ও-অফলাইন-নীতি)

  <p align="center">
    <a href="#-মূল-বৈশিষ্ট্যসমূহ">বৈশিষ্ট্যসমূহ</a> •
    <a href="#-স্ক্রিনশট-গ্যালারি">স্ক্রিনশট</a> •
    <a href="#-আর্কিটেকচার-ও-প্রযুক্তি">প্রযুক্তি</a> •
    <a href="#-বিল্ড-ও-টেস্ট">বিল্ড ও টেস্ট</a> •
    <a href="docs/GITHUB_RELEASE_GUIDE_BN.md">APK রিলিজ গাইড</a>
  </p>

  <br />

  <img src="app/src/main/res/drawable/img_p2p_hero_1798646842791.jpg" alt="NodeAudit Hero Banner" width="100%" />

</div>

---

## পরিচিতি

**নোডঅডিট (NodeAudit)** হলো একটি আধুনিক, বাংলা-বান্ধব ও সম্পূর্ণ অফলাইন Android অ্যাপ্লিকেশন যা কোনো P2P ডিস্ট্রিবিউটেড এআই কম্পিউট বা DePIN পাইলটে (যেমন **Craftly Robot, Petals, Hivemind, Salad, Vast.ai, io.net**) যুক্ত হওয়ার আগে আপনাকে তথ্যভিত্তিক সিদ্ধান্ত নিতে সাহায্য করে।

এটি ক্লাউড অ্যাকাউন্ট বা লগইন ছাড়াই আপনার ডিভাইসে সব প্রোফাইল, নোট, প্রমাণ স্ক্রিনশট, ক্যালকুলেশন ও অডিট ইতিহাস সংরক্ষণ করে।

---

## ✨ মূল বৈশিষ্ট্যসমূহ

### 🏠 ১. ডিসিশন ড্যাশবোর্ড (`হোম`)
- **এক-নজরে সিদ্ধান্ত ব্যাজ:** প্রস্তুতি স্কোর, ঝুঁকিপূর্ণ প্রশ্ন ও আর্থিক ব্যালেন্স মিলিয়ে স্বয়ংক্রিয় রায় (*সতর্কভাবে বিবেচনাযোগ্য / আরও যাচাই প্রয়োজন / উচ্চ ঝুঁকি*)।
- **করণীয় শীর্ষ ৩ পদক্ষেপ ইঞ্জিন:** ১০০% অফলাইন রুল-ভিত্তিক পরামর্শ যা সবচেয়ে জরুরি ঝুঁকি, ব্রেক-ইভেন গ্যাপ, থার্মাল চাপ বা ব্যাকআপ রিমাইন্ডার তুলে ধরে।
- **গাইডেড অডিট উইজার্ড:** ৪টি সহজ ধাপে নতুন প্ল্যাটফর্ম ও হার্ডওয়্যার দ্রুত মূল্যায়ন।
- **হোম স্ক্রিন উইজেট:** ফোনের হোম স্ক্রিনে সরাসরি সক্রিয় প্রোফাইলের প্রস্তুতি স্কোর, সিদ্ধান্ত ও মাসিক খরচ দেখার নেটিভ উইজেট।
- **ব্যাকআপ রিমাইন্ডার ব্যাজ:** ৭ দিনের বেশি সময় JSON ব্যাকআপ না নেওয়া হলে সতর্কতা।

### 🔬 ২. আর্কিটেকচার ল্যাব ও সিমুলেটর (`ল্যাব`)
- **ইন্টারেক্টিভ পাইপলাইন সিমুলেটর:** ৩–৬ লেয়ারের সিকোয়েনশিয়াল নোড, **Healthy / Straggler / Dropped** সাইকেল, ব্যাকআপ ফেইলওভার সুইচ ও লাইভ লেটেন্সি স্পার্কলাইন চার্ট।
- **৪টি মূল কারিগরি দুর্বলতার ডিপ-ডাইভ:** Memory Bandwidth Bottleneck, Straggler Effect, Fault Tolerance ও Security/Isolation বিশ্লেষণ।
- **বাস্তব লেটেন্সি প্রয়োগ:** ডায়াগনস্টিকস থেকে মাপা আসল TCP RTT সরাসরি সিমুলেটরে ব্যবহারের সুবিধা।

<div align="center">
  <img src="app/src/main/res/drawable/img_architecture_pipeline_1798646842600.jpg" alt="P2P Pipeline Architecture Illustration" width="90%" />
  <br />
  <sub><em>P2P সিকোয়েনশিয়াল ইনফারেন্স পাইপলাইন বিশ্লেষণ ও Straggler/Dropout সিমুলেশন</em></sub>
</div>

### ✅ ৩. স্মার্ট চেকলিস্ট ও প্রমাণ সংরক্ষণ (`চেকলিস্ট`)
- **৫টি বিভাগ ও কাস্টম প্রশ্ন:** নিজস্ব যাচাই প্রশ্ন যোগ, সম্পাদনা ও মুছে ফেলার সুবিধা।
- **৪-ধাপ স্ট্যাটাস:** `যাচাই বাকি` → `যাচাইকৃত` → `ঝুঁকিপূর্ণ` → `প্রযোজ্য নয় (N/A)` (N/A আইটেম স্কোরের হর থেকে বাদ যায়)।
- **ক্যাটাগরি ওজন টিউনিং:** প্রতিটি বিভাগের গুরুত্ব `0.5x`–`2.0x` স্কেলে সমন্বয় করুন।
- **স্ক্রিনশট প্রমাণ (Zero-Permission Photo Picker):** যেকোনো প্রশ্নে প্রমাণ হিসেবে ছবি যুক্ত, থাম্বনেইল দেখা ও ফুল-স্ক্রিন প্রিভিউ।
- **অডিট ইতিহাস ও ট্রেন্ড চার্ট:** সময়ভিত্তিক স্ন্যাপশট সংরক্ষণ ও প্রস্তুতি স্কোরের গ্রাফ।

### ⚡ ৪. খরচ, স্ল্যাব ও ব্রেক-ইভেন ক্যালকুলেটর (`হিসাব`)
- **BDT / USD সমর্থন ও হার্ডওয়্যার প্রিসেট:** মিনি পিসি থেকে ওয়ার্কস্টেশন (45W–500W) এবং সরাসরি সংখ্যা লিখে এডিটের সুবিধা।
- **বাংলাদেশ স্ল্যাব-ভিত্তিক বিদ্যুৎ হিসাব:** বাসার বর্তমান মাসিক ব্যবহারের উপর ভিত্তি করে আনুমানিক BERC প্রগতিশীল স্ল্যাবে অতিরিক্ত নোড বিল ও কার্যকর গড় দর।
- **8h / 12h / 24h তুলনামূলক ম্যাট্রিক্স:** পাশাপাশি মাসিক kWh, মোট খরচ, নিট ব্যালেন্স ও থার্মাল স্কোর।
- **১২ মাসের ক্রমপুঞ্জিত চার্ট ও Depreciation:** হার্ডওয়্যার ক্ষয়সহ ব্রেক-ইভেন পয়েন্ট ভিজ্যুয়ালাইজেশন।

### 🛠️ ৫. ডায়াগনস্টিকস, DePIN ডিরেক্টরি ও টুলকিট (`টুলস`)
- **ডিভাইস ডায়াগনস্টিকস:** রিয়েল ব্যাটারি তাপমাত্রা/চার্জ/হেলথ, RAM, CPU কোর, স্টোরেজ ও নেটওয়ার্ক টাইপ।
- **মাল্টি-হোস্ট লেটেন্সি বেঞ্চমার্ক:** `1.1.1.1`, `8.8.8.8`, `cloudflare.com`-এ বাস্তব TCP RTT, Jitter ও Packet Loss তুলনামূলক চার্ট।
- **DePIN প্ল্যাটফর্ম ডিরেক্টরি:** Craftly Robot, Petals, Hivemind, Salad, Vast.ai ও io.net—এক ক্লিকেই নতুন অডিট প্রোফাইল তৈরি।
- **হার্ডেনিং গাইড ও বাংলা-ইংরেজি গ্লোসারি:** কপিযোগ্য Docker/Firewall/VLAN কমান্ড এবং সার্চযোগ্য টেক শব্দকোষ।
- **অফলাইন JSON ব্যাকআপ ও রিস্টোর (Merge/Replace):** শেষ ব্যাকআপের সময় ও সুরক্ষা স্ট্যাটাসসহ।

### 📤 রিপোর্ট এক্সপোর্ট ও গ্লোবাল সার্চ
- **গ্লোবাল অনুসন্ধান:** প্রোফাইল, চেকলিস্ট, দুর্বলতা, প্ল্যাটফর্ম, হার্ডেনিং গাইড ও গ্লোসারিতে দ্রুত অনুসন্ধান।
- **একাধিক এক্সপোর্ট ফরম্যাট:** চার্টসহ **A4 PDF** (ইন-অ্যাপ লাইভ প্রিভিউসহ), **Markdown (`.md`)** এবং Excel-বান্ধব UTF-8 BOM সহ **CSV (`.csv`)**।
- **অ্যাডাপটিভ UI:** ফোন ও ট্যাবলেট (`>= 840.dp` দুই-প্যানেল লেআউট), ডার্ক/লাইট থিম, `Noto Sans Bengali` ও `JetBrains Mono` ফন্ট এবং হ্যাপটিক ফিডব্যাক।

---

## 📸 স্ক্রিনশট গ্যালারি

> এই ফোল্ডারে (`docs/images/`) আপনার ফোনের স্ক্রিনশটগুলো আপলোড করে নিচের কমেন্ট করা অংশটি চালু (`<!--` ও `-->` মুছে) দিলেই GitHub-এ সুন্দর গ্যালারি হিসেবে দেখা যাবে। বিস্তারিত জানতে [`docs/images/README.md`](docs/images/README.md) দেখুন।

<!--
| হোম ড্যাশবোর্ড | ল্যাব ও সিমুলেটর | চেকলিস্ট ও প্রমাণ | ক্যালকুলেটর ও স্ল্যাব | টুলস ও বেঞ্চমার্ক |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/images/home.png" width="180" alt="Home Screen" /> | <img src="docs/images/lab.png" width="180" alt="Architecture Lab" /> | <img src="docs/images/checklist.png" width="180" alt="Checklist" /> | <img src="docs/images/calculator.png" width="180" alt="Calculator" /> | <img src="docs/images/tools.png" width="180" alt="Tools & Diagnostics" /> |
-->

---

## 🏗️ আর্কিটেকচার ও প্রযুক্তি

| স্তর | প্রযুক্তি / লাইব্রেরি |
| --- | --- |
| **ভাষা ও UI** | Kotlin `2.4.21`, Jetpack Compose (BOM `2026.06.01`), Material Design 3 |
| **আর্কিটেকচার** | MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) |
| **লোকাল স্টোরেজ** | Jetpack DataStore Preferences + বিল্ট-ইন `org.json` সিরিয়ালাইজেশন |
| **মিডিয়া ও রিপোর্ট** | Coil Compose, Zero-Permission Photo Picker (`PickVisualMedia`), Android `PdfDocument` / `PdfRenderer`, RFC-4180 CSV |
| **উইজেট ও অ্যাক্সেসিবিলিটি** | Native `AppWidgetProvider` (`RemoteViews`), Edge-to-Edge, `48.dp` মিনিমাম টাচ টার্গেট |
| **টাইপোগ্রাফি** | Bundled `Noto Sans Bengali` & `JetBrains Mono` |
| **টেস্টিং** | JUnit 4, Kotlinx Coroutines Test, Robolectric `4.16.1` |
| **বিল্ড ও CI/CD** | Gradle `9.3.1`, AGP `9.1.1`, Temurin JDK `21`, GitHub Actions |

### প্রজেক্ট স্ট্রাকচার

```text
app/src/main/java/com/example/
├── MainActivity.kt               # Edge-to-edge এন্ট্রি পয়েন্ট
├── data/                         # মডেল, DataStore রিপোজিটরি, DePIN ডিরেক্টরি ও কনটেন্ট
├── ui/
│   ├── NodeAuditApp.kt           # অ্যাডাপটিভ শেল, সার্চ, শেয়ার ও Photo Picker
│   ├── NodeAuditViewModel.kt     # স্টেট ম্যানেজমেন্ট ও সিমুলেটর লুপ
│   ├── screens/                  # Home, Architecture, Checklist, Calculator, Tools
│   ├── components/               # চার্ট, সিমুলেটর, শিট, অ্যাকশন প্ল্যান ও স্ল্যাব কার্ড
│   └── theme/                    # Material 3 কালার স্কিম, টাইপোগ্রাফি ও শেপ
├── util/                         # Tariff, RiskEngine, Diagnostics, Probe, ReportExporter
└── widget/                       # NodeAuditWidgetProvider (হোম স্ক্রিন উইজেট)
```

---

## 🔒 প্রাইভেসি ও অফলাইন নীতি

- অ্যাপটি **১০০% অফলাইন** — কোনো ক্লাউড ডাটাবেস, অ্যানালিটিক্স, বিজ্ঞাপন বা লগইন নেই।
- শুধু **রিয়েল নেটওয়ার্ক লেটেন্সি টেস্ট (TCP RTT/Jitter)** চালানোর জন্য `INTERNET` ও `ACCESS_NETWORK_STATE` পারমিশন ব্যবহার করা হয়।
- ছবি সংযুক্ত করতে ব্রড স্টোরেজ পারমিশনের বদলে Android-এর জিরো-পারমিশন **Photo Picker** ব্যবহার করা হয়।

---

## 🧪 বিল্ড ও টেস্ট

```bash
# ইউনিট ও Robolectric টেস্ট চালান
./gradlew :app:testDebugUnitTest

# Debug APK তৈরি করুন
./gradlew :app:assembleDebug
```

**গিটহাব থেকে APK রিলিজ:**
- `main`/`master` ব্রাঞ্চে পুশ বা PR হলে `.github/workflows/ci.yml` স্বয়ংক্রিয়ভাবে টেস্ট ও কম্পাইল যাচাই করে।
- `v1.0.0`-এর মতো ট্যাগ পুশ করলে `.github/workflows/release-apk.yml` APK বিল্ড করে `SHA256SUMS.txt`-সহ **GitHub Releases**-এ প্রকাশ করে।
- বিস্তারিত Keystore ও GitHub Secrets সেটআপ দেখতে পড়ুন: **[`docs/GITHUB_RELEASE_GUIDE_BN.md`](docs/GITHUB_RELEASE_GUIDE_BN.md)**।

---

<div align="center">
  <sub>Made with Kotlin &amp; Jetpack Compose • Application ID: <code>com.aistudio.nodeaudit.kxmrtz</code></sub>
</div>
