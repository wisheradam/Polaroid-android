# release

**Trigger**

Prepare a specified revision for distribution or acceptance.

**Minimum context**

Target SHA, [quality gates](../TESTING.md#manual-acceptance-and-review-gates), signing context and roadmap blockers.

**Procedure**

Build from the target revision, verify package, version, signature and checksum, then test installation or compatible upgrade. Attach the artifact within the authorized channel.

**Validation gate**

Require applicable device/product acceptance and owner authorization before merge or deployment.

**Output**

Traceable artifact, QA results and release decision.
