plugins {
    alias(libs.plugins.cleanarch.android.library)
    alias(libs.plugins.cleanarch.android.library.compose)
}

android {
    namespace = "info.firozansari.cleanarchitecture.core.designsystem"
}

dependencies {
    api(projects.core.model)
}
