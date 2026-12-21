# Tengwar Minimal

A minimalist Android launcher: a clock and a text list of apps. Modules you turn on add screen-time stats, a habit tracker and a pause before opening the apps you want to use less.

> **Status:** early development. The project foundation (milestone M0) is done, the launcher core and module system (M1) is in progress, and there is no release to install yet.

## Privacy

Tengwar Minimal has no `INTERNET` permission, so it cannot reach the network on its own, and it has no accounts, analytics, ads or crash reporting. Every permission it requests is listed, with who needs it, in [`app/allowed-permissions.txt`](app/allowed-permissions.txt), and CI fails any change that adds another one, or `INTERNET`, even through a library.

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

Tengwar Minimal is built by directing an AI coding agent, [Claude Code](https://code.claude.com/docs/en/overview). The maintainer decides the scope, approves each plan and reviews each change before it merges, and commits that Claude co-wrote carry a `Co-Authored-By` trailer. The setup is part of the repository, in [`CLAUDE.md`](CLAUDE.md), [`.claude/`](.claude/) and [`REVIEW.md`](REVIEW.md), and rules that must always hold are enforced by CI, the ruleset on `main` and permission rules rather than left to instructions. [Section 9 of the brief](docs/project-brief.md#9-working-with-claude-code) describes the loop for each change and each file of the setup.

The [AI workflow log](docs/ai-workflow.md) records, per milestone, what was delegated, what Claude got wrong and how it was caught, and what the maintainer decided.

## License

Tengwar Minimal is free software, released under the [GNU General Public License v3.0](LICENSE).
