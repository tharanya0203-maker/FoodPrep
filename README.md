# FoodPrep — Emergency Food Preparation & Readiness

**FoodPrep** (`com.foodprep.readiness`, `v1.0.0`) is a genuine, **100% offline-first native Android application** built with **Kotlin** and **Jetpack Compose (Material 3)**. It helps households organize emergency food reserves, drinking water, checklists, and food-safety knowledge without accounts, ads, trackers, or internet access.

---

## Features

- **Home Dashboard:** FoodPrep brand logo, time-aware welcome greeting, live search bar, forest-to-fresh-green hero banner, animated weighted readiness gauge (`Food 40% / Water 30% / Checklist 20% / Freshness 10%`), estimated autonomy days, alert banner, Featured Emergency Foods carousel, Favorites Preview, 8 Food Categories preview, expandable Preparation Guidelines, and quick links to the Offline Food Database & Food Safety Hub.
- **Emergency Pantry:** Room SQLite CRUD inventory with custom category illustrations, search, `All` / `Favorites` / `Expiring Soon` / `Expired` filters, category filters, sorting, Material 3 `DatePickerDialog`, `+1/-1` quantity steppers, expiry badges, and delete confirmation.
- **8 Preparedness Categories:** Dedicated adaptive grid + category detail browser for:
  1. Ready-to-Eat Foods
  2. Shelf-Stable Foods
  3. Canned Foods
  4. Drinking Water
  5. Basic Supplies
  6. Special Dietary Needs
  7. Food Storage
  8. Meal Planning
- **32-Item Offline Emergency Food Database:** Structured SQLite catalog (`emergency_food_catalog`) covering descriptions, storage instructions, condition-based shelf-life guidance (no invented fixed expiry guarantees), step-by-step preparation, equipment, allergens, dietary tags, and one-tap **Add to Pantry**.
- **Full-Page Food Details:** Every food entry across Home, Categories, Database, Search, Favorites, and Pantry opens its dedicated `food_detail/{entryId}` page.
- **Food Safety & Prep Hub:** Offline guides covering **Hygiene**, **Contamination**, **Allergens**, **Power Outages** (USDA fridge/freezer timelines & CO warnings), **No-Cook Meals**, **Minimal-Fuel Cooking**, **Ideal Storage**, and **FIFO Rotation**.
- **Instant Search & Persistent Favorites:** Instant keyword search across names, categories, allergens, dietary tags, storage, prep steps, and gear, paired with Room-persisted favorites (`favorite_catalog_entries`) preserved across app restarts.
- **Water Reserves & Disinfection Guide:** Tracks household reserves against the FEMA baseline (~3.8 L / 1 gal per person/day + pets), rotation dates, and emergency boiling/bleach guidance.
- **5-Pillar Emergency Readiness Checklist:** Interactive checklist covering **Drinking Water**, **Food Supplies**, **Storage**, **Cooking Equipment**, and **Dietary Needs** (20 starter tasks + custom tasks), overall & per-pillar completion percentages, and expandable 3/7/14-day planning guide.
- **Settings, Export, About & Privacy:** DataStore-persisted household counts, readiness horizon, Metric/Imperial units, System/Light/Dark Material 3 themes, WorkManager daily expiry notifications (`POST_NOTIFICATIONS` on Android 13+), plain-text report sharing (`Intent.ACTION_SEND`), and dedicated **About & Privacy** screen with safety disclaimers.

---

## Visual Design & Architecture

- **Palette:** Forest Green (`#1B4332`), Fresh Green (`#40916C` / `#52B788`), Crisp White (`#FFFFFF`), and Warm Cream (`#FAF6EE` / `#F3ECE0`) with harmonious dark mode.
- **Illustrations:** Custom Jetpack Compose vector `Canvas` artwork (`FoodPrepLogo`, hero banner, all 10 food category badges, water droplet, checklist shield, empty basket).
- **Responsive:** `ResponsiveContainer` adapts cleanly across compact (`<360dp`), standard, and large/tablet (`≥600dp`) Android screens.
- **Architecture:** Clean Architecture (`domain/` → `data/` → `ui/`) with MVVM + `StateFlow`, manual DI (`AppContainer`), **no `INTERNET` permission** in `AndroidManifest.xml`.

### Local Database Schema (`foodprep.db`, Room `v4`)

| Table | Purpose |
| :--- | :--- |
| `food_items` | Personal pantry stock, calories, expiry dates, and item favorites |
| `water_entries` | Drinking water containers, volumes, and rotation intervals |
| `checklist_items` | 5-pillar readiness tasks & completion state |
| `emergency_food_catalog` | 32 structured offline emergency food reference entries |
| `favorite_catalog_entries` | Bookmarked catalog guides preserved across updates/restarts |

Migrations: `MIGRATION_1_2` → `MIGRATION_2_3` → `MIGRATION_3_4`.

---

## Getting the Signed Release APK (for Android Phone / WhatsApp Sharing)

### Option A — Automatic Cloud Build via GitHub Actions (No Local Android Studio Needed)

This repository includes [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml), which automatically runs unit tests, signs the release APK, verifies the signature with `apksigner`, and uploads the downloadable artifact on every push to `main`:

1. Open **`https://github.com/tharanya0203-maker/FoodPrep/actions`**.
2. Open the latest **Build Signed Android APK** workflow run.
3. Under **Artifacts**, download **`foodprep-release-apk`**.
4. Extract `foodprep-1.0.0-release.apk` and send it via WhatsApp to install on any Android phone.

> For permanent Play Store / update signing keys, add `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` in GitHub → Settings → Secrets and variables → Actions.

### Option B — Build Locally on Windows

> On the current setup machine, **JDK 17, Gradle, Android Studio, Android SDK, and `adb` are not yet installed**, so the `.apk` cannot be compiled locally here until installed.

1. Install Android Studio: `winget install --id Google.AndroidStudio -e`
2. Open `c:\FoodPrep\FoodPrep` in Android Studio to install SDK 35 and generate `local.properties`.
3. Run:
   ```powershell
   .\apk\BUILD_SIGNED_APK.ps1
   ```
4. Your signed APK will be saved to:
   ```text
   c:\FoodPrep\FoodPrep\apk\foodprep-1.0.0-release.apk
   ```
5. Share `foodprep-1.0.0-release.apk` on WhatsApp, tap it on your Android phone, allow *"Install unknown apps"* for WhatsApp if prompted, and tap **Install**.

---

## Can You Run FoodPrep in Google Chrome?

**No — not directly.** FoodPrep is a **genuine native Kotlin + Jetpack Compose Android application** (not a website or Flutter web app), so Chrome cannot run `.apk` files or native Compose bytecode directly.

*(Note: `Common-Template/Source-Code/README.md` mentions `flutter run -d chrome --web-port=8080`, which was only from the starter Flutter template.)*

To run and preview FoodPrep on a screen:
- **Android Phone (Recommended):** Install `foodprep-1.0.0-release.apk` from GitHub Actions or local build.
- **PC Emulator:** Open `c:\FoodPrep\FoodPrep` in Android Studio and click **Run ▶** on an Android Virtual Device.
- **Browser Preview Option:** Upload your built `.apk` to a cloud Android emulator viewer such as Appetize.io, or mirror a connected Android phone to your PC with `scrcpy`.

---

## Tech Stack

- Gradle `8.11.1` · AGP `8.9.1` · Kotlin `2.0.21` · KSP `2.0.21-1.0.28`
- Jetpack Compose BOM `2024.12.01` · Material 3 · Navigation Compose `2.8.7`
- Room `2.6.1` · DataStore Preferences `1.1.2` · WorkManager `2.10.0`
- `minSdk 26` · `compileSdk 35` · `targetSdk 35`

See [ANDROID_SETUP.md](ANDROID_SETUP.md), [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md), and [FINAL_REPORT.md](FINAL_REPORT.md) for additional setup details.

---

## Disclaimer

FoodPrep provides general educational emergency preparedness guidance aligned with USDA FSIS, FDA, CDC, and Ready.gov principles. Always follow printed manufacturer dates, verify physical ingredient/allergen labels, inspect seals before eating, and consult qualified professionals or official authorities during emergencies.
