# Testing strategy

Verify a contract at the smallest layer that can observe its failure. Components
and governance protect the framework; the existing six shared scenarios observe
the deployed application through Playwright or Selenium.

```mermaid
flowchart LR
    Case["Shared business test"] --> Choice{"ui.engine"}
    Choice --> PW["Playwright"]
    Choice --> SE["Selenium"]
    PW --> Site["Practice Shop"]
    SE --> Site
    Site --> Facts["Observed UI and passive API"]
    Facts --> Verdict["Independent comparisons"]
    Verdict --> Report["Extent evidence"]
```

<details>
<summary>Legend — selection and proof</summary>

- Provider selection changes browser mechanics while preserving the same method and expected values.
- UI-only scenarios own UI proof; UI+API scenarios correlate passive exchanges from that browser.
- Observing a page or completing an action is not acceptance; an independent comparison decides the verdict.

</details>

<details>
<summary>References — selection and lifecycle</summary>

[Application selection](../../atf-governance/contracts/shop/evidence-contract.json); [Native lifecycle controls](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java); [Scenario contract](../PracticeShop.md).

</details>

## Select the layer that can observe the failure

| Layer | What it decides | Proof limit |
|---|---|---|
| Components | Configuration, traffic capture, event mapping and lifecycle contracts | Controlled inputs do not qualify the deployed application |
| Governance | Source boundaries, documentation structure and evidence integrity | A valid structure does not prove complete semantic correctness |
| Application | Catalog identity and the five existing purchase intents | Each real engine selection needs its own native results |
| Artifact review | Agreement between original HTML, audit and native outcomes | DOM admission and rendered readability are separate checks |

## Existing application selection

| Scenario | Evidence mode | Acceptance question |
|---|---|---|
| Catalog identity | UI_ONLY | Does the selected product keep its identity on the detail page? |
| Guest purchase | UI_API | Do UI and passive API evidence agree with the independent order expectations? |
| Guest UI-only purchase | UI_ONLY | Does the UI satisfy the declared purchase expectations? |
| Consolidated UI flow | UI_ONLY | Does one consolidated UI checkpoint retain all ordered expectations from the flow? |
| New-account purchase | UI_API | After explicit registration, does purchase evidence remain correlated? |
| Existing-account purchase | UI_API | After explicit sign-in, does purchase evidence remain correlated? |

The [application contract](../PracticeShop.md) owns account preparation and exact
assertions. UI-only does not imply an API verdict. Setup account operations are
distinct from purchase checkpoints; the providers never replay a mutation to repair evidence.

## Match the change to its proof

| Changed owner | Required verification | Keep unchanged |
|---|---|---|
| Executable runtime, scenario or public settings | Owner controls and affected existing engine selections | Independent expectations and original failure causes |
| RAG or governance algorithm | Relevant negative/repair probes and framework verification | Original application evidence, when every executable input digest still matches |
| Documentation | Source review, structural controls and the actual paired audit | Technical facts, recipe semantics and EN/RO path correspondence |
| Shared governance publication | Producer proof, loaded JAR, admitted scope and preserved native discovery | Local policy and historical evidence; a changed POM cannot reaccept an old execution |
| Reporting publication | Producer proof, consumer controls and original rendered review | The exact published pair and source-authored audit values |

Default verification runs components and governance. The ui profile adds the six
application methods; it does not create separate Selenium and Playwright test sources.
Current framework results and historical executions have separate homes in the
[artifact catalog](../../artifacts/README.md).

<details>
<summary>Execution recipes — default and existing browser selections</summary>

Run from the reactor root after satisfying [configuration](../Configuration.md) and
[account prerequisites](../PracticeShop.md).

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

After moving resource ownership, use a clean owner build so deleted resources
cannot remain in an incremental classpath. Preserve unsuccessful diagnostics
outside qualified release folders; a new digest alone is not a new execution.

</details>

## Interpret outcomes

| Outcome | Interpretation | Review boundary |
|---|---|---|
| PASS | Lifecycle and owned comparisons passed | A UI test without comparisons cannot become PASS |
| FAIL | The operation, comparison or lifecycle cause remains visible | Successful release cannot erase a failed body |
| SKIP | Explicit disabling or consumer abort remains distinct | Failed initialization and failed cleanup do not become SKIP |
| Negative controls | The enclosing test confirmed the intended refusal and repair | Inner FAIL diagnostics are not extra application executions |

Qualify engines sequentially and reconcile class, method and source identity,
not just test counts. Native JVM memory is separate from the browser; setup,
comparisons and release have distinct evidence and costs.

[Provider preparation](../../atf-playwright/README.md#browser-preparation) owns
Chromium installation; [best practices](../BestPractices.md) owns test authoring.

[Interpreting results](Results.md) explains how to read outcomes and original evidence.

## Startup and release budgets

Run the complete existing selection once per engine in a sequential JVM. The JVM reuses loaded Java classes and one report session; each invocation still starts and releases its provider SDK/browser resources. Prepared browser caches exclude first-time installation from this qualification.

| Measured phase | Qualification ceiling | Ownership |
|---|---|---|
| Browser acquisition | 90 s for the first invocation; 60 s thereafter | Selected provider and host/SDK |
| Scenario preparation | Measured separately | Application fixture and its bounded operations |
| Browser release | 90 s per invocation | Selected provider and host/SDK |
| Report open / close | 30 s / 60 s per selection | Shared Reporting adapter |

These are scoped operational ceilings, not speed guarantees on every machine. Monotonic lifecycle measurements and the exact native selection must accompany acceptance. Preserve a budget overrun and investigate the host, SDK and resource owner before changing a limit. Application observation timeout is a separate configuration contract.

The first invocation is process-cold; later invocations are process-warm. Their order must match the source-authored audit. Samples use prepared SDK/browser caches; they do not measure installation on a clean machine. Record the sample conditions and measured costs in external qualification evidence. Application setup can contain several bounded UI operations, so its total is recorded separately from browser acquisition.
