# Campus Issue Reporter

An Android application for reporting and managing campus issues, built with Kotlin and Jetpack Compose.

## Features

### User Features
- **Authentication**: Email/password and Google Sign-In support
- **Issue Reporting**: Report campus issues with descriptions, locations, and photos
- **Issue Discovery**: Browse all issues or filter by your own submissions
- **Profile Management**: 
  - Upload and update profile pictures
  - Edit display name
  - View reported issues
- **Real-time Updates**: Profile changes (username and picture) are immediately reflected across the app

### Admin Features
- **Admin Dashboard**: Separate interface for administrators
- **Issue Management**: View and manage all reported issues
- **Status Updates**: Update issue statuses (Pending, In Progress, Resolved)
- **Admin Profile**: Same profile management features as regular users

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Architecture**: Clean Architecture (Data, Domain, Presentation layers)
- **Backend**: Firebase
  - Authentication (Email/Password, Google Sign-In)
  - Firestore (Database)
  - Storage (Profile pictures and issue photos)
- **Image Loading**: Coil
- **Local Database**: Room

## Firebase Setup

1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
2. Add an Android app to your Firebase project
3. Download `google-services.json` and place it in the `app/` directory
4. Enable the following in Firebase Console:
   - **Authentication**: Email/Password and Google Sign-In
   - **Firestore Database**: Create a database with appropriate security rules
   - **Storage**: Enable Cloud Storage with security rules

### Firebase Storage Rules

```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Profile Images: Users can only write to their own profile image
    match /profileImages/{userId}/profile.jpg {
      allow read: if request.auth != null;
      allow write: if request.auth != null 
                   && request.auth.uid == userId
                   && request.resource.size < 5 * 1024 * 1024  // 5MB limit
                   && request.resource.contentType.matches('image/.*');
    }
    
    // Issue Images: Authenticated users can read/write
    match /issueImages/{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null
                   && request.resource.size < 10 * 1024 * 1024;  // 10MB limit
    }
  }
}
```

## Admin Setup

This app uses Firebase Authentication Custom Claims to manage admin access. See [ADMIN_SETUP.md](ADMIN_SETUP.md) for detailed instructions.

### Quick Start

1. Download your Firebase service account key from Firebase Console
2. Install dependencies: `npm install firebase-admin`
3. Run the setup script: `node set-admin-claims.js`

The following users are configured as admins:
- nathan.githinji@strathmore.edu
- brown.wangeci@strathmore.edu
- sharlet.kirui@strathmore.edu

## Building the App

### Prerequisites
- Android Studio Hedgehog or newer
- JDK 17 or newer
- Android SDK with minimum API level 24

### Build Steps
1. Clone the repository
2. Open the project in Android Studio
3. Add `google-services.json` to the `app/` directory
4. Sync Gradle files
5. Run the app on an emulator or physical device

### Command Line Build
```bash
./gradlew assembleDebug
```

## Project Structure

```
app/src/main/java/com/project/campusissuereporter/
├── data/               # Data layer (repositories, local DB, Firebase)
│   ├── local/         # Room database
│   ├── manager/       # Utility managers (ProfilePictureManager)
│   ├── model/         # Data models
│   └── repository/    # Repository implementations
├── domain/            # Domain layer (business logic)
│   ├── model/        # Domain models
│   └── repository/   # Repository interfaces
└── ui/               # Presentation layer
    ├── screens/      # UI screens
    ├── theme/        # App theme
    └── viewmodel/    # ViewModels
```

## Key Features Implementation

### Profile Picture Upload
- Uses Firebase Storage for image storage
- Supports camera icon overlay for easy updates
- Images are stored at `/profileImages/{userId}/profile.jpg`
- Loaded using Coil's AsyncImage with automatic caching

### Real-time UI Updates
- Profile picture changes are immediately reflected in navigation bars
- Username changes are immediately visible on the Discover page
- Uses LaunchedEffect with route tracking to trigger recomposition

### Admin Authentication
- Custom claims are checked on login/signup
- Users are routed to appropriate interface (admin vs. user)
- Token refresh ensures latest claims are retrieved

## Security

- All Firebase operations require authentication
- Storage rules enforce user-specific access for profile pictures
- Custom claims prevent client-side admin privilege manipulation
- File size and type restrictions on uploads

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## License

[Add your license information here]

## Support

For issues and questions, please open an issue on GitHub or contact the development team.
