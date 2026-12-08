# StudyFlow

StudyFlow is an Android app that helps university students keep all their assignments and
deadlines in one place. Each student signs in with their email, and their tasks are stored
in the cloud (Cloud Firestore), so they stay in sync across devices and update live.

Built with Kotlin and Jetpack Compose for the course "Android Development" (KBTU, Fall 2026).

**Demo video (2 min):** _add link here_

## Features

- **Account** — sign up and sign in with email (Firebase Authentication). The session is kept,
  so a signed-in user goes straight to the task list. Sign out from the Profile screen.
- **Tasks in the cloud** — add, complete and delete tasks. Data lives in Firestore under
  `users/{uid}/tasks` and the list updates live, even when a task is changed in the console.
- **Import sample tasks** — loads a starter set of tasks from a REST API (Retrofit) and saves
  them to Firestore.
- **Search and filters** — search by title or subject, filter by subject chips, mark favourites.
- **Study timer** — a focus timer (10 s – 25 min) that sends a notification when time is up.
- **Push notifications** — Firebase Cloud Messaging; the device token is saved next to the user.
- **Analytics** — custom events `task_created`, `task_completed` and `screen_view` for every screen.
- **Clear states** — loading, empty, error with Retry, readable error messages, dark mode.

## Screenshots

| Login | Tasks | New task |
|---|---|---|
| ![Login](docs/screenshots/login.png) | ![Tasks](docs/screenshots/home.png) | ![New task](docs/screenshots/add_task.png) |

| Task details | Study timer | Profile |
|---|---|---|
| ![Details](docs/screenshots/details.png) | ![Timer](docs/screenshots/timer.png) | ![Profile](docs/screenshots/profile.png) |

## Architecture

The app follows **MVVM** with three layers and **unidirectional data flow**: events go up from
the screen to the ViewModel, state comes down as a `StateFlow`. All objects are created by
**Koin** and passed in through constructors.

```mermaid
flowchart TD
    subgraph Presentation
        Screen["Compose screens<br/>LoginScreen · HomeScreen · DetailScreen · TimerScreen"]
        VM["ViewModels<br/>LoginViewModel · HomeViewModel · TimerViewModel"]
    end
    subgraph Domain
        Repo["Interfaces<br/>AuthRepository · TaskRepository · AnalyticsTracker"]
        Model["Model<br/>StudyTask"]
    end
    subgraph Data
        AuthImpl["AuthRepositoryImpl"]
        TaskImpl["TaskRepositoryImpl"]
        Tracker["FirebaseAnalyticsTracker"]
    end
    subgraph Sources
        Auth[("Firebase Auth")]
        Store[("Cloud Firestore<br/>users/{uid}/tasks")]
        Api[("REST API · Retrofit<br/>api/tasks.json")]
        GA[("Firebase Analytics")]
        FCM[("Firebase Cloud Messaging")]
    end

    Screen -- "events" --> VM
    VM -- "StateFlow&lt;UiState&gt;" --> Screen
    VM --> Repo
    AuthImpl -. implements .-> Repo
    TaskImpl -. implements .-> Repo
    Tracker -. implements .-> Repo
    AuthImpl --> Auth
    AuthImpl -- "fcmToken" --> Store
    TaskImpl -- "snapshots()" --> Store
    TaskImpl -- "import" --> Api
    Tracker --> GA
    FCM --> Push["PushService → TimerNotifier"]
```

| Layer | Package | What it does |
|---|---|---|
| Presentation | `presentation/` | Stateless Compose screens + ViewModels with `StateFlow` |
| Domain | `domain/` | `StudyTask` model and repository interfaces (no Android, no Firebase calls) |
| Data | `data/` | Firestore, Retrofit and Analytics implementations, `TaskDocument` / `TaskDto` |
| DI | `di/` | Koin modules: `networkModule`, `firebaseModule`, `appModule` |
| Notifications | `notification/` | `TimerNotifier` (channel + notifications), `PushService` (FCM) |

**One click, end to end (complete a task):** `TaskCard` checkbox → `HomeViewModel.onDoneChange()`
→ `TaskRepository.setDone()` → Firestore `update("done", true)` → the `snapshots()` Flow emits
the new list → `stateIn` updates `HomeUiState` → `HomeScreen` redraws the task as done.

```
app/src/main/java/com/example/studyflow/
├── StudyFlowApplication.kt        # startKoin, notification channel
├── MainActivity.kt                # NavHost, Detail/Profile screens, shared components
├── di/                            # NetworkModule, FirebaseModule, AppModule
├── domain/                        # model/, repository/, analytics/
├── data/                          # remote/ (Retrofit, DTOs), repository/, analytics/
├── notification/                  # TimerNotifier, PushService
└── presentation/                  # Home*, auth/ (login), timer/
```

## Tech stack

Kotlin · Jetpack Compose · Material 3 · Navigation Compose · ViewModel + StateFlow · Coroutines/Flow ·
Koin · Retrofit + Gson + OkHttp · Firebase (Auth, Firestore, Cloud Messaging, Analytics) · Gradle Kotlin DSL

## Setup

Requirements: Android Studio (latest stable), JDK 17 (bundled), Android SDK 37, an emulator or phone with Android 7.0+.

1. Clone the repository and open it in Android Studio (`File → Open`):
   ```
   git clone https://github.com/inarchik005/StudyFlow.git
   ```
2. Wait for Gradle sync to finish. `app/google-services.json` is already included, so the app
   connects to the StudyFlow Firebase project.
3. Choose a device (for example Pixel 7 emulator) and press **Run ▶**.
4. Create an account on the first screen, then tap **Import sample tasks** or **+** to add a task.

**Using your own Firebase project instead:** create a project in the Firebase console, add an
Android app with package `com.example.studyflow`, replace `app/google-services.json`, enable
**Authentication → Email/Password**, create a **Firestore** database in production mode and publish
the rules from [`firestore.rules`](firestore.rules).

### Build an APK

`Build → Generate App Bundles or APKs → Generate APKs`, or from the terminal:
```
./gradlew assembleDebug
```
The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Security rules

Only the signed-in owner can read and write their own data:
```
match /users/{userId}/{document=**} {
  allow read, write: if request.auth != null && request.auth.uid == userId;
}
```

## Course milestones

| SIS | What was added |
|---|---|
| SIS 1 | App idea, flow chart, Android Studio project, GitHub repo |
| SIS 3 | Compose screens, navigation, theme, reusable components |
| SIS 4 | MVVM: ViewModel, `StateFlow`, stateless screens, survives rotation |
| SIS 5 | Clean layers (domain/data/presentation), Retrofit API, Loading/Success/Error |
| Lecture 11 | Study timer with `POST_NOTIFICATIONS`, all text in `strings.xml` |
| SIS 6 | Dependency injection with Koin |
| SIS 7 | Firebase: Auth, Firestore live list, security rules, FCM, Analytics |

## Future improvements

- Reminders before a deadline with WorkManager
- Real date picker and sorting by due date
- Shared group tasks for project teams
- Sign in with Google and a KBTU email check
- Offline-first cache and widget on the home screen

## Author

Inara Assylzhanova — Information Systems student, KBTU.
