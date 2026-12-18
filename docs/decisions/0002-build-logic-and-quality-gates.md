# 0002. Build logic and quality gates

Last changed: 2026-12-18

## Context

ADR-0001 splits the app into Gradle modules: `:app`, the `:core:*` libraries and one `:modules:*` library per module. Each one needs the same SDK levels, Java version, Kotlin and Lint settings, and the ones with UI need the same Compose setup. Copied from one build file to the next, these settings drift: a module ends up with another minimum SDK, or lets a warning through. The project also wants its rules checked by the build rather than remembered (brief, section 9), and its pinned versions kept current without edits by hand.

## Decision

**Convention plugins.** The shared build configuration lives in `build-logic`, a build that `settings.gradle.kts` includes from `pluginManagement`. Its `convention` project holds the convention plugins, written as Kotlin classes: Android's guidance for large projects recommends these typed binary plugins over precompiled script plugins.

| Plugin | What it adds | Applied by |
|---|---|---|
| `tengwar.android.application` | The Android application plugin and the shared settings below | `:app` |
| `tengwar.android.library` | The Android library plugin and the same shared settings | `:core:*` and `:modules:*` |
| `tengwar.android.compose` | The Compose compiler plugin, the `compose` build feature and the Compose BOM | Modules with Compose UI |

The settings that every Android module shares (SDK levels, Java version, test runner, Kotlin and Lint) are one function in `AndroidModule.kt`, which the application and library plugins both call. They are not a plugin of their own, so no module can skip them. A module's build file keeps only what is its own: its namespace, the app's ID, version and release optimization, and its dependencies. A new kind of module, such as a pure Kotlin `:core:model`, gets a plugin of its own that calls the same shared code; a library that only some modules use, such as Hilt or Room, gets an opt-in plugin like `tengwar.android.compose`.

`build-logic` compiles only against the public APIs of the Android Gradle plugin (`gradle-api`) and the Kotlin Gradle plugin (`kotlin-gradle-plugin-api`), as Android's guide to writing Gradle plugins asks. The plugins themselves are declared once, with `apply false`, in the root `build.gradle.kts`, so every module loads the same copy. All their versions come from the version catalog.

**SDK levels.** Minimum 29 (Android 10): `RoleManager`, which the app uses to become the default home app, was added in API 29. Target 37 (Android 17), the latest stable release. Compile against 37.1, the minor release that current Compose libraries require. A library has no target SDK of its own, since it runs with the app's; its instrumented tests and Lint use 37.

**Java 11.** Java and Kotlin compile for Java 11. AGP's built-in Kotlin takes Kotlin's JVM target from `compileOptions`, so one value sets both.

**Warnings fail the build.** Kotlin compiler warnings are errors in every module and source set, tests included, and in `build-logic` itself. The compiler's extra checks are on (`extraWarnings`), so the warnings that K2 leaves out by default, such as an unused variable or a `var` that could be a `val`, fail the build as well. Android Lint treats warnings as errors too, except the checks that only report a newer version of a dependency, of Gradle or of AGP (`AndroidGradlePluginVersion`, `GradleDependency` and `NewerVersionAvailable`): Dependabot proposes those updates.

**Dependency updates.** Dependabot opens one pull request a month per ecosystem: the GitHub Actions pinned in the workflows, and the Gradle version catalog and wrapper. Its titles start with `ci(deps)` or `build(deps)`, so they pass the "PR title" check. The configuration is in `.github/dependabot.yml`.

**Quality gates.** CI runs these checks on every pull request and on `main`, and the ruleset on `main` requires them to pass (brief, section 8): the build, which fails on any Kotlin warning; the unit tests; Android Lint; and `checkNoInternetPermission`, which fails when the merged manifest of any variant requests `android.permission.INTERNET` (brief, principle 1).

## Consequences

- A new module applies one or two plugins and gets the same settings as the rest. Raising an SDK level or the Java version is one edit in `build-logic`.
- A module's build file no longer shows those settings: to see them, read `build-logic`.
- Every build runs the code in `build-logic`, so a change to it gets the same review as app code (brief, section 9).
- Each plugin that a convention plugin applies must also be declared in the root `build.gradle.kts`; a missing one fails the build with "Plugin with id … not found".
- A warning blocks the pull request that introduces it. That includes a deprecation that arrives with a dependency update: the Dependabot pull request fails until the deprecated call is replaced in that same pull request.
- Dependabot does not raise SDK levels. Following a new Android release is a change by hand in `build-logic`.
