# Testing Strategy

This project follows a fast, deterministic testing pyramid enabled by pure Kotlin modules, dependency inversion, and a shared `:core:testing` module.

## 1. Shared Test Infrastructure (`:core:testing`)

Because `:core:testing` is a pure JVM module (`cleanarch.jvm.library`), both pure Kotlin modules (`:core:domain`) and Android feature/data modules can share identical test doubles without Android runtime overhead:

- **`MainDispatcherRule`**: Replaces `Dispatchers.Main` with a `StandardTestDispatcher` for deterministic coroutine scheduling.
- **`TestDispatcherProvider`**: Routes `io`, `default`, and `main` dispatchers to a single `TestDispatcher`.
- **`FakeTimeProvider`**: Supplies controllable epoch timestamps for asserting audit fields (`createdAtEpochMillis`, `updatedAtEpochMillis`).
- **Stateful Reactive Fakes** (`FakeUserRepository`, `FakeTaskRepository`, `FakePreferencesRepository`): Backed by `MutableStateFlow` so tests exercise real reactive streams, sorting, filtering, and cross-domain `combine` flows—plus a `forcedError` hook to test failure paths cleanly without brittle mocking frameworks.
- **`TestFixtures`**: Immutable sample users and tasks shared across suites.

## 2. Test Coverage by Layer

| Layer / Module | Test Suite(s) | What Is Verified |
| --- | --- | --- |
| `:core:common` | `AppResultTest` | `map`, `flatMap`, `onSuccess`, `onFailure`, `runAppCatching` error wrapping and `CancellationException` rethrow. |
| `:core:model` | `DomainModelsTest` | User initials derivation, `TaskStatus.next()` workflow cycling, `TaskPriority` sort weights. |
| `:core:mvi` | `MviViewModelTest` | Atomic `StateFlow` transitions and buffered one-shot `UiEffect` delivery with Turbine. |
| `:core:domain` | `UserUseCasesTest`, `TaskUseCasesTest`, `DashboardAndSettingsUseCasesTest` | Input validation, trimming, deterministic sorting, search/role/status/priority filtering, cross-domain dashboard KPI calculations, zero-task division safety, preference updates. |
| `:core:database` | `RoomTypeConvertersTest`, `CleanArchDatabaseTest` | Enum round-tripping and safe unknown-value fallback; in-memory Room DB via Robolectric verifying `ForeignKey.SET_NULL` on user deletion, idempotent `SampleDataSeeder.seedIfEmpty()`, and atomic `resetAndSeed()`. |
| `:core:data` | `EntityMappersTest`, `OfflineFirstRepositoriesTest` | Lossless entity/domain mapping, `OfflineFirstTaskRepository` CRUD & `AppError.NotFound`, and real `DataStorePreferencesRepository` persistence against a temporary file. |
| `:feature:dashboard` | `DashboardViewModelTest` | Reactive summary rendering, status cycling effect, and navigation effects via Turbine. |
| `:feature:users` | `UserListViewModelTest`, `UserDetailViewModelTest` | Search/role/favorite filter toggles, form validation errors, creation flow, profile loading, favorite toggling, missing-user state, and delete + back-navigation effect. |
| `:feature:tasks` | `TaskListViewModelTest` | Status/priority filtering, preference-driven compact cards, create/validate flow, delete with `ShowUndoDelete` effect, and Undo restoration. |
| `:feature:settings` | `SettingsViewModelTest` | Theme & compact mode persistence, reset confirmation dialog, success message, and injected storage failure handling. |
| `:app` (`androidTest`) | `CleanArchUiSmokeTest` | Compose UI test (`createComposeRule()`) verifying design system component rendering on device/emulator. |

## 3. Running Tests

```bash
# Run all JVM and Android local unit tests across all modules
./gradlew test testDebugUnitTest

# Run tests + generate Kover HTML/XML coverage reports + verify threshold
./gradlew koverHtmlReport koverXmlReport koverVerify

# Run instrumented Compose tests (requires a connected device or emulator)
./gradlew :app:connectedDebugAndroidTest
```

## 4. Current Verified Metrics

- **43 unit tests** across **15 test suites** (0 failures)
- **Merged Kover Coverage** (business, persistence, and MVI presentation logic):
  - **Line Coverage**: ~84.1% (enforced minimum gate: 70%)
  - **Instruction Coverage**: ~82.9%
  - **Method Coverage**: ~80.4%
  - **Branch Coverage**: ~71.8%
