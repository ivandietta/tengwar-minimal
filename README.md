# Tengwar Minimal

A minimalist Android launcher: a clock and a text list of apps. Modules you turn on add screen-time stats, a habit tracker and a pause before opening the apps you want to use less.

> **Status:** early development. The project foundation (milestone M0) is done, the launcher core and module system (M1) is in progress, and there is no release to install yet.

## Privacy

Tengwar Minimal never declares the `android.permission.INTERNET` permission, so it cannot reach the network on its own. Every permission it requests is listed in [`app/allowed-permissions.txt`](app/allowed-permissions.txt), with who needs it, and CI fails any change that adds another one, or `INTERNET` itself, including through a library. There are no accounts, analytics, ads or crash reporting.

## Build from source

You need Android Studio, or JDK 17 or later together with the Android SDK.

```bash
./gradlew assembleDebug
```

On Windows, run `.\gradlew.bat assembleDebug` instead.

## Documentation

- [Project brief](docs/project-brief.md): scope, principles, decisions and roadmap.
- [Design spec](docs/design/README.md): tokens, components and screens.
- [Architecture decisions](docs/decisions/): the context and consequences of the technical decisions.
- [Contributing](CONTRIBUTING.md): how issues, branches and pull requests work.

## How this was built

Tengwar Minimal is built by directing an AI coding agent, [Claude Code](https://code.claude.com/docs/en/overview). The maintainer decides the scope, approves each plan and reviews each change before it merges. Commits that Claude co-wrote carry a `Co-Authored-By` trailer.

The setup is part of the repository:

- [`CLAUDE.md`](CLAUDE.md): commands, global rules and the workflow, loaded in every session.
- [`.claude/rules/`](.claude/rules/): the naming rule, loaded in every session, and rules for Kotlin code, Gradle modules, docs and GitHub configuration, each loaded only when Claude works on the files it covers.
- [`.claude/skills/`](.claude/skills/): `/slice` plans a change from its issue, `/check` runs the checks and `/adr` writes a decision record.
- [`.claude/settings.json`](.claude/settings.json): shared permissions.
- [`REVIEW.md`](REVIEW.md): what code review treats as important here.

Rules that must always hold are not left to instructions: CI, the ruleset on `main` and permission rules enforce them. [Section 9 of the brief](docs/project-brief.md#9-working-with-claude-code) describes the loop for each change.

[`docs/ai-workflow.md`](docs/ai-workflow.md) is a running log per milestone of what was delegated, what Claude got wrong and how it was caught, and what the maintainer decided.

## License

Tengwar Minimal is free software, released under the [GNU General Public License v3.0](LICENSE).
