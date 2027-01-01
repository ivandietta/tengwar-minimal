---
name: check
description: Format the Kotlin code, run the project's checks (build, unit tests, Android Lint, ktlint, the permission, license and module boundary checks, and the build logic tests) and report the result. Use before saying that a change is done, unless only Markdown files changed since it last passed.
---

# Run the checks

First format the Kotlin code and build scripts with ktlint, in the main build and both build logic builds:

```
./gradlew ktlintFormat :build-logic:convention:ktlintFormat :build-logic-settings:convention:ktlintFormat
```

It fixes what it can and fails on what it cannot, such as a line that is too long or a Compose Rules finding. Do not stop there: fix those by hand in the next step. Then run `git status --short` and name the files it changed, so its formatting is not mistaken for other edits in the working tree.

Then run all checks in one Gradle invocation from the repository root. `--continue` keeps going after a failure, so one failing check does not hide another:

```
./gradlew assembleDebug assembleRelease testDebugUnitTest lintDebug ktlintCheck checkKotlinFormatCoverage checkPermissions licensee checkModuleBoundaries :build-logic:convention:check :build-logic-settings:convention:check --continue
```

In Windows PowerShell or cmd, use `.\gradlew.bat` in place of `./gradlew`. If Gradle cannot start because the JDK it finds is older than 17, point `JAVA_HOME` at a newer one, such as the JDK bundled with Android Studio, and say so.

Report:

- the files that the format step changed, or that it changed none;
- the result line, `BUILD SUCCESSFUL` or `BUILD FAILED`;
- for each failure: the task, the first error with its file and line, and the fix you propose.

Never say a check passed unless this run's output shows it. Do not silence a check to make it pass, with a Lint suppression or a skipped test for example: fix the cause, or ask.
