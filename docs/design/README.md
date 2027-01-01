# Design spec

How Tengwar Minimal looks and behaves: tokens, components, screens, copy and accessibility. Scope, technical decisions and calculation rules are in [the brief](../project-brief.md). Tokens and styles not listed here are undecided; they are tracked in section 12 of the brief.

## How to use this file

- This design is a starting point: each slice reconsiders it (brief, section 9).
- Read the section for the screen you are building and open its image in `screens/` (names in section 4). Where an image and this file disagree, this file wins.
- Sizes come from frames of 412 × 915 dp: 1 px on the canvas is 1 dp. Text sizes are sp.
- Colors are tokens. No hex values in UI code: a new palette must only touch the theme.
- Screens marked **wireframe** were drawn in grayscale with Roboto. Their structure and behavior are the spec; their colors and type come from the tokens and type scale below.

## 1. Direction

- **Home:** large clock and date at the top, the cards of the modules that are on, and pinned apps as large text at the bottom, within thumb reach. The card order is fixed.
- **Palette:** Mono, light and dark, following the system theme. No dynamic color.
- **Type:** Inter, bundled in the APK as its variable font, with its license text (OFL-1.1). No downloadable fonts: the Google Fonts provider depends on Google Play services.
- **Icons:** for the UI only (back, add, clear, arrows, chevrons, the pause mark). The app's own line glyphs, drawn as vector drawables: monochrome, 24 dp, about 1.75 dp stroke, round caps and joins. No icon set.
- **App icon:** the maintainer's mark, one open stroke on a 4 × 4 grid that ends in a solid node, in Mono: #0D0D0D on #F2F2F2 in both themes. It is 44 dp wide with a 6.5 dp stroke, inside the 66 dp safe zone, with its square at the centre so that both far corners clear a round mask by the same margin. That is under the 48 dp logo of Android's guide, to leave room inside the mask; the heavier stroke keeps it legible. Adaptive, with a monochrome layer for themed icons. M5 reviews it with the rest of the brand.
- **Launch:** the window and the splash screen fill with `background`, so the app opens without a flash. From Android 12 the splash screen shows the bare mark in `onBackground`.
- **Edge to edge:** the app draws behind the system bars. Pad with window insets; the top offsets in the frames include the status bar and must not be hard-coded.

## 2. Tokens

### 2.1 Colors

| Role | Used for |
|---|---|
| `background` | Screen background |
| `onBackground` | Small text on the background (weekday, body text) and the fill of primary buttons |
| `display` | Large text on the background: the clock and pinned app names |
| `muted` | Secondary text on the background (date, hints, the results after the best match) and the pause mark |
| `disabled` | Text of a control that can't be used yet, such as "Open anyway in 3 s" |
| `groupSurface` | Groups of rows in Settings, the search field, and the fill of a disabled primary button |
| `card1`, `onCard1`, `card1Muted` | Screen time card: fill, value, label |
| `card2`, `onCard2`, `card2Muted` | Unlocks card |
| `card3`, `onCard3`, `card3Muted` | Habits card |
| `chartBar`, `chartBarToday` | Mini 7-day bars in the screen time card |
| `habitDone` | Filled habit square |
| `habitPending` | Outline of a pending or automatic habit square |

Primary buttons (Pause, onboarding) are filled with `onBackground` and use `background` for their text.

| Role | Light | Dark |
|---|---|---|
| `background` | #F2F2F2 | #000000 |
| `onBackground`, `display` | #0D0D0D | #FFFFFF |
| `muted` | #666666 | #A3A3A3 |
| `disabled` | #8A8A8A | #6B6B6B |
| `groupSurface` | #FFFFFF | #161616 |
| `card1`, `card2`, `card3` | #FFFFFF | #161616 |
| `onCard1`, `onCard2`, `onCard3` | #0D0D0D | #FFFFFF |
| `card1Muted`, `card2Muted`, `card3Muted` | #666666 | #A3A3A3 |
| `chartBar` | #8F8F8F | #6B6B6B |
| `chartBarToday` | #0D0D0D | #FFFFFF |
| `habitDone` | #0D0D0D | #FFFFFF |
| `habitPending` | #8F8F8F | #6B6B6B |

**Contrast rules.** Every pair above meets them, and any new color must too:
- Small text: at least 4.5:1 against what is behind it.
- Large text (24 sp and up, or 18.66 sp bold and up; here the clock and pinned app names): at least 3:1.
- Bars, outlines and habit squares: at least 3:1 against their card.
- Disabled text: at least 3:1 against what is behind it. WCAG exempts the text of inactive controls; this keeps it legible.

A unit test in `:core:design-system` checks every pair. Lists have no divider color: rows are set apart by spacing and by `groupSurface`.

### 2.2 Type scale (Inter)

| Style | Size / line height | Weight | Tracking | Used for |
|---|---|---|---|---|
| clock | 84 / 88 sp | 600 | −3 sp | Home clock |
| date | 17 / 24 sp | 600 | 0 | Weekday (`onBackground`) and date (`muted`) |
| cardLabel | 14 / 20 sp | 500 | 0 | "Screen time", "Unlocks", "2 of 3 done" |
| cardValue | 26 / 32 sp | 700 | −0.5 sp | "1 h 52 m", "23" |
| cardTitle | 17 / 24 sp | 600 | 0 | "Today" |
| habitLabel | 13 / 16 sp | 500 | 0 | Labels under habit squares |
| pinnedApp | 26 / 32 sp | 500 | −0.3 sp | Pinned app names |
| hint | 13 / 20 sp | 500 | 0 | Gesture hints |
| screenTitle | 22 / 28 sp | 600 | 0 | Titles of secondary screens |
| body | 16 / 24 sp | 400 | 0 | Body text, list rows |
| supporting | 14 / 20 sp | 400 | 0 | Secondary text in lists |
| onboardingTitle | 32 / 40 sp | 600 | −0.5 sp | Onboarding step titles |
| appListItem | 20 / 28 sp | 400; 600 for the best match of a search | 0 | Rows of All apps, and its search field |
| tag | 12 / 16 sp | 500 | 0 | The "Work" and "Clone" tags |

Inter's optical size (the variable font's `opsz` axis, 14 to 32) follows the text size, as CSS's `font-optical-sizing: auto` does: large text such as the clock gets Inter's display design.

Tracking is given at the style's size, and code keeps it as a share of the size (em). As the font scale rises, Compose grows large text less than small text, on every Android version, so tracking in sp would crowd the clock's digits at the largest font scale. The clock stays near 86 dp even at 200%, so the widest time fits on one line on a 320 dp screen.

The canvas uses fixed card heights. In code, use minimum heights and let text wrap or ellipsize, so the largest font scale still fits.

### 2.3 Shape, spacing and touch

- Card corner radius 24 dp. Pill buttons: 56 dp tall, fully rounded.
- Home: horizontal margin of 16 dp for cards and 24 dp for text (16 + 8); 20 dp from the clock to the cards; 12 dp between cards.
- Stat card: minimum height 116 dp; padding 16 dp vertical and 18 dp horizontal; label at the top, value at the bottom.
- Habits card: padding 14 dp at the top, 18 dp at the sides, 8 dp at the bottom.
- Touch targets are at least 48 dp. Habit buttons are 72 × 76 dp; pinned app rows and gesture hints are 48 dp.

## 3. Components

**Buttons.** The primary button is a pill (2.3), filled with `onBackground`, with its text in `background`. The secondary button is text only, in `onBackground`. While disabled, both show their text in `disabled`, and the primary is filled with `groupSurface`. Screens use the design system's buttons, never Material's directly: Material draws disabled text at 38 % opacity, below the contrast rule for disabled text.

**StatCard.** A label, a value and optional MiniBars; the whole card is one click target. Screen time and unlocks both open Usage. Content description example: "Screen time today 1 h 52 m. Open usage".

**MiniBars.** 7 bars (the 6 previous days and today), 4 dp wide, 3 dp apart, up to 20 dp tall, 2 dp corner radius. Today uses `chartBarToday`, the rest `chartBar`. Hidden from TalkBack, since the card's description carries the number.

**HabitsTodayCard.** A header row of at least 32 dp, with "Today" on the left and "2 of 3 done" on the right; tapping the header opens Habits. The count includes manual habits only. Below it, a row of HabitSquares; the first one lines up with the card's text edge.

**HabitSquare.** A 36 dp square with a 13 sp label below, inside a 72 × 76 dp button.
- Done: filled with `habitDone`. Pending: a 2 dp outline in `habitPending`.
- Automatic habit, such as "under 2 h of screen time": a 2 dp dashed outline. Not clickable, because it checks itself.
- Amount habit, such as "8 glasses": the fill grows more intense as the day's amount gets closer to the goal.
- One tap checks in a manual habit.
- TalkBack: "Read 20 pages, done today" or "Read 20 pages, not done yet", with the toggle state exposed.

**PinnedAppRow.** The app name in the `pinnedApp` style and `display` color. Apps flagged for the pause show a pause mark after the name: two vertical bars, 14 dp, `muted`, with the content description "Instagram, opens after a pause". Up to 5 rows.

**SearchField.** A pill as tall as the buttons (2.3), filled with `groupSurface`, with its text in `onBackground` and its hint in `muted`. While there is text, a cross in `muted` at the end deletes it and opens the keyboard. TalkBack: "Search apps" for the field and "Clear search" for the cross.

**GestureHint.** "Swipe up for apps" with an up arrow, and "Swipe right for habits" with a right arrow while the Habits module is on; `hint` style, `muted`. A hint can be tapped while it shows, and it disappears once its gesture has been used.

## 4. Screens

Screen images go in `screens/` with these names:

| Canvas frame | File |
|---|---|
| Home B · tarjetas | `home.png` |
| Home B · oscuro | `home-dark.png` |
| Home · sin acceso de uso ni hábitos | `home-no-access.png` |
| Todas las apps | `all-apps.png` |
| Uso | `usage.png` |
| Hábitos | `habits.png` |
| Pausa | `pause.png` |
| Ajustes | `settings.png` |
| Onboarding · paso 3 de 5 | `onboarding-usage-access.png` |

### 4.1 Home (`home.png`)

Top to bottom: clock, date, module cards, flexible space, pinned apps, gesture hints.

- Cards, in this order: Screen time (screen time and unlocks), then Habits. A module that is off shows no card and leaves no placeholder.
- Swipe up opens All apps. Swipe right opens Habits, which sits to the left of Home, while the module is on. The Home button returns to Home's main page. Back on Home does nothing while Tengwar is the home app; when it is not, Back leaves the app.
- The clock shows hours and minutes in the device's 24-hour or 12-hour format; the 12-hour clock leaves out AM and PM, as the status bar does. The date shows the weekday, then the month and the day, in the device's language and order: "Tuesday December 1" in US English, "martes 1 de diciembre" in Spanish.
- Tapping the clock opens the alarms in the clock app, and tapping the date opens the calendar. A long press on empty space opens Settings.
- TalkBack reads the clock as the whole time, with AM or PM in the 12-hour format, and the date as shown. Their action labels are "Open alarms" and "Open calendar".
- A long press on a pinned app opens its menu (4.2), with Move up and Move down added.
- TalkBack: Home always offers the actions "All apps", "Habits" (while that module is on) and "Settings".
- Screen time on, without usage access (`home-no-access.png`): one line, "Screen time is off · Turn on"; "Turn on" opens the usage-access step. Never a notification.
- Habits on, with no habits yet: one line, "No habits yet · Add one".
- No pinned apps: nothing is drawn.

### 4.2 All apps (`all-apps.png`, wireframe)

- Alphabetical text list, 48 dp rows, 20 sp. No alphabetical index. Tengwar Minimal itself is not in it.
- The search field, with the hint "Search apps", is at the bottom, right above the keyboard, so that one hand reaches it and its results. It is 8 dp from the edges, which lines its text up with the names. Where the list meets it, the list fades into the background (40 dp), until the last row comes into view.
- The keyboard opens with the screen. It closes when the list scrolls and when the user leaves, for an app or for Home, and it is still closed when they come back.
- A search finds the apps with the text in their name, and ignores case, accents, spaces and punctuation: "wifi" finds "Wi-Fi Analyzer". The names that start with the text come first, then the ones where a word does, and then the rest, each group in alphabetical order.
- The results go up from the field, so the best match is always next to it. It is in semibold and the others in `muted`, because it is the one that the keyboard's Go key, an arrow, opens. When there are none, "No apps found" takes its place.
- Work-profile apps carry a "Work" tag, and cloned apps a "Clone" tag: 12 sp, 1 dp outline, 4 dp radius. Of the apps with the same name, the user's own goes first, then the clone, then the work one.
- The screen slides up over Home, and back down when it closes, in 250 ms; from Android 14, the back gesture drags it down. After opening an app, Back returns to the list where it was, and the Home button to Home, which shows at once.
- Apps flagged for the pause show the pause mark and open the Pause screen.
- A "Tengwar settings" entry opens Settings.
- Long-press menu (not drawn): Pin to Home or Unpin, Pause before opening (while the Pause module is on), App info, Uninstall.

### 4.3 Usage, from the Screen time module (`usage.png`, wireframe)

- Top bar: back and "Usage".
- Today: the "Today" label, the total at 40 sp light, and "23 unlocks · since 00:00".
- Last 7 days: a header with the average ("Average 2 h 13 m"), a bar chart 96 dp tall with 7 bars 24 dp wide, a dashed average line, today's bar in `chartBarToday` and the others in `chartBar`, and day labels below (Wed … Today). The average is calculated as section 6 of the brief describes.
- Today by app: name and time per row, with a thin 4 dp proportional bar below, and the pause mark on flagged apps.
- A "How is this counted?" link to the explanation.
- Without usage access: an explanation and a button to the system screen (not drawn).

### 4.4 Habits, from the Habits module (`habits.png`, wireframe)

- Header "Habits" with a "New habit" button, and the subtitle "Today 2 of 3 done · last 26 weeks".
- One block per habit: the name and its completion rate on one line; the goal below it ("Every day", "Mon, Wed, Fri", "3 times a week", "2 times a month", "8 glasses a day", "Automatic, every day"); then a grid of the last 26 weeks, with weeks as columns and Monday to Sunday as rows, 9 dp square cells, 3 dp apart. The rate is calculated as section 6 of the brief describes.
- Cell states: done (filled), missed (subtle fill), none (empty: before the habit existed, or no data), future (empty), today (outlined). Amount habits fill more intensely as the day's amount gets closer to the goal.
- TalkBack reads each block as one summary (name, rate, today's state); the cells are hidden.
- Archived habits: a link at the end of the list.
- Not drawn: creating and editing a habit, and the year detail.

### 4.5 Pause, from the Pause module (`pause.png`, wireframe)

- The app name at 40 sp; below it, "Opened 6 times today · 19 m". Without usage access: "Opened 6 times from Tengwar today", as counted by the launcher.
- Countdown: the number at 120 sp light and a 4 dp progress bar. 5 s by default, configurable.
- "Still to do today" and one pending habit, the first in the user's order, while the Habits module is on.
- Primary action "Go back" (pill). Secondary "Open anyway in 3 s", disabled until the countdown ends, then "Open anyway".
- This screen does not mention that the pause only covers launches from this launcher; Settings and the README do.

### 4.6 Settings (`settings.png`, wireframe)

Grouped rows on `groupSurface`, 50 dp tall, with the label on the left and the value on the right. A module's group shows only while the module is on.
- **Home:** Default home app [the current default]; Pinned apps [5 of 5], which opens the list of pinned apps, each with Unpin, Move up and Move down.
- **Modules:** Screen time, Habits and Pause, each with an on/off switch.
- **Screen time:** Usage access [On]; How screen time is counted [›].
- **Pause before opening:** Apps with a pause [Instagram, YouTube]; Countdown [5 s]; then the text "The pause only works when you open an app from Tengwar. Apps opened from a notification, recent apps or another app open right away."
- **Appearance:** Theme [System].
- **About:** "Tengwar 0.1.0 · GPL-3.0"; "No internet permission. Your data stays on this phone unless you export it or move it to a new phone."; Open-source licenses [›].

### 4.7 Onboarding (`onboarding-usage-access.png`, wireframe)

Steps: Welcome · Default home app · Choose modules · Usage access (when Screen time is chosen) · Pin apps · Pause apps (when Pause is chosen).

- Each step has a progress indicator, a title (32 sp), a short explanation, one primary action, and "Skip for now" when the step is optional.
- Choose modules lists Screen time, Habits and Pause with one line each. Nothing is on until the user turns it on.
- The usage-access step spells out the Android screen: "Find Tengwar Minimal in the list", "Turn on Permit usage access", "Go back to return here".

## 5. Copy

In-app text calls the app "Tengwar". The one exception is text that sends the user to Android's own screens, which show the app as "Tengwar Minimal", such as the usage-access step.

## 6. Accessibility

Besides the contrast rules (2.1) and touch targets (2.3):
- Every control has a TalkBack label; decorative charts are hidden.
- Every gesture has another way in: accessibility actions on Home, and hints that can be tapped while they show.
- State is never shown by color alone: filled versus outlined, and dashed for automatic habits.
- No text is clipped at the largest font scale.
