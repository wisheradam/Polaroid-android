# InstantRoom 0.6.0 manual acceptance

## Install

Use the debug APK attached to the pull request workflow or delivered with the build report. On an emulator or Android 8.0+ device, run `adb install -r InstantRoom-debug.apk`, or open the APK on the device and follow the install prompt. The package is `com.instantroom`. An update preserves local data when the installed build has the same signing certificate. If Android reports a signature mismatch, test on a separate device or emulator. Uninstalling an existing build removes its local app data.

## Cartridge and camera checks

1. Launch with camera permission denied. Verify the permission prompt or recovery action, then grant access and confirm the viewfinder works.
2. Open Camera Design from Settings and check One and Only, Old Fashion and Insta Style. For One and Only, repeat loading with White, Graphite, Blush and Ivory.
3. Tap the exposure counter or use the film-door release. Try canceling the discarding prompt with an unused cartridge. The loaded film and count should stay the same.
4. Release and open the door. Pull the used cassette out. Select each of the twelve products and verify its displayed format and treatment. Compare artwork against the Figma catalog.
5. Verify the six steps from carton closed through ready to insert. Try returning to film selection. The old count should remain unchanged.
6. Align and slide the cassette in. At partial insertion, try realigning and continue to the seated position. Force-stop and reopen the app during partial insertion. The selected film and step should be restored. The capture action should be unavailable while loading.
7. Close the compartment. Confirm the camera returns with ten shots and the chosen stock. Take a photograph and check that the count drops to nine. Exhaust a cartridge and confirm the shutter blocks capture.
8. Repeat with system animations disabled and larger text. Check that the controls remain reachable and TalkBack announces the selection and actions. Independently toggle sound and haptics and verify each preference.
9. Verify front/rear switching, rear flash on hardware, front screen flash and Photo Booth in both layouts. Check photo ejection, shake development, saving, sharing, captions, Gallery and Corkboard. Relaunch and check retained film, photographs and settings.

## References

- [Current Figma catalog](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=109-131)
- [Unboxing 1.3](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=178-18871)
- [Cartridge replacement](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=130-179)
- [Insertion geometry](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=185-3649)
- [Handoff and QA](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=114-10522)

Build with JDK 21, Android 37.0 and Build Tools 37.0.0. From `android`, run `./gradlew :app:assembleDebug :core:test :app:testDebugUnitTest :app:lintDebug`. On a connected test emulator also run `./gradlew :app:connectedDebugAndroidTest`.

## Design integration at this revision

The One and Only route uses the existing finish palette and stored camera IDs. Old Fashion and Insta Style use their existing film screens. The new loader uses a shared stock matrix, persisted loading state and an idempotent cartridge commit. Closing is the only replacement commit point. It leaves the previous cartridge and exposure ledger intact on cancellation, and can resume after a process restart.

The bundled Classic and Go · Mini artwork comes from the approved Figma retail and cassette exports in the design handoff. The carton face and flap are separated for native hinge animation. The slider, cavity and rollers use the approved handoff exports. The width and guide travel follow the published design geometry. The 65° projection represents a design pose.

Spectra · Wide and Round Frame are selectable and retain their native output masks and photographic treatments. Their six approved carton and cassette artworks require Figma editor access. The catalog marks those images as unavailable. The connected account returned a file access error, so the current build uses the verified local exports.

The shutter keeps the existing CameraX rear and screen-flash paths. Flash starts are spaced by at least 1.2 seconds within the app session. The default charge is 800 ms and previously stored charge preferences remain in effect. Optical duration and feedback on physical devices require acceptance testing.
