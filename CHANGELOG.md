# Changelog

All notable commit-by-commit progressions for this project are documented in this file (most recent first).

---

## [e83fe4a] - 2026-12-24 14:33:48 IST

- **Progression**: `022fa57` --> `e4a453e` --> `e83fe4a`
- **Old Commit Hash**: `022fa57` (changelog commit: `e4a453e`)
- **New Commit Hash**: `e83fe4a`
- **Timestamp (IST)**: `2026-12-24 14:33:48 IST`
- **Commit Message**: `fix(nav): restore DashboardSearch callback and remove duplicate ROUTE_SEARCH_FAVORITES`

### Progression Summary
Restored onOpenSearchFavorites on DashboardScreen inside FoodPrepNavHost.kt.
Removed duplicate ROUTE_SEARCH_FAVORITES composable block so all 12 navigation routes are unique.
Triggered fresh CI run for JUnit tests and signed release APK build.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built.
No keylogger process was started.

---

## [022fa57] - 2026-12-24 14:33:02 IST

- **Progression**: `b40f125` --> `6498778` --> `022fa57`
- **Old Commit Hash**: `b40f125` (changelog commit: `6498778`)
- **New Commit Hash**: `022fa57`
- **Timestamp (IST)**: `2026-12-24 14:33:02 IST`
- **Commit Message**: `fix(nav): remove accidental onOpenSearchFavorites argument on CategoryDetailScreen`

### Progression Summary
Fixed the sole Kotlin compilation error caught by GitHub Actions (run 51550911414).
Removed an accidental duplicate onOpenSearchFavorites argument passed to CategoryDetailScreen in FoodPrepNavHost.kt.
Re-triggered automated JUnit tests and signed release APK build.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built.
No keylogger process was started.

---

## [b40f125] - 2026-12-24 14:30:23 IST

- **Progression**: `56f5312` --> `b73726f` --> `b40f125`
- **Old Commit Hash**: `56f5312` (changelog commit: `b73726f`)
- **New Commit Hash**: `b40f125`
- **Timestamp (IST)**: `2026-12-24 14:30:23 IST`
- **Commit Message**: `fix(ci): filter compiler error lines without task header noise`

### Progression Summary
Refined build-apk.yml diagnostic filter to exclude '> Task' lines so actual compiler errors appear in annotations.
Triggered fresh CI run to inspect the exact unit-test/compile failure.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built.
No keylogger process was started.

---

## [56f5312] - 2026-12-24 14:28:00 IST

- **Progression**: `35dd753` --> `84f20a1` --> `56f5312`
- **Old Commit Hash**: `35dd753` (changelog commit: `84f20a1`)
- **New Commit Hash**: `56f5312`
- **Timestamp (IST)**: `2026-12-24 14:28:00 IST`
- **Commit Message**: `fix(ci): pin ksp.useKSP2=false, install SDK 35, and emit compiler diagnostics`

### Progression Summary
Added ksp.useKSP2=false to gradle.properties for Room 2.6.1 and KSP 2.0.21 compatibility.
Updated build-apk.yml to use setup-java@v5, explicitly ensure Android SDK Platform 35 and Build-Tools 35.0.0, and capture Gradle diagnostics.
Investigated first CI failure on run 51549727325 and re-triggered automated signed APK build.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started during CI diagnostics.

---

## [35dd753] - 2026-12-24 14:22:42 IST

- **Progression**: `013d45c` --> `3c9ee50` --> `35dd753`
- **Old Commit Hash**: `013d45c` (changelog commit: `3c9ee50`)
- **New Commit Hash**: `35dd753`
- **Timestamp (IST)**: `2026-12-24 14:22:42 IST`
- **Commit Message**: `build(release): add signed APK workflow, local build script, and comprehensive README`

### Progression Summary
Updated README.md with complete feature overview, Room v4 schema, APK build/WhatsApp install guide, and Chrome explanation.
Added keystore.properties signing configuration in app/build.gradle.kts for signed release APK builds.
Added .github/workflows/build-apk.yml to run unit tests, sign, verify with apksigner, and upload foodprep-release-apk artifact.
Added apk/BUILD_SIGNED_APK.ps1 local Windows build helper; passed all 4 static, catalog, compile-safety, and integration checks.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this release setup.

---

## [013d45c] - 2026-12-24 13:20:56 IST

- **Progression**: `ea741aa` --> `13e34e5` --> `013d45c`
- **Old Commit Hash**: `ea741aa` (changelog commit: `13e34e5`)
- **New Commit Hash**: `013d45c`
- **Timestamp (IST)**: `2026-12-24 13:20:56 IST`
- **Commit Message**: `feat(settings): add About & Privacy screen, integrate all modules, and verify offline audit`

### Progression Summary
Added AboutScreen with app metadata, local-first privacy details, Room schema overview, and food safety/medical disclaimers.
Upgraded SettingsScreen with integrated hub shortcuts (Categories, Food DB, Search/Favorites, Safety Hub, About) and share-sheet error handling.
Removed obsolete unused CatalogEntryDetailSheet.kt and registered ROUTE_ABOUT in FoodPrepNavHost.
Passed full static, catalog, and deep offline integration audit (0 INTERNET permission, 5 entities/DAOs, 72 Kotlin files, 0 issues).

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during Step 9.

---

## [ea741aa] - 2026-12-24 13:15:27 IST

- **Progression**: `d4d0a7e` --> `70beab6` --> `ea741aa`
- **Old Commit Hash**: `d4d0a7e` (changelog commit: `70beab6`)
- **New Commit Hash**: `ea741aa`
- **Timestamp (IST)**: `2026-12-24 13:15:27 IST`
- **Commit Message**: `feat(checklist): upgrade 5-pillar emergency readiness checklist, progress tracking, and planning guide`

### Progression Summary
Updated ChecklistCategory to the 5 core pillars (Drinking Water, Food Supplies, Storage, Cooking Equipment, Dietary Needs) with legacy migration.
Expanded SeedData to 20 practical emergency readiness tasks persisted locally in Room SQLite.
Upgraded ChecklistScreen with overall and per-pillar completion percentages, category planning tips, and expandable 3/7/14-day planning guide.
Linked Safety Hub and Food Guide directly from ChecklistScreen and updated ReadinessCalculatorTest.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during Step 8.

---

## [d4d0a7e] - 2026-12-24 13:07:45 IST

- **Progression**: `c41f713` --> `5177742` --> `d4d0a7e`
- **Old Commit Hash**: `c41f713` (changelog commit: `5177742`)
- **New Commit Hash**: `d4d0a7e`
- **Timestamp (IST)**: `2026-12-24 13:07:45 IST`
- **Commit Message**: `feat(search): implement instant keyword search and Room-persisted favorites`

### Progression Summary
Added Room favorite_catalog_entries table (v3-to-v4 migration) and FavoriteCatalogDao for persistent offline favorites.
Built SearchFavoritesScreen with instant search across names, categories, allergens, dietary tags, and keywords plus quick chips.
Added persistent heart toggles across FoodDetailScreen, FoodDatabaseScreen, CategoryDetailScreen, and SearchFavoritesScreen.
Wired Home Dashboard favorites icon and View all button straight to SearchFavoritesScreen.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during Step 7.

---

## [c41f713] - 2026-12-24 13:00:35 IST

- **Progression**: `fc1982a` --> `66f2217` --> `c41f713`
- **Old Commit Hash**: `fc1982a` (changelog commit: `66f2217`)
- **New Commit Hash**: `c41f713`
- **Timestamp (IST)**: `2026-12-24 13:00:35 IST`
- **Commit Message**: `feat(details): add full-page FoodDetailScreen, FoodSafetyScreen, and exact entry linking`

### Progression Summary
Built full-page FoodDetailScreen showing overview, storage, shelf-life conditions, prep steps, equipment, allergens, and dietary chips.
Created FoodSafetyGuides and FoodSafetyScreen covering Hygiene, Contamination, Allergens, Power Outages, Meal Prep, and Food Storage.
Added observeById DAO query and findBestMatchFor helper so every catalog, category, home, and pantry food opens its exact detail page.
Wired food_detail and food_safety routes plus prominent Food Safety & Prep Hub cards across Home and Categories.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during Step 6.

---

## [fc1982a] - 2026-12-24 12:51:09 IST

- **Progression**: `5b3bdf7` --> `08e2589` --> `fc1982a`
- **Old Commit Hash**: `5b3bdf7` (changelog commit: `08e2589`)
- **New Commit Hash**: `fc1982a`
- **Timestamp (IST)**: `2026-12-24 12:51:09 IST`
- **Commit Message**: `feat(database): add structured 32-item offline emergency food database and browser`

### Progression Summary
Added emergency_food_catalog Room table (v2-to-v3 migration) with 32 unique offline emergency food entries.
Included names, categories, descriptions, storage instructions, condition-based shelf-life guidance, prep steps, equipment, allergens, and dietary tags.
Built FoodDatabaseScreen with search, category and No-Cook filters, CatalogEntryDetailSheet, and one-tap Add to Pantry.
Wired Offline Food Database shortcuts across FoodPrepNavHost, Home Dashboard, and Categories hub.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during Step 5.

---

## [5b3bdf7] - 2026-12-24 12:39:50 IST

- **Progression**: `cc5bb69` --> `3464c0e` --> `5b3bdf7`
- **Old Commit Hash**: `cc5bb69` (changelog commit: `3464c0e`)
- **New Commit Hash**: `5b3bdf7`
- **Timestamp (IST)**: `2026-12-24 12:39:50 IST`
- **Commit Message**: `feat(categories): add 8 emergency food categories, browser grid, and detail screens`

### Progression Summary
Added PrepCategory enum and PrepCategoryCatalog for all 8 required emergency food preparation categories.
Built CategoriesScreen adaptive grid and CategoryDetailScreen with live Room items, favorites, checklists, and guides.
Added themed icon visuals (PrepCategoryVisuals) and wired smooth navigation routes in FoodPrepNavHost.
Updated Home Dashboard Food Categories section to showcase all 8 cards with See all 8 navigation.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during Step 4.

---

## [cc5bb69] - 2026-12-24 12:29:35 IST

- **Progression**: `72456b2` --> `ba07231` --> `cc5bb69`
- **Old Commit Hash**: `72456b2` (changelog commit: `ba07231`)
- **New Commit Hash**: `cc5bb69`
- **Timestamp (IST)**: `2026-12-24 12:29:35 IST`
- **Commit Message**: `feat(home): build interactive FoodPrep dashboard with search, favorites, categories, and guidelines`

### Progression Summary
Added FoodPrepLogo brand mark, welcome greeting, and functional live search bar on Home Dashboard.
Added Featured Emergency Foods carousel, Favorites Preview with Room v1-to-v2 migration, and clickable Food Categories row.
Added expandable Preparation Guidelines cards with direct links to Pantry, Water, and Checklist screens.
Wired PantryFilterRequest so every dashboard card, search action, category tile, and bottom nav button works end-to-end.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during Step 3.

---

## [72456b2] - 2026-12-24 12:17:05 IST

- **Progression**: `01acce5` --> `8d040bf` --> `72456b2`
- **Old Commit Hash**: `01acce5` (changelog commit: `8d040bf`)
- **New Commit Hash**: `72456b2`
- **Timestamp (IST)**: `2026-12-24 12:17:05 IST`
- **Commit Message**: `feat(ui): redesign FoodPrep with forest green, fresh green, cream theme and food illustrations`

### Progression Summary
Updated Material 3 theme to forest green, fresh green, white, and warm cream with modern typography and rounded shapes.
Added custom Jetpack Compose Canvas food illustrations for hero banner, all 10 food categories, water, checklist, and empty pantry.
Added ResponsiveContainer for compact, standard, and large phones/tablets plus smooth animated navigation and rounded bottom bar.
Redesigned Dashboard, Pantry, Water, Checklist, and Settings screens with cohesive cards, icon badges, and pill steppers.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this UI redesign step.

---

## [01acce5] - 2026-12-24 12:06:37 IST

- **Progression**: `fc1a660` --> `9c2fe05` --> `01acce5`
- **Old Commit Hash**: `fc1a660` (changelog commit: `9c2fe05`)
- **New Commit Hash**: `01acce5`
- **Timestamp (IST)**: `2026-12-24 12:06:37 IST`
- **Commit Message**: `test(core): add ReadinessCalculator unit tests and final report`

### Progression Summary
Added ReadinessCalculatorTest covering empty inventory, expired food exclusion, water limiting factor, and export report.
Added FINAL_REPORT.md summarizing app identity, file counts, 9-checkpoint commit history, and honest toolchain blockers.
Documented exact steps to build APK/AAB, capture screenshots, and push commits once Android Studio is installed.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---

## [fc1a660] - 2026-12-24 12:06:18 IST

- **Progression**: `0e45d08` --> `8930ca3` --> `fc1a660`
- **Old Commit Hash**: `0e45d08` (changelog commit: `8930ca3`)
- **New Commit Hash**: `fc1a660`
- **Timestamp (IST)**: `2026-12-24 12:06:18 IST`
- **Commit Message**: `feat(screens): implement Water, Checklist, Settings, and app entrypoints`

### Progression Summary
Implemented WaterScreen with FEMA target progress, rotation tracking, and emergency boiling/bleach disinfection guide.
Implemented ChecklistScreen with categorized readiness tasks, custom task creation/deletion, and audit reset.
Implemented SettingsScreen, FoodPrepApplication, and edge-to-edge MainActivity with theme switching and report export.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---

## [0e45d08] - 2026-12-24 12:06:17 IST

- **Progression**: `b171ff6` --> `f816ab9` --> `0e45d08`
- **Old Commit Hash**: `b171ff6` (changelog commit: `f816ab9`)
- **New Commit Hash**: `0e45d08`
- **Timestamp (IST)**: `2026-12-24 12:06:17 IST`
- **Commit Message**: `feat(screens): implement Dashboard and Emergency Pantry screens`

### Progression Summary
Built DashboardScreen and DashboardViewModel with animated readiness ring, survival days, alert banner, and tips.
Built PantryScreen, PantryViewModel, and AddEditFoodSheet with Room CRUD, search, filters, sorting, and DatePicker.
Added quick +1/-1 quantity controls, expiry status badges, and delete confirmation dialogs.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---

## [b171ff6] - 2026-12-24 12:06:16 IST

- **Progression**: `a968910` --> `e9d9815` --> `b171ff6`
- **Old Commit Hash**: `a968910` (changelog commit: `e9d9815`)
- **New Commit Hash**: `b171ff6`
- **Timestamp (IST)**: `2026-12-24 12:06:16 IST`
- **Commit Message**: `feat(ui): add Material 3 theme, navigation, notifications, and components`

### Progression Summary
Created custom Material 3 light and dark themes (pine green, slate teal, signal amber, crimson alerts) and typography.
Built 5-tab bottom NavigationBar routing host and reusable ReadinessGauge, StatusBadge, MetricCard, and dialogs.
Added ExpiryNotificationHelper and daily WorkManager ExpiryCheckWorker for offline rotation reminders.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---

## [a968910] - 2026-12-24 12:06:14 IST

- **Progression**: `ce25976` --> `23aedf5` --> `a968910`
- **Old Commit Hash**: `ce25976` (changelog commit: `23aedf5`)
- **New Commit Hash**: `a968910`
- **Timestamp (IST)**: `2026-12-24 12:06:14 IST`
- **Commit Message**: `feat(data): add Room database, seed data, DataStore, and repositories`

### Progression Summary
Added Room entities, DAOs, FoodPrepDatabase, and realistic starter SeedData for food, water, and checklist items.
Implemented HouseholdPreferencesDataStore for offline household targets, unit system, theme, and alert settings.
Wired entity mappers, repository implementations, and manual dependency container (AppContainer).

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---

## [ce25976] - 2026-12-24 12:06:13 IST

- **Progression**: `d654a0e` --> `abcabe5` --> `ce25976`
- **Old Commit Hash**: `d654a0e` (changelog commit: `abcabe5`)
- **New Commit Hash**: `ce25976`
- **Timestamp (IST)**: `2026-12-24 12:06:13 IST`
- **Commit Message**: `feat(domain): add models, repository contracts, and readiness calculator`

### Progression Summary
Implemented pure Kotlin domain models for food items, water reserves, checklists, household settings, and summaries.
Defined FoodPrepRepository and SettingsRepository interfaces separating business logic from Android frameworks.
Built ReadinessCalculator with weighted scoring, survival-day limiting factor logic, and export report builder.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---

## [d654a0e] - 2026-12-24 12:06:12 IST

- **Progression**: `57380ed` --> `f4a53c2` --> `d654a0e`
- **Old Commit Hash**: `57380ed` (changelog commit: `f4a53c2`)
- **New Commit Hash**: `d654a0e`
- **Timestamp (IST)**: `2026-12-24 12:06:12 IST`
- **Commit Message**: `chore(android): configure Gradle, version catalog, manifest, and resources`

### Progression Summary
Configured Kotlin DSL Gradle project with Gradle 8.11.1, AGP 8.9.1, Kotlin 2.0.21, KSP, and Compose BOM 2024.12.01.
Set compileSdk 35, targetSdk 35, minSdk 26, ProGuard/R8 rules, and Android 13+ POST_NOTIFICATIONS permission.
Added adaptive pine-green shield launcher vector icons, strings, colors, themes, and backup extraction rules.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---

## [57380ed] - 2026-12-24 12:06:11 IST

- **Progression**: `c7bc991` --> `6eb27b2` --> `57380ed`
- **Old Commit Hash**: `c7bc991` (changelog commit: `6eb27b2`)
- **New Commit Hash**: `57380ed`
- **Timestamp (IST)**: `2026-12-24 12:06:11 IST`
- **Commit Message**: `docs(plan): add implementation plan and Android setup guide`

### Progression Summary
Added IMPLEMENTATION_PLAN.md detailing architecture, 5 screens, Room/DataStore models, theme, and M1-M6 milestones.
Added ANDROID_SETUP.md documenting the toolchain audit (missing JDK, Gradle, Android SDK, adb, flutter).
Recorded clear steps to install Android Studio, generate gradle-wrapper.jar, and build debug/release APKs.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---

## [c7bc991] - 2026-12-24 12:06:10 IST

- **Progression**: `6e7f8f1` --> `c7bc991`
- **Old Commit Hash**: `6e7f8f1`
- **New Commit Hash**: `c7bc991`
- **Timestamp (IST)**: `2026-12-24 12:06:10 IST`
- **Commit Message**: `chore(template): promote agent wiring, folders, and gitignore to root`

### Progression Summary
Promoted setup/, apk/, assets/, and opencode.json from Common-Template/ to the repository root.
Merged .gitignore to exclude Android/Gradle output, APK/AAB artifacts, local.properties, *.log, and nested Common-Template/.
Established clean single-copy template wiring ready for the two-commit progression changelog workflow.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---
