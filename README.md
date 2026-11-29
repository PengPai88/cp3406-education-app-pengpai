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
  (5 / 10 / 15), and a sound-effects toggle. Preferences are saved locally and applied to the next
  quiz.
- **Statistics screen** — total answered, total correct, overall accuracy, best score, and a history
  list of recent attempts with date, category, difficulty and percentage.
- **Reliability and error handling** — network failures, API rate limiting (`response_code: 5`) and
  empty or insufficient results (`response_code: 1`) are converted into a named on-screen message
  with a Retry button, instead of leaving the quiz stuck on *Loading questions…*. Requests use
  explicit connect and read timeouts, and only the most recent request is kept, so changing settings
  or retrying cannot produce a stale or duplicated response.

---

## Technology Stack

| Area | Implementation |
|------|----------------|
| Language | Kotlin |
| UI | Jetpack Compose, Material Design 3 |
| Navigation | Navigation Compose |
| Architecture | MVVM, Repository pattern, ViewModel + StateFlow, manual dependency injection |
| Networking | Retrofit, OkHttp (with timeouts), kotlinx-serialization |
| Local storage | Room (entities, DAO, database) |
| Testing | JVM unit tests (model, decoding, repository) and Compose instrumented tests |

---

## Project Structure

```
quizapp/
├── MainActivity.kt              // Single Activity hosting the navigation graph
├── QuizApplication.kt           // Application class holding the DI container
├── di/AppContainer.kt           // Manual DI: database, API service (OkHttp timeouts), repository
├── data/
│   ├── remote/                  // Retrofit service and serializable DTOs
│   ├── local/                   // Room entities, DAO, database
│   └── repository/              // Merges network data and local persistence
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
- **Response codes** are handled explicitly: `0` maps the returned questions (accepting both the
  `results` and `result` envelopes), `5` raises a rate-limit message, `1` reports that the selected
  filters do not hold enough questions, and any other code is reported as an API error.
- **Room database** (`quizapp.db`) stores:
  - `quiz_results` — one row per completed attempt (timestamp, category, difficulty, total,
    correct, percentage).
  - `settings` — key-value user preferences (category, difficulty, amount, sound on/off).
- The Repository is the single source of truth used by all ViewModels; the UI never touches the API
  or DAO directly.

## Testing

- **Unit tests** (`src/test`), 12 tests, all passing on the JVM:
  - `QuizScorerTest` — accuracy percentage calculation, option shuffle keeps the correct answer and
    all distractors, deterministic shuffle with a fixed seed.
  - `HtmlDecoderTest` — named and numeric HTML entities are decoded; plain text is unchanged.
  - `RepositoryTest` — with hand-written fakes: questions are decoded and keep the correct answer,
    saved results calculate and persist the correct percentage, the `result` envelope is used when
    `results` is empty, and `response_code: 5` raises a rate-limit exception.
- **Instrumented tests** (`src/androidTest`):
  - `LandingScreenTest` — Compose test verifying the Start Quiz, Statistics and Settings buttons
    render.
  - `AppContextTest` — verifies the application package context.

## Ethical and Privacy Design

Following the ethics review in Assessment 2 (privacy and location tracking):

- Only the `INTERNET` permission is declared; no location, microphone, contacts or other sensitive
  permissions are requested, because no feature needs them.
- No advertising or third-party tracking SDK is included.
- All quiz progress stays on the local device; no account, personal profile or identifying data is
  collected, and nothing is uploaded to a server.
- No streaks, countdowns or notification pressure are used, so the persuasive-design concerns raised
  in Assessment 2 are avoided by design.
- The UI uses high-contrast colours, large 52dp action buttons and plain-text labels to support
  accessibility. Known gap: the screens do not yet carry content descriptions for screen readers.

## How to Run

1. Clone or download the repository.
2. Open the project in Android Studio (Giraffe or newer; Gradle 8.13, compile SDK 36, min SDK 26).
3. Sync Gradle, then run on an emulator or physical device with API 26 or above.
4. An internet connection is required to load questions. If the Open Trivia DB rate limit is hit,
   wait about five seconds and use the Retry button.
