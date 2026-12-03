---
name: instantroom-motion-feedback
description: 'Change InstantRoom shutter, ejection, flash presentation, cartridge motion, sound or haptics.'
---

# motion feedback

## Required context

Read [motion and feedback](../../../DESIGN_SYSTEM.md#motion-and-feedback) and the affected stage or clock owner.

## Procedure

Separate visual timing from hardware behavior and persistent state. Drive shutter, ejection and insertion from accepted state or capture events. Tie sound and haptics to the event owner, not recomposition. Honor reduced-motion and feedback preferences independently. Trace pause, cancel and resume.

## Verification and escalation

Verify state timing and no duplicate effects under redraw or interruption. Use hardware for optical timing, audio and vibration claims. Flag unavailable device evidence.

## Output

Report timings by source, event ownership, checks and device gaps.
