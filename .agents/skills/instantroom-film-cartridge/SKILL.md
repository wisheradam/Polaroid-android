---
name: instantroom-film-cartridge
description: 'Change InstantRoom film formats, treatments, manual loading or exposure accounting.'
---

# film cartridge

## Required context

Read [film rules](../../../PRODUCT.md#film), [cartridge ownership](../../../ARCHITECTURE.md#cartridge-state), ManualLoad and the affected loading route.

## Procedure

Check stored stock identifiers and ten-exposure initialization. Trace legal state transitions, cancellation, process restoration and the closing commit. Keep expected-session guards and replay the same operation ID on retry. Compare legacy Old Fashion and Insta Style loading when touching shared rules.

## Verification and escalation

Run ManualLoadingTest and scoped ManualFilmWorkflowTest for durable changes. Confirm an interrupted or duplicate callback cannot refill a cartridge. If a change requires new identifiers or migration, surface compatibility before changing writes.

## Output

Report the affected transitions, commit and recovery evidence, and family coverage.
