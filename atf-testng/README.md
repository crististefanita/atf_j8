# TestNG adapter

One report session belongs to the suite; every invocation owns a browser and its scenario. Cleanup preserves the original test failure and appends distinct release failures.

```mermaid
flowchart LR
    Suite["TestNG suite"] --> Setup["Acquire invocation"]
    Setup --> Body["Same test method"]
    Body --> Cleanup["Release browser"]
    Cleanup --> Report["Close scenario / suite"]
```

<details>
<summary>Legend — ownership and proof</summary>

Arrows describe this owner’s calls or evidence. Native component checks protect its local contract; real browser acceptance is selected independently.

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/testng/BaseUiTest.java) | Reconciles native invocation, reporting and cleanup outcomes |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-testng -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>

The UI adapter currently requires sequential TestNG execution. Unsupported parallel suites fail before browser acquisition; skip, assertion and cleanup outcomes remain distinct.
