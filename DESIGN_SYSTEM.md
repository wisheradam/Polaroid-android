# Design system

The [InstantRoom Figma file](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR/InstantRoom) is the visual reference. Use the [design register](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=185-3703) and [design QA](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=114-10522) for reported decisions. Node references below come from the prior handoff and [PR #12](https://github.com/wisheradam/Polaroid-android/pull/12). Live inspection on this documentation pass is **NOT VERIFIED** because the available Figma connection denied access. The Android mappings are source-checked.

## Tokens and layout

Use the checked-in [token export](android/docs/design-system/tokens.json) and [finish mapping](android/docs/design-system/finishes.json) for handoff values. Runtime values are owned by [Design.kt](android/app/src/main/java/com/instantroom/ui/Design.kt), [InstantTypography.kt](android/app/src/main/java/com/instantroom/ui/InstantTypography.kt), [AnalogTokens.kt](android/app/src/main/java/com/instantroom/ui/AnalogTokens.kt) and [CameraStyling.kt](android/app/src/main/java/com/instantroom/ui/CameraStyling.kt). Supporting UI uses semantic colors and Inter. Physical finishes retain family-specific colors. For example, One and Only uses a common shutter red `#E32A1C`.

Keep touch targets accessible, generally at least 48 dp for primary controls. Use actual insets, scroll when vertical space or large text requires it, and preserve preview and paper proportions. One and Only layout math lives in [AnalogLayout.kt](android/core/src/main/kotlin/com/instantroom/core/AnalogLayout.kt). Old Fashion and Insta Style use their own layouts and materials. The [historical design handoff](android/docs/design-system/README.md) has detailed geometry and token rationale.

## Design-to-code references

| Figma component | Node ID | Android implementation | Status |
|---|---|---|---|
| One and Only master set | [17:605](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=17-605) | [OneAndOnlyCamera.kt](android/app/src/main/java/com/instantroom/ui/OneAndOnlyCamera.kt) | IMPLEMENTED native adaptation |
| White / Graphite / Blush / Ivory | 17:87 / 17:207 / 17:365 / 17:485 | [CameraStyling.kt](android/app/src/main/java/com/instantroom/ui/CameraStyling.kt) and [stored identifiers](PRODUCT.md#cameras) | APPROVED finish references |
| Release slider | [89:600](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=89-600) | `FilmReleaseControl`, `FilmMechanism` in [ManualFilmScreen.kt](android/app/src/main/java/com/instantroom/ui/ManualFilmScreen.kt) | IMPLEMENTED native adaptation |
| Film selection | [109:131](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=109-131) | `FilmChoice` and `FilmStock.catalog` | IMPLEMENTED selector with asset gaps |
| Unboxing 1.3 | [178:18871](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=178-18871) | `UnboxingStage` in [ManualFilmScreen.kt](android/app/src/main/java/com/instantroom/ui/ManualFilmScreen.kt) | IMPLEMENTED shared sequence |
| Manual replacement and insertion | [130:179](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=130-179), [185:3649](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=185-3649) | `FilmMechanism` and [loading state](ARCHITECTURE.md#cartridge-state) | IMPLEMENTED native adaptation |

This is a source mapping. Code Connect publication was blocked on the plan used during the design handoff. Pixel-level parity and device visual approval are **NOT VERIFIED**.

## Cartridge assets

The [product matrix](PRODUCT.md#film) applies across selector, carton and cassette. Six visual phases share one stage component, from closed carton through ready to insert. The state names and commit boundary are in [ARCHITECTURE.md](ARCHITECTURE.md#cartridge-state).

| Assets | Figma handoff | Android 0.6.0 |
|---|---|---|
| Classic and Go · Mini, three treatments each | APPROVED retail and inner pack artwork | IMPLEMENTED WebP carton, flap and cassette |
| Spectra · Wide and Round Frame, three treatments each | Reported in the approved [catalog](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=109-131). Live export is NOT VERIFIED | BLOCKED artwork integration. The profiles are selectable and the selector reports unavailable artwork |
| Compartment, rollers and slider | APPROVED handoff exports per [PR #12](https://github.com/wisheradam/Polaroid-android/pull/12) | IMPLEMENTED shared graphical assets |

[drawable-nodpi](android/app/src/main/res/drawable-nodpi/) contains the runtime files. `StockArtwork` resolves `film_<carton|flap|pack>_<format>_<appearance>` using the lowercase persisted identifiers. Keep approved aging, treatment, format proportions and transparent geometry. Spectra uses a wide image, Round an inset circular image. Do not substitute one product's artwork for another.

## Motion and feedback

- The insertion handoff specifies a 312 × 350 carton body, 280.8 × 315 cassette, and approximately 133.125 projected height at 65°. Android positions the cassette at X 25.6, with Y 105 → 52 → 5 on insertion, using design units scaled into the viewport. These dimensions describe the illustrated compartment. Physical tolerances are **NOT VERIFIED**.
- The native loader uses a shared 200 ms tween with a zero-duration path when system animators are disabled. The counter reflects persisted film. Opening, extraction and partial insertion do not refill it.
- The One and Only shutter has a 2 dp depression and 70/110 ms press/release in the [handoff](android/docs/design-system/README.md). [Film.kt](android/core/src/main/kotlin/com/instantroom/core/Film.kt) owns the 1800 ms runtime ejection timeline.
- The Figma [flash design](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=66-6197) reports 300 ms rear and 400 ms front optical timelines. The native rear toggle is 300 ms. Android defaults to 800 ms charge, preserves stored charge settings and spaces flash starts by at least 1.2 s. CameraX and the device control exposure-time illumination. Optical durations on hardware remain **NOT VERIFIED**.
- [Feedback.kt](android/app/src/main/java/com/instantroom/device/Feedback.kt) reuses existing samples and short loading detents, honoring app preferences and the system touch-haptic setting for the new loader. Test sound, vibration, large text and TalkBack using [TESTING.md](TESTING.md).
