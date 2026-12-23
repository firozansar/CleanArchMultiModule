plugins {
    alias(libs.plugins.cleanarch.jvm.library)
}

kotlin {
    explicitApi()
}

dependencies {
    api(projects.core.common)
    api(projects.core.model)
    implementation(libs.javax.inject)

    testImplementation(projects.core.testing)
    testImplementation(libs.bundles.unit.testing)
}
