# Java code quality

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Source["Reviewed source"] -->|selects| Audit["Native analyzers"]
    Profile["Shared rules"] -->|configures| Audit
    Audit -->|retains| Evidence["Original reports"]
    Evidence -->|locates| Repair["Focused repair"]
    Repair -->|verifies| Tests["Contract tests"]
```

<details>
<summary><strong>Legend — finding and verification</strong></summary>

- The analyzers report against the source selected for the run.
- Each original report preserves the finding and its location.
- The closest existing contract test verifies a change in behavior.

</details>

<details>
<summary><strong>References — rules and execution</strong></summary>

- [Shared Java analysis profile](https://github.com/crististefanita/atf_j0/blob/main/atf-governance-kit/toolkit/README.md#shared-configuration-for-java-analysis)
- [ATF AI static analysis](https://github.com/crististefanita/ATF_AI/blob/main/docs/quality/Static_Analysis.md)
- [Native audit launcher](../../scripts/Run-CodeQuality.ps1)

</details>

| Check | What to read |
|---|---|
| Checkstyle | Imports, braces, statement layout and equality conventions |
| PMD | Design, correctness, concurrency, performance and Java best practices |
| CPD | Repeated code with both source locations |
| SpotBugs | Production and test bytecode findings |

## Run and read the audit

<details>
<summary><strong>Run the Java analyzers</strong></summary>

Use a clean checkout with JDK 21, Maven and PowerShell.

```powershell
pwsh -File scripts/Run-CodeQuality.ps1 -RunId quality-review
```

</details>

Open `artifacts/component/runs/quality-review/summary.tsv` to compare findings by module and tool. The bundle preserves native XML, analyzed sources, the Maven log and the source revision.

Read `status.txt` for completeness and `maven.log` for diagnostics. CI rejects rule drift, producer errors, missing reports and mismatched sources.

Verify behavioral changes with the closest existing contract test. Use the [test-change register](ATF_Test_Changes_Baseline.md#test-change-review) for protected paths.
