---
paths:
  - "**/*.kt"
---

# Kotlin code

- **Formatting.** ktlint formats and checks every Kotlin file and build script with the rules in `.editorconfig` and Compose Rules. Run the format command in `CLAUDE.md` instead of formatting by hand, and fix what it cannot fix by itself.
- **Strings.** User-facing text goes in `strings.xml`, in English. No hardcoded strings in composables, content descriptions included.
- **Time.** Logic takes an injected clock and works with local calendar dates. Never read the system time or the default time zone inside logic.
- **Platform access.** Logic reaches installed apps, usage events, the clock and the time zone through small interfaces (section 5 of the brief), so it runs in JVM unit tests.
- **Tests.** New or changed logic ships with unit tests in the same change. Usage aggregation, habit math and date handling always do (section 8 of the brief).
- **UI.** Tokens, components and copy come from `docs/design/README.md`. New screens ship with content descriptions and work at the largest font scale.
