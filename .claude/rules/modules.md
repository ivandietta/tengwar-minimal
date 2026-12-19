---
paths:
  - "settings.gradle.kts"
  - "**/build.gradle.kts"
  - "gradle/libs.versions.toml"
  - "build-logic/**"
  - "build-logic-settings/**"
  - "core/**"
  - "modules/**"
---

# Gradle modules and the build

The architecture is in ADR-0001 (`docs/decisions/0001-core-and-modules.md`). The parts that are easy to break:

- **Boundaries.** A `:modules:*` project depends only on `:core:*` projects: never on another module, and never on `:app`. A `:core:*` project depends only on other `:core:*` projects. `checkModuleBoundaries` fails on any other project dependency, in any configuration, tests included, even one added lazily, but not on one that a `withDependencies` or `defaultDependencies` action adds when a classpath resolves.
- **Extension points.** A module plugs into the core by implementing interfaces from `:core:modules-api` and binding them into Hilt sets with `@IntoSet`. Core code never refers to a specific module; `:app`, the composition root, only lists the modules as dependencies.
- **Data.** Each module owns one Room database and one DataStore. No query crosses modules.
- **Home cards are data.** A module emits card models and the core draws them, so a failing card shows its empty state instead of taking Home down.
- **New dependencies.** Once the maintainer approves one, look up its current stable version instead of recalling it, and declare it in `gradle/libs.versions.toml`.
- **Shared build configuration** belongs in the convention plugins in `build-logic`, not copied between build files. What every project needs, such as the boundary check, comes from the settings plugin in `build-logic-settings`.
