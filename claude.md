# Edge Mental Math Trainer – Project Memory for Claude

## Project goal

Build a very simple, dark-themed Android mental math training app focused on keeping the user at the edge of their current ability.

Inspired by F-Droid mental_math app, but with:
- automatic difficulty adjustment
- decomposed scoring (INTOS = integer operations per second)
- matrix multiplication benchmark mode
- three-tab bottom navigation

## Core rules – always obey

- **UI must stay extremely minimalistic**
- Default & only theme = dark (black/very dark gray background, high-contrast text)
- Large touch targets, big readable numbers
- No unnecessary animations, decorations, cards, chips, etc.
- Every screen should feel calm and focused
- Offline first – everything local (Room for history)
- Use Jetpack Compose – no XML layouts
- Kotlin only
- Target minSdk 24, prefer modern Compose APIs

## Tech stack

- Kotlin
- Jetpack Compose
- Material 3 (dark theme)
- Room (history & personal bests)
- ViewModel + StateFlow / Compose State
- Kotlin Coroutines
- Optional: simple chart lib for progress tab (Vico, Compose Charts, …)

## Important documentation

- Scoring rules & examples             → docs/scoring-system.md
- INTOS calculation & storage         → docs/scoring-system.md
- Question generation strategy        → docs/question-generation.md
- UI structure & navigation rules     → docs/ui-guidelines.md

## Build / run commands

```bash
./gradlew build
./gradlew installDebug
./gradlew connectedAndroidTest
```

Naming & style conventions

Packages: com.edgementalmath (or your chosen id)
Feature modules if it grows → :core, :feature:test, :feature:progress, :feature:settings
Screens: TestScreen, ProgressScreen, SettingsScreen
ViewModels: TestViewModel, etc.
Prefer function names: startEdgeTest, calculateIntos, generateQuestionSet
Use sealed classes / interfaces for question types

Never do

Light theme (unless explicitly toggled in settings – and even then keep dark default)
Complex navigation (stick to 3 tabs + simple dialogs)
Ads, analytics, internet permission (unless user explicitly asks later)
Over-engineered state management
