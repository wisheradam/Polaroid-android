---
name: instantroom-photo-pipeline
description: 'Change InstantRoom photo processing, orientation, crop, treatment, booth composition, captions or export.'
---

# photo pipeline

## Required context

Read [imaging ownership](../../../ARCHITECTURE.md#ownership-and-execution), FilmProcessor.process and the affected BoothRenderer, CaptionRenderer or PhotoExport path.

## Procedure

Preserve originals and inspect EXIF before crop. Trace paper and aperture geometry, masks, treatment and output aspect. Keep bitmap decode and image I/O off the UI thread. Check booth source order, caption derivatives and save/share gating. Keep retries recoverable and derivatives outside the exposure transaction.

## Verification and escalation

Use a reproducible image fixture to compare orientation, pixels, output dimensions and file handling. Run affected renderer, booth or repository tests. Account for missing originals explicitly.

## Output

Report input fixture, expected and observed output, memory constraints and recovery evidence.
