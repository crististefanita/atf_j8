# Architecture and lifecycle

Shop calls the neutral UI contract. The configured engine owns the browser, and JUnit owns the invocation and native outcome.

[Modules](#architecture-modules) · [Invocation lifecycle](#architecture-lifecycle) · [LangGraph review](../RAG.md#langgraph-review)

<a id="architecture-modules"></a>

## Module ownership

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Shop["Shop"] -->|uses| UI["UI contract"]
    Shop -->|checks| Contracts["Shop contracts"]
    Shop -.->|test scope| JUnit["JUnit adapter"]
    Shop -.->|test scope| Providers["Browser providers"]
    Providers -->|implement| UI
    JUnit -->|publishes| Reporting["Reporting"]
    UI -->|records| API["HTTP evidence"]
    UI -->|uses| Core["Core"]
```

<details>
<summary><strong>Legend — ownership and dependency direction</strong></summary>

- Solid arrows point from a consumer module to a compile dependency; dashed arrows are test-scoped composition.
- Providers depend on the neutral UI contract. Core never depends on UI or a provider.
- This view shows runtime and application composition; the root catalog also covers RAG and governance.

</details>

<details>
<summary><strong>References — source and review scope</strong></summary>

[Module rules](../../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Jupiter lifecycle](../../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

## Java source layout

- The [root POM](../../pom.xml) declares the modules at repository root.
- Each module owns production Java in `src/main/java` and tests in `src/test/java`.
- The ownership gate checks authored Java across the project. Maven's `target` directories contain generated output. [Ownership controls](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java)

<a id="architecture-lifecycle"></a>

## Selection and invocation lifecycle

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Config["Settings"] -->|open| Session["Run report"]
    Session -->|scopes| Invocation["Browser invocation"]
    Invocation -->|records| Evidence["Comparisons"]
    Invocation -->|releases| Cleanup["Browser release"]
    Cleanup -->|next case| Invocation
    Cleanup -->|last case| Close["Close report"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- Arrows open one selection report, repeat invocation work and close the report after the last invocation.
- Invalid configuration fails before browser allocation; each invocation owns acquisition and release.
- Cleanup preserves the primary failure. A cleanup-only failure still rejects the invocation.
- If a timed-out browser read remains active, the lifecycle records deferred release and closes the browser when the read exits.

</details>

<details>
<summary><strong>References — source and review scope</strong></summary>

[Module rules](../../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Jupiter lifecycle](../../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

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

## What belongs to a run or an invocation?

| Scope | Owner | Rule |
|---|---|---|
| Engine selection | Jupiter root store | Admits sequential execution before allocation. Opens one report and closes it after all invocations, including a failed class |
| Test invocation | JUnit adapter and selected provider | Each invocation owns a fresh browser, mutable scenario state and its own verdict |
| Resource release | JUnit adapter | Keeps the original failure. Capture and publication timing remain separate from teardown |
| Report publication | Reporting library | Retains the full viewport and aspect ratio. Reconciles HTML against the authored phases and comparisons after all invocations close |
| UI acceptance | Consumer comparison | A passing UI scenario requires an auditable comparison. UI-only scenarios use their own UI observations |

## Where do application rules live?

| Responsibility | Source |
|---|---|
| Pages and browser actions | [Shop](../../atf-shop/README.md) calls the [neutral UI contract](../../atf-ui/README.md#ui-interactions) |
| Business expectations and API checks | [Shop contracts](../../atf-shop-contracts/README.md) |
| Test assembly | Shop composes JUnit and both browser providers in test scope. Each adapter owns its component checks |
| Evidence admission | [Shop policy](../../atf-governance/contracts/shop/evidence-contract.json) defines the requirements. [RAG review](../RAG.md#langgraph-review) operates on an existing result |
