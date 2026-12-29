# GitHub Actions ও Google Play Console অটো-ডেপ্লয় সেটআপ গাইড

এই প্রজেক্টে ৩টি GitHub Actions ওয়ার্কফ্লো যুক্ত করা আছে:

1. **Android CI (`.github/workflows/android-ci.yml`)**
   - `main` বা `master` ব্রাঞ্চে প্রতিবার কোড পুশ/PR হলেই স্বয়ংক্রিয়ভাবে **Unit Test** চালায় ও **Debug APK** বানিয়ে Artifacts-এ রাখে।
2. **Android Release & Play Console Deploy (`.github/workflows/android-release-play.yml`)**
   - `v*` ট্যাগ (যেমন `v2.1`) পুশ করলে বা GitHub-এর Actions ট্যাব থেকে ম্যানুয়ালি চালালে সাইনড **`.aab`**, **`.apk`**, এবং **`mapping.txt`** তৈরি করে, **GitHub Release** পাবলিশ করে এবং **Google Play Console**-এ (Internal / Alpha / Beta / Production) আপলোড করে।
3. **Bump Version & Create Release Tag (`.github/workflows/version-bump.yml`)**
   - Actions ট্যাব থেকে ১ ক্লিকে `versionName` আপডেট, `versionCode` অটো `+1`, বাংলা release notes আপডেট এবং ট্যাগ তৈরি করে।

---

## ১) GitHub Secrets সেটআপ (একবারই করতে হবে)

GitHub Repo → **Settings → Secrets and variables → Actions → New repository secret** এ নিচের সিক্রেটগুলো যোগ করুন:

| Secret নাম | কোথায় পাবেন / কী দেবেন |
| :--- | :--- |
| `RELEASE_KEYSTORE_BASE64` | আপনার `my-upload-key.jks` ফাইলের Base64 টেক্সট (নিচের কমান্ড দেখুন) |
| `STORE_PASSWORD` | upload keystore-এর store password |
| `KEY_PASSWORD` | `upload` key alias-এর password |
| `PLAY_STORE_SERVICE_ACCOUNT_JSON` | Google Play Console API সার্ভিস অ্যাকাউন্টের সম্পূর্ণ JSON কনটেন্ট |
| `WORKER_BASE_URL` | আপনার ডেপ্লয় করা Cloudflare Worker HTTPS URL *(ঐচ্ছিক — ডেপ্লয় না হওয়া পর্যন্ত খালি রাখলেও বিল্ড হবে)* |
| `RELEASE_PAT` | *(ঐচ্ছিক)* Fine-grained PAT (`Contents: Read and write`) — থাকলে Version Bump-এর পর Release ওয়ার্কফ্লো নিজে থেকেই চালু হবে |
| `GOOGLE_SERVICES_JSON` | *(ঐচ্ছিক)* যদি কখনো `app/google-services.json` repo থেকে সরিয়ে নেন |

### Keystore Base64 বের করার কমান্ড
- **Linux / macOS / Git Bash:**
  ```bash
  base64 -w 0 my-upload-key.jks > keystore.b64
  ```
  *(macOS হলে: `base64 -i my-upload-key.jks | tr -d '\n' > keystore.b64`)*
- **Windows PowerShell:**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Set-Content keystore.b64
  ```
`keystore.b64`-এর টেক্সটটি কপি করে `RELEASE_KEYSTORE_BASE64`-এ পেস্ট করুন এবং কাজ শেষে লোকাল `keystore.b64` ফাইলটি ডিলিট করুন। **কখনোই `.jks` বা `.json` ফাইল GitHub repo-তে কমিট করবেন না।**

---

## ২) Play Console Service Account JSON তৈরি

1. Google Play Console → **Users and permissions** → **Invite new users** এ আপনার Google Cloud Service Account ইমেইলটি যুক্ত করুন।
2. App permissions-এ **`পুকুরবন্ধু` (`com.aistudio.pukurbondhu.bnqkrx`)** সিলেক্ট করে অনুমতি দিন:
   - View app information and download bulk reports
   - Create, edit, and delete draft apps / releases
   - Release to testing tracks (Internal / Closed / Open) — এবং Production চাইলে Release to production
3. Google Cloud Console থেকে ওই Service Account-এর **JSON key** ডাউনলোড করে পুরো JSON-টি `PLAY_STORE_SERVICE_ACCOUNT_JSON` সিক্রেটে পেস্ট করুন।
4. **জরুরি:** Play Console API দিয়ে প্রথম রিলিজ আপলোড করার আগে **অন্তত প্রথম ১টি রিলিজ** Play Console-এ ম্যানুয়ালি আপলোড করা থাকতে হবে (আপনার `v2.0` ইতিমধ্যেই Internal Testing-এ আছে)।

---

## ৩) প্রতিদিনের ব্যবহার (কীভাবে নতুন ভার্সন বের করবেন)

1. লোকাল বা AI Studio থেকে কোড পরিবর্তন করে `main` ব্রাঞ্চে **Push** করুন → CI স্বয়ংক্রিয়ভাবে টেস্ট ও Debug APK বানাবে।
2. নতুন ভার্সন Play Console-এ দিতে চাইলে:
   - GitHub → **Actions → Bump Version & Create Release Tag → Run workflow** চাপুন → নতুন `version_name` (যেমন `2.1`) ও বাংলা release note লিখুন → চালান।
   - `RELEASE_PAT` দেওয়া থাকলে সঙ্গে সঙ্গেই **Android Release & Play Console Deploy** চালু হয়ে সাইনড AAB Play Console-এ আপলোড করবে।
   - অথবা সরাসরি লোকাল থেকে ট্যাগ পুশ করুন:
     ```bash
     git tag -a v2.1 -m "Release v2.1"
     git push origin v2.1
     ```
   - অথবা **Actions → Android Release & Play Console Deploy → Run workflow** থেকে `internal` / `alpha` / `beta` / `production` বেছে সরাসরি ডেপ্লয় করুন।
