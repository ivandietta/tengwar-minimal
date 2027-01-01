# 0002. Build logic and quality gates

Last changed: 2027-01-01

## Context

ADR-0001 splits the app into Gradle modules, and each one needs the same SDK levels, Java version, Kotlin and Lint settings; the ones with UI also need the same Compose setup. Copied from one build file to the next, these settings drift. The project also wants its rules checked by the build rather than remembered, and its pinned versions kept current without edits by hand.

## Decision

**Convention plugins.** The shared build configuration is written as Kotlin classes, which Android's guidance for large projects recommends over precompiled script plugins, in two builds that `settings.gradle.kts` includes from `pluginManagement`: `build-logic` holds the plugins that configure the modules, and `build-logic-settings` the settings plugin and the checks it applies. Gradle builds a settings plugin before it reads the settings, so `build-logic-settings` is a build of its own, as Gradle's guide to structuring builds recommends.

| Plugin | What it adds | Applied by |
|---|---|---|
| `tengwar.android.application` | The Android application plugin, the shared settings below, the permission checks and the license check | `:app` |
| `tengwar.android.library` | The Android library plugin, the same shared settings and the permission check of its test APK | `:core:*` and `:modules:*` |
| `tengwar.android.compose` | The Compose compiler plugin, the `compose` build feature, the Compose BOM, and the Compose test libraries; it applies `tengwar.android.robolectric` | Modules with Compose UI |
| `tengwar.android.robolectric` | Robolectric and AndroidX Test for the unit tests, with the module's Android resources included | Modules with Compose UI, through `tengwar.android.compose`, and modules whose unit tests run Android code, such as `:core:platform` |
| `tengwar.android.hilt` | The KSP and Hilt Gradle plugins, the Hilt library, and Hilt's annotation processor, which KSP runs | Modules that use Hilt |
| `tengwar.kotlin.format` | ktlint, with its version and Compose Rules from the version catalog | The root project, and every Android module through the two plugins above |
| `tengwar.settings` | `tengwar.module.boundaries` and `tengwar.kotlin.format.coverage` in every project | `settings.gradle.kts` |
| `tengwar.module.boundaries` | The module boundary check | Every project, through `tengwar.settings` |
| `tengwar.kotlin.format.coverage` | The check that ktlint covers every project with Kotlin | Every project, through `tengwar.settings` |

The settings that every Android module shares (SDK levels, Java version, test runner, Kotlin, Lint, and ktlint through `tengwar.kotlin.format`) are one function in `AndroidModule.kt` that both Android plugins call, so no module can skip them. A module's build file keeps only what is its own: its namespace, the app's ID, version and release build, and its dependencies. A new kind of module, such as a pure Kotlin `:core:model`, gets a plugin of its own that calls the same shared code; a library that only some modules use, such as Room, gets an opt-in plugin like `tengwar.android.hilt`.

`build-logic` compiles against the public APIs of the Android and Kotlin Gradle plugins only, as Android's guide to writing Gradle plugins asks, and against the ktlint and Licensee plugins that it configures. Every plugin that the convention plugins apply is declared once, with `apply false`, in the root `build.gradle.kts`, so all modules load the same copy, and every version comes from the version catalog.

`tengwar.settings` applies its checks through `gradle.lifecycle.beforeProject`, so every project, the root included, gets them before its build file runs, and no project configures another, as Gradle's guide to isolated projects recommends.

**Hilt.** `tengwar.android.hilt` runs Hilt's annotation processor with KSP, since AGP's built-in Kotlin does not support kapt. A spike in December 2026 ran Hilt 2.61 and KSP 2.3.16 on this build, with the configuration cache on and warnings as errors, and found one failure: Hilt 2.61 reads Kotlin metadata with `kotlin-metadata-jvm` 2.3.21, which cannot read Kotlin 2.5's (google/dagger#5415). As a Dagger maintainer suggests there, the plugin adds a constraint to the `ksp` configuration that raises the library to the catalog's Kotlin version, on the processor's classpath only, so the APK never holds it. Remove the constraint, and the `kotlin-metadata-jvm` alias in the version catalog, once Hilt asks for that version or a later one: `./gradlew :app:dependencyInsight --configuration kspDebugKotlinProcessorClasspath --dependency kotlin-metadata-jvm` then shows the version under `dagger-compiler` with no arrow (`->`) to a newer one.

**Robolectric.** Unit tests that run Android code, such as the Compose UI tests that the quality bar asks for (brief, section 8), run on Robolectric with the other unit tests, through `tengwar.android.robolectric`, with Android resources included, as Android's guide to Robolectric asks. Robolectric runs them at the app's target SDK only, its default, since each other level would double the run and download another Android jar of more than 100 MB. Code that only older versions of Android run still gets tests: each one sets `Build.VERSION.SDK_INT` to the older version, with Robolectric's `ReflectionHelpers`, and Robolectric puts the real one back when the test ends. They show which way the app's code goes, not how the older version behaves, so the minimum SDK is also checked on an emulator. Robolectric measures text for real only in its native graphics mode, so a test of whether text fits turns it on with `@GraphicsMode(NATIVE)`.

**Release build.** R8 optimizes the whole app in full mode, code and resources, as Android's guide to app optimization asks of a release build. AGP brings the default rules, and the app's own go in `app/src/main/keepRules`. The build does not use `packageScope`, which limits R8 to some packages: Android's guide calls it an experimental first step for apps that do not use R8 yet, and with AGP 9.5.3 it built an app that crashed when it opened.

**Formatting.** ktlint formats and checks the Kotlin code and build scripts of every project, through the ktlint Gradle plugin (`org.jlleitschuh.gradle.ktlint`). A spike in December 2026 compared it with Spotless, Kotlinter and the usefulness ktlint plugin: Spotless supported only ktlint 1.x, and of the others only the ktlint Gradle plugin also checked the build scripts without extra tasks.

- The rules are in the root `.editorconfig`, which Android Studio reads too: the `android_studio` code style, which follows Android's Kotlin style guide; trailing commas, which the Kotlin coding conventions encourage; and composables exempt from the function naming rule, since they are PascalCase nouns. Compose Rules adds the Compose API guidelines, such as the order of a composable's parameters.
- The versions of ktlint and Compose Rules come from the version catalog, so Dependabot updates them.
- `tengwar.kotlin.format` lives in `build-logic`, since a settings plugin cannot see the Kotlin and Android Gradle plugins that the ktlint plugin needs. So that no project is left out, `checkKotlinFormatCoverage` fails for a project that has a Kotlin build script, or applies a plugin that compiles Kotlin, without applying `tengwar.kotlin.format`.
- `build-logic` and `build-logic-settings` format and check their own code with the same ktlint version.

**Licenses.** The brief allows open-source dependencies only (section 5), and the build checks it with the Licensee Gradle plugin (`app.cash.licensee`). Only `tengwar.android.application` applies it: it reads the POM of every library that the app packages, its modules' and debug-only ones included, and leaves out test classpaths and the build's own tools, which never reach users. `licensee`, which `check` runs, fails when one of those libraries declares no license, or one outside the license allowlist: Apache-2.0, MIT, BSD-2-Clause and BSD-3-Clause, permissive licenses that GPL-3.0 code can include. A spike in December 2026 chose it over AboutLibraries, which checks inside the build of the APK and, without network access, needs each license text supplied by hand; Gradle License Report, which does not support the configuration cache; and the gradle-license-plugin, which only writes reports.

- The license allowlist is in `LicenseCheck.kt`, in Licensee's DSL, with SPDX identifiers that Licensee validates. A license, or an exception for one library (`allowDependency` or `allowUrl`), is added only after the maintainer reviews it, with the reason next to it.
- The licenses screen will read Licensee's `artifacts.json`, which Licensee can bundle as an asset (`bundleAndroidAsset`).

**SDK levels.** Minimum 29 (Android 10): `RoleManager`, which the app uses to become the default home app, was added in API 29. Target 37 (Android 17), the latest stable release. Compile against 37.1, the minor release that current Compose libraries require. A library has no target SDK of its own, since it runs with the app's; its instrumented tests and Lint use 37.

**Java 11.** Java and Kotlin compile for Java 11. AGP's built-in Kotlin takes Kotlin's JVM target from `compileOptions`, so one value sets both.

**Warnings fail the build.** Kotlin compiler warnings are errors in every module and source set, tests and build logic included, and the compiler's extra checks are on (`extraWarnings`), such as an unused variable or a `var` that could be a `val`. Android Lint warnings are errors too, except the checks that only report a newer version (`AndroidGradlePluginVersion`, `GradleDependency` and `NewerVersionAvailable`), since Dependabot proposes those updates. detekt is not used: its stable line lags behind current Kotlin, so revisit it when detekt 2.0 is stable.

**Dependency updates.** Dependabot opens one pull request a month per ecosystem: the GitHub Actions pinned in the workflows, and the Gradle version catalog and wrapper. Its titles start with `ci(deps)` or `build(deps)`, so they pass the "PR title" check. The configuration is in `.github/dependabot.yml`.

**Quality gates.** CI runs these checks on every pull request and on `main`, and the ruleset on `main` requires them to pass:

- the debug and release builds, which fail on any Kotlin warning; only the release one goes through R8;
- the unit tests;
- Android Lint;
- `ktlintCheck` in every project, and `checkKotlinFormatCoverage`;
- `checkPermissions`, which reads the merged manifest of every APK the build makes: each variant of the app, and the test APK of every module. `INTERNET` (brief, principle 1) and `QUERY_ALL_PACKAGES` (brief, section 5) always fail it. In the app's variants, so does any other permission that `app/allowed-permissions.txt` does not list under a comment that says who needs it; a test APK never reaches users, so its other permissions pass. An entry can use `${applicationId}`, for a permission that a library names after the app, such as the one androidx.core adds;
- `licensee`;
- `checkModuleBoundaries`, which fails when a project declares a dependency, in any configuration, that crosses a boundary of ADR-0001. It reads the dependencies once the build files and plugins have run, so it also sees the ones added lazily: through a provider, with `addLater` or in a JVM test suite;
- the tests of `build-logic` and `build-logic-settings`: unit tests for the rules of each check, and functional tests that run the plugins in sample builds with Gradle TestKit, with the configuration cache on and deprecation warnings as failures. The sample Android builds need the Android SDK. `validatePlugins` checks every task class as strictly as a cacheable one.

## Consequences

- A new module applies one or two plugins and gets the same settings as the rest, and raising an SDK level or the Java version is one edit in `build-logic`. A module's build file no longer shows those settings: to see them, read `build-logic`.
- A new kind of module, such as a pure Kotlin `:core:model`, applies `tengwar.kotlin.format` from its own convention plugin, or `checkKotlinFormatCoverage` fails.
- A warning, a new ktlint or Compose Rules rule, or a deprecation that arrives with a dependency update fails CI in the pull request that brings it, a Dependabot one included, until it is fixed in that same pull request.
- CI builds the release app but does not open it, so code that R8 breaks shows only in the manual tests, which run on the release build before each release (`docs/manual-tests.md`).
- Dependabot does not raise SDK levels. Following a new Android release is a change by hand in `build-logic`.
- A dependency update that adds a permission fails CI until `app/allowed-permissions.txt` lists it, with the reason, or the app's manifest removes it with `tools:node="remove"`. Either way, the permission shows in the pull request's diff.
- A dependency update that brings in a library that declares no license, or one outside the license allowlist, fails CI until the maintainer reviews it and the allowlist covers it, or the library is replaced.
- Licensee checks Maven libraries only. A font or an icon set bundled as files, such as Inter, is not one, so its license is reviewed when it is added.
- A project dependency that a `withDependencies` or `defaultDependencies` action adds escapes `checkModuleBoundaries`, since Gradle runs those actions only when a classpath resolves. Review looks for one instead (`REVIEW.md`).
- The build logic tests add a few minutes to CI, and their first run downloads ktlint and Compose Rules.
- Every CI run downloads Robolectric's Android jar, about 250 MB, since CI's Gradle cache does not hold it. If that slows CI down, or Maven Central starts to limit the downloads, cache it.
- While the `kotlin-metadata-jvm` constraint stays, a Kotlin update raises that library with it, so Hilt's processor keeps reading the new metadata.
- Every build runs the code in `build-logic` and `build-logic-settings`, and CI also runs the ktlint Gradle plugin from the Gradle Plugin Portal, which `build-logic` reads only for the `org.jlleitschuh.gradle` group, and ktlint, Compose Rules and Licensee from Maven Central. Their versions are pinned in the version catalog, so a change to the build logic, or a Dependabot update of any of them, is new code in the required check and gets the same review as app code (brief, section 9).
