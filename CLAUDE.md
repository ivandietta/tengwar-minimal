# CLAUDE.md

Tengwar Minimal: a minimalist Android launcher made of a small core plus modules the user turns on (screen time, habits, a pause before opening apps). Solo, open-source project.

Where things are:
- `docs/project-brief.md`: scope, principles, decisions, roadmap (section 7, with the current milestone), quality bar (section 8), workflow (section 9) and open questions (section 12). Its first table says which document owns each topic. Read it before planning milestone work.
- `docs/design/README.md`: tokens, components, screens and copy. Read it before building UI.
- `docs/decisions/`: one architecture decision record per area. ADR-0002 says what each check does.
- `.claude/rules/`: naming, loaded in every session; Kotlin code, Gradle modules, docs and GitHub configuration, loaded with the files they cover.
- `REVIEW.md`: what code review treats as important.

## Commands

- Build: `./gradlew assembleDebug`, or `./gradlew assembleRelease` for the release build, which goes through R8
- Unit tests: `./gradlew testDebugUnitTest`
- One test class: `./gradlew testDebugUnitTest --tests "*.ClassNameTest"`
- Lint: `./gradlew lintDebug`
- Format: `./gradlew ktlintFormat :build-logic:convention:ktlintFormat :build-logic-settings:convention:ktlintFormat`
- Format check: `./gradlew ktlintCheck checkKotlinFormatCoverage`
- Permission check: `./gradlew checkPermissions`
- License check: `./gradlew licensee`
- Module boundary check: `./gradlew checkModuleBoundaries`
- Build logic tests: `./gradlew :build-logic:convention:check :build-logic-settings:convention:check`
- Install: `./gradlew installDebug`, or `./gradlew installRelease` for the release build
- Instrumented tests, on a device or emulator: `./gradlew connectedDebugAndroidTest`
- In Windows PowerShell or cmd, use `.\gradlew.bat` in place of `./gradlew`.

Before saying a task is done, run `/check` and show its result, unless only Markdown files changed since it last passed: no check reads them, and CI runs every check on the pull request.

## Rules

- **Original code only.** Do not copy or adapt code from other launchers or habit trackers (Olauncher and similar), whatever their license. Work from the official Android and Kotlin documentation.
- **No network.** Never add `android.permission.INTERNET` or any SDK that needs it: no analytics, crash reporting, ads or Google Play services (brief, principle 1).
- **Access.** The core requests no runtime permission and no special access, only install-time permissions that its own features need and signature permissions that a library defines for the app's own components, such as androidx.core's; a module asks for its access only when the user turns it on (brief, principle 2). Never add `QUERY_ALL_PACKAGES`. List every permission of the merged manifest in `app/allowed-permissions.txt`, under a comment that says who needs it. Special access other than usage access needs an ADR first: if a task seems to need one, stop and raise it.
- **Dependencies.** Ask before adding one, fonts and icon sets included. Open-source licenses only; a license that the license allowlist lacks waits for the maintainer's review (ADR-0002).
- **Secrets and releases.** Never commit keystores, `local.properties` or credentials. Do not tag or publish releases; the maintainer does that.
- **Claude Code settings.** Never edit `.claude/settings.json`, even when nothing blocks it, and do not work around the rule that refuses it from the shell. Write the proposed file outside `.claude/` and give the maintainer the command that puts it in place.
- **License.** See `LICENSE`. Do not add license headers to source files unless asked.

## Workflow

The loop for each slice is in section 9 of the brief, and how branches and pull requests work is in `CONTRIBUTING.md`.

- Beyond a small fix, propose a plan and wait for approval before editing. Every choice in it is a multiple-choice question, recommended option first and backed by the official documentation; once every question is answered, the plan is approved (`/slice`).
- One slice per branch and pull request, meeting the quality bar in section 8 of the brief. Say when a change needs a manual check on a device.
- Commits and pull request titles follow Conventional Commits; descriptions follow `.github/pull_request_template.md`.
- When the work on a branch is committed and `/check` passes or is not needed, run `/review-branch` once and ask the maintainer which findings to fix. Push the branch and open the pull request when the maintainer asks. Never merge, and never push to `main`.
- User-visible changes get a line in `CHANGELOG.md`.

## Communication

- Reply in the language the maintainer writes in, which may be Spanish. Everything written to the repository is in English: code, comments, commits, docs and UI strings.
- End each task with a short account of what changed and why, and point out the parts worth reading closely.
