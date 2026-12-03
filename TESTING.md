# Testing and acceptance

## Validate

Use JDK 21, SDK Platform 37.0, Build Tools 37.0.0 and Platform Tools. Set `ANDROID_HOME` or use an untracked `android/local.properties`. Check [Gradle configuration](android/app/build.gradle.kts) before changing tooling. For a build failure, confirm `./gradlew --version`, the SDK packages and the first failing task before inspecting the affected module.

From [android/](android/) run the applicable commands.

```bash
./gradlew :core:test
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
./gradlew :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
```

The last task requires a connected emulator or device. Android 16/API 36 and Android 17/API 37 were used for the previous review. Local AVD names are machine-specific. Use `./gradlew :app:testDebugUnitTest --tests 'com.instantroom.ClassName'` for a targeted host suite. Debug APK output is `app/build/outputs/apk/debug/app-debug.apk`.

| Suite | Infrastructure |
|---|---|
| [Core tests](android/core/src/test/) | JUnit 4 on the JVM |
| [Android host tests](android/app/src/test/) | JUnit 4, Robolectric, Compose UI test APIs and repository tests |
| [Instrumentation](android/app/src/androidTest/) | AndroidJUnitRunner, Compose UI testing, Espresso 3.7.0 and Room test support |
| [Android review workflow](.github/workflows/android-review.yml) | Provisions JDK 21 and SDK, builds and verifies a debug APK, uploads APK/checksum/commit, then runs host tests and lint |

The workflow has a specific feature-branch push filter and manual dispatch. A documentation PR to `main` does not automatically run it. The [AWS build runbook](infra/aws/README.md) describes a separate on-demand path.

## Select checks by change

| Change | Minimum verification |
|---|---|
| Kotlin business logic | Relevant module unit tests |
| UI component | Relevant Compose tests and visual check at affected sizes |
| Cartridge state | [ManualLoadingTest](android/core/src/test/kotlin/com/instantroom/core/ManualLoadingTest.kt), [ManualFilmWorkflowTest](android/app/src/androidTest/java/com/instantroom/ManualFilmWorkflowTest.kt) and ledger/persistence checks |
| Camera | Relevant family UI, timed capture, flash and switch tests. Run available instrumentation |
| Database | Relevant migration and repository tests. Verify old data survives upgrade |
| Animation | Relevant UI tests and motion checks, including reduced motion where applicable |
| Release candidate | Build, signature and installation check, lint, regression suites and available instrumentation |

## Manual acceptance and review gates

Use the existing [manual acceptance checklist](android/MANUAL-ACCEPTANCE.md) for installation and upgrades, family and film selection, loading, unboxing, capture and feedback, Photo Booth, Gallery, persistence and accessibility. Check same-package and same-certificate upgrade before replacing an installation with an archive.

| Gate | Evidence |
|---|---|
| READY FOR REVIEW | Focused diff, relevant checks executed, omissions and known risks recorded |
| READY FOR MANUAL TESTING | Installable artifact verified with revision and checksum, acceptance steps supplied |
| READY FOR MERGE | Required checks and applicable device/product acceptance complete, owner authorizes merge |
| BLOCKED | Missing prerequisite or unresolved required check recorded with evidence |

Build success is evidence of compilation and packaging. Sensor, optical flash, vibration, audio, TalkBack and physical-device behavior need their applicable device checks.

## Latest verified Android baseline

Historical [PR #12](https://github.com/wisheradam/Polaroid-android/pull/12) validation at source head `e6ed7c4d72c27a619faa63b02b617db0c4686f6e` reported 246 host tests passed and 16 instrumentation tests passed on each of Android 16 and 17. No failures or skips in those final runs. Debug build and lint passed with 0 lint errors and 37 warnings. The local debug APK updated a same-signed 0.5.0 installation on API 37. [CI run](https://github.com/wisheradam/Polaroid-android/actions/runs/47047413775) is the recorded build reference.

[Merge commit 622e86d](https://github.com/wisheradam/Polaroid-android/commit/622e86d844cb7a85bb3adf4b5e641386209ac1a4) incorporated version 0.6.0. Historical results apply to the recorded source head. Full physical-device acceptance remains **NOT VERIFIED**. Artwork gaps are tracked in [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md#cartridge-assets).
