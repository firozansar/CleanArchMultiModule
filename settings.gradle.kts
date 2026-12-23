pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "CleanArchMultiModule"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// Workaround for Android Studio triggering empty testClasses on included build-logic convention plugins.
gradle.startParameter.excludedTaskNames.addAll(listOf(":build-logic:convention:testClasses"))

include(":app")
include(":lint-checks")

// Core infrastructure & domain modules
include(":core:common")
include(":core:model")
include(":core:domain")
include(":core:database")
include(":core:data")
include(":core:mvi")
include(":core:designsystem")
include(":core:testing")

// Isolated feature modules
include(":feature:dashboard")
include(":feature:users")
include(":feature:tasks")
include(":feature:settings")
