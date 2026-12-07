# Architecture Guide

This project combines **Clean Architecture** (strict dependency inversion and pure Kotlin business logic) with **feature-based modularization** and **MVI (Model-View-Intent)** in the presentation layer.

## 1. Clean Architecture Layers

| Layer | Modules | Responsibilities | Allowed Dependencies |
| --- | --- | --- | --- |
| **Domain** | `:core:model`, `:core:domain`, `:core:common` | Immutable domain entities, repository interfaces, business rules, validation, cross-domain aggregation (`UseCase`s), `AppResult` / `AppError`. | Pure Kotlin + Coroutines + `javax.inject` only. **Zero Android imports.** |
| **Data** | `:core:database`, `:core:data` | Room entities, DAOs, foreign keys, DataStore preferences, entity-to-domain mappers, `internal` repository implementations, Hilt `@Binds` modules. | `:core:domain`, `:core:model`, `:core:common`, Room, DataStore, Hilt. |
| **Presentation** | `:core:mvi`, `:core:designsystem`, `:feature:*` | Stateless Compose UI, MVI contracts, Hilt ViewModels, type-safe navigation routes. | `:core:domain`, `:core:model`, `:core:common`, `:core:mvi`, `:core:designsystem`. **Never `:core:data` or `:core:database` or sibling `:feature:*` modules.** |
| **Composition Root** | `:app` | `@HiltAndroidApp`, `MainActivity`, top-level `NavHost`, bottom navigation bar, cross-feature navigation wiring. | All `:core:*` and `:feature:*` modules. |

## 2. Unidirectional Data Flow (MVI)

Every feature screen implements the `MviViewModel<S : UiState, I : UiIntent, E : UiEffect>` contract from `:core:mvi`:

```mermaid
sequenceDiagram
    participant UI as Compose Screen
    participant VM as MviViewModel
    participant UC as Domain UseCase
    participant Repo as Repository (Room / DataStore)

    UI->>VM: onIntent(UiIntent)
    VM->>UC: invoke(...)
    UC->>Repo: query / mutate
    Repo-->>UC: Flow<T> / AppResult<T>
    UC-->>VM: validated result / stream
    VM->>VM: updateState { copy(...) }
    VM-->>UI: StateFlow<UiState> (recompose)
    VM-->>UI: Channel<UiEffect> (snackbar / navigation)
```

### Key MVI Rules

1. **Single Immutable State (`StateFlow<S>`)**: Screens render a single `UiState` data class collected with `collectAsStateWithLifecycle()`.
2. **Single Input Channel (`onIntent(I)`)**: Every user gesture or form edit is modeled as a sealed `UiIntent`, keeping event handling traceable and easy to unit test.
3. **One-Shot Effects (`Channel<E>(Channel.BUFFERED)`)**: Transient events such as navigation, snackbars, and Undo prompts are emitted through `effects` and collected in a `LaunchedEffect`—never stored as sticky boolean flags in state.
4. **Stateless Composables**: Every feature splits into a thin `*RouteScreen` (binds `hiltViewModel()` and collects state/effects) and a pure stateless `*Screen(state, onIntent)` composable that is trivially previewable and testable.

## 3. Dependency Injection & Encapsulation

- Repository implementations (`OfflineFirstUserRepository`, `OfflineFirstTaskRepository`, `DataStorePreferencesRepository`) are marked `internal` inside `:core:data`.
- `DataBindingsModule` binds each implementation to its public `:core:domain` interface in `SingletonComponent`.
- Feature modules only ever inject `:core:domain` Use Cases—making it impossible for a feature to accidentally query a Room DAO or DataStore key directly.

## 4. Offline-First Room Persistence

- `CleanArchDatabase` defines two normalized tables:
  - `users` (unique index on `email`, index on `is_favorite`)
  - `tasks` (foreign key `assignee_id -> users.id` with `ForeignKey.SET_NULL`, indices on `assignee_id`, `status`, `priority`)
- Deleting a team member safely unassigns their tasks rather than cascading task loss.
- The Room Gradle plugin automatically exports verified schema JSON into `core/database/schemas/` for migration safety.
- `SampleDataSeeder` executes inside `database.withTransaction` so first-launch seeding and Settings resets are atomic.

## 5. Cross-Feature Navigation Without Coupling

Feature modules never depend on each other. Instead:

- Each feature exposes `@Serializable` type-safe route objects (`DashboardRoute`, `TaskListRoute`, `UserListRoute`, `UserDetailRoute(userId)`, `SettingsRoute`) and a `NavGraphBuilder` extension accepting lambda callbacks (e.g., `onNavigateToUserDetail: (Long) -> Unit`).
- `:app`'s `CleanArchAppShell` wires those callbacks together inside the root `NavHost`.

## 6. Gradle Build Logic (`build-logic`)

Repeated Gradle boilerplate is centralized into Kotlin DSL convention plugins in `build-logic/convention`:

- `cleanarch.android.application` / `cleanarch.android.application.compose`
- `cleanarch.android.library` / `cleanarch.android.library.compose`
- `cleanarch.android.feature` (bundles library + Compose + Hilt + Serialization + core dependencies + testing dependencies)
- `cleanarch.android.hilt` (KSP2 + Hilt)
- `cleanarch.android.room` (Room Gradle plugin + schema export + KSP2)
- `cleanarch.jvm.library` (pure JVM modules)
- `cleanarch.quality` (Detekt + Ktlint + Kover applied consistently to every module)
