---
name: instantroom-camera-hardware
description: 'Fix InstantRoom CameraX binding, capture, lens switching, permissions or device flash behavior.'
---

# camera hardware

## Required context

Read [owner boundaries](../../../ARCHITECTURE.md#ownership-and-execution), CameraController.bind/unbind, captureWithLighting, CameraScreen and the affected RoomViewModel guard.

## Procedure

Trace permission denial and recovery, lifecycle binding, lens readiness and supported device capabilities. Confirm rear flash and front screen illumination use the appropriate path. Reproduce pause/resume, cancellation and errors. Keep one accepted capture in flight and preserve repository completion for a successfully submitted shot.

## Verification and escalation

Run affected CameraSwitchIntegrationTest or FlashControlIntegrationTest and available instrumentation. Verify permission, preview recovery and actual illumination on applicable hardware. Record unavailable hardware checks.

## Output

Report lens, device, revision, reproduction, capture accounting and remaining hardware risk.
