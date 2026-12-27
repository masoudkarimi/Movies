package ir.masoudkarimi.gradle.plugins

import ir.masoudkarimi.gradle.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * To use this plugin add this in your gradle file:
 * ```
 * plugins {
 *     id("ir.masoudkarimi.gradle.android.hilt")
 * }
 * ```
 */
class HiltPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.google.devtools.ksp")
                apply("com.google.dagger.hilt.android")
            }

            // Hilt's processors read Kotlin metadata through kotlin-metadata-jvm, and the version they
            // depend on can lag behind the Kotlin compiler. Keep it aligned with our Kotlin version.
            val kotlinMetadata = libs.findLibrary("kotlin.metadata.jvm").get()
            configurations.configureEach {
                if (name.startsWith("ksp") || name.startsWith("hiltAnnotationProcessor")) {
                    resolutionStrategy.force(kotlinMetadata)
                }
            }

            dependencies {
                "implementation"(libs.findLibrary("hilt.android").get())
                "ksp"(libs.findLibrary("hilt.android.compiler").get())
            }
        }
    }
}
