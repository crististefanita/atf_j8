# Read outcomes and evidence

A result answers a declared question within a proof boundary. Read the original cause, comparisons and observed context before deciding whether a change is acceptable.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From a business question to a review decision
    accDescr: Expected values and observed evidence support the native outcome. The original Extent report supports its review.
    Question["Business question"] -->|sets| Oracle["Expected value"]
    Question -->|directs| Observation["UI / API evidence"]
    Oracle -->|informs| Verdict["Native outcome"]
    Observation -->|informs| Verdict
    Verdict -->|links| Review["Original Extent"]
    Review -->|supports| Decision["Review decision"]
```

<details>
<summary><strong>Legend — meaning and limits</strong></summary>

- An action shows what happened; a comparison decides whether the expectation was satisfied.
- UI-only evidence establishes a UI claim. Passive API evidence adds correlated exchanges without replaying mutations.
- A passed framework control does not establish that the deployed application passed.
- A native result and its original report describe the same invocation; another run cannot fill an evidence gap.

</details>

<details>
<summary><strong>References — result ownership</strong></summary>

[Strategy](README.md); [reporting contract](../Reporting.md); [native lifecycle](../../atf-junit/README.md); [accepted originals](../../artifacts/README.md).

</details>

## Interpret the result

| Observation | Meaning | Next decision |
|---|---|---|
| PASS | Owned comparisons and lifecycle completed successfully | Check the scope and original expected/observed values |
| FAIL | A comparison, operation, setup or cleanup failed | Preserve the first cause and supporting diagnostics before repair |
| SKIP | Explicit disabling or a native abort prevented acceptance | Explain the missing proof; do not promote it to a pass |
| Governance refusal | Evidence, ownership or documentation violates a contract | Follow the rule's owner, repair hint and recheck command |
| Native PASS · budget overrun | The functional verdict remains; measured acquisition, release or publication exceeded its declared ceiling | Keep the cohort unadmitted; preserve timings and diagnose before another qualification |
| Negative component control | The expected defect was rejected and a real repair accepted | Read the enclosing native result, not an inner diagnostic badge |

## Read one engine report

| Reading step | What to establish |
|---|---|
| Choose the scenario | Business intent and the named native method |
| Read GIVEN and WHEN | Setup context and actions performed by this invocation |
| Read a failed `await` | Named expectation, safely retained last observation, elapsed time and original cause |
| Inspect THEN | Independent expectations, observed values and comparison verdicts |
| Open evidence | Complete targets, captures, correlated API comparisons and explicit capture gaps where applicable |
| Check RESULT and cleanup | Terminal outcome, owned release result and separate timing; cleanup cannot erase a body failure |

### Invocation and lifecycle

- **Per invocation.** Each scenario owns its browser, data, comparisons and terminal outcome. One original Extent report groups the scenarios for each configured engine.
- **Readiness.** `await` uses one monotonic deadline for polling, reading and evaluation. Expiry records one failed observation. An active browser read can defer release.
- **Admission.** Current application admission accepts lifecycle schema `2` or `3` with `releaseStatus: RELEASED` for each invocation. Schema `3` records the ordered provider release phases.
- **Timing.** The [qualification limits](Performance.md#qualification-limits) distinguish browser release from report publication.

<a id="match-original-shop-run"></a>

### Match the native outcome to its original

- **Catalog.** Use the capture's `execution.json` to locate the original evidence for the requested Shop execution.
- **Admission.** [Governance verifies the requested execution](../../atf-governance/README.md#shop-receipt-admission) against its original Surefire result, audit and Extent HTML.
- **Archived examples.** [Receipt after refactoring](../../artifacts/after/execution.json) · [Earlier independent receipt](../../artifacts/before/execution.json)
- [Original Surefire result after refactoring](../../artifacts/after/junit.xml) · [Earlier Surefire original](../../artifacts/before/junit.xml)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Original evidence for one Shop invocation
    accDescr: Governance admits the native result, audit and Extent report when they belong to the requested invocation.
    Jar["Reporting in Shop JVM"] -->|emits origin| Surefire["Surefire result"]
    Jar -->|records origin| Audit["Audit"]
    Surefire -->|identifies run| Receipt["Execution receipt"]
    Audit -->|matches run| Receipt
    Audit -->|identifies| Extent["Original Extent"]
    Receipt -->|feeds| Check["Governance"]
    Check -->|admits| Extent
```

<details>
<summary><strong>Legend — selection and run identity</strong></summary>

- The receipt names the source, engine and native selection. It binds the original Surefire result, audit and Extent HTML.
- The Surefire case carries exactly one matching `ATF_REPORT_RUN` marker. The audit identifies the same run and the original HTML.
- **Reporting origin.** A new receipt matches the JAR observed in the Shop JVM to the execution and report recorded by Surefire and the audit.
- **Requested execution.** Each receipt belongs to one run. The same Reporting JAR can appear in several runs.

</details>

<details>
<summary><strong>References — original evidence and ownership</strong></summary>

- [Comparison catalog](../../artifacts/README.md)
- [Reporting origin at capture](../../atf-reporting/README.md#reporting-to-shop)

</details>

- **Archive.** Each captured run keeps its original schema. The [Reporting adoption record](../../lib/reporting-verification.json) covers its own Maven selection.
- **Selection.** The [bundle review](../../atf-governance/src/main/java/com/atf/governance/review/BundleReview.java) admits the full engine selection. Both engines support the same business propositions.
- **Replay.** [LangGraph replay rules for archived and requested executions](../RAG.md#langgraph-review).

<a id="shop-f078-original-reports"></a>

### Original Shop reports for F-078

The [original Selenium and Playwright reports for the historical F-078 Shop run](../../artifacts/README.md#shop-original-run) lead to the pinned manifest, source revision and native results for both engines.

<a id="shop-checkpoint-api-parity"></a>

### Shop checkpoint and API parity

The archived Selenium and Playwright cohort covers all six Shop cases against the same checkpoint and API contract. The [checkpoint parity catalog](../../artifacts/README.md#shop-checkpoint-parity) gives the producing revision and links the original native evidence.

## Keep claims current

- Open both original reports, native results and audit through the [comparison catalog](../../artifacts/README.md).
- Read counts and timings from the qualified run. Compare engines by named methods and authored contracts.
- Rerun the affected selection when executable owners change.
