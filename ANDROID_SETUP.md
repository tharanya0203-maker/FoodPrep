# FoodPrep Android — Setup & Build Guide

**FoodPrep — Emergency Food Preparation & Readiness** is a native Kotlin + Jetpack Compose Android application (`com.foodprep.readiness`) using:

- **UI:** Jetpack Compose + Material 3 (Light & Dark themes, edge-to-edge)
- **Architecture:** Clean Architecture (Domain / Data / UI) with MVVM + `StateFlow`
- **Persistence:** Room (SQLite offline database) + DataStore Preferences
- **Background Alerts:** WorkManager periodic expiry & water rotation checks + Android 13+ notification permission flow
- **Toolchain:** Gradle `8.11.1`, AGP `8.9.1`, Kotlin `2.0.21`, KSP `2.0.21-1.0.28`, Compose BOM `2024.12.01`, `minSdk 26`, `compileSdk 35`, `targetSdk 35`

## Environment Check Findings (Current Machine)

During project setup, the following tools were checked on this Windows machine:

| Tool | Status |
| :--- | :--- |
| `git` | Installed (`2.56.1.windows.2`) |
| `python` | Installed (`3.10.2`) |
| `winget` | Installed |
| JDK (`java` / `javac`) | **Missing** |
| Gradle | **Missing** |
| Android Studio / Android SDK | **Missing** |
| `adb` | **Missing** |

Because JDK, Android SDK, and Gradle are not yet installed here, `gradle/wrapper/gradle-wrapper.jar` and `local.properties` could not be generated automatically, and the APK could not be compiled or verified on this machine.

## How to Build & Run

### Option 1 — Android Studio (Recommended)

1. Install **Android Studio** (includes JDK 17/21 and Android SDK Manager):
   ```powershell
   winget install --id Google.AndroidStudio -e
   ```
2. Open Android Studio → complete the first-run SDK setup (install **Android SDK Platform 35** and **Build-Tools 35**).
3. Click **Open** and select `c:\FoodPrep\FoodPrep`.
4. Android Studio will create `local.properties` (with your `sdk.dir`), download Gradle `8.11.1`, sync dependencies from `gradle/libs.versions.toml`, and let you run on an emulator or physical Android device.

### Option 2 — Command Line (after installing JDK 17, Gradle & Android SDK)

```powershell
# Generate the missing gradle-wrapper.jar once
gradle wrapper --gradle-version 8.11.1

# Run unit tests
.\gradlew.bat testDebugUnitTest

# Build debug APK
.\gradlew.bat assembleDebug
# Output: app\build\outputs\apk\debug\app-debug.apk

# Build release APK
.\gradlew.bat assembleRelease
```

## Notes on Existing Files

Existing repository files (`Common-Template/`, `main.cpp`, `main.exe`, and `README.md`) were left untouched. Do not commit `local.properties`, `.gradle/`, `build/`, or release signing keys — all are excluded in `.gitignore`.
