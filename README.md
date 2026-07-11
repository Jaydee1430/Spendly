# Spendly

Spendly is a Kotlin Android app to track personal spending and budgets. It provides a local Room-style persistence layer, seeded example data, and an Android UI to view and manage expenses and preferences.

## Stack
- **Language(s):** Kotlin (Android), XML (resources/manifest)
- **Framework / runtime:** Android SDK (Gradle + Kotlin DSL)
- **Notable libraries:** Room-like persistence (Entities/Daos/Database), Android Jetpack components (ViewModel/LiveData/Compose or XML UI as used in the repo), Gradle Kotlin DSL

## Project structure
```
app/                         Android application module
  build.gradle.kts           module Gradle (Kotlin DSL) config
  proguard-rules.pro         proguard config for release builds
  src/
    main/
      AndroidManifest.xml
      java/com/example/spendly_/    Kotlin source packages
        MainActivity.kt      app entry activity
        SpendlyApp.kt        application bootstrap
        data/                persistence & repository
          Converters.kt
          Daos.kt
          Entities.kt
          SeedData.kt
          SpendlyDatabase.kt
          SpendlyRepository.kt
          UserPrefs.kt
        ui/                  UI screens and components
    androidTest/             instrumentation tests
    test/                    unit tests
build.gradle.kts             root Gradle config
gradle.properties            Gradle properties
gradle/                     Gradle wrapper files
gradlew / gradlew.bat        Gradle wrapper
.gitignore
```

How it fits together:
- MainActivity and SpendlyApp bootstrap the UI and wire up the data layer.
- The data package holds entities, DAOs, a database class, and a repository that exposes data to the UI.
- SeedData.kt populates sample categories and expense records so you can explore the app without external services.

## How to run
Prerequisites
- Java JDK (compatible with the project's Gradle/JDK requirements)
- Android SDK (ensure build-tools and platforms required by the project are installed)
- Android Studio (recommended) or command-line Gradle

Quick start (Android Studio)
1. Open the project in Android Studio.
2. Let Gradle sync and install any SDK components prompted by the IDE.
3. Run the app on an emulator or connected device (Run → Run 'app').

Command line (from repository root)
```bash
# build debug APK
./gradlew assembleDebug

# install to connected device/emulator
./gradlew installDebug

# run unit tests
./gradlew test

# run instrumentation tests (requires emulator/device)
./gradlew connectedAndroidTest
```

Environment notes
- Ensure ANDROID_HOME (or the SDK path configured in Android Studio) points to an installed Android SDK.
- Ensure JAVA_HOME points to an appropriate JDK version required by the project/Gradle.

## Development notes
- Review app/src/main/java/com/example/spendly_/data to understand the schema and data-access patterns.
- SeedData.kt contains example categories and expense records used to populate the DB on first run.
- UserPrefs.kt centralizes local preferences; adjust it if you want to switch to Jetpack DataStore or add more settings.
- UI screens are under the ui package—use them as starting points for changes.

## Contributing
- Open issues describing bugs or feature requests.
- Follow the existing architecture: keep UI thin and use the repository for data access.
- Add unit tests for data-layer logic and instrumentation tests for key UI flows.

## License
Add a LICENSE file to this repository or replace this section with an existing license.

## Questions you might ask next
- Where in the `ui/` package are the primary screens (list, detail, add expense) implemented?
- Does `UserPrefs.kt` use Jetpack DataStore or SharedPreferences, and should it be migrated to DataStore?
- Should `SeedData.kt` be extended to include additional currencies or categories for localization?
