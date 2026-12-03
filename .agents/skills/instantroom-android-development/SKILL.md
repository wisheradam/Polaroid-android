---
name: instantroom-android-development
description: 'Implement or refactor native InstantRoom Kotlin or Compose behavior without a more specific subsystem trigger.'
---

# android development

## Required context

Read [ownership](../../../ARCHITECTURE.md#ownership-and-execution), the changed entry point and its tests.

## Procedure

Put platform-independent rules in core and device or Compose concerns in app. Keep durable state in the ViewModel or repository as appropriate. Observe state lifecycle-aware and keep effects out of recomposition. Trace the change through One and Only, Old Fashion and Insta Style when sharing an entry point. Make a focused change.

## Verification and escalation

Use the [test matrix](../../../TESTING.md#select-checks-by-change). Check affected behavior and lifecycle paths. If ownership is unclear, trace the actual caller before editing shared code.

## Output

Report changed symbols, affected families, checks and uncovered paths.
