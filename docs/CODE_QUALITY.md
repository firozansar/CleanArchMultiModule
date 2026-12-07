# Code Quality & Metrics

Every module automatically inherits static analysis, formatting, linting, and code coverage tooling through `QualityConventionPlugin` (`cleanarch.quality` in `build-logic`).

## 1. Unified Quality Gate (`./gradlew qualityCheck`)

Run all checks across every module with a single command:

```bash
./gradlew qualityCheck
```

This executes:
1. **`ktlintCheck`** across all modules (Kotlin source & Gradle Kotlin DSL scripts)
2. **`detekt`** across all modules with zero-issue tolerance
3. **`lintDebug`** (Android Lint) across all Android modules
4. **Unit tests** (`test` for pure JVM modules, `testDebugUnitTest` for Android modules)
5. **`koverHtmlReport`**, **`koverXmlReport`**, and **`koverVerify`** for merged coverage metrics

## 2. Detekt 2.0 Static Analysis

Configured in [`config/detekt/detekt.yml`](../config/detekt/detekt.yml) and applied via `dev.detekt`:

- **Complexity limits**: `CyclomaticComplexMethod` (max 15), `LongMethod` (max 80 lines, Compose functions exempted), `LongParameterList`, `TooManyFunctions`.
- **Coroutines safety**: `GlobalCoroutineUsage`, `RedundantSuspendModifier`, `SuspendFunWithFlowReturnType`.
- **Naming & Style**: `MatchingDeclarationName`, `WildcardImport` prohibited, `MaxLineLength` (120 chars), `MagicNumber`, `ReturnCount` (max 3 excluding guard clauses), `UnusedPrivateFunction`.
- **Exceptions & Bugs**: `TooGenericExceptionCaught`, `potential-bugs`, `performance`, `empty-blocks`.
- **Reports generated per module**: HTML, Markdown, Checkstyle XML, and SARIF (ready for GitHub Code Scanning).

## 3. Ktlint & `.editorconfig`

Enforced via `org.jlleitschuh.gradle.ktlint` with rules defined in [`.editorconfig`](../.editorconfig):

- `android_studio` code style, 4-space indentation, 120-char max line length, LF line endings.
- Trailing commas enabled for clean diffs.
- `@Composable` functions exempted from lowercase function-naming rules.
- Auto-fix formatting at any time with `./gradlew ktlintFormat`.

## 4. Android Lint

Configured in `build-logic/convention/src/main/kotlin/.../KotlinAndroid.kt`:

- `abortOnError = true` on all Android library and application modules.
- `checkDependencies = true` on `:app` to catch cross-module resource, manifest, and API issues.
- Generates HTML and SARIF reports under `app/build/reports/`.

## 5. Kover Code Coverage

Configured in root [`build.gradle.kts`](../build.gradle.kts) via `org.jetbrains.kotlinx.kover`:

- Aggregates coverage across `:core:common`, `:core:model`, `:core:domain`, `:core:database`, `:core:data`, `:core:mvi`, and all four `:feature:*` modules.
- Excludes generated Hilt/Room/Compose boilerplate (`*_Factory*`, `*_Impl*`, `*Hilt_*`, `*.di.*`, `@Composable`, `@Preview`) so coverage metrics accurately reflect hand-written business, data, and MVI logic.
- Enforces a minimum line coverage threshold (`minBound(70)`) during `./gradlew koverVerify` and `./gradlew qualityCheck`.
