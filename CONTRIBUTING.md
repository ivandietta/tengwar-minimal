# Contributing

Tengwar Minimal is a solo project for now. Issues are welcome: bug reports, ideas and questions all help. Pull requests with code from outside contributors cannot be merged yet, because they need a contributor license agreement (CLA) and the project does not have one.

## How work is organized

- **Milestones and issues.** The roadmap is in [section 7 of the brief](docs/project-brief.md#7-roadmap). Each milestone is a GitHub milestone, and each slice of it is an issue with acceptance criteria.
- **One slice per branch and pull request.** Branches are named after their milestone, such as `m1/app-list`.
- **Pull request titles follow [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)**, such as `feat(home): show pinned apps`. Pull requests are squash-merged, so the title becomes the commit on `main`. The "PR title" check requires the form `type(scope)!: description`: the type is one of `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore` or `revert`, and the scope (lowercase letters, digits and hyphens) and the `!` are optional.
- **`main` is protected** by a ruleset, for everyone: changes arrive only through squash-merged pull requests whose required checks, "Build, test and check" and "PR title", are green and up to date with `main`, so the history stays linear. The ruleset names those checks by job name, so renaming one of the jobs blocks every merge until the ruleset is updated.
- **Descriptions follow the [pull request template](.github/pull_request_template.md):** what changed, why, how it was verified, and the issue it closes.

## Build and check

See [Build from source](README.md#build-from-source) for what you need. Before opening a pull request that changes more than Markdown files, format the Kotlin code with ktlint, which follows the rules in `.editorconfig`:

```bash
./gradlew ktlintFormat :build-logic:convention:ktlintFormat :build-logic-settings:convention:ktlintFormat
```

Then run the same checks as CI:

```bash
./gradlew assembleDebug assembleRelease testDebugUnitTest lintDebug ktlintCheck checkKotlinFormatCoverage checkPermissions licensee checkModuleBoundaries :build-logic:convention:check :build-logic-settings:convention:check
```

On Windows, use `.\gradlew.bat` in place of `./gradlew`.

## Stacked branches

When a branch builds on another one that has not merged yet, rebase it after the first pull request is squash-merged:

```bash
git fetch origin
git rebase --onto origin/main <first-branch> <second-branch>
git push --force-with-lease
```

Squash merging turns the first branch's commits into a single new one, so a plain rebase would try to apply them again.
