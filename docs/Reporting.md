# Auditable Extent evidence

The consumer supplies observations and evaluated comparisons. The published
Reporting library owns HTML, styling, redaction and interaction.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Setup["GIVEN setup"] -->|prepares| Mechanics["WHEN action"]
    Mechanics -->|reaches| Checkpoint["THEN checkpoint"]
    Observation["Captured state"] -->|feeds| Comparison["Expected / actual"]
    Comparison -->|supports| Checkpoint
    Checkpoint -->|retains| Actions["Actions and capture"]
    Checkpoint -->|retains| Assertions["Assert table"]
    Assertions -->|determines| Verdict["RESULT verdict"]
```

<details>
<summary><strong>Legend — independent evidence owners</strong></summary>

- Arrows connect source-authored events to their checkpoint evidence and explicit verdict.
- GIVEN establishes context; WHEN records mechanics; THEN owns expected/actual comparisons.
- A full viewport supplies page context, not a verdict. Each completed action belongs to one checkpoint.

</details>

<details>
<summary><strong>References — source and review scope</strong></summary>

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

Completed operations preceding a checkpoint are attached to that checkpoint and then cleared. Later checkpoints do not inherit earlier actions.

Trailing actions without a validation remain execution steps and do not become business proof.

The generated artifact is always named `extent-report.html` inside the isolated engine/timestamp directory.

This stable name makes a retained report directly recognisable without changing the published Reporting library or copying its renderer.

The component contract checks the source labels, expected/actual values, terminal verdict and the independently inspected HTML.

The adapter preserves the original failure. A rejected comparison remains FAIL even if a caller requests PASS; successful teardown does not hide a failed body.

An unfinished invocation or a passing body without comparisons is rejected.

Successful owned close publishes `AND Release configured browser` in TEARDOWN. A close failure retains its original cause and publishes no success breadcrumb.

Reporter failures after close remain diagnostic failures without relabeling the browser operation itself as failed.

## Presentation contract

External evidence bundles keep the original HTML and native XML beside a verification receipt.

The catalog retains the stable Extent pair and the qualified [Pliers cohort](../artifacts/reports/shop-pliers-20261209/manifest.json). The cohort includes native results, audit, lifecycle and input receipts.

Its `sourceInputs` digests bind the test to the page helpers, lifecycle, actions and selected provider that produced the evidence.

Governance rejects stale sources or altered artifacts; a passing receipt does not certify layout.

- Cells follow the shared 240-character preview. The neutral comparison retains
  complete supplied values; the visible preview alone is not their full audit.
- Every application checkpoint owns an inline PNG of the complete configured
  viewport. Image fitting preserves its aspect ratio and page context.
- UI-only events do not manufacture HTTP request/response evidence.
- Tests, Category, Fails and Overview are views of the same published evidence.
  Copies in secondary views must not satisfy original-owner assertions.

Component controls inspect the original DOM, reject altered verdicts and verify action cardinality and collapsed state.

Browser audits additionally check disclosure interaction, layout and external-resource independence.

See [testing strategy](testing/README.md), [architecture](architecture/Architecture.md) and the
[report catalog](../artifacts/README.md) for selection and retained proof.

<details>
<summary><strong>Rendered review and upstream display scope</strong></summary>

Use the separately selected `atf-debug-ui` inspector over read-only loopback and open its printed HTTP URL in TAB MCP. A Windows browser is not part of this review workflow.

The inspector remains outside the ATF runtime dependencies.

The [reference display contract](https://github.com/crististefanita/atf_j1/blob/bddf953c0fd35cd3d48fc6e07f938c9c353b293f/docs/reporting/ATF_Reporting_Display_Contract.md)
requires semantic evidence before DOM, computed-style and interaction checks.
Passing HTML markers alone does not establish readability.

The 1100 px review opens every Actions sequence and reconciles its inventory with the authored audit. Measure the actual width, all six columns and clipped cells.

Only a qualified library publication can close the finding; generated HTML remains original.

</details>

## Passive UI and API correlation

UI+API checkpoints attach requests and responses observed in the same browser. Validations retain status, product and cart identity, quantity, invoice and independent total.

Run the existing `ShopPurchaseUiIT` to see the full purchase with UI and browser API validation. In the Extent report, open **Network Inspector** at the end of the test body for methods, routes, HTTP statuses and checkpoint correlation. The original redacted request and response remain under **API validation** at each checkpoint, including when a UI observation fails.

| Evidence | Ownership | Check |
|---|---|---|
| UI | Expected/actual values and full capture | Comparison in authored checkpoint order |
| API | Passive exchanges with private fields redacted | Exact origin and request-start fence |
| Network Inspector | One index of observed exchanges per phase | The report audit reconciles signatures, responses and counts against the source events |
| audit.json | Source-event projection, method, engine and PNG digests | Reconcile named native XML and original HTML |
| Release | Original files and pinned execution inputs | Governance admission before retention |

The published inspector checks common structure and the simple UI profile.

For nested UI+API, the adapter checks checkpoint ownership, cardinality, cells and PNG digests on the original HTML.

A negative control rejects an API total mismatch even when UI passes.

[RAG review](RAG.md) keeps this limit explicit. DOM inspection does not replace visual review at 1100 px in TAB MCP.

An unavailable API body remains a capture gap. The comparison keeps its original rejection.

The adapter recognizes the library’s secondary finding for that gap and preserves the primary failure.

Absent observations retain empty cells and the rejected verdict in the report. The audit compares every cell by position; an absent value cannot remove the Actual column or shift the verdict into it.

<a id="actions-readability"></a>
## Actions readability at 1100 px

The published Reporting library fits flexible columns to the host while preserving time, result and headers. Targets over 64 characters use a closed disclosure with complete redacted, escaped text.

- Open every long selector disclosure. Check every ACTION row and all six columns.
- Reject clipped cells or horizontal overflow in the expanded view. A style that hides overflow leaves the defect in place.

Governance reconciles actual TAB MCP geometry, the selected HTML hash and the audit action inventory.

[RenderingReview](../atf-governance/src/main/java/com/atf/governance/review/presentation/RenderingReview.java) rejects a PASS badge with scrolling or incomplete coverage and names its owner and recheck command.

At 1100 px, use these bounds when reviewing the original layout.

| Region | Width or inset |
|---|---|
| Scenario list | 240 px |
| Detail surface | At least 760 px |
| Actions table | At least 600 px |
| Cumulative evidence inset | At most 100 px |

These measurements supplement complete row reconciliation; they do not justify hiding content.

One original report covers the whole engine selection. Choose each named scenario in its navigation list; its checkpoints, comparisons and outcome remain independent.

[Result interpretation](testing/Results.md) explains the reading order.
