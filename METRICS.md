# Product and engineering metrics

Use [PRODUCT.md](PRODUCT.md) for behavior and [TESTING.md](TESTING.md) for quality gates. No production telemetry or targets are verified. Existing Room records, device diagnostics and CI results support scoped measurements. They do not provide population estimates.

| Metric | Definition | Measurement method | Source | Status | Target |
|---|---|---|---|---|---|
| Activation | First launches that complete the first film load | Divide completed activations by eligible first launches in a defined cohort and window | Proposed first-launch and first-load events | PROPOSED | TBD |
| First capture | Elapsed time from first launch to first archived exposure | Report median and 95th percentile, plus the share completing within the study window | Proposed paired events or consented observation | PROPOSED | TBD |
| Capture completion | Archived exposures divided by accepted capture requests | Correlate attempts and terminal outcomes. Report failures and cancellations separately | Room archive for successes and instrumented test harness for attempts | Available in controlled tests. Field rate NOT VERIFIED | TBD |
| Cartridge loading success | Committed replacements divided by initiated sessions | Track unique operation IDs. Separate explicit cancellation and interruption | Room and manual-load session in controlled tests | Available in controlled tests. Field rate NOT VERIFIED | TBD |
| Photo development | Eligible prints reaching completed development within a defined window | Compare stored progress at study checkpoints. Separate accessible and shake paths where available | Local photo records and controlled observation | Local state exists. Cohort metric PROPOSED | TBD |
| Retention | Share of first-launch cohort returning on day 1 or day 7 | Count qualifying foreground sessions by cohort day and disclose incomplete windows | Proposed consented, pseudonymous session events | PROPOSED | TBD |
| Performance | Startup and capture-to-archive latency | Measure median and 95th percentile by device, OS, build and cold/warm state | Controlled device traces and test timestamps | Method PROPOSED. Baseline NOT VERIFIED | TBD |
| Crashes | Sessions ending in an app crash divided by observed sessions | Attribute crash diagnostics to build and study session | Device diagnostics and test-run records. Field session source proposed | Field rate NOT VERIFIED | TBD |
| ANRs | Sessions with an app-attributed ANR divided by observed sessions | Review Android ANR diagnostics and distinguish OS incidents | ADB/device diagnostics and controlled sessions | Field rate NOT VERIFIED | TBD |
| Build reliability | Successful completed APK build jobs divided by eligible completed jobs | Track a fixed workflow and date range. Report cancellations separately | GitHub Actions Android review runs | Existing CI source. Aggregate NOT VERIFIED | TBD |
| Regression rate | Changes with a confirmed regression divided by reviewed changes in the same cohort | Link defects to introducing changes using one attribution policy and review window | PRs, issues and comparable test runs | Tracking method PROPOSED | TBD |

For each measurement record build SHA, observation window, cohort or test environment, denominators and exclusions. Prefer local tests and consented studies. Adding collection or sharing requires explicit product/privacy review. Keep photos, raw identifiers and customer records out of metric events and this repository.
