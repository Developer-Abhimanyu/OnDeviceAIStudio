# OnDeviceAIStudio

**An Android application demonstrating on-device AI capabilities using Kotlin, Jetpack Compose, and Google's ML Kit GenAI APIs.**

OnDeviceAIStudio is a modular Android application that explores practical AI-powered features while keeping inference on-device wherever supported.

The project demonstrates how modern Android applications can integrate AI capabilities with a clean, maintainable architecture and a user-friendly interface.

## Features

The application currently includes seven AI capabilities:

| Feature | Description |
|---|---|
| Summarization | Generate concise summaries of text |
| Proofreading | Identify and improve writing issues |
| Rewriting | Rewrite text using different writing styles |
| Image Description | Generate descriptions of images |
| Speech-to-Text | Convert speech into text |
| Translation | Translate text between supported languages |
| AI Availability | Check the availability of supported AI capabilities |

### Document Editor

The application also provides an integrated document editor with:

- Document creation and management.
- Local document persistence using Room.
- Selected-text operations.
- AI-assisted summarization and proofreading.
- Multiple rewriting styles.
- Preview, Apply, and Dismiss actions for AI-generated results.

## Technology Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Design:** Material 3
- **Architecture:** MVI + Clean Architecture
- **Dependency Injection:** Hilt
- **Database:** Room
- **Asynchronous Programming:** Kotlin Coroutines and Flow
- **AI:** Google ML Kit GenAI APIs
- **Build System:** Gradle with Kotlin DSL

## Architecture

The project follows a multi-module structure designed to separate responsibilities and improve maintainability.

```text
OnDeviceAIStudio/
│
├── app/
│
├── core/
│   ├── common/
│   ├── designsystem/
│   └── database/
│
├── domain/
├── data/
│
└── feature/
    ├── home/
    ├── editor/
    ├── summarization/
    ├── proofreading/
    ├── rewriting/
    ├── image/
    ├── speech/
    ├── translation/
    └── aiavailability/
```

### Architectural Principles

- Feature-based modularization.
- Separation of presentation, domain, and data responsibilities.
- MVI-based state management.
- Dependency inversion through domain abstractions.
- Reusable UI components and design-system elements.
- Repository and use-case patterns.

## Requirements

- Android Studio.
- JDK compatible with the project's Gradle configuration.
- Android SDK 37 for the configured build.
- Minimum Android SDK: 29.

**Important:** ML Kit GenAI features depend on supported devices, system components, and model availability. A feature may report that it is unsupported on an emulator or device that does not meet the required conditions.

## Getting Started

1. Clone the repository:

   ```bash
   git clone https://github.com/Developer-Abhimanyu/OnDeviceAIStudio.git
   ```

2. Open the project in Android Studio.

3. Allow Gradle synchronization to complete.

4. Connect a compatible Android device or start an emulator.

5. Build and run the `app` configuration.

To build the debug APK from the terminal:

```bash
./gradlew :app:assembleDebug
```

## Current Implementation Status

- Core AI feature integrations implemented.
- Document editor integration completed.
- Local document persistence implemented.
- Translation and speech-to-text runtime testing completed.
- AI availability dashboard implemented.
- Device-specific ML Kit GenAI compatibility testing is ongoing.

Firebase AI Logic cloud fallback and additional physical-device validation are not yet part of the completed implementation.

## Future Improvements

- Additional device compatibility testing.
- Expanded automated test coverage.
- Further AI workflow improvements.
- Cloud AI fallback integration.

## Purpose of This Project

This project is a practical exploration of on-device AI development for Android, focusing on Kotlin, modern Android architecture, modularization, and integrating AI capabilities into real application workflows.

## Author

**Developer-Abhimanyu**

GitHub: https://github.com/Developer-Abhimanyu
