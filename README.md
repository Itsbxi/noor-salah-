# Noor Salah

A serene, offline-first Android companion for daily prayers, Azan reminders, Qibla direction, Quran reading & offline audio recitation, customizable themes, a home screen widget, and cute retro game tap sounds.

## Features

- **Accurate Prayer Times**: Pure offline astronomical solar calculation (Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha) with live countdown timer, Hijri date display, GPS auto-detection, and preset world cities. Supports **MWL**, **ISNA**, **Umm al-Qura**, **Egyptian**, **Karachi**, and **Tehran** calculation methods plus **Standard** and **Hanafi** Asr schools.
- **Azan Notifications & Reminders**: Per-prayer `AlarmManager` alerts with `BOOT_COMPLETED` rescheduling, configurable lead time (at prayer time, 5, 10, or 15 min early), selectable notification chimes (Melodic Hijaz, Soft Takbir, Quiet Bell, Silent), and a built-in test alert button.
- **Home Screen Widget**: `Noor Salah Times` App Widget showing the next prayer, daily schedule strip with active highlight, city name, and today's prayer completion count.
- **Qibla Direction Finder**: Real-time compass rose powered by `SensorManager` with display-rotation axis remapping, great-circle bearing & distance to the Kaaba, calibration guide, glowing alignment indicator with haptic pulse & chime within ±5°, and a manual dial fallback when no compass sensor is available.
- **Quran Reader & Offline Audio**:
  - Complete 114-Surah catalog with bundled offline Arabic, transliteration, and three switchable translations (**Saheeh International**, **Yusuf Ali**, **Français**), plus on-demand fetching and Room caching via AlQuran Cloud API.
  - Adjustable Arabic font size (`Amiri` script), transliteration/translation toggles, verse bookmarking, and native share sheet.
  - Authentic Surah recitation streaming & **offline MP3 downloads** for three reciters (**Mishary Alafasy**, **Abdul Basit**, **Mahmoud Al-Husary**) with speed controls (`0.75x`–`1.5x`), seek bar, repeat, and persistent mini-player.
- **Daily Prayer Tracker & Monthly Statistics**: Log prayers as **On Time**, **Late / Qada**, or **Missed**, save daily reflection notes, and view a monthly consistency ring, current/best streaks, calendar heatmap, 7-day trend bar chart, and per-prayer breakdown bars—all stored locally in Room SQLite.
- **Customizable Themes**: Four curated color palettes (**Emerald Sanctuary**, **Desert Rose**, **Sapphire Dome**, **Matcha Sage**) with **System**, **Light**, and **Dark** appearance modes.
- **Cute Retro Sound Effects**: Synthesized in-memory PCM sound effects with zero external audio files. Choose from **Cozy Chiptune**, **Pastel Music Box**, and **Bubble Pop** sound packs, adjust volume, preview every chime on the Settings soundboard, or mute anytime from the home screen header.

## Download the APK (GitHub Actions)

Every push to `main` or `master` automatically builds a debug APK via `.github/workflows/build-apk.yml`:

1. Open the **Actions** tab in this repository.
2. Select the latest **Build Android APK** workflow run.
3. Scroll to **Artifacts** and download **Noor-Salah-Debug-APK**.
4. Unzip the file and install `app-debug.apk` on your Android device (API 24+).

## Build Locally

1. Open the project in **Android Studio**.
2. Ensure the Android SDK and JDK 17/21 are installed.
3. Let Gradle sync, then run on a device or build via:

   ```bash
   gradle :app:assembleDebug
   ```

The output APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material 3, adaptive `NavigationBar` / `NavigationRail`
- **Local Persistence**: Room (SQLite) & Jetpack DataStore Preferences
- **Networking & Audio**: OkHttp, Retrofit, Android `MediaPlayer`, custom `AudioTrack` PCM synthesizer
- **Location & Sensors**: Google Play Services Location (`FusedLocationProviderClient`), Android `SensorManager`
- **System Integration**: `AlarmManager`, `NotificationCompat`, `AppWidgetProvider` (`RemoteViews`)
- **Typography**: `Amiri`, `Playfair Display`, `Plus Jakarta Sans` (bundled locally)
