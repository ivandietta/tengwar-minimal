# 0001. Core and modules

Last changed: 2026-12-18

## Context

Tengwar Minimal ships three features in v1 (screen time, habits and a pause before opening apps) and plans more after it: gym, next event, steps, wind down and strong blocking. Each feature brings its own data and screens, and sometimes a permission. If every feature were wired by hand into Home, Settings and onboarding, each new one would change the core. The launcher also has to stay up: when Home crashes, the user is left without a home screen.

## Decision

**A core plus modules.** The core is Home, All apps, Settings, onboarding and the module registry, and it is always on. Everything else is a module that the user turns on. In v1 the modules are Screen time, Habits and Pause. All modules live in this repository and ship in the same APK; there is no public module API.

**Gradle modules.**

| Module | Contents |
|---|---|
| `:app` | The core screens and the composition root |
| `:core:design-system` | Tokens, type and shared components |
| `:core:model` | Types shared across modules |
| `:core:platform` | Wrappers for `LauncherApps`, the clock and the time zone |
| `:core:modules-api` | The extension points |
| `:modules:<name>` | One per module, including the platform wrappers only that module uses |
| `build-logic` | Convention plugins shared by every Gradle module |
| `build-logic-settings` | The settings plugin, which applies the module boundary check to every Gradle module |

A module depends only on `:core:*`: never on another module, and never on `:app`. A `:core:*` library depends only on other `:core:*` libraries.

**Extension points.** `:core:modules-api` defines one small interface per capability: the module's description and the access it needs, a Home card source, screens, a Settings section, a launch interceptor, a habit signal source, and hooks for when the module is turned on or off. A module implements only the ones it needs and binds them into Hilt sets with `@IntoSet`; the core injects the sets. The exact interfaces are designed in M1.

**Home cards are data.** A module emits a card model (a stat with optional bars, a row of habits, a line of text) and the core draws it with the design system. If a module's card flow fails, the core shows that card's empty state and Home keeps working. Full screens are the module's own composables.

**Data.** Each module owns one Room database and one DataStore. Modules share data only through extension points; no query crosses modules.

**Habits as a hub.** Any module can publish daily signals, such as "screen time under 2 h", and the Habits module turns them into automatic habits. A signal evaluates a day as met, not met, pending (the day is not over) or unknown (the access it needs is missing).

**Turning a module off** hides it and stops its background work. Its data stays until the user deletes it.

## Consequences

- A new module is a new Gradle module plus its bindings; the core does not change.
- The build enforces the boundaries, at the cost of more build configuration from M0 on. Separate Gradle modules hold each one's code to the dependencies it declares, and `checkModuleBoundaries` fails when a declaration, in any configuration, tests included, crosses a boundary (ADR-0002).
- The contract is internal, so it can change between versions without breaking anyone. A companion app would need a bridge of its own.
- Each module's database has its own migrations, tests, export and backup rule.
- M1 grows: the module registry, the Modules group in Settings and the onboarding step that chooses modules.
