plugins {
    `kotlin-dsl`
    alias(libs.plugins.ktlint)
}

// The compiler options, the functional test setup and the plugin validation below repeat
// build-logic/convention/build.gradle.kts: keep the two files in step.

// ktlint checks this build's own code too, with the main build's version (ADR-0002), and its
// settings script, which belongs to no project that applies ktlint.
ktlint {
    version = libs.versions.ktlint
    kotlinScriptAdditionalPaths {
        include(fileTree(layout.settingsDirectory) { include("settings.gradle.kts") })
    }
}

kotlin {
    compilerOptions {
        // Warnings fail the build here too, the extra checks included (ADR-0002).
        allWarningsAsErrors = true
        extraWarnings = true
    }
}

// Functional tests run sample builds with Gradle TestKit. They have a source set of their own, so
// `test` keeps the fast unit tests, as Gradle's guide to testing plugins shows.
val functionalTest: SourceSet = sourceSets.create("functionalTest")

dependencies {
    testImplementation(libs.junit)
    // gradlePlugin.testSourceSets below adds TestKit.
    "functionalTestImplementation"(libs.junit)
}

val functionalTestTask = tasks.register<Test>("functionalTest") {
    description = "Runs the functional tests, which build sample projects with Gradle TestKit."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    testClassesDirs = functionalTest.output.classesDirs
    classpath = functionalTest.runtimeClasspath
    useJUnit()
    shouldRunAfter(tasks.test)
}

tasks.check {
    dependsOn(functionalTestTask)
}

tasks.validatePlugins {
    // Every task class gets the checks that a cacheable one gets (ADR-0002).
    enableStricterValidation = true
}

gradlePlugin {
    testSourceSets(functionalTest)
    plugins {
        register("settings") {
            id = "tengwar.settings"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogicsettings.SettingsConventionPlugin"
        }
        register("kotlinFormatCoverage") {
            id = "tengwar.kotlin.format.coverage"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogicsettings.KotlinFormatCoverageConventionPlugin"
        }
        register("moduleBoundaries") {
            id = "tengwar.module.boundaries"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogicsettings.ModuleBoundariesConventionPlugin"
        }
    }
}
