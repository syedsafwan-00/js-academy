# JS Academy

**Learn. Code. Build. Master JavaScript.**

A complete, offline-first Android application built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, Navigation Compose, and an isolated **QuickJS** JavaScript execution engine (`quickjs-kt`).

---

## Key Features

- **Dark-first Material 3 Design System**: Deep charcoal surfaces (`#0B0D12`), purple (`#8B5CF6`) and electric-blue (`#38BDF8`) accents, Light/Dark/System themes, rounded cards, smooth progress animations, and responsive layouts (**Bottom Navigation** on phones, **Navigation Rail** on tablets/wide screens).
- **Home Dashboard**: Welcome greeting, level & XP bar, overall course mastery ring, daily streak & daily goal tracker, Continue Learning CTA, Recommended Next Lesson, Daily Coding Challenge, Weekly Activity Bar Chart, Recently Completed Lessons, and Achievement Badges.
- **Complete 22-Module Curriculum (4 Levels, 52 Interactive Lessons, 184 Quiz Questions)**:
  - **Level 1 — Fundamentals (M1–M8)**: Intro & Engines, Basics, Operators, Conditionals, Loops, Functions, Arrays, Strings.
  - **Level 2 — Intermediate (M9–M14)**: Objects, Advanced Functions, DOM Manipulation, Events, Asynchronous JS & Event Loop, Error Handling.
  - **Level 3 — Advanced (M15–M19)**: Modern ES6+, OOP & Prototypes, ES Modules, Web APIs, Memory/GC/Generators/Symbols/Proxy/Reflect.
  - **Level 4 — Professional (M20–M22)**: JS with HTML & CSS, Node.js & Express Fundamentals, Developer Tools & Unit Testing.
  - Every lesson includes: Intro, Beginner/Deep-Dive explanation toggle, Key Terms glossary, Syntax, Syntax-highlighted Code Example, Line-by-Line breakdown, Expected Output, Practical Applications, Common Mistakes, Important Notes, Runnable Practice Task, Mini-Quiz, and Bookmarking.
  - Clear runtime badges distinguish **JS Sandbox**, **Browser DOM**, **Node.js**, and **HTML/CSS/JS**.
- **Built-in Isolated QuickJS Code Playground**:
  - Live syntax highlighting, synchronized line numbers, auto-indentation, auto-closing brackets/quotes, quick coding toolbar (`()`, `{}`, `[]`, `=>`, `===`, `??`, `const`, `let`, `console.log()`), Copy/Clear/Reset, Full-screen editor, and persistent saved snippets.
  - Safe QuickJS isolation: fresh runtime per run, **24 MiB heap limit**, **512 KiB stack guard**, configurable execution timeout (500–5000 ms), manual **Stop** interruption for infinite loops, console output limit, zero Android/file/secret access, and disabled network `fetch()` in sandbox.
- **Practice & Challenges (30 Challenges)**: Beginner, Intermediate, and Advanced challenges covering Output Prediction, Find the Error, Complete Code, Write Code, Logic Building, and Real-World problems—with progressive hints, automated QuickJS test-case grading, pass/fail diff cards, and solution unlock after attempting.
- **Quiz System (132 Module Questions + 52 Mini-Quizzes)**: Multiple Choice, True/False, Predict Output, Find the Error, interactive tap-to-order Arrange Code, and Fill the Blank—with instant explanations, score ring, incorrect-answer review, retry, and module completion tracking.
- **Project Lab (15 Real Projects)**:
  - Beginner: Calculator, Number Guessing Game, Digital Clock, Counter App, Random Number Generator.
  - Intermediate: To-Do List, Quiz App, Weather App (API), Notes App, Expense Tracker.
  - Advanced: Personal Portfolio Website, Interactive Dashboard, Real-Time Chat Interface, E-Commerce Frontend, Full-Stack App with Node.js.
  - Includes persistent completion checklists, editable starter code lab, and a **hardened offline-only HTML/CSS/JS Live Preview** (blocks network requests, disables file/content access, no Android JS bridge).
- **Progress & Gamification**: Anti-farming XP (awarded once per lesson, quiz pass, challenge, project, and daily bonus), 10-level curve, daily & longest streaks, 18 achievement badges, weekly analytics chart, chronological learning history, and 5 shareable Completion Certificates.
- **Search & Reference Library (87 Entries)**: Fast offline search across modules, lessons, challenges, and categorized JS references (Keywords, Operators, Array/String/Object/DOM Methods, Built-ins, Errors, Async/ES6+, Node.js) with Bookmarks and one-tap "Run in Playground".
- **Offline-First Learning Assistant**: Built-in local tutor diagnosing JS errors (`TypeError`, `ReferenceError`, `SyntaxError`, stack overflow, timeouts), explaining code line-by-line, teaching concepts, generating extra practice prompts, and recommending the next lesson. Zero API keys are embedded in the APK. Advanced users can optionally point Settings to their own HTTPS backend proxy.

---

## Architecture

Clean, modular package structure inside `app/src/main/java/com/jsacademy/app/`:

- `ui/theme/` — Material 3 Dark/Light color schemes, typography, shapes, syntax/semantic tokens.
- `ui/components/` — `JsSyntaxHighlighter`, `JsCodeBlock`, `JsCodeEditor`, `OutputConsole`, `HtmlPreviewDialog`, `JsProgressRing`, `WeeklyBarChart`, cards & badges.
- `ui/navigation/` — Navigation Compose graph with adaptive `NavigationBar` / `NavigationRail`.
- `ui/screens/` — Home, Learn, CourseDetail, LessonViewer, Practice, Challenge, Quiz, Playground, Projects, ProjectDetail, Profile, Achievements, Certificates, Bookmarks, Search, Stats, Assistant, Settings, Onboarding.
- `domain/model/` — Pure Kotlin models (curriculum, progress, execution results, preferences).
- `domain/repository/` — Clean repository & service interfaces.
- `domain/usecase/` — `GamificationEngine` (levels, streaks, achievements, certificates, daily challenge).
- `data/local/db/` — Room database (`JSAcademyDatabase`), 15 entities, DAOs, schema exports.
- `data/local/preferences/` — DataStore Preferences repository.
- `data/repository/` — `CurriculumRepositoryImpl` (versioned idempotent JSON asset seeding) & `ProgressRepositoryImpl`.
- `engine/` — `QuickJsExecutionEngine` (sandboxed QuickJS runtime) & `LocalLearningAssistant`.

Curriculum assets live under `app/src/main/assets/curriculum/`.

---

## Build & Test Instructions

### Prerequisites
- JDK 17 or JDK 21 (configured to compile Java/Kotlin 17 bytecode)
- Android SDK with API 36 platform (`compileSdk = 36`, `targetSdk = 35`, `minSdk = 26`)

### Run Unit Tests (including live QuickJS verification of all curriculum examples & challenges)
```bash
./gradlew testDebugUnitTest
```

### Build Debug APK
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Build Release APK (R8 minified & resource-shrunk)
Create `keystore.properties` in the project root (already ignored by `.gitignore`):
```properties
storeFile=path/to/your-release.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```
Then run:
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

> **Note**: Never commit `.jks` keystores or `keystore.properties` to source control. For Play Store publishing, replace any local signing keystore with your own securely backed-up upload key.

### Run Android Lint
```bash
./gradlew lintDebug
```
