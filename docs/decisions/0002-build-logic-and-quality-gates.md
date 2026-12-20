# 0002. Build logic and quality gates

Last changed: 2026-12-20

## Context

ADR-0001 splits the app into Gradle modules: `:app`, the `:core:*` libraries and one `:modules:*` library per module. Each one needs the same SDK levels, Java version, Kotlin and Lint settings, and the ones with UI need the same Compose setup. Copied from one build file to the next, these settings drift: a module ends up with another minimum SDK, or lets a warning through. The project also wants its rules checked by the build rather than remembered (brief, section 9), and its pinned versions kept current without edits by hand.

## Decision

**Convention plugins.** The shared build configuration lives in two builds that `settings.gradle.kts` includes from `pluginManagement`: the `convention` project of `build-logic` holds the plugins that configure the modules, and the `convention` project of `build-logic-settings` holds the settings plugin and the plugin it applies to every project. They are written as Kotlin classes: Android's guidance for large projects recommends these typed binary plugins over precompiled script plugins.

| Plugin | What it adds | Applied by |
|---|---|---|
| `tengwar.android.application` | The Android application plugin, the shared settings below, the permission checks and the license check | `:app` |
| `tengwar.android.library` | The Android library plugin, the same shared settings and the permission check of its test APK | `:core:*` and `:modules:*` |
| `tengwar.android.compose` | The Compose compiler plugin, the `compose` build feature and the Compose BOM | Modules with Compose UI |
| `tengwar.kotlin.format` | ktlint, with its version and Compose Rules from the version catalog | The root project, and every Android module through the two plugins above |
| `tengwar.settings` | `tengwar.module.boundaries` and `tengwar.kotlin.format.coverage` in every project | `settings.gradle.kts` |
| `tengwar.module.boundaries` | The module boundary check | Every project, through `tengwar.settings` |
| `tengwar.kotlin.format.coverage` | The check that ktlint covers every project with Kotlin | Every project, through `tengwar.settings` |

The settings that every Android module shares (SDK levels, Java version, test runner, Kotlin, Lint, and ktlint through `tengwar.kotlin.format`) are one function in `AndroidModule.kt`, which the application and library plugins both call. They are not a plugin of their own, so no module can skip them. A module's build file keeps only what is its own: its namespace, the app's ID, version and release optimization, and its dependencies. A new kind of module, such as a pure Kotlin `:core:model`, gets a plugin of its own that calls the same shared code; a library that only some modules use, such as Hilt or Room, gets an opt-in plugin like `tengwar.android.compose`.

`build-logic` compiles only against the public APIs of the Android Gradle plugin (`gradle-api`) and the Kotlin Gradle plugin (`kotlin-gradle-plugin-api`), as Android's guide to writing Gradle plugins asks, and against the ktlint and Licensee Gradle plugins (`compileOnly`), whose extensions `tengwar.kotlin.format` and the license check configure. The plugins themselves are declared once, with `apply false`, in the root `build.gradle.kts`, so every module loads the same copy. All their versions come from the version catalog.

**Settings plugin.** `tengwar.settings` applies `tengwar.module.boundaries` and `tengwar.kotlin.format.coverage` through `gradle.lifecycle.beforeProject`, so every project, the root included, gets both checks before its build file runs, and no project configures another, as Gradle's guide to isolated projects recommends. Gradle builds a settings plugin before it reads the settings, so `build-logic-settings` is a small build of its own, as Gradle's guide to structuring builds recommends. It repeats the compiler options, the functional test setup and the plugin validation of `build-logic`.

**Formatting.** ktlint formats and checks the Kotlin code and the Kotlin build scripts of every project, so style never comes up in review. The ktlint Gradle plugin (`org.jlleitschuh.gradle.ktlint`) runs it: a spike in December 2026 compared it with Spotless, Kotlinter and the usefulness ktlint plugin on this build. All but Spotless ran ktlint 2.0 and Compose Rules 0.7 with AGP 9's built-in Kotlin, the configuration cache and isolated projects. Spotless supported only ktlint 1.x, and the ktlint Gradle plugin was the only one that also checked the build scripts without extra tasks.

- The rules live in the root `.editorconfig`, which Android Studio reads too: the `android_studio` code style, which follows Android's Kotlin style guide and the layout of Android Studio's formatter; trailing commas, which the Kotlin coding conventions encourage; and composables exempt from the function naming rule, since they are PascalCase nouns. The Compose Rules ruleset adds the Compose API guidelines, such as the order of a composable's parameters.
- The versions of ktlint and Compose Rules come from the version catalog, so Dependabot updates them. The plugin's own default is older, so `tengwar.kotlin.format` always sets it.
- `tengwar.kotlin.format` lives in `build-logic`, not in `tengwar.settings`: a settings plugin is loaded where it cannot see the Kotlin and Android Gradle plugins, which the ktlint Gradle plugin needs. The Android convention plugins apply it, and so does the root project, for its own build scripts. So that no project is left out, `checkKotlinFormatCoverage`, which `tengwar.settings` adds to every project, fails for a project that has a Kotlin build script or applies a plugin that compiles Kotlin without applying `tengwar.kotlin.format`.
- `build-logic` and `build-logic-settings` apply the ktlint Gradle plugin to their own code, with the same ktlint version.
- `ktlintFormat` fixes what it can. Some findings, such as a line that is too long or a composable's parameter order, are fixed by hand.

**Licenses.** The brief allows open-source dependencies only (section 5), and the build checks it. `tengwar.android.application` applies the Licensee Gradle plugin (`app.cash.licensee`), which reads the POM of every library that the app packages: the runtime classpath of each variant of the app, its modules' libraries included. `licensee`, which `check` runs, fails when a library that the app packages declares no license, or one outside the license allowlist: Apache-2.0, MIT, BSD-2-Clause and BSD-3-Clause, permissive licenses that GPL-3.0 code can include. A spike in December 2026 tried it on this build against AboutLibraries, Gradle License Report and the gradle-license-plugin. Licensee and AboutLibraries both ran with AGP 9, the configuration cache and isolated projects, but AboutLibraries checks inside the build of the APK and, without network access, needs each license text supplied by hand. Gradle License Report does not support the configuration cache, and the gradle-license-plugin only writes reports.

- The license allowlist is in `LicenseCheck.kt` in `build-logic`, in Licensee's own DSL, with SPDX identifiers that Licensee validates. A license, or an exception for one library (`allowDependency` or `allowUrl`, with its `because`), is added only after the maintainer reviews it, with the reason next to it.
- Only the app applies it. Licensee walks the whole dependency graph, so the app's check covers every module. It checks what the app packages, debug-only libraries included, and leaves out test classpaths and the build's own tools, which never reach users.
- A license on the license allowlist that no library uses is not reported: the list is the policy, not a record of what the app uses today.
- Licensee writes `artifacts.json` and `validation.txt` for each variant to `app/build/reports/licensee/android<Variant>`, such as `androidDebug`. The licenses screen will read `artifacts.json`, which Licensee can bundle as an asset (`bundleAndroidAsset`); the slice that builds that screen turns it on.

**SDK levels.** Minimum 29 (Android 10): `RoleManager`, which the app uses to become the default home app, was added in API 29. Target 37 (Android 17), the latest stable release. Compile against 37.1, the minor release that current Compose libraries require. A library has no target SDK of its own, since it runs with the app's; its instrumented tests and Lint use 37.

**Java 11.** Java and Kotlin compile for Java 11. AGP's built-in Kotlin takes Kotlin's JVM target from `compileOptions`, so one value sets both.

**Warnings fail the build.** Kotlin compiler warnings are errors in every module and source set, tests included, and in `build-logic` and `build-logic-settings` themselves. The compiler's extra checks are on (`extraWarnings`), so the warnings that K2 leaves out by default, such as an unused variable or a `var` that could be a `val`, fail the build as well. Android Lint treats warnings as errors too, except the checks that only report a newer version of a dependency, of Gradle or of AGP (`AndroidGradlePluginVersion`, `GradleDependency` and `NewerVersionAvailable`): Dependabot proposes those updates.

**Dependency updates.** Dependabot opens one pull request a month per ecosystem: the GitHub Actions pinned in the workflows, and the Gradle version catalog and wrapper. Its titles start with `ci(deps)` or `build(deps)`, so they pass the "PR title" check. The configuration is in `.github/dependabot.yml`.

**Quality gates.** CI runs these checks on every pull request and on `main`, and the ruleset on `main` requires them to pass (brief, section 8):

- the build, which fails on any Kotlin warning;
- the unit tests;
- Android Lint;
- `ktlintCheck` in every project, and `checkKotlinFormatCoverage`, which fails for a project with Kotlin that ktlint does not check;
- `checkPermissions`, which reads the merged manifest of every APK the build makes: each variant of the app, and the test APK of every module. `INTERNET` (brief, principle 1) and `QUERY_ALL_PACKAGES` (brief, section 5) always fail it. In the app's variants, so does any other permission that `app/allowed-permissions.txt` does not list under a comment that says who needs it; a test APK never reaches users, so its other permissions pass. An entry can use `${applicationId}`, for a permission that a library names after the app, such as the one androidx.core adds;
- `licensee`, which fails when a library that the app packages declares no license, or one outside the license allowlist in `LicenseCheck.kt`;
- `checkModuleBoundaries`, which fails when a project declares a dependency, in any configuration, that crosses a boundary of ADR-0001. It reads the dependencies once the build files and plugins have run, so it also sees the ones added lazily: through a provider, with `addLater` or in a JVM test suite;
- the tests of `build-logic` and `build-logic-settings`: unit tests for the rules of each check, and functional tests that run the plugins in sample builds with Gradle TestKit, with the configuration cache on and deprecation warnings as failures. TestKit injects the Android Gradle plugin from the version catalog, so the sample Android builds download nothing, but they need the Android SDK. `validatePlugins` checks every task class as strictly as a cacheable one.

## Consequences

- A new module applies one or two plugins and gets the same settings as the rest. Raising an SDK level or the Java version is one edit in `build-logic`.
- A module's build file no longer shows those settings: to see them, read `build-logic`.
- Every build runs the code in `build-logic` and `build-logic-settings`, so a change to them gets the same review as app code (brief, section 9).
- Each plugin that a convention plugin applies must also be declared in the root `build.gradle.kts`; a missing one fails the build with "Plugin with id … not found".
- A warning blocks the pull request that introduces it. That includes a deprecation that arrives with a dependency update: the Dependabot pull request fails until the deprecated call is replaced in that same pull request.
- Dependabot does not raise SDK levels. Following a new Android release is a change by hand in `build-logic`.
- A dependency update that adds a permission fails CI until `app/allowed-permissions.txt` lists it, with the reason, or the app's manifest removes it with `tools:node="remove"`. Either way, the permission shows in the pull request's diff.
- The check of the test APKs reads their merged manifest through the Android Gradle plugin's public variant API (`deviceTests`). Its reference says that test components have no merged manifest artifact, yet version 9.5.3 provides one: if an update drops it, the functional tests fail in that update's pull request.
- A dependency update that brings in a library that declares no license, or one outside the license allowlist, fails CI until the maintainer reviews it and the allowlist covers it, or the library is replaced.
- Licensee checks Maven libraries only. A font or an icon set bundled as files, such as Inter, is not one, so its license is reviewed when it is added (brief, section 12).
- Licensee's latest release, 1.14.1 from October 2025, declares Gradle 8.12 as its minimum. It passes on this build's Gradle 9 and AGP 9, and its next release will require Gradle 9. If a Gradle or AGP update breaks it, the functional tests of the license check fail in that update's pull request.
- A project dependency that a `withDependencies` or `defaultDependencies` action adds escapes `checkModuleBoundaries`, since Gradle runs those actions only when a classpath resolves. Review looks for one instead (`REVIEW.md`).
- `build-logic` and `build-logic-settings` repeat part of their build files, so a change to the compiler options, the functional test setup or the plugin validation is made in both.
- `tengwar.settings` relies on `gradle.lifecycle.beforeProject`, which is incubating in Gradle 9, so a Gradle update can change it.
- The build logic tests add a few minutes to CI, most of them for the first sample Android build.
- A ktlint or Compose Rules update can bring new rules. Its Dependabot pull request fails until the code is formatted again in that same pull request.
- A new kind of module, such as a pure Kotlin `:core:model`, applies `tengwar.kotlin.format` from its own convention plugin. If it does not, `checkKotlinFormatCoverage` fails.
- The functional tests of `tengwar.kotlin.format` download ktlint and Compose Rules from Maven Central the first time they run.
- CI runs code from two more sources: the ktlint Gradle plugin from the Gradle Plugin Portal, which `build-logic` reads only for the `org.jlleitschuh.gradle` group, and ktlint, Compose Rules and Licensee from Maven Central. Their versions are pinned in the version catalog, so a Dependabot update of any of them is new code in the required check and gets the review of a change to `build-logic` (brief, section 9).
