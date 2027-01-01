# Project brief

**Minimalist Android launcher with on-device modules for screen time, habits and a pause before opening apps.**

Last changed: 1 January 2027.

This brief says what we are building, why, and in what order. Each topic has one owner, in the table below, and other documents link to it instead of restating it. Documents state only current decisions; git history keeps the earlier ones. The [AI workflow log](ai-workflow.md) is the exception: each entry records its milestone as it happened.

| Document | Owns |
|---|---|
| This brief | Goals, principles, scope, technical decisions, platform notes and calculation rules, roadmap, quality bar, releases and open questions |
| [Design spec](design/README.md) | Look and behavior: tokens, components, screens, copy and accessibility |
| [Decision records](decisions/) | The context and consequences of the technical decisions (ADRs), and how each check works |
| [`CLAUDE.md`](../CLAUDE.md) and [`.claude/`](../.claude/) | Commands, working rules, skills and shared permissions for Claude Code |
| [`REVIEW.md`](../REVIEW.md) | What code review treats as important |
| [`CONTRIBUTING.md`](../CONTRIBUTING.md) | Issues, branches, pull requests, the ruleset on `main`, and who can contribute code |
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
2. **Least access.** The core requests no runtime permission and no special access, only the install-time permissions that its own features need, such as the one to uninstall an app. A signature permission that a library defines for the app's own components, such as androidx.core's, gives no access, so the core may request it too. Each module asks for the access it needs only when the user turns it on, and still works, in reduced form, without it. Special access (usage access, Accessibility, notification access) is allowed for the modules that need it, each one covered by an ADR before it is added. In v1, only Screen time uses one: usage access.
3. **Calm.** Text first. Where icons appear, they are monochrome line glyphs in one style, drawn for this app. No app icon artwork, no badges, and no notifications asking the user to come back.
4. **Honest numbers.** How screen time and habit rates are calculated is written down in section 6 and unit-tested. Where our number can differ from the system's, we say why.
5. **Original and readable.** Written from scratch, with conventional solutions over clever ones. The maintainer can explain every change that is merged.

## 3. Scope of v1

**Core**, always on:

- **Home:** clock, date, the cards of the modules that are on, and up to five pinned apps as text. Works as the default home app.
- **All apps:** an alphabetical list of every launchable app except this one, with search.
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

The ADRs in `docs/decisions/` hold the context and consequences, one per area, and a change to a row here updates the ADR of its area. A decision without an ADR goes into the ADR of its area when it is implemented; a new ADR is only for an area that has none, and a row that explains its decision in full needs no ADR.

| Area | Decision | Why |
|---|---|---|
| Language and UI | Kotlin, Jetpack Compose with Material 3, single activity | The current standard for new Android apps. |
| SDK levels | Minimum 29 (Android 10), target 37 (Android 17), compile 37.1 ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | `RoleManager`, which makes the app the default home app, arrived in API 29. Target and compile follow the latest stable release. |
| Architecture | A core plus modules the user turns on, one Gradle module each, plugged in through extension points; Home cards are data that the core draws ([ADR-0001](decisions/0001-core-and-modules.md)) | New modules arrive without changing the core, and a failing module cannot take Home down. |
| State | ViewModel and StateFlow, unidirectional data flow, coroutines and Flow | Conventional and easy to test. |
| Dependency injection | Hilt with KSP, with multibindings for the extension points ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | The standard on Android. |
| Navigation | Navigation 3: one back stack that the app owns as state, and each module adds its screens as entry builders bound into a Hilt set ([ADR-0001](decisions/0001-core-and-modules.md)) | Built for Compose, and its official guide to modular apps adds screens this way, so the core never refers to a module. |
| Persistence | One Room database and one DataStore per module, and one DataStore for the core ([ADR-0001](decisions/0001-core-and-modules.md)) | Each module's data is migrated, exported and cleared on its own. |
| Backup | App data is excluded from cloud backup; device-to-device transfer is kept. Export and import (M6) cover the rest | Data leaves the phone only when the user moves it. |
| Background work | WorkManager for the daily usage snapshot, plus a catch-up whenever the launcher comes to the foreground | Background jobs can be delayed; a launcher is in the foreground many times a day. |
| Platform access | Behind small interfaces: installed apps (`LauncherApps`), usage events (`UsageStatsManager`), clock and time zone | Keeps aggregation and date logic testable on the JVM. |
| App visibility | `<queries>` with a `MAIN`/`LAUNCHER` intent; no `QUERY_ALL_PACKAGES` | The least package visibility that lists every launchable app. |
| Dependencies | Open-source only, in the Gradle version catalog; no Google Play services, analytics, crash reporting or ads SDKs. The build checks every library's license against an allowlist ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | Follows from principle 1 and keeps F-Droid possible. |
| Dependency updates | Dependabot, monthly, for the pinned GitHub Actions and the Gradle version catalog and wrapper ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | Pinned versions stay current, and each update goes through CI and review like any other change. |
| Static analysis | Kotlin and Android Lint warnings fail the build; ktlint with Compose Rules formats and checks the Kotlin of every project ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | A warning is fixed in the pull request that causes it, and style never comes up in review. |
| Build | Gradle Kotlin DSL, a version catalog, convention plugins in `build-logic` and a settings plugin in `build-logic-settings`; Java and Kotlin compile for Java 11; R8 optimizes the whole release build ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)) | Shared configuration comes from one place, every project gets the boundary and formatting checks, and versions come from current stable releases. |

## 6. Platform notes and calculation rules

**Launcher**

- The activity declares the `HOME` and `DEFAULT` categories. Asking to become the default goes through `RoleManager` with `ROLE_HOME`. Android then starts another activity for Home; the one that asked stays in Recents and gets the answer only when the user returns to it.
- The activity is `singleTask`: pressing Home while the launcher is showing delivers a new intent to it and closes what the app opened in the same task. Return to the main page. From another app the same intent arrives, and if Android has to create the activity again, it arrives before the activity has content.
- When the phone turns or its screen changes size, the activity isn't created again (`configChanges`), so the keyboard and the cursor of a search stay as they were. Android [recommends this](https://developer.android.com/guide/topics/resources/runtime-changes#restrict-activity) for apps made only with Compose, which lays the screen out again by itself. Other changes, such as the dark theme or the text size, still create it again.
- Back does nothing on the main page of the home app (design spec, 4.1). The activity asks `RoleManager` whether the app holds the home role each time it resumes, because the user can choose another home app while the activity stays alive. `enableOnBackInvokedCallback` turns predictive back on from Android 13; without it, apps get it only from Android 16.
- `LauncherApps` lists the apps of the user and of their other profiles, such as the work one. The list follows installs, removals and updates (`LauncherApps.Callback`), profiles that come and go (`ACTION_PROFILE_ADDED` and `ACTION_PROFILE_REMOVED` from Android 14, and only the work profile's own broadcasts before it) and the phone's languages, without a restart.
- Android names the type of a profile only from Android 15 (`LauncherUserInfo`). Before it, the work profile is the one whose apps Android gives a badge in their names (`getUserBadgedLabel`). Android 12 to 14 can badge cloned apps too, so there they pass for work apps.
- The apps of a paused work profile stay in the list, and so do archived apps, from Android 15. When one is opened, Android offers to turn the profile back on or to restore the app.
- The launcher process is restarted often, and `stateNotNeeded` lets Android restart Home in place. Keep startup light: nothing slow on the main thread, and no loading state when returning home. In debug builds, StrictMode logs disk and network access on the main thread.
- Home's swipes compete with the system gestures: with gesture navigation, a swipe right from the left edge is Back, and a swipe up from the bottom edge is Home. Respect the system gesture insets.

**Clock**

- Home's clock moves at the start of each minute while Home is on screen. Like Android's `TextClock`, it also redraws at once when the time is set (`ACTION_TIME_CHANGED`), the time zone changes (`ACTION_TIMEZONE_CHANGED`) or the 24-hour setting changes (`Settings.System.TIME_12_24`), and when the language changes (`ACTION_LOCALE_CHANGED`), which can change the 24-hour format. `DeviceClock` in `:core:platform` hides these.
- The time and the date follow the 24-hour setting and the patterns of the device's language (`DateFormat.getBestDateTimePattern`). ICU formats them, so they use the language's own digits.
- Tapping the clock sends `AlarmClock.ACTION_SHOW_ALARMS`. AOSP's DeskClock opens it only for apps that hold `SET_ALARM`, an install-time permission, so the core requests it.
- Tapping the date opens the calendar at the current time (`ACTION_VIEW` on `content://com.android.calendar/time/` plus the time in milliseconds, as the Calendar Provider guide shows), or the calendar app's main screen when no app opens a time (`Intent.makeMainSelectorActivity` with `CATEGORY_APP_CALENDAR`). Both open in a task of their own, and nothing happens when no app handles them.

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
| M5 Brand and design | v0.5.0 | estimated after M1 |
| M6 Polish and launch | v1.0.0 | 1 to 2 weeks |

The figures assume about 10 hours a week from someone who already programs. Re-estimate after M1, when there is real data on pace. Current status: **M0 done; M1 in progress.**

### M0 Foundation

Done: [its entry in the AI workflow log](ai-workflow.md#m0-foundation) records what it built and how.

### M1 Launcher core and module system → v0.1.0

Its slices are issues #26 to #39 in the [M1 milestone](https://github.com/ivandietta/tengwar-minimal/milestone/2).

- Design system: the Mono light and dark tokens, the type scale in Inter, the app's own UI icons, and the app icon.
- A home app that onboarding makes the default, and that returns to Home's main page when Home is pressed.
- Home as the design spec describes: the clock and date, which open the alarms and the calendar, and up to five pinned apps that can be reordered.
- All apps: every launchable app, kept current through installs, removals and updates, with search and each app's menu (Pin, App info, Uninstall).
- Module system: the extension points in `:core:modules-api`, the module registry, and Home cards drawn from their models.
- Settings, with the Modules group, the open-source licenses screen, and onboarding with the step that chooses modules.
- Backup rules (section 5).
- The release workflow: a pushed tag makes CI build, sign and publish the release (section 10).

**Done when:** the maintainer has used it as the only launcher for a week without switching back; `docs/manual-tests.md` passes on the maintainer's phone and on an API 29 emulator; CI is green on `main`; the release workflow has published v0.1.0; and the AI workflow log has the M1 entry.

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

### M5 Brand and design → v0.5.0

- Brand: check whether the name works for a store listing (section 12), then review the name, the app icon, the palette and the type together.
- A design review of every screen, applied through the design system's tokens and components.
- Planned in detail, and its effort estimated, when it starts.

**Done when:** the maintainer has approved the brand and the design, and every screen uses them.

### M6 Polish and launch → v1.0.0

- Complete onboarding. Accessibility pass: TalkBack, large fonts, contrast, 48 dp touch targets.
- Export and import of each module's data to a file.
- Final README (section 11) and `docs/ai-workflow.md`.
- Developer verification handled (section 10).

**Done when:** a person who has never seen the project can install the APK from the release page and finish onboarding without help.

### Later

- Modules: Gym, Next event (calendar), Steps, Wind down, and strong blocking, a module that uses Accessibility to also catch launches from notifications, recents and other apps. Strong blocking starts with a research spike on what it catches and what Google Play requires.
- Home: rearranging, resizing and configuring cards; glyphs on pinned apps; more palettes; an onboarding that turns modules on from the user's goals.
- Private space (Android 15 and later): listing its apps needs the `ACCESS_HIDDEN_PROFILES` permission and the home role.
- Google Play listing (new personal developer accounts need a closed test with 12 testers for 14 days) and F-Droid.
- Spanish translation, widgets, notification filtering.

## 8. Quality bar

- **Tests where the logic is.** Usage aggregation, habit math and date handling have unit tests in the same pull request as the code. Each module's database has DAO and migration tests. Each module has at least one Compose UI test for its main flow. Compose UI tests run on Robolectric with the unit tests, so CI runs them on every pull request; what needs the real system UI is checked on a device.
- **CI is the gate.** Nothing merges with a red build: the ruleset on `main` requires the checks of every pull request, for everyone ([CONTRIBUTING.md](../CONTRIBUTING.md)).
- **Small changes.** One slice of a milestone per issue, branch and pull request, reviewable in one sitting, with the title and description that [CONTRIBUTING.md](../CONTRIBUTING.md) asks for.
- **Manual checks are written down.** Anything that needs a device (default home, usage access, package events, gestures) has steps in `docs/manual-tests.md`.
- **Permissions are a reviewed change.** CI fails when the app requests a permission, a library's included, that `app/allowed-permissions.txt` does not list, and review weighs each entry like code ([ADR-0002](decisions/0002-build-logic-and-quality-gates.md)).
- **Accessibility is not a final pass only.** New screens ship with content descriptions and survive the largest font scale.

## 9. Working with Claude Code

**Loop for each slice of work**

1. Each slice is an issue in its milestone, with acceptance criteria.
2. In a fresh session, the maintainer runs `/slice <issue>`, and Claude proposes a plan whose every choice is a multiple-choice question; once all are answered, the plan is approved. The design spec is a starting point: each slice reconsiders the comfort, look and flow of its screens, and decides them on an interactive sketch before any Compose is written, unless the change is as small as a color or a text.
3. Claude implements it on the slice's branch, with tests, runs `/check`, tries what shows on screen on the emulator with `/run-tengwar-minimal`, and commits.
4. Claude runs `/review-branch` once: a subagent that did not write the change reviews the branch with `/code-review`, which follows `REVIEW.md`. From the session it gets at most the maintainer's messages and Claude's questions with their answers. Claude checks the findings and fixes the ones the maintainer picks; the fixes get another review only if the maintainer asks for one.
5. When the maintainer asks, Claude pushes the branch, opens the pull request and fixes CI if it fails.
6. The maintainer reads the whole diff, tries the build on a device when the change needs it, and squash-merges.

**Ownership.** The maintainer decides scope, approves plans and merges.

**Claude Code setup.** Shared configuration lives in the repository and is reviewed like code; personal configuration stays out. A rule that must always hold is enforced by CI, the ruleset on `main` or a permission rule, not only written down.

| File | Holds |
|---|---|
| `CLAUDE.md` | Commands, global rules and the workflow, loaded in every session, and pruned as the code starts answering its questions. |
| `.claude/rules/` | Naming, loaded in every session, and Kotlin code, Gradle modules, docs and GitHub configuration, each loaded when Claude works on the files it covers. |
| `.claude/skills/` | `/slice`, `/check`, `/run-tengwar-minimal`, `/review-branch` and `/adr`. A procedure becomes a skill once it is stable. |
| `.claude/agents/` | `branch-reviewer`, the subagent that `/review-branch` starts. It has no file-editing tools. |
| `.claude/settings.json` | Shared permissions. Allowed: the Gradle commands in `CLAUDE.md` and `/check`, exactly as written, `git status` and read-only `gh` commands; other read-only `git` commands rely on Claude Code's built-in read-only set. Asked: force pushes, tag pushes, merges and `gh api` writes. Refused: Claude's file tools on `local.properties`, `keystore.properties` and keystores, its file-editing tools on this file, which the maintainer changes, and `git tag` and `gh release create`. Hooks only for rules that can have no exceptions. |
| `REVIEW.md` | What code review treats as Important, what it skips, and the cap on nits. It is read from `main`, so a change to it applies from the next pull request on. |
| `CLAUDE.local.md`, `.claude/settings.local.json` | Personal preferences. Git-ignored. |

Permission rules are guardrails, not a sandbox: a shell command can reach a file that the file tools cannot, and an allowed Gradle command runs whatever the build scripts contain, so a build file gets the same review as code.

The [AI workflow log](ai-workflow.md) is the raw material for section 11.

## 10. Releases and distribution

- **Channel:** GitHub Releases. Pre-releases for v0.x, a full release for v1.0.0.
- **Versioning:** semantic versions, a `versionCode` that always increases, and a `CHANGELOG.md` with user-visible changes.
- **Signing:** one release keystore, created once, kept out of the repository and backed up in two places. If it is lost, existing installs cannot be updated. From v0.1.0, a pushed tag makes CI build the release, sign it from repository secrets, check that its certificate is the release key's, and publish it with its SHA-256 checksum. A release build made without that key is signed with the debug key, only so that it can be installed and tested; whoever installed one could not update to a published release.
- **Application ID:** permanent in practice. Changing it makes Android treat the app as a different one.
- **Developer verification:** [Google's developer verification](https://support.google.com/android-developer-console/answer/16561738) is rolling out from September 2026 and is planned to cover every app on certified devices worldwide in 2027, sideloaded ones included; an APK from an unverified developer then needs a one-time "advanced flow" or ADB to install. A limited-distribution account is free (up to 20 devices) and a full one costs US$25; check the rules again before v1.0.0 (section 12).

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
| Design tokens still missing (subtle fill) and type styles for the 40 and 120 sp text, including a light weight | The M2 to M4 screens | — |
| Does this launcher's own foreground time count as screen time? | M2 | No: report time spent in other apps. |
| How an amount is entered from Home; whether the period in progress counts toward the rate; how an amount habit shows met versus partial without relying on color alone | M3 | — |
| Developer verification account type | Before v1.0.0 | Limited distribution while testing; decide on full distribution for the public release. |
| How the app is offered on Google Play: free, paid, or with paid modules. In-app purchases need Google's Play Billing Library, which is not open source (section 5); a paid app needs no library | Before a Google Play listing | — |
| Whether the name works for a store listing: "Tengwar" is the name of the script Tolkien invented, so check for trademark conflicts first | M5 | — |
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

- Claude Code: [best practices](https://code.claude.com/docs/en/best-practices), [how Claude remembers your project](https://code.claude.com/docs/en/memory), [desktop quickstart](https://code.claude.com/docs/en/desktop-quickstart), [skills](https://code.claude.com/docs/en/skills), [subagents](https://code.claude.com/docs/en/sub-agents), [local code review](https://code.claude.com/docs/en/code-review-local), [permissions](https://code.claude.com/docs/en/permissions)
- Android: [Android CLI](https://developer.android.com/tools/agents/android-cli), [app modularization](https://developer.android.com/topic/modularization), [package visibility](https://developer.android.com/training/package-visibility/declaring), [UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager), [UsageEvents.Event](https://developer.android.com/reference/android/app/usage/UsageEvents.Event), [RoleManager](https://developer.android.com/reference/android/app/role/RoleManager)
- Distribution: [Android developer verification](https://support.google.com/android-developer-console/answer/16561738), [verification guides](https://developer.android.com/developer-verification/guides)
