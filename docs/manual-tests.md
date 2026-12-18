# Manual tests

Checks that need a device or an emulator. Each pull request that changes one of these behaviours runs its checks and says on which device. Run the whole list before a release.

## M0: install and open

On an emulator or device with API 29 or later:

1. Run `./gradlew installDebug` (`.\gradlew.bat installDebug` in Windows PowerShell or cmd).
2. Open Tengwar Minimal from the app drawer.
3. Expected: the app opens on an empty Home screen with no text and no crash. The label under the icon reads "Tengwar Minimal".
