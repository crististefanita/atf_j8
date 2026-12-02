# Architecture and lifecycle

Core owns immutable settings and evidence values. UI owns the neutral contract;
the selected provider owns every browser resource. JUnit and Reporting are
consumer adapters, so a page never imports WebDriver or Playwright.

## Module ownership

```mermaid
flowchart LR
    Shop["atf-shop"] --> UI["atf-ui"]
    Shop -. test .-> JUnit["atf-junit"]
    Shop -. test .-> PW["atf-playwright"]
    Shop -. test .-> SE["atf-selenium"]
    PW --> UI
    SE --> UI
    JUnit --> UI
    JUnit --> Reporting["atf-reporting"]
    Reporting --> Core["atf-core"]
    UI --> Core
    UI --> API["atf-api"]
    API --> Core
```

<details>
<summary>Legend — ownership and dependency direction</summary>

- Solid arrows point from a consumer module to a compile dependency; dashed arrows are test-scoped composition.
- Providers depend on the neutral UI contract. Core never depends on UI or a provider.
- This view shows runtime and application composition; the root catalog also covers RAG and governance.

</details>

<details>
<summary>References — source and review scope</summary>

[Module rules](../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Jupiter lifecycle](../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

## Invocation lifecycle

```mermaid
flowchart LR
    Config["Capture settings"] --> Provider["Select provider"]
    Provider --> Browser["Acquire browser"]
    Browser --> Test["Run test"]
    Test --> Evidence["Publish comparisons"]
    Evidence --> Cleanup["Release resources"]
    Cleanup --> Close["Close Extent after selection"]
```

<details>
<summary>Legend — ownership and proof</summary>

- Arrows show execution order, separately from Maven dependency direction.
- Invalid configuration fails before browser allocation; each invocation owns acquisition and release.
- Cleanup preserves the primary failure. A cleanup-only failure still rejects the invocation.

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

Shop stages own application routes and independent expectations. Providers observe the same browser traffic through a neutral journal; they never replay mutations. RAG retrieves cited source context; governance checks execution evidence. Neither is a runtime dependency of application tests.

Shop owns reusable pages and validation in src/main, component controls and the six scenarios in src/test, while the review contract and all governance controls belong to atf-governance/contracts/shop. JUnit and providers are test-scoped dependencies; the reusable package does not export executable scenarios.

Browser lifetime belongs to an invocation; report lifetime belongs to the complete engine selection. Sharing the report does not share browser state or business verdicts. The root-owned report closes even when individual classes fail.
