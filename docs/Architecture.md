# Architecture and lifecycle

Core owns immutable settings and evidence values. UI owns the neutral contract;
the selected provider owns every browser resource. JUnit and Reporting are
consumer adapters, so a page never imports WebDriver or Playwright.

## Module ownership

```mermaid
flowchart LR
    Core["atf-core\nsettings and comparisons"] --> UI["atf-ui\nneutral contract"]
    UI --> Providers["Playwright / Selenium\nprovider mechanics"]
    Tests["atf-tests\napplication checks"] --> UI
    Tests --> Shop["atf-shop"]
    Shop --> UI
    UI --> API["atf-api"]
    RAG["atf-rag"] --> API
    JUnit["atf-junit\nlifecycle adapter"]
    Reporting["atf-reporting\nconsumer adapter"]
    Tests --> JUnit
    JUnit --> Reporting
    Governance["atf-governance\nsource and document controls"] -. inspects .-> Core
    Governance -. inspects .-> Reporting
```

<details>
<summary>Legend — ownership and dependency direction</summary>

Solid arrows show runtime composition. The dashed arrows show governance
inspection only; governance does not become a runtime dependency of the
application scenario. Application tests own business expectations, providers
own browser mechanics, and Reporting owns the published renderer boundary.

</details>

<details>
<summary>References — source and review scope</summary>

[Module rules](../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Jupiter lifecycle](../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

```mermaid
flowchart LR
    Config["Capture settings"] --> Provider["Select provider"]
    Provider --> Browser["Acquire browser"]
    Browser --> Test["Run test"]
    Test --> Evidence["Publish comparisons"]
    Evidence --> Cleanup["Release resources"]
    Cleanup --> Close["Close Extent"]
```

<details>
<summary>Legend — ownership and proof</summary>

The diagram is execution order, not Maven dependency direction. Configuration failure precedes browser allocation. A later cleanup failure is suppressed on an existing primary cause; a cleanup-only failure still rejects the run.

</details>

<details>
<summary>References — source and review scope</summary>

[Module rules](../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Jupiter lifecycle](../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

## Evidence semantics

| Item | Meaning |
|---|---|
| ACTION | The browser operation completed; it does not prove a business requirement |
| VALIDATION | Full expected/actual values and an independently computed result |
| FAILURE | The original operation or lifecycle cause, with owned evidence |
| Scenario outcome | JUnit outcome reconciled with recorded comparison failures |

The audit trail follows one visible chain in the generated report:

| Audit unit | Report evidence | Decision owner |
|---|---|---|
| GIVEN | Configured engine and setup phase | JUnit adapter |
| WHEN | Completed action with target and elapsed time | Selected UI provider |
| THEN | Checkpoint with expected, actual and captured viewport | Consumer comparison |
| RESULT | PASS, FAIL or SKIP after teardown | JUnit and Reporting adapter |

The adapter rejects a passing UI scenario without an auditable comparison.
Phase timing separates screenshot capture and publication from execution. A
failed test does not automatically turn successful resource release into a failed teardown.

Screenshots preserve the complete configured viewport. The library fits the
image and keeps its aspect ratio; the adapter neither crops the page nor forks
the renderer. The report is published after all invocation scopes close.

Jupiter callbacks admit sequential execution before allocation. Each invocation
receives a fresh browser; the class owns the report session. The last callback
closes and inspects HTML against the source-authored phase/comparison inventory.
UI cards never require invented HTTP evidence.

Application page helpers depend only on the neutral UI module. JUnit composition and both browser providers are test-scoped dependencies of the application module; each provider and the reporting adapter keep their own component checks.

Shop stages own application routes and independent expectations. Providers observe the same browser traffic through a neutral journal; they never replay mutations. RAG reads context and evidence without becoming a runtime dependency of application tests.
