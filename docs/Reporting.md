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

### Verify the published result

| Decision | Evidence to verify |
|---|---|
| Attach actions | Attach completed operations to the next checkpoint, then clear them. |
| Handle trailing actions | Keep unvalidated actions as execution steps. |
| Retain the original | The adapter writes `extent-report.html` in the isolated engine and timestamp directory. |
| Match the source | Check labels, expected and actual values and terminal verdict against the original HTML. |
| Admit a result | Refuse unfinished invocations and passing bodies without comparisons. |
| Preserve the cause | A rejection remains FAIL. A successful release preserves any body failure. |

- **Owned close.** Successful release records `AND Release configured browser` in TEARDOWN. On failure retain the original cause and omit the success marker.
- **Publication error.** Record a reporter failure after close as its own diagnostic. The browser operation retains its observed result.

## Presentation contract

The [comparison catalog](../artifacts/README.md) leads to the original before and after HTML, audit, native XML and execution receipts.

- `sourceInputs` binds the run to the page helpers, lifecycle, actions and selected provider. Admission detects stale sources and altered artifacts.

- Cells follow the shared 240-character preview. The neutral comparison retains
  complete supplied values; the visible preview alone is not their full audit.
- Every application checkpoint owns an inline PNG of the complete configured
  viewport. Image fitting preserves its aspect ratio and page context.
- UI-only events do not manufacture HTTP request/response evidence.
- Tests, Category, Fails and Overview are views of the same published evidence.
  Copies in secondary views must not satisfy original-owner assertions.

- Component controls inspect the original DOM, verdicts, action cardinality and collapsed state.
- Rendered review checks interaction, layout and independence from external resources.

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

1. Run the existing `ShopPurchaseUiIT` for the purchase with UI and browser API verification.
2. Open **Network Inspector** at the end of the test body for methods, routes, statuses and checkpoint correlation.
3. Open **API validation** at the checkpoint for the original redacted exchange, including when a UI observation fails.

| Evidence | Ownership | Check |
|---|---|---|
| UI | Expected/actual values and full capture | Comparison in authored checkpoint order |
| API | Passive exchanges with private fields redacted | Exact origin and request-start fence |
| Network Inspector | One index of observed exchanges per phase | The report audit reconciles signatures, responses and counts against the source events |
| audit.json | Source-event projection, method, engine and PNG digests | Reconcile named native XML and original HTML |
| Release | Original files and pinned execution inputs | Governance admission before retention |

| Check | Scope |
|---|---|
| Published inspector | Common structure and simple UI evidence |
| Nested UI + API | Original checkpoint ownership, counts, cells and PNG digests. The total comparison can reject a checkpoint whose UI checks pass. |
| Missing response | Explicit capture gap and original comparison rejection. Keep the primary cause alongside the library diagnostic. |
| Missing observed value | Keep Actual empty and the verdict in its own column. The audit checks each cell by position. |

[RAG review](RAG.md) requires rendered review at 1100 px in TAB MCP for layout and interaction.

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
