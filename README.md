# TriviaQuest — Educational Quiz App

**CP3406 Mobile Technology · Assessment 3: Education App**

TriviaQuest is an educational multiple-choice quiz app for adult / university learners. It fetches
questions from the public Open Trivia DB API, lets users practise across several categories and
difficulty levels, and persists every attempt locally so progress and accuracy can be reviewed over
time.

---

## Core Features

- **Landing page** — app introduction, last-attempt summary, and shortcuts to start a quiz, view
  statistics, or open settings.
- **Quiz screen** — loads a set of questions, shows one question at a time, gives instant correct /
  incorrect feedback after each answer, and finishes with a score and accuracy percentage.
- **Settings screen** — choose category, difficulty (easy / medium / hard), number of questions
  (5 / 10 / 15), and a sound-effects toggle. Preferences are saved locally.
- **Statistics screen** — total answered, total correct, overall accuracy, best score, and a history
  list of recent attempts with date, category, difficulty and percentage.

---

## Technology Stack

| Area | Implementation |
|------|----------------|
| Language | Kotlin |
| UI | Jetpack Compose, Material Design 3 |
| Navigation | Navigation Compose |
| Architecture | MVVM, Repository pattern, ViewModel + StateFlow, manual dependency injection |
| Networking | Retrofit, OkHttp, kotlinx-serialization |
| Local storage | Room (entities, DAO, database) |
| Testing | JVM unit tests (model + repository) and Compose instrumented tests |

---

## Project Structure

```
quizapp/
├── MainActivity.kt              // Single Activity hosting the navigation graph
├── QuizApplication.kt           // Application class holding the DI container
├── di/AppContainer.kt           // Manual DI: database, API service, repository singletons
├── data/
│   ├── remote/                  // Retrofit service and serializable DTOs
│   ├── local/                   // Room entities, DAO, database
│   └── repository/               // Merges network data and local persistence
├── domain/
│   ├── model/                   // Domain models and category list
│   └── logic/                   // Pure, testable scoring and HTML-decoding logic
├── viewmodel/                   // Quiz, Stats, Settings ViewModels and UI state
└── ui/
    ├── landing/  quiz/  settings/  stats/
    ├── navigation/              // NavHost and routes
    └── theme/                   // Color, type and theme
```

## Data Handling

- **Network questions** are fetched from `https://opentdb.com/api.php` through Retrofit. API
  responses are mapped from DTOs to domain `Question` objects; HTML entities in the question text
  are decoded before display, and answer options are shuffled.
- **Room database** (`quizapp.db`) stores:
  - `quiz_results` — one row per completed attempt (timestamp, category, difficulty, total,
    correct, percentage).
  - `settings` — key-value user preferences (category, difficulty, amount, sound on/off).
- The Repository is the single source of truth used by all ViewModels; the UI never touches the API
  or DAO directly.

## Testing

- **Unit tests** (`src/test`):
  - `QuizScorerTest` — accuracy percentage calculation, option shuffle keeps the correct answer and
    all distractors, deterministic shuffle with a fixed seed.
  - `HtmlDecoderTest` — named and numeric HTML entities are decoded; plain text is unchanged.
  - `RepositoryTest` — with hand-written fakes: questions are decoded and keep the correct answer,
    and saved results calculate and persist the correct percentage.
- **Instrumented tests** (`src/androidTest`):
  - `LandingScreenTest` — Compose test verifying the Start Quiz, Statistics and Settings buttons
    render.
  - `AppContextTest` — verifies the application package context.

## Ethical and Privacy Design

Following the ethics review in Assessment 2:

- Only the `INTERNET` permission is declared; no location, microphone, contacts or other sensitive
  permissions are requested.
- No advertising or third-party tracking SDK is included.
- All personal quiz progress stays on the local device; no account or personal profile is collected.
- Preferences are transparent and user-controllable; the UI uses high-contrast colours and large
  touch targets to support accessibility.

## How to Run

1. Clone or download the repository.
2. Open the project in Android Studio (Giraffe or newer; Gradle 8.13, compile SDK 36, min SDK 26).
3. Sync Gradle, then run on an emulator or physical device with API 26 or above.
4. An internet connection is required the first time a quiz loads questions.
