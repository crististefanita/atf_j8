# JUnit lifecycle adapter

The inherited Jupiter extension starts a fresh browser for each invocation,
publishes auditable comparisons and closes one engine-selection report after all invocations.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Class["JUnit engine selection"] -->|starts| Setup["Acquire invocation"]
    Setup -->|runs| Test["Business comparisons"]
    Test -->|triggers| Cleanup["Release browser"]
    Cleanup -->|precedes| Report["Inspect Extent HTML"]
```

<details>
<summary><strong>Legend — lifecycle and proof</strong></summary>

- Arrows show per-invocation setup, business comparisons, cleanup and selection report closure.
- Jupiter owns the native outcome; Reporting checks the original artifact against its source inventory.
- Successful release cannot erase a failed body or a missing comparison.

</details>

<details>
<summary><strong>References — source and proof boundary</strong></summary>

[Implementation](src/main/java/com/atf/junit/UiTestExtension.java); [Verification](src/test/java/com/atf/junit/JUnitAdapterTest.java).

</details>


## Ownership

| Source | Responsibility |
|---|---|
| [BaseUiTest](src/main/java/com/atf/junit/BaseUiTest.java) | Neutral access for application tests |
| [UiTestExtension](src/main/java/com/atf/junit/UiTestExtension.java) | Sequential admission, browser lifetime and original failure ownership |
| [JUnitAdapterTest](src/test/java/com/atf/junit/JUnitAdapterTest.java) | Real Jupiter launcher checks using recording component ports |

Use Jupiter `@Test` and `@DisplayName` in the same engine-neutral scenario. The runner is sequential. Consumer abort after initialization maps to SKIP; aborted browser initialization remains FAIL with its original cause.

A cleanup failure still rejects an aborted invocation. A disabled test allocates no resources.

<details>
<summary><strong>Run the owner checks</strong></summary>

```powershell
mvn -B -ntp -pl atf-junit -am verify
```

See [testing](../docs/testing/README.md) for the application profile and native evidence.

</details>

## Selection ownership and measured costs

| Scope | Ownership and measurement |
|---|---|
| Native selection | One sequential JVM, immutable configuration and one report session. The Jupiter root store closes the report after all classes finish. |
| Invocation | Each invocation acquires and releases its own browser. Teardown records the body outcome before releasing it. |
| Lifecycle receipt | `lifecycle.json` records monotonic timings. `releasePhases` lists each attempted release step with timing and outcome. |

- **Timing.** Measure acquisition, preparation and release per invocation and publication per selection.
- **Deferred release.** The original receipt keeps an empty phase list. Historical receipts retain their aggregate time and original schema. [Component evidence](../artifacts/README.md#browser-release-component)
- **Failure.** A native failure keeps its cause. Attach browser release and report errors to that cause when it exists.
