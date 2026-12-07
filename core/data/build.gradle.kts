plugins {
    alias(libs.plugins.cleanarch.android.library)
    alias(libs.plugins.cleanarch.android.hilt)
}

android {
    namespace = "info.firozansari.cleanarchitecture.core.data"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)
    implementation(projects.core.domain)
    implementation(projects.core.database)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(projects.core.testing)
    testImplementation(libs.bundles.unit.testing)
}
