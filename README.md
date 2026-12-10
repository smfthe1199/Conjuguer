# Conjuguer — Offline French Verb Conjugator & Study Companion

> **Disclaimer:** This Android application and repository were AI-generated using **Google AI Studio**. While the conjugation rules and unit tests have been structured for accuracy, please review and verify any code or linguistic edge cases before relying on it in production.

**Conjuguer** is an offline-first Android app built with Kotlin and Jetpack Compose to help French learners look up, hear, and practice French verb conjugations anywhere—with no internet connection or account required.

---

## Features

### 1. Instant French Verb Conjugator
- **Any French Infinitive:** Conjugates regular 1st group (`-er`), 2nd group (`-ir` with `-iss-`), and 3rd group irregular verbs, including prefixed compounds (*comprendre → prendre*, *devenir → venir*, *apercevoir → recevoir*, etc.).
- **Stem-Changing Rules:** Accurately handles `-cer` (*commençons*), `-ger` (*mangeons*), `-yer` (*paie / nettoie*), doubling vs. grave `-eler`/`-eter` (*j'appelle* vs. *j'achète*), and `-e_er` / `-é_er` (*je lève*, *je préfère*).
- **8 Tenses & Moods + Non-Finite Forms:**
  - *Présent*, *Passé Composé*, *Imparfait*, *Futur Simple*, *Conditionnel*, *Subjonctif Présent*, *Plus-que-parfait*, and *Impératif*
  - Participe présent, Participe passé, and Gérondif
- **Learner Controls:**
  - **Negation toggle (`Ne … pas`)** with automatic French elision (`j'`, `n'`, `m'`, `t'`, `s'`, `qu'`).
  - **Reflexive toggle (`se …`)** switching auxiliary to *être* and adapting pronouns and imperatives (*lève-toi* / *ne te lève pas*).
  - **Ending highlighting** to visually separate the verb stem from its conjugated ending.
  - **All-tenses overview** mode to compare every tense on one screen.
  - **Quick French accent bar** (`é è ê à ç î ô ù û '`) and accent-tolerant / English-cue search (e.g., typing `etre` or `speak` suggests `être` or `parler`).
  - **On-device pronunciation audio** via Android `TextToSpeech` (`Locale.FRENCH`) with normal and slow playback speeds.

### 2. Study & Practice Modes
- **Quiz Test Mode:** Configurable 5-, 10-, or 15-question quizzes supporting **Multiple Choice**, **Type Answer** (with accent helper keys, optional `être` agreement flexibility, and accent-hint feedback), or **Mixed** formats. Includes a full answer breakdown and a shortcut to review missed verbs in flashcards.
- **Interactive 3D Flashcards:** Tap-to-flip cards filtered by verb category (*Essentials*, *Être Verbs*, *Stem-Changers*, *Reflexive*, *Irregular*, *Saved*) and tense. Reveals the target conjugation, full tense table, and example sentence, with **Still Learning** (requeued in-session) and **Know It** mastery tracking.
- **Quick Drill:** Continuous streak-based multiple-choice conjugation practice.

### 3. Verb Library & Local Persistence
- Curated lexicon of essential French verbs with English translations, auxiliary indicators (`avoir` / `être`), usage tips, and example sentences.
- **Saved bookmarks**, **recent lookup history**, **quiz best scores**, and **mastered card counts** are persisted locally on-device using Jetpack DataStore Preferences.

### 4. 100% Offline Architecture
- Requires **no `INTERNET` permission** and makes **no network or API calls**. All conjugation logic, lexicon entries, bundled fonts, illustrations, and preference storage operate completely offline.

---

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material Design 3, Adaptive Layout (`NavigationBar` on phones / `NavigationRail` on tablets & foldables), Edge-to-Edge
- **Architecture:** MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`)
- **Local Storage:** Jetpack DataStore Preferences
- **Audio:** Android `TextToSpeech` (on-device French voice)
- **Typography:** Bundled local Google Fonts (*Playfair Display* & *Plus Jakarta Sans*)
- **Min / Target SDK:** `minSdk = 24` (Android 7.0) · `targetSdk = 36` · Java 11

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                        # Edge-to-edge Compose entry point
├── audio/
│   └── FrenchSpeechPlayer.kt              # On-device TextToSpeech wrapper
├── data/preferences/
│   └── LearnerPreferencesRepository.kt    # DataStore persistence for bookmarks & stats
├── domain/
│   ├── conjugation/
│   │   ├── FrenchConjugationEngine.kt     # Deterministic conjugation & elision engine
│   │   └── FrenchVerbLexicon.kt           # Curated verb dictionary, tips & search
│   ├── model/
│   │   └── VerbModels.kt                  # Core verb, tense, and lookup models
│   ├── practice/
│   │   └── PracticeDrillGenerator.kt      # Multiple-choice drill question builder
│   └── study/
│       ├── StudyModels.kt                 # Quiz Test & Flashcard state models
│       └── StudySessionGenerator.kt       # Quiz grading & flashcard deck generator
└── ui/
    ├── ConjuguerApp.kt                    # Adaptive NavigationBar / NavigationRail shell
    ├── ConjuguerViewModel.kt              # App state & study session management
    ├── screens/
    │   ├── ConjugateScreen.kt             # Verb search, controls & tense tables
    │   ├── PracticeScreen.kt              # Study mode switcher & Quick Drill
    │   ├── QuizTestSection.kt             # Quiz setup, active quiz & results review
    │   ├── FlashcardsSection.kt           # 3D animated flashcards & mastery tracking
    │   └── LibraryScreen.kt               # Categorized verb browser & saved list
    └── theme/                             # Material 3 colors, shapes & typography
```

---

## Building & Running

### Prerequisites
- Android Studio (or Android SDK + JDK 11+)

### Build Debug APK Locally
```bash
./gradlew :app:assembleDebug
```
The signed debug APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

### Run Unit Tests
```bash
./gradlew :app:testDebugUnitTest --tests "com.example.domain.*"
```

### Automated APK Builds via GitHub Actions & Releases
This repository includes `.github/workflows/android-apk-release.yml`. Whenever you push to `main`/`master` or click **Actions → Build & Release Android APK → Run workflow**, GitHub Actions will:
1. Run the domain unit tests.
2. Build `Conjuguer-android.apk`.
3. Upload the APK as a workflow artifact and automatically publish it under **Releases** on GitHub.

### Installing on an Android Phone (Without Google Play)
1. Download `Conjuguer-android.apk` from the latest **GitHub Release** (or build it locally).
2. Open the downloaded `.apk` file from your Android **Files** app.
3. Enable **Allow from this source** when prompted, then tap **Install** (tap **More details → Install anyway** if Google Play Protect warns about an unrecognized developer).

---

*Built with Google AI Studio.*
