# Clean Architecture Multi-Module Android Showcase

A medium-complexity, offline-first Android reference application demonstrating **Multi-Module Clean Architecture**, **MVI (Model-View-Intent)**, **Jetpack Compose (Material 3)**, **Hilt DI**, **Room Database**, **Preferences DataStore**, **Gradle Convention Plugins (`build-logic`)**, **Kotlin Explicit API mode**, **StrictMode**, **GitHub Actions CI**, and automated **code quality & coverage gates** (**Detekt**, **Spotless + ktfmt**, **Android Lint** with baselines and `warningsAsErrors = true`, **Kover**, and **Dependency Analysis**).

## Features

The app models a local-first **Team & Task Workspace** pre-populated with realistic sample data on first launch:

- **Overview (`:feature:dashboard`)**: Real-time KPI cards, sprint completion progress bar, high-priority open focus tasks with one-tap status progression, and favorite team members strip.
- **Tasks (`:feature:tasks`)**: Search, status and priority filter chips, full create/edit dialog with team assignee picker, workflow status cycling (`To Do -> In Progress -> Done`), compact card density support, cross-feature navigation to assignees, and delete with **Undo** snackbar effect.
- **Team Directory & Profile (`:feature:users`)**: Searchable team directory with role & favorite filters, favorite toggling, member creation with domain validation, and a nested User Detail screen showing assigned tasks and safe deletion (`ForeignKey.SET_NULL`).
- **Settings (`:feature:settings`)**: Persistent Material 3 theme mode (`System Default`, `Light`, `Dark`), compact task card toggle, and atomic sample-data reset backed by Room transactions.

## Module Architecture

Feature modules are strictly isolated from one another and never depend on `:core:data` or `:core:database`. Pure Kotlin business rules live in `:core:domain`, `:core:model`, and `:core:common` with zero Android framework dependencies.

```mermaid
flowchart TD
    app[":app"]

    subgraph Features
        dashboard[":feature:dashboard"]
        tasks[":feature:tasks"]
        users[":feature:users"]
        settings[":feature:settings"]
    end

    subgraph CoreUI["Core UI & MVI"]
        mvi[":core:mvi"]
        ds[":core:designsystem"]
    end

    subgraph CoreDomain["Core Pure Kotlin (JVM)"]
        domain[":core:domain"]
        model[":core:model"]
        common[":core:common"]
    end

    subgraph CoreData["Core Persistence"]
        data[":core:data"]
        db[":core:database"]
    end

    app --> dashboard & tasks & users & settings
    app --> data & db & ds & mvi & domain

    dashboard & tasks & users & settings --> mvi & ds & domain & model & common

    mvi --> common
    ds --> model
    domain --> model & common

    data --> domain & db & model & common
    db --> model & common
```

## Tech Stack

| Category | Technology |
| --- | --- |
| Language & Async | Kotlin 2.4, Coroutines & Flow, Kotlinx Serialization |
| UI | Jetpack Compose (Material 3), Type-Safe Navigation Compose |
| Architecture | Multi-Module Clean Architecture + MVI (`UiState`, `UiIntent`, `UiEffect`) |
| Dependency Injection | Hilt with KSP2 |
| Persistence | Room 2.8 (exported schemas, foreign keys, indices), Preferences DataStore |
| Build System | Gradle 9.6 Kotlin DSL, Version Catalog (`libs.versions.toml`), `build-logic` Convention Plugins |
| Testing | JUnit 4, Coroutines Test, Turbine, Truth, Robolectric, Compose UI Test, shared `:core:testing` fakes |
| Code Quality & Metrics | Detekt 2.0, Spotless + ktfmt, Android Lint (`warningsAsErrors = true` + baselines), Kotlin Kover (merged coverage verification), Dependency Analysis (`buildHealth`), StrictMode (debug), Kotlin `explicitApi()` |

## Project Structure

```text
CleanArchMultiModule/
├── .github/
│   ├── CODEOWNERS           # Surgical ownership for build scripts, manifests, ProGuard rules, and CI
│   └── workflows/ci.yml     # GitHub Actions CI running qualityCheck and buildHealth
├── app/                     # Application shell, Hilt root, StrictMode (debug), MainActivity, NavHost
├── build-logic/             # Gradle Convention Plugins (Android, Compose, Feature, Hilt, Room, Quality)
├── config/detekt/           # Shared Detekt ruleset (complexity, coroutines, style, naming, bugs)
├── core/
│   ├── common/              # Pure JVM (explicitApi): AppResult, AppError, DispatcherProvider, TimeProvider
│   ├── model/               # Pure JVM (explicitApi): Immutable domain entities & enums
│   ├── domain/              # Pure JVM (explicitApi): Repository contracts & single-responsibility Use Cases
│   ├── database/            # Room DB, Entities, DAOs, TypeConverters, SampleDataSeeder, exported schemas
│   ├── data/                # Internal repository implementations, entity mappers, DataStore, Hilt bindings
│   ├── mvi/                 # Base MviViewModel + UiState / UiIntent / UiEffect contracts (explicitApi)
│   ├── designsystem/        # Material 3 theme, color tokens, typography, reusable Compose components
│   └── testing/             # Pure JVM shared test utilities, MainDispatcherRule, stateful fake repositories
├── feature/
│   ├── dashboard/           # Workspace Overview MVI feature
│   ├── tasks/               # Task management MVI feature
│   ├── users/               # Team directory + User detail MVI feature
│   └── settings/            # Preferences & database reset MVI feature
└── docs/
    ├── ARCHITECTURE.md      # Clean Architecture boundaries, MVI flow, DI, Room design
    ├── TESTING.md           # Test strategy, Fakes vs Mocks, Turbine MVI tests, Room tests
    └── CODE_QUALITY.md      # Detekt, Ktlint, Android Lint, Kover coverage thresholds
```

## Quick Start & Commands

### Prerequisites

- **Android Studio** (2026.2+ recommended, bundled JDK 25 / JDK 17+ bytecode target)
- **Android SDK** Platform 37.2 (configured in `local.properties`)

### Common Gradle Commands

```bash
# Run full build + tests + quality checks + dependency analysis in one task
./gradlew verifyAll

# Assemble debug APK
./gradlew :app:assembleDebug

# Run the unified quality & test gate (spotlessCheck/ktfmt + detekt + Android lint + all unit tests + Kover verify)
./gradlew qualityCheck

# Auto-format Kotlin & Gradle Kotlin DSL files with Spotless (ktfmt)
./gradlew spotlessApply

# Run Detekt static analysis across all modules
./gradlew detekt

# Generate merged HTML & XML Kover test coverage reports
./gradlew koverHtmlReport koverXmlReport

# Analyze unused, misdeclared, and transitive dependencies across all modules
./gradlew buildHealth
```

### Hardening & CI Governance

- **Debug `StrictMode`**: `CleanArchApp` enables `ThreadPolicy` and `VmPolicy` with `.detectAll().penaltyLog()` when `BuildConfig.DEBUG` is `true` (via `buildFeatures.buildConfig = true`).
- **Android Lint baselines**: Shared `build-logic` configuration enforces `warningsAsErrors = true` with per-module `lint-baseline.xml` snapshots so new warnings fail the build immediately. Existing findings in `:app` are tracked in `app/lint-baseline.xml`.
- **Kotlin Explicit API mode**: `kotlin { explicitApi() }` is enabled on the shared API modules (`:core:common`, `:core:model`, `:core:domain`, `:core:mvi`) to make public contracts intentional.
- **GitHub Actions CI**: `.github/workflows/ci.yml` runs `./gradlew qualityCheck` (using **Spotless + ktfmt**, **Detekt**, **Lint**, **Unit Tests**, and **Kover**) and `./gradlew buildHealth`, then uploads verification reports.
- **Surgical `CODEOWNERS`**: `.github/CODEOWNERS` protects Gradle build scripts, version catalog, `build-logic/`, `AndroidManifest.xml`, ProGuard/R8 `.pro` rules, and CI/quality configs.

### Generated Reports

| Report | Path |
| --- | --- |
| Merged Kover Coverage (HTML) | `build/reports/kover/html/index.html` |
| Merged Kover Coverage (XML) | `build/reports/kover/report.xml` |
| Detekt Reports (per module) | `<module>/build/reports/detekt/detekt.{html,md,sarif,xml}` |
| Android Lint Report | `app/build/reports/lint-results-debug.html` |
| Dependency Analysis Report | `build/reports/dependency-analysis/build-health-report.txt` |
| Exported Room Schema | `core/database/schemas/` |

## Documentation

- [Architecture Guide](docs/ARCHITECTURE.md)
- [Testing Guide](docs/TESTING.md)
- [Code Quality & Metrics](docs/CODE_QUALITY.md)
