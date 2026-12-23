plugins {
    alias(libs.plugins.cleanarch.jvm.library)
}

kotlin {
    explicitApi()
}

dependencies {
    testImplementation(libs.bundles.unit.testing)
}
