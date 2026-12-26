---
name: run-tengwar-minimal
description: Run the app on the emulator with Android CLI. Start the emulator, install and open the build, read the screen, capture it, tap, and change the theme, text size or language. Use to try a change that shows on screen, to go through docs/manual-tests.md, or to capture screens for a pull request.
---

# Run the app on the emulator

`android` is Google's [Android CLI](https://developer.android.com/tools/agents/android-cli); `android <command> --help` explains each command. If it is missing, ask before installing it: `winget install --id Google.AndroidCLI` on Windows, with the line `--no-metrics` in `~/.androidrc` to turn off its usage data. An app or terminal that was already open finds it after a restart.

Use the emulator, not the maintainer's phone, unless they ask: `layout` and `input` install a helper app on the device. With more than one device connected, pass `--device=<serial>` to `android` and `-s <serial>` to `adb`.

1. **Start the emulator.** Run `android emulator list`, then `android emulator start <name>`, which returns once the emulator is ready. Do not pipe its output: the emulator keeps the pipe open, so the command never ends.
2. **Install and open the app.** From the repository root, `android run :app` builds the debug variant, installs it and opens it.
3. **Read the screen, then capture it.** `android layout --pretty` prints each element's text, content description and bounds, and `android screen capture -o <file>.png` saves what the screen shows at that moment. Right after `android run` the app is still starting, and a capture can come out black or with the splash screen: repeat `layout` until it lists the `Tengwar Minimal` window, then capture. Keep captures out of the repository.
4. **Act.** `android input tap "text=<text>"` or `"desc=<content description>"`, and `android input key home` or `back`. To open the app from the app drawer, press `home`, `all-apps` and `back`, which closes the keyboard that covers the list, and tap `text=Tengwar Minimal`.
5. **Change the system** with `adb`, which is at `"$(android info sdk)/platform-tools/adb"`:

   | To see | Set | Restore |
   |---|---|---|
   | The dark theme | `adb shell cmd uimode night yes` | `adb shell cmd uimode night no` |
   | The largest text | `adb shell settings put system font_scale 2.0` | `adb shell settings put system font_scale 1.0` |
   | The largest display size, on a 420 dpi emulator | `adb shell wm density 540` | `adb shell wm density reset` |
   | The app in another language | `adb shell cmd locale set-app-locales io.github.ivandietta.tengwarminimal --locales es-ES` | The same, with `--locales ""` |

   The time zone and the 24-hour format are in `docs/manual-tests.md`.
6. **Look for crashes.** `adb logcat -d -b crash` also holds crashes of the emulator's own processes: only those that name `io.github.ivandietta.tengwarminimal` count.
7. **Leave the emulator as it was.** Restore what you changed and run `android emulator stop`. Report what you checked, on which device, and what you saw.

When a step here fails, find what works and correct this file in the same change.
