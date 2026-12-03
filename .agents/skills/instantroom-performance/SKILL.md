---
name: instantroom-performance
description: 'Diagnose InstantRoom latency, memory pressure, startup stalls, frame drops, recomposition or ANRs.'
---

# performance

## Required context

Read relevant [metric definitions](../../../METRICS.md), affected subsystem, and the reported build/device conditions.

## Procedure

Reproduce and collect a baseline with a scoped timer, trace or memory capture. Inspect main-thread I/O, recomposition, bitmap lifetimes, CameraX binding and startup work where implicated. Fix one supported cause and repeat the workload under matching conditions.

## Verification and escalation

Compare before and after with the same build mode, device, data, settings and metric method. Verify affected behavior. If runs are incomparable, report observations without an improvement claim.

## Output

Report workload, environment, before/after measurements or blocker, and regression results.
