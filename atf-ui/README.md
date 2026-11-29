# UI

The engine contract and audited actions return observations. Business comparisons own expected/actual values and preserve the original rejection.

```mermaid
flowchart LR
    Test["Consumer test"] --> Actions["UiActions"]
    Actions --> Engine["UiEngine"]
    Actions --> Evidence["Neutral audit events"]
```

<details>
<summary>Legend — ownership and proof</summary>

Arrows describe this owner’s calls or evidence. Native component checks protect its local contract; real browser acceptance is selected independently.

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/ui/UiActions.java) | Observes state through the shared engine contract and publishes neutral evidence |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-ui -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>

Keep runtime code in main and private verification in test. Configuration is captured before resource acquisition.
