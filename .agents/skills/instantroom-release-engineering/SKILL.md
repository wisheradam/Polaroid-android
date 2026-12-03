---
name: instantroom-release-engineering
description: 'Build, verify, sign, distribute or prepare a specific InstantRoom APK candidate.'
---

# release engineering

## Required context

Read [release procedure](../../../workflows/release.md), [Gradle commands](../../../TESTING.md#validate) and the target revision and signing context.

## Procedure

Verify branch/SHA and applicable gates. Build from that revision. Verify package, version, signature certificate and SHA-256. Compare installed and candidate certificates before upgrade. Download the authorized artifact and compare its checksum. Keep binaries out of Git unless repository policy requires them.

## Verification and escalation

Record build and installation results with exact artifact and source checksums. Stop an incompatible upgrade before risking user data. Obtain owner authorization for release, merge or deploy.

## Output

Report artifact link, metadata, compatibility, QA status and blockers.
