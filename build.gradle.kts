plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.spotless) apply false
    alias(libs.plugins.kover)
    alias(libs.plugins.dependency.analysis)
}

subprojects {
    pluginManager.apply("com.autonomousapps.dependency-analysis")
}

dependencyAnalysis {
    issues {
        all {
            // Avoid noisy advice from Compose BOM, Hilt, Room, and convention-plugin bundles.
            onUsedTransitiveDependencies {
                severity("ignore")
            }
            onIncorrectConfiguration {
                severity("ignore")
            }
            onUnusedDependencies {
                exclude(
                    "app.cash.turbine:turbine",
                    "com.google.truth:truth",
                    "androidx.compose.ui:ui-graphics",
                    "androidx.compose.ui:ui-tooling-preview",
                    "androidx.compose.material:material-icons-extended",
                    "androidx.compose.ui:ui-test-junit4",
                    "androidx.lifecycle:lifecycle-runtime-ktx",
                    "androidx.lifecycle:lifecycle-viewmodel-ktx",
                    "org.jetbrains.kotlinx:kotlinx-serialization-json",
                )
            }
            onDuplicateClassWarnings {
                exclude("org/jetbrains/annotations/NotNull")
            }
        }
    }
}

dependencies {
    kover(project(":core:common"))
    kover(project(":core:model"))
    kover(project(":core:domain"))
    kover(project(":core:database"))
    kover(project(":core:data"))
    kover(project(":core:mvi"))
    kover(project(":feature:dashboard"))
    kover(project(":feature:users"))
    kover(project(":feature:tasks"))
    kover(project(":feature:settings"))
}

kover {
    reports {
        filters {
            excludes {
                classes(
                    "*_Factory*",
                    "*_HiltModules*",
                    "*Hilt_*",
                    "*_Impl*",
                    "*ComposableSingletons*",
                    "*BuildConfig*",
                    "*_GeneratedInjector*",
                    "*_MembersInjector*",
                    "*.di.*",
                )
                annotatedBy(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.ui.tooling.preview.Preview",
                    "javax.annotation.processing.Generated",
                )
            }
        }
        verify {
            rule("Minimum line coverage for business and presentation logic") {
                minBound(70)
            }
        }
    }
}

val qualityCheck = tasks.register("qualityCheck") {
    group = "verification"
    description = "Runs spotlessCheck (ktfmt), detekt, Android lint, all unit tests, and Kover coverage verification."
    dependsOn("koverHtmlReport", "koverXmlReport", "koverVerify")
}

gradle.projectsEvaluated {
    qualityCheck.configure {
        subprojects.forEach { subproject ->
            subproject.tasks.findByName("spotlessCheck")?.let { dependsOn(it) }
            subproject.tasks.findByName("detekt")?.let { dependsOn(it) }
            subproject.tasks.findByName("lintDebug")?.let { dependsOn(it) }
            subproject.tasks.findByName("testDebugUnitTest")?.let { dependsOn(it) }
            subproject.tasks.findByName("test")?.let { dependsOn(it) }
        }
    }
}

tasks.register("verifyAll") {
    group = "verification"
    description = "Runs full build (:app:assembleDebug, androidTest compile), all unit tests, quality checks, and buildHealth."
    dependsOn(
        ":app:assembleDebug",
        ":app:compileDebugAndroidTestKotlin",
        qualityCheck,
        "buildHealth",
    )
}
