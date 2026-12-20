# Review guide

What code review, by `/code-review` or by a person, should flag in this repository. The rules themselves live in `CLAUDE.md`, `.claude/rules/`, the brief and the ADRs; this guide says which breaks matter most.

## Important

Report these as Important, however small the change:

- **Network.** A library that needs the network, even one whose manifest leaves out `INTERNET`, or analytics, crash reporting, ads or Google Play services (principle 1).
- **Access.** A permission or special access requested outside the module that needs it, requested before the user turns that module on, or a module that breaks instead of degrading without it. Any special access other than usage access without an ADR (principle 2).
- **New permissions.** Any entry added to `app/allowed-permissions.txt`. Say what the permission allows and who needs it, so the maintainer decides on it.
- **New licenses.** Any license, or exception for one library, added to the license allowlist in build-logic's `LicenseCheck.kt`. Say what the license asks of the app, such as keeping notices or sharing changes, and whether GPL-3.0 code can include it, so the maintainer decides on it.
- **Module boundaries.** Core code that refers to a specific module, data that crosses modules outside the extension points, or a project dependency across a boundary that a `withDependencies` or `defaultDependencies` action adds, which the boundary check does not see (ADR-0001).
- **Logic without tests.** New or changed logic, above all usage aggregation, habit math and date handling, with no unit test in the same change.
- **System time in logic.** Logic that reads the system clock or the default time zone instead of an injected clock.
- **Hardcoded user-facing text.** Text the user sees, content descriptions included, written in code instead of `strings.xml`.
- **Accessibility.** An icon that acts without a content description, a touch target under 48 dp, or text that breaks at the largest font scale.
- **Secrets.** Keystores, `local.properties`, tokens or credentials in the diff.
- **Claude Code and GitHub configuration.** Any change under `.claude/` or `.github/`. These files run commands, grant permissions or decide what can merge. Say what the change allows that was not allowed before, so the maintainer reads it line by line.

## Also check

Report these as nits:

- A decision in section 5 of the brief that changed without the ADR of its area, or a document other than the AI workflow log that still states the decision it replaced.
- A user-visible change without a line in `CHANGELOG.md`.

## Do not report

- What CI already fails on: compile errors, Android Lint findings, formatting and the Compose Rules that ktlint checks, the permission check (`INTERNET` and `QUERY_ALL_PACKAGES` in any APK, test APKs included, and any permission of the app missing from `app/allowed-permissions.txt`), the license check (a library that the app packages and that declares no license, or one outside the license allowlist) and the module boundary check (a module that declares a dependency on another module or on `:app`, or a core project that declares one on anything outside `:core`).
- Style that is a matter of taste.
- Missing tests for code without logic, such as previews, theme values and plain data classes.

## Nits

At most five per review, and only ones that make the change harder to read or break a rule in `CLAUDE.md`, `.claude/rules/` or the design spec.
