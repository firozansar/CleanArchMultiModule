plugins {
    alias(libs.plugins.cleanarch.android.application)
    alias(libs.plugins.cleanarch.android.application.compose)
    alias(libs.plugins.cleanarch.android.hilt)
}

android {
    namespace = "info.firozansari.cleanarchitecture"

    defaultConfig {
        applicationId = "info.firozansari.cleanarchitecture"
        versionCode = 2
        versionName = "2.0.1"

        // Isolate each instrumented test with Android Test Orchestrator.
        testInstrumentationRunnerArguments["clearPackageData"] = "true"

        // Quarantine @FlakyTest tests out of the default lane; run them via -PincludeFlaky=true.
        val includeFlaky = providers.gradleProperty("includeFlaky").orNull.toBoolean()
        if (includeFlaky) {
            testInstrumentationRunnerArguments["annotation"] = "androidx.test.filters.FlakyTest"
        } else {
            testInstrumentationRunnerArguments["notAnnotation"] = "androidx.test.filters.FlakyTest"
        }
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    testOptions {
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
        animationsDisabled = true

        managedDevices {
            localDevices {
                create("pixel6Api35") {
                    device = "Pixel 6"
                    apiLevel = 35
                    systemImageSource = "aosp-atd"
                }
            }
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)
    implementation(projects.core.domain)
    implementation(projects.core.database)
    implementation(projects.core.data)
    implementation(projects.core.mvi)
    implementation(projects.core.designsystem)

    implementation(projects.feature.dashboard)
    implementation(projects.feature.users)
    implementation(projects.feature.tasks)
    implementation(projects.feature.settings)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.tracing)
    implementation(libs.bundles.lifecycle)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    testImplementation(libs.bundles.unit.testing)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestUtil(libs.androidx.test.orchestrator)
}
