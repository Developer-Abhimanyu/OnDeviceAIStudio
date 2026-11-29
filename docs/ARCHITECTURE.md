# OnDeviceAIStudio — Architecture Documentation

## 1. Overview

OnDeviceAIStudio follows a modular Android architecture combining:

- Model-View-Intent (MVI) for presentation state management.
- Clean Architecture for separation of concerns.
- Feature-based modularization.
- Repository and Use Case patterns.
- Dependency Injection using Hilt.

The architecture aims to keep business logic independent of Android UI implementation details while allowing individual features to evolve independently.

## 2. High-Level Architecture

```mermaid
flowchart TB
    App[App Module]
    Features[Feature Modules]
    Domain[Domain Module]
    Data[Data Module]
    Core[Core Modules]

    App --> Features
    Features --> Domain
    Features --> Core
    Data --> Domain
    Data --> Core
    App --> Data
```

The application module acts as the composition root, connecting application navigation, dependency injection, and feature modules.

## 3. Module Responsibilities

### App Module

Responsible for:
- Application initialization.
- Main activity and application entry point.
- Navigation between features.
- Hilt dependency injection configuration.
- Connecting application-level dependencies.

### Core Modules

**core:common**
- Shared utilities and common functionality.

**core:designsystem**
- Reusable Compose UI components.
- Theme, typography, and color definitions.
- Shared design-system elements.

**core:database**
- Room database configuration.
- Database entities and DAOs.
- Local persistence infrastructure.

### Domain Module

Contains application business logic:

- Domain models.
- Repository interfaces.
- Use Cases.
- Business rules.

The domain layer avoids depending on Android UI or database implementation details.

### Data Module

Responsible for implementing domain repository contracts.

Contains:
- Repository implementations.
- AI feature data sources.
- Integration with ML Kit GenAI APIs.
- Mapping between data and domain models.

### Feature Modules

Each feature module owns its presentation and feature-specific UI logic.

| Module | Responsibility |
|---|---|
| feature:home | Home screen |
| feature:editor | Document editor |
| feature:summarization | Text summarization |
| feature:proofreading | Text proofreading |
| feature:rewriting | Text rewriting |
| feature:image | Image description |
| feature:speech | Speech-to-text |
| feature:translation | Text translation |
| feature:aiavailability | AI capability availability |

## 4. MVI Architecture

Feature presentation layers follow the MVI pattern.

The main components are:

- **Intent:** Represents an action initiated by the user.
- **ViewModel:** Processes intents and coordinates application logic.
- **State:** Represents the current immutable UI state.
- **UI:** Observes state and renders the interface.

### MVI Flow

```mermaid
flowchart TD
    User[User Interaction]
    Intent[User Intent]
    VM[ViewModel]
    UseCase[Use Case]
    Repository[Repository]
    Result[Result]
    State[Updated UI State]
    UI[Compose UI]

    User --> Intent
    Intent --> VM
    VM --> UseCase
    UseCase --> Repository
    Repository --> Result
    Result --> VM
    VM --> State
    State --> UI
    UI --> User
```

This unidirectional flow helps make UI behavior predictable and easier to test.

## 5. Clean Architecture Flow

The application separates responsibilities into three primary layers.

### Presentation Layer

- Jetpack Compose screens.
- ViewModels.
- UI state.
- User intents and presentation logic.

### Domain Layer

- Use Cases.
- Repository contracts.
- Business models.
- Business rules.

### Data Layer

- Repository implementations.
- Local database operations.
- AI data sources.
- External SDK integrations.

The domain layer defines the contracts that the data layer implements.

## 6. Dependency Injection

Hilt is used to manage dependencies.

Application-level modules provide dependencies such as:

- Repository implementations.
- Use Cases.
- Database dependencies.
- Feature-related dependencies.

This reduces manual object creation and improves testability.

## 7. Local Data Persistence

Room is used for local document persistence.

The editor supports:
- Creating documents.
- Reading saved documents.
- Updating documents.
- Deleting documents.

The database layer separates persistence implementation from domain business logic.

## 8. On-Device AI Integration

The project integrates Google ML Kit GenAI APIs for supported capabilities.

The AI feature flow follows this general pattern:

```text
Compose UI
    |
    v
ViewModel
    |
    v
Use Case
    |
    v
Domain Repository Interface
    |
    v
Data Repository Implementation
    |
    v
ML Kit GenAI Data Source
    |
    v
On-Device AI Inference
```

AI functionality depends on device compatibility, supported system components, and model availability.

An unsupported result does not necessarily indicate an application implementation failure.

## 9. Testing Strategy

The project includes a testing structure for Android development.

Recommended testing coverage:

- Unit tests for Use Cases.
- Repository tests.
- ViewModel state-transition tests.
- Room database tests.
- Compose UI tests.
- Instrumentation tests on compatible physical devices.

Device-dependent AI inference should be validated on supported hardware.

## 10. Architectural Benefits

This architecture provides:

1. Separation of concerns.
2. Independent feature development.
3. Reusable UI components.
4. Easier testing and maintenance.
5. Predictable UI state management.
6. Clear separation between business logic and infrastructure.
7. A foundation for extending on-device AI functionality.

## 11. Future Architecture Improvements

Potential future improvements include:

- Expanded automated test coverage.
- More comprehensive device compatibility handling.
- Additional AI workflows.
- Cloud AI fallback integration.
- Performance and resource-usage monitoring.

---

**Project:** OnDeviceAIStudio  
**Architecture:** MVI + Clean Architecture  
**Platform:** Android  
**Language:** Kotlin  
**UI:** Jetpack Compose + Material 3  
**Dependency Injection:** Hilt  
**Database:** Room  
**AI Integration:** Google ML Kit GenAI
