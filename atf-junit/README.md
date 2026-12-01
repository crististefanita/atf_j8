# JUnit lifecycle adapter

The inherited Jupiter extension starts a fresh browser for each invocation,
publishes auditable comparisons and closes the class report after cleanup.

```mermaid
flowchart LR
    Class["JUnit test class"] --> Setup["Acquire invocation"]
    Setup --> Test["Business comparisons"]
    Test --> Cleanup["Release browser"]
    Cleanup --> Report["Inspect Extent HTML"]
```

<details>
<summary>Legend — lifecycle and proof</summary>

- Arrows show per-invocation setup, business comparisons, cleanup and class report closure.
- Jupiter owns the native outcome; Reporting checks the original artifact against its source inventory.
- Successful release cannot erase a failed body or a missing comparison.

</details>

<details>
<summary>References — source and proof boundary</summary>

[Implementation](src/main/java/com/atf/junit/UiTestExtension.java); [Verification](src/test/java/com/atf/junit/JUnitAdapterTest.java).

</details>


## Ownership

| Source | Responsibility |
|---|---|
| [BaseUiTest](src/main/java/com/atf/junit/BaseUiTest.java) | Neutral access for application tests |
| [UiTestExtension](src/main/java/com/atf/junit/UiTestExtension.java) | Sequential admission, browser lifetime and original failure ownership |
| [JUnitAdapterTest](src/test/java/com/atf/junit/JUnitAdapterTest.java) | Real Jupiter launcher checks using recording component ports |

Use Jupiter `@Test` and `@DisplayName` in the same engine-neutral scenario.
The runner is sequential. Consumer abort after initialization maps to SKIP;
aborted browser initialization remains FAIL with its original cause. A cleanup
failure still rejects an aborted invocation. A disabled test allocates no resources.

<details>
<summary>Run the owner checks</summary>

```powershell
mvn -B -ntp -pl atf-junit -am verify
```

See [testing](../docs/Testing.md) for the application profile and native evidence.

</details>
