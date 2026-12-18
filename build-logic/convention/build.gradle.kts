plugins {
    `kotlin-dsl`
}

kotlin {
    compilerOptions {
        // Warnings fail the build here too, the extra checks included: a deprecated Gradle, AGP
        // or Kotlin API is fixed in the pull request that brings it (ADR-0002).
        allWarningsAsErrors = true
        extraWarnings = true
    }
}

dependencies {
    // Only the public APIs of the Android and Kotlin Gradle plugins. The plugins themselves come
    // from the main build's root build file, which declares them with `apply false`.
    implementation(libs.android.gradle.plugin.api)
    implementation(libs.kotlin.gradle.plugin.api)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "tengwar.android.application"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "tengwar.android.library"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "tengwar.android.compose"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogic.AndroidComposeConventionPlugin"
        }
    }
}
