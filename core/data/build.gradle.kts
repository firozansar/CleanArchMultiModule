plugins {
    alias(libs.plugins.cleanarch.android.library)
    alias(libs.plugins.cleanarch.android.hilt)
}

android {
    namespace = "info.firozansari.cleanarchitecture.core.data"

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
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
    testImplementation(libs.room.runtime)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
}

configurations.configureEach {
    if (name.contains("UnitTest", ignoreCase = true)) {
        resolutionStrategy {
            force(
                "org.ow2.asm:asm:9.9",
                "org.ow2.asm:asm-commons:9.9",
                "org.ow2.asm:asm-util:9.9",
                "org.ow2.asm:asm-analysis:9.9",
                "org.ow2.asm:asm-tree:9.9",
            )
        }
    }
}
