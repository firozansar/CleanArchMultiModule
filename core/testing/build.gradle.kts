plugins {
    alias(libs.plugins.cleanarch.jvm.library)
}

dependencies {
    api(projects.core.common)
    api(projects.core.model)
    api(projects.core.domain)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
