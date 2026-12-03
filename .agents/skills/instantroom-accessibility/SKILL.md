---
name: instantroom-accessibility
description: 'Fix InstantRoom TalkBack, semantics, font scaling, control contrast or gesture alternatives.'
---

# accessibility

## Required context

Read [layout guidance](../../../DESIGN_SYSTEM.md#tokens-and-layout), the affected Compose UI and [acceptance](../../../workflows/qa-acceptance.md).

## Procedure

Inspect traversal order, labels and meaningful state announcements. Check touch targets, contrast, large text and overflow. Provide a non-gesture path for mechanical controls including the film door. Test reduced-motion behavior with the same state transitions.

## Verification and escalation

Verify semantics and reachability in Compose checks, then test TalkBack navigation and operation on a supported device. If hardware is unavailable, mark TalkBack behavior unverified.

## Output

Report the affected journey, accessibility settings, checks and physical-device gaps.
