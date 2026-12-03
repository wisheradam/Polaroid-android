# Android architecture

## Build and source map

Two Gradle modules in [android/](android/). [settings.gradle.kts](android/settings.gradle.kts), [root build configuration](android/build.gradle.kts), [app build configuration](android/app/build.gradle.kts) and the [wrapper](android/gradle/wrapper/gradle-wrapper.properties) own version values. Kotlin 2.4.21, AGP 9.3.1 and Gradle 9.5.0 use JDK 21 and JVM 17 bytecode. The Compose BOM is 2026.09.00, CameraX is 1.6.2, Room is 2.8.5 and Android coroutines is 1.10.2. The app compiles and targets API 37, uses Build Tools 37.0.0 and supports API 26+. Use [TESTING.md](TESTING.md#validate) for commands.

| Location | Responsibility |
|---|---|
| [android/core/src/](android/core/src/) | Pure Kotlin film, camera and capture rules, layout math and unit tests |
| [app UI](android/app/src/main/java/com/instantroom/ui/) | Compose screens, presentation and ViewModel orchestration |
| [app data](android/app/src/main/java/com/instantroom/data/) | Room schemas, transactions, journal recovery and preferences |
| [app device](android/app/src/main/java/com/instantroom/device/) | CameraX capture and lens binding, sensors, sound and vibration |
| [app imaging](android/app/src/main/java/com/instantroom/imaging/) | EXIF-oriented processing, crop, paper and masks, captions, booth output and export |
| [infra/aws/](infra/aws/) | Separate on-demand build infrastructure |

## Ownership and execution

- [MainActivity](android/app/src/main/java/com/instantroom/MainActivity.kt) hosts Compose, obtains `RoomViewModel` and applies the theme. [InstantRoomApp](android/app/src/main/java/com/instantroom/InstantRoomApp.kt) constructs the shared graph and registers Room migrations.
- [InstantRoom.kt](android/app/src/main/java/com/instantroom/ui/InstantRoom.kt) routes screens using saved Compose state and back handlers. Outstanding manual loading takes precedence. [RoomViewModel](android/app/src/main/java/com/instantroom/ui/RoomViewModel.kt) exposes capture and loading state plus Room-derived streams. Compose collects state with lifecycle awareness.
- [CameraScreen](android/app/src/main/java/com/instantroom/ui/CameraScreen.kt) owns permission, binding readiness and family dispatch. [CameraController](android/app/src/main/java/com/instantroom/device/CameraController.kt) owns CameraX use cases and the `CapturePort` boundary. Preserve lifecycle unbinding and cancellation on pause. Submitted captures may complete their durable segment after UI cancellation.
- [PhotoRepository](android/app/src/main/java/com/instantroom/data/PhotoRepository.kt) uses a mutex shared by capture and replacement. A pending journal and the private original JPEG precede archival. A Room transaction commits the unique photo and consumes film once. Recovery reconciles journals and pending processing. [FilmProcessor](android/app/src/main/java/com/instantroom/imaging/FilmProcessor.kt) transforms durable originals. Device feedback comes from transition callbacks through `FeedbackPort`, not from recomposition.
- [Database.kt](android/app/src/main/java/com/instantroom/data/Database.kt) defines schema 3 and migrations 1→2→3. Preserve the migration chain, exported [schemas](android/app/schemas/) and existing data. [Preferences](android/app/src/main/java/com/instantroom/data/Preferences.kt) owns normal settings. Decode stored enum names compatibly when evolving them. Do not default to destructive migration.

## Cartridge state

[ManualLoading.kt](android/core/src/main/kotlin/com/instantroom/core/ManualLoading.kt) and [RoomViewModel.kt](android/app/src/main/java/com/instantroom/ui/RoomViewModel.kt) own the One and Only route.

- Start when initialized and capture is idle. Persist operation ID, stage and optional stock in SharedPreferences `manual-film-load`, key `session`. Restore with `ManualLoad.decode`. Committed cartridges and their counts are in Room.
- Progress through `LOCKED → UNLOCKED → OPEN → EXTRACTING → SELECT`. Selection moves to `CARTON_CLOSED → OPENING → REVEAL → PARTIAL_EXTRACTION → EXTRACTED → READY_TO_INSERT`.
- Continue through `ALIGNED → PARTIAL_INSERTION → SEATED → CLOSING`. The unboxing phases can return to `SELECT`. Partial insertion can return to `ALIGNED`. Before `CLOSING`, confirmed cancellation removes the session and keeps the old cartridge.
- Guard callbacks by the expected session. Closure calls `PhotoRepository.replace` using the operation ID. Its transaction replaces the active row unless that ID is already active. Wait for the new active row before clearing the session. Resume a persisted `CLOSING` session through the same commit path.
- [ManualFilmScreen](android/app/src/main/java/com/instantroom/ui/ManualFilmScreen.kt) animates from state and has gesture/button paths. Capture is blocked while the session exists. See [ManualLoadingTest](android/core/src/test/kotlin/com/instantroom/core/ManualLoadingTest.kt) and [ManualFilmWorkflowTest](android/app/src/androidTest/java/com/instantroom/ManualFilmWorkflowTest.kt).
- Old Fashion and Insta Style use [FilmLoadingScreen](android/app/src/main/java/com/instantroom/ui/FilmLoadingScreen.kt) and legacy `LoadingPhase` with saved Compose state. Keep changes to the two routes explicit.

## Extension points

| Change | Start at |
|---|---|
| Camera finish | [CameraStyle.kt](android/core/src/main/kotlin/com/instantroom/core/CameraStyle.kt), [CameraStyling.kt](android/app/src/main/java/com/instantroom/ui/CameraStyling.kt), family UI and preference tests |
| Film format or treatment | [Film.kt](android/core/src/main/kotlin/com/instantroom/core/Film.kt), [FilmProcessor.kt](android/app/src/main/java/com/instantroom/imaging/FilmProcessor.kt), persisted values and rendering tests |
| Cartridge artwork | [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md#cartridge-assets) and the `StockArtwork` lookup |
| Motion or feedback | [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md#motion-and-feedback), capture clock, Compose stage and feedback port |
| Camera feature | `RoomViewModel`, `CapturePort`, `CameraScreen` and the capture regression tests |

Keep blocking image I/O off the UI thread and leave hardware ownership at the device boundary. Keep animation progress separate from durable state. Repeated callbacks must not create duplicate captures or cartridge commits.
