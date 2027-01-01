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

   The plan makes no choice in its text: every choice where a reasonable maintainer could pick differently, such as an approach, a tool, a scope or a name, is a multiple-choice question to the maintainer, with the recommended option first, in as many rounds as it takes. For a technical choice, first read the official documentation and compare every realistic candidate, and try them on this build when the documentation does not settle it. The recommended option is the one the sources support, and the question cites them.

   Beyond a color or a text, decide how a screen looks and flows on a sketch (brief, section 9): one local HTML file, outside the repository, that works on its own, with the spec's design and every realistic alternative behind switches, in the app's colors and font. Weigh them for reach, effort and accessibility. Let the maintainer try the sketch before you ask, and change it in rounds until they choose. Once the plan is approved, write the chosen design in `docs/design/README.md`. What a sketch cannot show, such as the real keyboard, insets, TalkBack or the largest text, is checked later on the emulator.
5. **Wait for approval.** Do not edit anything until the plan is approved. Once every question is answered, it is; a plan with no questions waits for the maintainer's go-ahead. When an answer hands the choice back, such as "the most recommended", decide from the official sources, say which, and go on.
6. **Implement.** With a clean working tree, create the branch from an up-to-date `main` (`git switch main`, `git pull --ff-only`, `git switch -c <branch>`), using the branch the issue names, or `m<N>/<slug>` after the milestone if it names none. Implement with tests in the same change, run `/check`, try what shows on screen with `/run-tengwar-minimal`, and commit with Conventional Commits.
7. **Review.** Run `/review-branch` and fix the findings the maintainer picks. Then run `/check` again, try again what shows on screen, and commit.
8. **Hand over.** Say that the slice is ready. When the maintainer asks, push the branch and open the pull request: the title follows Conventional Commits, and the description follows `.github/pull_request_template.md` and closes #$ARGUMENTS.
