# CLAUDE.md

Tengwar Minimal: a minimalist Android launcher made of a small core plus modules the user turns on (screen time, habits, a pause before opening apps). Solo, open-source project.

Where things are:
- `docs/project-brief.md`: scope, principles, technical decisions, platform notes, roadmap (the current milestone is in section 7), quality bar (section 8), how we work with Claude Code (section 9) and open questions (section 12). Read it before planning milestone work.
- `docs/design/README.md`: tokens, components, screens and copy. Read it before building UI.
- `docs/decisions/`: architecture decision records.
- `.claude/rules/`: the naming rule, loaded in every session, and rules for Kotlin code, Gradle modules, docs and GitHub configuration, each loaded when you work on the files it covers.
- `REVIEW.md`: what code review treats as important in this project.

## Commands

- Build: `./gradlew assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest`
- One test class: `./gradlew testDebugUnitTest --tests "*.ClassNameTest"`
- Lint: `./gradlew lintDebug`
- Format Kotlin code and build scripts with ktlint, in the main build and both build logic builds: `./gradlew ktlintFormat :build-logic:convention:ktlintFormat :build-logic-settings:convention:ktlintFormat`
- Formatting check, and the check that ktlint covers every project with Kotlin (ADR-0002): `./gradlew ktlintCheck checkKotlinFormatCoverage`
- Permission check on the merged manifest of every APK, the app's variants against `app/allowed-permissions.txt` and the test APKs for `INTERNET` and `QUERY_ALL_PACKAGES`: `./gradlew checkPermissions`
- License check on every library that the app packages, against the license allowlist in build-logic's `LicenseCheck.kt` (ADR-0002): `./gradlew licensee`
- Module boundary check on every project's dependencies (ADR-0001): `./gradlew checkModuleBoundaries`
- Build logic tests, unit and functional (the functional ones build sample projects with the Android SDK): `./gradlew :build-logic:convention:check :build-logic-settings:convention:check`
- Install on the connected device or emulator: `./gradlew installDebug`
- Instrumented tests (need a device or emulator): `./gradlew connectedDebugAndroidTest`
- In Windows PowerShell or cmd, use `.\gradlew.bat` in place of `./gradlew`.

Before saying a task is done, run `/check` and show its result.

## Rules

- **Original code only.** Do not copy or adapt code from other launchers or habit trackers (Olauncher and similar), whatever their license. Work from the official Android and Kotlin documentation.
- **No network.** Never add `android.permission.INTERNET` or any SDK that needs it: no analytics, crash reporting, ads or Google Play services.
- **Access.** Only a module requests a permission or special access, and only when the user turns it on. A signature permission that a library defines for the app's own components, such as androidx.core's `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, gives no access, so the core may request it. Never add `QUERY_ALL_PACKAGES`. Every permission in the app's merged manifest, a library's included, is listed in `app/allowed-permissions.txt` under a comment that says who needs it. Usage access, for Screen time, is the only special access so far; any other (Accessibility, overlay, notification access) needs an ADR first. If a task seems to need one, stop and raise it.
- **Dependencies.** Ask before adding one, including fonts and icon sets. Open-source licenses only: `licensee` fails when a library that the app packages declares no license, or one outside the license allowlist. A license, or an exception for one library, is added to it only after the maintainer reviews it.
- **Secrets and releases.** Never commit keystores, `local.properties` or credentials. Do not tag or publish releases; the maintainer does that.
- **Claude Code settings.** Do not edit `.claude/settings.json`, even when nothing blocks it: the maintainer applies every change to Claude Code's shared permissions. Write the proposed file outside `.claude/` and give the maintainer the command that puts it in place. A permission rule refuses the file-editing tools on it; do not work around it from the shell.
- **License.** See `LICENSE`. Do not add license headers to source files unless asked.

## Workflow

- Work arrives as GitHub issues, one slice of a milestone each, and the maintainer starts one with `/slice <issue>`.
- For anything beyond a small fix, propose a plan and wait for approval before editing. Every choice in it is a multiple-choice question to the maintainer, recommended option first, backed by the official documentation; once every question is answered, the plan is approved.
- One slice per branch and pull request. Every pull request meets the quality bar in section 8 of the brief. When a change needs a manual check on a device, say so.
- Commits follow Conventional Commits. Pull requests are squash-merged, so the pull request title becomes the commit on `main` and follows them too. Descriptions follow `.github/pull_request_template.md`.
- The maintainer reviews each slice with `/ship` before it is pushed. Here `/ship` only reviews: it does not push to a public repository. Push the branch and open the pull request when the maintainer asks. Never merge, and never push to `main`.
- User-visible changes get a line in `CHANGELOG.md`.

## Communication

- The maintainer may write in Spanish. Reply in the language they use. Everything written to the repository is in English: code, comments, commits, docs and UI strings.
- End each task with a short account of what changed and why, and point out the parts worth reading closely.
