// The settings plugins of the main build (ADR-0002). Gradle builds them before it reads the main
// build's settings, so they live in this small build of their own instead of in build-logic, as
// Gradle's guide to structuring builds recommends. The main build includes this build from
// pluginManagement in ../settings.gradle.kts.
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
    // The main build's version catalog, so every build uses the same versions.
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic-settings"
include(":convention")
