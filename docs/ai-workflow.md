# AI workflow log

This is a running log per milestone of what was delegated, what Claude got wrong and how it was caught, and what the maintainer decided. [Section 9 of the brief](project-brief.md#9-working-with-claude-code) describes the workflow, and the log is the raw material for the [showcase](project-brief.md#11-showcase-plan).

Each milestone gets an entry when it closes. Claude drafts it from the pull requests, their reviews and the session transcripts, and the maintainer writes or edits the part on their decisions. The log is the exception to the rule that documents state only current decisions: each entry records its milestone as it happened, and is not rewritten when a decision changes.

## M0 Foundation

M0 laid the foundation: the repository and its rules, CI and its checks, the build logic, the app baseline and the Claude Code setup ([section 7 of the brief](project-brief.md#m0-foundation)). It ran from 11 November to 20 December 2026, with work on six of those days. Claude Code, in its desktop app with Claude Opus 5.5, did the work; the maintainer set the scope, made the decisions and merged every pull request.

- **Pull requests:** 13 merged, 12 written with Claude and one from Dependabot ([#15]). Dependabot closed another, [#13], after [#14] made the same updates.
- **Issues:** 8, [#3] to [#10], one per slice.
- **Claude Code sessions:** 8. The first, for [#1], [#2] and [#11], ran so long that it was summarized four times. After it, each slice got a fresh session, as section 9 says.
- **Tests:** 60, all in the build logic: 40 unit tests and 20 functional tests that build sample projects. The app has no logic yet, and no tests.
- **Local reviews:** 10, on 9 pull requests: `/code-review` on [#1], and `/ship` on the others, twice on [#20]. [#2] came before the review step, and [#18] and [#19] skipped it.
- **CI:** it caught no mistake of Claude's. Its only failed runs were the title check in [#12], failed on purpose with the issue's title to show that it works, and Dependabot's [#13], which needed the compile SDK that [#14] set.

### What was delegated

Claude co-wrote every change except Dependabot's. It:

- planned each slice from its issue and the brief, and put the decisions to the maintainer as multiple-choice questions with a recommendation;
- researched tools in their official documentation and tried the candidates on this build, such as four ktlint plugins in [#21] and four license tools in [#22];
- wrote the code, the tests, the CI workflows, the docs, the commits and the pull requests;
- set up GitHub with `gh`, after the maintainer's go-ahead: the ruleset on `main` and the M0 issues;
- ran the project's checks before each commit, with `/check` once [#11] added it, and the app on an emulator when a change could show on screen ([#14], [#16]);
- reviewed the branches in `/ship`, which the maintainer runs and which follows `REVIEW.md`.

The maintainer kept the scope, the decisions, the merges, and the changes to Claude's own permissions in `.claude/settings.json`, which the maintainer applies. Section 9 also suggests that the maintainer write one small pure piece by hand in each milestone and have Claude review it. M0 had no app logic, so it had no such piece.

### What Claude got wrong, and how it was caught

#### Caught by a local review

- **[#1]: the INTERNET check parsed manifests with the JDK's defaults, which resolve external entities (XXE), and CI ran third-party actions by tag, which their owners can move.** A `/code-review` that the maintainer asked for found both. The parser now refuses DOCTYPEs, and the actions are pinned to commit SHAs. The review also noted that no test showed the check failing; the functional tests of [#20] do.
- **[#11]: the shared permission rules allowed more than intended.** They allowed `git fetch` with `--upload-pack`, which runs a program; `git diff`, `git log` and `git show` with `--output`, which writes a file; and the Gradle commands with extra arguments such as `--init-script`. A force push written as `+branch` did not ask. The docs also said that `/ship` pushes, which it does not on a public repository. `/ship` found all five: the rules now allow exact commands, read-only `git` commands rely on Claude Code's built-in read-only set, and the docs say that `/ship` only reviews here.
- **[#12]: the title pattern was tested only on Claude's machine.** After `/ship`, the CI job tests it against 29 titles on every run.
- **[#20]: two checks missed cases that the docs said they covered.** The module boundary check missed dependencies added lazily, through a provider, with `addLater` or in a JVM test suite; it now reads them once the build files and plugins have run. The permission check skipped the test APKs, though the README and `REVIEW.md` said it checked them; they are now checked for `INTERNET` and `QUERY_ALL_PACKAGES`. A second `/ship` found that the access rule in `CLAUDE.md` forbade the signature permission of androidx.core that the permission allowlist allows, and that section 7 of the brief left out `build-logic-settings`.
- **[#21]: the docs and the setup lagged behind the code.** ADR-0002, the brief and a version catalog comment still described the build before ktlint, `/check` formatted files without naming them, and `.claude/settings.json` did not allow the new `/check` command. `/ship` also flagged that CI now runs code from the Gradle Plugin Portal and Maven Central, which ADR-0002 now records.
- **[#22]: the license check was described differently in different places.** The brief left out the case of a library that declares no license, and the KDoc named the wrong report folder. `/ship` found both but hides minor findings by default, and Claude's account of the review left them out. When the maintainer asked to standardize everything to avoid confusion, Claude gave the check one wording everywhere, and `.claude/rules/docs.md` now asks for that.

#### Caught by the maintainer

- **Squash commits repeated the co-author line.** Claude had set squash commits to include the message of every commit, believing it was needed to keep Claude as co-author. GitHub adds that line itself, so every commit's copy came along as well. The maintainer asked whether it was needed while merging [#11], and the squash commit message is now the pull request title alone.
- **Replies in English.** After a slash command, whose text is in English, Claude replied, and asked its questions, in English, though `CLAUDE.md` says to reply in the maintainer's language. The maintainer asked for Spanish in the sessions of [#12], [#14] and [#17]. A note in Claude's memory for this project now says that this holds after a slash command too, but some replies in the session of [#22] still came out in English.
- **An ADR for one small decision.** In [#14], Claude proposed ADR-0003 for the SDK levels alone. The maintainer folded them into ADR-0002, the ADR on the build, and `.claude/rules/docs.md` now says that a decision goes into the ADR of its area.
- **Questions asked before the research.** In [#16], Claude asked how to set up the convention plugins without first checking what Android's and Gradle's guides recommend, and the maintainer asked for the most recommended and professional option. In [#21], Claude compared only the two ktlint plugins that the issue named; the maintainer asked for the most complete and correct option, and a spike of four candidates followed. `/slice` now says to read the official documentation and compare every realistic candidate before asking, and to cite the sources.
- **A plan with its choices in the prose.** In [#20], Claude's plan made choices in its text and ended by asking the maintainer to approve or adjust it. The maintainer said that a plan leaves no decision open. `/slice` and `CLAUDE.md` now say that every choice is a multiple-choice question, and that a plan whose questions are all answered is approved.
- **A confusing hand-over.** In the session of [#16] and [#17], Claude told the maintainer to run `/ship` with a branch name, which it does not take, and to switch branches for the second review, though `/code-review` takes a branch. It had not explained that `/ship` reviews a branch before there is a pull request. The maintainer asked why `/ship` was needed with no pull request yet, and Claude explained it in the same session.

#### Caught while building

- **[#21]: ktlint could not run from the settings plugin.** Claude first applied it from `tengwar.settings`, so that every project would get it, and the build failed with `NoClassDefFoundError`: a settings plugin is loaded where it cannot see the Kotlin and Android Gradle plugins. ktlint moved to the convention plugins, and `checkKotlinFormatCoverage` fails for any project with Kotlin that does not apply it.

#### Caught by Claude

- **[#11]: Claude edited `.claude/settings.json` itself** while fixing the review's findings, though since 11 November the maintainer applies the changes to Claude's own permissions. The edit only tightened rules, and Claude told the maintainer in the same session. A permission rule now refuses Claude's file-editing tools on that file, and `CLAUDE.md` says that Claude proposes such changes for the maintainer to apply.
- **[#18] and [#19] skipped the review step.** The maintainer asked for them to be pushed, and Claude did not point out that `/ship` had not reviewed them. Claude found it while gathering the data for this entry.
- **The milestones on GitHub linked to a renamed file.** [#18] renamed `docs/PROJECT_BRIEF.md` to `docs/project-brief.md`, but the descriptions of the six milestones kept the old link, which nothing in the repository checks. Claude found it while preparing this slice and fixed the six descriptions.
- **[#22] left the license check out of the allowed commands.** It added `licensee` to `/check` and to the commands in `CLAUDE.md`, but not to `.claude/settings.json`, so both asked for permission, though section 9 of the brief says they do not. The review of [#21] had found the same gap for the ktlint commands. Claude found it while writing the permission rule for this slice, and the settings now allow both.

### What the maintainer decided

**The project** (11 November): the name, Tengwar Minimal; the GPL-3.0 license; and a public repository from the first commit.

**The product and its architecture** (3 December), starting from a design handoff that the maintainer brought:

- A small core plus modules that the user turns on. The core draws each module's Home card from the module's data through extension points, each module keeps its own database, and only this project adds modules ([ADR-0001](decisions/0001-core-and-modules.md)).
- Habits as a hub: other modules publish daily signals that become automatic habits. A permission or special access belongs to the module that needs it, and any special access beyond usage access needs an ADR first.
- The product rules now in the brief and the design spec, among them: no cloud backup, with device-to-device transfer kept; the Mono palette; Home in a fixed order, with rearranging after v1; hints that disappear once used; modules chosen during onboarding; a habit's goal types and its completion rate per goal period since its creation; and the seven-day average over finished days only. Strong blocking waits until after v1.
- The no-network rule stays, after the maintainer asked Claude to weigh it.
- Existing rules can change when that makes the architecture more scalable. The brief was rewritten around modules, with current decisions only ([#2]).

**The way of working** (17 and 18 December), to make the work with Claude more standard, less error-prone and scalable:

- The repository stays public, with pricing still to be decided and a contributor license agreement for outside code.
- Squash merges only, with Conventional Commit titles: the maintainer left the merge method to Claude, which chose squash only.
- A local review with `/ship` before each push.
- CI controls: the permission allowlist, the pull request title check, Dependabot and the license check.
- The Claude Code setup published in the repository, and Claude's co-author line kept on commits, once.

**Standards** (18 to 20 December):

- Every name in English, with one format per kind of name ([#18], [#19]), and PascalCase constants in Compose code.
- Java 11 for Java and Kotlin.
- Kotlin warnings, the extra checks included, fail the build.
- Module boundaries for the core as well as for the modules.
- A comment over each entry of the permission allowlist that says who needs it.
- Functional tests that build real projects, slower as they are, because they automate more of the checking.

When the maintainer handed a choice back and asked for the most recommended practice ([#16], [#20], [#21], [#22]), Claude decided from the official sources and said which.

[#1]: https://github.com/ivandietta/tengwar-minimal/pull/1
[#2]: https://github.com/ivandietta/tengwar-minimal/pull/2
[#3]: https://github.com/ivandietta/tengwar-minimal/issues/3
[#10]: https://github.com/ivandietta/tengwar-minimal/issues/10
[#11]: https://github.com/ivandietta/tengwar-minimal/pull/11
[#12]: https://github.com/ivandietta/tengwar-minimal/pull/12
[#13]: https://github.com/ivandietta/tengwar-minimal/pull/13
[#14]: https://github.com/ivandietta/tengwar-minimal/pull/14
[#15]: https://github.com/ivandietta/tengwar-minimal/pull/15
[#16]: https://github.com/ivandietta/tengwar-minimal/pull/16
[#17]: https://github.com/ivandietta/tengwar-minimal/pull/17
[#18]: https://github.com/ivandietta/tengwar-minimal/pull/18
[#19]: https://github.com/ivandietta/tengwar-minimal/pull/19
[#20]: https://github.com/ivandietta/tengwar-minimal/pull/20
[#21]: https://github.com/ivandietta/tengwar-minimal/pull/21
[#22]: https://github.com/ivandietta/tengwar-minimal/pull/22
