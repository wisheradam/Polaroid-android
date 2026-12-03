---
name: instantroom-quality-assurance
description: 'Select, run or diagnose InstantRoom regression and manual acceptance checks.'
---

# quality assurance

## Required context

Read [testing selection](../../../TESTING.md#select-checks-by-change), changed behavior and the closest tests.

## Procedure

Record SHA, toolchain and device or emulator. Run the narrowest applicable checks first. Expand for shared state, persistence, hardware or release risk. Compare baseline failures and distinguish infrastructure from product behavior before recommending source changes.

## Verification and escalation

Save exact commands and results. Mark unexecuted, skipped and blocked checks individually. Use physical-device evidence for device-only acceptance. Keep reproducible failures open.

## Output

Report coverage and readiness using the [QA workflow](../../../workflows/qa-acceptance.md).
