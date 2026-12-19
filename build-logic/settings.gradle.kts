// The convention plugins that configure every module of Tengwar Minimal (ADR-0002). The main
// build includes this build from pluginManagement in ../settings.gradle.kts.
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        // The ktlint Gradle plugin, which tengwar.kotlin.format configures, is published only
        // there.
        gradlePluginPortal {
            content {
                includeGroup("org.jlleitschuh.gradle")
            }
        }
    }
    // The main build's version catalog, so both builds use the same plugin versions.
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
