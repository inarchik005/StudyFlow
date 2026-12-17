# StudyFlow

StudyFlow is an Android app that helps university students keep all their assignments and
deadlines in one place. Each student signs in with their email; tasks are stored in Cloud
Firestore, so they stay in sync across devices and update live. A focus timer, a sample-task
library that works offline and a light/dark theme make it a small daily study companion.

Built with Kotlin and Jetpack Compose for the course "Android Development" (KBTU, Fall 2026).

- **Download APK:** see [Releases](https://github.com/inarchik005/StudyFlow/releases/latest)
- **Demo video (2 min):** _add link here_

## Screenshots

| Login | Tasks | Tasks (dark) |
|---|---|---|
| ![Login](docs/screenshots/login.png) | ![Tasks](docs/screenshots/tasks.png) | ![Tasks dark](docs/screenshots/tasks_dark.png) |

| Task details | Focus timer | Profile |
|---|---|---|
| ![Details](docs/screenshots/details.png) | ![Focus](docs/screenshots/focus.png) | ![Profile](docs/screenshots/profile.png) |

## Features

- **Account** — sign up with name, email and password, sign in, stay signed in, sign out
  (Firebase Authentication). Validation errors are shown under each field.
- **Tasks in the cloud** — create, edit, complete, favourite and delete tasks. Data lives in
  Firestore under `users/{uid}/tasks` and the list updates live.
- **Smart list** — tasks are grouped into Overdue / Today / Upcoming / Done, with a progress card,
  search by title and filter chips by subject. Deadlines are picked in a calendar.
- **Task details** — its own screen with Loading / Not found / Error states, edit, delete with
  confirmation and "Focus on this task".
- **Focus timer** — 10 s / 5 / 25 / 50 min, circular progress, notification when time is up
  (`POST_NOTIFICATIONS` runtime permission).
- **Sample tasks library** — loaded from a REST API with Retrofit and cached in **Room**, so it
  works offline; any sample can be added to your own tasks.
- **Settings** — System / Light / Dark theme saved in **DataStore**, editable display name.
- **Push notifications** — Firebase Cloud Messaging; the device token is saved next to the user.
- **Analytics** — `task_created`, `task_completed` and `screen_view` events.
- **UI** — Material 3, bottom navigation, dark mode, empty states with icons, animations,
  content descriptions on icons, scrollable layouts in landscape, all text in `strings.xml`.

## Architecture

**MVVM + Clean Architecture** with three layers and **unidirectional data flow**: events go up
from a screen to its ViewModel, state comes down as `StateFlow<UiState>`. Every screen has its
own ViewModel, business actions are **use cases**, data is behind **repository interfaces**, and
all objects are created by **Koin**. `MainActivity` only sets the theme and the navigation host.

```mermaid
flowchart TD
    subgraph Presentation
        Screen["Compose screens<br/>Login · Tasks · TaskDetail · Timer · Profile · Library"]
        VM["ViewModels (one per screen)<br/>StateFlow&lt;UiState&gt;"]
    end
    subgraph Domain
        UC["Use cases<br/>AddTask · UpdateTask · DeleteTask · ToggleTaskDone<br/>ToggleFavorite · ObserveTasks · ObserveTaskStats"]
        Repo["Repository interfaces<br/>Auth · Task · SampleTask · Settings"]
        Model["Models<br/>StudyTask · SampleTask · TaskStats · ThemeMode"]
    end
    subgraph Data
        Impl["Repository implementations"]
    end
    subgraph Sources
        Auth[("Firebase Auth")]
        Store[("Cloud Firestore<br/>users/{uid}/tasks")]
        Api[("REST API · Retrofit")]
        Room[("Room<br/>sample_tasks")]
        DS[("DataStore<br/>theme_mode")]
        GA[("Firebase Analytics")]
        FCM[("Firebase Cloud Messaging")]
    end

    Screen -- "events" --> VM
    VM -- "state" --> Screen
    VM --> UC
    UC --> Repo
    Impl -. implements .-> Repo
    Impl --> Auth
    Impl -- "snapshots()" --> Store
    Impl --> Api
    Impl --> Room
    Impl --> DS
    UC --> GA
    FCM --> Push["PushService → TimerNotifier"]
```

| Layer | Package | What it does |
|---|---|---|
| Presentation | `presentation/` | Stateless Compose screens, one ViewModel per screen, navigation, shared components |
| Domain | `domain/` | Models, repository interfaces and use cases — pure Kotlin, no Android or Firebase |
| Data | `data/` | Firestore, Retrofit, Room, DataStore and Analytics implementations |
| DI | `di/` | Koin modules: `networkModule`, `firebaseModule`, `storageModule`, `appModule` |
| Notifications | `notification/` | `TimerNotifier` (channel + notifications), `PushService` (FCM) |
| Theme | `ui/theme/` | Colors, typography, shapes, spacing, subject tag colors, light/dark theme |

**One tap, end to end (complete a task):** `TaskRow` circle → `TasksViewModel.onToggleDone()` →
`ToggleTaskDoneUseCase` (logs `task_completed`) → `TaskRepository.setDone()` → Firestore
`update("done", true)` → the `snapshots()` Flow emits the new list → `TasksUiState` is rebuilt →
`TasksScreen` moves the task to **Done** with an animation.

**Offline cache (sample library):** `LibraryViewModel` observes `SampleTaskDao.observeAll()` (Room
Flow) and calls `refresh()` → Retrofit loads `tasks.json` on `Dispatchers.IO` → `replaceAll()` in a
Room transaction → the screen updates. Without internet the cached list is still shown with an
offline banner.

```
app/src/main/java/com/example/studyflow/
├── StudyFlowApplication.kt     # startKoin, notification channel
├── MainActivity.kt             # theme + StudyFlowApp (NavHost) only
├── di/                         # AppModule, FirebaseModule, NetworkModule, StorageModule
├── domain/
│   ├── model/                  # StudyTask, SampleTask, TaskStats, ThemeMode, DueDates
│   ├── repository/             # AuthRepository, TaskRepository, SampleTaskRepository, SettingsRepository
│   ├── usecase/                # AddTask, UpdateTask, DeleteTask, ToggleTaskDone, ToggleFavorite, ObserveTasks, ObserveTaskStats
│   └── analytics/              # AnalyticsTracker
├── data/
│   ├── remote/                 # TaskApi, TaskDto (Retrofit), TaskDocument (Firestore)
│   ├── local/                  # StudyFlowDatabase, SampleTaskDao, SampleTaskEntity (Room)
│   ├── repository/             # *RepositoryImpl
│   └── analytics/              # FirebaseAnalyticsTracker
├── notification/               # TimerNotifier, PushService
├── presentation/
│   ├── navigation/             # StudyFlowApp: routes, bottom bar, NavHost
│   ├── auth/  tasks/  detail/  timer/  profile/  library/   # Screen + ViewModel (+ UiState)
│   ├── components/             # TaskRow, TaskEditorDialog, EmptyState, ErrorState, ...
│   └── AppViewModel.kt         # signed-in state and theme for the whole app
└── ui/theme/                   # Color, Type, Shape, Spacing, SubjectColors, Theme
```

## Requirements → where to find them

| Requirement | Where in the code |
|---|---|
| MVVM, one ViewModel per screen | `presentation/*/*ViewModel.kt` |
| Use cases / domain layer | `domain/usecase/`, `domain/repository/` |
| Dependency injection (Koin) | `di/`, `StudyFlowApplication.kt` |
| Navigation with arguments | `presentation/navigation/StudyFlowApp.kt` (`details/{taskId}`) |
| REST API (Retrofit) | `data/remote/TaskApi.kt`, `di/NetworkModule.kt` |
| Room database + cache | `data/local/`, `data/repository/SampleTaskRepositoryImpl.kt` |
| DataStore | `data/repository/SettingsRepositoryImpl.kt`, `di/StorageModule.kt` |
| Firebase Auth / Firestore | `data/repository/AuthRepositoryImpl.kt`, `TaskRepositoryImpl.kt`, `firestore.rules` |
| FCM / Analytics | `notification/PushService.kt`, `data/analytics/FirebaseAnalyticsTracker.kt` |
| Notifications + runtime permission | `notification/TimerNotifier.kt`, `presentation/timer/TimerScreen.kt` |
| Loading / Error / Empty states | `presentation/components/Components.kt`, `TasksUiState.kt`, `TaskDetailViewModel.kt` |
| Theme, dark mode, strings | `ui/theme/`, `res/values/strings.xml` |

## Tech stack

Kotlin · Jetpack Compose · Material 3 · Navigation Compose · ViewModel + StateFlow · Coroutines/Flow ·
Koin · Retrofit + Gson + OkHttp · Room (KSP) · DataStore Preferences ·
Firebase (Auth, Firestore, Cloud Messaging, Analytics) · Gradle Kotlin DSL + version catalog

## Setup

Requirements: Android Studio (latest stable), JDK 17 (bundled), Android SDK 37, an emulator or
phone with Android 7.0+.

1. Clone the repository and open it in Android Studio (`File → Open`):
   ```
   git clone https://github.com/inarchik005/StudyFlow.git
   ```
2. Wait for Gradle sync. `app/google-services.json` is included, so the app connects to the
   StudyFlow Firebase project.
3. Choose a device (for example Pixel 7 emulator) and press **Run ▶**.
4. Create an account, then add a task with **+** or open **Profile → Sample tasks**.

**Using your own Firebase project instead:** create a project in the Firebase console, add an
Android app with package `com.example.studyflow`, replace `app/google-services.json`, enable
**Authentication → Email/Password**, create a **Firestore** database in production mode and publish
the rules from [`firestore.rules`](firestore.rules).

### Build an APK

`Build → Generate App Bundles or APKs → Generate APKs`, or from the terminal:
```
./gradlew assembleDebug
```
The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. A ready debug APK is attached
to the latest [GitHub Release](https://github.com/inarchik005/StudyFlow/releases/latest).

## Security rules

Only the signed-in owner can read and write their own data:
```
match /users/{userId}/{document=**} {
  allow read, write: if request.auth != null && request.auth.uid == userId;
}
```

## Course milestones

| Stage | What was added |
|---|---|
| SIS 1 | App idea, flow chart, Android Studio project, GitHub repo |
| SIS 3 | Compose screens, navigation, theme, reusable components |
| SIS 4 | MVVM: ViewModel, `StateFlow`, stateless screens, survives rotation |
| SIS 5 | Clean layers (domain/data/presentation), Retrofit API, Loading/Success/Error |
| Lecture 11 | Study timer with `POST_NOTIFICATIONS`, all text in `strings.xml` |
| SIS 6 | Dependency injection with Koin |
| SIS 7 | Firebase: Auth, Firestore live list, security rules, FCM, Analytics |
| Final | New design, bottom navigation, use cases, Room cache, DataStore settings, task details screen |

## Future improvements

- Deadline reminders with WorkManager
- Shared group tasks for project teams
- Sign in with Google and a KBTU email check
- Home screen widget

## Author

Inara Assylzhanova — Information Systems student, KBTU.
