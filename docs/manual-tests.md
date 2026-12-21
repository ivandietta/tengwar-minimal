# Manual tests

Checks that need a device or an emulator. Each pull request that changes one of these behaviours runs its checks and says on which device. Run the whole list before a release.

## M0: install and open

On an emulator or device with API 29 or later:

1. Run `./gradlew installDebug` (`.\gradlew.bat installDebug` in Windows PowerShell or cmd).
2. Open Tengwar Minimal from the app drawer.
3. Expected: the app opens on an empty Home screen with no text and no crash. The label under the icon reads "Tengwar Minimal".

## M1: design system

On an emulator or device with API 33 or later, after `./gradlew installDebug`:

1. Expected: the app drawer shows the app icon, the mark in light gray on a near-black tile, and so does Settings > Apps > Tengwar Minimal (App info).
2. Turn on themed icons (on Pixel: Wallpaper & style > Themed icons). Expected: the icon takes the system's theme colors and keeps the mark's shape.
3. Set the system to the dark theme, close the app from Recents and open it again. Expected: the screen stays black from the tap to Home, with the mark in white on the splash screen; no white frame.
4. Set the system to the light theme and repeat step 3. Expected: a light gray screen, with the mark in near-black on the splash screen.

The home app picker shows the icon too once the app can be the default home app (#28).
