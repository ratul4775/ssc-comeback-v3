# SSC Comeback v3 — Production Edition (Kotlin + Jetpack Compose)

A fast, offline-first **SSC Exam Preparation** Android app built with **Kotlin + Jetpack Compose** and a refined **Nothing OS** aesthetic (OLED Black `#000000`, Matte `#111111` cards, subtle `#262626` borders, crisp Sans-Serif for Bangla/English readability, and Monospace + Signal Red `#D71921` strictly for clocks, timers, chapter numbers, and focal alerts).

All UI text uses natural **English + Bangla mixed** copy with **strictly English digits (`0-9`)** everywhere.

## What's New in v3
- **Subject-wise Live Timer & Analytics:** Pick any of the 11 SSC subjects, track exact elapsed study time with a pulsing red live dot, save sessions offline, and view **Today Total**, **All-Time Total**, daily goal bar (`2h`/`3h`/`4h`/`6h`), and per-subject animated time bars.
- **Evidence-Based Adaptive Revision (`1-3-7-14-30` + SM-2 Style):** Fixed the wide `7d -> 30d` gap by restoring `14d` and adding **active recall quality grading** (`Forgot -> 1d`, `Hard -> shorter`, `Good -> next step`, `Easy -> jump ahead`) plus a manual **Delay** picker (`15m`, `1d`, `3d`, `7d`, `14d`, `30d`).
- **Focus & Ease Duas:** 5 authentic Quran & Hadith duas for knowledge, focus, memory, and ease — with Arabic text, Bangla pronunciation, Bangla meaning, and when to read.
- **Mistake Log:** Track recurring errors from model tests/CQs by subject and mark them fixed before exams.
- **Improved Animations & Faster Launch:**
  - Smooth `AnimatedContent` transitions (fade + slight horizontal slide) across tabs and overlay screens.
  - Breathing pulse dots and animated `animateFloatAsState` progress bars.
  - Fast cold start: alarm channel creation and scheduling run off the main UI thread (`Dispatchers.IO`), and the Home live clock recomposes independently from the 90-day dot grid.
- **Routine Planner & Study Alarms:** Pre-loaded 6-block SSC daily schedule (`Today`/`All Days`, native `TimePickerDialog`, per-block alarm toggle) and multiple exact offline alarms on `USAGE_ALARM` with `BootReceiver` auto-restore and **Test 5s**.
- **Complete 11-Subject Syllabus (126 Chapters/Units)** with live search & `All`/`Pending`/`Done` filters, offline Blurting note photos, daily hydration tracker (`0/8`), 12 study methods, and 13 fitness/yoga/jawline animated tutorials.
- **Custom Launcher Icon ("SSC Comeback")** + hardened `.github/workflows/build-apk.yml`.

## Tech Stack
- **Language / UI:** Kotlin `2.0.0`, Jetpack Compose BOM `2024.09.00`
- **Android SDK:** `compileSdk 34`, `targetSdk 34`, `minSdk 24`
- **Build:** Gradle `8.7`, Android Gradle Plugin `8.5.2`, JDK `17`
- **Storage:** 100% offline (`SharedPreferences` + `org.json` + local app files)

## Build APK Automatically via GitHub Actions
1. Push/upload all files from this folder (including `.github/workflows/build-apk.yml`) to your GitHub repo.
2. Open the **Actions** tab on GitHub and run **Build SSC Comeback APK**.
3. Download `SSC-Comeback-APK`, extract `app-debug.apk`, and install on Android.
