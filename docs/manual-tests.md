# Manual tests

Checks that need a device or an emulator. Each pull request that changes one of these behaviours runs its checks and says on which device. Before a release, run the whole list on the release build, with `./gradlew installRelease` in place of `installDebug`: only that build goes through R8, which can break code that works in the debug one.

## M0: install and open

On an emulator or device with API 29 or later:

1. Run `./gradlew installDebug` (`.\gradlew.bat installDebug` in Windows PowerShell or cmd).
2. Open Tengwar Minimal from the app drawer.
3. Expected: the app opens on Home without a crash. The label under the icon reads "Tengwar Minimal".

## M1: design system

On an emulator or device with API 33 or later, after `./gradlew installDebug`:

1. Expected: the app drawer shows the app icon, the mark in near-black on a light gray tile, and so does Settings > Apps > Tengwar Minimal (App info).
2. Turn on themed icons (on Pixel: Wallpaper & style > Themed icons). Expected: the icon takes the system's theme colors and keeps the mark's shape.
3. Set the system to the dark theme, close the app from Recents and open it again. Expected: the screen stays black from the tap to Home, with the mark in white on the splash screen; no white frame.
4. Set the system to the light theme and repeat step 3. Expected: a light gray screen, with the mark in near-black on the splash screen.

## M1: clock and date

On an emulator or device with API 29 or later, after `./gradlew installDebug`, with Home open:

1. Expected: Home shows the time in large type, as the status bar does, and under it the weekday and the date in the phone's language ("Sunday December 27" in US English), the date in gray.
2. Wait for the minute to change. Expected: the clock changes with the status bar.
3. Open another app, wait for the minute to change and go back to Home. Expected: Home never shows the old time, not even for an instant. On a phone that is not charging, so that it can sleep, do the same with the screen off in place of the other app.
4. Change the time zone: in Settings > System > Date & time, turn off "Set time zone automatically", pick another zone and go back to Home. To change it with Home on screen, on the API 37 emulator, run `adb shell cmd time_zone_detector set_auto_detection_enabled false`, then `adb shell cmd time_zone_detector set_time_zone_state_for_tests --zone_id Asia/Tokyo --user_should_confirm_id false`. Expected: the clock and the date show the new zone's time at once, and the app does not restart: `adb shell pidof io.github.ivandietta.tengwarminimal` prints the same number before and after.
5. In the same screen, turn "Use 24-hour format" on and off (turn off "Use locale default" first if it shows), or run `adb shell settings put system time_12_24 24`, then `12`. Expected: Home switches between "14:05" and "2:05" at once, with no AM or PM in 12-hour format. The status bar can take until the next minute to follow.
6. Tap the clock. Expected: the clock app opens on its alarms.
7. Tap the date. Expected: the calendar app opens on today; one that needs an account, such as Google Calendar on an emulator, asks to sign in first. With no calendar app, nothing happens and the app does not crash.
8. Turn on TalkBack and touch the clock, then the date. Expected: TalkBack reads the whole time, with AM or PM in 12-hour format, and offers "Open alarms"; then the weekday and the date, and offers "Open calendar".
9. Set the font size and the display size to the largest (on Pixel: Settings > Display > Display size and text). Expected: the clock stays on one line, its digits keep their spacing, and no text is clipped; a long date may wrap onto a second line.

Afterwards, turn "Set time zone automatically" back on (`adb shell cmd time_zone_detector set_auto_detection_enabled true`), and `adb shell settings delete system time_12_24` makes the time format follow the language again.

## M1: default home app

On an emulator or device with API 29 or later, after `./gradlew installDebug`. Note which home app is set, to choose it again at the end.

1. Open Tengwar Minimal from its icon and go back. Expected: Back leaves the app, as in any other app.
2. In Settings > Apps > Default apps > Home app (on Android 10, Apps & notifications > Default apps), choose Tengwar Minimal, and confirm if Android asks. Expected: the list shows the app's icon, and Home opens.
3. Press Home with Home on screen, then from another app. Expected: Home shows at once each time, with no splash screen.
4. On Home, go back a few times, with the button or the gesture. Expected: nothing happens.
5. Restart the process: in Settings > Apps > Tengwar Minimal, tap "Force stop", then press Home. Expected: Home opens with the current time and no splash screen, and Back still does nothing. On Android 10 and 11, the empty background of the app can show for a moment first.
6. Choose the previous home app in the same screen as in step 2, open Tengwar Minimal from its icon and go back. Expected: Back leaves the app again.

On the debug build only, finish with `adb logcat -d -s StrictMode`. Expected: no entry whose stack names `io.github.ivandietta.tengwarminimal`.

## M1: All apps

On an emulator or device with API 29 or later, after `./gradlew installDebug`, with Tengwar Minimal as the home app. To see the hint again, clear the app's storage in its App info. The keyboard opens with the list, so going back to Home takes two steps: the first one closes the keyboard.

1. On Home, tap "Swipe up for apps". Expected: the list slides up, in alphabetical order and without Tengwar Minimal. Go back to Home. Expected: it slides down, and Home still shows the hint.
2. Swipe up slowly from the middle of Home, and turn the screen off before you lift the finger. Expected: the phone comes back to Home, still with the hint. Swipe up again, to the end. Expected: the list opens. Go back to Home. Expected: the hint is gone, and it does not come back after a "Force stop". With gesture navigation, a swipe up from the bottom edge is still Android's own gesture.
3. With the list open, install an app, update it and uninstall it, such as with `adb install -r` and `adb uninstall`. Expected: its row appears, changes and goes while you watch.
4. Scroll down and tap an app. Expected: it opens. Go back. Expected: the list is where it was. Tap an app again and press Home, once right after the tap and once later. Expected: Home shows at once, never the list, and the next swipe up opens the list from its top.
5. Repeat step 4, and run `adb shell am kill io.github.ivandietta.tengwarminimal` each time an app has opened, so that Android has to create the launcher again. Expected: the same.
6. Add a work profile. On an emulator, run `adb shell pm create-user --profileOf 0 --managed Work`, and then `adb shell am start-user` with the number that it prints. Expected: its apps appear in the open list with the "Work" tag, after the user's own apps with the same name, and a tap opens them in that profile (the status bar or the app switcher marks it). Then run `adb shell pm remove-user` with the same number. Expected: they go.
7. On Android 15 or later, repeat step 6 with `--user-type android.os.usertype.profile.CLONE` in place of `--managed`. Expected: the tag is "Clone".
8. Change the phone's language. Expected: the names and their order follow it.
9. With gesture navigation on Android 14 or later, close the keyboard and drag slowly from the side edge with the list open. Expected: the list goes down with the finger, over Home; dragging back leaves it open.
10. Turn on TalkBack, touch the clock and open its actions. Expected: "All apps" is one of them, and opens the list, which TalkBack announces. A work app is read with its name and its tag.
11. Set the font size and the display size to the largest. Expected: long names go on to more lines, the tags stay whole, and no text is clipped.

On the debug build only, finish with the StrictMode check of the section above.

## M1: search

On an emulator or device with API 29 or later, after `./gradlew installDebug`, with Tengwar Minimal as the home app. Type on the keyboard of the screen.

1. On Home, swipe up. Expected: the keyboard opens as the list slides up, with the search field right above it. The last row fades above the field.
2. Type part of the name of an app, one letter at a time. Expected: the results follow each letter without a stutter and go up from the field, with the best match next to it, in bold. Tap the keyboard's arrow. Expected: that app opens. Go back. Expected: the same results, with the keyboard closed.
3. Tap the cross. Expected: every app again, with the keyboard open. Type letters that no app has. Expected: "No apps found", right above the field.
4. With auto-rotate on, type a letter and turn the phone. Expected: the keyboard stays open, and the next letter goes on in the same text. Turn it back.
5. Delete the text and scroll the list. Expected: the keyboard closes and the field goes down with it, never behind it. At the end of the list, the last row doesn't fade. Tap the field. Expected: the keyboard opens.
6. With the keyboard open, press Home. Expected: Home shows, and nothing on it moves while the keyboard closes. Swipe up. Expected: the field is empty.
7. Search again, tap a result and run `adb shell am kill io.github.ivandietta.tengwarminimal`, so that Android has to create the launcher again. Go back. Expected: the same results, with the keyboard closed.
8. Turn on TalkBack and open All apps. Expected: it reads "Search apps" for the field and "Clear search" for the cross, and says "No apps found" as soon as it shows.
9. Set the font size and the display size to the largest. Expected: the field grows with its text, nothing is clipped, and the best match shows above the field with the keyboard open.

On the debug build only, finish with the StrictMode check of the default home app's section.
