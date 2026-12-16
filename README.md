<div align="center">

# 🏋️‍♂️ GYMNESTIC — Modern Fitness & Wellness Android App

**Be an Inspiration** — A sleek, dark-themed fitness companion built with **Jetpack Compose**, **Clean Architecture**, **MVVM**, and **Koin Dependency Injection**.

[![Android CI/CD](https://img.shields.io/badge/Android-CI%2FCD-3DDC84?logo=android&logoColor=white)](https://github.com)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Koin DI](https://img.shields.io/badge/Koin-DI-F6C915?logo=kotlin&logoColor=black)
![Architecture](https://img.shields.io/badge/Clean-Architecture-02569B?logo=android&logoColor=white)

</div>

---

## ✨ Key Features

- **Unified 4-Step Onboarding & Animated Splash:** Smooth parallax athlete transitions, morphing CTA buttons, and a custom Canvas wave loader.
- **Authentication Flow:** Pill-styled Login & Sign-Up screens with validation UseCases and social login options.
- **Interactive Home Dashboard:** Animated cubic-bezier status wave graph (`BPM`, `KKAL`, `Weight`) and curated workout programs.
- **Daily Workout Goals:** Gender toggle (`MALE` / `FEMALE`) and interactive daily checklist with animated states.
- **Building Progress & Analytics:** Animated sweep-gradient circular progress ring (`89%`) and daily vertical bar charts.
- **Nutrition & Food Analytics:** Swipeable horizontal pager comparing **Strawberry**, **Kiwi**, and **Tomato** with `GOOD` / `BAD` nutritional indicators.
- **Meditation & Mindfulness Player:** Live countdown timer, seekable progress slider, and playback controls.
- **Live Running Monitor:** Custom dark-mode route canvas, heart-rate (`120 bpm`) tracking, and dual-line analytics chart.

---

## 📱 App Screenshots

> **Note:** Place your captured emulator/device screenshots inside the `screenshots/` directory at the root of this repository.

| Onboarding & Splash | Login & Sign Up | Home Dashboard |
| :---: | :---: | :---: |
| <img src="screenshots/onboarding.png" width="240"/> | <img src="screenshots/login.png" width="240"/> | <img src="screenshots/home.png" width="240"/> |

| Daily Goals | Building Progress | Food Analytics |
| :---: | :---: | :---: |
| <img src="screenshots/details.png" width="240"/> | <img src="screenshots/statistics.png" width="240"/> | <img src="screenshots/food.png" width="240"/> |

| Articles & Details | Meditation Player | Running Monitor & Profile |
| :---: | :---: | :---: |
| <img src="screenshots/articles.png" width="240"/> | <img src="screenshots/meditation.png" width="240"/> | <img src="screenshots/running.png" width="240"/> |

---

## 📂 Project Folder & File Structure (Clean Architecture + MVVM + Koin)

```text
📁 Gymnestic/
├── 📁 .github/
│   └── 📁 workflows/
│       └── 📄 android-ci.yml                  # GitHub Actions CI/CD (Test & APK Build)
├── 📁 screenshots/                            # App UI Preview Screenshots for README
└── 📁 app/
    └── 📁 src/
        ├── 📁 main/
        │   ├── 📄 AndroidManifest.xml         # Registers .GymnesticApp & Internet permissions
        │   ├── 📁 res/
        │   │   └── 📁 drawable/               # Exported Figma PNG/WebP Assets
        │   └── 📁 java/com/dev/gymnestic/
        │       ├── 📄 GymnesticApp.kt         # Application class initializing Koin DI
        │       ├── 📄 MainActivity.kt         # Edge-to-Edge Activity & Root NavHost
        │       ├── 📁 di/
        │       │   └── 📄 KoinModules.kt      # Koin DI Modules (Data, Domain, ViewModels)
        │       ├── 📁 domain/                 # Pure Kotlin Business Logic Layer
        │       │   ├── 📁 model/
        │       │   │   ├── 📄 OnboardingPage.kt
        │       │   │   ├── 📄 AuthModels.kt
        │       │   │   ├── 📄 HomeModels.kt
        │       │   │   ├── 📄 ActivityAndStatsModels.kt
        │       │   │   ├── 📄 ArticleAndProfileModels.kt
        │       │   │   └── 📄 WellnessModels.kt
        │       │   ├── 📁 repository/
        │       │   │   ├── 📄 OnboardingRepository.kt
        │       │   │   ├── 📄 AuthRepository.kt
        │       │   │   └── 📄 GymnesticRepository.kt
        │       │   └── 📁 usecase/
        │       │       ├── 📄 GetOnboardingPagesUseCase.kt
        │       │       ├── 📄 AuthUseCases.kt
        │       │       ├── 📄 GetHomeDashboardUseCase.kt
        │       │       ├── 📄 ActivityAndStatsUseCases.kt
        │       │       ├── 📄 ArticleAndProfileUseCases.kt
        │       │       └── 📄 GetFoodAnalyticsUseCase.kt
        │       ├── 📁 data/                   # Data Implementation Layer
        │       │   └── 📁 repository/
        │       │       ├── 📄 OnboardingRepositoryImpl.kt
        │       │       ├── 📄 AuthRepositoryImpl.kt
        │       │       └── 📄 GymnesticRepositoryImpl.kt
        │       └── 📁 ui/                     # Presentation Layer (Jetpack Compose + MVVM)
        │           ├── 📁 navigation/
        │           │   └── 📄 Screen.kt       # Sealed Navigation Routes
        │           ├── 📁 theme/
        │           │   ├── 📄 Color.kt        # Dark & Coral Palette
        │           │   └── 📄 Theme.kt        # Material 3 Dark Theme
        │           └── 📁 screens/
        │               ├── 📁 onboarding/
        │               │   ├── 📄 OnboardingViewModel.kt
        │               │   └── 📄 OnboardingScreen.kt
        │               ├── 📁 auth/
        │               │   ├── 📄 AuthViewModel.kt
        │               │   ├── 📄 LoginScreen.kt
        │               │   └── 📄 SignUpScreen.kt
        │               ├── 📁 main/
        │               │   └── 📄 MainContainerScreen.kt  # Scaffold + Custom GymBottomBar
        │               ├── 📁 home/
        │               │   ├── 📄 HomeViewModel.kt
        │               │   └── 📄 HomeScreen.kt
        │               ├── 📁 activity/
        │               │   ├── 📄 ActivityDetailsViewModel.kt
        │               │   └── 📄 ActivityDetailsScreen.kt
        │               ├── 📁 statistic/
        │               │   ├── 📄 StatisticViewModel.kt
        │               │   └── 📄 StatisticScreen.kt
        │               ├── 📁 article/
        │               │   ├── 📄 ArticleViewModel.kt
        │               │   ├── 📄 ArticleListScreen.kt
        │               │   └── 📄 ArticleDetailScreen.kt
        │               ├── 📁 profile/
        │               │   ├── 📄 ProfileViewModel.kt
        │               │   └── 📄 ProfileScreen.kt
        │               └── 📁 wellness/
        │                   ├── 📄 WellnessViewModel.kt
        │                   ├── 📄 FoodAnalyticsScreen.kt
        │                   ├── 📄 MeditationPlayerScreen.kt
        │                   └── 📄 RunningMonitorScreen.kt
        └── 📁 test/java/com/dev/gymnestic/
            └── 📄 GymnesticAppTest.kt         # Koin Graph & UseCase Unit Tests
```

---

## 🛠️ Tech Stack & Libraries

- **Language:** [Kotlin](https://kotlinlang.org)
- **UI Toolkit:** [Jetpack Compose](https://android.com) (Material 3, Custom Canvas, Pager, Animations)
- **Architecture:** Clean Architecture (`Domain` / `Data` / `UI`) + MVVM
- **Dependency Injection:** [Koin](https://insert-koin.io) (`koin-android`, `koin-androidx-compose`)
- **Navigation:** Jetpack Navigation Compose
- **Asynchronous Processing:** Kotlin Coroutines & StateFlow
- **CI/CD & Testing:** GitHub Actions, JUnit 4, Kotlinx Coroutines Test, Koin Verify

---

## 🚀 Getting Started

1. **Clone the repository:**
   ```bash
   git clone https://github.com/RaviYadavO4/Gymnestic.git
   ```
2. **Open in Android Studio:**
    - Open Android Studio (Ladybug or newer recommended).
    - Select **File > Open** and choose the `Gymnestic` project folder.
3. **Sync & Run:**
    - Let Gradle sync all dependencies (`Koin`, `Compose`, `Navigation`).
    - Run the `app` configuration on an Android Emulator or physical device (Android 8.0 / API 26+).

---

## 🎨 UI/UX Design Credits

- **Original Figma Design:** [Gymnestic — Fitness Mobile Application (Community)](https://figma.com)
- All UI layouts, color schemes, typography, and visual assets are inspired by the Gymnestic Fitness UI Kit on Figma Community.

---

<div align="center">

Developed with ❤️ by **[Ravi Yadav](https://github.com/RaviYadavO4)**

</div>
