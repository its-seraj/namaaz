# Namaaz (نماز)

A minimalistic Android application built with Kotlin that provides accurate Islamic prayer times.

## Features
- **Accurate Prayer Times:** Fetches precise prayer times based on the user's location via the [Aladhan API](https://aladhan.com/).
- **Daily Quranic Ayah:** Fetches and displays a daily Ayah using the [Alquran Cloud API](https://alquran.cloud/api).
- **Daily Scheduling:** Utilizes Android's `WorkManager` to automatically update prayer times on a nightly basis.
- **Timely Notifications:** Leverages `AlarmManager` for precise and exact alarm notifications at the time of each prayer.
- **Lightweight:** Built without Jetpack Compose, focusing purely on minimal APK size using traditional XML views and standard Android framework components.
- **Edge-Case Handled:** Robust handling for device reboots, permission requests, and data staleness.

## Tech Stack
- Kotlin
- Android standard Views (XML)
- WorkManager (Background Scheduling)
- AlarmManager (Exact notifications)
- HttpURLConnection (Lightweight native API Network Calls)

## Setup
1. Clone the repository.
2. Open the project in **Android Studio**.
3. Sync Gradle and ensure dependencies are downloaded.
4. Run the application on an emulator or physical Android device.

## Permissions Required
The application requests the following permissions to operate effectively:
- **Location:** To compute accurate prayer times specific to the user's location.
- **Exact Alarms:** To trigger notifications exactly at the time of the prayer.

## License
MIT License
