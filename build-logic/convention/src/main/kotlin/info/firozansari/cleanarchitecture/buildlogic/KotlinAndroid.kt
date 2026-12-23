package info.firozansari.cleanarchitecture.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

internal fun Project.configureKotlinAndroid(extension: ApplicationExtension) {
    val compileSdkVersion = libs.findVersion("compileSdk").get().toString().toInt()
    val minSdkVersion = libs.findVersion("minSdk").get().toString().toInt()
    val targetSdkVersion = libs.findVersion("targetSdk").get().toString().toInt()

    extension.apply {
        compileSdk {
            version = release(compileSdkVersion) {
                minorApiLevel = 2
            }
        }

        defaultConfig {
            minSdk = minSdkVersion
            targetSdk = targetSdkVersion
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }

        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }

        lint {
            abortOnError = true
            warningsAsErrors = true
            checkDependencies = true
            baseline = file("lint-baseline.xml")
            disable += setOf(
                "GradleDependency",
                "AndroidGradlePluginVersion",
                "NewerVersionAvailable",
            )
        }
    }

    configureKotlinCompiler()
}

internal fun Project.configureKotlinAndroid(extension: LibraryExtension) {
    val compileSdkVersion = libs.findVersion("compileSdk").get().toString().toInt()
    val minSdkVersion = libs.findVersion("minSdk").get().toString().toInt()

    extension.apply {
        compileSdk {
            version = release(compileSdkVersion) {
                minorApiLevel = 2
            }
        }

        defaultConfig {
            minSdk = minSdkVersion
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            if (file("consumer-rules.pro").exists()) {
                consumerProguardFiles("consumer-rules.pro")
            }
        }

        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }

        lint {
            abortOnError = true
            warningsAsErrors = true
            baseline = file("lint-baseline.xml")
            disable += setOf(
                "GradleDependency",
                "AndroidGradlePluginVersion",
                "NewerVersionAvailable",
            )
        }
    }

    configureKotlinCompiler()
}

internal fun Project.configureKotlinCompiler(includeAndroidOptIns: Boolean = true) {
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            if (includeAndroidOptIns) {
                freeCompilerArgs.addAll(
                    "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
                )
            }
        }
    }
}
