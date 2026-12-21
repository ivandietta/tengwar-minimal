---
paths:
  - ".github/**"
---

# GitHub configuration

- **Pin actions to a commit.** Every action is pinned to a full commit SHA, with its release in a comment: `uses: actions/checkout@<sha> # v7.0.1`. Look up the SHA from the release tag; never write one from memory.
- **Required checks.** Renaming "Build, test and check" in `ci.yml` or "PR title" in `pr-title.yml` blocks every merge until the ruleset on `main` is updated (`CONTRIBUTING.md`), so the pull request that renames one says so.
- **Untrusted input.** Pull request titles, branch names and other event text reach scripts through `env:`, never through `${{ }}` inside `run:`. Do not use `pull_request_target`.
- **Least permissions.** Each workflow sets `permissions:` to the minimum it needs, read-only by default. Workflows that run on pull requests use no secrets.
