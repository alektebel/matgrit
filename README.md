# matgrit - Edge Mental Math Trainer

A minimalistic, dark-themed Android mental math training app that keeps you at the edge of your ability through automatic difficulty adjustment.

## Features

- **Adaptive Difficulty**: Automatically adjusts to target ~10% harder than your recent performance
- **INTOS Scoring**: Measures Integer Operations Per Second based on mental math decomposition
- **Comprehensive Operations**: Addition, subtraction, multiplication, division, and matrix multiplication
- **Progress Tracking**: Beautiful charts showing your improvement over time (Vico charts)
- **Customizable Settings**: Adjust test duration, operation mix, and enable/disable matrix benchmarks
- **Dark Theme**: Strictly dark mode with high contrast for focused training
- **Offline First**: All data stored locally with Room database

## Tech Stack

- **Language**: Kotlin 100%
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM with ViewModel + StateFlow
- **Database**: Room
- **Preferences**: DataStore
- **Charts**: Vico (Compose-first)
- **Testing**: JUnit, MockK, Compose UI Test, Truth

## Project Structure

```
app/src/main/java/com/matgrit/
├── data/              # Database, models, repositories
├── domain/            # Business logic (scoring, generation, calculations)
├── ui/                # Compose UI (test, progress, settings screens)
│   └── theme/         # Material 3 dark theme
├── MainActivity.kt
└── MatgritApp.kt      # Navigation and app root
```

## Building the App

### Prerequisites

1. **Android SDK** (one of):
   - Install Android Studio (includes SDK)
   - Install Android SDK command-line tools

2. **Configure SDK Location**:
   Create `local.properties` in project root:
   ```properties
   sdk.dir=/path/to/android/sdk
   ```

### Easy APK Building

The project includes convenient scripts for building APKs:

#### Linux/macOS
```bash
# Build debug APK (with timestamp)
./build-apk.sh debug

# Build release APK (optimized, signed)
./build-apk.sh release

# Build and install directly to device
./build-apk.sh debug install
./build-apk.sh release install
```

#### Windows
```cmd
# Build debug APK
build-apk.bat debug

# Build release APK
build-apk.bat release

# Build and install
build-apk.bat debug install
```

### Manual Build Commands

```bash
# Build the project
./gradlew clean build

# Build debug APK
./gradlew assembleDebug

# Build release APK (optimized)
./gradlew assembleRelease

# Run unit tests (domain logic)
./gradlew test

# Run instrumented tests (requires emulator/device)
./gradlew connectedAndroidTest

# Install debug APK on device
./gradlew installDebug
```

### APK Output

- **Debug APK**: `app/build/outputs/apk/debug/app-debug.apk`
- **Release APK**: `app/build/outputs/apk/release/app-release.apk`
- **Timestamped copies**: Scripts automatically copy APKs to project root with timestamps

## Testing

### Unit Tests (4 test files, 45+ test cases)
- `ScoreCalculatorTest` - Scoring rules for all operations
- `IntosCalculatorTest` - INTOS calculation and EMA smoothing
- `QuestionGeneratorTest` - Question generation and difficulty
- `TestViewModelTest` - ViewModel state management

### Integration Tests (5 test files, 30+ test cases)
- `CompilationTest` - App launches successfully
- `DatabaseTest` - Room database operations
- `ResponsivenessTest` - UI responsiveness checks
- `TestScreenTest` - Screen interaction tests
- `EndToEndTest` - Complete user flows with dummy data

Run all tests:
```bash
./gradlew test connectedAndroidTest
```

## How It Works

### INTOS Scoring
```
INTOS = (total_score / duration_seconds) × (correct_count / question_count)
```

Each question is scored based on mental math decomposition:
- Simple addition (6+3): 1 point
- Addition with carry (8+5): 2 points
- Two-digit addition (23+19): 4+ points
- Multiplication ≈ smaller factor
- Matrix multiplication: n×m×p elements × operations per element

### Difficulty Adaptation
```
Target Score = Current INTOS × Duration × 1.10
```

The app generates questions to reach this target, keeping you challenged but not overwhelmed.

### Progression Levels
- **Beginner** (< 3 INTOS): Single digit operations
- **Learning** (3-5): Introducing × and ÷
- **Intermediate** (5-10): Two-digit numbers
- **Advanced** (10-15): Carries and small matrices
- **Expert** (15-40): Complex operations
- **Master** (40+): Large numbers and matrices

## Design Philosophy

Following the guidelines from `claude.md`:
- **Minimalistic**: No unnecessary animations, decorations, or complexity
- **Dark Only**: Calm, focused environment
- **Large Touch Targets**: Minimum 56dp for buttons
- **Readable Fonts**: ≥20sp for numbers
- **Offline First**: Everything local, no internet required

## Screenshots

*Install and run the app to see it in action!*

### Test Screen
- Large question display
- Timer countdown
- Numeric input
- Instant feedback (green/red)

### Progress Screen
- Current and best INTOS
- Time range filters (Today, 7 Days, 30 Days, All Time)
- Interactive charts
- View modes (Best/Average)

### Settings Screen
- Test duration slider (30s - 5min)
- Matrix benchmark toggle
- Operation mix customization
- About and scoring explanation

## Package Name

`com.matgrit`

## Minimum Requirements

- minSdk: 24 (Android 7.0)
- targetSdk: 34 (Android 14)

## License

This project was created following the specifications in `claude.md` and `docs/`.

## Development Notes

See `BUILD_STATUS.md` for detailed build status and verification information.

### Key Files
- `claude.md` - Project goals and core rules
- `docs/scoring-system.md` - Scoring rules and INTOS calculation
- `docs/question-generation.md` - Question generation strategy
- `docs/ui-guidelines.md` - UI structure and design rules
- `docs/database-schema.md` - Room database schema

---

**Ready to train your mental math skills? Install the app and start your edge training!**
