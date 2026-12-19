---
name: check
description: Run the project's checks (build, unit tests, Android Lint, the permission and module boundary checks, and the build logic tests) and report the result. Use before saying that a change is done.
---

# Run the checks

Run all checks in one Gradle invocation from the repository root. `--continue` keeps going after a failure, so one failing check does not hide another:

```
./gradlew assembleDebug testDebugUnitTest lintDebug checkPermissions checkModuleBoundaries :build-logic:convention:check :build-logic-settings:convention:check --continue
```

In Windows PowerShell or cmd, use `.\gradlew.bat` in place of `./gradlew`. If Gradle cannot start because the JDK it finds is older than 17, point `JAVA_HOME` at a newer one, such as the JDK bundled with Android Studio, and say so.

Then report:

- the result line, `BUILD SUCCESSFUL` or `BUILD FAILED`;
- for each failure: the task, the first error with its file and line, and the fix you propose.

Never say a check passed unless this run's output shows it. Do not silence a check to make it pass, with a Lint suppression or a skipped test for example: fix the cause, or ask.
