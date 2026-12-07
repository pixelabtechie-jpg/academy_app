# Academy Manager

A sports academy management Android application built with **Kotlin**, **Jetpack Compose (Material 3)**, **Hilt**, **Room**, and **Firebase** following **MVVM + Clean Architecture**.

## Features

- **Role-Based Access**: Owner, Coach, and Parent/Student flows.
- **Phone OTP & Dev Bypass Auth**: Firebase Phone Authentication plus a quick Dev PIN (`123456`) for local testing.
- **Dashboard**: Overview of active students, batches, fee collection metrics, and quick actions.
- **Student Management**: Add, edit, view, and filter students by batch.
- **Batch Management**: Configure sports, schedules, coaches, courts, capacities, and monthly fees.
- **Attendance Tracking**: Mark daily attendance (`PRESENT`, `ABSENT`, `LATE`) and review session history.
- **Fee Management (Mocked UI)**: Track `PAID`, `PENDING`, and `OVERDUE` invoices and mark payments in-app (no real payment gateway).
- **Notifications**: Push notifications via Firebase Cloud Messaging (FCM) and an in-app Notification Center.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM + Clean Architecture (`domain`, `data`, `presentation`)
- **DI**: Hilt
- **Backend**: Firebase Auth, Cloud Firestore, Firebase Cloud Messaging, Firebase Storage
- **Local Persistence**: Room
- **SDK**: Min SDK 24 / Target SDK 35 / Compile SDK 35
- **Build System**: Gradle (Kotlin DSL)

## Prerequisites

- **Android Studio** Ladybug or newer (JDK 11+)
- **Android SDK 35** installed
- **Firebase Project** with Firestore, Phone Authentication, Cloud Messaging, and Storage enabled
- **Python 3.9+** (only required to run the Firestore seed script)

## Firebase Configuration

1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
2. Register an Android app with package name `com.academymanager.app`.
3. Download `google-services.json` and place it at:
   ```text
   app/google-services.json
   ```
4. In the Firebase Console:
   - Enable **Authentication → Sign-in method → Phone**.
   - Enable **Cloud Firestore** (start in test mode for development, or configure security rules for `users` and `academies`).
   - Enable **Cloud Messaging** and **Storage**.

## Seeding Firestore Sample Data

The repository includes `scripts/seed_firestore.py` to populate Firestore under `academies/default_academy` (matching `AuthViewModel.DEFAULT_ACADEMY_ID`) with:

- **1 Academy** (`default_academy`)
- **3 Coaches**
- **5 Batches** (Cricket, Football, Badminton, Tennis, Basketball)
- **15 Students**
- **30 Days of Attendance Sessions**
- **20 Notifications**
- **15 Fee Invoices**

### Run the Seed Script

1. Download a **Service Account Key** JSON from **Firebase Console → Project Settings → Service accounts → Generate new private key**.
2. Install the Python dependency:
   ```bash
   pip install firebase-admin
   ```
3. Run the script:
   ```bash
   python scripts/seed_firestore.py --service-account path/to/serviceAccountKey.json
   ```
   Optional flags:
   - `--reset`: Clears existing documents in seeded subcollections before inserting fresh data.
   - `--academy-id <id>`: Seeds a custom academy ID instead of `default_academy`.

## Dev Login (PIN `123456`)

To test the app without SMS OTP verification:

1. Launch the app and go to the **Phone Input** screen.
2. Tap **Dev Bypass Login** (or enter the Dev PIN prompt).
3. Enter PIN **`123456`**.
4. Choose a role (**Owner**, **Coach**, or **Parent**) on the Role Selection screen to open the corresponding dashboard.

## Build & Run

### Using Gradle CLI

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest

# Install on a connected device or emulator
./gradlew installDebug
```

On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`.

### Using Android Studio

1. Open `d:\academy` in Android Studio.
2. Wait for Gradle sync to finish.
3. Select an Android emulator or physical device (API 24+).
4. Click **Run** (`Shift + F10`).
