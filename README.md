# A207541_ZhouHesheng_DrNorizal_Project2
**Personal Health & Wellness Tracker** — TM2213 Mobile Application Programming (Project 2)

## 📌 Project Overview & SDG Theme
- **SDG Theme:** SDG 3 — Good Health and Well-Being
- **Student:** Zhou Hesheng (A207541)
- **Instructor:** Dr. Norizal
- **Description:** An upgraded multi-screen Android application built with Jetpack Compose that helps users track daily hydration, steps, and calories burned. Extending Project 1, Project 2 integrates offline-first local storage (Room), real-time cloud backup (Firebase Firestore), live wellness tips (Retrofit REST API), and hardware motion sensing (Accelerometer).

## ✨ Features & Technical Pillars
1. **7-Screen Navigation Flow:** Expanded from 5 screens in Project 1 to 7 screens using Jetpack Compose Navigation, including quick top-bar access to API Tips and the Sensor step counter.
2. **Local Persistence (Room Database):** Stores personal health logs (`HealthLogEntity`) permanently on-device via `HealthDatabase` and `HealthDao`, automatically observed in `HealthViewModel` through Kotlin `Flow` so data persists offline.
3. **Cloud Integration (Firebase Firestore):** Automatically syncs every newly logged health activity to the `health_logs` collection in Firebase Firestore for remote backup.
4. **Data from the Internet (Retrofit REST API):** Fetches live, dynamic wellness tips from a public REST API and displays them in-app.
5. **Hardware Sensor Integration (Accelerometer):** Uses the device's on-board accelerometer sensor to detect movement/steps in real time.

## 🛠️ Tech Stack
- **Language & UI:** Kotlin, Jetpack Compose, Material 3
- **Architecture:** MVVM (`AndroidViewModel`, `StateFlow`, Coroutines)
- **Local Database:** Room (`health_database` / `health_table`)
- **Cloud Database:** Firebase Firestore (`health_logs` collection)
- **Networking:** Retrofit
- **Hardware:** Android SensorManager (Accelerometer)

## 🚀 Setup Instructions
1. Clone this repository in Android Studio.
2. Place your `google-services.json` file inside the `app/` directory.
3. Sync Gradle (`Sync Now`) and ensure the `com.google.gms.google-services` plugin is enabled.
4. Enable **Firestore Database** in Test Mode in the Firebase Console.
5. Run the app on an Android emulator or physical device.

## 🎥 VSR Video & e-Portfolio
- **e-Portfolio URL:** https://zhouhesheng-ship-it.github.io/eportfolio/
- **Project 2 VSR (YouTube Unlisted):** https://youtu.be/Z0fPRy-w1WA
