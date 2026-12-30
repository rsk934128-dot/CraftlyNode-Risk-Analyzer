# গিটহাব থেকে নোডঅডিট (NodeAudit) APK রিলিজ গাইড

এই প্রজেক্টে দুটি স্বয়ংক্রিয় GitHub Actions ওয়ার্কফ্লো যোগ করা হয়েছে:

- **`.github/workflows/ci.yml`** — `main`/`master` ব্রাঞ্চে পুশ বা PR হলে ইউনিট টেস্ট ও কম্পাইল যাচাই করে।
- **`.github/workflows/release-apk.yml`** — `v*` ট্যাগ পুশ করলে (যেমন `v1.0.0`) অথবা ম্যানুয়ালি চালালে টেস্ট রান করে, APK বিল্ড করে, `SHA256SUMS.txt` তৈরি করে এবং **GitHub Releases**-এ প্রকাশ করে।

---

## ১. রিলিজ সাইনিং Keystore তৈরি করুন (একবারই করতে হবে)

`app/build.gradle.kts`-এ `keyAlias = "upload"` কনফিগার করা আছে, তাই keystore তৈরির সময় অবশ্যই `-alias upload` ব্যবহার করবেন:

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

> **সতর্কতা:** `my-upload-key.jks` ফাইল এবং পাসওয়ার্ড কখনোই GitHub-এ কমিট করবেন না। এটি নিরাপদ জায়গায় ব্যাকআপ রাখুন।

---

## ২. Keystore-কে Base64-এ রূপান্তর করুন

- **Linux:**
  ```bash
  base64 -w 0 my-upload-key.jks
  ```
- **macOS:**
  ```bash
  base64 -i my-upload-key.jks | tr -d '\n'
  ```
- **Windows (PowerShell):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))
  ```

---

## ৩. GitHub Secrets যোগ করুন

আপনার GitHub রিপোজিটরিতে যান: **Settings → Secrets and variables → Actions → New repository secret**

নিচের ৩টি Secret যোগ করুন:

| Secret Name | মান (Value) |
| --- | --- |
| `KEYSTORE_BASE64` | ধাপ ২ থেকে পাওয়া এক-লাইনের Base64 টেক্সট |
| `STORE_PASSWORD` | Keystore তৈরির সময় দেওয়া keystore password |
| `KEY_PASSWORD` | `upload` alias-এর key password (সাধারণত একই) |

> **নোট:** এই ৩টি Secret এখনো যোগ না করলেও ওয়ার্কফ্লোটি আটকাবে না—`auto` মোডে এটি স্বয়ংক্রিয়ভাবে একটি `debug`-signed APK তৈরি করে দেবে যাতে আপনি আগে থেকেই টেস্ট করতে পারেন।

---

## ৪. নতুন APK রিলিজ প্রকাশ করুন

### পদ্ধতি ক: ট্যাগ পুশ করে (স্বয়ংক্রিয় রিলিজ)

```bash
git tag v1.0.0
git push origin v1.0.0
```

কয়েক মিনিটের মধ্যে GitHub-এর **Releases** পাতায় `NodeAudit-v1.0.0-release.apk` ও `SHA256SUMS.txt` যুক্ত হয়ে যাবে।

> নতুন ভার্সনের আগে `app/build.gradle.kts`-এ `versionCode` (যেমন `2`) ও `versionName` (যেমন `"1.1"`) আপডেট করে কমিট করলে ফোনে পুরোনো অ্যাপের উপর সরাসরি আপডেট ইনস্টল হবে।

### পদ্ধতি খ: ম্যানুয়ালি GitHub Actions থেকে

1. GitHub রিপোজিটরির **Actions** ট্যাবে যান।
2. বাঁ দিক থেকে **Release Android APK** নির্বাচন করুন।
3. **Run workflow** চাপুন → প্রয়োজন হলে ভার্সন লেবেল, মোড (`auto`/`release`/`debug`), ও **Publish as a GitHub Release** সিলেক্ট করে চালান।

---

## ৫. SHA-256 চেকসাম যাচাই (ঐচ্ছিক)

ডাউনলোড করা APK নিরাপদ কি না যাচাই করতে:

```bash
sha256sum -c SHA256SUMS.txt
```
