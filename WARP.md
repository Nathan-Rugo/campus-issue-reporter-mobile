# WARP.md

This file provides guidance to WARP (warp.dev) when working with code in this repository.

## Project Overview

**Campus Issue Reporter** is an Android application for reporting and tracking campus issues. Built with Kotlin and Jetpack Compose using Material Design 3.

- **Package**: `com.project.campusissuereporter`
- **Min SDK**: 24
- **Target SDK**: 34
- **Compile SDK**: 36
- **JVM Target**: 17

## Development Commands

### Build & Run

```powershell
# Build the project
.\gradlew.bat build

# Clean build artifacts
.\gradlew.bat clean

# Build debug APK
.\gradlew.bat assembleDebug

# Build release APK
.\gradlew.bat assembleRelease

# Install debug APK on connected device
.\gradlew.bat installDebug
```

### Testing

```powershell
# Run unit tests
.\gradlew.bat test

# Run instrumented tests (requires connected device or emulator)
.\gradlew.bat connectedAndroidTest

# Run specific test class
.\gradlew.bat test --tests com.project.campusissuereporter.ExampleUnitTest
```

### Code Quality

```powershell
# Check dependencies for updates
.\gradlew.bat dependencyUpdates

# Generate dependency tree
.\gradlew.bat dependencies
```

## Architecture Overview

### Tech Stack

- **UI Framework**: Jetpack Compose with Material 3
- **Architecture**: MVVM pattern (Room + ViewModel prepared, not yet implemented)
- **Navigation**: Jetpack Navigation Compose
- **Database**: Room (configured via KSP, entities not yet defined)
- **Dependency Injection**: None (manual instantiation)
- **Async**: Kotlin Coroutines

### Project Structure

```
app/src/main/java/com/project/campusissuereporter/
├── MainActivity.kt              # Entry point, navigation scaffold
├── components/                  # Reusable UI components
│   └── common/                  # Common composables
│       ├── IssueCard.kt         # Issue display card with status/upvotes
│       └── TextInput.kt         # (Stub) Text input component
├── data/                        # (Empty) Data layer - Room entities, DAOs, repositories
├── domain/                      # (Empty) Business logic - use cases, models
└── ui/                          # UI layer
    ├── components/              # (Empty) Screen-specific components
    └── theme/                   # Material 3 theming
        ├── Color.kt             # Color definitions
        ├── Theme.kt             # Theme composable
        └── Type.kt              # Typography styles
```

### Navigation Pattern

The app uses a **bottom navigation bar** with three main screens:
- **Discover**: Browse reported issues
- **Report**: Submit new issues
- **Profile**: User profile and settings

Navigation is handled via `NavHostController` in `MainActivity.kt` using a sealed class pattern (`NavigationItem`).

### Key Components

#### IssueCard
A reusable composable for displaying campus issues with:
- Category and status pill tags
- Location display
- Description with text overflow
- Upvote chip with count
- DateTime stamp

#### Issue Data Model
```kotlin
data class Issue(
    val description: String,
    val category: String,
    val status: String,
    val location: String,
    val upvotes: Int,
    val dateTime: String
)
```

### Planned Architecture (Not Yet Implemented)

The project structure suggests a clean architecture approach:
- `data/` - Room database entities, DAOs, and repository implementations
- `domain/` - Use cases and domain models
- ViewModels to manage UI state and business logic

## Development Guidelines

### Package Names
All new Kotlin files must declare the correct package at the top:
```kotlin
package com.project.campusissuereporter.<subpackage>
```

Missing package declarations (as seen in `IssueCard.kt` and `TextInput.kt`) will cause build errors.

### Jetpack Compose Patterns

1. **Stateless Composables**: Keep UI components stateless where possible, passing data and callbacks as parameters
2. **Preview Functions**: Add `@Preview` annotations for all composables to enable Android Studio preview
3. **Modifier Parameters**: Always accept a `Modifier` parameter (default to `Modifier`) as the last parameter
4. **Material 3**: Use Material 3 components (`androidx.compose.material3.*`) consistently

### Room Database Setup

When implementing the database layer:
1. Define entities in `data/` with `@Entity` annotation
2. Create DAOs in `data/` with `@Dao` annotation
3. Create the database class with `@Database` annotation
4. Use KSP annotation processor (already configured) - it will generate code in `app/build/generated/ksp/`

### Navigation

To add new screens:
1. Add a new object to the `NavigationItem` sealed class in `MainActivity.kt`
2. Create the screen composable
3. Add a `composable()` entry in `AppNavHost`
4. Add the navigation item to the `items` list in `AppBottomNavigationBar`

### Theme & Styling

- Dynamic color is enabled by default (Android 12+)
- Custom theme: `CampusIssueReporterTheme`
- Splash screen configured via `Theme.CampusIssueReporter.Splash`
- Material Icons Extended available for additional icons

## Common Issues

### Missing Package Declarations
Several files are missing package declarations. Always include:
```kotlin
package com.project.campusissuereporter.components.common
```

### Import Resolution
Use fully qualified imports from the correct package when importing project files. Android Studio may suggest incorrect imports if package declarations are missing.

### KSP Generated Files
Room DAOs and database implementations are generated by KSP in `app/build/generated/ksp/`. If compilation fails, check for annotation processing errors in the build output.

### Gradle Sync
After modifying `build.gradle.kts` or `libs.versions.toml`, sync the project:
```powershell
.\gradlew.bat --refresh-dependencies
```
