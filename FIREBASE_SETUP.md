# Firebase Setup Instructions

## 1. Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project" or select existing project
3. Enter project name: `Campus Issue Reporter`
4. Disable Google Analytics (optional)
5. Click "Create project"

## 2. Add Android App to Firebase

1. In Firebase Console, click the Android icon to add an Android app
2. Enter package name: `com.project.campusissuereporter`
3. Enter app nickname: `Campus Issue Reporter` (optional)
4. Leave SHA-1 empty for now (needed later for Google Sign-In)
5. Click "Register app"

## 3. Download google-services.json

1. Download the `google-services.json` file
2. Place it in: `app/google-services.json`
   - **IMPORTANT**: The file must be in the `app/` directory, NOT the root directory

## 4. Enable Authentication Methods

1. In Firebase Console, go to **Build > Authentication**
2. Click "Get started"
3. Enable **Email/Password** sign-in method:
   - Click on "Email/Password"
   - Toggle "Enable"
   - Click "Save"

4. Enable **Google** sign-in method (for Google Sign-In):
   - Click on "Google"
   - Toggle "Enable"
   - Enter project support email
   - Click "Save"

## 5. Get SHA-1 Certificate for Google Sign-In

### Debug SHA-1 (for development):
Run this command in your project directory:
```powershell
.\gradlew.bat signingReport
```

Look for the SHA-1 under `Variant: debug` and `Config: debug`.

### Add SHA-1 to Firebase:
1. Go to Firebase Console > Project Settings
2. Scroll to "Your apps" section
3. Click on your Android app
4. Click "Add fingerprint"
5. Paste the SHA-1 certificate
6. Click "Save"
7. **Download the updated `google-services.json`** and replace the old one

## 6. Set up Firestore Database (Optional - for storing user profiles)

1. In Firebase Console, go to **Build > Firestore Database**
2. Click "Create database"
3. Choose **Start in test mode** (for development)
4. Select a location (choose closest to you)
5. Click "Enable"

## 7. Verify Setup

After placing `google-services.json` in the `app/` directory:
1. Sync Gradle
2. Build the project: `.\gradlew.bat build`
3. If successful, Firebase is configured correctly!

## Troubleshooting

- **Build fails**: Make sure `google-services.json` is in `app/` directory
- **Google Sign-In not working**: Make sure SHA-1 certificate is added to Firebase
- **Authentication fails**: Check if Email/Password and Google auth are enabled in Firebase Console
