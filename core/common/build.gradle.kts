plugins {
    alias(libs.plugins.cleanarch.jvm.library)
}

kotlin {
    explicitApi()
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    implementation(libs.javax.inject)

    testImplementation(libs.bundles.unit.testing)
}
