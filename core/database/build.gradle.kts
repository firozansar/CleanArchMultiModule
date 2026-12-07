plugins {
    alias(libs.plugins.cleanarch.android.library)
    alias(libs.plugins.cleanarch.android.hilt)
    alias(libs.plugins.cleanarch.android.room)
}

android {
    namespace = "info.firozansari.cleanarchitecture.core.database"

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)

    testImplementation(libs.bundles.unit.testing)
    testImplementation(libs.room.testing)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.robolectric)
}
