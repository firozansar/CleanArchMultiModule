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
