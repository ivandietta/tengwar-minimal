# CLAUDE.md

Tengwar Minimal: a minimalist Android launcher made of a small core plus modules the user turns on (screen time, habits, a pause before opening apps). Solo, open-source project.

Where things are:
- `docs/PROJECT_BRIEF.md`: scope, principles, technical decisions, platform notes, roadmap (the current milestone is in section 7), quality bar (section 8) and open questions (section 12). Read it before planning milestone work.
- `docs/design/README.md`: tokens, components, screens and copy. Read it before building UI.
- `docs/decisions/`: architecture decision records.

## Commands

- Build: `./gradlew assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest`
- One test class: `./gradlew testDebugUnitTest --tests "*.ClassNameTest"`
- Lint: `./gradlew lintDebug`
- No-network check on every variant's merged manifest: `./gradlew checkNoInternetPermission`
- Install on the connected device or emulator: `./gradlew installDebug`
- Instrumented tests (need a device or emulator): `./gradlew connectedDebugAndroidTest`
- In Windows PowerShell or cmd, use `.\gradlew.bat` in place of `./gradlew`.

Before saying a task is done, run build, unit tests, lint and the no-network check, and show the output.

## Rules

- **Original code only.** Do not copy or adapt code from other launchers or habit trackers (Olauncher and similar), whatever their license. Work from the official Android and Kotlin documentation.
- **No network.** Never add `android.permission.INTERNET` or any SDK that needs it: no analytics, crash reporting, ads or Google Play services.
- **Access.** Only a module requests a permission or special access, and only when the user turns it on. Never add `QUERY_ALL_PACKAGES`. Usage access, for Screen time, is the only special access so far; any other (Accessibility, overlay, notification access) needs an ADR first. If a task seems to need one, stop and raise it.
- **Module boundaries.** A module depends only on `:core:*`, never on another module. Modules reach each other through `:core:modules-api`.
- **Dependencies.** Ask before adding one, including fonts and icon sets. Open-source licenses only. Look up the current stable version instead of recalling it, and declare it in `gradle/libs.versions.toml`.
- **Strings.** User-facing text goes in `strings.xml`, in English. No hardcoded strings in composables.
- **Time.** Logic takes an injected clock and works with local calendar dates. Never read the system time inside logic.
- **Secrets and releases.** Never commit keystores, `local.properties` or credentials. Do not tag or publish releases; the maintainer does that.
- **License.** See `LICENSE`. Do not add license headers to source files unless asked.

## Workflow

- For anything beyond a small fix, propose a plan and wait for approval before editing. Put open decisions to the maintainer as multiple-choice questions, with the recommended option first.
- Every pull request meets the quality bar in section 8 of the brief. When a change needs a manual check on a device, say so.
- Documents state only current decisions. When a decision changes, edit the document or ADR that owns it and delete what it replaces. A change to section 5 of the brief also updates its ADR, or writes one if there is none yet.
- User-visible changes get a line in `CHANGELOG.md`.
- Commits follow Conventional Commits.

## Communication

- The maintainer may write in Spanish. Reply in the language they use. Everything written to the repository is in English: code, comments, commits, docs and UI strings.
- End each task with a short account of what changed and why, and point out the parts worth reading closely.
