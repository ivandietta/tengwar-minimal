---
name: run-tengwar-minimal
description: Run the app on the emulator with Android CLI. Start the emulator, install and open the build, read the screen, capture it, tap, and change the theme, text size or language. Use to try a change that shows on screen, to go through docs/manual-tests.md, or to capture screens for a pull request.
---

# Run the app on the emulator

`android` is Google's [Android CLI](https://developer.android.com/tools/agents/android-cli); `android <command> --help` explains each command. If it is missing, ask before installing it: `winget install --id Google.AndroidCLI` on Windows, with the line `--no-metrics` in `~/.androidrc` to turn off its usage data. An app or terminal that was already open finds it after a restart. `adb` is at `"$(android info sdk)/platform-tools/adb"`.

Use the emulator, not the maintainer's phone, unless they ask: `layout` and `input` install a helper app on the device. With more than one device connected, pass `--device=<serial>` to `android` and `-s <serial>` to `adb`.

1. **Start the emulator.**
   - Run `adb devices` first. If an emulator that you did not start is running, the maintainer may be using it: ask before you touch it. If none is, `android emulator list` gives the names.
   - Place its window before every start: the emulator forgets the place when it closes, and opens a tall phone with its top above the screen. In the folder that `~/.android/avd/<name>.ini` names, set `window.x`, `window.y` and `window.scale` in `emulator-user.ini` so that the whole window shows in the middle of the screen: `552`, `20` and `0.35` for a 1080×2400 phone on a 1920×1200 screen at 125%.
   - Run `android emulator start <name>`, which returns once the emulator is ready. Do not pipe its output: the emulator keeps the pipe open, so the command never ends.
2. **Install and open the app.** Clear the crash log with `adb logcat -b crash -c`, so that an old crash does not look new. Then, from the repository root, `android run :app` builds the debug variant, installs it and opens it. To try the release build, which goes through R8, run `./gradlew assembleRelease` and then `android run --apks=app/build/outputs/apk/release/app-release.apk`. Do not use Gradle's install tasks: they install on every connected device, the phone included.
3. **Read the screen, then capture it.** `android layout --pretty` prints each element's text, content description and bounds, and `android screen capture -o <file>.png` saves what the screen shows at that moment. Right after `android run` the app is still starting, and a capture can come out black or with the splash screen: repeat `layout` until it lists the `Tengwar Minimal` window, then capture. Keep captures out of the repository.
4. **Act.** `android input tap "text=<text>"` or `"desc=<content description>"`, and `android input key home` or `back`. To open the app from the app drawer, press `home`, `all-apps` and `back`, which closes the keyboard that covers the list, and tap `text=Tengwar Minimal`.
5. **Change the system.** Read each value before you change it, so that you can set it back:

   | To see | Read | Change |
   |---|---|---|
   | The dark theme | `adb shell cmd uimode night` | `adb shell cmd uimode night yes`; API 29 locks the theme, so there run `adb root` first, which needs an image without Google Play, and `adb unroot` after setting it back |
   | The largest text | `adb shell settings get system font_scale` | `adb shell settings put system font_scale 2.0`; if it read `null`, `adb shell settings delete system font_scale` removes it |
   | The largest display size, on a 420 dpi emulator | `adb shell wm density` | `adb shell wm density 540`; `reset` removes it |
   | The app in another language, from API 33 | `adb shell cmd locale get-app-locales io.github.ivandietta.tengwarminimal` | `adb shell cmd locale set-app-locales io.github.ivandietta.tengwarminimal --locales es-ES`; `--locales ""` removes it |
   | The app as the default home app | `adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME` | `adb shell cmd role add-role-holder android.app.role.HOME io.github.ivandietta.tengwarminimal`; the same command with the package it read sets it back |

   Before API 33, change the system language in Settings instead. The time zone and the 24-hour format are in `docs/manual-tests.md`.
6. **Look for crashes.** In `adb logcat -d -b crash`, only the entries that name `io.github.ivandietta.tengwarminimal` count: the emulator's own processes crash too.
7. **Leave the emulator as it was.** Set back every value you changed, and run `adb unroot` if you ran `adb root`. If you started it, wait 15 seconds, run `adb shell sync` and then `android emulator stop <name>`: without the wait and the sync, a later cold start can lose the last change, such as an install or the home app. Report what you checked, on which device, and what you saw.

When a step here fails, find what works and propose the correction to the maintainer.
