# InstantRoom roadmap

## Current baseline

At verified `main` commit [622e86d](https://github.com/wisheradam/Polaroid-android/commit/622e86d844cb7a85bb3adf4b5e641386209ac1a4), InstantRoom 0.6.0 incorporates [PR #12](https://github.com/wisheradam/Polaroid-android/pull/12). See [PRODUCT.md](PRODUCT.md) for runtime scope and [TESTING.md](TESTING.md#latest-verified-android-baseline) for historical evidence. The merge establishes an Android development baseline.

## Backlog

Priorities, owners and delivery dates are **TBD** unless recorded by the project. Use linked sources or an active issue for execution details.

| ID | Initiative | Priority | Status | Dependency | Acceptance criterion |
|---|---|---|---|---|---|
| IR-R01 | Finish packaging and cassette integration | TBD | BLOCKED | Access to the approved Figma exports listed in [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md#cartridge-assets) | Each of the six missing variants has correct carton, flap and cassette artwork across picker and loading |
| IR-R02 | Complete device and visual acceptance | TBD | NOT VERIFIED | Test hardware and the [0.6.0 checklist](android/MANUAL-ACCEPTANCE.md) | Record results for optics, feedback, TalkBack, visual comparison and upgrade against the candidate SHA |
| IR-R03 | Pin down public redistribution rights | TBD | NOT VERIFIED | Font and asset provenance in [ASSETS.md](android/ASSETS.md) and the [design handoff](android/docs/design-system/README.md#tokens-and-mapping) | Record evidence for bundled caption fonts, including Denistina and Historic, before a public release |
| IR-R04 | Review CI coverage on the active integration path | TBD | PROPOSED | Owner decision on CI policy. The [workflow](.github/workflows/android-review.yml) has a branch-specific trigger | The chosen build and QA gates run on the intended events without deployment |
| IR-R05 | Film Collection 2.0 | TBD | PROPOSED | Product approval and verified [design brief](https://www.figma.com/design/gONY1ZYQbqtWYaf7S5X5HR?node-id=87-79) | An approved scope and compatibility plan precede implementation |

IR-R01 and IR-R02 continue omissions recorded in the [merged integration](https://github.com/wisheradam/Polaroid-android/pull/12). IR-R03 and IR-R04 record release and maintenance gaps. Film Collection 2.0 was reported as 13 formats, 30 finishes, 24 filters and two Photo Booth layouts. Activation approval and the live Figma proposal are **NOT VERIFIED**. The current Android collection remains defined in [PRODUCT.md](PRODUCT.md#film).
