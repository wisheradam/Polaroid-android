# InstantRoom agent instructions

InstantRoom is a Kotlin/Jetpack Compose Android app in the [Polaroid-android repository](https://github.com/wisheradam/Polaroid-android). The Gradle project is in [android/](android/). Android-independent rules live in [core](android/core/src/), and Android implementation lives in [app](android/app/src/). See [README.md](README.md) for the documentation index.

## Start here

1. Read the current request and this file. Inspect the relevant source and tests before editing.
2. Follow the routing table for context that the task actually needs. For cross-domain tasks, load only the relevant sections of the additional documents.
3. Use targeted searches for paths, symbols and tests. Reuse evidence already verified for the working revision. Recheck facts when the revision or scope changes.
4. Use Figma, external tools and skills when local evidence is insufficient or the task requires them. Keep validation proportional to the risk.

| Task intent | Read |
|---|---|
| Product behavior or requirements | [PRODUCT.md](PRODUCT.md) |
| Architecture or refactoring | [ARCHITECTURE.md](ARCHITECTURE.md) |
| UI, animation or Figma integration | [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md) |
| Tests, regression or release | [TESTING.md](TESTING.md) |
| New features or prioritization | [ROADMAP.md](ROADMAP.md) |

For measurement use [METRICS.md](METRICS.md). For customer evidence use [customers/](customers/). Open a matching [workflow](workflows/README.md) or repository [skill route](workflows/SKILL_ROUTING.md) only when relevant.

Do not concatenate all project documentation by default. Keep findings and progress short. Put durable decisions in the appropriate repository document so later sessions can retrieve them.

## Implementation rules

- Preserve working behavior and compatibility with existing data. Keep persisted identifiers stable unless the task includes a migration.
- Reuse approved components and existing logic. Check the design-to-code mapping before changing visuals. Obtain authorization before overwriting approved Figma designs.
- Keep the diff focused. Upgrade dependencies when the requested change or a verified compatibility issue requires it.
- Derive requirements from the request, current source, tests and recorded decisions. Treat proposals as proposals. Mark uncertain claims `NOT VERIFIED` and record unresolved conflicts with their sources.
- Add regression coverage appropriate to the change. Validate with the applicable checks in [TESTING.md](TESTING.md).

## Git and completion

- Verify the target branch and base commit. Use a scoped branch and focused commits. Include generated files only where repository conventions require them, such as exported Room schemas when the schema changes.
- Create a PR when requested. Confirm its target and actual state. Merge or deploy only with explicit authorization.
- Before reporting completion, verify the requested behavior, relevant tests, regressions and deliverables. Record blocked or unexecuted checks accurately.
- Report the result, changed files, test and build outcome, open issues, and PR or artifact links when applicable.

## Maintain the knowledge base

Update the affected owner document in the same PR when its facts change. Keep useful historical links and avoid copying release histories into multiple files.

| Change | Owner |
|---|---|
| Agent workflow | [AGENTS.md](AGENTS.md) |
| Product behavior | [PRODUCT.md](PRODUCT.md) |
| Architecture or state ownership | [ARCHITECTURE.md](ARCHITECTURE.md) |
| Approved visual contract or asset integration | [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md) |
| Test strategy or quality gates | [TESTING.md](TESTING.md) |
| Planned work or priorities | [ROADMAP.md](ROADMAP.md) |
