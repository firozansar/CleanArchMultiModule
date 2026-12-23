plugins {
    alias(libs.plugins.cleanarch.android.library)
}

kotlin {
    explicitApi()
}

android {
    namespace = "info.firozansari.cleanarchitecture.core.mvi"
}

dependencies {
    api(projects.core.common)
    api(libs.androidx.lifecycle.viewmodel.ktx)
    api(libs.kotlinx.coroutines.core)

    lintPublish(projects.lintChecks) {
        isTransitive = false
    }

    testImplementation(libs.bundles.unit.testing)
}
