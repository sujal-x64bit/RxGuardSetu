# RxGuard Setu 💊
### 🛡️ Smart Medication Safety, Adherence & Recall Monitoring

## 1. 📖 Introduction

**RxGuard Setu** is an offline-first Android application designed to simplify medication management through medicine inventory tracking, expiry monitoring, scheduled reminders, OCR-based medicine scanning, and recall verification.

It brings essential medication management functionalities together in one application, helping users organize their medicines, keep track of schedules, and identify potential medicine safety concerns.

### 🚀 What's Built Today

RxGuard Setu currently includes:

- 🗂️ **Digital Medicine Cabinet:** Add, edit, delete, and manage medicine records.
- 📷 **OCR-Based Scanning:** Capture medicine packaging and extract visible text using CameraX and Google ML Kit.
- ⏳ **Expiry Monitoring:** Track medicine expiry dates and configure expiry warnings.
- 🔔 **Medication Reminders:** Schedule reminders and receive notifications with Taken, Skipped, and Snooze (15 minutes) actions.
- 📊 **Adherence Tracking:** Record medication-related events.
- 🔎 **Recall Verification:** Import recall data through CSV and compare it against stored medicine records using multi-attribute matching.
- 💾 **Data Management:** Export medicine cabinet records and delete locally stored application data.
- 🌐 **Multilingual Interface:** English, Hindi, and Marathi support.
- 📱 **Offline-First Operation:** Core medicine management functionality uses local storage.

The application has been built, a release APK has been generated and installed on a physical Android device, and the main workflows have been tested by the development team.

🚧 **Current status:** Working hackathon prototype. It is not a clinically validated or production-certified medical application.

---

## 2. 🏗️ Architecture

RxGuard Setu follows an MVVM-based layered architecture with separation between presentation, business logic, and data management.

### 🧩 Architecture Overview

```text
                 Android Application
                         |
                         v
                Presentation Layer
                 Jetpack Compose
                         |
                         v
                   ViewModel
                UI State Management
                         |
                         v
                   Domain Layer
                Business Logic
                         |
                         v
                    Data Layer
                   Repository
                         |
                 +-------+-------+
                 |               |
                 v               v
             Room DB          DataStore
                 |               |
                 +-------+-------+
                         |
                         v
                  Local Storage
```

### 🔄 Supporting Workflows

📷 **Medicine Scanning**

```text
CameraX
   |
   v
Image Capture
   |
   v
Google ML Kit
   |
   v
Text Recognition
   |
   v
User Review
   |
   v
Medicine Cabinet
```

🔔 **Medication Reminders**

```text
Medication Schedule
        |
        v
    AlarmManager
        |
        v
 Android Notification
        |
        v
 Taken / Skipped / Snooze
        |
        v
  Adherence Records
```

🔎 **Recall Verification**

```text
Recall CSV Import
        |
        v
 Data Validation
        |
        v
Duplicate Handling
        |
        v
Multi-Attribute Matching
        |
        v
Medicine Cabinet Cross-Check
        |
        v
 Verification Result
```

### ⚙️ Architectural Principles

- 🧱 Separation of concerns.
- 📱 Local-first data management.
- 🛠️ Maintainable application structure.
- 🧪 Testable business logic.
- 🌐 Reduced dependence on network connectivity.

---

## 3. 🧰 Tech Stack

| Technology | Version / Details | Purpose |
|---|---|---|
| Kotlin | 2.0.21 (JVM 17) | Primary programming language |
| Jetpack Compose | BOM 2024.12.01 (Material 3) | Declarative Android UI |
| MVVM + Repositories | `Vm`, `CabinetRepository`, `ReminderRepository` | Application architecture |
| Room | 2.6.1 (KSP 2.0.21-1.0.28, DB v6) | Local database management |
| DataStore Preferences | 1.1.1 | Language & expiry warning preferences |
| CameraX | 1.4.1 (`camera2`, `lifecycle`, `view`) | Camera integration |
| Google ML Kit | `text-recognition:16.0.1` | On-device Latin text recognition |
| AlarmManager | `setAndAllowWhileIdle` | Scheduled medication reminders |
| Android Notifications | `NotificationCompat` | Reminder notifications & actions |
| Gradle / AGP | AGP 8.7.3 / Gradle 9.7.1 | Build automation (`compileSdk 35`, `minSdk 24`) |
| R8 | `isMinifyEnabled = true` (release) | Release code & resource optimization |

📱 **Platform:** Android

💻 **Development Environment:** Android Studio

---

## 4. 🚀 Run Locally

Follow these steps to build and run RxGuard Setu on your machine.

### 📋 Prerequisites

Install the following:

- Android Studio.
- A compatible JDK for the project's Gradle configuration.
- Android SDK.
- Android device or emulator.
- Git (optional).

### 1️⃣ Step 1: Clone the Repository

```bash
git clone https://github.com/sujal-x64bit/RxGuardSetu
```

Navigate to the project:

```bash
cd RxGuard-Setu
```

Replace the directory name if your repository uses a different name.

### 2️⃣ Step 2: Open the Project

1. Open Android Studio.
2. Select **Open**.
3. Choose the cloned project directory.
4. Wait for Gradle Sync to complete.
5. Resolve any SDK installation prompts.

### 3️⃣ Step 3: Run the Application

1. Connect an Android device or launch an emulator.
2. Enable USB debugging if using a physical device.
3. Select the application run configuration.
4. Click **Run**.

### 4️⃣ Step 4: Build Using Android Studio

You can build the application without manually executing Gradle commands in the terminal.

🏗️ **Build the application:**

1. Open the project in Android Studio.
2. Wait for Gradle Sync to finish.
3. Select **Build → Make Project**.
4. Wait for the build process to complete.

🐞 **Generate a Debug APK:**

1. Navigate to **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. Wait for the build to finish.
3. Android Studio will display a notification with the APK location.

📦 **Generate a Release APK:**

1. Navigate to **Build → Generate Signed Bundle / APK**.
2. Select **APK**.
3. Choose the existing signing configuration.
4. Complete the signing process.
5. Locate the generated release APK.

📲 **Generate a Release App Bundle (AAB):**

1. Navigate to **Build → Generate Signed Bundle / APK**.
2. Select **Android App Bundle**.
3. Configure the signing information.
4. Complete the build process.

⚠️ **Note:** Release builds require a valid signing configuration. Keep keystore files and passwords private.

---

## 5. 📁 Repository Layout

```text
RxGuardSetu/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/rxguard/setu/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── Vm.kt
│   │   │   │   ├── core/
│   │   │   │   │   ├── ui/Components.kt
│   │   │   │   │   ├── theme/Theme.kt
│   │   │   │   │   └── localization/Strings.kt
│   │   │   │   ├── data/
│   │   │   │   │   └── Data.kt
│   │   │   │   └── features/
│   │   │   │       ├── cabinet/ (Cabinet.kt, CabinetScreens.kt)
│   │   │   │       ├── reminders/ (Reminders.kt, ReminderReceiver.kt, ReminderScreens.kt)
│   │   │   │       ├── recall/ (Matcher.kt)
│   │   │   │       ├── scanner/ (Scanner.kt)
│   │   │   │       └── dashboard/ (Screens.kt)
│   │   │   ├── res/
│   │   │   │   ├── drawable/ic_launcher.xml
│   │   │   │   └── values/themes.xml
│   │   │   └── AndroidManifest.xml
│   │   └── test/java/com/rxguard/setu/
│   │       └── features/
│   │           ├── cabinet/CabinetTest.kt
│   │           ├── recall/ (MatcherTest.kt, RecallVerificationTest.kt)
│   │           └── reminders/ReminderTest.kt
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── gradle/wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── demo_recalls.csv
├── gradle.properties
├── settings.gradle.kts
└── README.md
```

### 🧭 Main File Responsibilities

| File(s) | Responsibility |
|---|---|
| `Data.kt` | Room database (`Db` v6), entities (`Recall`, `Check`, `Medicine`, `ReminderEntity`, `ReminderEventEntity`, `RecallAlertEntity`, `RecallSyncEntity`), DAOs, and migrations |
| `Cabinet.kt`, `Reminders.kt`, `Matcher.kt` | Repository classes, expiry/adherence calculations, CSV parsing, and multi-attribute recall matching |
| `Vm.kt` | `AndroidViewModel` managing UI state, DataStore preferences, and background coroutines |
| `MainActivity.kt`, `Screens.kt`, `CabinetScreens.kt`, `ReminderScreens.kt`, `Components.kt`, `Theme.kt`, `Strings.kt` | Jetpack Compose UI, navigation, Material 3 theme, and EN/HI/MR strings |
| `Scanner.kt`, `ReminderReceiver.kt` | CameraX + ML Kit OCR integration and `AlarmManager` / notification broadcast receiver |
| `test/java/com/rxguard/setu/` | Local JVM unit tests |

---

## 6. 🧪 Testing

The project includes unit test suites for important application functionality.

| Test Suite | Coverage Area |
|---|---|
| MatcherTest | Medicine and recall matching |
| CabinetTest | Medicine cabinet operations |
| ReminderTest | Reminder-related logic |
| RecallVerificationTest | Recall verification |

### ✅ Verification Status

- ✅ Unit test suites (`MatcherTest`, `CabinetTest`, `ReminderTest`, `RecallVerificationTest`) are implemented in `app/src/test/java/com/rxguard/setu/`.
- ⚠️ Note: `gradlew.bat` / `gradlew` are not included in the repository root; open the project in Android Studio to sync Gradle, run unit tests, and build debug/release APKs or AABs.

---

## 7. 🗺️ Roadmap

The following roadmap describes planned improvements. These items are not necessarily implemented in the current version.

### ✅ Completed — Current Prototype

- [x] Digital medicine cabinet.
- [x] Medicine scanning with OCR.
- [x] Expiry monitoring.
- [x] Medication reminders.
- [x] Adherence event tracking.
- [x] CSV-based recall import.
- [x] Multi-attribute recall verification.
- [x] Duplicate recall handling.
- [x] Data export and deletion controls.
- [x] English, Hindi, and Marathi support.
- [x] Release APK generation and device testing.

### 🔜 Planned — Next Improvements

- [ ] Integration with verified official medicine recall sources.
- [ ] Automated recall data updates.
- [ ] Improved OCR accuracy and medicine information extraction.
- [ ] Expanded automated testing and device compatibility checks.
- [ ] Improved accessibility and user experience.
- [ ] Enhanced medication adherence analytics.

### 🔮 Future Scope

- [ ] Optional secure cloud backup and synchronization.
- [ ] Caregiver and family medication management.
- [ ] Additional regional language support.
- [ ] More advanced medicine identification capabilities.
- [ ] Expanded integrations with trusted healthcare information sources.

---

## 8. ⚠️ Important Disclaimer

RxGuard Setu is a medication organization and safety-awareness prototype.

- 🔍 OCR results must be checked by the user.
- 📄 Recall verification depends on the imported dataset.
- ⚠️ An absence of a recall match does not establish that a medicine is safe.
- 🩺 The application does not replace doctors, pharmacists, or official medicine safety authorities.
- 🚫 Do not use the application as the sole basis for medication or treatment decisions.

---

**RxGuard Setu — Making Medication Management Smarter, Safer, and More Accessible.**