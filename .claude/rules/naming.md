# Naming

Every name in the repository is in English: files, folders, Gradle projects, packages, identifiers and resources. Each kind of name has one format:

| Kind | Format | Example |
|---|---|---|
| Folder, Gradle project and included build | kebab-case | `tengwar-minimal` (the root project), `build-logic`, `:core:design-system` |
| Doc, workflow and any other file without a format of its own | kebab-case | `manual-tests.md`, `pr-title.yml` |
| ADR | four-digit number, then kebab-case | `0001-core-and-modules.md` |
| Source set | camelCase | `main`, `functionalTest` |
| Kotlin source folder | `src/<source set>/kotlin` in every module, never `java` | `app/src/main/kotlin` |
| Kotlin package, and the folders that hold it | lowercase words run together | `io.github.ivandietta.tengwarminimal.core.designsystem` |
| Kotlin file | the class it holds, or PascalCase words that say what it holds | `MainActivity.kt`, `Color.kt` |
| Class, interface, object, enum class and type alias | PascalCase | `ModuleBoundariesCheck` |
| Function, property, parameter and local variable | camelCase | `configureAndroidModule` |
| Composable that emits UI (returns `Unit`) | PascalCase noun; a composable that returns a value is camelCase | `HomeScreen` |
| Test function | camelCase parts joined by underscores | `streak_missedDay_resetsToZero` |
| Android resource file and resource name | snake_case | `ic_launcher_round.xml`, `app_name` |
| Style and theme | PascalCase parts joined by dots | `Theme.TengwarMinimal` |
| Version catalog alias: library, bundle and plugin | kebab-case | `androidx-compose-bom` |
| Version catalog version | camelCase | `composeBom` |
| Convention plugin | `tengwar.` and lowercase words joined by dots; the class ends in `ConventionPlugin` | `tengwar.android.library` |
| Gradle task | camelCase, starting with a verb | `checkModuleBoundaries` |

- **Constants.** A constant is a `const val`, or a top-level or object `val` with no custom getter that holds deeply immutable data. A `const val` is always UPPER_SNAKE_CASE, as the Kotlin coding conventions and the Android Kotlin style guide ask, and ktlint checks it: `SdkLevels.MIN`, `ALLOWLIST_FILE_NAME`. In a file that imports Compose (`androidx.compose`), the other constants and enum entries are PascalCase, as the Compose API guidelines allow for apps: `Purple80`, `Typography`. In any other file they are UPPER_SNAKE_CASE too.
- **Acronyms are words:** `UiState`, `appId`, `HttpClient`, never `UIState` or `appID`.
- **Backing properties.** A private property behind a public one takes its name with a leading underscore: `_uiState` behind `uiState`.
- **Fixed names stay.** A name that a tool, the platform or a convention sets keeps its form: `README.md`, `.editorconfig`, `CHANGELOG.md`, `CONTRIBUTING.md`, `LICENSE`, `CLAUDE.md`, `REVIEW.md`, `SKILL.md`, `pull_request_template.md`, `AndroidManifest.xml`, `build.gradle.kts`, `libs.versions.toml`, `gradlew`, and the other folders that Gradle and Android expect, such as `src/main/res`, `src/main/keepRules` or `mipmap-hdpi`.
- **Branches and pull request titles** follow `CONTRIBUTING.md`.
- **A kind not listed here** takes the format its official guide gives, and gets a row in this table in the same change. The guides: the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html), the [Android Kotlin style guide](https://developer.android.com/kotlin/style-guide), the [Compose API guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-api-guidelines.md) and [Gradle's multi-project builds](https://docs.gradle.org/current/userguide/multi_project_builds.html).
