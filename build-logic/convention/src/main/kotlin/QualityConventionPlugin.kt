import com.diffplug.gradle.spotless.SpotlessExtension
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType

class QualityConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("dev.detekt")
            pluginManager.apply("com.diffplug.spotless")
            pluginManager.apply("org.jetbrains.kotlinx.kover")

            extensions.configure<DetektExtension> {
                buildUponDefaultConfig.set(true)
                allRules.set(false)
                config.setFrom(rootProject.file("config/detekt/detekt.yml"))
                parallel.set(true)
            }

            tasks.withType<Detekt>().configureEach {
                basePath.set(rootProject.projectDir.absolutePath)
                reports {
                    html.required.set(true)
                    checkstyle.required.set(true)
                    sarif.required.set(true)
                    markdown.required.set(true)
                }
            }

            extensions.configure<SpotlessExtension> {
                kotlin {
                    target("src/**/*.kt")
                    targetExclude("**/build/**", "**/generated/**")
                    ktfmt().kotlinlangStyle().configure {
                        it.setMaxWidth(120)
                    }
                }
                kotlinGradle {
                    target("*.kts")
                    targetExclude("**/build/**")
                    ktfmt().kotlinlangStyle().configure {
                        it.setMaxWidth(120)
                    }
                }
            }
        }
    }
}
