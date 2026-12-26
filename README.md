# SafeTalkApp

An Android mental wellness and peer-support app built with **Jetpack Compose**, **Material 3**, and **MVVM** architecture. SafeTalk provides a calm, anonymous-friendly space for journaling, mindful reading, peer listening, and community support.

---

## Features

- **Local Authentication & Session Management**
  - Sign up, sign in (by email or display name), and sign out persisted locally via Jetpack Preferences DataStore with salted SHA-256 hashing.
  - Automatic auth-gated routing (`Splash` → `Auth` or `Main`).
- **Mindful Home Dashboard**
  - Collapsing curved header with dynamic date, unread notification badge, and live search across dashboard features and mindful articles.
  - Quick access to Anonymous Sharing, Active Listening, Support Groups, and Resource Library.
- **Anonymous Journaling & History**
  - Emotion picker (`Very Sad`, `Sad`, `Neutral`, `Happy`), topic input, and private journal composer.
  - **My Journals** history screen to review and delete saved entries.
- **Support Groups & Community**
  - Browse support group posts by category (`Trending`, `Stress`, `Anxiety`, `Suicide`, `Affirmations`), jump into the Community Feed, create new posts or save drafts, like/bookmark/share posts, and write replies on post details.
- **Mindful Resource Library & Active Listening**
  - Filter and search articles by category, read full articles, like/bookmark/share via Android's native share sheet, and access the Active Listening session screen.
- **Peer Messaging**
  - Conversation list with search, online active friends strip, peer listener directory (`NewChatScreen`), and real-time chat detail screen with read receipts and message composer.
- **Notifications, Profile & Persistent Settings**
  - Filterable circle activity (`All activity`, `Mentions`, `Requests`), mark-all-as-read, and follow toggles.
  - Profile space with editable nickname/bio, weekly stats, saved collections, and quick links to **My journals** and **Settings**.
  - Persistent **Dark Theme**, **Push Notifications**, and **Anonymous by Default** toggles (DataStore-backed) plus Privacy, Security, and Crisis Support info dialogs.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin (`2.2.10`) |
| UI | Jetpack Compose, Material 3, Custom Semantic Color System (`Light` & `Dark`), Edge-to-Edge |
| Architecture | MVVM + Unidirectional Data Flow (UDF) + Repository Pattern + Manual DI (`AppContainer`) |
| Async & Reactive | Kotlin Coroutines, `Flow`, `StateFlow` (`collectAsStateWithLifecycle`) |
| Navigation | Jetpack Navigation Compose (type-safe `@Serializable` routes) |
| Local Persistence | Jetpack Preferences DataStore (`safetalk_session`, `safetalk_preferences`) |
| Testing | JUnit 4, `kotlinx-coroutines-test`, Compose UI Test |

---

## Project Structure

```text
app/src/main/java/com/fakers/safetalkapp/
├── MainActivity.kt              # Edge-to-edge setup & live Dark Theme observation
├── SafeTalkApplication.kt       # App-wide manual DI container owner
├── core/
│   ├── di/AppContainer.kt       # Singleton repository container & CreationExtras helper
│   ├── preferences/             # DataStore-backed app preferences (dark mode, notifications, privacy)
│   ├── session/                 # DataStore-backed local auth, PasswordHasher, SessionViewModel
│   ├── ui/
│   │   ├── components/          # Shared UI (e.g. cradled floating SafeTalkBottomNavBar)
│   │   └── theme/               # Material 3 Light/Dark color schemes, typography & semantic colors
│   ├── database/                # Reserved for future Room / SQLite persistence
│   └── network/                 # Reserved for future remote API client
├── navigation/
│   ├── AppRoute.kt              # Type-safe @Serializable routes (Splash, Auth, MainTab, Feature)
│   ├── MainScaffold.kt          # Bottom nav host with tab state save/restore
│   └── AppNavigation.kt         # NavHost wiring screens, ViewModels & auth-gated routing
└── feature/
    ├── auth/                    # Welcome, Login, SignUp
    ├── splash/                  # SplashScreen
    ├── home/                    # Home, ResourceLibrary, ArticleDetail, ActiveListening
    ├── journal/                 # AnonymousSharing, JournalHistory
    ├── community/               # SupportGroupBrowse, CommunityWelcome, CommunityFeed, PostDetail, CreatePost
    ├── chat/                    # ChatList, ChatDetail, NewChat
    ├── notifications/           # NotificationsScreen & ViewModel
    └── profile/                 # Profile, EditProfile, Settings
```

---

## Getting Started

### Prerequisites
- Android Studio (with JDK 11+)
- Android SDK `compileSdk` 37 / `minSdk` 24
- An Android emulator or physical device

### Build & Run
1. Open `SafeTalkApp` in Android Studio and let Gradle sync.
2. Select a device/emulator and click **Run** (or from the terminal):
   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```

### How to Sign Up & Log In (Local Auth)
Authentication is currently **local-only** (no default account is seeded):
1. Tap **Get Started** on the Welcome screen.
2. Sign up with any valid email format (e.g. `tina@example.com`) and a password of at least **6 characters**.
3. After logging out, log back in using that **email** or **display name** (defaults to the part before `@`, e.g. `tina`) and password.
4. To reset the local account/preferences on a device:
   ```powershell
   adb shell pm clear com.fakers.safetalkapp
   ```

---

## Running Tests

Run all JVM unit tests (ViewModels, repositories, session & preferences DataStore):
```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Run instrumented tests on a connected device/emulator:
```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

---

## Persistence Status & Roadmap

- **Persisted on disk (Preferences DataStore):**
  - User account credentials & active session (`safetalk_session.preferences_pb`)
  - App preferences: Dark Theme, Push Notifications, Anonymous-by-Default (`safetalk_preferences.preferences_pb`)
- **In-memory (resets on process restart):**
  - Chats, journals, community posts & comments, article likes/bookmarks, notifications, and profile bio (`InMemory*Repository` in `AppContainer.kt`)
- **Planned next steps:**
  - Replace `InMemory*Repository` implementations with **Room (SQLite)** in `core/database/`
  - Add remote backend sync in `core/network/`
  - Wire social sign-in providers on `LoginScreen`
