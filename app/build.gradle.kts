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
    implementation(libs.bundles.lifecycle)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    testImplementation(libs.bundles.unit.testing)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
