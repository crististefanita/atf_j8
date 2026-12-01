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

- One branch delegates mechanics to UiEngine; the other publishes neutral audit events.
- Consumer expectations remain separate from completed actions.
- Component controls prove event and failure ownership, not deployed application behavior.

</details>

<details>
<summary>References — source and proof boundary</summary>

[Implementation](src/main/java/com/atf/ui/UiActions.java); [Verification](src/test/java/com/atf/ui/UiContractTest.java).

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

DOM observation and passive traffic capture are neutral ports. Bounded waits repeat only state reads, never mutations. [API](../atf-api/README.md) owns the journal and redaction.
