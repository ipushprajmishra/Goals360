# Kalend — Daily Planner, Habits, Water & Goal Countdowns

A refined native Android (Kotlin + Jetpack Compose) planner inspired by **Kalend: Daily Planner & Habits**, designed with a calm paper-notebook aesthetic.

## Implemented Features

1. **Daily Habit Tracker (`Today` tab)**
   - Add, edit, delete, and check off daily habits (pre-seeded with Reading 10 mins, Gym, Evening Walk, Focused Study, and Water).
   - Automatic streak counter (`Xd`) and daily progress bar.
   - Daily reflection / diary note per date.

2. **1-Click Water Tracker (`Water` tab + quick card on `Today`)**
   - Default goal of **5 glasses/day** (configurable from 1 to 20).
   - **1-click `+1 Glass`** button (plus undo).
   - Automatically marks the linked **"Drink N glasses of water"** habit complete in the Habit Tracker once the daily goal is reached.

3. **Goal Countdowns / Time Until (`Goals` tab)**
   - Track deadlines (e.g., *"Learn AWS — Jan 31"*) with a backward day counter (`32 DAYS LEFT`, `TODAY`, `OVERDUE`), progress bar, notes, and completion toggle.
   - Full add/edit/delete with Material 3 Date Picker.

4. **Calendar & Analysis (`Calendar` tab)**
   - Monthly heatmap calendar showing completion intensity per day.
   - Monthly KPIs: completion rate %, total check-ins, and perfect days.
   - Tap any day to inspect completed habits, water glasses logged, goals achieved, and diary notes.

## How to Build & Run

1. Install **Android Studio** (Ladybug / Meerkat or newer) — it bundles the JDK and Android SDK.
2. Open the folder `d:\Professional\Learning\Android\KalendApp` in Android Studio.
3. Let Gradle sync (it will download Gradle 8.11.1 and dependencies automatically).
4. Click **Run** (`Shift+F10`) on an Android Emulator or physical Android device (Android 8.0 / API 26+).
