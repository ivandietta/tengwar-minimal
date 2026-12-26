pluginManagement {
    // The settings plugins, such as tengwar.settings below, and the convention plugins that
    // configure every module (ADR-0002).
    includeBuild("build-logic-settings")
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    // Adds the module boundary and ktlint coverage checks to every project (ADR-0002).
    id("tengwar.settings")
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "tengwar-minimal"
include(":app")
include(":core:design-system")
include(":core:platform")
