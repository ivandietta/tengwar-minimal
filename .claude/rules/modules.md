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

- **Boundaries.** A `:modules:*` project depends only on `:core:*` projects, and a `:core:*` project only on other `:core:*` projects. `checkModuleBoundaries` catches any other project dependency except one that a `withDependencies` or `defaultDependencies` action adds.
- **Extension points.** A module plugs into the core by implementing interfaces from `:core:modules-api` and binding them into Hilt sets with `@IntoSet`. Core code never refers to a specific module; `:app`, the composition root, only lists the modules as dependencies.
- **Data.** Each module owns one Room database and one DataStore. No query crosses modules.
- **Home cards are data.** A module emits card models and the core draws them, so a failing card shows its empty state instead of taking Home down.
- **New dependencies.** Once the maintainer approves one, look up its current stable version instead of recalling it, and declare it in `gradle/libs.versions.toml`.
- **Shared build configuration** belongs in the convention plugins in `build-logic`, not copied between build files, and what every project needs comes from the settings plugin in `build-logic-settings` (ADR-0002). A plugin that a convention plugin applies is also declared, with `apply false`, in the root `build.gradle.kts`.
