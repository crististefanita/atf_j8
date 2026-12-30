<a id="testing-strategy"></a>

# Verification inventory

The [test strategy](ATF_TestingStrategy.md) owns test levels and evidence. This inventory lists the Shop scenarios and selections shared by Playwright and Selenium.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Shop["Shop case"] -->|declares| Mode{"Mode"}
    Mode -->|UI_ONLY| UiFacts["UI state"]
    Mode -->|UI_API| ApiFacts["UI and HTTP"]
    UiFacts -->|compares| Verdict["Verdict"]
    ApiFacts -->|compares| Verdict
    Verdict -->|publishes| Report["Extent HTML"]
```

<details>
<summary><strong>Legend — selection and proof</strong></summary>

- Configuration selects the browser engine. The same scenario keeps its method and expected values.
- The scenario declares its evidence mode. `UI_ONLY` checks observed UI state. `UI_API` also checks correlated passive exchanges from that browser session.
- Both routes compare observations with independent expectations before Extent records the verdict.

</details>

<details>
<summary><strong>References — selection and lifecycle</strong></summary>

[Application selection](../../atf-governance/contracts/shop/evidence-contract.json); [Native lifecycle controls](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java); [Scenario contract](../PracticeShop.md).

</details>

<a id="detailed-module--test-level-matrix"></a>
## Detailed module × test level matrix

✅ marks an executable witness declared in the [local profile](../../config/atf-native-test-matrix.json). The marker describes the selection. Run results belong in the native receipts.

| Maven module | Unit | Component | Integration | E2E | Main verification boundary |
|---|---|---|---|---|---|
| [`atf-core`](../../atf-core/pom.xml) | ✅ | — | — | — | Configuration and independent comparison values. |
| [`atf-api`](../../atf-api/pom.xml) | — | ✅ | ✅ | — | Typed HTTP observations and a deadline exercised against a real local server. |
| [`atf-ui`](../../atf-ui/pom.xml) | — | ✅ | — | — | Observation, conditions and independent UI comparisons. |
| [`atf-playwright`](../../atf-playwright/pom.xml) | — | ✅ | ✅ | — | Controlled traffic and a real browser on local controls. |
| [`atf-selenium`](../../atf-selenium/pom.xml) | — | ✅ | ✅ | — | Controlled traffic and a real browser on local controls. |
| [`atf-reporting`](../../atf-reporting/pom.xml) | — | ✅ | ✅ | — | Independent verdicts and isolation across scenarios in a published Extent report. |
| [`atf-junit`](../../atf-junit/pom.xml) | — | — | ✅ | — | JUnit selection, lifecycle, renderer and resource ownership. |
| [`atf-shop-contracts`](../../atf-shop-contracts/pom.xml) | ✅ | ✅ | — | — | Independent orders, authentication and API expectations. |
| [`atf-shop`](../../atf-shop/pom.xml) | — | ✅ | — | ✅ | Account flows with controlled inputs and explicit deployed Shop journeys. |
| [`atf-rag`](../../atf-rag/pom.xml) | — | ✅ | — | — | Retrieval, source identity and filtering. |
| [`atf-governance`](../../atf-governance/pom.xml) | — | ✅ | — | — | Negative controls and repair for runner, owner and dependency contracts. |

## Existing application selection

[Choose the test level](ATF_TestingStrategy.md#choose-test-level) · [Native selections](ATF_TestingStrategy.md#native-selections) · [UI operation matrix](ATF_TestingStrategy.md#ui-operation-proof)

| Scenario | Evidence mode | Acceptance question |
|---|---|---|
| Catalog identity | UI_ONLY | Does the selected product keep its identity on the detail page? |
| Guest purchase | UI_API | Do UI and passive API evidence agree with the independent order expectations? |
| Guest UI-only purchase | UI_ONLY | Does the UI satisfy the declared purchase expectations? |
| Consolidated UI flow | UI_ONLY | Does one consolidated UI checkpoint retain all ordered expectations from the flow? |
| New-account purchase | UI_API | After explicit registration, does purchase evidence remain correlated? |
| Existing-account purchase | UI_API | After explicit sign-in, does purchase evidence remain correlated? |

The [application contract](../PracticeShop.md) owns account preparation and exact assertions. UI-only does not imply an API verdict.

Setup account operations are distinct from purchase checkpoints; the providers never replay a mutation to repair evidence.

## Run an existing selection

- **Default.** Run local unit, component, integration and governance checks. Select browser components explicitly.
- **UI profile.** Run the same six application methods on each engine.
- **CI.** [Shop Quick](../../.github/workflows/shop-quick.yml) runs existing contract, UI, lifecycle and evidence checks. Its artifact keeps original JUnit results and the [LangGraph replay](../RAG.md#langgraph-review).
- **Evidence.** Find current framework results and historical executions through the [artifact catalog](../../artifacts/README.md).

<details>
<summary><strong>Execution recipes — default and existing browser selections</strong></summary>

Run from the reactor root after satisfying [configuration](../architecture/Configuration.md) and
[account prerequisites](../PracticeShop.md).

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

For a run limited to Shop, install its dependencies first. Apply the class filter only to the Shop module so each dependency keeps its own test selection.

```powershell
mvn -B -ntp -pl atf-shop -am '-DskipTests' install
mvn -B -ntp -pl atf-shop -Pui '-Dtest=*UiIT' '-Dui.engine=playwright' verify
mvn -B -ntp -pl atf-shop -Pui '-Dtest=*UiIT' '-Dui.engine=selenium' verify
```

After moving resource ownership, run a clean owner build. This removes stale resources from the incremental classpath.

Keep unsuccessful diagnostics outside qualified releases. A new hash still needs a native execution.

</details>

## Interpret outcomes

| Outcome | Interpretation | Review boundary |
|---|---|---|
| PASS | Lifecycle and owned comparisons passed | A UI test without comparisons cannot become PASS |
| FAIL | The operation, comparison or lifecycle cause remains visible | Successful release cannot erase a failed body |
| SKIP | Explicit disabling or consumer abort remains distinct | Failed initialization and failed cleanup do not become SKIP |
| Negative controls | The enclosing test confirmed the intended refusal and repair | Inner FAIL diagnostics are not extra application executions |

- Qualify engines sequentially and reconcile test class, method and source.
- Read JVM memory separately from browser costs. Setup, comparison and release each have their own evidence.
- Follow [provider preparation](../../atf-playwright/README.md#browser-preparation) for Chromium and [best practices](../architecture/BestPractices.md) for authoring.
- Read outcomes with the [original evidence guide](Results.md).

[Lifecycle measurements](Performance.md) explains the timing fields and how to compare runs.
