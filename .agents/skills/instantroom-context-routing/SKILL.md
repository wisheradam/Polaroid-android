---
name: instantroom-context-routing
description: 'Route ambiguous or cross-domain InstantRoom requests when the primary subsystem is unclear.'
---

# context routing

## Required context

Read [AGENTS.md](../../../AGENTS.md) and the [routing matrix](../../../workflows/SKILL_ROUTING.md).

## Procedure

Identify the requested outcome and owning subsystem. Select one primary Skill. Open the smallest source and contract sections that can resolve the task. Add a secondary Skill only for a concrete dependency with a separate verification requirement. Reuse evidence if its revision, environment and scope still apply. Compare implementation claims with source and visual authority with approved handoff.

## Verification and escalation

Check that each loaded source answers a task question. If evidence conflicts and would change the requested outcome, record both sources and escalate the decision.

## Output

Return the primary route, essential references, secondary dependency if any, and unresolved authority questions.
