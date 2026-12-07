plugins {
    alias(libs.plugins.cleanarch.jvm.library)
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    implementation(libs.javax.inject)

    testImplementation(libs.bundles.unit.testing)
}
