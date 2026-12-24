# Implementation Plan — FoodPrep (Emergency Food Preparation & Readiness)

## 1. Goal

Build **FoodPrep**, a genuine, offline-first native Android application in **Kotlin + Jetpack Compose** (`com.foodprep.readiness`) that helps households plan, stock, track, rotate, and audit emergency food, drinking water, and readiness equipment without requiring an internet connection or login.

## 2. Screens & Bottom Navigation

Bottom navigation bar (`5` destinations):

1. **Home (`dashboard`)** — Readiness score ring (weighted Food 40% / Water 30% / Checklist 20% / Freshness 10%), estimated survival days, limiting factor, urgent expiration banner, 4-stat summary grid, category calorie breakdown, and rotating preparedness tips.
2. **Pantry (`pantry`)** — Full CRUD emergency food inventory, search, expiry/category filter chips, sorting (`Expiry`, `Name`, `Calories`), Material 3 `DatePickerDialog`, quick `+1/-1` quantity controls, expiry status badges (`FRESH`, `ROTATE SOON`, `URGENT`, `EXPIRED`).
3. **Water (`water`)** — Emergency drinking water reserve tracker vs FEMA baseline (~3.8 L / 1 gal per person/day + pets), container quick-adjust controls, `Mark rotated today` action, and built-in boiling/bleach disinfection guide.
4. **Ready (`checklist`)** — Categorized emergency readiness checklist (cooking/power, tools, sanitation, documents, FIFO rotation, go-bag), custom task creation/deletion, and seasonal audit reset.
5. **Settings (`settings`)** — Household composition (adults/children/pets), target readiness horizon (`3d`–`180d`), expiry warning window, Metric/Imperial units, System/Light/Dark Material 3 theme, WorkManager daily expiry notifications, plain-text report export (`Intent.ACTION_SEND`), and restore/clear inventory actions.

## 3. Data Model & Offline-First Persistence

- **Room (`foodprep.db`)**:
  - `food_items` (`FoodItemEntity` / `FoodItemDao`)
  - `water_entries` (`WaterEntryEntity` / `WaterEntryDao`)
  - `checklist_items` (`ChecklistItemEntity` / `ChecklistDao`)
  - Pre-seeded with realistic emergency starter data via `SeedData` on first database creation.
- **Jetpack DataStore (`household_preferences`)**:
  - Household headcount, target horizon, calorie/water targets, expiry warning days, unit system, theme mode, notification toggle.
- **Background Work**:
  - `ExpiryCheckWorker` (WorkManager, 24h periodic) + `ExpiryNotificationHelper` (Android 13+ `POST_NOTIFICATIONS` aware).

## 4. Theme & Project Structure

Material 3 light & dark palettes inspired by emergency preparedness (deep pine green primary, slate teal secondary, signal amber warning, alert crimson expired).

```text
app/src/main/java/com/foodprep/readiness/
├── FoodPrepApplication.kt
├── MainActivity.kt
├── di/AppContainer.kt
├── domain/
│   ├── model/         # FoodItem, WaterEntry, ReadinessChecklistItem, HouseholdSettings, ReadinessSummary
│   ├── repository/    # FoodPrepRepository, SettingsRepository
│   └── usecase/       # ReadinessCalculator (+ export report builder)
├── data/
│   ├── local/db/      # FoodPrepDatabase, Entities, DAOs, SeedData
│   ├── local/datastore/
│   ├── mapper/
│   └── repository/
├── notifications/     # ExpiryNotificationHelper, ExpiryCheckWorker
└── ui/
    ├── theme/
    ├── navigation/
    ├── components/
    ├── dashboard/
    ├── pantry/
    ├── water/
    ├── checklist/
    └── settings/
```

## 5. Milestones & Commit Plan

Each checkpoint produces **2 commits** (primary change commit + `docs(changelog): record progression for <hash>`).

| Checkpoint | Milestone | Deliverable | Verification |
| :--- | :--- | :--- | :--- |
| CP1 | Template Baseline | Root `setup/`, `apk/`, `assets/`, `opencode.json`, `.gitignore`, `CHANGELOG.md` | Path audit (`PASS`) |
| CP2 | Plan & Setup Docs | `IMPLEMENTATION_PLAN.md`, `ANDROID_SETUP.md` | Review |
| CP3 | Android Project Skeleton | Gradle `8.11.1`, AGP `8.9.1`, `libs.versions.toml`, manifest, resources | Static XML & TOML alias check |
| CP4 (M1) | Domain Layer | Pure Kotlin models, repo interfaces, `ReadinessCalculator` | Static Kotlin check |
| CP5 (M2) | Data & DI Layer | Room DB, DAOs, `SeedData`, DataStore, repositories, `AppContainer` | Static Kotlin check |
| CP6 (M3) | Core UI & Notifications | Theme, navigation, reusable widgets, WorkManager notifications | Static Kotlin check |
| CP7 (M4) | Dashboard & Pantry | `DashboardScreen`, `PantryScreen`, `AddEditFoodSheet` & ViewModels | Static Kotlin check |
| CP8 (M5) | Water, Checklist & Settings | `WaterScreen`, `ChecklistScreen`, `SettingsScreen`, `MainActivity` | Static Kotlin check |
| CP9 (M6) | Tests & Final Report | `ReadinessCalculatorTest.kt`, `FINAL_REPORT.md` | Static check (unit tests pending JDK) |

## 6. Screenshot Plan (once Android SDK / Emulator is available)

- `assets/screenshots/01-dashboard.png` — Home readiness ring & stats
- `assets/screenshots/02-pantry.png` — Emergency pantry inventory with expiry badges
- `assets/screenshots/03-add-food.png` — Add/Edit food modal sheet with date picker
- `assets/screenshots/04-water.png` — Water reserves & disinfection reference card
- `assets/screenshots/05-checklist.png` — Categorized readiness checklist
- `assets/screenshots/06-settings.png` — Household profile, theme & export controls

## 7. Risks & Environment Blockers

- **JDK, Gradle, Android Studio, Android SDK, `adb`, and Flutter are not installed** on this machine right now.
- Consequently, `gradle/wrapper/gradle-wrapper.jar` and `local.properties` cannot be generated here, and live Gradle builds (`assembleDebug`, `assembleRelease`, `bundleRelease`, `testDebugUnitTest`) and emulator screenshots are deferred until Android Studio / JDK 17 + SDK 35 are installed.
- Static verification validates XML well-formedness, Kotlin package-to-directory alignment, balanced syntax delimiters, and version-catalog alias integrity.
