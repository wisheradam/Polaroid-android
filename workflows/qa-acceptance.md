# qa acceptance

**Trigger**

Validate a change or review a candidate artifact.

**Minimum context**

Changed paths, [test selection](../TESTING.md#select-checks-by-change), build SHA and applicable checklist sections.

**Procedure**

Run scoped checks, record environment and failures, then execute applicable manual scenarios with the same artifact.

**Validation gate**

Record failures and skipped checks. Separate simulated and hardware results.

**Output**

Pass/fail record by scenario and a readiness assessment.
