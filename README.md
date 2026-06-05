# 🌱 Grove — Self-Study Habit Tracker

> A study companion app that helps learners stay consistent with self-study by tracking their study boards, organizing subjects, and building daily learning habits — all in one place.

**SDG 4: Quality Education** — Grove supports inclusive, equitable, lifelong learning by giving learners a structured space to plan, focus, and stick with their study goals.

---

##  Problem Statement

Many learners struggle to stay consistent with self-study because they lack a simple tool to track their goals and subjects. Grove solves this by letting users create study boards, organize subjects, and build daily learning habits — turning the phone itself into a focus tool rather than a distraction.

---

## Features

###  Core (Project 1 foundation)
-  **Home** — personalized greeting, study streak, board stats, SDG mission card
-  **Library** — view, create, edit and delete personal study boards (full CRUD)
-  **Search** — real-time filtering across board title, subject, and goal
-  **Profile** — editable username + bio, real engagement stats (boards / sessions / streak)

###  Project 2 additions
-  **Camera + OCR** — scan a book cover with the camera; on-device text recognition (ML Kit) reads the title; tap to auto-fill the study board form
-  **Accelerometer "Focus Mode"** — place phone face-down to start a study timer; pick it up = timer pauses; sessions saved to Room
-  **Study Streak** — counts consecutive days with at least one focus session; updates live on Home
-  **REST API integration** — search real books via the Open Library API
- ️ **Community Boards (Firebase Firestore)** — publish a board to share with other learners; browse the community feed
-  **Custom earthy theme** — forest greens + warm creams, serif headlines (Lora), polished for the "journal" feel

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM with `ViewModel`, `StateFlow` |
| Navigation | Jetpack Navigation Compose |
| Local DB | Room (boards + focus sessions) |
| Cloud DB | Firebase Firestore (community boards) |
| Persistence | SharedPreferences (user profile) |
| REST API | Retrofit + Moshi → Open Library API |
| Image loading | Coil |
| Camera | CameraX (Preview + ImageCapture) |
| OCR | Google ML Kit (Text Recognition) |
| Sensor | Android `SensorManager` (Accelerometer) |
| Typography | Google Fonts (Lora serif) |

---

##  Architecture

```
┌─────────────────────────────────────────────────┐
│                   UI (Compose)                  │
│  Home · Search · Library · Profile · ...        │
└────────────────────┬────────────────────────────┘
                     │ collects StateFlow
┌────────────────────┴────────────────────────────┐
│                GroveViewModel                   │
│  Single source of truth for the UI              │
└─────┬───────────┬───────────┬───────────┬───────┘
      │           │           │           │
┌─────┴────┐ ┌────┴────┐ ┌────┴────┐ ┌────┴────┐
│ Room     │ │Firestore│ │Open Lib │ │ Sensor  │
│ Boards + │ │Community│ │  API    │ │ Manager │
│ Sessions │ │ Boards  │ │(Retro-) │ │ (Acc.)  │
└──────────┘ └─────────┘ └─────────┘ └─────────┘
```

Each data source lives behind a repository so the ViewModel doesn't care where data comes from. Dependencies are wired through an `AppContainer` (constructor injection via a `ViewModelFactory`).

---

##  Setup Instructions

### Requirements
- Android Studio (latest stable)
- Min SDK 24 / Target SDK 34+
- A real Android device for the camera and sensor features (emulator camera is limited)

### 1. Clone
```bash
git clone https://github.com/<your-username>/A209793_AzamAfiqBinAzuddin_DrNazatul_Project2.git
cd A209793_AzamAfiqBinAzuddin_DrNazatul_Project2
```

### 2. Add `google-services.json`
The Firebase config file is **not** committed to this repo for security reasons. To run the app:

1. Go to [Firebase Console](https://console.firebase.google.com) and create a new project.
2. Add an Android app with package name:
   `com.example.a209793_azamafiqbinazuddin_drnazatul_project2`
3. Download `google-services.json` and place it in `app/google-services.json`.
4. In the Firebase console, enable **Firestore Database** in **test mode**.

### 3. Build and run
Open the project in Android Studio → wait for Gradle sync → run on a connected device.

### 4. Permissions on first launch
- **Camera** — required for OCR scanning (book titles).
- No login or account creation is needed.

---

##  Project Structure

```
app/src/main/java/.../project2/
├── data/                     ← all data classes + repositories
│   ├── DataSource.kt         (StudyBoard, FocusSession, UserProfile)
│   ├── StudyBoardDao.kt
│   ├── StudyBoardRepository.kt
│   ├── FocusSessionDao.kt
│   ├── FocusSessionRepository.kt
│   ├── ProfilePreferences.kt
│   ├── FirebaseRepository.kt
│   ├── BookApiService.kt     (Retrofit)
│   ├── BookRepository.kt
│   ├── Book.kt
│   ├── CommunityBoard.kt
│   ├── GroveDatabase.kt
│   └── AppContainer.kt       (dependency injection)
├── sensor/
│   └── MotionDetector.kt     (Accelerometer wrapper)
├── screen/                   ← all Compose screens
│   ├── HomeScreen.kt
│   ├── SearchScreen.kt
│   ├── LibraryScreen.kt
│   ├── ProfileScreen.kt
│   ├── AddBoardScreen.kt
│   ├── BoardDetailScreen.kt
│   ├── CommunityBoardsScreen.kt
│   ├── FocusModeScreen.kt
│   ├── ScanTitleScreen.kt    (Camera + ML Kit)
│   └── GroveViewModel.kt
├── ui/theme/
│   ├── Color.kt              (Grove earthy palette)
│   ├── Theme.kt
│   └── Type.kt               (Lora serif + system sans)
├── MainActivity.kt
└── GroveApplication.kt
```

---

##  APIs Used

- **[Open Library Search API](https://openlibrary.org/dev/docs/api/search)** — searches real books by title. No API key required, free for public use.
- **[Firebase Firestore](https://firebase.google.com/docs/firestore)** — cloud NoSQL database for community boards.

---

##  Lessons Learned

- Working across **four data sources** (Room, Firestore, REST API, sensors) made me appreciate the repository pattern. Each pillar had its own quirks, but the ViewModel only saw clean Flows.
- **Network debugging is real.** I initially used the Google Books API, hit rate-limiting (HTTP 429), tried to fix it with a Google Cloud API key, struggled with project / restriction setup, then swapped to Open Library — which needs no key. Sometimes the right fix is choosing a simpler tool.
- **Sensor work needs lifecycle care.** `SensorManager.registerListener` must be paired with `unregisterListener` or the sensor keeps running in the background. Wrapping the accelerometer in a `callbackFlow` made this cleanup automatic.
- **Compose's `LaunchedEffect` with multiple keys** is a beautiful way to express "run a coroutine while these conditions hold" — used for the focus timer to start/pause on phone orientation changes.

---

##  Acknowledgements

- **AI assistance:** Anthropic Claude (Opus) was used as a coding mentor throughout development. I only use AI for explaining concepts, reviewing my code, suggesting improvements, and helping debug issues. All design decisions, problem-solving, and final code were validated and committed by me. 
- **APIs:** Open Library (book data), Firebase (cloud storage).
- **Fonts:** Lora by Cyreal (Google Fonts).
- **Icons:** Material Symbols.
- **Hero images:** Public-domain Japanese woodblock art for the SDG and Daily Tip cards.

---

##  Author

**Azam Afiq bin Azuddin**
Matric No: A209793
Course: **TM2213 — Mobile Application Programming**
Instructor: **Dr. Nazatul Aini binti Abd Majid**
Universiti Kebangsaan Malaysia

---

##  License

This project is submitted for academic purposes as part of TM2213 Project 2.