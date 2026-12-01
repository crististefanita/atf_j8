# Auditable Extent evidence

The consumer supplies observations and evaluated comparisons. The published
Reporting library owns HTML, styling, redaction and interaction.

```mermaid
flowchart LR
    Setup["GIVEN setup"] --> Mechanics["WHEN action"]
    Mechanics --> Checkpoint["THEN checkpoint"]
    Observation["Captured state"] --> Comparison["Expected / actual"]
    Comparison --> Checkpoint
    Checkpoint --> Actions["Collapsed Actions table"]
    Checkpoint --> Assertions["Assert table"]
    Checkpoint --> Image["Full viewport PNG"]
    Assertions --> Verdict["RESULT verdict"]
```

<details>
<summary>Legend — independent evidence owners</summary>

Arrows show publication ownership. `GIVEN` establishes the configured context,
`WHEN` records completed mechanics, and `THEN` binds the observation to an
expected/actual comparison. The screenshot provides page context and does not
decide whether an expectation passed; `RESULT` is the explicit verdict. Each
completed action is attached once.

</details>

<details>
<summary>References — source and review scope</summary>

[Event mapping](../atf-reporting/src/main/java/com/atf/reporting/ReportCase.java); [Component proof](../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java).

</details>

## Read a scenario

| Surface | Interpretation |
|---|---|
| SETUP | Browser acquisition and setup outcome |
| TEST BODY | Executed operations and explicit business comparisons |
| UI validation | One checkpoint with its own comparisons and captured viewport |
| Actions | Mechanics completed before this checkpoint; collapsed by default |
| Assert | ASSERTION, EXPECTED, ACTUAL and RESULT belong to the same observation |
| TEARDOWN | Actual resource release, with its own outcome |

## Evidence contract

| Source event | HTML evidence | Owner | Proof limit |
|---|---|---|---|
| `GIVEN` | Setup phase and configured engine | JUnit adapter | Establishes context; it does not prove business acceptance |
| `WHEN` | Completed action, target and elapsed time | Selected UI provider | Proves mechanics only; a click is not a requirement verdict |
| `THEN` | Checkpoint with expected and observed values | Consumer comparison | Owns the semantic decision and its failure evidence |
| `RESULT` | Terminal PASS, FAIL or SKIP after teardown | JUnit and Reporting adapters | Reconciles lifecycle outcome with comparison ownership |

The table is the shortest review route from a source-authored event to the
rendered claim. If a row has no owner or proof limit, the report is descriptive
but not auditable.

Completed operations preceding a checkpoint are attached to that checkpoint and
then cleared. Later checkpoints do not inherit earlier actions. Trailing actions
without a validation remain execution steps and do not become business proof.

The generated artifact is always named `extent-report.html` inside the isolated
engine/timestamp directory. This stable name makes a retained report directly
recognisable without changing the published Reporting library or copying its
renderer. The component contract checks the source labels, expected/actual
values, terminal verdict and the independently inspected HTML.

The adapter preserves the original failure. A rejected comparison remains FAIL
even if a caller requests PASS; successful teardown does not hide a failed body.
An unfinished invocation or a passing body without comparisons is rejected.

## Presentation contract

- Cells follow the shared 240-character preview. The neutral comparison retains
  complete supplied values; the visible preview alone is not their full audit.
- Every application checkpoint owns an inline PNG of the complete configured
  viewport. Image fitting preserves its aspect ratio and page context.
- UI-only events do not manufacture HTTP request/response evidence.
- Tests, Category, Fails and Overview are views of the same published evidence.
  Copies in secondary views must not satisfy original-owner assertions.

Component controls inspect the original DOM, reject altered verdicts and verify
action cardinality and collapsed state. Browser audits additionally check
disclosure interaction, layout and external-resource independence.

See [testing strategy](Testing.md), [architecture](Architecture.md) and the
[report catalog](../artifacts/reports/README.md) for selection and retained proof.
