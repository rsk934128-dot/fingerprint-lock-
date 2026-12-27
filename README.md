<div align="center">

<img src="app/src/main/res/drawable/ic_launcher_art.jpg" alt="Fingerprint Lock Icon" width="110" style="border-radius:24px;" />

# 🔐 ফিঙ্গারপ্রিন্ট লক (Fingerprint Lock)

**ভার্চুয়াল ইন-ডিসপ্লে ফিঙ্গারপ্রিন্ট লক, সিমুলেটেড বায়োমেট্রিক স্ক্যানার, কাস্টম হ্যাপটিক প্যাটার্ন ও AES-256 প্রাইভেট ভল্ট**

*A sleek virtual in-display fingerprint lock screen, simulated biometric scanner, custom haptic vibration studio, and encrypted private vault built for Android devices without hardware screen sensors.*

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Encryption](https://img.shields.io/badge/Security-AES--256--GCM-00E5FF?style=for-the-badge)
![Cloud](https://img.shields.io/badge/Cloud-Firebase%20Firestore-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Release](https://img.shields.io/badge/Release-GitHub%20Actions%20APK-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)

<br />

<img src="docs/images/hero_banner.jpg" alt="Fingerprint Lock Hero Banner" width="100%" />

</div>

---

## 🌟 অ্যাপ সম্পর্কে (Overview)

**ফিঙ্গারপ্রিন্ট লক** এমন সব অ্যান্ড্রয়েড ফোনের জন্য তৈরি, যেগুলোতে ফিজিক্যাল ইন-ডিসপ্লে ফিঙ্গারপ্রিন্ট সেন্সর নেই। এতে ফ্ল্যাগশিপ ফোনের মতো **অপটিক্যাল লাইট বুস্ট**, **গোপন আনলক কম্বিনেশন**, **সিমুলেটেড বায়োমেট্রিক HUD**, **কাস্টম হ্যাপটিক ভাইব্রেশন প্যাটার্ন**, **ইন্ট্রুডার সেলফি** এবং **এনক্রিপ্টেড প্রাইভেট ভল্ট** (লোকাল ও ক্লাউড ব্যাকআপসহ) একসাথে যুক্ত করা হয়েছে।

> **স্বচ্ছতা নোট (Transparency Note):** এটি একটি **ভার্চুয়াল / সিমুলেটেড** ইন-ডিসপ্লে স্ক্যানার অ্যাপ। এটি কোনো হার্ডওয়্যার বায়োমেট্রিক সেন্সর দাবি করে না; বরং সিক্রেট হোল্ড টাইমিং, ট্যাপ+হোল্ড কম্বিনেশন, SHA-256 হ্যাশড PIN এবং রিকভারি প্রশ্নের মাধ্যমে আপনার ভল্ট ও স্ক্রিন সুরক্ষিত রাখে।

---

## ✨ প্রধান ফিচারসমূহ (Key Features)

### 1. 🖐️ সিমুলেটেড বায়োমেট্রিক স্ক্যানিং ও কাস্টম হ্যাপটিক প্যাটার্ন

<div align="center">
  <img src="docs/images/haptic_waves.jpg" alt="Biometric Simulation and Custom Haptic Waveforms" width="100%" />
</div>

<br />

স্ক্যানের সময় আসল ইন-ডিসপ্লে ফোনের অনুভূতি দিতে যুক্ত রয়েছে লাইভ **Biometric Telemetry HUD** এবং **৬টি কাস্টম হ্যাপটিক ভাইব্রেশন প্যাটার্ন**:

| ফিচার | বিবরণ |
| :--- | :--- |
| **সিমুলেটেড বায়োমেট্রিক HUD** | স্ক্যান চলাকালীন ধাপে ধাপে স্ট্যাটাস (*Optical capture → Mapping ridges → Verifying minutiae → Simulated match!*), লাইভ শতাংশ ও রিজ কাউন্টার (`0/48` – `48/48`) |
| **অ্যানিমেটেড মিনুটিয়া পয়েন্ট** | স্ক্যানারের রিজের ওপর প্রগ্রেস অনুযায়ী একে একে জ্বলে ওঠা টার্গেট লক-অন নোড ও লেজার সুইপ |
| **৬টি হ্যাপটিক প্যাটার্ন** | `Ultrasonic`, `Heartbeat`, `Ramp Up`, `Ripple`, `Click` এবং সম্পূর্ণ কাস্টমাইজযোগ্য `Custom Pulse` |
| **কাস্টম পালস টিউনার** | নিজের মতো **পালস সংখ্যা (১–৪)**, **স্থায়িত্ব (২০–১২০ মি.সে.)**, **বিরতি (৩০–১৮০ মি.সে.)** ও **তীব্রতা** নির্ধারণ |
| **লাইভ ওয়েভফর্ম প্রিভিউ** | সেটিংস ও লক স্ক্রিন—দুই জায়গাতেই রিয়েল-টাইম ভাইব্রেশন ওয়েভফর্ম অ্যানিমেশন |
| **৩টি সাউন্ড প্রিসেট** | `Sci-Fi`, `Glass` এবং `Pulse` অডিও ফিডব্যাক |

---

### 2. 🔒 স্মার্ট আনলক ও মাল্টি-লেয়ার নিরাপত্তা

- **৩টি আনলক পদ্ধতি:**
  - **Easy Hold:** রিং পূর্ণ হওয়া পর্যন্ত আঙুল ধরে রাখলেই আনলক।
  - **Secret Beat:** নির্দিষ্ট গোপন পালসে (১, ২ বা ৩) আঙুল ছাড়লে তবেই খুলবে।
  - **Tap + Hold:** হোল্ড করার আগে গোপন ট্যাপ কম্বিনেশন (১–৩ ট্যাপ)।
- **৪-সংখ্যার ব্যাকআপ PIN:** সল্টেড `SHA-256` হ্যাশ দ্বারা সুরক্ষিত।
- **নিরাপত্তা প্রশ্ন রিকভারি:** PIN ভুলে গেলে নিরাপদে রিসেট করার সুবিধা।
- **৩০ সেকেন্ড কুলডাউন লকআউট:** পরপর ৩ বার ভুল চেষ্টায় স্বয়ংক্রিয় কুলডাউন ও সতর্কবার্তা।
- **ইন্ট্রুডার সেলফি (Front Camera):** পরপর ৩ বার ভুল আনলক চেষ্টায় নীরবে ছবি তুলে ভল্টে সংরক্ষণ (Camera অনুমতিসাপেক্ষে)।
- **দ্রুত ডাবল-ট্যাপ লক:** অ্যাপের খালি জায়গায় ডাবল-ট্যাপ করলেই তৎক্ষণাৎ লক।
- **লক স্ক্রিন শর্টকাট ও অপটিক্যাল লাইট বুস্ট:** নিচে ফ্ল্যাশলাইট ও ক্যামেরা শর্টকাট এবং আঙুল ধরলে স্ক্যানারের নিচে উজ্জ্বল অপটিক্যাল আলো।

---

### 3. 🛡️ প্রাইভেট ভল্ট এবং এনক্রিপ্টেড ব্যাকআপ (Local & Cloud)

<div align="center">
  <img src="docs/images/vault_security.jpg" alt="Encrypted Private Vault and Cloud Backup" width="100%" />
</div>

<br />

| ভল্ট ও ব্যাকআপ সুবিধা | বিবরণ |
| :--- | :--- |
| **নোট ও ক্যাটাগরি** | সার্চ, ফিল্টার ও ক্যাটাগরিসহ (*Personal, Finance, Work, Other*) গোপন নোট সংরক্ষণ |
| **পাসওয়ার্ড কার্ড** | সার্ভিস, ইউজারনেম ও গোপন পাসওয়ার্ড এক-ট্যাপে কপি ও নিরাপদ সংরক্ষণ |
| **গোপন ছবি ও অ্যালার্ট** | Zero-permission Android Photo Picker দিয়ে ব্যক্তিগত ছবি আমদানি ও ইন্ট্রুডার ছবি পর্যবেক্ষণ |
| **লোকাল `.fpvault` ব্যাকআপ** | `PBKDF2WithHmacSHA256` (50,000 iterations) + `AES-256-GCM` এনক্রিপ্টেড ফাইলে এক্সপোর্ট ও মার্জ-রিস্টোর |
| **অটো ক্লাউড ব্যাকআপ** | Google Sign-In (`Credential Manager`) + `Firebase Firestore` এন্টারপ্রাইজ স্টোরেজে জিরো-নলেজ এনক্রিপ্টেড সিঙ্ক |

---

### 4. 🎨 থিম, ক্লক স্টাইল ও বিল্ট-ইন OLED ওয়ালপেপার গ্যালারি

- **৪টি স্ক্যানার অ্যানিমেশন থিম:** `Cyber Cyan`, `Solar Gold`, `Emerald Pulse`, `Cosmic Violet`
- **৩টি ক্লক স্টাইল:** `Bold Digital`, `Stacked OLED`, `Minimal Analog`
- **AOD ডিম মোড ও কাস্টম বার্তা:** রাতের জন্য লো-গ্লো ডার্ক মোড, চার্জিং রিং, ভাসমান কণা ও নিজের নাম/জরুরি বার্তা
- **দ্বিভাষিক সাপোর্ট (Bilingual):** সম্পূর্ণ **বাংলা** ও **English** ইন্টারফেস

#### বিল্ট-ইন ওয়ালপেপারসমূহ (Built-in Wallpapers)

| 🌌 Aurora | ⚡ Cyber | 🌠 Nebula | 💚 Emerald |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable/img_wall_aurora.jpg" alt="Aurora Wallpaper" width="190" /> | <img src="app/src/main/res/drawable/img_wall_cyber.jpg" alt="Cyber Wallpaper" width="190" /> | <img src="app/src/main/res/drawable/img_wall_nebula.jpg" alt="Nebula Wallpaper" width="190" /> | <img src="app/src/main/res/drawable/img_wall_emerald.jpg" alt="Emerald Wallpaper" width="190" /> |

> গ্যালারি থেকে নিজের যেকোনো ছবিও কাস্টম ওয়ালপেপার হিসেবে ব্যবহার করা যাবে।

---

## 🛠️ টেক স্ট্যাক ও আর্কিটেকচার (Tech Stack)

- **ভাষা ও UI:** Kotlin, Jetpack Compose, Material Design 3 (Edge-to-Edge, Adaptive `NavigationBar` / `NavigationRail`)
- **স্টেট ও আর্কিটেকচার:** MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`)
- **লোকাল স্টোরেজ:** Jetpack DataStore (Preferences), AES-256-GCM encrypted files
- **ক্লাউড ও অথেনটিকেশন:** Firebase Authentication (Google Sign-In via Jetpack `CredentialManager`) & Cloud Firestore
- **অ্যান্ড্রয়েড এপিআই:** `VibratorManager` / `VibrationEffect.createWaveform`, `ToneGenerator`, `Camera2` (Torch), `CameraX` (Intruder Selfie), `ActivityResultContracts.PickVisualMedia`
- **ফন্ট:** Noto Sans Bengali, Space Grotesk, Plus Jakarta Sans

---

## 📂 প্রজেক্ট স্ট্রাকচার (Project Structure)

```text
.
├── .github/workflows/
│   └── android-release.yml              # Automated GitHub Actions APK release workflow
├── docs/
│   └── images/                          # README showcase banners
│       ├── hero_banner.jpg
│       ├── haptic_waves.jpg
│       └── vault_security.jpg
├── app/src/main/
│   ├── java/com/example/
│   │   ├── MainActivity.kt              # Edge-to-edge shell & adaptive navigation
│   │   ├── model/LockModels.kt          # Models, themes, unlock modes & HapticPattern
│   │   ├── data/
│   │   │   ├── LockPreferencesRepository.kt
│   │   │   ├── VaultRepository.kt       # AES-256 local vault & .fpvault backup
│   │   │   └── CloudBackupRepository.kt # Zero-knowledge Firestore sync
│   │   ├── ui/
│   │   │   ├── LockViewModel.kt
│   │   │   ├── components/              # FingerprintScannerCanvas, HapticPatternWaveform, etc.
│   │   │   └── screens/                 # Home, Vault, Themes, Settings, LockScreenOverlay
│   │   └── util/                        # FeedbackHelper, SecurityUtils, LocalizedStrings
│   └── res/drawable/                    # App icon art & 4 built-in OLED wallpapers
├── firestore.rules                      # Zero-trust per-user Firestore security rules
└── README.md
```

---

## 🚀 বিল্ড ও ব্যবহার (Getting Started)

1. প্রজেক্টটি **Android Studio**-তে ওপেন করুন।
2. Gradle সিঙ্ক সম্পন্ন হলে যেকোনো Android ডিভাইস বা এমুলেটরে রান করুন:
   ```bash
   ./gradlew :app:assembleDebug
   ```
3. *(ঐচ্ছিক — ক্লাউড ব্যাকআপের জন্য)* আপনার Firebase প্রজেক্টের `google-services.json` এবং `firestore.rules` যুক্ত করুন।
4. প্রথমবার ওপেন করে পছন্দমতো **৪-সংখ্যার ব্যাকআপ PIN**, **নিরাপত্তা প্রশ্ন**, **থিম** ও **হ্যাপটিক প্যাটার্ন** সেট করে নিন।

---

## 📦 গিটহাব থেকে APK রিলিজ করার নিয়ম (GitHub APK Release)

এই প্রজেক্টে `.github/workflows/android-release.yml` অটোমেটেড ওয়ার্কফ্লো যুক্ত করা হয়েছে।

### ১) ট্যাগ পুশ করে স্বয়ংক্রিয় রিলিজ
যেকোনো `v*` ট্যাগ পুশ করলেই GitHub Actions স্বয়ংক্রিয়ভাবে APK বিল্ড করে `.sha256` চেকসামসহ **GitHub Releases**-এ পাবলিশ করবে:
```bash
git tag v1.0.0
git push origin v1.0.0
```

### ২) ম্যানুয়ালি APK বিল্ড (Actions ট্যাব থেকে)
1. GitHub রিপোজিটরির **Actions → Android APK Release → Run workflow**-এ যান।
2. চাইলে `version_tag` (যেমন `v1.0.0`) দিন — এতে সরাসরি Release তৈরি হবে; ফাঁকা রাখলে **Artifacts** হিসেবে APK ডাউনলোড করতে পারবেন।
3. `build_type` ডিফল্ট `auto` রাখুন (সাইনড সিক্রেট থাকলে `release`, না থাকলে ইনস্টলযোগ্য `debug` APK তৈরি হবে)।

### ৩) প্রোডাকশন সাইনড রিলিজের জন্য ঐচ্ছিক GitHub Secrets
Repository **Settings → Secrets and variables → Actions**-এ নিচের সিক্রেটগুলো যোগ করুন (`keyAlias`: `upload`):

| Secret নাম | বিবরণ |
| :--- | :--- |
| `KEYSTORE_BASE64` | আপনার `my-upload-key.jks` ফাইলের Base64 টেক্সট |
| `STORE_PASSWORD` | কীস্টোর পাসওয়ার্ড |
| `KEY_PASSWORD` | কী পাসওয়ার্ড |
| `GOOGLE_SERVICES_JSON` | *(ঐচ্ছিক)* `app/google-services.json` রিপোতে না রাখলে এর কনটেন্ট |

> Base64 তৈরি করতে (Linux/macOS): `base64 -w 0 my-upload-key.jks`

---

<div align="center">

**নির্মিত: ফিঙ্গারপ্রিন্ট লক — ভার্চুয়াল ইন-ডিসপ্লে স্ক্যানার ও প্রাইভেট ভল্ট**

*বাংলা ও ইংরেজি — উভয় ভাষায় সম্পূর্ণ প্রস্তুত।*

</div>
