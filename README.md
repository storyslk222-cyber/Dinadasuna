# දිනදසුන — Dinadasuna V1.0
### Premium Sri Lankan Smart Calendar — Native Android Application

Built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Room Database**, **Jetpack DataStore**, **Coroutines**, **Jetpack Glance Widgets**, and **Gradle**.

## Features Implemented
- **Trilingual Localization**: Sinhala default (`දිනදසුන`, `සිදුවීම්`, `නිවාඩු දින`, `සිහි කැඳවීම්`, `සැකසුම්`), English, and Tamil with bundled **Noto Sans Sinhala** & **Noto Sans Tamil** static TTF typography.
- **Dynamic Monthly Photographic Themes**: 12 locally bundled offline WebP Sri Lankan landscapes (Nuwara Eliya, Independence Hall, Sigiriya, Avurudu, Vesak, Mihintale, Mirissa, Kandy Temple of the Tooth, Ella Nine Arch Bridge, Deepavali, Highland Waterfalls, Hill-Country Christmas) with smooth transitions, gradient scrims, and dynamic accent colors (plus toggleable simple non-photographic mode).
- **Gregorian Calendar Engine (`Asia/Colombo`)**: Monthly (`HorizontalPager` swipe), Weekly, Daily, and Annual views, exact leap-year calculations, configurable first day of week (Sunday/Monday), and quick Today jump.
- **Verified Sri Lankan Holiday System**: Officially verified **2026** (26 entries including Adhi Poson Poya & May 1 dual holiday) and **2027** (25 entries, 12 Poya days, 8 Mercantile holidays) sourced from **Central Bank of Sri Lanka (`cbsl.gov.lk`)** and **Extraordinary Gazette No. 2493/05 (`documents.gov.lk`)**. Supports separate & multi-classification dates, category filtering, search, and versioned JSON updates for future years without ever guessing unverified dates.
- **Poya & Verified Lunar Calendar**: Full Moon, New Moon, First Quarter, and Last Quarter dates/times in **Sri Lanka Standard Time (UTC+05:30)** verified against USNO and AstroPixels ephemeris data.
- **Personal Event Management (Room DB)**: Create/edit/delete (with confirmation dialog), categories, custom colors, start/end times or all-day, Daily/Weekly/Monthly/Yearly/Custom-day recurrences, and local JSON backup & restore.
- **Notifications & Reminders**: Per-category toggles (Events, Birthdays, Anniversaries, Poya Days, Holidays), Android 13+ permission handling, test notification trigger, and reboot restoration via `BootCompletedReceiver`.
- **5 Jetpack Glance Home Screen Widgets**: Today's Date, Monthly Calendar, Upcoming Events, Next Poya Day, and Next Public Holiday with Light/Dark support and deep-link navigation.
- **Premium Version Architecture**: Free vs. Premium comparison and Google Play Billing integration boundary prepared cleanly with **no real payments or ads active**.

## Build Instructions

### Prerequisites
- JDK 17 or JDK 21
- Android SDK Platform 35 & Build Tools 35.0.0 (`ANDROID_HOME` configured)
- Gradle 8.8 (or `./gradlew`)

### Build Debug APK
```bash
cd Dinadasuna
./gradlew assembleDebug
```
Output APK:
`app/build/outputs/apk/debug/app-debug.apk`

### Run Unit Tests
```bash
./gradlew testDebugUnitTest
```

### Prepare Release Android App Bundle (.aab)
```bash
./gradlew bundleRelease
```
*(Configure release signing keystore in `app/build.gradle.kts` before Play Console upload; never commit signing keys to source control.)*

## Installation Instructions (Android Device)
1. Transfer `app-debug.apk` to an Android 8.0+ (API 26+) device or connect via USB with Developer Options & USB Debugging enabled.
2. Install via ADB:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   Or tap `app-debug.apk` directly on the Android device and allow installation from unknown sources.
3. Add any of the 5 **දිනදසුන** widgets from your Android home screen widget picker.
