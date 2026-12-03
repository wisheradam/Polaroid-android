# InstantRoom product contract

InstantRoom simulates an instant-film camera on Android using a live preview, physical loading and ejection, and interactive print development. The user loads film, captures, develops the print, then revisits it in Archive or places it on Corkboard. Captured photos and settings are stored locally. See the [manifest](android/app/src/main/AndroidManifest.xml) and [Android setup](android/README.md).

## Cameras

[CameraStyle.kt](android/core/src/main/kotlin/com/instantroom/core/CameraStyle.kt) owns the persisted family and finish identifiers.

| Family | Stored family | Visual finish → stored finish |
|---|---|---|
| One and Only | `ONE_AND_ONLY` | White → `WHITE`, Graphite → `BLACK`, Blush → `RED`, Ivory → `SPECTRUM` |
| Old Fashion | `OLD_FASION` | Black → `BLACK`, Ivory → `IVORY`, Dark Olive → `OLIVE`, Brown / Brass → `BRASS` |
| Insta Style | `INSTA_STYLE` | White → `WHITE`, Pink → `PINK`, Baby Blue → `BLUE`, Mint → `MINT`, Lavender → `LAVENDER` |

The One and Only settings labels for `BLACK`, `RED` and `SPECTRUM` differ from the design finish names. Keep the family identities and stored values compatible. Finish and application theme selection are separate from film treatment.

## Film

[Film.kt](android/core/src/main/kotlin/com/instantroom/core/Film.kt) defines format and exposure rules. [ManualLoading.kt](android/core/src/main/kotlin/com/instantroom/core/ManualLoading.kt) enumerates the 12 combinations.

| Format | Stored identifier | Supported treatments |
|---|---|---|
| Classic | `CLASSIC` | `COLOR`, `MONO`, `WARM` |
| Go · Mini | `GO` | `COLOR`, `MONO`, `WARM` |
| Spectra · Wide | `SPECTRA` | `COLOR`, `MONO`, `WARM` |
| Round Frame | `ROUND` | `COLOR`, `MONO`, `WARM` |

Treatments are Classic Color (`COLOR`), Black & White (`MONO`) and Vintage Warm (`WARM`). Format owns print geometry. Treatment owns photographic appearance. See [FilmProcessor.kt](android/app/src/main/java/com/instantroom/imaging/FilmProcessor.kt). Product availability and packaging availability are tracked separately in [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md#cartridge-assets).

### Invariants

- A committed load supplies ten exposures. Incomplete loading leaves the active cartridge and count intact.
- One and Only permits cancellation before closure, preserving the previous cartridge. Release asks for confirmation when the old cartridge has unused exposures. The legacy loader allows cancellation before opening.
- Capture requires a closed compartment and enough exposures. A successful shot consumes one exposure. A failed shot and a Photo Booth composite or reprint consume none.
- Preserve archived photos, their format and treatment, and persisted IDs across replacement and upgrades.

## Feature status

| Feature | Status | Source |
|---|---|---|
| Rear/front camera, shutter and rear/screen flash | IMPLEMENTED, with lens and flash availability by device | [CameraScreen.kt](android/app/src/main/java/com/instantroom/ui/CameraScreen.kt), [CameraController.kt](android/app/src/main/java/com/instantroom/device/CameraController.kt) |
| Self-timer Off/5/15/30 seconds, four-shot Photo Booth with 2×2 and 1×4 output, ejection | IMPLEMENTED | [CaptureSequence.kt](android/core/src/main/kotlin/com/instantroom/core/CaptureSequence.kt), [BoothRenderer.kt](android/app/src/main/java/com/instantroom/imaging/BoothRenderer.kt) |
| Shake development and opt-in accessible development action | IMPLEMENTED | [DevelopmentScreen.kt](android/app/src/main/java/com/instantroom/ui/DevelopmentScreen.kt) |
| Archive, gallery export/share, Corkboard, captions | IMPLEMENTED | [ArchiveScreen.kt](android/app/src/main/java/com/instantroom/ui/ArchiveScreen.kt), [CorkboardScreen.kt](android/app/src/main/java/com/instantroom/ui/CorkboardScreen.kt), [PhotoExport.kt](android/app/src/main/java/com/instantroom/imaging/PhotoExport.kt), [CaptionEditor.kt](android/app/src/main/java/com/instantroom/ui/CaptionEditor.kt) |
| Independent sound and haptic preferences | IMPLEMENTED | [Feedback.kt](android/app/src/main/java/com/instantroom/device/Feedback.kt), [Preferences.kt](android/app/src/main/java/com/instantroom/data/Preferences.kt) |

Film Collection 2.0 is tracked in [ROADMAP.md](ROADMAP.md#backlog). Prior release notes are historical evidence.

## Decision register

| ID | Decision | Status | Source |
|---|---|---|---|
| IR-P01 | Keep the 4 × 3 film matrix and ten-shot cartridge contract | IMPLEMENTED | [Core film rules](android/core/src/main/kotlin/com/instantroom/core/Film.kt), [PR #12](https://github.com/wisheradam/Polaroid-android/pull/12) |
| IR-P02 | Use manual insertion and successful closure as the One and Only replacement boundary | IMPLEMENTED | [PR #12](https://github.com/wisheradam/Polaroid-android/pull/12), [acceptance checklist](android/MANUAL-ACCEPTANCE.md) |
| IR-P03 | Keep Blush under the existing `RED` stored identifier | APPROVED | [PR #12](https://github.com/wisheradam/Polaroid-android/pull/12), [Figma design register](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=185-3703) |
