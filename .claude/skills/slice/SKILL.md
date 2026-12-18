---
name: slice
description: Plan a slice of milestone work from its GitHub issue, then implement it on its own branch once the maintainer approves the plan.
argument-hint: "<issue-number>"
disable-model-invocation: true
---

# Slice from issue #$ARGUMENTS

If no issue number was given, ask for one.

1. **Read the issue.** Run `gh issue view $ARGUMENTS --comments`. If it has no milestone or no acceptance criteria, stop and say so.
2. **Read the context.** The issue's milestone in section 7 of `docs/project-brief.md`, the quality bar in section 8, and any open question in section 12 that the slice depends on. Read `docs/design/README.md` if the slice touches UI, and the ADRs for the areas it touches.
3. **Explore** the code the slice will change. Do not edit anything yet.
4. **Propose a plan:**
   - what changes in each file, and why;
   - the tests that come with it;
   - how it will be verified, including any check on a device or emulator;
   - the docs, ADR and `CHANGELOG.md` updates it needs.

   Put each open decision to the maintainer as a multiple-choice question, with the recommended option first.
5. **Wait for approval.** Do not edit anything until the maintainer approves the plan.
6. **Implement.** With a clean working tree, create the branch from an up-to-date `main` (`git switch main`, `git pull --ff-only`, `git switch -c <branch>`), using the branch the issue names, or `m<N>/<slug>` after the milestone if it names none. Implement with tests in the same change, run `/check`, and commit with Conventional Commits.
7. **Hand over.** Say that the slice is ready for the maintainer to review with `/ship`. When the maintainer asks, push the branch and open the pull request: the title follows Conventional Commits, and the description follows `.github/pull_request_template.md` and closes #$ARGUMENTS.
