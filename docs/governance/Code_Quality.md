# Java code quality

```mermaid
flowchart LR
    Source["Reviewed source"] -->|enrolls| Audit["Native analyzers"]
    Profile["J0 rule profile"] -->|configures| Audit
    Audit -->|retains| Evidence["Original reports"]
    Evidence -->|locates| Repair["Focused repair"]
    Repair -->|verifies| Tests["Existing contract tests"]
```

| Check | What to read |
| --- | --- |
| Checkstyle | Imports, braces, statement layout and equality conventions |
| PMD | Design, correctness, concurrency, performance and Java best practices |
| CPD | Repeated code with both source locations |
| SpotBugs | Production and test bytecode findings |

J0 supplies the [rule profiles](https://github.com/crististefanita/atf_j0/blob/main/atf-governance-kit/toolkit/README.md#shared-configuration-for-java-analysis) and reconciles each native report with the J8 source inventory. The Maven profile takes the four analyzers from [ATF AI](https://github.com/crististefanita/ATF_AI/blob/main/docs/quality/Static_Analysis.md).

## Run and read the audit

Run the launcher from an isolated, clean checkout with JDK 21, Maven and PowerShell.

```powershell
pwsh -File scripts/Run-CodeQuality.ps1 -RunId quality-review
```

Open `artifacts/runs/quality-review/summary.tsv` to compare findings by module and tool. The bundle includes the original XML, analyzed Java file hashes, Maven output and source revision. `status.txt` marks a complete capture. On failure, read `maven.log` and the diagnostic emitted by the adapter.

The audit fails on rule drift in CI, producer errors, missing reports or a mismatch with the enrolled sources. Findings guide the next repair. Verify behavioral changes with the closest existing contract test. Use the [test-change register](ATF_Test_Changes_Baseline.md#test-change-review) when the repair touches a protected path.
