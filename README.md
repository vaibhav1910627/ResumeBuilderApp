# 📄 Resume Builder Android App

[![Android CI/CD](https://github.com/vaibhav1910627/ResumeBuilderApp/actions/workflows/android.yml/badge.svg)](https://github.com/vaibhav1910627/ResumeBuilderApp/actions/workflows/android.yml)

A modern, native Android application built with **Kotlin**, **Jetpack Compose**, and **Dagger Hilt** featuring **Multiple Resume Profiles (Draft Manager)**, an **ATS Resume Completeness Engine**, **Dynamic Resume Template Engine (600+ Variations & Real-Time Template Picker Bottom Sheet)**, **Spring-Physics Step Bar**, **Auth Theme**, **3D Hedgehog Mascot**, **Android 15 Edge-to-Edge Insets**, **Offline-First Architecture (Room Database v2 + WorkManager)**, **Home Screen Glance Widget**, **Compose UI Testing**, **Inline Card Editing**, **Custom Sections**, **LaTeX-Driven Resume Building**, and an automated **CI/CD Pipeline (GitHub Actions)**. Allows users to create, preview, and export professional resumes as formatted PDFs, with automatic background synchronization to **Firebase**.

---

## 🎬 App Walkthrough & Demo

![App Demo](assets/rezumedemo.gif)

---

## 📸 App Screenshots

| **Login & Auth Screen** | **Navigation Drawer & Profiles** |
| :---: | :---: |
| ![Login Screen](assets/login_screen.jpg) | ![Navigation Drawer](assets/navigation_drawer.jpg) |

| **ATS Score Bottom Sheet** | **Domain Skill Picker** |
| :---: | :---: |
| ![Bottom Sheet](assets/bottom_sheet.jpg) | ![Skill Screen](assets/skillscreen.jpg) |

| **Live Resume Preview** | **Exported PDF Output** |
| :---: | :---: |
| ![Preview Screen](assets/preview_screen.jpg) | ![Exported PDF](assets/exported_pdf.jpg) |

---

## 🚀 Features

- **Multiple Resume Profiles (Draft Manager)**: Create, manage, rename, and switch between multiple resume profiles seamlessly from the navigation drawer with Room Database persistence.
- **Build Mode Selection (Form vs. LaTeX)**: Right after login, signup, or guest mode, choose between the **Standard Form Builder** (guided UI with instant preview) and **LaTeX-Driven Building** (raw LaTeX code editor & PDF compilation).
- **Dynamic Resume Template Engine & Real-Time Template Picker**: Dynamic `TemplateConfig` architecture combining 5 Layout Architectures (*Single Column, Two-Column Left/Right Sidebars, Top Banner, Compact Grid*), 5 Header Styles (*Classic Centered, Dark Banner, Avatar Left, Left Accent Line, Minimal*), 6 Color Themes (*Navy, Slate, Emerald, Crimson, Corporate Blue, Monochrome Dark*), and 4 Divider Styles (*Solid Line, Double Line, Pill Header, Left Accent Strip*), producing over 600 dynamic template variations accessible live from any editor screen via a `ModalBottomSheet` with curated presets and customizer filter chips. Toggle Edit Mode on the preview card to edit fields directly inline via borderless `BasicTextField`s.
- **Material 3 Segmented Link Switcher**: Clean M3 `SingleChoiceSegmentedButtonRow` for managing GitHub, LinkedIn, and Portfolio profile links.
- **Custom Sections & Fields**: Create user-defined custom sections (e.g., *Publications, Volunteer Work, Hobbies*) with custom label-value pairs.
- **LaTeX Resume Editor**: Dedicated code editor screen for writing, copying, and compiling raw LaTeX source code.
- **Jetpack Compose Performance**: Optimized with `@Immutable` immutability annotations across all core data models to skip unnecessary recompositions during rapid form typing.
- **Real-Time ATS Score & Completeness Analyzer**: Evaluates 6 core resume sections (0–100%), grades completeness (*Excellent, Good, Needs Improvement*), and provides an interactive bottom sheet with mascot stickers and 1-tap "Fix" buttons that jump directly to incomplete fields.
- **Spring-Physics Step Progress Bar**: Interactive horizontal volume bar with drag gestures (`pointerInput`), 12 step dots, and bouncy spring snap physics (`Spring.DampingRatioMediumBouncy`) that snaps to step marks and switches editor screens dynamically.
- **Auth UI & 3D Hedgehog Mascot**: Custom Canvas square grid background with glowing color cells, show/hide password eye toggles, and an animated 3D Hedgehog Mascot (`HedgehogMascot.kt`).
- **Domain-Based Categorized Skill Picker**: 10+ domain presets (*Android, iOS, Web, Backend, AI/ML, Game Dev, Cybersecurity, UI/UX, Tools, Soft Skills*) with live glassmorphic autocomplete dropdown search.
- **Offline JSON Backup & Restore**: Export complete resume data to `.json` backup files or restore from existing JSON backups using Android's System File Picker.
- **1-Tap Sample Resume Autofill**: Pre-populates realistic multi-project and certification sample data across all 12 editor sections for instant testing.
- **Android 15 Edge-to-Edge Insets**: Full edge-to-edge system window integration with dynamic `.imePadding()` on all form screens for smooth soft keyboard adjustments.
- **Jetpack Compose UI Testing**: Comprehensive instrumented component test suite (`ResumeComponentsUiTest.kt`) verifying UI rendering for `ResumeCard`, `AtsScoreBottomSheet`, and `ResumeTopAppBar`.
- **Offline-First Capabilities**: Instantly saves resume data locally using Room Database so it persists even when offline or when the app is closed.
- **Debounced Background Cloud Sync**: Automatically syncs local changes to Firebase in the background using Android's WorkManager with `ExistingWorkPolicy.REPLACE` to prevent redundant worker queues during rapid user edits, paired with sync timestamp tracking.
- **Home Screen Glance Widget**: Interactive Jetpack Glance AppWidget displaying resume summary and providing quick-launch access directly from the home screen.
- **Automated Testing & CI/CD**: Fully tested repository layer with JUnit4 & MockK, backed by a GitHub Actions CI/CD pipeline that runs tests and builds on every push.
- **Intuitive UI**: Built entirely with Jetpack Compose and Material 3 guidelines, complete with a slide-out Navigation Drawer connecting all screens.
- **Smart Form UX**: Soft keyboard `Next`/`Done` focus navigation and auto-card generation.
- **Comprehensive Sections**: Personal details, Career Objective, Education with year validations, Work Experience, Projects, Certifications with "No Expiry" toggles, Languages with proficiency levels, and Achievements.
- **Native PDF Export**: Generates professionally styled, paper-aligned PDF documents using Android's native `PdfDocument` and Canvas API.

---

## 🛠️ Tech Stack & Architecture

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) & Material 3
- **Widgets**: [Jetpack Glance](https://developer.android.com/jetpack/compose/glance) (`androidx.glance:glance-appwidget`)
- **Dependency Injection**: [Dagger Hilt](https://dagger.dev/hilt/) & KSP
- **Local Database**: [Room Database](https://developer.android.com/training/data-storage/room) (Version 2 with multi-profile support) & Gson
- **Backup & Serialization**: [Gson](https://github.com/google/gson) (`JsonBackupUtils` for JSON document export & import)
- **Background Processing**: [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- **Unit Testing**: [JUnit4](https://junit.org/junit4/) & [MockK](https://mockk.io/)
- **UI Testing**: Compose UI Test Rule (`ResumeComponentsUiTest.kt`)
- **CI/CD Pipeline**: [GitHub Actions](https://github.com/features/actions)
- **Architecture**: Clean Feature-Based MVVM with Offline-First Repository Pattern
- **Async & Concurrency**: Kotlin Coroutines & StateFlow
- **PDF Rendering**: Android Graphics `PdfDocument` & Canvas API
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/) (`coil-compose`)
- **Backend / BaaS**: [Firebase](https://firebase.google.com/) (Auth, Realtime Database, Storage)
- **Build System**: Gradle 8.13 with Android Gradle Plugin 8.7.3 (Java 17)

---

## 📱 Project Structure

```text
com.example.myresumeapp/
├── components/                 # Global UI components
│   ├── AtsScoreBottomSheet.kt  # ATS score completeness bottom sheet
│   ├── HedgehogMascot.kt       # 3D animated hedgehog mascot
│   ├── ResumeCard.kt           # Dynamic template & paper-style resume renderer
│   ├── ResumeTopAppBar.kt      # TopBar with Palette icon button, ATS chip & SpringStepBar
│   └── TemplatePickerBottomSheet.kt # Real-time template picker & element customizer
├── core/                       # Shared utilities, theme, and DI modules
│   ├── di/                     # Hilt Modules (AppModule)
│   ├── theme/                  # Material 3 Color, Theme, and Typography
│   └── utils/                  # AtsScoreAnalyzer, JsonBackupUtils, PDFUtils, ImageUtils
├── data/                       # Data layer
│   ├── local/                  # Room Database, Entity, DAO, and TypeConverters
│   ├── model/                  # Data classes (ResumeData, UiState, Certificates, etc.)
│   ├── repository/             # Offline-First ResumeRepository
│   └── worker/                 # SyncResumeWorker (WorkManager background sync)
├── feature/                    # Feature-based presentation layer
│   ├── auth/                   # Login & Signup screens with SquareGridBackground
│   ├── editor/                 # Personal, Education, Skills, Experience, Custom sections
│   ├── latex/                  # BuildModeSelectionScreen & LateXEditorScreen
│   ├── preview/                # PreviewScreen & PDF/Image export
│   └── viewmodel/              # ResumeViewModel (HiltViewModel & Autofill)
├── navigation/                 # Navigation graph and routes (NavRoutes.kt)
├── widget/                     # Jetpack Glance Home Screen AppWidget & Receiver
├── MainActivity.kt             # Entry activity
└── MyResumeAppApplication.kt   # Hilt application container (@HiltAndroidApp)
```

---

## 🔄 Architecture & Offline Sync Flow

Here is how data flows from the Jetpack Compose MVVM architecture, leveraging Room for offline persistence and WorkManager for debounced background synchronization to Firebase:

```mermaid
graph TD
    UI[Jetpack Compose UI] -->|User Input / Edit| VM[ResumeViewModel]
    VM -->|Calls saveResumeLocally| REPO[ResumeRepository]
    
    subgraph Offline-First Local Layer
        ROOM[(Room Database)] -.->|Reactive StateFlow Emission| UI
        GW[Glance Home Widget] -.->|Reads Local Data| ROOM
        REPO -->|Insert & Set isSynced=false| ROOM
        REPO -->|Debounced Unique Work| WM[WorkManager]
    end
    
    subgraph Background Sync Layer
        WM -->|Network Connected| WORKER[SyncResumeWorker]
        WORKER -->|Fetch Local Entity| ROOM
        WORKER -->|Check Auth State| AUTH{Is Logged In?}
        AUTH -->|Guest Mode| ROOM_SYNC[Mark isSynced=true locally]
        AUTH -->|Authenticated| FB[Firebase Realtime Database]
        FB -->|Success| ROOM_SYNC
        FB -->|Failure / Offline| RETRY["Result.retry()"]
        RETRY -.->|WorkManager Backoff| WM
    end
```

---

## 🏁 Getting Started

### Prerequisites
- Android Studio (Koala / Narwhal or newer recommended)
- JDK 17
- Android SDK (Compile SDK 35/36, Min SDK 26)

### Installation & Setup
1. Clone the repository:
   `git clone https://github.com/vaibhav1910627/ResumeBuilderApp.git`
2. Open the project in Android Studio.
3. Add your `google-services.json` file inside the `app/` directory (required for Firebase integration).
4. Sync project with Gradle/JDK set to **Java 17**.
5. Run the app on an Android emulator or physical device.

---

## 📄 License

This project is open-source and available under the [LICENSE](LICENSE).
