import java.util.Properties

plugins {
    `kotlin-dsl`
    alias(libs.plugins.ktlint)
}

// build-logic-settings/convention/build.gradle.kts repeats the compiler options, the functional
// test setup and the plugin validation below: keep the two files in step.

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
        // Warnings fail the build here too, the extra checks included: a deprecated Gradle, AGP
        // or Kotlin API is fixed in the pull request that brings it (ADR-0002).
        allWarningsAsErrors = true
        extraWarnings = true
    }
}

// Functional tests run sample builds with Gradle TestKit. They have a source set of their own, so
// `test` keeps the fast unit tests, as Gradle's guide to testing plugins shows.
val functionalTest: SourceSet = sourceSets.create("functionalTest")

// The sample builds apply the Android Gradle plugin, which TestKit injects with the plugins under
// test. Both resolve in one classpath, so they share one version of each library, as they do in
// the main build.
val functionalTestAndroidPlugin = configurations.dependencyScope("functionalTestAndroidPlugin")
val functionalTestPluginClasspath = configurations.resolvable("functionalTestPluginClasspath") {
    extendsFrom(configurations.implementation.get(), functionalTestAndroidPlugin.get())
    attributes.addAllLater(configurations.runtimeClasspath.get().attributes)
}

dependencies {
    // Only the public APIs of the Android and Kotlin Gradle plugins. The plugins themselves come
    // from the main build's root build file, which declares them with `apply false`.
    implementation(libs.android.gradle.plugin.api)
    implementation(libs.kotlin.gradle.plugin.api)
    // The ktlint Gradle plugin's extension, which tengwar.kotlin.format configures. The plugin
    // itself comes from the main build's root build file, like the Android and Kotlin plugins.
    compileOnly(libs.ktlint.gradle.plugin)
    // The Licensee Gradle plugin's extension, which the license check configures. The plugin
    // itself comes from the main build's root build file too.
    compileOnly(libs.licensee.gradle.plugin)
    testImplementation(libs.junit)
    // gradlePlugin.testSourceSets below adds TestKit.
    "functionalTestImplementation"(libs.junit)
    "functionalTestAndroidPlugin"(libs.android.gradle.plugin)
    "functionalTestAndroidPlugin"(libs.ktlint.gradle.plugin)
    "functionalTestAndroidPlugin"(libs.licensee.gradle.plugin)
}

tasks.pluginUnderTestMetadata {
    pluginClasspath.setFrom(sourceSets.main.map { it.output }, functionalTestPluginClasspath)
}

// The Android SDK for the sample Android builds: ANDROID_HOME, as on CI, or else the sdk.dir that
// Android Studio writes to the main build's local.properties.
val androidSdkDirectory: Provider<String> = providers.environmentVariable("ANDROID_HOME")
    .orElse(
        providers.fileContents(layout.settingsDirectory.file("../local.properties")).asText
            .map { text ->
                Properties().apply { load(text.reader()) }.getProperty("sdk.dir").orEmpty()
            },
    )

val functionalTestTask = tasks.register<Test>("functionalTest") {
    description = "Runs the functional tests, which build sample projects with Gradle TestKit."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    testClassesDirs = functionalTest.output.classesDirs
    classpath = functionalTest.runtimeClasspath
    useJUnit()
    shouldRunAfter(tasks.test)
    systemProperty("androidSdkDirectory", androidSdkDirectory.getOrElse(""))
    // The main build's version catalog, which tengwar.kotlin.format reads in the sample builds.
    systemProperty(
        "versionCatalogFile",
        layout.settingsDirectory.file("../gradle/libs.versions.toml").asFile.absolutePath,
    )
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
        register("kotlinFormat") {
            id = "tengwar.kotlin.format"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogic.KotlinFormatConventionPlugin"
        }
        register("androidCompose") {
            id = "tengwar.android.compose"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogic.AndroidComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "tengwar.android.hilt"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogic.AndroidHiltConventionPlugin"
        }
        register("androidRobolectric") {
            id = "tengwar.android.robolectric"
            implementationClass =
                "io.github.ivandietta.tengwarminimal.buildlogic.AndroidRobolectricConventionPlugin"
        }
    }
}
