plugins {
    alias(libs.plugins.cleanarch.jvm.library)
}

dependencies {
    compileOnly(libs.lint.api)

    testImplementation(libs.junit)
    testImplementation(libs.lint.api)
    testImplementation(libs.lint.tests)
}

tasks.named<Jar>("jar") {
    manifest {
        attributes(
            "Lint-Registry-v2" to "info.firozansari.cleanarchitecture.lint.CleanArchIssueRegistry",
        )
    }
}
