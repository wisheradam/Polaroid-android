---
name: instantroom-data-integrity
description: 'Change InstantRoom Room schemas, migrations, preferences, capture journals or database transactions.'
---

# data integrity

## Required context

Read [storage ownership](../../../ARCHITECTURE.md#ownership-and-execution), Database.kt, exported schemas and affected PhotoRepository path.

## Procedure

Check supported migration chains and preserve archived photos and stored enum values. Trace journal write, transactional exposure consumption and recovery. Exercise duplicate callbacks and interrupted commit. Preserve capture/replacement serialization and consider compatibility of rollback with upgraded data.

## Verification and escalation

Run relevant migration and repository tests on representative existing data. Confirm photo references and counts survive upgrade. Stop if recovery or rollback requires a destructive step without authorization.

## Output

Report schemas, migrations, fixture provenance, recovery and upgrade evidence.
