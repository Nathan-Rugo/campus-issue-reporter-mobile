# WARP.md

This file provides guidance to WARP (warp.dev) when working with code in this repository.

## Project Overview

**Campus Issue Reporter** is an Android application for reporting and tracking campus issues. Built with Kotlin and Jetpack Compose using Material Design 3.

- **Package**: `com.project.campusissuereporter`
- **Min SDK**: 24
- **Target SDK**: 34
- **Compile SDK**: 36
- **JVM Target**: 17

## Firebase Setup

**IMPORTANT**: Before building the app, you must set up Firebase:

1. See `FIREBASE_SETUP.md` for detailed instructions
2. Download `google-services.json` from Firebase Console
3. Place it in `app/google-services.json`
4. Enable Email/Password and Google authentication in Firebase Console
5. Get SHA-1 certificate and add to Firebase:
   ```powershell
   .\gradlew.bat signingReport
   ```

**Without `google-services.json`, the build will fail.**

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
- **Architecture**: MVVM pattern with Repository pattern
- **Navigation**: Jetpack Navigation Compose
- **Authentication**: Firebase Auth (Email/Password + Google Sign-In)
- **Database**: Firebase Firestore (cloud), Room (local cache - not yet implemented)
- **Dependency Injection**: None (manual instantiation)
- **Async**: Kotlin Coroutines

### Project Structure

```
app/src/main/java/com/project/campusissuereporter/
├── MainActivity.kt                    # Entry point, navigation, bottom nav
├── components/
│   └── common/                        # Reusable composables
│       ├── IssueCard.kt              # Issue display card
│       ├── PageComponents.kt         # PageTitle, FieldLabel, BodyText
│       └── TextInput.kt              # (Stub)
├── data/                              # Data layer
│   ├── FirebaseAuthRepository.kt     # Firebase authentication logic
│   ├── SessionManager.kt             # (Legacy) Session persistence
│   ├── AppDatabase.kt                # (Legacy) Room database
│   ├── User.kt                       # (Legacy) User entity
│   ├── UserDao.kt                    # (Legacy) User DAO
│   └── AuthRepository.kt             # (Legacy) Room-based auth
├── domain/                            # (Empty) Business logic
└── ui/                                # UI layer
    ├── screens/                       # App screens
    │   ├── LoginScreen.kt            # Email/Password + Google Sign-In
    │   ├── SignupScreen.kt           # Account creation
    │   └── ForgotPasswordScreen.kt   # Password reset
    └── theme/                         # Material 3 theming
        ├── Color.kt                   # Light/Dark color schemes
        ├── Theme.kt                   # Theme composable
        └── Type.kt                    # JetBrains Mono NL typography
```

### Authentication Flow

The app uses **Firebase Authentication** with multiple sign-in methods:
- **Email/Password**: Standard email-based authentication
- **Google Sign-In**: One-tap Google authentication
- **Password Reset**: Email-based password recovery

Authentication is managed by `FirebaseAuthRepository` with the following flow:
1. Check if user is logged in on app start
2. If logged in → Navigate to main app
3. If not → Show login/signup screens
4. After successful auth → Auto-navigate to main app

### Navigation Pattern

The app uses a **two-tier navigation system**:

#### Auth Navigation
- Login screen (with forgot password and Google Sign-In)
- Signup screen (with Google Sign-In)
- Forgot Password screen

#### Main App Navigation (Bottom Bar)
- **Discover**: Browse reported issues
- **Report**: Submit new issues
- **Profile**: User profile and settings

Navigation is handled via `NavHostController` in `MainActivity.kt` using sealed class patterns.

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

- **Typography**: JetBrains Mono NL font (Regular, Medium, SemiBold, Bold)
- **Colors**: Custom light/dark themes with primary blue (#02338D)
- **Splash Screen**: Animated vector drawable with path drawing animation
- **Dynamic Color**: Disabled to use custom theme colors
- Material Icons Extended available for additional icons

## Common Issues

### Firebase Setup Required
The app **will not build** without `google-services.json` in the `app/` directory. See `FIREBASE_SETUP.md` for setup instructions.

### Google Sign-In Requires SHA-1
Google Sign-In will fail if SHA-1 certificate is not added to Firebase Console. Get it with:
```powershell
.\gradlew.bat signingReport
```

### Missing Package Declarations
Always include package declarations at the top of Kotlin files:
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
