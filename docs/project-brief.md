# Project brief

**Minimalist Android launcher with on-device modules for screen time, habits and a pause before opening apps.**

Last changed: 20 December 2026.

This brief says what we are building, why, and in what order. Each topic lives in one document, and documents state only current decisions: when a decision changes, edit the document that owns it and delete what it replaces. Git history keeps the earlier versions. The [AI workflow log](ai-workflow.md) is the exception: each entry records its milestone as it happened, and is not rewritten when a decision changes.

| Document | Owns |
|---|---|
| This brief | Goals, principles, scope, technical decisions, platform notes and calculation rules, roadmap, quality bar, releases and open questions |
| [Design spec](design/README.md) | Look and behavior: tokens, components, screens, copy and accessibility |
| [Decision records](decisions/) | The context and consequences of the technical decisions (ADRs) |
| [`CLAUDE.md`](../CLAUDE.md) and [`.claude/`](../.claude/) | Commands, working rules, skills and shared permissions for Claude Code |
| [`REVIEW.md`](../REVIEW.md) | What code review treats as important |
| [`CONTRIBUTING.md`](../CONTRIBUTING.md) | How issues, branches and pull requests work, and who can contribute code |
| [AI workflow log](ai-workflow.md) | Per milestone, what was delegated, what Claude got wrong and how it was caught, and what the maintainer decided |

## 1. Summary

A home-screen app for Android that replaces the icon grid with a clock and a short text list of apps. A small core hosts modules the user turns on: in v1, screen time, habits, and a pause before opening the apps the user wants to use less. Everything is stored on the device.

The bet: usage numbers and habits work better on the screen you see every time you unlock than inside a separate app you have to remember to open.

**Project goals**

1. A launcher the maintainer uses every day. Dogfooding is the main product test.
2. A public codebase that demonstrates Android engineering: clear architecture, tested logic, CI, small reviewed changes.
3. A documented example of building software by directing an AI coding agent (Claude Code), including what went wrong.

**Identity**

| Topic | Decision |
|---|---|
| Name | Tengwar Minimal. Application ID and Kotlin package: `io.github.ivandietta.tengwarminimal`. |
| Openness | Public GitHub repository from the first commit. License: GPL-3.0. Code from outside contributors needs a contributor license agreement first ([CONTRIBUTING.md](../CONTRIBUTING.md)). |
| Distribution | APK on GitHub Releases. |
| Tooling | Android Studio and Claude Code, both running locally. |

## 2. Principles

1. **Local only.** No accounts and no network. The app never declares `android.permission.INTERNET`, and CI enforces it. Anything that needs the network belongs in a separate app.
2. **Least access.** The core needs no special access. Each module asks for the access it needs only when the user turns it on, and still works, in reduced form, without it. Special access (usage access, Accessibility, notification access) is allowed for the modules that need it, each one covered by an ADR before it is added. In v1, only Screen time uses one: usage access.
3. **Calm.** Text first. Where icons appear, they are monochrome line glyphs from one set. No app icon artwork, no badges, and no notifications asking the user to come back.
4. **Honest numbers.** How screen time and habit rates are calculated is written down in section 6 and unit-tested. Where our number can differ from the system's, we say why.
5. **Original and readable.** Written from scratch, with conventional solutions over clever ones. The maintainer can explain every change that is merged.

## 3. Scope of v1

**Core**, always on:

- **Home:** clock, date, the cards of the modules that are on, and up to five pinned apps as text. Works as the default home app.
- **All apps:** an alphabetical list of every launchable app, with search.
- **Settings**, including turning modules on and off.
- **Onboarding:** set as the default home app, choose modules, grant the access the chosen modules need, and pin apps.

**Modules**, off until the user turns them on:

| Module | What the user gets | Access |
|---|---|---|
| Screen time | Today's screen time and unlocks on Home. A per-app breakdown, the last seven days and their average. Publishes the daily signal "screen time under X" for habits. | Usage access |
| Habits | Today's habits on Home, each checked in with one tap. A history grid and a completion rate per habit. Goals: every day, chosen weekdays, N times a week, a month or a year, or an amount per day. A habit can be automatic, fed by another module's daily signal. | None |
| Pause | Apps the user flags open behind a short pause: a countdown, how often and how long the app was used today, and one pending habit. | None |

**Not in v1:** everything under "Later" in section 7.

**Not planned:** modules from other developers, icon grids, icon packs, notification badges, accounts, sync, server backups, and tablet, foldable or landscape layouts beyond "does not break".

## 4. Screens

The screen map, navigation and visual spec are in the [design spec](design/README.md).

## 5. Technical decisions

The ADRs in `docs/decisions/` hold the context and consequences, one ADR per area. Changing a decision here means editing the ADR of its area. A decision with no ADR yet goes into the ADR of its area when it is first implemented; a new ADR is only for an area that has none, and a decision that its row explains in full needs no ADR.

| Area | Decision | Why |
|---|---|---|
| Language and UI | Kotlin, Jetpack Compose with Material 3, single activity | The current standard for new Android apps. |
| SDK levels | Minimum 29 (Android 10); target 37 (Android 17); compile 37.1, the minor release that current Compose libraries require ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | `RoleManager`, used to become the default home app, was added in API 29. Target and compile follow the latest stable release. |
| Architecture | A core plus modules the user turns on, plugged in through extension points. One Gradle module per module; modules never depend on each other. Home cards are data drawn by the core ([ADR-0001](decisions/0001-core-and-modules.md)) | New modules arrive without changing the core, and a failing module cannot take Home down. |
| State | ViewModel and StateFlow, unidirectional data flow, coroutines and Flow | Conventional and easy to test. |
| Dependency injection | Hilt, with multibindings for the extension points | The standard on Android. |
| Persistence | One Room database and one DataStore per module ([ADR-0001](decisions/0001-core-and-modules.md)) | Each module's data is migrated, exported and cleared on its own. |
| Backup | App data is excluded from cloud backup; device-to-device transfer is kept. Export and import (M5) cover the rest | Data leaves the phone only when the user moves it. |
| Background work | WorkManager for the daily usage snapshot, plus a catch-up whenever the launcher comes to the foreground | Background jobs can be delayed; a launcher is in the foreground many times a day. |
| Platform access | Behind small interfaces: installed apps (`LauncherApps`), usage events (`UsageStatsManager`), clock and time zone | Keeps aggregation and date logic testable on the JVM. |
| App visibility | `<queries>` with a `MAIN`/`LAUNCHER` intent; no `QUERY_ALL_PACKAGES` | The least package visibility that lists every launchable app. |
| Dependencies | Open-source only, in the Gradle version catalog. No Google Play services, analytics, crash reporting or ads SDKs. Licensee fails the build when a library that the app packages declares no license, or one outside the license allowlist: Apache-2.0, MIT, BSD-2-Clause and BSD-3-Clause. Any other license, or an exception for one library, is added only after the maintainer reviews it, with the reason next to it ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | Follows from principle 1 and keeps F-Droid possible. The build checks the rule instead of relying on memory, and the four licenses are permissive ones that the app's GPL-3.0 code can include. |
| Dependency updates | Dependabot, monthly, one pull request per ecosystem: the GitHub Actions pinned in the workflows, and the Gradle version catalog and wrapper. Its titles start with `ci(deps)` or `build(deps)`, so they pass the "PR title" check ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | Pinned versions stay current without edits by hand, and each update goes through CI and review like any other change. |
| Static analysis | Kotlin compiler warnings, extra checks included, and Android Lint warnings fail the build, except Lint's "newer version available" checks. ktlint formats and checks the Kotlin code and build scripts of every project, in the `android_studio` code style with Compose Rules, through the ktlint Gradle plugin ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | A warning is fixed in the pull request that causes it, instead of piling up, and style never comes up in review. detekt's stable line lags behind current Kotlin; revisit it when detekt 2.0 is stable. |
| Build | Gradle Kotlin DSL, a version catalog, convention plugins in `build-logic`, and a settings plugin in `build-logic-settings` that applies two checks to every project: the module boundary check, and the check that ktlint covers the project's Kotlin. Java and Kotlin compile for Java 11 ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | Every module gets its shared configuration from one place, and no project is left out of the boundary and formatting checks. Versions come from current stable releases. |

## 6. Platform notes and calculation rules

**Launcher**

- The activity declares the `HOME` and `DEFAULT` categories. Asking to become the default goes through `RoleManager` with `ROLE_HOME`.
- Pressing Home while the launcher is showing delivers a new intent: return to the main page. Back does nothing on the main page.
- The app list updates on install, uninstall and update without a restart (`LauncherApps.Callback`). Work-profile apps must at least not crash the list.
- The launcher process is restarted often. Keep startup light: nothing slow on the main thread, and no loading state when returning home.
- Home's swipes compete with the system gestures: with gesture navigation, a swipe right from the left edge is Back, and a swipe up from the bottom edge is Home. Respect the system gesture insets.

**Screen time**

- Usage access (`PACKAGE_USAGE_STATS`) is a special access the user turns on in system settings; there is no runtime dialog.
- The system keeps usage events for only a few days. Longer history comes from our own daily snapshots.
- `queryUsageStats()` returns whole interval buckets: a request in the middle of an interval includes that interval. Compute "today" from `queryEvents()` instead.
- Screen time comes from activity resumed/paused pairs (`MOVE_TO_FOREGROUND` and `MOVE_TO_BACKGROUND` are deprecated in favour of `ACTIVITY_RESUMED` and `ACTIVITY_PAUSED`). Unlocks come from keyguard-hidden events. Device shutdown and startup events close any session left open. Confirm each constant's "Added in API level" in the reference during M2.
- The snapshot is idempotent and backfills: each run writes any missing day still covered by the system's retention.
- The seven-day average uses finished days with data only. Today is left out, and so are the days before the app was installed or before usage access was granted.

**Habits**

- A day is a local calendar date, not a timestamp range. Store ISO dates, and cover daylight-saving and time-zone changes in tests.
- The completion rate is measured in the goal's period (days, weeks, months or years) and counts from the day the habit was created, whatever span the grid shows.

**Pause**

- It only covers launches started from this launcher. Settings and the README say so, and nothing implies blocking.
- Without usage access, it shows only the opens the launcher counted.

**Special access after v1**

- On Android 13 and later, apps installed from outside an app store cannot turn on Accessibility or notification access until the user allows restricted settings in the app's info screen. A module that needs either one has to guide the user through it.

## 7. Roadmap

| Milestone | Release | Reference effort |
|---|---|---|
| M0 Foundation | none | 1 to 2 weeks |
| M1 Launcher core and module system | v0.1.0 | 5 to 6 weeks |
| M2 Screen time module | v0.2.0 | about 3 weeks |
| M3 Habits module | v0.3.0 | 4 to 5 weeks |
| M4 Pause module | v0.4.0 | about 1 week |
| M5 Polish and launch | v1.0.0 | 1 to 2 weeks |

The figures assume about 10 hours a week from someone who already programs. Re-estimate after M1, when there is real data on pace. Current status: **M0 done; M1 in progress.**

### M0 Foundation

- Project generated from Android Studio's Compose template; builds from a clean clone.
- Public GitHub repository with `LICENSE`, `README.md`, `CONTRIBUTING.md`, this brief, the design spec, and a `.gitignore` that covers keystores and `local.properties`.
- CI on every pull request: build, unit tests, Android Lint, ktlint, a license allowlist for dependencies, and a check that fails when the merged manifest of any variant requests a permission outside an allowlist. `INTERNET` and `QUERY_ALL_PACKAGES` are never allowed.
- A check that fails when a module depends on another module.
- A ruleset on `main` that requires the CI check and a conventional pull request title, and Dependabot for the pinned GitHub Actions and the Gradle version catalog.
- The ADR template, ADR-0001, and ADR-0002 on build logic and quality gates.
- App baseline: minimum SDK 29, the final package name and an empty Home screen.
- Multi-module structure: `build-logic`, `build-logic-settings` and `:core:design-system`. The other Gradle modules are created by the milestone that gives them content.
- The Claude Code setup in section 9: `CLAUDE.md`, rules per folder, skills, shared permissions, `REVIEW.md` and the pull request template.
- The first entry of [`docs/ai-workflow.md`](ai-workflow.md).

M0 is done: [its entry in the AI workflow log](ai-workflow.md#m0-foundation) records how it was built.

**Done when:** CI is green on `main` with every required check, the app installs and shows an empty home screen, and the Claude Code setup is on `main`.

### M1 Launcher core and module system → v0.1.0

- Registers as a home app; onboarding asks to make it the default.
- Home and All apps as the design spec describes, with pin, unpin and reorder. The app list reacts to installs and removals, and pressing Home returns to the main page.
- Module system: the extension points in `:core:modules-api`, the module registry, the Modules group in Settings and the onboarding step that chooses modules.
- Design system: the Mono light and dark tokens, the type scale and the UI icons.
- Backup rules (section 5) and the Settings screen.

**Done when:** the maintainer has used it as the only launcher for a week without switching back, and the manual test checklist for home behaviour passes on one physical device and one emulator.

### M2 Screen time module → v0.2.0

- The Screen time module (section 3), with the onboarding step that explains and requests usage access.
- The daily snapshot in the module's database (sections 5 and 6).

**Done when:** the aggregation logic passes unit tests on synthetic event streams (unpaired events, sessions across midnight, reboot mid-session, time-zone change), and on the maintainer's phone today's total is within a few minutes of the system's Digital Wellbeing figure or the difference is explained in the docs.

### M3 Habits module → v0.3.0

- The Habits module (section 3): create, edit and archive habits, check-ins from Home, and the Habits screen.

**Done when:** completion-rate and goal logic passes unit tests, including week, month and year boundaries, daylight-saving and time-zone changes; Room migrations are tested; and the Habits screen scrolls smoothly with a full year of generated data.

### M4 Pause module → v0.4.0

- The Pause module (section 3). Apps are flagged in Settings or from the app list, and the countdown length is configurable.

**Done when:** the flow passes a Compose UI test, and a flagged app cannot be opened from this launcher without passing the pause.

### M5 Polish and launch → v1.0.0

- Complete onboarding. Accessibility pass: TalkBack, large fonts, contrast, 48 dp touch targets.
- Export and import of each module's data to a file.
- Signed release built by CI from a tag; APK and SHA-256 checksum attached to the GitHub Release.
- Final README (section 11) and `docs/ai-workflow.md`.
- Developer verification handled (section 10).

**Done when:** a person who has never seen the project can install the APK from the release page and finish onboarding without help.

### Later

- Modules: Gym, Next event (calendar), Steps, Wind down, and strong blocking, a module that uses Accessibility to also catch launches from notifications, recents and other apps. Strong blocking starts with a research spike on what it catches and what Google Play requires.
- Home: rearranging, resizing and configuring cards; glyphs on pinned apps; more palettes; an onboarding that turns modules on from the user's goals.
- Google Play listing (new personal developer accounts need a closed test with 12 testers for 14 days) and F-Droid.
- Spanish translation, widgets, notification filtering.

## 8. Quality bar

- **Tests where the logic is.** Usage aggregation, habit math and date handling have unit tests in the same pull request as the code. Each module's database has DAO and migration tests. Each module has at least one Compose UI test for its main flow.
- **CI is the gate.** Nothing merges with a red build. A ruleset on `main` enforces it for everyone: changes arrive only through squash-merged pull requests whose required checks, "Build, test and check" and "PR title", are green and up to date with `main`, so the history stays linear. The ruleset names these jobs, so renaming one in `.github/workflows` means updating the ruleset.
- **Small changes.** One slice of a milestone per issue, branch and pull request, reviewable in one sitting. The description follows the pull request template: what changed, why, and how it was verified. The title follows Conventional Commits, because squash merging makes it the commit on `main`; the "PR title" check fails when it does not.
- **Manual checks are written down.** Anything that needs a device (default home, usage access, package events, gestures) has steps in `docs/manual-tests.md`.
- **Permissions are a reviewed change.** CI fails on every pull request when the merged manifest of any variant requests a permission that `app/allowed-permissions.txt` does not list, so a permission that a library adds is caught in the pull request that brings it. Each entry says who needs it, and review weighs it like code. `INTERNET` and `QUERY_ALL_PACKAGES` always fail, in the test APKs too, whose other permissions need no entry, since a test APK never reaches users.
- **Accessibility is not a final pass only.** New screens ship with content descriptions and survive the largest font scale.

## 9. Working with Claude Code

**Loop for each slice of work**

1. Each slice is an issue in its milestone, with acceptance criteria.
2. In a fresh session, the maintainer runs `/slice <issue>`. Claude reads the issue and this brief, explores the code, and proposes a plan that the maintainer edits until it is what they would do. Every choice in it is a multiple-choice question to the maintainer, recommended option first, backed by the official documentation; once every question is answered, the plan is approved.
3. Claude creates the branch, implements with tests in the same change, runs `/check` and commits.
4. The maintainer runs `/ship`, which reviews the change with `/code-review`, a reviewer that did not see the conversation, following `REVIEW.md`. Claude fixes the findings the maintainer picks. On this public repository `/ship` only reviews; it does not push.
5. When the maintainer asks, Claude pushes the branch and opens the pull request, and fixes CI if it fails.
6. The maintainer reads the whole diff, tries the build on a device when the change needs it, and squash-merges.

**Ownership.** The maintainer decides scope, approves plans and merges. Suggested practice: in each milestone, the maintainer writes one small pure piece by hand (a function and its tests) and asks Claude to review it, instead of the other way around.

**Claude Code setup.** Shared configuration lives in the repository and is reviewed like code; personal configuration stays out. A rule that must always hold is enforced by CI, the ruleset on `main` or a permission rule, not only written down.

| File | Holds |
|---|---|
| `CLAUDE.md` | Commands, global rules and the workflow, loaded in every session. It stays under 200 lines, is pruned as the code starts answering the questions itself, and points to the brief and the design spec by path instead of importing them. |
| `.claude/rules/` | The naming rule, loaded in every session, and rules for Kotlin code, Gradle modules, docs and GitHub configuration, each loaded only when Claude works on the files it covers. |
| `.claude/skills/` | `/slice`, `/check` and `/adr`. A procedure becomes a skill once it is stable. |
| `.claude/settings.json` | Shared permissions. Allowed without asking: the Gradle commands in `CLAUDE.md` and `/check`, exactly as written, `git status`, and read-only `gh` commands; other read-only `git` commands rely on Claude Code's built-in read-only set. Always ask: force pushes, tag pushes, merges and `gh api` calls that write. Refused: Claude's file tools on `local.properties`, `keystore.properties` and keystores; Claude's file-editing tools on this file, whose changes the maintainer applies; `git tag` and `gh release create`. Hooks only for rules that can have no exceptions. |
| `REVIEW.md` | What code review treats as Important, what it skips, and the cap on nits. It is read from `main`, so a change to it applies from the next pull request on. |
| `CLAUDE.local.md`, `.claude/settings.local.json` | Personal preferences. Git-ignored. |

Permission rules are guardrails, not a sandbox. A shell command can still reach a file that the file tools cannot, and an allowed Gradle command runs whatever the build scripts contain, so a change to a build file gets the same review as code.

[`docs/ai-workflow.md`](ai-workflow.md) is a running log per milestone of what was delegated, what Claude got wrong and how it was caught, and what the maintainer decided. It is the raw material for section 11.

## 10. Releases and distribution

- **Channel:** GitHub Releases. Pre-releases for v0.x, a full release for v1.0.0.
- **Versioning:** semantic versions, a `versionCode` that always increases, and a `CHANGELOG.md` with user-visible changes.
- **Signing:** one release keystore, created once, kept out of the repository and backed up in two places. If it is lost, existing installs cannot be updated. CI signs from repository secrets.
- **Application ID:** permanent in practice. Changing it makes Android treat the app as a different one.
- **Developer verification:** Google is rolling out identity verification for developers of apps installed on certified Android devices, including apps installed outside Google Play. Per Google's published schedule it starts with installs from major app stores in a first group of countries on 30 September 2026, and is planned to cover all apps on certified devices worldwide in 2027. Once it applies, installing an APK from an unverified developer requires the user to complete a one-time "advanced flow" or to use ADB. As of November 2026 the Android Developer Console lists a free limited-distribution account (no government ID, up to 20 devices) and a full-distribution account (US$25, identity verification). Check the current rules before v1.0.0 (section 12).

## 11. Showcase plan

The project supports two claims: "I can build Android software" and "I can direct an AI coding agent". Everything below is evidence for one or the other.

**The repository is the portfolio piece.** The README has, in this order: what the app is in one line, a short screen recording, the feature list, the privacy statement (no `INTERNET` permission), how to install, how to build from source, the architecture in ten lines with links to the ADRs, and a "How this was built" section linking to `docs/ai-workflow.md`.

**LinkedIn**

- Add the project to the profile's Projects section at v0.1.0, and update it at v1.0.0.
- One post per release. Each has one screen recording, one engineering problem and how it was solved, and one thing learned about working with Claude Code.

| When | Anchor |
|---|---|
| Kickoff | The design spec and this brief: planning before code. |
| v0.1.0 | What a launcher is on Android, and living with your own for a week. |
| v0.2.0 | Turning raw usage events into a trustworthy number; testing with synthetic streams. |
| v0.3.0 | The habit grid and why date math is harder than it looks. |
| v1.0.0 | Demo video, what worked and what did not with an AI agent, and the numbers. |

- Capture as you go: a recording per milestone, counts (pull requests, tests, sessions), and mistakes caught in review.
- State the division of labour plainly: what Claude wrote, what the maintainer decided and reviewed. Commits keep their `Co-Authored-By` trailer.

## 12. Open questions

Only what is still undecided. When a question is closed, move the answer to the section or document that owns it and delete the row.

| Question | Needed by | Proposal |
|---|---|---|
| Navigation library | M1 | — |
| Bundling Inter and Material Symbols Rounded, with their license texts | M1 | Yes: both licenses allow it. |
| Design tokens still missing (subtle fill, divider, grouped-list surface, disabled text) and type styles for the 40, 120, 32, 20 and 12 sp text, including a light weight | Before the M2 to M4 screens | — |
| Does this launcher's own foreground time count as screen time? | M2 | No: report time spent in other apps. |
| How an amount is entered from Home; whether the period in progress counts toward the rate; how an amount habit shows met versus partial without relying on color alone | M3 | — |
| Developer verification account type | Before v1.0.0 | Limited distribution while testing; decide on full distribution for the public release. |
| How the app is offered on Google Play: free, paid, or with paid modules. In-app purchases need Google's Play Billing Library, which is not open source (section 5); a paid app needs no library | Before a Google Play listing | — |
| Whether the name works for a store listing: "Tengwar" is the name of the script Tolkien invented, so check for trademark conflicts first | Before a Google Play listing | — |
| Language of the LinkedIn posts: Spanish, English or both | First post | Maintainer's call. |

## 13. Risks

| Risk | Mitigation |
|---|---|
| Usage numbers disagree with Digital Wellbeing and users distrust them | One documented method, synthetic-stream tests, and an explanation of known differences. |
| The background snapshot is delayed or killed by the device maker's battery rules | Idempotent snapshot with backfill, and catch-up whenever the launcher is in the foreground. |
| A crash in the launcher leaves the user without a home screen | Keep startup minimal, guard platform calls, draw module cards from data so a failing module cannot take Home down, and test on a low-end device. |
| The module contract does not fit later modules | It is internal, so it can change between versions, and it is designed against the planned modules. |
| Scope creep toward blocking | Strong blocking is a module after v1. |
| Sideloading gets harder as developer verification expands | Register before the public release (section 10). |
| The signing key is lost | Two backups, documented in a private note, never in the repo. |
| Merged code the maintainer cannot explain | Principle 5 and the review loop in section 9. |

## 14. References

- Claude Code: [best practices](https://code.claude.com/docs/en/best-practices), [how Claude remembers your project](https://code.claude.com/docs/en/memory), [desktop quickstart](https://code.claude.com/docs/en/desktop-quickstart), [skills](https://code.claude.com/docs/en/skills), [permissions](https://code.claude.com/docs/en/permissions)
- Android: [app modularization](https://developer.android.com/topic/modularization), [package visibility](https://developer.android.com/training/package-visibility/declaring), [UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager), [UsageEvents.Event](https://developer.android.com/reference/android/app/usage/UsageEvents.Event), [RoleManager](https://developer.android.com/reference/android/app/role/RoleManager)
- Distribution: [Android developer verification](https://support.google.com/android-developer-console/answer/16561738), [verification guides](https://developer.android.com/developer-verification/guides)
